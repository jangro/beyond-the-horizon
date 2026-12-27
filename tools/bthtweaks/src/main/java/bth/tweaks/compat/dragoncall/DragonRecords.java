package bth.tweaks.compat.dragoncall;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

/** Where every tamed dragon was last seen and which one each player rode last (data/bthtweaks_dragons.dat). */
final class DragonRecords extends SavedData {
    private static final String NAME = "bthtweaks_dragons";

    /** breed: empty if unknown; seen: overworld game time, to pick the most recently seen dragon. */
    record Seen(UUID owner, ResourceKey<Level> dimension, BlockPos pos, String breed, long seen) {}

    private final Map<UUID, Seen> dragons = new HashMap<>();
    private final Map<UUID, UUID> lastRidden = new HashMap<>();

    static DragonRecords get(MinecraftServer server) {
        return server.m_129783_().m_8895_().m_164861_(DragonRecords::load, DragonRecords::new, NAME);
    }

    Seen seen(UUID dragon) {
        return dragons.get(dragon);
    }

    void put(UUID dragon, Seen seen) {
        dragons.put(dragon, seen);
        m_77762_();
    }

    void forget(UUID dragon) {
        if (dragons.remove(dragon) != null) {
            m_77762_();
        }
    }

    void setLastRidden(UUID player, UUID dragon) {
        if (!dragon.equals(lastRidden.put(player, dragon))) {
            m_77762_();
        }
    }

    /** Of the player's dragons that match: the one ridden last, or else the most recently seen; null if there is none. */
    UUID pick(UUID player, Predicate<Seen> filter) {
        UUID ridden = lastRidden.get(player);
        Seen riddenSeen = ridden == null ? null : dragons.get(ridden);
        if (riddenSeen != null && riddenSeen.owner().equals(player) && filter.test(riddenSeen)) {
            return ridden;
        }
        UUID best = null;
        long bestSeen = Long.MIN_VALUE;
        for (Map.Entry<UUID, Seen> entry : dragons.entrySet()) {
            Seen seen = entry.getValue();
            if (seen.owner().equals(player) && seen.seen() > bestSeen && filter.test(seen)) {
                best = entry.getKey();
                bestSeen = seen.seen();
            }
        }
        return best;
    }

    private static DragonRecords load(CompoundTag tag) {
        DragonRecords records = new DragonRecords();
        for (Tag element : tag.m_128437_("dragons", Tag.f_178203_)) {
            CompoundTag entry = (CompoundTag) element;
            ResourceLocation dimension = ResourceLocation.m_135820_(entry.m_128461_("dimension"));
            if (dimension != null && entry.m_128403_("id") && entry.m_128403_("owner")) {
                records.dragons.put(entry.m_128342_("id"), new Seen(entry.m_128342_("owner"),
                    ResourceKey.m_135785_(Registries.f_256858_, dimension),
                    BlockPos.m_122022_(entry.m_128454_("pos")), entry.m_128461_("breed"), entry.m_128454_("seen")));
            }
        }
        for (Tag element : tag.m_128437_("last_ridden", Tag.f_178203_)) {
            CompoundTag entry = (CompoundTag) element;
            if (entry.m_128403_("player") && entry.m_128403_("dragon")) {
                records.lastRidden.put(entry.m_128342_("player"), entry.m_128342_("dragon"));
            }
        }
        return records;
    }

    @Override
    public CompoundTag m_7176_(CompoundTag tag) {
        ListTag dragonList = new ListTag();
        dragons.forEach((id, seen) -> {
            CompoundTag entry = new CompoundTag();
            entry.m_128362_("id", id);
            entry.m_128362_("owner", seen.owner());
            entry.m_128359_("dimension", seen.dimension().m_135782_().toString());
            entry.m_128356_("pos", seen.pos().m_121878_());
            entry.m_128359_("breed", seen.breed());
            entry.m_128356_("seen", seen.seen());
            dragonList.add(entry);
        });
        tag.m_128365_("dragons", dragonList);
        ListTag riddenList = new ListTag();
        lastRidden.forEach((player, dragon) -> {
            CompoundTag entry = new CompoundTag();
            entry.m_128362_("player", player);
            entry.m_128362_("dragon", dragon);
            riddenList.add(entry);
        });
        tag.m_128365_("last_ridden", riddenList);
        return tag;
    }
}
