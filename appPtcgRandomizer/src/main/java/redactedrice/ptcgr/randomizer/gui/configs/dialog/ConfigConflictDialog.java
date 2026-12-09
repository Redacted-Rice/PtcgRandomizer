package redactedrice.ptcgr.randomizer.gui.configs.dialog;

import java.awt.Component;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;

import redactedrice.ptcgr.configs.ConfigConflictApproach;
import redactedrice.ptcgr.configs.ConfigSections;

/** Overwrite/append when loading would change the current session. */
public final class ConfigConflictDialog {

    private static final String[] DIALOG_OPTIONS = {"Overwrite", "Append", "Cancel"};

    private ConfigConflictDialog() {
    }

    public static ConfigConflictApproach confirm(Component parent, String configLabel,
            ConfigSections conflicts, boolean partial) {
        if (!conflicts.hasAny()) {
            return ConfigConflictApproach.OVERWRITE;
        }

        StringBuilder message = new StringBuilder();
        message.append("Loading \"").append(configLabel).append("\" will change ");
        message.append(partial ? "the selected " : "your current ");
        message.append(describeConflictSections(conflicts)).append(".\n\n");
        message.append("Overwrite replaces those sections with the file.");
        message.append("\nAppend merges the file into what you already have.");
        String title = partial ? "Load Config Partially?" : "Load Config?";
        return showChoice(parent, title, message.toString());
    }

    private static ConfigConflictApproach showChoice(Component parent, String title, String message) {
        int choice = JOptionPane.showOptionDialog(parent, message, title, JOptionPane.DEFAULT_OPTION,
                JOptionPane.WARNING_MESSAGE, null, DIALOG_OPTIONS, DIALOG_OPTIONS[0]);
        if (choice == JOptionPane.CLOSED_OPTION || choice == 2) {
            return null;
        }
        return choice == 0 ? ConfigConflictApproach.OVERWRITE : ConfigConflictApproach.APPEND;
    }

    private static String describeConflictSections(ConfigSections sections) {
        List<String> labels = new ArrayList<>();
        if (sections.seed) {
            labels.add("seed");
        }
        if (sections.actions) {
            labels.add("selected modules");
        }
        if (sections.rules) {
            labels.add("rules");
        }
        if (labels.isEmpty()) {
            return "settings";
        }
        if (labels.size() == 1) {
            return labels.get(0);
        }
        StringBuilder formatted = new StringBuilder("sections:");
        for (String label : labels) {
            formatted.append("\n• ").append(label);
        }
        return formatted.toString();
    }
}
