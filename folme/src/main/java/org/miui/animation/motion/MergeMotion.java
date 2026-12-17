package org.miui.animation.motion;

import java.util.ArrayList;
import java.util.List;

import org.miui.animation.function.Differentiable;
import org.miui.animation.function.DifferentiableImpl;
import org.miui.animation.function.Piecewise;

public class MergeMotion extends BaseMotion implements Motion {
    private final List<Motion> motions;
    private double totalDuration;
    private DifferentiableImpl function;

    public MergeMotion() {
        motions = new ArrayList<>();
    }

    public MergeMotion(int capacity) {
        motions = new ArrayList<>(capacity);
    }

    public void clear() {
        motions.clear();
        totalDuration = 0;
        function = null;
    }

    public void addMotion(Motion motion, double duration) {
        addMotion(new DurationMotion(motion, duration));
    }

    public void addMotion(Motion durationMotion) {
        if (Double.isInfinite(totalDuration)) {
            throw new UnsupportedOperationException("new motion is denied after a forever motion");
        }
        totalDuration += durationMotion.finishTime();
        motions.add(durationMotion);
        function = null;
    }

    @Override
    protected void onInitialXChanged() {
        super.onInitialXChanged();
        function = null;
    }

    @Override
    protected void onInitialVChanged() {
        super.onInitialVChanged();
        function = null;
    }

    @Override
    public Differentiable solve() {
        if (function == null) {
            Piecewise primitive = new Piecewise(motions.size());
            Piecewise derivative = new Piecewise(motions.size());
            function = new DifferentiableImpl(primitive, derivative);
            double lastInitialX = getInitialX();
            double lastInitialV = getInitialV();
            double duration = 0;
            for (Motion motion : motions) {
                motion.setInitialX(lastInitialX);
                motion.setInitialV(lastInitialV);
                Differentiable piece = motion.solve();
                duration += motion.finishTime();
                primitive.add(piece, duration);
                derivative.add(piece.derivative(), duration);
                lastInitialX = motion.stopPosition();
                lastInitialV = motion.stopSpeed();
            }
        }
        return function;
    }

    @Override
    public double finishTime() {
        return totalDuration;
    }

    @Override
    public double stopPosition() {
        solve();
        return motions.get(motions.size() - 1).stopPosition();
    }

    @Override
    public double stopSpeed() {
        solve();
        return motions.get(motions.size() - 1).stopSpeed();
    }
}
