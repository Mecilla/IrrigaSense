package org.ppke.itk.irrigasense;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class IrrigationRuleTest {
    @Test void belowThresholdNeedsWater() {
        assertEquals("IRRIGATION_NEEDED", IrrigationRule.evaluate(25.0, 35.0));
    }
    @Test void exactlyAtThresholdIsSufficient() {
        assertEquals("SUFFICIENT_MOISTURE", IrrigationRule.evaluate(35.0, 35.0));
    }
    @Test void missingReadingReturnsNoData() {
        assertEquals("NO_DATA", IrrigationRule.evaluate(null, 35.0));
    }
}
