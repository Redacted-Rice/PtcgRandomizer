package redactedrice.ptcgr.randomizer.gui.configs.table;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.io.File;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import redactedrice.ptcgr.randomizer.gui.common.ToolTips;
import redactedrice.ptcgr.randomizer.gui.configs.model.ConfigEntry;
import redactedrice.ptcgr.randomizer.gui.configs.model.ConfigsTableModel;
import redactedrice.ptcgr.randomizer.gui.configs.model.LoadedIndicatorState;

class ConfigsTableTest {
    @Test
    void layoutUsesPercentColumnsAndFillsDescription() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ConfigsTable table = new ConfigsTable(new ConfigsTableModel());
            table.layoutColumnsForAvailableWidth(1_000);

            assertEquals(32, columnWidth(table, ConfigsTableModel.COLUMN_LOADED));
            assertEquals(200, columnWidth(table, ConfigsTableModel.COLUMN_NAME));
            assertEquals(120, columnWidth(table, ConfigsTableModel.COLUMN_PATH));
            assertEquals(120, columnWidth(table, ConfigsTableModel.COLUMN_SECTIONS));
            assertEquals(528, columnWidth(table, ConfigsTableModel.COLUMN_DESCRIPTION));
            assertEquals(1_000, sumColumnWidths(table));
        });
    }

    @Test
    void layoutKeepsNarrowColumnsAtMinimumOnSmallTables() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ConfigsTable table = new ConfigsTable(new ConfigsTableModel());
            table.layoutColumnsForAvailableWidth(360);

            assertEquals(120, columnWidth(table, ConfigsTableModel.COLUMN_NAME));
            assertEquals(60, columnWidth(table, ConfigsTableModel.COLUMN_PATH));
            assertEquals(120, columnWidth(table, ConfigsTableModel.COLUMN_SECTIONS));
            assertEquals(120, columnWidth(table, ConfigsTableModel.COLUMN_DESCRIPTION));
        });
    }

    @Test
    void manualResizeRebalancesDescription() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ConfigsTable table = new ConfigsTable(new ConfigsTableModel());
            table.layoutColumnsForAvailableWidth(1_000);
            table.getColumnModel().getColumn(ConfigsTableModel.COLUMN_NAME).setWidth(150);
            table.rebalanceDescriptionColumn(1_000);

            assertEquals(150, columnWidth(table, ConfigsTableModel.COLUMN_NAME));
            assertEquals(578, columnWidth(table, ConfigsTableModel.COLUMN_DESCRIPTION));
            assertEquals(1_000, sumColumnWidths(table));
        });
    }

    private static int sumColumnWidths(ConfigsTable table) {
        int total = 0;
        for (int column = 0; column < table.getColumnCount(); column++) {
            total += table.getColumnModel().getColumn(column).getWidth();
        }
        return total;
    }

    private static int columnWidth(ConfigsTable table, int modelColumn) {
        return table.getColumnModel().getColumn(modelColumn).getWidth();
    }

    @Test
    void loadedColumnShowsIndicatorTooltip() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ConfigsTableModel model = new ConfigsTableModel();
            model.setRows(java.util.List.of(new ConfigEntry("Demo", "/",
                    "", "actions", new File("demo.yaml"))));
            model.setLoadedIndicatorLookup(entry -> LoadedIndicatorState.LOADED_MODIFIED);
            ConfigsTable table = new ConfigsTable(model);
            table.layoutColumnsForAvailableWidth(800);

            Rectangle cell = table.getCellRect(0, ConfigsTableModel.COLUMN_LOADED, false);
            String tip = table.getToolTipText(new MouseEvent(table, 0, 0, 0,
                    cell.x + cell.width / 2, cell.y + cell.height / 2, 0, false));
            assertEquals("Loaded - configs have changed since load", tip);
        });
    }

    @Test
    void nonLoadedColumnsShowDescriptionTooltip() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            ConfigsTableModel model = new ConfigsTableModel();
            model.setRows(java.util.List.of(new ConfigEntry("Demo", "/presets/",
                    "Line one.\nLine two.", "actions", new File("demo.yaml"))));
            ConfigsTable table = new ConfigsTable(model);
            table.layoutColumnsForAvailableWidth(800);

            String expected = ToolTips.wrapping("Demo - Line one. Line two.");
            for (int column : new int[] {ConfigsTableModel.COLUMN_NAME,
                    ConfigsTableModel.COLUMN_PATH, ConfigsTableModel.COLUMN_SECTIONS,
                    ConfigsTableModel.COLUMN_DESCRIPTION}) {
                Rectangle cell = table.getCellRect(0, column, false);
                String tip = table.getToolTipText(new MouseEvent(table, 0, 0, 0,
                        cell.x + cell.width / 2, cell.y + cell.height / 2, 0, false));
                assertEquals(expected, tip, "column " + column);
            }
        });
    }
}