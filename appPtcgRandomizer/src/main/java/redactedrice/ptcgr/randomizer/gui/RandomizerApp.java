package redactedrice.ptcgr.randomizer.gui;

import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import java.awt.BorderLayout;
import javax.swing.JPanel;

import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.io.File;
import java.io.IOException;
import javax.swing.JTabbedPane;
import javax.swing.JLabel;
import javax.swing.JCheckBox;
import javax.swing.border.EmptyBorder;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.JOptionPane;

import java.awt.FlowLayout;

import redactedrice.ptcgr.randomizer.RandomizerCore;
import redactedrice.ptcgr.randomizer.launch.CommandLineArgs;
import redactedrice.ptcgr.randomizer.launch.LaunchUtils;
import redactedrice.ptcgr.randomizer.Settings;
import redactedrice.ptcgr.randomizer.gui.dualselector.table.DualTableSelector;
import redactedrice.ptcgr.randomizer.gui.configs.ConfigsPanel;
import redactedrice.ptcgr.randomizer.gui.configs.dialog.ConfigMetadata;
import redactedrice.ptcgr.randomizer.gui.configs.dialog.SavePresetDialog;
import redactedrice.ptcgr.randomizer.gui.configs.model.ConfigEntry;
import redactedrice.ptcgr.randomizer.gui.rules.RulesPanel;
import redactedrice.ptcgr.randomizer.gui.support.SupportPanel;
import redactedrice.ptcgr.utils.FileExtensionUtils;
import redactedrice.ptcgr.utils.IssuePresenter;
import redactedrice.ptcgr.configs.YamlIO;

import redactedrice.ptcgr.configs.AppPreferences;
import redactedrice.ptcgr.configs.Config;
import redactedrice.ptcgr.configs.ConfigMetadataFileType;
import redactedrice.ptcgr.randomizer.gui.configs.model.LoadedIndicatorState;
import redactedrice.randomizer.utils.LogLevel;
import redactedrice.randomizer.utils.Logger;

import java.util.List;

public class RandomizerApp {
    private static final String OPEN_ROM_TEXT = "Open ROM";
    private static final String OPEN_NEW_ROM_TEXT = "Open New ROM";

    private JFrame frmTradingCard;
    private JFileChooser openRomChooser;
    private JFileChooser saveRomChooser;
    private JFileChooser saveConfigChooser;
    private JButton openRomButton;

    private RandomizerCore randomizer;
    private AppPreferences appPreferences;
    private String lastOpenedRomPath;
    private JCheckBox saveLogDetailsBox;
    private JCheckBox saveSettingsBox;
    private JTextField saveSetSeedVal;
    private ConfigsPanel configsPanel;
    private DualTableSelector dualPanel;
    private RulesPanel rulesPanel;
    private SupportPanel supportPanel;

    private final CommandLineArgs launchOptions;
    private RandomizerAppConfigHelper configHelper;

    public void showWindow() {
        frmTradingCard.setVisible(true);
    }

    /**
     * Create the application.
     */
    public RandomizerApp(CommandLineArgs launchOptions) {
        this.launchOptions = launchOptions;
        initialize();
    }

    /**
     * Initialize the contents of the frame.
     */
    private void initialize() {
        frmTradingCard = new JFrame();
        frmTradingCard.setTitle("Pokemon Trading Card Game Randomizer");
        frmTradingCard.setBounds(100, 100, 1024, 768);
        frmTradingCard.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frmTradingCard.getContentPane().setLayout(new BorderLayout(0, 0));

        randomizer = new RandomizerCore(frmTradingCard);
        appPreferences = LaunchUtils.loadAppPreferences(frmTradingCard);
        applyDebugOptionsFromPreferences();
        lastOpenedRomPath = appPreferences.getLastRomPath();

        openRomChooser = new JFileChooser();
        saveRomChooser = new JFileChooser();
        saveConfigChooser = new JFileChooser();
        saveConfigChooser.setDialogTitle("Save Randomization Preset");
        saveConfigChooser.setFileFilter(new FileNameExtensionFilter("YAML files", "yaml", "yml"));

        applyFileChooserPreferences();
        applyWindowPreferences();

        JPanel saveRomPanel = new JPanel(new BorderLayout());
        saveRomPanel.setBorder(new EmptyBorder(4, 7, 4, 7));
        frmTradingCard.getContentPane().add(saveRomPanel, BorderLayout.SOUTH);
        JPanel saveRomControls = new JPanel(new FlowLayout(FlowLayout.CENTER, 7, 0));
        saveRomPanel.add(saveRomControls, BorderLayout.CENTER);

        saveLogDetailsBox = new JCheckBox("Log Randomizations");
        saveLogDetailsBox.setToolTipText(
                "Write a detailed log of randomization changes alongside the patch file.");
        saveRomControls.add(saveLogDetailsBox);
        saveLogDetailsBox.setSelected(appPreferences.isLogDetails());
        saveLogDetailsBox.addActionListener(e -> saveAppPreferencesQuietly());

        saveSettingsBox = new JCheckBox("Save Randomization Config");
        saveSettingsBox.setToolTipText(
                "Save the randomization config to a YAML file next to the patch file, using the same base name.");
        saveRomControls.add(saveSettingsBox);
        saveSettingsBox.setSelected(appPreferences.isSaveSettings());
        saveSettingsBox.addActionListener(e -> saveAppPreferencesQuietly());

        JPanel saveSetSeedPanel = new JPanel();
        saveRomControls.add(saveSetSeedPanel);
        saveSetSeedPanel.setLayout(new BorderLayout(0, 0));

        JLabel saveSetSeedLbl = new JLabel("Seed: ");
        saveSetSeedPanel.add(saveSetSeedLbl, BorderLayout.WEST);
        saveSetSeedLbl.setHorizontalAlignment(SwingConstants.TRAILING);

        saveSetSeedVal = new JTextField();
        saveSetSeedVal.setToolTipText(
                "Leave blank or put \"random\" for a random seed to be chosen. If the seed is a valid int, it will be used; Otherwise it is treated as a string and hashed into an int. The seed will be changed each time the rom is saved");
        saveSetSeedPanel.add(saveSetSeedVal);
        saveSetSeedVal.setText("Random");
        saveSetSeedVal.setColumns(10);

        JPanel randomizeBtnPanel = new JPanel();
        saveRomControls.add(randomizeBtnPanel);
        randomizeBtnPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 5, 5));

        JButton randomizeButton = new JButton("Randomize!");
        randomizeBtnPanel.add(randomizeButton);

        JButton saveAsPresetButton = new JButton("Save as Preset");
        saveAsPresetButton.setToolTipText(
                "Save a named preset file with optional title, description, and seed settings.");
        saveAsPresetButton.addActionListener(e -> saveAsPreset());
        JPanel saveAsPresetPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        saveAsPresetPanel.add(saveAsPresetButton);
        saveRomPanel.add(saveAsPresetPanel, BorderLayout.EAST);
        randomizeButton.addActionListener(event -> {
            try {
                if (!randomizer.isRomLoaded()) {
                    JOptionPane.showMessageDialog(frmTradingCard,
                            "A ROM must be loaded before randomizing.\nUse Open ROM to load one.",
                            "No ROM Loaded", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (dualPanel.getSelectedActions().isEmpty()) {
                    JOptionPane.showMessageDialog(frmTradingCard,
                            "Add at least one module to the selected list on the Detailed tab.",
                            "No Modules Selected", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                Settings settings = createSettingsFromState();

                int returnVal = saveRomChooser.showSaveDialog(frmTradingCard);
                if (returnVal == JFileChooser.APPROVE_OPTION) {
                    saveAppPreferencesQuietly();
                    File saveFile = FileExtensionUtils.ensureExtension(
                            saveRomChooser.getSelectedFile(), RandomizerCore.PATCH_FILE_EXTENSION);
                    if (saveSettingsBox.isSelected()) {
                        try {
                            writeRandomizationConfig(configFileBesidePatch(saveFile), settings,
                                    null);
                        } catch (IOException configError) {
                            configError.printStackTrace();
                            JOptionPane.showMessageDialog(frmTradingCard, configError.getMessage(),
                                    "Config Save Failed", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                    }
                    if (!randomizer.randomizeAndSaveRom(saveFile, settings,
                            dualPanel.getSelectedActions())) {
                        JOptionPane.showMessageDialog(frmTradingCard,
                                "Randomization failed. See the log for module errors; no patch was written.",
                                "Randomization Failed", JOptionPane.ERROR_MESSAGE);
                    }
                }
            } catch (IOException e1) {
                e1.printStackTrace();
                JOptionPane.showMessageDialog(frmTradingCard, e1.getMessage(),
                        "Randomization Failed", JOptionPane.ERROR_MESSAGE);
            } catch (RuntimeException e1) {
                e1.printStackTrace();
                JOptionPane.showMessageDialog(frmTradingCard, e1.getMessage(),
                        "Randomization Failed", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel openRomPanel = new JPanel(new BorderLayout());
        frmTradingCard.getContentPane().add(openRomPanel, BorderLayout.NORTH);
        JPanel openRomButtons = new JPanel(new FlowLayout(FlowLayout.CENTER, 7, 0));
        openRomPanel.add(openRomButtons, BorderLayout.CENTER);

        openRomButton = new JButton(OPEN_ROM_TEXT);
        openRomButton.addActionListener(event -> {
            int returnVal = openRomChooser.showOpenDialog(frmTradingCard);
            if (returnVal == JFileChooser.APPROVE_OPTION) {
                if (!randomizer.openRom(openRomChooser.getSelectedFile(), frmTradingCard)) {
                    JOptionPane.showMessageDialog(frmTradingCard,
                            "Could not open the selected ROM file.", "Open ROM Failed",
                            JOptionPane.ERROR_MESSAGE);
                } else {
                    lastOpenedRomPath = openRomChooser.getSelectedFile().getAbsolutePath();
                    updateRomLoadedState();
                    saveAppPreferencesQuietly();
                }
            }
        });
        openRomButtons.add(openRomButton);

        JButton clearConfigsButton = new JButton("Clear Configs");
        clearConfigsButton.setToolTipText(
                "Reset seed, selected modules, and rules back to their default values.");
        openRomButtons.add(clearConfigsButton);

        JButton debugOptionsButton = new JButton("Debug");
        debugOptionsButton.setToolTipText("Log level and warning popup options");
        debugOptionsButton.addActionListener(e -> DebugOptionsDialog.show(frmTradingCard,
                appPreferences, this::saveAppPreferencesQuietly));
        JPanel debugPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 7, 0));
        debugPanel.add(debugOptionsButton);
        openRomPanel.add(debugPanel, BorderLayout.EAST);

        JTabbedPane actionsTab = new JTabbedPane(JTabbedPane.TOP);
        frmTradingCard.getContentPane().add(actionsTab, BorderLayout.CENTER);

        configHelper = new RandomizerAppConfigHelper(this);

        configsPanel = new ConfigsPanel(this);
        actionsTab.addTab("Presets", null, configsPanel,
                "Load preset and config YAML files into the session");

        dualPanel = new DualTableSelector(randomizer.getActionBank(), appPreferences, this);
        actionsTab.addTab("Detailed", null, dualPanel, null);

        rulesPanel = new RulesPanel(randomizer, appPreferences, this);
        actionsTab.addTab("Rules", null, rulesPanel,
                "Move exclusions and assignments applied during randomization");

        supportPanel = new SupportPanel(randomizer.getActionBank());
        actionsTab.addTab("Support", null, supportPanel,
                "Prescripts and postscripts loaded with the randomizer");
        actionsTab.setSelectedComponent(configsPanel);

        actionsTab.addChangeListener(e -> {
            if (actionsTab.getSelectedComponent() == configsPanel) {
                configsPanel.refreshFromDisk();
            } else if (actionsTab.getSelectedComponent() == rulesPanel) {
                rulesPanel.refresh();
            } else if (actionsTab.getSelectedComponent() == supportPanel) {
                supportPanel.refresh();
            }
        });

        frmTradingCard.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveAppPreferencesQuietly();
            }
        });

        clearConfigsButton.addActionListener(event -> configHelper.clearToDefaults());

        openRomIfExists();
        configHelper.loadStartupConfigIfRequested();
    }

    JFrame getMainFrame() {
        return frmTradingCard;
    }

    RandomizerCore getRandomizer() {
        return randomizer;
    }

    DualTableSelector getDualPanel() {
        return dualPanel;
    }

    RulesPanel getRulesPanel() {
        return rulesPanel;
    }

    SupportPanel getSupportPanel() {
        return supportPanel;
    }

    JTextField getSeedField() {
        return saveSetSeedVal;
    }

    CommandLineArgs getLaunchOptions() {
        return launchOptions;
    }

    AppPreferences getAppPreferences() {
        return appPreferences;
    }

    private void applyFileChooserPreferences() {
        applyChooserDirectory(openRomChooser, appPreferences.getOpenRomDirectory());
        openRomChooser.setSelectedFile(appPreferences
                .resolveOpenRomFile(LaunchUtils.DEFAULT_ROM_NAME));

        applyChooserDirectory(saveRomChooser, appPreferences.getPatchDirectory());
        saveRomChooser.setSelectedFile(appPreferences.resolvePatchFile());

        applyChooserDirectory(saveConfigChooser, appPreferences.getSaveConfigDirectory());
        saveConfigChooser.setSelectedFile(appPreferences.resolveSaveConfigFile());

    }

    private void applyChooserDirectory(JFileChooser chooser, String directoryPath) {
        AppPreferences.applyChooserDirectory(chooser, directoryPath);
    }

    private void applyWindowPreferences() {
        Integer x = appPreferences.getWindowX();
        Integer y = appPreferences.getWindowY();
        Integer width = appPreferences.getWindowWidth();
        Integer height = appPreferences.getWindowHeight();
        if (x != null && y != null && width != null && height != null && width > 0 && height > 0) {
            frmTradingCard.setBounds(clampToVisibleScreen(new Rectangle(x, y, width, height)));
        }
    }

    private static Rectangle clampToVisibleScreen(Rectangle bounds) {
        Rectangle screen = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int width = Math.min(bounds.width, screen.width);
        int height = Math.min(bounds.height, screen.height);
        int x = Math.max(screen.x, Math.min(bounds.x, screen.x + screen.width - width));
        int y = Math.max(screen.y, Math.min(bounds.y, screen.y + screen.height - height));
        return new Rectangle(x, y, width, height);
    }

    public void saveAppPreferencesQuietly() {
        try {
            captureAppPreferencesFromUi().save();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private AppPreferences captureAppPreferencesFromUi() {
        Rectangle bounds = clampToVisibleScreen(frmTradingCard.getBounds());
        return AppPreferences.fromAppState(appPreferences.getLogLevel(), saveLogDetailsBox.isSelected(),
                appPreferences.isPopupWarnings(), saveSettingsBox.isSelected(), bounds.x, bounds.y,
                bounds.width, bounds.height,
                lastOpenedRomPath, openRomChooser.getCurrentDirectory(),
                openRomChooser.getSelectedFile(), saveRomChooser.getCurrentDirectory(),
                saveRomChooser.getSelectedFile(), saveConfigChooser.getCurrentDirectory(),
                saveConfigChooser.getSelectedFile(), rulesPanel.getExportUserRulesDirectory(),
                rulesPanel.getExportUserRulesSelectedFile(), dualPanel.getExportActionsDirectory(),
                dualPanel.getExportActionsSelectedFile());
    }

    private Settings createSettingsFromState() {
        Settings settings = new Settings();
        settings.setSeed(saveSetSeedVal.getText());
        settings.setLogDetails(saveLogDetailsBox.isSelected());
        settings.setLogLevel(appPreferences.getLogLevel());
        return settings;
    }

    private void saveAsPreset() {
        if (!randomizer.isRomLoaded()) {
            JOptionPane.showMessageDialog(frmTradingCard,
                    "A ROM must be loaded before saving a preset.\nUse Open ROM to load one.",
                    "No ROM Loaded", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (dualPanel.getSelectedActions().isEmpty()) {
            JOptionPane.showMessageDialog(frmTradingCard,
                    "Add at least one module to the selected list on the Detailed tab.",
                    "No Modules Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ConfigMetadata preset = SavePresetDialog.show(frmTradingCard);
        if (preset == null) {
            return;
        }

        int configReturnVal = saveConfigChooser.showSaveDialog(frmTradingCard);
        if (configReturnVal != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File configFile = FileExtensionUtils.ensureExtension(saveConfigChooser.getSelectedFile(),
                YamlIO.FILE_EXTENSION);
        try {
            writeRandomizationConfig(configFile, createSettingsFromState(), preset);
        } catch (IOException configError) {
            configError.printStackTrace();
            JOptionPane.showMessageDialog(frmTradingCard, configError.getMessage(),
                    "Preset Save Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        saveAppPreferencesQuietly();
        if (isUnderDirectory(configFile, getAppInstallDirectory())) {
            configsPanel.refreshFromDisk();
        }
    }

    private static boolean isUnderDirectory(File file, File directory) {
        if (file == null || directory == null || !directory.isDirectory()) {
            return false;
        }
        try {
            return file.getCanonicalFile().toPath().startsWith(directory.getCanonicalFile().toPath());
        } catch (IOException ignored) {
            return false;
        }
    }

    private static File configFileBesidePatch(File patchFile) {
        String path = patchFile.getPath();
        int extensionStart = path.lastIndexOf('.');
        String basePath = extensionStart >= 0 ? path.substring(0, extensionStart) : path;
        return new File(basePath + YamlIO.FILE_EXTENSION);
    }

    private void writeRandomizationConfig(File configFile, Settings settings, ConfigMetadata preset)
            throws IOException {
        String name = preset != null ? preset.name : null;
        String description = preset != null ? preset.description : null;
        boolean includeSeed = preset == null;
        Config config = Config.fromAppState(settings.getSeedString(), dualPanel.getSelectedActions(),
                randomizer.getActionBank(), randomizer.getRules(),
                randomizer.getReferenceMonsterCards(), name, description);
        ConfigMetadataFileType fileType =
                preset != null ? ConfigMetadataFileType.PRESET : ConfigMetadataFileType.CONFIG;
        YamlIO.save(configFile, config.convertToYamlMap(includeSeed, fileType));
    }

    private void applyDebugOptionsFromPreferences() {
        Logger.setMinLogLevel(appPreferences.getLogLevel());
        IssuePresenter.setPopupWarningsEnabled(appPreferences.isPopupWarnings());
    }

    public File getPresetsDir() {
        return randomizer.getPresetsDir();
    }

    public File getAppInstallDirectory() {
        return randomizer.getInstallDirectory();
    }

    public void loadPreset(ConfigEntry entry, boolean partial) {
        configHelper.loadPreset(entry, partial);
    }

    public void loadUserConfig(ConfigEntry entry, boolean partial) {
        configHelper.loadUserConfig(entry, partial);
    }

    public LoadedIndicatorState loadedIndicatorFor(File candidate) {
        return configHelper.loadedIndicatorFor(candidate);
    }

    void refreshConfigLoadIndicators() {
        if (configsPanel != null) {
            configsPanel.refreshLoadIndicators();
        }
    }

    private void openRomIfExists() {
        File rom = launchOptions.getStartupRomFile(appPreferences);
        if (rom.exists() && randomizer.openRom(rom, frmTradingCard)) {
            lastOpenedRomPath = rom.getAbsolutePath();
            updateRomLoadedState();
        }
    }

    private void updateRomLoadedState() {
        openRomButton.setText(randomizer.isRomLoaded() ? OPEN_NEW_ROM_TEXT : OPEN_ROM_TEXT);
        rulesPanel.refresh();
    }
}
