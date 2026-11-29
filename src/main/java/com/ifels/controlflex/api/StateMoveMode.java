package com.ifels.controlflex.api;

/**
 * Move-input mode of a driving state adaptation.
 *
 * <p>Only relevant for {@link StateAdaptationType#DRIVING}; other adaptation
 * types return {@code null} from
 * {@link IStateAdaptationInfo#getMoveMode()}.</p>
 *
 * @since 0.9.2.5
 */
public enum StateMoveMode {
    /** Continuous analog movement (the UI label is "Analog Smooth"). */
    ANALOG,
    /** Quantized eight-way movement. */
    EIGHT_WAY,
    /** Virtual movement-key presses (the UI label is "Virtual Movement Keys"). */
    WASD
}
