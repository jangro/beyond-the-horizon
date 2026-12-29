package bth.tweaks.compat.bloodmoon;

import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;
import snownee.jade.api.config.IPluginConfig;

/** Shows the chance when looking at a Blood Moon Dial. Only loaded by Jade. */
@WailaPlugin
public class BloodMoonJadePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(new Dial(), BloodMoonDialBlock.class);
    }

    private static final class Dial implements IBlockComponentProvider {
        @Override
        public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
            if (accessor.getBlockEntity() instanceof BloodMoonDialBlockEntity dial) {
                tooltip.add(dial.text());
            }
        }

        @Override
        public ResourceLocation getUid() {
            return new ResourceLocation("bthtweaks", "blood_moon_dial");
        }
    }
}
