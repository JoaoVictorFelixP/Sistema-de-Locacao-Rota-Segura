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

import Model.Cliente;
import Model.DAOCliente;
import net.miginfocom.swing.MigLayout;

public class ListaCliente extends JInternalFrame {

    private static final long serialVersionUID = 1L;
    private JTextField campoBusca;
    private JTable table;
    private ClienteTableModel listaClientes;

    public void atualizarLista() {
        LinkedList<Cliente> lc;

        if (campoBusca.getText().isBlank()) {
            lc = DAOCliente.buscarTodos();
        } else {
            lc = DAOCliente.buscarPorNome(campoBusca.getText().trim());
        }

        this.listaClientes = new ClienteTableModel(lc);
        table.setModel(listaClientes);
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    ListaCliente frame = new ListaCliente();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public ListaCliente() {
        setTitle("Listagem de Clientes");
        setClosable(true);
        setIconifiable(true);
        setBounds(100, 100, 600, 320);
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

                JInternalFrame jif = new CadastroCliente();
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
                if (selLinha == -1 || listaClientes == null) {
                    JOptionPane.showMessageDialog(
                            ListaCliente.this,
                            "Selecione um cliente na tabela para editar.",
                            "Aviso",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                int idEditar = listaClientes.getIDFromSelectedRow(selLinha);
                Component c = (Component) e.getSource();
                JDesktopPane jdp = (JDesktopPane) SwingUtilities.getAncestorOfClass(
                        JDesktopPane.class,
                        c
                );

                JInternalFrame jif = new CadastroCliente(idEditar);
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
                if (selLinha == -1 || listaClientes == null) {
                    JOptionPane.showMessageDialog(
                            ListaCliente.this,
                            "Selecione um cliente na tabela para excluir.",
                            "Aviso",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                int opt = JOptionPane.showConfirmDialog(
                        ListaCliente.this,
                        "Deseja realmente excluir o registro?",
                        "Confirmar exclusão",
                        JOptionPane.YES_NO_OPTION
                );

                if (opt == JOptionPane.YES_OPTION) {
                    int idExcluir = listaClientes.getIDFromSelectedRow(selLinha);
                    DAOCliente dc = new DAOCliente();
                    if (dc.excluir(idExcluir)) {
                        JOptionPane.showMessageDialog(ListaCliente.this, "Excluído com sucesso!");
                        atualizarLista();
                    } else {
                        JOptionPane.showMessageDialog(
                                ListaCliente.this,
                                "Falha ao excluir o cliente!",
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