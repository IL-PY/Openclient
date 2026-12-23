package org.telegram.ui.md3;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class Md3KeyMapTest {

    @Test
    public void keysAreUnique() {
        java.util.HashSet<String> seen = new java.util.HashSet<>();
        for (Md3KeyMap.Entry entry : Md3KeyMap.entries()) {
            assertTrue("duplicate mapping for " + entry.key, seen.add(entry.key));
        }
    }

    @Test
    public void rolesAreValid() {
        for (Md3KeyMap.Entry entry : Md3KeyMap.entries()) {
            assertTrue(entry.key, entry.role >= 0 && entry.role < Md3ColorScheme.COUNT);
        }
    }

    @Test
    public void lookupMatchesEntries() {
        for (Md3KeyMap.Entry entry : Md3KeyMap.entries()) {
            assertNotNull(entry.key, Md3KeyMap.get(entry.key));
            assertEquals(entry.role, Md3KeyMap.roleOf(entry.key));
        }
        assertNull(Md3KeyMap.get("definitely_not_a_theme_key"));
        assertEquals(-1, Md3KeyMap.roleOf("definitely_not_a_theme_key"));
    }

    @Test
    public void coreSurfacesAndBubblesAreMapped() {
        assertEquals(Md3ColorScheme.SURFACE, Md3KeyMap.roleOf("windowBackgroundWhite"));
        assertEquals(Md3ColorScheme.SURFACE_CONTAINER_HIGH, Md3KeyMap.roleOf("chat_inBubble"));
        assertEquals(Md3ColorScheme.PRIMARY_CONTAINER, Md3KeyMap.roleOf("chat_outBubble"));
        assertEquals(Md3ColorScheme.ON_PRIMARY_CONTAINER, Md3KeyMap.roleOf("chat_messageTextOut"));
        assertEquals(Md3ColorScheme.ON_SURFACE, Md3KeyMap.roleOf("chat_messageTextIn"));
        assertEquals(Md3ColorScheme.SURFACE_CONTAINER, Md3KeyMap.roleOf("actionBarDefault"));
        assertEquals(Md3ColorScheme.PRIMARY, Md3KeyMap.roleOf("progressCircle"));
        assertEquals(Md3ColorScheme.ERROR, Md3KeyMap.roleOf("text_RedBold"));
        assertEquals(Md3ColorScheme.OUTLINE_VARIANT, Md3KeyMap.roleOf("divider"));
    }

    @Test
    public void stateLayersPreserveAlpha() {
        for (String key : new String[]{
            "listSelectorSDK21", "dialogButtonSelector", "chat_selectedBackground",
            "chat_linkSelectBackground", "chats_pinnedOverlay"
        }) {
            Md3KeyMap.Entry entry = Md3KeyMap.get(key);
            assertNotNull(key, entry);
            assertTrue(key + " must preserve alpha", entry.preserveAlpha);
        }
    }

    /**
     * Contract test: every mapped name must exist in {@code ThemeColors}, otherwise the override
     * would silently never apply. The source file is read instead of the Android-backed lookup so
     * this stays a plain JVM test.
     */
    @Test
    public void everyKeyExistsInThemeColors() throws Exception {
        java.io.File source = themeColorsSource();
        org.junit.Assume.assumeTrue("ThemeColors.java not reachable from the test working dir", source != null);
        String text = new String(java.nio.file.Files.readAllBytes(source.toPath()), java.nio.charset.StandardCharsets.UTF_8);
        for (Md3KeyMap.Entry entry : Md3KeyMap.entries()) {
            assertTrue("ThemeColors has no key named " + entry.key, text.contains("\"" + entry.key + "\""));
        }
    }

    private static java.io.File themeColorsSource() {
        String relative = "src/main/java/org/telegram/ui/ActionBar/ThemeColors.java";
        java.io.File[] candidates = {
            new java.io.File(relative),
            new java.io.File("TMessagesProj/" + relative)
        };
        for (java.io.File candidate : candidates) {
            if (candidate.isFile()) {
                return candidate;
            }
        }
        return null;
    }
}
