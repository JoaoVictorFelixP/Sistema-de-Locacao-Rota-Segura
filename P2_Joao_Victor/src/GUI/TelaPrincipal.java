package GUI;

import java.awt.EventQueue;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BoxLayout;
import javax.swing.JDesktopPane;
import javax.swing.JFrame;
import javax.swing.JInternalFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

public class TelaPrincipal extends JFrame {
    private static final long serialVersionUID = 1L;
    private JPanel contentPane;

    /**
     * Lançando a aplicação.
     */
    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    TelaPrincipal frame = new TelaPrincipal();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    /**
     * Criando o Frame em si.
     */
    public TelaPrincipal() {
        setTitle("Locadora Rota Segura - Sistema Operacional");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 850, 550);
        setLocationRelativeTo(null);

        JMenuBar menuBar = new JMenuBar();
        setJMenuBar(menuBar);

        JMenu mnCadastro = new JMenu("Cadastro");
        menuBar.add(mnCadastro);

        JMenuItem mntmCadCarro = new JMenuItem("Carro");
        mnCadastro.add(mntmCadCarro);

        JMenuItem mntmCadCliente = new JMenuItem("Cliente");
        mnCadastro.add(mntmCadCliente);

        JMenu mnListas = new JMenu("Listas");
        menuBar.add(mnListas);

        JMenuItem mntmListaCarro = new JMenuItem("Carro");
        mnListas.add(mntmListaCarro);

        JMenuItem mntmListaCliente = new JMenuItem("Cliente");
        mnListas.add(mntmListaCliente);

        JMenu mnLocacoes = new JMenu("Locações");
        menuBar.add(mnLocacoes);

        JMenuItem mntmNovaLocacao = new JMenuItem("Nova Locação");
        mnLocacoes.add(mntmNovaLocacao);

        JMenuItem mntmListaLocacoes = new JMenuItem("Consultar / Encerrar");
        mnLocacoes.add(mntmListaLocacoes);

        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(new BoxLayout(contentPane, BoxLayout.X_AXIS));

        JPanel panel = new JPanel();
        contentPane.add(panel);
        panel.setLayout(new GridLayout(1, 0, 0, 0));

        JDesktopPane desktopPane = new JDesktopPane();
        panel.add(desktopPane);

        mntmCadCarro.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JInternalFrame jif = new CadastroCarro();
                desktopPane.add(jif);
                jif.setVisible(true);
            }
        });

        mntmCadCliente.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JInternalFrame jif = new CadastroCliente();
                desktopPane.add(jif);
                jif.setVisible(true);
            }
        });

        mntmListaCarro.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JInternalFrame jifListaCarro = new ListaCarro();
                desktopPane.add(jifListaCarro);
                jifListaCarro.setVisible(true);
            }
        });

        mntmListaCliente.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JInternalFrame jifListaCliente = new ListaCliente();
                desktopPane.add(jifListaCliente);
                jifListaCliente.setVisible(true);
            }
        });

        mntmNovaLocacao.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JInternalFrame jifNovaLocacao = new CadastroLocacao();
                desktopPane.add(jifNovaLocacao);
                jifNovaLocacao.setVisible(true);
            }
        });

        mntmListaLocacoes.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JInternalFrame jifListaLocacoes = new ListaLocacao();
                desktopPane.add(jifListaLocacoes);
                jifListaLocacoes.setVisible(true);
            }
        });
    }
}