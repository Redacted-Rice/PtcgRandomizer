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
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.ListSelectionListener;

import redactedrice.ptcgr.randomizer.gui.RandomizerApp;
import redactedrice.ptcgr.randomizer.gui.presets.model.PresetsTableModel;

/** Preset and config files to load into the session. */
public class PresetsPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final int SECTION_SCROLL_WIDTH = 1000;
    private static final int SECTION_SCROLL_HEIGHT = 280;

    private final RandomizerApp app;
    private final File appRoot;
    private final PresetsTableModel presetsModel;
    private final PresetsTableModel configsModel;
    private PresetsTable presetsTable;
    private PresetsTable configsTable;

    public PresetsPanel(RandomizerApp app) {
        this.app = app;
        this.appRoot = app.getAppInstallDirectory();
        presetsModel = new PresetsTableModel();
        configsModel = new PresetsTableModel();
        presetsModel.setLoadedIndicatorLookup(entry -> app.loadedIndicatorFor(entry.getFile()));
        configsModel.setLoadedIndicatorLookup(entry -> app.loadedIndicatorFor(entry.getFile()));
        createUi();
        refreshFromDisk();
    }

    public void refreshFromDisk() {
        presetsModel.setRows(PresetsDirectory.scanPresets(appRoot));
        configsModel.setRows(PresetsDirectory.scanConfigs(appRoot));
        refreshLoadIndicators();
    }

    public void refreshLoadIndicators() {
        presetsModel.refreshLoadedIndicators();
        configsModel.refreshLoadedIndicators();
    }

    private void createUi() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        presetsTable = new PresetsTable(presetsModel);
        configsTable = new PresetsTable(configsModel);
        configureExclusiveSelection(presetsTable, configsTable);

        JPanel center = new JPanel(new GridBagLayout());
        GridBagConstraints section = new GridBagConstraints();
        section.gridx = 0;
        section.weightx = 1;
        section.fill = GridBagConstraints.BOTH;
        section.insets = new Insets(0, 0, 4, 0);

        section.gridy = 0;
        section.weighty = 1;
        center.add(createSection("Presets", presetsTable), section);

        section.gridy = 1;
        center.add(createSection("Configs", configsTable), section);

        add(center, BorderLayout.CENTER);

        JButton loadButton = new JButton("Load");
        loadButton.addActionListener(e -> loadSelected(false));
        JButton loadPartialButton = new JButton("Load Partial");
        loadPartialButton.addActionListener(e -> loadSelected(true));
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonRow.add(loadPartialButton);
        buttonRow.add(loadButton);
        add(buttonRow, BorderLayout.SOUTH);
    }

    private static void configureExclusiveSelection(PresetsTable presetsTable, PresetsTable configsTable) {
        presetsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        configsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ListSelectionListener clearConfigs = e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            if (presetsTable.getSelectedRow() >= 0) {
                configsTable.clearSelection();
            }
        };
        ListSelectionListener clearPresets = e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            if (configsTable.getSelectedRow() >= 0) {
                presetsTable.clearSelection();
            }
        };
        presetsTable.getSelectionModel().addListSelectionListener(clearConfigs);
        configsTable.getSelectionModel().addListSelectionListener(clearPresets);
    }

    private void loadSelected(boolean partial) {
        int presetRow = presetsTable.getSelectedRow();
        int configRow = configsTable.getSelectedRow();
        if (presetRow >= 0) {
            int modelRow = presetsTable.convertRowIndexToModel(presetRow);
            PresetEntry entry = presetsModel.getEntryAt(modelRow);
            app.loadPreset(entry, partial);
            return;
        }
        if (configRow >= 0) {
            int modelRow = configsTable.convertRowIndexToModel(configRow);
            PresetEntry entry = configsModel.getEntryAt(modelRow);
            app.loadUserConfig(entry, partial);
            return;
        }
        JOptionPane.showMessageDialog(SwingUtilities.getWindowAncestor(this),
                "Select a preset or config in the lists to load.", "Nothing Selected",
                JOptionPane.INFORMATION_MESSAGE);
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