package bth.tweaks.compat.bloodmoon;

import net.minecraftforge.common.ForgeConfigSpec;

/** Server-side options for random blood moons (config/bthtweaks-blood-moon.toml). */
public final class BloodMoonConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.IntValue GRACE_DAYS;
    public static final ForgeConfigSpec.BooleanValue GUARANTEED_FIRST;
    public static final ForgeConfigSpec.IntValue QUIET_NIGHTS;
    public static final ForgeConfigSpec.IntValue CHANCE_GROWTH;
    public static final ForgeConfigSpec.IntValue SUPER_PERCENT;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.push("blood_moon");
        ENABLED = b.comment("Replace Enhanced Celestials' moon event schedule in the Overworld with blood moons that get",
            "more likely every night without one. No other moon events happen while this is on. Read by the server.",
            "Only nights that begin with a player online count.")
            .define("enabled", false);
        GRACE_DAYS = b.comment("Days before the first blood moon can happen in a new world.")
            .defineInRange("grace_days", 8, 0, 1000);
        GUARANTEED_FIRST = b.comment("The first night after the grace days is always a blood moon, unless a command started one before.",
            "With 8 grace days that is the first full moon.")
            .define("guaranteed_first", true);
        QUIET_NIGHTS = b.comment("Nights without any chance after a blood moon.")
            .defineInRange("quiet_nights", 4, 0, 1000);
        CHANCE_GROWTH = b.comment("After the quiet nights the chance rises by this many percent more every night: with 1 it is 1, 3, 6, 10, 15...",
            "With 4 quiet nights and 1 there is a blood moon every 11 nights on average, and after 18 at the latest.")
            .defineInRange("chance_growth", 1, 1, 100);
        SUPER_PERCENT = b.comment("Percent of blood moons that are super blood moons.")
            .defineInRange("super_percent", 10, 0, 100);
        b.pop();
        SPEC = b.build();
    }

    private BloodMoonConfig() {}
}
