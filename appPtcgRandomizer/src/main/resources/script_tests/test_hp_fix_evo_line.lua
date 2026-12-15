-- Fix runs on CURRENT where the inversions live.
-- Branch cases use FIX_EVO_BRANCH_COMPLEX (1-3-0, 1-3-2, 1-2-4).
local card_sets = require("support.card_sets")

return {
    {
        name = "match_previous",
        module = "hp_fix_evo_line",
        args = {
            mode = "Match Previous",
        },
        originalCards = card_sets.STD_TEST_CARDS_ROM,
        modifiedCards = card_sets.STD_TEST_CARDS_CURRENT,
        expectCards = {
            -- Solo basics unchanged
            { id = "MONSTER_001", hp = 10 },
            { id = "MONSTER_002", hp = 20 },
            { id = "MONSTER_003_1", hp = 30 },
            { id = "MONSTER_004", hp = 100 },
            { id = "MONSTER_005", hp = 110 },
            { id = "MONSTER_006", hp = 120 },

            -- Inverted: evo raised to match basic
            { id = "MONSTER_010", hp = 80 },
            { id = "MONSTER_011", hp = 80 },
            -- Ordered: unchanged
            { id = "MONSTER_012", hp = 50 },
            { id = "MONSTER_013", hp = 60 },
            -- Split: later stages raised to the highest earlier value seen
            { id = "MONSTER_014", hp = 20 },
            { id = "MONSTER_015", hp = 80 },
            { id = "MONSTER_016", hp = 80 },
            { id = "MONSTER_017", hp = 100 },
            { id = "MONSTER_018_1", hp = 100 },
            { id = "MONSTER_019", hp = 100 },
        },
    },
    {
        name = "redistribute",
        module = "hp_fix_evo_line",
        args = {
            mode = "Redistribute",
        },
        originalCards = card_sets.STD_TEST_CARDS_ROM,
        modifiedCards = card_sets.STD_TEST_CARDS_CURRENT,
        expectCards = {
            -- Solo basics unchanged
            { id = "MONSTER_001", hp = 10 },
            { id = "MONSTER_002", hp = 20 },
            { id = "MONSTER_003_1", hp = 30 },
            { id = "MONSTER_004", hp = 100 },
            { id = "MONSTER_005", hp = 110 },
            { id = "MONSTER_006", hp = 120 },

            -- Inverted: swapped
            { id = "MONSTER_010", hp = 40 },
            { id = "MONSTER_011", hp = 80 },
            -- Ordered: unchanged
            { id = "MONSTER_012", hp = 50 },
            { id = "MONSTER_013", hp = 60 },
            -- Split: values redistributed up the line
            { id = "MONSTER_014", hp = 20 },
            { id = "MONSTER_015", hp = 10 },
            { id = "MONSTER_016", hp = 30 },
            { id = "MONSTER_017", hp = 40 },
            { id = "MONSTER_018_1", hp = 100 },
            { id = "MONSTER_019", hp = 80 },
        },
    },
    {
        name = "branch_individual_match_previous",
        module = "hp_fix_evo_line",
        args = {
            mode = "Match Previous",
            branchHandling = "Individual Branches",
        },
        cards = card_sets.FIX_EVO_BRANCH_COMPLEX,
        expectCards = {
            -- 1-3-0: each line raised to basic max (90)
            { id = "MONSTER_101_1", hp = 80 }, -- b
            { id = "MONSTER_101_2", hp = 90 }, -- b
            { id = "MONSTER_102", hp = 90 }, -- 1a
            { id = "MONSTER_105_1", hp = 100 }, -- 1b
            { id = "MONSTER_105_2", hp = 90 }, -- 1b
            { id = "MONSTER_104", hp = 90 }, -- 1c

            -- 1-3-2: 2b (70) stays below 1a (100)
            { id = "MONSTER_121", hp = 70 }, -- b
            { id = "MONSTER_122", hp = 50 }, -- b
            { id = "MONSTER_123", hp = 100 }, -- 1a
            { id = "MONSTER_124", hp = 70 }, -- 1a
            { id = "MONSTER_125_1", hp = 100 }, -- 2a
            { id = "MONSTER_125_2", hp = 100 }, -- 2a
            { id = "MONSTER_126_1", hp = 70 }, -- 1b
            { id = "MONSTER_127", hp = 70 }, -- 2b
            { id = "MONSTER_128", hp = 70 }, -- 1c

            -- 1-2-4: 2ba (90) and 2bb (70) stay below 1a (100)
            { id = "MONSTER_140", hp = 60 }, -- b
            { id = "MONSTER_141", hp = 100 }, -- 1a
            { id = "MONSTER_142", hp = 100 }, -- 2aa
            { id = "MONSTER_143", hp = 100 }, -- 2ab
            { id = "MONSTER_144_1", hp = 100 }, -- 2ab
            { id = "MONSTER_145_1", hp = 60 }, -- 1b
            { id = "MONSTER_145_2", hp = 60 }, -- 1b
            { id = "MONSTER_146_1", hp = 90 }, -- 2ba
            { id = "MONSTER_147", hp = 60 }, -- 2bb
        },
    },
    {
        name = "branch_all_together_match_previous",
        module = "hp_fix_evo_line",
        args = {
            mode = "Match Previous",
            branchHandling = "All Together",
        },
        cards = card_sets.FIX_EVO_BRANCH_COMPLEX,
        expectCards = {
            -- 1-3-0: same as individual case
            { id = "MONSTER_101_1", hp = 80 }, -- b
            { id = "MONSTER_101_2", hp = 90 }, -- b
            { id = "MONSTER_102", hp = 90 }, -- 1a
            { id = "MONSTER_105_1", hp = 100 }, -- 1b
            { id = "MONSTER_105_2", hp = 90 }, -- 1b
            { id = "MONSTER_104", hp = 90 }, -- 1c

            -- 1-3-2: All 1s are <= all 2s
            { id = "MONSTER_121", hp = 70 }, -- b
            { id = "MONSTER_122", hp = 50 }, -- b
            { id = "MONSTER_123", hp = 100 }, -- 1a
            { id = "MONSTER_124", hp = 70 }, -- 1a
            { id = "MONSTER_125_1", hp = 100 }, -- 2a
            { id = "MONSTER_125_2", hp = 100 }, -- 2a
            { id = "MONSTER_126_1", hp = 70 }, -- 1b
            { id = "MONSTER_127", hp = 100 }, -- 2b
            { id = "MONSTER_128", hp = 70 }, -- 1c

            -- 1-2-4: All 1s are <= all 2s
            { id = "MONSTER_140", hp = 60 }, -- b
            { id = "MONSTER_141", hp = 100 }, -- 1a
            { id = "MONSTER_142", hp = 100 }, -- 2aa
            { id = "MONSTER_143", hp = 100 }, -- 2ab
            { id = "MONSTER_144_1", hp = 100 }, -- 2ab
            { id = "MONSTER_145_1", hp = 60 }, -- 1b
            { id = "MONSTER_145_2", hp = 60 }, -- 1b
            { id = "MONSTER_146_1", hp = 100 }, -- 2ba
            { id = "MONSTER_147", hp = 100 }, -- 2bb
        },
    },
    {
        name = "branch_individual_redistribute",
        module = "hp_fix_evo_line",
        seed = 42,
        args = {
            mode = "Redistribute",
            branchHandling = "Individual Branches",
        },
        cards = card_sets.FIX_EVO_BRANCH_COMPLEX,
        expectCards = {
            -- 1-3-0: basics swap down and are lower than all branches
            { id = "MONSTER_101_1", hp = 20 }, -- b
            { id = "MONSTER_101_2", hp = 40 }, -- b
            { id = "MONSTER_102", hp = 90 }, -- 1a
            { id = "MONSTER_105_1", hp = 100 }, -- 1b
            { id = "MONSTER_105_2", hp = 50 }, -- 1b
            { id = "MONSTER_104", hp = 80 }, -- 1c

            -- 1-3-2: bs are lower than all 1s, each 1 is lower than its 2
            { id = "MONSTER_121", hp = 20 }, -- b
            { id = "MONSTER_122", hp = 10 }, -- b
            { id = "MONSTER_123", hp = 60 }, -- 1a
            { id = "MONSTER_124", hp = 50 }, -- 1a
            { id = "MONSTER_125_1", hp = 100 }, -- 2a
            { id = "MONSTER_125_2", hp = 70 }, -- 2a
            { id = "MONSTER_126_1", hp = 30 }, -- 1b
            { id = "MONSTER_127", hp = 40 }, -- 2b
            { id = "MONSTER_128", hp = 50 }, -- 1c

            -- 1-2-4: bs are lower than all 1s, each 1 is lower than its 2
            { id = "MONSTER_140", hp = 10 }, -- b
            { id = "MONSTER_141", hp = 20 }, -- 1a
            { id = "MONSTER_142", hp = 80 }, -- 2aa
            { id = "MONSTER_143", hp = 80 }, -- 2ab
            { id = "MONSTER_144_1", hp = 100 }, -- 2ab
            { id = "MONSTER_145_1", hp = 40 }, -- 1b
            { id = "MONSTER_145_2", hp = 50 }, -- 1b
            { id = "MONSTER_146_1", hp = 90 }, -- 2ba
            { id = "MONSTER_147", hp = 60 }, -- 2bb
        },
    },
    {
        name = "branch_all_together_redistribute",
        module = "hp_fix_evo_line",
        args = {
            mode = "Redistribute",
            branchHandling = "All Together",
        },
        cards = card_sets.FIX_EVO_BRANCH_COMPLEX,
        expectCards = {
            -- 1-3-0: bs are lower than all 1s
            { id = "MONSTER_101_1", hp = 40 }, -- b
            { id = "MONSTER_101_2", hp = 20 }, -- b
            { id = "MONSTER_102", hp = 80 }, -- 1a
            { id = "MONSTER_105_1", hp = 100 }, -- 1b
            { id = "MONSTER_105_2", hp = 50 }, -- 1b
            { id = "MONSTER_104", hp = 90 }, -- 1c

            -- 1-3-2: all 1s are lower than all 2s
            { id = "MONSTER_121", hp = 20 }, -- b
            { id = "MONSTER_122", hp = 10 }, -- b
            { id = "MONSTER_123", hp = 50 }, -- 1a
            { id = "MONSTER_124", hp = 40 }, -- 1a
            { id = "MONSTER_125_1", hp = 70 }, -- 2a
            { id = "MONSTER_125_2", hp = 60 }, -- 2a
            { id = "MONSTER_126_1", hp = 30 }, -- 1b
            { id = "MONSTER_127", hp = 100 }, -- 2b
            { id = "MONSTER_128", hp = 50 }, -- 1c

            -- 1-2-4: all 1s are lower than all 2s
            { id = "MONSTER_140", hp = 10 }, -- b
            { id = "MONSTER_141", hp = 40 }, -- 1a
            { id = "MONSTER_142", hp = 60 }, -- 2aa
            { id = "MONSTER_143", hp = 80 }, -- 2ab
            { id = "MONSTER_144_1", hp = 80 }, -- 2ab
            { id = "MONSTER_145_1", hp = 20 }, -- 1b
            { id = "MONSTER_145_2", hp = 50 }, -- 1b
            { id = "MONSTER_146_1", hp = 90 }, -- 2ba
            { id = "MONSTER_147", hp = 100 }, -- 2bb
        },
    },
}
