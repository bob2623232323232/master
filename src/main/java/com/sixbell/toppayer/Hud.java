package com.sixbell.toppayer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.world.entity.player.PlayerSkin;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class Hud {
    private static final int PAD = 4;
    private static final int HEAD = 20;
    private static final Map<String, PlayerSkin> SKINS = new HashMap<>();

    private Hud() {}

    private static PlayerSkin skin(String name) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getConnection() != null) {
            for (PlayerInfo info : mc.getConnection().getOnlinePlayers()) {
                if (info.getProfile().name().equalsIgnoreCase(name)) {
                    PlayerSkin found = info.getSkin();
                    SKINS.put(name, found);
                    return found;
                }
            }
        }
        // Offline: use the last skin seen, or a default one.
        PlayerSkin last = SKINS.get(name);
        return last != null ? last : DefaultPlayerSkin.get(new UUID(0, name.hashCode()));
    }

    private static String title(String name) {
        return name.isEmpty() ? "No payments yet" : name;
    }

    private static String subtitle(double amount) {
        return "paid " + PaymentParser.format(amount);
    }

    public static int width(String name, double amount) {
        Font font = Minecraft.getInstance().font;
        return PAD * 3 + HEAD + Math.max(font.width(title(name)), font.width(subtitle(amount)));
    }

    public static int height() {
        return PAD * 2 + HEAD;
    }

    /** Draws the box and returns {left, top, width, height} on screen. */
    public static int[] draw(GuiGraphics g, Config c, String name, double amount) {
        Font font = Minecraft.getInstance().font;
        float scale = (float) c.scale;
        int w = width(name, amount);
        int h = height();
        int sw = Math.round(w * scale);
        int sh = Math.round(h * scale);
        int left = (int) Math.round(c.x * Math.max(0, g.guiWidth() - sw));
        int top = (int) Math.round(c.y * Math.max(0, g.guiHeight() - sh));

        g.pose().pushMatrix();
        g.pose().translate((float) left, (float) top);
        g.pose().scale(scale, scale);
        if (c.background) g.fill(0, 0, w, h, 0x90000000);
        if (!name.isEmpty()) PlayerFaceRenderer.draw(g, skin(name), PAD, PAD, HEAD);
        int textX = PAD * 2 + HEAD;
        g.drawString(font, title(name), textX, PAD + 1, 0xFFFFFFFF, true);
        g.drawString(font, subtitle(amount), textX, PAD + 11, 0xFF55FF55, true);
        g.pose().popMatrix();
        return new int[] {left, top, sw, sh};
    }
}
