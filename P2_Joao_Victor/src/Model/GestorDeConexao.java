package Model;

import java.util.List;

import excecoes.ConfigNaoEncontradaExcecao;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class GestorDeConexao {

    private static GestorDeConexao conAtiva;
    private Connection con;

    private String driver;
    private String url;
    private String usuario;
    private String senha;

    private void loadConfigs(String caminho) throws ConfigNaoEncontradaExcecao{
        List<String> confs;
        try {
            Path filePath = Paths.get(caminho);
            confs = Files.readAllLines(filePath);
        } catch (IOException e) {
            confs = null;
        }
        if (confs != null) {
            if (confs.size() < 3) {
                throw new ConfigNaoEncontradaExcecao(
                        "Arquivo configs.txt deve conter pelo menos driver, url e usuário!"
                );
            }
            this.driver = confs.get(0).trim();
            this.url = confs.get(1).trim();
            this.usuario = confs.get(2).trim();
            this.senha = confs.size() >= 4 ? confs.get(3).trim() : "";
        } else {
            throw new ConfigNaoEncontradaExcecao(
                    "Arquivo de configuração não encontrado!"
            );
        }
    }

    private GestorDeConexao() {
        try {
            this.loadConfigs("configs.txt");
            Class.forName(this.driver);
            this.con = DriverManager.getConnection(
                    this.url,
                    this.usuario,
                    this.senha
            );
        } catch (ConfigNaoEncontradaExcecao ce) {
            System.err.println("Verifique se o arquivo está no path");
            ce.printStackTrace();
        } catch (ClassNotFoundException ce) {
            System.err.println("Não achou a classe!");
        } catch (SQLException se) {
            System.err.println("Erro com SQL!");
            se.printStackTrace();
        }
    }

    public static GestorDeConexao pegaGestor() {
        if (GestorDeConexao.conAtiva == null) {
            GestorDeConexao.conAtiva = new GestorDeConexao();
        }
        return GestorDeConexao.conAtiva;
    }

    public Connection getCon() {
        return this.con;
    }

}
