package iscot.client;

import iscot.events.AreaLightingOrderEvent;
import iscot.events.HighLevelOrderEvent;
import iscot.events.LightSensorEvent;
import iscot.events.SensorEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Decisor de iluminação: acende as luzes da área quando há pouca luz
 * e apaga-as quando volta a haver luz suficiente.
 */
public class LightDecider extends Decider {

    private static final double LIMIAR_ACENDER = 30;   // lux: abaixo disto acende
    private static final double LIMIAR_APAGAR = 60;    // lux: acima disto apaga

    private boolean luzesLigadas = false;

    @Override
    protected List<HighLevelOrderEvent> decide(SensorEvent reading) {
        List<HighLevelOrderEvent> orders = new ArrayList<>();

        if (!(reading instanceof LightSensorEvent)) {
            return orders;
        }
        double luz = reading.getReading();

        if (luz < LIMIAR_ACENDER && !luzesLigadas) {
            luzesLigadas = true;
            orders.add(new AreaLightingOrderEvent(getArea(), getDeviceId(), true));
        } else if (luz > LIMIAR_APAGAR && luzesLigadas) {
            luzesLigadas = false;
            orders.add(new AreaLightingOrderEvent(getArea(), getDeviceId(), false));
        }

        return orders;
    }

    public static void main(String[] args) {
        new LightDecider().start(args);
    }
}
