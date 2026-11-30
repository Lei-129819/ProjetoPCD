package iscot.client;

import iscot.events.AreaVentilationOrderEvent;
import iscot.events.HighLevelOrderEvent;
import iscot.events.HumiditySensorEvent;
import iscot.events.SensorEvent;

import java.util.ArrayList;
import java.util.List;

public class HumidityDecider extends Decider{

    private static final double Limiar_Ligar = 70;
    private static final double Limiar_Desligar =50;

    private boolean ventilaçãoLigada = false;

    @Override
    protected List<HighLevelOrderEvent> decide (SensorEvent reading){

        List <HighLevelOrderEvent> orders = new ArrayList<>();

        if(!(reading instanceof HumiditySensorEvent)){
            return orders;
        }
        double humidade= reading.getReading();

        if(humidade > Limiar_Ligar && !ventilaçãoLigada){
            ventilaçãoLigada=true;
            orders.add(new AreaVentilationOrderEvent(getArea(), getDeviceId(), true));
        } else if (humidade < Limiar_Desligar && ventilaçãoLigada){
            ventilaçãoLigada=false;
            orders.add(new AreaVentilationOrderEvent(getArea(),getDeviceId(), false));
        }

        return orders;
    }
    public static void main (String[] args){
        new HumidityDecider().start(args);
    }
}
