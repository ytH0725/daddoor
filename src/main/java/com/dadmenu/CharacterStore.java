package com.dadmenu;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** 角色档持久化：config/dadmenu/characters.json */
public final class CharacterStore {
    public static final int MAX = 5;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static List<Profile> cache;

    private CharacterStore() {
    }

    public static Path file() {
        return FMLPaths.CONFIGDIR.get().resolve("dadmenu").resolve("characters.json");
    }

    public static List<Profile> get() {
        if (cache != null) {
            return cache;
        }
        List<Profile> list = null;
        Path p = file();
        if (Files.exists(p)) {
            try (Reader r = Files.newBufferedReader(p)) {
                list = GSON.fromJson(r, new TypeToken<List<Profile>>() {
                }.getType());
            } catch (Exception e) {
                DadMenu.LOG.warn("读取角色档失败：{}", e.toString());
            }
        }
        if (list == null || list.isEmpty()) {
            list = defaults();
            save(list);
        }
        cache = list;
        return cache;
    }

    public static void save() {
        save(get());
    }

    private static void save(List<Profile> list) {
        try {
            Path p = file();
            Files.createDirectories(p.getParent());
            try (Writer w = Files.newBufferedWriter(p)) {
                GSON.toJson(list, w);
            }
        } catch (Exception e) {
            DadMenu.LOG.warn("写入角色档失败：{}", e.toString());
        }
    }

    public static Profile add(String name, int level, String cls) {
        List<Profile> list = get();
        if (list.size() >= MAX) {
            return null;
        }
        Profile p = new Profile(name, level, cls);
        list.add(p);
        save(list);
        return p;
    }

    private static List<Profile> defaults() {
        List<Profile> l = new ArrayList<>();
        l.add(new Profile("BliLowKk", 20, "wizard"));
        l.add(new Profile("BliLOWK11", 20, "barbarian"));
        l.add(new Profile("BliLowK123", 10, "barbarian"));
        l.add(new Profile("BliLowK111", 2, "cleric"));
        l.add(new Profile("BliTvLowK", 6, "ranger"));
        return l;
    }
}
