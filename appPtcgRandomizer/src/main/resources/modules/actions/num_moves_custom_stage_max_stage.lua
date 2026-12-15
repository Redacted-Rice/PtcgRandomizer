local common_field_defs = require("modules.util.common_field_defs")
local custom_pool_utils = require("modules.util.custom_pool_utils")
local pool_utils = require("modules.util.pool_utils")

local module
module = {
    id = "num_moves_custom_stage_max_stage",
    name = "Randomize Num Moves (Custom, By Stage + Max Stage)",
    description = "Randomizes the number of moves per card using custom values keyed by the card's evo stage"
        .. " and evo line max stage",
    groups = { "Monsters", "Support", "Moves", "Attacks", "Powers" },
    author = "Redacted Rice",
    version = "0.9",
    requires = {
        PtcgRandomizer = "0.9.0",
    },
    needs = {
        { name = "evoLineMaxStage", type = "EvolutionStage" },
    },
    arguments = {
        common_field_defs.TYPE_RANDOMIZATION_APPROACH,
        {
            name = "numMovesPools",
            displayName = "Move Count Pools by Max Stage then Stage",
            description = "Weighted move counts keyed by the evolution line's max stage then card's evo"
                .. " stage (weight then num moves). When randomizing it will pick the pool that matches the"
                .. " current cards max stage and evo stage to pull a value from",
            definition = common_field_defs.TYPE_NUM_MOVES_WEIGHTED_POOL_BY_MAX_STAGE_AND_STAGE,
            default = {
                BASIC = {
                    BASIC = {
                        { weight = 2, value = 1 },
                        { weight = 3, value = 2 },
                    },
                },
                STAGE_1 = {
                    BASIC = {
                        { weight = 2, value = 1 },
                        { weight = 1, value = 2 },
                    },
                    STAGE_1 = {
                        { weight = 1, value = 1 },
                        { weight = 2, value = 2 },
                    },
                },
                STAGE_2 = {
                    BASIC = {
                        { weight = 4, value = 1 },
                        { weight = 1, value = 2 },
                    },
                    STAGE_1 = {
                        { weight = 1, value = 1 },
                        { weight = 1, value = 2 },
                    },
                    STAGE_2 = {
                        { weight = 1, value = 2 },
                    },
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
        .buildStageMaxStagePoolGroup(args.numMovesPools, targets)
        :useToRandomize(targets, pool_utils.stageAndMaxStageKey, "setNumMoves", options)
end

return module
