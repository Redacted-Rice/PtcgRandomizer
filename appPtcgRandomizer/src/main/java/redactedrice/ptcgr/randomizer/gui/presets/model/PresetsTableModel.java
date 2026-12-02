package redactedrice.ptcgr.randomizer.gui.presets.model;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import redactedrice.ptcgr.randomizer.gui.presets.PresetEntry;

public class PresetsTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;
    private static final String[] COLUMN_HEADERS = { "Name" };

    private List<PresetEntry> rows = List.of();

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMN_HEADERS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMN_HEADERS[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return rows.get(rowIndex).getDisplayName();
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return String.class;
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    public void setRows(List<PresetEntry> rows) {
        this.rows = new ArrayList<>(rows);
        fireTableDataChanged();
    }

    public PresetEntry getEntryAt(int rowIndex) {
        return rows.get(rowIndex);
    }
}