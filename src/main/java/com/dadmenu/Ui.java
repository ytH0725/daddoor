package com.dadmenu;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/** 绘制小工具：设计坐标 1600x900 → 屏幕坐标 */
public final class Ui {
    public static final float DW = 1600f;
    public static final float DH = 900f;

    public static final int INK = 0xFFE3D5BB;
    public static final int DIM = 0xFF9A8A72;
    public static final int AMBER = 0xFFC08A4A;
    public static final int EMBER = 0xFFD8832F;
    public static final int LINE = 0xFF5A4A38;

    private Ui() {
    }

    public static float sx(int screenW) {
        return screenW / DW;
    }

    public static float sy(int screenH) {
        return screenH / DH;
    }

    public static void tex(GuiGraphics g, ResourceLocation rl, float x, float y, float w, float h, float tw, float th) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.blit(rl, Math.round(x), Math.round(y), 0, 0, Math.round(w), Math.round(h), (int) tw, (int) th);
        RenderSystem.disableBlend();
    }

    /** 按设计像素高度画字：8px 字高为 1 倍 */
    public static float textScale(float designPx, float sy) {
        float s = designPx * sy / 8f;
        return Math.max(0.9f, Math.min(3.2f, s));
    }

    public static void text(GuiGraphics g, Font font, String s, float x, float y, float scale, int color, boolean shadow) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0f);
        g.pose().scale(scale, scale, 1f);
        g.drawString(font, s, 0, 0, color, shadow);
        g.pose().popPose();
    }

    public static void textCenter(GuiGraphics g, Font font, String s, float cx, float y, float scale, int color, boolean shadow) {
        float w = font.width(s) * scale;
        text(g, font, s, cx - w / 2f, y, scale, color, shadow);
    }

    public static void textRight(GuiGraphics g, Font font, String s, float rx, float y, float scale, int color, boolean shadow) {
        float w = font.width(s) * scale;
        text(g, font, s, rx - w, y, scale, color, shadow);
    }

    public static void frame(GuiGraphics g, float x, float y, float w, float h, int color) {
        g.fill(Math.round(x), Math.round(y), Math.round(x + w), Math.round(y + 1), color);
        g.fill(Math.round(x), Math.round(y + h - 1), Math.round(x + w), Math.round(y + h), color);
        g.fill(Math.round(x), Math.round(y), Math.round(x + 1), Math.round(y + h), color);
        g.fill(Math.round(x + w - 1), Math.round(y), Math.round(x + w), Math.round(y + h), color);
    }

    public static void bar(GuiGraphics g, float x, float y, float w, float h, float ratio, int back, int fill) {
        g.fill(Math.round(x), Math.round(y), Math.round(x + w), Math.round(y + h), back);
        g.fill(Math.round(x), Math.round(y), Math.round(x + w * ratio), Math.round(y + h), fill);
    }
}
