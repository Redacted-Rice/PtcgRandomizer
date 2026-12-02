package redactedrice.ptcgr.randomizer.gui.presets.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PresetsTableModelTest {
    @Test
    void formatDescriptionForTableCollapsesWhitespace() {
        assertEquals("One two.", PresetsTableModel.formatDescriptionForTable("One\n  two."));
    }
}