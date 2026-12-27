package enderman21.nullarmy.entity;

import enderman21.nullarmy.NullConfig;
import java.util.Random;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;

public final class NullGear {
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final Random RANDOM = new Random();

    private NullGear() {}

    public static void equip(NullWarrior warrior, NullWarrior.Rank rank) {
        warrior.setRank(rank);
        boolean general = rank == NullWarrior.Rank.GENERAL;
        warrior.getAttribute(Attributes.MAX_HEALTH).setBaseValue(30.0);
        warrior.setHealth(30.0F);

        // 1.20.1 has no "flow" trim, so "silence" stands in for it
        String trim = "minecraft:netherite";
        String chest = general ? "minecraft:redstone" : trim;
        warrior.setItemSlot(EquipmentSlot.HEAD, armor(Items.NETHERITE_HELMET, trim));
        warrior.setItemSlot(EquipmentSlot.CHEST, armor(Items.NETHERITE_CHESTPLATE, chest));
        warrior.setItemSlot(EquipmentSlot.LEGS, armor(Items.NETHERITE_LEGGINGS, trim));
        warrior.setItemSlot(EquipmentSlot.FEET, armor(Items.NETHERITE_BOOTS, trim));
        giveWeapon(warrior);
        warrior.setItemSlot(EquipmentSlot.OFFHAND, durable(new ItemStack(Items.SHIELD)));

        float drop = Math.max(0, Math.min(100, NullConfig.gearDropPercent)) / 100.0F;
        for (EquipmentSlot slot : EquipmentSlot.values()) warrior.setDropChance(slot, drop);

        String name = general ? "_" + randomString(11) + "_" : randomString(8 + RANDOM.nextInt(9));
        warrior.setCustomName(Component.literal(name));
        warrior.setCustomNameVisible(true);
    }

    public static void giveWeapon(NullWarrior warrior) {
        ItemStack sword = new ItemStack(Items.NETHERITE_SWORD);
        sword.enchant(Enchantments.SHARPNESS, 5);
        warrior.setItemSlot(EquipmentSlot.MAINHAND, durable(sword));
    }

    public static void giveAxe(NullWarrior warrior) {
        ItemStack axe = new ItemStack(Items.NETHERITE_AXE);
        axe.enchant(Enchantments.SHARPNESS, 5);
        warrior.setItemSlot(EquipmentSlot.MAINHAND, durable(axe));
    }

    private static ItemStack durable(ItemStack stack) {
        stack.enchant(Enchantments.UNBREAKING, 3);
        stack.enchant(Enchantments.MENDING, 1);
        return stack;
    }

    private static ItemStack armor(Item item, String material) {
        ItemStack stack = new ItemStack(item);
        stack.enchant(Enchantments.ALL_DAMAGE_PROTECTION, 4);
        CompoundTag trim = new CompoundTag();
        trim.putString("material", material);
        trim.putString("pattern", "minecraft:silence");
        stack.getOrCreateTag().put("Trim", trim);
        return durable(stack);
    }

    private static String randomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        return sb.toString();
    }
}
