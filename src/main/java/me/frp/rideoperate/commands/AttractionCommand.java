package me.frp.rideoperate.commands;

import me.frp.rideoperate.RideOperate;
import me.frp.rideoperate.camera.AttractionGroup;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

public class AttractionCommand implements CommandExecutor, TabCompleter {

    private final RideOperate plugin;

    public AttractionCommand(RideOperate plugin) {
        this.plugin = plugin;
        if (plugin.getCommand("rpcameragroup") != null) {
            plugin.getCommand("rpcameragroup").setExecutor(this);
            plugin.getCommand("rpcameragroup").setTabCompleter(this);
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
            case "cameras" -> {
                return handleCameras(sender, args);
            }
            case "gui" -> {
                return handleGui(sender);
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
            return filter(args[0], List.of("create", "delete", "rename", "list", "info", "cameras", "gui"));
        }

        if (args.length == 2
                && List.of("delete", "rename", "info", "cameras").contains(args[0].toLowerCase(Locale.ROOT))) {
            return filter(args[1], plugin.getCameraSystem().getAttractionGroupManager().getGroupIds());
        }

        return List.of();
    }

    private boolean handleCreate(CommandSender sender, String[] args) {
        if (!sender.hasPermission("rideoperate.attraction.create")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to create attraction groups.");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /rpcameragroup create <name>");
            return true;
        }

        String name = join(args, 1);
        AttractionGroup group = plugin.getCameraSystem().getAttractionGroupManager().createGroup(name);
        if (group == null) {
            sender.sendMessage(ChatColor.RED + "Attraction '" + name + "' already exists.");
            return true;
        }

        sender.sendMessage(ChatColor.GREEN + "Attraction group created: " + group.getDisplayName());
        sender.sendMessage(ChatColor.GRAY + "ID: " + ChatColor.WHITE + group.getId());
        return true;
    }

    private boolean handleDelete(CommandSender sender, String[] args) {
        if (!sender.hasPermission("rideoperate.attraction.delete")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to delete attraction groups.");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /rpcameragroup delete <name>");
            return true;
        }

        if (!plugin.getCameraSystem().getAttractionGroupManager().deleteGroup(join(args, 1))) {
            sender.sendMessage(ChatColor.RED + "Attraction '" + join(args, 1) + "' does not exist.");
            return true;
        }

        sender.sendMessage(ChatColor.GREEN + "Attraction group deleted.");
        return true;
    }

    private boolean handleRename(CommandSender sender, String[] args) {
        if (!sender.hasPermission("rideoperate.attraction.rename")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to rename attraction groups.");
            return true;
        }

        if (args.length < 3) {
            sender.sendMessage(ChatColor.RED + "Usage: /rpcameragroup rename <name> <newName>");
            return true;
        }

        String name = args[1];
        String newName = join(args, 2);
        if (!plugin.getCameraSystem().getAttractionGroupManager().renameGroup(name, newName)) {
            sender.sendMessage(ChatColor.RED + "Attraction '" + name + "' does not exist.");
            return true;
        }

        sender.sendMessage(ChatColor.GREEN + "Attraction renamed to '" + newName + "'.");
        return true;
    }

    private boolean handleList(CommandSender sender) {
        if (!sender.hasPermission("rideoperate.attraction.list")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to list attraction groups.");
            return true;
        }

        List<AttractionGroup> groups = plugin.getCameraSystem().getAttractionGroupManager().listSortedGroups();
        if (groups.isEmpty()) {
            sender.sendMessage(ChatColor.YELLOW + "No attraction groups have been created yet.");
            return true;
        }

        sender.sendMessage(ChatColor.AQUA + "Ride Operate Attractions:");
        for (AttractionGroup group : groups) {
            sender.sendMessage(ChatColor.GRAY + "- " + ChatColor.WHITE + group.getDisplayName() + ChatColor.DARK_GRAY
                    + " (" + group.getCameraIds().size() + " cameras)");
        }
        return true;
    }

    private boolean handleInfo(CommandSender sender, String[] args) {
        if (!sender.hasPermission("rideoperate.attraction.info")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to view attraction information.");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /rpcameragroup info <name>");
            return true;
        }

        AttractionGroup group = plugin.getCameraSystem().getAttractionGroupManager().getGroup(join(args, 1));
        if (group == null) {
            sender.sendMessage(ChatColor.RED + "Attraction '" + join(args, 1) + "' does not exist.");
            return true;
        }

        sender.sendMessage(ChatColor.AQUA + "Attraction Information");
        sender.sendMessage(ChatColor.GRAY + "Name: " + ChatColor.WHITE + group.getDisplayName());
        sender.sendMessage(ChatColor.GRAY + "ID: " + ChatColor.WHITE + group.getId());
        sender.sendMessage(ChatColor.GRAY + "Camera Count: " + ChatColor.WHITE + group.getCameraIds().size());
        sender.sendMessage(ChatColor.GRAY + "Cameras: " + ChatColor.WHITE + String.join(", ", group.getCameraIds()));
        return true;
    }

    private boolean handleCameras(CommandSender sender, String[] args) {
        if (!sender.hasPermission("rideoperate.attraction.info")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to view attraction cameras.");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + "Usage: /rpcameragroup cameras <name>");
            return true;
        }

        AttractionGroup group = plugin.getCameraSystem().getAttractionGroupManager().getGroup(join(args, 1));
        if (group == null) {
            sender.sendMessage(ChatColor.RED + "Attraction '" + join(args, 1) + "' does not exist.");
            return true;
        }

        if (group.getCameraIds().isEmpty()) {
            sender.sendMessage(ChatColor.YELLOW + "This attraction has no cameras.");
            return true;
        }

        sender.sendMessage(ChatColor.AQUA + "Cameras for " + group.getDisplayName() + ":");
        for (String cameraId : group.getCameraIds()) {
            sender.sendMessage(ChatColor.GRAY + "- " + ChatColor.WHITE + cameraId);
        }
        return true;
    }

    private boolean handleGui(CommandSender sender) {
        if (!sender.hasPermission("rideoperate.attraction.gui")) {
            sender.sendMessage(ChatColor.RED + "You don't have permission to open the attraction GUI.");
            return true;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by a player.");
            return true;
        }

        plugin.getCameraSystem().getGuiService().openAttractionMenu(player);
        return true;
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage(ChatColor.GRAY + "Usage: /rpcameragroup <create|delete|rename|list|info|cameras|gui>");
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
}
