package org.miui.animation.easing;

import org.miui.animation.FolmeEase;

/**
 * A simple easing will ignore the speed of the last animation.
 * Also, a simple easing is calculate as a fraction animation, which is started from 0 to 1,
 * with a duration.
 *
 * @see PhysicalEasing
 */
public interface SimpleEasing extends FolmeEase {
    /**
     * The default unit is second.
     */
    double duration();

    double startSpeed();
}
