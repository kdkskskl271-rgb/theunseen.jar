package com.unseen;

import com.unseen.client.TapeScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceLocation;

public class Items {
    private static InteractionResultHolder<ItemStack> done(ItemStack s, Level l) {
        return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
    }

    public static class Tape extends Item {
        public Tape(Properties p) { super(p); }
        @Override
        public InteractionResultHolder<ItemStack> use(Level l, net.minecraft.world.entity.player.Player p, InteractionHand h) {
            ItemStack s = p.getItemInHand(h);
            String id = s.getOrCreateTag().getString("tape");
            if (l.isClientSide) DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> TapeScreen.open(id));
            return done(s, l);
        }
    }

    public static class Battery extends Item {
        public Battery(Properties p) { super(p); }
        @Override
        public InteractionResultHolder<ItemStack> use(Level l, net.minecraft.world.entity.player.Player p, InteractionHand h) {
            ItemStack s = p.getItemInHand(h);
            if (!l.isClientSide) {
                for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
                    ItemStack c = p.getInventory().getItem(i);
                    if (c.is(TheUnseen.CAMERA.get()) && c.getDamageValue() > 0) {
                        c.setDamageValue(0);
                        if (!p.getAbilities().instabuild) s.shrink(1);
                        break;
                    }
                }
            }
            return done(s, l);
        }
    }

    public static class Note extends Item {
        public Note(Properties p) { super(p); }
        @Override
        public InteractionResultHolder<ItemStack> use(Level l, net.minecraft.world.entity.player.Player p, InteractionHand h) {
            ItemStack s = p.getItemInHand(h);
            if (!l.isClientSide) {
                if (!s.getOrCreateTag().contains("n")) s.getOrCreateTag().putInt("n", l.random.nextInt(8));
                p.displayClientMessage(Component.translatable("note.unseen." + s.getOrCreateTag().getInt("n")), false);
            }
            return done(s, l);
        }
    }

    public static class Player extends Item {
        private final String sound;
        public Player(Properties p, String sound) { super(p); this.sound = sound; }
        @Override
        public InteractionResultHolder<ItemStack> use(Level l, net.minecraft.world.entity.player.Player p, InteractionHand h) {
            ItemStack s = p.getItemInHand(h);
            if (!l.isClientSide) {
                l.playSound(null, p.blockPosition(),
                        ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(TheUnseen.ID, sound)),
                        SoundSource.RECORDS, 1f, 0.85f + l.random.nextFloat() * 0.3f);
                p.displayClientMessage(Component.translatable("record.unseen." + l.random.nextInt(5)), true);
                p.getCooldowns().addCooldown(this, 100);
            }
            return done(s, l);
        }
    }
}
