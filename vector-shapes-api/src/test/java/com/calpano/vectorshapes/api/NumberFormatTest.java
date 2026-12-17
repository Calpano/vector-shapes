package com.calpano.vectorshapes.api;

import org.junit.jupiter.api.Test;

import static com.google.common.truth.Truth.assertThat;
import static com.google.common.truth.Truth.assertWithMessage;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NumberFormatTest {

    /** Value, decimals, and what C's printf("%.nf") wrote for it on macOS, which agrees with glibc. */
    private static final Object[][] PRINTF = {
            {0.125, 2, "0.12"}, {0.375, 2, "0.38"}, {2.675, 2, "2.67"}, {1.005, 2, "1.00"}, {0.045, 2, "0.04"},
            {1.115, 2, "1.11"}, {2.5, 0, "2"}, {3.5, 0, "4"}, {0.5, 0, "0"}, {1.5, 0, "2"}, {-0.125, 2, "-0.12"},
            {-2.675, 2, "-2.67"}, {0.0049999999999999996, 2, "0.00"}, {0.005, 2, "0.01"}, {1234.5675, 3, "1234.568"},
            {8.345, 2, "8.35"}, {0.001, 2, "0.00"}, {0.995, 2, "0.99"}, {9.995, 2, "9.99"}, {-0.004, 2, "-0.00"},
    };

    /** printf's output without trailing zeros, and without the sign of zero. */
    private static String stripped(String printf) {
        String s = printf.contains(".") ? printf.replaceAll("0+$", "").replaceAll("\\.$", "") : printf;
        return s.equals("-0") ? "0" : s;
    }

    @Test
    void likePrintfMatchesC() {
        for (Object[] c : PRINTF) {
            double value = (double) c[0];
            int decimals = (int) c[1];
            assertWithMessage(value + " to " + decimals).that(NumberFormat.likePrintf(decimals).format(value))
                    .isEqualTo(stripped((String) c[2]));
        }
    }

    @Test
    void roundingModesDifferOnTies() {
        assertThat(NumberFormat.decimals(2).format(0.125)).isEqualTo("0.13");
        assertThat(NumberFormat.roundedAsWhole(2).format(0.125)).isEqualTo("0.13");
        assertThat(NumberFormat.likePrintf(2).format(0.125)).isEqualTo("0.12");
        assertThat(NumberFormat.decimals(2).format(2.675)).isEqualTo("2.67");
        assertThat(NumberFormat.roundedAsWhole(2).format(2.675)).isEqualTo("2.68");
        assertThat(NumberFormat.likePrintf(2).format(2.675)).isEqualTo("2.67");
        assertThat(NumberFormat.decimals(2).format(1.115)).isEqualTo("1.12");
        assertThat(NumberFormat.roundedAsWhole(2).format(1.115)).isEqualTo("1.12");
        assertThat(NumberFormat.likePrintf(2).format(1.115)).isEqualTo("1.11");
        assertThat(NumberFormat.likePrintf(0).format(2.5)).isEqualTo("2");
        assertThat(NumberFormat.likePrintf(2).format(-0.001)).isEqualTo("0");
        assertThat(NumberFormat.likePrintf(3).format(-1.5)).isEqualTo("-1.5");
        assertThrows(IllegalArgumentException.class, () -> NumberFormat.likePrintf(10));
        assertThrows(IllegalArgumentException.class, () -> NumberFormat.roundedAsWhole(-1));
    }
}
