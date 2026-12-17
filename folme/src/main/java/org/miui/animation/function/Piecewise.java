package org.miui.animation.function;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A piecewise function may not be continuous, so we always use the right value.
 */
public class Piecewise implements Function {
    private final List<Function> functions;
    private final double[] durations;

    public Piecewise(int pieces) {
        functions = new ArrayList<>(pieces);
        durations = new double[pieces];
    }

    @Override
    public double apply(double t) {
        int index = Arrays.binarySearch(durations, t);
        if (index < 0) {
            index = -index - 1;
        }
        if (index >= functions.size()) {
            return Double.NaN;
        }
        if (index > 0) {
            t -= durations[index - 1];
        }
        return functions.get(index).apply(t);
    }

    public void add(Function piece, double duration) {
        durations[functions.size()] = duration;
        functions.add(piece);
    }
}
