package redactedrice.ptcgr.randomizer.gui.presets.model;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import java.util.function.Function;

import redactedrice.ptcgr.randomizer.gui.presets.LoadedIndicatorState;
import redactedrice.ptcgr.randomizer.gui.presets.PresetEntry;

public class PresetsTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;
    public static final int COLUMN_LOADED = 0;
    public static final int COLUMN_NAME = 1;
    public static final int COLUMN_PATH = 2;
    public static final int COLUMN_SECTIONS = 3;
    public static final int COLUMN_DESCRIPTION = 4;

    private static final String[] COLUMN_HEADERS = { "", "Name", "Path", "Sections", "Description" };

    private List<PresetEntry> rows = List.of();
    private Function<PresetEntry, LoadedIndicatorState> loadedIndicatorLookup =
            entry -> LoadedIndicatorState.NOT_LOADED;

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
        PresetEntry entry = rows.get(rowIndex);
        if (columnIndex == COLUMN_LOADED) {
            return loadedIndicatorLookup.apply(entry);
        }
        if (columnIndex == COLUMN_PATH) {
            return entry.getRelativePath();
        }
        if (columnIndex == COLUMN_SECTIONS) {
            return entry.getSectionSummary();
        }
        if (columnIndex == COLUMN_DESCRIPTION) {
            return formatDescriptionForTable(entry.getDescription());
        }
        return entry.getDisplayName();
    }

    public String getTableTextAt(int rowIndex, int columnIndex) {
        Object value = getValueAt(rowIndex, columnIndex);
        return value == null ? "" : value.toString();
    }

    static String formatDescriptionForTable(String description) {
        if (description == null || description.isEmpty()) {
            return "";
        }
        return description.replaceAll("\\s+", " ");
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (columnIndex == COLUMN_LOADED) {
            return LoadedIndicatorState.class;
        }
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

    public void setLoadedIndicatorLookup(Function<PresetEntry, LoadedIndicatorState> lookup) {
        this.loadedIndicatorLookup =
                lookup != null ? lookup : entry -> LoadedIndicatorState.NOT_LOADED;
        fireTableDataChanged();
    }

    public void refreshLoadedIndicators() {
        fireTableColumnUpdated(COLUMN_LOADED);
    }

    private void fireTableColumnUpdated(int column) {
        if (rows.isEmpty()) {
            return;
        }
        for (int row = 0; row < rows.size(); row++) {
            fireTableCellUpdated(row, column);
        }
    }

    public PresetEntry getEntryAt(int rowIndex) {
        return rows.get(rowIndex);
    }
}