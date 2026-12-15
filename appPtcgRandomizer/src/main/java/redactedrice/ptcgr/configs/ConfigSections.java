package redactedrice.ptcgr.configs;

/** Which config areas are selected, loaded, or would change in the session. */
public final class ConfigSections {
    public boolean seed;
    public boolean rules;
    public boolean actions;

    /** Every section for a full config load (seed included when the file has one). */
    public static final ConfigSections FOR_FULL_LOAD = new ConfigSections(true, true, true);

    /** Full load for presets. Seed is never applied even if the file has one. */
    public static final ConfigSections FOR_FULL_LOAD_NO_SEED = new ConfigSections(false, true, true);

    public ConfigSections(boolean seed, boolean rules, boolean actions) {
        this.seed = seed;
        this.rules = rules;
        this.actions = actions;
    }

    public boolean hasAny() {
        return seed || rules || actions;
    }

    public boolean isEmpty() {
        return !hasAny();
    }
}
