package Model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;

public class DAOCarro extends DAO<Carro> {

    private static Carro criarInstanciaPorTipo(String tipo, String marca, String modelo, int ano, String cor, boolean ocupado) {
        String tipoNormalizado = (tipo != null) ? tipo.trim() : "Carro";
        return switch (tipoNormalizado) {
            case "Popular" -> new Popular(marca, modelo, ano, cor, ocupado);
            case "Sedan" -> new Sedan(marca, modelo, ano, cor, ocupado);
            case "SUV" -> new SUV(marca, modelo, ano, cor, ocupado);
            default -> new Carro(marca, modelo, ano, cor, ocupado);
        };
    }

    private static Carro mapearCarro(ResultSet rs) throws SQLException {
        Carro carro = criarInstanciaPorTipo(
                rs.getString("tipo"),
                rs.getString("marca"),
                rs.getString("modelo"),
                rs.getInt("ano"),
                rs.getString("cor"),
                rs.getBoolean("ocupado")
        );
        carro.setID(rs.getInt("id"));
        return carro;
    }

    public static Carro buscarPorID(int id) {
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        Carro carro = null;

        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT id, tipo, marca, modelo, ano, cor, ocupado FROM carro WHERE id = ?;"
        )) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    carro = mapearCarro(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return carro;
    }

    @Override
    public boolean salvar(Carro obj) {
        if (obj == null) {
            return false;
        }

        GestorDeConexao cg = GestorDeConexao.pegaGestor();
        Connection cn = cg.getCon();
        boolean isNovo = (obj.getID() == -1);

        String sql = isNovo
                ? "INSERT INTO carro (tipo, marca, modelo, ano, cor, ocupado) VALUES (?, ?, ?, ?, ?, ?);"
                : "UPDATE carro SET tipo = ?, marca = ?, modelo = ?, ano = ?, cor = ?, ocupado = ? WHERE id = ?;";

        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, obj.getTipo());
            ps.setString(2, obj.getMarca());
            ps.setString(3, obj.getModelo());
            ps.setInt(4, obj.getAno());
            ps.setString(5, obj.getCor());
            ps.setBoolean(6, obj.isOcupado());

            if (!isNovo) {
                ps.setInt(7, obj.getID());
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
    public int buscarID(Carro obj) {
        if (obj == null) {
            return -1;
        }

        GestorDeConexao gd = GestorDeConexao.pegaGestor();
        Connection cn = gd.getCon();

        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT id FROM carro WHERE tipo = ? AND marca = ? AND modelo = ? AND ano = ? AND cor = ? ORDER BY id DESC;"
        )) {
            ps.setString(1, obj.getTipo());
            ps.setString(2, obj.getMarca());
            ps.setString(3, obj.getModelo());
            ps.setInt(4, obj.getAno());
            ps.setString(5, obj.getCor());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (SQLException e) {
            System.err.println("Erro ao buscar ID do carro no banco!");
            e.printStackTrace();
        }
        return -1;
    }

    @Override
    public boolean excluir(int id) {
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();

        try (PreparedStatement ps = cn.prepareStatement(
                "DELETE FROM carro WHERE id = ?;"
        )) {
            ps.setInt(1, id);
            int linhasAfetadas = ps.executeUpdate();
            return linhasAfetadas > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static LinkedList<Carro> buscarTodos() {
        LinkedList<Carro> retCol = new LinkedList<>();
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();

        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT id, tipo, marca, modelo, ano, cor, ocupado FROM carro;"
        );
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                retCol.add(mapearCarro(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return retCol;
    }

    public static LinkedList<Carro> buscarPorModelo(String modelo) {
        LinkedList<Carro> retCol = new LinkedList<>();
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();

        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT id, tipo, marca, modelo, ano, cor, ocupado FROM carro WHERE modelo LIKE ?;"
        )) {
            ps.setString(1, "%" + (modelo != null ? modelo : "") + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    retCol.add(mapearCarro(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return retCol;
    }
}