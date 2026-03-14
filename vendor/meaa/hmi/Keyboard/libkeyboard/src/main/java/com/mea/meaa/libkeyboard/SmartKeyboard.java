package com.mitsubishielectric.ahu.libkeyboard;

import android.inputmethodservice.Keyboard;
import androidx.annotation.IntDef;
import androidx.annotation.Nullable;
import androidx.annotation.StringDef;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 * <p>
 * It provides the methods to enable/disable {@link Keyboard.Key} to input
 */
public interface SmartKeyboard {

    @interface Config {
        String PACKAGE_NAME = "com.android.inputmethod.latin";
        String CLASS_NAME = "com.android.inputmethod.latin.smartinput.SmartInputService";
    }

    /**
     * the action key performs a "123" operation
     */
    int IME_ACTION_123 = 0x00000008;

    @IntDef({Codes.CODE_SHIFT,
            Codes.CODE_CAPSLOCK,
            Codes.CODE_OUTPUT_TEXT,
            Codes.CODE_SWITCH_ALPHA_SYMBOL,
            Codes.CODE_DONE,
            Codes.CODE_DELETE,
            Codes.CODE_SETTINGS,
            Codes.CODE_SHORTCUT,
            Codes.CODE_ACTION_NEXT,
            Codes.CODE_ACTION_PREVIOUS,
            Codes.CODE_LANGUAGE_SWITCH,
            Codes.CODE_EMOJI,
            Codes.CODE_SHIFT_ENTER,
            Codes.CODE_SYMBOL_SHIFT,
            Codes.CODE_ALPHA_FROM_EMOJI,
            Codes.CODE_TAB,
            Codes.CODE_SPACE,
            Codes.CODE_INVERTED_QUESTION_MARK,
            Codes.CODE_INVERTED_EXCLAMATION_MARK,
            Codes.CODE_LANGUAGE_CHANGED
    })
    @Retention(RetentionPolicy.SOURCE)
    @interface Codes {
        int CODE_SHIFT = -1;
        int CODE_CAPSLOCK = -2;
        int CODE_SWITCH_ALPHA_SYMBOL = -3;
        int CODE_OUTPUT_TEXT = -4;
        int CODE_DELETE = -5;
        int CODE_SETTINGS = -6;
        int CODE_SHORTCUT = -7;
        int CODE_ACTION_NEXT = -8;
        int CODE_ACTION_PREVIOUS = -9;
        int CODE_LANGUAGE_SWITCH = -10;
        int CODE_EMOJI = -11;
        int CODE_SHIFT_ENTER = -12;
        int CODE_SYMBOL_SHIFT = -13;
        int CODE_ALPHA_FROM_EMOJI = -14;
        int CODE_ENTER = '\n';
        int CODE_TAB = '\t';
        int CODE_SPACE = ' ';
        int CODE_INVERTED_QUESTION_MARK = 0xBF; // ¿
        int CODE_INVERTED_EXCLAMATION_MARK = 0xA1; // ¡
        int CODE_DONE = CODE_ENTER;
        int CODE_LANGUAGE_CHANGED = -1000;
    }

    @StringDef({KeyId.KEY_AVAILABLE_CHARS, KeyId.KEY_AVAILABLE_SPECIAL_CODES})
    @Retention(RetentionPolicy.SOURCE)
    @interface KeyId {
        String KEY_AVAILABLE_CHARS = "_key_available_chars_";
        String KEY_AVAILABLE_SPECIAL_CODES = "_key_available_special_codes_";
    }

    @IntDef({MessageId.MSG_SETTING_AVAILABLE_CHARS, MessageId.MSG_GETTING_AVAILABLE_CHARS})
    @Retention(RetentionPolicy.SOURCE)
    @interface MessageId {
        int MSG_SETTING_AVAILABLE_CHARS = 1013;
        int MSG_GETTING_AVAILABLE_CHARS = 1014;
    }


    /**
     * Set available array of char, that are available to input
     * <p>
     * If array is null, all keys are available to input.
     * If array is empty, all keys are not available to input.
     *
     * @param keys array of char
     */
    void setAvailableKeys(@Nullable char... keys);

    /**
     * Available array of chars
     *
     * @return the array of char indices for the available keys.
     * If the array is null, all keys are available to input.
     * If array is empty, all keys are not available to input.
     */
    @Nullable
    char[] getAvailableKeys();
}
