package iscot.client;

import java.awt.BorderLayout;
import java.io.IOException;
import javax.swing.JFrame;
import javax.swing.JPanel;
import iscot.client.gui.SensorControl;
import iscot.enums.Areas;
import iscot.enums.Type;


import iscot.events.RegistrationEvent;
import iscot.events.GroundMoistureSensorEvent;

public class GroundMoistureSensor {

    /**
     *
     * @param server address and port
     * @param roomName: string
     * @throws IOException
     * @throws UnknownHostException
     * @throws NumberFormatException
     * @throws InterruptedException
     */
    public static void main(String[] args) throws NumberFormatException, InterruptedException {
        if(args.length!=3) {
            System.err.println("Invalid arguments!");
        } else {
            String host = args[0];
            int port = Integer.parseInt(args[1]);
            Areas area = Areas.valueOf(args[2]);
            try {
                ServerConnection c = new ServerConnection(host, port, area, Type.SENSOR);
                final String deviceId = c.getDeviceId();
                System.out.println("[Sensor] Registado com id:" + deviceId);


                JFrame janela = new JFrame("Humidade no solo em " + area);
                janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);


                // Criar os componentes gráficos
                JPanel painel = new JPanel();
                painel.setLayout(new BorderLayout());
                SensorControl sensorControl = new SensorControl("☀", "Humidade no Solo - " + area, "%",
                        0, 100, 1, 50,
                        valor -> {
                            try {
                                GroundMoistureSensorEvent event = new GroundMoistureSensorEvent(area, deviceId, valor);
                                c.send(event);
                                System.out.println("Evento enviado" + event);
                            } catch (IOException e) {
                                System.err.println("[Erro] Falha ao enviar evento pelo socket: " + e.getMessage());
                            }
                        });
                painel.add(sensorControl, BorderLayout.CENTER);
                janela.setContentPane(painel);
                janela.setLocation(600, 400);
                janela.setMinimumSize(janela.getSize());
                janela.pack();
                janela.setVisible(true);
            }catch (IOException |ClassNotFoundException e){
                System.err.println("[Erro crítico] Não foi possível ligar/registar ao servidor: " + e.getMessage());
            }
        }
    }
}
