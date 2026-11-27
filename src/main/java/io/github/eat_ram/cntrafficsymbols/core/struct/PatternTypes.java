package io.github.eat_ram.cntrafficsymbols.core.struct;

import java.util.Collections;
import java.util.Set;

import it.unimi.dsi.fastutil.objects.Object2ByteLinkedOpenHashMap;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.UnmodifiableView;

public abstract class PatternTypes {
    private static final @NotNull Object2ByteLinkedOpenHashMap<@NotNull String>
    STR_TO_ID = new Object2ByteLinkedOpenHashMap<>();
    private static final String @NotNull[] ID_TO_STR = new String[256];

    @Contract("_, _ -> param1")
    public static byte register(byte id, @NotNull String str)
    throws IllegalArgumentException {
        if (id == -1) {
            throw new IllegalArgumentException("id cannot be -1");
        }
        int index = Byte.toUnsignedInt(id);
        if (ID_TO_STR[index] != null) {
            throw new IllegalArgumentException(id + " is already registered");
        }
        if (STR_TO_ID.containsKey(str)) {
            throw new IllegalArgumentException(str + " is already registered");
        }
        ID_TO_STR[index] = str;
        STR_TO_ID.put(str, id);
        return id;
    }

    @Contract(pure = true)
    public static @Nullable String get(byte id) {
        return ID_TO_STR[Byte.toUnsignedInt(id)];
    }

    public static byte get(@NotNull String str) {
        return STR_TO_ID.getByte(str);
    }

    public static @NotNull @UnmodifiableView Set<@NotNull String>
    getRegisteredStrings() {
        return Collections.unmodifiableSet(STR_TO_ID.keySet());
    }

    static {
        STR_TO_ID.defaultReturnValue((byte)-1);
    }

    @Contract(value = "-> fail", pure = true)
    private PatternTypes() {
        throw new UnsupportedOperationException("Utility class");
    }
}
