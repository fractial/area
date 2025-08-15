package com.fractial.area.commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.storage.LevelResource;

import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

public class AreaCommand {
  public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
    dispatcher.register(
      Commands.literal("area")
        .requires(source -> source.hasPermission(2))
        .then(
          Commands.argument("name", ResourceLocationArgument.id())
            .then(
              Commands.argument("min", BlockPosArgument.blockPos())
                .then(
                  Commands.argument("max", BlockPosArgument.blockPos())
                    .executes(
                      context -> {
                        ResourceLocation name = ResourceLocationArgument.getId(context, "name");
                        BlockPos min = BlockPosArgument.getBlockPos(context, "min");
                        BlockPos max = BlockPosArgument.getBlockPos(context, "max");

                        return saveArea(context.getSource(), name, min, max);
                      }
                    )
                )
            )
        )
    );
  }

  private static int saveArea(CommandSourceStack source, ResourceLocation name, BlockPos from, BlockPos to) {
    ServerLevel level = source.getLevel();

    int x1 = from.getX();
    int y1 = from.getY();
    int z1 = from.getZ();
    int x2 = to.getX();
    int y2 = to.getY();
    int z2 = to.getZ();

    BlockPos min = new BlockPos(Math.min(x1, x2), Math.min(y1, y2), Math.min(z1, z2));
    BlockPos max = new BlockPos(Math.max(x1, x2), Math.max(y1, y2), Math.max(z1, z2));
    BlockPos size = max.subtract(min).offset(1, 1, 1);

    try {
      StructureTemplate template = new StructureTemplate();
      template.fillFromWorld(level, min, size, true, null);

      CompoundTag nbt = template.save(new CompoundTag());

      Path folder = level.getServer().getWorldPath(LevelResource.GENERATED_DIR).resolve(name.getNamespace()).resolve("structures");
      Files.createDirectories(folder);
      Path file = folder.resolve(name.getPath() + ".nbt");

      try (OutputStream stream = Files.newOutputStream(file)) {
        NbtIo.writeCompressed(nbt, stream);
      }

    } catch (NumberFormatException e) {
      e.printStackTrace();
    } catch (Exception e) {
      e.printStackTrace();
    }

    return Command.SINGLE_SUCCESS;
  }
}
