local card_sets = require("support.card_sets")

-- weights expand into the pool. minimize_repeats pops each entry before refilling
local numMovesPool = {
    { weight = 1, value = 0 },
    { weight = 2, value = 1 },
    { weight = 2, value = 2 },
}

return {
    {
        name = "minimize_repeats",
        module = "num_moves_custom_together",
        seed = 42,
        args = {
            approach = "MINIMIZE_REPEATS",
            numMovesPool = numMovesPool,
        },
        cards = card_sets.STD_TEST_CARDS_ROM,
        expectCards = {
            { id = "MONSTER_001", numMoves = 2 },
            { id = "MONSTER_002", numMoves = 1 },
            { id = "MONSTER_003_1", numMoves = 2 },
            { id = "MONSTER_004", numMoves = 0 },
            { id = "MONSTER_005", numMoves = 0 },
            { id = "MONSTER_006", numMoves = 2 },
            { id = "MONSTER_010", numMoves = 1 },
            { id = "MONSTER_011", numMoves = 0 },
            { id = "MONSTER_012", numMoves = 2 },
            { id = "MONSTER_013", numMoves = 1 },
            { id = "MONSTER_014", numMoves = 1 },
            { id = "MONSTER_015", numMoves = 2 },
            { id = "MONSTER_016", numMoves = 1 },
            { id = "MONSTER_017", numMoves = 1 },
            { id = "MONSTER_018_1", numMoves = 2 },
            { id = "MONSTER_019", numMoves = 2 },
        },
    },
    {
        name = "fully_random",
        module = "num_moves_custom_together",
        seed = 41,
        args = {
            approach = "FULLY_RANDOM",
            numMovesPool = numMovesPool,
        },
        cards = card_sets.STD_TEST_CARDS_ROM,
        expectCards = {
            { id = "MONSTER_001", numMoves = 2 },
            { id = "MONSTER_002", numMoves = 1 },
            { id = "MONSTER_003_1", numMoves = 2 },
            { id = "MONSTER_004", numMoves = 1 },
            { id = "MONSTER_005", numMoves = 2 },
            { id = "MONSTER_006", numMoves = 1 },
            { id = "MONSTER_010", numMoves = 1 },
            { id = "MONSTER_011", numMoves = 1 },
            { id = "MONSTER_012", numMoves = 2 },
            { id = "MONSTER_013", numMoves = 2 },
            { id = "MONSTER_014", numMoves = 2 },
            { id = "MONSTER_015", numMoves = 2 },
            { id = "MONSTER_016", numMoves = 0 },
            { id = "MONSTER_017", numMoves = 0 },
            { id = "MONSTER_018_1", numMoves = 2 },
            { id = "MONSTER_019", numMoves = 1 },
        },
    },
}
