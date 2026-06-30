package fr.sakura.buildlock;

import fr.sakura.buildlock.client.LockListScreen;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.IEventBus;

@OnlyIn(Dist.CLIENT)
public class ClientHandler {

    public static void register(IEventBus modBus) {
        // Point d'entree client - rien a enregistrer dans le modBus pour l'instant
    }

    public static void handleZoneList(String data) {
        Minecraft.getInstance().execute(() ->
            Minecraft.getInstance().setScreen(new LockListScreen(data))
        );
    }
}
