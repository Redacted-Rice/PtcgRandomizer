local common_field_defs = require("modules.util.common_field_defs")
local custom_pool_utils = require("modules.util.custom_pool_utils")
local pool_utils = require("modules.util.pool_utils")

local module
module = {
    id = "retreat_cost_custom_together",
    name = "Randomize Retreat Cost (Custom, All Together)",
    description = "Randomizes retreat cost using custom values from one shared pool",
    groups = { "Monsters", "Retreat Cost" },
    author = "Redacted Rice",
    version = "0.9",
    requires = {
        PtcgRandomizer = "0.9.0",
    },
    arguments = {
        common_field_defs.TYPE_RANDOMIZATION_APPROACH,
        {
            name = "retreatPool",
            displayName = "Retreat Cost Pool",
            description = "Shared weighted retreat cost values used for every card",
            definition = common_field_defs.TYPE_RETREAT_COST_WEIGHTED_LIST,
            default = {
                { weight = 1, value = 0 },
                { weight = 5, value = 1 },
                { weight = 3, value = 2 },
                { weight = 1, value = 3 },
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
    custom_pool_utils.retreat.expandWeightedList(args.retreatPool):useToRandomize(targets, "retreatCost", options)
end

return module
