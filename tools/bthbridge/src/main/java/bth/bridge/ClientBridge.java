package bth.bridge;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * HTTP server on 127.0.0.1 (random port, or BTH_BRIDGE_PORT). Port and a per-run token are written
 * to <game dir>/bthbridge.json; every request must send the token in the X-Bridge-Token header.
 * Requests are POSTs with a JSON body; work is handed to the client (render) thread or the
 * integrated server thread and the result is returned as JSON (screenshots as image/png).
 */
final class ClientBridge {
    private static final int CHAT_KEEP = 500;
    private static final Field CLICK_COUNT = ObfuscationReflectionHelper.findField(KeyMapping.class, "f_90818_");

    private static String token;
    // Touched only on the client thread.
    private static final Map<KeyMapping, Integer> held = new HashMap<>();
    private static final List<Waiter> waiters = new ArrayList<>();
    // Written on the client thread, read on HTTP threads.
    private static final Deque<JsonObject> chat = new ArrayDeque<>();
    private static long chatSeq;

    private record Waiter(Predicate<Minecraft> done, CompletableFuture<Void> future) {}

    private ClientBridge() {}

    static void start() {
        MinecraftForge.EVENT_BUS.addListener(ClientBridge::onTick);
        MinecraftForge.EVENT_BUS.addListener(EventPriority.LOWEST, true, ClientBridge::onChat);
        try {
            int port = Integer.parseInt(System.getenv().getOrDefault("BTH_BRIDGE_PORT", "0"));
            HttpServer http = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 0);
            http.setExecutor(Executors.newCachedThreadPool(r -> {
                Thread t = new Thread(r, "BTH Bridge HTTP");
                t.setDaemon(true);
                return t;
            }));
            http.createContext("/", ClientBridge::handle);
            http.start();
            token = UUID.randomUUID().toString();
            Path info = FMLPaths.GAMEDIR.get().resolve("bthbridge.json");
            JsonObject o = new JsonObject();
            o.addProperty("port", http.getAddress().getPort());
            o.addProperty("token", token);
            o.addProperty("pid", ProcessHandle.current().pid());
            Files.writeString(info, o.toString());
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    Files.deleteIfExists(info);
                } catch (IOException ignored) {
                }
            }));
            BthBridge.LOG.info("listening on 127.0.0.1:{} (see {})", http.getAddress().getPort(), info);
        } catch (Exception e) {
            BthBridge.LOG.error("failed to start the bridge", e);
        }
    }

    // ---------------------------------------------------------------- HTTP

    private static void handle(HttpExchange ex) throws IOException {
        int code = 200;
        String type = "application/json";
        byte[] body;
        try {
            if (!token.equals(ex.getRequestHeaders().getFirst("X-Bridge-Token"))) {
                throw new BridgeError(403, "bad or missing X-Bridge-Token");
            }
            String raw = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8).trim();
            JsonObject req = raw.isEmpty() ? new JsonObject() : JsonParser.parseString(raw).getAsJsonObject();
            Object res = route(ex.getRequestURI().getPath(), req);
            if (res instanceof byte[] png) {
                body = png;
                type = "image/png";
            } else {
                body = res.toString().getBytes(StandardCharsets.UTF_8);
            }
        } catch (Throwable t) {
            Throwable c = t instanceof ExecutionException && t.getCause() != null ? t.getCause() : t;
            code = c instanceof BridgeError be ? be.code : 500;
            JsonObject err = new JsonObject();
            err.addProperty("error", c instanceof BridgeError ? c.getMessage() : c.toString());
            body = err.toString().getBytes(StandardCharsets.UTF_8);
            if (code == 500) BthBridge.LOG.warn("request {} failed", ex.getRequestURI(), c);
        }
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(code, body.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(body);
        }
    }

    private static Object route(String path, JsonObject req) throws Exception {
        return switch (path) {
            case "/status" -> onClient(ClientBridge::status, 20);
            case "/command" -> command(str(req, "cmd"));
            case "/chat" -> chatSend(str(req, "text"));
            case "/chatlog" -> chatLog(req.has("since") ? req.get("since").getAsLong() : 0);
            case "/look" -> onClient(() -> look(req), 5);
            case "/key" -> onClient(() -> key(req), 5);
            case "/keys" -> onClient(ClientBridge::keys, 5);
            case "/hotbar" -> onClient(() -> hotbar(req.get("slot").getAsInt()), 5);
            case "/inventory" -> onClient(ClientBridge::inventory, 5);
            case "/screen" -> onClient(() -> screen(req), 5);
            case "/screenshot" -> screenshot(!req.has("hud") || req.get("hud").getAsBoolean());
            case "/wait" -> waitFor(req);
            case "/eval" -> eval(req);
            case "/quit" -> {
                Minecraft.m_91087_().execute(() -> Minecraft.m_91087_().m_91395_());
                yield ok();
            }
            default -> throw new BridgeError(404, "unknown endpoint " + path);
        };
    }

    // ---------------------------------------------------------------- threads

    private static Minecraft mc() {
        Minecraft mc = Minecraft.m_91087_();
        if (mc == null) throw new BridgeError(503, "client not ready yet");
        return mc;
    }

    private static <T> T onClient(Supplier<T> s, int timeoutSec) throws Exception {
        try {
            return mc().m_18691_(s).get(timeoutSec, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            throw new BridgeError(504, "client thread busy (still loading?)");
        }
    }

    private static <T> T onServer(Supplier<T> s, int timeoutSec) throws Exception {
        IntegratedServer srv = mc().m_91092_();
        if (srv == null) throw new BridgeError(409, "no integrated server (not in a singleplayer world)");
        try {
            return srv.m_18691_(s).get(timeoutSec, TimeUnit.SECONDS);
        } catch (TimeoutException e) {
            throw new BridgeError(504, "server thread did not answer in " + timeoutSec + "s");
        }
    }

    /** Completes on the client thread at the end of the first tick where done is true. */
    private static void await(Predicate<Minecraft> done, double timeoutSec) throws Exception {
        CompletableFuture<Void> f = new CompletableFuture<>();
        mc().execute(() -> waiters.add(new Waiter(done, f)));
        try {
            f.get((long) (timeoutSec * 1000), TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            mc().execute(() -> waiters.removeIf(w -> w.future == f));
            throw new BridgeError(408, "timed out after " + timeoutSec + "s");
        }
    }

    private static void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase == TickEvent.Phase.START) {
            held.keySet().forEach(k -> k.m_7249_(true));
            return;
        }
        for (Iterator<Map.Entry<KeyMapping, Integer>> it = held.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<KeyMapping, Integer> en = it.next();
            if (en.getValue() < 0) continue; // held until released
            if (en.getValue() <= 1) {
                en.getKey().m_7249_(false);
                it.remove();
            } else {
                en.setValue(en.getValue() - 1);
            }
        }
        Minecraft mc = Minecraft.m_91087_();
        waiters.removeIf(w -> {
            if (w.future.isDone()) return true;
            try {
                if (!w.done.test(mc)) return false;
                w.future.complete(null);
            } catch (Throwable t) {
                w.future.completeExceptionally(t);
            }
            return true;
        });
    }

    // ---------------------------------------------------------------- endpoints

    private static String state(Minecraft mc) {
        if (mc.m_91265_() != null) return "loading";
        return mc.f_91074_ == null || mc.f_91073_ == null ? "menu" : "world";
    }

    private static JsonObject status() {
        Minecraft mc = mc();
        JsonObject o = new JsonObject();
        o.addProperty("state", state(mc));
        Screen sc = mc.f_91080_;
        o.addProperty("screen", sc == null ? null : sc.getClass().getName());
        if (sc != null) o.addProperty("screenTitle", sc.m_96636_().getString());
        o.addProperty("paused", mc.m_91104_());
        o.addProperty("fps", mc.m_260875_());
        LocalPlayer p = mc.f_91074_;
        if (p != null) {
            o.addProperty("dimension", p.m_9236_().m_46472_().m_135782_().toString());
            o.add("pos", nums(p.m_20185_(), p.m_20186_(), p.m_20189_()));
            o.addProperty("yaw", p.m_146908_());
            o.addProperty("pitch", p.m_146909_());
            o.addProperty("health", p.m_21223_());
            o.addProperty("maxHealth", p.m_21233_());
            o.addProperty("food", p.m_36324_().m_38702_());
            Inventory inv = p.m_150109_();
            o.addProperty("hotbarSlot", inv.f_35977_);
            o.add("mainHand", item(inv.m_8020_(inv.f_35977_)));
            o.add("lookingAt", lookingAt(mc));
        }
        IntegratedServer srv = mc.m_91092_();
        if (srv != null) {
            float mspt = srv.m_129903_();
            o.addProperty("mspt", mspt);
            o.addProperty("tps", Math.min(20.0, 1000.0 / Math.max(mspt, 0.001)));
            o.addProperty("serverTick", srv.m_129921_());
        }
        return o;
    }

    private static JsonElement lookingAt(Minecraft mc) {
        HitResult hr = mc.f_91077_;
        if (hr == null || hr.m_6662_() == HitResult.Type.MISS) return null;
        JsonObject o = new JsonObject();
        if (hr instanceof BlockHitResult bh) {
            BlockPos pos = bh.m_82425_();
            o.addProperty("type", "block");
            o.addProperty("id", String.valueOf(ForgeRegistries.BLOCKS.getKey(mc.f_91073_.m_8055_(pos).m_60734_())));
            o.add("pos", nums(pos.m_123341_(), pos.m_123342_(), pos.m_123343_()));
        } else if (hr instanceof EntityHitResult eh) {
            Entity en = eh.m_82443_();
            o.addProperty("type", "entity");
            o.addProperty("id", String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(en.m_6095_())));
            o.addProperty("name", en.m_5446_().getString());
            o.add("pos", nums(en.m_20185_(), en.m_20186_(), en.m_20189_()));
        }
        return o;
    }

    private static JsonObject command(String cmd) throws Exception {
        Minecraft mc = mc();
        UUID id = mc.f_91074_ == null ? null : mc.f_91074_.m_20148_();
        List<String> out = Collections.synchronizedList(new ArrayList<>());
        CommandSource capture = new CommandSource() {
            @Override
            public void m_213846_(Component c) {
                out.add(c.getString());
            }

            @Override
            public boolean m_6999_() {
                return true;
            }

            @Override
            public boolean m_7028_() {
                return true;
            }

            @Override
            public boolean m_6102_() {
                return false;
            }
        };
        int result = onServer(() -> {
            IntegratedServer srv = mc.m_91092_();
            ServerPlayer sp = id == null ? null : srv.m_6846_().m_11259_(id);
            CommandSourceStack src = sp != null ? sp.m_20203_() : srv.m_129893_();
            return srv.m_129892_().m_230957_(src.m_165484_(capture).m_81325_(4), cmd);
        }, 120);
        JsonObject o = new JsonObject();
        o.addProperty("result", result);
        o.add("output", strings(out));
        return o;
    }

    private static JsonObject chatSend(String text) throws Exception {
        return onClient(() -> {
            ClientPacketListener c = mc().m_91403_();
            if (c == null) throw new BridgeError(409, "not connected to a world");
            if (text.startsWith("/")) c.m_246623_(text.substring(1));
            else c.m_246175_(text);
            return ok();
        }, 5);
    }

    private static void onChat(ClientChatReceivedEvent e) {
        JsonObject m = new JsonObject();
        synchronized (chat) {
            m.addProperty("seq", ++chatSeq);
            m.addProperty("system", e instanceof ClientChatReceivedEvent.System);
            m.addProperty("text", e.getMessage().getString());
            chat.addLast(m);
            while (chat.size() > CHAT_KEEP) chat.removeFirst();
        }
    }

    private static JsonObject chatLog(long since) {
        JsonObject o = new JsonObject();
        JsonArray a = new JsonArray();
        synchronized (chat) {
            for (JsonObject m : chat) if (m.get("seq").getAsLong() > since) a.add(m);
            o.addProperty("last", chatSeq);
        }
        o.add("messages", a);
        return o;
    }

    private static LocalPlayer player() {
        LocalPlayer p = mc().f_91074_;
        if (p == null) throw new BridgeError(409, "not in a world");
        return p;
    }

    private static JsonObject look(JsonObject req) {
        LocalPlayer p = player();
        float yaw = req.has("yaw") ? req.get("yaw").getAsFloat() : p.m_146908_();
        float pitch = req.has("pitch") ? req.get("pitch").getAsFloat() : p.m_146909_();
        if (req.has("dyaw")) yaw += req.get("dyaw").getAsFloat();
        if (req.has("dpitch")) pitch += req.get("dpitch").getAsFloat();
        pitch = Math.max(-90f, Math.min(90f, pitch));
        p.m_146922_(yaw);
        p.m_146926_(pitch);
        p.f_19859_ = yaw;
        p.f_19860_ = pitch;
        p.f_20885_ = yaw;
        return status();
    }

    private static KeyMapping keyMapping(String name) {
        for (KeyMapping k : mc().f_91066_.f_92059_) {
            if (k.m_90860_().equals(name)) return k;
        }
        throw new BridgeError(400, "no key mapping named " + name + " (see /keys)");
    }

    /** {key, action: press|hold|release|releaseall, ticks}. press = one click + held for ticks (default 1). */
    private static JsonObject key(JsonObject req) {
        String action = req.has("action") ? req.get("action").getAsString() : "press";
        if (action.equals("releaseall")) {
            held.keySet().forEach(k -> k.m_7249_(false));
            held.clear();
            return ok();
        }
        KeyMapping k = keyMapping(str(req, "key"));
        int ticks = req.has("ticks") ? req.get("ticks").getAsInt() : -1;
        switch (action) {
            case "press" -> {
                try {
                    CLICK_COUNT.setInt(k, CLICK_COUNT.getInt(k) + 1);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
                held.put(k, Math.max(1, ticks));
            }
            case "hold" -> held.put(k, ticks > 0 ? ticks : -1);
            case "release" -> {
                held.remove(k);
                k.m_7249_(false);
            }
            default -> throw new BridgeError(400, "action must be press, hold, release or releaseall");
        }
        return ok();
    }

    private static JsonObject keys() {
        JsonObject o = new JsonObject();
        for (KeyMapping k : mc().f_91066_.f_92059_) o.addProperty(k.m_90860_(), k.getKey().m_84874_());
        return o;
    }

    private static JsonObject hotbar(int slot) {
        if (slot < 0 || slot > 8) throw new BridgeError(400, "slot must be 0-8");
        player().m_150109_().f_35977_ = slot;
        return ok();
    }

    private static JsonObject inventory() {
        Inventory inv = player().m_150109_();
        JsonArray a = new JsonArray();
        for (int i = 0; i < inv.m_6643_(); i++) {
            ItemStack s = inv.m_8020_(i);
            if (s.m_41619_()) continue;
            JsonObject e = item(s);
            e.addProperty("slot", i);
            a.add(e);
        }
        JsonObject o = new JsonObject();
        o.addProperty("hotbarSlot", inv.f_35977_);
        o.add("items", a);
        return o;
    }

    /** {action: close|pause|widgets|click, text}. */
    private static JsonObject screen(JsonObject req) {
        Minecraft mc = mc();
        String action = str(req, "action");
        Screen sc = mc.f_91080_;
        switch (action) {
            case "close" -> {
                if (mc.f_91074_ != null) mc.f_91074_.m_6915_();
                mc.m_91152_(null);
                return ok();
            }
            case "pause" -> {
                mc.m_91358_(false);
                return ok();
            }
            case "widgets", "click" -> {
                if (sc == null) throw new BridgeError(409, "no screen open");
                List<AbstractWidget> ws = new ArrayList<>();
                for (GuiEventListener l : sc.m_6702_()) if (l instanceof AbstractWidget w) ws.add(w);
                if (action.equals("widgets")) {
                    JsonArray a = new JsonArray();
                    for (AbstractWidget w : ws) {
                        JsonObject e = new JsonObject();
                        e.addProperty("type", w.getClass().getSimpleName());
                        e.addProperty("text", w.m_6035_().getString());
                        e.addProperty("active", w.f_93623_);
                        e.addProperty("visible", w.f_93624_);
                        a.add(e);
                    }
                    JsonObject o = new JsonObject();
                    o.addProperty("screen", sc.getClass().getName());
                    o.add("widgets", a);
                    return o;
                }
                String text = str(req, "text");
                for (AbstractWidget w : ws) {
                    if (w.f_93624_ && w.f_93623_ && w.m_6035_().getString().equals(text)) {
                        w.m_6375_(w.m_252754_() + w.m_5711_() / 2.0, w.m_252907_() + w.m_93694_() / 2.0, 0);
                        return ok();
                    }
                }
                throw new BridgeError(404, "no active widget with text \"" + text + "\"");
            }
            default -> throw new BridgeError(400, "action must be close, pause, widgets or click");
        }
    }

    private static byte[] screenshot(boolean hud) throws Exception {
        Minecraft mc = mc();
        boolean wasHidden = onClient(() -> mc.f_91066_.f_92062_, 5);
        if (!hud && !wasHidden) {
            mc.execute(() -> mc.f_91066_.f_92062_ = true);
            int[] n = {0};
            await(m -> ++n[0] >= 3, 10); // a few ticks so frames render without the HUD
        }
        try {
            return onClient(() -> {
                try (NativeImage img = Screenshot.m_92279_(mc.m_91385_())) {
                    Path tmp = Files.createTempFile("bthbridge", ".png");
                    try {
                        img.m_85066_(tmp);
                        return Files.readAllBytes(tmp);
                    } finally {
                        Files.deleteIfExists(tmp);
                    }
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }, 10);
        } finally {
            if (!hud && !wasHidden) mc.execute(() -> mc.f_91066_.f_92062_ = false);
        }
    }

    /** {state: loading|menu|world, screen: <class name substring>, noScreen: true, ticks: n, timeout: s}. */
    private static JsonObject waitFor(JsonObject req) throws Exception {
        double timeout = req.has("timeout") ? req.get("timeout").getAsDouble() : 60;
        String st = req.has("state") ? req.get("state").getAsString() : null;
        String scr = req.has("screen") ? req.get("screen").getAsString() : null;
        boolean noScreen = req.has("noScreen") && req.get("noScreen").getAsBoolean();
        int ticks = req.has("ticks") ? req.get("ticks").getAsInt() : 0;
        int[] n = {0};
        await(m -> ++n[0] >= ticks
                && (st == null || st.equals(state(m)))
                && (scr == null || (m.f_91080_ != null && m.f_91080_.getClass().getName().contains(scr)))
                && (!noScreen || m.f_91080_ == null), timeout);
        return onClient(ClientBridge::status, 5);
    }

    /** {code, side: server|client}. Runs the code as a KubeJS script snippet; see KubeEval. */
    private static JsonObject eval(JsonObject req) throws Exception {
        if (!ModList.get().isLoaded("kubejs")) throw new BridgeError(409, "eval needs KubeJS");
        String code = str(req, "code");
        String side = req.has("side") ? req.get("side").getAsString() : "server";
        Minecraft mc = mc();
        if (side.equals("client")) {
            return onClient(() -> {
                Map<String, Object> b = new LinkedHashMap<>();
                b.put("mc", mc);
                b.put("player", mc.f_91074_);
                b.put("level", mc.f_91073_);
                return KubeEval.eval(false, code, b);
            }, 120);
        }
        UUID id = mc.f_91074_ == null ? null : mc.f_91074_.m_20148_();
        return onServer(() -> {
            IntegratedServer srv = mc.m_91092_();
            ServerPlayer sp = id == null ? null : srv.m_6846_().m_11259_(id);
            Map<String, Object> b = new LinkedHashMap<>();
            b.put("server", srv);
            b.put("player", sp);
            b.put("level", sp != null ? sp.m_9236_() : srv.m_129783_());
            return KubeEval.eval(true, code, b);
        }, 120);
    }

    // ---------------------------------------------------------------- helpers

    private static JsonObject item(ItemStack s) {
        JsonObject o = new JsonObject();
        o.addProperty("id", s.m_41619_() ? "minecraft:air" : String.valueOf(ForgeRegistries.ITEMS.getKey(s.m_41720_())));
        o.addProperty("count", s.m_41613_());
        return o;
    }

    private static JsonArray nums(double... v) {
        JsonArray a = new JsonArray();
        for (double d : v) a.add(d);
        return a;
    }

    static JsonArray strings(List<String> v) {
        JsonArray a = new JsonArray();
        synchronized (v) {
            v.forEach(a::add);
        }
        return a;
    }

    private static String str(JsonObject req, String name) {
        if (!req.has(name)) throw new BridgeError(400, "missing \"" + name + "\"");
        return req.get(name).getAsString();
    }

    private static JsonObject ok() {
        JsonObject o = new JsonObject();
        o.addProperty("ok", true);
        return o;
    }

    static final class BridgeError extends RuntimeException {
        final int code;

        BridgeError(int code, String msg) {
            super(msg);
            this.code = code;
        }
    }
}
