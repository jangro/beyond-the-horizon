package bth.tweaks.compat.mapmarkers;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A light outline around a marker's icon. Many of the icons are mostly black, and the places on explorer
 * maps are usually unexplored, where the FTB large map is nearly black too.
 */
final class MarkerOutline {
    private static final int COLOR = 0xFFF4EBD0;
    private static final MarkerOutline NONE = new MarkerOutline(1, 1, List.of());
    private static final Map<String, MarkerOutline> CACHE = new HashMap<>();

    /** One horizontal run of outline pixels, in the icon's own pixels. */
    private record Span(int x1, int x2, int y) {}

    private interface Pixels {
        boolean opaque(int x, int y);
    }

    private final int width;
    private final int height;
    private final List<Span> spans;

    private MarkerOutline(int width, int height, List<Span> spans) {
        this.width = width;
        this.height = height;
        this.spans = spans;
    }

    static MarkerOutline ofSprite(ResourceLocation id, TextureAtlasSprite sprite) {
        return CACHE.computeIfAbsent(id.toString(), k -> {
            int w = sprite.m_245424_().m_246492_();
            int h = sprite.m_245424_().m_245330_();
            return trace(w, h, (x, y) -> (sprite.getPixelRGBA(0, x, y) >>> 24) > 25);
        });
    }

    /** An icon of vanilla's map_icons.png (16 per row; the file is 128x128 unless a resource pack changes it). */
    static MarkerOutline ofVanilla(ResourceLocation file, int icon) {
        return CACHE.computeIfAbsent(file + "#" + icon, k -> {
            try (InputStream in = Minecraft.m_91087_().m_91098_().m_213713_(file).orElseThrow().m_215507_();
                 NativeImage image = NativeImage.m_85058_(in)) {
                int size = image.m_84982_() / 16;
                int x0 = icon % 16 * size;
                int y0 = icon / 16 * size;
                return trace(size, size, (x, y) -> (image.m_84985_(x0 + x, y0 + y) >>> 24) > 25);
            } catch (Exception e) {
                return NONE;
            }
        });
    }

    /** Textures can change with resource packs; start over in the next world. */
    static void clearCache() {
        CACHE.clear();
    }

    /** Every pixel within one pixel (of an 8x8 icon) of the icon, itself included; the icon is drawn on top. */
    private static MarkerOutline trace(int w, int h, Pixels pixels) {
        int r = Math.max(1, w / 8);
        List<Span> spans = new ArrayList<>();
        for (int y = -r; y < h + r; y++) {
            int start = Integer.MIN_VALUE;
            for (int x = -r; x <= w + r; x++) {
                boolean on = x < w + r && near(w, h, pixels, x, y, r);
                if (on && start == Integer.MIN_VALUE) start = x;
                if (!on && start != Integer.MIN_VALUE) {
                    spans.add(new Span(start, x, y));
                    start = Integer.MIN_VALUE;
                }
            }
        }
        return new MarkerOutline(w, h, spans);
    }

    private static boolean near(int w, int h, Pixels pixels, int x, int y, int r) {
        for (int py = Math.max(0, y - r); py <= Math.min(h - 1, y + r); py++) {
            for (int px = Math.max(0, x - r); px <= Math.min(w - 1, x + r); px++) {
                if (pixels.opaque(px, py)) return true;
            }
        }
        return false;
    }

    /** Draws the outline of an icon that covers x, y, w, h, using the current shader colour's alpha. */
    void draw(GuiGraphics g, int x, int y, int w, int h) {
        PoseStack pose = g.m_280168_();
        pose.m_85836_();
        pose.m_252880_(x, y, 0F);
        pose.m_85841_(w / (float) width, h / (float) height, 1F);
        for (Span s : spans) g.m_280509_(s.x1, s.y, s.x2, s.y + 1, COLOR);
        pose.m_85849_();
    }
}
