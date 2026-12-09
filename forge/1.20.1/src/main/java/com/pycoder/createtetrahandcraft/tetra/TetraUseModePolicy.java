package com.pycoder.createtetrahandcraft.tetra;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.Optional;

/** Resolves two-head Hand Made behavior with right-to-left fallback for competing heads. */
public final class TetraUseModePolicy {
    public static final String PRESS_HAMMER = "press_hammer";
    public static final String MORTAR = "mortar";
    public static final String CRUSHER_MORTAR = "crusher_mortar";
    public static final String STIRRING_STAFF = "stirring_staff";
    public static final String POINTER = "pointer";
    public static final String HAND_SAW = "hand_saw";
    public static final String BELLOWS = "bellows";
    public static final String INFUSION_GUN = "infusion_gun";

    private TetraUseModePolicy() {}

    public static Optional<String> resolveUniqueMode(List<String> leftHeadModes, List<String> rightHeadModes) {
        Set<String> left = resolveHeadModes(leftHeadModes);
        Set<String> right = resolveHeadModes(rightHeadModes);
        if (left.size() > 1 || right.size() > 1) {
            return Optional.empty();
        }
        // This resolver is used only when no action-specific native Tetra path has already
        // claimed the interaction. For remaining competing Hand Made behaviors, right wins.
        if (!right.isEmpty()) {
            return Optional.of(right.iterator().next());
        }
        return left.size() == 1 ? Optional.of(left.iterator().next()) : Optional.empty();
    }

    private static Set<String> resolveHeadModes(List<String> modes) {
        Set<String> effective = new LinkedHashSet<>(modes);
        if (effective.contains(CRUSHER_MORTAR)) {
            effective.remove(MORTAR);
        }
        return effective;
    }
}
