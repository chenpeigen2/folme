package org.miui.animation.function;

public class Scale implements Function {
    private final Function base;
    private final double scaleX;
    private final double scaleY;
    private final double pivotX;
    private final double pivotY;

    public Scale(Function base, double scaleX, double scaleY, double pivotX, double pivotY) {
        this.base = base;
        this.scaleX = scaleX;
        this.scaleY = scaleY;
        this.pivotX = pivotX;
        this.pivotY = pivotY;
    }

    public Function getBase() {
        return base;
    }

    public double getScaleX() {
        return scaleX;
    }

    public double getScaleY() {
        return scaleY;
    }

    public double getPivotX() {
        return pivotX;
    }

    public double getPivotY() {
        return pivotY;
    }

    @Override
    public double apply(double x) {
        return convertY(base.apply(revertX(x)));
    }

    private double convertX(double x) {
        if (scaleX == 1) {
            return x;
        } else if (pivotX == 0) {
            return x * scaleX;
        } else {
            return (x - pivotX) * scaleX + pivotX;
        }
    }

    private double revertX(double x) {
        if (scaleX == 1) {
            return x;
        } else if (pivotX == 0) {
            return x / scaleX;
        } else {
            return (x - pivotX) / scaleX + pivotX;
        }
    }

    private double convertY(double y) {
        if (scaleY == 1) {
            return y;
        } else if (pivotY == 0) {
            return y * scaleY;
        } else {
            return (y - pivotY) * scaleY + pivotY;
        }
    }

    private double revertY(double y) {
        if (scaleY == 1) {
            return y;
        } else if (pivotY == 0) {
            return y / scaleY;
        } else {
            return (y - pivotY) / scaleY + pivotY;
        }
    }
}
