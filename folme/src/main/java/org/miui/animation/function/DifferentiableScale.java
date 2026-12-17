package org.miui.animation.function;

public class DifferentiableScale extends Scale implements Differentiable {
    private final Differentiable base;
    private Function derivative;

    public DifferentiableScale(Differentiable base, double scaleX, double scaleY,
                               double pivotX, double pivotY) {
        super(base, scaleX, scaleY, pivotX, pivotY);
        this.base = base;
    }

    @Override
    public Function derivative() {
        if (derivative == null) {
            Function baseDerivative = base.derivative();
            if (baseDerivative instanceof Differentiable) {
                derivative = new DifferentiableScale((Differentiable) baseDerivative,
                        getScaleX(), getScaleY(), 0, 0);
            } else {
                derivative = new Scale(baseDerivative, getScaleX(), getScaleY(), 0, 0);
            }
        }
        return derivative;
    }
}
