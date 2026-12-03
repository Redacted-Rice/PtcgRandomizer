package redactedrice.ptcgr.randomizer.gui.configs.table;

import java.awt.Component;
import java.awt.FontMetrics;
import java.awt.Insets;
import java.awt.event.MouseEvent;

import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;

import redactedrice.ptcgr.randomizer.gui.common.SortableTableHelpers;
import redactedrice.ptcgr.randomizer.gui.common.ToolTips;
import redactedrice.ptcgr.randomizer.gui.configs.cell.LoadedConfigIndicatorRenderer;
import redactedrice.ptcgr.randomizer.gui.configs.model.ConfigEntry;
import redactedrice.ptcgr.randomizer.gui.configs.model.ConfigsTableModel;
import redactedrice.ptcgr.randomizer.gui.configs.model.LoadedIndicatorState;

/** Preset list with description tooltips when text is clipped. */
public class ConfigsTable extends JTable {
    private static final long serialVersionUID = 1L;

    private final ConfigsTableModel presetsModel;

    public ConfigsTable(ConfigsTableModel presetsModel) {
        super(presetsModel);
        this.presetsModel = presetsModel;
        setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        setRowHeight(24);
        SortableTableHelpers.resizeColumnsFromHeaders(this, false);
        SortableTableHelpers.configureRowSorter(this, ConfigsTableModel.COLUMN_NAME);
        TableColumn loadedColumn = getColumnModel().getColumn(ConfigsTableModel.COLUMN_LOADED);
        loadedColumn.setMinWidth(32);
        loadedColumn.setMaxWidth(32);
        loadedColumn.setResizable(false);
        setDefaultRenderer(LoadedIndicatorState.class, new LoadedConfigIndicatorRenderer());
    }

    @Override
    public String getToolTipText(MouseEvent event) {
        int viewRow = rowAtPoint(event.getPoint());
        int viewColumn = columnAtPoint(event.getPoint());
        if (viewRow < 0 || viewColumn < 0) {
            return null;
        }
        int modelRow = convertRowIndexToModel(viewRow);
        int modelColumn = convertColumnIndexToModel(viewColumn);
        if (modelColumn != ConfigsTableModel.COLUMN_DESCRIPTION) {
            return null;
        }

        ConfigEntry entry = presetsModel.getEntryAt(modelRow);
        String tableText = presetsModel.getTableTextAt(modelRow, modelColumn);
        if (tableText.isEmpty() || !isTextTruncated(this, viewRow, viewColumn, tableText)) {
            return null;
        }
        return clippedDescriptionToolTip(entry);
    }

    private static String clippedDescriptionToolTip(ConfigEntry entry) {
        String title = entry.getDisplayName();
        if (title == null || title.isBlank()) {
            return null;
        }
        String description = entry.getDescription();
        if (description == null || description.isBlank()) {
            return ToolTips.wrapping(title.trim());
        }
        return ToolTips.wrapping(title.trim() + "\n\n" + description.trim());
    }

    private static boolean isTextTruncated(JTable table, int viewRow, int viewColumn, String text) {
        TableCellRenderer renderer = table.getCellRenderer(viewRow, viewColumn);
        Component component = table.prepareRenderer(renderer, viewRow, viewColumn);
        FontMetrics metrics = component.getFontMetrics(component.getFont());
        Insets insets = component instanceof JComponent jc ? jc.getInsets() : new Insets(0, 0, 0, 0);
        int availableWidth = component.getWidth() - insets.left - insets.right;
        return metrics.stringWidth(text) > availableWidth;
    }
}