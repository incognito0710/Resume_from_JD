package com.example.resumetailor.service;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public final class TextMatchUtil {
    private TextMatchUtil() {
    }

    public static Set<String> tokenize(String input) {
        if (input == null || input.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(input.toLowerCase(Locale.ROOT).split("[^a-z0-9+#.]+"))
                .map(String::trim)
                .filter(token -> token.length() > 1)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    public static double overlapScore(String a, String b) {
        Set<String> first = tokenize(a);
        Set<String> second = tokenize(b);
        if (first.isEmpty() || second.isEmpty()) {
            return 0.0;
        }
        long intersection = first.stream().filter(second::contains).count();
        return intersection / (double) Math.max(first.size(), second.size());
    }
}
