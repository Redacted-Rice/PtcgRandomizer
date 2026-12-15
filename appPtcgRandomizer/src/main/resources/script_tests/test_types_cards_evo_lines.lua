-- Preserve the same seed as tests used to use to ensure the extractions and changes did not impact behavior
-- and so I don't have to redo expectations
local seed = 1466

-- Typed evo lines with reprints plus a second FIRE line so KEEP vs REMOVE is visible.
local originalCards = {
    { id = "MONSTER_001", name = "FireBase", type = "MONSTER_FIRE", stage = "BASIC", evoLineId = 1 },
    { id = "MONSTER_002", name = "FireBase", type = "MONSTER_FIRE", stage = "BASIC", evoLineId = 1 },
    {
        id = "MONSTER_003_1",
        name = "FireEvo",
        type = "MONSTER_FIRE",
        stage = "STAGE_1",
        prevEvoName = "FireBase",
        evoLineId = 1,
    },

    { id = "MONSTER_010", name = "WaterBase", type = "MONSTER_WATER", stage = "BASIC", evoLineId = 2 },
    {
        id = "MONSTER_011",
        name = "WaterMid",
        type = "MONSTER_WATER",
        stage = "STAGE_1",
        prevEvoName = "WaterBase",
        evoLineId = 2,
    },
    {
        id = "MONSTER_012",
        name = "WaterMid",
        type = "MONSTER_WATER",
        stage = "STAGE_1",
        prevEvoName = "WaterBase",
        evoLineId = 2,
    },
    {
        id = "MONSTER_013",
        name = "WaterTop",
        type = "MONSTER_WATER",
        stage = "STAGE_2",
        prevEvoName = "WaterMid",
        evoLineId = 2,
    },

    { id = "MONSTER_014", name = "LightningBase", type = "MONSTER_LIGHTNING", stage = "BASIC", evoLineId = 3 },
    {
        id = "MONSTER_015",
        name = "LightningEvo",
        type = "MONSTER_LIGHTNING",
        stage = "STAGE_1",
        prevEvoName = "LightningBase",
        evoLineId = 3,
    },

    { id = "MONSTER_023", name = "GrassBase", type = "MONSTER_GRASS", stage = "BASIC", evoLineId = 4 },

    { id = "MONSTER_024", name = "PsyBase", type = "MONSTER_PSYCHIC", stage = "BASIC", evoLineId = 5 },

    { id = "MONSTER_031", name = "FireLineTwoBase", type = "MONSTER_FIRE", stage = "BASIC", evoLineId = 6 },
    {
        id = "MONSTER_032",
        name = "FireLineTwoEvo",
        type = "MONSTER_FIRE",
        stage = "STAGE_1",
        prevEvoName = "FireLineTwoBase",
        evoLineId = 6,
    },
}

-- Same cards with different types so ROM vs CURRENT is visible.
local modifiedCards = {
    { id = "MONSTER_001", name = "FireBase", type = "MONSTER_COLORLESS", stage = "BASIC", evoLineId = 1 },
    { id = "MONSTER_002", name = "FireBase", type = "MONSTER_COLORLESS", stage = "BASIC", evoLineId = 1 },
    {
        id = "MONSTER_003_1",
        name = "FireEvo",
        type = "MONSTER_COLORLESS",
        stage = "STAGE_1",
        prevEvoName = "FireBase",
        evoLineId = 1,
    },

    { id = "MONSTER_010", name = "WaterBase", type = "MONSTER_FIGHTING", stage = "BASIC", evoLineId = 2 },
    {
        id = "MONSTER_011",
        name = "WaterMid",
        type = "MONSTER_FIGHTING",
        stage = "STAGE_1",
        prevEvoName = "WaterBase",
        evoLineId = 2,
    },
    {
        id = "MONSTER_012",
        name = "WaterMid",
        type = "MONSTER_FIGHTING",
        stage = "STAGE_1",
        prevEvoName = "WaterBase",
        evoLineId = 2,
    },
    {
        id = "MONSTER_013",
        name = "WaterTop",
        type = "MONSTER_FIGHTING",
        stage = "STAGE_2",
        prevEvoName = "WaterMid",
        evoLineId = 2,
    },

    { id = "MONSTER_014", name = "LightningBase", type = "MONSTER_PSYCHIC", stage = "BASIC", evoLineId = 3 },
    {
        id = "MONSTER_015",
        name = "LightningEvo",
        type = "MONSTER_PSYCHIC",
        stage = "STAGE_1",
        prevEvoName = "LightningBase",
        evoLineId = 3,
    },

    { id = "MONSTER_023", name = "GrassBase", type = "MONSTER_PSYCHIC", stage = "BASIC", evoLineId = 4 },

    { id = "MONSTER_024", name = "PsyBase", type = "MONSTER_PSYCHIC", stage = "BASIC", evoLineId = 5 },

    { id = "MONSTER_031", name = "FireLineTwoBase", type = "MONSTER_GRASS", stage = "BASIC", evoLineId = 6 },
    {
        id = "MONSTER_032",
        name = "FireLineTwoEvo",
        type = "MONSTER_GRASS",
        stage = "STAGE_1",
        prevEvoName = "FireLineTwoBase",
        evoLineId = 6,
    },
}

return {
    {
        name = "keep_duplicates",
        module = "types_cards_evo_lines",
        seed = seed,
        args = {
            source = "ROM",
            duplicates = "KEEP_DUPLICATES",
            approach = "MINIMIZE_REPEATS",
        },
        originalCards = originalCards,
        modifiedCards = modifiedCards,
        -- ROM has 2 FIRE lines and 1 of other types. This distro matches
        expectCards = {
            { id = "MONSTER_001", type = "MONSTER_PSYCHIC" },
            { id = "MONSTER_002", type = "MONSTER_PSYCHIC" },
            { id = "MONSTER_003_1", type = "MONSTER_PSYCHIC" },

            { id = "MONSTER_010", type = "MONSTER_GRASS" },
            { id = "MONSTER_011", type = "MONSTER_GRASS" },
            { id = "MONSTER_012", type = "MONSTER_GRASS" },
            { id = "MONSTER_013", type = "MONSTER_GRASS" },

            { id = "MONSTER_014", type = "MONSTER_WATER" },
            { id = "MONSTER_015", type = "MONSTER_WATER" },

            { id = "MONSTER_023", type = "MONSTER_LIGHTNING" },

            { id = "MONSTER_024", type = "MONSTER_FIRE" },

            { id = "MONSTER_031", type = "MONSTER_FIRE" },
            { id = "MONSTER_032", type = "MONSTER_FIRE" },
        },
    },
    {
        name = "from_current",
        module = "types_cards_evo_lines",
        seed = seed,
        args = {
            source = "CURRENT",
            duplicates = "KEEP_DUPLICATES",
            approach = "MINIMIZE_REPEATS",
        },
        originalCards = originalCards,
        modifiedCards = modifiedCards,
        -- CURRENT has 3 PSYCHIC lines and 1 of other types. This distro matches
        expectCards = {
            { id = "MONSTER_001", type = "MONSTER_PSYCHIC" },
            { id = "MONSTER_002", type = "MONSTER_PSYCHIC" },
            { id = "MONSTER_003_1", type = "MONSTER_PSYCHIC" },

            { id = "MONSTER_010", type = "MONSTER_PSYCHIC" },
            { id = "MONSTER_011", type = "MONSTER_PSYCHIC" },
            { id = "MONSTER_012", type = "MONSTER_PSYCHIC" },
            { id = "MONSTER_013", type = "MONSTER_PSYCHIC" },

            { id = "MONSTER_014", type = "MONSTER_FIGHTING" },
            { id = "MONSTER_015", type = "MONSTER_FIGHTING" },

            { id = "MONSTER_023", type = "MONSTER_PSYCHIC" },

            { id = "MONSTER_024", type = "MONSTER_GRASS" },

            { id = "MONSTER_031", type = "MONSTER_COLORLESS" },
            { id = "MONSTER_032", type = "MONSTER_COLORLESS" },
        },
    },
    {
        name = "remove_duplicates",
        module = "types_cards_evo_lines",
        seed = seed,
        args = {
            source = "CURRENT",
            duplicates = "REMOVE_DUPLICATES",
            approach = "MINIMIZE_REPEATS",
        },
        originalCards = originalCards,
        modifiedCards = modifiedCards,
        -- Four unique current types, then two refills. PSYCHIC and GRASS double up, not PSYCHIC only like keep_duplicates.
        expectCards = {
            { id = "MONSTER_001", type = "MONSTER_PSYCHIC" },
            { id = "MONSTER_002", type = "MONSTER_PSYCHIC" },
            { id = "MONSTER_003_1", type = "MONSTER_PSYCHIC" },

            { id = "MONSTER_010", type = "MONSTER_FIGHTING" },
            { id = "MONSTER_011", type = "MONSTER_FIGHTING" },
            { id = "MONSTER_012", type = "MONSTER_FIGHTING" },
            { id = "MONSTER_013", type = "MONSTER_FIGHTING" },

            { id = "MONSTER_014", type = "MONSTER_COLORLESS" },
            { id = "MONSTER_015", type = "MONSTER_COLORLESS" },

            { id = "MONSTER_023", type = "MONSTER_GRASS" },

            { id = "MONSTER_024", type = "MONSTER_GRASS" },

            { id = "MONSTER_031", type = "MONSTER_PSYCHIC" },
            { id = "MONSTER_032", type = "MONSTER_PSYCHIC" },
        },
    },
    {
        name = "fully_random",
        module = "types_cards_evo_lines",
        seed = seed,
        args = {
            source = "ROM",
            duplicates = "KEEP_DUPLICATES",
            approach = "FULLY_RANDOM",
        },
        originalCards = originalCards,
        modifiedCards = modifiedCards,
        -- PSYCHIC and GRASS each were selected twice. FIRE was unused
        -- This matches expectations for fully random
        expectCards = {
            { id = "MONSTER_001", type = "MONSTER_PSYCHIC" },
            { id = "MONSTER_002", type = "MONSTER_PSYCHIC" },
            { id = "MONSTER_003_1", type = "MONSTER_PSYCHIC" },

            { id = "MONSTER_010", type = "MONSTER_WATER" },
            { id = "MONSTER_011", type = "MONSTER_WATER" },
            { id = "MONSTER_012", type = "MONSTER_WATER" },
            { id = "MONSTER_013", type = "MONSTER_WATER" },

            { id = "MONSTER_014", type = "MONSTER_GRASS" },
            { id = "MONSTER_015", type = "MONSTER_GRASS" },

            { id = "MONSTER_023", type = "MONSTER_PSYCHIC" },

            { id = "MONSTER_024", type = "MONSTER_LIGHTNING" },

            { id = "MONSTER_031", type = "MONSTER_GRASS" },
            { id = "MONSTER_032", type = "MONSTER_GRASS" },
        },
    },
}
