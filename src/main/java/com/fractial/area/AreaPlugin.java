package com.fractial.area;

import com.fractial.area.commands.AreaCommand;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import org.bukkit.craftbukkit.CraftServer;
import org.bukkit.plugin.java.JavaPlugin;

public final class AreaPlugin extends JavaPlugin {

  @Override
  public void onEnable() {
    MinecraftServer server = ((CraftServer) this.getServer()).getServer();
    CommandDispatcher<CommandSourceStack> dispatcher = server.getCommands().getDispatcher();
    AreaCommand.register(dispatcher);

    getLogger().info("Minecraft version: " + getServer().getVersion());
  }
}
