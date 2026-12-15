-- Shared module field defs (TYPE_*: schemas and ready-to-use module arguments).
-- Require as modules.util.common_field_defs
local enum_defs = require("modules.util.enum_defs")
local common_field_defs = {}

-------------------- Scalar value types --------------------

common_field_defs.TYPE_WEIGHT = {
    type = "int",
    constraint = { type = "range", min = 1, max = 100 },
}

-- Allows 0 so types can be excluded from a weighted pool
common_field_defs.TYPE_WEIGHT_ZEROABLE = {
    type = "int",
    constraint = { type = "range", min = 0, max = 100 },
}

common_field_defs.TYPE_HP = {
    type = "int",
    constraint = { type = "discrete_range", min = 10, max = 120, step = 10 },
}

-- ROM range is 0-3 but the UI allows up to 10 (todo later: actually determine value) before text runs over lines
common_field_defs.TYPE_RETREAT_COST = {
    type = "int",
    constraint = { type = "discrete_range", min = 0, max = 10, step = 1 },
}

common_field_defs.TYPE_NUM_MOVES = {
    type = "int",
    constraint = { type = "range", min = 0, max = 2 },
}

common_field_defs.TYPE_EVO_LINE_STAGE_COUNT = {
    type = "int",
    constraint = { type = "range", min = 0, max = 100 },
}

-------------------- Evolution stage key types --------------------

common_field_defs.TYPE_EVO_STAGE = {
    type = "enum",
    constraint = "EvoStage",
    exclude = { enum_defs.EVO_STAGE_STAGE_2_WITHOUT_STAGE_1 },
}

common_field_defs.TYPE_EVO_LINE_STAGES = {
    type = "enum",
    constraint = "NumEvoStages",
    exclude = common_field_defs.TYPE_EVO_STAGE.exclude,
}

-------------------- Weighted value tuples --------------------

common_field_defs.TYPE_HP_WEIGHTED = {
    type = "tuple",
    fields = {
        { name = "weight", definition = common_field_defs.TYPE_WEIGHT },
        { name = "value", definition = common_field_defs.TYPE_HP },
    },
}

common_field_defs.TYPE_RETREAT_COST_WEIGHTED = {
    type = "tuple",
    fields = {
        { name = "weight", definition = common_field_defs.TYPE_WEIGHT },
        { name = "value", definition = common_field_defs.TYPE_RETREAT_COST },
    },
}

common_field_defs.TYPE_NUM_MOVES_WEIGHTED = {
    type = "tuple",
    fields = {
        { name = "weight", definition = common_field_defs.TYPE_WEIGHT },
        { name = "value", definition = common_field_defs.TYPE_NUM_MOVES },
    },
}

-------------------- HP / retreat custom pool schemas --------------------

common_field_defs.TYPE_HP_WEIGHTED_LIST = {
    type = "list",
    elementDefinition = common_field_defs.TYPE_HP_WEIGHTED,
}

common_field_defs.TYPE_RETREAT_COST_WEIGHTED_LIST = {
    type = "list",
    elementDefinition = common_field_defs.TYPE_RETREAT_COST_WEIGHTED,
}

common_field_defs.TYPE_NUM_MOVES_WEIGHTED_LIST = {
    type = "list",
    elementDefinition = common_field_defs.TYPE_NUM_MOVES_WEIGHTED,
}

common_field_defs.TYPE_HP_WEIGHTED_POOL_BY_STAGE = {
    type = "table",
    keyDefinition = common_field_defs.TYPE_EVO_STAGE,
    valueDefinition = common_field_defs.TYPE_HP_WEIGHTED_LIST,
}

common_field_defs.TYPE_RETREAT_COST_WEIGHTED_POOL_BY_STAGE = {
    type = "table",
    keyDefinition = common_field_defs.TYPE_EVO_STAGE,
    valueDefinition = common_field_defs.TYPE_RETREAT_COST_WEIGHTED_LIST,
}

common_field_defs.TYPE_NUM_MOVES_WEIGHTED_POOL_BY_STAGE = {
    type = "table",
    keyDefinition = common_field_defs.TYPE_EVO_STAGE,
    valueDefinition = common_field_defs.TYPE_NUM_MOVES_WEIGHTED_LIST,
}

common_field_defs.TYPE_HP_WEIGHTED_POOL_BY_MAX_STAGE_AND_STAGE = {
    type = "table",
    keyDefinition = common_field_defs.TYPE_EVO_LINE_STAGES,
    valueDefinition = common_field_defs.TYPE_HP_WEIGHTED_POOL_BY_STAGE,
}

common_field_defs.TYPE_RETREAT_COST_WEIGHTED_POOL_BY_MAX_STAGE_AND_STAGE = {
    type = "table",
    keyDefinition = common_field_defs.TYPE_EVO_LINE_STAGES,
    valueDefinition = common_field_defs.TYPE_RETREAT_COST_WEIGHTED_POOL_BY_STAGE,
}

common_field_defs.TYPE_NUM_MOVES_WEIGHTED_POOL_BY_MAX_STAGE_AND_STAGE = {
    type = "table",
    keyDefinition = common_field_defs.TYPE_EVO_LINE_STAGES,
    valueDefinition = common_field_defs.TYPE_NUM_MOVES_WEIGHTED_POOL_BY_STAGE,
}

-------------------- Weighted key tables (fixed keys) --------------------

common_field_defs.TYPE_EVO_LINE_BRANCHING_BASE_WEIGHTED_TABLE = {
    type = "table",
    keyDefinition = {
        type = "string",
        constraint = {
            type = "enum",
            values = enum_defs.BRANCHING_BASE_KEYS,
        },
    },
    valueDefinition = common_field_defs.TYPE_WEIGHT_ZEROABLE,
    fixedKeys = enum_defs.BRANCHING_BASE_KEYS,
}

common_field_defs.TYPE_EVO_LINE_BRANCH_ROOT_WEIGHTED_TABLE = {
    type = "table",
    keyDefinition = {
        type = "string",
        constraint = {
            type = "enum",
            values = enum_defs.BRANCH_ROOT_KEYS,
        },
    },
    valueDefinition = common_field_defs.TYPE_WEIGHT_ZEROABLE,
    fixedKeys = enum_defs.BRANCH_ROOT_KEYS,
}

common_field_defs.TYPE_EVO_LINE_INTER_BRANCH_WEIGHTED_TABLE = {
    type = "table",
    keyDefinition = {
        type = "string",
        constraint = {
            type = "enum",
            values = enum_defs.INTER_BRANCH_KEYS,
        },
    },
    valueDefinition = common_field_defs.TYPE_WEIGHT_ZEROABLE,
    fixedKeys = enum_defs.INTER_BRANCH_KEYS,
}

common_field_defs.TYPE_ENERGY_TYPE_WEIGHTED_TABLE = {
    type = "table",
    keyDefinition = {
        type = "enum",
        constraint = "EnergyType",
        exclude = { enum_defs.ENERGY_TYPE_UNUSED },
    },
    valueDefinition = common_field_defs.TYPE_WEIGHT_ZEROABLE,
    fixedKeys = enum_defs.ENERGY_TYPE_KEYS,
}

-------------------- Stage grouping (schema + args) --------------------

common_field_defs.TYPE_STAGE_GROUPING = {
    type = "enum",
    constraint = "StageGrouping",
}

-- default ALL_TOGETHER. use TYPE_STAGE_GROUPING_BY_STAGE when BY_STAGE is the module default
common_field_defs.TYPE_STAGE_GROUPING_ALL_TOGETHER = {
    name = "grouping",
    displayName = "Evo Stage Grouping",
    description = "How source values are grouped into pools. 'All Together' uses a single pool. 'By Stage' groups by"
        .. " the card's evolution stage.",
    definition = {
        type = common_field_defs.TYPE_STAGE_GROUPING.type,
        constraint = common_field_defs.TYPE_STAGE_GROUPING.constraint,
        exclude = { enum_defs.STAGE_GROUPING_BY_STAGE_AND_MAX_STAGE },
    },
    default = enum_defs.STAGE_GROUPING_ALL_TOGETHER,
}

common_field_defs.TYPE_STAGE_GROUPING_BY_STAGE = {
    name = common_field_defs.TYPE_STAGE_GROUPING_ALL_TOGETHER.name,
    displayName = common_field_defs.TYPE_STAGE_GROUPING_ALL_TOGETHER.displayName,
    description = common_field_defs.TYPE_STAGE_GROUPING_ALL_TOGETHER.description,
    definition = common_field_defs.TYPE_STAGE_GROUPING_ALL_TOGETHER.definition,
    default = enum_defs.STAGE_GROUPING_BY_STAGE,
}

common_field_defs.TYPE_EVO_LINE_STAGE_GROUPING = {
    name = "grouping",
    displayName = "Evo Stage Grouping",
    description = "By Stage And Max Stage keeps names and shuffles who they evolve from."
        .. " By Stage keeps line shape and stage but shuffles cards within each stage."
        .. " All Together keeps line shape but ignores stage when picking and changes stage"
        .. " appropriately.",
    definition = common_field_defs.TYPE_STAGE_GROUPING,
    default = enum_defs.STAGE_GROUPING_BY_STAGE_AND_MAX_STAGE,
}

-------------------- Type pool scope (schema + args) --------------------

common_field_defs.TYPE_WITHIN_TYPE_SCOPE = {
    type = "string",
    constraint = {
        type = "enum",
        values = {
            enum_defs.TYPE_POOL_ALL_TOGETHER,
            enum_defs.TYPE_POOL_WITHIN_TYPE,
            enum_defs.TYPE_POOL_WITHIN_SUBTYPE,
        },
    },
}

common_field_defs.TYPE_WITHIN_TYPE_SCOPE_NO_ALL_TOGETHER = {
    type = "string",
    constraint = {
        type = "enum",
        values = {
            enum_defs.TYPE_POOL_WITHIN_TYPE,
            enum_defs.TYPE_POOL_WITHIN_SUBTYPE,
        },
    },
}

common_field_defs.TYPE_WITHIN_TYPE = {
    name = "withinType",
    displayName = "Type Pool Scope",
    description = "'All Together' pools every card together."
        .. " 'Within Type' pools by cards' energy types."
        .. " 'Within Subtype' pools combining each card's energy type with its weakness and resistance.",
    definition = common_field_defs.TYPE_WITHIN_TYPE_SCOPE,
    default = enum_defs.TYPE_POOL_ALL_TOGETHER,
}

-- Custom within-type evo lines always pool by type. Subtype adds weakness/resistance to the bucket.
common_field_defs.TYPE_WITHIN_TYPE_NO_ALL_TOGETHER = {
    name = common_field_defs.TYPE_WITHIN_TYPE.name,
    displayName = common_field_defs.TYPE_WITHIN_TYPE.displayName,
    description = "'Within Type' pools by cards' energy types."
        .. " 'Within Subtype' pools combining each card's energy type with its weakness and resistance.",
    definition = common_field_defs.TYPE_WITHIN_TYPE_SCOPE_NO_ALL_TOGETHER,
    default = enum_defs.TYPE_POOL_WITHIN_TYPE,
}

-------------------- Common rom-pool module arguments --------------------

common_field_defs.TYPE_RANDOMIZATION_APPROACH = {
    name = "approach",
    displayName = "Randomization Approach",
    description = "How values are drawn from the pool. Fully random can result in repeated values or disproportional"
        .. " values. Minimize Repeats consumes values and refills when empty guaranteeing an even distribution",
    definition = {
        type = "enum",
        constraint = "RandomizationApproach",
    },
    default = enum_defs.RANDOMIZATION_APPROACH_MINIMIZE_REPEATS,
}

common_field_defs.TYPE_SOURCE = {
    name = "source",
    displayName = "Pool Source",
    description = "Which card set supplies values for the randomization pool",
    definition = {
        type = "enum",
        constraint = "DataSource",
    },
    default = enum_defs.DATA_SOURCE_ROM,
}

common_field_defs.TYPE_DUPLICATES = {
    name = "duplicates",
    displayName = "Duplicate Handling",
    description = "Whether duplicate pool values are kept (weighted by frequency) or reduced to one of each",
    definition = {
        type = "enum",
        constraint = "DuplicateHandling",
    },
    default = enum_defs.DUPLICATE_HANDLING_KEEP,
}

-------------------- Move module arguments --------------------

common_field_defs.TYPE_MOVE_KIND = {
    name = "moveKind",
    displayName = "Moves To Randomize",
    description = "'All Moves' randomizes attacks and powers together. 'Attacks' and 'Powers' keep each kind on its"
        .. " own slots",
    definition = {
        type = "enum",
        constraint = "MoveKind",
    },
    default = enum_defs.MOVE_KIND_ALL_MOVES,
}

common_field_defs.TYPE_MOVE_NO_DUPLICATE_NAMES = {
    name = "noDuplicateMoveNames",
    displayName = "Prevent Duplicate Move Names per Card",
    description = "When enabled, a monster card will not receive the same move name on two different slots",
    definition = {
        type = "boolean",
    },
    default = true,
}

-------------------- Custom evo line schemas --------------------

-- Single evo line shape: per-stage counts (BASIC count is fixed to 1 in the UI).
common_field_defs.TYPE_EVO_LINE_COUNTS_BY_STAGE = {
    type = "table",
    keyDefinition = common_field_defs.TYPE_EVO_STAGE,
    valueDefinition = common_field_defs.TYPE_EVO_LINE_STAGE_COUNT,
    fixedKeys = {
        enum_defs.EVO_STAGE_BASIC,
        enum_defs.EVO_STAGE_STAGE_1,
        enum_defs.EVO_STAGE_STAGE_2,
    },
    fixedValues = { [enum_defs.EVO_STAGE_BASIC] = 1 },
}

common_field_defs.TYPE_EVO_LINE_WEIGHTED = {
    type = "tuple",
    fields = {
        { name = "weight", definition = common_field_defs.TYPE_WEIGHT },
        { name = "evoLine", definition = common_field_defs.TYPE_EVO_LINE_COUNTS_BY_STAGE },
    },
}

common_field_defs.TYPE_EVO_LINE_WEIGHTED_LIST = {
    type = "list",
    elementDefinition = common_field_defs.TYPE_EVO_LINE_WEIGHTED,
}

-------------------- Custom evo line module arguments --------------------

common_field_defs.TYPE_EVO_LINE_EXCLUDE_TRAINERS = {
    name = "excludeTrainerProxies",
    displayName = "Exclude Trainers from Evo Lines",
    description = "When enabled, playable trainer will not be included in any evo line but will always be BASIC only"
        .. " cards. If not set, they are included and any of them can become the first stage of an evo line.",
    definition = {
        type = "boolean",
    },
    default = false,
}

common_field_defs.TYPE_ENERGY_TYPE_WEIGHTS = {
    name = "typeWeights",
    displayName = "Type Weights",
    description = "Weights for each monster energy type in the randomization pool",
    definition = common_field_defs.TYPE_ENERGY_TYPE_WEIGHTED_TABLE,
    -- even spread except colorless a bit higher. not 2:3 so minimize reuse has room to vary
    default = {
        [enum_defs.ENERGY_TYPE_FIRE] = 4,
        [enum_defs.ENERGY_TYPE_GRASS] = 4,
        [enum_defs.ENERGY_TYPE_LIGHTNING] = 4,
        [enum_defs.ENERGY_TYPE_WATER] = 4,
        [enum_defs.ENERGY_TYPE_FIGHTING] = 4,
        [enum_defs.ENERGY_TYPE_PSYCHIC] = 4,
        [enum_defs.ENERGY_TYPE_COLORLESS] = 6,
    },
}

common_field_defs.TYPE_EVO_LINE_BRANCHING_BASES_COLORLESS = {
    name = "branchingBasesColorless",
    displayName = "Branching Base Type",
    description = "When a line branches, whether shared cards before the branch are forced to Colorless"
        .. " or can be any energy type",
    definition = common_field_defs.TYPE_EVO_LINE_BRANCHING_BASE_WEIGHTED_TABLE,
    default = {
        [enum_defs.BRANCHING_BASE_COLORLESS] = 3,
        [enum_defs.BRANCHING_BASE_ANY_TYPE] = 1,
    },
}

common_field_defs.TYPE_EVO_LINE_BRANCH_ROOT_CONSISTENCY = {
    name = "branchRootConsistency",
    displayName = "Branch Root Type Consistency",
    description = "Whether at least one branch should match the basic's energy type or not. `Unbiased` means it does"
        .. " not consider this when selecting types, `Match Branch Root` means that at least one branch will"
        .. " match the branch root line, `Avoid Branch Root` means that all branches will"
        .. " try to be a different type than the branch root",
    definition = common_field_defs.TYPE_EVO_LINE_BRANCH_ROOT_WEIGHTED_TABLE,
    default = {
        [enum_defs.BRANCH_ROOT_UNBIASED] = 2,
        [enum_defs.BRANCH_ROOT_MATCH] = 7,
        [enum_defs.BRANCH_ROOT_AVOID] = 1,
    },
}

common_field_defs.TYPE_EVO_LINE_INTER_BRANCH_TYPES = {
    name = "interBranchTypes",
    displayName = "Inter Branch Types",
    description = "When selecting types for a  (after the first one), will it choose the same type as a branch or "
        .. " different type."
        .. " `Unbiased` means that it does not consider other branches when selecting types."
        .. " `Match` means it will choose the same type as another branch."
        .. " `Different` means it will choose a type not currently used by another branch.",
    definition = common_field_defs.TYPE_EVO_LINE_INTER_BRANCH_WEIGHTED_TABLE,
    default = {
        [enum_defs.INTER_BRANCH_UNBIASED] = 2,
        [enum_defs.INTER_BRANCH_MATCH] = 1,
        [enum_defs.INTER_BRANCH_DIFFER] = 7,
    },
}

common_field_defs.TYPE_EVO_LINE_POOL = {
    name = "evoLinePool",
    displayName = "Evolution Lines Pool",
    description = "Weighted evolution lines. Each evo line lists how many cards appear at STAGE_1 and"
        .. " STAGE_2 (BASIC is always 1). STAGE_1 slots evolve from the basic. STAGE_2 slots are"
        .. " distributed as evenly as possible between STAGE_1 slots. \n"
        .. " For reference when building lines, there are 155 different named monster cards - 80 Basics"
        .. " (27 Basic/Basic, 26 Basic/Stage 1, 17 Basic/Stage 2), 57 Stage 1 (39 Stage 1/Stage 1,"
        .. " 18 Stage 1/Stage 2), and 18 Stage 2 cards.\n"
        .. " Note that if not using ALL_TOGETHER grouping, it will automatically adjust lines based on"
        .. " what is in the pools so the exact numbers may not match the weights depending on how many"
        .. " of each stage are left.",
    definition = common_field_defs.TYPE_EVO_LINE_WEIGHTED_LIST,
    -- Semi arbitrary but fairly similar to the rom values but with some more
    -- branches just for funsies
    default = {
        {
            -- Similar for basic onlies - the 3 stage and 2 stage will
            -- still leave some that would evo out so account for them
            -- here too
            -- 80 - (11 + 1 + 1 + 1)(14) - (30 + 1 + 3)(34) = 32
            weight = 32,
            evoLine = {
                [enum_defs.EVO_STAGE_BASIC] = 1,
                [enum_defs.EVO_STAGE_STAGE_1] = 0,
                [enum_defs.EVO_STAGE_STAGE_2] = 0,
            },
        },
        {
            -- first stage will prefer intermediates for 3 chain evos,
            -- but there will be some leftover for 2 chain evos to
            -- account for as well
            -- 57 - (11 + 1 + 1 + 1)(14) - 3 - (2 * 4)(8) = 32
            weight = 34,
            evoLine = {
                [enum_defs.EVO_STAGE_BASIC] = 1,
                [enum_defs.EVO_STAGE_STAGE_1] = 1,
                [enum_defs.EVO_STAGE_STAGE_2] = 0,
            },
        },
        {
            -- 2 stage will fill nicely
            -- 18 - 2 - 2 -3 = 11
            weight = 11,
            evoLine = {
                [enum_defs.EVO_STAGE_BASIC] = 1,
                [enum_defs.EVO_STAGE_STAGE_1] = 1,
                [enum_defs.EVO_STAGE_STAGE_2] = 1,
            },
        },
        {
            -- Energy type stone based evo line
            weight = 1,
            evoLine = {
                [enum_defs.EVO_STAGE_BASIC] = 1,
                [enum_defs.EVO_STAGE_STAGE_1] = 3,
                [enum_defs.EVO_STAGE_STAGE_2] = 0,
            },
        },
        {
            -- Fossil evo line
            weight = 1,
            evoLine = {
                [enum_defs.EVO_STAGE_BASIC] = 1,
                [enum_defs.EVO_STAGE_STAGE_1] = 3,
                [enum_defs.EVO_STAGE_STAGE_2] = 2,
            },
        },
        {
            -- Just one for fun
            weight = 1,
            evoLine = {
                [enum_defs.EVO_STAGE_BASIC] = 1,
                [enum_defs.EVO_STAGE_STAGE_1] = 1,
                [enum_defs.EVO_STAGE_STAGE_2] = 2,
            },
        },
        {
            -- Getting a bit crazy with this one
            weight = 1,
            evoLine = {
                [enum_defs.EVO_STAGE_BASIC] = 1,
                [enum_defs.EVO_STAGE_STAGE_1] = 2,
                [enum_defs.EVO_STAGE_STAGE_2] = 3,
            },
        },
        {
            -- Just to make things a bit more interesting for others too
            weight = 4,
            evoLine = {
                [enum_defs.EVO_STAGE_BASIC] = 1,
                [enum_defs.EVO_STAGE_STAGE_1] = 2,
                [enum_defs.EVO_STAGE_STAGE_2] = 0,
            },
        },
    },
}

-------------------- Fix evo line (schema + args) --------------------

common_field_defs.TYPE_FIX_EVO_LINE_MODE = {
    type = "string",
    constraint = {
        type = "enum",
        values = {
            enum_defs.FIX_EVO_LINE_MODE_MATCH_PREVIOUS,
            enum_defs.FIX_EVO_LINE_MODE_REDISTRIBUTE,
        },
    },
}

common_field_defs.TYPE_FIX_EVO_LINE_BRANCH_HANDLING_SCOPE = {
    type = "string",
    constraint = {
        type = "enum",
        values = enum_defs.BRANCH_HANDLING_KEYS,
    },
}

common_field_defs.TYPE_FIX_EVO_LINE_BRANCH_HANDLING_SCOPE_NO_SEPARATE = {
    type = "string",
    constraint = {
        type = "enum",
        values = enum_defs.BRANCH_HANDLING_KEYS_NO_SEPARATE,
    },
}

common_field_defs.TYPE_FIX_EVO_LINE_MODE_HP = {
    name = "mode",
    displayName = "Mode",
    description = "'Match Previous' raises later stage cards HP to the highest HP seen in earlier stages."
        .. " 'Redistribute' swaps around existing HPs so existing values are kept when possible",
    definition = common_field_defs.TYPE_FIX_EVO_LINE_MODE,
    default = enum_defs.FIX_EVO_LINE_MODE_REDISTRIBUTE,
}

common_field_defs.TYPE_FIX_EVO_LINE_MODE_RETREAT_COST = {
    name = common_field_defs.TYPE_FIX_EVO_LINE_MODE_HP.name,
    displayName = common_field_defs.TYPE_FIX_EVO_LINE_MODE_HP.displayName,
    description = "'Match Previous' raises later stage cards retreat cost to the highest retreat cost seen in"
        .. " earlier stages. 'Redistribute' swaps around existing retreat costs so existing values are kept when"
        .. " possible",
    definition = common_field_defs.TYPE_FIX_EVO_LINE_MODE,
    default = enum_defs.FIX_EVO_LINE_MODE_REDISTRIBUTE,
}

common_field_defs.TYPE_FIX_EVO_LINE_BRANCH_HANDLING = {
    name = "branchHandling",
    displayName = "Branch Handling",
    description = "'All Together' orders by stage across the whole line. 'Individual Branches' makes each branch"
        .. " path consistent (shared root plus that branch) without comparing across branches."
        .. " 'Separate Branches' fixes shared roots and each branch tips with no continuity between them.",
    definition = common_field_defs.TYPE_FIX_EVO_LINE_BRANCH_HANDLING_SCOPE,
    default = enum_defs.BRANCH_HANDLING_ALL_TOGETHER,
}

common_field_defs.TYPE_FIX_EVO_LINE_BRANCH_HANDLING_NO_SEPARATE = {
    name = common_field_defs.TYPE_FIX_EVO_LINE_BRANCH_HANDLING.name,
    displayName = common_field_defs.TYPE_FIX_EVO_LINE_BRANCH_HANDLING.displayName,
    description = "'All Together' orders by stage across the whole line. 'Individual Branches' makes each branch"
        .. " path consistent (shared root plus that branch) without comparing across branches.",
    definition = common_field_defs.TYPE_FIX_EVO_LINE_BRANCH_HANDLING_SCOPE_NO_SEPARATE,
    default = enum_defs.BRANCH_HANDLING_ALL_TOGETHER,
}

return common_field_defs
