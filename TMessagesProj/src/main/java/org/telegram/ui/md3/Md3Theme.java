package org.telegram.ui.md3;

/**
 * Material Design 3 skin state: the on/off switch and the tabular override of Telegram theme
 * colors produced from the current accent.
 *
 * <p>Overrides are kept in a flat {@code int[colorsCount]} indexed by the Telegram theme key, so
 * a color lookup costs one array read. While the skin is off the array is empty and
 * {@link #overrideFor(int)} returns 0 immediately, which is what keeps the stock look
 * byte-for-byte identical.
 *
 * <p>No Android dependencies: the whole build is unit-testable.
 */
public final class Md3Theme {

    public static final String PREF_KEY = "md3_theme_enabled";

    /** A zero value means "keep the Telegram color for this key". */
    private static final int[] NO_OVERRIDES = new int[0];

    private static volatile boolean enabled;
    private static volatile int[] overrides = NO_OVERRIDES;
    private static volatile int lastSeed;
    private static volatile boolean lastDark;

    private Md3Theme() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static int[] overrides() {
        return overrides;
    }

    public static int overrideFor(int key) {
        final int[] table = overrides;
        return key >= 0 && key < table.length ? table[key] : 0;
    }

    public static int lastSeed() {
        return lastSeed;
    }

    public static boolean lastDark() {
        return lastDark;
    }

    /**
     * Turns the skin on or off. Disabling drops all overrides synchronously, so the next
     * {@code Theme.getColor} call already sees the stock palette.
     */
    public static void setEnabled(boolean value) {
        enabled = value;
        if (!value) {
            overrides = NO_OVERRIDES;
        }
    }

    public interface KeyIndexResolver {
        /** @return the Telegram color key index, or a negative value if the name is unknown. */
        int indexOf(String colorKeyName);
    }

    public interface BaseColorResolver {
        /** Current (stock) ARGB color of a theme key, used only for translucent state layers. */
        int colorOf(int keyIndex);
    }

    /**
     * Builds the override table for the given seed color and scheme brightness.
     *
     * @return the scheme used, so callers can log or expose the resulting palette.
     */
    public static Md3ColorScheme rebuild(int colorsCount, int seed, boolean dark,
                                         KeyIndexResolver keyResolver, BaseColorResolver baseColors) {
        lastSeed = seed;
        lastDark = dark;
        final Md3ColorScheme scheme = Md3ColorScheme.fromSeed(seed, dark);
        final int[] table = new int[Math.max(0, colorsCount)];
        for (Md3KeyMap.Entry entry : Md3KeyMap.entries()) {
            final int index = keyResolver.indexOf(entry.key);
            if (index < 0 || index >= table.length) {
                continue;
            }
            int color = scheme.get(entry.role);
            if (entry.preserveAlpha) {
                color = Md3ColorMath.withAlpha(color, baseColors.colorOf(index) >>> 24);
            }
            table[index] = color;
        }
        overrides = enabled ? table : NO_OVERRIDES;
        return scheme;
    }

    /**
     * @return the scheme for the current state, or {@code null} when the skin was never built.
     */
    public static Md3ColorScheme currentScheme() {
        if (lastSeed == 0) {
            return null;
        }
        return Md3ColorScheme.fromSeed(lastSeed, lastDark);
    }
}
