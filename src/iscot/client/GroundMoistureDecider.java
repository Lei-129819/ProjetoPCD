package iscot.client;

import iscot.events.AreaIrrigationOrderEvent;
import iscot.events.GroundMoistureSensorEvent;
import iscot.events.HighLevelOrderEvent;
import iscot.events.SensorEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Decisor de rega: liga a rega quando a terra está seca
 * e desliga-a quando a terra já está húmida o suficiente.
 */
public class GroundMoistureDecider extends Decider {

    private static final double LIMIAR_LIGAR = 30;      // %: abaixo disto a terra está seca
    private static final double LIMIAR_DESLIGAR = 60;   // %: acima disto já está regada

    private boolean regaLigada = false;

    @Override
    protected List<HighLevelOrderEvent> decide(SensorEvent reading) {
        List<HighLevelOrderEvent> orders = new ArrayList<>();

        if (!(reading instanceof GroundMoistureSensorEvent)) {
            return orders;
        }
        double humidadeSolo = reading.getReading();

        if (humidadeSolo < LIMIAR_LIGAR && !regaLigada) {
            regaLigada = true;
            orders.add(new AreaIrrigationOrderEvent(getArea(), getDeviceId(), true));
        } else if (humidadeSolo > LIMIAR_DESLIGAR && regaLigada) {
            regaLigada = false;
            orders.add(new AreaIrrigationOrderEvent(getArea(), getDeviceId(), false));
        }

        return orders;
    }

    public static void main(String[] args) {
        new GroundMoistureDecider().start(args);
    }
}

