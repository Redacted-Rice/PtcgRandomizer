-- Randomizes evo lines from per-line slot lists: dedupe names, shuffle pools, apply stage then prevEvo.
-- BY_STAGE_AND_MAX_STAGE keeps slot shape and shuffles names within each maxStage/stage pool.
-- BY_STAGE keeps slot shape but shuffles names within each stage pool.
-- ALL_TOGETHER keeps slot shape but ignores stage when picking names.
local common_field_defs = require("modules.util.common_field_defs")
local evo_line_randomize_utils = require("modules.util.evo_line_randomize_utils")
local randomizer = require("randomizer")
local logger = require("randomizer.logger")

local module
module = {
    id = "evo_line_cards",
    name = "Randomize Evolution Lines (From Cards)",
    description = "Randomizes evolution lines with based on the evo lines from card data."
        .. " Need to re-run set evo line metadata if needed after this",
    groups = { "Monsters", "Evolutions" },
    author = "Redacted Rice",
    version = "0.9",
    requires = {
        PtcgRandomizer = "0.9.0",
    },
    needs = {
        { name = "evoLineId", type = "integer" },
        { name = "evoLineMaxStage", type = "EvolutionStage" },
    },
    arguments = {
        common_field_defs.TYPE_SOURCE,
        common_field_defs.TYPE_WITHIN_TYPE,
        common_field_defs.TYPE_EVO_LINE_STAGE_GROUPING,
    },
    execute = function(args)
        return module.randomizeEvoLines(args)
    end,
}

function module.randomizeEvoLines(args)
    local sourceCards = randomizer.list(evo_line_randomize_utils.sourceCards(args.source))
    local targets = randomizer.list(context.modified.cards:getRandomizableMonsterCardsWithProxies())
    local keyContext =
        evo_line_randomize_utils.buildNamePoolKeyContext(sourceCards, args.grouping, args.withinType, false)
    local evoLineData = evo_line_randomize_utils.extractAllEvoLineData(sourceCards, keyContext)

    logger.debug(
        "evo_line_cards source="
            .. tostring(args.source)
            .. " withinType="
            .. tostring(args.withinType)
            .. " grouping="
            .. tostring(args.grouping)
            .. " cards="
            .. sourceCards:size()
    )

    local namePools = evo_line_randomize_utils.buildNamePools(sourceCards, keyContext)
    local toModifyByName = randomizer.groupBy(targets, "name")

    evoLineData:each(function(line)
        evo_line_randomize_utils.assignEvoLineList(
            line.evoLineId,
            line.entries,
            namePools,
            keyContext,
            toModifyByName,
            line.stageCounts
        )
    end)
    evo_line_randomize_utils.finalize(args, targets, toModifyByName, keyContext)
end

return module
