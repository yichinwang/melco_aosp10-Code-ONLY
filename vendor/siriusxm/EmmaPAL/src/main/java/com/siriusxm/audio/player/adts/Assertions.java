package com.siriusxm.audio.player.adts;

import android.text.TextUtils;

/**
 * This file has been modified to work with our specialized player
 */

/**
 * Provides methods for asserting the truth of expressions and properties.
 */
public final class Assertions {

    private Assertions() {
    }

    /**
     * Ensures the truth of an expression involving one or more arguments passed to the calling
     * method.
     *
     * @param expression A boolean expression.
     * @throws IllegalArgumentException If {@code expression} is false.
     */
    public static void checkArgument(boolean expression) {
        if (!expression) {
            throw new IllegalArgumentException();
        }
    }

    /**
     * Ensures the truth of an expression involving the state of the calling instance.
     *
     * @param expression A boolean expression.
     * @throws IllegalStateException If {@code expression} is false.
     */
    public static void checkState(boolean expression) {
        if (!expression) {
            throw new IllegalStateException();
        }
    }

    /**
     * Ensures that an object reference is not null.
     *
     * @param reference An object reference.
     * @return The non-null reference that was validated.
     * @throws NullPointerException If {@code reference} is null.
     */
    public static <T> T checkNotNull(T reference) {
        if (reference == null) {
            throw new NullPointerException();
        }
        return reference;
    }

    /**
     * Ensures that an object reference is not null.
     *
     * @param reference An object reference.
     * @param errorMessage The exception message to use if the check fails. The message is
     * converted
     * to a string using {@link String#valueOf(Object)}.
     * @return The non-null reference that was validated.
     * @throws NullPointerException If {@code reference} is null.
     */
    public static <T> T checkNotNull(T reference, Object errorMessage) {
        if (reference == null) {
            throw new NullPointerException(String.valueOf(errorMessage));
        }
        return reference;
    }

    /**
     * Ensures that a string passed as an argument to the calling method is not null or 0-length.
     *
     * @param string A string.
     * @return The non-null, non-empty string that was validated.
     * @throws IllegalArgumentException If {@code string} is null or 0-length.
     */
    public static String checkNotEmpty(String string) {
        if (TextUtils.isEmpty(string)) {
            throw new IllegalArgumentException();
        }
        return string;
    }
}
