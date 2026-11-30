package iscot.client;

import java.awt.BorderLayout;
import javax.swing.JFrame;
import javax.swing.JPanel;
import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.enums.Type;

import java.io.IOException;
import iscot.events.LightSensorEvent;

public class LightSensor {

    /**
     *
     * @param server    address and port
     * @param roomName: string
     * @throws IOException
     * @throws UnknownHostException
     * @throws NumberFormatException
     * @throws InterruptedException
     */
    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("Invalid arguments!");
            return;
        } else {
            String host = args[0];
            int port = Integer.parseInt(args[1]);
            Areas area = Areas.valueOf(args[2]);
            try {
                ServerConnection c = new ServerConnection(host, port, area, Type.SENSOR);
                final String deviceId = c.getDeviceId();
                System.out.println("[LightSensor] Registado com id " + deviceId);

                JFrame janela = new JFrame("Luz em " + area + " (" + deviceId + ")");
                janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

                // Criar os componentes gráficos
                JPanel painel = new JPanel();
                painel.setLayout(new BorderLayout());
                SensorControl sensorControl = new SensorControl("☀", "Luz - " + area, "lux",
                        0, 100, 1, 50,
                        valor -> {
                            try {
                                LightSensorEvent event = new LightSensorEvent(area, deviceId, valor);
                                c.send(event);
                                System.out.println("[LightSensor] Evento enviado: " + event);
                            } catch (IOException e) {
                                System.err.println("[LightSensor] Falha ao enviar evento: " + e.getMessage());
                            }
                        });
                painel.add(sensorControl, BorderLayout.CENTER);
                janela.setContentPane(painel);
                janela.setLocation(600, 400);
                janela.setMinimumSize(janela.getSize());
                janela.pack();
                janela.setVisible(true);

            } catch (IOException | ClassNotFoundException e) {
                System.err.println("[LightSensor] Não foi possível ligar/registar ao servidor: " + e.getMessage());
            }
        }
    }
}