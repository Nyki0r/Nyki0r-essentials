package dev.nyki0r.essentials;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Speichert, welche Item-Typen vor dem Wegwerfen geschützt sind. */
public final class DropGuardConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** Wird als JSON gespeichert. */
    private static final class Data {
        boolean enabled = true;
        List<String> protectedItems = new ArrayList<>();
    }

    private static boolean enabled = true;
    private static final Set<String> PROTECTED = new LinkedHashSet<>();

    private DropGuardConfig() {}

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("nyki0r_essentials.json");
    }

    public static void load() {
        Path f = file();
        if (!Files.exists(f)) return;
        try {
            Data d = GSON.fromJson(Files.readString(f), Data.class);
            if (d == null) return;
            enabled = d.enabled;
            PROTECTED.clear();
            if (d.protectedItems != null) PROTECTED.addAll(d.protectedItems);
        } catch (Exception e) {
            System.err.println("[Nyki0r Essentials] Konfiguration konnte nicht gelesen werden: " + e);
        }
    }

    public static void save() {
        Data d = new Data();
        d.enabled = enabled;
        d.protectedItems = new ArrayList<>(PROTECTED);
        try {
            Files.writeString(file(), GSON.toJson(d));
        } catch (IOException e) {
            System.err.println("[Nyki0r Essentials] Konfiguration konnte nicht gespeichert werden: " + e);
        }
    }

    public static boolean isEnabled() { return enabled; }

    public static void setEnabled(boolean value) {
        enabled = value;
        save();
    }

    public static List<String> protectedIds() { return new ArrayList<>(PROTECTED); }

    public static String idOf(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    public static boolean isProtected(ItemStack stack) {
        return !stack.isEmpty() && PROTECTED.contains(idOf(stack));
    }

    public static boolean isProtectedId(String id) { return PROTECTED.contains(id); }

    /** @return true, wenn die Item-ID danach geschützt ist. */
    public static boolean toggleId(String id) {
        boolean nowProtected = PROTECTED.add(id);
        if (!nowProtected) PROTECTED.remove(id);
        save();
        return nowProtected;
    }

    /** @return true, wenn das Item danach geschützt ist. */
    public static boolean toggle(ItemStack stack) {
        if (stack.isEmpty()) return false;
        String id = idOf(stack);
        boolean nowProtected = PROTECTED.add(id);
        if (!nowProtected) PROTECTED.remove(id);
        save();
        return nowProtected;
    }

    public static void remove(String id) {
        PROTECTED.remove(id);
        save();
    }

    /** Soll das Wegwerfen dieses Stacks verhindert werden? */
    public static boolean shouldBlock(ItemStack stack) {
        return enabled && isProtected(stack);
    }
}
