package io.github.eat_ram.cntrafficsymbols.core.struct;

import net.minecraft.state.property.EnumProperty;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;

public enum HorPosition9 implements net.minecraft.util.StringIdentifiable {
    CENTER("center", 0), NORTH("north", 1), NORTHEAST("northeast", 2),
    EAST("east", 3), SOUTHEAST("southeast", 4), SOUTH("south", 5),
    SOUTHWEST("southwest", 6), WEST("west", 7), NORTHWEST("northwest", 8);

    public final @NotNull String str;
    public final @Range(from = 0, to = 8) int id;

    HorPosition9(@NotNull String n, @Range(from = 0, to = 8) int i) {
        this.str = n;
        this.id = i;
    }

    @Override
    @Contract(pure = true)
    public @NotNull String asString() {
        return this.str;
    }

    private static final HorPosition9[] VARS = {
        CENTER, NORTH, NORTHEAST, EAST, SOUTHEAST, SOUTH, SOUTHWEST, WEST,
        NORTHWEST
    };

    @Contract(pure = true)
    public static HorPosition9 byID(int id) {
        return VARS[id];
    }

    public static final EnumProperty<HorPosition9> POSITION =
    EnumProperty.of("position", HorPosition9.class);
}
