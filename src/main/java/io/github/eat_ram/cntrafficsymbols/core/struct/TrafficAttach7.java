package io.github.eat_ram.cntrafficsymbols.core.struct;

import net.minecraft.state.property.EnumProperty;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

public enum TrafficAttach7 implements net.minecraft.util.StringIdentifiable {
    MIDDLE("middle", 0), UP("up", 1), DOWN("down", 2), CEILING("ceiling", 3),
    LEFT("left", 4), RIGHT("right", 5), CENTER("center", 6);

    public final @NotNull String str;
    public final @Range(from = 0, to = 6) int id;

    TrafficAttach7(@NotNull String n, @Range(from = 0, to = 6) int i) {
        this.str = n;
        this.id = i;
    }

    @Override
    @Contract(pure = true)
    public @NotNull String asString() {
        return this.str;
    }

    private static final TrafficAttach7[] VARS =
    {MIDDLE, UP, DOWN, CEILING, LEFT, RIGHT, CENTER};

    @Contract(pure = true)
    public static TrafficAttach7 byID(int id) {
        return VARS[id];
    }

    public static final EnumProperty<TrafficAttach7> ATTACHMENT =
    EnumProperty.of("attachment", TrafficAttach7.class);
}
