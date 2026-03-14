package com.mitsubishielectric.ahu.appservice.ota.common.updater;

import android.util.Pair;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

public class ProgressNormalizer {
    private static final Map<EEcuType, Pair<Double, Double>> sProgressMap = new EnumMap<>(EEcuType.class);

    private ProgressNormalizer() {}

    /**
     * Add progress section for {@link EEcuType}
     * @param type is desired ecu type
     * @param start is desired start of progress window (0..99%)
     * @param end is desired end of progress window (1..100%)
     */
    public static void addProgressSection(EEcuType type, float start, float end) {
        Objects.requireNonNull(type, "Update type is null!");
        if (start >= end ) {
            throw new IllegalArgumentException("Start must be less then end");
        }

        final double width = (double)end - (double)start;
        sProgressMap.put(type, new Pair<>((double)start, width));
    }

    /**
     * Get normalized progress according to previously added progress window
     * (see {@link ProgressNormalizer#addProgressSection(EEcuType, float, float)} ()})
     * or non changed {@param inputProgress}
     *
     * @param type is desired ecu type
     * @param inputProgress input progress from specific {@link EEcuType} in range (0..100%)
     * @return normalized progress according to previously added progress
     * window (see {@link ProgressNormalizer#addProgressSection(EEcuType, float, float)}) or {@param inputProgress}
     */
    public static int getProgressForUpdateType(EEcuType type, float inputProgress) {
        if (inputProgress < 0 || inputProgress > 100) {
            throw new IllegalArgumentException("inputProgress is out of range [0..100]");
        }

        if (sProgressMap.isEmpty()) {
            return (int) inputProgress;
        }

        if (!sProgressMap.containsKey(type)) {
            // todo: improve logic
            return (int) inputProgress;
        }

        final double shift = sProgressMap.get(type).first;
        final double width = sProgressMap.get(type).second;

        return (int) (inputProgress * width / 100.0d + shift);
    }
}
