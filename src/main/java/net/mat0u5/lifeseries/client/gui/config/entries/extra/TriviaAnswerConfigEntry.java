package net.mat0u5.lifeseries.client.gui.config.entries.extra;

import net.mat0u5.lifeseries.client.config.LifeSeriesConfigGuiClient;
import net.mat0u5.lifeseries.config.LifeSeriesConfigTypes;
import net.mat0u5.matlib.client.gui.config.entries.ConfigEntry;
import net.mat0u5.matlib.client.gui.config.entries.ModifiableListEntry;
import net.mat0u5.matlib.client.render.RenderUtils;
import net.mat0u5.matlib.client.utils.TextColors;
import net.mat0u5.matlib.config.entry.ConfigGuiEntry;
import net.mat0u5.matlib.config.type.ConfigType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

//? if <= 1.21.6
//import net.minecraft.client.gui.screens.Screen;
//? if >= 1.21.9
import net.minecraft.client.Minecraft;
//? if >= 1.21.9
import net.minecraft.client.input.*;

public class TriviaAnswerConfigEntry extends ModifiableListEntry {

    String defaultText;
    String text;
    EditBox textField;
    Button setCorrectButton;
    private int maxTextFieldLength = 8192;
    public int answerIndex;
    boolean isCorrect;
    boolean defaultIsCorrect;

    public TriviaAnswerConfigEntry(ConfigGuiEntry guiEntry, String answer, int index, boolean isCorrect) {
        super(guiEntry);
        this.defaultText = answer;
        this.text = answer;
        this.answerIndex = index;
        this.isCorrect = isCorrect;
        this.defaultIsCorrect = isCorrect;
        textField = new EditBox(textRenderer, 0, 0, 30, 18, Component.empty());
        textField.setMaxLength(maxTextFieldLength);
        textField.setValue(answer);
        textField.setResponder(this::onChanged);
        //? if <= 1.20 {
        //textField.moveCursorToStart();
         //?} else {
        textField.moveCursorToStart(false);
        //?}

        setCorrectButton = Button.builder(Component.nullToEmpty("✔"), this::setCorrect)
                .bounds(0, 0, 16, 16)
                .build();
        setCorrectButton.setTooltip(Tooltip.create(Component.literal("Set as the correct answer.\nHold CTRL to select multiple answers, or to unselect them.")));
    }

    @Override
    protected void renderMainEntry(GuiGraphicsExtractor context, int x, int y, int width, int height, int mouseX, int mouseY, boolean hovered, float tickDelta) {
        int currentX = x + 25;

        Component questionText = Component.literal("Answer #"+answerIndex+":");
        RenderUtils.text(questionText,currentX, y+6).colored(isCorrect ? TextColors.PASTEL_LIME : TextColors.PASTEL_RED).render(context, textRenderer);
        currentX += textRenderer.width(questionText) + 5;

        setCorrectButton.setX(currentX);
        setCorrectButton.setY(y+2);
        setCorrectButton.active = !isCorrect || isControlDown();
        //~ renames_26_1_volatile
        setCorrectButton.extractRenderState(context, mouseX, mouseY, tickDelta);
        currentX += setCorrectButton.getWidth() + 5;

        textField.setY(y+1);
        textField.setX(currentX);
        textField.setWidth(resetButton.getX()-textField.getX()-10);
        textField.extractRenderState(context, mouseX, mouseY, tickDelta);
        //~ !renames_26_1_volatile
    }

    public void onChanged(String text) {
        this.text = textField.getValue();
        markChanged();
    }

    private static boolean isControlDown() {
        //? if <= 1.21.6 {
        /*return Screen.hasControlDown();
        *///?} else {
        return Minecraft.getInstance().hasControlDown();
        //?}
    }

    public void setCorrect(Button button) {
        if (isControlDown()) {
            isCorrect = !isCorrect;
            markChanged();
            return;
        }
        if (isCorrect) return;
        for (ConfigEntry entry : getSisterEntries()) {
            if (entry instanceof TriviaAnswerConfigEntry answerConfigEntry) {
                if (answerConfigEntry.isCorrect) {
                    answerConfigEntry.markChanged();
                    answerConfigEntry.isCorrect = false;
                }
            }
        }
        isCorrect = true;
        markChanged();
    }

    @Override
    public ConfigEntry getNewEntry() {
        return new TriviaAnswerConfigEntry(LifeSeriesConfigGuiClient.copyWithKey(inboundGuiEntry, this.fieldName.substring(0, this.fieldName.length()-1)+(this.answerIndex+1)), "Answer Text", this.answerIndex+1, false);
    }

    @Override
    public void deleteEntry(Button button) {
        List<ModifiableListEntry> sisterEntries = getSisterEntries();
        boolean needsToMakeOtherCorrect = isCorrect && sisterEntries.stream().noneMatch(entry -> entry instanceof TriviaAnswerConfigEntry answerConfigEntry && answerConfigEntry.isCorrect);
        int answerIndex = 0;
        for (ConfigEntry entry : sisterEntries) {
            answerIndex++;
            if (entry instanceof TriviaAnswerConfigEntry answerConfigEntry) {
                answerConfigEntry.answerIndex = answerIndex;
                if (needsToMakeOtherCorrect) {
                    needsToMakeOtherCorrect = false;
                    answerConfigEntry.isCorrect = true;
                }
            }
        }
        super.deleteEntry(button);
    }

    @Override
    public ConfigEntry preventZeroEntries() {
        ConfigEntry newEntry = super.preventZeroEntries();
        if (newEntry != null) {
            if (newEntry instanceof TriviaAnswerConfigEntry answerConfigEntry) {
                answerConfigEntry.isCorrect = isCorrect;
                answerConfigEntry.answerIndex = 1;
            }
        }
        return newEntry;
    }

    @Override
    public void resetToDefault() {
        textField.setValue(defaultText);
        if (isCorrect != defaultIsCorrect) {
            this.isCorrect = this.defaultIsCorrect;
            for (ConfigEntry entry : getSisterEntries()) {
                if (entry instanceof TriviaAnswerConfigEntry answerConfigEntry) {
                    answerConfigEntry.isCorrect = answerConfigEntry.defaultIsCorrect;
                }
            }
        }
    }

    @Override
    public boolean isModified() {
        if (!Objects.equals(textField.getValue(), defaultText)|| this.changedForever) return true;
        if (isCorrect != defaultIsCorrect) return true;
        return false;
    }

    @Override
    public boolean canReset() {
        return isModified();
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (!focused) {
            textField.setFocused(false);
            setCorrectButton.setFocused(false);
        }
    }

    @Override
    public int firstEntryHeightAdd() {
        return 0;
    }

    //? if <= 1.21.6 {
    /*@Override
    protected boolean mouseClickedEntry(double mouseX, double mouseY, int button) {
        boolean buttonClick = setCorrectButton.mouseClicked(mouseX, mouseY, button);
        boolean textFieldClick = textField.mouseClicked(mouseX, mouseY, button);
        setCorrectButton.setFocused(buttonClick);
        textField.setFocused(textFieldClick);
        if (textFieldClick || buttonClick) {
            return true;
        }
        return super.mouseClickedEntry(mouseX, mouseY, button);
    }

    @Override
    protected boolean keyPressedEntry(int keyCode, int scanCode, int modifiers) {
        if (textField.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        return super.keyPressedEntry(keyCode, scanCode, modifiers);
    }

    @Override
    protected boolean charTypedEntry(char chr, int modifiers) {
        if (textField.charTyped(chr, modifiers)) {
            return true;
        }
        return super.charTypedEntry(chr, modifiers);
    }
    *///?} else {
    @Override
    protected boolean mouseClickedEntry(MouseButtonEvent click, boolean doubled) {
        boolean buttonClick = setCorrectButton.mouseClicked(click, doubled);
        boolean textFieldClick = textField.mouseClicked(click, doubled);
        setCorrectButton.setFocused(buttonClick);
        textField.setFocused(textFieldClick);
        if (textFieldClick || buttonClick) {
            return true;
        }
        return super.mouseClickedEntry(click, doubled);
    }

    @Override
    protected boolean keyPressedEntry(KeyEvent input) {
        if (textField.keyPressed(input)) {
            return true;
        }
        return super.keyPressedEntry(input);
    }

    @Override
    protected boolean charTypedEntry(CharacterEvent input) {
        if (textField.charTyped(input)) {
            return true;
        }
        return super.charTypedEntry(input);
    }
    //?}

    @Override
    public ConfigType<?> getValueType() {
        return LifeSeriesConfigTypes.TRIVIA_ANSWER;
    }

    @Override
    public Optional<ConfigGuiEntry> onSave() {
        return Optional.empty();
    }
}
