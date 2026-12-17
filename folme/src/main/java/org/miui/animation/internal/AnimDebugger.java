package org.miui.animation.internal;

import android.text.TextUtils;
import android.util.JsonReader;
import android.util.JsonToken;
import android.util.Log;

import androidx.annotation.Nullable;

import java.io.IOException;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.miui.animation.FolmeEase;
import org.miui.animation.base.AnimConfig;
import org.miui.animation.base.AnimSpecialConfig;
import org.miui.animation.controller.AnimState;
import org.miui.animation.utils.CommonUtils;
import org.miui.animation.utils.EaseManager;

public class AnimDebugger {
    private final static String TO_STATE_NAME = "toState";
    private final static String CONFIG_NAME = "config";
    private final static String STATE_NAME = "name";
    private final static String EASE_NAME = "ease";
    private final static String SPECIAL_NAME = "special";

    public static @Nullable StateDebugInfo parseDebugConfig() {
        String debugInfo = "";
        try {
            debugInfo = CommonUtils.readProp("debug.design.folme");
            if (TextUtils.isEmpty(debugInfo)) {
                return null;
            } else {
                // [anim-name]:sp:[property]:[ease]:[factor..]
                // [anim-name]:config:[ease]:[factor..]
                // eg1: multi-ease:sp:posX:spring:0.78:0.8
                // eg2: multi-ease:config:spring:0.78:0.8
                Log.i(CommonUtils.D_TAG, "get debug.design.folme: " + debugInfo);
                String[] params = debugInfo.split(":");
                StateDebugInfo debug = new StateDebugInfo();
                debug.state.setAlias(params[0]);
                if (params[1].equals("sp")) {
                    float[] factors = new float[params.length - 4];
                    for (int i = 0; i < params.length - 4; i++) {
                        factors[i] = Float.parseFloat(params[4+i]);
                    }
                    debug.config.setSpecial(params[2],
                            EaseManager.getStyle(FolmeEase.getStyleDef(params[3]), factors));
                } else {
                    float[] factors = new float[params.length - 3];
                    for (int i = 0; i < params.length - 3; i++) {
                        factors[i] = Float.parseFloat(params[3+i]);
                    }
                    debug.config.setEase(
                            EaseManager.getStyle(FolmeEase.getStyleDef(params[2]), factors));
                }
                return debug;
            }
        } catch (Exception e) {
            Log.w(CommonUtils.D_TAG, "parseDebugConfig failed. " + e);
            return null;
        }
    }

    /*
     * sample json:"{\"toState\": {\"name\": \"multi-ease\", \"posX\": 2400.0, \"alpha\": 0.0, \"radius\": 0.0}, \"config\": {\"ease\": [\"spring\", 0.9, 0.45], \"special\": {\"posX\":{\"ease\": [\"spring\", 0.78, 0.8]}, \"alpha\":{\"ease\": [\"spring\", 0.7, 0.25]}}}}"
     */
    public static StateDebugInfo parseDebugConfig(String debugJson) {
        JsonReader reader = new JsonReader(new StringReader(debugJson));
        reader.setLenient(false);
        try {
            StateDebugInfo debugInfo = new StateDebugInfo();
            reader.beginObject();
            while (reader.hasNext()) {
                String name = reader.nextName();
                if (name.equals(TO_STATE_NAME)) {
                    parseState(reader, debugInfo.state);
                } else if (name.equals(CONFIG_NAME)) {
                    parseConfig(reader, debugInfo.config);
                }
            }
            reader.endObject();
            return debugInfo;
        } catch (IOException e) {
            Log.w(CommonUtils.D_TAG, "parseDebugConfig failed. " + e);
        }
        return null;
    }

    private static void parseState(JsonReader reader, AnimState animState) throws IOException{
        reader.beginObject();
        while (reader.hasNext()) {
            String name = reader.nextName();
            if (name.equals(STATE_NAME)) {
                animState.setAlias(reader.nextString());
            } else {
                animState.add(name, (float) reader.nextDouble());
            }
        }
        reader.endObject();
    }

    private static void parseConfig(JsonReader reader, AnimConfig animConfig) throws IOException{
        reader.beginObject();
        while (reader.hasNext()) {
            String name = reader.nextName();
            if (name.equals(EASE_NAME) && reader.peek() != JsonToken.NULL) {
                animConfig.setEase(parseEase(reader));
            } else if (name.equals(SPECIAL_NAME)) {
                reader.beginObject();
                while (reader.hasNext()) {
                    String property = reader.nextName();
                    reader.beginObject();
                    reader.nextName();
                    animConfig.setSpecial(property, parseEase(reader));
                    reader.endObject();
                }
                reader.endObject();
            }
        }
        reader.endObject();
    }

    private static EaseManager.EaseStyle parseEase(JsonReader reader) throws IOException{
        reader.beginArray();
        List<Float> doubles = new ArrayList<>();
        int easeStyle = 0;
        EaseManager.EaseStyle ease;
        if (reader.hasNext()) {
            easeStyle = FolmeEase.getStyleDef(reader.nextString());
        }
        if (easeStyle < EaseManager.EaseStyleDef.DURATION) {
            while (reader.hasNext()) {
                doubles.add((float) reader.nextDouble());
            }
            float[] params = new float[doubles.size()];
            for (int i = 0; i < doubles.size(); i++) {
                params[i] = doubles.get(i);
            }
            ease = EaseManager.getStyle(easeStyle, params);
        } else {
            ease = EaseManager.getStyle(easeStyle, reader.nextLong());
        }
        reader.endArray();
        return ease;
    }

    public static boolean updateTransitionInfo(StateDebugInfo debugInfo, TransitionInfo info) {
        String debugAnimName = debugInfo.state.getAlias();
        if (debugAnimName != null && debugAnimName.equals(info.to.getAlias())) {
            AnimConfig config = info.config;
            Set<String> debugSpecialSet = debugInfo.config.getSpecialSet();
            if (!debugSpecialSet.isEmpty()) {
                for (String name : debugInfo.config.getSpecialSet()) {
                    AnimSpecialConfig special = config.getSpecialConfig(name);
                    special.setEase(debugInfo.config.getSpecialConfig(name).ease);
                }
            } else {
                config.setEase(debugInfo.config.ease);
            }
            return true;
        }
        return false;
    }

    public static class StateDebugInfo {
        public AnimState state;
        public AnimConfig config;
        public StateDebugInfo() {
            state = new AnimState("debugState");
            config = new AnimConfig();
        }
    }


}
