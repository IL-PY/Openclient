package org.telegram.ui.md3;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.junit.After;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

public class Md3ThemeTest {

    private static final int COLORS_COUNT = 400;
    private static final int SEED = 0xff229af0;

    @After
    public void tearDown() {
        Md3Theme.setEnabled(false);
    }

    /** Fake Telegram color table: three keys we care about plus an unknown name. */
    private static final class FakeKeys implements Md3Theme.KeyIndexResolver {
        final Map<String, Integer> index = new HashMap<>();

        FakeKeys() {
            index.put("windowBackgroundWhite", 1);
            index.put("chat_inBubble", 2);
            index.put("chat_outBubble", 3);
            index.put("listSelectorSDK21", 4);
            index.put("chat_messageTextOut", 5);
        }

        @Override
        public int indexOf(String colorKeyName) {
            Integer value = index.get(colorKeyName);
            return value == null ? -1 : value;
        }
    }

    @Test
    public void disabledByDefault() {
        Md3Theme.setEnabled(false);
        assertEquals(0, Md3Theme.overrides().length);
        assertEquals(0, Md3Theme.overrideFor(1));
        assertTrue(!Md3Theme.isEnabled());
    }

    @Test
    public void rebuildFillsOnlyKnownKeys() {
        Md3Theme.setEnabled(true);
        FakeKeys keys = new FakeKeys();
        Md3ColorScheme scheme = Md3Theme.rebuild(COLORS_COUNT, SEED, false, keys, key -> 0xff000000);

        assertEquals(COLORS_COUNT, Md3Theme.overrides().length);
        assertEquals(scheme.get(Md3ColorScheme.SURFACE), Md3Theme.overrideFor(1));
        assertEquals(scheme.get(Md3ColorScheme.SURFACE_CONTAINER_HIGH), Md3Theme.overrideFor(2));
        assertEquals(scheme.get(Md3ColorScheme.PRIMARY_CONTAINER), Md3Theme.overrideFor(3));
        assertEquals(scheme.get(Md3ColorScheme.ON_PRIMARY_CONTAINER), Md3Theme.overrideFor(5));
        // Keys that are not mapped keep the stock color.
        assertEquals(0, Md3Theme.overrideFor(0));
        assertEquals(0, Md3Theme.overrideFor(399));
    }

    @Test
    public void rebuildPreservesAlphaOfStateLayers() {
        Md3Theme.setEnabled(true);
        FakeKeys keys = new FakeKeys();
        Md3Theme.rebuild(COLORS_COUNT, SEED, false, keys, index -> index == 4 ? 0x22000000 : 0xff000000);

        int ripple = Md3Theme.overrideFor(4);
        assertEquals(0x22, ripple >>> 24);
        assertEquals(Md3ColorScheme.fromSeed(SEED, false).get(Md3ColorScheme.PRIMARY) & 0x00ffffff, ripple & 0x00ffffff);
    }

    @Test
    public void disablingDropsOverridesImmediately() {
        Md3Theme.setEnabled(true);
        Md3Theme.rebuild(COLORS_COUNT, SEED, false, new FakeKeys(), key -> 0xffffffff);
        assertNotEquals(0, Md3Theme.overrideFor(1));

        Md3Theme.setEnabled(false);
        assertEquals(0, Md3Theme.overrideFor(1));
        assertEquals(0, Md3Theme.overrides().length);
    }

    @Test
    public void rebuildWhileDisabledKeepsTableEmpty() {
        Md3Theme.setEnabled(false);
        Md3Theme.rebuild(COLORS_COUNT, SEED, true, new FakeKeys(), key -> 0xffffffff);
        assertEquals(0, Md3Theme.overrideFor(1));
        assertNotNull(Md3Theme.currentScheme());
        assertTrue(Md3Theme.lastDark());
        assertEquals(SEED, Md3Theme.lastSeed());
    }

    @Test
    public void darkAndLightProduceDifferentOverrides() {
        Md3Theme.setEnabled(true);
        Md3Theme.rebuild(COLORS_COUNT, SEED, false, new FakeKeys(), key -> 0xffffffff);
        int lightSurface = Md3Theme.overrideFor(1);

        Md3Theme.rebuild(COLORS_COUNT, SEED, true, new FakeKeys(), key -> 0xffffffff);
        int darkSurface = Md3Theme.overrideFor(1);

        assertNotEquals(lightSurface, darkSurface);
        assertTrue(Md3ColorMath.relativeLuminance(darkSurface) < Md3ColorMath.relativeLuminance(lightSurface));
    }

    @Test
    public void negativeAndOutOfRangeKeysAreIgnored() {
        Md3Theme.setEnabled(true);
        Md3Theme.rebuild(COLORS_COUNT, SEED, false, new FakeKeys(), key -> 0xffffffff);
        assertEquals(0, Md3Theme.overrideFor(-1));
        assertEquals(0, Md3Theme.overrideFor(COLORS_COUNT + 10));
    }
}
