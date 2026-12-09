package redactedrice.ptcgr.randomizer.gui.configs.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConfigsTableModelTest {
    @Test
    void formatDescriptionForTableCollapsesWhitespace() {
        assertEquals("One two.", ConfigsTableModel.formatDescriptionForTable("One\n  two."));
    }
}
