package com.tiasgs.completion;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class CommandSuggestions {
    private CommandSuggestions() {}

    public static void install(JavaPlugin plugin) {
        Bukkit.getScheduler().runTask(plugin, () -> {
            Map<String, Map<String, Object>> commands = plugin.getDescription().getCommands();
            if (commands == null) return;
            for (String name : commands.keySet()) {
                PluginCommand command = plugin.getCommand(name);
                if (command == null) continue;
                TabCompleter existing = command.getTabCompleter();
                if (existing == null && command.getExecutor() instanceof TabCompleter completer)
                    existing = completer;
                final TabCompleter delegate = existing;
                command.setTabCompleter((sender, cmd, alias, args) -> {
                    if (!cmd.testPermissionSilent(sender)) return List.of();
                    List<String> values = delegate == null ? null : delegate.onTabComplete(sender, cmd, alias, args);
                    if (values == null) values = fromUsage(cmd, args);
                    return values.stream().filter(s -> s != null && !s.isBlank())
                            .map(s -> s.replace(':', ' ')).distinct().toList();
                });
            }
        });
    }

    private static List<String> fromUsage(Command command, String[] args) {
        if (args.length == 0) return List.of();
        String usage = command.getUsage().replace("<command>", command.getName());
        String[] parts = usage.trim().split("\\s+");
        int index = args.length;
        if (index >= parts.length) return List.of();
        String token = parts[index];
        List<String> options = new ArrayList<>();
        if (token.startsWith("[") || token.startsWith("<")) {
            String content = token.substring(1).replaceAll("[\\]>]$", "");
            if (content.contains("|")) options.addAll(List.of(content.split("\\|")));
            else if (content.equalsIgnoreCase("jogador") || content.equalsIgnoreCase("player"))
                Bukkit.getOnlinePlayers().forEach(p -> options.add(p.getName()));
            else if (content.equalsIgnoreCase("mundo") || content.equalsIgnoreCase("world"))
                Bukkit.getWorlds().forEach(w -> options.add(w.getName()));
        } else if (token.matches("[a-zA-Z0-9_-]+")) options.add(token);
        String prefix = args[args.length - 1].toLowerCase(Locale.ROOT);
        return options.stream().filter(s -> s.toLowerCase(Locale.ROOT).startsWith(prefix)).toList();
    }
}
