package me.frp.rideoperate.camera;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AttractionGroupManager {

    private final CameraSystem system;

    public AttractionGroupManager(CameraSystem system) {
        this.system = system;
    }

    public List<AttractionGroup> getGroups() {
        return new ArrayList<>(system.getAttractions().values());
    }

    public AttractionGroup getGroup(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }

        String normalized = normalize(input);
        AttractionGroup direct = system.getAttractions().get(normalized);
        if (direct != null) {
            return direct;
        }

        for (AttractionGroup group : system.getAttractions().values()) {
            if (group.getName() != null && group.getName().equalsIgnoreCase(input)) {
                return group;
            }
            if (group.getDisplayName() != null && group.getDisplayName().equalsIgnoreCase(input)) {
                return group;
            }
        }

        return null;
    }

    public AttractionGroup createGroup(String displayName) {
        String id = normalize(displayName);
        AttractionGroup existing = system.getAttractions().get(id);
        if (existing != null) {
            return null;
        }

        AttractionGroup group = new AttractionGroup(id, displayName, displayName);
        system.getAttractions().put(id, group);
        system.save();
        return group;
    }

    public boolean deleteGroup(String input) {
        AttractionGroup group = getGroup(input);
        if (group == null) {
            return false;
        }

        for (String cameraId : new ArrayList<>(group.getCameraIds())) {
            Camera camera = system.getCameras().get(cameraId);
            if (camera != null) {
                camera.setAttractionGroupId(null);
            }
        }

        system.getAttractions().remove(group.getId());
        system.save();
        return true;
    }

    public boolean renameGroup(String input, String newDisplayName) {
        AttractionGroup group = getGroup(input);
        if (group == null) {
            return false;
        }

        group.setName(newDisplayName);
        group.setDisplayName(newDisplayName);
        system.save();
        return true;
    }

    public boolean addCamera(String attractionInput, String cameraId) {
        AttractionGroup group = getGroup(attractionInput);
        Camera camera = system.getCameras().get(normalize(cameraId));
        if (group == null || camera == null) {
            return false;
        }

        String normalizedCameraId = camera.getId();
        if (!group.getCameraIds().contains(normalizedCameraId)) {
            group.getCameraIds().add(normalizedCameraId);
        }
        camera.setAttractionGroupId(group.getId());
        system.save();
        return true;
    }

    public boolean removeCamera(String attractionInput, String cameraId) {
        AttractionGroup group = getGroup(attractionInput);
        Camera camera = system.getCameras().get(normalize(cameraId));
        if (group == null || camera == null) {
            return false;
        }

        group.getCameraIds().remove(camera.getId());
        if (camera.getAttractionGroupId() != null && camera.getAttractionGroupId().equals(group.getId())) {
            camera.setAttractionGroupId(null);
        }
        system.save();
        return true;
    }

    public List<String> getGroupIds() {
        return new ArrayList<>(system.getAttractions().keySet());
    }

    public List<String> getGroupDisplayNames() {
        List<String> displayNames = new ArrayList<>();
        for (AttractionGroup group : system.getAttractions().values()) {
            displayNames.add(group.getDisplayName());
        }
        return displayNames;
    }

    public void sendGroupInfo(CommandSender sender, AttractionGroup group) {
        sender.sendMessage(ChatColor.YELLOW + "Attraction Group: " + ChatColor.WHITE + group.getDisplayName());
        sender.sendMessage(ChatColor.GRAY + "ID: " + ChatColor.WHITE + group.getId());
        sender.sendMessage(ChatColor.GRAY + "Cameras: " + ChatColor.WHITE + String.join(", ", group.getCameraIds()));
    }

    public List<AttractionGroup> listSortedGroups() {
        return new ArrayList<>(system.getAttractions().values());
    }

    public String normalize(String input) {
        return input.toLowerCase(Locale.ROOT).trim().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }
}
