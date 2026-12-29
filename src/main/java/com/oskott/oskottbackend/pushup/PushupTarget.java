package com.oskott.oskottbackend.pushup;

import java.time.LocalDate;

/**
 * The 365-pushup challenge's daily target: 1 pushup on Jan 1st, rising by one
 * each day to 365 (or 366 in a leap year) on Dec 31st.
 */
public final class PushupTarget {

    private PushupTarget() {}

    public static int target(LocalDate date) {
        return date.getDayOfYear();
    }
}
