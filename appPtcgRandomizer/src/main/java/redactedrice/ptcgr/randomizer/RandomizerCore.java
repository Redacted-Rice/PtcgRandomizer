package redactedrice.ptcgr.randomizer;

import java.awt.Component;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import redactedrice.ptcgr.configs.Config;
import redactedrice.ptcgr.configs.YamlIO;
import redactedrice.ptcgr.configs.rules.RulesConfig;
import redactedrice.ptcgr.constants.PtcgRandomizerVersion;
import redactedrice.ptcgr.constants.DataSource;
import redactedrice.ptcgr.constants.DuplicateHandling;
import redactedrice.ptcgr.constants.MoveKind;
import redactedrice.ptcgr.constants.StageGrouping;
import redactedrice.ptcgr.constants.RandomizationApproach;
import redactedrice.ptcgr.constants.romenums.CardId;
import redactedrice.ptcgr.constants.romenums.CardType;
import redactedrice.ptcgr.constants.romenums.DeckId;
import redactedrice.ptcgr.constants.romenums.EnergyType;
import redactedrice.ptcgr.constants.romenums.EvolutionStage;
import redactedrice.ptcgr.constants.romenums.MoveCategory;
import redactedrice.ptcgr.constants.romenums.CardAiFlags;
import redactedrice.ptcgr.constants.romenums.CardAiInfo;
import redactedrice.ptcgr.constants.romenums.MoveEffectParam;
import redactedrice.ptcgr.constants.romenums.MoveEffectFlags1;
import redactedrice.ptcgr.constants.romenums.MoveEffectFlags2;
import redactedrice.ptcgr.constants.romenums.MoveEffectFlags3;
import redactedrice.ptcgr.constants.romenums.WeaknessResistanceFlags;
import redactedrice.ptcgr.data.CardGroup;
import redactedrice.ptcgr.data.MonsterCard;
import redactedrice.ptcgr.rules.Rules;
import redactedrice.ptcgr.randomizer.actions.Action;
import redactedrice.ptcgr.randomizer.actions.ActionBank;
import redactedrice.ptcgr.randomizer.gui.moduleconfig.ArgumentConstraintDescription;
import redactedrice.ptcgr.resources.PtcgBundledResources;
import redactedrice.ptcgr.rom.RomData;
import redactedrice.ptcgr.rom.RomIO;
import redactedrice.ptcgr.utils.IssuePresenter;
import redactedrice.randomizer.LuaRandomizerWrapper;
import redactedrice.randomizer.context.JavaContext;
import redactedrice.randomizer.lua.ExecutionRequest;
import redactedrice.randomizer.lua.ExecutionResult;
import redactedrice.randomizer.lua.requirements.CoreRequirements;
import redactedrice.randomizer.utils.IssueTracker;
import redactedrice.randomizer.utils.Logger;

public class RandomizerCore {
    static final String SEED_LOG_EXTENSION = ".seed.txt";
    static final String LOG_FILE_EXTENSION = ".log.txt";
    public static final String PATCH_FILE_EXTENSION = ".bps";
    public static final String DEFAULT_PATCH_BASE_NAME = "ptcg_randomized";

    private RomData romData;
    private final Rules rules = new Rules();
    private ActionBank actionBank;
    private LuaRandomizerWrapper luaRandomizer;
    private final PtcgBundledResources bundledResources;
    private final Component popupParent;

    public RandomizerCore(Component toCenterPopupsOn) {
        popupParent = toCenterPopupsOn;
        bundledResources = new PtcgBundledResources();
        bundledResources.installAll();
        setupLuaRandomizer();
        actionBank = new ActionBank(luaRandomizer);
        checkLoadedModuleArgumentConstraints(actionBank);
        loadBundledDefaultRules();
    }

    private void loadBundledDefaultRules() {
        resetRulesToBundledDefaults(popupParent);
    }

    /** Clears user rules and reloads the shipped unsupported-moves exclusions. */
    public void resetRulesToBundledDefaults(Component warningParent) {
        IssueTracker.clear();
        Component parent = warningParent != null ? warningParent : popupParent;
        try {
            File rulesFile = bundledResources.getUnsupportedMovesFile();
            Config loaded = Config.readFromLoadedYamlMap(YamlIO.load(rulesFile), "Unsupported moves");
            rules.clear();
            if (loaded.isValid() && loaded.hasRules()) {
                loaded.getRulesConfig().applyTo(rules, null);
            }
            rules.syncWithCards(getReferenceMonsterCards());
            IssuePresenter.displayWarnings(parent, "default rules");
        } catch (IOException e) {
            IssueTracker.addWarning("Failed to load bundled default rules: " + e.getMessage());
            IssuePresenter.displayWarnings(parent, "default rules");
        }
    }

    public ActionBank getActionBank() {
        return actionBank;
    }

    private void setupLuaRandomizer() {
        Logger.setEnabled(true);

        luaRandomizer = createLuaRandomizer(bundledResources);

        int loadedCount = luaRandomizer.getAvailableModules().size();
        if (loadedCount > 0) {
            System.out.println("Loaded " + loadedCount + " Lua modules");
        } else {
            System.out.println("No Lua modules found in "
                    + bundledResources.getModulesDir().getAbsolutePath());
        }

        // Already logged on add. Popup summarizes then clears the phase store
        IssuePresenter.finishPhase(popupParent, "module load");
    }

    private void checkLoadedModuleArgumentConstraints(ActionBank bank) {
        IssueTracker.clear();
        for (Action action : bank.get()) {
            ArgumentConstraintDescription.checkModuleConstraints(action.getModule());
        }
        IssuePresenter.displayWarnings(popupParent, "loaded module scripts");
    }

    public boolean isRomLoaded() {
        return romData != null;
    }

    public Rules getRules() {
        return rules;
    }

    public File getPresetsDir() {
        return bundledResources.getPresetsDir();
    }

    public File getInstallDirectory() {
        return bundledResources.getInstallDirectory();
    }

    public boolean openRom(File romFile, Component toCenterPopupsOn) {
        try {
            romData = RomIO.readFromFile(romFile, rules);
            IssueTracker.clear();
            rules.syncWithCards(getReferenceMonsterCards());
            IssuePresenter.displayWarnings(toCenterPopupsOn, "loaded rules");
            return true;
        } catch (IOException e) {
            romData = null;
            e.printStackTrace();
            return false;
        }
    }

    /** Merges rules from a loaded config file into the current session. */
    public void mergeRulesFromConfig(RulesConfig rulesConfig) {
        if (rulesConfig == null || !rulesConfig.hasAnySection()) {
            return;
        }
        rulesConfig.applyTo(rules, getReferenceMonsterCards());
        rules.syncWithCards(getReferenceMonsterCards());
    }

    /** Clears session rules and loads a full rules section from a preset or config file. */
    public void replaceRulesFromConfig(RulesConfig rulesConfig) {
        rules.clear();
        if (rulesConfig != null) {
            rulesConfig.applyTo(rules, getReferenceMonsterCards());
        }
        rules.syncWithCards(getReferenceMonsterCards());
    }

    public CardGroup<MonsterCard> getReferenceMonsterCards() {
        return romData != null ? romData.getReferenceMonsterCards() : null;
    }

    public boolean randomizeAndSaveRom(File romFile, Settings settings, List<Action> actions)
            throws IOException {
        if (!isRomLoaded() || !hasSelectedActions(actions)) {
            return false;
        }

        String romBasePath = romFile.getPath();
        romBasePath = romBasePath.substring(0, romBasePath.lastIndexOf('.'));

        Path seedFilePath = Path.of(romBasePath + SEED_LOG_EXTENSION);
        try (var seedFile = Files.newBufferedWriter(seedFilePath, StandardCharsets.UTF_8)) {
            String seedText = settings.getSeedString();
            String seedVal = String.valueOf(settings.getSeedValue());
            if (!seedText.equals(seedVal)) {
                seedFile.write("Text: \"" + seedText + "\", Numeric Equivalent: " + seedVal);
            } else {
                seedFile.write("Seed value: " + seedText);
            }
        }

        OutputStream detailLogStream = null;
        try {
            Logger.setMinLogLevel(settings.getLogLevel());
            if (settings.isLogDetails()) {
                detailLogStream = new FileOutputStream(romBasePath + LOG_FILE_EXTENSION);
                Logger.addStreamForAllLevels(detailLogStream);
            }

            if (!runRandomization(settings, actions)) {
                return false;
            }
            RomIO.writePatch(romData, romFile);
            return true;
        } finally {
            if (detailLogStream != null) {
                detailLogStream.close();
                Logger.clearAllStreams();
            }
            if (romData != null) {
                romData.discardModificationWorkspace();
            }
        }
    }

    private boolean runRandomization(Settings settings, List<Action> actions) {
        // get and store the base seed
        int seed = settings.getSeedValue();

        // Rebuild original from ROM bytes, reapply rules, then copy into modified so
        // each randomization is isolated from prior runs (and from any Lua writes to
        // original).
        IssueTracker.clear();
        romData.prepareForModification();

        JavaContext executionContext = new JavaContext();
        bindRandomizeContext(executionContext, romData.original, romData.modified,
                romData.baselineRules.copy());

        // Prepare execution requests for each module using GUI config values
        List<ExecutionRequest> executionRequests = new LinkedList<>();
        for (Action action : actions) {
            ExecutionRequest request = action.toExecutionRequest();
            if (luaRandomizer.getModule(request.getModuleId()) == null) {
                IssueTracker.addError("Module not found: " + request.getModuleId());
                continue;
            }
            executionRequests.add(request);
        }

        if (executionRequests.isEmpty()) {
            IssuePresenter.finishPhase(popupParent, "randomize");
            return false;
        }

        // Execute modules - failures are logged immediately via IssueTracker.addError
        List<ExecutionResult> results = luaRandomizer.executeModules(executionRequests, executionContext, seed);

        for (ExecutionResult result : results) {
            if (result.isSuccess()) {
                ExecutionRequest request = result.getRequest();
                if (request != null && request.usesSeed()) {
                    Logger.info("Module " + result.getModuleId() + " executed with seed "
                            + result.getSeedUsed());
                } else {
                    Logger.info("Module " + result.getModuleId() + " executed");
                }
            }
            // Failures already logged/collected when ModuleExecutor called
            // IssueTracker.addError
        }

        boolean success = !IssueTracker.hasErrors();
        IssuePresenter.finishPhase(popupParent, "randomize");
        return success;
    }

    private static boolean hasSelectedActions(List<Action> actions) {
        return actions != null && !actions.isEmpty();
    }

    // Same wrapper live setup and tests use. Registers shared context, then loads
    // modules.
    public static LuaRandomizerWrapper createLuaRandomizer(PtcgBundledResources resources) {
        if (resources == null) {
            throw new IllegalArgumentException("Resources cannot be null");
        }
        CoreRequirements requirements = new CoreRequirements();
        // We just use the PTCGR version instead of all 3 (PTCGR, URJ and URC) for
        // simplicity and since they are bundled together
        requirements.addCoreRequirement(PtcgRandomizerVersion.PLATFORM_KEY,
                PtcgRandomizerVersion.VERSION, true);
        LuaRandomizerWrapper wrapper = LuaRandomizerWrapper.forApp(resources.getRandomizerDir(),
                resources.getModulesDir(), requirements);
        // Register the shared context values for the wrapper
        registerSharedEnums(wrapper);
        registerSharedObjects(wrapper);
        registerSharedConfig(wrapper);
        IssueTracker.clear();
        wrapper.loadModules();
        return wrapper;
    }

    // Binds the executionContext. Merged later with the shared context.
    public static void bindRandomizeContext(JavaContext executionContext, RandomizationData original,
            RandomizationData modified, Rules rules) {
        if (executionContext == null) {
            throw new IllegalArgumentException("Execution context cannot be null");
        }
        executionContext.register("original", original);
        executionContext.register("modified", modified);
        executionContext.register("rules", rules);
    }

    // Shared by setup and tests so the curated register list lives in one place
    public static void registerSharedEnums(LuaRandomizerWrapper wrapper) {
        wrapper.registerSharedEnum(CardType.class);
        wrapper.registerSharedEnum(EnergyType.class,
                Map.of("FIRE", "Fire", "GRASS", "Grass", "LIGHTNING", "Lightning", "WATER", "Water",
                        "FIGHTING", "Fighting", "PSYCHIC", "Psychic", "COLORLESS", "Colorless",
                        "UNUSED_TYPE", "Unused Type"));
        wrapper.registerSharedEnum(WeaknessResistanceFlags.class,
                Map.of("COLORLESS", "Colorless", "PSYCHIC", "Psychic", "FIGHTING", "Fighting",
                        "WATER", "Water", "LIGHTNING", "Lightning", "GRASS", "Grass", "FIRE",
                        "Fire", "UNKNOWN_BIT_0", "Unknown Bit 0"));
        wrapper.registerSharedEnum(MoveEffectFlags1.class);
        wrapper.registerSharedEnum(MoveEffectFlags2.class);
        wrapper.registerSharedEnum(MoveEffectFlags3.class);
        wrapper.registerSharedEnum(CardAiInfo.class);
        wrapper.registerSharedEnum(CardAiFlags.class);
        wrapper.registerSharedEnum(MoveEffectParam.class);
        // Keep EvolutionStage under its class name for Lua scripts
        // (context.EvolutionStage)
        wrapper.registerSharedEnum(EvolutionStage.class);
        // User friendly aliases for HP pool table keys. Same canonical values under the
        // hood
        wrapper.registerSharedEnum("EvoStage", EvolutionStage.class,
                Map.of("BASIC", "Basic", "STAGE_1", "Second stage", "STAGE_2", "Third stage"));
        wrapper.registerSharedEnum("NumEvoStages", EvolutionStage.class, Map.of("BASIC", "No Evo",
                "STAGE_1", "Two-stage evo", "STAGE_2", "Three-stage evo"));
        wrapper.registerSharedEnum(RandomizationApproach.class,
                Map.of("FULLY_RANDOM", "Fully Random", "MINIMIZE_REPEATS", "Minimize Repeats"));
        wrapper.registerSharedEnum(DataSource.class, Map.of("CURRENT", "Current"));
        wrapper.registerSharedEnum(DuplicateHandling.class, Map.of("REMOVE_DUPLICATES",
                "Remove Duplicates", "KEEP_DUPLICATES", "Keep Duplicates"));
        wrapper.registerSharedEnum(StageGrouping.class, Map.of("ALL_TOGETHER", "All Together",
                "BY_STAGE", "By Stage", "BY_STAGE_AND_MAX_STAGE", "By Stage And Max Stage"));
        wrapper.registerSharedEnum(MoveKind.class,
                Map.of("ALL_MOVES", "All Moves", "ATTACKS", "Attacks", "POWERS", "Powers"));
        wrapper.registerSharedEnum(MoveCategory.class);
        wrapper.registerSharedEnum(DeckId.class);
        wrapper.registerSharedEnum(CardId.class);
    }

    /**
     * Non enum types published on shared context for Lua static fields/methods
     */
    public static void registerSharedObjects(LuaRandomizerWrapper wrapper) {
        wrapper.registerSharedObject("MonsterCard", MonsterCard.class);
    }

    /**
     * Configs that we use for the entire batch
     */
    public static void registerSharedConfig(LuaRandomizerWrapper wrapper) {
        wrapper.setSharedConfig(JavaContext.CHANGE_DETECTION_ACTIVE, true);
    }
}
