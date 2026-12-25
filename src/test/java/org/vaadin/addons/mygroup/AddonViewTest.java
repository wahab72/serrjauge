package org.vaadin.addons.mygroup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.vaadin.addons.serrjauge.SerrJauge;

import com.vaadin.browserless.BrowserlessTest;
import com.vaadin.flow.component.button.Button;

/**
 * Pilotage de la vue démo (browserless) : les contrôles de la vitrine
 * conduisent réellement l'API Java du composant — même chemin que
 * l'utilisateur.
 */
class AddonViewTest extends BrowserlessTest {

    @Test
    void demoMountsGaugeAtInitialValue() {
        AddonView view = navigate(AddonView.class);
        assertEquals(30.0, view.gauge.getValue(), 1e-9);
        assertTrue(view.cbBubbles.getValue());
        assertFalse(view.cbRtl.getValue());
        assertEquals("Teal SerrJauge", view.palette.getValue());
    }

    @Test
    void presetButtonDrivesGaugeTo100() {
        AddonView view = navigate(AddonView.class);
        test($(Button.class).withTextContaining("100 %").first()).click();
        assertEquals(100.0, view.gauge.getValue(), 1e-9);
    }

    @Test
    void sliderDrivesGauge() {
        AddonView view = navigate(AddonView.class);
        view.slider.setValue(75);
        assertEquals(75.0, view.gauge.getValue(), 1e-9);
    }

    @Test
    void checkboxesDriveToggles() {
        AddonView view = navigate(AddonView.class);
        view.cbBubbles.setValue(false);
        assertFalse(view.gauge.isBubblesVisible());
        view.cbBack.setValue(false);
        assertFalse(view.gauge.isBackWaveVisible());
        view.cbRtl.setValue(true);
        assertEquals(-1, view.gauge.getWaveDirection());
    }

    @Test
    void paletteAppliesAndResetsColors() {
        AddonView view = navigate(AddonView.class);
        view.palette.setValue("Violet");
        assertEquals("#8b5cf6", view.gauge.getWaterTopColor());
        assertEquals("#fbbf24", view.gauge.getHaloColor());
        view.palette.setValue("Teal SerrJauge");
        assertNull(view.gauge.getWaterTopColor(), "palette defaut = vars retirees");
        assertNull(view.gauge.getHaloColor());
    }
}
