package io.github.eat_ram.cntrafficsymbols.core.client.screen;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import io.github.eat_ram.cntrafficsymbols.core.client.gui.DropdownWidget;
import io.github.eat_ram.cntrafficsymbols.core.client.gui
       .NumericTextFieldWidget;
import io.github.eat_ram.cntrafficsymbols.core.network
       .UpdateTrafficLightGroupPayload;
import io.github.eat_ram.cntrafficsymbols.core.struct.LampSignal;
import io.github.eat_ram.cntrafficsymbols.core.struct.PatternTypes;
import io.github.eat_ram.cntrafficsymbols.core.struct.TimingMode;
import io.github.eat_ram.cntrafficsymbols.core.traffic.LightConfig;
import io.github.eat_ram.cntrafficsymbols.core.traffic.StageState;
import io.github.eat_ram.cntrafficsymbols.core.traffic.TrafficLightGroup;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.block.BlockState;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.CheckboxWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static io.github.eat_ram.cntrafficsymbols.core.client.helper.I18nHelper
              .tagTr;
import static io.github.eat_ram.cntrafficsymbols.core.helper.String2McText
              .tagStyle;

public class TrafficLightConfigScreen extends Screen {
    private static final int LEFT_PANEL_WIDTH = 70;

    private static Text getPatternText(byte pattern) {
        String str = PatternTypes.get(pattern);
        if (str == null) {
            return Text.literal("Pattern " + pattern);
        }
        int colon = str.indexOf(':');
        String ns =
        colon != -1 ? str.substring(0, colon) : "cntrafficsymbols_core";
        String path = colon != -1 ? str.substring(colon + 1) : str;
        return tagTr("pattern." + ns + "." + path.replace('/', '.'));
    }

    public static @Nullable Identifier getPatternTexture(byte pattern) {
        String str = PatternTypes.get(pattern);
        if (str == null) {
            return null;
        }
        int colon = str.indexOf(':');
        String ns =
        colon != -1 ? str.substring(0, colon) : "cntrafficsymbols_core";
        String path = colon != -1 ? str.substring(colon + 1) : str;
        return Identifier.of(
            ns, "textures/entity/traffic_light/" + path + ".png"
        );
    }

    private static String getSignalString(@NotNull LampSignal signal) {
        return I18n.translate("gui.cntrafficsymbols_core.signal." +
                              signal.asString());
    }

    private static void drawLine(
        @NotNull DrawContext context, int x0, int y0, int x1, int y1, int color
    ) {
        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;
        int curX = x0;
        int curY = y0;
        while (true) {
            context.fill(curX, curY, curX + 1, curY + 1, color);
            if (curX == x1 && curY == y1) {
                break;
            }
            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                curX += sx;
            }
            if (e2 < dx) {
                err += dx;
                curY += sy;
            }
        }
    }

    private final @NotNull TrafficLightGroup group;
    private final @NotNull BlockPos initialPos;

    private int selectedStageIndex = 0;
    private BlockPos selectedLightPos;

    // Top toolbar widgets
    private TextFieldWidget nameField;
    private ButtonWidget modeButton;
    private NumericTextFieldWidget redThresholdField;
    private NumericTextFieldWidget yellowThresholdField;
    private NumericTextFieldWidget greenThresholdField;
    private NumericTextFieldWidget totalCycleField;
    private CheckboxWidget syncDayNightCbox;
    private CheckboxWidget redYellowCbox;
    private CheckboxWidget extendedSecondsCbox;

    // Left stage list widgets
    private final @NotNull List<ClickableWidget> stageWidgets =
    new ArrayList<>();
    private NumericTextFieldWidget stageDurationField;
    private int stageScrollOffset = 0;

    // Right attribute panel widgets
    private final @NotNull List<ClickableWidget> unitWidgets =
    new ArrayList<>();

    // Canvas layout bounds
    private int canvasX;
    private int canvasY;
    private int canvasW;
    private int canvasH;

    public TrafficLightConfigScreen(
        @NotNull TrafficLightGroup group, @NotNull BlockPos initialPos
    ) {
        super(tagTr("gui.cntrafficsymbols_core.traffic_light_config"));
        this.group = group;
        this.initialPos = initialPos;
    }

    @Override
    protected void init() {
        if (this.selectedLightPos == null) {
            Map<BlockPos, LightConfig> lights = this.group.getLights();
            if (lights.containsKey(this.initialPos)) {
                this.selectedLightPos = this.initialPos;
            } else if (!lights.isEmpty()) {
                this.selectedLightPos = lights.keySet().iterator().next();
            } else {
                Map<BlockPos, BlockPos> cdb =
                this.group.getCountdownBindings();
                if (!cdb.isEmpty()) {
                    this.selectedLightPos = cdb.keySet().iterator().next();
                }
            }
        }

        int size = this.group.getStages().size();
        if (this.selectedStageIndex >= size) {
            this.selectedStageIndex = size > 0 ? size - 1 : 0;
        }

        int row1Y = 18;
        int row2Y = 37;

        // Group name field
        this.nameField = new TextFieldWidget(
            this.textRenderer, 6, row1Y, 86, 16,
            tagTr("gui.cntrafficsymbols_core.group_name")
        );
        this.nameField.setText(this.group.getName());
        this.nameField.setMaxLength(32);
        this.nameField
        .setTooltip(Tooltip.of(tagTr("gui.cntrafficsymbols_core.group_name")));
        this.addDrawableChild(this.nameField);

        // Timing mode button
        this.modeButton = ButtonWidget.builder(
            this.getModeText(), b -> this.toggleTimingMode()
        ).dimensions(96, row1Y, 78, 16).build();
        this.addDrawableChild(this.modeButton);

        // Total cycle field (in instant mode)
        this.totalCycleField = new NumericTextFieldWidget(
            this.textRenderer, 178, row1Y, 32, 16,
            tagTr("gui.cntrafficsymbols_core.cycle_duration"), false, false
        );
        this.totalCycleField
        .setText(Integer.toString(this.group.getTotalCycleTicks() / 20));
        this.totalCycleField.setMaxLength(4);
        this.totalCycleField.setTooltip(Tooltip.of(
            tagTr("gui.cntrafficsymbols_core.cycle_duration")
        ));
        this.totalCycleField.setChangedListener(this::onTotalCycleChanged);
        TimingMode tMode = this.group.getTimingMode();
        this.totalCycleField
        .setVisible(tMode == TimingMode.RELATIVE_ABSOLUTE_INSTANT);
        this.addDrawableChild(this.totalCycleField);

        // Countdown threshold fields (Red, Yellow, Green separate)
        int threshX =
        tMode == TimingMode.RELATIVE_ABSOLUTE_INSTANT ? 214 : 178;
        int redX = threshX;
        int yellowX = threshX + 34;
        int greenX = threshX + 68;

        this.redThresholdField = new NumericTextFieldWidget(
            this.textRenderer, redX, row1Y, 30, 16,
            tagTr("gui.cntrafficsymbols_core.red_threshold"), false, false
        );
        this.redThresholdField
        .setText(Integer.toString(this.group.getRedCountdownThreshold()));
        this.redThresholdField.setMaxLength(4);
        this.redThresholdField.setTooltip(Tooltip.of(
            tagTr("gui.cntrafficsymbols_core.red_threshold")
        ));
        this.redThresholdField.setChangedListener(this::onRedThresholdChanged);
        this.addDrawableChild(this.redThresholdField);

        this.yellowThresholdField = new NumericTextFieldWidget(
            this.textRenderer, yellowX, row1Y, 30, 16,
            tagTr("gui.cntrafficsymbols_core.yellow_threshold"), false, false
        );
        this.yellowThresholdField
        .setText(Integer.toString(this.group.getYellowCountdownThreshold()));
        this.yellowThresholdField.setMaxLength(4);
        this.yellowThresholdField.setTooltip(Tooltip.of(
            tagTr("gui.cntrafficsymbols_core.yellow_threshold")
        ));
        this.yellowThresholdField
        .setChangedListener(this::onYellowThresholdChanged);
        this.addDrawableChild(this.yellowThresholdField);

        this.greenThresholdField = new NumericTextFieldWidget(
            this.textRenderer, greenX, row1Y, 30, 16,
            tagTr("gui.cntrafficsymbols_core.green_threshold"), false, false
        );
        this.greenThresholdField
        .setText(Integer.toString(this.group.getGreenCountdownThreshold()));
        this.greenThresholdField.setMaxLength(4);
        this.greenThresholdField.setTooltip(Tooltip.of(
            tagTr("gui.cntrafficsymbols_core.green_threshold")
        ));
        this.greenThresholdField
        .setChangedListener(this::onGreenThresholdChanged);
        this.addDrawableChild(this.greenThresholdField);

        // Checkboxes on Row 2 (and wrapped to Row 3 if width is constrained)
        this.syncDayNightCbox = CheckboxWidget.builder(
            tagTr("gui.cntrafficsymbols_core.sync_day_night"),
            this.textRenderer
        ).checked(this.group.syncWithDayNight)
         .callback((cb, val) -> this.group.syncWithDayNight = val).build();

        this.redYellowCbox = CheckboxWidget.builder(
            tagTr("gui.cntrafficsymbols_core.red_yellow"), this.textRenderer
        ).checked(this.group.redCountdownYellow)
         .callback((cb, val) -> this.group.redCountdownYellow = val).build();

        this.extendedSecondsCbox = CheckboxWidget.builder(
            tagTr("gui.cntrafficsymbols_core.extended_seconds"),
            this.textRenderer
        ).checked(this.group.extendedSeconds)
         .callback((cb, val) -> this.group.extendedSeconds = val).build();

        int curX = 6;
        int curY = row2Y;
        CheckboxWidget[] cboxes =
        {this.syncDayNightCbox, this.redYellowCbox, this.extendedSecondsCbox};
        for (CheckboxWidget cb : cboxes) {
            int w = cb.getWidth();
            if (curX > 6 && curX + w > this.width - 6) {
                curX = 6;
                curY += 19;
            }
            cb.setX(curX);
            cb.setY(curY);
            this.addDrawableChild(cb);
            curX += w + 8;
        }

        int contentTopY = curY + 21;
        int bottomH = 24;
        int bottomY = this.height - bottomH;
        int leftW = LEFT_PANEL_WIDTH;
        int rightW = 114;
        int rightX = this.width - rightW - 6;

        this.canvasX = leftW + 12;
        this.canvasY = contentTopY;
        this.canvasW = Math.max(60, rightX - this.canvasX - 6);
        this.canvasH = Math.max(60, bottomY - this.canvasY - 6);

        // Bottom action buttons
        int cx = this.width / 2;
        this.addDrawableChild(ButtonWidget.builder(
            ScreenTexts.DONE, b -> this.saveAndClose()
        ).dimensions(cx - 85, bottomY, 80, 20).build());
        this.addDrawableChild(ButtonWidget.builder(
            ScreenTexts.CANCEL, b -> this.close()
        ).dimensions(cx + 5, bottomY, 80, 20).build());

        this.rebuildStageWidgets();
        this.rebuildUnitWidgets();
    }

    private void toggleTimingMode() {
        TimingMode next =
        this.group.getTimingMode() == TimingMode.TIME_INTERVAL ?
        TimingMode.RELATIVE_ABSOLUTE_INSTANT : TimingMode.TIME_INTERVAL;
        this.group.setTimingMode(next);
        this.modeButton.setMessage(this.getModeText());
        boolean isInstant = next == TimingMode.RELATIVE_ABSOLUTE_INSTANT;
        this.totalCycleField.setVisible(isInstant);
        int threshX = isInstant ? 214 : 178;
        int redX = threshX;
        int yellowX = threshX + 34;
        int greenX = threshX + 68;
        this.redThresholdField.setX(redX);
        this.yellowThresholdField.setX(yellowX);
        this.greenThresholdField.setX(greenX);
        this.rebuildStageWidgets();
    }

    private Text getModeText() {
        return tagTr(this.group.getTimingMode() == TimingMode.TIME_INTERVAL ?
                     "gui.cntrafficsymbols_core.mode_interval" :
                     "gui.cntrafficsymbols_core.mode_instant");
    }

    private void onRedThresholdChanged(String text) {
        try {
            int val = Integer.parseInt(text.trim());
            this.group.setRedCountdownThreshold(val > 0 ? val : 0);
        } catch (NumberFormatException ignored) {}
    }

    private void onYellowThresholdChanged(String text) {
        try {
            int val = Integer.parseInt(text.trim());
            this.group.setYellowCountdownThreshold(val > 0 ? val : 0);
        } catch (NumberFormatException ignored) {}
    }

    private void onGreenThresholdChanged(String text) {
        try {
            int val = Integer.parseInt(text.trim());
            this.group.setGreenCountdownThreshold(val > 0 ? val : 0);
        } catch (NumberFormatException ignored) {}
    }

    private void onTotalCycleChanged(String text) {
        try {
            this.group.setTotalCycleTicks(Integer.parseInt(text.trim()) * 20);
        } catch (NumberFormatException ignored) {}
    }

    private void rebuildStageWidgets() {
        this.stageWidgets.forEach(this::remove);
        this.stageWidgets.clear();

        List<StageState> stages = this.group.getStages();
        int stageCount = stages.size();
        int leftW = LEFT_PANEL_WIDTH;
        int maxVisible = Math.max(1, (this.canvasH - 62) / 19);
        int maxOffset = stageCount > maxVisible ? stageCount - maxVisible : 0;
        this.stageScrollOffset =
        Math.max(0, Math.min(maxOffset, this.stageScrollOffset));

        int end = Math.min(stages.size(), this.stageScrollOffset + maxVisible);
        for (int i = this.stageScrollOffset; i < end; i++) {
            int stageIdx = i;
            Text label = this.formatStageLabel(stageIdx);
            ButtonWidget btn = ButtonWidget.builder(
                label, b -> this.selectStage(stageIdx)
            ).dimensions(6, this.canvasY + 12 + (
                i - this.stageScrollOffset
            ) * 19, leftW, 17).build();
            this.addDrawableChild(btn);
            this.stageWidgets.add(btn);
        }

        // Navigation and modification buttons
        int ctrlY = this.canvasY + this.canvasH - 46;
        int btnW = 16;
        int btnGap = 2;

        ButtonWidget addBtn = ButtonWidget.builder(
            tagTr("gui.cntrafficsymbols_core.btn_plus"), b -> this.addStage()
        ).dimensions(6, ctrlY, btnW, 16).tooltip(Tooltip.of(
            tagTr("gui.cntrafficsymbols_core.add_btn")
        )).build();
        this.addDrawableChild(addBtn);
        this.stageWidgets.add(addBtn);

        ButtonWidget remBtn = ButtonWidget.builder(
            tagTr("gui.cntrafficsymbols_core.btn_minus"),
            b -> this.removeStage()
        ).dimensions(6 + btnW + btnGap, ctrlY, btnW, 16).tooltip(Tooltip.of(
            tagTr("gui.cntrafficsymbols_core.delete_btn")
        )).build();
        remBtn.active = stages.size() > 1;
        this.addDrawableChild(remBtn);
        this.stageWidgets.add(remBtn);

        ButtonWidget upBtn = ButtonWidget.builder(
            tagTr("gui.cntrafficsymbols_core.btn_up"), b -> this.moveStage(-1)
        ).dimensions(6 + (btnW + btnGap) * 2, ctrlY, btnW, 16).build();
        upBtn.active = this.selectedStageIndex > 0;
        this.addDrawableChild(upBtn);
        this.stageWidgets.add(upBtn);

        ButtonWidget downBtn = ButtonWidget.builder(
            tagTr("gui.cntrafficsymbols_core.btn_down"), b -> this.moveStage(1)
        ).dimensions(6 + (btnW + btnGap) * 3, ctrlY, btnW, 16).build();
        downBtn.active = this.selectedStageIndex < stages.size() - 1;
        this.addDrawableChild(downBtn);
        this.stageWidgets.add(downBtn);

        // Stage duration / instant editor field
        int durY = this.canvasY + this.canvasH - 17;
        boolean isInstant =
        this.group.getTimingMode() == TimingMode.RELATIVE_ABSOLUTE_INSTANT;
        this.stageDurationField = new NumericTextFieldWidget(
            this.textRenderer, 6, durY, leftW, 16, Text.empty(), isInstant,
            false
        );
        this.updateStageDurationFieldValue();
        this.stageDurationField
        .setChangedListener(this::onStageDurationChanged);
        this.addDrawableChild(this.stageDurationField);
        this.stageWidgets.add(this.stageDurationField);
    }

    private Text formatStageLabel(int stageIdx) {
        List<StageState> stages = this.group.getStages();
        if (stageIdx < 0 || stageIdx >= stages.size()) {
            return tagTr("gui.cntrafficsymbols_core.stage_short", stageIdx);
        }
        StageState st = stages.get(stageIdx);
        boolean isSelected = stageIdx == this.selectedStageIndex;
        String base = this.group.getTimingMode() == TimingMode.TIME_INTERVAL ?
                      MessageFormat.format(I18n.translate(
            "gui.cntrafficsymbols_core.stage_item_interval"
        ), stageIdx, st.getDurationTicks() / 20) : MessageFormat.format(
            I18n.translate("gui.cntrafficsymbols_core.stage_item_instant"),
            stageIdx,
            String.format(Locale.ROOT, "%.2f", st.getInstantNormalized())
        );
        return tagTr(
            isSelected ? "gui.cntrafficsymbols_core.stage_label.selected" :
            "gui.cntrafficsymbols_core.stage_label.unselected", base
        );
    }

    private void selectStage(int index) {
        this.selectedStageIndex = index;
        this.rebuildStageWidgets();
        this.rebuildUnitWidgets();
    }

    private void updateStageDurationFieldValue() {
        if (this.stageDurationField == null) {
            return;
        }
        StageState st = this.getSelectedStage();
        if (st == null) {
            return;
        }
        this.stageDurationField.setText(
            this.group.getTimingMode() == TimingMode.TIME_INTERVAL ?
            Integer.toString(st.getDurationTicks() / 20) :
            String.format(Locale.ROOT, "%.2f", st.getInstantNormalized())
        );
    }

    private void onStageDurationChanged(String text) {
        StageState st = this.getSelectedStage();
        if (st == null || text.isBlank()) return;
        try {
            if (this.group.getTimingMode() == TimingMode.TIME_INTERVAL) {
                int s = Integer.parseInt(text.trim());
                st.setDurationTicks(Math.max(1, s * 20));
            } else {
                float inst = Float.parseFloat(text.trim());
                st.setInstantNormalized(inst);
            }
        } catch (NumberFormatException ignored) {}
    }

    private void addStage() {
        StageState cur = this.getSelectedStage();
        StageState next = cur != null ? cur.copy() : new StageState(60, 0f);
        next.setDurationTicks(60);
        this.group.addStage(this.selectedStageIndex + 1, next);
        this.selectedStageIndex++;
        this.rebuildStageWidgets();
        this.rebuildUnitWidgets();
    }

    private void removeStage() {
        int size = this.group.getStages().size();
        if (size <= 1) {
            return;
        }
        this.group.removeStage(this.selectedStageIndex);
        this.selectedStageIndex = Math.min(this.selectedStageIndex, size - 1);
        this.rebuildStageWidgets();
        this.rebuildUnitWidgets();
    }

    private void moveStage(int dir) {
        int target = this.selectedStageIndex + dir;
        if (target < 0 || target >= this.group.getStages().size()) {
            return;
        }
        this.group.swapStages(this.selectedStageIndex, target);
        this.selectedStageIndex = target;
        this.rebuildStageWidgets();
        this.rebuildUnitWidgets();
    }

    private @Nullable StageState getSelectedStage() {
        List<StageState> stages = this.group.getStages();
        return this.selectedStageIndex >= 0 &&
               this.selectedStageIndex < stages.size() ?
               stages.get(this.selectedStageIndex) : null;
    }

    private void rebuildUnitWidgets() {
        this.unitWidgets.forEach(this::remove);
        this.unitWidgets.clear();

        if (this.selectedLightPos == null) {
            return;
        }

        int rightW = 114;
        int rightX = this.width - rightW - 6;
        int curY = this.canvasY + 23;

        LightConfig cfg = this.group.getLights().get(this.selectedLightPos);
        if (cfg != null) {
            int count = cfg.getUnitCount();
            StageState curStage = this.getSelectedStage();
            List<Byte> availablePatterns = new ArrayList<>();
            for (String s : PatternTypes.getRegisteredStrings()) {
                byte id = PatternTypes.get(s);
                if (id != -1) {
                    availablePatterns.add(id);
                }
            }
            for (int u = 0; u < count; u++) {
                final int unitIdx = u;
                byte pat = cfg.getPattern(unitIdx);
                DropdownWidget<Byte> patDropdown = new DropdownWidget<>(
                    rightX, curY, rightW, 16, availablePatterns, pat,
                    TrafficLightConfigScreen::getPatternText,
                    TrafficLightConfigScreen::getPatternTexture,
                    newPat -> cfg.setPattern(unitIdx, newPat)
                );
                this.addDrawableChild(patDropdown);
                this.unitWidgets.add(patDropdown);
                curY += 18;

                LampSignal sig = curStage != null ? curStage.getSignal(
                    this.selectedLightPos, unitIdx, count
                ) : LampSignal.OFF;
                ButtonWidget sigBtn = ButtonWidget.builder(
                    tagStyle(getSignalString(sig), -1),
                    b -> this.cycleSignal(unitIdx, b)
                ).dimensions(rightX, curY, rightW, 16).build();
                this.addDrawableChild(sigBtn);
                this.unitWidgets.add(sigBtn);
                curY += 20;
            }

            ButtonWidget remLightBtn = ButtonWidget.builder(
                tagTr("gui.cntrafficsymbols_core.remove_light"),
                b -> this.removeSelectedLight()
            ).dimensions(rightX, Math.max(
                curY + 2, this.canvasY + this.canvasH - 18
            ), rightW, 16).build();
            this.addDrawableChild(remLightBtn);
            this.unitWidgets.add(remLightBtn);
        } else if (this.group.getCountdownBindings()
                   .containsKey(this.selectedLightPos)) {
            ButtonWidget unbindBtn = ButtonWidget.builder(
                tagTr("gui.cntrafficsymbols_core.unbind_timer"),
                b -> this.unbindSelectedTimer()
            ).dimensions(rightX, Math.max(
                curY + 2, this.canvasY + this.canvasH - 18
            ), rightW, 16).build();
            this.addDrawableChild(unbindBtn);
            this.unitWidgets.add(unbindBtn);
        }
    }

    private void cycleSignal(int unitIdx, ButtonWidget button) {
        if (this.selectedLightPos == null) {
            return;
        }
        LightConfig cfg = this.group.getLights().get(this.selectedLightPos);
        StageState stage = this.getSelectedStage();
        if (cfg == null || stage == null) {
            return;
        }
        int uCount = cfg.getUnitCount();
        LampSignal cur =
        stage.getSignal(this.selectedLightPos, unitIdx, uCount);
        LampSignal next = LampSignal.byID((cur.id + 1) % 6);
        stage.setSignal(this.selectedLightPos, unitIdx, next, uCount);
        button.setMessage(tagStyle(getSignalString(next), -1));
    }

    private void removeSelectedLight() {
        if (this.selectedLightPos == null) {
            return;
        }
        this.group.removeLight(this.selectedLightPos);
        Map<BlockPos, LightConfig> lights = this.group.getLights();
        this.selectedLightPos =
        lights.isEmpty() ? null : lights.keySet().iterator().next();
        this.rebuildUnitWidgets();
    }

    private void unbindSelectedTimer() {
        if (this.selectedLightPos == null) {
            return;
        }
        this.group.removeCountdown(this.selectedLightPos);
        Map<BlockPos, LightConfig> lights = this.group.getLights();
        this.selectedLightPos =
        lights.isEmpty() ? null : lights.keySet().iterator().next();
        this.rebuildUnitWidgets();
    }

    private void quickCycleSignal(BlockPos pos) {
        LightConfig cfg = this.group.getLights().get(pos);
        StageState stage = this.getSelectedStage();
        if (cfg == null || stage == null) {
            return;
        }
        int count = cfg.getUnitCount();
        if (count == 3) {
            LampSignal s0 = stage.getSignal(pos, 0, 3);
            LampSignal s2 = stage.getSignal(pos, 2, 3);
            if (s0.isLit()) {
                stage.setSignal(pos, 0, LampSignal.OFF, 3);
                stage.setSignal(pos, 1, LampSignal.OFF, 3);
                stage.setSignal(pos, 2, LampSignal.GREEN, 3);
            } else if (s2.isLit()) {
                stage.setSignal(pos, 0, LampSignal.OFF, 3);
                stage.setSignal(pos, 1, LampSignal.YELLOW, 3);
                stage.setSignal(pos, 2, LampSignal.OFF, 3);
            } else {
                stage.setSignal(pos, 0, LampSignal.RED, 3);
                stage.setSignal(pos, 1, LampSignal.OFF, 3);
                stage.setSignal(pos, 2, LampSignal.OFF, 3);
            }
        } else if (count == 2) {
            LampSignal s0 = stage.getSignal(pos, 0, 2);
            LampSignal s1 = stage.getSignal(pos, 1, 2);
            if (s0.isLit()) {
                stage.setSignal(pos, 0, LampSignal.OFF, 2);
                stage.setSignal(pos, 1, LampSignal.GREEN, 2);
            } else if (s1 == LampSignal.GREEN) {
                stage.setSignal(pos, 0, LampSignal.OFF, 2);
                stage.setSignal(pos, 1, LampSignal.GREEN_FLASHING, 2);
            } else {
                stage.setSignal(pos, 0, LampSignal.RED, 2);
                stage.setSignal(pos, 1, LampSignal.OFF, 2);
            }
        }
        this.rebuildUnitWidgets();
    }

    private @Nullable BlockPos findLightAt(double mouseX, double mouseY) {
        float[] proj = this.getMinimapProjection();
        float midX = proj[0];
        float midZ = proj[1];
        float scale = proj[2];

        BlockPos best = null;
        double bestDist = 12.;

        for (BlockPos pos : this.group.getLights().keySet()) {
            float sx = this.toScreenX(pos.getX(), midX, scale);
            float sy = this.toScreenY(pos.getZ(), midZ, scale);
            double d = Math.max(Math.abs(mouseX - sx), Math.abs(mouseY - sy));
            if (d < bestDist) {
                bestDist = d;
                best = pos;
            }
        }
        for (BlockPos pos : this.group.getCountdownBindings().keySet()) {
            float sx = this.toScreenX(pos.getX(), midX, scale);
            float sy = this.toScreenY(pos.getZ(), midZ, scale);
            double d = Math.max(Math.abs(mouseX - sx), Math.abs(mouseY - sy));
            if (d < bestDist) {
                bestDist = d;
                best = pos;
            }
        }
        return best;
    }

    @Contract("-> new")
    private float @NotNull[] getMinimapProjection() {
        int minX = Integer.MAX_VALUE, maxX = Integer.MIN_VALUE;
        int minZ = Integer.MAX_VALUE, maxZ = Integer.MIN_VALUE;
        for (BlockPos pos : this.group.getLights().keySet()) {
            int px = pos.getX();
            int pz = pos.getZ();
            minX = Math.min(minX, px);
            maxX = Math.max(maxX, px);
            minZ = Math.min(minZ, pz);
            maxZ = Math.max(maxZ, pz);
        }
        for (BlockPos pos : this.group.getCountdownBindings().keySet()) {
            int px = pos.getX();
            int pz = pos.getZ();
            minX = Math.min(minX, px);
            maxX = Math.max(maxX, px);
            minZ = Math.min(minZ, pz);
            maxZ = Math.max(maxZ, pz);
        }
        if (minX == Integer.MAX_VALUE) {
            minX = maxX = this.initialPos.getX();
            minZ = maxZ = this.initialPos.getZ();
        }
        if (this.client != null && this.client.player != null) {
            int px = this.client.player.getBlockX();
            int pz = this.client.player.getBlockZ();
            int dx = px - this.initialPos.getX();
            int dz = pz - this.initialPos.getZ();
            if (dx * dx + dz * dz <= 10000) {
                minX = Math.min(minX, px);
                maxX = Math.max(maxX, px);
                minZ = Math.min(minZ, pz);
                maxZ = Math.max(maxZ, pz);
            }
        }
        float midX = (minX + maxX) * 0.5f;
        float midZ = (minZ + maxZ) * 0.5f;
        float spanX = Math.max(12f, maxX - minX + 6f);
        float spanZ = Math.max(12f, maxZ - minZ + 6f);
        float scale =
        Math.min((this.canvasW - 24f) / spanX, (this.canvasH - 24f) / spanZ);
        return new float[]{midX, midZ, Math.max(2f, Math.min(16f, scale))};
    }

    private float toScreenX(double x, float midX, float scale) {
        return this.canvasX + this.canvasW * 0.5f +
               (float)((x - midX) * scale);
    }

    private float toScreenY(double z, float midZ, float scale) {
        return this.canvasY + this.canvasH * 0.5f +
               (float)((z - midZ) * scale);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        for (ClickableWidget w : this.unitWidgets) {
            if (w instanceof DropdownWidget<?> dw && dw.isOpen &&
                dw.mouseClicked(click, doubled)) {
                return true;
            }
        }
        double mouseX = click.x();
        double mouseY = click.y();
        if (mouseX >= this.canvasX && mouseX <= this.canvasX + this.canvasW &&
            mouseY >= this.canvasY && mouseY <= this.canvasY + this.canvasH) {
            BlockPos clicked = this.findLightAt(mouseX, mouseY);
            if (clicked != null) {
                if (clicked.equals(this.selectedLightPos)) {
                    this.quickCycleSignal(clicked);
                } else {
                    this.selectedLightPos = clicked;
                    this.rebuildUnitWidgets();
                }
                return true;
            }
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseScrolled(
        double mouseX, double mouseY,
        double horizontalAmount, double verticalAmount
    ) {
        for (ClickableWidget w : this.unitWidgets) {
            if (w instanceof DropdownWidget<?> dw && dw.isOpen &&
                dw.handleMouseScrolled(mouseX, mouseY, verticalAmount)) {
                return true;
            }
        }
        if (mouseX >= 6 && mouseX <= 6 + LEFT_PANEL_WIDTH &&
            mouseY >= this.canvasY + 12 &&
            mouseY <= this.canvasY + this.canvasH - 50) {
            if (verticalAmount > 0) {
                if (this.stageScrollOffset > 0) {
                    this.stageScrollOffset--;
                    this.rebuildStageWidgets();
                    return true;
                }
            } else if (verticalAmount < 0) {
                int maxVisible = Math.max(1, (this.canvasH - 62) / 19);
                if (this.stageScrollOffset + maxVisible <
                    this.group.getStages().size()) {
                    this.stageScrollOffset++;
                    this.rebuildStageWidgets();
                    return true;
                }
            }
        }
        return super.mouseScrolled(
            mouseX, mouseY, horizontalAmount, verticalAmount
        );
    }

    private void saveAndClose() {
        if (this.nameField != null && !this.nameField.getText().isBlank()) {
            this.group.setName(this.nameField.getText().trim());
        }
        if (this.redThresholdField != null) {
            try {
                int val =
                Integer.parseInt(this.redThresholdField.getText().trim());
                this.group.setRedCountdownThreshold(Math.max(0, val));
            } catch (NumberFormatException ignored) {}
        }
        if (this.yellowThresholdField != null) {
            try {
                int val =
                Integer.parseInt(this.yellowThresholdField.getText().trim());
                this.group.setYellowCountdownThreshold(Math.max(0, val));
            } catch (NumberFormatException ignored) {}
        }
        if (this.greenThresholdField != null) {
            try {
                int val =
                Integer.parseInt(this.greenThresholdField.getText().trim());
                this.group.setGreenCountdownThreshold(Math.max(0, val));
            } catch (NumberFormatException ignored) {}
        }
        if (this.totalCycleField != null &&
            this.group.getTimingMode() ==
            TimingMode.RELATIVE_ABSOLUTE_INSTANT) {
            try {
                int s =
                Integer.parseInt(this.totalCycleField.getText().trim());
                this.group.setTotalCycleTicks(Math.max(20, s * 20));
            } catch (NumberFormatException ignored) {}
        }
        ClientPlayNetworking
        .send(new UpdateTrafficLightGroupPayload(this.group));
        this.close();
    }

    @Override
    public void
    render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);

        int row1Y = 18;
        if (this.redThresholdField != null) {
            int rx = this.redThresholdField.getX();
            context.fill(rx, row1Y - 2, rx + 30, row1Y - 1, 0xffff2200);
        }
        if (this.yellowThresholdField != null) {
            int yx = this.yellowThresholdField.getX();
            context.fill(yx, row1Y - 2, yx + 30, row1Y - 1, 0xffffb800);
        }
        if (this.greenThresholdField != null) {
            int gx = this.greenThresholdField.getX();
            context.fill(gx, row1Y - 2, gx + 30, row1Y - 1, 0xff00e04b);
        }

        int cx = this.width / 2;
        context.drawCenteredTextWithShadow(
            this.textRenderer, this.title, cx, 5, 0xffffffff
        );

        // Left Panel Header and Duration label
        context.drawTextWithShadow(this.textRenderer, tagTr(
            "gui.cntrafficsymbols_core.stage_timeline"
        ), 6, this.canvasY, 0xffe0e0e0);
        boolean isInstant =
        this.group.getTimingMode() == TimingMode.RELATIVE_ABSOLUTE_INSTANT;
        Text durLbl = tagTr(
            isInstant ? "gui.cntrafficsymbols_core.stage_instant" :
            "gui.cntrafficsymbols_core.stage_duration"
        );
        context.drawTextWithShadow(
            this.textRenderer, durLbl, 6,
            this.canvasY + this.canvasH - 28, 0xffaaaaaa
        );

        // Right Panel Header
        int rightW = 114;
        int rightX = this.width - rightW - 6;
        context.drawTextWithShadow(this.textRenderer, tagTr(
            "gui.cntrafficsymbols_core.light_attributes"
        ), rightX, this.canvasY, 0xffe0e0e0);

        if (this.selectedLightPos == null) {
            context.drawTextWithShadow(this.textRenderer, tagTr(
                "gui.cntrafficsymbols_core.no_light_selected"
            ), rightX, this.canvasY + 14, 0xff888888);
        } else {
            context.drawTextWithShadow(this.textRenderer, tagTr(
                "gui.cntrafficsymbols_core.coords",
                Integer.toString(this.selectedLightPos.getX()),
                Integer.toString(this.selectedLightPos.getY()),
                Integer.toString(this.selectedLightPos.getZ())
            ), rightX, this.canvasY + 11, 0xffa0d0ff);
            Map<BlockPos, BlockPos> cdb = this.group.getCountdownBindings();
            if (cdb.containsKey(this.selectedLightPos)) {
                BlockPos bLight = cdb.get(this.selectedLightPos);
                context.drawTextWithShadow(this.textRenderer, tagTr(
                    "gui.cntrafficsymbols_core.countdown_timer"
                ), rightX, this.canvasY + 24, 0xff00aaff);
                context.drawTextWithShadow(this.textRenderer, tagTr(
                    "gui.cntrafficsymbols_core.countdown_bound_to",
                    Integer.toString(bLight.getX()),
                    Integer.toString(bLight.getY()),
                    Integer.toString(bLight.getZ())
                ), rightX, this.canvasY + 36, 0xffaaaaaa);
            }
        }

        this.renderMinimap(context, mouseX, mouseY);

        for (ClickableWidget w : this.unitWidgets) {
            if (w instanceof DropdownWidget<?> dw && dw.isOpen) {
                dw.renderPopup(context, mouseX, mouseY, delta);
            }
        }
    }

    private void renderMinimap(DrawContext context, int mouseX, int mouseY) {
        context.fill(
            this.canvasX, this.canvasY, this.canvasX + this.canvasW,
            this.canvasY + this.canvasH, 0x900d1117
        );
        context.drawStrokedRectangle(
            this.canvasX, this.canvasY, this.canvasW, this.canvasH, 0xff30363d
        );

        context.enableScissor(
            this.canvasX, this.canvasY, this.canvasX + this.canvasW,
            this.canvasY + this.canvasH
        );

        // Center crosshair grid
        int midScreenX = this.canvasX + this.canvasW / 2;
        int midScreenY = this.canvasY + this.canvasH / 2;
        context.fill(
            this.canvasX + 1, midScreenY, this.canvasX + this.canvasW - 1,
            midScreenY + 1, 0x15ffffff
        );
        context.fill(
            midScreenX, this.canvasY + 1, midScreenX + 1,
            this.canvasY + this.canvasH - 1, 0x15ffffff
        );

        // Compass letters
        context.drawTextWithShadow(this.textRenderer, tagTr(
            "gui.cntrafficsymbols_core.compass.north"
        ), midScreenX - 3, this.canvasY + 3, 0x88aaaaaa);
        context.drawTextWithShadow(this.textRenderer, tagTr(
            "gui.cntrafficsymbols_core.compass.south"
        ), midScreenX - 3, this.canvasY + this.canvasH - 11, 0x88aaaaaa);
        context.drawTextWithShadow(this.textRenderer, tagTr(
            "gui.cntrafficsymbols_core.compass.west"
        ), this.canvasX + 3, midScreenY - 4, 0x88aaaaaa);
        context.drawTextWithShadow(this.textRenderer, tagTr(
            "gui.cntrafficsymbols_core.compass.east"
        ), this.canvasX + this.canvasW - 9, midScreenY - 4, 0x88aaaaaa);

        float[] proj = this.getMinimapProjection();
        float midX = proj[0];
        float midZ = proj[1];
        float scale = proj[2];

        // Draw countdown binding lines
        Map<BlockPos, BlockPos> cdb = this.group.getCountdownBindings();
        for (Map.Entry<BlockPos, BlockPos> e : cdb.entrySet()) {
            float tx = this.toScreenX(e.getKey().getX(), midX, scale);
            float ty = this.toScreenY(e.getKey().getZ(), midZ, scale);
            float lx = this.toScreenX(e.getValue().getX(), midX, scale);
            float ly = this.toScreenY(e.getValue().getZ(), midZ, scale);
            drawLine(context, (int)tx, (int)ty, (int)lx, (int)ly, 0x8000aaff);
        }

        // Draw Countdown Timers
        for (BlockPos tPos : cdb.keySet()) {
            float sx = this.toScreenX(tPos.getX(), midX, scale);
            float sy = this.toScreenY(tPos.getZ(), midZ, scale);
            int isx = (int)sx;
            int isy = (int)sy;
            context.fill(isx - 3, isy - 3, isx + 4, isy + 4, 0xff00aaff);
            context.drawStrokedRectangle(isx - 4, isy - 4, 9, 9, 0xff101010);
            if (tPos.equals(this.selectedLightPos)) {
                context
                .drawStrokedRectangle(isx - 6, isy - 6, 13, 13, 0xffffff00);
            }
        }

        // Draw Traffic Lights
        StageState stage = this.getSelectedStage();
        BlockPos hoverPos = null;
        Map<BlockPos, LightConfig> lights = this.group.getLights();

        for (Map.Entry<BlockPos, LightConfig> e : lights.entrySet()) {
            BlockPos lPos = e.getKey();
            LightConfig cfg = e.getValue();
            float sx = this.toScreenX(lPos.getX(), midX, scale);
            float sy = this.toScreenY(lPos.getZ(), midZ, scale);
            int isx = (int)sx;
            int isy = (int)sy;

            // Direction arrow
            Direction facing = Direction.SOUTH;
            if (this.client != null && this.client.world != null) {
                BlockState st = this.client.world.getBlockState(lPos);
                if (st.contains(Properties.HORIZONTAL_FACING)) {
                    facing = st.get(Properties.HORIZONTAL_FACING);
                }
            }
            int dx = facing.getOffsetX() * 9;
            int dz = facing.getOffsetZ() * 9;
            drawLine(context, isx, isy, isx + dx, isy + dz, 0xa0ffffff);

            // Signal Color
            int count = cfg.getUnitCount();
            int color = 0xff555555;
            if (stage != null) {
                for (int u = 0; u < count; u++) {
                    LampSignal s = stage.getSignal(lPos, u, count);
                    if (s == LampSignal.GREEN ||
                        s == LampSignal.GREEN_FLASHING) {
                        color = 0xff00e04b;
                        break;
                    } else if (s == LampSignal.YELLOW ||
                               s == LampSignal.YELLOW_FLASHING) {
                        color = 0xffffaa00;
                    } else if (s == LampSignal.RED && color == 0xff555555) {
                        color = 0xffff2200;
                    }
                }
            }

            // Fixture box
            context.fill(isx - 4, isy - 4, isx + 5, isy + 5, color);
            context.drawStrokedRectangle(isx - 5, isy - 5, 11, 11, 0xff101010);

            if (lPos.equals(this.selectedLightPos)) {
                context
                .drawStrokedRectangle(isx - 7, isy - 7, 15, 15, 0xffffff00);
            }

            double dist =
            Math.max(Math.abs(mouseX - sx), Math.abs(mouseY - sy));
            if (dist <= 8.) {
                hoverPos = lPos;
            }
        }

        // Draw Player Marker
        boolean hoverPlayer = false;
        double hpx = 0, hpy = 0, hpz = 0;
        if (this.client != null && this.client.player != null) {
            double px = this.client.player.getX();
            double py = this.client.player.getY();
            double pz = this.client.player.getZ();
            float psx = this.toScreenX(px, midX, scale);
            float psy = this.toScreenY(pz, midZ, scale);

            if (psx >= this.canvasX && psx <= this.canvasX + this.canvasW &&
                psy >= this.canvasY && psy <= this.canvasY + this.canvasH) {
                int ipx = (int)psx;
                int ipy = (int)psy;

                float yaw = this.client.player.getYaw();
                double yawRad = Math.toRadians(yaw);
                double dirX = -Math.sin(yawRad);
                double dirZ = Math.cos(yawRad);

                // View direction vector (length 11px)
                int lx = (int)Math.round(ipx + dirX * 11);
                int ly = (int)Math.round(ipy + dirZ * 11);
                drawLine(context, ipx, ipy, lx, ly, 0xff00e5ff);

                // Arrow wings
                double wing1 = yawRad + 2.5;
                double wing2 = yawRad - 2.5;
                drawLine(
                    context, lx, ly, (int)Math.round(lx - Math.sin(wing1) * 4),
                    (int)Math.round(ly + Math.cos(wing1) * 4), 0xff00e5ff
                );
                drawLine(
                    context, lx, ly, (int)Math.round(lx - Math.sin(wing2) * 4),
                    (int)Math.round(ly + Math.cos(wing2) * 4), 0xff00e5ff
                );

                // Player dot
                context.fill(ipx - 2, ipy - 2, ipx + 3, ipy + 3, 0xff00e5ff);
                context.fill(ipx - 1, ipy - 1, ipx + 2, ipy + 2, 0xffffffff);
                context
                .drawStrokedRectangle(ipx - 3, ipy - 3, 7, 7, 0xff002b36);

                double dist =
                Math.max(Math.abs(mouseX - psx), Math.abs(mouseY - psy));
                if (dist <= 7.) {
                    hoverPlayer = true;
                    hpx = px;
                    hpy = py;
                    hpz = pz;
                }
            }
        }

        // Minimap legend
        this.renderLegend(context);

        // Minimap scale bar
        this.renderScaleBar(context, scale);

        // Quick tip at bottom of minimap
        Text tip = tagTr("gui.cntrafficsymbols_core.quick_cycle_tip");
        if (this.canvasW >= this.textRenderer.getWidth(tip) + 12) {
            context.drawTextWithShadow(
                this.textRenderer, tip, this.canvasX + 6,
                this.canvasY + this.canvasH - 12, 0x77aaaaaa
            );
        }
        context.disableScissor();

        // Tooltip on hover
        if (hoverPos != null) {
            List<Text> tooltip = new ArrayList<>();
            tooltip.add(tagTr(
                "gui.cntrafficsymbols_core.coords",
                Integer.toString(hoverPos.getX()),
                Integer.toString(hoverPos.getY()),
                Integer.toString(hoverPos.getZ())
            ));
            if (stage != null && lights.containsKey(hoverPos)) {
                LightConfig cfg = lights.get(hoverPos);
                int count = cfg.getUnitCount();
                for (int u = 0; u < count; u++) {
                    LampSignal s = stage.getSignal(hoverPos, u, count);
                    tooltip.add(tagTr(
                        "gui.cntrafficsymbols_core.unit_entry", u,
                        getSignalString(s)
                    ));
                }
            }
            context.drawTooltip(this.textRenderer, tooltip, mouseX, mouseY);
        } else if (hoverPlayer) {
            List<Text> pTooltip = new ArrayList<>();
            pTooltip.add(tagTr("gui.cntrafficsymbols_core.legend_player")
                         .styled(s -> s.withColor(0x00e5ff)));
            pTooltip.add(tagTr(
                "gui.cntrafficsymbols_core.coords",
                String.format(Locale.ROOT, "%.1f", hpx),
                String.format(Locale.ROOT, "%.1f", hpy),
                String.format(Locale.ROOT, "%.1f", hpz)
            ).styled(s -> s.withColor(0xaaaaaa)));
            context.drawTooltip(this.textRenderer, pTooltip, mouseX, mouseY);
        }
    }

    private void renderLegend(DrawContext context) {
        Text playerText = tagTr("gui.cntrafficsymbols_core.legend_player");
        Text lightText =
        tagTr("gui.cntrafficsymbols_core.legend_traffic_light");
        Text timerText = tagTr("gui.cntrafficsymbols_core.countdown_timer");

        int tw = Math.max(this.textRenderer.getWidth(playerText), Math.max(
            this.textRenderer.getWidth(lightText),
            this.textRenderer.getWidth(timerText)
        ));
        int legW = tw + 22;
        int legH = 34;
        int legX = this.canvasX + 6;
        int legY = this.canvasY + 6;

        context.fill(legX, legY, legX + legW, legY + legH, 0x850d1117);
        context.drawStrokedRectangle(legX, legY, legW, legH, 0x7030363d);

        // 1. Player
        int px = legX + 7;
        int py = legY + 6;
        context.fill(px - 2, py - 2, px + 3, py + 3, 0xff00e5ff);
        context.fill(px - 1, py - 1, px + 2, py + 2, 0xffffffff);
        drawLine(context, px, py, px + 4, py - 4, 0xff00e5ff);
        context.drawTextWithShadow(
            this.textRenderer, playerText, legX + 15, legY + 2, 0xffe0e0e0
        );

        // 2. Traffic Light
        int lx = legX + 7;
        int ly = legY + 16;
        context.fill(lx - 2, ly - 2, lx + 3, ly + 3, 0xff00e04b);
        context.drawStrokedRectangle(lx - 3, ly - 3, 7, 7, 0xff101010);
        context.drawTextWithShadow(
            this.textRenderer, lightText, legX + 15, legY + 12, 0xffe0e0e0
        );

        // 3. Countdown Timer
        int cx = legX + 7;
        int cy = legY + 26;
        context.fill(cx - 2, cy - 2, cx + 3, cy + 3, 0xff00aaff);
        context.drawStrokedRectangle(cx - 3, cy - 3, 7, 7, 0xff101010);
        context.drawTextWithShadow(
            this.textRenderer, timerText, legX + 15, legY + 22, 0xffe0e0e0
        );
    }

    private void renderScaleBar(DrawContext context, float scale) {
        int[] distances = {1, 2, 5, 10, 20, 50, 100, 200, 500, 1000};
        int distMeters = distances[distances.length - 1];
        for (int d : distances) {
            if (d * scale >= 28f) {
                distMeters = d;
                break;
            }
        }
        int barW = Math.round(distMeters * scale);
        Text lblText =
        tagTr("gui.cntrafficsymbols_core.scale_bar", distMeters);
        int labelW = this.textRenderer.getWidth(lblText);

        int cardPad = 4;
        int contentW = Math.max(barW, labelW);
        int cardW = contentW + cardPad * 2;
        int cardH = 18;
        int cardX = this.canvasX + this.canvasW - cardW - 6;
        int cardY = this.canvasY + this.canvasH - cardH - 6;

        context.fill(cardX, cardY, cardX + cardW, cardY + cardH, 0x850d1117);
        context.drawStrokedRectangle(cardX, cardY, cardW, cardH, 0x7030363d);

        int textX = cardX + (cardW - labelW) / 2;
        int textY = cardY + 2;
        context.drawTextWithShadow(
            this.textRenderer, lblText, textX, textY, 0xffe0e0e0
        );

        int barX = cardX + (cardW - barW) / 2;
        int barY = cardY + 14;
        context.fill(barX, barY, barX + barW, barY + 1, 0xffe0e0e0);
        context.fill(barX, barY - 2, barX + 1, barY + 1, 0xffe0e0e0);
        context
        .fill(barX + barW - 1, barY - 2, barX + barW, barY + 1, 0xffe0e0e0);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
