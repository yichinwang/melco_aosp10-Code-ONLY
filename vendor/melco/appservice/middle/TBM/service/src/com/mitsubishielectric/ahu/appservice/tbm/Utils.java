/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm;

public final class Utils {

    private Utils() {
        // Utility class have to have private c-tor.
    }

    public static <T> boolean matchesArrayBounds(T[] array, int index) {
        return index >= 0 && index < array.length;
    }
}
