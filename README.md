# Folme 4.0 Android Animation Engine

基于小米 Folme (`4.0.0-alpha17`) 整理的独立 Android 物理动画引擎工程，统一使用 `org.miui.*` 包名，移除外部私有模块耦合，并附带覆盖全部核心 API 的 5 标签页交互式 Demo 与 16 项真机自动化自检台。

## 模块结构

| 模块 | 包名 / Namespace | 版本 | 说明 |
| --- | --- | --- | --- |
| `:animation` | `org.miui.animation` / `org.miui.view.animation` | `4.0.0-alpha17` | 底层物理动画与插值器库（`DynamicAnimation`、`SpringAnimation`、`SpringForce`、`SpringStepForce`、`SpringAnimationSet`、`FlingAnimation`、`AnimationHandler` 等） |
| `:folme` | `org.miui.folme` / `org.miui.animation.*` | `4.0.0-alpha17` | Folme 核心状态机与动效引擎（`Folme`、`FolmeEase`、`AnimState`、`AnimConfig`、`ITouchStyle`、`IHoverStyle`、`IVisibleStyle`、`IBlinkStyle`、`IVarFontStyle`、`AlphaBlendingStateEffect`、`ColorStateEffect`、`EngineListener` 等） |
| `:devicebaseinfo` | `org.miui.device` | `4.0.0-alpha17` | 轻量级独立 `DeviceUtils` 实现，解耦系统设备分级依赖 |
| `:app` | `org.miui.folme.demo` | `4.0.0-alpha17` | 5 标签页交互式 Showcase Demo + 实时 FPS / 引擎状态监测 + 16 项 API 自动化自检台 |

## 环境要求

- **JDK**：17+
- **Android Gradle Plugin**：`9.5.3`
- **Gradle**：`9.9.3`（已配置腾讯云镜像加速）
- **SDK**：`minSdk = 33`（Android 13+），`compileSdk = 37`，`targetSdk = 37`

## 快速上手

### 1. 按压回弹（Touch）

```java
Folme.useAt(cardView)
        .touch()
        .setScale(0.92f, ITouchStyle.TouchType.DOWN)
        .setAlpha(0.86f, ITouchStyle.TouchType.DOWN)
        .handleTouchOf(cardView);
```

### 2. 物理弹簧状态过渡（State + `FolmeEase.spring`）

```java
AnimConfig springConfig = new AnimConfig()
        .setEase(FolmeEase.spring(0.75f, 0.42f))
        .setSpecial(ViewProperty.ROTATION, FolmeEase.bounce(650));

AnimState target = new AnimState("expanded")
        .add(ViewProperty.TRANSLATION_X, 360f)
        .add(ViewProperty.ROTATION, 180f)
        .add(ViewProperty.SCALE_X, 1.16f)
        .add(ViewProperty.SCALE_Y, 1.16f);

Folme.use(boxView).state().to(target, springConfig);
```

### 3. 数值物理过渡（`ValueTarget`）

```java
AnimConfig config = new AnimConfig()
        .setEase(FolmeEase.spring(0.72f, 0.50f))
        .addListeners(new TransitionListener() {
            @Override
            public void onUpdate(Object toTag, Collection<UpdateInfo> updateList) {
                UpdateInfo info = UpdateInfo.findByName(updateList, "progress");
                if (info != null) {
                    gaugeView.setProgress(info.getFloatValue());
                }
            }
        });

Folme.useValue(holder).setTo("progress", 0f).to("progress", 100f, config);
```

### 4. 引擎生命周期监听（4.0 `EngineListener`）

```java
Folme.addEngineListener(new EngineListener() {
    @Override
    public void onBegin() { /* 引擎开始驱动帧 */ }

    @Override
    public void onDoFrame(long totalTimeNanos, long deltaTimeNanos) { /* 每帧回调 */ }

    @Override
    public void onComplete() { /* 所有动画完成 */ }
});
```

### 5. 直接使用 `:animation` 物理引擎

```java
SpringStepForce stepForce = new SpringStepForce();
stepForce.setFinalPosition(300f);
stepForce.setDampingRatio(0.68f);
stepForce.setStiffness(280f);

SpringAnimation anim = new SpringAnimation(targetView, ViewProperty.TRANSLATION_X)
        .setSpring(stepForce);
anim.start();
```

## Demo 应用功能

顶部常驻 **实时 FPS 徽标**（基于 `Choreographer` 每 500ms 刷新）与 **引擎运行状态（`IDLE` / `RUNNING`）**，共 5 个标签页：

1. **触控**：2×2 不同缩放与 Tint 高亮触控矩阵、`Visible` 显隐 & `Blink` 闪烁 3 次、4.0 `AlphaBlendingStateEffect`（Normal / Pressed / Disabled）。
2. **物理**：实时弹簧波形图（`SpringCurveView`）、阻尼比/响应时间滑块与 4 组预设（Q弹 / MIUI / 临界 / 沉稳）、6 种 Easing 曲线同台赛跑。
3. **手势**：自由拖拽 + `VelocityTracker` 初速度继承归位、5 球流体弹簧链（Spring Chain）、`:animation` `FlingAnimation` 物理惯性滑轨。
4. **形变**：弹簧高度形变展开/收起卡片、`ViewPropertyExt.BACKGROUND` 物理背景色过渡、`ValueTarget` 环形物理仪表盘（`CircularGaugeView`）。
5. **API全测**：一键运行 **16 项真机 API 自动化自检**，支持 `Folme.setAnimPlayRatio` 全局速率调节（`0.25x` ~ `2.0x`）、链式状态 `fromTo`/`then`/`resetTo`、4.0 `ColorStateEffect`、`IHoverStyle`、`IVarFontStyle` 及 `SpringStepForce` + `SpringAnimationSet`。

## 构建与安装

```powershell
# 编译 Debug APK（同时构建全部库模块）
.\gradlew.bat :app:assembleDebug --no-daemon

# 安装并启动到已连接的 Android 13+ 设备
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n org.miui.folme.demo/.MainActivity
```
