package com.zimberkik.chatfilter;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.ArrayList;
import java.util.List;

public class ChatFilterScreen extends Screen {
    private final Screen parent;
    private TextFieldWidget spamInput;
    private TextFieldWidget findInput;
    private TextFieldWidget replaceInput;
    private TextFieldWidget exactInput;

    private int spamScroll = 0;
    private int replacerScroll = 0;
    private int exactScroll = 0;
    private static final int MAX_VISIBLE = 5; 

    public ChatFilterScreen(Screen parent) {
        super(Text.literal("Chat Filter v3.0"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        String s1 = spamInput != null ? spamInput.getText() : "";
        String s2 = findInput != null ? findInput.getText() : "";
        String s3 = replaceInput != null ? replaceInput.getText() : "";
        String s4 = exactInput != null ? exactInput.getText() : "";

        int cx = this.width / 2;
        int col1X = cx - 315;
        int col2X = cx - 95;
        int col3X = cx + 125;

        // ================= COLUMN 1: SPAM =================
        this.spamInput = new TextFieldWidget(this.textRenderer, col1X, 45, 130, 20, Text.literal("Spam"));
        this.spamInput.setMaxLength(500);
        this.spamInput.setText(s1);
        this.addDrawableChild(this.spamInput);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Add"), button -> {
            String val = spamInput.getText().trim();
            if (!val.isEmpty() && !ChatFilterMod.config.spamList.contains(val)) {
                ChatFilterMod.config.spamList.add(val);
                ChatFilterMod.config.save();
                spamInput.setText("");
                spamScroll = Math.max(0, ChatFilterMod.config.spamList.size() - MAX_VISIBLE);
                this.clearAndInit();
            }
        }).dimensions(col1X + 135, 45, 60, 20).build());

        List<String> spamList = new ArrayList<>(ChatFilterMod.config.spamList);
        for (int i = 0; i < Math.min(spamList.size(), MAX_VISIBLE); i++) {
            int actualIndex = i + spamScroll;
            if (actualIndex >= spamList.size()) break;
            String word = spamList.get(actualIndex);
            int y = 75 + (i * 22);
            
            this.addDrawableChild(ButtonWidget.builder(Text.literal("- " + word).formatted(Formatting.RED), button -> {
                ChatFilterMod.config.spamList.remove(word);
                ChatFilterMod.config.save();
                this.clearAndInit();
            }).dimensions(col1X, y, 195, 20).build());
        }

        if (spamScroll > 0) this.addDrawableChild(ButtonWidget.builder(Text.literal("^"), b -> { spamScroll--; this.clearAndInit(); }).dimensions(col1X + 50, 190, 40, 20).build());
        if (spamScroll + MAX_VISIBLE < spamList.size()) this.addDrawableChild(ButtonWidget.builder(Text.literal("v"), b -> { spamScroll++; this.clearAndInit(); }).dimensions(col1X + 105, 190, 40, 20).build());

        // ================= COLUMN 2: REPLACER =================
        this.findInput = new TextFieldWidget(this.textRenderer, col2X, 45, 95, 20, Text.literal("Find"));
        this.findInput.setMaxLength(500);
        this.findInput.setText(s2);
        
        this.replaceInput = new TextFieldWidget(this.textRenderer, col2X + 100, 45, 95, 20, Text.literal("Replace"));
        this.replaceInput.setMaxLength(500);
        this.replaceInput.setText(s3);
        
        this.addDrawableChild(this.findInput);
        this.addDrawableChild(this.replaceInput);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Add Pair"), button -> {
            String find = findInput.getText().trim();
            String repl = replaceInput.getText().trim();
            if (!find.isEmpty() && !repl.isEmpty()) {
                ChatFilterMod.config.replacerMap.put(find, repl);
                ChatFilterMod.config.save();
                findInput.setText("");
                replaceInput.setText("");
                replacerScroll = Math.max(0, ChatFilterMod.config.replacerMap.size() - MAX_VISIBLE);
                this.clearAndInit();
            }
        }).dimensions(col2X, 70, 195, 20).build());

        List<String> keys = new ArrayList<>(ChatFilterMod.config.replacerMap.keySet());
        for (int i = 0; i < Math.min(keys.size(), MAX_VISIBLE); i++) {
            int actualIndex = i + replacerScroll;
            if (actualIndex >= keys.size()) break;
            String key = keys.get(actualIndex);
            String val = ChatFilterMod.config.replacerMap.get(key);
            int y = 100 + (i * 22);

            this.addDrawableChild(ButtonWidget.builder(Text.literal(key + " -> " + val).formatted(Formatting.YELLOW), button -> {
                ChatFilterMod.config.replacerMap.remove(key);
                ChatFilterMod.config.save();
                this.clearAndInit();
            }).dimensions(col2X, y, 195, 20).build());
        }

        if (replacerScroll > 0) this.addDrawableChild(ButtonWidget.builder(Text.literal("^"), b -> { replacerScroll--; this.clearAndInit(); }).dimensions(col2X + 50, 215, 40, 20).build());
        if (replacerScroll + MAX_VISIBLE < keys.size()) this.addDrawableChild(ButtonWidget.builder(Text.literal("v"), b -> { replacerScroll++; this.clearAndInit(); }).dimensions(col2X + 105, 215, 40, 20).build());

        // ================= COLUMN 3: EXACT MATCH =================
        this.exactInput = new TextFieldWidget(this.textRenderer, col3X, 45, 130, 20, Text.literal("Exact Msg"));
        this.exactInput.setMaxLength(500);
        this.exactInput.setText(s4);
        this.addDrawableChild(this.exactInput);

        this.addDrawableChild(ButtonWidget.builder(Text.literal("Add"), button -> {
            String val = exactInput.getText().trim();
            if (!val.isEmpty() && !ChatFilterMod.config.exactMatchList.contains(val)) {
                ChatFilterMod.config.exactMatchList.add(val);
                ChatFilterMod.config.save();
                exactInput.setText("");
                exactScroll = Math.max(0, ChatFilterMod.config.exactMatchList.size() - MAX_VISIBLE);
                this.clearAndInit();
            }
        }).dimensions(col3X + 135, 45, 60, 20).build());

        List<String> exactList = new ArrayList<>(ChatFilterMod.config.exactMatchList);
        for (int i = 0; i < Math.min(exactList.size(), MAX_VISIBLE); i++) {
            int actualIndex = i + exactScroll;
            if (actualIndex >= exactList.size()) break;
            String word = exactList.get(actualIndex);
            int y = 75 + (i * 22);
            
            this.addDrawableChild(ButtonWidget.builder(Text.literal("- " + word).formatted(Formatting.GOLD), button -> {
                ChatFilterMod.config.exactMatchList.remove(word);
                ChatFilterMod.config.save();
                this.clearAndInit();
            }).dimensions(col3X, y, 195, 20).build());
        }

        if (exactScroll > 0) this.addDrawableChild(ButtonWidget.builder(Text.literal("^"), b -> { exactScroll--; this.clearAndInit(); }).dimensions(col3X + 50, 190, 40, 20).build());
        if (exactScroll + MAX_VISIBLE < exactList.size()) this.addDrawableChild(ButtonWidget.builder(Text.literal("v"), b -> { exactScroll++; this.clearAndInit(); }).dimensions(col3X + 105, 190, 40, 20).build());

        // ================= BOTTOM BUTTONS =================
        int bottomY = this.height - 30;

        this.addDrawableChild(ButtonWidget.builder(getReplacerButtonText(), button -> {
            ChatFilterMod.config.replacerEnabled = !ChatFilterMod.config.replacerEnabled;
            ChatFilterMod.config.save();
            button.setMessage(getReplacerButtonText());
        }).dimensions(cx - 220, bottomY, 150, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.translatable("gui.done"), button -> this.client.setScreen(parent))
                .dimensions(cx - 50, bottomY, 100, 20).build());

        this.addDrawableChild(ButtonWidget.builder(getSelfButtonText(), button -> {
            ChatFilterMod.config.filterSelf = !ChatFilterMod.config.filterSelf;
            ChatFilterMod.config.save();
            button.setMessage(getSelfButtonText());
        }).dimensions(cx + 70, bottomY, 150, 20).build());
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int cx = this.width / 2;
        int col1X = cx - 315;
        int col2X = cx - 95;
        int col3X = cx + 125;

        if (mouseX >= col1X && mouseX <= col1X + 195) {
            if (verticalAmount > 0 && spamScroll > 0) { spamScroll--; this.clearAndInit(); return true; }
            else if (verticalAmount < 0 && spamScroll + MAX_VISIBLE < ChatFilterMod.config.spamList.size()) { spamScroll++; this.clearAndInit(); return true; }
        }
        if (mouseX >= col2X && mouseX <= col2X + 195) {
            if (verticalAmount > 0 && replacerScroll > 0) { replacerScroll--; this.clearAndInit(); return true; }
            else if (verticalAmount < 0 && replacerScroll + MAX_VISIBLE < ChatFilterMod.config.replacerMap.size()) { replacerScroll++; this.clearAndInit(); return true; }
        }
        if (mouseX >= col3X && mouseX <= col3X + 195) {
            if (verticalAmount > 0 && exactScroll > 0) { exactScroll--; this.clearAndInit(); return true; }
            else if (verticalAmount < 0 && exactScroll + MAX_VISIBLE < ChatFilterMod.config.exactMatchList.size()) { exactScroll++; this.clearAndInit(); return true; }
        }

        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    private Text getReplacerButtonText() {
        return Text.literal("Replacer: ").append(ChatFilterMod.config.replacerEnabled ? Text.literal("ON").formatted(Formatting.GREEN) : Text.literal("OFF").formatted(Formatting.RED));
    }

    private Text getSelfButtonText() {
        return Text.literal("Filter Self: ").append(ChatFilterMod.config.filterSelf ? Text.literal("ON").formatted(Formatting.GREEN) : Text.literal("OFF").formatted(Formatting.RED));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        
        int cx = this.width / 2;
        int col1X = cx - 315;
        int col2X = cx - 95;
        int col3X = cx + 125;
        
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, cx, 10, 0xFFFFFFFF);
        
        // Обновили заголовки под новые места
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("1. Block by word").formatted(Formatting.RED), col1X + 97, 28, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("2. Replace by word").formatted(Formatting.YELLOW), col2X + 97, 28, 0xFFFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer, Text.literal("3. Block by exact match").formatted(Formatting.GOLD), col3X + 97, 28, 0xFFFFFFFF);
    }
}