-- Removes branching the same way playable trainers are removed from evo lines: demote all evos.
local evo_line_randomize_utils = require("modules.util.evo_line_randomize_utils")
local randomizer = require("randomizer")

local module
module = {
    id = "evo_line_remove_branching",
    name = "Remove Branching Evolutions",
    description = "Removes branching evo lines by making all teh branching evolutions basics instead and adjusting any"
        .. " later cards in the evo line accordingly."
        .. " Need to re-run set evo line metadata if needed after this",
    groups = { "Monsters", "Evolutions" },
    author = "Redacted Rice",
    version = "0.9",
    requires = {
        PtcgRandomizer = "0.9.0",
    },
    seeded = false,
    execute = function(args)
        return module.fixBranchingEvoLines(args)
    end,
}

function module.fixBranchingEvoLines(args)
    local modified = randomizer.list(context.modified.cards:getRandomizableMonsterCardsWithProxies())
    local toModifyByPrevEvo = modified
        :filter(function(card)
            return not card.prevEvoName:isEmpty()
        end)
        :groupBy("prevEvoName:toString")
    -- Get the branching evo cards
    local modifiedBranches = modified
        :filter(function(card)
            local evos = toModifyByPrevEvo:get(card.name:toString())
            return evos ~= nil and evos:select("name:toString"):removeDuplicates():size() > 1
        end)
        :select("name:toString")
        :removeDuplicates()

    -- For each branching, demote any evos
    modifiedBranches:each(function(modifiedBranchingName)
        evo_line_randomize_utils.demoteEvosOf(
            modifiedBranchingName,
            toModifyByPrevEvo,
            "evo_line_remove_branching",
            " of branching card " .. modifiedBranchingName
        )
    end)

    evo_line_randomize_utils.syncEvoAIData(modified)
end

return module
