package com.sixbell.toppayer;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;

public class TopPayer implements ClientModInitializer {
    public static Config config;
    private static boolean openScreen;

    @Override
    public void onInitializeClient() {
        config = Config.load();

        // Server messages only. Player chat is ignored.
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (overlay) return;
            PaymentParser.Payment p = PaymentParser.parse(message.getString(), config.patterns);
            if (p != null) config.record(p);
        });

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("toppayer", "box"), (g, delta) -> {
            if (config.visible && !config.topName.isEmpty()
                    && !(net.minecraft.client.Minecraft.getInstance().screen instanceof ConfigScreen)) {
                Hud.draw(g, config, config.topName, config.topAmount);
            }
        });

        // Opened on the next tick, otherwise closing the chat would close the screen too.
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) ->
                dispatcher.register(ClientCommandManager.literal("toppayer").executes(ctx -> {
                    openScreen = true;
                    return 1;
                })));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openScreen) {
                openScreen = false;
                client.setScreen(new ConfigScreen());
            }
        });
    }
}
