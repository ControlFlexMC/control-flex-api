package com.ifels.controlflex.api;

import java.util.Objects;

/**
 * ControlFlex public API entry point.
 * Bridge mods should use this class as the sole access to ControlFlex functionality.
 *
 * <p>All methods return {@code null} (or empty/false for primitives) when
 * ControlFlex is not installed or not yet initialized.
 * Always check {@link #isAvailable()} before calling other methods in
 * initialization code.</p>
 *
 * <p>Thread safety: all methods must be called from the client thread
 * (same thread as Minecraft's game loop), unless otherwise noted.</p>
 *
 * @since 0.8.5
 */
public final class ControlFlexApi {

    private static volatile IActionStateProvider actionStateProvider;
    private static volatile IInputProvider inputProvider;
    private static volatile IActionBindingProvider actionBindingProvider;
    private static volatile ICursorController cursorController;
    private static volatile IScreenHandlerRegistry screenHandlerRegistry;
    private static volatile IPlayerStateRegistry playerStateRegistry;
    private static volatile IStateAdaptationProvider stateAdaptationProvider;
    private static volatile GuideReloadCallback guideReloadCallback;
    private static volatile IInteractiveContextRegistrar interactiveContextRegistrar;

    /**
     * API version of this library (from {@code api_version} in control-flex-api).
     *
     * <p>Not a compile-time constant, so bridge mods read the value from the
     * API classes ControlFlex actually shipped rather than a string inlined
     * at compile time.</p>
     *
     * @since 0.8.8
     */
    public static final String VERSION;

    static {
        VERSION = ApiVersion.VALUE;
    }

    private ControlFlexApi() {}

    /**
     * Check if ControlFlex is installed and initialized.
     * Returns true only when all providers are injected.
     */
    public static boolean isAvailable() {
        return actionStateProvider != null && inputProvider != null && playerStateRegistry != null;
    }

    /**
     * Check if a controller is currently connected.
     */
    public static boolean isControllerConnected() {
        IInputProvider provider = inputProvider;
        return provider != null && provider.isConnected();
    }

    /**
     * Get the action state provider for querying game/GUI action states.
     * @return provider instance, or null if ControlFlex is not available
     */
    public static IActionStateProvider getActionStateProvider() {
        return actionStateProvider;
    }

    /**
     * Get the input provider for querying controller hardware state.
     * @return provider instance, or null if ControlFlex is not available
     */
    public static IInputProvider getInputProvider() {
        return inputProvider;
    }

    /**
     * Get the action binding provider for "which button is bound, what glyph to draw".
     *
     * <p>Use this to render on-screen key hints for another mod's actions: one call
     * returns the bound buttons together with drawable glyph rectangles, already
     * resolved for the active controller skin and the currently open screen.</p>
     *
     * @return provider instance, or null if ControlFlex is not available or too old
     * @since 0.9.2.1
     */
    public static IActionBindingProvider getActionBindingProvider() {
        return actionBindingProvider;
    }

    /**
     * Get the cursor controller for placing the virtual mouse pointer.
     *
     * @return controller instance, or null if ControlFlex is not available or too old
     * @since 0.9.2.1
     */
    public static ICursorController getCursorController() {
        return cursorController;
    }

    /**
     * Get the per-screen handler registry (back press and HUD toggle for one screen class).
     *
     * <p>Registering a handler lets a bridge consume the back press on its own screen instead of
     * letting ControlFlex send Escape, and receive the HUD visibility its screen should render
     * with. One handler per screen class, exact class-name matching.</p>
     *
     * @return registry instance, or null if ControlFlex is not available or too old
     * @since 0.9.2.1 (replaces the never-published getGuiBackHandlerRegistry)
     */
    public static IScreenHandlerRegistry getScreenHandlerRegistry() {
        return screenHandlerRegistry;
    }

    /**
     * Get the player state registry for third-party mod states.
     *
     * @return registry instance, or null if ControlFlex is not available
     * @since 0.8.5
     */
    public static IPlayerStateRegistry getPlayerStateRegistry() {
        return playerStateRegistry;
    }

    /**
     * Get the provider for querying effective State adaptation configuration.
     *
     * <p>Queries take an adaptation type and a concrete target id. The provider
     * returns only the conflict-resolved effective entry; it does not require
     * the player to be in that state.</p>
     *
     * @return provider instance, or null if ControlFlex is not available or too old
     * @since 0.9.2.5
     */
    public static IStateAdaptationProvider getStateAdaptationProvider() {
        return stateAdaptationProvider;
    }

    /**
     * Get the interactive-context registrar for declaring interactive overlays/screens.
     * @return registrar, or null when ControlFlex is not available
     * @since 0.8.6
     */
    public static IInteractiveContextRegistrar getInteractiveContextRegistrar() {
        return interactiveContextRegistrar;
    }

    /**
     * Get the API version string (e.g., "0.8.8").
     *
     * <p>This is the version compiled into the API classes ControlFlex ships.
     * Bridge mods should call this (or {@link IControlFlexPlugin#requireApiVersion(String)})
     * at runtime — it does not depend on ControlFlex injecting a version.</p>
     */
    public static String getApiVersion() {
        return VERSION;
    }

    /**
     * Parse one dot-separated version segment. Non-numeric segments (for example
     * a {@code -SNAPSHOT} suffix) count as 0.
     *
     * <p>Package-private, and used by
     * {@link IControlFlexPlugin#requireApiVersion(String)}. It cannot live on
     * that interface: a private interface method is a Java 9 feature, so it
     * would break the Java 8 target.</p>
     */
    static int parseVersionPart(String part) {
        try {
            return Integer.parseInt(part);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Reload guide definitions from {@code config/controlflex/guides/}.
     * Bridge mods should call this after installing or updating bundled guide JSON.
     */
    public static void reloadGuides() {
        GuideReloadCallback callback = guideReloadCallback;
        if (callback != null) {
            callback.reloadGuides();
        }
    }

    // ===== INTERNAL — DO NOT CALL FROM BRIDGE MODS =====
    // Third-party mods calling these methods will cause the API to become
    // permanently unavailable. These are called exactly once by ControlFlex
    // during initialization.

    /**
     * Verify that a provider implementation comes from a {@code com.ifels.} package.
     * Rejects implementations from other mods that might try to inject fake providers.
     */
    private static void verifyControlFlexImpl(Object impl, String name) {
        String className = impl.getClass().getName();
        if (!className.startsWith("com.ifels.")) {
            throw new SecurityException(
                "[ControlFlexApi] Rejected " + name + " from unauthorized package: " +
                className + ". Only com.ifels. implementations are accepted.");
        }
    }

    /** @internal */
    public static void setActionStateProvider(IActionStateProvider provider) {
        Objects.requireNonNull(provider,
            "[ControlFlexApi] ActionStateProvider must not be null. " +
            "This is an internal method — do not call from bridge mods.");
        if (actionStateProvider != null) {
            throw new IllegalStateException(
                "[ControlFlexApi] ActionStateProvider already set. " +
                "ControlFlexApi.setXxx methods are internal. " +
                "Use ControlFlexApi.getXxx() for public API access.");
        }
        actionStateProvider = provider;
    }

    /** @internal */
    public static void setInputProvider(IInputProvider provider) {
        Objects.requireNonNull(provider,
            "[ControlFlexApi] InputProvider must not be null. " +
            "This is an internal method — do not call from bridge mods.");
        if (inputProvider != null) {
            throw new IllegalStateException(
                "[ControlFlexApi] InputProvider already set. " +
                "ControlFlexApi.setXxx methods are internal. " +
                "Use ControlFlexApi.getXxx() for public API access.");
        }
        inputProvider = provider;
    }

    /** @internal */
    public static void setActionBindingProvider(IActionBindingProvider provider) {
        Objects.requireNonNull(provider,
            "[ControlFlexApi] ActionBindingProvider must not be null. " +
            "This is an internal method — do not call from bridge mods.");
        if (actionBindingProvider != null) {
            throw new IllegalStateException(
                "[ControlFlexApi] ActionBindingProvider already set. " +
                "ControlFlexApi.setXxx methods are internal. " +
                "Use ControlFlexApi.getXxx() for public API access.");
        }
        verifyControlFlexImpl(provider, "ActionBindingProvider");
        actionBindingProvider = provider;
    }

    /** @internal */
    public static void setCursorController(ICursorController controller) {
        Objects.requireNonNull(controller,
            "[ControlFlexApi] CursorController must not be null. " +
            "This is an internal method — do not call from bridge mods.");
        if (cursorController != null) {
            throw new IllegalStateException(
                "[ControlFlexApi] CursorController already set. " +
                "ControlFlexApi.setXxx methods are internal. " +
                "Use ControlFlexApi.getXxx() for public API access.");
        }
        verifyControlFlexImpl(controller, "CursorController");
        cursorController = controller;
    }

    /** @internal */
    public static void setScreenHandlerRegistry(IScreenHandlerRegistry registry) {
        Objects.requireNonNull(registry,
            "[ControlFlexApi] ScreenHandlerRegistry must not be null. " +
            "This is an internal method — do not call from bridge mods.");
        if (screenHandlerRegistry != null) {
            throw new IllegalStateException(
                "[ControlFlexApi] ScreenHandlerRegistry already set. " +
                "ControlFlexApi.setXxx methods are internal. " +
                "Use ControlFlexApi.getXxx() for public API access.");
        }
        verifyControlFlexImpl(registry, "ScreenHandlerRegistry");
        screenHandlerRegistry = registry;
    }

    /** @internal */
    public static void setPlayerStateRegistry(IPlayerStateRegistry registry) {
        Objects.requireNonNull(registry,
            "[ControlFlexApi] PlayerStateRegistry must not be null. " +
            "This is an internal method — do not call from bridge mods.");
        if (playerStateRegistry != null) {
            throw new IllegalStateException(
                "[ControlFlexApi] PlayerStateRegistry already set. " +
                "ControlFlexApi.setXxx methods are internal. " +
                "Use ControlFlexApi.getXxx() for public API access.");
        }
        playerStateRegistry = registry;
    }

    /** @internal */
    public static void setStateAdaptationProvider(IStateAdaptationProvider provider) {
        Objects.requireNonNull(provider,
            "[ControlFlexApi] StateAdaptationProvider must not be null. " +
            "This is an internal method — do not call from bridge mods.");
        if (stateAdaptationProvider != null) {
            throw new IllegalStateException(
                "[ControlFlexApi] StateAdaptationProvider already set. " +
                "ControlFlexApi.setXxx methods are internal. " +
                "Use ControlFlexApi.getXxx() for public API access.");
        }
        verifyControlFlexImpl(provider, "StateAdaptationProvider");
        stateAdaptationProvider = provider;
    }

    /** @internal */
    public static void setInteractiveContextRegistrar(IInteractiveContextRegistrar registrar) {
        Objects.requireNonNull(registrar,
            "[ControlFlexApi] InteractiveContextRegistrar must not be null. " +
            "This is an internal method — do not call from bridge mods.");
        if (interactiveContextRegistrar != null) {
            throw new IllegalStateException(
                "[ControlFlexApi] InteractiveContextRegistrar already set. " +
                "ControlFlexApi.setXxx methods are internal. " +
                "Use ControlFlexApi.getXxx() for public API access.");
        }
        verifyControlFlexImpl(registrar, "InteractiveContextRegistrar");
        interactiveContextRegistrar = registrar;
    }

    /**
     * @internal Kept for binary compatibility with ControlFlex. The library
     * version is {@link #VERSION}; this method does not change {@link #getApiVersion()}.
     */
    public static void setApiVersion(String version) {
        // no-op: version is compiled into VERSION
    }

    /** @internal */
    public static void setGuideReloadCallback(GuideReloadCallback callback) {
        guideReloadCallback = callback;
    }

    /** @internal Bridge for guide reload from plugins. */
    @FunctionalInterface
    public interface GuideReloadCallback {
        void reloadGuides();
    }
}
