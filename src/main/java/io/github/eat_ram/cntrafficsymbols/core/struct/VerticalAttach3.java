package io.github.eat_ram.cntrafficsymbols.core.struct;

import net.minecraft.state.property.EnumProperty;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

public enum VerticalAttach3 implements net.minecraft.util.StringIdentifiable {
    LEFT("left", 0), MIDDLE("middle", 1), RIGHT("right", 2);

    public final @NotNull String str;
    public final @Range(from = 0, to = 2) int id;

    VerticalAttach3(@NotNull String n, @Range(from = 0, to = 2) int i) {
        this.str = n;
        this.id = i;
    }

    @Override
    @Contract(pure = true)
    public @NotNull String asString() {
        return this.str;
    }

    private static final VerticalAttach3[] VARS = {LEFT, MIDDLE, RIGHT};

    @Contract(pure = true)
    public static VerticalAttach3 byID(int id) {
        return VARS[id];
    }

    public static final EnumProperty<VerticalAttach3> ATTACHMENT =
    EnumProperty.of("attachment", VerticalAttach3.class);
}
