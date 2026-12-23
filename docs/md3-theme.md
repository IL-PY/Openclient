# Material Design 3 skin

An optional visual layer that restyles the client with a Material Design 3 color system while
keeping the existing Telegram theming engine, wallpaper, bubble radius and typography intact.
It is driven by a single switch in **Settings → Chat Settings → Material Design 3**.

```
accent color ──► Md3ColorScheme ──► Md3Theme (override table) ──► Theme.getColor / ThemeDescription
                  (OKLCH tones)       int[colorsCount]            (all fragments, cells, drawables)
```

## Why not `com.google.android.material`

The client renders its own widgets (`BaseCell`, `ChatMessageCell`, `BottomSheet`, …) on top of a
custom theming engine (`Theme`, `ThemeColors`, `ThemeDescription`). Pulling in Material Components
would mean a parallel View stack, its own theme attributes and a resource merge over the entire
app. Instead the skin reproduces the *MD3 system* — roles, tonal surfaces, state layers — inside
the engine that already exists.

## Layers

| Layer | Package | Android deps | Responsibility |
|---|---|---|---|
| Color math | `org.telegram.ui.md3` | none | sRGB ↔ OKLab/OKLCH, MD3 tone (CIE L\*), gamut mapping, WCAG contrast |
| Tonal palettes | `org.telegram.ui.md3` | none | 0..100 tone ramps for a hue/chroma pair |
| Color scheme | `org.telegram.ui.md3` | none | 36 MD3 roles, light and dark ladders from a seed |
| Key map | `org.telegram.ui.md3` | none | Telegram color key name → MD3 role (+ alpha policy) |
| Skin state | `org.telegram.ui.md3` | none | enable flag, override table build, persistence key |
| Engine bridge | `org.telegram.ui.ActionBar.Theme` | yes | reads the accent, rebuilds the table, serves `getColor` |

Everything except the bridge is plain Java, so the palette pipeline is covered by JVM unit tests
(`TMessagesProj/src/test/java/org/telegram/ui/md3`).

## Color pipeline

1. Seed = `currentTheme.accentBaseColor` (falls back to the Telegram blue for theme files without
   an accent). Achromatic seeds fall back to hue 250.
2. Five tonal palettes are generated in OKLCH: primary (chroma 0.13), secondary (0.055), tertiary
   (0.10, hue +60°), neutral (0.008), neutral-variant (0.024) and a fixed error palette.
3. A tone is CIE L\*; the conversion applies the linear segment, so tone 0 is pure black:
   `Y = L* > 8 ? ((L* + 16) / 116)^3 : L* / κ`, `L_oklab = cbrt(Y)`.
4. Chroma is reduced by binary search until the request fits into sRGB, so no role ever clips.
5. Roles take tones from the MD3 ladders (`primary` = 40/80, `surface` = 98/6,
   `surfaceContainerHigh` = 92/17, `outline` = 50/60, …).

## Applying the skin

`Theme.refreshThemeColors` runs after accent colors are computed:

```java
currentColors = currentColorsNoAccent.clone();
accent.fillAccentColors(currentColorsNoAccent, currentColors);
applyMd3Colors();                       // rebuild overrides, fold them into currentColors
applyCalculatedTableColors(...);        // derived table/article colors follow MD3 bubbles
```

`applyMd3Colors()` builds a flat `int[colorsCount]` table and `Theme.getColor` starts with one array
read:

```java
final int md3Color = Md3Theme.overrideFor(key);
if (md3Color != 0) {
    return md3Color;
}
```

Consequences:

* **Off = stock.** The table is empty, `overrideFor` returns 0 on the first branch, nothing changes.
* **On = uniform.** Default themes, downloaded `.attheme` files and per-theme accents all go through
  the same table, so a custom theme cannot reintroduce a non-MD3 surface.
* Alpha of translucent keys (ripples, selection overlays, dividers, gradient overlays) is preserved.

## Key map policy

382 keys are mapped. Each entry is `name → role` with an alpha flag:

* surfaces: `windowBackgroundWhite → surface`, `actionBarDefault → surfaceContainer`,
  `graySection → surfaceContainerHigh`;
* bubbles: `chat_inBubble → surfaceContainerHigh`, `chat_outBubble → primaryContainer`,
  `chat_messageTextOut → onPrimaryContainer`;
* text: `chats_name → onSurface`, `chats_message → onSurfaceVariant`, `text_RedBold → error`;
* controls: `progressCircle → primary`, `switchTrackChecked → primary`,
  `divider → outlineVariant`;
* state layers (`listSelectorSDK21`, `dialogButtonSelector`, `chat_selectedBackground`, …) take the
  role color but keep the original alpha.

Unmapped keys keep their Telegram color on purpose: a feature that is not covered yet keeps a
native look instead of a random tone. Adding a key is one line in `Md3KeyMap`.

## Extending to shapes and typography

Shapes are the next stage: `BottomSheet` radius, `Cell` corner radii and message bubble geometry
are drawn from hard-coded `dp` constants in their widgets. The token side is ready — add an
`Md3ShapeScale` (extra-small 4 / small 8 / medium 12 / large 16 / extra-large 28 / full) and give
the widgets a branch on `Md3Theme.isEnabled()`. Typography already matches the MD3 baseline
(Roboto family, Roboto type scale).

## Acceptance criteria

1. Settings → Chat Settings shows a **Material Design 3** section with a switch.
2. With the switch on, surfaces, app bars, dialogs, sheets and controls use MD3 tonal colors
   derived from the current accent; outgoing bubbles are `primaryContainer`, incoming bubbles are
   `surfaceContainerHigh`.
3. Switching the accent or day/night mode regenerates the scheme without a restart.
4. With the switch off the UI is pixel-identical to the previous build and the override table is
   empty (no allocation, no lookup cost).
5. `./gradlew :TMessagesProj:testDebugUnitTest --tests "org.telegram.ui.md3.*"` is green.
