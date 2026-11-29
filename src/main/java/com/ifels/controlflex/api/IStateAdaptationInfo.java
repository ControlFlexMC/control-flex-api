package com.ifels.controlflex.api;

import java.util.List;
import java.util.Map;

/**
 * Effective State adaptation configuration for one concrete target.
 *
 * <p>A value object. It reflects the configuration at the moment of the query
 * and is not updated afterwards.</p>
 *
 * <p>Only the effective entry is returned. If several entries match the target
 * and no conflict winner has been selected, the provider returns {@code null}
 * instead of guessing.</p>
 *
 * @since 0.9.3.0
 */
public interface IStateAdaptationInfo {

    /** The mod that owns this adaptation entry. */
    String getModId();

    /**
     * The local entry name, for example {@code "config#01"}.
     * May be {@code null} for read-only built-in entries.
     */
    String getName();

    /** The adaptation type. */
    StateAdaptationType getType();

    /**
     * All configured targets of the effective entry, in config order.
     *
     * <p>These are config targets, not necessarily the concrete id used by the
     * query; a config target may be a glob.</p>
     *
     * @return unmodifiable list, never {@code null}
     */
    List<String> getTargets();

    /**
     * Action ids overridden by this entry.
     *
     * @return unmodifiable list, never {@code null}
     */
    List<String> getOverrideActions();

    /**
     * Default bindings per layer ({@code main}, {@code shift1}, ...).
     *
     * @return unmodifiable nested map, never {@code null}
     */
    Map<String, Map<String, String>> getDefaults();

    /**
     * Per-entry layer bindings.
     *
     * @return unmodifiable nested map, never {@code null}
     */
    Map<String, Map<String, String>> getLayers();

    /**
     * The selected move mode for a driving entry.
     *
     * <p>Returns {@code null} for {@link StateAdaptationType#HOLDING} and
     * {@link StateAdaptationType#CROSSHAIR}. A driving entry that omitted the
     * field reports {@link StateMoveMode#EIGHT_WAY}.</p>
     */
    StateMoveMode getMoveMode();
}
