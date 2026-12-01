package redactedrice.ptcgr.randomizer.gui.presets;

/** Values from the save preset dialog before writing a preset file. */
public final class PresetMetadata {
    public boolean includeSeed;
    public String name;
    public String description;

    public PresetMetadata(boolean includeSeed, String name, String description) {
        this.includeSeed = includeSeed;
        this.name = name;
        this.description = description;
    }
}