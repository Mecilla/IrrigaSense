package org.ppke.itk.irrigasense;

/** Compares the most recent soil moisture measurement with the configured threshold. */
public final class IrrigationRule {
    private IrrigationRule() {}
    public static String evaluate(Double moisture, double threshold) {
        if (moisture == null) return "NO_DATA";
        return moisture < threshold ? "IRRIGATION_NEEDED" : "SUFFICIENT_MOISTURE";
    }
}
