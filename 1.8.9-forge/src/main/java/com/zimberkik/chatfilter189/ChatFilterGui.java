package com.zimberkik.chatfilter189;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ChatFilterGui extends GuiScreen {
    private final GuiScreen parentScreen;
    private GuiTextField spamInput, exactInput, findInput, replaceInput;
    private GuiButton btnReplacer, btnSelf, btnDone;
    
    private int spamScroll = 0, exactScroll = 0, replacerScroll = 0;
    private static final int MAX_VISIBLE = 5;

    public ChatFilterGui(GuiScreen parentScreen) {
        this.parentScreen = parentScreen;
    }

    public ChatFilterGui() {
        this(null);
    }

    private int getCol1X() { return this.width / 2 - 320; }
    private int getCol2X() { return this.width / 2 - 70; }
    private int getCol3X() { return this.width / 2 + 190; }

    @Override
    public void initGui() {
        this.buttonList.clear();

        // --- ПРЕДОХРАНИТЕЛЬ ОТ КРАША ПРИ УДАЛЕНИИ ---
        if (spamScroll > Math.max(0, ChatFilterConfig.spamList.size() - MAX_VISIBLE)) {
            spamScroll = Math.max(0, ChatFilterConfig.spamList.size() - MAX_VISIBLE);
        }
        if (exactScroll > Math.max(0, ChatFilterConfig.exactMatchList.size() - MAX_VISIBLE)) {
            exactScroll = Math.max(0, ChatFilterConfig.exactMatchList.size() - MAX_VISIBLE);
        }
        if (replacerScroll > Math.max(0, ChatFilterConfig.replacerMap.size() - MAX_VISIBLE)) {
            replacerScroll = Math.max(0, ChatFilterConfig.replacerMap.size() - MAX_VISIBLE);
        }
        // ---------------------------------------------

        int cx = this.width / 2;
        int col1 = getCol1X();
        int col2 = getCol2X();
        int col3 = getCol3X();

        // ================= ЛЕВАЯ КОЛОНКА (СПАМ) =================
        this.spamInput = new GuiTextField(0, this.fontRendererObj, col1, 50, 130, 20);
        this.buttonList.add(new GuiButton(10, col1 + 140, 50, 40, 20, "Add"));

        // ================= ЦЕНТРАЛЬНАЯ КОЛОНКА (ЗАМЕНА) =================
        this.findInput = new GuiTextField(2, this.fontRendererObj, col2, 50, 70, 20);
        this.replaceInput = new GuiTextField(3, this.fontRendererObj, col2 + 70, 50, 70, 20);
        this.buttonList.add(new GuiButton(12, col2, 75, 140, 20, "Add Pair"));

        // ================= ПРАВАЯ КОЛОНКА (ТОЧНОЕ СОВПАДЕНИЕ) =================
        this.exactInput = new GuiTextField(1, this.fontRendererObj, col3, 50, 130, 20);
        this.buttonList.add(new GuiButton(11, col3 + 140, 50, 40, 20, "Add"));

        // ================= НИЖНИЕ КНОПКИ =================
        this.btnReplacer = new GuiButton(20, cx - 220, this.height - 30, 140, 20, "Replacer: " + (ChatFilterConfig.replacerEnabled ? "ON" : "OFF"));
        this.btnSelf = new GuiButton(21, cx + 80, this.height - 30, 140, 20, "Self: " + (ChatFilterConfig.filterSelf ? "ON" : "OFF"));
        this.btnDone = new GuiButton(22, cx - 50, this.height - 30, 100, 20, "Done");
        
        this.buttonList.add(btnReplacer);
        this.buttonList.add(btnSelf);
        this.buttonList.add(btnDone);

        // ================= СТРЕЛКИ СКРОЛЛА =================
        if (spamScroll > 0) this.buttonList.add(new GuiButton(100, col1, 195, 30, 20, "^"));
        if (spamScroll + MAX_VISIBLE < ChatFilterConfig.spamList.size()) this.buttonList.add(new GuiButton(101, col1 + 40, 195, 30, 20, "v"));
        
        if (replacerScroll > 0) this.buttonList.add(new GuiButton(104, col2 + 20, 215, 30, 20, "^"));
        if (replacerScroll + MAX_VISIBLE < ChatFilterConfig.replacerMap.size()) this.buttonList.add(new GuiButton(105, col2 + 90, 215, 30, 20, "v"));
        
        if (exactScroll > 0) this.buttonList.add(new GuiButton(102, col3, 195, 30, 20, "^"));
        if (exactScroll + MAX_VISIBLE < ChatFilterConfig.exactMatchList.size()) this.buttonList.add(new GuiButton(103, col3 + 40, 195, 30, 20, "v"));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();
        
        int cx = this.width / 2;
        int col1 = getCol1X();
        int col2 = getCol2X();
        int col3 = getCol3X();

        // Заголовки
        this.drawCenteredString(fontRendererObj, "Chat Filter v3.0", cx, 15, 0xFFFFFF);
        this.drawCenteredString(fontRendererObj, "§c1. Block by word", col1 + 90, 35, 0xFFFFFF);
        this.drawCenteredString(fontRendererObj, "§e2. Replace by word", col2 + 70, 35, 0xFFFFFF);
        this.drawCenteredString(fontRendererObj, "§63. Block by exact match", col3 + 90, 35, 0xFFFFFF);

        this.spamInput.drawTextBox();
        this.findInput.drawTextBox();
        this.replaceInput.drawTextBox();
        this.exactInput.drawTextBox();

        // --- ИСПРАВЛЕННЫЕ ЦИКЛЫ ОТРИСОВКИ ---
        for (int i = 0; i < Math.min(ChatFilterConfig.spamList.size() - spamScroll, MAX_VISIBLE); i++) {
            int y = 90 + i * 20;
            boolean hover = isHovered(mouseX, mouseY, col1, y - 2, 130, 10);
            this.drawString(fontRendererObj, (hover ? "§c[X] " : "§7- ") + ChatFilterConfig.spamList.get(i + spamScroll), col1, y, 0xFFFFFF);
        }

        int idx = 0;
        for (Map.Entry<String, String> entry : ChatFilterConfig.replacerMap.entrySet()) {
            if (idx >= replacerScroll && idx < replacerScroll + MAX_VISIBLE) {
                int y = 110 + (idx - replacerScroll) * 20;
                boolean hover = isHovered(mouseX, mouseY, col2, y - 2, 140, 10);
                this.drawString(fontRendererObj, (hover ? "§c[X] " : "§7- ") + entry.getKey() + " -> " + entry.getValue(), col2, y, 0xFFFFFF);
            }
            idx++;
        }
        
        for (int i = 0; i < Math.min(ChatFilterConfig.exactMatchList.size() - exactScroll, MAX_VISIBLE); i++) {
            int y = 90 + i * 20;
            boolean hover = isHovered(mouseX, mouseY, col3, y - 2, 130, 10);
            this.drawString(fontRendererObj, (hover ? "§c[X] " : "§7- ") + ChatFilterConfig.exactMatchList.get(i + exactScroll), col3, y, 0xFFFFFF);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        this.spamInput.mouseClicked(mouseX, mouseY, mouseButton);
        this.findInput.mouseClicked(mouseX, mouseY, mouseButton);
        this.replaceInput.mouseClicked(mouseX, mouseY, mouseButton);
        this.exactInput.mouseClicked(mouseX, mouseY, mouseButton);

        int col1 = getCol1X();
        int col2 = getCol2X();
        int col3 = getCol3X();

        // --- ИСПРАВЛЕННЫЙ ЦИКЛ УДАЛЕНИЯ СПАМА ---
        for (int i = 0; i < Math.min(ChatFilterConfig.spamList.size() - spamScroll, MAX_VISIBLE); i++) {
            if (isHovered(mouseX, mouseY, col1, 90 + i * 20 - 2, 130, 10)) {
                ChatFilterConfig.spamList.remove(i + spamScroll);
                ChatFilterConfig.save();
                initGui();
                return;
            }
        }

        // Удаление Замены
        List<String> keys = new ArrayList<>(ChatFilterConfig.replacerMap.keySet());
        for (int i = 0; i < Math.min(keys.size() - replacerScroll, MAX_VISIBLE); i++) {
            int actualIndex = i + replacerScroll;
            if (isHovered(mouseX, mouseY, col2, 110 + i * 20 - 2, 140, 10)) {
                ChatFilterConfig.replacerMap.remove(keys.get(actualIndex));
                ChatFilterConfig.save();
                initGui();
                return;
            }
        }

        // --- ИСПРАВЛЕННЫЙ ЦИКЛ УДАЛЕНИЯ ТОЧНОГО СОВПАДЕНИЯ ---
        for (int i = 0; i < Math.min(ChatFilterConfig.exactMatchList.size() - exactScroll, MAX_VISIBLE); i++) {
            if (isHovered(mouseX, mouseY, col3, 90 + i * 20 - 2, 130, 10)) {
                ChatFilterConfig.exactMatchList.remove(i + exactScroll);
                ChatFilterConfig.save();
                initGui();
                return;
            }
        }
    }

    private boolean isHovered(int mouseX, int mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case 10: 
                if (!spamInput.getText().trim().isEmpty() && !ChatFilterConfig.spamList.contains(spamInput.getText().trim())) {
                    ChatFilterConfig.spamList.add(spamInput.getText().trim());
                    ChatFilterConfig.save();
                    spamInput.setText("");
                    initGui();
                }
                break;
            case 12: 
                if (!findInput.getText().trim().isEmpty() && !replaceInput.getText().trim().isEmpty()) {
                    ChatFilterConfig.replacerMap.put(findInput.getText().trim(), replaceInput.getText().trim());
                    ChatFilterConfig.save();
                    findInput.setText("");
                    replaceInput.setText("");
                    initGui();
                }
                break;
            case 11: 
                if (!exactInput.getText().trim().isEmpty() && !ChatFilterConfig.exactMatchList.contains(exactInput.getText().trim())) {
                    ChatFilterConfig.exactMatchList.add(exactInput.getText().trim());
                    ChatFilterConfig.save();
                    exactInput.setText("");
                    initGui();
                }
                break;
            case 20: 
                ChatFilterConfig.replacerEnabled = !ChatFilterConfig.replacerEnabled;
                ChatFilterConfig.save();
                btnReplacer.displayString = "Replacer: " + (ChatFilterConfig.replacerEnabled ? "ON" : "OFF");
                break;
            case 21: 
                ChatFilterConfig.filterSelf = !ChatFilterConfig.filterSelf;
                ChatFilterConfig.save();
                btnSelf.displayString = "Self: " + (ChatFilterConfig.filterSelf ? "ON" : "OFF");
                break;
            case 22: 
                this.mc.displayGuiScreen(this.parentScreen);
                break;
            case 100: spamScroll--; initGui(); break;
            case 101: spamScroll++; initGui(); break;
            case 102: exactScroll--; initGui(); break;
            case 103: exactScroll++; initGui(); break;
            case 104: replacerScroll--; initGui(); break;
            case 105: replacerScroll++; initGui(); break;
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        super.keyTyped(typedChar, keyCode);
        this.spamInput.textboxKeyTyped(typedChar, keyCode);
        this.findInput.textboxKeyTyped(typedChar, keyCode);
        this.replaceInput.textboxKeyTyped(typedChar, keyCode);
        this.exactInput.textboxKeyTyped(typedChar, keyCode);
    }
}