package redactedrice.ptcgr.randomizer.gui.presets;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

import redactedrice.ptcgr.randomizer.gui.RandomizerApp;
import redactedrice.ptcgr.randomizer.gui.presets.model.PresetsTableModel;

/** Preset configurations to load and apply in one step. */
public class PresetsPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final int SECTION_SCROLL_WIDTH = 1000;
    private static final int SECTION_SCROLL_HEIGHT = 360;

    private final RandomizerApp app;
    private final File presetsDir;
    private final PresetsTableModel presetsModel;
    private PresetsTable presetsTable;

    public PresetsPanel(RandomizerApp app) {
        this.app = app;
        this.presetsDir = app.getPresetsDir();
        presetsModel = new PresetsTableModel();
        createUi();
        refreshFromDisk();
    }

    public void refreshFromDisk() {
        presetsModel.setRows(PresetsDirectory.scan(presetsDir));
    }

    private void createUi() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        presetsTable = new PresetsTable(presetsModel);
        JPanel section = createSection("Presets", presetsTable);
        add(section, BorderLayout.CENTER);

        JButton loadButton = new JButton("Load");
        loadButton.addActionListener(e -> loadSelectedPreset(false));
        JButton loadPartialButton = new JButton("Load Partial");
        loadPartialButton.addActionListener(e -> loadSelectedPreset(true));
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonRow.add(loadPartialButton);
        buttonRow.add(loadButton);
        add(buttonRow, BorderLayout.SOUTH);
    }

    private void loadSelectedPreset(boolean partial) {
        int viewRow = presetsTable.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this),
                    "Select a preset in the list to load.", "No Preset Selected",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = presetsTable.convertRowIndexToModel(viewRow);
        PresetEntry entry = presetsModel.getEntryAt(modelRow);
        app.loadPreset(entry, partial);
    }

    private static JPanel createSection(String title, JTable table) {
        JPanel section = new JPanel(new GridBagLayout());
        section.setBorder(BorderFactory.createTitledBorder(title));

        GridBagConstraints tableConstraints = new GridBagConstraints();
        tableConstraints.gridx = 0;
        tableConstraints.gridy = 0;
        tableConstraints.weightx = 1;
        tableConstraints.weighty = 1;
        tableConstraints.fill = GridBagConstraints.BOTH;
        tableConstraints.insets = new Insets(0, 4, 4, 4);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(SECTION_SCROLL_WIDTH, SECTION_SCROLL_HEIGHT));
        section.add(scrollPane, tableConstraints);
        return section;
    }
}