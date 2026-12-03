package redactedrice.ptcgr.randomizer.gui.configs.dialog;

/** Values from the save preset dialog before writing a preset file. */
public final class ConfigMetadata {
    public String name;
    public String description;

    public ConfigMetadata(String name, String description) {
        this.name = name;
        this.description = description;
    }
}