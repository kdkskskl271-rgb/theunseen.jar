package com.unseen;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import java.util.function.Supplier;

public class Net {
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(TheUnseen.ID, "main"), () -> "1", "1"::equals, "1"::equals);

    /** action: 0 drain battery, 1 recording started, 2 recording finished */
    public record Msg(int action, String data) {}

    static void register() {
        CHANNEL.registerMessage(0, Msg.class,
                (m, b) -> { b.writeInt(m.action()); b.writeUtf(m.data()); },
                b -> new Msg(b.readInt(), b.readUtf()),
                Net::handle);
    }

    private static void handle(Msg m, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            ServerPlayer p = ctx.get().getSender();
            if (p == null) return;
            var inv = p.getInventory();
            if (m.action() == 2) {
                ItemStack tape = new ItemStack(TheUnseen.TAPE.get());
                tape.getOrCreateTag().putString("tape", m.data());
                if (!inv.add(tape)) p.drop(tape, false);
                return;
            }
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack s = inv.getItem(i);
                if (m.action() == 0 && s == p.getMainHandItem() && s.is(TheUnseen.CAMERA.get())
                        || m.action() == 0 && s == p.getOffhandItem() && s.is(TheUnseen.CAMERA.get())) {
                    if (!p.getAbilities().instabuild)
                        s.setDamageValue(Math.min(s.getDamageValue() + 1, s.getMaxDamage() - 1));
                    return;
                }
                if (m.action() == 1 && s.is(TheUnseen.BLANK.get())) {
                    if (!p.getAbilities().instabuild) s.shrink(1);
                    return;
                }
            }
        });
        ctx.get().setPacketHandled(true);
    }
}
