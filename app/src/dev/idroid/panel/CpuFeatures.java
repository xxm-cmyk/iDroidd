// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * The CPU features every core has, from /proc/cpuinfo. A heterogeneous SoC
 * (big and little cores) lists one Features line per core, and a feature
 * only some cores have cannot be relied on: a thread may run on any core.
 * So the check intersects every Features line instead of reading the first.
 */
final class CpuFeatures {
    private CpuFeatures() { }

    /**
     * The intersection of every Features line in cpuinfo, in the order the
     * first line lists them, or null when there is no usable Features line.
     */
    static List<String> common(Iterable<String> lines) {
        Set<String> common = null;
        for (String line : lines) {
            int colon = line.indexOf(':');
            if (colon < 0 || !line.substring(0, colon).trim().equals("Features")) continue;
            Set<String> features = new LinkedHashSet<>();
            for (String feature : line.substring(colon + 1).trim().split("\\s+")) {
                if (!feature.isEmpty()) features.add(feature);
            }
            if (features.isEmpty()) return null;
            if (common == null) common = features;
            else common.retainAll(features);
        }
        return common == null ? null : new ArrayList<>(common);
    }

    /** The wanted features not in have, comma-separated, or null if none. */
    static String missing(List<String> have, String[] wanted) {
        List<String> missing = new ArrayList<>();
        for (String feature : wanted) {
            if (!have.contains(feature)) missing.add(feature);
        }
        return missing.isEmpty() ? null : String.join(", ", missing);
    }
}
