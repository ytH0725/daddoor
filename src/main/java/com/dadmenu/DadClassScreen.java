package com.dadmenu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** 职业选择：左 3x3 九职业 + 右立绘/属性 */
public class DadClassScreen extends Screen {
    private static final ResourceLocation BG = new ResourceLocation(DadMenu.MODID, "textures/gui/plate_class.png");

    private static final float COL_X[] = {77, 207, 336};
    private static final float ROW_Y[] = {145, 389, 634};
    private static final float CARD_W = 117, CARD_H = 174;

    private final DadTitleScreen parent;
    private int idx = 4; // 默认牧师，和参考图一致
    private int hoverCard = -1;
    private int hoverBtn = -1;

    public DadClassScreen(DadTitleScreen parent) {
        super(Component.literal("职业列表"));
        this.parent = parent;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float sx = Ui.sx(this.width), sy = Ui.sy(this.height);
        float dx = mouseX / sx, dy = mouseY / sy;

        Ui.tex(g, BG, 0, 0, this.width, this.height, 1600, 900);

        // 九张卡
        hoverCard = -1;
        for (int i = 0; i < ClassDef.ALL.length; i++) {
            ClassDef d = ClassDef.ALL[i];
            float cx = COL_X[i % 3], cy = ROW_Y[i / 3];
            if (in(dx, dy, cx, cy, CARD_W, CARD_H)) {
                hoverCard = i;
            }
            boolean sel = i == idx;

            if (sel) {
                Ui.frame(g, cx * sx, cy * sy, CARD_W * sx, CARD_H * sy, 0xFFC8892F);
                g.fill(Math.round(cx * sx), Math.round(cy * sy), Math.round((cx + CARD_W) * sx),
                        Math.round((cy + CARD_H) * sy), 0x0FFFFFFF);
            } else if (hoverCard == i) {
                Ui.frame(g, cx * sx, cy * sy, CARD_W * sx, CARD_H * sy, 0xFF6A5744);
            }

            // 头像（按卡宽等比裁切）
            float ix = (cx + 9) * sx, iy = (cy + 8) * sy;
            float iw = (CARD_W - 18) * sx, ih = 126 * sy;
            Ui.tex(g, d.portrait(), ix, iy, iw, ih, 384, 384);

            // 卡名
            String label = d.cn;
            float scale = Ui.textScale(15, sy);
            Ui.textCenter(g, this.font, label, (cx + CARD_W / 2f) * sx, (cy + 150) * sy, scale,
                    sel ? 0xFFE7B36A : 0xFFD8CBB1, false);

            // 序号
            Ui.textRight(g, this.font, String.valueOf(i + 1), (cx + CARD_W - 7) * sx, (cy + 7) * sy,
                    Ui.textScale(9, sy), 0xFF7A6B57, false);
        }

        // 右侧立绘
        ClassDef sel = ClassDef.ALL[idx];
        if (sel.hasFullArt()) {
            float h = 760 * sy, w = h * 470f / 695f;
            Ui.tex(g, sel.art(), (1018 * sx) - w / 2f, 790 * sy - h, w, h, 470, 695);
        } else {
            float h = 500 * sy, w = h * 384f / 408f;
            Ui.tex(g, sel.bust(), (1018 * sx) - w / 2f, 780 * sy - h, w, h, 384, 408);
        }

        // 标题区
        Ui.textCenter(g, this.font, sel.cn, 1018 * sx, 48 * sy, Ui.textScale(30, sy), 0xFFE0B36A, true);
        Ui.textCenter(g, this.font, sel.tag, 1018 * sx, 92 * sy, Ui.textScale(13, sy), 0xFFC79A5C, false);
        Ui.textCenter(g, this.font, "—  " + sel.slogan + "  —", 1018 * sx, 122 * sy,
                Ui.textScale(13, sy), 0xFFD9CBB0, false);

        // 属性
        Ui.text(g, this.font, "属 性", 513 * sx, 648 * sy, Ui.textScale(12, sy), 0xFF9A8A72, false);
        drawStat(g, "力量", sel.str, 680, sx, sy);
        drawStat(g, "敏捷", sel.dex, 707, sx, sy);
        drawStat(g, "意志", sel.wil, 734, sx, sy);
        drawStat(g, "知识", sel.kno, 761, sx, sy);

        // 底部按钮 hover
        hoverBtn = -1;
        if (in(dx, dy, 850, 804, 157, 44)) hoverBtn = 0;
        else if (in(dx, dy, 1024, 804, 158, 44)) hoverBtn = 1;
        if (hoverBtn >= 0) {
            float bx = hoverBtn == 0 ? 850 : 1024, bw = hoverBtn == 0 ? 157 : 158;
            g.fill(Math.round(bx * sx), Math.round(804 * sy), Math.round((bx + bw) * sx),
                    Math.round(848 * sy), hoverBtn == 0 ? 0x18FFFFFF : 0x28FFC27A);
        }
    }

    private void drawStat(GuiGraphics g, String label, int value, float y, float sx, float sy) {
        Ui.text(g, this.font, label, 513 * sx, (y - 10) * sy, Ui.textScale(11, sy), 0xFFB7A88E, false);
        float ratio = Math.min(1f, value / 18f);
        Ui.bar(g, 573 * sx, y * sy, 142 * sx, 5 * sy, ratio, 0xFF3A3027, 0xFFC8892F);
        Ui.textRight(g, this.font, String.valueOf(value), 782 * sx, (y - 6) * sy,
                Ui.textScale(11, sy), 0xFFB7A88E, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        float sx = Ui.sx(this.width), sy = Ui.sy(this.height);
        float dx = (float) mouseX / sx, dy = (float) mouseY / sy;

        for (int i = 0; i < ClassDef.ALL.length; i++) {
            float cx = COL_X[i % 3], cy = ROW_Y[i / 3];
            if (in(dx, dy, cx, cy, CARD_W, CARD_H)) {
                idx = i;
                click();
                return true;
            }
        }
        if (in(dx, dy, 850, 804, 157, 44)) {
            click();
            Minecraft.getInstance().setScreen(parent);
            return true;
        }
        if (in(dx, dy, 1024, 804, 158, 44)) {
            click();
            confirm();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void confirm() {
        List<Profile> list = CharacterStore.get();
        if (list.size() >= CharacterStore.MAX) {
            return;
        }
        String name = "BliLowK" + (24 + list.size());
        Profile p = CharacterStore.add(name, 1, ClassDef.ALL[idx].key);
        if (p != null) {
            parent.setSelected(list.size() - 1);
        }
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            Minecraft.getInstance().setScreen(parent);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    private static boolean in(float x, float y, float rx, float ry, float rw, float rh) {
        return x >= rx && x <= rx + rw && y >= ry && y <= ry + rh;
    }

    private static void click() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }
}
