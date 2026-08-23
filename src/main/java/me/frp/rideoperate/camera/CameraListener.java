package me.frp.rideoperate.camera;

import me.frp.rideoperate.RideOperate;
import me.frp.rideoperate.gui.CameraGuiService;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

public class CameraListener implements Listener {

    private final RideOperate plugin;

    public CameraListener(RideOperate plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        CameraViewSession session = plugin.getCameraSystem().getCameraManager().getSession(event.getPlayer());
        if (session == null) {
            return;
        }

        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) {
            return;
        }

        boolean moved = from.getX() != to.getX() || from.getY() != to.getY() || from.getZ() != to.getZ();
        if (moved) {
            Location locked = from.clone();
            locked.setYaw(to.getYaw());
            locked.setPitch(to.getPitch());
            event.setTo(locked);
        }
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        if (!event.isSneaking()) {
            return;
        }

        if (plugin.getCameraSystem().getCameraManager().isViewing(event.getPlayer())) {
            plugin.getCameraSystem().getCameraManager().exitView(event.getPlayer());
        }
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (!plugin.getCameraSystem().getCameraManager().isViewing(event.getPlayer())) {
            return;
        }

        switch (event.getAction()) {
            case LEFT_CLICK_AIR, LEFT_CLICK_BLOCK -> {
                event.setCancelled(true);
                plugin.getCameraSystem().getCameraManager().nextCamera(event.getPlayer());
            }
            case RIGHT_CLICK_AIR, RIGHT_CLICK_BLOCK -> {
                event.setCancelled(true);
                plugin.getCameraSystem().getCameraManager().previousCamera(event.getPlayer());
            }
            default -> {
            }
        }
    }

    @EventHandler
    public void onSwapHands(PlayerSwapHandItemsEvent event) {
        if (!plugin.getCameraSystem().getCameraManager().isViewing(event.getPlayer())) {
            return;
        }

        event.setCancelled(true);
        plugin.getCameraSystem().getCameraManager().toggleNightVision(event.getPlayer());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        if (plugin.getCameraSystem().getCameraManager().isViewing(event.getPlayer())) {
            plugin.getCameraSystem().getCameraManager().exitView(event.getPlayer());
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        // Join visibility packets are sent during login; apply the camera visibility rule
        // on the following server tick so the joining player cannot see active camera users.
        plugin.getServer().getScheduler().runTask(plugin,
                () -> plugin.getCameraSystem().getCameraManager().hideViewingPlayersFrom(event.getPlayer()));
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof org.bukkit.entity.Player player)) {
            return;
        }

        CameraGuiService guiService = plugin.getCameraSystem().getGuiService();
        String title = event.getView().getTitle();
        if (!guiService.isAttractionMenu(title) && !guiService.isCameraMenu(title)) {
            return;
        }

        if (event.getClickedInventory() == null || event.getClickedInventory() != event.getView().getTopInventory()) {
            event.setCancelled(true);
            return;
        }

        event.setCancelled(true);
        int slot = event.getRawSlot();

        if (guiService.isAttractionMenu(title)) {
            if (slot >= 0 && slot < plugin.getCameraSystem().getAttractionGroupManager().listSortedGroups().size()) {
                String groupId = plugin.getCameraSystem().getAttractionGroupManager().listSortedGroups().get(slot)
                        .getId();
                guiService.openCameraMenu(player, groupId, null);
            }
            return;
        }

        String attractionId = guiService.getAttractionIdFromCameraMenuTitle(title);
        if (attractionId == null) {
            return;
        }

        if (slot == 0) {
            plugin.getCameraSystem().getCameraManager().previousCamera(player);
            return;
        }
        if (slot == 4) {
            plugin.getCameraSystem().getCameraManager().toggleNightVision(player);
            return;
        }
        if (slot == 8) {
            plugin.getCameraSystem().getCameraManager().exitView(player);
            return;
        }
        if (slot == 45) {
            guiService.openAttractionMenu(player);
            return;
        }
        if (slot == 49) {
            plugin.getCameraSystem().getCameraManager().nextCamera(player);
            return;
        }

        Camera clickedCamera = guiService.getCameraFromSlot(attractionId, slot);
        if (clickedCamera != null) {
            plugin.getCameraSystem().getCameraManager().viewCamera(player, clickedCamera.getId());
        }
    }
}
