package GUI;

import java.util.LinkedList;

import javax.swing.table.AbstractTableModel;

import Model.Locacao;

public class LocacaoTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;
    private final String[] colunas = {"ID", "Cliente", "Veículo", "Categoria", "Dias", "Valor Total", "Status"};
    private final LinkedList<Locacao> itens;

    public LocacaoTableModel(LinkedList<Locacao> ls) {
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
        Locacao l = this.itens.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> l.getID();
            case 1 -> (l.getCliente() != null) ? l.getCliente().getNome() : "";
            case 2 -> (l.getCarro() != null) ? (l.getCarro().getMarca() + " " + l.getCarro().getModelo()) : "";
            case 3 -> (l.getCarro() != null) ? l.getCarro().getTipo() : "";
            case 4 -> l.getDias();
            case 5 -> String.format("R$ %.2f", l.getValorTotal());
            case 6 -> l.isEncerrada() ? "Encerrada" : "Aberta";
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

    public Locacao getLocacaoFromSelectedRow(int rowSelected) {
        if (rowSelected < 0 || rowSelected >= this.itens.size()) {
            return null;
        }
        return this.itens.get(rowSelected);
    }
}