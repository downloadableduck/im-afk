package com.jeff.imafk;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class ImAFKClient implements ClientModInitializer {

    public boolean afk = false;

    @Override
    public void onInitializeClient() {

        ClientReceiveMessageEvents.GAME.register((component, bool) -> {
            if (afk) {
                String content = component.getString();
                Minecraft client = Minecraft.getInstance();
                assert client.player != null;
                String playername = client.player.getPlainTextName();

                if (content.contains("From ")) {
                    client.execute(() -> {
                        if (client.player != null) {
                            client.player.connection.sendCommand("r Hi, this is an automated message. " + playername + " is currently AFK and unable to message right now. Please leave a message at the tone: *beep*");
                        }
                    });
                }
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("imafk").executes(context -> {
                afk = true;
                var client = context.getSource().getClient();
                var player = client.player;
                assert player != null;
                player.displayClientMessage(Component.literal("You are now AFK."), true);
                return 1;
            }));
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("imnotafk").executes(context -> {
                var player = context.getSource().getPlayer();
                player.displayClientMessage(Component.literal("You are no longer AFK."), true);
                afk = false;
                return 1;
            }));
        });
    }
}