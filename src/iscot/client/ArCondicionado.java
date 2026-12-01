package iscot.client;

import java.awt.BorderLayout;
import java.io.IOException;

import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.gui.ACIcon;
import iscot.client.gui.ActionHistory;
import iscot.enums.AirConditioningMode;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.AreaTemperatureOrderEvent;
import iscot.events.AreaVentilationOrderEvent;
import iscot.events.ConsumptionAck;

public class ArCondicionado {

    /**
     * Atuador de ar condicionado. Liga-se ao servidor, regista-se como ACTUATOR e reage a:
     *  - AreaTemperatureOrderEvent: muda para o modo pedido (aquecimento, frio, desligado...);
     *  - AreaVentilationOrderEvent: passa a ventilação, mas só se não estiver a aquecer ou a arrefecer.
     *
     * @param args IP do servidor, porto e área (ex.: localhost 8080 Kitchen)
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
            System.out.println("[ArCondicionado] Registado com id " + deviceId);

            JFrame janela = new JFrame("AC em " + area + " (" + deviceId + ")");
            janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            // Criar os componentes gráficos
            JPanel painel = new JPanel();
            painel.setLayout(new BorderLayout());
            ACIcon ac = new ACIcon();
            painel.add(ac, BorderLayout.CENTER);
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

                if (recebido instanceof AreaTemperatureOrderEvent) {
                    AreaTemperatureOrderEvent ordem = (AreaTemperatureOrderEvent) recebido;
                    ac.setModo(ordem.getMode());
                    System.out.println("[ArCondicionado " + deviceId + "] Modo " + ordem.getMode());
                    historico.registar(ordem.getMode() == AirConditioningMode.Desligado ? "AC desligado" : "AC em modo " + ordem.getMode());

                } else if (recebido instanceof AreaVentilationOrderEvent) {
                    AreaVentilationOrderEvent ordem = (AreaVentilationOrderEvent) recebido;
                    AirConditioningMode atual = ac.getModo();
                    boolean emClimatizacao = atual == AirConditioningMode.Aquecimento
                            || atual == AirConditioningMode.Frio;

                    if (emClimatizacao) {
                        // Regra do enunciado: não interrompe aquecimento/arrefecimento para ventilar
                        System.out.println("[ArCondicionado " + deviceId + "] Ordem de ventilação ignorada (está em " + atual + ")");
                    } else if (ordem.isTurnOn()) {
                        ac.setModo(AirConditioningMode.Ventilação);
                        System.out.println("[ArCondicionado " + deviceId + "] Modo Ventilação");
                        historico.registar("AC em modo Ventilação");
                    } else if (atual == AirConditioningMode.Ventilação) {
                        ac.setModo(AirConditioningMode.Desligado);
                        System.out.println("[ArCondicionado " + deviceId + "] Ventilação desligada");
                        historico.registar("AC desligado (fim da ventilação)");
                    }
                }
                // Outros tipos de ordem não são para este atuador: ignora, mas confirma na mesma

                conn.send(new ConsumptionAck());
            }

        } catch (IOException | ClassNotFoundException e) {
            System.err.println("[ArCondicionado] Ligação ao servidor terminada: " + e.getMessage());
        }
    }
}
