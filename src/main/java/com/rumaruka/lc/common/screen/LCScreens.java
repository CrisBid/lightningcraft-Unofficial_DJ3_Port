package com.rumaruka.lc.common.screen;

import java.text.DecimalFormat;

final class LCScreens {
    private static final DecimalFormat DF = new DecimalFormat("0.#");

    private LCScreens() {}

    static String formatLE(double value) {
        return DF.format(value);
    }
}
