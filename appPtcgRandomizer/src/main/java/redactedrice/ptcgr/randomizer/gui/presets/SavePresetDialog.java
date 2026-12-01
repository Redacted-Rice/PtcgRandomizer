package redactedrice.ptcgr.randomizer.gui.presets;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import redactedrice.ptcgr.randomizer.gui.common.FormDialogAction;
import redactedrice.ptcgr.randomizer.gui.common.FormDialogLayoutSpec;
import redactedrice.ptcgr.randomizer.gui.common.OutlinedFormDialog;
/** Preset name and description before saving a randomization preset file. */
public final class SavePresetDialog extends OutlinedFormDialog {
    private static final long serialVersionUID = 1L;

    private static final FormDialogLayoutSpec LAYOUT = new FormDialogLayoutSpec(420, 320, false);
    private static final int FORM_PADDING = 8;
    private static final int FIELD_WIDTH = 300;

    private final JTextField titleField;
    private final JTextArea descriptionArea;
    private final JCheckBox saveSeedBox;
    private boolean confirmed;

    private SavePresetDialog(Window owner) {
        super(owner, "Save Randomization Preset");

        titleField = new JTextField();
        titleField.setToolTipText("Optional short label shown in the preset list.");
        sizeFieldWidth(titleField, FIELD_WIDTH);

        descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setToolTipText("Optional notes about what this preset does.");
        sizeFieldWidth(descriptionArea, FIELD_WIDTH);

        saveSeedBox = new JCheckBox("Save seed", true);
        saveSeedBox.setToolTipText(
                "When checked, the preset file includes the seed used for this randomization.");

        assemble(LAYOUT, buildForm(), createButtonBar(
                new FormDialogAction("Cancel", this::dispose, false),
                new FormDialogAction("OK", this::confirmOk, true)));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(owner);
    }

    public static PresetMetadata show(Component parent) {
        if (parent == null) {
            return null;
        }
        Window owner = javax.swing.SwingUtilities.getWindowAncestor(parent);
        SavePresetDialog dialog = new SavePresetDialog(owner);
        dialog.setVisible(true);
        if (!dialog.confirmed) {
            return null;
        }
        return new PresetMetadata(dialog.saveSeedBox.isSelected(),
                trimToNull(dialog.titleField.getText()),
                trimToNull(dialog.descriptionArea.getText()));
    }

    private void confirmOk() {
        confirmed = true;
        dispose();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(
                BorderFactory.createEmptyBorder(FORM_PADDING, FORM_PADDING, FORM_PADDING, FORM_PADDING));

        GridBagConstraints labelConstraints = labelConstraints();
        GridBagConstraints fieldConstraints = fieldConstraints();
        int row = 0;
        addFormRow(form, labelConstraints, fieldConstraints, row++, "Title:", titleField);

        GridBagConstraints descriptionLabel = labelConstraints();
        descriptionLabel.anchor = GridBagConstraints.NORTHWEST;
        GridBagConstraints descriptionField = fieldConstraints();
        descriptionField.anchor = GridBagConstraints.NORTHWEST;
        addFormRow(form, descriptionLabel, descriptionField, row++, "Description:", descriptionArea);

        GridBagConstraints seedConstraints = fieldConstraintsForCheckbox();
        seedConstraints.gridy = row;
        form.add(saveSeedBox, seedConstraints);
        return form;
    }

    private static void sizeFieldWidth(javax.swing.JComponent field, int width) {
        Dimension preferred = field.getPreferredSize();
        field.setPreferredSize(new Dimension(width, preferred.height));
    }

    private static void addFormRow(JPanel form, GridBagConstraints labelConstraints,
            GridBagConstraints fieldConstraints, int row, String label, Component field) {
        labelConstraints.gridy = row;
        fieldConstraints.gridy = row;
        form.add(new JLabel(label), labelConstraints);
        form.add(field, fieldConstraints);
    }

    private static GridBagConstraints labelConstraints() {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(4, 0, 4, 8);
        return constraints;
    }

    private static GridBagConstraints fieldConstraints() {
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 1;
        constraints.weightx = 1;
        constraints.weighty = 0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.anchor = GridBagConstraints.WEST;
        constraints.insets = new Insets(4, 0, 4, 0);
        return constraints;
    }

    private static GridBagConstraints fieldConstraintsForCheckbox() {
        GridBagConstraints constraints = fieldConstraints();
        constraints.gridx = 0;
        constraints.gridwidth = 2;
        return constraints;
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}