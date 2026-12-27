package bth.tweaks.compat.dragoncall;

import java.util.List;
import net.minecraftforge.common.ForgeConfigSpec;

/** Server-side options for calling dragons (config/bthtweaks-common.toml). */
public final class DragonCallConfig {
    public enum CrossDimension { OFF, HOME, ANY }

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.EnumValue<CrossDimension> CROSS_DIMENSION;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> HOMES;
    public static final ForgeConfigSpec.IntValue COOLDOWN_SECONDS;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("dragon_call");
        CROSS_DIMENSION = b.comment("Calling a dragon that is in another dimension. Read by the server.",
            "OFF: not possible.",
            "HOME: any dragon can be called to the Overworld, and to another dimension only the breeds at home there.",
            "ANY: any dragon can be called to any dimension.")
            .defineEnum("cross_dimension", CrossDimension.HOME);
        HOMES = b.comment("Which breeds are at home in which dimension, for HOME: \"breed=dimension\".")
            .defineList("home_dimensions", List.of("dragonmounts:nether=minecraft:the_nether",
                "dragonmounts:end=minecraft:the_end", "dragonmounts:aether=aether:the_aether"),
                entry -> entry instanceof String text && text.split("=").length == 2);
        COOLDOWN_SECONDS = b.comment("Seconds a player has to wait between calls. Read by the server.")
            .defineInRange("cooldown_seconds", 10, 0, 3600);
        b.pop();
        SPEC = b.build();
    }

    private DragonCallConfig() {}
}
