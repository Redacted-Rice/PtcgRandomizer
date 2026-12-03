package redactedrice.ptcgr.randomizer.gui.configs.dialog;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import redactedrice.ptcgr.configs.Config;
import redactedrice.ptcgr.configs.ConfigSections;
import redactedrice.ptcgr.randomizer.gui.common.FormDialogAction;
import redactedrice.ptcgr.randomizer.gui.common.FormDialogLayoutSpec;
import redactedrice.ptcgr.randomizer.gui.common.OutlinedFormDialog;

/** Pick which config sections to load. */
public final class LoadSectionsDialog extends OutlinedFormDialog {
    private static final long serialVersionUID = 1L;

    private static final FormDialogLayoutSpec LAYOUT = new FormDialogLayoutSpec(440, 360, false);
    private static final int FORM_PADDING = 8;

    private final boolean showSeed;
    private final boolean showRules;
    private final boolean showActions;
    private final JCheckBox seedBox;
    private final JCheckBox rulesBox;
    private final JCheckBox actionsBox;
    private ConfigSections result;

    private LoadSectionsDialog(Window owner, Config loaded, boolean offerSeed, String dialogTitle,
            String sectionPrompt) {
        super(owner, dialogTitle);
        showSeed = offerSeed && loaded.hasSeed();
        showRules = loaded.hasRules();
        showActions = loaded.hasActionsSection();

        seedBox = showSeed ? new JCheckBox("Seed", true) : null;
        rulesBox = showRules ? new JCheckBox("Rules", true) : null;
        actionsBox = showActions ? new JCheckBox("Actions", true) : null;
        if (seedBox != null) {
            seedBox.setPreferredSize(new Dimension(120, 26));
        }
        if (rulesBox != null) {
            rulesBox.setPreferredSize(new Dimension(120, 26));
        }
        if (actionsBox != null) {
            actionsBox.setPreferredSize(new Dimension(120, 26));
        }

        assemble(LAYOUT, buildForm(sectionPrompt), createButtonBar(
                new FormDialogAction("Cancel", this::dispose, false),
                new FormDialogAction("OK", this::confirmOk, true)));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    public static ConfigSections show(Component parent, Config loaded, boolean offerSeed,
            String dialogTitle, String sectionPrompt) {
        if (parent == null || loaded == null) {
            return null;
        }
        if (!loaded.hasLoadableSections(offerSeed)) {
            return null;
        }
        Window owner = parent instanceof Window window ? window : SwingUtilities.getWindowAncestor(parent);
        LoadSectionsDialog dialog = new LoadSectionsDialog(owner, loaded, offerSeed, dialogTitle,
                sectionPrompt);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return dialog.result;
    }

    private void confirmOk() {
        boolean seed = showSeed && seedBox.isSelected();
        boolean rules = showRules && rulesBox.isSelected();
        boolean actions = showActions && actionsBox.isSelected();
        ConfigSections selection = new ConfigSections(seed, rules, actions);
        if (selection.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select at least one section.", getTitle(),
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        result = selection;
        dispose();
    }

    private JPanel buildForm(String sectionPrompt) {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(
                BorderFactory.createEmptyBorder(FORM_PADDING, FORM_PADDING, FORM_PADDING, FORM_PADDING));

        GridBagConstraints labelConstraints = new GridBagConstraints();
        labelConstraints.gridx = 0;
        labelConstraints.gridy = 0;
        labelConstraints.gridwidth = 2;
        labelConstraints.anchor = GridBagConstraints.WEST;
        labelConstraints.insets = new Insets(0, 0, 8, 0);
        form.add(new JLabel(sectionPrompt), labelConstraints);

        GridBagConstraints boxConstraints = new GridBagConstraints();
        boxConstraints.gridx = 0;
        boxConstraints.anchor = GridBagConstraints.WEST;
        boxConstraints.insets = new Insets(4, 0, 4, 0);

        int row = 1;
        if (seedBox != null) {
            boxConstraints.gridy = row++;
            form.add(seedBox, boxConstraints);
        }
        if (rulesBox != null) {
            boxConstraints.gridy = row++;
            form.add(rulesBox, boxConstraints);
        }
        if (actionsBox != null) {
            boxConstraints.gridy = row;
            form.add(actionsBox, boxConstraints);
        }
        return form;
    }
}