package Model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedList;

public class DAOLocacao extends DAO<Locacao> {

    private static Locacao mapearLocacao(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int clienteId = rs.getInt("cliente_id");
        int carroId = rs.getInt("carro_id");
        int dias = rs.getInt("dias");
        double valorTotal = rs.getDouble("valor_total");
        boolean encerrada = rs.getBoolean("encerrada");

        Cliente cliente = DAOCliente.buscarPorID(clienteId);
        Carro carro = DAOCarro.buscarPorID(carroId);

        return new Locacao(id, cliente, carro, dias, valorTotal, encerrada);
    }

    public static Locacao buscarPorID(int id) {
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        Locacao locacao = null;

        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT id, cliente_id, carro_id, dias, valor_total, encerrada FROM locacao WHERE id = ?;"
        )) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    locacao = mapearLocacao(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return locacao;
    }

    public boolean abrirLocacao(Locacao loc) {
        if (loc == null || loc.getCliente() == null || loc.getCarro() == null) {
            return false;
        }
        if (loc.getCliente().getID() == -1 || loc.getCarro().getID() == -1) {
            return false;
        }
        if (loc.getCarro().isOcupado()) {
            return false;
        }

        loc.setEncerrada(false);
        loc.calcularValorTotal();

        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        boolean autoCommitAnterior = true;

        try {
            autoCommitAnterior = cn.getAutoCommit();
            cn.setAutoCommit(false);

            try (PreparedStatement psInsert = cn.prepareStatement(
                    "INSERT INTO locacao (cliente_id, carro_id, dias, valor_total, encerrada) VALUES (?, ?, ?, ?, ?);"
            )) {
                psInsert.setInt(1, loc.getCliente().getID());
                psInsert.setInt(2, loc.getCarro().getID());
                psInsert.setInt(3, loc.getDias());
                psInsert.setDouble(4, loc.getValorTotal());
                psInsert.setBoolean(5, false);
                psInsert.executeUpdate();
            }

            try (PreparedStatement psCarro = cn.prepareStatement(
                    "UPDATE carro SET ocupado = ? WHERE id = ?;"
            )) {
                psCarro.setBoolean(1, true);
                psCarro.setInt(2, loc.getCarro().getID());
                psCarro.executeUpdate();
            }

            cn.commit();
            loc.getCarro().setOcupado(true);

            int idGerado = this.buscarID(loc);
            if (idGerado != -1) {
                loc.setID(idGerado);
            }
            return true;
        } catch (SQLException e) {
            try {
                cn.rollback();
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                cn.setAutoCommit(autoCommitAnterior);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    public boolean encerrarLocacao(Locacao loc) {
        if (loc == null || loc.getID() == -1 || loc.getCarro() == null) {
            return false;
        }

        loc.calcularValorTotal();
        loc.setEncerrada(true);

        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();
        boolean autoCommitAnterior = true;

        try {
            autoCommitAnterior = cn.getAutoCommit();
            cn.setAutoCommit(false);

            try (PreparedStatement psLoc = cn.prepareStatement(
                    "UPDATE locacao SET dias = ?, valor_total = ?, encerrada = ? WHERE id = ?;"
            )) {
                psLoc.setInt(1, loc.getDias());
                psLoc.setDouble(2, loc.getValorTotal());
                psLoc.setBoolean(3, true);
                psLoc.setInt(4, loc.getID());
                psLoc.executeUpdate();
            }

            try (PreparedStatement psCarro = cn.prepareStatement(
                    "UPDATE carro SET ocupado = ? WHERE id = ?;"
            )) {
                psCarro.setBoolean(1, false);
                psCarro.setInt(2, loc.getCarro().getID());
                psCarro.executeUpdate();
            }

            cn.commit();
            loc.getCarro().setOcupado(false);
            return true;
        } catch (SQLException e) {
            try {
                cn.rollback();
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            e.printStackTrace();
            return false;
        } finally {
            try {
                cn.setAutoCommit(autoCommitAnterior);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    @Override
    public boolean salvar(Locacao obj) {
        if (obj == null) {
            return false;
        }
        if (obj.getID() == -1) {
            return abrirLocacao(obj);
        }

        obj.calcularValorTotal();
        GestorDeConexao cg = GestorDeConexao.pegaGestor();
        Connection cn = cg.getCon();

        try (PreparedStatement ps = cn.prepareStatement(
                "UPDATE locacao SET cliente_id = ?, carro_id = ?, dias = ?, valor_total = ?, encerrada = ? WHERE id = ?;"
        )) {
            ps.setInt(1, obj.getCliente().getID());
            ps.setInt(2, obj.getCarro().getID());
            ps.setInt(3, obj.getDias());
            ps.setDouble(4, obj.getValorTotal());
            ps.setBoolean(5, obj.isEncerrada());
            ps.setInt(6, obj.getID());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public int buscarID(Locacao obj) {
        if (obj == null || obj.getCliente() == null || obj.getCarro() == null) {
            return -1;
        }

        GestorDeConexao gd = GestorDeConexao.pegaGestor();
        Connection cn = gd.getCon();

        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT id FROM locacao WHERE cliente_id = ? AND carro_id = ? AND dias = ? ORDER BY id DESC;"
        )) {
            ps.setInt(1, obj.getCliente().getID());
            ps.setInt(2, obj.getCarro().getID());
            ps.setInt(3, obj.getDias());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    @Override
    public boolean excluir(int id) {
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();

        try (PreparedStatement ps = cn.prepareStatement(
                "DELETE FROM locacao WHERE id = ?;"
        )) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static LinkedList<Locacao> buscarTodos() {
        LinkedList<Locacao> lista = new LinkedList<>();
        GestorDeConexao gdc = GestorDeConexao.pegaGestor();
        Connection cn = gdc.getCon();

        try (PreparedStatement ps = cn.prepareStatement(
                "SELECT id, cliente_id, carro_id, dias, valor_total, encerrada FROM locacao ORDER BY id DESC;"
        );
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearLocacao(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}