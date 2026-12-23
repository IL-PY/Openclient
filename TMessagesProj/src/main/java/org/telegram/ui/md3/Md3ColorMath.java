package org.telegram.ui.md3;

/**
 * Pure-JVM color math used by the Material Design 3 skin.
 *
 * <p>The MD3 tonal system is defined in HCT (hue, chroma, tone), where tone is the CIE L*
 * lightness. This class does the same job in OKLab/OKLCH: the transform is perceptually
 * uniform, keeps hue stable across tones and needs no Android APIs, so the whole palette
 * pipeline is unit-testable on a desktop JVM.
 */
public final class Md3ColorMath {

    private static final double[] RGB_TO_LMS = {
        0.4122214708, 0.5363325363, 0.0514459929,
        0.2119034982, 0.6806995451, 0.1073969566,
        0.0883024619, 0.2817188376, 0.6299787005
    };
    private static final double[] LMS_TO_RGB = {
        4.0767416621, -3.3077115913, 0.2309699292,
        -1.2684380046, 2.6097574011, -0.3413193965,
        -0.0041960863, -0.7034186147, 1.7076147010
    };
    private static final double[] LMS_TO_LAB = {
        0.2104542553, 0.7936177850, -0.0040720468,
        1.9779984951, -2.4285922050, 0.4505937099,
        0.0259040371, 0.7827717662, -0.8086757660
    };
    private static final double[] LAB_TO_LMS = {
        1.0, 0.3963377774, 0.2158037573,
        1.0, -0.1055613458, -0.0638541728,
        1.0, -0.0894841775, -1.2914855480
    };

    public static final int BLACK = 0xff000000;
    public static final int WHITE = 0xffffffff;

    private Md3ColorMath() {
    }

    public static double clamp(double value, double min, double max) {
        return value < min ? min : Math.min(value, max);
    }

    public static int clamp(int value, int min, int max) {
        return value < min ? min : Math.min(value, max);
    }

    public static int alpha(int color) {
        return color >>> 24;
    }

    public static int red(int color) {
        return (color >> 16) & 0xff;
    }

    public static int green(int color) {
        return (color >> 8) & 0xff;
    }

    public static int blue(int color) {
        return color & 0xff;
    }

    public static int withAlpha(int color, int alpha) {
        return (alpha << 24) | (color & 0x00ffffff);
    }

    private static double srgbToLinear(double channel) {
        return Math.abs(channel) <= 0.04045
            ? channel / 12.92
            : Math.signum(channel) * Math.pow((Math.abs(channel) + 0.055) / 1.055, 2.4);
    }

    private static double linearToSrgb(double channel) {
        return Math.abs(channel) > 0.0031308
            ? Math.signum(channel) * (1.055 * Math.pow(Math.abs(channel), 1.0 / 2.4) - 0.055)
            : 12.92 * channel;
    }

    private static double[] multiply(double[] matrix, double[] vector) {
        return new double[]{
            matrix[0] * vector[0] + matrix[1] * vector[1] + matrix[2] * vector[2],
            matrix[3] * vector[0] + matrix[4] * vector[1] + matrix[5] * vector[2],
            matrix[6] * vector[0] + matrix[7] * vector[1] + matrix[8] * vector[2]
        };
    }

    /**
     * @return {L in [0..1], C >= 0, H in degrees [0..360)}. Hue is 0 for achromatic colors.
     */
    public static double[] colorToOklch(int color) {
        double[] rgb = {
            srgbToLinear(red(color) / 255.0),
            srgbToLinear(green(color) / 255.0),
            srgbToLinear(blue(color) / 255.0)
        };
        double[] lms = multiply(RGB_TO_LMS, rgb);
        for (int i = 0; i < 3; i++) {
            lms[i] = Math.cbrt(lms[i]);
        }
        double[] lab = multiply(LMS_TO_LAB, lms);
        double chroma = Math.hypot(lab[1], lab[2]);
        double hue = Math.toDegrees(Math.atan2(lab[2], lab[1]));
        if (hue < 0) {
            hue += 360;
        }
        if (chroma < 1e-4) {
            hue = 0;
        }
        return new double[]{lab[0], chroma, hue};
    }

    private static double[] oklchToLinearRgb(double lightness, double chroma, double hue) {
        double radians = Math.toRadians(hue);
        double[] lab = {lightness, chroma * Math.cos(radians), chroma * Math.sin(radians)};
        double[] lms = multiply(LAB_TO_LMS, lab);
        for (int i = 0; i < 3; i++) {
            lms[i] = lms[i] * lms[i] * lms[i];
        }
        return multiply(LMS_TO_RGB, lms);
    }

    private static boolean isInGamut(double[] linearRgb) {
        final double epsilon = 1e-6;
        for (double channel : linearRgb) {
            if (channel < -epsilon || channel > 1 + epsilon) {
                return false;
            }
        }
        return true;
    }

    /**
     * Largest chroma that still fits into sRGB for the given lightness and hue.
     */
    public static double maxChroma(double lightness, double hue) {
        final double probe = 0.4;
        if (isInGamut(oklchToLinearRgb(lightness, probe, hue))) {
            return probe;
        }
        double lo = 0;
        double hi = probe;
        for (int i = 0; i < 24; i++) {
            double mid = (lo + hi) / 2;
            if (isInGamut(oklchToLinearRgb(lightness, mid, hue))) {
                lo = mid;
            } else {
                hi = mid;
            }
        }
        return lo;
    }

    /**
     * Builds an opaque sRGB color, reducing chroma until the request fits into the sRGB gamut.
     */
    public static int oklchToColor(double lightness, double chroma, double hue) {
        final double l = clamp(lightness, 0, 1);
        final double c = Math.max(0, chroma);
        double[] linearRgb = oklchToLinearRgb(l, c, hue);
        if (!isInGamut(linearRgb)) {
            double lo = 0;
            double hi = c;
            for (int i = 0; i < 28; i++) {
                double mid = (lo + hi) / 2;
                if (isInGamut(oklchToLinearRgb(l, mid, hue))) {
                    lo = mid;
                } else {
                    hi = mid;
                }
            }
            linearRgb = oklchToLinearRgb(l, lo, hue);
        }
        int r = (int) Math.round(clamp(linearToSrgb(linearRgb[0]), 0, 1) * 255);
        int g = (int) Math.round(clamp(linearToSrgb(linearRgb[1]), 0, 1) * 255);
        int b = (int) Math.round(clamp(linearToSrgb(linearRgb[2]), 0, 1) * 255);
        return BLACK | (r << 16) | (g << 8) | b;
    }

    /** CIE constants: linear-segment threshold and the matching L* / Y factors. */
    private static final double LAB_EPSILON = 216.0 / 24389.0;
    private static final double LAB_KAPPA = 24389.0 / 27.0;

    /**
     * MD3 "tone" is CIE L*. For neutral colors OKLab lightness is {@code cbrt(Y)}, so the
     * conversion goes through the relative luminance of the tone, including the linear segment
     * that maps tone 0 to pure black.
     */
    public static double toneToLightness(double tone) {
        final double lStar = clamp(tone, 0, 100);
        final double y = lStar > LAB_KAPPA * LAB_EPSILON
            ? Math.pow((lStar + 16) / 116, 3)
            : lStar / LAB_KAPPA;
        return Math.cbrt(y);
    }

    public static double lightnessToTone(double lightness) {
        final double y = Math.pow(clamp(lightness, 0, 1), 3);
        return y > LAB_EPSILON ? 116 * Math.cbrt(y) - 16 : LAB_KAPPA * y;
    }

    public static double relativeLuminance(int color) {
        double r = srgbToLinear(red(color) / 255.0);
        double g = srgbToLinear(green(color) / 255.0);
        double b = srgbToLinear(blue(color) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    /**
     * WCAG 2.1 contrast ratio, 1..21.
     */
    public static double contrastRatio(int foreground, int background) {
        double l1 = relativeLuminance(foreground);
        double l2 = relativeLuminance(background);
        if (l1 < l2) {
            double tmp = l1;
            l1 = l2;
            l2 = tmp;
        }
        return (l1 + 0.05) / (l2 + 0.05);
    }

    public static double hueDistance(double hue1, double hue2) {
        double delta = Math.abs(hue1 - hue2) % 360;
        return delta > 180 ? 360 - delta : delta;
    }

    /**
     * Moves a color to the given MD3 tone while keeping its hue and (gamut-limited) chroma.
     */
    public static int snapToTone(int color, double tone) {
        double[] lch = colorToOklch(color);
        return oklchToColor(toneToLightness(tone), lch[1], lch[2]);
    }
}
