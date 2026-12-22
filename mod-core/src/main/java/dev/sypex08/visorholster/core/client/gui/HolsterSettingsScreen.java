package dev.sypex08.visorholster.core.client.gui;

import dev.sypex08.visorholster.core.client.gui.widgets.IntSlider;
import dev.sypex08.visorholster.core.client.input.HolsterInputListener;
import dev.sypex08.visorholster.core.client.input.action.HolsterInteractAction;
import dev.sypex08.visorholster.core.client.settings.HolsterClientSettings;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.vmstudio.visor.api.compatibility.mcversion.McVersionClientUtils;

import java.util.function.IntConsumer;
import java.util.function.IntFunction;

public class HolsterSettingsScreen extends Screen {

    private static final String SETTINGS_KEY = "visor_holster.settings.";
    private static final int MENU_WIDTH = 300;
    private static final int BUTTON_HEIGHT = 20;
    private static final int COLUMN_GAP = 6;
    private static final int ROW_STEP = 24;
    private static final int TITLE_SPACE = 20;
    private static final int FOOTER_SPACE = 6;

    private final Screen parent;
    private boolean appearanceOpen;

    public HolsterSettingsScreen(Screen parent) {
        super(label("title"));

        this.parent = parent;
    }

    @Override
    protected void init() {
        int menuWidth = Math.min(MENU_WIDTH, this.width - 16);
        int columnWidth = (menuWidth - COLUMN_GAP) / 2;
        int left = (this.width - menuWidth) / 2;
        int right = left + columnWidth + COLUMN_GAP;

        int settingsRows = appearanceOpen ? 3 : 4;
        int menuHeight = TITLE_SPACE + settingsRows * ROW_STEP + FOOTER_SPACE + BUTTON_HEIGHT;
        int top = Math.max(4, (this.height - menuHeight) / 2);
        int firstRow = top + TITLE_SPACE;

        Component heading = appearanceOpen ? label("appearance_title") : title;
        addRenderableOnly(new StringWidget(left, top, menuWidth, 12, heading, this.font));

        if (appearanceOpen) {
            addAppearanceSettings(left, right, firstRow, columnWidth);
        } else {
            addHolsterSettings(left, right, firstRow, columnWidth);
        }

        Component closeText = appearanceOpen ? CommonComponents.GUI_BACK : CommonComponents.GUI_DONE;
        int footerY = firstRow + settingsRows * ROW_STEP + FOOTER_SPACE;
        int closeX = (this.width - columnWidth) / 2;
        addButton(closeText, closeX, footerY, columnWidth, button -> onClose());
    }

    private void addHolsterSettings(int left, int right, int firstRow, int columnWidth) {
        addButton(enabledMessage(), left, firstRow, columnWidth, button -> {
            HolsterClientSettings.setEnabled(!HolsterClientSettings.isEnabled());
            HolsterInputListener.clearTouchingSlots();

            button.setMessage(enabledMessage());
        });

        addButton(holsterCountMessage(), right, firstRow, columnWidth, button -> {
            int count = HolsterClientSettings.getHolsterCount();
            int maxCount = HolsterClientSettings.getHolsterPositionCount();
            int nextCount = count < maxCount ? count + 1 : 1;

            HolsterClientSettings.setHolsterCount(nextCount);
            button.setMessage(holsterCountMessage());
        });

        int secondRow = firstRow + ROW_STEP;
        addSlider(
                left, secondRow, columnWidth,
                -100, 100, (int) HolsterClientSettings.getHeight(),
                value -> label("height", value),
                HolsterClientSettings::setHeight
        );

        Button editModeButton = addButton(editModeMessage(), right, secondRow, columnWidth, button -> {
            HolsterClientSettings.setEditMode(!HolsterClientSettings.isEditMode());
            button.setMessage(editModeMessage());
        });
        editModeButton.setTooltip(Tooltip.create(label("edit_mode_hint")));

        int thirdRow = secondRow + ROW_STEP;

        addSlider(
                left, thirdRow, columnWidth,
                HolsterClientSettings.MIN_HOLSTER_SIZE,
                HolsterClientSettings.MAX_HOLSTER_SIZE,
                HolsterClientSettings.getHolsterSize(),
                value -> label("size", value),
                HolsterClientSettings::setHolsterSize
        );

        Button interactModeButton = addButton(interactionModeMessage(), right, thirdRow, columnWidth, button -> {
            HolsterClientSettings.setButtonInteractMode(!HolsterClientSettings.isButtonInteractMode());
            button.setMessage(interactionModeMessage());
        });
        interactModeButton.setTooltip(Tooltip.create(label("interact_mode_hint")));

        int fourthRow = thirdRow + ROW_STEP;

        addButton(label("reset_positions"), left, fourthRow, columnWidth, button -> {
            HolsterClientSettings.resetHolsterPositions();
            HolsterClientSettings.save();
        });

        addButton(label("appearance"), right, fourthRow, columnWidth, button -> {
            appearanceOpen = true;
            HolsterClientSettings.save();
            rebuildWidgets();
        });

    }

    private void addAppearanceSettings(int left, int right, int firstRow, int columnWidth) {
        addSlider(
                left, firstRow, columnWidth,
                0, 255, HolsterClientSettings.getRed(),
                value -> label("red", value),
                HolsterClientSettings::setRed
        );

        addSlider(
                right, firstRow, columnWidth,
                0, 255, HolsterClientSettings.getGreen(),
                value -> label("green", value),
                HolsterClientSettings::setGreen
        );

        int secondRow = firstRow + ROW_STEP;
        addSlider(
                left, secondRow, columnWidth,
                0, 255, HolsterClientSettings.getBlue(),
                value -> label("blue", value),
                HolsterClientSettings::setBlue
        );

        addSlider(
                right, secondRow, columnWidth,
                0, 255, HolsterClientSettings.getAlpha(),
                value -> label("opacity", Math.round(value * 100f / 255)),
                HolsterClientSettings::setAlpha
        );

        int thirdRow = secondRow + ROW_STEP;
        addButton(previewMessage(), left, thirdRow, columnWidth, button -> {
            HolsterClientSettings.setPreview(!HolsterClientSettings.isPreview());
            button.setMessage(previewMessage());
        });

        addButton(label("reset_colors"), right, thirdRow, columnWidth, button -> {
            HolsterClientSettings.resetColors();
            rebuildWidgets();
        });
    }

    private Button addButton(Component message, int x, int y, int width, Button.OnPress onPress) {
        return addRenderableWidget(Button.builder(message, onPress)
                .bounds(x, y, width, BUTTON_HEIGHT)
                .build());
    }

    private void addSlider(
            int x,
            int y,
            int width,
            int min,
            int max,
            int value,
            IntFunction<Component> message,
            IntConsumer setter
    ) {
        addRenderableWidget(new IntSlider(
                x, y, width, BUTTON_HEIGHT,
                min, max, value,
                message, setter
        ));
    }

    private static Component label(String key, Object... args) {
        return Component.translatable(SETTINGS_KEY + key, args);
    }

    private static Component enabledMessage() {
        return label(HolsterClientSettings.isEnabled() ? "enabled" : "disabled");
    }

    private static Component holsterCountMessage() {
        return label("holster_count", HolsterClientSettings.getHolsterCount());
    }

    private static Component editModeMessage() {
        return label(HolsterClientSettings.isEditMode() ? "edit_mode_on" : "edit_mode_off");
    }

    private static Component interactionModeMessage(){
        return label(HolsterClientSettings.isButtonInteractMode() ? "interact_mode_button" : "interact_mode_touch");
    }

    private static Component previewMessage() {
        return label(HolsterClientSettings.isPreview() ? "preview_on" : "preview_off");
    }

    @Override
    public void onClose() {
        if (appearanceOpen) {
            appearanceOpen = false;
            rebuildWidgets();
            return;
        }

        McVersionClientUtils.setScreen(parent);
        HolsterClientSettings.save();
    }
}
