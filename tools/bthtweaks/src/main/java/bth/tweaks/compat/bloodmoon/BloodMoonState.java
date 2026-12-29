package bth.tweaks.compat.bloodmoon;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.saveddata.SavedData;

/** Nights since the last blood moon, saved with the Overworld. The roll happens once at dusk, before anyone can sleep. */
public final class BloodMoonState extends SavedData {
    public enum Roll { NONE, BLOOD, SUPER }

    public static final int TONIGHT = 0, TOMORROW = 1, NOW = 2;
    private static final long DAY = 24000L, DUSK = 12000L, DUSK_END = 13000L;

    /** Counted nights without a blood moon; starts below zero in a new world for the grace period. */
    private int nights;
    /** The world is new and hasn't had its first blood moon, which is guaranteed after the grace period. */
    private boolean firstPending;
    private long lastRollDay = -1;
    private long bloodMoonDay = -1;

    public static BloodMoonState get(ServerLevel overworld) {
        return (BloodMoonState) overworld.m_8895_().m_164861_(BloodMoonState::load, () -> create(day(overworld)), "bthtweaks_blood_moon");
    }

    private static BloodMoonState create(long day) {
        BloodMoonState state = new BloodMoonState();
        int grace = BloodMoonConfig.GRACE_DAYS.get();
        if (day < grace) {
            state.nights = BloodMoonConfig.QUIET_NIGHTS.get() - grace + (int) day;
            state.firstPending = true;
        }
        return state;
    }

    private static BloodMoonState load(CompoundTag tag) {
        BloodMoonState state = new BloodMoonState();
        state.nights = tag.m_128451_("Nights");
        state.firstPending = tag.m_128471_("FirstPending");
        state.lastRollDay = tag.m_128454_("LastRollDay");
        state.bloodMoonDay = tag.m_128454_("BloodMoonDay");
        return state;
    }

    @Override
    public CompoundTag m_7176_(CompoundTag tag) {
        tag.m_128405_("Nights", nights);
        tag.m_128379_("FirstPending", firstPending);
        tag.m_128356_("LastRollDay", lastRollDay);
        tag.m_128356_("BloodMoonDay", bloodMoonDay);
        return tag;
    }

    /** Rolls for tonight if it is dusk, someone is online and tonight hasn't been rolled yet. */
    public Roll tick(ServerLevel overworld, RandomSource random) {
        long day = day(overworld);
        long time = overworld.m_46468_() % DAY;
        if (time < DUSK || time > DUSK_END || day == lastRollDay || overworld.m_7654_().m_7416_() == 0) {
            return Roll.NONE;
        }
        lastRollDay = day;
        m_77762_();
        if (bloodMoonDay == day) { // already started by a command
            return Roll.NONE;
        }
        boolean hit = random.m_188501_() * 100 < chance();
        nights++;
        if (!hit) {
            return Roll.NONE;
        }
        startedOn(day);
        return random.m_188501_() * 100 < BloodMoonConfig.SUPER_PERCENT.get() ? Roll.SUPER : Roll.BLOOD;
    }

    /** A blood moon was scheduled for this day, by the roll or by a command. */
    public void startedOn(long day) {
        bloodMoonDay = day;
        nights = 0;
        firstPending = false;
        m_77762_();
    }

    /** A command replaced tonight's event with something else. */
    public void cancelledOn(long day) {
        if (bloodMoonDay == day) {
            bloodMoonDay = -1;
            m_77762_();
        }
    }

    /** What the dial shows: a blood moon that is up now, or the chance for tonight or tomorrow night ({@link #percent}). */
    public int mode(ServerLevel overworld) {
        long day = day(overworld);
        boolean late = overworld.m_46468_() % DAY > DUSK_END;
        if (bloodMoonDay == day) {
            // Same check as Enhanced Celestials: the event is up while it isn't day.
            return !overworld.m_46461_() ? NOW : late ? TOMORROW : TONIGHT;
        }
        return lastRollDay == day || late ? TOMORROW : TONIGHT;
    }

    /** Chance in percent that goes with the mode: 100 from the roll at dusk until the blood moon rises. */
    public int percent(ServerLevel overworld) {
        if (bloodMoonDay == day(overworld) && mode(overworld) == TONIGHT) {
            return 100;
        }
        return BloodMoonConfig.ENABLED.get() ? chance() : 0;
    }

    private int chance() {
        long counted = Math.max(0, nights + 1 - BloodMoonConfig.QUIET_NIGHTS.get());
        if (firstPending && counted > 0 && BloodMoonConfig.GUARANTEED_FIRST.get()) {
            return 100;
        }
        return (int) Math.min(100, counted * (counted + 1) / 2 * BloodMoonConfig.CHANCE_GROWTH.get());
    }

    private static long day(ServerLevel level) {
        return level.m_46468_() / DAY;
    }
}
