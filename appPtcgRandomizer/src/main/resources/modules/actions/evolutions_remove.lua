-- Turns every monster into a basic with no previous evolution link.
-- Clears HAS_EVOLUTION from aiFlags, and clears CardAiInfo.ENCOURAGE_EVO to NONE.
local randomizer = require("randomizer")

local module
module = {
    id = "evo_line_remove_all",
    name = "Remove All Evolutions",
    description = "Removes all evolutions by making all monsters basics."
        .. " Need to re-run set evo line metadata if needed after this",
    groups = { "Monsters", "Evolutions" },
    author = "Redacted Rice",
    version = "0.9",
    requires = {
        PtcgRandomizer = "0.9.0",
    },
    seeded = false,
    execute = function(args)
        return module.removeEvolutions(args)
    end,
}

function module.removeEvolutions()
    local basicStage = context.EvolutionStage.BASIC
    local hasEvolution = context.CardAiFlags.HAS_EVOLUTION
    local encourageEvo = context.CardAiInfo.ENCOURAGE_EVO
    local noAiInfo = context.CardAiInfo.NONE

    randomizer.list(context.modified.cards:getRandomizableMonsterCards()):each(function(card)
        card.stage = basicStage
        card.prevEvoName:clear()
        card.aiFlags:remove(hasEvolution)
        if card.aiInfo == encourageEvo then
            card.aiInfo = noAiInfo
        end
    end)
end

return module
