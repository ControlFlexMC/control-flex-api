package com.ifels.controlflex.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Locks the sign convention of {@link AnalogValues}: a direction button returns 0..1 for its own
 * direction only, and triggers keep their full travel instead of collapsing to the 0.5 threshold.
 */
class AnalogValuesTest {

    private static final float EPS = 1.0e-6f;

    @Test
    void stickUpIsPositiveWhenAxisIsNegative() {
        assertEquals(0.8f, AnalogValues.magnitude(up(0.8f), ButtonName.LEFT_STICK_UP), EPS);
    }

    @Test
    void oppositeDirectionReadsZero() {
        assertEquals(0.0f, AnalogValues.magnitude(down(0.9f), ButtonName.LEFT_STICK_UP), EPS);
        assertEquals(0.9f, AnalogValues.magnitude(down(0.9f), ButtonName.LEFT_STICK_DOWN), EPS);
    }

    @Test
    void horizontalSticksFollowTheSameRule() {
        FakeState right = new FakeState().rightX(0.6f);
        assertEquals(0.6f, AnalogValues.magnitude(right, ButtonName.RIGHT_STICK_RIGHT), EPS);
        assertEquals(0.0f, AnalogValues.magnitude(right, ButtonName.RIGHT_STICK_LEFT), EPS);

        FakeState left = new FakeState().leftX(-0.45f);
        assertEquals(0.45f, AnalogValues.magnitude(left, ButtonName.LEFT_STICK_LEFT), EPS);
        assertEquals(0.0f, AnalogValues.magnitude(left, ButtonName.LEFT_STICK_RIGHT), EPS);
    }

    @Test
    void verticalSticksAreMirroredPerSide() {
        assertEquals(0.7f, AnalogValues.magnitude(new FakeState().rightY(-0.7f),
                ButtonName.RIGHT_STICK_UP), EPS);
        assertEquals(0.3f, AnalogValues.magnitude(new FakeState().rightY(0.3f),
                ButtonName.RIGHT_STICK_DOWN), EPS);
    }

    @Test
    void triggersKeepAnalogTravelInsteadOfThresholding() {
        FakeState state = new FakeState().triggers(0.37f, 0.62f);
        assertEquals(0.37f, AnalogValues.magnitude(state, ButtonName.LEFT_TRIGGER), EPS);
        assertEquals(0.62f, AnalogValues.magnitude(state, ButtonName.RIGHT_TRIGGER), EPS);
    }

    @Test
    void digitalButtonsReadAsFullScale() {
        FakeState state = new FakeState().pressing(ButtonName.A);
        assertEquals(1.0f, AnalogValues.magnitude(state, ButtonName.A), EPS);
        assertEquals(0.0f, AnalogValues.magnitude(state, ButtonName.B), EPS);
    }

    @Test
    void unknownOrMissingInputIsZero() {
        FakeState state = new FakeState();
        assertEquals(0.0f, AnalogValues.magnitude(state, "key.keyboard.f"), EPS);
        assertEquals(0.0f, AnalogValues.magnitude(state, null), EPS);
        assertEquals(0.0f, AnalogValues.magnitude(null, ButtonName.LEFT_STICK_UP), EPS);
    }

    @Test
    void valuesAreClampedToZeroOne() {
        assertEquals(1.0f, AnalogValues.magnitude(up(1.4f), ButtonName.LEFT_STICK_UP), EPS);
        assertEquals(0.0f, AnalogValues.magnitude(new FakeState().triggers(-0.2f, 1.3f),
                ButtonName.LEFT_TRIGGER), EPS);
        assertEquals(1.0f, AnalogValues.magnitude(new FakeState().triggers(-0.2f, 1.3f),
                ButtonName.RIGHT_TRIGGER), EPS);
    }

    private static FakeState up(float magnitude) {
        return new FakeState().leftY(-magnitude);
    }

    private static FakeState down(float magnitude) {
        return new FakeState().leftY(magnitude);
    }

    /** Minimal hardware view: only the fields a test sets carry a value. */
    private static final class FakeState implements IControllerState {

        private float leftX;
        private float leftY;
        private float rightX;
        private float rightY;
        private float leftTrigger;
        private float rightTrigger;
        private String pressed = "";

        FakeState leftX(float value) {
            this.leftX = value;
            return this;
        }

        FakeState leftY(float value) {
            this.leftY = value;
            return this;
        }

        FakeState rightX(float value) {
            this.rightX = value;
            return this;
        }

        FakeState rightY(float value) {
            this.rightY = value;
            return this;
        }

        FakeState triggers(float left, float right) {
            this.leftTrigger = left;
            this.rightTrigger = right;
            return this;
        }

        FakeState pressing(String buttonName) {
            this.pressed = buttonName;
            return this;
        }

        @Override
        public boolean isConnected() {
            return true;
        }

        @Override
        public float getLeftStickX() {
            return leftX;
        }

        @Override
        public float getLeftStickY() {
            return leftY;
        }

        @Override
        public float getRightStickX() {
            return rightX;
        }

        @Override
        public float getRightStickY() {
            return rightY;
        }

        @Override
        public float getLeftTrigger() {
            return leftTrigger;
        }

        @Override
        public float getRightTrigger() {
            return rightTrigger;
        }

        @Override
        public boolean isButtonAPressed() {
            return ButtonName.A.equals(pressed);
        }

        @Override
        public boolean isButtonBPressed() {
            return ButtonName.B.equals(pressed);
        }

        @Override
        public boolean isButtonXPressed() {
            return ButtonName.X.equals(pressed);
        }

        @Override
        public boolean isButtonYPressed() {
            return ButtonName.Y.equals(pressed);
        }

        @Override
        public boolean isButtonBackPressed() {
            return false;
        }

        @Override
        public boolean isButtonStartPressed() {
            return false;
        }

        @Override
        public boolean isButtonGuidePressed() {
            return false;
        }

        @Override
        public boolean isLeftBumperPressed() {
            return false;
        }

        @Override
        public boolean isRightBumperPressed() {
            return false;
        }

        @Override
        public boolean isLeftStickClicked() {
            return false;
        }

        @Override
        public boolean isRightStickClicked() {
            return false;
        }

        @Override
        public boolean isDpadUpPressed() {
            return false;
        }

        @Override
        public boolean isDpadDownPressed() {
            return false;
        }

        @Override
        public boolean isDpadLeftPressed() {
            return false;
        }

        @Override
        public boolean isDpadRightPressed() {
            return false;
        }

        @Override
        public boolean isPaddle1Pressed() {
            return false;
        }

        @Override
        public boolean isPaddle2Pressed() {
            return false;
        }

        @Override
        public boolean isPaddle3Pressed() {
            return false;
        }

        @Override
        public boolean isPaddle4Pressed() {
            return false;
        }

        @Override
        public boolean isTouchpadPressed() {
            return false;
        }

        @Override
        public boolean isShiftLayerActive() {
            return false;
        }

        @Override
        public boolean isButtonPressed(String buttonName) {
            return buttonName != null && buttonName.equals(pressed);
        }

        @Override
        public float getAxisValue(String axisName) {
            return 0.0f;
        }
    }
}
