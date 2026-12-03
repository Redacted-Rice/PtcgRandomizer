package redactedrice.ptcgr.randomizer.gui.configs.table;

import java.awt.Container;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseEvent;

import javax.swing.JTable;
import javax.swing.JViewport;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.TableColumnModelEvent;
import javax.swing.event.TableColumnModelListener;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;

import redactedrice.ptcgr.randomizer.gui.common.SortableTableHelpers;
import redactedrice.ptcgr.randomizer.gui.common.ToolTips;
import redactedrice.ptcgr.randomizer.gui.configs.cell.LoadedConfigIndicatorRenderer;
import redactedrice.ptcgr.randomizer.gui.configs.model.ConfigEntry;
import redactedrice.ptcgr.randomizer.gui.configs.model.ConfigsTableModel;
import redactedrice.ptcgr.randomizer.gui.configs.model.LoadedIndicatorState;

/** Preset list with description and loaded state tooltips. */
public class ConfigsTable extends JTable {
    private static final long serialVersionUID = 1L;

    private static final int LOADED_COLUMN_WIDTH = 32;

    private static final double NAME_WIDTH_PERCENT = 0.20;
    private static final int NAME_MIN_WIDTH = 120;
    private static final int NAME_MAX_WIDTH = 250;

    private static final double PATH_WIDTH_PERCENT = 0.12;
    private static final int PATH_MIN_WIDTH = 60;
    private static final int PATH_MAX_WIDTH = 150;

    private static final int SECTIONS_COLUMN_WIDTH = 120;

    private static final int DESCRIPTION_MIN_WIDTH = 120;

    private final ConfigsTableModel presetsModel;
    private ComponentAdapter viewportResizeListener;
    private boolean columnLayoutInProgress;

    public ConfigsTable(ConfigsTableModel presetsModel) {
        super(presetsModel);
        this.presetsModel = presetsModel;
        setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        setRowHeight(24);
        // JTable only calls getToolTipText(MouseEvent) when the table is tooltip
        // enabled
        setToolTipText("");
        configureColumns();
        getColumnModel().addColumnModelListener(new TableColumnModelListener() {
            @Override
            public void columnAdded(TableColumnModelEvent e) {
            }

            @Override
            public void columnRemoved(TableColumnModelEvent e) {
            }

            @Override
            public void columnMoved(TableColumnModelEvent e) {
            }

            @Override
            public void columnMarginChanged(ChangeEvent e) {
                if (columnLayoutInProgress) {
                    return;
                }
                rebalanceDescriptionColumn(viewportWidth());
            }

            @Override
            public void columnSelectionChanged(ListSelectionEvent e) {
            }
        });
        SortableTableHelpers.configureRowSorter(this, ConfigsTableModel.COLUMN_NAME,
                ConfigsTableModel.COLUMN_LOADED);
        setDefaultRenderer(LoadedIndicatorState.class, new LoadedConfigIndicatorRenderer());
    }

    @Override
    public void addNotify() {
        super.addNotify();
        attachViewportResizeListener();
    }

    @Override
    public void removeNotify() {
        detachViewportResizeListener();
        super.removeNotify();
    }

    private void configureColumns() {
        configureFixedColumn(ConfigsTableModel.COLUMN_LOADED, LOADED_COLUMN_WIDTH);
        configureFlexibleColumn(ConfigsTableModel.COLUMN_NAME, NAME_MIN_WIDTH, NAME_MAX_WIDTH);
        configureFlexibleColumn(ConfigsTableModel.COLUMN_PATH, PATH_MIN_WIDTH, PATH_MAX_WIDTH);
        configureFixedColumn(ConfigsTableModel.COLUMN_SECTIONS, SECTIONS_COLUMN_WIDTH);
        getColumnModel().getColumn(ConfigsTableModel.COLUMN_DESCRIPTION)
                .setMinWidth(DESCRIPTION_MIN_WIDTH);
    }

    private void configureFixedColumn(int modelColumn, int width) {
        TableColumn column = getColumnModel().getColumn(modelColumn);
        column.setMinWidth(width);
        column.setMaxWidth(width);
        column.setResizable(false);
    }

    private static void configureFlexibleColumn(TableColumn column, int minWidth, int maxWidth) {
        column.setMinWidth(minWidth);
        column.setMaxWidth(maxWidth);
    }

    private void configureFlexibleColumn(int modelColumn, int minWidth, int maxWidth) {
        configureFlexibleColumn(getColumnModel().getColumn(modelColumn), minWidth, maxWidth);
    }

    private void attachViewportResizeListener() {
        detachViewportResizeListener();
        Container parent = getParent();
        if (!(parent instanceof JViewport viewport)) {
            return;
        }
        viewportResizeListener = new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                layoutColumnsForAvailableWidth(viewport.getWidth());
            }
        };
        viewport.addComponentListener(viewportResizeListener);
        layoutColumnsForAvailableWidth(viewport.getWidth());
    }

    private void detachViewportResizeListener() {
        Container parent = getParent();
        if (viewportResizeListener != null && parent instanceof JViewport viewport) {
            viewport.removeComponentListener(viewportResizeListener);
        }
        viewportResizeListener = null;
    }

    private int viewportWidth() {
        Container parent = getParent();
        if (parent instanceof JViewport viewport) {
            return viewport.getWidth();
        }
        return getWidth();
    }

    void layoutColumnsForAvailableWidth(int availableWidth) {
        if (availableWidth <= 0) {
            return;
        }

        int nameWidth = percentColumnWidth(availableWidth, NAME_WIDTH_PERCENT, NAME_MIN_WIDTH,
                NAME_MAX_WIDTH);
        int pathWidth = percentColumnWidth(availableWidth, PATH_WIDTH_PERCENT, PATH_MIN_WIDTH,
                PATH_MAX_WIDTH);

        columnLayoutInProgress = true;
        try {
            applyColumnLayoutWidth(ConfigsTableModel.COLUMN_LOADED, LOADED_COLUMN_WIDTH);
            applyColumnLayoutWidth(ConfigsTableModel.COLUMN_NAME, nameWidth);
            applyColumnLayoutWidth(ConfigsTableModel.COLUMN_PATH, pathWidth);
            applyColumnLayoutWidth(ConfigsTableModel.COLUMN_SECTIONS, SECTIONS_COLUMN_WIDTH);
            rebalanceDescriptionColumn(availableWidth);
        } finally {
            columnLayoutInProgress = false;
        }
    }

    void rebalanceDescriptionColumn(int availableWidth) {
        if (availableWidth <= 0) {
            return;
        }

        int otherColumnsWidth = 0;
        TableColumnModel columns = getColumnModel();
        for (int column = 0; column < columns.getColumnCount(); column++) {
            if (column == ConfigsTableModel.COLUMN_DESCRIPTION) {
                continue;
            }
            otherColumnsWidth += columns.getColumn(column).getWidth();
        }

        int descriptionWidth = availableWidth - otherColumnsWidth;
        if (descriptionWidth < DESCRIPTION_MIN_WIDTH) {
            descriptionWidth = DESCRIPTION_MIN_WIDTH;
        }

        columnLayoutInProgress = true;
        try {
            applyColumnLayoutWidth(ConfigsTableModel.COLUMN_DESCRIPTION, descriptionWidth);
        } finally {
            columnLayoutInProgress = false;
        }
    }

    private static int percentColumnWidth(int availableWidth, double percent, int minWidth,
            int maxWidth) {
        int fromPercent = (int) Math.round(availableWidth * percent);
        return Math.max(minWidth, Math.min(maxWidth, fromPercent));
    }

    private void applyColumnLayoutWidth(int modelColumn, int width) {
        TableColumn column = getColumnModel().getColumn(modelColumn);
        column.setPreferredWidth(width);
        column.setWidth(width);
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

        if (modelColumn == ConfigsTableModel.COLUMN_LOADED) {
            Object value = presetsModel.getValueAt(modelRow, ConfigsTableModel.COLUMN_LOADED);
            LoadedIndicatorState state = value instanceof LoadedIndicatorState indicator
                    ? indicator
                    : LoadedIndicatorState.NOT_LOADED;
            return LoadedConfigIndicatorRenderer.toolTipText(state);
        }
        return entryToolTip(presetsModel.getEntryAt(modelRow));
    }

    private static String entryToolTip(ConfigEntry entry) {
        String name = entry.getDisplayName();
        if (name == null || name.isBlank()) {
            return null;
        }
        String description = ConfigsTableModel.formatDescriptionForTable(entry.getDescription());
        if (description.isEmpty()) {
            return ToolTips.wrapping(name.trim());
        }
        return ToolTips.wrapping(name.trim() + " - " + description);
    }
}