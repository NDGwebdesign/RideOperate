package me.frp.rideoperate.camera;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public class CameraManager {

    private final CameraSystem system;
    private final Map<UUID, CameraViewSession> sessions = new LinkedHashMap<>();

    public CameraManager(CameraSystem system) {
        this.system = system;
    }

    public List<Camera> getCameras() {
        return new ArrayList<>(system.getCameras().values());
    }

    public Camera getCamera(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }

        String normalized = normalize(input);
        Camera direct = system.getCameras().get(normalized);
        if (direct != null) {
            return direct;
        }

        for (Camera camera : system.getCameras().values()) {
            if (camera.getName() != null && camera.getName().equalsIgnoreCase(input)) {
                return camera;
            }
        }

        return null;
    }

    public Camera createCamera(String displayName, Location location, String attractionGroupId) {
        String id = normalize(displayName);
        if (system.getCameras().containsKey(id)) {
            return null;
        }

        Camera camera = new Camera(id, displayName, location, attractionGroupId);
        system.getCameras().put(id, camera);

        if (attractionGroupId != null) {
            AttractionGroup group = system.getAttractionGroupManager().getGroup(attractionGroupId);
            if (group != null && !group.getCameraIds().contains(id)) {
                group.getCameraIds().add(id);
            }
        }

        system.save();
        return camera;
    }

    public boolean deleteCamera(String input) {
        Camera camera = getCamera(input);
        if (camera == null) {
            return false;
        }

        if (camera.getAttractionGroupId() != null) {
            AttractionGroup group = system.getAttractionGroupManager().getGroup(camera.getAttractionGroupId());
            if (group != null) {
                group.getCameraIds().remove(camera.getId());
            }
        }

        system.getCameras().remove(camera.getId());
        exitViewByCameraId(camera.getId());
        system.save();
        return true;
    }

    public boolean renameCamera(String input, String newDisplayName) {
        Camera camera = getCamera(input);
        if (camera == null) {
            return false;
        }

        camera.setName(newDisplayName);
        system.save();
        return true;
    }

    public boolean moveCameraHere(String input, Location location) {
        Camera camera = getCamera(input);
        if (camera == null || location == null) {
            return false;
        }

        camera.setLocation(location);
        system.save();
        return true;
    }

    public boolean teleportPlayerToCamera(Player player, String input) {
        Camera camera = getCamera(input);
        if (camera == null) {
            return false;
        }

        Location location = camera.toLocation();
        if (location == null) {
            return false;
        }

        player.teleport(location);
        return true;
    }

    public boolean setEnabled(String input, boolean enabled) {
        Camera camera = getCamera(input);
        if (camera == null) {
            return false;
        }

        camera.setEnabled(enabled);
        system.save();
        return true;
    }

    public CameraViewSession getSession(Player player) {
        return sessions.get(player.getUniqueId());
    }

    public boolean isViewing(Player player) {
        return sessions.containsKey(player.getUniqueId());
    }

    public boolean viewCamera(Player player, String input) {
        Camera camera = getCamera(input);
        if (camera == null) {
            player.sendMessage(ChatColor.RED + "Camera '" + input + "' does not exist.");
            return false;
        }

        if (!camera.isEnabled() && !canViewDisabled(player)) {
            player.sendMessage(ChatColor.RED + "Camera '" + camera.getName() + "' is disabled.");
            return false;
        }

        Location location = camera.toLocation();
        if (location == null) {
            player.sendMessage(ChatColor.RED + "Camera '" + camera.getName() + "' is offline.");
            return false;
        }

        CameraViewSession current = sessions.get(player.getUniqueId());
        if (current == null) {
            current = new CameraViewSession(player.getUniqueId(), player.getLocation().clone(), player.getGameMode(),
                    camera.getId());
            current.setFakePlayerEntity(createFakePlayerEntity(player));
            sessions.put(player.getUniqueId(), current);
            hidePlayerFromOthers(player);
            player.closeInventory();
            // Spectator mode prevents gravity and client/server position corrections while
            // the movement listener keeps this a fixed camera view.
            player.setGameMode(GameMode.SPECTATOR);
        } else {
            current.setCurrentCameraId(camera.getId());
        }

        player.teleport(location);
        refreshFakePlayer(current);
        player.sendMessage(ChatColor.GREEN + "Viewing camera '" + camera.getName()
                + "'. Use sneak to exit, left click for next, right click for previous.");
        return true;
    }

    public boolean exitView(Player player) {
        CameraViewSession session = sessions.remove(player.getUniqueId());
        if (session == null) {
            player.sendMessage(ChatColor.RED + "You are not currently viewing a camera.");
            return false;
        }

        Location location = session.getOriginalLocation();
        if (location != null && location.getWorld() != null) {
            player.teleport(location);
        }

        removeFakePlayer(session);
        removeNightVision(player);
        player.setGameMode(session.getOriginalGameMode());
        showPlayerToOthers(player);
        player.sendMessage(ChatColor.YELLOW + "Exited camera view.");
        return true;
    }

    public boolean nextCamera(Player player) {
        return switchCamera(player, 1);
    }

    public boolean previousCamera(Player player) {
        return switchCamera(player, -1);
    }

    public boolean toggleNightVision(Player player) {
        CameraViewSession session = sessions.get(player.getUniqueId());
        if (session == null) {
            player.sendMessage(ChatColor.RED + "You are not currently viewing a camera.");
            return false;
        }

        if (session.isNightVisionEnabled()) {
            removeNightVision(player);
            session.setNightVisionEnabled(false);
            player.sendMessage(ChatColor.YELLOW + "Night vision disabled.");
        } else {
            player.addPotionEffect(
                    new PotionEffect(PotionEffectType.NIGHT_VISION, 20 * 60 * 10, 0, true, false, false));
            session.setNightVisionEnabled(true);
            player.sendMessage(ChatColor.YELLOW + "Night vision enabled.");
        }

        return true;
    }

    public void openCameraGui(Player player) {
        CameraViewSession session = sessions.get(player.getUniqueId());
        if (session == null) {
            player.sendMessage(ChatColor.RED + "You are not currently viewing a camera.");
            return;
        }

        Camera camera = getCamera(session.getCurrentCameraId());
        if (camera == null) {
            return;
        }

        system.getGuiService().openCameraMenu(player, camera.getAttractionGroupId(), camera.getId());
    }

    public List<Camera> getCamerasForAttraction(String attractionInput) {
        AttractionGroup group = system.getAttractionGroupManager().getGroup(attractionInput);
        if (group == null) {
            return Collections.emptyList();
        }

        List<Camera> cameras = new ArrayList<>();
        for (String cameraId : group.getCameraIds()) {
            Camera camera = system.getCameras().get(cameraId);
            if (camera != null) {
                cameras.add(camera);
            }
        }
        return cameras;
    }

    public CameraStatus getStatus(Camera camera) {
        if (camera == null) {
            return CameraStatus.OFFLINE;
        }
        if (!camera.isEnabled()) {
            return CameraStatus.DISABLED;
        }
        if (sessions.values().stream().anyMatch(session -> camera.getId().equals(session.getCurrentCameraId()))) {
            return CameraStatus.IN_USE;
        }
        World world = Bukkit.getWorld(camera.getWorld());
        if (world == null) {
            return CameraStatus.OFFLINE;
        }
        return CameraStatus.ONLINE;
    }

    public List<String> getCameraIds() {
        return new ArrayList<>(system.getCameras().keySet());
    }

    public List<Camera> listSortedCameras() {
        List<Camera> cameras = new ArrayList<>(system.getCameras().values());
        cameras.sort(Comparator.comparing(
                camera -> camera.getName() == null ? camera.getId() : camera.getName().toLowerCase(Locale.ROOT)));
        return cameras;
    }

    public void exitViewByCameraId(String cameraId) {
        List<UUID> toRemove = new ArrayList<>();
        for (Map.Entry<UUID, CameraViewSession> entry : sessions.entrySet()) {
            if (cameraId.equals(entry.getValue().getCurrentCameraId())) {
                Player player = Bukkit.getPlayer(entry.getKey());
                if (player != null && player.isOnline()) {
                    removeNightVision(player);
                    Location location = entry.getValue().getOriginalLocation();
                    if (location != null && location.getWorld() != null) {
                        player.teleport(location);
                    }
                    player.setGameMode(entry.getValue().getOriginalGameMode());
                    showPlayerToOthers(player);
                    player.sendMessage(ChatColor.YELLOW + "Camera was removed while you were viewing it.");
                }
                removeFakePlayer(entry.getValue());
                toRemove.add(entry.getKey());
            }
        }
        for (UUID uuid : toRemove) {
            sessions.remove(uuid);
        }
    }

    public CameraViewSession getSessionByPlayerId(UUID playerId) {
        return sessions.get(playerId);
    }

    public CameraSystem getSystem() {
        return system;
    }

    public void clearSessions() {
        for (CameraViewSession session : sessions.values()) {
            removeFakePlayer(session);
            Player player = Bukkit.getPlayer(session.getPlayerId());
            if (player != null && player.isOnline()) {
                Location originalLocation = session.getOriginalLocation();
                if (originalLocation != null && originalLocation.getWorld() != null) {
                    player.teleport(originalLocation);
                }
                player.setGameMode(session.getOriginalGameMode());
                showPlayerToOthers(player);
            }
        }
        sessions.clear();
    }

    public String normalize(String input) {
        return input.toLowerCase(Locale.ROOT).trim().replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }

    private boolean switchCamera(Player player, int direction) {
        CameraViewSession session = sessions.get(player.getUniqueId());
        if (session == null) {
            player.sendMessage(ChatColor.RED + "You are not currently viewing a camera.");
            return false;
        }

        Camera current = getCamera(session.getCurrentCameraId());
        if (current == null) {
            player.sendMessage(ChatColor.RED + "Current camera could not be found.");
            return false;
        }

        String attractionId = current.getAttractionGroupId();
        if (attractionId == null) {
            player.sendMessage(ChatColor.RED + "This camera is not attached to an attraction group.");
            return false;
        }

        List<Camera> cameras = getCamerasForAttraction(attractionId);
        if (cameras.isEmpty()) {
            player.sendMessage(ChatColor.RED + "This attraction has no cameras.");
            return false;
        }

        int currentIndex = -1;
        for (int i = 0; i < cameras.size(); i++) {
            if (cameras.get(i).getId().equals(current.getId())) {
                currentIndex = i;
                break;
            }
        }

        if (currentIndex == -1) {
            currentIndex = 0;
        }

        int nextIndex = (currentIndex + direction) % cameras.size();
        if (nextIndex < 0) {
            nextIndex += cameras.size();
        }

        Camera next = cameras.get(nextIndex);
        session.setCurrentCameraId(next.getId());
        Location location = next.toLocation();
        if (location != null) {
            player.teleport(location);
            refreshFakePlayer(session);
        }
        player.sendMessage(ChatColor.GREEN + "Switched to camera '" + next.getName() + "'.");
        return true;
    }

    private void removeNightVision(Player player) {
        player.removePotionEffect(PotionEffectType.NIGHT_VISION);
    }

    private FakePlayerEntity createFakePlayerEntity(Player player) {
        try {
            return new FakePlayerEntity(player);
        } catch (Exception exception) {
            system.getPlugin().getLogger().log(java.util.logging.Level.WARNING,
                    "Could not initialize the camera self-view entity.", exception);
            return null;
        }
    }

    public void hideViewingPlayersFrom(Player observer) {
        for (CameraViewSession session : sessions.values()) {
            Player viewedPlayer = Bukkit.getPlayer(session.getPlayerId());
            if (viewedPlayer != null && viewedPlayer.isOnline() && !viewedPlayer.equals(observer)) {
                observer.hidePlayer(system.getPlugin(), viewedPlayer);
            }
        }
    }

    private void refreshFakePlayer(CameraViewSession session) {
        Location originalLocation = session.getOriginalLocation();
        if (session.getFakePlayerEntity() == null || originalLocation == null) {
            return;
        }
        session.getFakePlayerEntity().remove();
        session.getFakePlayerEntity().spawn(originalLocation);
    }

    private void hidePlayerFromOthers(Player player) {
        for (Player other : Bukkit.getOnlinePlayers()) {
            if (!other.equals(player)) {
                other.hidePlayer(system.getPlugin(), player);
            }
        }
    }

    private void showPlayerToOthers(Player player) {
        for (Player other : Bukkit.getOnlinePlayers()) {
            if (!other.equals(player)) {
                other.showPlayer(system.getPlugin(), player);
            }
        }
    }

    private void removeFakePlayer(CameraViewSession session) {
        if (session.getFakePlayerEntity() != null) {
            session.getFakePlayerEntity().remove();
            session.setFakePlayerEntity(null);
        }
    }

    private boolean canViewDisabled(Player player) {
        return player.hasPermission("rideoperate.camera.view.disabled")
                || player.hasPermission("rideoperate.camera.*")
                || player.isOp();
    }
}
