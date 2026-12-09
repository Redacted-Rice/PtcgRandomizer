local randomizer = require("randomizer")

local module
module = {
    id = "move_types_colorless",
    name = "All Moves Colorless",
    description = "Changes all moves to only use colorless energies",
    seeded = false,
    groups = { "Monsters", "Moves", "Attacks", "Energy Type" },
    author = "Redacted Rice",
    version = "0.9",
    requires = {
        PtcgRandomizer = "0.9.0",
    },
    execute = function(args)
        return module.setAllMovesColorless(args)
    end,
}

function module.setAllMovesColorless()
    local EnergyType = context.EnergyType
    randomizer.list(context.modified.cards:getRandomizableMonsterCards()):each(function(mon)
        for moveSlot = 0, mon:getNumMoves() - 1 do
            local move = mon:getMove(moveSlot)
            local totalCost = move:getCost(EnergyType.COLORLESS) + move:getNonColorlessEnergyCosts()
            move:clearCosts()
            move:setCost(EnergyType.COLORLESS, totalCost)
            -- True = force set even for assignments
            mon:setMove(move, moveSlot, true)
        end
    end)
end

return module
