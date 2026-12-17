package org.miui.animation;

import android.graphics.RectF;

import androidx.annotation.IntRange;

import org.miui.animation.base.AnimConfig;

public interface IBlinkStyle extends IStateContainer {
    enum BlinkType {
        HIGHLIGHT, NORMAL
    }

    IBlinkStyle setToHighlightConfig(AnimConfig animConfig);

    IBlinkStyle setToNormalConfig(AnimConfig animConfig);

    IBlinkStyle setInterval(long interval);

    IBlinkStyle setLimitCount(int limitCount);

    IBlinkStyle resetConfig();

    IBlinkStyle setBlinkRect(RectF touchRect, ITouchStyle.TouchRectGravity rectGravity);

    IBlinkStyle setBlinkPadding(float left, float top, float right, float bottom);

    IBlinkStyle setBlinkRadius(float Radius);

    IBlinkStyle setBlinkRadius(float topLeftRadius, float topRightRadius, float bottomRightRadius, float bottomLeftRadius);

    /**
     * set tint mode
     *
     * @param tintMode View blackening strategy and mode , There are specific strategies as follows <p><p/>
     *                 {@link AnimConfig#TINT_AUTO #AnimConfig.AUTO}:默认的压黑策略，高端机器使用AnimConfig.TINT_ALPHA；低端机器使用AnimConfig.TINT_OPAQUE<p>
     *                 {@link AnimConfig#TINT_ALPHA #AnimConfig.TINT_ALPHA}:压黑不关注view的透明度，可以理解为直接给View增加一个前景色蒙层<p>
     *                 {@link AnimConfig#TINT_OPAQUE #AnimConfig.TINT_OPAQUE}：压黑关注view的透明度，可以理解为根据View各个像素的透明度增加一个对应透明度的前景色蒙层,
     *                 相对于AnimConfig.TINT_ALPHA,多了一个矩阵变换，相对节约了时间和性能。缺点是当view有半透明背景的时候容易看不清楚，这一点需要注意<p>
     *                 {@link AnimConfig#TINT_REGION_USER_DEFINED #AnimConfig.TINT_REGION_USER_DEFINED}：新增加的一笔优化，主要针对pad控件压黑和大卡片滑动场景做的优化，
     *                 详见使用文档：https://xiaomi.f.mioffice.cn/docs/dock4uNWjUXOryrjtOpmeFLrXMe#<p>
     */
    IBlinkStyle setTintMode(@IntRange(from = AnimConfig.TINT_AUTO, to = AnimConfig.TINT_REGION_USER_DEFINED) int tintMode);

    void startBlink(AnimConfig... config);

    void startBlink(int limitCount, AnimConfig... config);

    void stopBlink();
}
