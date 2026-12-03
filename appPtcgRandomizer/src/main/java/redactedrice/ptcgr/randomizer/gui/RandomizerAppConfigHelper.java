package redactedrice.ptcgr.randomizer.gui;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import javax.swing.JOptionPane;

import redactedrice.ptcgr.configs.Config;
import redactedrice.ptcgr.configs.ConfigConflictApproach;
import redactedrice.ptcgr.configs.ConfigSections;
import redactedrice.ptcgr.configs.YamlIO;
import redactedrice.ptcgr.configs.modules.ActionConfig;
import redactedrice.ptcgr.configs.rules.RulesConfig;
import redactedrice.ptcgr.data.CardGroup;
import redactedrice.ptcgr.data.MonsterCard;
import redactedrice.ptcgr.randomizer.actions.Action;
import redactedrice.ptcgr.randomizer.actions.ActionBank;
import redactedrice.ptcgr.randomizer.gui.configs.dialog.ConfigConflictDialog;
import redactedrice.ptcgr.randomizer.gui.configs.dialog.LoadSectionsDialog;
import redactedrice.ptcgr.randomizer.gui.configs.model.ConfigEntry;
import redactedrice.ptcgr.randomizer.gui.configs.model.LoadedIndicatorState;
import redactedrice.ptcgr.rules.Rules;
import redactedrice.ptcgr.utils.IssuePresenter;
import redactedrice.randomizer.utils.IssueTracker;

/** Load, apply, clear, and conflict prompts for app configs and presets. */
public final class RandomizerAppConfigHelper {

    private final RandomizerApp app;

    private File loadedConfigFile;
    private Config loadedSessionBaseline;
    private ConfigSections loadedAppliedSections;
    private boolean loadedConfigIncludeSeed;
    private boolean loadedAfterMergeAppend;

    public RandomizerAppConfigHelper(RandomizerApp app) {
        this.app = app;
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
                app.getRandomizer().getActionBank(), loadedConfigIncludeSeed).hasAny();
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
        Config loaded = readConfigFromFile(configFile, true);
        if (loaded == null) {
            return;
        }
        ConfigSections sections = ConfigSections.FOR_FULL_LOAD;
        applyLoadedConfig(loaded, sections, ConfigConflictApproach.OVERWRITE, true);
        verifyLoadedConfigActions(loaded);
        IssuePresenter.finishPhase(app.getMainFrame(), "config load");
        markConfigLoaded(configFile, true, sections, ConfigConflictApproach.OVERWRITE,
                new ConfigSections(false, false, false));
    }

    public void loadPreset(ConfigEntry entry, boolean partial) {
        loadConfigFromSource(entry.getFile(), entry.getDisplayName(), false, partial);
    }

    public void loadUserConfig(ConfigEntry entry, boolean partial) {
        loadConfigFromSource(entry.getFile(), entry.getDisplayName(), true, partial);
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

    void loadConfigFromSource(File configFile, String displayName, boolean includeSeed,
            boolean partial) {
        if (!ensureRomLoadedForConfig()) {
            return;
        }

        Config loaded = readConfigFromFile(configFile, includeSeed);
        if (loaded == null) {
            return;
        }

        ConfigSections sections = chooseLoadSections(loaded, includeSeed, partial);
        if (sections == null) {
            return;
        }
        if (!loaded.hasLoadableSections(includeSeed)) {
            JOptionPane.showMessageDialog(app.getMainFrame(),
                    "This file does not contain any loadable sections.", "Nothing to Load",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        ConfigSections conflicts = detectSessionChanges(loaded, sections,
                app.getSeedField().getText(), app.getDualPanel().getSelectedActions(),
                app.getRandomizer().getRules(), app.getRandomizer().getReferenceMonsterCards(),
                app.getRandomizer().getActionBank(), includeSeed);
        ConfigConflictApproach approach = ConfigConflictDialog.confirm(app.getMainFrame(),
                displayName, conflicts, partial);
        if (approach == null) {
            return;
        }
        applyLoadedConfig(loaded, sections, approach, includeSeed);
        app.getRulesPanel().refresh();
        finishConfigLoad(loaded, includeSeed);
        showConfigLoadedSuccess(displayName, includeSeed);
        markConfigLoaded(configFile, includeSeed, sections, approach, conflicts);
    }

    private void markConfigLoaded(File configFile, boolean includeSeed, ConfigSections appliedSections,
            ConfigConflictApproach approach, ConfigSections conflictsBeforeApply) {
        if (configFile == null || appliedSections == null || approach == null) {
            return;
        }
        try {
            loadedConfigFile = configFile.getCanonicalFile();
        } catch (IOException ignored) {
            loadedConfigFile = configFile.getAbsoluteFile();
        }
        loadedConfigIncludeSeed = includeSeed;
        loadedAppliedSections = appliedSections;
        loadedAfterMergeAppend = approach == ConfigConflictApproach.APPEND
                && conflictsBeforeApply != null && conflictsBeforeApply.hasAny();
        loadedSessionBaseline = snapshotCurrentConfig();
        app.refreshConfigLoadIndicators();
    }

    private void clearLoadedConfigTracking() {
        loadedConfigFile = null;
        loadedSessionBaseline = null;
        loadedAppliedSections = null;
        loadedAfterMergeAppend = false;
        app.refreshConfigLoadIndicators();
    }

    private Config snapshotCurrentConfig() {
        return Config.fromAppState(app.getSeedField().getText(), app.getDualPanel().getSelectedActions(),
                app.getRandomizer().getActionBank(), app.getRandomizer().getRules(),
                app.getRandomizer().getReferenceMonsterCards());
    }

    static ConfigSections detectSessionChanges(Config loaded, ConfigSections selection,
            String currentSeed, List<Action> selectedActions, Rules rules,
            CardGroup<MonsterCard> cards, ActionBank actionBank, boolean includeSeed) {
        Objects.requireNonNull(loaded, "loaded");
        Objects.requireNonNull(selection, "selection");
        boolean seed = includeSeed && selection.seed && loaded.hasSeed()
                && wouldChangeSeed(loaded, currentSeed);
        boolean rulesConflict = selection.rules && loaded.hasRules()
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
            ConfigConflictApproach approach, boolean includeSeed) {
        boolean overwrite = approach == ConfigConflictApproach.OVERWRITE;
        if (includeSeed && sections.seed && loaded.hasSeed()) {
            app.getSeedField().setText(loaded.getSeed());
        }
        if (sections.rules && loaded.hasRules()) {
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

    private ConfigSections chooseLoadSections(Config loaded, boolean includeSeed, boolean partial) {
        if (!partial) {
            return includeSeed ? ConfigSections.FOR_FULL_LOAD : ConfigSections.FOR_FULL_LOAD_NO_SEED;
        }
        return LoadSectionsDialog.show(app.getMainFrame(), loaded, includeSeed, "Load Partial",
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

    private Config readConfigFromFile(File configFile, boolean includeSeed) {
        String failedTitle = includeSeed ? "Config Load Failed" : "Preset Load Failed";
        String issuePhase = includeSeed ? "config load" : "preset load";
        try {
            IssueTracker.clear();
            Map<String, Object> yaml = YamlIO.load(configFile);
            Config loaded = Config.readFromLoadedYamlMap(yaml, configFile.getName());
            if (!loaded.isValid()) {
                IssuePresenter.finishPhase(app.getMainFrame(), issuePhase);
                JOptionPane.showMessageDialog(app.getMainFrame(),
                        "The file could not be loaded.\nSee warnings for details.", failedTitle,
                        JOptionPane.ERROR_MESSAGE);
                return null;
            }
            return loaded;
        } catch (IOException ioError) {
            ioError.printStackTrace();
            JOptionPane.showMessageDialog(app.getMainFrame(), ioError.getMessage(), failedTitle,
                    JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void finishConfigLoad(Config loaded, boolean includeSeed) {
        verifyLoadedConfigActions(loaded);
        IssuePresenter.finishPhase(app.getMainFrame(), includeSeed ? "config load" : "preset load");
        app.getRulesPanel().refresh();
        app.getSupportPanel().refresh();
    }

    private void showConfigLoadedSuccess(String configLabel, boolean includeSeed) {
        String title = includeSeed ? "Config Loaded" : "Preset Loaded";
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
        RulesConfig target = loaded.hasRules() ? loaded.getRulesConfig() : RulesConfig.empty();
        return !Objects.equals(current.convertToYamlMap(), target.convertToYamlMap());
    }
}