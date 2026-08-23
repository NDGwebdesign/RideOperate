package me.frp.rideoperate.camera;

import org.bukkit.GameMode;
import org.bukkit.Location;

import java.util.UUID;

public class CameraViewSession {

    private final UUID playerId;
    private final Location originalLocation;
    private final GameMode originalGameMode;
    private String currentCameraId;
    private boolean nightVisionEnabled;
    private FakePlayerEntity fakePlayerEntity;

    public CameraViewSession(UUID playerId, Location originalLocation, GameMode originalGameMode,
            String currentCameraId) {
        this.playerId = playerId;
        this.originalLocation = originalLocation;
        this.originalGameMode = originalGameMode;
        this.currentCameraId = currentCameraId;
    }

    public UUID getPlayerId() {
        return playerId;
    }

    public Location getOriginalLocation() {
        return originalLocation;
    }

    public GameMode getOriginalGameMode() {
        return originalGameMode;
    }

    public String getCurrentCameraId() {
        return currentCameraId;
    }

    public void setCurrentCameraId(String currentCameraId) {
        this.currentCameraId = currentCameraId;
    }

    public boolean isNightVisionEnabled() {
        return nightVisionEnabled;
    }

    public void setNightVisionEnabled(boolean nightVisionEnabled) {
        this.nightVisionEnabled = nightVisionEnabled;
    }

    public FakePlayerEntity getFakePlayerEntity() {
        return fakePlayerEntity;
    }

    public void setFakePlayerEntity(FakePlayerEntity fakePlayerEntity) {
        this.fakePlayerEntity = fakePlayerEntity;
    }
}
