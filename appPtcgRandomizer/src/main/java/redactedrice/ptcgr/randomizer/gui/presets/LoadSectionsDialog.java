package redactedrice.ptcgr.randomizer.gui.presets;

import java.awt.Component;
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

    private static final FormDialogLayoutSpec LAYOUT = new FormDialogLayoutSpec(360, 240, false);
    private static final int FORM_PADDING = 8;

    private final boolean offerSeed;
    private final JCheckBox seedBox;
    private final JCheckBox rulesBox;
    private final JCheckBox actionsBox;
    private ConfigSections result;

    private LoadSectionsDialog(Window owner, Config loaded, boolean offerSeed, String dialogTitle,
            String sectionPrompt) {
        super(owner, dialogTitle);
        this.offerSeed = offerSeed && loaded.hasSeed();

        seedBox = new JCheckBox("Seed", this.offerSeed);
        rulesBox = new JCheckBox("Rules", loaded.hasRules());
        actionsBox = new JCheckBox("Actions", loaded.hasActionsSection());
        if (this.offerSeed) {
            seedBox.setEnabled(true);
        }
        configureAvailability(rulesBox, loaded.hasRules());
        configureAvailability(actionsBox, loaded.hasActionsSection());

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
        Window owner = parent instanceof Window window ? window : SwingUtilities.getWindowAncestor(parent);
        LoadSectionsDialog dialog = new LoadSectionsDialog(owner, loaded, offerSeed, dialogTitle,
                sectionPrompt);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
        return dialog.result;
    }

    private void confirmOk() {
        boolean seed = offerSeed && seedBox.isSelected();
        ConfigSections selection = new ConfigSections(seed, rulesBox.isSelected(),
                actionsBox.isSelected());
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
        if (offerSeed) {
            boxConstraints.gridy = row++;
            form.add(seedBox, boxConstraints);
        }
        boxConstraints.gridy = row++;
        form.add(rulesBox, boxConstraints);
        boxConstraints.gridy = row;
        form.add(actionsBox, boxConstraints);
        return form;
    }

    private static void configureAvailability(JCheckBox box, boolean available) {
        box.setEnabled(available);
        if (!available) {
            box.setSelected(false);
        }
    }
}