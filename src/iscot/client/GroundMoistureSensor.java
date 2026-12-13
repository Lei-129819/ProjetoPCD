package iscot.client;

import java.awt.BorderLayout;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.GroundMoistureSensorEvent;

public class GroundMoistureSensor {

    /**
     * Sensor de humidade do solo. Liga-se ao servidor, regista-se como SENSOR
     * e envia uma leitura sempre que o valor na GUI muda.
     *
     * @param args IP do servidor, porto e área (ex.: localhost 8080 Garden)
     */
    public static void main(String[] args) {
        if (args.length != 3) {
            System.err.println("Invalid arguments!");
            return;
        }

        String host = args[0];
        int port = Integer.parseInt(args[1]);
        Areas area = Areas.valueOf(args[2]);

        try {
            ServerConnection conn = new ServerConnection(host, port, area, Type.SENSOR);
            String deviceId = conn.getDeviceId();
            System.out.println("[GroundMoistureSensor] Registado com ID " + deviceId);

            JFrame janela = new JFrame("Humidade no solo em " + area + " (" + deviceId + ")");
            janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            // Criar os componentes gráficos
            JPanel painel = new JPanel();
            painel.setLayout(new BorderLayout());
            SensorControl sensorControl = new SensorControl("☀", "Humidade no Solo - " + area, "%",
                    0, 100, 1, 50,
                    valor -> {
                        try {
                            GroundMoistureSensorEvent event = new GroundMoistureSensorEvent(area, deviceId, valor);
                            conn.send(event);
                            System.out.println("[GroundMoistureSensor " + deviceId + "] Evento enviado: " + event);
                        } catch (IOException e) {
                            System.err.println("[GroundMoistureSensor " + deviceId + "] Falha ao enviar evento: " + e.getMessage());
                        }
                    });
            painel.add(sensorControl, BorderLayout.CENTER);
            janela.setContentPane(painel);
            janela.setLocation(600, 400);
            janela.setMinimumSize(janela.getSize());
            janela.pack();
            janela.setVisible(true);

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[GroundMoistureSensor] Não foi possível ligar/registar ao servidor: " + e.getMessage());
        }
    }
}
