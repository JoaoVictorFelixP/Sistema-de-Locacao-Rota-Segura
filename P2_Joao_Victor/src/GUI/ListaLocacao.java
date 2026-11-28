package GUI;

import java.awt.Component;
import java.awt.EventQueue;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedList;

import javax.swing.JButton;
import javax.swing.JDesktopPane;
import javax.swing.JInternalFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

import Model.DAOLocacao;
import Model.Locacao;
import net.miginfocom.swing.MigLayout;

public class ListaLocacao extends JInternalFrame {

    private static final long serialVersionUID = 1L;
    private JTable table;
    private LocacaoTableModel listaLocacoes;

    public void atualizarLista() {
        LinkedList<Locacao> locacoes = DAOLocacao.buscarTodos();
        this.listaLocacoes = new LocacaoTableModel(locacoes);
        table.setModel(listaLocacoes);
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    ListaLocacao frame = new ListaLocacao();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public ListaLocacao() {
        setTitle("Locações e Fechamento de Contrato");
        setClosable(true);
        setIconifiable(true);
        setBounds(100, 100, 760, 360);
        getContentPane().setLayout(new GridLayout(0, 1, 0, 0));

        JPanel panel = new JPanel();
        getContentPane().add(panel);
        panel.setLayout(new MigLayout("", "[grow]", "[grow][]"));

        JScrollPane scrollPane = new JScrollPane();
        panel.add(scrollPane, "cell 0 0,grow");

        table = new JTable();
        scrollPane.setViewportView(table);
        atualizarLista();

        JButton btnNovaLocacao = new JButton("Nova Locação");
        btnNovaLocacao.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Component c = (Component) e.getSource();
                JDesktopPane jdp = (JDesktopPane) SwingUtilities.getAncestorOfClass(
                        JDesktopPane.class,
                        c
                );
                JInternalFrame jif = new CadastroLocacao();
                if (jdp != null) {
                    jdp.add(jif);
                }
                jif.setVisible(true);
            }
        });
        panel.add(btnNovaLocacao, "flowx,cell 0 1");

        JButton btnRelatorio = new JButton("Ver Relatório");
        btnRelatorio.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int selLinha = table.getSelectedRow();
                if (selLinha == -1 || listaLocacoes == null) {
                    JOptionPane.showMessageDialog(
                            ListaLocacao.this,
                            "Selecione uma locação na tabela.",
                            "Aviso",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }
                Locacao loc = listaLocacoes.getLocacaoFromSelectedRow(selLinha);
                if (loc != null) {
                    JTextArea area = new JTextArea(loc.gerarRelatorioEncerramento());
                    area.setEditable(false);
                    JOptionPane.showMessageDialog(
                            ListaLocacao.this,
                            new JScrollPane(area),
                            "Resumo do Contrato",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                }
            }
        });
        panel.add(btnRelatorio, "cell 0 1,alignx right");

        JButton btnEncerrar = new JButton("Encerrar / Devolver");
        btnEncerrar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int selLinha = table.getSelectedRow();
                if (selLinha == -1 || listaLocacoes == null) {
                    JOptionPane.showMessageDialog(
                            ListaLocacao.this,
                            "Selecione uma locação para encerrar.",
                            "Aviso",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                Locacao loc = listaLocacoes.getLocacaoFromSelectedRow(selLinha);
                if (loc == null) {
                    return;
                }

                if (loc.isEncerrada()) {
                    JOptionPane.showMessageDialog(
                            ListaLocacao.this,
                            "Esta locação já foi encerrada.",
                            "Informação",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    return;
                }

                int opt = JOptionPane.showConfirmDialog(
                        ListaLocacao.this,
                        "Confirmar devolução do veículo e fechamento do contrato?",
                        "Fechamento de Contrato",
                        JOptionPane.YES_NO_OPTION
                );

                if (opt == JOptionPane.YES_OPTION) {
                    DAOLocacao daoLoc = new DAOLocacao();
                    if (daoLoc.encerrarLocacao(loc)) {
                        atualizarLista();

                        Component c = (Component) e.getSource();
                        JDesktopPane jp = (JDesktopPane) SwingUtilities.getAncestorOfClass(
                                JDesktopPane.class,
                                c
                        );
                        if (jp != null) {
                            for (JInternalFrame jf : jp.getAllFrames()) {
                                if (jf instanceof ListaCarro) {
                                    ((ListaCarro) jf).atualizarLista();
                                }
                            }
                        }

                        JTextArea area = new JTextArea(loc.gerarRelatorioEncerramento());
                        area.setEditable(false);
                        JOptionPane.showMessageDialog(
                                ListaLocacao.this,
                                new JScrollPane(area),
                                "Relatório de Encerramento",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    } else {
                        JOptionPane.showMessageDialog(
                                ListaLocacao.this,
                                "Erro ao encerrar a locação no banco de dados.",
                                "Erro",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            }
        });
        panel.add(btnEncerrar, "cell 0 1,alignx right");
    }
}