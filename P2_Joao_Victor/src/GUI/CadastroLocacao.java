package GUI;

import java.awt.Color;
import java.awt.Component;
import java.awt.EventQueue;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedList;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDesktopPane;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.text.AbstractDocument;

import Model.Carro;
import Model.Cliente;
import Model.DAOCarro;
import Model.DAOCliente;
import Model.DAOLocacao;
import Model.Locacao;
import filtrosDeCampo.CampoSoNumeros;
import net.miginfocom.swing.MigLayout;

public class CadastroLocacao extends JInternalFrame {

    private static final long serialVersionUID = 1L;
    private JComboBox<Cliente> cbCliente;
    private JComboBox<Carro> cbCarro;
    private JTextField txtDias;
    private JLabel lblResumoValor;

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    CadastroLocacao frame = new CadastroLocacao();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private void carregarDados() {
        cbCliente.removeAllItems();
        LinkedList<Cliente> clientes = DAOCliente.buscarTodos();
        for (Cliente cl : clientes) {
            cbCliente.addItem(cl);
        }

        cbCarro.removeAllItems();
        LinkedList<Carro> carros = DAOCarro.buscarTodos();
        for (Carro c : carros) {
            if (!c.isOcupado()) {
                cbCarro.addItem(c);
            }
        }
    }

    private void atualizarPreviaValor() {
        Carro carroSel = (Carro) cbCarro.getSelectedItem();
        String diasStr = txtDias.getText().trim();
        if (carroSel == null || diasStr.isEmpty()) {
            lblResumoValor.setText("R$ 0,00");
            return;
        }
        try {
            int dias = Integer.parseInt(diasStr);
            if (dias <= 0) {
                lblResumoValor.setText("R$ 0,00");
                return;
            }
            double total = (carroSel.calcularDiaria() + carroSel.calcularSeguro() + carroSel.calcularManutencao()) * dias;
            lblResumoValor.setText(String.format("R$ %.2f (%s)", total, carroSel.getTipo()));
        } catch (NumberFormatException ex) {
            lblResumoValor.setText("R$ 0,00");
        }
    }

    public CadastroLocacao() {
        setTitle("Nova Locação");
        setIconifiable(true);
        setClosable(true);
        setBounds(100, 100, 480, 230);
        getContentPane().setLayout(new GridLayout(1, 0, 0, 0));

        JPanel panel = new JPanel();
        panel.setBackground(new Color(238, 238, 238));
        getContentPane().add(panel);
        panel.setLayout(new MigLayout("", "[][grow]", "[][][][][]"));

        JLabel lblCliente = new JLabel("Cliente:");
        panel.add(lblCliente, "cell 0 0,alignx trailing");

        cbCliente = new JComboBox<>();
        panel.add(cbCliente, "cell 1 0,growx");

        JLabel lblCarro = new JLabel("Veículo disponível:");
        panel.add(lblCarro, "cell 0 1,alignx trailing");

        cbCarro = new JComboBox<>();
        cbCarro.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                atualizarPreviaValor();
            }
        });
        panel.add(cbCarro, "cell 1 1,growx");

        JLabel lblDias = new JLabel("Dias:");
        panel.add(lblDias, "cell 0 2,alignx trailing");

        txtDias = new JTextField();
        txtDias.setText("1");
        txtDias.setColumns(10);
        AbstractDocument doc = (AbstractDocument) txtDias.getDocument();
        doc.setDocumentFilter(new CampoSoNumeros());
        txtDias.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                atualizarPreviaValor();
            }
        });
        panel.add(txtDias, "cell 1 2,growx");

        JLabel lblTotalTitulo = new JLabel("Valor estimado:");
        panel.add(lblTotalTitulo, "cell 0 3,alignx trailing");

        lblResumoValor = new JLabel("R$ 0,00");
        panel.add(lblResumoValor, "cell 1 3");

        JButton btnCalcular = new JButton("Calcular");
        btnCalcular.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                atualizarPreviaValor();
            }
        });
        panel.add(btnCalcular, "flowx,cell 1 4,alignx right");

        JButton btnSalvar = new JButton("Registrar Locação");
        btnSalvar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Cliente clienteSel = (Cliente) cbCliente.getSelectedItem();
                Carro carroSel = (Carro) cbCarro.getSelectedItem();
                String diasTexto = txtDias.getText().trim();

                if (clienteSel == null) {
                    JOptionPane.showMessageDialog(
                            CadastroLocacao.this,
                            "Cadastre ou selecione um cliente antes de abrir a locação.",
                            "Cliente obrigatório",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                if (carroSel == null) {
                    JOptionPane.showMessageDialog(
                            CadastroLocacao.this,
                            "Não há veículos disponíveis no momento.",
                            "Veículo indisponível",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                if (diasTexto.isEmpty()) {
                    JOptionPane.showMessageDialog(
                            CadastroLocacao.this,
                            "Informe a quantidade de dias da locação.",
                            "Dias obrigatórios",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                int dias;
                try {
                    dias = Integer.parseInt(diasTexto);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(
                            CadastroLocacao.this,
                            "Informe um número de dias válido.",
                            "Valor inválido",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                try {
                    Locacao loc = new Locacao(clienteSel, carroSel, dias);
                    DAOLocacao daoLoc = new DAOLocacao();

                    if (daoLoc.abrirLocacao(loc)) {
                        Component c = (Component) e.getSource();
                        JInternalFrame tCad = (JInternalFrame) SwingUtilities.getAncestorOfClass(
                                CadastroLocacao.class,
                                c
                        );
                        JDesktopPane jp = (JDesktopPane) SwingUtilities.getAncestorOfClass(
                                JDesktopPane.class,
                                c
                        );

                        JOptionPane.showMessageDialog(
                                tCad,
                                String.format("Locação #%d registrada! Total: R$ %.2f", loc.getID(), loc.getValorTotal())
                        );

                        if (jp != null) {
                            for (JInternalFrame jf : jp.getAllFrames()) {
                                if (jf instanceof ListaLocacao) {
                                    ((ListaLocacao) jf).atualizarLista();
                                } else if (jf instanceof ListaCarro) {
                                    ((ListaCarro) jf).atualizarLista();
                                }
                            }
                        }

                        if (tCad != null) {
                            tCad.dispose();
                        }
                    } else {
                        JOptionPane.showMessageDialog(
                                CadastroLocacao.this,
                                "Não foi possível registrar a locação. Verifique se o veículo está disponível.",
                                "Erro ao salvar",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(
                            CadastroLocacao.this,
                            ex.getMessage(),
                            "Validação",
                            JOptionPane.WARNING_MESSAGE
                    );
                }
            }
        });

        panel.add(btnSalvar, "cell 1 4,alignx right");

        carregarDados();
        atualizarPreviaValor();
    }
}