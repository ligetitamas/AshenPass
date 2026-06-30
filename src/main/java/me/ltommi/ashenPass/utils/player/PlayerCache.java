package me.ltommi.ashenPass.utils.player;

import me.ltommi.ashenPass.managers.DatabaseManager;
import me.ltommi.ashenPass.Main;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerCache {

    private final Map<UUID, PlayerData> cache = new ConcurrentHashMap<>();

    private final DatabaseManager dbManager = Main.getInstance().getDatabaseManager();

    public PlayerData get(UUID uuid) {
        return cache.get(uuid);
    }

    public void loadPlayer(UUID uuid) {
        PlayerData data = dbManager.loadPlayer(uuid);
        cache.put(uuid, data);
    }

    private void savePlayer(UUID uuid) {
        PlayerData data = cache.get(uuid);
        if (data != null) {
            dbManager.savePlayer(data);
        }
    }

    public void unloadPlayer(UUID uuid) {
        savePlayer(uuid);
        cache.remove(uuid);
    }

    public boolean contains(UUID uuid) {
        return cache.containsKey(uuid);
    }

    public Map<UUID, PlayerData> getAll() {
        return cache;
    }
}
