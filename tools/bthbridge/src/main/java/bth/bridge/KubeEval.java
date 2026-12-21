package bth.bridge;

import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.script.ScriptManager;
import dev.latvian.mods.kubejs.script.ScriptType;
import dev.latvian.mods.rhino.Context;
import dev.latvian.mods.rhino.Scriptable;
import dev.latvian.mods.rhino.ScriptableObject;
import dev.latvian.mods.rhino.Undefined;
import dev.latvian.mods.rhino.Wrapper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Evaluates a code snippet in KubeJS's server or client script context, so it sees the same
 * globals as a KubeJS script (Java.loadClass, Item, Utils, console, ...) plus the given bindings
 * and an "out" printer. Each call gets a fresh top-level scope, so top-level const/let don't
 * collide between calls. The value of the last expression is returned as "result".
 * Only loaded when KubeJS is present.
 */
final class KubeEval {
    private KubeEval() {}

    /** Exposed to scripts as "out": out.print(x) adds a line to the response. */
    public static final class Out {
        private final List<String> lines;

        Out(List<String> lines) {
            this.lines = lines;
        }

        public void print(Object o) {
            lines.add(String.valueOf(o));
        }

        public void println(Object o) {
            print(o);
        }
    }

    static JsonObject eval(boolean server, String code, Map<String, Object> bindings) {
        ScriptManager m = (server ? ScriptType.SERVER : ScriptType.CLIENT).manager.get();
        if (m == null || m.context == null) {
            throw new ClientBridge.BridgeError(409, "KubeJS " + (server ? "server" : "client") + " scripts are not loaded");
        }
        Context cx = m.context;
        Scriptable scope = cx.newObject(m.topLevelScope);
        scope.setPrototype(m.topLevelScope);
        scope.setParentScope(null);
        List<String> out = Collections.synchronizedList(new ArrayList<>());
        bindings.put("out", new Out(out));
        bindings.forEach((k, v) -> ScriptableObject.putProperty(scope, k, Context.javaToJS(cx, v, scope), cx));
        JsonObject o = new JsonObject();
        try {
            Object r = cx.evaluateString(scope, code, "bthbridge", 1, null);
            if (r != null && !(r instanceof Undefined)) {
                o.addProperty("result", r instanceof Wrapper w ? String.valueOf(w.unwrap()) : cx.toString(r));
            }
        } catch (Throwable t) {
            o.addProperty("error", t.toString());
        }
        o.add("output", ClientBridge.strings(out));
        return o;
    }
}
