package org.telegram.ui.md3;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class Md3ColorMathTest {

    private static final int TELEGRAM_BLUE = 0xff229af0;

    @Test
    public void oklchRoundTripKeepsColor() {
        int[] samples = {TELEGRAM_BLUE, 0xff6750a4, 0xffffffff, 0xff000000, 0xffe8def8, 0xff1a1d21};
        for (int color : samples) {
            double[] lch = Md3ColorMath.colorToOklch(color);
            int restored = Md3ColorMath.oklchToColor(lch[0], lch[1], lch[2]);
            assertEquals(Integer.toHexString(color), Integer.toHexString(restored));
        }
    }

    @Test
    public void toneMapsToExpectedLightness() {
        assertEquals(1.0, Md3ColorMath.toneToLightness(100), 1e-9);
        assertEquals(0.0, Md3ColorMath.toneToLightness(0), 1e-9);
        assertEquals(0.5, Md3ColorMath.toneToLightness(42), 1e-9);
        assertEquals(42, Md3ColorMath.lightnessToTone(Md3ColorMath.toneToLightness(42)), 1e-6);
    }

    @Test
    public void toneLadderIsMonotonicInLuminance() {
        Md3TonalPalette palette = new Md3TonalPalette(250, Md3ColorScheme.PRIMARY_CHROMA);
        double previous = -1;
        for (int tone = 0; tone <= 100; tone += 5) {
            double luminance = Md3ColorMath.relativeLuminance(palette.tone(tone));
            assertTrue("tone " + tone + " is darker than tone " + (tone - 5), luminance > previous);
            previous = luminance;
        }
    }

    @Test
    public void extremeChromaStaysInsideSrgb() {
        for (int tone = 0; tone <= 100; tone++) {
            for (double hue = 0; hue < 360; hue += 15) {
                int color = Md3ColorMath.oklchToColor(Md3ColorMath.toneToLightness(tone), 0.5, hue);
                assertEquals("alpha must stay opaque", 0xff, Md3ColorMath.alpha(color));
                double[] back = Md3ColorMath.colorToOklch(color);
                assertTrue("lightness drift at tone " + tone, Math.abs(back[0] - Md3ColorMath.toneToLightness(tone)) < 0.02);
            }
        }
    }

    @Test
    public void paletteKeepsSeedHue() {
        double seedHue = Md3ColorMath.colorToOklch(TELEGRAM_BLUE)[2];
        Md3TonalPalette palette = new Md3TonalPalette(seedHue, Md3ColorScheme.PRIMARY_CHROMA);
        for (int tone = 20; tone <= 90; tone += 10) {
            double hue = Md3ColorMath.colorToOklch(palette.tone(tone))[2];
            assertTrue("hue drift at tone " + tone, Md3ColorMath.hueDistance(hue, seedHue) < 4);
        }
    }

    @Test
    public void contrastRatioMatchesWcagReference() {
        assertEquals(21.0, Md3ColorMath.contrastRatio(0xffffffff, 0xff000000), 0.01);
        assertEquals(1.0, Md3ColorMath.contrastRatio(0xff777777, 0xff777777), 1e-9);
        // Telegram's default body text on white is well above the AA threshold.
        assertTrue(Md3ColorMath.contrastRatio(0xff1a1d21, 0xffffffff) > 15);
    }

    @Test
    public void hueDistanceWrapsAroundCircle() {
        assertEquals(20.0, Md3ColorMath.hueDistance(350, 10), 1e-9);
        assertEquals(180.0, Md3ColorMath.hueDistance(0, 180), 1e-9);
    }

    @Test
    public void snapToToneKeepsHueOfInput() {
        double hue = Md3ColorMath.colorToOklch(TELEGRAM_BLUE)[2];
        int snapped = Md3ColorMath.snapToTone(TELEGRAM_BLUE, 90);
        double snappedHue = Md3ColorMath.colorToOklch(snapped)[2];
        assertTrue(Md3ColorMath.hueDistance(hue, snappedHue) < 3);
    }
}
