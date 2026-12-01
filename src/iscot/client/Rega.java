package iscot.client;

import java.awt.BorderLayout;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.gui.IrrigationIcon;
import iscot.client.gui.ActionHistory;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.AreaIrrigationOrderEvent;
import iscot.events.ConsumptionAck;


public class Rega {

    /**
     * Atuador de rega. Liga-se ao servidor, regista-se como ACTUATOR
     * e liga/desliga a rega conforme as ordens AreaIrrigationOrderEvent que recebe.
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
            ServerConnection conn = new ServerConnection(host, port, area, Type.ACTUATOR);
            String deviceId = conn.getDeviceId();
            System.out.println("[Rega] Registado com id " + deviceId);

            JFrame janela = new JFrame("Rega em " + area + " (" + deviceId + ")");
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            // Criar os componentes gráficos
            JPanel painel = new JPanel();
            painel.setLayout(new BorderLayout());
            IrrigationIcon rega = new IrrigationIcon();
            painel.add(rega, BorderLayout.CENTER);
            ActionHistory historico = new ActionHistory();
            painel.add(historico, BorderLayout.SOUTH);
            janela.setContentPane(painel);
            janela.setLocation(600, 400);
            janela.setMinimumSize(janela.getSize());
            janela.pack();
            janela.setVisible(true);

            // Ciclo de receção: o servidor envia um evento e espera pelo ack antes do próximo
            while (true) {
                Object recebido = conn.receive();

                if (recebido instanceof AreaIrrigationOrderEvent) {
                    AreaIrrigationOrderEvent ordem = (AreaIrrigationOrderEvent) recebido;
                    rega.setAtivo(ordem.isTurnOn());
                    System.out.println("[Rega " + deviceId + "] Rega " + (ordem.isTurnOn() ? "ligada" : "desligada"));
                    historico.registar(ordem.isTurnOn() ? "Rega ligada" : "Rega desligada");
                }
                // Outros tipos de ordem não são para este atuador: ignora, mas confirma na mesma

                conn.send(new ConsumptionAck());
            }

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[Rega] Ligação ao servidor terminada: " + e.getMessage());
        }
    }
}