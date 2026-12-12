local common_field_defs = require("modules.util.common_field_defs")
local pool_utils = require("modules.util.pool_utils")

local module
module = {
    id = "retreat_cost_cards_stage_max_stage",
    name = "Randomize Retreat Cost (From Cards, By Stage + Max Stage)",
    description = "Randomizes retreat cost using existing card values grouped by the card's evo stage and"
        .. " evo line max stage",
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
        common_field_defs.TYPE_SOURCE,
        common_field_defs.TYPE_DUPLICATES,
        common_field_defs.TYPE_RANDOMIZATION_APPROACH,
    },
    execute = function(args)
        return module.randomizeRetreatCost(args)
    end,
}

function module.randomizeRetreatCost(args)
    local sourceCards = pool_utils.sourceCards(args.source)
    local targets = context.modified.cards:getRandomizableMonsterCards()
    local options = pool_utils.poolOptionsForCardSource(args)
    pool_utils
        .buildGroupedPool(sourceCards, pool_utils.stageAndMaxStageKey, "retreatCost", args.duplicates)
        :useToRandomize(targets, pool_utils.stageAndMaxStageKey, "retreatCost", options)
end

return module
