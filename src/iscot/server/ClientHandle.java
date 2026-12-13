package iscot.server;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import iscot.enums.Areas;
import iscot.enums.TopicCategory;
import iscot.enums.Type;
import iscot.events.*;

public class ClientHandle implements Runnable {
    private Socket socket;
    private DeviceIdGenerator idGenerator;
    private Areas area;
    private String deviceId;
    private Type type;
    private Topics topics;

    public ClientHandle(Socket socket, DeviceIdGenerator idGenerator, Topics topics) {
        this.socket = socket;
        this.idGenerator = idGenerator;
        this.topics = topics;
    }

@Override
public void run() {
    try (ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(socket.getInputStream())) {

        Object firstMessage = in.readObject();

        if (firstMessage instanceof RegistrationEvent) {
            RegistrationEvent reg = (RegistrationEvent) firstMessage;
            this.area = reg.getArea();
            this.type = reg.getDeviceType();

            if (type==null || type== Type.DWC){
                System.err.println("[Servidor] Registo recusado: tipo inválido (" + type + ")");
                out.writeObject(new RegistrationResponse(false, null));
                out.flush();
                return;
            }

            this.deviceId = idGenerator.generate(type,area);
            out.writeObject(new RegistrationResponse(true,deviceId));
            out.flush();

            System.out.println("[Servidor] Dispositivo registado: " + deviceId + " | Tipo: " + type + " | Area: " + area);

        } else {
            System.err.println("[Servidor] Ligação recusada: o primeiro objeto não foi um RegistrationEvent");
            return;
        }

        switch (type){
            case SENSOR: handleSensor(in);
            break;
            case DECIDER: handleDecider(in,out);
            break;
            case ACTUATOR: handleActuator (in,out);
            break;
            default: break;
        }
    } catch (Exception e) {
        System.out.println("[Servidor] Ligação encerrada com " + (deviceId != null ? deviceId : socket.getRemoteSocketAddress()));
        }
    }

    private void handleSensor(ObjectInputStream in) throws IOException, ClassNotFoundException {
        Topic topic = topics.get(TopicCategory.SENSOR, area);
        while (true){
            Object received = in.readObject();

            if (received instanceof SensorEvent){
                SensorEvent event = (SensorEvent) received;
                topic.publish(event);
                System.out.println("[Servidor] Publicado em SENSOR/" + area + ": " + event);
            }else{
                System.err.println("[Servidor] Rejeitado: " + deviceId + " enviou um objeto inválido: " + received);
            }
        }

    }

    private void handleDecider(ObjectInputStream in, ObjectOutputStream out) throws IOException, ClassNotFoundException, InterruptedException {
        Topic topicGet = topics.get(TopicCategory.SENSOR, area);
        Topic topicPublish = topics.get(TopicCategory.HIGHLEVEL, area);

        long lastSeq = topicGet.subscribe();
        try {
            while (true) {
                Delivery d = topicGet.next(lastSeq);
                lastSeq = d.getSeq();
                out.writeObject(d.getEvent());
                out.flush();

                boolean done = false;
                while (!done) {
                    Object reply = in.readObject();

                    if (reply instanceof HighLevelOrderEvent) {
                        HighLevelOrderEvent order = (HighLevelOrderEvent) reply;
                        topicPublish.publish(order);
                        System.out.println("[Servidor] Publicado em HIGHLEVEL/" + area + ": " + order);
                    } else if (reply instanceof ConsumptionAck) {
                        d.getLatch().countdown();
                        done = true;
                    } else {
                        System.err.println("[Servidor] Rejeitado: " + deviceId + " enviou um objeto inválido: " + reply);
                    }
                }
            }
        }finally{
            topicGet.unsubscribe();
        }
    }

    private void handleActuator(ObjectInputStream in, ObjectOutputStream out) throws IOException, ClassNotFoundException, InterruptedException {
        Topic topicsGet = topics.get(TopicCategory.HIGHLEVEL, area);
        long lastSeq = topicsGet.subscribe();

        try {
            while (true) {
                Delivery d = topicsGet.next(lastSeq);
                lastSeq = d.getSeq();

                out.writeObject(d.getEvent());
                out.flush();

                boolean done = false;

                while (!done) {
                    Object reply = in.readObject();

                    if (reply instanceof ConsumptionAck) {
                        d.getLatch().countdown();
                        done = true;
                    } else {
                        System.err.println("[Servidor] Rejeitado: " + deviceId + " enviou um objeto inválido: " + reply);
                    }
                }
            }
        }finally {
            topicsGet.unsubscribe();
        }
    }
}
