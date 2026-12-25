package org.vaadin.addons.serrjauge;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.ComponentEvent;
import com.vaadin.flow.component.ComponentEventListener;
import com.vaadin.flow.component.DomEvent;
import com.vaadin.flow.component.EventData;
import com.vaadin.flow.component.HasSize;
import com.vaadin.flow.component.HasStyle;
import com.vaadin.flow.component.Tag;
import com.vaadin.flow.component.dependency.JsModule;
import com.vaadin.flow.shared.Registration;

/**
 * SerrJauge — an animated liquid gauge.
 *
 * <p>Zero JavaScript dependency, self-contained styles (shadow DOM), fully
 * recolorable from Java or from a theme stylesheet. Example:</p>
 *
 * <pre>{@code
 * SerrJauge gauge = new SerrJauge(100, 0);
 * gauge.setSymbol(" %");
 * gauge.setWaveDirection(-1);            // RTL
 * gauge.setWaterTopColor("#8b5cf6");     // recolor from Java
 * gauge.addFullListener(e -> Notification.show("Done: " + e.getValue()));
 * add(gauge);
 * gauge.setValue(42);
 * }</pre>
 *
 * <p>The gauge dispatches {@link FullEvent} exactly once each time the value
 * reaches {@link #getMaxValue() max}; the event re-arms when the value drops
 * below 95&nbsp;% of max.</p>
 *
 * <p>Colors are CSS custom properties set inline on the host element
 * ({@code --sj-*}); a theme stylesheet can override them, and every setter
 * here is sugar over those properties. The default palette is the SerrJauge
 * teal/orange identity.</p>
 *
 * @author Wahab (SERRWORKS)
 * @see SerrJauge#addFullListener(ComponentEventListener)
 */
@Tag("serr-jauge")
@JsModule("./serr-jauge.js")
public class SerrJauge extends Component implements HasSize, HasStyle {

    /** Default maximum value (matches the custom element default). */
    public static final double DEFAULT_MAX = 100;

    /** Minimum wave period in milliseconds (the engine enforces it too). */
    public static final int MIN_WAVE_DURATION_MS = 300;

    private static final String VAR_WATER_TOP = "--sj-water-top";
    private static final String VAR_WATER_MID = "--sj-water-mid";
    private static final String VAR_WATER_BOTTOM = "--sj-water-bottom";
    private static final String VAR_BACK = "--sj-back";
    private static final String VAR_BG = "--sj-bg";
    private static final String VAR_RING = "--sj-ring";
    private static final String VAR_HALO = "--sj-halo";
    private static final String VAR_TEXT = "--sj-text";
    private static final String VAR_TEXT_ON_WATER = "--sj-text-on-water";
    private static final String VAR_BUBBLE = "--sj-bubble";
    private static final String VAR_FONT = "--sj-font";

    /** Creates a gauge with {@link #DEFAULT_MAX} and value 0. */
    public SerrJauge() {
        this(DEFAULT_MAX);
    }

    /** Creates a gauge with the given maximum and value 0. */
    public SerrJauge(double maxValue) {
        this(maxValue, 0);
    }

    /**
     * Creates a gauge with the given maximum and initial value. The value is
     * clamped to {@code [0, maxValue]}.
     *
     * @param maxValue
     *            the value representing a full gauge, &gt; 0
     * @param value
     *            the initial value
     */
    public SerrJauge(double maxValue, double value) {
        setMaxValue(maxValue);
        setValue(value);
    }

    // ---------------------------------------------------------------- value

    /**
     * Sets the gauge value (clamped to {@code [0, max]} — the clamp is
     * applied server-side, so {@link #getValue()} always reports the value
     * the gauge actually displays). The visual level eases towards the
     * target; the counter follows the displayed level.
     *
     * @param value
     *            the target value
     */
    public void setValue(double value) {
        double max = getMaxValue();
        double clamped = Math.max(0, Math.min(max, value));
        getElement().setProperty("value", clamped);
    }

    /** Returns the current target value (already clamped by the engine). */
    public double getValue() {
        return getElement().getProperty("value", 0.0);
    }

    /**
     * Sets the value representing a full gauge.
     *
     * @param maxValue
     *            the full value, &gt; 0
     */
    public void setMaxValue(double maxValue) {
        getElement().setProperty("max", maxValue > 0 ? maxValue : DEFAULT_MAX);
    }

    /** Returns the value representing a full gauge. */
    public double getMaxValue() {
        return getElement().getProperty("max", DEFAULT_MAX);
    }

    // ---------------------------------------------------------------- look

    /**
     * Sets the suffix drawn after the counter (i18n: the component itself is
     * silent). {@code null} restores the default "%".
     *
     * @param symbol
     *            the counter suffix
     */
    public void setSymbol(String symbol) {
        getElement().setProperty("symbol", symbol == null ? "%" : symbol);
    }

    /** Returns the counter suffix (default "%"). */
    public String getSymbol() {
        return getElement().getProperty("symbol", "%");
    }

    /**
     * Sets the wave travel direction: {@code 1} left-to-right,
     * {@code -1} right-to-left (RTL).
     *
     * @param direction
     *            1 or -1
     */
    public void setWaveDirection(int direction) {
        getElement().setProperty("waveDir", direction < 0 ? -1 : 1);
    }

    /** Returns the wave direction (1 or -1). */
    public int getWaveDirection() {
        return getElement().getProperty("waveDir", 1) < 0 ? -1 : 1;
    }

    /**
     * Sets the wave period in milliseconds (clamped to
     * {@link #MIN_WAVE_DURATION_MS} minimum).
     *
     * @param milliseconds
     *            duration of one wave period
     */
    public void setWaveDuration(int milliseconds) {
        getElement().setProperty("waveMs",
                Math.max(MIN_WAVE_DURATION_MS, milliseconds));
    }

    /** Returns the wave period in milliseconds (default 3000). */
    public int getWaveDuration() {
        return getElement().getProperty("waveMs", 3000);
    }

    /** Sets the number of simultaneous waves across the diameter (≥ 1). */
    public void setWaveCount(int count) {
        getElement().setProperty("waveCount", Math.max(1, count));
    }

    /** Returns the number of simultaneous waves (default 2). */
    public int getWaveCount() {
        return getElement().getProperty("waveCount", 2);
    }

    /** Sets the wave amplitude in viewBox units (default 4.5). */
    public void setWaveHeight(double height) {
        getElement().setProperty("waveHeight", height);
    }

    /** Returns the wave amplitude (default 4.5). */
    public double getWaveHeight() {
        return getElement().getProperty("waveHeight", 4.5);
    }

    /** Shows or hides the rising bubbles. */
    public void setBubblesVisible(boolean visible) {
        getElement().setProperty("bubbles", visible);
    }

    /** Returns whether the bubbles are visible (default true). */
    public boolean isBubblesVisible() {
        return getElement().getProperty("bubbles", true);
    }

    /** Shows or hides the depth (back) wave. */
    public void setBackWaveVisible(boolean visible) {
        getElement().setProperty("backWave", visible);
    }

    /** Returns whether the back wave is visible (default true). */
    public boolean isBackWaveVisible() {
        return getElement().getProperty("backWave", true);
    }

    /**
     * Sets the number of decimals of the counter (0-3, default 0).
     *
     * @param decimals
     *            decimal places, clamped to 0-3
     */
    public void setDecimals(int decimals) {
        getElement().setProperty("decimals", Math.max(0, Math.min(3, decimals)));
    }

    /** Returns the counter decimals (default 0). */
    public int getDecimals() {
        return getElement().getProperty("decimals", 0);
    }

    /**
     * Sets the watermark image drawn inside the water (opacity 0.16). Pass
     * {@code null} to remove it — there is no watermark by default.
     *
     * @param logoUrl
     *            image URL, or null for none
     */
    public void setLogo(String logoUrl) {
        if (logoUrl == null || logoUrl.isBlank()) {
            getElement().removeAttribute("logo-url");
        } else {
            getElement().setAttribute("logo-url", logoUrl);
        }
    }

    /** Returns the watermark image URL, or null when there is none. */
    public String getLogo() {
        return getElement().getAttribute("logo-url");
    }

    // ---------------------------------------------------------------- colors

    /**
     * Sets the top color of the water gradient. {@code null} restores the
     * default (teal identity).
     *
     * @param cssColor
     *            any CSS color (e.g. "#8b5cf6")
     */
    public void setWaterTopColor(String cssColor) {
        setVar(VAR_WATER_TOP, cssColor);
    }

    /** Returns the top water color var, or null when unset. */
    public String getWaterTopColor() {
        return getVar(VAR_WATER_TOP);
    }

    /** Sets the middle color of the water gradient (null = default). */
    public void setWaterMidColor(String cssColor) {
        setVar(VAR_WATER_MID, cssColor);
    }

    /** Returns the middle water color var, or null when unset. */
    public String getWaterMidColor() {
        return getVar(VAR_WATER_MID);
    }

    /** Sets the bottom color of the water gradient (null = default). */
    public void setWaterBottomColor(String cssColor) {
        setVar(VAR_WATER_BOTTOM, cssColor);
    }

    /** Returns the bottom water color var, or null when unset. */
    public String getWaterBottomColor() {
        return getVar(VAR_WATER_BOTTOM);
    }

    /** Sets the back (depth) wave color (null = default). */
    public void setBackWaveColor(String cssColor) {
        setVar(VAR_BACK, cssColor);
    }

    /** Returns the back wave color var, or null when unset. */
    public String getBackWaveColor() {
        return getVar(VAR_BACK);
    }

    /** Sets the inner background color, above the water (null = default). */
    public void setInnerBackgroundColor(String cssColor) {
        setVar(VAR_BG, cssColor);
    }

    /** Returns the inner background color var, or null when unset. */
    public String getInnerBackgroundColor() {
        return getVar(VAR_BG);
    }

    /** Sets the outer ring color (null = default). */
    public void setRingColor(String cssColor) {
        setVar(VAR_RING, cssColor);
    }

    /** Returns the ring color var, or null when unset. */
    public String getRingColor() {
        return getVar(VAR_RING);
    }

    /** Sets the 100 % celebration halo color (null = default). */
    public void setHaloColor(String cssColor) {
        setVar(VAR_HALO, cssColor);
    }

    /** Returns the halo color var, or null when unset. */
    public String getHaloColor() {
        return getVar(VAR_HALO);
    }

    /** Sets the counter color for the dry part (null = default). */
    public void setTextColor(String cssColor) {
        setVar(VAR_TEXT, cssColor);
    }

    /** Returns the dry counter color var, or null when unset. */
    public String getTextColor() {
        return getVar(VAR_TEXT);
    }

    /** Sets the counter color for the underwater part (null = default). */
    public void setTextOnWaterColor(String cssColor) {
        setVar(VAR_TEXT_ON_WATER, cssColor);
    }

    /** Returns the underwater counter color var, or null when unset. */
    public String getTextOnWaterColor() {
        return getVar(VAR_TEXT_ON_WATER);
    }

    /** Sets the bubbles color (null = default). */
    public void setBubbleColor(String cssColor) {
        setVar(VAR_BUBBLE, cssColor);
    }

    /** Returns the bubbles color var, or null when unset. */
    public String getBubbleColor() {
        return getVar(VAR_BUBBLE);
    }

    /**
     * Sets the counter font family (null = inherit from the page).
     *
     * @param fontFamily
     *            a CSS font family value
     */
    public void setFont(String fontFamily) {
        setVar(VAR_FONT, fontFamily);
    }

    /** Returns the counter font var, or null when unset. */
    public String getFont() {
        return getVar(VAR_FONT);
    }

    // ---------------------------------------------------------------- events

    /**
     * Adds a listener invoked exactly once each time the value reaches max
     * (re-armed below 95 % of max). The event originates from the client
     * element.
     *
     * @param listener
     *            the listener to add
     * @return a registration handle to remove the listener
     */
    public Registration addFullListener(
            ComponentEventListener<FullEvent> listener) {
        return addListener(FullEvent.class, listener);
    }

    /**
     * Fired when the gauge reaches its maximum value.
     */
    @DomEvent("sj-full")
    public static class FullEvent extends ComponentEvent<SerrJauge> {

        private final double value;

        /**
         * Creates a full event.
         *
         * @param source
         *            the gauge that reached its maximum
         * @param fromClient
         *            whether the event originated client-side (always true
         *            here)
         * @param value
         *            the value the gauge reached
         */
        public FullEvent(SerrJauge source, boolean fromClient,
                @EventData("event.detail.value") double value) {
            super(source, fromClient);
            this.value = value;
        }

        /** Returns the value the gauge reached (its maximum). */
        public double getValue() {
            return value;
        }
    }

    // ---------------------------------------------------------------- private

    private void setVar(String name, String value) {
        if (value == null || value.isBlank()) {
            getElement().getStyle().remove(name);
        } else {
            getElement().getStyle().set(name, value);
        }
    }

    private String getVar(String name) {
        return getElement().getStyle().get(name);
    }
}
