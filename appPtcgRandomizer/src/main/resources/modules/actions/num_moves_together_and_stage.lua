local common_field_defs = require("modules.util.common_field_defs")
local enum_defs = require("modules.util.enum_defs")
local pool_utils = require("modules.util.pool_utils")

local module
module = {
    id = "num_moves_together_and_stage",
    name = "Randomize Num Moves (From Cards, All Together or By Stage)",
    description = "Randomizes the number of moves per card, either from one shared pool or grouped by the"
        .. " card's evo stage",
    groups = { "Monsters", "Support", "Moves", "Attacks", "Powers" },
    author = "Redacted Rice",
    version = "0.9",
    requires = {
        PtcgRandomizer = "0.9.0",
    },
    arguments = {
        common_field_defs.TYPE_SOURCE,
        common_field_defs.TYPE_DUPLICATES,
        common_field_defs.TYPE_RANDOMIZATION_APPROACH,
        common_field_defs.TYPE_STAGE_GROUPING_ALL_TOGETHER,
    },
    execute = function(args)
        return module.randomizeNumMoves(args)
    end,
}

function module.randomizeNumMoves(args)
    local sourceCards = pool_utils.sourceCards(args.source)
    local targets = context.modified.cards:getRandomizableMonsterCards()
    local options = pool_utils.poolOptionsForCardSource(args)

    if args.grouping == enum_defs.STAGE_GROUPING_BY_STAGE then
        pool_utils
            .buildGroupedPool(sourceCards, "stage", "getNumMoves", args.duplicates)
            :useToRandomize(targets, "stage", "setNumMoves", options)
    else
        pool_utils
            .buildValuePool(sourceCards, "getNumMoves", args.duplicates)
            :useToRandomize(targets, "setNumMoves", options)
    end
end

return module
