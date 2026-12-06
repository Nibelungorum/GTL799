package cn.howxu.gtoex;

import java.util.Objects;

import com.gregtechceu.gtceu.api.item.tool.GTToolItem;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class VajraWrench extends GTToolItem {
    VajraWrench() {
        super(Objects.requireNonNull(GTToolType.byName("ev_vajra"), "GTO EV vajra type is missing"),
                GTMaterials.Neutronium.getToolTier(), GTMaterials.Neutronium,
                new Properties().stacksTo(1).setNoRepair());
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.gtoex.neutronium_wrench");
    }

    @Override
    public boolean isDamageable(ItemStack stack) {
        return false;
    }

    @Override
    public int getDamage(ItemStack stack) {
        return 0;
    }

    @Override
    public void setDamage(ItemStack stack, int damage) {
        // GT's ToolHelper writes damage directly, independently of isDamageable.
    }

    @Override
    public long getEnergyPerUse(ItemStack stack) {
        return 0L;
    }
}
