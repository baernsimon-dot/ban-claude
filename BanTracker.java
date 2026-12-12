package dev.bantracker;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.network.ServerInfo;

public class BanTracker implements ClientModInitializer {
    /** Adresse des Servers, zu dem zuletzt eine Verbindung aufgebaut wurde. */
    public static volatile String lastAddress = null;

    @Override
    public void onInitializeClient() {
        BanStore.load();

        // Erfolgreich gejoint -> du bist nicht (mehr) gebannt.
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            ServerInfo info = client.getCurrentServerEntry();
            if (info != null) {
                BanStore.remove(info.address);
            } else if (lastAddress != null) {
                BanStore.remove(lastAddress);
            }
        });
    }
}
