package com.dadmenu;

/** 一个角色档 */
public class Profile {
    public String name;
    public int level;
    public String cls;

    public Profile() {
    }

    public Profile(String name, int level, String cls) {
        this.name = name;
        this.level = level;
        this.cls = cls;
    }

    public ClassDef def() {
        return ClassDef.byKey(cls);
    }
}
