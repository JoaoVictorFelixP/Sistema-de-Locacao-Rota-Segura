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
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import Model.Carro;
import Model.DAOCarro;
import net.miginfocom.swing.MigLayout;

public class ListaCarro extends JInternalFrame {

    private static final long serialVersionUID = 1L;
    private JTextField campoBusca;
    private JTable table;
    private CarroTableModel listaCarros;

    public void atualizarLista() {
        LinkedList<Carro> lc;

        if (campoBusca.getText().isBlank()) {
            lc = DAOCarro.buscarTodos();
        } else {
            lc = DAOCarro.buscarPorModelo(campoBusca.getText().trim());
        }

        this.listaCarros = new CarroTableModel(lc);
        table.setModel(listaCarros);
    }

    /**
     * Launch the application.
     */
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    ListaCarro frame = new ListaCarro();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Create the frame.
     */
    public ListaCarro() {
        setTitle("Listagem de Carros");
        setClosable(true);
        setIconifiable(true);
        setBounds(100, 100, 650, 320);
        getContentPane().setLayout(new GridLayout(0, 1, 0, 0));

        JPanel panel = new JPanel();
        getContentPane().add(panel);
        panel.setLayout(new MigLayout("", "[grow]", "[][grow][]"));

        campoBusca = new JTextField();
        panel.add(campoBusca, "flowx,cell 0 0,growx");
        campoBusca.setColumns(10);

        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                atualizarLista();
            }
        });
        panel.add(btnBuscar, "cell 0 0");

        JScrollPane scrollPane = new JScrollPane();
        panel.add(scrollPane, "cell 0 1,grow");

        table = new JTable();
        scrollPane.setViewportView(table);
        atualizarLista();

        JButton btnSalvar = new JButton("Cadastrar");
        btnSalvar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Component c = (Component) e.getSource();
                JDesktopPane jdp = (JDesktopPane) SwingUtilities.getAncestorOfClass(
                        JDesktopPane.class,
                        c
                );

                JInternalFrame jif = new CadastroCarro();
                if (jdp != null) {
                    jdp.add(jif);
                }
                jif.setVisible(true);
            }
        });
        panel.add(btnSalvar, "flowx,cell 0 2");

        JButton btnEditar = new JButton("Editar");
        btnEditar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int selLinha = table.getSelectedRow();
                if (selLinha == -1 || listaCarros == null) {
                    JOptionPane.showMessageDialog(
                            ListaCarro.this,
                            "Selecione um carro na tabela para editar.",
                            "Aviso",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                int idEditar = listaCarros.getIDFromSelectedRow(selLinha);
                Component c = (Component) e.getSource();
                JDesktopPane jdp = (JDesktopPane) SwingUtilities.getAncestorOfClass(
                        JDesktopPane.class,
                        c
                );

                JInternalFrame jif = new CadastroCarro(idEditar);
                if (jdp != null) {
                    jdp.add(jif);
                }
                jif.setVisible(true);
            }
        });
        panel.add(btnEditar, "cell 0 2,alignx right");

        JButton btnExcluir = new JButton("Excluir");
        btnExcluir.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                int selLinha = table.getSelectedRow();
                if (selLinha == -1 || listaCarros == null) {
                    JOptionPane.showMessageDialog(
                            ListaCarro.this,
                            "Selecione um carro na tabela para excluir.",
                            "Aviso",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                int opt = JOptionPane.showConfirmDialog(
                        ListaCarro.this,
                        "Deseja realmente excluir o registro?",
                        "Confirmar exclusão",
                        JOptionPane.YES_NO_OPTION
                );

                if (opt == JOptionPane.YES_OPTION) {
                    int idExcluir = listaCarros.getIDFromSelectedRow(selLinha);
                    DAOCarro dc = new DAOCarro();
                    if (dc.excluir(idExcluir)) {
                        JOptionPane.showMessageDialog(ListaCarro.this, "Excluído com sucesso!");
                        atualizarLista();
                    } else {
                        JOptionPane.showMessageDialog(
                                ListaCarro.this,
                                "Falha ao excluir o veículo!",
                                "Erro",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                }
            }
        });
        panel.add(btnExcluir, "cell 0 2,alignx right");
    }
}