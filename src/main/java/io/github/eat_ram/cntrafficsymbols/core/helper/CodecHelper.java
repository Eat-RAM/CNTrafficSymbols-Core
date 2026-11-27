package io.github.eat_ram.cntrafficsymbols.core.helper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;

import org.apache.commons.lang3.tuple.Pair;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

public abstract class CodecHelper {
    public static <L, R> Codec<Pair<L, R>> pairCodec(
        String leftKey, Codec<L> leftCodec,
        String rightKey, Codec<R> rightCodec
    ) {
        return RecordCodecBuilder.create(i -> i.group(
            leftCodec.fieldOf(leftKey).forGetter(Pair::getLeft),
            rightCodec.fieldOf(rightKey).forGetter(Pair::getRight)
        ).apply(i, Pair::of));
    }

    public static <K, V, M extends Map<K, V>> Codec<M> mapListCodec(
        String keyName, Codec<K> keyCodec, String valName, Codec<V> valCodec,
        @NotNull IntFunction<@NotNull M> mapProvider,
        @NotNull IntFunction<? extends @NotNull List<Pair<K, V>>> listProvider
    ) {
        return pairCodec(keyName, keyCodec, valName, valCodec).listOf().xmap(
            list -> {
                M map = mapProvider.apply(list.size());
                for (Pair<K, V> p : list) {
                    map.put(p.getLeft(), p.getRight());
                }
                return map;
            },
            map -> {
                List<Pair<K, V>> list = listProvider.apply(map.size());
                for (Map.Entry<K, V> e : map.entrySet()) {
                    list.add(Pair.of(e));
                }
                return list;
            }
        );
    }

    public static <K, V> Codec<Map<K, V>> mapListCodec(
        String keyName, Codec<K> keyCodec, String valName, Codec<V> valCodec
    ) {
        return mapListCodec(
            keyName, keyCodec, valName, valCodec, HashMap::new, ArrayList::new
        );
    }

    @Contract(value = "-> fail", pure = true)
    private CodecHelper() {
        throw new UnsupportedOperationException("Utility class");
    }
}
