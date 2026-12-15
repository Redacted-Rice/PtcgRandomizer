-- Canonical enum value strings for module arguments and runtime comparisons.
-- Require as modules.util.enum_defs
local enum_defs = {}

-------------------- Java backed enums --------------------

enum_defs.RANDOMIZATION_APPROACH_FULLY_RANDOM = "FULLY_RANDOM"
enum_defs.RANDOMIZATION_APPROACH_MINIMIZE_REPEATS = "MINIMIZE_REPEATS"

enum_defs.DATA_SOURCE_ROM = "ROM"
enum_defs.DATA_SOURCE_CURRENT = "CURRENT"

enum_defs.DUPLICATE_HANDLING_REMOVE = "REMOVE_DUPLICATES"
enum_defs.DUPLICATE_HANDLING_KEEP = "KEEP_DUPLICATES"

enum_defs.STAGE_GROUPING_ALL_TOGETHER = "ALL_TOGETHER"
enum_defs.STAGE_GROUPING_BY_STAGE = "BY_STAGE"
enum_defs.STAGE_GROUPING_BY_STAGE_AND_MAX_STAGE = "BY_STAGE_AND_MAX_STAGE"

enum_defs.MOVE_KIND_ALL_MOVES = "ALL_MOVES"
enum_defs.MOVE_KIND_ATTACKS = "ATTACKS"
enum_defs.MOVE_KIND_POWERS = "POWERS"

enum_defs.EVO_STAGE_BASIC = "BASIC"
enum_defs.EVO_STAGE_STAGE_1 = "STAGE_1"
enum_defs.EVO_STAGE_STAGE_2 = "STAGE_2"
enum_defs.EVO_STAGE_STAGE_2_WITHOUT_STAGE_1 = "STAGE_2_WITHOUT_STAGE_1"

enum_defs.ENERGY_TYPE_FIRE = "FIRE"
enum_defs.ENERGY_TYPE_GRASS = "GRASS"
enum_defs.ENERGY_TYPE_LIGHTNING = "LIGHTNING"
enum_defs.ENERGY_TYPE_WATER = "WATER"
enum_defs.ENERGY_TYPE_FIGHTING = "FIGHTING"
enum_defs.ENERGY_TYPE_PSYCHIC = "PSYCHIC"
enum_defs.ENERGY_TYPE_COLORLESS = "COLORLESS"
enum_defs.ENERGY_TYPE_UNUSED = "UNUSED_TYPE"

enum_defs.ENERGY_TYPE_KEYS = {
    enum_defs.ENERGY_TYPE_FIRE,
    enum_defs.ENERGY_TYPE_GRASS,
    enum_defs.ENERGY_TYPE_LIGHTNING,
    enum_defs.ENERGY_TYPE_WATER,
    enum_defs.ENERGY_TYPE_FIGHTING,
    enum_defs.ENERGY_TYPE_PSYCHIC,
    enum_defs.ENERGY_TYPE_COLORLESS,
}

-------------------- Lua string enums --------------------

-- Type pool scope
enum_defs.TYPE_POOL_ALL_TOGETHER = "All Together"
enum_defs.TYPE_POOL_WITHIN_TYPE = "Within Type"
enum_defs.TYPE_POOL_WITHIN_SUBTYPE = "Within Subtype"

-- Custom evo line type policy weights
enum_defs.BRANCHING_BASE_COLORLESS = "Colorless"
enum_defs.BRANCHING_BASE_ANY_TYPE = "Any Type"
enum_defs.BRANCHING_BASE_KEYS = {
    enum_defs.BRANCHING_BASE_COLORLESS,
    enum_defs.BRANCHING_BASE_ANY_TYPE,
}

enum_defs.BRANCH_ROOT_UNBIASED = "Unbiased"
enum_defs.BRANCH_ROOT_MATCH = "Match Branch Root"
enum_defs.BRANCH_ROOT_AVOID = "Avoid Branch Root"
enum_defs.BRANCH_ROOT_KEYS = {
    enum_defs.BRANCH_ROOT_UNBIASED,
    enum_defs.BRANCH_ROOT_MATCH,
    enum_defs.BRANCH_ROOT_AVOID,
}

enum_defs.INTER_BRANCH_UNBIASED = "Unbiased"
enum_defs.INTER_BRANCH_MATCH = "Match"
enum_defs.INTER_BRANCH_DIFFER = "Different"
enum_defs.INTER_BRANCH_KEYS = {
    enum_defs.INTER_BRANCH_UNBIASED,
    enum_defs.INTER_BRANCH_MATCH,
    enum_defs.INTER_BRANCH_DIFFER,
}

-- Fix evo line modules
enum_defs.FIX_EVO_LINE_MODE_MATCH_PREVIOUS = "Match Previous"
enum_defs.FIX_EVO_LINE_MODE_REDISTRIBUTE = "Redistribute"

enum_defs.BRANCH_HANDLING_ALL_TOGETHER = "All Together"
enum_defs.BRANCH_HANDLING_INDIVIDUAL = "Individual Branches"
enum_defs.BRANCH_HANDLING_SEPARATE = "Separate Branches"
enum_defs.BRANCH_HANDLING_KEYS = {
    enum_defs.BRANCH_HANDLING_ALL_TOGETHER,
    enum_defs.BRANCH_HANDLING_INDIVIDUAL,
    enum_defs.BRANCH_HANDLING_SEPARATE,
}
enum_defs.BRANCH_HANDLING_KEYS_NO_SEPARATE = {
    enum_defs.BRANCH_HANDLING_ALL_TOGETHER,
    enum_defs.BRANCH_HANDLING_INDIVIDUAL,
}

return enum_defs
