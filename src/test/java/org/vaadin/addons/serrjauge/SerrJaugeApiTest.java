package org.vaadin.addons.serrjauge;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.flow.shared.Registration;

/**
 * Contrat de l'API Java de SerrJauge (browserless — sans navigateur) :
 * valeurs par défaut, garde des bornes côté serveur, setters → état de
 * l'élément, couleurs → vars --sj-*, enregistrement du listener FullEvent.
 */
class SerrJaugeApiTest extends BrowserlessTest {

    @Test
    void defaultsOnFreshGauge() {
        SerrJauge g = new SerrJauge();
        assertEquals(0.0, g.getValue(), 1e-9);
        assertEquals(100.0, g.getMaxValue(), 1e-9);
        assertEquals("%", g.getSymbol());
        assertEquals(1, g.getWaveDirection());
        assertEquals(3000, g.getWaveDuration());
        assertEquals(2, g.getWaveCount());
        assertEquals(4.5, g.getWaveHeight(), 1e-9);
        assertTrue(g.isBubblesVisible());
        assertTrue(g.isBackWaveVisible());
        assertEquals(0, g.getDecimals());
        assertNull(g.getLogo());
        assertNull(g.getWaterTopColor());
        assertNull(g.getHaloColor());
    }

    @Test
    void valueIsClampedServerSide() {
        SerrJauge g = new SerrJauge(100, 30);
        assertEquals(30.0, g.getValue(), 1e-9);
        g.setValue(150);
        assertEquals(100.0, g.getValue(), 1e-9, "borne haute clampee cote serveur");
        g.setValue(-5);
        assertEquals(0.0, g.getValue(), 1e-9, "borne basse clampee cote serveur");
        g.setValue(42.5);
        assertEquals(42.5, g.getValue(), 1e-9);
    }

    @Test
    void constructorClampsInitialValue() {
        SerrJauge g = new SerrJauge(200, 999);
        assertEquals(200.0, g.getValue(), 1e-9);
        SerrJauge g2 = new SerrJauge(100, -7);
        assertEquals(0.0, g2.getValue(), 1e-9);
    }

    @Test
    void maxValueIsGuarded() {
        SerrJauge g = new SerrJauge();
        g.setMaxValue(-5);
        assertEquals(100.0, g.getMaxValue(), 1e-9, "max<=0 retombe sur le defaut");
        g.setMaxValue(250);
        assertEquals(250.0, g.getMaxValue(), 1e-9);
    }

    @Test
    void waveDurationIsClamped() {
        SerrJauge g = new SerrJauge();
        g.setWaveDuration(50);
        assertEquals(SerrJauge.MIN_WAVE_DURATION_MS, g.getWaveDuration());
        g.setWaveDuration(6000);
        assertEquals(6000, g.getWaveDuration());
    }

    @Test
    void decimalsAreClamped() {
        SerrJauge g = new SerrJauge();
        g.setDecimals(9);
        assertEquals(3, g.getDecimals());
        g.setDecimals(-1);
        assertEquals(0, g.getDecimals());
        g.setDecimals(2);
        assertEquals(2, g.getDecimals());
    }

    @Test
    void waveDirectionIsNormalized() {
        SerrJauge g = new SerrJauge();
        g.setWaveDirection(-5);
        assertEquals(-1, g.getWaveDirection());
        g.setWaveDirection(0);
        assertEquals(1, g.getWaveDirection());
        g.setWaveDirection(3);
        assertEquals(1, g.getWaveDirection());
    }

    @Test
    void symbolNullFallsBackToDefault() {
        SerrJauge g = new SerrJauge();
        g.setSymbol(null);
        assertEquals("%", g.getSymbol());
        g.setSymbol(" Go");
        assertEquals(" Go", g.getSymbol());
    }

    @Test
    void logoMapsToAttribute() {
        SerrJauge g = new SerrJauge();
        assertNull(g.getLogo());
        g.setLogo("https://example.com/logo.svg");
        assertEquals("https://example.com/logo.svg", g.getLogo());
        assertTrue(g.getElement().hasAttribute("logo-url"));
        g.setLogo(null);
        assertNull(g.getLogo());
        assertFalse(g.getElement().hasAttribute("logo-url"));
        g.setLogo("   ");
        assertFalse(g.getElement().hasAttribute("logo-url"),
                "blanc = suppression");
    }

    @Test
    void settersReachElementState() {
        SerrJauge g = new SerrJauge();
        g.setValue(33);
        assertEquals(33.0, g.getElement().getProperty("value", 0.0), 1e-9);
        g.setBubblesVisible(false);
        assertEquals(Boolean.FALSE, g.getElement().getProperty("bubbles", true));
        g.setBackWaveVisible(false);
        assertEquals(Boolean.FALSE, g.getElement().getProperty("backWave", true));
        g.setDecimals(2);
        assertEquals(2, g.getElement().getProperty("decimals", 0));
        g.setWaveCount(3);
        assertEquals(3, g.getElement().getProperty("waveCount", 2));
        g.setWaveDirection(-1);
        assertEquals(-1, g.getElement().getProperty("waveDir", 1));
    }

    @Test
    void colorsMapToInlineVars() {
        SerrJauge g = new SerrJauge();
        g.setWaterTopColor("#8b5cf6");
        assertEquals("#8b5cf6", g.getWaterTopColor());
        assertEquals("#8b5cf6",
                g.getElement().getStyle().get("--sj-water-top"));
        g.setHaloColor("#fbbf24");
        assertEquals("#fbbf24", g.getElement().getStyle().get("--sj-halo"));
        g.setWaterTopColor(null);
        assertNull(g.getWaterTopColor(), "null retire la var");
        assertNull(g.getElement().getStyle().get("--sj-water-top"));
        g.setWaterTopColor("   ");
        assertNull(g.getElement().getStyle().get("--sj-water-top"),
                "blanc retire la var");
    }

    @Test
    void fullListenerRegistersAndRemoves() {
        // sous-classe locale : getListeners est protected dans Component
        class Probe extends SerrJauge {
            int fullListenerCount() {
                return getListeners(FullEvent.class).size();
            }
        }
        Probe g = new Probe();
        assertEquals(0, g.fullListenerCount());
        AtomicInteger fired = new AtomicInteger();
        Registration reg = g.addFullListener(e -> fired.incrementAndGet());
        assertEquals(1, g.fullListenerCount());
        reg.remove();
        assertEquals(0, g.fullListenerCount());
        assertEquals(0, fired.get(), "aucun evenement client en browserless");
    }
}
