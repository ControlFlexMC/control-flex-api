package com.ifels.controlflex.api;

/**
 * Query the effective State adaptation configuration by a concrete target.
 *
 * <p>Target formats:</p>
 * <ul>
 *   <li>{@link StateAdaptationType#DRIVING}: entity type id, for example
 *       {@code "mts:builder_seat"}; an optional {@code "entity:"} prefix is
 *       accepted.</li>
 *   <li>{@link StateAdaptationType#HOLDING}: item id, for example
 *       {@code "minecraft:bow"}; an optional {@code "item:"} prefix is
 *       accepted.</li>
 *   <li>{@link StateAdaptationType#CROSSHAIR}: concrete
 *       {@code "block:<id>"} or {@code "entity:<id>"} target.</li>
 * </ul>
 *
 * <p>Queries are answered from installed, effective configuration. They do not
 * require the player to currently be in that state.</p>
 *
 * <p><b>Thread safety</b>: call from the client thread.</p>
 *
 * @since 0.9.2.5
 */
public interface IStateAdaptationProvider {

    /**
     * Return the effective adaptation for one target.
     *
     * @param type     adaptation type
     * @param targetId concrete target id in the format documented above
     * @return the effective entry, or {@code null} when no entry matches, the
     *         target is invalid, or matching entries are still in conflict
     *         without a winner
     */
    IStateAdaptationInfo getStateAdaptation(StateAdaptationType type, String targetId);
}
