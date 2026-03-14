/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.inputmethod.latin.smartinput;

import android.inputmethodservice.Keyboard;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 *
 * It provides the methods to enable/disable {@link Keyboard.Key} to input
 */
public interface SmartInput {

    /**
     * the action key performs a "123" operation
     */
    int IME_ACTION_123 = 0x00000008;


    /**
     * Save all keys data present in all keyboards, including subkeys appearing on long press
     * <p>
     *
     * @param chars array of char
     * @param specialCodes array of int, codes of special symbols like shift, delete etc.
     *                     these values is aligned with constants in
     *                     {@link com.android.inputmethod.keyboard.internal.KeyboardCodesSet}.
     */
    void saveTotalKeySet(@NonNull char[] chars, @Nullable int... specialCodes);

    /**
     * Set available array of char, that are available to input
     * <p>
     * If array is null, all keys are available to input.
     * If array is empty, all keys are not available to input.
     *
     * @param keys array of char
     * @param specialCodes array of int, codes of special symbols like shift, delete etc.
     *                     these values is aligned with constants in
     *                     {@link com.android.inputmethod.keyboard.internal.KeyboardCodesSet}.
     */
    void setAvailableKeys(@Nullable char[] keys, @Nullable int... specialCodes);

    /**
     * Available array of chars
     *
     * @return the array of char indices for the available keys.
     * If the array is null, all keys are available to input.
     * If array is empty, all keys are not available to input.
     */
    @Nullable
    char[] getAvailableKeys();

    /**
     * Enables abc mode, "123" switcher and long press event are blocked
     * for this mode
     * @param abcMode
     */
    void setAbcMode(boolean abcMode);
}
