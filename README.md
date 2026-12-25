# SerrJauge — liquid gauge for Vaadin

An animated liquid gauge for Vaadin Flow: the value rises as water, with live
waves, rising bubbles and a celebration halo at 100 %. **Zero JavaScript
dependency** (no Lit, no chart library — one vanilla ES module, ~16 KB),
self-contained styles in a shadow DOM, fully recolorable from Java or from
CSS.

![SerrJauge demo](docs/screenshot.png)

## Highlights

- **Drop-in from Java** — `new SerrJauge(100, 0)`, `add(gauge)`,
  `gauge.setValue(42)`. No client code to write.
- **Zero dependency** — one vanilla custom element (`<serr-jauge>`), no npm
  packages, nothing bundled from your app.
- **Self-contained styling** — shadow DOM + its own stylesheet; nothing
  expected from the host page, and it works under any theme.
- **Recolorable two ways** — Java color setters (sugar) or the
  `--sj-*` CSS custom properties (for themers). Defaults ship the SerrJauge
  teal/orange identity.
- **i18n aware** — mute component; the counter suffix and the wave direction
  (`RTL` support) are injected.
- **`prefers-reduced-motion`** — waves frozen, bubbles off, instant level,
  static halo: an honest reduced experience.
- **Server-side value clamping and a `FullEvent`** fired exactly once per
  fill, re-armed below 95 %.
- Tested: 17 browserless JUnit tests + E2E browser proofs (see
  [Quality](#quality)).

## Quick start

> Requires Vaadin 25.x (tested with 25.3.5) and Java 21+.

```xml
<dependency>
    <groupId>org.vaadin.addons.serrjauge</groupId>
    <artifactId>serrjauge</artifactId>
    <version>1.0.0</version>
</dependency>
```

If the add-on is consumed from the Vaadin Directory repository, also declare:

```xml
<repository>
    <id>vaadin-addons</id>
    <url>https://maven.vaadin.com/vaadin-addons</url>
</repository>
```

```java
SerrJauge gauge = new SerrJauge(100, 0);
gauge.setSymbol(" %");
gauge.addFullListener(e -> Notification.show("Done: " + e.getValue()));
add(gauge);

// ...later, as progress happens:
gauge.setValue(42.5);
```

## Java API

| Method | Default | Notes |
|---|---|---|
| `setValue(double)` / `getValue()` | `0` | Clamped to `[0, max]` server-side. The level eases visually (τ = 140 ms); the counter follows the displayed level. |
| `setMaxValue(double)` | `100` | Value representing a full gauge (≤ 0 falls back to 100). |
| `setSymbol(String)` | `"%"` | Counter suffix — i18n belongs to the app. |
| `setWaveDirection(int)` | `1` | `1` left-to-right, `-1` right-to-left (RTL). |
| `setWaveDuration(int)` | `3000` | One wave period in ms (min 300). |
| `setWaveCount(int)` | `2` | Simultaneous waves across the diameter (≥ 1). |
| `setWaveHeight(double)` | `4.5` | Wave amplitude (viewBox units). |
| `setBubblesVisible(boolean)` | `true` | Rising bubbles. |
| `setBackWaveVisible(boolean)` | `true` | Depth (back) wave. |
| `setDecimals(int)` | `0` | Counter decimals, clamped 0–3. |
| `setLogo(String)` | `null` | Optional watermark image in the water (16 % opacity). None by default. |
| Color setters (see below) | `null` | `setWaterTopColor`, `setWaterMidColor`, `setWaterBottomColor`, `setBackWaveColor`, `setInnerBackgroundColor`, `setRingColor`, `setHaloColor`, `setTextColor`, `setTextOnWaterColor`, `setBubbleColor`, `setFont` |
| `addFullListener(ComponentEventListener<FullEvent>)` | — | `FullEvent.getValue()` = the reached value; `fromClient` is always true. |

The component implements `HasSize` and `HasStyle` (`setWidth("300px")`,
`addClassName(...)`, …).

## Web component

The same features are available without Java, directly on the element:

```html
<script type="module" src="serr-jauge.js"></script>

<serr-jauge value="55" max="250" symbol=" Go" wave-dir="-1"
            decimals="1" wave-ms="2600"></serr-jauge>
```

Attributes: `value`, `max`, `symbol`, `wave-dir`, `wave-ms`, `wave-count`,
`wave-height`, `decimals`, `logo-url`, and `bubbles` / `back-wave` (`on` |
`off`, on by default). Equivalent JavaScript properties (reflected):
`value`, `max`, `symbol`, `waveDir`, `waveMs`, `waveCount`, `waveHeight`,
`decimals`, `logoUrl`, `bubbles`, `backWave`.

The element dispatches `sj-full` — a `CustomEvent` with
`detail: { value }` — once per fill, re-armed below 95 %.

## Colors — CSS custom properties

Every setter above is sugar over one inline custom property, so a theme
stylesheet can do the same:

| Property | Default |
|---|---|
| `--sj-water-top` / `--sj-water-mid` / `--sj-water-bottom` | `#1A6E86` / `#0B3D4E` / `#072A38` |
| `--sj-back` | `#4C8FA8` |
| `--sj-bg` | `#EAF2F5` |
| `--sj-ring` | `#0B3D4E` |
| `--sj-halo` | `#FF7900` |
| `--sj-text` | `#0B3D4E` |
| `--sj-text-on-water` | `#FFFFFF` |
| `--sj-bubble` | `#FFFFFF` |
| `--sj-font` | inherited |
| `--sj-size` | `min(280px, 70vw)` |

```css
serr-jauge { --sj-water-top: #8b5cf6; --sj-halo: #fbbf24; }
```

## Quality

- **17 browserless JUnit tests** (API contract: defaults, server-side
  clamping, guards, color vars, listener registration; demo-view driving)
  run in the build.
- **E2E browser proofs**: value round-trip (server → property → animation),
  `FullEvent` reaching the server, recoloring measured at the computed style,
  `prefers-reduced-motion` emulation, responsive 360 px without horizontal
  scroll, zero `requestAnimationFrame` surviving unmount.
- The rendering engine has run in production since November 2026.

**Browser support**: tested on Chromium-based browsers (Chrome/Edge).
Others: untested (contributions welcome).

## License

Apache License 2.0 — see [LICENSE](LICENSE).

Copyright 2026 Wahab (SERRWORKS)
