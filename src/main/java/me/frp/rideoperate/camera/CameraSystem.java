package me.frp.rideoperate.camera;

import me.frp.rideoperate.RideOperate;
import me.frp.rideoperate.gui.CameraGuiService;

import java.util.LinkedHashMap;
import java.util.Map;

public class CameraSystem {

    private final RideOperate plugin;
    private final CameraStorage storage;
    private final Map<String, Camera> cameras;
    private final Map<String, AttractionGroup> attractions;
    private final AttractionGroupManager attractionGroupManager;
    private final CameraManager cameraManager;
    private final CameraGuiService guiService;

    public CameraSystem(RideOperate plugin) {
        this.plugin = plugin;
        this.storage = new CameraStorage(plugin);
        this.cameras = new LinkedHashMap<>(storage.loadCameras());
        this.attractions = new LinkedHashMap<>(storage.loadAttractions());
        this.attractionGroupManager = new AttractionGroupManager(this);
        this.cameraManager = new CameraManager(this);
        this.guiService = new CameraGuiService(plugin);
    }

    public RideOperate getPlugin() {
        return plugin;
    }

    public CameraStorage getStorage() {
        return storage;
    }

    public Map<String, Camera> getCameras() {
        return cameras;
    }

    public Map<String, AttractionGroup> getAttractions() {
        return attractions;
    }

    public AttractionGroupManager getAttractionGroupManager() {
        return attractionGroupManager;
    }

    public CameraManager getCameraManager() {
        return cameraManager;
    }

    public CameraGuiService getGuiService() {
        return guiService;
    }

    public synchronized void save() {
        storage.save(cameras, attractions);
    }
}
