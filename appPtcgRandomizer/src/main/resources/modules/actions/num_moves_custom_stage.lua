local common_field_defs = require("modules.util.common_field_defs")
local custom_pool_utils = require("modules.util.custom_pool_utils")
local pool_utils = require("modules.util.pool_utils")

local module
module = {
    id = "num_moves_custom_stage",
    name = "Randomize Num Moves (Custom, By Stage)",
    description = "Randomizes the number of moves per card using custom values keyed by the card's evo stage",
    groups = { "Monsters", "Support", "Moves", "Attacks", "Powers" },
    author = "Redacted Rice",
    version = "0.9",
    requires = {
        PtcgRandomizer = "0.9.0",
    },
    arguments = {
        common_field_defs.TYPE_RANDOMIZATION_APPROACH,
        {
            name = "numMovesPools",
            displayName = "Move Count Pools by Stage",
            description = "Weighted move counts for each card's evolution stage (weight then num moves)."
                .. " When randomizing it will take a value from the pool that matches the current card's evo stage",
            definition = common_field_defs.TYPE_NUM_MOVES_WEIGHTED_POOL_BY_STAGE,
            default = {
                BASIC = {
                    { weight = 3, value = 1 },
                    { weight = 1, value = 2 },
                },
                STAGE_1 = {
                    { weight = 1, value = 1 },
                    { weight = 3, value = 2 },
                },
                STAGE_2 = {
                    { weight = 1, value = 2 },
                },
            },
        },
    },
    execute = function(args)
        return module.randomizeNumMoves(args)
    end,
}

function module.randomizeNumMoves(args)
    local targets = context.modified.cards:getRandomizableMonsterCards()
    local options = pool_utils.poolOptions(args.approach)
    custom_pool_utils.numMoves
        .buildStagePoolGroup(args.numMovesPools, targets)
        :useToRandomize(targets, "stage", "setNumMoves", options)
end

return module
