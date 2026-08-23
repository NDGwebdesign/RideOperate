package me.frp.rideoperate.camera;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public class Camera {

    private String id;
    private String name;
    private String world;
    private double x;
    private double y;
    private double z;
    private float yaw;
    private float pitch;
    private String attractionGroupId;
    private boolean enabled = true;

    public Camera() {
    }

    public Camera(String id, String name, Location location, String attractionGroupId) {
        this.id = id;
        this.name = name;
        setLocation(location);
        this.attractionGroupId = attractionGroupId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getWorld() {
        return world;
    }

    public void setWorld(String world) {
        this.world = world;
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getZ() {
        return z;
    }

    public void setZ(double z) {
        this.z = z;
    }

    public float getYaw() {
        return yaw;
    }

    public void setYaw(float yaw) {
        this.yaw = yaw;
    }

    public float getPitch() {
        return pitch;
    }

    public void setPitch(float pitch) {
        this.pitch = pitch;
    }

    public String getAttractionGroupId() {
        return attractionGroupId;
    }

    public void setAttractionGroupId(String attractionGroupId) {
        this.attractionGroupId = attractionGroupId;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void setLocation(Location location) {
        if (location == null || location.getWorld() == null) {
            return;
        }
        this.world = location.getWorld().getName();
        this.x = location.getX();
        this.y = location.getY();
        this.z = location.getZ();
        this.yaw = location.getYaw();
        this.pitch = location.getPitch();
    }

    public Location toLocation() {
        World resolvedWorld = Bukkit.getWorld(world);
        if (resolvedWorld == null) {
            return null;
        }
        return new Location(resolvedWorld, x, y, z, yaw, pitch);
    }
}
