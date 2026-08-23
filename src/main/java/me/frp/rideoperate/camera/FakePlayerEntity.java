package me.frp.rideoperate.camera;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketContainer;
import com.comphenix.protocol.wrappers.EnumWrappers;
import com.comphenix.protocol.wrappers.PlayerInfoData;
import com.comphenix.protocol.wrappers.WrappedChatComponent;
import com.comphenix.protocol.wrappers.WrappedGameProfile;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.lang.reflect.InvocationTargetException;
import java.util.Collections;
import java.util.EnumSet;
import java.util.UUID;
import java.util.logging.Level;

public class FakePlayerEntity {

    private final Player viewer;
    private final int entityId;
    private final UUID profileId = UUID.randomUUID();
    private final ProtocolManager protocolManager;
    private final WrappedGameProfile profile;

    public FakePlayerEntity(Player viewer) {
        this.viewer = viewer;
        this.entityId = -Math.abs(viewer.getEntityId());
        this.protocolManager = ProtocolLibrary.getProtocolManager();
        this.profile = createProfile(viewer);
    }

    public void spawn(Location cameraLocation) {
        if (cameraLocation == null || cameraLocation.getWorld() == null) {
            return;
        }

        try {
            sendPlayerInfo(EnumWrappers.PlayerInfoAction.ADD_PLAYER);
            sendSpawn(cameraLocation);
        } catch (Exception exception) {
            viewer.getServer().getLogger().log(Level.WARNING,
                    "Could not spawn the camera self-view entity for " + viewer.getName(), exception);
        }
    }

    public void remove() {
        try {
            PacketContainer destroy = protocolManager.createPacket(PacketType.Play.Server.ENTITY_DESTROY);
            destroy.getIntLists().write(0, Collections.singletonList(entityId));
            protocolManager.sendServerPacket(viewer, destroy);
            sendPlayerInfoRemove();
        } catch (Exception exception) {
            viewer.getServer().getLogger().log(Level.FINE,
                    "Could not remove the camera self-view entity for " + viewer.getName(), exception);
        }
    }

    private void sendSpawn(Location cameraLocation) throws InvocationTargetException {
        // Player spawn coordinates use the entity's feet position. Keep the fake operator
        // exactly where the real operator started the camera view.
        Location fakeLocation = cameraLocation.clone();

        PacketContainer spawn = protocolManager.createPacket(PacketType.Play.Server.SPAWN_ENTITY);
        spawn.getIntegers().write(0, entityId);
        spawn.getUUIDs().write(0, profileId);
        spawn.getEntityTypeModifier().write(0, EntityType.PLAYER);
        spawn.getDoubles().write(0, fakeLocation.getX());
        spawn.getDoubles().write(1, fakeLocation.getY());
        spawn.getDoubles().write(2, fakeLocation.getZ());
        spawn.getBytes().write(0, toAngle(fakeLocation.getPitch()));
        spawn.getBytes().write(1, toAngle(fakeLocation.getYaw()));
        spawn.getBytes().write(2, toAngle(fakeLocation.getYaw()));
        protocolManager.sendServerPacket(viewer, spawn);
    }

    private void sendPlayerInfo(EnumWrappers.PlayerInfoAction action) throws InvocationTargetException {
        PacketContainer playerInfo = protocolManager.createPacket(PacketType.Play.Server.PLAYER_INFO);
        playerInfo.getPlayerInfoActions().write(0, EnumSet.of(
                action,
                EnumWrappers.PlayerInfoAction.UPDATE_LISTED,
                EnumWrappers.PlayerInfoAction.UPDATE_GAME_MODE,
                EnumWrappers.PlayerInfoAction.UPDATE_LATENCY,
                EnumWrappers.PlayerInfoAction.UPDATE_DISPLAY_NAME));
        playerInfo.getPlayerInfoDataLists().write(1, Collections.singletonList(new PlayerInfoData(
                profileId,
                0,
                false,
                EnumWrappers.NativeGameMode.SURVIVAL,
                profile,
                WrappedChatComponent.fromText(viewer.getName()))));
        protocolManager.sendServerPacket(viewer, playerInfo);
    }

    private void sendPlayerInfoRemove() throws InvocationTargetException {
        PacketContainer playerInfoRemove = protocolManager.createPacket(PacketType.Play.Server.PLAYER_INFO_REMOVE);
        playerInfoRemove.getUUIDLists().write(0, Collections.singletonList(profileId));
        protocolManager.sendServerPacket(viewer, playerInfoRemove);
    }

    private WrappedGameProfile createProfile(Player player) {
        WrappedGameProfile source = WrappedGameProfile.fromPlayer(player);
        WrappedGameProfile copy = new WrappedGameProfile(profileId, player.getName());
        copy.getProperties().putAll(source.getProperties());
        return copy;
    }

    private byte toAngle(float angle) {
        return (byte) (angle * 256.0f / 360.0f);
    }
}
