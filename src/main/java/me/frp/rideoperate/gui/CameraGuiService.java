package me.frp.rideoperate.gui;

import me.frp.rideoperate.RideOperate;
import me.frp.rideoperate.camera.AttractionGroup;
import me.frp.rideoperate.camera.Camera;
import me.frp.rideoperate.camera.CameraStatus;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class CameraGuiService {

    public static final String ATTRACTION_MENU_TITLE = ChatColor.DARK_AQUA + "Ride Operate Attractions";
    public static final String CAMERA_MENU_TITLE_PREFIX = ChatColor.DARK_AQUA + "Ride Operate Cameras: ";

    private final RideOperate plugin;

    public CameraGuiService(RideOperate plugin) {
        this.plugin = plugin;
    }

    public void openAttractionMenu(Player player) {
        List<AttractionGroup> groups = plugin.getCameraSystem().getAttractionGroupManager().listSortedGroups();
        int size = getInventorySize(Math.max(9, groups.size()));
        Inventory inventory = Bukkit.createInventory(null, size, ATTRACTION_MENU_TITLE);

        for (int i = 0; i < groups.size() && i < inventory.getSize(); i++) {
            AttractionGroup group = groups.get(i);
            inventory.setItem(i, createItem(Material.COMPASS, ChatColor.AQUA + group.getDisplayName(), List.of(
                    ChatColor.GRAY + "ID: " + group.getId(),
                    ChatColor.GRAY + "Cameras: " + group.getCameraIds().size())));
        }

        player.openInventory(inventory);
    }

    public void openCameraMenu(Player player, String attractionGroupInput, String selectedCameraId) {
        AttractionGroup group = plugin.getCameraSystem().getAttractionGroupManager().getGroup(attractionGroupInput);
        if (group == null) {
            player.sendMessage(ChatColor.RED + "Attraction '" + attractionGroupInput + "' does not exist.");
            return;
        }

        List<Camera> cameras = new ArrayList<>(
                plugin.getCameraSystem().getCameraManager().getCamerasForAttraction(group.getId()));
        int size = 54;
        Inventory inventory = Bukkit.createInventory(null, size, CAMERA_MENU_TITLE_PREFIX + group.getDisplayName());

        inventory.setItem(0, createItem(Material.BOOK, ChatColor.YELLOW + "Previous",
                List.of(ChatColor.GRAY + "Switch to previous camera")));
        inventory.setItem(4, createItem(Material.NETHER_STAR, ChatColor.GOLD + "Night Vision",
                List.of(ChatColor.GRAY + "Toggle night vision")));
        inventory.setItem(8,
                createItem(Material.BARRIER, ChatColor.RED + "Exit", List.of(ChatColor.GRAY + "Leave camera view")));
        inventory.setItem(45, createItem(Material.ARROW, ChatColor.YELLOW + "Back",
                List.of(ChatColor.GRAY + "Return to attraction list")));
        inventory.setItem(49, createItem(Material.BOOK, ChatColor.YELLOW + "Next",
                List.of(ChatColor.GRAY + "Switch to next camera")));

        int[] cameraSlots = { 10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37,
                38, 39, 40, 41, 42, 43 };
        for (int i = 0; i < cameras.size() && i < cameraSlots.length; i++) {
            Camera camera = cameras.get(i);
            CameraStatus status = plugin.getCameraSystem().getCameraManager().getStatus(camera);
            Material material = switch (status) {
                case ONLINE -> Material.LIME_WOOL;
                case IN_USE -> Material.YELLOW_WOOL;
                case DISABLED -> Material.RED_WOOL;
                case OFFLINE -> Material.GRAY_WOOL;
            };
            List<String> lore = List.of(
                    ChatColor.GRAY + "ID: " + camera.getId(),
                    ChatColor.GRAY + "Status: " + status.name(),
                    ChatColor.GRAY + "World: " + camera.getWorld());
            ItemStack item = createItem(material, decorateSelected(camera, selectedCameraId), lore);
            inventory.setItem(cameraSlots[i], item);
        }

        player.openInventory(inventory);
    }

    public boolean isCameraMenu(String title) {
        return title != null && title.startsWith(CAMERA_MENU_TITLE_PREFIX);
    }

    public boolean isAttractionMenu(String title) {
        return ATTRACTION_MENU_TITLE.equals(title);
    }

    public String getAttractionIdFromCameraMenuTitle(String title) {
        if (!isCameraMenu(title)) {
            return null;
        }
        String displayName = ChatColor.stripColor(title.substring(CAMERA_MENU_TITLE_PREFIX.length()));
        AttractionGroup group = plugin.getCameraSystem().getAttractionGroupManager().getGroup(displayName);
        return group != null ? group.getId() : null;
    }

    public Camera getCameraFromSlot(String attractionGroupId, int slot) {
        AttractionGroup group = plugin.getCameraSystem().getAttractionGroupManager().getGroup(attractionGroupId);
        if (group == null) {
            return null;
        }

        List<Camera> cameras = plugin.getCameraSystem().getCameraManager().getCamerasForAttraction(group.getId());
        int[] cameraSlots = { 10, 11, 12, 13, 14, 15, 16, 19, 20, 21, 22, 23, 24, 25, 28, 29, 30, 31, 32, 33, 34, 37,
                38, 39, 40, 41, 42, 43 };
        for (int i = 0; i < cameraSlots.length && i < cameras.size(); i++) {
            if (cameraSlots[i] == slot) {
                return cameras.get(i);
            }
        }
        return null;
    }

    private ItemStack createItem(Material material, String displayName, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(displayName);
            meta.setLore(lore);
            item.setItemMeta(meta);
        }
        return item;
    }

    private String decorateSelected(Camera camera, String selectedCameraId) {
        if (selectedCameraId != null && selectedCameraId.equalsIgnoreCase(camera.getId())) {
            return ChatColor.GREEN + "[Selected] " + ChatColor.AQUA + camera.getName();
        }
        return ChatColor.AQUA + camera.getName();
    }

    private int getInventorySize(int itemCount) {
        int size = 9;
        while (size < itemCount) {
            size += 9;
        }
        return Math.min(size, 54);
    }
}
