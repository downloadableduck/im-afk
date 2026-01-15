package com.jeff.imafk;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;

public class ImAFKClient implements ClientModInitializer {

    public boolean afk;

    @Override
    public void onInitializeClient() {

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("imafk").executes(context -> {
                afk = true;
                var client = context.getSource().getClient();
                var player = client.player;
                ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, receptionTimeStamp) -> {
                    String content = message.getString().toLowerCase();
                    if (content.contains("from")) {
                        assert player != null;
                        if (afk) {
                            player.connection.sendCommand("/r Hey! I'm currently AFK and unable to message right now.");
                        }
                    }
                });
                return 1;
            }));
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("imnotafk").executes(context -> {
                afk = false;
                return 1;
            }));
        });
    }
}