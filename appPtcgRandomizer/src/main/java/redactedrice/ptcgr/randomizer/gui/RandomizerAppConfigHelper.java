package redactedrice.ptcgr.randomizer.gui;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

import redactedrice.ptcgr.configs.AppPreferences;
import redactedrice.ptcgr.configs.Config;
import redactedrice.ptcgr.configs.ConfigConflictApproach;
import redactedrice.ptcgr.configs.ConfigMetadata;
import redactedrice.ptcgr.configs.ConfigMetadataFileType;
import redactedrice.ptcgr.configs.ConfigSections;
import redactedrice.ptcgr.configs.YamlIO;
import redactedrice.ptcgr.configs.modules.ActionConfig;
import redactedrice.ptcgr.configs.rules.RulesConfig;
import redactedrice.ptcgr.data.CardGroup;
import redactedrice.ptcgr.data.MonsterCard;
import redactedrice.ptcgr.randomizer.actions.Action;
import redactedrice.ptcgr.randomizer.actions.ActionBank;
import redactedrice.ptcgr.randomizer.gui.configs.ConfigsPanel;
import redactedrice.ptcgr.randomizer.gui.configs.dialog.ConfigConflictDialog;
import redactedrice.ptcgr.randomizer.gui.configs.dialog.LoadSectionsDialog;
import redactedrice.ptcgr.randomizer.gui.configs.dialog.SavePresetDialog;
import redactedrice.ptcgr.randomizer.Settings;
import redactedrice.ptcgr.utils.FileExtensionUtils;
import redactedrice.ptcgr.randomizer.gui.configs.model.ConfigEntry;
import redactedrice.ptcgr.randomizer.gui.configs.model.LoadedIndicatorState;
import redactedrice.ptcgr.rules.Rules;
import redactedrice.ptcgr.utils.IssuePresenter;
import redactedrice.randomizer.utils.IssueTracker;

/** Load, apply, clear, and conflict prompts for app configs and presets. */
public final class RandomizerAppConfigHelper {

    private final RandomizerApp app;
    private final JFileChooser saveConfigChooser;
    private final JFileChooser openPresetChooser;

    private ConfigsPanel configsPanel;

    private File loadedConfigFile;
    private Config loadedSessionBaseline;
    private ConfigSections loadedAppliedSections;
    private boolean loadedAfterMergeAppend;

    public RandomizerAppConfigHelper(RandomizerApp app) {
        this.app = app;
        saveConfigChooser = new JFileChooser();
        saveConfigChooser.setDialogTitle("Save Randomization Preset");
        saveConfigChooser.setFileFilter(new FileNameExtensionFilter("YAML files", "yaml", "yml"));
        openPresetChooser = new JFileChooser();
        openPresetChooser.setDialogTitle("Open Preset or Config");
        openPresetChooser.setFileFilter(new FileNameExtensionFilter("YAML files", "yaml", "yml"));
    }

    public void attachConfigsPanel(ConfigsPanel configsPanel) {
        this.configsPanel = configsPanel;
    }

    public void applySaveConfigChooserPreferences(AppPreferences preferences) {
        AppPreferences.applyChooserDirectory(saveConfigChooser, preferences.getSaveConfigDirectory());
        saveConfigChooser.setSelectedFile(preferences.resolveSaveConfigFile());
        AppPreferences.applyChooserDirectory(openPresetChooser, preferences.getSaveConfigDirectory());
        openPresetChooser.setSelectedFile(preferences.resolveSaveConfigFile());
    }

    public JFileChooser getSaveConfigChooser() {
        return saveConfigChooser;
    }

    public Settings createSettingsFromState() {
        Settings settings = new Settings();
        settings.setSeed(app.getSeedField().getText());
        settings.setLogDetails(app.isSaveLogDetailsSelected());
        settings.setLogLevel(app.getAppPreferences().getLogLevel());
        return settings;
    }

    public boolean trySaveConfigBesidePatch(File patchFile) {
        try {
            saveConfigBesidePatch(patchFile);
            return true;
        } catch (IOException configError) {
            configError.printStackTrace();
            JOptionPane.showMessageDialog(app.getMainFrame(), configError.getMessage(),
                    "Config Save Failed", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    public void saveConfigBesidePatch(File patchFile) throws IOException {
        writeSessionConfig(configBesidePatch(patchFile), createSettingsFromState(),
                app.getDualPanel().getSelectedActions(), app.getRandomizer().getActionBank(),
                app.getRandomizer().getRules(), app.getRandomizer().getReferenceMonsterCards(), null);
    }

    private static void writeSessionConfig(File configFile, Settings settings, List<Action> selectedActions,
            ActionBank actionBank, Rules rules, CardGroup<MonsterCard> monsterCards, ConfigMetadata metadata)
            throws IOException {
        Config config = Config.fromAppState(settings.getSeedString(), selectedActions, actionBank, rules,
                monsterCards, metadata);
        YamlIO.save(configFile, config.convertToYamlMap());
    }

    public static void writeRulesExport(File file, RulesConfig rulesConfig) throws IOException {
        YamlIO.save(file, Config.convertRulesOnlyToYamlMap(rulesConfig));
    }

    public static void writeActionsExport(File file, List<Action> actions, ActionBank actionBank)
            throws IOException {
        YamlIO.save(file, Config.convertActionsOnlyToYamlMap(actions, actionBank));
    }

    private static File configBesidePatch(File patchFile) {
        String path = patchFile.getPath();
        int extensionStart = path.lastIndexOf('.');
        String basePath = extensionStart >= 0 ? path.substring(0, extensionStart) : path;
        return new File(basePath + YamlIO.FILE_EXTENSION);
    }

    private void refreshConfigLoadIndicators() {
        if (configsPanel != null) {
            configsPanel.refreshLoadIndicators();
        }
    }

    private void refreshConfigsFromDisk() {
        if (configsPanel != null) {
            configsPanel.refreshFromDisk();
        }
    }

    public LoadedIndicatorState loadedIndicatorFor(File candidate) {
        if (loadedConfigFile == null || candidate == null || loadedSessionBaseline == null
                || loadedAppliedSections == null) {
            return LoadedIndicatorState.NOT_LOADED;
        }
        try {
            File canonicalCandidate = candidate.getCanonicalFile();
            if (!canonicalCandidate.equals(loadedConfigFile)) {
                return LoadedIndicatorState.NOT_LOADED;
            }
        } catch (IOException ignored) {
            if (!candidate.getAbsoluteFile().equals(loadedConfigFile)) {
                return LoadedIndicatorState.NOT_LOADED;
            }
        }
        if (loadedAfterMergeAppend) {
            return LoadedIndicatorState.LOADED_MODIFIED;
        }
        boolean modified = detectSessionChanges(loadedSessionBaseline, loadedAppliedSections,
                app.getSeedField().getText(), app.getDualPanel().getSelectedActions(),
                app.getRandomizer().getRules(), app.getRandomizer().getReferenceMonsterCards(),
                app.getRandomizer().getActionBank()).hasAny();
        return modified ? LoadedIndicatorState.LOADED_MODIFIED
                : LoadedIndicatorState.LOADED_UNCHANGED;
    }

    public void loadStartupConfigIfRequested() {
        if (!app.getLaunchOptions().isLoadConfigRequested()) {
            return;
        }
        File configFile = app.getLaunchOptions().getStartupConfigFile(app.getAppPreferences());
        if (configFile == null || !configFile.isFile()) {
            JOptionPane.showMessageDialog(app.getMainFrame(),
                    "Startup config file not found:\n" + configFile, "Config Load Failed",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        Config loaded = readConfigFromFile(configFile);
        if (loaded == null) {
            return;
        }
        ConfigSections sections = ConfigSections.FOR_FULL_LOAD;
        applyLoadedConfig(loaded, sections, ConfigConflictApproach.OVERWRITE);
        verifyLoadedConfigActions(loaded);
        IssuePresenter.finishPhase(app.getMainFrame(),
                loaded.isPreset() ? "preset load" : "config load");
        markConfigLoaded(configFile, loaded, sections, ConfigConflictApproach.OVERWRITE,
                new ConfigSections(false, false, false));
    }

    public void loadPreset(ConfigEntry entry, boolean partial) {
        loadConfigFromSource(entry.getFile(), entry.getDisplayName(), partial);
    }

    public void loadUserConfig(ConfigEntry entry, boolean partial) {
        loadConfigFromSource(entry.getFile(), entry.getDisplayName(), partial);
    }

    public void choosePresetFileAndLoad(boolean partial) {
        int returnVal = openPresetChooser.showOpenDialog(app.getMainFrame());
        if (returnVal != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File selected = openPresetChooser.getSelectedFile();
        if (selected == null || !selected.isFile()) {
            JOptionPane.showMessageDialog(app.getMainFrame(), "Choose a YAML preset or config file.",
                    "No File Selected", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        saveConfigChooser.setCurrentDirectory(openPresetChooser.getCurrentDirectory());
        saveConfigChooser.setSelectedFile(openPresetChooser.getSelectedFile());
        String label = displayNameForYamlFile(selected);
        loadConfigFromSource(selected, label, partial);
        app.saveAppPreferencesQuietly();
    }

    public void saveAsPreset() {
        if (!ensureRomLoadedForConfig()) {
            return;
        }
        if (app.getDualPanel().getSelectedActions().isEmpty()) {
            JOptionPane.showMessageDialog(app.getMainFrame(),
                    "Add at least one module to the selected list on the Detailed tab.",
                    "No Modules Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ConfigMetadata preset = SavePresetDialog.show(app.getMainFrame());
        if (preset == null) {
            return;
        }

        int configReturnVal = saveConfigChooser.showSaveDialog(app.getMainFrame());
        if (configReturnVal != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File configFile = FileExtensionUtils.ensureExtension(saveConfigChooser.getSelectedFile(),
                YamlIO.FILE_EXTENSION);
        try {
            writeSessionConfig(configFile, createSettingsFromState(),
                    app.getDualPanel().getSelectedActions(), app.getRandomizer().getActionBank(),
                    app.getRandomizer().getRules(), app.getRandomizer().getReferenceMonsterCards(), preset);
        } catch (IOException configError) {
            configError.printStackTrace();
            JOptionPane.showMessageDialog(app.getMainFrame(), configError.getMessage(),
                    "Preset Save Failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        app.saveAppPreferencesQuietly();
        if (isUnderDirectory(configFile, app.getAppInstallDirectory())) {
            refreshConfigsFromDisk();
        }
    }

    public void clearToDefaults() {
        int choice = JOptionPane.showConfirmDialog(app.getMainFrame(),
                "Reset seed, selected modules, and rules to their default values?",
                "Clear Configs", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        app.getSeedField().setText("Random");
        app.getDualPanel().setSelectedActions(List.of());
        app.getRandomizer().resetRulesToBundledDefaults(app.getMainFrame());
        app.getRulesPanel().refresh();
        app.saveAppPreferencesQuietly();
        clearLoadedConfigTracking();
    }

    void loadConfigFromSource(File configFile, String displayName, boolean partial) {
        if (!ensureRomLoadedForConfig()) {
            return;
        }
        LoadedConfigInfo info = readLoadedConfigInfo(configFile, displayName);
        if (info == null) {
            return;
        }
        ConfigSections sections = chooseLoadSections(info.config, partial);
        if (sections == null) {
            return;
        }
        if (!info.config.hasLoadableSections()) {
            JOptionPane.showMessageDialog(app.getMainFrame(),
                    "This file does not contain any loadable sections.", "Nothing to Load",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        ConfigSections conflicts = detectSessionChanges(info.config, sections,
                app.getSeedField().getText(), app.getDualPanel().getSelectedActions(),
                app.getRandomizer().getRules(), app.getRandomizer().getReferenceMonsterCards(),
                app.getRandomizer().getActionBank());
        ConfigConflictApproach approach = ConfigConflictDialog.confirm(app.getMainFrame(),
                info.displayName, conflicts, partial);
        if (approach == null) {
            return;
        }
        applyLoadedConfig(info.config, sections, approach);
        app.getRulesPanel().refresh();
        finishConfigLoad(info.config);
        markConfigLoaded(info.file, info.config, sections, approach, conflicts);
        showConfigLoadedSuccess(info.displayName, info.config);
    }

    private void markConfigLoaded(File configFile, Config loaded, ConfigSections appliedSections,
            ConfigConflictApproach approach, ConfigSections conflictsBeforeApply) {
        if (configFile == null || loaded == null || appliedSections == null || approach == null) {
            return;
        }
        try {
            loadedConfigFile = configFile.getCanonicalFile();
        } catch (IOException ignored) {
            loadedConfigFile = configFile.getAbsoluteFile();
        }
        loadedAppliedSections = appliedSections;
        loadedAfterMergeAppend = approach == ConfigConflictApproach.APPEND
                && conflictsBeforeApply != null && conflictsBeforeApply.hasAny();
        loadedSessionBaseline = snapshotCurrentConfig();
        refreshConfigLoadIndicators();
    }

    private void clearLoadedConfigTracking() {
        loadedConfigFile = null;
        loadedSessionBaseline = null;
        loadedAppliedSections = null;
        loadedAfterMergeAppend = false;
        refreshConfigLoadIndicators();
    }

    private Config snapshotCurrentConfig() {
        return Config.fromAppState(app.getSeedField().getText(), app.getDualPanel().getSelectedActions(),
                app.getRandomizer().getActionBank(), app.getRandomizer().getRules(),
                app.getRandomizer().getReferenceMonsterCards(), null);
    }

    static ConfigSections detectSessionChanges(Config loaded, ConfigSections selection,
            String currentSeed, List<Action> selectedActions, Rules rules,
            CardGroup<MonsterCard> cards, ActionBank actionBank) {
        Objects.requireNonNull(loaded, "loaded");
        Objects.requireNonNull(selection, "selection");
        boolean offerSeed = loaded.appliesSeedOnLoad();
        boolean seed = offerSeed && selection.seed && loaded.hasSeed()
                && wouldChangeSeed(loaded, currentSeed);
        boolean rulesConflict = selection.rules && loaded.hasLoadableRules()
                && wouldChangeRules(loaded, rules, cards);
        boolean actions = selection.actions && loaded.hasAddableActions()
                && wouldChangeActions(loaded, selectedActions, actionBank);
        return new ConfigSections(seed, rulesConflict, actions);
    }

    static boolean wouldChangeSeed(Config loaded, String currentSeed) {
        String targetSeed = loaded.hasSeed() ? loaded.getSeed().trim() : "Random";
        String current = currentSeed == null ? "" : currentSeed.trim();
        if (current.isEmpty()) {
            current = "Random";
        }
        return !current.equalsIgnoreCase(targetSeed);
    }

    private void applyLoadedConfig(Config loaded, ConfigSections sections,
            ConfigConflictApproach approach) {
        boolean overwrite = approach == ConfigConflictApproach.OVERWRITE;
        boolean offerSeed = loaded.appliesSeedOnLoad();
        if (offerSeed && sections.seed && loaded.hasSeed()) {
            app.getSeedField().setText(loaded.getSeed());
        }
        if (sections.rules && loaded.hasLoadableRules()) {
            if (overwrite) {
                app.getRandomizer().replaceRulesFromConfig(loaded.getRulesConfig());
            } else {
                app.getRandomizer().mergeRulesFromConfig(loaded.getRulesConfig());
            }
        }
        if (sections.actions && loaded.hasAddableActions()) {
            ActionBank actionBank = app.getRandomizer().getActionBank();
            loaded.checkRequiredScriptFingerprints(actionBank);
            List<Action> actions = loaded.getActions(actionBank);
            if (overwrite) {
                app.getDualPanel().setSelectedActions(actions);
            } else {
                app.getDualPanel().mergeSelectedActions(actions);
            }
        }
    }

    private void verifyLoadedConfigActions(Config loaded) {
        if (!loaded.hasAddableActions()) {
            return;
        }
        ActionBank actionBank = app.getRandomizer().getActionBank();
        loaded.checkRequiredScriptFingerprints(actionBank);
        loaded.checkScripts(actionBank);
    }

    private ConfigSections chooseLoadSections(Config loaded, boolean partial) {
        if (!partial) {
            return loaded.appliesSeedOnLoad() ? ConfigSections.FOR_FULL_LOAD
                    : ConfigSections.FOR_FULL_LOAD_NO_SEED;
        }
        return LoadSectionsDialog.show(app.getMainFrame(), loaded, "Load Partial",
                "Choose which sections to load from the file:");
    }

    private boolean ensureRomLoadedForConfig() {
        if (app.getRandomizer().isRomLoaded()) {
            return true;
        }
        JOptionPane.showMessageDialog(app.getMainFrame(),
                "A ROM must be loaded before loading a config.\nUse Open ROM to load one.",
                "No ROM Loaded", JOptionPane.WARNING_MESSAGE);
        return false;
    }

    private LoadedConfigInfo readLoadedConfigInfo(File configFile, String listLabel) {
        Config config = readConfigFromFile(configFile);
        if (config == null) {
            return null;
        }
        return LoadedConfigInfo.forLoad(configFile, config, listLabel);
    }

    private Config readConfigFromFile(File configFile) {
        String failedTitle = "Config Load Failed";
        String issuePhase = "config load";
        try {
            IssueTracker.clear();
            Map<String, Object> yaml = YamlIO.load(configFile);
            Config config = Config.readFromLoadedYamlMap(yaml, configFile.getName());
            if (config.isPreset()) {
                failedTitle = "Preset Load Failed";
                issuePhase = "preset load";
            }
            if (!config.isValid()) {
                IssuePresenter.finishPhase(app.getMainFrame(), issuePhase);
                JOptionPane.showMessageDialog(app.getMainFrame(),
                        "The file could not be loaded.\nSee warnings for details.", failedTitle,
                        JOptionPane.ERROR_MESSAGE);
                return null;
            }
            return config;
        } catch (IOException ioError) {
            ioError.printStackTrace();
            JOptionPane.showMessageDialog(app.getMainFrame(), ioError.getMessage(), failedTitle,
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void finishConfigLoad(Config loaded) {
        verifyLoadedConfigActions(loaded);
        IssuePresenter.finishPhase(app.getMainFrame(),
                loaded.isPreset() ? "preset load" : "config load");
        app.getRulesPanel().refresh();
        app.getSupportPanel().refresh();
    }

    private void showConfigLoadedSuccess(String configLabel, Config loaded) {
        String title = loaded.isPreset() ? "Preset Loaded" : "Config Loaded";
        JOptionPane.showMessageDialog(app.getMainFrame(), "Loaded successfully:\n" + configLabel, title,
                JOptionPane.INFORMATION_MESSAGE);
    }

    private static boolean wouldChangeActions(Config loaded, List<Action> selectedActions,
            ActionBank actionBank) {
        if (selectedActions == null || selectedActions.isEmpty()) {
            return false;
        }
        if (!loaded.hasAddableActions()) {
            return true;
        }
        return !actionsEquivalent(selectedActions, loaded.getActions(actionBank));
    }

    private static boolean actionsEquivalent(List<Action> left, List<Action> right) {
        if (left.size() != right.size()) {
            return false;
        }
        for (int i = 0; i < left.size(); i++) {
            Map<String, Object> leftNode = ActionConfig.fromAction(left.get(i)).convertToYamlMap();
            Map<String, Object> rightNode = ActionConfig.fromAction(right.get(i)).convertToYamlMap();
            if (!Objects.equals(leftNode, rightNode)) {
                return false;
            }
        }
        return true;
    }

    private static boolean wouldChangeRules(Config loaded, Rules rules, CardGroup<MonsterCard> cards) {
        RulesConfig current = RulesConfig.fromRules(rules, cards);
        RulesConfig target = loaded.hasLoadableRules() ? loaded.getRulesConfig() : RulesConfig.empty();
        return !Objects.equals(current.convertToYamlMap(), target.convertToYamlMap());
    }

    private static String displayNameForYamlFile(File file) {
        String displayName = file.getName();
        int extensionStart = displayName.lastIndexOf('.');
        if (extensionStart > 0) {
            displayName = displayName.substring(0, extensionStart);
        }
        try {
            Map<String, Object> root = YamlIO.load(file);
            ConfigMetadata metadata = ConfigMetadata.readFromYamlRoot(root, file.getName());
            if (metadata.name != null && !metadata.name.isBlank()) {
                displayName = metadata.name.trim();
            }
        } catch (IOException ignored) {
            // keep file based name
        }
        return displayName;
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
}