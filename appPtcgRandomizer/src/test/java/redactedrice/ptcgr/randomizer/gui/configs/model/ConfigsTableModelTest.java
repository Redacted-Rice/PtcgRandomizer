package redactedrice.ptcgr.randomizer.gui.configs.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ConfigsTableModelTest {
    @Test
    void formatDescriptionForTableCollapsesWhitespace() {
        assertEquals("One two.", ConfigsTableModel.formatDescriptionForTable("One\n  two."));
    }
}