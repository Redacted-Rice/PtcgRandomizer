package redactedrice.ptcgr.randomizer.gui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import redactedrice.ptcgr.configs.Config;
import redactedrice.ptcgr.configs.ConfigMetadata;
import redactedrice.ptcgr.configs.ConfigMetadataFileType;
import redactedrice.ptcgr.configs.ConfigSections;
import redactedrice.ptcgr.configs.rules.RulesConfig;
import redactedrice.ptcgr.data.CardGroup;
import redactedrice.ptcgr.rules.Rules;

class RandomizerAppConfigHelperTest {
    @Test
    void detectSessionChangesIgnoresSeedWhenNotIncluded() {
        Config loaded = new Config("99", List.of(), List.of(), List.of(), RulesConfig.empty(),
                new ConfigMetadata(null, null, ConfigMetadataFileType.PRESET));
        ConfigSections selection = ConfigSections.FOR_FULL_LOAD;
        ConfigSections conflicts = RandomizerAppConfigHelper.detectSessionChanges(loaded, selection,
                "Random", List.of(), new Rules(), new CardGroup<>(), null);

        assertFalse(conflicts.seed);
        assertFalse(conflicts.actions);
    }

    @Test
    void detectSessionChangesNoConflictWhenIdle() {
        Config loaded = new Config("Random", List.of(), List.of(), List.of(), RulesConfig.empty());
        ConfigSections selection = ConfigSections.FOR_FULL_LOAD_NO_SEED;
        ConfigSections conflicts = RandomizerAppConfigHelper.detectSessionChanges(loaded, selection,
                "random", List.of(), new Rules(), new CardGroup<>(), null);

        assertFalse(conflicts.hasAny());
    }

    @Test
    void wouldChangeSeedWhenCurrentDiffers() {
        Config loaded = new Config("99", List.of(), List.of(), List.of(), RulesConfig.empty());

        assertTrue(RandomizerAppConfigHelper.wouldChangeSeed(loaded, "Random"));
    }
}