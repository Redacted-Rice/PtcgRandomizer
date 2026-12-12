package redactedrice.ptcgr.randomizer.gui.common;

import javax.swing.JButton;
import javax.swing.JPanel;

public final class FormDialogButtonBar {
    public final JPanel panel;
    public final JButton defaultButton;

    public FormDialogButtonBar(JPanel panel, JButton defaultButton) {
        this.panel = panel;
        this.defaultButton = defaultButton;
    }
}
