package bth.tweaks.compat.dragoncall;

import bth.tweaks.util.Mounts;
import com.github.kay9.dragonmounts.dragon.TameableDragon;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.network.ConnectionData;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Dragon Mounts: Legacy has no way to call a dragon that is not already close by. A key calls the dragon
 * you rode last (or saw last), wherever it is.
 *
 * <p>The server remembers where each tamed dragon was last seen. Once the whistle has sounded, a loaded dragon
 * is teleported. For any other, its chunks are loaded for a few seconds and the dragon itself is teleported
 * when it appears. It is never recreated from a copy, so it can't be duplicated.
 */
public final class DragonCall {
    private static final Logger LOG = LogManager.getLogger("BTH-Tweaks");
    private static final String VERSION = "1";
    private static final ResourceLocation NAME = new ResourceLocation("bthtweaks", "dragon_call");
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(NAME, () -> VERSION,
        NetworkRegistry.acceptMissingOr(VERSION), NetworkRegistry.acceptMissingOr(VERSION));

    private static final ResourceLocation WHISTLE = new ResourceLocation("icys-better-horses", "call_whistle");

    /** Ticks between the whistle and the dragon's arrival, so the whistle is heard first. */
    private static final int WHISTLE_TICKS = 50;
    private static final int LOAD_TIMEOUT = 400;
    /** Chunks around the last known one whose entities get loaded, in case the dragon moved on after it was recorded. */
    private static final int SEARCH_CHUNKS = 2;
    /** Ticks to wait for the dragon once all of those have their entities loaded. */
    private static final int GRACE = 20;
    /** Ticks before trying again after a call that was refused. */
    private static final int REFUSED_COOLDOWN = 20;
    private static final int RECORD_INTERVAL = 100;
    private static final double ALREADY_HERE = 8;
    /** Farther from the dragon than this, a player isn't really riding it, even if the server thinks so. */
    private static final double STALE_RIDE = 16;
    private static final TicketType<ChunkPos> TICKET = TicketType.m_9465_("bthtweaks:dragon_call",
        Comparator.comparingLong(ChunkPos::m_45588_), LOAD_TIMEOUT + 40);

    /** Dragons whose position is recorded regularly. May hold some that aren't in the world right now, see onLeave. */
    private static final Set<TamableAnimal> LOADED = Collections.newSetFromMap(new IdentityHashMap<>());
    /** By player. */
    private static final Map<UUID, Pending> PENDING = new HashMap<>();
    private static final Map<UUID, Integer> READY_AT = new HashMap<>();

    private static final class Pending {
        final UUID dragon;
        ServerLevel level;
        ChunkPos chunk;
        int ticks;
        int loadedTicks;

        Pending(UUID dragon, ServerLevel level, ChunkPos chunk) {
            this.dragon = dragon;
            this.level = level;
            this.chunk = chunk;
        }
    }

    private DragonCall() {}

    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, DragonCallConfig.SPEC, "bthtweaks-common.toml");
        CHANNEL.registerMessage(0, Call.class, (msg, buf) -> {}, buf -> new Call(), DragonCall::handleCall);
        MinecraftForge.EVENT_BUS.addListener(DragonCall::onJoin);
        MinecraftForge.EVENT_BUS.addListener(DragonCall::onLeave);
        MinecraftForge.EVENT_BUS.addListener(DragonCall::onMount);
        MinecraftForge.EVENT_BUS.addListener(DragonCall::onServerTick);
        MinecraftForge.EVENT_BUS.addListener(DragonCall::onServerStopping);
        MinecraftForge.EVENT_BUS.addListener(DragonCall::onServerStopped);
    }

    /** See MountControls.peerHasControls for why this is not SimpleChannel.isRemotePresent. */
    static boolean peerHasCall(Connection connection) {
        ConnectionData data = connection == null ? null : NetworkHooks.getConnectionData(connection);
        return data != null && VERSION.equals(data.getChannels().get(NAME));
    }

    // --- Remembering dragons --------------------------------------------------------------------

    private static void onJoin(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel && event.getEntity() instanceof TamableAnimal dragon
            && Mounts.isDragon(dragon)) {
            LOADED.add(dragon);
            record(dragon);
        }
    }

    private static void onLeave(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof TamableAnimal dragon)
            || !LOADED.contains(dragon)) {
            return;
        }
        Entity.RemovalReason reason = dragon.m_146911_();
        if (reason == null) {
            // Its chunk went out of range but is still in memory. There is no join event if it comes back in range.
            record(dragon);
            return;
        }
        LOADED.remove(dragon);
        if (reason == Entity.RemovalReason.KILLED || reason == Entity.RemovalReason.DISCARDED) {
            DragonRecords.get(level.m_7654_()).forget(dragon.m_20148_());
        } else if (reason != Entity.RemovalReason.CHANGED_DIMENSION) {
            record(dragon); // Its chunk unloads, or it is saved with the player riding it.
        }
    }

    private static void onMount(EntityMountEvent event) {
        if (event.isMounting() && event.getEntityMounting() instanceof ServerPlayer player
            && event.getEntityBeingMounted() instanceof TamableAnimal dragon && Mounts.isDragon(dragon)
            && player.m_20148_().equals(dragon.m_21805_())) {
            record(dragon);
            DragonRecords.get(player.f_8924_).setLastRidden(player.m_20148_(), dragon.m_20148_());
        }
    }

    private static void record(TamableAnimal dragon) {
        UUID owner = dragon.m_21805_();
        if (owner == null || !(dragon.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        MinecraftServer server = level.m_7654_();
        DragonRecords.get(server).put(dragon.m_20148_(), new DragonRecords.Seen(owner, level.m_46472_(),
            dragon.m_20183_(), breed(dragon), server.m_129783_().m_46467_()));
    }

    private static void recordLoaded() {
        LOADED.removeIf(Entity::m_213877_);
        for (TamableAnimal dragon : LOADED) {
            if (dragon.m_6084_()) {
                record(dragon);
            }
        }
    }

    private static void onServerStopping(ServerStoppingEvent event) {
        recordLoaded();
    }

    private static void onServerStopped(ServerStoppedEvent event) {
        LOADED.clear();
        PENDING.clear();
        READY_AT.clear();
    }

    // --- Calling --------------------------------------------------------------------------------

    private static void handleCall(Call msg, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        ctx.get().enqueueWork(() -> {
            if (player != null) {
                call(player);
            }
        });
        ctx.get().setPacketHandled(true);
    }

    public static void call(ServerPlayer player) {
        UUID playerId = player.m_20148_();
        if (!player.m_6084_() || player.m_5833_() || PENDING.containsKey(playerId)) {
            return;
        }
        MinecraftServer server = player.f_8924_;
        int now = server.m_129921_();
        int wait = READY_AT.getOrDefault(playerId, 0) - now;
        if (wait > 0) {
            tell(player, Component.m_237110_("message.bthtweaks.dragon_cooldown", (wait + 19) / 20));
            return;
        }
        READY_AT.put(playerId, now + REFUSED_COOLDOWN); // The full cooldown starts when the dragon comes.

        SoundEvent whistle = ForgeRegistries.SOUND_EVENTS.getValue(WHISTLE);
        if (whistle != null) {
            player.m_9236_().m_6263_(null, player.m_20185_(), player.m_20186_(), player.m_20189_(),
                whistle, SoundSource.PLAYERS, 0.5F, 0.8F);
        }

        recordLoaded(); // Also picks up dragons tamed since they were loaded.
        DragonRecords records = DragonRecords.get(server);
        // Prefer a dragon that may come here over the last ridden one, e.g. the Nether dragon when in the Nether.
        ResourceKey<Level> here = player.m_9236_().m_46472_();
        UUID id = records.pick(playerId, seen -> mayCome(seen.breed(), seen.dimension(), here));
        if (id == null) {
            id = records.pick(playerId, seen -> true);
        }
        if (id == null) {
            tell(player, Component.m_237115_("message.bthtweaks.dragon_none"));
            return;
        }
        TamableAnimal loaded = findLoaded(server, id);
        if (loaded != null && !canCome(player, loaded)) {
            return;
        }
        DragonRecords.Seen seen = records.seen(id); // Up to date for a loaded dragon, see recordLoaded above.
        if (!checkDimension(player, seen.breed(), seen.dimension())) {
            return;
        }
        ServerLevel level = server.m_129880_(seen.dimension());
        if (level == null) {
            records.forget(id);
            tell(player, Component.m_237115_("message.bthtweaks.dragon_lost"));
            return;
        }
        ChunkPos chunk = new ChunkPos(seen.pos());
        PENDING.put(playerId, new Pending(id, level, chunk));
        startCooldown(player);
        tell(player, Component.m_237115_("message.bthtweaks.dragon_coming"));
    }

    private static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        MinecraftServer server = event.getServer();
        if (server.m_129921_() % RECORD_INTERVAL == 0) {
            recordLoaded();
        }
        if (PENDING.isEmpty()) {
            return;
        }
        for (Iterator<Map.Entry<UUID, Pending>> it = PENDING.entrySet().iterator(); it.hasNext();) {
            Map.Entry<UUID, Pending> entry = it.next();
            Pending pending = entry.getValue();
            ServerPlayer player = server.m_6846_().m_11259_(entry.getKey());
            if (player == null) {
                it.remove();
                continue;
            }
            if (++pending.ticks < WHISTLE_TICKS) {
                continue;
            }
            TamableAnimal dragon = findLoaded(server, pending.dragon);
            if (dragon != null) {
                it.remove();
                if (player.m_6084_() && canCome(player, dragon)) {
                    bring(player, dragon);
                }
                continue;
            }
            if (pending.ticks == WHISTLE_TICKS) {
                // Not before the whistle has sounded: a standing dragon teleports to its owner by itself once loaded.
                // It may have moved or unloaded since the call.
                DragonRecords.Seen seen = DragonRecords.get(server).seen(pending.dragon);
                ServerLevel level = seen == null ? null : server.m_129880_(seen.dimension());
                if (level != null) {
                    pending.level = level;
                    pending.chunk = new ChunkPos(seen.pos());
                }
                pending.level.m_7726_().m_8387_(TICKET, pending.chunk, SEARCH_CHUNKS, pending.chunk);
            }
            if (entitiesLoaded(pending)) {
                pending.loadedTicks++;
            }
            if (pending.loadedTicks > GRACE) {
                // Everything around its last position is loaded and it isn't there. It is remembered again if it turns up.
                it.remove();
                LOG.info("Dragon {} called by {} is no longer around {} in {}", pending.dragon,
                    player.m_7755_().getString(), pending.chunk, pending.level.m_46472_().m_135782_());
                DragonRecords.get(server).forget(pending.dragon);
                tell(player, Component.m_237115_("message.bthtweaks.dragon_lost"));
            } else if (pending.ticks > WHISTLE_TICKS + LOAD_TIMEOUT) {
                it.remove();
                tell(player, Component.m_237115_("message.bthtweaks.dragon_timeout"));
            }
        }
    }

    private static boolean entitiesLoaded(Pending pending) {
        for (int x = -SEARCH_CHUNKS; x <= SEARCH_CHUNKS; x++) {
            for (int z = -SEARCH_CHUNKS; z <= SEARCH_CHUNKS; z++) {
                if (!pending.level.m_143319_(ChunkPos.m_45589_(pending.chunk.f_45578_ + x, pending.chunk.f_45579_ + z))) {
                    return false;
                }
            }
        }
        return true;
    }

    private static TamableAnimal findLoaded(MinecraftServer server, UUID id) {
        for (ServerLevel level : server.m_129785_()) {
            if (level.m_8791_(id) instanceof TamableAnimal dragon && dragon.m_6084_()) {
                return dragon;
            }
        }
        return null;
    }

    private static boolean mayCome(String breed, ResourceKey<Level> from, ResourceKey<Level> to) {
        if (from == to) {
            return true;
        }
        return switch (DragonCallConfig.CROSS_DIMENSION.get()) {
            case OFF -> false;
            case HOME -> to == Level.f_46428_ || DragonCallConfig.HOMES.get().contains(breed + "=" + to.m_135782_());
            case ANY -> true;
        };
    }

    private static boolean checkDimension(ServerPlayer player, String breed, ResourceKey<Level> from) {
        ResourceKey<Level> to = player.m_9236_().m_46472_();
        if (mayCome(breed, from, to)) {
            return true;
        }
        if (DragonCallConfig.CROSS_DIMENSION.get() == DragonCallConfig.CrossDimension.OFF) {
            tell(player, Component.m_237110_("message.bthtweaks.dragon_other_dimension", dimensionName(from)));
        } else if (DragonCallConfig.HOMES.get().stream().anyMatch(home -> home.endsWith("=" + to.m_135782_()))) {
            tell(player, Component.m_237110_("message.bthtweaks.dragon_not_home", dimensionName(to)));
        } else {
            tell(player, Component.m_237110_("message.bthtweaks.dragon_no_home", dimensionName(to)));
        }
        return false;
    }

    private static String breed(TamableAnimal dragon) {
        if (dragon instanceof TameableDragon tameable && tameable.getBreed() != null) {
            ResourceLocation id = tameable.getBreed().id(dragon.m_9236_().m_9598_());
            return id == null ? "" : id.toString();
        }
        return "";
    }

    /** "the_nether" to "The Nether"; dimensions have no translated names. */
    private static String dimensionName(ResourceKey<Level> dimension) {
        String path = dimension.m_135782_().m_135815_();
        StringBuilder name = new StringBuilder();
        for (String word : path.substring(path.lastIndexOf('/') + 1).split("_")) {
            if (!word.isEmpty()) {
                name.append(name.length() == 0 ? "" : " ").append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
            }
        }
        return name.toString();
    }

    /** Whether a loaded dragon may come to the player now; tells the player if not. */
    private static boolean canCome(ServerPlayer player, TamableAnimal dragon) {
        if (!player.m_20148_().equals(dragon.m_21805_())) {
            tell(player, Component.m_237115_("message.bthtweaks.dragon_none"));
            return false;
        }
        if (player.m_20201_() == dragon.m_20201_()) {
            if (player.m_9236_() == dragon.m_9236_() && player.m_20280_(dragon) <= STALE_RIDE * STALE_RIDE) {
                tell(player, Component.m_237110_("message.bthtweaks.dragon_riding", dragon.m_5446_()));
                return false;
            }
            player.m_8127_(); // Something moved the player away without dismounting them.
        }
        if (!checkDimension(player, breed(dragon), dragon.m_9236_().m_46472_())) {
            return false;
        }
        for (Entity passenger : dragon.m_146897_()) {
            if (passenger instanceof Player) {
                tell(player, Component.m_237110_("message.bthtweaks.dragon_ridden", dragon.m_5446_(), passenger.m_5446_()));
                return false;
            }
        }
        return true;
    }

    private static void bring(ServerPlayer player, TamableAnimal dragon) {
        ServerLevel target = player.m_284548_();
        boolean sameLevel = dragon.m_9236_() == target;
        if (!sameLevel || dragon.m_20280_(player) > ALREADY_HERE * ALREADY_HERE) {
            Vec3 spot = findSpot(player, target, dragon);
            if (spot == null) {
                READY_AT.put(player.m_20148_(), player.f_8924_.m_129921_() + REFUSED_COOLDOWN);
                tell(player, Component.m_237110_("message.bthtweaks.dragon_no_room", dragon.m_5446_()));
                return;
            }
            if (dragon.m_21523_()) {
                dragon.m_21455_(true, false);
                ItemStack lead = new ItemStack(Items.f_42655_);
                if (!player.m_36356_(lead)) {
                    player.m_19983_(lead);
                }
            }
            dragon.m_19877_();
            if (sameLevel) {
                dragon.m_6021_(spot.f_82479_, spot.f_82480_, spot.f_82481_);
            } else {
                UUID id = dragon.m_20148_();
                dragon.m_264318_(target, spot.f_82479_, spot.f_82480_, spot.f_82481_, Set.of(),
                    dragon.m_146908_(), dragon.m_146909_());
                dragon = findLoaded(player.f_8924_, id); // Changing dimension makes a new entity.
                if (dragon == null) {
                    LOG.error("Dragon {} did not arrive in {}", id, target.m_46472_().m_135782_());
                    return;
                }
            }
            dragon.m_20256_(Vec3.f_82478_);
            dragon.m_183634_();
        }
        dragon.m_21839_(false);
        dragon.m_21837_(false);
        dragon.m_6710_(null);
        dragon.m_21573_().m_26573_();
        record(dragon);
        startCooldown(player);
    }

    private static void startCooldown(ServerPlayer player) {
        READY_AT.put(player.m_20148_(), player.f_8924_.m_129921_() + 20 * DragonCallConfig.COOLDOWN_SECONDS.get());
    }

    // --- Landing spot ---------------------------------------------------------------------------

    /**
     * The free spot closest to a few blocks in front of the player, on the ground if there is one. Dragons
     * old enough to fly may also arrive in the air, for players on a ledge or in flight.
     */
    private static Vec3 findSpot(ServerPlayer player, ServerLevel level, TamableAnimal dragon) {
        double yaw = Math.toRadians(player.m_146908_());
        double ahead = 2.5 + dragon.m_20205_() / 2;
        Vec3 ideal = player.m_20182_().m_82520_(-Math.sin(yaw) * ahead, 0, Math.cos(yaw) * ahead);
        BlockPos center = player.m_20183_();
        List<Vec3> spots = new ArrayList<>();
        for (int x = -8; x <= 8; x++) {
            for (int z = -8; z <= 8; z++) {
                for (int y = -4; y <= 6; y++) {
                    spots.add(Vec3.m_82539_(center.m_7918_(x, y, z)));
                }
            }
        }
        spots.sort(Comparator.comparingDouble(spot -> spot.m_82557_(ideal)));
        AABB playerBox = player.m_20191_().m_82400_(0.3);
        Vec3 inAir = null;
        for (Vec3 spot : spots) {
            AABB box = dragon.m_20191_().m_82383_(spot.m_82546_(dragon.m_20182_()));
            boolean onGround = !level.m_45756_(dragon, box.m_82386_(0, -0.6, 0));
            if ((!onGround && inAir != null) || box.m_82381_(playerBox) || !isFree(level, dragon, box)) {
                continue;
            }
            if (onGround) {
                return spot;
            }
            inAir = spot;
        }
        return canFly(dragon) ? inAir : null;
    }

    private static boolean isFree(ServerLevel level, TamableAnimal dragon, AABB box) {
        if (!level.m_6857_().m_61935_(box) || !level.m_45756_(dragon, box)) {
            return false;
        }
        for (BlockPos pos : BlockPos.m_121940_(BlockPos.m_274561_(box.f_82288_, box.f_82289_ - 1, box.f_82290_),
            BlockPos.m_274561_(box.f_82291_, box.f_82292_, box.f_82293_))) {
            if (!level.m_46749_(pos)) {
                return false;
            }
            BlockState state = level.m_8055_(pos);
            if (state.m_60819_().m_205070_(FluidTags.f_13132_) || state.m_60713_(Blocks.f_50083_)
                || state.m_60713_(Blocks.f_50084_) || state.m_60713_(Blocks.f_50142_)
                || state.m_60713_(Blocks.f_50257_)) {
                return false; // Lava, fire, soul fire, Nether portal, End portal.
            }
        }
        return true;
    }

    /** Dragon Mounts: dragons fly from half grown (TameableDragon.canFly). */
    private static boolean canFly(TamableAnimal dragon) {
        return dragon instanceof TameableDragon tameable && tameable.canFly();
    }

    private static void tell(ServerPlayer player, Component message) {
        player.m_5661_(message, true);
    }

    static final class Call {}
}
