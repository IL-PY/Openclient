package org.telegram.ui.md3;

/**
 * Material Design 3 color roles for one light or dark scheme, generated from a seed color
 * (the Telegram accent) the same way "dynamic color" does it: five tonal palettes derived
 * from the seed hue plus a fixed error palette, then the MD3 tone ladders per role.
 */
public final class Md3ColorScheme {

    public static final int PRIMARY = 0;
    public static final int ON_PRIMARY = 1;
    public static final int PRIMARY_CONTAINER = 2;
    public static final int ON_PRIMARY_CONTAINER = 3;
    public static final int SECONDARY = 4;
    public static final int ON_SECONDARY = 5;
    public static final int SECONDARY_CONTAINER = 6;
    public static final int ON_SECONDARY_CONTAINER = 7;
    public static final int TERTIARY = 8;
    public static final int ON_TERTIARY = 9;
    public static final int TERTIARY_CONTAINER = 10;
    public static final int ON_TERTIARY_CONTAINER = 11;
    public static final int ERROR = 12;
    public static final int ON_ERROR = 13;
    public static final int ERROR_CONTAINER = 14;
    public static final int ON_ERROR_CONTAINER = 15;
    public static final int BACKGROUND = 16;
    public static final int ON_BACKGROUND = 17;
    public static final int SURFACE = 18;
    public static final int ON_SURFACE = 19;
    public static final int SURFACE_VARIANT = 20;
    public static final int ON_SURFACE_VARIANT = 21;
    public static final int SURFACE_TINT = 22;
    public static final int SURFACE_DIM = 23;
    public static final int SURFACE_BRIGHT = 24;
    public static final int SURFACE_CONTAINER_LOWEST = 25;
    public static final int SURFACE_CONTAINER_LOW = 26;
    public static final int SURFACE_CONTAINER = 27;
    public static final int SURFACE_CONTAINER_HIGH = 28;
    public static final int SURFACE_CONTAINER_HIGHEST = 29;
    public static final int INVERSE_SURFACE = 30;
    public static final int INVERSE_ON_SURFACE = 31;
    public static final int INVERSE_PRIMARY = 32;
    public static final int OUTLINE = 33;
    public static final int OUTLINE_VARIANT = 34;
    public static final int SCRIM = 35;

    public static final int COUNT = 36;

    private static final String[] NAMES = {
        "primary", "onPrimary", "primaryContainer", "onPrimaryContainer",
        "secondary", "onSecondary", "secondaryContainer", "onSecondaryContainer",
        "tertiary", "onTertiary", "tertiaryContainer", "onTertiaryContainer",
        "error", "onError", "errorContainer", "onErrorContainer",
        "background", "onBackground", "surface", "onSurface",
        "surfaceVariant", "onSurfaceVariant", "surfaceTint", "surfaceDim",
        "surfaceBright", "surfaceContainerLowest", "surfaceContainerLow", "surfaceContainer",
        "surfaceContainerHigh", "surfaceContainerHighest", "inverseSurface", "inverseOnSurface",
        "inversePrimary", "outline", "outlineVariant", "scrim"
    };

    /** Chroma amplitudes calibrated against the MD3 baseline palette (#6750A4). */
    static final double PRIMARY_CHROMA = 0.13;
    static final double SECONDARY_CHROMA = 0.055;
    static final double TERTIARY_CHROMA = 0.10;
    static final double NEUTRAL_CHROMA = 0.008;
    static final double NEUTRAL_VARIANT_CHROMA = 0.024;
    static final double ERROR_CHROMA = 0.185;
    static final double ERROR_HUE = 25;
    static final double TERTIARY_HUE_SHIFT = 60;
    /** Hue used when the seed is (almost) achromatic, e.g. a grayscale theme. */
    static final double FALLBACK_HUE = 250;

    private final int seed;
    private final boolean dark;
    private final Md3TonalPalette primary;
    private final Md3TonalPalette secondary;
    private final Md3TonalPalette tertiary;
    private final Md3TonalPalette neutral;
    private final Md3TonalPalette neutralVariant;
    private final Md3TonalPalette error;
    private final int[] colors = new int[COUNT];

    private Md3ColorScheme(int seed, boolean dark) {
        this.seed = seed;
        this.dark = dark;

        double[] lch = Md3ColorMath.colorToOklch(seed);
        double hue = lch[1] < 0.01 ? FALLBACK_HUE : lch[2];

        primary = new Md3TonalPalette(hue, PRIMARY_CHROMA);
        secondary = new Md3TonalPalette(hue, SECONDARY_CHROMA);
        tertiary = new Md3TonalPalette(hue + TERTIARY_HUE_SHIFT, TERTIARY_CHROMA);
        neutral = new Md3TonalPalette(hue, NEUTRAL_CHROMA);
        neutralVariant = new Md3TonalPalette(hue, NEUTRAL_VARIANT_CHROMA);
        error = new Md3TonalPalette(ERROR_HUE, ERROR_CHROMA);

        if (dark) {
            set(PRIMARY, primary, 80);
            set(ON_PRIMARY, primary, 20);
            set(PRIMARY_CONTAINER, primary, 30);
            set(ON_PRIMARY_CONTAINER, primary, 90);
            set(INVERSE_PRIMARY, primary, 40);

            set(SECONDARY, secondary, 80);
            set(ON_SECONDARY, secondary, 20);
            set(SECONDARY_CONTAINER, secondary, 30);
            set(ON_SECONDARY_CONTAINER, secondary, 90);

            set(TERTIARY, tertiary, 80);
            set(ON_TERTIARY, tertiary, 20);
            set(TERTIARY_CONTAINER, tertiary, 30);
            set(ON_TERTIARY_CONTAINER, tertiary, 90);

            set(ERROR, error, 80);
            set(ON_ERROR, error, 20);
            set(ERROR_CONTAINER, error, 30);
            set(ON_ERROR_CONTAINER, error, 90);

            set(BACKGROUND, neutral, 6);
            set(ON_BACKGROUND, neutral, 90);
            set(SURFACE, neutral, 6);
            set(ON_SURFACE, neutral, 90);
            set(SURFACE_VARIANT, neutralVariant, 30);
            set(ON_SURFACE_VARIANT, neutralVariant, 80);
            set(SURFACE_TINT, primary, 80);
            set(SURFACE_DIM, neutral, 6);
            set(SURFACE_BRIGHT, neutral, 24);
            set(SURFACE_CONTAINER_LOWEST, neutral, 4);
            set(SURFACE_CONTAINER_LOW, neutral, 10);
            set(SURFACE_CONTAINER, neutral, 12);
            set(SURFACE_CONTAINER_HIGH, neutral, 17);
            set(SURFACE_CONTAINER_HIGHEST, neutral, 22);

            set(INVERSE_SURFACE, neutral, 90);
            set(INVERSE_ON_SURFACE, neutral, 20);
            set(OUTLINE, neutralVariant, 60);
            set(OUTLINE_VARIANT, neutralVariant, 30);
        } else {
            set(PRIMARY, primary, 40);
            set(ON_PRIMARY, primary, 100);
            set(PRIMARY_CONTAINER, primary, 90);
            set(ON_PRIMARY_CONTAINER, primary, 10);
            set(INVERSE_PRIMARY, primary, 80);

            set(SECONDARY, secondary, 40);
            set(ON_SECONDARY, secondary, 100);
            set(SECONDARY_CONTAINER, secondary, 90);
            set(ON_SECONDARY_CONTAINER, secondary, 10);

            set(TERTIARY, tertiary, 40);
            set(ON_TERTIARY, tertiary, 100);
            set(TERTIARY_CONTAINER, tertiary, 90);
            set(ON_TERTIARY_CONTAINER, tertiary, 10);

            set(ERROR, error, 40);
            set(ON_ERROR, error, 100);
            set(ERROR_CONTAINER, error, 90);
            set(ON_ERROR_CONTAINER, error, 10);

            set(BACKGROUND, neutral, 99);
            set(ON_BACKGROUND, neutral, 10);
            set(SURFACE, neutral, 98);
            set(ON_SURFACE, neutral, 10);
            set(SURFACE_VARIANT, neutralVariant, 90);
            set(ON_SURFACE_VARIANT, neutralVariant, 30);
            set(SURFACE_TINT, primary, 40);
            set(SURFACE_DIM, neutral, 87);
            set(SURFACE_BRIGHT, neutral, 98);
            set(SURFACE_CONTAINER_LOWEST, neutral, 100);
            set(SURFACE_CONTAINER_LOW, neutral, 96);
            set(SURFACE_CONTAINER, neutral, 94);
            set(SURFACE_CONTAINER_HIGH, neutral, 92);
            set(SURFACE_CONTAINER_HIGHEST, neutral, 90);

            set(INVERSE_SURFACE, neutral, 20);
            set(INVERSE_ON_SURFACE, neutral, 95);
            set(OUTLINE, neutralVariant, 50);
            set(OUTLINE_VARIANT, neutralVariant, 80);
        }
        set(SCRIM, neutral, 0);
    }

    private void set(int role, Md3TonalPalette palette, int tone) {
        colors[role] = palette.tone(tone);
    }

    public static Md3ColorScheme fromSeed(int seed, boolean dark) {
        return new Md3ColorScheme(seed, dark);
    }

    public int seed() {
        return seed;
    }

    public boolean isDark() {
        return dark;
    }

    public int get(int role) {
        if (role < 0 || role >= COUNT) {
            throw new IllegalArgumentException("Unknown MD3 role " + role);
        }
        return colors[role];
    }

    public Md3TonalPalette primaryPalette() {
        return primary;
    }

    public Md3TonalPalette neutralPalette() {
        return neutral;
    }

    public static String nameOf(int role) {
        if (role < 0 || role >= COUNT) {
            return "role#" + role;
        }
        return NAMES[role];
    }

    public static int roleOf(String name) {
        for (int i = 0; i < NAMES.length; i++) {
            if (NAMES[i].equals(name)) {
                return i;
            }
        }
        return -1;
    }
}
