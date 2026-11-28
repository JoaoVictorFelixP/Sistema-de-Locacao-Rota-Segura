package GUI;

import java.util.LinkedList;

import javax.swing.table.AbstractTableModel;

import Model.Carro;

public class CarroTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;
    private final String[] colunas = {"ID", "Categoria", "Marca", "Modelo", "Ano", "Cor", "Ocupado"};
    private final LinkedList<Carro> itens;

    public CarroTableModel(LinkedList<Carro> ls) {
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
        Carro c = this.itens.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> c.getID();
            case 1 -> c.getTipo();
            case 2 -> c.getMarca();
            case 3 -> c.getModelo();
            case 4 -> c.getAno();
            case 5 -> c.getCor();
            case 6 -> c.isOcupado() ? "Sim" : "Não";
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

    public Carro getCarroFromSelectedRow(int rowSelected) {
        if (rowSelected < 0 || rowSelected >= this.itens.size()) {
            return null;
        }
        return this.itens.get(rowSelected);
    }
}