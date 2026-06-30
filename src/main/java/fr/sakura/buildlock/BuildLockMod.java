package fr.sakura.buildlock;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("sakura_buildlock")
public class BuildLockMod {
    private static final Logger LOGGER = LogManager.getLogger("SakuraBuildLock");

    public BuildLockMod(IEventBus modBus, ModContainer container) {
        modBus.addListener(this::registerPayloads);
        NeoForge.EVENT_BUS.addListener(this::onServerStarting);
        NeoForge.EVENT_BUS.addListener(this::onRegisterCommands);
        NeoForge.EVENT_BUS.addListener(this::onBlockBreak);

        // Enregistrer les handlers client UNIQUEMENT cote client
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientHandler.register(modBus);
        }

        LOGGER.info("[SakuraBuildLock] Mod charge.");
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(ZoneListPayload.TYPE, ZoneListPayload.CODEC, (payload, ctx) -> {
            // Handler cote client - appel via ClientHandler pour eviter le chargement de Screen cote serveur
            if (FMLEnvironment.dist == Dist.CLIENT) {
                ClientHandler.handleZoneList(payload.data());
            }
        });
        registrar.playToServer(UnlockRequestPayload.TYPE, UnlockRequestPayload.CODEC, (payload, ctx) -> {
            ctx.enqueueWork(() -> {
                ServerPlayer player = (ServerPlayer) ctx.player();
                if (player.hasPermissions(2)) {
                    if (LockZoneManager.remove(payload.zoneName())) {
                        player.sendSystemMessage(Component.literal("§aZone §e" + payload.zoneName() + "§a supprimee."));
                    }
                }
            });
        });
    }

    private void onServerStarting(ServerStartingEvent event) {
        LockZoneManager.load();
    }

    private void onRegisterCommands(RegisterCommandsEvent event) {
        LockCommands.register(event.getDispatcher());
    }

    private void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        if (player.hasPermissions(2)) return;
        for (LockedZone zone : LockZoneManager.all()) {
            if (zone.contains(player.level().dimension(), event.getPos())) {
                event.setCanceled(true);
                player.sendSystemMessage(Component.literal("§cZone protegee: §e" + zone.name));
                return;
            }
        }
    }

    public static void sendZoneListToClient(ServerPlayer player) {
        StringBuilder sb = new StringBuilder();
        for (LockedZone zone : LockZoneManager.all()) {
            if (sb.length() > 0) sb.append('|');
            sb.append(zone.name).append(';').append(zone.owner).append(';').append(zone.volume());
        }
        PacketDistributor.sendToPlayer(player, new ZoneListPayload(sb.toString()));
    }
}
