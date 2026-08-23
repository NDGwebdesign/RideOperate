# Spigot

[CENTER][SIZE=6][B]RideOperate[/B][/SIZE]
[SIZE=4]Professional ride operations for Minecraft theme parks[/SIZE][/CENTER]

Turn your Minecraft server into a fully operated theme park. RideOperate lets your team build interactive ride-control panels, place 3D panels in the world, and manage attraction cameras from an in-game workflow.

[B]Features[/B]
[LIST]
[*]Create inventory control panels with custom buttons, items, lore and commands.
[*]Spawn persistent 3D world-panel models with a Panel Spawner sign.
[*]Show button names in the action bar while looking at a world panel.
[*]Open panels through [ICODE][rppanel][/ICODE] signs.
[*]Group multiple cameras by attraction and manage them in-game.
[*]View, switch, exit and use night vision in camera view.
[*]Manage cameras and attractions using commands or GUIs.
[*]Keep camera locations, direction, status and group membership in [ICODE]cameras.yml[/ICODE].
[*]Configure API key and port settings for external-application integration.
[*]Delegate access through granular permissions.
[/LIST]

[B]Requirements[/B]
[LIST]
[*]Paper 1.20.4 or a compatible 1.20+ server
[*]Java 17 or newer
[*][URL='https://www.spigotmc.org/resources/protocollib.1997/']ProtocolLib[/URL] (required)
[/LIST]

[B]Installation[/B]
[LIST=1]
[*]Install ProtocolLib.
[*]Place [ICODE]RideOperate.jar[/ICODE] in the server [ICODE]plugins[/ICODE] folder.
[*]Restart the server and configure [ICODE]plugins/RideOperate/config.yml[/ICODE] if needed.
[/LIST]

[B]Quick start[/B]
[LIST=1]
[*]Create a panel: [ICODE]/createpanel[/ICODE]
[*]Add a button: [ICODE]/rpaddbutton <panel> <button> <material>[/ICODE]
[*]Assign its action: [ICODE]/rpaddcommand <panel> <button> <command>[/ICODE]
[*]Run [ICODE]/spawnpanel <panel>[/ICODE] and place the received Panel Spawner sign to create its 3D model.
[/LIST]

[B]Panel access signs[/B]
[CODE]
Line 1: [rppanel]
Line 2: <panel name>
[/CODE]

[B]Commands[/B]

[SPOILER="Panel management"]
[LIST]
[*][ICODE]/rp[/ICODE] - Main command (alias: [ICODE]/rideoperate[/ICODE])
[*][ICODE]/createpanel[/ICODE], [ICODE]/deletepanel[/ICODE], [ICODE]/panel[/ICODE], [ICODE]/panels[/ICODE]
[*][ICODE]/rpaddbutton <panel> <button> <material>[/ICODE]
[*][ICODE]/rpdeletebutton <panel> <button>[/ICODE]
[*][ICODE]/rpchangeitem <panel> <button> <material>[/ICODE]
[*][ICODE]/rpsetlore <panel> <button> <lore>[/ICODE]
[*][ICODE]/rpaddcommand <panel> <button> <command>[/ICODE]
[*][ICODE]/spawnpanel <panel>[/ICODE], [ICODE]/deletepanelmodel <panel>[/ICODE]
[/LIST]
[/SPOILER]

[SPOILER="Cameras and attractions"]
[LIST]
[*][ICODE]/rpcameragroup create|delete|rename|list|info|cameras|gui[/ICODE]
[*][ICODE]/rpcamera create <name> [attraction][/ICODE]
[*][ICODE]/rpcamera delete|rename|list|info|teleport|movehere|enable|disable[/ICODE]
[*][ICODE]/rpcamera view <name>[/ICODE], [ICODE]exit[/ICODE], [ICODE]next[/ICODE], [ICODE]previous[/ICODE], [ICODE]nightvision[/ICODE]
[*][ICODE]/rpcamera group <camera> <attraction>[/ICODE]
[*][ICODE]/rpcamera panel [attraction][/ICODE], [ICODE]gui[/ICODE], [ICODE]debug[/ICODE]
[*][ICODE]/rpviewcam <camera>[/ICODE] - Legacy camera-map viewer
[/LIST]
[/SPOILER]

[SPOILER="System"]
[LIST]
[*][ICODE]/rphelp[/ICODE], [ICODE]/rpinfo[/ICODE], [ICODE]/rpreload[/ICODE]
[*][ICODE]/genapikey[/ICODE] - Generate an external-application API key
[*][ICODE]/panellink[/ICODE] - Get the configured web-panel link
[/LIST]
[/SPOILER]

[B]Permissions[/B]

[LIST]
[*][ICODE]rideoperate.*[/ICODE] - All registered permissions
[*][ICODE]rideoperate.main[/ICODE], [ICODE]rideoperate.help[/ICODE], [ICODE]rideoperate.info[/ICODE], [ICODE]rideoperate.panels[/ICODE], [ICODE]rideoperate.openpanel[/ICODE]
[*][ICODE]rideoperate.createpanel[/ICODE], [ICODE]rideoperate.deletepanel[/ICODE], [ICODE]rideoperate.reload[/ICODE], [ICODE]rideoperate.spawnpanel[/ICODE], [ICODE]rideoperate.deletepanelmodel[/ICODE]
[*][ICODE]rideoperate.addbutton[/ICODE], [ICODE]rideoperate.deletebutton[/ICODE], [ICODE]rideoperate.changeitem[/ICODE], [ICODE]rideoperate.setlore[/ICODE], [ICODE]rideoperate.addcommand[/ICODE]
[*][ICODE]rideoperate.execute.*[/ICODE] - Use all world-panel buttons
[*][ICODE]rideoperate.camera.*[/ICODE] - All camera permissions; includes [ICODE]view[/ICODE], [ICODE]create[/ICODE], [ICODE]delete[/ICODE], [ICODE]rename[/ICODE], [ICODE]teleport[/ICODE], [ICODE]movehere[/ICODE], [ICODE]enable[/ICODE], [ICODE]disable[/ICODE], [ICODE]next[/ICODE], [ICODE]previous[/ICODE], [ICODE]nightvision[/ICODE], [ICODE]group[/ICODE], [ICODE]view.disabled[/ICODE] and [ICODE]debug[/ICODE]
[*][ICODE]rideoperate.attraction.*[/ICODE] - All attraction permissions; includes [ICODE]create[/ICODE], [ICODE]delete[/ICODE], [ICODE]rename[/ICODE], [ICODE]info[/ICODE], [ICODE]list[/ICODE] and [ICODE]gui[/ICODE]
[/LIST]

Viewing permissions are generally available by default; creation, deletion and configuration permissions default to operators.

Created by FriendsparkMC & NDG-Webdesign.

# Modrinth

# RideOperate

### Professional ride operations for Minecraft theme parks

Build interactive control panels, place 3D operator panels in your park, and manage ride cameras from inside Minecraft. RideOperate is designed for theme-park and attraction servers that want a practical operator workflow without leaving the game.

## Features

- Create inventory control panels with custom buttons, materials, lore and commands.
- Spawn persistent 3D world-panel models using a Panel Spawner sign.
- Use `[rppanel]` signs for quick panel access.
- See button names in the action bar while looking at a world panel.
- Group multiple cameras by attraction.
- View cameras in game, switch cameras, exit safely and toggle night vision.
- Manage cameras and attractions through commands and GUIs.
- Save camera locations, direction, status and attraction membership in `cameras.yml`.
- Configure API key and port settings for external applications.
- Delegate staff access with permissions.

## Requirements

- Paper 1.20.4 or compatible 1.20+
- Java 17+
- [ProtocolLib](https://www.spigotmc.org/resources/protocollib.1997/) (required)

## Install and get started

1. Install ProtocolLib and place `RideOperate.jar` in the server's `plugins` folder.
2. Restart the server and adjust `plugins/RideOperate/config.yml` if needed.
3. Run `/createpanel`.
4. Add a control: `/rpaddbutton <panel> <button> <material>`.
5. Assign its action: `/rpaddcommand <panel> <button> <command>`.
6. Run `/spawnpanel <panel>` and place the Panel Spawner sign to create the 3D panel.

Panel-access sign:

```text
Line 1: [rppanel]
Line 2: <panel name>
```

## Commands

<details>
<summary>Panel management</summary>

- `/rp` - Main command; alias: `/rideoperate`
- `/createpanel`, `/deletepanel`, `/panel`, `/panels`
- `/rpaddbutton <panel> <button> <material>`
- `/rpdeletebutton <panel> <button>`
- `/rpchangeitem <panel> <button> <material>`
- `/rpsetlore <panel> <button> <lore>`
- `/rpaddcommand <panel> <button> <command>`
- `/spawnpanel <panel>`, `/deletepanelmodel <panel>`

</details>

<details>
<summary>Cameras and attractions</summary>

- `/rpcameragroup create|delete|rename|list|info|cameras|gui`
- `/rpcamera create <name> [attraction]`
- `/rpcamera delete|rename|list|info|teleport|movehere|enable|disable`
- `/rpcamera view <name>`, `exit`, `next`, `previous`, `nightvision`
- `/rpcamera group <camera> <attraction>`
- `/rpcamera panel [attraction]`, `gui`, `debug`
- `/rpviewcam <camera>` - legacy camera-map viewer

</details>

<details>
<summary>System</summary>

- `/rphelp`, `/rpinfo`, `/rpreload`
- `/genapikey` - Generate an external-application API key
- `/panellink` - Get the configured web-panel link

</details>

## Permissions

`rideoperate.*` grants all registered permissions. Use `rideoperate.camera.*` for camera administration and `rideoperate.attraction.*` for attraction administration. Panel-specific permissions include `rideoperate.createpanel`, `rideoperate.deletepanel`, `rideoperate.addbutton`, `rideoperate.deletebutton`, `rideoperate.changeitem`, `rideoperate.setlore`, `rideoperate.addcommand`, `rideoperate.spawnpanel`, `rideoperate.deletepanelmodel` and `rideoperate.execute.*`.

Camera permissions: `rideoperate.camera.view`, `create`, `delete`, `rename`, `teleport`, `movehere`, `enable`, `disable`, `next`, `previous`, `nightvision`, `group`, `view.disabled` and `debug`.

Attraction permissions: `rideoperate.attraction.create`, `delete`, `rename`, `info`, `list` and `gui`.

Viewing permissions are generally available by default; management permissions default to operators.

## Storage and API settings

Camera and attraction data is stored in `plugins/RideOperate/cameras.yml`, so it survives restarts. Generate an API key with `/genapikey`; the port is configured in `config.yml` (default: `5555`).

Created by FriendsparkMC & NDG-Webdesign.

# Hangar (PaperMC)

# RideOperate

RideOperate brings a real theme-park operator workflow to Paper servers: build ride-control panels, place 3D panels in the world, and manage attraction camera systems in game.

## Features

- Configurable inventory panels with custom controls and commands.
- Persistent 3D world panels placed using Panel Spawner signs.
- `[rppanel]` signs for quick access and action-bar button labels.
- Attraction-based, persistent camera groups.
- In-game camera viewing, switching, exit controls and night vision.
- Camera and attraction management GUIs plus commands.
- Permission-based staff access and API key/port configuration.

## Compatibility

| Requirement | Version |
| --- | --- |
| Server | Paper 1.20.4 or compatible 1.20+ |
| Java | 17 or newer |
| Dependency | ProtocolLib (required) |

## Quick setup

1. Install ProtocolLib and RideOperate in the server's `plugins` folder, then restart.
2. Create a panel with `/createpanel`.
3. Add a button using `/rpaddbutton <panel> <button> <material>`.
4. Assign an action through `/rpaddcommand <panel> <button> <command>`.
5. Use `/spawnpanel <panel>` and place the received sign to create the 3D panel.

For an access sign, use:

```text
[rppanel]
<panel name>
```

## Commands

| Area | Commands |
| --- | --- |
| Panels | `/createpanel`, `/deletepanel`, `/panel`, `/panels`, `/rpaddbutton`, `/rpdeletebutton`, `/rpchangeitem`, `/rpsetlore`, `/rpaddcommand` |
| World panels | `/spawnpanel <panel>`, `/deletepanelmodel <panel>` |
| Attractions | `/rpcameragroup create`, `delete`, `rename`, `list`, `info`, `cameras`, `gui` |
| Cameras | `/rpcamera create`, `delete`, `rename`, `list`, `info`, `teleport`, `movehere`, `enable`, `disable`, `view`, `exit`, `next`, `previous`, `nightvision`, `group`, `panel`, `gui`, `debug` |
| System | `/rp`, `/rphelp`, `/rpinfo`, `/rpreload`, `/genapikey`, `/panellink` |

## Permissions and data

Use `rideoperate.*` for full access. For staff roles, use `rideoperate.camera.*` for camera administration, `rideoperate.attraction.*` for attraction management, and targeted panel permissions such as `rideoperate.addbutton`, `rideoperate.deletebutton`, `rideoperate.changeitem`, `rideoperate.setlore`, `rideoperate.addcommand`, `rideoperate.spawnpanel`, `rideoperate.deletepanelmodel` and `rideoperate.execute.*`.

Camera and attraction data is saved in `plugins/RideOperate/cameras.yml` and survives restarts. The API port defaults to `5555` and can be changed in `config.yml`.

Created by FriendsparkMC & NDG-Webdesign.
