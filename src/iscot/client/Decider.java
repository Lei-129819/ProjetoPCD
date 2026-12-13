package iscot.client;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.*;

import java.io.IOException;
import java.util.List;


public abstract class Decider {

    private Areas area;
    private String deviceId;

    protected Areas getArea() {
        return area;
    }

    protected String getDeviceId() {
        return deviceId;
    }

    protected abstract List<HighLevelOrderEvent> decide(SensorEvent reading);

    public void start(String[] args) {
        if (args.length != 3) {
            System.err.println("Invalid arguments!");
            return;
        }

        String host = args[0];
        int port = Integer.parseInt(args[1]);
        area = Areas.valueOf(args[2]);
        String nome = getClass().getSimpleName();

        ServerConnection c= null;

        try {
            c= new ServerConnection(host, port, area, Type.DECIDER);
            deviceId =c.getDeviceId();
            System.out.println("[" + nome + "] Registado com ID " + deviceId);

            while (true) {
                Object received = c.receive();

                if (received instanceof SensorEvent) {

                    List<HighLevelOrderEvent> orders = decide((SensorEvent) received);
                    for (HighLevelOrderEvent order : orders) {
                        c.send(order);
                        System.out.println("[" + nome + " " + deviceId + "] Ordem enviada: " + order);
                    }
                }

                c.send(new ConsumptionAck());
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[" + nome + "] Ligação ao servidor terminada: " + e.getMessage());
        }finally {
            if(c != null){
                try {
                    c.close();
                } catch (IOException ignored){

                }
            }
        }
    }
}
