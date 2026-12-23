package org.telegram.ui.md3;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class Md3ColorSchemeTest {

    private static final int[] SEEDS = {
        0xff229af0, // Telegram blue
        0xff6750a4, // MD3 baseline purple
        0xff2e7d32, // green
        0xffb3261e, // red
        0xff757575  // achromatic
    };

    @Test
    public void everyRoleIsOpaqueAndDistinctWithinScheme() {
        for (int seed : SEEDS) {
            for (boolean dark : new boolean[]{false, true}) {
                Md3ColorScheme scheme = Md3ColorScheme.fromSeed(seed, dark);
                for (int role = 0; role < Md3ColorScheme.COUNT; role++) {
                    int color = scheme.get(role);
                    assertEquals("alpha of " + Md3ColorScheme.nameOf(role), 0xff, Md3ColorMath.alpha(color));
                }
                assertNotEquals(scheme.get(Md3ColorScheme.PRIMARY), scheme.get(Md3ColorScheme.ON_PRIMARY));
                assertNotEquals(scheme.get(Md3ColorScheme.SURFACE), scheme.get(Md3ColorScheme.ON_SURFACE));
            }
        }
    }

    @Test
    public void textOnSurfacesMeetsWcagAa() {
        for (int seed : SEEDS) {
            for (boolean dark : new boolean[]{false, true}) {
                Md3ColorScheme scheme = Md3ColorScheme.fromSeed(seed, dark);
                assertContrast(scheme, Md3ColorScheme.ON_SURFACE, Md3ColorScheme.SURFACE, 7.0);
                assertContrast(scheme, Md3ColorScheme.ON_SURFACE, Md3ColorScheme.SURFACE_CONTAINER, 7.0);
                assertContrast(scheme, Md3ColorScheme.ON_SURFACE_VARIANT, Md3ColorScheme.SURFACE, 4.5);
                assertContrast(scheme, Md3ColorScheme.ON_SURFACE_VARIANT, Md3ColorScheme.SURFACE_CONTAINER_HIGH, 4.5);
                assertContrast(scheme, Md3ColorScheme.ON_PRIMARY, Md3ColorScheme.PRIMARY, 4.5);
                assertContrast(scheme, Md3ColorScheme.ON_PRIMARY_CONTAINER, Md3ColorScheme.PRIMARY_CONTAINER, 4.5);
                assertContrast(scheme, Md3ColorScheme.ON_SECONDARY_CONTAINER, Md3ColorScheme.SECONDARY_CONTAINER, 4.5);
                assertContrast(scheme, Md3ColorScheme.ON_TERTIARY_CONTAINER, Md3ColorScheme.TERTIARY_CONTAINER, 4.5);
                assertContrast(scheme, Md3ColorScheme.ON_ERROR, Md3ColorScheme.ERROR, 4.5);
                assertContrast(scheme, Md3ColorScheme.ON_ERROR_CONTAINER, Md3ColorScheme.ERROR_CONTAINER, 4.5);
                assertContrast(scheme, Md3ColorScheme.INVERSE_ON_SURFACE, Md3ColorScheme.INVERSE_SURFACE, 7.0);
            }
        }
    }

    @Test
    public void outlineIsVisibleAgainstSurface() {
        for (int seed : SEEDS) {
            for (boolean dark : new boolean[]{false, true}) {
                Md3ColorScheme scheme = Md3ColorScheme.fromSeed(seed, dark);
                assertTrue(Md3ColorMath.contrastRatio(scheme.get(Md3ColorScheme.OUTLINE), scheme.get(Md3ColorScheme.SURFACE)) >= 3.0);
                assertTrue(Md3ColorMath.contrastRatio(scheme.get(Md3ColorScheme.OUTLINE_VARIANT), scheme.get(Md3ColorScheme.SURFACE)) >= 1.4);
            }
        }
    }

    @Test
    public void darkSchemeIsDarkerThanLightScheme() {
        for (int seed : SEEDS) {
            Md3ColorScheme light = Md3ColorScheme.fromSeed(seed, false);
            Md3ColorScheme dark = Md3ColorScheme.fromSeed(seed, true);
            assertTrue(Md3ColorMath.relativeLuminance(dark.get(Md3ColorScheme.SURFACE))
                < Md3ColorMath.relativeLuminance(light.get(Md3ColorScheme.SURFACE)));
            assertTrue(Md3ColorMath.relativeLuminance(dark.get(Md3ColorScheme.SURFACE_CONTAINER_HIGH))
                > Md3ColorMath.relativeLuminance(dark.get(Md3ColorScheme.SURFACE)));
            assertTrue(Md3ColorMath.relativeLuminance(light.get(Md3ColorScheme.SURFACE_CONTAINER_LOW))
                < Md3ColorMath.relativeLuminance(light.get(Md3ColorScheme.SURFACE)));
        }
    }

    @Test
    public void schemeIsDeterministic() {
        assertEquals(
            Md3ColorScheme.fromSeed(0xff229af0, false).get(Md3ColorScheme.PRIMARY),
            Md3ColorScheme.fromSeed(0xff229af0, false).get(Md3ColorScheme.PRIMARY)
        );
    }

    @Test
    public void chromaticSeedIsPreservedAchromaticSeedFallsBack() {
        Md3ColorScheme fromBlue = Md3ColorScheme.fromSeed(0xff229af0, false);
        double blueHue = Md3ColorMath.colorToOklch(fromBlue.get(Md3ColorScheme.PRIMARY))[2];
        assertTrue(Md3ColorMath.hueDistance(blueHue, Md3ColorMath.colorToOklch(0xff229af0)[2]) < 6);

        Md3ColorScheme fromGray = Md3ColorScheme.fromSeed(0xff757575, false);
        double grayHue = Md3ColorMath.colorToOklch(fromGray.get(Md3ColorScheme.PRIMARY))[2];
        assertTrue(Md3ColorMath.hueDistance(grayHue, Md3ColorScheme.FALLBACK_HUE) < 6);
    }

    @Test
    public void roleNamesRoundTrip() {
        for (int role = 0; role < Md3ColorScheme.COUNT; role++) {
            assertEquals(role, Md3ColorScheme.roleOf(Md3ColorScheme.nameOf(role)));
        }
        assertEquals(-1, Md3ColorScheme.roleOf("nope"));
        assertFalse(Md3ColorScheme.nameOf(Md3ColorScheme.SCRIM).isEmpty());
    }

    @Test(expected = IllegalArgumentException.class)
    public void unknownRoleThrows() {
        Md3ColorScheme.fromSeed(0xff229af0, false).get(Md3ColorScheme.COUNT);
    }

    private static void assertContrast(Md3ColorScheme scheme, int foreground, int background, double minimum) {
        double contrast = Md3ColorMath.contrastRatio(scheme.get(foreground), scheme.get(background));
        assertTrue(
            Md3ColorScheme.nameOf(foreground) + " on " + Md3ColorScheme.nameOf(background)
                + " is " + contrast + ", expected at least " + minimum,
            contrast >= minimum
        );
    }
}
