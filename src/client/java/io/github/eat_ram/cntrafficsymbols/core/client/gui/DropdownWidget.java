package io.github.eat_ram.cntrafficsymbols.core.client.gui;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static io.github.eat_ram.cntrafficsymbols.core.client.helper.I18nHelper
              .tagTr;

public class DropdownWidget<T> extends ClickableWidget {
    private final @NotNull List<T> items;
    private final @NotNull Function<? super T, ? extends Text> textFunction;
    private final @Nullable Function<? super T, Identifier> iconFunction;
    private final @NotNull Consumer<? super T> onSelect;
    private @Nullable T selectedItem;

    public boolean isOpen = false;
    private int scrollOffset = 0;
    private int maxVisibleItems = 6;
    private int itemHeight = 16;

    public DropdownWidget(
        int x, int y, int width, int height,
        @NotNull Collection<? extends T> items, @Nullable T initialSelected,
        @NotNull Function<? super T, ? extends Text> textFunction,
        @Nullable Function<? super T, Identifier> iconFunction,
        @NotNull Consumer<? super T> onSelect
    ) {
        super(x, y, width, height, Text.empty());
        this.items = new ArrayList<>(items);
        this.textFunction = textFunction;
        this.iconFunction = iconFunction;
        this.onSelect = onSelect;
        this.selectedItem = initialSelected;
    }

    public DropdownWidget(
        int x, int y, int width, int height,
        @NotNull Collection<? extends T> items, @Nullable T initialSelected,
        @NotNull Function<? super T, ? extends Text> textFunction,
        @NotNull Consumer<? super T> onSelect
    ) {
        this(x, y, width, height, items, initialSelected, textFunction, null,
             onSelect);
    }

    public @Nullable T getSelectedItem() {
        return this.selectedItem;
    }

    public void setSelectedItem(@Nullable T item) {
        this.selectedItem = item;
    }

    public void setItems(@NotNull Collection<? extends T> newItems) {
        this.items.clear();
        this.items.addAll(newItems);
        this.scrollOffset = 0;
    }

    public void setMaxVisibleItems(int maxVisibleItems) {
        this.maxVisibleItems = Math.max(1, maxVisibleItems);
    }

    public void setItemHeight(int itemHeight) {
        this.itemHeight = Math.max(4, itemHeight);
    }

    public int getPopupX() {
        return this.getX();
    }

    public int getPopupY() {
        int screenH =
        MinecraftClient.getInstance().getWindow().getScaledHeight();
        int popupH = this.getPopupHeight();
        int downY = this.getY() + this.getHeight();
        return downY + popupH > screenH && this.getY() - popupH >= 0 ?
               this.getY() - popupH : downY;
    }

    public int getPopupWidth() {
        return this.getWidth();
    }

    public int getPopupHeight() {
        int visibleCount = Math.min(this.items.size(), this.maxVisibleItems);
        return visibleCount * this.itemHeight + 2;
    }

    @Override
    protected void
    renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
        int x = this.getX();
        int y = this.getY();
        int w = this.getWidth();
        int h = this.getHeight();

        boolean hovered =
        mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        int bgColor = hovered ? 0xff3b3b3b : 0xff252525;
        int borderColor = hovered ? 0xffaaaaaa : 0xff555555;

        context.fill(x, y, x + w, y + h, bgColor);
        context.drawStrokedRectangle(x, y, w, h, borderColor);

        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        int contentX = x + 4;
        int textY = y + (h - 8) / 2;

        if (this.selectedItem != null) {
            if (this.iconFunction != null) {
                Identifier icon = this.iconFunction.apply(this.selectedItem);
                if (icon != null) {
                    int iconSize = Math.min(12, h - 4);
                    int iconY = y + (h - iconSize) / 2;
                    context.drawTexturedQuad(
                        icon, contentX, iconY, contentX + iconSize,
                        iconY + iconSize, 0f, 1f, 0f, 1f
                    );
                    contentX += iconSize + 3;
                }
            }
            Text label = this.textFunction.apply(this.selectedItem);
            int maxTextW = w - (contentX - x) - 12;
            String text =
            tr.trimToWidth(label.getString(), Math.max(0, maxTextW));
            context.drawTextWithShadow(tr, text, contentX, textY, 0xffffffff);
        }

        context.drawTextWithShadow(tr, tagTr(
            this.isOpen ? "gui.cntrafficsymbols_core.btn_up" :
            "gui.cntrafficsymbols_core.btn_down"
        ), x + w - 10, textY, 0xffaaaaaa);
    }

    public void
    renderPopup(DrawContext context, int mouseX, int mouseY, float delta) {
        if (!this.isOpen || this.items.isEmpty()) {
            return;
        }

        int px = this.getPopupX();
        int py = this.getPopupY();
        int pw = this.getPopupWidth();
        int ph = this.getPopupHeight();
        int itemCount = this.items.size();
        int visibleCount = Math.min(itemCount, this.maxVisibleItems);

        context.fill(px, py, px + pw, py + ph, 0xf5181818);
        context.drawStrokedRectangle(px, py, pw, ph, 0xff777777);

        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        int maxOffset = Math.max(0, itemCount - this.maxVisibleItems);
        this.scrollOffset =
        Math.max(0, Math.min(maxOffset, this.scrollOffset));

        for (int i = 0; i < visibleCount; i++) {
            int itemIdx = this.scrollOffset + i;
            if (itemIdx >= itemCount) {
                break;
            }
            T item = this.items.get(itemIdx);
            int rowY = py + 1 + i * this.itemHeight;
            boolean isHovered =
            mouseX >= px && mouseX < px + pw &&
            mouseY >= rowY && mouseY < rowY + this.itemHeight;
            boolean isSelected = item.equals(this.selectedItem);

            context.fill(
                px + 1, rowY, px + pw - 1, rowY + this.itemHeight,
                isHovered ? 0x40ffffff : (isSelected ? 0x2500e04b : 0)
            );

            int contentX = px + 4;
            int textY = rowY + (this.itemHeight - 8) / 2;

            if (this.iconFunction != null) {
                Identifier icon = this.iconFunction.apply(item);
                if (icon != null) {
                    int iconSize = Math.min(12, this.itemHeight - 4);
                    int iconY = rowY + (this.itemHeight - iconSize) / 2;
                    context.drawTexturedQuad(
                        icon, contentX, iconY, contentX + iconSize,
                        iconY + iconSize, 0f, 1f, 0f, 1f
                    );
                    contentX += iconSize + 3;
                }
            }

            Text label = this.textFunction.apply(item);
            int maxTextW = pw - (contentX - px) - 4;
            int textColor =
            isSelected ? 0xff00e04b : (isHovered ? 0xffffffff : 0xffcccccc);
            String text =
            tr.trimToWidth(label.getString(), Math.max(0, maxTextW));
            context.drawTextWithShadow(tr, text, contentX, textY, textColor);
        }

        if (itemCount > this.maxVisibleItems) {
            float ratio = (float)this.maxVisibleItems / itemCount;
            int barH = Math.max(6, (int)((ph - 2) * ratio));
            int scrollRange = ph - 2 - barH;
            int barY = py + 1 + (int)(
                scrollRange * ((float)this.scrollOffset / maxOffset)
            );
            int barX = px + pw - 3;
            context.fill(barX, barY, barX + 2, barY + barH, 0xff888888);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (!this.active || !this.visible) {
            return false;
        }
        double mx = click.x();
        double my = click.y();

        if (this.isOpen) {
            int px = this.getPopupX();
            int py = this.getPopupY();
            int pw = this.getPopupWidth();
            int ph = this.getPopupHeight();

            if (mx >= px && mx < px + pw && my >= py && my < py + ph) {
                int clickedRow = (int)(my - py - 1) / this.itemHeight;
                int visibleCount =
                Math.min(this.items.size(), this.maxVisibleItems);
                int targetIdx = this.scrollOffset + clickedRow;
                if (my >= py + 1 && clickedRow >= 0 &&
                    clickedRow < visibleCount &&
                    targetIdx < this.items.size()) {
                    this.selectedItem = this.items.get(targetIdx);
                    this.onSelect.accept(this.selectedItem);
                    this.isOpen = false;
                    return true;
                }
            }
            if (this.isMouseOver(mx, my)) {
                this.isOpen = false;
                return true;
            }
            this.isOpen = false;
            return false;
        }

        if (this.isMouseOver(mx, my)) {
            this.isOpen = true;
            return true;
        }
        return false;
    }

    public boolean
    handleMouseScrolled(double mouseX, double mouseY, double verticalAmount) {
        if (!this.isOpen || this.items.size() <= this.maxVisibleItems) {
            return false;
        }
        int px = this.getPopupX();
        int py = this.getPopupY();

        if (!(mouseX >= px && mouseX < px + this.getPopupWidth() &&
              mouseY >= py && mouseY < py + this.getPopupHeight())) {
            return false;
        }
        int maxOffset = this.items.size() - this.maxVisibleItems;
        this.scrollOffset =
        verticalAmount > 0 ? Math.max(0, this.scrollOffset - 1) :
        Math.min(maxOffset, this.scrollOffset + 1);
        return true;
    }

    @Override
    protected void appendClickableNarrations(NarrationMessageBuilder builder) {
        this.appendDefaultNarrations(builder);
    }
}
