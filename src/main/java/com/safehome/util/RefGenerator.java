package com.safehome.util;

import java.security.SecureRandom;
import java.text.SimpleDateFormat;
import java.util.Date;

/** Generates booking reference numbers such as SH-261215-7K3Q using StringBuilder. */
public final class RefGenerator {

    private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private RefGenerator() { }

    public static String newBookingRef() {
        StringBuilder sb = new StringBuilder("SH-");
        sb.append(new SimpleDateFormat("yyMMdd").format(new Date()));
        sb.append('-');
        for (int i = 0; i < 4; i++) {
            sb.append(CHARS.charAt(RANDOM.nextInt(CHARS.length())));
        }
        return sb.toString();
    }
}
