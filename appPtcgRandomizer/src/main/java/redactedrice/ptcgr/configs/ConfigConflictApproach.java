package redactedrice.ptcgr.configs;

/** How to apply loaded sections when they would change the session. */
public enum ConfigConflictApproach {
    /** Replace the chosen sections with the loaded config. */
    OVERWRITE,
    /** Merge the chosen sections into what is already in the session. */
    APPEND
}
