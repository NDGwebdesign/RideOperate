package me.frp.rideoperate.commands;

import me.frp.rideoperate.RideOperate;
import me.frp.rideoperate.camera.AttractionGroup;
import me.frp.rideoperate.camera.Camera;
import me.frp.rideoperate.camera.CameraStatus;
import me.frp.rideoperate.camera.CameraSystem;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class CameraCommand implements CommandExecutor, TabCompleter {

    private final RideOperate plugin;

    public CameraCommand(RideOperate plugin) {
        this.plugin = plugin;
        if (plugin.getCommand("rpcamera") != null) {
            plugin.getCommand("rpcamera").setExecutor(this);
            plugin.getCommand("rpcamera").setTabCompleter(this);
        }
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label,
            @NotNull String[] args) {
        if (args.length == 0) {
            sendUsage(sender);
            return true;
        }

        String subCommand = args[0].toLowerCase(Locale.ROOT);
        switch (subCommand) {
            case "create" -> {
                return handleCreate(sender, args);
            }
            case "delete" -> {
                return handleDelete(sender, args);
            }
            case "rename" -> {
                return handleRename(sender, args);
            }
            case "list" -> {
                return handleList(sender);
            }
            case "info" -> {
                return handleInfo(sender, args);
            }
            case "teleport" -> {
                return handleTeleport(sender, args);
            }
            case "movehere" -> {
                return handleMoveHere(sender, args);
            }
            case "enable" -> {
                return handleEnable(sender, args, true);
            }
            case "disable" -> {
                return handleEnable(sender, args, false);
            }
            case "view" -> {
                return handleView(sender, args);
            }
            case "exit" -> {
                return handleExit(sender);
            }
            case "next" -> {
                return handleNextPrevious(sender, true);
            }
            case "previous" -> {
                return handleNextPrevious(sender, false);
            }
            case "nightvision" -> {
                return handleNightVision(sender);
            }
            case "group" -> {
                return handleGroup(sender, args);
            }
            case "panel", "gui" -> {
                return handleGui(sender, args);
            }
            case "debug" -> {
                return handleDebug(sender);
            }
            default -> {
                sender.sendMessage(ChatColor.RED + "Unknown subcommand.");
                sendUsage(sender);
                return true;
            }
        }
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
            @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return filter(args[0],
                    List.of("create", "delete", "rename", "list", "info", "teleport", "movehere", "enable", "disable",
                            "view", "exit", "next", "previous", "nightvision", "group", "panel", "gui", "debug"));
        }

        String subCommand = args[0].toLowerCase(Locale.ROOT);
        if (args.length == 2) {
            if (List.of("delete", "rename", "info", "teleport", "movehere", "enable", "disable", "view", "group")
                    .contains(subCommand)) {
                return filter(args[1], plugin.getCameraSystem().getCameraManager().getCameraIds());
            }
            if (List.of("panel", "gui", "create").contains(subCommand)) {
                return filter(args[1], plugin.getCameraSystem().getAttractionGroupManager().getGroupIds());
            }
        }

        if (args.length == 3 && subCommand.equals("group")) {
            return filter(args[2], plugin.getCameraSystem().getAttractionGroupManager().getGroupIds());
        }

        return List.of();
    }

    private boolean handleCreate(CommandSender sender, String[] args) {
        if (!sender.hasPermission("rideoperate.camera.create")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to create cameras.");
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by a player.");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /rpcamera create <name> [attraction]");
            return true;
        }

        ParsedName parsed = parseNameAndOptionalAttraction(args, 1);
        Camera camera = plugin.getCameraSystem().getCameraManager().createCamera(parsed.name(), player.getLocation(),
                parsed.attraction());
        if (camera == null) {
            sender.sendMessage(ChatColor.RED + "Camera '" + parsed.name() + "' already exists.");
            return true;
        }

        sender.sendMessage(ChatColor.GREEN + "Camera created successfully.");
        sender.sendMessage(ChatColor.GRAY + "Name: " + ChatColor.WHITE + camera.getName());
        sender.sendMessage(ChatColor.GRAY + "Location: " + ChatColor.WHITE + camera.getWorld() + " " + camera.getX()
                + "," + camera.getY() + "," + camera.getZ());
        sender.sendMessage(ChatColor.GRAY + "Yaw: " + ChatColor.WHITE + camera.getYaw());
        sender.sendMessage(ChatColor.GRAY + "Pitch: " + ChatColor.WHITE + camera.getPitch());
        if (parsed.attraction() != null) {
            sender.sendMessage(ChatColor.GRAY + "Attraction: " + ChatColor.WHITE + parsed.attraction());
        }
        return true;
    }

    private boolean handleDelete(CommandSender sender, String[] args) {
        if (!sender.hasPermission("rideoperate.camera.delete")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to delete cameras.");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /rpcamera delete <name>");
            return true;
        }

        Camera camera = plugin.getCameraSystem().getCameraManager().getCamera(join(args, 1));
        if (camera == null) {
            sender.sendMessage(ChatColor.RED + "Camera '" + join(args, 1) + "' does not exist.");
            return true;
        }

        plugin.getCameraSystem().getCameraManager().deleteCamera(camera.getId());
        sender.sendMessage(ChatColor.GREEN + "Camera '" + camera.getName() + "' has been deleted.");
        return true;
    }

    private boolean handleRename(CommandSender sender, String[] args) {
        if (!sender.hasPermission("rideoperate.camera.rename")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to rename cameras.");
            return true;
        }

        if (args.length < 3) {
            sender.sendMessage(ChatColor.RED + "Usage: /rpcamera rename <name> <newName>");
            return true;
        }

        String inputName = args[1];
        String newName = join(args, 2);
        if (!plugin.getCameraSystem().getCameraManager().renameCamera(inputName, newName)) {
            sender.sendMessage(ChatColor.RED + "Camera '" + inputName + "' does not exist.");
            return true;
        }

        sender.sendMessage(ChatColor.GREEN + "Camera renamed to '" + newName + "'.");
        return true;
    }

    private boolean handleList(CommandSender sender) {
        List<Camera> cameras = plugin.getCameraSystem().getCameraManager().listSortedCameras();
        if (cameras.isEmpty()) {
            sender.sendMessage(ChatColor.YELLOW + "No cameras have been created yet.");
            return true;
        }

        sender.sendMessage(ChatColor.AQUA + "Ride Operate Cameras:");
        for (Camera camera : cameras) {
            CameraStatus status = plugin.getCameraSystem().getCameraManager().getStatus(camera);
            sender.sendMessage(ChatColor.GRAY + "- " + ChatColor.WHITE + camera.getName() + ChatColor.DARK_GRAY + " ["
                    + status.name() + "]");
        }
        return true;
    }

    private boolean handleInfo(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /rpcamera info <name>");
            return true;
        }

        Camera camera = plugin.getCameraSystem().getCameraManager().getCamera(join(args, 1));
        if (camera == null) {
            sender.sendMessage(ChatColor.RED + "Camera '" + join(args, 1) + "' does not exist.");
            return true;
        }

        CameraStatus status = plugin.getCameraSystem().getCameraManager().getStatus(camera);
        sender.sendMessage(ChatColor.AQUA + "Camera Information");
        sender.sendMessage(ChatColor.GRAY + "Name: " + ChatColor.WHITE + camera.getName());
        sender.sendMessage(ChatColor.GRAY + "ID: " + ChatColor.WHITE + camera.getId());
        sender.sendMessage(ChatColor.GRAY + "World: " + ChatColor.WHITE + camera.getWorld());
        sender.sendMessage(ChatColor.GRAY + "Location: " + ChatColor.WHITE + camera.getX() + ", " + camera.getY() + ", "
                + camera.getZ());
        sender.sendMessage(
                ChatColor.GRAY + "Yaw/Pitch: " + ChatColor.WHITE + camera.getYaw() + " / " + camera.getPitch());
        sender.sendMessage(ChatColor.GRAY + "Attraction: " + ChatColor.WHITE
                + (camera.getAttractionGroupId() == null ? "none" : camera.getAttractionGroupId()));
        sender.sendMessage(ChatColor.GRAY + "Enabled: " + ChatColor.WHITE + camera.isEnabled());
        sender.sendMessage(ChatColor.GRAY + "Status: " + ChatColor.WHITE + status.name());
        return true;
    }

    private boolean handleTeleport(CommandSender sender, String[] args) {
        if (!sender.hasPermission("rideoperate.camera.teleport")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to teleport to cameras.");
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by a player.");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /rpcamera teleport <name>");
            return true;
        }

        if (!plugin.getCameraSystem().getCameraManager().teleportPlayerToCamera(player, join(args, 1))) {
            sender.sendMessage(ChatColor.RED + "Camera '" + join(args, 1) + "' does not exist.");
            return true;
        }

        sender.sendMessage(ChatColor.GREEN + "Teleported to camera.");
        return true;
    }

    private boolean handleMoveHere(CommandSender sender, String[] args) {
        if (!sender.hasPermission("rideoperate.camera.movehere")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to move cameras.");
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by a player.");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /rpcamera movehere <name>");
            return true;
        }

        if (!plugin.getCameraSystem().getCameraManager().moveCameraHere(join(args, 1), player.getLocation())) {
            sender.sendMessage(ChatColor.RED + "Camera '" + join(args, 1) + "' does not exist.");
            return true;
        }

        sender.sendMessage(ChatColor.GREEN + "Camera moved to your current location.");
        return true;
    }

    private boolean handleEnable(CommandSender sender, String[] args, boolean enabled) {
        String permission = enabled ? "rideoperate.camera.enable" : "rideoperate.camera.disable";
        if (!sender.hasPermission(permission)) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to do that.");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(
                    ChatColor.RED + (enabled ? "Usage: /rpcamera enable <name>" : "Usage: /rpcamera disable <name>"));
            return true;
        }

        if (!plugin.getCameraSystem().getCameraManager().setEnabled(join(args, 1), enabled)) {
            sender.sendMessage(ChatColor.RED + "Camera '" + join(args, 1) + "' does not exist.");
            return true;
        }

        sender.sendMessage(enabled ? ChatColor.GREEN + "Camera enabled." : ChatColor.YELLOW + "Camera disabled.");
        return true;
    }

    private boolean handleView(CommandSender sender, String[] args) {
        if (!sender.hasPermission("rideoperate.camera.view")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to view cameras.");
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by a player.");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /rpcamera view <name>");
            return true;
        }

        plugin.getCameraSystem().getCameraManager().viewCamera(player, join(args, 1));
        return true;
    }

    private boolean handleExit(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by a player.");
            return true;
        }

        plugin.getCameraSystem().getCameraManager().exitView(player);
        return true;
    }

    private boolean handleNextPrevious(CommandSender sender, boolean next) {
        if (!sender.hasPermission(next ? "rideoperate.camera.next" : "rideoperate.camera.previous")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to switch cameras.");
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by a player.");
            return true;
        }

        boolean success = next ? plugin.getCameraSystem().getCameraManager().nextCamera(player)
                : plugin.getCameraSystem().getCameraManager().previousCamera(player);
        if (!success) {
            sender.sendMessage(ChatColor.RED + "You are not currently viewing a camera.");
        }
        return true;
    }

    private boolean handleNightVision(CommandSender sender) {
        if (!sender.hasPermission("rideoperate.camera.nightvision")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to use night vision.");
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by a player.");
            return true;
        }

        plugin.getCameraSystem().getCameraManager().toggleNightVision(player);
        return true;
    }

    private boolean handleGroup(CommandSender sender, String[] args) {
        if (!sender.hasPermission("rideoperate.camera.group")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to link cameras to attractions.");
            return true;
        }

        if (args.length < 3) {
            sender.sendMessage(ChatColor.RED + "Usage: /rpcamera group <camera> <attraction>");
            return true;
        }

        ParsedPair parsed = parsePair(args, 1);
        if (parsed == null) {
            sender.sendMessage(ChatColor.RED + "Camera or attraction group not found.");
            return true;
        }

        if (!plugin.getCameraSystem().getAttractionGroupManager().addCamera(parsed.attraction(), parsed.camera())) {
            sender.sendMessage(ChatColor.RED + "Camera or attraction group not found.");
            return true;
        }

        sender.sendMessage(ChatColor.GREEN + "Camera linked to attraction group.");
        return true;
    }

    private boolean handleGui(CommandSender sender, String[] args) {
        if (!sender.hasPermission("rideoperate.camera.view")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to open the camera GUI.");
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by a player.");
            return true;
        }

        if (args.length == 1 || args[0].equalsIgnoreCase("gui")) {
            plugin.getCameraSystem().getGuiService().openAttractionMenu(player);
            return true;
        }

        String attraction = join(args, 1);
        plugin.getCameraSystem().getGuiService().openCameraMenu(player, attraction, null);
        return true;
    }

    private boolean handleDebug(CommandSender sender) {
        if (!sender.hasPermission("rideoperate.camera.debug")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to use debug mode.");
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by a player.");
            return true;
        }

        CameraSystem system = plugin.getCameraSystem();
        int shown = 0;
        for (Camera camera : system.getCameraManager().listSortedCameras()) {
            Location location = camera.toLocation();
            if (location == null) {
                continue;
            }

            World world = location.getWorld();
            if (world == null) {
                continue;
            }

            world.spawnParticle(Particle.END_ROD, location.clone().add(0.5, 0.5, 0.5), 8, 0.15, 0.15, 0.15, 0.01);
            shown++;
        }

        player.sendMessage(ChatColor.YELLOW + "Highlighted " + shown + " cameras with particles.");
        return true;
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage(ChatColor.GRAY
                + "Usage: /rpcamera <create|delete|rename|list|info|teleport|movehere|enable|disable|view|exit|next|previous|nightvision|group|panel|gui>");
    }

    private List<String> filter(String prefix, List<String> values) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        return values.stream()
                .filter(value -> value.toLowerCase(Locale.ROOT).startsWith(lower))
                .collect(Collectors.toList());
    }

    private String join(String[] args, int startIndex) {
        return String.join(" ", Arrays.copyOfRange(args, startIndex, args.length));
    }

    private ParsedName parseNameAndOptionalAttraction(String[] args, int startIndex) {
        if (args.length <= startIndex) {
            return new ParsedName("", null);
        }

        for (int split = args.length - 1; split > startIndex; split--) {
            String attractionCandidate = join(args, split);
            AttractionGroup group = plugin.getCameraSystem().getAttractionGroupManager().getGroup(attractionCandidate);
            if (group != null) {
                return new ParsedName(join(args, startIndex, split), group.getId());
            }
        }

        return new ParsedName(join(args, startIndex), null);
    }

    private ParsedPair parsePair(String[] args, int startIndex) {
        for (int split = args.length - 1; split > startIndex; split--) {
            String attractionCandidate = join(args, split);
            AttractionGroup group = plugin.getCameraSystem().getAttractionGroupManager().getGroup(attractionCandidate);
            if (group != null) {
                String cameraName = join(args, startIndex, split);
                Camera camera = plugin.getCameraSystem().getCameraManager().getCamera(cameraName);
                if (camera != null) {
                    return new ParsedPair(camera.getId(), group.getId());
                }
            }
        }

        if (args.length > startIndex + 1) {
            String cameraName = args[startIndex];
            String attractionName = join(args, startIndex + 1);
            Camera camera = plugin.getCameraSystem().getCameraManager().getCamera(cameraName);
            AttractionGroup group = plugin.getCameraSystem().getAttractionGroupManager().getGroup(attractionName);
            if (camera != null && group != null) {
                return new ParsedPair(camera.getId(), group.getId());
            }
        }

        return null;
    }

    private String join(String[] args, int startIndex, int endExclusive) {
        return String.join(" ", Arrays.copyOfRange(args, startIndex, endExclusive));
    }

    private record ParsedName(String name, String attraction) {
    }

    private record ParsedPair(String camera, String attraction) {
    }
}
