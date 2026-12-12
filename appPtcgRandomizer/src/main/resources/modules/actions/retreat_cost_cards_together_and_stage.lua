local common_field_defs = require("modules.util.common_field_defs")
local enum_defs = require("modules.util.enum_defs")
local pool_utils = require("modules.util.pool_utils")

local module
module = {
    id = "retreat_cost_cards_together_and_stage",
    name = "Randomize Retreat Cost (From Cards, Together or By Stage)",
    description = "Randomizes retreat cost using existing card values either from one shared pool or keyed by"
        .. " the card's evo stage",
    groups = { "Monsters", "Retreat Cost" },
    author = "Redacted Rice",
    version = "0.9",
    requires = {
        PtcgRandomizer = "0.9.0",
    },
    arguments = {
        common_field_defs.TYPE_SOURCE,
        common_field_defs.TYPE_DUPLICATES,
        common_field_defs.TYPE_RANDOMIZATION_APPROACH,
        common_field_defs.TYPE_STAGE_GROUPING_BY_STAGE,
    },
    execute = function(args)
        return module.randomizeRetreatCost(args)
    end,
}

function module.randomizeRetreatCost(args)
    local sourceCards = pool_utils.sourceCards(args.source)
    local targets = context.modified.cards:getRandomizableMonsterCards()
    local options = pool_utils.poolOptionsForCardSource(args)

    if args.grouping == enum_defs.STAGE_GROUPING_BY_STAGE then
        pool_utils
            .buildGroupedPool(sourceCards, "stage", "retreatCost", args.duplicates)
            :useToRandomize(targets, "stage", "retreatCost", options)
    else
        pool_utils
            .buildValuePool(sourceCards, "retreatCost", args.duplicates)
            :useToRandomize(targets, "retreatCost", options)
    end
end

return module
