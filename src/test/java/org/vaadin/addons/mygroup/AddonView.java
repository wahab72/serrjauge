package org.vaadin.addons.mygroup;

import org.vaadin.addons.serrjauge.SerrJauge;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.router.Route;

/**
 * Vue de preuve L2 (développement — jamais empaquetée dans le JAR).
 * Montage Java, pilotage serveur, événement FullEvent round-trip.
 */
@Route("")
public class AddonView extends Div {

    public AddonView() {
        SerrJauge gauge = new SerrJauge(100, 30);
        gauge.setId("gauge");
        gauge.setWidth("280px");

        Span log = new Span("evenements: (aucun)");
        log.setId("log");
        gauge.addFullListener(e -> log.setText(
                "sj-full recu cote serveur ! value=" + e.getValue()
                        + " fromClient=" + e.isFromClient()));

        Button full = new Button("Serveur: setValue(100)",
                e -> gauge.setValue(100));
        full.setId("btnFull");
        Button half = new Button("Serveur: setValue(30)",
                e -> gauge.setValue(30));
        Button color = new Button("Serveur: setWaterTopColor(violet)",
                e -> {
                    gauge.setWaterTopColor("#8b5cf6");
                    gauge.setWaterMidColor("#6d28d9");
                    gauge.setWaterBottomColor("#4c1d95");
                    gauge.setHaloColor("#fbbf24");
                });
        color.setId("btnColor");
        Button rtl = new Button("Serveur: setWaveDirection(-1)",
                e -> gauge.setWaveDirection(-1));

        getStyle().set("display", "flex").set("flex-direction", "column")
                .set("align-items", "center").set("gap", "10px")
                .set("padding", "24px");
        log.getStyle().set("font-family", "monospace").set("color", "#1b4b5f");

        add(gauge, full, half, color, rtl, log);
    }
}
