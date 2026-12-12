package com.ifels.controlflex.api;

/**
 * Reads a bound button name as an analog magnitude in {@code 0.0} to {@code 1.0}.
 *
 * <p>The binding model names one direction per entry ({@link ButtonName#LEFT_STICK_UP},
 * {@link ButtonName#RIGHT_TRIGGER}, …), and a registered action only reports whether it is
 * active. This class answers the other half of that question — how far the input is pushed —
 * without introducing a second naming scheme for the six signed axes
 * {@link IControllerState} already exposes. The six axes are signed and easy to invert by
 * accident; a direction name is not.</p>
 *
 * <p><b>Semantics</b></p>
 * <ul>
 *   <li>The eight stick direction buttons return their own half-axis: {@code leftStickUp} is
 *       {@code max(0, -leftStickY)}, and {@code leftStickDown} is {@code max(0, leftStickY)}.</li>
 *   <li>{@link ButtonName#LEFT_TRIGGER} and {@link ButtonName#RIGHT_TRIGGER} return the full
 *       {@code 0.0} to {@code 1.0} travel. They deliberately do <b>not</b> go through
 *       {@code isLeftTriggerPressed()}, which is a {@code 0.5} threshold and would throw the
 *       travel away.</li>
 *   <li>Every other button returns {@code 1.0} while pressed and {@code 0.0} otherwise, so an
 *       action bound to a plain button still drives the same code path at full speed.</li>
 *   <li>An unknown name, a keyboard key, a {@code null} name or a {@code null} state returns
 *       {@code 0.0}.</li>
 * </ul>
 *
 * <p>The input poller already applies the radial stick deadzone and the per-trigger deadzone
 * before these values are published, so this method adds none of its own.</p>
 *
 * <p><b>Do not gate analog input on {@code IControlFlexAction#isActive()}.</b> A stick direction
 * button switches at {@code 0.3} deflection, so using the action as the gate discards the first
 * 30% of the travel and steps the value to {@code 0.3} on the activation frame. Resolve
 * <i>which</i> button to read from {@link IActionBindingProvider#getActiveBinding(String)}, then
 * read the magnitude here and let the value itself decide whether the input is idle.</p>
 *
 * <p><b>Thread safety</b>: client main thread only, same as the state view passed in.</p>
 *
 * @since 0.9.2.5
 */
public final class AnalogValues {

    private AnalogValues() {
    }

    /**
     * Magnitude of one bound button.
     *
     * @param state      live controller state; {@code null} yields {@code 0.0}
     * @param buttonName a {@link ButtonName} constant, as returned by
     *                   {@link IActionBindingInfo#getButtons()}; {@code null} yields {@code 0.0}
     * @return {@code 0.0} to {@code 1.0}
     */
    public static float magnitude(IControllerState state, String buttonName) {
        if (state == null || buttonName == null) {
            return 0.0f;
        }
        switch (buttonName) {
            case ButtonName.LEFT_STICK_UP:
                return clamp01(-state.getLeftStickY());
            case ButtonName.LEFT_STICK_DOWN:
                return clamp01(state.getLeftStickY());
            case ButtonName.LEFT_STICK_LEFT:
                return clamp01(-state.getLeftStickX());
            case ButtonName.LEFT_STICK_RIGHT:
                return clamp01(state.getLeftStickX());
            case ButtonName.RIGHT_STICK_UP:
                return clamp01(-state.getRightStickY());
            case ButtonName.RIGHT_STICK_DOWN:
                return clamp01(state.getRightStickY());
            case ButtonName.RIGHT_STICK_LEFT:
                return clamp01(-state.getRightStickX());
            case ButtonName.RIGHT_STICK_RIGHT:
                return clamp01(state.getRightStickX());
            case ButtonName.LEFT_TRIGGER:
                return clamp01(state.getLeftTrigger());
            case ButtonName.RIGHT_TRIGGER:
                return clamp01(state.getRightTrigger());
            default:
                return state.isButtonPressed(buttonName) ? 1.0f : 0.0f;
        }
    }

    private static float clamp01(float value) {
        if (value <= 0.0f) {
            return 0.0f;
        }
        return value >= 1.0f ? 1.0f : value;
    }
}
