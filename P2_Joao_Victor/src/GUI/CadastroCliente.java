package GUI;

import java.awt.Color;
import java.awt.Component;
import java.awt.EventQueue;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JDesktopPane;
import javax.swing.JInternalFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

import Model.Cliente;
import Model.DAOCliente;
import net.miginfocom.swing.MigLayout;

public class CadastroCliente extends JInternalFrame {

    private static final long serialVersionUID = 1L;
    private JTextField txtNome;
    private JTextField txtCpf;
    private JTextField txtEmail;
    private Cliente cliente;

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    CadastroCliente frame = new CadastroCliente();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public CadastroCliente(int id) {
        this();
        this.cliente = DAOCliente.buscarPorID(id);
        if (this.cliente != null) {
            this.txtNome.setText(this.cliente.getNome());
            this.txtCpf.setText(this.cliente.getCpf());
            this.txtEmail.setText(this.cliente.getEmail());
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Cliente não encontrado no banco de dados.",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    public CadastroCliente() {
        setTitle("Cadastro de Cliente");
        setIconifiable(true);
        setClosable(true);
        setBounds(100, 100, 450, 200);
        getContentPane().setLayout(new GridLayout(1, 0, 0, 0));

        JPanel panel = new JPanel();
        panel.setBackground(new Color(238, 238, 238));
        getContentPane().add(panel);
        panel.setLayout(new MigLayout("", "[][grow]", "[][][][]"));

        JLabel lblNome = new JLabel("Nome:");
        panel.add(lblNome, "cell 0 0,alignx trailing");

        txtNome = new JTextField();
        panel.add(txtNome, "cell 1 0,growx");
        txtNome.setColumns(10);

        JLabel lblCpf = new JLabel("CPF:");
        panel.add(lblCpf, "cell 0 1,alignx trailing");

        txtCpf = new JTextField();
        panel.add(txtCpf, "cell 1 1,growx");
        txtCpf.setColumns(10);

        JLabel lblEmail = new JLabel("E-mail:");
        panel.add(lblEmail, "cell 0 2,alignx trailing");

        txtEmail = new JTextField();
        panel.add(txtEmail, "cell 1 2,growx");
        txtEmail.setColumns(10);

        JButton btnSalvar = new JButton("Salvar");
        btnSalvar.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String nome = txtNome.getText().trim();
                String cpf = txtCpf.getText().trim();
                String email = txtEmail.getText().trim();

                if (nome.isEmpty() || cpf.isEmpty() || email.isEmpty()) {
                    JOptionPane.showMessageDialog(
                            CadastroCliente.this,
                            "Preencha todos os campos obrigatórios (Nome, CPF e E-mail).",
                            "Campos incompletos",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                if (!email.contains("@") || !email.contains(".")) {
                    JOptionPane.showMessageDialog(
                            CadastroCliente.this,
                            "Informe um e-mail válido.",
                            "E-mail inválido",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }

                if (cliente == null) {
                    cliente = new Cliente(nome, cpf, email);
                } else {
                    cliente.setNome(nome);
                    cliente.setCpf(cpf);
                    cliente.setEmail(email);
                }

                DAOCliente dc = new DAOCliente();
                if (dc.salvar(cliente)) {
                    Component c = (Component) e.getSource();
                    JInternalFrame tCad = (JInternalFrame) SwingUtilities.getAncestorOfClass(
                            CadastroCliente.class,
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
                            if (jf instanceof ListaCliente) {
                                ((ListaCliente) jf).atualizarLista();
                            }
                        }
                    }

                    if (tCad != null) {
                        tCad.dispose();
                    }
                } else {
                    JOptionPane.showMessageDialog(
                            CadastroCliente.this,
                            "Erro ao salvar o cliente no banco de dados!",
                            "Erro",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        });

        panel.add(btnSalvar, "cell 1 3,alignx right");
    }
}