package com.kaleblangley.ring_of_the_hundred_curses.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** 服务端把「玩家已经触发过哪些诅咒」同步给客户端，用于悬停提示的颜色区分。 */
public final class CurseProgressPacket {
    private static final int MAX_CURSES = 256;

    private final List<String> triggered;

    public CurseProgressPacket(List<String> triggered) {
        this.triggered = List.copyOf(triggered);
    }

    public List<String> triggered() {
        return triggered;
    }

    public static void encode(CurseProgressPacket packet, FriendlyByteBuf buffer) {
        buffer.writeVarInt(packet.triggered.size());
        for (String curseId : packet.triggered) {
            buffer.writeUtf(curseId, 64);
        }
    }

    public static CurseProgressPacket decode(FriendlyByteBuf buffer) {
        int size = Math.min(buffer.readVarInt(), MAX_CURSES);
        List<String> triggered = new ArrayList<>(size);
        for (int index = 0; index < size; index++) {
            triggered.add(buffer.readUtf(64));
        }
        return new CurseProgressPacket(triggered);
    }

    public static void handle(CurseProgressPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT,
                () -> () -> com.kaleblangley.ring_of_the_hundred_curses.client.advancement.CurseAdvancementClient
                        .receiveTriggered(packet.triggered)
        ));
        context.setPacketHandled(true);
    }
}
