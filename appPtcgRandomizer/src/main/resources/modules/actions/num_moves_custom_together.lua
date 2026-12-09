local common_field_defs = require("modules.util.common_field_defs")
local custom_pool_utils = require("modules.util.custom_pool_utils")
local pool_utils = require("modules.util.pool_utils")

local module
module = {
    id = "num_moves_custom_together",
    name = "Randomize Num Moves (Custom, All Together)",
    description = "Randomizes the number of moves per card using custom values from one shared pool",
    groups = { "Monsters", "Support", "Moves", "Attacks", "Powers" },
    author = "Redacted Rice",
    version = "0.9",
    requires = {
        PtcgRandomizer = "0.9.0",
    },
    arguments = {
        common_field_defs.TYPE_RANDOMIZATION_APPROACH,
        {
            name = "numMovesPool",
            displayName = "Move Count Pool",
            description = "Weighted move counts used for every card (weight then num moves)",
            definition = common_field_defs.TYPE_NUM_MOVES_WEIGHTED_LIST,
            default = {
                { weight = 3, value = 1 },
                { weight = 2, value = 2 },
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
    custom_pool_utils.numMoves.expandWeightedList(args.numMovesPool):useToRandomize(targets, "setNumMoves", options)
end

return module
