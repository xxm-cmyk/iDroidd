// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

import java.util.Arrays;
import java.util.List;

/** Plain-main checks for the per-core CPU feature intersection. */
public final class CpuFeaturesTest {
    private CpuFeaturesTest() { }

    public static void main(String[] args) {
        // One core: its Features line is the answer as-is.
        List<String> one = CpuFeatures.common(Arrays.asList(
                "processor\t: 0", "Features\t: fp asimd atomics paca"));
        check(one.contains("atomics") && one.contains("paca"), "single core");
        check(CpuFeatures.missing(one, new String[] {"atomics", "paca"}) == null,
                "nothing missing");

        // Helio G80 (Galaxy A14 SM-A145P): Cortex-A75 and Cortex-A55 cores.
        // atomics is on both, paca on neither, and jscvt/sha3 only on one
        // side each, so none of those three may count as present.
        List<String> g80 = CpuFeatures.common(Arrays.asList(
                "Features\t: fp asimd aes pmull sha1 sha2 crc32 atomics sha3",
                "Features\t: fp asimd aes pmull sha1 sha2 crc32 atomics jscvt"));
        check(g80.contains("atomics"), "G80 atomics on every core");
        check(!g80.contains("paca"), "G80 has no paca");
        check(!g80.contains("jscvt") && !g80.contains("sha3"),
                "G80 partial features do not count");
        check("paca".equals(CpuFeatures.missing(g80, new String[] {"paca"})),
                "G80 missing reports paca");

        // A feature on only one of several cores does not count.
        List<String> partial = CpuFeatures.common(Arrays.asList(
                "Features : fp atomics paca", "Features : fp atomics"));
        check(partial.contains("atomics") && !partial.contains("paca"),
                "one-core feature excluded");
        check("paca, jscvt".equals(CpuFeatures.missing(
                partial, new String[] {"paca", "atomics", "jscvt"})),
                "missing lists each absent feature");

        // No usable Features line means unknown, not an empty feature set.
        check(CpuFeatures.common(Arrays.asList("processor : 0")) == null,
                "no Features line is null");
        check(CpuFeatures.common(Arrays.asList("")) == null, "empty line is null");
        check(CpuFeatures.common(Arrays.asList("Features :")) == null,
                "empty Features line is null");

        // Lines without a colon are skipped, not fatal.
        List<String> skipped = CpuFeatures.common(Arrays.asList(
                "not a cpuinfo line", "Features : fp atomics"));
        check(skipped.contains("atomics"), "colon-less lines skipped");

        System.out.println("CpuFeaturesTest OK");
    }

    private static void check(boolean condition, String what) {
        if (!condition) throw new AssertionError(what);
    }
}
