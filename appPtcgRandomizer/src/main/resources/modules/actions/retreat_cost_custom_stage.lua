local common_field_defs = require("modules.util.common_field_defs")
local custom_pool_utils = require("modules.util.custom_pool_utils")
local pool_utils = require("modules.util.pool_utils")

local module
module = {
    id = "retreat_cost_custom_stage",
    name = "Randomize Retreat Cost (Custom, By Stage)",
    description = "Randomizes retreat cost using custom values keyed by the card's evo stage",
    groups = { "Monsters", "Retreat Cost" },
    author = "Redacted Rice",
    version = "0.9",
    requires = {
        PtcgRandomizer = "0.9.0",
    },
    arguments = {
        common_field_defs.TYPE_RANDOMIZATION_APPROACH,
        {
            name = "retreatPools",
            displayName = "Retreat Cost Pools by Stage",
            description = "Weighted retreat cost values for each card's evolution stage. When randomizing it will take"
                .. " a value from the pool that matches the current card's evolution stage",
            definition = common_field_defs.TYPE_RETREAT_COST_WEIGHTED_POOL_BY_STAGE,
            default = {
                BASIC = {
                    { weight = 2, value = 0 },
                    { weight = 4, value = 1 },
                    { weight = 1, value = 2 },
                    { weight = 1, value = 3 },
                },
                STAGE_1 = {
                    { weight = 1, value = 0 },
                    { weight = 3, value = 1 },
                    { weight = 3, value = 2 },
                    { weight = 1, value = 3 },
                },
                STAGE_2 = {
                    { weight = 1, value = 1 },
                    { weight = 3, value = 2 },
                    { weight = 3, value = 3 },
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
        .buildStagePoolGroup(args.retreatPools, targets)
        :useToRandomize(targets, "stage", "retreatCost", options)
end

return module
