-- Use the same seed on every case
local seed = 42
local card_sets = require("support.card_sets")

local numMovesPools = {
    BASIC = {
        BASIC = {
            { weight = 1, value = 0 },
            { weight = 1, value = 1 },
            { weight = 1, value = 2 },
        },
    },
    STAGE_1 = {
        BASIC = {
            { weight = 1, value = 0 },
            { weight = 1, value = 1 },
            { weight = 1, value = 2 },
        },
        STAGE_1 = {
            { weight = 1, value = 0 },
            { weight = 1, value = 1 },
            { weight = 1, value = 2 },
        },
    },
    STAGE_2 = {
        BASIC = {
            { weight = 1, value = 0 },
            { weight = 1, value = 1 },
            { weight = 1, value = 2 },
        },
        STAGE_1 = {
            { weight = 1, value = 0 },
            { weight = 1, value = 1 },
            { weight = 1, value = 2 },
        },
        STAGE_2 = {
            { weight = 1, value = 0 },
            { weight = 1, value = 1 },
            { weight = 1, value = 2 },
        },
    },
}

return {
    {
        name = "minimize_repeats",
        module = "num_moves_custom_stage_max_stage",
        seed = seed,
        args = {
            approach = "MINIMIZE_REPEATS",
            numMovesPools = numMovesPools,
        },
        cards = card_sets.STD_TEST_CARDS_ROM,
        expectCards = {
            { id = "MONSTER_001", numMoves = 1 },
            { id = "MONSTER_002", numMoves = 2 },
            { id = "MONSTER_003_1", numMoves = 0 },
            { id = "MONSTER_004", numMoves = 1 },
            { id = "MONSTER_005", numMoves = 2 },
            { id = "MONSTER_006", numMoves = 0 },

            { id = "MONSTER_010", numMoves = 2 },
            { id = "MONSTER_012", numMoves = 0 },

            { id = "MONSTER_011", numMoves = 0 },
            { id = "MONSTER_013", numMoves = 1 },

            { id = "MONSTER_014", numMoves = 2 },
            { id = "MONSTER_015", numMoves = 0 },

            { id = "MONSTER_016", numMoves = 2 },
            { id = "MONSTER_017", numMoves = 1 },

            { id = "MONSTER_018_1", numMoves = 2 },
            { id = "MONSTER_019", numMoves = 0 },
        },
    },
    {
        name = "fully_random",
        module = "num_moves_custom_stage_max_stage",
        seed = seed,
        args = {
            approach = "FULLY_RANDOM",
            numMovesPools = numMovesPools,
        },
        cards = card_sets.STD_TEST_CARDS_ROM,
        expectCards = {
            { id = "MONSTER_001", numMoves = 1 },
            { id = "MONSTER_002", numMoves = 0 },
            { id = "MONSTER_003_1", numMoves = 1 },
            { id = "MONSTER_004", numMoves = 0 },
            { id = "MONSTER_005", numMoves = 1 },
            { id = "MONSTER_006", numMoves = 0 },

            { id = "MONSTER_010", numMoves = 2 },
            { id = "MONSTER_012", numMoves = 2 },

            { id = "MONSTER_011", numMoves = 0 },
            { id = "MONSTER_013", numMoves = 2 },

            { id = "MONSTER_014", numMoves = 2 },
            { id = "MONSTER_015", numMoves = 1 },

            { id = "MONSTER_016", numMoves = 2 },
            { id = "MONSTER_017", numMoves = 1 },

            { id = "MONSTER_018_1", numMoves = 2 },
            { id = "MONSTER_019", numMoves = 2 },
        },
    },
}
