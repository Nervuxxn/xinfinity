package me.xnervuv;

import com.destroystokyo.paper.event.player.PlayerLaunchProjectileEvent;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Set;

public final class XnerInfinity extends JavaPlugin implements Listener {
    private static final String OWNER = "xnervuv";
    private static final Set<Material> ALLOWED =
            Set.of(Material.WIND_CHARGE, Material.ENDER_PEARL, Material.EXPERIENCE_BOTTLE);
    private NamespacedKey key;

    @Override
    public void onEnable() {
        key = new NamespacedKey(this, "infinite");
        getServer().getPluginManager().registerEvents(this, this);
    }

    private boolean isOwner(Player player) {
        return player.getName().equalsIgnoreCase(OWNER);
    }

    // Anvil: item on the left, Infinity book on the right
    @EventHandler
    public void onAnvil(PrepareAnvilEvent event) {
        if (!(event.getView().getPlayer() instanceof Player player) || !isOwner(player)) return;

        ItemStack item = event.getInventory().getItem(0);
        ItemStack book = event.getInventory().getItem(1);
        if (item == null || book == null || !ALLOWED.contains(item.getType())) return;
        if (!(book.getItemMeta() instanceof EnchantmentStorageMeta stored)
                || !stored.hasStoredEnchant(Enchantment.INFINITY)) return;

        ItemStack result = item.clone();
        ItemMeta meta = result.getItemMeta();
        meta.addEnchant(Enchantment.INFINITY, 1, true);
        meta.getPersistentDataContainer().set(key, PersistentDataType.BOOLEAN, true);
        result.setItemMeta(meta);

        event.setResult(result);
        event.getView().setRepairCost(5); // costs 5 levels
    }

    // Throwing: don't use up the item
    @EventHandler(ignoreCancelled = true)
    public void onThrow(PlayerLaunchProjectileEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItemStack();
        if (!isOwner(player) || !ALLOWED.contains(item.getType()) || !item.hasItemMeta()) return;
        if (!item.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BOOLEAN)) return;

        event.setShouldConsume(false);
        player.updateInventory();
    }
}
