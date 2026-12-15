local common_field_defs = require("modules.util.common_field_defs")
local custom_pool_utils = require("modules.util.custom_pool_utils")
local pool_utils = require("modules.util.pool_utils")

local module
module = {
    id = "retreat_cost_custom_stage_max_stage",
    name = "Randomize Retreat Cost (Custom, By Stage + Max Stage)",
    description = "Randomizes retreat cost using custom values keyed by the card's evo stage and evo line max stage",
    groups = { "Monsters", "Retreat Cost" },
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
            name = "retreatPools",
            displayName = "Retreat Cost Pools by Max Stage then Stage",
            description = "Weighted retreat cost values keyed by the evolution line's max stage then card's evolution"
                .. " stage. When randomizing it will pick the pool that matches the current cards max stage and"
                .. " stage to pull a value from.",
            definition = common_field_defs.TYPE_RETREAT_COST_WEIGHTED_POOL_BY_MAX_STAGE_AND_STAGE,
            default = {
                BASIC = {
                    BASIC = {
                        { weight = 1, value = 0 },
                        { weight = 2, value = 1 },
                        { weight = 4, value = 2 },
                        { weight = 2, value = 3 },
                    },
                },
                STAGE_1 = {
                    BASIC = {
                        { weight = 2, value = 0 },
                        { weight = 4, value = 1 },
                        { weight = 1, value = 2 },
                    },
                    STAGE_1 = {
                        { weight = 1, value = 0 },
                        { weight = 4, value = 1 },
                        { weight = 2, value = 2 },
                        { weight = 1, value = 3 },
                    },
                },
                STAGE_2 = {
                    BASIC = {
                        { weight = 2, value = 0 },
                        { weight = 4, value = 1 },
                    },
                    STAGE_1 = {
                        { weight = 1, value = 0 },
                        { weight = 4, value = 1 },
                        { weight = 2, value = 2 },
                    },
                    STAGE_2 = {
                        { weight = 1, value = 1 },
                        { weight = 2, value = 2 },
                        { weight = 4, value = 3 },
                    },
                },
            },
        },
    },
    execute = function(args)
        return module.randomizeRetreatCost(args)
    end,
}

function module.randomizeRetreatCost(args)
    local targets = context.modified.cards:getRandomizableMonsterCards()
    local options = pool_utils.poolOptions(args.approach)
    custom_pool_utils.retreat
        .buildStageMaxStagePoolGroup(args.retreatPools, targets)
        :useToRandomize(targets, pool_utils.stageAndMaxStageKey, "retreatCost", options)
end

return module
