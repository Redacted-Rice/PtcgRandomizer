local common_field_defs = require("modules.util.common_field_defs")
local pool_utils = require("modules.util.pool_utils")
local types_util = require("modules.util.types_util")

-- Keeps each evo line on the same type drawn from a custom weighted type pool.
local module
module = {
    id = "types_custom_evo_lines",
    name = "Randomize Evo Line Types (Custom)",
    description = "Randomizes the energy type for each evolution line and sets all cards in the evo line to that type"
        .. " using custom type weights",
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
        common_field_defs.TYPE_RANDOMIZATION_APPROACH,
        common_field_defs.TYPE_ENERGY_TYPE_WEIGHTS,
    },
    execute = function(args)
        return module.randomizeEvoLineTypes(args)
    end,
}

function module.randomizeEvoLineTypes(args)
    types_util.randomizeEvoLineTypes(
        types_util.buildTypePoolFromWeights(args.typeWeights),
        pool_utils.poolOptions(args.approach)
    )
end

return module
