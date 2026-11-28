package GUI;

import java.util.LinkedList;

import javax.swing.table.AbstractTableModel;

import Model.Cliente;

public class ClienteTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;
    private final String[] colunas = {"ID", "Nome", "CPF", "E-mail"};
    private final LinkedList<Cliente> itens;

    public ClienteTableModel(LinkedList<Cliente> ls) {
        this.itens = (ls != null) ? ls : new LinkedList<>();
    }

    @Override
    public int getRowCount() {
        return this.itens.size();
    }

    @Override
    public int getColumnCount() {
        return this.colunas.length;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex < 0 || rowIndex >= this.itens.size()) {
            return null;
        }
        Cliente c = this.itens.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> c.getID();
            case 1 -> c.getNome();
            case 2 -> c.getCpf();
            case 3 -> c.getEmail();
            default -> null;
        };
    }

    @Override
    public String getColumnName(int column) {
        return this.colunas[column];
    }

    public int getIDFromSelectedRow(int rowSelected) {
        if (rowSelected < 0 || rowSelected >= this.itens.size()) {
            return -1;
        }
        return this.itens.get(rowSelected).getID();
    }

    public Cliente getClienteFromSelectedRow(int rowSelected) {
        if (rowSelected < 0 || rowSelected >= this.itens.size()) {
            return null;
        }
        return this.itens.get(rowSelected);
    }
}