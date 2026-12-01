package redactedrice.ptcgr.randomizer.gui.moduleconfig.dialog;

import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.Window;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import redactedrice.ptcgr.randomizer.actions.Action;
import redactedrice.ptcgr.randomizer.gui.common.FormDialogAction;
import redactedrice.ptcgr.randomizer.gui.common.FormDialogButtonBar;
import redactedrice.ptcgr.randomizer.gui.common.FormDialogLayoutSpec;
import redactedrice.ptcgr.randomizer.gui.common.OutlinedFormDialog;
import redactedrice.ptcgr.randomizer.gui.common.InvalidInputDialogs;
import redactedrice.ptcgr.randomizer.gui.common.ToolTips;
import redactedrice.ptcgr.randomizer.gui.moduleconfig.ArgumentConstraintDescription;
import redactedrice.ptcgr.randomizer.gui.moduleconfig.ArgumentValueEditor;
import redactedrice.ptcgr.randomizer.gui.moduleconfig.EnumValuesProvider;
import redactedrice.ptcgr.randomizer.gui.moduleconfig.factory.ArgumentEditorFactory;
import redactedrice.ptcgr.randomizer.gui.moduleconfig.layout.ColumnSizing;
import redactedrice.ptcgr.randomizer.gui.moduleconfig.layout.ColumnWidthPanel;
import redactedrice.ptcgr.randomizer.gui.moduleconfig.layout.GridSeparators;
import redactedrice.ptcgr.randomizer.gui.moduleconfig.layout.ModuleConfigColumnWidths;
import redactedrice.ptcgr.randomizer.gui.moduleconfig.layout.ColumnSpec;
import redactedrice.ptcgr.randomizer.gui.moduleconfig.layout.ModuleConfigGridPanel;
import redactedrice.ptcgr.randomizer.gui.moduleconfig.layout.WrappingLabel;
import redactedrice.ptcgr.randomizer.gui.moduleconfig.StructuredText;
import redactedrice.randomizer.lua.Module;
import redactedrice.randomizer.lua.arguments.ArgumentDefinition;
import redactedrice.randomizer.lua.arguments.TypeDefinition;

// Shows the seed offset (for seeded modules) and every module argument as an aligned list of
// rows. All rows share a single GridBagLayout so ActionsTableColumn stay lined up regardless of how
// many
// rows there are. Opens with a fixed max size and scrolls if there are more rows than fit.
public class ModuleConfigDialog extends OutlinedFormDialog {
    private static final long serialVersionUID = 1L;

    private static final int MAX_WIDTH = 940;
    private static final int MAX_HEIGHT = 680;

    public static final int ARGUMENT_COLUMN = 0;
    private static final int SEPARATOR_AFTER_ARGUMENT = 1;
    public static final int TYPE_COLUMN = 2;
    private static final int SEPARATOR_AFTER_TYPE = 3;
    public static final int CONSTRAINTS_COLUMN = 4;
    private static final int SEPARATOR_AFTER_CONSTRAINTS = 5;
    public static final int VALUE_COLUMN = 6;
    private static final int COLUMN_COUNT = 7;

    private static final int ARGUMENT_COLUMN_MIN_WIDTH = 90;
    private static final int ARGUMENT_COLUMN_MAX_WIDTH = 150;
    private static final int TYPE_COLUMN_MIN_WIDTH = 60;
    private static final int TYPE_COLUMN_MAX_WIDTH = 100;
    private static final int CONSTRAINTS_COLUMN_MIN_WIDTH = 60;
    private static final int CONSTRAINTS_COLUMN_MAX_WIDTH = 100;
    private static final int VALUE_COLUMN_MIN_WIDTH = ColumnSizing.ENTRY_BOX_WIDTH;
    private static final double COLUMN_GROW_WEIGHT = 1;

    private static final FormDialogLayoutSpec LAYOUT =
            new FormDialogLayoutSpec(MAX_WIDTH, MAX_HEIGHT, true);

    private static final int CELL_PADDING_H = 8;
    private static final int CELL_PADDING_V = 4;
    private static final int LINE_WIDTH = 1;

    private static final ColumnSpec[] COLUMN_SPECS = {
            ColumnSpec.bounded(ARGUMENT_COLUMN_MIN_WIDTH, ARGUMENT_COLUMN_MAX_WIDTH,
                    COLUMN_GROW_WEIGHT),
            ColumnSpec.bounded(TYPE_COLUMN_MIN_WIDTH, TYPE_COLUMN_MAX_WIDTH, COLUMN_GROW_WEIGHT),
            ColumnSpec.bounded(CONSTRAINTS_COLUMN_MIN_WIDTH, CONSTRAINTS_COLUMN_MAX_WIDTH,
                    COLUMN_GROW_WEIGHT),
            ColumnSpec.minOnly(VALUE_COLUMN_MIN_WIDTH, COLUMN_GROW_WEIGHT), };
    private static final int COLUMN_HORIZONTAL_CHROME = ModuleConfigColumnWidths.horizontalChrome(4, 3, CELL_PADDING_H,
            LINE_WIDTH);

    private final Action action;
    private final boolean editable;
    private final EnumValuesProvider enumValuesProvider;
    private ArgumentValueEditor seedOffsetEditor;
    private final Map<String, ArgumentValueEditor> argumentEditors = new LinkedHashMap<>();
    private ModuleConfigGridPanel configGrid;

    public ModuleConfigDialog(Window owner, Action action, boolean editable,
            EnumValuesProvider enumValuesProvider) {
        super(owner, editable ? "Edit Configs" : "Show Configs");
        this.action = action;
        this.editable = editable;
        this.enumValuesProvider = enumValuesProvider;

        configGrid = buildConfigGrid();
        assemble(LAYOUT, configGrid, buildButtonBar());
        setLocationRelativeTo(owner);
    }

    private ModuleConfigGridPanel buildConfigGrid() {
        Module module = action.getModule();

        ModuleConfigGridPanel grid = new ModuleConfigGridPanel(COLUMN_SPECS, COLUMN_HORIZONTAL_CHROME);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(CELL_PADDING_V, CELL_PADDING_H, CELL_PADDING_V, CELL_PADDING_H);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;
        addHeaderRow(grid, gbc, row);
        row++;

        addHorizontalLine(grid, gbc, row);
        row++;

        boolean hasDataRow = false;

        if (module.isSeeded()) {
            if (hasDataRow) {
                addHorizontalLine(grid, gbc, row);
                row++;
            }
            JComponent valueComponent;
            if (editable) {
                seedOffsetEditor = ArgumentEditorFactory.forSeedOffset();
                seedOffsetEditor.setValue(action.getSeedOffset());
                valueComponent = seedOffsetEditor.getComponent();
            } else {
                valueComponent = readOnlyValueLabel(action.getSeedOffset());
            }
            row = addRow(grid, gbc, row, "Seed Offset", "int", "", valueComponent,
                    TypeDefinition.integer(),
                    "Offset added to the run seed for this action to have variance between actions");
            hasDataRow = true;
        }

        for (ArgumentDefinition argDef : module.getArguments()) {
            if (hasDataRow) {
                addHorizontalLine(grid, gbc, row);
                row++;
            }
            String name = argDef.getName();
            String label = argDef.getDisplayName();
            JComponent valueComponent;
            if (editable) {
                ArgumentValueEditor editor = ArgumentEditorFactory.create(argDef, enumValuesProvider);
                editor.setValue(action.getArgument(name));
                argumentEditors.put(name, editor);
                valueComponent = editor.getComponent();
            } else {
                valueComponent = readOnlyValueLabel(argDef.getTypeDefinition(),
                        action.getArgument(name), enumValuesProvider);
            }
            row = addRow(grid, gbc, row, label,
                    StructuredText.describeStructuredShape(argDef.getTypeDefinition()),
                    ArgumentConstraintDescription.describe(argDef.getTypeDefinition()),
                    valueComponent, argDef.getTypeDefinition(), argDef.getDescription());
            hasDataRow = true;
        }

        int bodyRowSpan = row;
        if (bodyRowSpan > 0) {
            addColumnSeparator(grid, gbc, 0, SEPARATOR_AFTER_ARGUMENT, bodyRowSpan);
            addColumnSeparator(grid, gbc, 0, SEPARATOR_AFTER_TYPE, bodyRowSpan);
            addColumnSeparator(grid, gbc, 0, SEPARATOR_AFTER_CONSTRAINTS, bodyRowSpan);
        }

        addHorizontalLine(grid, gbc, row);
        return grid;
    }

    private void addHeaderRow(ModuleConfigGridPanel grid, GridBagConstraints gbc, int row) {
        addCell(grid, gbc, row, ARGUMENT_COLUMN, headerLabel("Argument"), GridBagConstraints.CENTER,
                true);
        addCell(grid, gbc, row, TYPE_COLUMN, headerLabel("Type"), GridBagConstraints.CENTER, true);
        addCell(grid, gbc, row, CONSTRAINTS_COLUMN, headerLabel("Constraint"),
                GridBagConstraints.CENTER, true);
        addCell(grid, gbc, row, VALUE_COLUMN, headerLabel("Value"), GridBagConstraints.CENTER,
                true);
    }

    private static JLabel headerLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        return label;
    }

    private void addCell(ModuleConfigGridPanel grid, GridBagConstraints gbc, int row, int column,
            JComponent content, int anchor, boolean fillHorizontal) {
        addCell(grid, gbc, row, column, content, anchor, fillHorizontal, null, null);
    }

    private void addCell(ModuleConfigGridPanel grid, GridBagConstraints gbc, int row, int column,
            JComponent content, int anchor, boolean fillHorizontal, TypeDefinition valueType) {
        addCell(grid, gbc, row, column, content, anchor, fillHorizontal, valueType, null);
    }

    private void addCell(ModuleConfigGridPanel grid, GridBagConstraints gbc, int row, int column,
            JComponent content, int anchor, boolean fillHorizontal, TypeDefinition valueType,
            String rowDescription) {
        JComponent cell = wrapForColumn(grid, column, content, valueType, rowDescription);
        gbc.gridx = column;
        gbc.gridy = row;
        gbc.gridwidth = 1;
        gbc.gridheight = 1;
        gbc.anchor = anchor;
        gbc.weightx = isDataColumn(column) ? COLUMN_GROW_WEIGHT : 0;
        gbc.weighty = 0;
        gbc.fill = fillHorizontal ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        gbc.insets = new Insets(CELL_PADDING_V, CELL_PADDING_H, CELL_PADDING_V, CELL_PADDING_H);
        grid.add(cell, gbc);
    }

    private static boolean isDataColumn(int column) {
        return column == ARGUMENT_COLUMN || column == TYPE_COLUMN || column == CONSTRAINTS_COLUMN
                || column == VALUE_COLUMN;
    }

    private JComponent wrapForColumn(ModuleConfigGridPanel grid, int column, JComponent content,
            TypeDefinition valueType, String rowDescription) {
        if (!isDataColumn(column)) {
            return content;
        }
        ColumnWidthPanel panel = switch (column) {
            case ARGUMENT_COLUMN -> new ColumnWidthPanel(content, ARGUMENT_COLUMN_MIN_WIDTH,
                    ARGUMENT_COLUMN_MAX_WIDTH, true);
            case TYPE_COLUMN -> new ColumnWidthPanel(content, TYPE_COLUMN_MIN_WIDTH,
                    TYPE_COLUMN_MAX_WIDTH, true);
            case CONSTRAINTS_COLUMN -> new ColumnWidthPanel(content, CONSTRAINTS_COLUMN_MIN_WIDTH,
                    CONSTRAINTS_COLUMN_MAX_WIDTH, true);
            case VALUE_COLUMN -> new ColumnWidthPanel(content,
                    ColumnSizing.minimumValueWidth(valueType, editable), Integer.MAX_VALUE, true);
            default -> throw new IllegalArgumentException("Not a data column: " + column);
        };
        // Row description covers name/type/constraint cells, not the value editor
        if (column != VALUE_COLUMN) {
            applyRowDescriptionTooltip(panel, rowDescription);
        }
        grid.registerColumnPanel(column, panel);
        return panel;
    }

    private int addRow(ModuleConfigGridPanel grid, GridBagConstraints gbc, int row, String name,
            String typeDescription, String constraintDescription, JComponent valueComponent,
            TypeDefinition valueType, String description) {
        addCell(grid, gbc, row, ARGUMENT_COLUMN, labeledCell(name, description),
                GridBagConstraints.WEST, true, null, description);
        addCell(grid, gbc, row, TYPE_COLUMN, labeledCell(typeDescription, description),
                GridBagConstraints.WEST, true, null, description);
        addCell(grid, gbc, row, CONSTRAINTS_COLUMN,
                labeledConstraintsCell(constraintDescription, description), GridBagConstraints.WEST,
                true, null, description);

        // Value editors keep their own tooltips (validation, unsupported, etc.)
        addCell(grid, gbc, row, VALUE_COLUMN, valueComponent, GridBagConstraints.WEST, true,
                valueType);

        return row + 1;
    }

    private static WrappingLabel labeledCell(String text, String description) {
        WrappingLabel label = new WrappingLabel(text);
        applyRowDescriptionTooltip(label, description);
        return label;
    }

    private static WrappingLabel labeledConstraintsCell(String text, String description) {
        WrappingLabel label = WrappingLabel.constraints(text);
        applyRowDescriptionTooltip(label, description);
        return label;
    }

    private static void applyRowDescriptionTooltip(JComponent component, String description) {
        String tip = ToolTips.wrapping(description);
        if (tip != null) {
            component.setToolTipText(tip);
        }
    }

    // Solid vertical rules spanning the header and data rows between the top and
    // bottom horizontal
    // lines.
    private void addColumnSeparator(ModuleConfigGridPanel grid, GridBagConstraints gbc,
            int startRow, int column, int rowSpan) {
        gbc.gridx = column;
        gbc.gridy = startRow;
        gbc.gridwidth = 1;
        gbc.gridheight = rowSpan;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.weightx = 0;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.VERTICAL;
        gbc.insets = new Insets(0, 0, 0, 0);
        grid.add(GridSeparators.verticalLine(), gbc);
        gbc.gridheight = 1;
    }

    private void addHorizontalLine(ModuleConfigGridPanel grid, GridBagConstraints gbc, int row) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = COLUMN_COUNT;
        gbc.gridheight = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.weightx = 1;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(0, 0, 0, 0);
        grid.add(GridSeparators.horizontalLine(), gbc);
        gbc.gridwidth = 1;
    }

    // Read only rows show the value as a plain label rather than a disabled input
    // widget, so
    // it's visually clear that it can't be edited here
    private static WrappingLabel readOnlyValueLabel(Object value) {
        return new WrappingLabel(value == null ? "" : String.valueOf(value));
    }

    // LIST/TABLE values get compact preview text, e.g. "[common, uncommon]" or
    // "fire -> 10, water -> [1, 2, 3]" for nested complex values.
    private WrappingLabel readOnlyValueLabel(TypeDefinition typeDef, Object value,
            EnumValuesProvider enumValuesProvider) {
        if (typeDef.isComplex()) {
            return new WrappingLabel(
                    StructuredText.formatValue(typeDef, value, enumValuesProvider));
        }
        return new WrappingLabel(StructuredText.formatValue(typeDef, value, enumValuesProvider));
    }

    private FormDialogButtonBar buildButtonBar() {
        if (editable) {
            return createButtonBar(new FormDialogAction("Cancel", this::dispose, false),
                    new FormDialogAction("OK", this::saveAndClose, true));
        }
        return createButtonBar(new FormDialogAction("Close", this::dispose, true));
    }

    ArgumentValueEditor argumentEditor(String name) {
        ArgumentValueEditor editor = argumentEditors.get(name);
        if (editor == null) {
            throw new IllegalArgumentException("No editor for argument \"" + name
                    + "\" on module \"" + action.getModuleId() + "\"");
        }
        return editor;
    }

    void confirmEdits() {
        saveAndClose();
    }

    private void saveAndClose() {
        Integer validatedSeedOffset = null;
        Map<String, Object> validatedArguments = new LinkedHashMap<>();
        try {
            if (seedOffsetEditor != null) {
                validatedSeedOffset = (Integer) seedOffsetEditor.getValue();
            }
            for (Map.Entry<String, ArgumentValueEditor> entry : argumentEditors.entrySet()) {
                validatedArguments.put(entry.getKey(), entry.getValue().getValue());
            }
            if (validatedSeedOffset != null) {
                action.setSeedOffset(validatedSeedOffset);
            }
            for (Map.Entry<String, Object> entry : validatedArguments.entrySet()) {
                action.setArgument(entry.getKey(), entry.getValue());
            }
        } catch (IllegalArgumentException ex) {
            InvalidInputDialogs.show(this, ex.getMessage());
            return;
        }

        dispose();
    }

    public static void show(Window owner, Action action, boolean editable,
            EnumValuesProvider enumValuesProvider) {
        ModuleConfigDialog dialog = new ModuleConfigDialog(owner, action, editable, enumValuesProvider);
        dialog.setVisible(true);
    }
}
