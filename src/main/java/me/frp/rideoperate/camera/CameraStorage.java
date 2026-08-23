package me.frp.rideoperate.camera;

import me.frp.rideoperate.RideOperate;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;

public class CameraStorage {

    private final RideOperate plugin;
    private final File file;

    public CameraStorage(RideOperate plugin) {
        this.plugin = plugin;
        this.file = new File(plugin.getDataFolder(), "cameras.yml");
        ensureFileExists();
    }

    private void ensureFileExists() {
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            plugin.getLogger().warning("Could not create plugin data folder for camera storage.");
        }

        if (!file.exists()) {
            try {
                if (!file.createNewFile()) {
                    plugin.getLogger().warning("Could not create cameras.yml.");
                }
            } catch (IOException e) {
                plugin.getLogger().log(Level.SEVERE, "Failed to create cameras.yml", e);
            }
        }
    }

    public synchronized Map<String, Camera> loadCameras() {
        Map<String, Camera> cameras = new LinkedHashMap<>();
        YamlConfiguration config = safeLoad();
        if (config == null || config.getConfigurationSection("cameras") == null) {
            return cameras;
        }

        for (String id : config.getConfigurationSection("cameras").getKeys(false)) {
            String base = "cameras." + id + ".";
            Camera camera = new Camera();
            camera.setId(id);
            camera.setName(config.getString(base + "name", id));
            camera.setWorld(config.getString(base + "world"));
            camera.setX(config.getDouble(base + "x"));
            camera.setY(config.getDouble(base + "y"));
            camera.setZ(config.getDouble(base + "z"));
            camera.setYaw((float) config.getDouble(base + "yaw"));
            camera.setPitch((float) config.getDouble(base + "pitch"));
            camera.setAttractionGroupId(config.getString(base + "attraction-group-id"));
            camera.setEnabled(config.getBoolean(base + "enabled", true));
            cameras.put(id, camera);
        }
        return cameras;
    }

    public synchronized Map<String, AttractionGroup> loadAttractions() {
        Map<String, AttractionGroup> attractions = new LinkedHashMap<>();
        YamlConfiguration config = safeLoad();
        if (config == null || config.getConfigurationSection("cameragroups") == null) {
            return attractions;
        }

        for (String id : config.getConfigurationSection("cameragroups").getKeys(false)) {
            String base = "cameragroups." + id + ".";
            AttractionGroup group = new AttractionGroup();
            group.setId(id);
            group.setName(config.getString(base + "name", id));
            group.setDisplayName(config.getString(base + "display-name", group.getName()));
            group.setCameraIds(config.getStringList(base + "camera-ids"));
            attractions.put(id, group);
        }
        return attractions;
    }

    public synchronized void save(Map<String, Camera> cameras, Map<String, AttractionGroup> attractions) {
        YamlConfiguration config = new YamlConfiguration();

        for (Map.Entry<String, Camera> entry : cameras.entrySet()) {
            String id = entry.getKey();
            Camera camera = entry.getValue();
            String base = "cameras." + id + ".";
            config.set(base + "name", camera.getName());
            config.set(base + "world", camera.getWorld());
            config.set(base + "x", camera.getX());
            config.set(base + "y", camera.getY());
            config.set(base + "z", camera.getZ());
            config.set(base + "yaw", camera.getYaw());
            config.set(base + "pitch", camera.getPitch());
            config.set(base + "attraction-group-id", camera.getAttractionGroupId());
            config.set(base + "enabled", camera.isEnabled());
        }

        for (Map.Entry<String, AttractionGroup> entry : attractions.entrySet()) {
            String id = entry.getKey();
            AttractionGroup group = entry.getValue();
            String base = "cameragroups." + id + ".";
            config.set(base + "name", group.getName());
            config.set(base + "display-name", group.getDisplayName());
            config.set(base + "camera-ids", new ArrayList<>(group.getCameraIds()));
        }

        saveAtomic(config);
    }

    private YamlConfiguration safeLoad() {
        try {
            return YamlConfiguration.loadConfiguration(file);
        } catch (Exception exception) {
            plugin.getLogger().log(Level.SEVERE, "Failed to load cameras.yml; using empty in-memory data.", exception);
            return new YamlConfiguration();
        }
    }

    private void saveAtomic(YamlConfiguration config) {
        File tempFile = new File(file.getParentFile(), file.getName() + ".tmp");
        try {
            config.save(tempFile);
            try {
                Files.move(tempFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicMoveFailed) {
                Files.move(tempFile.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception exception) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save cameras.yml", exception);
        } finally {
            if (tempFile.exists() && !tempFile.delete()) {
                plugin.getLogger().fine("Could not delete temporary camera storage file: " + tempFile.getName());
            }
        }
    }
}
