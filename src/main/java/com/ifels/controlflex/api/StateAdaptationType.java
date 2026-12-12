package com.ifels.controlflex.api;

/**
 * State adaptation type.
 *
 * @since 0.9.2.5
 */
public enum StateAdaptationType {
    /** Vehicle state; target is an entity type id. */
    DRIVING,
    /** Held-item state; target is an item id. */
    HOLDING,
    /** Crosshair state; target is a {@code block:} or {@code entity:} id. */
    CROSSHAIR
}
