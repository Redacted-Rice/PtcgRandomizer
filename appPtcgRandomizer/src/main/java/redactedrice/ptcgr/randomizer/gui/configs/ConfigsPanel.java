package redactedrice.ptcgr.randomizer.gui.configs;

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

import redactedrice.ptcgr.randomizer.gui.RandomizerAppConfigHelper;
import redactedrice.ptcgr.randomizer.gui.configs.model.ConfigEntry;
import redactedrice.ptcgr.randomizer.gui.configs.model.ConfigsTableModel;
import redactedrice.ptcgr.randomizer.gui.configs.table.ConfigsTable;

/** Preset and config files to load into the session. */
public class ConfigsPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final int SECTION_SCROLL_WIDTH = 1000;
    private static final int SECTION_SCROLL_HEIGHT = 280;

    private final RandomizerAppConfigHelper configHelper;
    private final File appRoot;
    private final ConfigsTableModel presetsModel;
    private final ConfigsTableModel configsModel;
    private ConfigsTable ConfigsTable;
    private ConfigsTable configsTable;

    public ConfigsPanel(RandomizerAppConfigHelper configHelper, File appRoot) {
        this.configHelper = configHelper;
        this.appRoot = appRoot;
        presetsModel = new ConfigsTableModel();
        configsModel = new ConfigsTableModel();
        presetsModel.setLoadedIndicatorLookup(
                entry -> configHelper.loadedIndicatorFor(entry.getFile()));
        configsModel.setLoadedIndicatorLookup(
                entry -> configHelper.loadedIndicatorFor(entry.getFile()));
        createUi();
        refreshFromDisk();
    }

    public void refreshFromDisk() {
        presetsModel.setRows(ConfigsSearcher.scanPresets(appRoot));
        configsModel.setRows(ConfigsSearcher.scanConfigs(appRoot));
        refreshLoadIndicators();
    }

    public void refreshLoadIndicators() {
        presetsModel.refreshLoadedIndicators();
        configsModel.refreshLoadedIndicators();
    }

    private void createUi() {
        setLayout(new BorderLayout(0, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        ConfigsTable = new ConfigsTable(presetsModel);
        configsTable = new ConfigsTable(configsModel);
        configureExclusiveSelection(ConfigsTable, configsTable);

        JPanel center = new JPanel(new GridBagLayout());
        GridBagConstraints section = new GridBagConstraints();
        section.gridx = 0;
        section.weightx = 1;
        section.fill = GridBagConstraints.BOTH;
        section.insets = new Insets(0, 0, 4, 0);

        section.gridy = 0;
        section.weighty = 1;
        center.add(createSection("Presets", ConfigsTable), section);

        section.gridy = 1;
        center.add(createSection("Configs", configsTable), section);

        add(center, BorderLayout.CENTER);

        JButton manuallyChooseFileButton = new JButton("Manually Choose File");
        manuallyChooseFileButton.setToolTipText(
                "Open a preset or config YAML from anywhere on disk and choose which sections to load.");
        manuallyChooseFileButton.addActionListener(e -> configHelper.choosePresetFileAndLoad(true));

        JButton saveAsPresetButton = new JButton("Save as Preset");
        saveAsPresetButton.setToolTipText(
                "Save a named preset file with optional title, description, and seed settings.");
        saveAsPresetButton.addActionListener(e -> configHelper.saveAsPreset());
        JButton loadPartialButton = new JButton("Load Partial");
        loadPartialButton.addActionListener(e -> loadSelected(true));
        JButton loadButton = new JButton("Load");
        loadButton.addActionListener(e -> loadSelected(false));
        JPanel loadActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        loadActions.add(saveAsPresetButton);
        loadActions.add(loadPartialButton);
        loadActions.add(loadButton);

        JPanel footer = new JPanel(new BorderLayout());
        footer.add(manuallyChooseFileButton, BorderLayout.WEST);
        footer.add(loadActions, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);
    }

    private static void configureExclusiveSelection(ConfigsTable ConfigsTable, ConfigsTable configsTable) {
        ConfigsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        configsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ListSelectionListener clearConfigs = e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            if (ConfigsTable.getSelectedRow() >= 0) {
                configsTable.clearSelection();
            }
        };
        ListSelectionListener clearPresets = e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            if (configsTable.getSelectedRow() >= 0) {
                ConfigsTable.clearSelection();
            }
        };
        ConfigsTable.getSelectionModel().addListSelectionListener(clearConfigs);
        configsTable.getSelectionModel().addListSelectionListener(clearPresets);
    }

    private void loadSelected(boolean partial) {
        int presetRow = ConfigsTable.getSelectedRow();
        int configRow = configsTable.getSelectedRow();
        if (presetRow >= 0) {
            int modelRow = ConfigsTable.convertRowIndexToModel(presetRow);
            ConfigEntry entry = presetsModel.getEntryAt(modelRow);
            configHelper.loadPreset(entry, partial);
            return;
        }
        if (configRow >= 0) {
            int modelRow = configsTable.convertRowIndexToModel(configRow);
            ConfigEntry entry = configsModel.getEntryAt(modelRow);
            configHelper.loadUserConfig(entry, partial);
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