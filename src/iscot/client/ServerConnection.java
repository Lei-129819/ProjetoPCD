package iscot.client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.RegistrationEvent;
import iscot.events.RegistrationResponse;

public class ServerConnection {
    private final Socket socket;
    private final ObjectOutputStream out;
    private final ObjectInputStream in;
    private final String deviceId;

    public ServerConnection(String host, int port, Areas area, Type type) throws IOException, ClassNotFoundException {

        socket = new Socket(host, port);
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());

        out.writeObject(new RegistrationEvent(area, type));
        out.flush();

        RegistrationResponse resp = (RegistrationResponse) in.readObject();
        if (!resp.isAccepted()) {
            socket.close();
            throw new IOException("Registo recusado pelo servidor (tipo " + type + ")");
        }
        deviceId = resp.getDeviceId();
        }
    public String getDeviceId() { return deviceId; }

    public synchronized void send(Object o) throws IOException {
        out.writeObject(o);
        out.flush();
    }

    public Object receive() throws IOException, ClassNotFoundException {
        return in.readObject();
    }

    public void close() throws IOException { socket.close(); }
}
