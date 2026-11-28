package GUI;

import java.awt.Color;
import java.awt.Component;
import java.awt.EventQueue;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JCheckBox;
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
import Model.DAOCarro;
import Model.Popular;
import Model.SUV;
import Model.Sedan;
import filtrosDeCampo.CampoSoNumeros;
import net.miginfocom.swing.MigLayout;

public class CadastroCarro extends JInternalFrame {

    private static final long serialVersionUID = 1L;
    private JComboBox<String> cbCategoria;
    private JComboBox<String> cbMarca;
    private JTextField txtModelo;
    private JTextField txtAno;
    private JTextField txtCor;
    private JCheckBox chckbxOcupado;
    private Carro carro;

    /**
     * Launch the application.
     */
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    CadastroCarro frame = new CadastroCarro();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    private Carro criarCarroPorCategoria(String categoria, String marca, String modelo, int ano, String cor, boolean ocupado) {
        return switch (categoria) {
            case "Sedan" -> new Sedan(marca, modelo, ano, cor, ocupado);
            case "SUV" -> new SUV(marca, modelo, ano, cor, ocupado);
            default -> new Popular(marca, modelo, ano, cor, ocupado);
        };
    }

    public CadastroCarro(int id) {
        this();
        this.carro = DAOCarro.buscarPorID(id);
        if (this.carro != null) {
            this.cbCategoria.setSelectedItem(this.carro.getTipo());
            this.cbMarca.setSelectedItem(this.carro.getMarca());
            this.txtModelo.setText(this.carro.getModelo());
            this.txtAno.setText(Integer.toString(this.carro.getAno()));
            this.txtCor.setText(this.carro.getCor());
            this.chckbxOcupado.setSelected(this.carro.isOcupado());
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Veículo não encontrado no banco de dados.",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    /**
     * Create the frame.
     */
    public CadastroCarro() {
        setTitle("Cadastro de Carro");
        setIconifiable(true);
        setClosable(true);
        setBounds(100, 100, 450, 260);
        getContentPane().setLayout(new GridLayout(1, 0, 0, 0));

        JPanel panel = new JPanel();
        panel.setBackground(new Color(238, 238, 238));
        getContentPane().add(panel);
        panel.setLayout(new MigLayout("", "[][grow]", "[][][][][][][]"));

        JLabel lblCategoria = new JLabel("Categoria:");
        panel.add(lblCategoria, "cell 0 0,alignx trailing");

        cbCategoria = new JComboBox<>();
        panel.add(cbCategoria, "cell 1 0,growx");
        cbCategoria.addItem("Popular");
        cbCategoria.addItem("Sedan");
        cbCategoria.addItem("SUV");

        JLabel lblMarca = new JLabel("Marca:");
        panel.add(lblMarca, "cell 0 1,alignx trailing");

        cbMarca = new JComboBox<>();
        cbMarca.setEditable(true);
        panel.add(cbMarca, "cell 1 1,growx");
        cbMarca.addItem("Toyota");
        cbMarca.addItem("Volkswagen");
        cbMarca.addItem("Chevrolet");
        cbMarca.addItem("Hyundai");
        cbMarca.addItem("Fiat");
        cbMarca.addItem("Honda");

        JLabel lblModelo = new JLabel("Modelo:");
        panel.add(lblModelo, "cell 0 2,alignx trailing");

        txtModelo = new JTextField();
        panel.add(txtModelo, "cell 1 2,growx");
        txtModelo.setColumns(10);

        JLabel lblAno = new JLabel("Ano:");
        panel.add(lblAno, "cell 0 3,alignx trailing");

        txtAno = new JTextField();
        panel.add(txtAno, "cell 1 3,growx");
        txtAno.setColumns(10);
        AbstractDocument doc = (AbstractDocument) txtAno.getDocument();
        doc.setDocumentFilter(new CampoSoNumeros());

        JLabel lblCor = new JLabel("Cor:");
        panel.add(lblCor, "cell 0 4,alignx trailing");

        txtCor = new JTextField();
        panel.add(txtCor, "cell 1 4,growx");
        txtCor.setColumns(10);

        JLabel lblOcupado = new JLabel("Ocupado?");
        panel.add(lblOcupado, "cell 0 5,alignx trailing");

        chckbxOcupado = new JCheckBox("Sim");
        panel.add(chckbxOcupado, "cell 1 5");

        JButton btnSalvar = new JButton("Salvar");
        btnSalvar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Object itemCategoria = cbCategoria.getSelectedItem();
                Object itemMarca = cbMarca.getSelectedItem();
                String categoria = (itemCategoria != null) ? itemCategoria.toString().trim() : "Popular";
                String marca = (itemMarca != null) ? itemMarca.toString().trim() : "";
                String modelo = txtModelo.getText().trim();
                String anoTexto = txtAno.getText().trim();
                String cor = txtCor.getText().trim();
                boolean ocupado = chckbxOcupado.isSelected();

                if (marca.isEmpty() || modelo.isEmpty() || anoTexto.isEmpty() || cor.isEmpty()) {
                    JOptionPane.showMessageDialog(
                            CadastroCarro.this,
                            "Preencha todos os campos obrigatórios (Categoria, Marca, Modelo, Ano e Cor).",
                            "Campos incompletos",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                int ano;
                try {
                    ano = Integer.parseInt(anoTexto);
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(
                            CadastroCarro.this,
                            "Informe um ano numérico válido.",
                            "Ano inválido",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                try {
                    int idExistente = (carro != null) ? carro.getID() : -1;
                    Carro novoOuAtualizado = criarCarroPorCategoria(categoria, marca, modelo, ano, cor, ocupado);
                    novoOuAtualizado.setID(idExistente);
                    carro = novoOuAtualizado;
                } catch (IllegalArgumentException ex) {
                    JOptionPane.showMessageDialog(
                            CadastroCarro.this,
                            ex.getMessage(),
                            "Validação de veículo",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                DAOCarro dc = new DAOCarro();
                if (dc.salvar(carro)) {
                    Component c = (Component) e.getSource();
                    JInternalFrame tCad = (JInternalFrame) SwingUtilities.getAncestorOfClass(
                            CadastroCarro.class,
                            c
                    );

                    JDesktopPane jp = (JDesktopPane) SwingUtilities.getAncestorOfClass(
                            JDesktopPane.class,
                            c
                    );

                    JOptionPane.showMessageDialog(tCad, "Salvo com sucesso!");

                    if (jp != null) {
                        JInternalFrame[] fs = jp.getAllFrames();
                        for (JInternalFrame jf : fs) {
                            if (jf instanceof ListaCarro) {
                                ((ListaCarro) jf).atualizarLista();
                            }
                        }
                    }

                    if (tCad != null) {
                        tCad.dispose();
                    }
                } else {
                    JOptionPane.showMessageDialog(
                            CadastroCarro.this,
                            "Erro ao salvar o veículo no banco de dados!",
                            "Erro",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });

        panel.add(btnSalvar, "cell 1 6,alignx right");
    }
}