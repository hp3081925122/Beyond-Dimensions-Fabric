package com.wintercogs.beyonddimensions.api.event.dimensionnet;

import com.wintercogs.beyonddimensions.api.dimensionnet.DimensionsNet;
import com.wintercogs.beyonddimensions.api.dimensionnet.data.NetDataType;
import com.wintercogs.beyonddimensions.api.storage.key.KeyAmount;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

import java.util.*;
import java.util.function.Consumer;

/**
 * 维度网络相关事件（Fabric Event 实现，完整保留 v0.8.11 挂接数据字段与全部事件结构）。
 */
public abstract class DimensionsNetEvent
{
    public static final Event<Consumer<Created>> CREATED = EventFactory.createArrayBacked(
            Consumer.class, listeners -> event -> {
                for (Consumer<Created> l : listeners) l.accept(event);
            });

    public static final Event<Consumer<Destroyed>> DESTROYED = EventFactory.createArrayBacked(
            Consumer.class, listeners -> event -> {
                for (Consumer<Destroyed> l : listeners) l.accept(event);
            });

    public static final Event<Consumer<OwnerChanged>> OWNER_CHANGED = EventFactory.createArrayBacked(
            Consumer.class, listeners -> event -> {
                for (Consumer<OwnerChanged> l : listeners) l.accept(event);
            });

    public static final Event<Consumer<MemberChanged>> MEMBER_CHANGED = EventFactory.createArrayBacked(
            Consumer.class, listeners -> event -> {
                for (Consumer<MemberChanged> l : listeners) l.accept(event);
            });

    private final DimensionsNet net;

    public DimensionsNetEvent(DimensionsNet net)
    {
        this.net = net;
    }

    public DimensionsNet getNet()
    {
        return net;
    }

    public static class Created extends DimensionsNetEvent
    {
        public Created(DimensionsNet net)
        {
            super(net);
        }
    }

    public static class Destroyed
    {
        private final int destroyedId;
        private final String netName;
        private final List<KeyAmount> destroyedStorage;
        private final UUID owner;
        private final Set<UUID> managers;
        private final Set<UUID> members;
        private final Map<NetDataType<?>, Object> data;

        public Destroyed(int destroyedId, String netName, List<KeyAmount> destroyedStorage, UUID owner, Set<UUID> managers, Set<UUID> members)
        {
            this(destroyedId, netName, destroyedStorage, owner, managers, members, Map.of());
        }

        public Destroyed(int destroyedId, String netName, List<KeyAmount> destroyedStorage, UUID owner, Set<UUID> managers, Set<UUID> members,
                         Map<NetDataType<?>, Object> data)
        {
            this.destroyedId = destroyedId;
            this.netName = netName;
            this.destroyedStorage = destroyedStorage;
            this.owner = owner;
            this.managers = managers;
            this.members = members;
            this.data = data;
        }

        @SuppressWarnings("unchecked")
        public <T> Optional<T> getData(NetDataType<T> type)
        {
            return Optional.ofNullable((T) data.get(type));
        }

        public int getDestroyedId() { return destroyedId; }
        public String getNetName() { return netName; }
        public List<KeyAmount> getDestroyedStorage() { return destroyedStorage; }
        public UUID getOwner() { return owner; }
        public Set<UUID> getManagers() { return managers; }
        public Set<UUID> getMembers() { return members; }
    }

    public static class OwnerChanged extends DimensionsNetEvent
    {
        private final UUID beforeOwner;
        private final UUID afterOwner;

        public OwnerChanged(DimensionsNet net, UUID beforeOwner, UUID afterOwner)
        {
            super(net);
            this.beforeOwner = beforeOwner;
            this.afterOwner = afterOwner;
        }

        public UUID getBeforeOwner() { return beforeOwner; }
        public UUID getAfterOwner() { return afterOwner; }
    }

    public enum MemberChangeState
    {
        JOINED_AS_MEMBER,
        JOINED_AS_MANAGER,
        LEFT_AS_MEMBER,
        LEFT_AS_MANAGER,
        KICKED_AS_MEMBER,
        KICKED_AS_MANAGER,
        PROMOTED_TO_MANAGER,
        DEMOTED_TO_MEMBER,
    }

    public static class MemberChanged extends DimensionsNetEvent
    {
        private final UUID changedPlayer;
        private final MemberChangeState changeState;

        public MemberChanged(DimensionsNet net, UUID changedPlayer, MemberChangeState changeState)
        {
            super(net);
            this.changedPlayer = changedPlayer;
            this.changeState = changeState;
        }

        public UUID getChangedPlayer() { return changedPlayer; }
        public MemberChangeState getChangeState() { return changeState; }
    }
}
