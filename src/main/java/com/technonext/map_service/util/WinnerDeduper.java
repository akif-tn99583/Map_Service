package com.technonext.map_service.util;

import java.util.*;
import java.util.function.Function;

public final class WinnerDeduper<T, K> {

    private final Function<T, K> keyExtractor;
    private final Comparator<T> winnerComparator;

    public WinnerDeduper(Function<T, K> keyExtractor, Comparator<T> winnerComparator) {
        this.keyExtractor = Objects.requireNonNull(keyExtractor);
        this.winnerComparator = Objects.requireNonNull(winnerComparator);
    }

    /**
     * Dedupe within a batch, keeping a deterministic winner per key.
     */
    public List<T> dedupe(List<T> items) {
        if (items == null || items.isEmpty()) return List.of();

        Map<K, T> winners = new LinkedHashMap<>((int) (items.size() / 0.75f) + 1);

        for (T item : items) {
            K key = keyExtractor.apply(item);
            if (key == null) continue;

            T current = winners.get(key);
            if (current == null || winnerComparator.compare(item, current) > 0) {
                winners.put(key, item);
            }
        }
        return new ArrayList<>(winners.values());
    }
}
