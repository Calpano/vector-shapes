package com.calpano.vectorshapes;

import com.calpano.vectorshapes.SvgReader.Fate;
import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;

/** The round trip of the SVG files of resvg's tests in {@code src/test/resources/resvg-tests}. */
class ResvgTest extends RoundTripTest {

    private static final int FILES = 1868;

    ResvgTest() {
        super("resvg-tests");
    }

    @Test
    void allFilesAreThere() {
        assertThat(cases).hasSize(FILES);
    }

    /** What was reached once must not get worse. */
    @Test
    void asManyFilesAreIdenticalAsBefore() {
        assertThat(cases.stream().filter(Case::isIdenticalRoot).count()).isAtLeast(3);
        assertThat(cases.stream().filter(c -> c.literal().equals(c.drawing().rootXml())).count()).isAtLeast(655);
        assertThat(attributes(Fate.TYPED).count()).isAtLeast(41_034);
    }
}
