package redactedrice.ptcgr.randomizer.gui.presets;

/** Values from the save preset dialog before writing a preset file. */
public final class PresetMetadata {
    public String name;
    public String description;

    public PresetMetadata(String name, String description) {
        this.name = name;
        this.description = description;
    }
}