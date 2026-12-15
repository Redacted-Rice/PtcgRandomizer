package redactedrice.ptcgr.randomizer.gui.common;

import java.awt.Color;
import java.awt.Component;

import javax.swing.BorderFactory;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;

/** Line border and scroll bar policy shared with the module config dialog. */
public final class OutlinedScrollPane {
    static final Color LINE_COLOR = new Color(215, 215, 215);
    static final int LINE_WIDTH = 1;

    private OutlinedScrollPane() {
    }

    public static JScrollPane forView(Component view, boolean allowHorizontalScroll) {
        JScrollPane scrollPane = new JScrollPane(view);
        applyOutline(scrollPane, allowHorizontalScroll);
        return scrollPane;
    }

    public static void applyOutline(JScrollPane scrollPane, boolean allowHorizontalScroll) {
        scrollPane.setBorder(BorderFactory.createLineBorder(LINE_COLOR, LINE_WIDTH));
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(allowHorizontalScroll
                ? ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED
                : ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
    }
}
