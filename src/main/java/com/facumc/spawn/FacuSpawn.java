package com.facumc.spawn;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public class FacuSpawn extends JavaPlugin implements CommandExecutor, Listener {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        PluginCommand cmd = getCommand("setspawndefault");
        if (cmd != null) {
            cmd.setExecutor(this);
        }
        getLogger().info("FacuSpawn activado correctamente!");
    }

    private void guardarSpawn(Location loc) {
        if (loc.getWorld() == null) return;
        loc.getWorld().setSpawnLocation(loc);
        getConfig().set("spawn-default.world", loc.getWorld().getName());
        getConfig().set("spawn-default.x", loc.getX());
        getConfig().set("spawn-default.y", loc.getY());
        getConfig().set("spawn-default.z", loc.getZ());
        getConfig().set("spawn-default.yaw", (double) loc.getYaw());
        getConfig().set("spawn-default.pitch", (double) loc.getPitch());
        saveConfig();
    }

    private Location leerSpawn() {
        if (!getConfig().contains("spawn-default.world")) return null;
        String worldName = getConfig().getString("spawn-default.world");
        if (worldName == null) return null;
        World w = Bukkit.getWorld(worldName);
        if (w == null) return null;

        double x = getConfig().getDouble("spawn-default.x");
        double y = getConfig().getDouble("spawn-default.y");
        double z = getConfig().getDouble("spawn-default.z");
        float yaw = (float) getConfig().getDouble("spawn-default.yaw");
        float pitch = (float) getConfig().getDouble("spawn-default.pitch");
        return new Location(w, x, y, z, yaw, pitch);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void alEntrar(PlayerJoinEvent event) {
        Player jugador = event.getPlayer();
        if (!jugador.hasPlayedBefore()) {
            Location spawn = leerSpawn();
            if (spawn != null) {
                jugador.teleport(spawn);
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void alRespawnear(PlayerRespawnEvent event) {
        if (event.isBedSpawn() || event.isAnchorSpawn()) return;
        Location spawn = leerSpawn();
        if (spawn != null) {
            event.setRespawnLocation(spawn);
        }
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player jugador)) {
            sender.sendMessage(Component.text("Solo los jugadores pueden usar este comando.", NamedTextColor.RED));
            return true;
        }

        if (!jugador.hasPermission("facuspawn.admin")) {
            jugador.sendMessage(Component.text("No tienes permiso para usar este comando.", NamedTextColor.RED));
            return true;
        }

        guardarSpawn(jugador.getLocation());
        jugador.sendMessage(Component.text("Spawn por defecto guardado correctamente!", NamedTextColor.GREEN));
        return true;
    }
}
