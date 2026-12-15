package redactedrice.ptcgr.randomizer.gui.common;

import java.awt.Component;
import java.awt.Rectangle;

import javax.swing.JScrollPane;

// Suppresses focus-driven scrolling while the dialog is first shown and sized.
public class OutlinedFormScrollPane extends JScrollPane {
    private static final long serialVersionUID = 1L;

    private boolean suppressScrollRectToVisible = true;

    public OutlinedFormScrollPane(Component view) {
        super(view);
    }

    public void releaseInitialScrollLock() {
        suppressScrollRectToVisible = false;
    }

    @Override
    public void scrollRectToVisible(Rectangle rect) {
        if (!suppressScrollRectToVisible) {
            super.scrollRectToVisible(rect);
        }
    }
}
