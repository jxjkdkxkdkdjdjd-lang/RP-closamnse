package ru.rpcatalog;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public class CatalogMod implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(literal("rpcatalog").executes(context -> {
                context.getSource().getClient().send(() ->
                    context.getSource().getClient().setScreen(new CatalogScreen()));
                return 1;
            }))
        );
    }

    private record CatalogItem(String category, String name, String texture, String key) {}

    static class CatalogScreen extends Screen {
        private String category = "Мечи";
        private String selectedKey = "tgk_diamond";
        private final Properties choices = new Properties();
        private final Path configPath = Path.of("config", "rp-catalog.properties");

        private final List<CatalogItem> items = List.of(
            new CatalogItem("Мечи", "Алмазный • TGK", "tgk_diamond_sword", "tgk_diamond"),
            new CatalogItem("Мечи", "Незеритовый • TGK", "tgk_netherite_sword", "tgk_netherite"),
            new CatalogItem("Мечи", "Алмазный • Christmas", "christmas_diamond_sword", "christmas_diamond"),
            new CatalogItem("Мечи", "Незеритовый • Christmas", "christmas_netherite_sword", "christmas_netherite"),
            new CatalogItem("Тотемы", "Тотем • TGK", "tgk_totem", "tgk_totem"),
            new CatalogItem("Тотемы", "Тотем • Christmas", "christmas_totem", "christmas_totem")
        );

        CatalogScreen() {
            super(Text.literal("RP Catalog"));
            loadChoices();
            selectedKey = choices.getProperty(category, "tgk_diamond");
        }

        private void loadChoices() {
            try {
                if (Files.exists(configPath)) {
                    try (var in = Files.newInputStream(configPath)) { choices.load(in); }
                }
            } catch (Exception ignored) {}
        }

        private void saveChoices() {
            try {
                Files.createDirectories(configPath.getParent());
                try (var out = Files.newOutputStream(configPath)) {
                    choices.store(out, "RP Catalog selections");
                }
            } catch (Exception ignored) {}
        }

        private List<CatalogItem> visibleItems() {
            List<CatalogItem> result = new ArrayList<>();
            for (CatalogItem item : items) if (item.category().equals(category)) result.add(item);
            return result;
        }

        private CatalogItem selectedItem() {
            for (CatalogItem item : items) if (item.key().equals(selectedKey)) return item;
            return visibleItems().isEmpty() ? items.get(0) : visibleItems().get(0);
        }

        @Override
        protected void init() {
            clearChildren();
            int panelW = Math.min(width - 24, 650);
            int panelH = Math.min(height - 24, 330);
            int x = (width - panelW) / 2;
            int y = (height - panelH) / 2;
            int leftX = x + 12;
            int topY = y + 58;

            addDrawableChild(ButtonWidget.builder(Text.literal("Мечи"), b -> {
                category = "Мечи";
                selectedKey = choices.getProperty(category, "tgk_diamond");
                init();
            }).dimensions(leftX, topY, 96, 24).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("Тотемы"), b -> {
                category = "Тотемы";
                selectedKey = choices.getProperty(category, "tgk_totem");
                init();
            }).dimensions(leftX, topY + 32, 96, 24).build());

            int rightX = x + panelW - 122;
            addDrawableChild(ButtonWidget.builder(Text.literal("Сбросить"), b -> {
                selectedKey = category.equals("Мечи") ? "tgk_diamond" : "tgk_totem";
                choices.remove(category);
                saveChoices();
            }).dimensions(rightX, y + panelH - 58, 108, 20).build());

            addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close())
                .dimensions(rightX, y + panelH - 32, 108, 20).build());
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (super.mouseClicked(mouseX, mouseY, button)) return true;
            if (button != 0) return false;

            int panelW = Math.min(width - 24, 650);
            int panelH = Math.min(height - 24, 330);
            int x = (width - panelW) / 2;
            int y = (height - panelH) / 2;
            int gridX = x + 120;
            int gridY = y + 58;
            int cellW = 104;
            int cellH = 104;
            int gap = 7;

            List<CatalogItem> shown = visibleItems();
            for (int i = 0; i < shown.size(); i++) {
                int col = i % 3;
                int row = i / 3;
                int bx = gridX + col * (cellW + gap);
                int by = gridY + row * (cellH + gap);
                if (mouseX >= bx && mouseX < bx + cellW &&
                    mouseY >= by && mouseY < by + cellH) {
                    selectedKey = shown.get(i).key();
                    choices.setProperty(category, selectedKey);
                    saveChoices();
                    return true;
                }
            }
            return false;
        }

        @Override
        public void render(DrawContext context, int mouseX, int mouseY, float delta) {
            renderBackground(context, mouseX, mouseY, delta);
            int panelW = Math.min(width - 24, 650);
            int panelH = Math.min(height - 24, 330);
            int x = (width - panelW) / 2;
            int y = (height - panelH) / 2;

            context.fill(x, y, x + panelW, y + panelH, 0xED151B2A);
            context.fill(x + 1, y + 1, x + panelW - 1, y + 38, 0xFF252F45);
            context.fill(x + 8, y + 48, x + 112, y + panelH - 68, 0xAA202A3D);
            context.fill(x + 116, y + 48, x + panelW - 132, y + panelH - 68, 0x88313D55);
            context.fill(x + panelW - 126, y + 48, x + panelW - 8, y + panelH - 68, 0xAA202A3D);

            context.drawTextWithShadow(textRenderer, "✦ RP Catalog", x + 14, y + 14, 0xFFFFFF);
            context.drawTextWithShadow(textRenderer, "КАТАЛОГ ПРЕДМЕТОВ", x + 150, y + 14, 0xBBD0FF);
            context.drawTextWithShadow(textRenderer, "КАТЕГОРИИ", x + 17, y + 48, 0xDCE7FF);
            context.drawTextWithShadow(textRenderer, category.toUpperCase(), x + 126, y + 48, 0xDCE7FF);
            context.drawTextWithShadow(textRenderer, "ВЫБРАНО", x + panelW - 116, y + 48, 0xDCE7FF);

            List<CatalogItem> shown = visibleItems();
            int gridX = x + 120;
            int gridY = y + 58;
            int cellW = 104;
            int cellH = 104;
            int gap = 7;
            for (int i = 0; i < shown.size(); i++) {
                CatalogItem item = shown.get(i);
                int col = i % 3;
                int row = i / 3;
                int bx = gridX + col * (cellW + gap);
                int by = gridY + row * (cellH + gap);
                boolean active = item.key().equals(selectedKey);
                context.fill(bx + 3, by + 3, bx + cellW - 3, by + cellH - 3,
                    active ? 0xAA526B91 : 0x664A5870);
                drawItemTexture(context, item.texture(), bx + 34, by + 12, 36);
                context.drawCenteredTextWithShadow(textRenderer, Text.literal(item.name()),
                    bx + cellW / 2, by + 58, active ? 0xFFFFFF : 0xD7E1F2);
                context.drawCenteredTextWithShadow(textRenderer, Text.literal(active ? "ВЫБРАНО" : "НАЖМИ"),
                    bx + cellW / 2, by + 76, active ? 0xA9D6FF : 0xAAB6CC);
            }

            CatalogItem current = selectedItem();
            int previewX = x + panelW - 118;
            context.fill(previewX + 8, y + 70, previewX + 108, y + 186, 0x663B4963);
            drawItemTexture(context, current.texture(), previewX + 39, y + 91, 48);
            context.drawCenteredTextWithShadow(textRenderer, Text.literal(current.name()),
                previewX + 58, y + 150, 0xFFFFFF);
            context.drawCenteredTextWithShadow(textRenderer, Text.literal(category),
                previewX + 58, y + 166, 0xAFC8FF);
            super.render(context, mouseX, mouseY, delta);
        }

        private void drawItemTexture(DrawContext context, String texture, int x, int y, int size) {
            Identifier id = Identifier.of("rpcatalog", "textures/item/" + texture + ".png");
            context.drawTexture(id, x, y, 0.0F, 0.0F, size, size, 128, 128);
        }

        @Override
        public boolean shouldPause() { return false; }
    }
}
