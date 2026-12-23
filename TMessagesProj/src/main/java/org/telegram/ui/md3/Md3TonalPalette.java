package org.telegram.ui.md3;

/**
 * One MD3 tonal palette: a fixed hue and chroma sampled at CIE L* tones 0..100.
 * Values are memoized because a scheme asks for the same palettes dozens of times.
 */
public final class Md3TonalPalette {

    private final double hue;
    private final double chroma;
    private final int[] tones = new int[101];

    public Md3TonalPalette(double hue, double chroma) {
        this.hue = ((hue % 360) + 360) % 360;
        this.chroma = Math.max(0, chroma);
    }

    public double hue() {
        return hue;
    }

    public double chroma() {
        return chroma;
    }

    public int tone(int tone) {
        final int t = Md3ColorMath.clamp(tone, 0, 100);
        int color = tones[t];
        if (color == 0) {
            color = Md3ColorMath.oklchToColor(Md3ColorMath.toneToLightness(t), chroma, hue);
            tones[t] = color;
        }
        return color;
    }
}
