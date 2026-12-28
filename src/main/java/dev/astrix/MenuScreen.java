package dev.astrix;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class MenuScreen extends Screen {
    private static final String[] CATEGORIES = {"All", "HUD", "PvP", "Player", "Hit Effects"};
    private static int category;
    private final List<ButtonWidget> buttons = new ArrayList<>();
    private List<Visual> found = List.of();
    private String query = "";
    private int page;

    MenuScreen() { super(Text.literal("ASTRIX VISUALS")); }

    private int perPage() { return Math.max(1, (height - 100) / 30); }
    private int pages() { return Math.max(1, (found.size() + perPage() - 1) / perPage()); }

    @Override
    protected void init() {
        TextFieldWidget search = new TextFieldWidget(textRenderer, width / 2 - 150, 24, 200, 18, Text.literal("Search"));
        search.setPlaceholder(Text.literal("Search visuals by name..."));
        search.setText(query);
        search.setChangedListener(s -> { query = s; page = 0; refresh(); });
        addDrawableChild(search);
        addDrawableChild(ButtonWidget.builder(Text.literal(CATEGORIES[category]), b -> {
            category = (category + 1) % CATEGORIES.length;
            b.setMessage(Text.literal(CATEGORIES[category]));
            page = 0;
            refresh();
        }).dimensions(width / 2 + 56, 23, 94, 20).build());
        int bottom = height - 26;
        addDrawableChild(ButtonWidget.builder(Text.literal("<"), b -> { page = Math.max(0, page - 1); refresh(); })
                .dimensions(width / 2 - 150, bottom, 30, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(">"), b -> { page = Math.min(pages() - 1, page + 1); refresh(); })
                .dimensions(width / 2 - 116, bottom, 30, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Change color"), b -> Config.nextColor())
                .dimensions(width / 2 + 50, bottom, 100, 20).build());
        buttons.clear();
        refresh();
    }

    private void refresh() {
        buttons.forEach(this::remove);
        buttons.clear();
        String q = query.toLowerCase(Locale.ROOT).trim();
        found = Visual.ALL.stream()
                .filter(v -> category == 0 || v.category().equals(CATEGORIES[category]))
                .filter(v -> v.name().toLowerCase(Locale.ROOT).contains(q))
                .toList();
        page = Math.min(page, pages() - 1);
        for (int i = 0; i < perPage() && page * perPage() + i < found.size(); i++) {
            String m = found.get(page * perPage() + i).name();
            buttons.add(addDrawableChild(ButtonWidget.builder(state(m), b -> { Config.toggle(m); b.setMessage(state(m)); })
                    .dimensions(width / 2 + 100, 53 + i * 30, 46, 20).build()));
        }
    }

    private static Text state(String m) { return Text.literal(Config.on(m) ? "ON" : "OFF"); }

    @Override
    public void render(DrawContext g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        g.drawCenteredTextWithShadow(textRenderer, title, width / 2, 9, 0xFF000000 | Config.color());
        for (int i = 0; i < buttons.size(); i++) {
            Visual v = found.get(page * perPage() + i);
            int y = 50 + i * 30;
            g.fill(width / 2 - 150, y, width / 2 + 96, y + 26, 0xA0101018);
            g.fill(width / 2 - 150, y, width / 2 - 148, y + 26, 0xFF000000 | Config.color());
            g.drawTextWithShadow(textRenderer, v.name(), width / 2 - 142, y + 4, 0xFFFFFFFF);
            g.drawTextWithShadow(textRenderer, v.description(), width / 2 - 142, y + 15, 0xFFAAAAAA);
        }
        if (found.isEmpty()) g.drawCenteredTextWithShadow(textRenderer, "No visuals found", width / 2, 70, 0xFFAAAAAA);
    }

    @Override
    public boolean shouldPause() { return false; }
}
