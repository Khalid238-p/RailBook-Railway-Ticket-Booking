package com.khalid.railbook.util;

import java.security.SecureRandom;

/** Generates 10-digit PNR numbers. Static on purpose: PowerMock is used to mock it in tests. */
public final class PnrGenerator {
    private static final SecureRandom RANDOM = new SecureRandom();

    private PnrGenerator() { }

    public static String next() {
        StringBuilder sb = new StringBuilder(10);
        for (int i = 0; i < 10; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }
}
