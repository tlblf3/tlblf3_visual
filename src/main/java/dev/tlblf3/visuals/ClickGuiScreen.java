package dev.tlblf3.visuals;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class ClickGuiScreen extends Screen {
    private static final int PER_COL = 7, BW = 150, GAP = 4, BH = 18, STEP = 20;
    private final long opened = System.currentTimeMillis();
    private int top;

    public ClickGuiScreen() {
        super(Text.literal("tlblf3 visuals"));
    }

    @Override
    protected void init() {
        int n = ModuleManager.ALL.size();
        int cols = (n + PER_COL - 1) / PER_COL;
        int totalW = cols * (BW + GAP) - GAP;
        int x0 = (width - totalW) / 2;
        top = height / 2 - (PER_COL * STEP) / 2 - 8;

        for (int i = 0; i < n; i++) {
            Module m = ModuleManager.ALL.get(i);
            int col = i / PER_COL, row = i % PER_COL;
            addDrawableChild(ButtonWidget.builder(label(m), b -> {
                m.enabled = !m.enabled;
                b.setMessage(label(m));
                ModuleManager.save();
            }).dimensions(x0 + col * (BW + GAP), top + row * STEP, BW, BH).build());
        }

        int by = top + PER_COL * STEP + 8;
        addDrawableChild(ButtonWidget.builder(Text.literal("Оптимизация: применить"),
                b -> Optimizer.apply(client)).dimensions(x0, by, BW, BH).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Оптимизация: откатить"),
                b -> Optimizer.revert(client)).dimensions(x0 + BW + GAP, by, BW, BH).build());
    }

    private static Text label(Module m) {
        return Text.literal((m.enabled ? "[+] " : "[ ] ") + m.name);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        float t = Math.min(1f, (System.currentTimeMillis() - opened) / 200f);
        float eased = 1f - (1f - t) * (1f - t);
        ctx.fill(0, 0, width, height, ((int) (150 * eased) << 24));
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "tlblf3 visuals", width / 2, top - 16, 0xFFFFFFFF);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // собственный затемняющий фон рисуется в render()
    }

    @Override
    public void close() {
        ModuleManager.save();
        super.close();
    }
}
