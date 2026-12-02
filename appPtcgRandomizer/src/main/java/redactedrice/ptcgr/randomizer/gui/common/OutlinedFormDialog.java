package redactedrice.ptcgr.randomizer.gui.common;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Point;
import java.awt.Window;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.SwingUtilities;
import javax.swing.JViewport;

/**
 * Dialog shell with outlined scroll body, capped size, and ok & cancel button
 * row.
 */
public class OutlinedFormDialog extends JDialog {
    private static final long serialVersionUID = 1L;

    private static final int DIALOG_PADDING = 10;
    private static final int CONTENT_BUTTON_GAP = 4;

    protected final JPanel contentPanel;
    protected OutlinedFormScrollPane scrollPane;
    protected JPanel buttonPanel;
    protected JButton defaultButton;

    private JComponent measuredBody;

    protected OutlinedFormDialog(Window owner, String title) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setLayout(new BorderLayout());
        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(DIALOG_PADDING, DIALOG_PADDING,
                DIALOG_PADDING, DIALOG_PADDING));
        add(contentPanel, BorderLayout.CENTER);
    }

    protected final void assemble(FormDialogLayoutSpec spec, JComponent body,
            FormDialogButtonBar buttons) {
        measuredBody = body;
        scrollPane = new OutlinedFormScrollPane(topAlign(body));
        OutlinedScrollPane.applyOutline(scrollPane, spec.allowHorizontalScroll);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        contentPanel.add(scrollPane, BorderLayout.CENTER);

        buttonPanel = buttons.panel;
        defaultButton = buttons.defaultButton;
        if (defaultButton != null) {
            getRootPane().setDefaultButton(defaultButton);
        }
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(CONTENT_BUTTON_GAP, 0, 0, 0));
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        setResizable(true);
        pack();
        applySizeConstraints(spec);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                resetScrollPosition();
                scrollPane.releaseInitialScrollLock();
                SwingUtilities.invokeLater(() -> {
                    resetScrollPosition();
                    if (defaultButton != null) {
                        defaultButton.requestFocusInWindow();
                    }
                });
            }
        });
    }

    protected static JComponent topAlign(JComponent body) {
        JPanel wrapper = new JPanel(new GridBagLayout());
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        constraints.weightx = 1.0;
        constraints.weighty = 1.0;
        constraints.anchor = GridBagConstraints.NORTHWEST;
        constraints.fill = GridBagConstraints.NONE;
        wrapper.add(body, constraints);
        return wrapper;
    }

    protected static FormDialogButtonBar createButtonBar(FormDialogAction... actions) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        JButton defaultBtn = null;
        for (FormDialogAction action : actions) {
            JButton button = new JButton(action.label);
            button.addActionListener(event -> action.onClick.run());
            panel.add(button);
            if (action.defaultButton) {
                defaultBtn = button;
            }
        }
        return new FormDialogButtonBar(panel, defaultBtn);
    }

    @Override
    public void setVisible(boolean visible) {
        if (visible) {
            resetScrollPosition();
        }
        super.setVisible(visible);
    }

    protected final void resetScrollPosition() {
        if (scrollPane == null) {
            return;
        }
        JViewport viewport = scrollPane.getViewport();
        viewport.setViewPosition(new Point(0, 0));
        scrollPane.getVerticalScrollBar().setValue(0);
        scrollPane.getHorizontalScrollBar().setValue(0);
    }

    private void applySizeConstraints(FormDialogLayoutSpec spec) {
        Dimension bodyPref = scrollPreferredSize();
        scrollPane.setPreferredSize(bodyPref);
        pack();

        Dimension preferred = getPreferredSize();
        int width = Math.min(preferred.width, spec.maxWidth);

        if (preferred.height > spec.maxHeight) {
            int chromeHeight = preferred.height - bodyPref.height;
            int scrollHeight = spec.maxHeight - chromeHeight;
            scrollPane.setPreferredSize(
                    new Dimension(bodyPref.width, Math.max(0, scrollHeight)));
            pack();
            preferred = getPreferredSize();
            bodyPref = scrollPreferredSize();
            resetScrollPosition();
        }

        int height = Math.min(preferred.height, spec.maxHeight);

        Dimension slack = scrollBarSlack(bodyPref.width, bodyPref.height);
        setSize(new Dimension(Math.min(width + slack.width, spec.maxWidth + slack.width),
                Math.min(height + slack.height, spec.maxHeight)));
        resetScrollPosition();
    }

    private Dimension scrollPreferredSize() {
        Dimension bodyPref = measuredBody.getPreferredSize();
        Insets border = scrollPane.getBorder().getBorderInsets(scrollPane);
        return new Dimension(bodyPref.width + border.left + border.right,
                bodyPref.height + border.top + border.bottom);
    }

    private Dimension scrollBarSlack(int scrollPaneWidth, int scrollPaneHeight) {
        Component view = scrollPane.getViewport().getView();
        if (view == null || scrollPaneWidth <= 0 || scrollPaneHeight <= 0) {
            return new Dimension(0, 0);
        }

        Dimension viewSize = view.getPreferredSize();
        JScrollBar verticalBar = scrollPane.getVerticalScrollBar();
        JScrollBar horizontalBar = scrollPane.getHorizontalScrollBar();
        int verticalBarWidth = verticalBar.getPreferredSize().width;
        int horizontalBarHeight = horizontalBar.getPreferredSize().height;

        Insets insets = scrollPane.getInsets();
        int viewportWidth = scrollPaneWidth - insets.left - insets.right;
        int viewportHeight = scrollPaneHeight - insets.top - insets.bottom;
        if (viewportWidth <= 0 || viewportHeight <= 0) {
            return new Dimension(0, 0);
        }

        int extraWidth = 0;
        int extraHeight = 0;
        if (viewSize.height > viewportHeight) {
            extraWidth += verticalBarWidth;
            viewportWidth -= verticalBarWidth;
        }
        if (viewSize.width > viewportWidth) {
            extraHeight += horizontalBarHeight;
        }
        return new Dimension(extraWidth, extraHeight);
    }
}