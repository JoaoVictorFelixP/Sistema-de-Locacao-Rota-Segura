package Model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;

public class DAOCliente extends DAO<Cliente> {

    private static Cliente mapearCliente(ResultSet rs) throws SQLException {
        Cliente cliente = new Cliente(
                rs.getString("nome"),
                rs.getString("cpf"),
                rs.getString("email")
        );
        cliente.setID(rs.getInt("id"));
        return cliente;
    }

    public static Cliente buscarPorID(int id) {
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        Cliente cliente = null;

        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT id, nome, cpf, email FROM cliente WHERE id = ?;"
        )) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    cliente = mapearCliente(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return cliente;
    }

    @Override
    public boolean salvar(Cliente obj) {
        if (obj == null) {
            return false;
        }

        GestorDeConexao cg = GestorDeConexao.pegaGestor();
        Connection cn = cg.getCon();
        boolean isNovo = (obj.getID() == -1);

        String sql = isNovo
                ? "INSERT INTO cliente (nome, cpf, email) VALUES (?, ?, ?);"
                : "UPDATE cliente SET nome = ?, cpf = ?, email = ? WHERE id = ?;";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, obj.getNome());
            ps.setString(2, obj.getCpf());
            ps.setString(3, obj.getEmail());

            if (!isNovo) {
                ps.setInt(4, obj.getID());
            }

            int linhasAfetadas = ps.executeUpdate();
            if (linhasAfetadas == 0) {
                return false;
            }

            if (isNovo) {
                int idSalvo = this.buscarID(obj);
                if (idSalvo != -1) {
                    obj.setID(idSalvo);
                }
            }
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public int buscarID(Cliente obj) {
        if (obj == null) {
            return -1;
        }

        GestorDeConexao gd = GestorDeConexao.pegaGestor();
        Connection cn = gd.getCon();

        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT id FROM cliente WHERE nome = ? AND cpf = ? AND email = ? ORDER BY id DESC;"
        )) {
            ps.setString(1, obj.getNome());
            ps.setString(2, obj.getCpf());
            ps.setString(3, obj.getEmail());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar ID do cliente no banco!");
            e.printStackTrace();
        }
        return -1;
    }

    @Override
    public boolean excluir(int id) {
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();

        try (PreparedStatement ps = cn.prepareStatement(
                "DELETE FROM cliente WHERE id = ?;"
        )) {
            ps.setInt(1, id);
            int linhasAfetadas = ps.executeUpdate();
            return linhasAfetadas > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static LinkedList<Cliente> buscarTodos() {
        LinkedList<Cliente> retCol = new LinkedList<>();
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();

        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT id, nome, cpf, email FROM cliente;"
        );
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                retCol.add(mapearCliente(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return retCol;
    }

    public static LinkedList<Cliente> buscarPorNome(String nome) {
        LinkedList<Cliente> retCol = new LinkedList<>();
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();

        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT id, nome, cpf, email FROM cliente WHERE nome LIKE ?;"
        )) {
            ps.setString(1, "%" + (nome != null ? nome : "") + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    retCol.add(mapearCliente(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return retCol;
    }
}