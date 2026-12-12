package redactedrice.ptcgr.randomizer.gui.configs.cell;

import java.awt.Component;
import java.awt.Font;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;

import redactedrice.ptcgr.randomizer.gui.configs.model.LoadedIndicatorState;

/** Loaded column: empty, half, and full circle. */
public final class LoadedConfigIndicatorRenderer implements TableCellRenderer {
    private static final String NOT_LOADED_MARK = "\u25CB";
    private static final String MODIFIED_MARK = "\u25D0";
    private static final String UNCHANGED_MARK = "\u25CF";

    private final JLabel label = new JLabel();

    public LoadedConfigIndicatorRenderer() {
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setOpaque(true);
    }

    public static String toolTipText(LoadedIndicatorState state) {
        if (state == null) {
            state = LoadedIndicatorState.NOT_LOADED;
        }
        return switch (state) {
            case LOADED_UNCHANGED -> "Loaded - matches session at load time";
            case LOADED_MODIFIED -> "Loaded - configs have changed since load";
            default -> "Not loaded";
        };
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column) {
        LoadedIndicatorState state = value instanceof LoadedIndicatorState indicator
                ? indicator
                : LoadedIndicatorState.NOT_LOADED;
        label.setText(switch (state) {
            case LOADED_UNCHANGED -> UNCHANGED_MARK;
            case LOADED_MODIFIED -> MODIFIED_MARK;
            default -> NOT_LOADED_MARK;
        });
        Font tableFont = table.getFont();
        if (tableFont != null) {
            label.setFont(tableFont.deriveFont(Font.PLAIN, tableFont.getSize2D() + 2f));
        }
        if (isSelected) {
            label.setBackground(table.getSelectionBackground());
            label.setForeground(table.getSelectionForeground());
        } else {
            label.setBackground(table.getBackground());
            label.setForeground(table.getForeground());
        }
        return label;
    }
}
