package org.miui.animation.base;

import org.miui.animation.internal.DesignReview;
import org.miui.animation.property.FloatProperty;
import org.miui.animation.utils.EaseManager;

public class AnimSpecialConfig extends AnimConfig implements DesignReview {
    public double minValue;
    public double maxValue;

    public AnimSpecialConfig() {
        super(true);
    }

    public AnimSpecialConfig setMinAndMax(double min, double max) {
        minValue = min;
        maxValue = max;
        return this;
    }

    /**
     * 设置 AnimSpecialConfig 的 独立延时 和 初始速度
     * 需要将 AnimSpecialConfig 设置到 AnimConfig.setSpecial 执行属性中才能生效
     * @param delay 单属性的独立延迟
     * @param velocity 单属性执行初速度，仅数组第一个有效, 可以不填写
     * @return
     */
    public AnimSpecialConfig setSpecial(long delay, float... velocity) {
        super.setSpecial(this, null, delay, velocity);
        return this;
    }

    /**
     * 设置 AnimSpecialConfig 的独立曲线和初始速度
     * 需要将 AnimSpecialConfig 设置到 AnimConfig.setSpecial 执行属性中才能生效
     * @param ease 单属性的独立曲线
     * @param velocity 单属性执行初速度，仅数组第一个有效, 可以不填写
     * @return
     */
    public AnimSpecialConfig setSpecial(EaseManager.EaseStyle ease, float... velocity) {
        super.setSpecial(this, ease, -1, velocity);
        return this;
    }

    /**
     * 设置 AnimSpecialConfig 的独立曲线、独立延时和初始速度
     * 需要将 AnimSpecialConfig 设置到 AnimConfig.setSpecial 执行属性中才能生效
     * @param ease 单属性的独立曲线
     * @param delay 单属性的独立延迟
     * @param velocity 单属性执行初速度，仅数组第一个有效, 可以不填写
     * @return
     */
    public AnimSpecialConfig setSpecial(EaseManager.EaseStyle ease, long delay, float... velocity) {
        super.setSpecial(this, ease, delay, velocity);
        return this;
    }

    /**
     * 设置 AnimSpecialConfig 的 独立延时 和 初始速度
     * 需要将 AnimSpecialConfig 设置到 AnimConfig.setSpecial 执行属性中才能生效
     * @param name 这里属性名设置无效，由于覆写父类的方法，必须带这个参数，但是不生效
     * @param delay 单属性的独立延迟
     * @param velocity 单属性执行初速度，仅数组第一个有效, 可以不填写
     * @return
     */
    @Override
    public AnimConfig setSpecial(String name, long delay, float... velocity) {
        super.setSpecial(this, null, delay, velocity);
        return this;
    }

    /**
     * 设置 AnimSpecialConfig 的独立曲线和初始速度
     * 需要将 AnimSpecialConfig 设置到 AnimConfig.setSpecial 执行属性中才能生效
     * @param name 这里属性名设置无效，由于覆写父类的方法，必须带这个参数，但是不生效
     * @param ease 单属性的独立曲线
     * @param velocity 单属性执行初速度，仅数组第一个有效, 可以不填写
     * @return
     */
    @Override
    public AnimConfig setSpecial(String name, EaseManager.EaseStyle ease, float... velocity) {
        super.setSpecial(this, ease, -1, velocity);
        return this;
    }

    /**
     * 设置 AnimSpecialConfig 的独立曲线、独立延时和初始速度
     * 需要将 AnimSpecialConfig 设置到 AnimConfig.setSpecial 执行属性中才能生效
     * @param name 这里属性名设置无效，由于覆写父类的方法，必须带这个参数，但是不生效
     * @param ease 单属性的独立曲线
     * @param delay 单属性的独立延迟
     * @param velocity 单属性执行初速度，仅数组第一个有效, 可以不填写
     * @return
     */
    @Override
    public AnimConfig setSpecial(String name, EaseManager.EaseStyle ease, long delay,
            float... velocity) {
        super.setSpecial(this, ease, delay, velocity);
        return this;
    }

    /**
     * 设置 AnimSpecialConfig 的独立曲线、独立延时和初始速度
     * 需要将 AnimSpecialConfig 设置到 AnimConfig.setSpecial 执行属性中才能生效
     * @param property 这里属性设置无效，由于覆写父类的方法，必须带这个参数，但是不生效
     * @param delay 单属性的独立延迟
     * @param velocity 单属性执行初速度，仅数组第一个有效, 可以不填写
     * @return
     */
    @Override
    public AnimConfig setSpecial(FloatProperty property, long delay, float... velocity) {
        super.setSpecial(this, null, delay, velocity);
        return this;
    }

    /**
     * 设置 AnimSpecialConfig 的独立曲线、独立延时和初始速度
     * 需要将 AnimSpecialConfig 设置到 AnimConfig.setSpecial 执行属性中才能生效
     * @param property 这里属性设置无效，由于覆写父类的方法，必须带这个参数，但是不生效
     * @param ease 单属性的独立曲线
     * @param velocity 单属性执行初速度，仅数组第一个有效, 可以不填写
     * @return
     */
    @Override
    public AnimConfig setSpecial(FloatProperty property, EaseManager.EaseStyle ease,
            float... velocity) {
        super.setSpecial(this, ease, -1, velocity);
        return this;
    }

    /**
     * 设置 AnimSpecialConfig 的独立曲线、独立延时和初始速度
     * 需要将 AnimSpecialConfig 设置到 AnimConfig.setSpecial 执行属性中才能生效
     * @param property 这里属性设置无效，由于覆写父类的方法，必须带这个参数，但是不生效
     * @param ease 单属性的独立曲线
     * @param delay 单属性的独立延迟
     * @param velocity 单属性执行初速度，仅数组第一个有效, 可以不填写
     * @return
     */
    @Override
    public AnimConfig setSpecial(FloatProperty property, EaseManager.EaseStyle ease, long delay,
            float... velocity) {
        super.setSpecial(this, ease, delay, velocity);
        return this;
    }

    @Deprecated
    @Override
    public AnimSpecialConfig getSpecialConfig(FloatProperty property) {
        return this;
    }

    @Deprecated
    @Override
    public AnimSpecialConfig queryAndCreateSpecial(FloatProperty property) {
        return this;
    }

    @Deprecated
    @Override
    public AnimSpecialConfig queryAndCreateSpecial(String name) {
        return this;
    }

    @Deprecated
    @Override
    public AnimSpecialConfig getSpecialConfig(String name) {
        return this;
    }

    @Deprecated
    @Override
    public AnimConfig setSpecial(FloatProperty property, AnimSpecialConfig sc) {
        return this;
    }

    @Deprecated
    @Override
    public AnimConfig setSpecial(String name, AnimSpecialConfig sc) {
        return this;
    }

    @Override
    public String getDesignInfo() {
        StringBuilder b = new StringBuilder();
        b.append("{");
        b.append("\"").append("ease").append("\": ").append(ease.getDesignInfo());
        if (delay > 0) {
            b.append(", ");
            b.append("\"").append("delay").append("\": ").append(delay);
        }
        b.append("}");
        return b.toString();
    }
}
