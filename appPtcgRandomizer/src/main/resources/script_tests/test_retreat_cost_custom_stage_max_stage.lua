-- Use the same seed on every case
local seed = 42
local card_sets = require("support.card_sets")

local retreatPools = {
    BASIC = {
        BASIC = {
            { weight = 1, value = 0 },
            { weight = 1, value = 1 },
            { weight = 1, value = 2 },
        },
    },
    STAGE_1 = {
        BASIC = {
            { weight = 1, value = 1 },
            { weight = 1, value = 2 },
            { weight = 1, value = 3 },
        },
        STAGE_1 = {
            { weight = 1, value = 1 },
            { weight = 1, value = 2 },
            { weight = 1, value = 3 },
        },
    },
    STAGE_2 = {
        BASIC = {
            { weight = 1, value = 0 },
            { weight = 1, value = 1 },
            { weight = 1, value = 2 },
        },
        STAGE_1 = {
            { weight = 1, value = 1 },
            { weight = 1, value = 2 },
            { weight = 1, value = 3 },
        },
        STAGE_2 = {
            { weight = 1, value = 1 },
            { weight = 1, value = 2 },
            { weight = 1, value = 3 },
        },
    },
}

return {
    {
        name = "minimize_repeats",
        module = "retreat_cost_custom_stage_max_stage",
        seed = seed,
        args = {
            approach = "MINIMIZE_REPEATS",
            retreatPools = retreatPools,
        },
        cards = card_sets.STD_TEST_CARDS_ROM,
        expectCards = {
            { id = "MONSTER_001", retreatCost = 0 },
            { id = "MONSTER_002", retreatCost = 1 },
            { id = "MONSTER_003_1", retreatCost = 2 },
            { id = "MONSTER_004", retreatCost = 1 },
            { id = "MONSTER_005", retreatCost = 0 },
            { id = "MONSTER_006", retreatCost = 2 },

            { id = "MONSTER_010", retreatCost = 3 },
            { id = "MONSTER_012", retreatCost = 1 },

            { id = "MONSTER_011", retreatCost = 1 },
            { id = "MONSTER_013", retreatCost = 2 },

            { id = "MONSTER_014", retreatCost = 2 },
            { id = "MONSTER_015", retreatCost = 0 },

            { id = "MONSTER_016", retreatCost = 2 },
            { id = "MONSTER_017", retreatCost = 3 },

            { id = "MONSTER_018_1", retreatCost = 2 },
            { id = "MONSTER_019", retreatCost = 3 },
        },
    },
    {
        name = "fully_random",
        module = "retreat_cost_custom_stage_max_stage",
        seed = seed,
        args = {
            approach = "FULLY_RANDOM",
            retreatPools = retreatPools,
        },
        cards = card_sets.STD_TEST_CARDS_ROM,
        expectCards = {
            { id = "MONSTER_001", retreatCost = 0 },
            { id = "MONSTER_002", retreatCost = 0 },
            { id = "MONSTER_003_1", retreatCost = 2 },
            { id = "MONSTER_004", retreatCost = 1 },
            { id = "MONSTER_005", retreatCost = 1 },
            { id = "MONSTER_006", retreatCost = 1 },

            { id = "MONSTER_010", retreatCost = 3 },
            { id = "MONSTER_012", retreatCost = 1 },

            { id = "MONSTER_011", retreatCost = 1 },
            { id = "MONSTER_013", retreatCost = 1 },

            { id = "MONSTER_014", retreatCost = 2 },
            { id = "MONSTER_015", retreatCost = 1 },

            { id = "MONSTER_016", retreatCost = 2 },
            { id = "MONSTER_017", retreatCost = 2 },

            { id = "MONSTER_018_1", retreatCost = 2 },
            { id = "MONSTER_019", retreatCost = 3 },
        },
    },
}
