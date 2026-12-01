package iscot.client.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

/**
 * Painel com o histórico das ações tomadas por um atuador desde que foi ligado.
 * Cada entrada tem o formato "Ação - HH:MM:SS".
 */
public class ActionHistory extends JPanel {

    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final DefaultListModel<String> acoes = new DefaultListModel<>();
    private final JList<String> lista = new JList<>(acoes);

    public ActionHistory() {
        super(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Histórico de ações"));
        JScrollPane scroll = new JScrollPane(lista);
        scroll.setPreferredSize(new Dimension(300, 140));
        add(scroll, BorderLayout.CENTER);
    }

    /**
     * Acrescenta uma ação ao histórico com a hora atual.
     * Pode ser chamado a partir de qualquer thread: a alteração à GUI é feita na thread do Swing.
     *
     * @param acao descrição da ação (ex.: "Lâmpada desligada")
     */
    public void registar(String acao) {
        String entrada = acao + " - " + LocalTime.now().format(FORMATO_HORA);
        SwingUtilities.invokeLater(() -> {
            acoes.addElement(entrada);
            lista.ensureIndexIsVisible(acoes.size() - 1);
        });
    }
}