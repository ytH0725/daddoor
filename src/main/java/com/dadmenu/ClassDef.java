package com.dadmenu;

import net.minecraft.resources.ResourceLocation;

/** 九职业定义：名称、标语、四维、贴图 */
public final class ClassDef {
    public final String key;
    public final String cn;
    public final String tag;
    public final String slogan;
    public final int str;
    public final int dex;
    public final int wil;
    public final int kno;

    private ClassDef(String key, String cn, String tag, String slogan, int str, int dex, int wil, int kno) {
        this.key = key;
        this.cn = cn;
        this.tag = tag;
        this.slogan = slogan;
        this.str = str;
        this.dex = dex;
        this.wil = wil;
        this.kno = kno;
    }

    public ResourceLocation portrait() {
        return new ResourceLocation(DadMenu.MODID, "textures/gui/portrait_" + key + ".png");
    }

    public ResourceLocation bust() {
        return new ResourceLocation(DadMenu.MODID, "textures/gui/bust_" + key + ".png");
    }

    public boolean hasFullArt() {
        return "ranger".equals(key) || "cleric".equals(key);
    }

    public ResourceLocation art() {
        return new ResourceLocation(DadMenu.MODID, "textures/gui/art_" + key + ".png");
    }

    public static final ClassDef[] ALL = new ClassDef[]{
            new ClassDef("fighter", "战士", "钢铁壁垒", "以血肉铸城墙！", 14, 8, 10, 6),
            new ClassDef("barbarian", "野蛮人", "狂怒之血", "先劈开，再问话！", 16, 9, 8, 5),
            new ClassDef("rogue", "盗贼", "暗影之刃", "你的口袋，我的战利品。", 10, 16, 9, 7),
            new ClassDef("ranger", "游侠", "森林之眼", "箭无虚发。", 11, 15, 11, 7),
            new ClassDef("cleric", "牧师", "守护天使", "伸出援助之手！", 10, 7, 17, 14),
            new ClassDef("bard", "吟游诗人", "战地歌者", "一首歌换一条命。", 8, 12, 13, 15),
            new ClassDef("wizard", "巫师", "奥术主宰", "知识就是火焰。", 6, 9, 14, 18),
            new ClassDef("warlock", "术士", "禁忌契约", "代价？以后再说。", 7, 10, 16, 16),
            new ClassDef("druid", "德鲁伊", "荒野之友", "森林会记得你。", 9, 11, 15, 13)
    };

    public static ClassDef byKey(String key) {
        for (ClassDef d : ALL) {
            if (d.key.equals(key)) {
                return d;
            }
        }
        return ALL[3];
    }

    public static int indexOf(String key) {
        for (int i = 0; i < ALL.length; i++) {
            if (ALL[i].key.equals(key)) {
                return i;
            }
        }
        return 3;
    }
}
