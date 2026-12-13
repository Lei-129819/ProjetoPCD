package iscot.client;

import iscot.enums.AirConditioningMode;
import iscot.events.AreaTemperatureOrderEvent;
import iscot.events.HighLevelOrderEvent;
import iscot.events.SensorEvent;
import iscot.events.TemperatureSensorEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Decisor de temperatura: liga o AC a aquecer quando está frio, a arrefecer quando
 * está calor, e desliga-o quando a temperatura volta a uma zona confortável.
 */
public class TemperatureDecider extends Decider {

    private static final double LIMIAR_FRIO = 18;     // ºC: abaixo disto aquece
    private static final double LIMIAR_CALOR = 26;    // ºC: acima disto arrefece
    private static final double CONFORTO_MIN = 20;    // ºC: entre estes dois valores
    private static final double CONFORTO_MAX = 24;    //     desliga o AC

    private AirConditioningMode modoAtual = AirConditioningMode.Desligado;

    @Override
    protected List<HighLevelOrderEvent> decide(SensorEvent reading) {
        List<HighLevelOrderEvent> orders = new ArrayList<>();

        if (!(reading instanceof TemperatureSensorEvent)) {
            return orders;
        }
        double temperatura = reading.getReading();

        AirConditioningMode novoModo = modoAtual;
        if (temperatura < LIMIAR_FRIO) {
            novoModo = AirConditioningMode.Aquecimento;
        } else if (temperatura > LIMIAR_CALOR) {
            novoModo = AirConditioningMode.Frio;
        } else if ((temperatura >= CONFORTO_MIN && modoAtual.equals(AirConditioningMode.Aquecimento)) || temperatura <= CONFORTO_MAX && modoAtual.equals(AirConditioningMode.Frio) ) {
            novoModo = AirConditioningMode.Desligado;
        }

        // Só envia ordem se o modo mudar, para não repetir ordens iguais
        if (novoModo != modoAtual) {
            modoAtual = novoModo;
            orders.add(new AreaTemperatureOrderEvent(getArea(), getDeviceId(), novoModo));
        }

        return orders;
    }

    public static void main(String[] args) {
        new TemperatureDecider().start(args);
    }
}

