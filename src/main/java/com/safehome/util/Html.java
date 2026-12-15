package com.safehome.util;

import java.sql.Date;
import java.sql.Timestamp;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Locale;

/** Helpers used by JSP pages: HTML escaping (prevents XSS) and formatting. */
public final class Html {

    private Html() { }

    public static String esc(Object value) {
        if (value == null) return "";
        String s = value.toString();
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '<':  sb.append("&lt;");   break;
                case '>':  sb.append("&gt;");   break;
                case '&':  sb.append("&amp;");  break;
                case '"':  sb.append("&quot;"); break;
                case '\'': sb.append("&#39;");  break;
                default:   sb.append(c);
            }
        }
        return sb.toString();
    }

    public static String money(double amount) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
        nf.setMaximumFractionDigits(0);
        return nf.format(amount);
    }

    public static String date(Date d) {
        return d == null ? "-" : new SimpleDateFormat("dd MMM yyyy").format(d);
    }

    public static String dateTime(Timestamp t) {
        return t == null ? "-" : new SimpleDateFormat("dd MMM yyyy, hh:mm a").format(t);
    }

    public static String selected(boolean condition) {
        return condition ? " selected" : "";
    }

    public static String checked(boolean condition) {
        return condition ? " checked" : "";
    }
}
