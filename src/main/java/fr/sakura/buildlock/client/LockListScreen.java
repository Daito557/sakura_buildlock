package fr.sakura.buildlock.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import fr.sakura.buildlock.UnlockRequestPayload;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public class LockListScreen extends Screen {

    private final List<String[]> zones = new ArrayList<>();
    private ZoneList zoneList;
    private Button removeButton;

    public LockListScreen(String rawData) {
        super(Component.literal("Zones Protegees"));
        if (!rawData.isBlank()) {
            for (String entry : rawData.split("\\|")) {
                String[] parts = entry.split(";");
                if (parts.length >= 3) zones.add(parts);
            }
        }
    }

    @Override
    protected void init() {
        zoneList = new ZoneList(minecraft, width, height - 64, 32, 22);
        for (String[] z : zones) zoneList.addZone(new ZoneRow(z));
        addRenderableWidget(zoneList);

        removeButton = addRenderableWidget(Button.builder(Component.literal("Supprimer"), btn -> {
            ZoneRow selected = zoneList.getSelected();
            if (selected != null) {
                PacketDistributor.sendToServer(new UnlockRequestPayload(selected.data[0]));
                onClose();
            }
        }).bounds(width / 2 - 105, height - 28, 100, 20).build());
        removeButton.active = false;

        addRenderableWidget(Button.builder(Component.literal("Fermer"), btn -> onClose())
            .bounds(width / 2 + 5, height - 28, 100, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        graphics.drawCenteredString(font, title, width / 2, 12, 0xFFFFFF);
        removeButton.active = zoneList.getSelected() != null;
    }

    @OnlyIn(Dist.CLIENT)
    class ZoneList extends ObjectSelectionList<ZoneRow> {
        ZoneList(net.minecraft.client.Minecraft mc, int w, int h, int y, int itemH) {
            super(mc, w, h, y, itemH);
        }

        public void addZone(ZoneRow row) {
            addEntry(row);
        }
    }

    @OnlyIn(Dist.CLIENT)
    class ZoneRow extends ObjectSelectionList.Entry<ZoneRow> {
        final String[] data;
        ZoneRow(String[] data) { this.data = data; }

        @Override
        public void render(GuiGraphics graphics, int index, int top, int left, int width, int height,
                           int mouseX, int mouseY, boolean hover, float delta) {
            String nom = data[0];
            String owner = data.length > 1 ? data[1] : "?";
            String vol = data.length > 2 ? data[2] + " blocs" : "";
            graphics.drawString(font, "§e" + nom + " §7- §f" + owner + " §8(" + vol + ")", left + 4, top + 3, 0xFFFFFF);
        }

        @Override
        public boolean mouseClicked(double mx, double my, int button) {
            zoneList.setSelected(this);
            return true;
        }

        @Override
        public Component getNarration() {
            return Component.literal(data[0]);
        }
    }
}
