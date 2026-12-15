-- Removes playable trainer proxies from evo lines by demoting evolutions off each proxy.
local evo_line_randomize_utils = require("modules.util.evo_line_randomize_utils")
local randomizer = require("randomizer")

local module
module = {
    id = "evo_line_playable_trainers",
    name = "Remove Playable Trainers From Evo Lines",
    description = "Removes playable trainer cards from evolution lines. Any evolutions of trainers will become"
        .. " basics and any cards in the evo line will be adjusted accordingly."
        .. " Need to re-run set evo line metadata if needed after this",
    groups = { "Monsters", "Evolutions", "Trainers" },
    author = "Redacted Rice",
    version = "0.9",
    requires = {
        PtcgRandomizer = "0.9.0",
    },
    arguments = {},
    seeded = false,
    execute = function(args)
        return module.fixPlayableTrainers(args)
    end,
}

function module.fixPlayableTrainers(args)
    local modified = randomizer.list(context.modified.cards:getRandomizableMonsterCardsWithProxies())
    local toModifyByPrevEvo = modified
        :filter(function(card)
            return not card.prevEvoName:isEmpty()
        end)
        :groupBy("prevEvoName:toString")
    -- Get the proxies
    local modifiedProxyNames = modified
        :filter(function(card)
            return card.isTrainerProxy
        end)
        :select("name:toString")
        :removeDuplicates()

    -- For each proxy, demote any evos
    modifiedProxyNames:each(function(modifiedProxyName)
        evo_line_randomize_utils.demoteEvosOf(
            modifiedProxyName,
            toModifyByPrevEvo,
            "evo_line_playable_trainers",
            " of proxy " .. modifiedProxyName
        )
    end)

    evo_line_randomize_utils.syncEvoAIData(modified)
end

return module
