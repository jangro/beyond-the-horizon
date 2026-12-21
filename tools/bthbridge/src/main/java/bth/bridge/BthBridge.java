package bth.bridge;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * BTH Bridge: a local-only HTTP control channel into the running client, for automated testing
 * and debugging of the pack (see tools/bthbridge/README.md). Never part of the pack itself.
 */
@Mod(BthBridge.MOD_ID)
public class BthBridge {
    public static final String MOD_ID = "bthbridge";
    public static final Logger LOG = LoggerFactory.getLogger("BTH Bridge");

    public BthBridge() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientBridge.start();
        } else {
            LOG.warn("BTH Bridge is client-only; doing nothing on a dedicated server");
        }
    }
}
