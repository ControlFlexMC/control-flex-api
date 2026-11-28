package com.ifels.controlflex.api;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultBindingLayerTest {

    @Test
    void undeclaredLayersApplyEverywhere() {
        DefaultBinding binding = DefaultBinding.of(ButtonName.LEFT_STICK_UP, TriggerMode.HOLD);
        assertTrue(binding.appliesTo(BindingLayer.MAIN));
        assertTrue(binding.appliesTo(BindingLayer.SHIFT1));
    }

    @Test
    void declaredLayerAppliesOnlyThere() {
        DefaultBinding binding = DefaultBinding.of(ButtonName.LEFT_STICK_UP, TriggerMode.HOLD)
                .inLayer(BindingLayer.MAIN);
        assertTrue(binding.appliesTo(BindingLayer.MAIN));
        assertFalse(binding.appliesTo(BindingLayer.SHIFT1));
        assertFalse(binding.appliesTo(null));
    }
}
