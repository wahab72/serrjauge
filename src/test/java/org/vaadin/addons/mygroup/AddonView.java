package org.vaadin.addons.mygroup;

import org.vaadin.addons.serrjauge.SerrJauge;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Input;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.slider.IntegerSlider;
import com.vaadin.flow.component.textfield.IntegerField;

/**
 * Vue démo SerrJauge (développement — jamais empaquetée dans le JAR).
 * Vitrine de la future fiche annuaire : tous les contrôles pilotent l'API
 * Java du composant, uniquement des composants FREE.
 */
@Route("")
public class AddonView extends Div {

    // package-private : pilotage direct par les tests browserless
    SerrJauge gauge;
    IntegerSlider slider;
    Checkbox cbBubbles;
    Checkbox cbBack;
    Checkbox cbRtl;
    Select<String> palette;
    Span log;
    int fullCount = 0;

    public AddonView() {
        gauge = new SerrJauge(100, 30);
        gauge.setId("gauge");
        gauge.setWidth("280px");

        getStyle().set("min-height", "100vh").set("box-sizing", "border-box")
                .set("padding", "28px 20px").set("font-family",
                        "system-ui, -apple-system, 'Segoe UI', sans-serif")
                .set("background",
                        "linear-gradient(180deg, #f5f9fb 0%, #eaf1f5 100%)")
                .set("display", "flex").set("flex-direction", "column")
                .set("align-items", "center").set("gap", "18px");

        H1 title = new H1("SerrJauge");
        title.getStyle().set("margin", "0").set("font-size", "28px")
                .set("color", "#0b3d4e").set("font-weight", "800");
        Span subtitle = new Span(
                "Liquid gauge for Vaadin · zero JS dependency · --sj-* CSS vars");
        subtitle.getStyle().set("color", "#5b7180").set("font-size", "13.5px");
        Div header = new Div(title, subtitle);
        header.getStyle().set("display", "flex").set("flex-direction", "column")
                .set("align-items", "center").set("gap", "4px");

        // ---- carte scène
        log = new Span("événements sj-full : aucun pour l'instant");
        log.getStyle().set("font-family", "ui-monospace, monospace")
                .set("font-size", "12px").set("color", "#33606f");
        gauge.addFullListener(e -> {
            fullCount++;
            log.setText("événements sj-full : " + fullCount
                    + " — dernier value=" + e.getValue() + " (fromClient="
                    + e.isFromClient() + ")");
        });
        Div stage = card();
        stage.setId("stage");
        stage.getStyle().set("display", "flex").set("flex-direction", "column")
                .set("align-items", "center").set("gap", "14px");
        stage.add(gauge, log);

        // ---- carte contrôles
        Div controls = card();
        controls.setId("controls");
        controls.getStyle().set("display", "flex").set("flex-direction", "column")
                .set("gap", "12px").set("min-width", "300px").set("max-width",
                        "420px");

        slider = new IntegerSlider("Niveau", 0, 100);
        slider.setValue(30);
        slider.setWidth("260px");
        slider.addValueChangeListener(e -> gauge.setValue(e.getValue()));

        Div presets = new Div();
        presets.getStyle().set("display", "flex").set("gap", "8px");
        presets.add(preset("0 %", 0), preset("50 %", 50), preset("100 %", 100));

        cbBubbles = new Checkbox("Bulles", true);
        cbBubbles.addValueChangeListener(
                e -> gauge.setBubblesVisible(e.getValue()));
        cbBack = new Checkbox("Vague arrière", true);
        cbBack.addValueChangeListener(e -> gauge.setBackWaveVisible(e.getValue()));
        cbRtl = new Checkbox("Vagues RTL (arabe)");
        cbRtl.addValueChangeListener(
                e -> gauge.setWaveDirection(e.getValue() ? -1 : 1));
        Div checks = new Div(cbBubbles, cbBack, cbRtl);
        checks.getStyle().set("display", "flex").set("flex-wrap", "wrap")
                .set("gap", "10px 16px");

        IntegerField decimals = new IntegerField("Décimales");
        decimals.setValue(0);
        decimals.setMin(0);
        decimals.setMax(3);
        decimals.setWidth("90px");
        decimals.addValueChangeListener(e -> gauge.setDecimals(
                e.getValue() == null ? 0 : Math.max(0, Math.min(3, e.getValue()))));

        palette = new Select<>();
        palette.setLabel("Palette");
        palette.setItems("Teal SerrJauge", "Violet", "Océan", "Mono");
        palette.setValue("Teal SerrJauge");
        palette.addValueChangeListener(e -> applyPalette(e.getValue()));

        Div colorRow = new Div();
        colorRow.getStyle().set("display", "flex").set("align-items", "center")
                .set("gap", "10px");
        Span waterLabel = new Span("Eau");
        waterLabel.getStyle().set("font-size", "13px").set("color", "#5b7180");
        Input water = colorInput("#1A6E86", "Couleur de l'eau (haut)");
        water.getElement().addEventListener("input", e -> {
            String v = e.getEventData().path("element.value").asText(null);
            if (v != null) {
                gauge.setWaterTopColor(v);
            }
        }).addEventData("element.value").debounce(200);
        Span haloLabel = new Span("Halo");
        haloLabel.getStyle().set("font-size", "13px").set("color", "#5b7180");
        Input halo = colorInput("#FF7900", "Couleur du halo 100 %");
        halo.getElement().addEventListener("input", e -> {
            String v = e.getEventData().path("element.value").asText(null);
            if (v != null) {
                gauge.setHaloColor(v);
            }
        }).addEventData("element.value").debounce(200);
        colorRow.add(waterLabel, water, haloLabel, halo);

        controls.add(slider, presets, checks, decimals, palette, colorRow);

        HorizontalLayout row = new HorizontalLayout(stage, controls);
        row.setPadding(false);
        row.getStyle().set("flex-wrap", "wrap").set("justify-content", "center")
                .set("gap", "18px");
        add(header, row);
    }

    private Button preset(String label, double value) {
        Button b = new Button(label, e -> gauge.setValue(value));
        return b;
    }

    private Div card() {
        Div card = new Div();
        card.getStyle().set("background", "#ffffff").set("border-radius", "16px")
                .set("padding", "22px").set("box-shadow",
                        "0 6px 24px rgba(11, 61, 78, 0.10)");
        return card;
    }

    private Input colorInput(String initialColor, String title) {
        Input input = new Input();
        input.getElement().setAttribute("type", "color");
        input.getElement().setAttribute("value", initialColor);
        input.getElement().setAttribute("title", title);
        input.getStyle().set("width", "44px").set("height", "30px")
                .set("border", "1px solid #cfd9df").set("border-radius", "6px")
                .set("padding", "2px").set("background", "#ffffff")
                .set("cursor", "pointer");
        return input;
    }

    private void applyPalette(String name) {
        if (name == null) {
            return;
        }
        if ("Teal SerrJauge".equals(name)) {
            gauge.setWaterTopColor(null);
            gauge.setWaterMidColor(null);
            gauge.setWaterBottomColor(null);
            gauge.setBackWaveColor(null);
            gauge.setInnerBackgroundColor(null);
            gauge.setRingColor(null);
            gauge.setHaloColor(null);
            gauge.setTextColor(null);
            gauge.setTextOnWaterColor(null);
            gauge.setBubbleColor(null);
        } else if ("Violet".equals(name)) {
            gauge.setWaterTopColor("#8b5cf6");
            gauge.setWaterMidColor("#6d28d9");
            gauge.setWaterBottomColor("#4c1d95");
            gauge.setBackWaveColor("#a78bfa");
            gauge.setInnerBackgroundColor("#1c1530");
            gauge.setRingColor("#6d28d9");
            gauge.setHaloColor("#fbbf24");
            gauge.setTextColor("#e9d5ff");
            gauge.setTextOnWaterColor("#ffffff");
            gauge.setBubbleColor("#ede9fe");
        } else if ("Océan".equals(name)) {
            gauge.setWaterTopColor("#0ea5e9");
            gauge.setWaterMidColor("#0369a1");
            gauge.setWaterBottomColor("#075985");
            gauge.setBackWaveColor("#7dd3fc");
            gauge.setInnerBackgroundColor("#e0f2fe");
            gauge.setRingColor("#0369a1");
            gauge.setHaloColor("#f97316");
            gauge.setTextColor("#0c4a6e");
            gauge.setTextOnWaterColor("#ffffff");
            gauge.setBubbleColor("#e0f2fe");
        } else if ("Mono".equals(name)) {
            gauge.setWaterTopColor("#9ca3af");
            gauge.setWaterMidColor("#6b7280");
            gauge.setWaterBottomColor("#4b5563");
            gauge.setBackWaveColor("#d1d5db");
            gauge.setInnerBackgroundColor("#f3f4f6");
            gauge.setRingColor("#4b5563");
            gauge.setHaloColor("#111827");
            gauge.setTextColor("#374151");
            gauge.setTextOnWaterColor("#ffffff");
            gauge.setBubbleColor("#f9fafb");
        }
    }
}
