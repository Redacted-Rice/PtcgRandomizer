package redactedrice.ptcgr.utils;

import java.awt.Component;
import java.util.List;

import javax.swing.JOptionPane;

import redactedrice.gbc.framework.utils.IOUtils;
import redactedrice.randomizer.utils.IssueTracker;

// Swing presentation for errors collected in IssueTracker.
// Does not log - IssueTracker logs immediately on add. Warnings are optional UI (see popup setting).
public final class IssuePresenter {
    private static boolean popupWarningsEnabled;

    private IssuePresenter() {
    }

    public static void setPopupWarningsEnabled(boolean enabled) {
        popupWarningsEnabled = enabled;
    }

    public static boolean isPopupWarningsEnabled() {
        return popupWarningsEnabled;
    }

    // Show collected warnings when popup is enabled, then clear warnings.
    public static void displayWarnings(Component parent, String handlingContext) {
        List<String> warnings = IssueTracker.getWarnings();
        if (popupWarningsEnabled && !warnings.isEmpty()) {
            showDialog(parent, handlingContext, warnings, JOptionPane.WARNING_MESSAGE);
        }
        IssueTracker.clearWarnings();
    }

    // Show collected errors (if any), then clear errors.
    public static void displayErrors(Component parent, String handlingContext) {
        List<String> errors = IssueTracker.getErrors();
        if (!errors.isEmpty()) {
            showDialog(parent, handlingContext, errors, JOptionPane.ERROR_MESSAGE);
        }
        IssueTracker.clearErrors();
    }

    // Show errors for a finished phase (if any), optional warning popup, then clear the store.
    public static void finishPhase(Component parent, String handlingContext) {
        List<String> errors = IssueTracker.getErrors();
        List<String> warnings = IssueTracker.getWarnings();
        if (!errors.isEmpty()) {
            showDialog(parent, handlingContext, errors, JOptionPane.ERROR_MESSAGE);
        }
        if (popupWarningsEnabled && !warnings.isEmpty()) {
            showDialog(parent, handlingContext, warnings, JOptionPane.WARNING_MESSAGE);
        }
        IssueTracker.clear();
    }

    private static void showDialog(Component parent, String handlingContext, List<String> messages,
            int messageType) {
        // No parent for tests and headless runs print to stderr instead of a dialog
        if (parent == null) {
            for (String message : messages) {
                System.err.println(handlingContext + ": " + message);
            }
            return;
        }

        StringBuilder dialogMessage = new StringBuilder();
        dialogMessage.append("The following issue(s) were encountered while handling ");
        dialogMessage.append(handlingContext);
        dialogMessage.append(":");
        for (String message : messages) {
            dialogMessage.append(IOUtils.NEWLINE);
            dialogMessage.append(message);
        }

        IOUtils.showScrollingMessageDialog(parent, dialogMessage.toString(),
                "Issue(s) encountered while handling " + handlingContext, messageType);
    }
}
