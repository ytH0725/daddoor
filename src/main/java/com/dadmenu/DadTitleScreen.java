package com.dadmenu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

import java.util.List;

/** DAD 风格开始界面：左石板 + 中间立绘 + 右侧角色卡 */
public class DadTitleScreen extends Screen {
    private static final ResourceLocation BG = new ResourceLocation(DadMenu.MODID, "textures/gui/plate_start.png");

    private static final float CARD_X = 1244, CARD_W = 332, CARD_H = 68;
    private static final float[] CARD_Y = {69, 146, 224, 302, 380};
    private static final float[] BTN = {233, 291, 762, 823}; // 设置 / 退出 / 添加 / 进入

    private int selected;
    private int hoverCard = -1;
    private int hoverBtn = -1;

    public DadTitleScreen() {
        super(Component.literal("Dark and Darker"));
        List<Profile> list = CharacterStore.get();
        this.selected = Math.max(0, list.size() - 1);
    }

    public List<Profile> profiles() {
        return CharacterStore.get();
    }

    public int selectedIndex() {
        return selected;
    }

    public void setSelected(int i) {
        if (i >= 0 && i < profiles().size()) {
            this.selected = i;
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float sx = Ui.sx(this.width), sy = Ui.sy(this.height);
        float dx = mouseX / sx, dy = mouseY / sy;

        Ui.tex(g, BG, 0, 0, this.width, this.height, 1600, 900);

        List<Profile> list = profiles();
        if (!list.isEmpty()) {
            selected = Math.min(selected, list.size() - 1);
            Profile cur = list.get(selected);
            ClassDef def = cur.def();

            float artW = 602 * sx, artH = 640 * sy;
            float artX = 760 * sx - artW / 2f, artY = 700 * sy - artH;
            Ui.tex(g, def.bust(), artX, artY, artW, artH, 384, 408);

            Ui.textCenter(g, this.font, cur.name, 760 * sx, 738 * sy, Ui.textScale(27, sy), Ui.INK, true);
            Ui.textCenter(g, this.font, "LV. " + cur.level + " · " + def.cn, 760 * sx, 772 * sy,
                    Ui.textScale(13, sy), Ui.AMBER, false);
            Ui.textCenter(g, this.font, "从右侧选择角色，或点击「添加角色」创建新的冒险者",
                    760 * sx, 802 * sy, Ui.textScale(12, sy), 0xFF7C6F5E, false);
        }

        hoverCard = -1;
        for (int i = 0; i < Math.min(list.size(), CARD_Y.length); i++) {
            if (in(dx, dy, CARD_X, CARD_Y[i], CARD_W, CARD_H)) {
                hoverCard = i;
            }
        }

        for (int i = 0; i < Math.min(list.size(), CARD_Y.length); i++) {
            Profile p = list.get(i);
            float x = CARD_X * sx, y = CARD_Y[i] * sy, w = CARD_W * sx, h = CARD_H * sy;
            boolean active = i == selected;
            boolean hover = i == hoverCard;

            if (active) {
                g.fill(Math.round(x), Math.round(y), Math.round(x + w), Math.round(y + h), 0x2A3A2416);
                Ui.frame(g, x, y, w, h, 0xFFA86A2C);
                g.fill(Math.round(x), Math.round(y), Math.round(x + 3 * sx), Math.round(y + h), 0xFFD8832F);
            } else if (hover) {
                g.fill(Math.round(x), Math.round(y), Math.round(x + w), Math.round(y + h), 0x14FFFFFF);
                Ui.frame(g, x, y, w, h, 0xFF57483A);
            }

            Ui.tex(g, p.def().portrait(), x + 8 * sx, y + 8 * sy, 52 * sx, 52 * sy, 384, 384);
            Ui.frame(g, x + 8 * sx, y + 8 * sy, 52 * sx, 52 * sy, active ? 0xFF8F5A28 : 0xFF3A3027);

            float tx = (CARD_X + 72) * sx;
            Ui.text(g, this.font, p.name, tx, y + 18 * sy, Ui.textScale(14, sy), Ui.INK, false);
            Ui.text(g, this.font, "LV. " + p.level + " · " + p.def().cn, tx, y + 38 * sy,
                    Ui.textScale(11, sy), Ui.DIM, false);
            if (active) {
                Ui.textRight(g, this.font, "◆", (CARD_X + CARD_W - 12) * sx, y + 26 * sy,
                        Ui.textScale(12, sy), Ui.EMBER, false);
            }
        }

        Ui.textRight(g, this.font, list.size() + " / " + CharacterStore.MAX, 1552 * sx, 25 * sy,
                Ui.textScale(11, sy), 0xFF7D705E, false);

        // 悬停反馈（按钮的视觉是烘焙在背景里的，这里只加一层暖光）
        hoverBtn = -1;
        if (in(dx, dy, 30, 233, 240, 45)) hoverBtn = 0;
        else if (in(dx, dy, 30, 291, 240, 45)) hoverBtn = 1;
        else if (in(dx, dy, CARD_X, 762, CARD_W, 50)) hoverBtn = 2;
        else if (in(dx, dy, CARD_X, 823, CARD_W, 52)) hoverBtn = 3;
        if (hoverBtn >= 0) {
            float[] by = {233, 291, 762, 823};
            float[] bh = {45, 45, 50, 52};
            float bx = (hoverBtn <= 1) ? 30 : CARD_X;
            float bw = (hoverBtn <= 1) ? 240 : CARD_W;
            g.fill(Math.round(bx * sx), Math.round(by[hoverBtn] * sy),
                    Math.round((bx + bw) * sx), Math.round((by[hoverBtn] + bh[hoverBtn]) * sy), 0x18FFD9A0);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        float sx = Ui.sx(this.width), sy = Ui.sy(this.height);
        float dx = (float) mouseX / sx, dy = (float) mouseY / sy;

        List<Profile> list = profiles();
        for (int i = 0; i < Math.min(list.size(), CARD_Y.length); i++) {
            if (in(dx, dy, CARD_X, CARD_Y[i], CARD_W, CARD_H)) {
                selected = i;
                click();
                return true;
            }
        }
        Minecraft mc = Minecraft.getInstance();
        if (in(dx, dy, 30, 233, 240, 45)) {
            click();
            mc.setScreen(new OptionsScreen(this, mc.options));
            return true;
        }
        if (in(dx, dy, 30, 291, 240, 45)) {
            click();
            mc.stop();
            return true;
        }
        if (in(dx, dy, CARD_X, 762, CARD_W, 50)) {
            if (list.size() < CharacterStore.MAX) {
                click();
                mc.setScreen(new DadClassScreen(this));
            }
            return true;
        }
        if (in(dx, dy, CARD_X, 823, CARD_W, 52)) {
            click();
            mc.setScreen(new SelectWorldScreen(this));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return keyCode == GLFW.GLFW_KEY_ESCAPE || super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        // 标题界面不允许被 Esc 关掉
    }

    private static boolean in(float x, float y, float rx, float ry, float rw, float rh) {
        return x >= rx && x <= rx + rw && y >= ry && y <= ry + rh;
    }

    private static void click() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }
}
