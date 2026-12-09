local randomizer = require("randomizer")
local common_field_defs = require("modules.util.common_field_defs")
local enum_defs = require("modules.util.enum_defs")
local pool_utils = require("modules.util.pool_utils")
local move_utils = require("modules.util.move_utils")

local module
module = {
    id = "moves_stage_max_stage",
    name = "Randomize Existing Moves (From Cards, By Stage + Max Stage)",
    description = "Randomizes existing attacks and/or powers grouped by the card's evo stage and evo line max stage."
        .. " Does not change the number of moves per card",
    groups = { "Monsters", "Moves", "Attacks", "Powers" },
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
        common_field_defs.TYPE_MOVE_KIND,
        common_field_defs.TYPE_WITHIN_TYPE,
        common_field_defs.TYPE_MOVE_NO_DUPLICATE_NAMES,
    },
    execute = function(args)
        return module.randomizeMoves(args)
    end,
}

function module.randomizeMoves(args)
    if args.moveKind == enum_defs.MOVE_KIND_POWERS then
        randomizer.changedetector.pushMoveChangeDisplay({ "name" })
    else
        randomizer.changedetector.pushMoveChangeDisplay({ "name", "energyCost", "damage" })
    end

    local moveTargets = move_utils.targets(args)
    move_utils.clearTempMoveRandTracking(moveTargets)
    local options = pool_utils.poolOptionsForCardSource(args)
    options.constraintFn = move_utils.constraintFnForArgs(args)
    local key = move_utils.stageAndMaxStageGroupKey(args)

    move_utils.buildGroupedPool(args, key):useToRandomize(moveTargets, key, move_utils.assignChosenMove, options)
end

return module
