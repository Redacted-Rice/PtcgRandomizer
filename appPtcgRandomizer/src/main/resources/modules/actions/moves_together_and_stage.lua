local randomizer = require("randomizer")
local common_field_defs = require("modules.util.common_field_defs")
local enum_defs = require("modules.util.enum_defs")
local pool_utils = require("modules.util.pool_utils")
local move_utils = require("modules.util.move_utils")

local module
module = {
    id = "moves_together_and_stage",
    name = "Randomize Existing Moves (From Cards, All Together or By Stage)",
    description = "Randomizes existing attacks and/or powers, either from one shared pool or grouped by the card's evo"
        .. " stage. Does not change the number of moves per card",
    groups = { "Monsters", "Moves", "Attacks", "Powers" },
    author = "Redacted Rice",
    version = "0.9",
    requires = {
        PtcgRandomizer = "0.9.0",
    },
    arguments = {
        common_field_defs.TYPE_SOURCE,
        common_field_defs.TYPE_DUPLICATES,
        common_field_defs.TYPE_RANDOMIZATION_APPROACH,
        common_field_defs.TYPE_MOVE_KIND,
        common_field_defs.TYPE_WITHIN_TYPE,
        common_field_defs.TYPE_STAGE_GROUPING_ALL_TOGETHER,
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

    if
        pool_utils.stageGroupingSplitsIntoPools(args.grouping)
        or pool_utils.typeGroupingSplitsIntoPools(args.withinType)
    then
        local key = move_utils.groupKey(args)
        move_utils.buildGroupedPool(args, key):useToRandomize(moveTargets, key, move_utils.assignChosenMove, options)
    else
        move_utils.buildPool(args):useToRandomize(moveTargets, move_utils.assignChosenMove, options)
    end
end

return module
