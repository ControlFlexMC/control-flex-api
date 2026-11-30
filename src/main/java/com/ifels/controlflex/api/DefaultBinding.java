package com.ifels.controlflex.api;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * A default binding declared at registration time.
 *
 * <p>Typed on purpose: the internal serialized form ({@code "leftStickUp|HOLD"}) is not part
 * of the API, so a change to that format cannot break bridges.</p>
 *
 * <p>v1 supports a single button. A default is only used while the user has not configured the
 * action for that layer or screen; writing an empty value means "unbound" and is respected.</p>
 *
 * <p>Defaults apply to every layer unless one or more {@link BindingLayer} scopes are added with
 * {@link #inLayer(String)}.</p>
 *
 * @since 0.9.2.2
 */
public final class DefaultBinding {

    private final String button;
    private final TriggerMode mode;
    private final Set<String> layers;

    private DefaultBinding(String button, TriggerMode mode, Set<String> layers) {
        this.button = button;
        this.mode = mode;
        this.layers = Collections.unmodifiableSet(new LinkedHashSet<String>(layers));
    }

    /**
     * @param button one of the {@link ButtonName} constants
     * @param mode   when the action fires
     */
    public static DefaultBinding of(String button, TriggerMode mode) {
        return new DefaultBinding(button, mode == null ? TriggerMode.PRESS : mode,
                Collections.<String>emptySet());
    }

    /** Restrict this default to one {@link BindingLayer}; can be called repeatedly. */
    public DefaultBinding inLayer(String layer) {
        if (layer == null || layer.isEmpty() || layers.contains(layer)) {
            return this;
        }
        Set<String> next = new LinkedHashSet<String>(layers);
        next.add(layer);
        return new DefaultBinding(button, mode, next);
    }

    public String button() {
        return button;
    }

    public TriggerMode mode() {
        return mode;
    }

    /** Declared scopes; empty means every layer. */
    public Set<String> layers() {
        return layers;
    }

    /** Whether this default may seed {@code layer}. */
    public boolean appliesTo(String layer) {
        return layers.isEmpty() || (layer != null && layers.contains(layer));
    }
}
