package net.osdilites.tekora.data;

public class MicrobeDistributions {
    public static final String GAUSSIAN = "GAUSSIAN"; // anchor is mean, adjuster is stdev
    public static final String EXPONENTIAL = "EXPONENTIAL"; // anchor is mean, adjuster is rate constant
    public static final String UNIFORM = "UNIFORM"; // anchor is median, adjuster is half-range
    public static final String LINEAR = "LINEAR"; // anchor is an x value such that y is 0.5, adjuster is slope

    public static float getResponseMultiplier(String response, float mainValue, float adjuster, float input) {
        return (float)switch (response) {
            case GAUSSIAN -> adjuster > 0 ? Math.exp(-Math.pow((input - mainValue) / adjuster, 2) / 2) : 0;
            case EXPONENTIAL -> Math.exp(adjuster * (input - mainValue));
            case UNIFORM -> adjuster > 0 && input <= mainValue + adjuster && input >= mainValue - adjuster ? 1 : 0;
            case LINEAR -> {
                if (adjuster == 0) yield 0;
                float beta0 = 0.5f - (mainValue * adjuster);
                float maxInput = (1 - beta0)/adjuster;
                float minInput = -beta0/adjuster;
                if (input < minInput) {
                    yield 0;
                } else if (input > maxInput) {
                    yield 1;
                } else {
                    yield input * adjuster + beta0;
                }
            }
            default -> 0;
        };
    }
}
