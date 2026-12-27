package bth.tweaks.compat.dragoncall;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;

/** Client half of {@link DragonCall}: the Call Dragon key. */
public final class DragonCallClient {
    private static final KeyMapping CALL = new KeyMapping(
        "key.bthtweaks.call_dragon", KeyConflictContext.IN_GAME, KeyModifier.ALT,
        InputConstants.Type.KEYSYM, 89 /* GLFW_KEY_Y */, "key.categories.movement");

    private DragonCallClient() {}

    public static void register(IEventBus modBus) {
        modBus.addListener(DragonCallClient::onRegisterKeys);
        MinecraftForge.EVENT_BUS.addListener(DragonCallClient::onClientTick);
    }

    private static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        event.register(CALL);
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        boolean pressed = false;
        while (CALL.m_90859_()) {
            pressed = true;
        }
        Minecraft mc = Minecraft.m_91087_();
        ClientPacketListener connection = mc.m_91403_();
        if (!pressed || mc.f_91074_ == null || connection == null) {
            return;
        }
        if (DragonCall.peerHasCall(connection.m_104910_())) {
            DragonCall.CHANNEL.sendToServer(new DragonCall.Call());
        } else {
            mc.f_91074_.m_5661_(Component.m_237115_("message.bthtweaks.dragon_unsupported"), true);
        }
    }
}
