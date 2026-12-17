package org.miui.animation.motion;

/**
 * Free fall motion is exactly a uniformly accelerated motion.
 */
public class FreeFallMotion extends UniformlyAcceleratedMotion implements Motion {
    public FreeFallMotion(double g) {
        super(g);
    }
}
