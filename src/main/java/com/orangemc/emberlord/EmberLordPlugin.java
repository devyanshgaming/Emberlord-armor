package com.orangemc.emberlord;

import org.bukkit.*;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.inventory.*;
import org.bukkit.inventory.meta.*;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.NamespacedKey;

import java.util.*;

public final class EmberLordPlugin extends org.bukkit.plugin.java.JavaPlugin implements Listener, CommandExecutor {
    private NamespacedKey itemKey;
    private final Map<UUID, Long> shieldCooldown = new HashMap<>();
    private final Random random = new Random();

    @Override public void onEnable() {
        itemKey = new NamespacedKey(this, "emberlord_piece");
        getServer().getPluginManager().registerEvents(this, this);
        Objects.requireNonNull(getCommand("emberlord")).setExecutor(this);
        startArmorTicker();
        getLogger().info("EmberLord enabled. SKCrates integration uses /emberlord give <player>.");
    }

    private void startArmorTicker() {
        new BukkitRunnable() {
            @Override public void run() {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    ItemStack[] a = p.getInventory().getArmorContents();
                    boolean helmet = isPiece(a[3], "helmet");
                    boolean chest = isPiece(a[2], "chestplate");
                    boolean legs = isPiece(a[1], "leggings");
                    boolean boots = isPiece(a[0], "boots");
                    boolean full = helmet && chest && legs && boots;
                    if (helmet) p.addPotionEffect(new PotionEffect(PotionEffectType.HEALTH_BOOST, 50, 1, true, false, true));
                    if (legs) p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 50, 1, true, false, true));
                    if (boots) p.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, 50, 1, true, false, true));
                    if (full) {
                        p.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 50, 0, true, false, true));
                        p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 50, 0, true, false, true));
                        p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 50, 0, true, false, true));
                    }
                }
            }
        }.runTaskTimer(this, 1L, 20L);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player p)) return;
        ItemStack[] a = p.getInventory().getArmorContents();
        if (isPiece(a[2], "chestplate")) event.setDamage(event.getDamage() * 0.70);
        if (event.getCause() == EntityDamageEvent.DamageCause.FALL && isPiece(a[0], "boots")) event.setDamage(event.getDamage() * 0.25);
        if (isFullSet(p) && random.nextDouble() < 0.10) activateShield(p);
    }

    private void activateShield(Player p) {
        long now = System.currentTimeMillis();
        long ready = shieldCooldown.getOrDefault(p.getUniqueId(), 0L);
        if (now < ready) return;
        shieldCooldown.put(p.getUniqueId(), now + 25_000L);
        p.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 80, 2, true, true, true));
        p.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, 100, 1, true, true, true));
        p.getWorld().spawnParticle(Particle.FLAME, p.getLocation().add(0, 1, 0), 45, 0.65, 0.8, 0.65, 0.03);
        p.getWorld().spawnParticle(Particle.LAVA, p.getLocation().add(0, 1, 0), 8, 0.5, 0.6, 0.5, 0);
        p.getWorld().playSound(p.getLocation(), Sound.ITEM_TOTEM_USE, 0.8f, 0.65f);
        p.sendMessage(ChatColor.GOLD + "✦ Infernal Protection activated!");
    }

    private boolean isFullSet(Player p) {
        ItemStack[] a = p.getInventory().getArmorContents();
        return isPiece(a[3], "helmet") && isPiece(a[2], "chestplate") && isPiece(a[1], "leggings") && isPiece(a[0], "boots");
    }

    private boolean isPiece(ItemStack item, String piece) {
        if (item == null || !item.hasItemMeta()) return false;
        return piece.equals(item.getItemMeta().getPersistentDataContainer().get(itemKey, PersistentDataType.STRING));
    }

    private ItemStack createPiece(String piece) {
        Material material = switch (piece) {
            case "helmet" -> Material.NETHERITE_HELMET;
            case "chestplate" -> Material.NETHERITE_CHESTPLATE;
            case "leggings" -> Material.NETHERITE_LEGGINGS;
            case "boots" -> Material.NETHERITE_BOOTS;
            default -> throw new IllegalArgumentException("Unknown armor piece");
        };
        String display = switch (piece) {
            case "helmet" -> "Ember Lord Crown";
            case "chestplate" -> "Ember Lord Cuirass";
            case "leggings" -> "Ember Lord Greaves";
            default -> "Ember Lord Striders";
        };
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "✦ " + ChatColor.YELLOW + display);
        meta.setLore(List.of(ChatColor.DARK_GRAY + "OrangeMC • Legendary Armor", ChatColor.GRAY + "Forged in the heart of the inferno.", "", ChatColor.GOLD + "✦ Ember Lord Set", ChatColor.YELLOW + "Exclusive Top Crate Reward"));
        meta.setUnbreakable(true);
        meta.getPersistentDataContainer().set(itemKey, PersistentDataType.STRING, piece);
        if (meta instanceof ArmorMeta armorMeta) {
            armorMeta.setTrim(new ArmorTrim(TrimMaterial.REDSTONE, TrimPattern.SPIRE));
        }
        item.setItemMeta(meta);
        return item;
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 2 || !args[0].equalsIgnoreCase("give")) {
            sender.sendMessage(ChatColor.GOLD + "Usage: /emberlord give <player> [set|helmet|chestplate|leggings|boots]");
            return true;
        }
        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) { sender.sendMessage(ChatColor.RED + "That player must be online."); return true; }
        String choice = args.length >= 3 ? args[2].toLowerCase(Locale.ROOT) : "set";
        if (choice.equals("set")) {
            for (String piece : List.of("helmet", "chestplate", "leggings", "boots")) give(target, createPiece(piece));
            sender.sendMessage(ChatColor.GREEN + "Gave the Ember Lord Set to " + target.getName() + ".");
            target.sendMessage(ChatColor.GOLD + "✦ You received the legendary Ember Lord Set!");
        } else if (List.of("helmet", "chestplate", "leggings", "boots").contains(choice)) {
            give(target, createPiece(choice));
            sender.sendMessage(ChatColor.GREEN + "Gave Ember Lord " + choice + " to " + target.getName() + ".");
        } else sender.sendMessage(ChatColor.RED + "Unknown piece. Use set, helmet, chestplate, leggings, or boots.");
        return true;
    }

    private void give(Player player, ItemStack item) {
        Map<Integer, ItemStack> leftovers = player.getInventory().addItem(item);
        leftovers.values().forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
    }
}
