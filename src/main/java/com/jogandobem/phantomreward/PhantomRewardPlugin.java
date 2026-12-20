package com.jogandobem.phantomreward;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.advancement.Advancement;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Phantom;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityTargetLivingEntityEvent;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public final class PhantomRewardPlugin extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {
    private static final NamespacedKey REQUIRED_ADVANCEMENT =
            NamespacedKey.minecraft("adventure/two_birds_one_arrow");

    private final Set<UUID> disabledPlayers = new HashSet<>();
    private File dataFile;
    private FileConfiguration data;
    private Advancement requiredAdvancement;

    @Override
    public void onEnable() {
        com.tiasgs.completion.CommandSuggestions.install(this);
        saveDefaultConfig();
        loadData();
        requiredAdvancement = Bukkit.getAdvancement(REQUIRED_ADVANCEMENT);

        if (requiredAdvancement == null) {
            getLogger().warning("Advancement not found: " + REQUIRED_ADVANCEMENT);
        }

        if (getCommand("phantoms") != null) {
            getCommand("phantoms").setExecutor(this);
            getCommand("phantoms").setTabCompleter(this);
        }

        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("PhantomReward enabled.");
    }

    @Override
    public void onDisable() {
        saveData();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length > 0 && args[0].equalsIgnoreCase("reload")) {
            if (!sender.hasPermission("phantomreward.admin")) {
                send(sender, "no-permission");
                return true;
            }
            reloadConfig();
            loadData();
            requiredAdvancement = Bukkit.getAdvancement(REQUIRED_ADVANCEMENT);
            send(sender, "reloaded");
            return true;
        }

        if (args.length > 0 && args[0].equalsIgnoreCase("lang")) {
            if (!sender.hasPermission("phantomreward.admin")) {
                sender.sendMessage(color("&8[&5Phantoms&8] &7&cVocê não tem permissão!"));
                return true;
            }
            if (args.length < 2) {
                sender.sendMessage(color("&8[&5Phantoms&8] &7&cUso: /phantoms lang <pt|en|es|de>"));
                return true;
            }
            String lang = args[1].toLowerCase(Locale.ROOT);
            if (!java.util.List.of("pt", "en", "es", "de").contains(lang)) {
                sender.sendMessage(color("&8[&5Phantoms&8] &7&cIdioma inválido! Use &fpt, en, es &cou &fde&c."));
                return true;
            }
            getConfig().set("settings.language", lang);
            saveConfig();
            reloadConfig();
            sender.sendMessage(color("&8[&5Phantoms&8] &7&aIdioma global do plugin definido para &f" + lang + "&a."));
            return true;
        }

        if (!(sender instanceof Player player)) {
            send(sender, "player-only");
            return true;
        }

        if (!player.hasPermission("phantomreward.use")) {
            send(player, "no-permission");
            return true;
        }

        if (!hasRequiredAdvancement(player)) {
            disabledPlayers.remove(player.getUniqueId());
            saveData();
            send(player, "locked");
            return true;
        }

        UUID uuid = player.getUniqueId();
        if (disabledPlayers.contains(uuid)) {
            disabledPlayers.remove(uuid);
            saveData();
            send(player, "enabled");
        } else {
            disabledPlayers.add(uuid);
            saveData();
            clearPhantomsFor(player);
            send(player, "disabled");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1 && sender.hasPermission("phantomreward.admin")) {
            List<String> options = new ArrayList<>();
            if ("reload".startsWith(args[0].toLowerCase())) {
                options.add("reload");
            }
            if ("lang".startsWith(args[0].toLowerCase())) {
                options.add("lang");
            }
            return options;
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("lang") && sender.hasPermission("phantomreward.admin")) {
            return List.of("pt", "en", "es", "de").stream()
                    .filter(l -> l.startsWith(args[1].toLowerCase(Locale.ROOT)))
                    .toList();
        }
        return Collections.emptyList();
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        syncUnlockState(event.getPlayer());
    }

    @EventHandler
    public void onAdvancementDone(PlayerAdvancementDoneEvent event) {
        if (event.getAdvancement().getKey().equals(REQUIRED_ADVANCEMENT)) {
            send(event.getPlayer(), "unlocked");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPhantomTarget(EntityTargetLivingEntityEvent event) {
        if (!(event.getEntity() instanceof Phantom)) {
            return;
        }
        if (event.getTarget() instanceof Player player && phantomsDisabled(player)) {
            event.setCancelled(true);
            event.setTarget(null);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPhantomDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (event.getDamager() instanceof Phantom && phantomsDisabled(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onPhantomSpawn(CreatureSpawnEvent event) {
        if (!(event.getEntity() instanceof Phantom)) {
            return;
        }
        double radius = getConfig().getDouble("settings.spawn-check-radius", 96.0);
        List<Player> nearby = event.getLocation().getNearbyPlayers(radius).stream().toList();
        if (nearby.isEmpty()) {
            return;
        }
        boolean allProtected = nearby.stream().allMatch(this::phantomsDisabled);
        if (allProtected) {
            event.setCancelled(true);
        }
    }

    private boolean phantomsDisabled(Player player) {
        syncUnlockState(player);
        return disabledPlayers.contains(player.getUniqueId());
    }

    private void syncUnlockState(Player player) {
        if (!disabledPlayers.contains(player.getUniqueId())) {
            return;
        }
        if (!hasRequiredAdvancement(player)) {
            disabledPlayers.remove(player.getUniqueId());
            saveData();
        }
    }

    private boolean hasRequiredAdvancement(Player player) {
        if (requiredAdvancement == null) {
            return false;
        }
        return player.getAdvancementProgress(requiredAdvancement).isDone();
    }

    private void clearPhantomsFor(Player player) {
        double radius = getConfig().getDouble("settings.clear-radius", 64.0);
        World world = player.getWorld();
        for (Entity entity : world.getNearbyEntities(player.getLocation(), radius, radius, radius)) {
            if (!(entity instanceof Phantom phantom)) {
                continue;
            }
            LivingEntity target = phantom.getTarget();
            if (target != null && target.getUniqueId().equals(player.getUniqueId())) {
                phantom.remove();
            }
        }
    }

    private void loadData() {
        dataFile = new File(getDataFolder(), "data.yml");
        if (!dataFile.exists()) {
            dataFile.getParentFile().mkdirs();
            try {
                dataFile.createNewFile();
            } catch (IOException exception) {
                getLogger().warning("Could not create data.yml: " + exception.getMessage());
            }
        }

        data = YamlConfiguration.loadConfiguration(dataFile);
        disabledPlayers.clear();
        for (String raw : data.getStringList("disabled")) {
            try {
                disabledPlayers.add(UUID.fromString(raw));
            } catch (IllegalArgumentException ignored) {
            }
        }
    }

    private void saveData() {
        if (data == null || dataFile == null) {
            return;
        }

        List<String> values = disabledPlayers.stream()
                .map(UUID::toString)
                .sorted()
                .toList();
        data.set("disabled", values);

        try {
            data.save(dataFile);
        } catch (IOException exception) {
            getLogger().warning("Could not save data.yml: " + exception.getMessage());
        }
    }

    private void send(CommandSender sender, String path) {
        String language = resolveLanguage(sender);
        String prefix = color(getMessage(language, "prefix"));
        String message = getMessage(language, path);
        if (message.isBlank()) {
            return;
        }
        sender.sendMessage(prefix + color(message));
    }

    private String resolveLanguage(CommandSender sender) {
        return getConfig().getString("settings.language", "pt").toLowerCase(Locale.ROOT);
    }

    private String getMessage(String language, String path) {
        String message = getConfig().getString("messages." + language + "." + path);
        if (message != null) {
            return message;
        }

        message = getConfig().getString("messages." + path);
        if (message != null) {
            return message;
        }

        message = getConfig().getString("messages.en." + path);
        if (message != null) {
            return message;
        }

        return "";
    }

    @SuppressWarnings("deprecation")
    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
