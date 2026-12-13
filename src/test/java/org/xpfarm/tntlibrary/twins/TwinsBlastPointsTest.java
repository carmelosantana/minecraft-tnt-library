/*
 * TNTLibrary - a custom-TNT framework and a set of creative, premium explosives.
 * Copyright (C) 2026 Carmelo Santana
 *
 * This program is free software: you can redistribute it and/or modify it under the
 * terms of the GNU Affero General Public License as published by the Free Software
 * Foundation, either version 3 of the License, or (at your option) any later version.
 * See the LICENSE file at the project root for the full license text.
 */
package org.xpfarm.tntlibrary.twins;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/** The beam is thinned and staggered: a long Twins beam is no longer ~65 same-tick explosions. */
final class TwinsBlastPointsTest {

    private static final UUID WORLD = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private static List<Vec3> beam(int length) {
        return TwinsBeam.samplePoints(new TwinLocation(WORLD, 0, 0, 0),
                new TwinLocation(WORLD, length, 0, 0));
    }

    @Test
    void maxDistanceBeamIsCappedWellBelowOnePerBlock() {
        List<Vec3> samples = beam(64);
        assertEquals(65, samples.size(), "precondition: the old one-blast-per-block count");
        for (float power = 1f; power <= 8f; power++) {
            List<Vec3> blasts = TwinsBeam.blastPoints(samples, power);
            assertTrue(blasts.size() <= TwinsBeam.MAX_BLASTS, "power " + power + ": " + blasts.size());
        }
        // 64 blocks at the cap's minimum step of ceil(64/15) = 5: 0,5,..,60 plus the far endpoint.
        assertEquals(14, TwinsBeam.blastPoints(samples, 3f).size());
    }

    @Test
    void endpointsAlwaysBlastSoBothTwinsAreCarved() {
        List<Vec3> samples = beam(37);
        List<Vec3> blasts = TwinsBeam.blastPoints(samples, 3f);
        assertEquals(samples.get(0), blasts.get(0));
        assertEquals(samples.get(samples.size() - 1), blasts.get(blasts.size() - 1));
    }

    @Test
    void defaultPowerSpacesBlastsFourBlocksApart() {
        assertEquals(4, TwinsBeam.blastSpacing(3f));
        List<Vec3> blasts = TwinsBeam.blastPoints(beam(20), 3f);
        // 0,4,8,12,16,20 -> six blasts, every gap <= the spacing so the craters overlap.
        assertEquals(6, blasts.size());
        for (int i = 1; i < blasts.size(); i++) {
            assertTrue(blasts.get(i).x() - blasts.get(i - 1).x() <= 4.0 + 1e-9);
        }
    }

    @Test
    void spacingIsClampedToTwoThroughSix() {
        assertEquals(2, TwinsBeam.blastSpacing(1f));
        assertEquals(6, TwinsBeam.blastSpacing(8f));
    }

    @Test
    void shortBeamsAreLeftAlone() {
        assertEquals(2, TwinsBeam.blastPoints(beam(1), 3f).size());
        assertEquals(1, TwinsBeam.blastPoints(TwinsBeam.samplePoints(
                new TwinLocation(WORLD, 0, 0, 0), new TwinLocation(WORLD, 0, 0, 0)), 3f).size());
    }

    @Test
    void blastsAreStaggeredTwoPerTick() {
        assertEquals(0, TwinsBeam.staggerTick(0));
        assertEquals(0, TwinsBeam.staggerTick(1));
        assertEquals(1, TwinsBeam.staggerTick(2));
        assertEquals((TwinsBeam.MAX_BLASTS - 1) / 2, TwinsBeam.staggerTick(TwinsBeam.MAX_BLASTS - 1));
    }
}
