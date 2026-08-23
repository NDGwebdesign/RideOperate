# RideOperate Plugin

RideOperate is a powerful Minecraft plugin designed for theme park and attraction servers. It allows server operators to create interactive control panels for managing rides and attractions through both in-game interfaces and a Windows application.

## Features

- Create custom control panels with interactive buttons
- Spawn 3D world panel models from a panel spawner sign item
- Remove spawned 3D panel models by panel name
- Hover detection that shows button names in the action bar
- Add commands to panel buttons
- Attraction-based camera system with persistent storage
- Multiple cameras per attraction group
- In-game camera view, switching, night vision, and exit controls
- GUI-based camera and attraction management
- Prepared integration points for the existing Windows application / API
- Windows application integration
- Permission-based access control
- API support for external applications

New / Improved Features (not in older releases)

- Panel spawner sign: The `/spawnpanel <panel>` command now gives a special "Panel Spawner" sign that you can place to spawn the world panel model at the placed location. Signs are annotated with persistent data so they spawn the correct panel.
- World panel models: Panels are spawned using BlockDisplay entities and a Blockbench-style model composed of several parts. Use `/spawnpanel` or the panel spawner sign to create the 3D model in the world. Use `/deletepanelmodel <panel>` to remove spawned models.
- Panel spawner item and inventory handling: If a player's inventory is full when receiving a spawner sign from `/spawnpanel`, the sign is dropped near the player and ownership is set so the player can pick it up safely.
- Attraction groups: Cameras are no longer standalone CCTV objects. Each camera belongs to one attraction group, so RideOperate can treat cameras as part of a ride instead of a generic camera list.
- Camera persistence: Camera and attraction data is stored in `cameras.yml` and survives restarts.
- Camera controls: `/rpcamera view`, `/rpcamera next`, `/rpcamera previous`, `/rpcamera exit`, and `/rpcamera nightvision` provide a practical operator workflow.
- Management commands: `/rpcameragroup create|delete|rename|list|info|cameras|gui` and `/rpcamera create|delete|rename|list|info|teleport|movehere|enable|disable|view|exit|next|previous|nightvision|group|panel|gui|debug`.

## Requirements

- Minecraft Server version 1.20+
- Java 17 or higher

## Installation

1. Download the latest version of RideOperate.jar
2. Place the jar file in your server's `plugins` folder
3. Restart your server
4. Configure the plugin using the config.yml file

## Commands

### Main Command
- `/rp` - Main command for RideOperate (alias: `/rideoperate`)

### Panel Management
- `/createpanel` - Create a new control panel
- `/deletepanel` - Delete an existing panel
- `/panel` - Open a specific panel
- `/panels` - View all available panels
- `/spawnpanel <panel>` - Get a panel spawner sign item; place it to spawn the world panel model
- `/deletepanelmodel <panel>` - Delete all spawned world panel entities for a panel name
- `/rpaddbutton <panelname> <buttonname> <material>` - Add a new button to a panel
- `/rpdeletebutton <panelName> <buttonName>` - Delete a button from a panel
- `/rpchangeitem <panelName> <itemName> <item>` - Change the item of a panel button
- `/rpsetlore <panelName> <itemName> <lore>` - Set the lore (description) of a panel item

### Command Management
- `/rpaddcommand <panelName> <itemName> <command>` - Add a command to a panel item

### Camera & Attraction Management
- `/rpcameragroup create <name>` - Create a new camera group
- `/rpcameragroup delete <name>` - Delete a camera group
- `/rpcameragroup rename <name> <newName>` - Rename a camera group
- `/rpcameragroup list` - List all camera groups
- `/rpcameragroup info <name>` - Show camera group details
- `/rpcameragroup cameras <name>` - Show cameras inside a camera group
- `/rpcameragroup gui` - Open the camera group management GUI
- `/rpcamera create <name> [attraction]` - Create a camera at your current location and optionally link it to an attraction group
- `/rpcamera delete <name>` - Delete a camera
- `/rpcamera rename <name> <newName>` - Rename a camera
- `/rpcamera list` - List all cameras
- `/rpcamera info <name>` - Show camera details and status
- `/rpcamera teleport <name>` - Teleport to a camera location
- `/rpcamera movehere <name>` - Move a camera to your current location
- `/rpcamera enable <name>` - Enable a camera
- `/rpcamera disable <name>` - Disable a camera
- `/rpcamera view <name>` - Enter camera view mode
- `/rpcamera exit` - Exit camera view mode
- `/rpcamera next` - Switch to the next camera in the attraction group
- `/rpcamera previous` - Switch to the previous camera in the attraction group
- `/rpcamera nightvision` - Toggle night vision while viewing a camera
- `/rpcamera group <camera> <attraction>` - Link an existing camera to an attraction group
- `/rpcamera panel [attraction]` - Open the camera GUI, optionally preselecting an attraction group
- `/rpcamera gui` - Open the attraction selector GUI
- `/rpcamera debug` - Show temporary camera markers for administrators

### System Commands
- `/rpreload` - Reload the plugin configuration
- `/rphelp` - View all available commands
- `/rpinfo` - Display plugin information
- `/genapikey` - Generate a new API key for external applications

## Permissions

### General Permissions
- `rideoperate.*` - Grants access to all RideOperate commands
- `rideoperate.main` - Access to the main /rp command (default: true)
- `rideoperate.help` - Access to help command (default: true)
- `rideoperate.info` - Access to plugin information (default: true)
- `rideoperate.panels` - Access to view all panels (default: true)
- `rideoperate.openpanel` - Permission to open panels (default: true)

### Administrative Permissions
- `rideoperate.createpanel` - Permission to create panels (default: op)
- `rideoperate.deletepanel` - Permission to delete panels (default: op)
- `rideoperate.reload` - Permission to reload the plugin (default: op)
- `rideoperate.spawnpanel` - Permission to use `/spawnpanel` (default: op)
- `rideoperate.deletepanelmodel` - Permission to use `/deletepanelmodel` (default: op)
- `rideoperate.execute.*` - Permission to use all world panel buttons
- `rideoperate.camera.*` - Grants access to all camera commands
- `rideoperate.attraction.*` - Grants access to all attraction-group commands
- `rideoperate.camera.view.disabled` - Allows viewing disabled cameras
- `rideoperate.camera.debug` - Allows debug markers for camera placement

### Camera Runtime Controls
- `rideoperate.camera.view` - View a camera
- `rideoperate.camera.create` - Create a camera
- `rideoperate.camera.delete` - Delete a camera
- `rideoperate.camera.rename` - Rename a camera
- `rideoperate.camera.teleport` - Teleport to a camera
- `rideoperate.camera.movehere` - Move a camera to your location
- `rideoperate.camera.enable` - Enable a camera
- `rideoperate.camera.disable` - Disable a camera
- `rideoperate.camera.next` - Switch to the next camera in the attraction group
- `rideoperate.camera.previous` - Switch to the previous camera in the attraction group
- `rideoperate.camera.nightvision` - Toggle night vision in camera view
- `rideoperate.camera.group` - Link a camera to an attraction group

### Attraction Runtime Controls
- `rideoperate.attraction.create` - Create an attraction group
- `rideoperate.attraction.delete` - Delete an attraction group
- `rideoperate.attraction.rename` - Rename an attraction group
- `rideoperate.attraction.info` - View attraction group information
- `rideoperate.attraction.list` - List attraction groups
- `rideoperate.attraction.gui` - Open the attraction GUI

## Storage

Camera data is stored in `cameras.yml` inside the plugin data folder.

The file contains two top-level sections:

- `cameras` - camera definitions with world, coordinates, facing direction, attraction group ID, and enabled state
- `attractions` - attraction group definitions with display name and ordered camera IDs

The storage layer uses atomic writes where possible so a failed save is less likely to corrupt the whole file.

## Camera Workflow

Operators can manage cameras in three ways:

1. In game with `/rpcamera` and `/rpcameragroup`
2. Via the camera and attraction GUIs
3. Through RideOperate panel integration, which can be extended later to open the camera UI from ride control panels

When a player enters camera view:

- The original location and orientation are stored
- Movement is blocked while preserving normal exit flow
- Sneak exits the camera view
- Left and right click switch to the next or previous camera in the same attraction group
- Night vision can be toggled while viewing

## API Readiness

The current camera architecture is structured so the existing Windows application / TCP API can be extended later with endpoints such as:

- `GET /cameras`
- `GET /cameras/{id}`
- `GET /attractions`
- `GET /attractions/{id}/cameras`

The internal managers and storage classes are separated so API exposure can be added without rewriting the camera model.

## External Application Integration

RideOperate supports integration with a Windows application for remote control. The application can be found at [RideOperateApp](https://github.com/dafrijder/RideOperateApp).

### API Configuration
1. Generate an API key using `/genapikey`
2. Configure the API port in config.yml (default: 5555)
3. Use the generated API key to connect the Windows application

## Support

For issues, feature requests, or questions:
1. Create an issue on the GitHub repository
2. Contact the plugin authors: FriendsparkMC, NDG-Webdesign

## Version Information

- Current Version: 2.1.1
- API Version: 1.20
- Authors: FriendsparkMC, NDG-Webdesign
