package fr.sakura.buildlock;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;

public class LockCommands {
    private static final Map<String, BlockPos[]> SELECTIONS = new HashMap<>();

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("sakuralock")
            .requires(src -> src.hasPermission(2))
            .then(Commands.literal("pos1").executes(ctx -> {
                ServerPlayer player = ctx.getSource().getPlayerOrException();
                BlockPos pos = BlockPos.containing(player.position());
                SELECTIONS.computeIfAbsent(player.getStringUUID(), k -> new BlockPos[2])[0] = pos;
                player.sendSystemMessage(Component.literal("§aPos1 definie: " + pos.toShortString()));
                return 1;
            }))
            .then(Commands.literal("pos2").executes(ctx -> {
                ServerPlayer player = ctx.getSource().getPlayerOrException();
                BlockPos pos = BlockPos.containing(player.position());
                SELECTIONS.computeIfAbsent(player.getStringUUID(), k -> new BlockPos[2])[1] = pos;
                player.sendSystemMessage(Component.literal("§aPos2 definie: " + pos.toShortString()));
                return 1;
            }))
            .then(Commands.literal("create")
                .then(Commands.argument("nom", StringArgumentType.word()).executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    String nom = StringArgumentType.getString(ctx, "nom");
                    BlockPos[] sel = SELECTIONS.get(player.getStringUUID());
                    if (sel == null || sel[0] == null || sel[1] == null) {
                        player.sendSystemMessage(Component.literal("§cDefinissez pos1 et pos2 d'abord."));
                        return 0;
                    }
                    if (LockZoneManager.exists(nom)) {
                        player.sendSystemMessage(Component.literal("§cUne zone avec ce nom existe deja."));
                        return 0;
                    }
                    LockedZone zone = new LockedZone(nom, player.getName().getString(),
                        player.level().dimension(), sel[0], sel[1]);
                    LockZoneManager.add(zone);
                    player.sendSystemMessage(Component.literal("§aZone §e" + nom + "§a creee (" + zone.volume() + " blocs)."));
                    return 1;
                })))
            .then(Commands.literal("remove")
                .then(Commands.argument("nom", StringArgumentType.word()).executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    String nom = StringArgumentType.getString(ctx, "nom");
                    if (LockZoneManager.remove(nom)) {
                        player.sendSystemMessage(Component.literal("§aZone §e" + nom + "§a supprimee."));
                    } else {
                        player.sendSystemMessage(Component.literal("§cZone introuvable: " + nom));
                    }
                    return 1;
                })))
            .then(Commands.literal("list").executes(ctx -> {
                ServerPlayer player = ctx.getSource().getPlayerOrException();
                var zones = LockZoneManager.all();
                if (zones.isEmpty()) {
                    player.sendSystemMessage(Component.literal("§eAucune zone protegee."));
                } else {
                    player.sendSystemMessage(Component.literal("§6=== Zones protegees ==="));
                    for (LockedZone z : zones) {
                        player.sendSystemMessage(Component.literal("§e" + z.name + "§7 - §f" + z.owner + " §7(" + z.volume() + " blocs)"));
                    }
                }
                return 1;
            }))
            .then(Commands.literal("gui").executes(ctx -> {
                ServerPlayer player = ctx.getSource().getPlayerOrException();
                BuildLockMod.sendZoneListToClient(player);
                return 1;
            }))
        );
    }
}
