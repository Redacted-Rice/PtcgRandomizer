local common_field_defs = require("modules.util.common_field_defs")
local pool_utils = require("modules.util.pool_utils")
local types_util = require("modules.util.types_util")

-- Keeps each evo line on the same type drawn from ROM or CURRENT. Only even when REMOVE_DUPLICATES.
local module
module = {
    id = "types_cards_evo_lines",
    name = "Randomize Evo Line Types (From Cards)",
    description = "Randomizes the energy type for each evolution line and sets all cards in the evo line to that type",
    groups = { "Monsters", "Energy Type", "Evolutions" },
    author = "Redacted Rice",
    version = "0.9",
    requires = {
        PtcgRandomizer = "0.9.0",
    },
    needs = {
        { name = "evoLineId", type = "integer" },
    },
    arguments = {
        common_field_defs.TYPE_SOURCE,
        common_field_defs.TYPE_DUPLICATES,
        common_field_defs.TYPE_RANDOMIZATION_APPROACH,
    },
    execute = function(args)
        return module.randomizeEvoLineTypes(args)
    end,
}

function module.randomizeEvoLineTypes(args)
    types_util.randomizeEvoLineTypes(
        types_util.buildEvoLineTypePoolFromCards(args),
        pool_utils.poolOptionsForCardSource(args)
    )
end

return module
