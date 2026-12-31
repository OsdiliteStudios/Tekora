package net.osdilites.tekora.util;

public class DistributionHelper {
    public static final String GAUSSIAN = "GAUSSIAN"; // anchor is mean, adjuster is stdev
    public static final String EXPONENTIAL = "EXPONENTIAL"; // anchor is mean, adjuster is rate constant
    public static final String UNIFORM = "UNIFORM"; // anchor is median, adjuster is half-range
    public static final String LINEAR = "LINEAR"; // anchor is y-intercept, adjuster is slope

    public static float getResponseMultiplier(String response, float anchor, float adjuster, float input) {
        return (float)switch (response) {
            case GAUSSIAN -> adjuster > 0 ? Math.exp(-Math.pow((input - anchor) / adjuster, 2) / 2) : 0;
            case EXPONENTIAL -> Math.exp(adjuster * (input - anchor));
            case UNIFORM -> adjuster > 0 && input <= anchor + adjuster && input >= anchor - adjuster ? 1 : 0;
            case LINEAR -> {
                float value = anchor + adjuster * input;
                float min = -anchor/adjuster;
                float max = (1 - anchor)/adjuster;
                if (value < min) {
                    yield adjuster > 0 ? 0 : 1;
                } else if (value > max) {
                    yield adjuster > 0 ? 1 : 0;
                } else {
                    yield value;
                }
            }
            default -> throw new IllegalArgumentException("Unsupported distribution: " + response);
        };
    }

    public static float getResponseMultiplier(DistributionPair pair, float input) {
        return getResponseMultiplier(pair.response(), pair.anchor(), pair.adjuster(), input) * pair.multiplier();
    }
}
