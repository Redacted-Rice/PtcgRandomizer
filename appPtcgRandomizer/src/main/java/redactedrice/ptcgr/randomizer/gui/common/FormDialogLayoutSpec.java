package redactedrice.ptcgr.randomizer.gui.common;

/** Max size and scroll policy for OutlinedFormDialog. */
public final class FormDialogLayoutSpec {
    public int maxWidth;
    public int maxHeight;
    public boolean allowHorizontalScroll;

    public FormDialogLayoutSpec(int maxWidth, int maxHeight, boolean allowHorizontalScroll) {
        this.maxWidth = maxWidth;
        this.maxHeight = maxHeight;
        this.allowHorizontalScroll = allowHorizontalScroll;
    }
}
