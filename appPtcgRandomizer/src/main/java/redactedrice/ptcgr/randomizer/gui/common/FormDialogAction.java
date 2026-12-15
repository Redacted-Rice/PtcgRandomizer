package redactedrice.ptcgr.randomizer.gui.common;

/** One button on the footer row of an OutlinedFormDialog. */
public final class FormDialogAction {
    public String label;
    public Runnable onClick;
    public boolean defaultButton;

    public FormDialogAction(String label, Runnable onClick, boolean defaultButton) {
        this.label = label;
        this.onClick = onClick;
        this.defaultButton = defaultButton;
    }
}
