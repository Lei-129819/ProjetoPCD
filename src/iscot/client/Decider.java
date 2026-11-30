package iscot.client;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.*;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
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


        try (Socket socket = new Socket(host, port)) {
            ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream());
            out.writeObject(new RegistrationEvent(area, Type.DECIDER));
            out.flush();
            RegistrationResponse resp = (RegistrationResponse) in.readObject();
            if (!resp.isAccepted()) {
                System.err.println("[" + nome + "] Registo recusado pelo servidor.");
                return;
            }
            deviceId = resp.getDeviceId();
            System.out.println("[" + nome + "] Registado com ID " + deviceId);

            while (true) {
                Object received = in.readObject();

                if (received instanceof SensorEvent) {

                    List<HighLevelOrderEvent> orders = decide((SensorEvent) received);
                    for (HighLevelOrderEvent order : orders) {
                        out.writeObject(order);
                        System.out.println("[" + nome + "] Ordem enviada:" + order);
                    }
                }

                out.writeObject(new ConsumptionAck());
                out.flush();
            }
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[" + nome + "] Ligação terminada: " + e.getMessage());
        }
    }
}
