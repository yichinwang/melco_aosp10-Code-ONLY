/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.inputmethod.latin.smartinput;

import android.content.Context;
import android.os.Build;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import android.util.Log;

import com.android.inputmethod.keyboard.KeyboardSwitcher;
import com.android.inputmethod.keyboard.MainKeyboardView;
import com.android.inputmethod.keyboard.internal.MoreKeySpec;
import com.android.inputmethod.latin.common.Constants;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class SmartInputManager implements SmartInput {

    private static final String TAG = SmartInputManager.class.getSimpleName();
    private static final String USER_DEBUG = "userdebug";

    private static final int[] sSupportedSpecialCodes = new int[] {
            Constants.CODE_SHIFT,
            Constants.CODE_CAPSLOCK,
            Constants.CODE_SWITCH_ALPHA_SYMBOL,
            Constants.CODE_OUTPUT_TEXT,
            Constants.CODE_DELETE,
            Constants.CODE_SETTINGS,
            Constants.CODE_ACTION_NEXT,
            Constants.CODE_ACTION_PREVIOUS,
            Constants.CODE_LANGUAGE_SWITCH,
            Constants.CODE_SHIFT_ENTER,
            Constants.CODE_SYMBOL_SHIFT,
            Constants.CODE_ALPHA_FROM_EMOJI,
            Constants.CODE_ENTER,
            Constants.CODE_TAB,
            Constants.CODE_SPACE
    };

    private static final SmartInputManager sInstance = new SmartInputManager();
    private Context mContext;
    private int[] mAvailableSpecialCodes;
    private char[] mAvailableKeys;

    private int[] mTotalSpecialCodes;
    private char[] mTotalKeys;
    private boolean mAbcMode;

    public static SmartInputManager getInstance() {
        sInstance.checkInitialized();
        return sInstance;
    }

    public static void init(final Context context) {
        sInstance.initInternal(context);
    }

    private boolean isInitialized() {
        return mContext != null;
    }

    private void checkInitialized() {
        if (!isInitialized()) {
            throw new RuntimeException(TAG + " is used before initialization");
        }
    }

    private void initInternal(final Context context) {
        if (isInitialized()) {
            return;
        }
        mContext = context;
    }

    public final boolean isAvailableKey(int code) {
        return isAvailableKey(code, null);
    }

    public final boolean isAvailableKey(int code, MoreKeySpec[] moreKeys) {
        boolean result = false;

        //check availability of smart input chars
        if (isIgnoreSmartFilter()) {
            result = true;
        }

        //check main keys
        if (!result && isAvailableCharCode(code)) {
            result = true;
        }

        int indexMain = getArrayIndex(sSupportedSpecialCodes, code);
        if (indexMain >= 0) {
            result = isAvailableSpecialCode(code);
        }

        //check secondary keys in a more popup
        if (!result && moreKeys != null && moreKeys.length > 0) {
            for (MoreKeySpec moreKeySpec : moreKeys) {
                int moreCode = moreKeySpec.mCode;
                if (!result && isAvailableCharCode(moreCode)) {
                    result = true;
                }
                int indexSecondary = getArrayIndex(sSupportedSpecialCodes, moreCode);
                if (indexSecondary >= 0) {
                    result = isAvailableSpecialCode(moreCode);
                }
                if (result) {
                    break;
                }
            }
        }
        return result;
    }

    /**
     * Provides information about the status of the smart filtering feature.
     *
     * @return true if the feature is unavailable, otherwise not
     */
    public final boolean isIgnoreSmartFilter() {
        return mAvailableKeys == null && mAvailableSpecialCodes == null;
    }

    @Override
    public void saveTotalKeySet(@NonNull char[] chars, @Nullable int... specialCodes) {
        printLog("saveTotalKeySet " + chars + ",specialCodes " + specialCodes);

        List<Character> charsToSave = new ArrayList<Character>();

        for(char ch :chars) {
            if(ch == Constants.CODE_ENTER || ch == Constants.CODE_TAB || ch == Constants.CODE_SPACE) {
                //ignore
                printLog("ignore ch=" + ch + ";");
            } else {
                charsToSave.add(ch);
            }
        }
        mTotalKeys = convert(charsToSave);
        int size = specialCodes != null ? specialCodes.length : 0;
        mTotalSpecialCodes = new int[size];

        if (specialCodes != null) {
            int i = 0;
            for (int specialCode : specialCodes) {
                mTotalSpecialCodes[i] = specialCode;
                i++;
            }
        }
    }

    private static char[] convert(final List<Character> list){
        final char[] array = new char[list.size()];
        for(int i = 0; i < array.length; i++)
            array[i] = list.get(i);
        return array;
    }

    @Override
    public void setAvailableKeys(char[] keys, int... specialCodes) {
        printLog("setAvailableKeys " + Arrays.toString(keys) + ",specialCodes " + Arrays.toString(specialCodes));
        mAvailableKeys = keys;

        int size = specialCodes != null ? specialCodes.length : 0;
        mAvailableSpecialCodes = new int[size];

        if (specialCodes != null) {
            int i = 0;
            for (int specialCode : specialCodes) {
                mAvailableSpecialCodes[i] = specialCode;
                i++;
            }
        }

        invalidateAllKeys();
    }

    @Override
    public char[] getAvailableKeys() {
        if (mAvailableKeys == null) {
            return mTotalKeys;
        } else {
            return mAvailableKeys;
        }
    }

    @Override
    public void setAbcMode(boolean abcMode) {
        mAbcMode = abcMode;
    }

    /**
     * Indicates whether abc mode is on
     * @return true if abd mode is on
     */
    public boolean isAbcMode() {
        return mAbcMode;
    }

    /**
     *  Enables long press event for {@link com.android.inputmethod.keyboard.Key}
     *
     * @return true in case supporting long press event
     */
    public final boolean isLongPressEnabled(int code) {
        return code == Constants.CODE_LANGUAGE_SWITCH || !isAbcMode();
    }

    /**
     * Clears current available chars and special codes to input.
     * After calling this method the keyboard will work as standard
     */
    public void clearAvailableKeys() {
        printLog("clearAvailableKeys " + mAvailableKeys + ",mAvailableSpecialCodes " + mAvailableSpecialCodes);
        if (mAvailableSpecialCodes != null) {
            mAvailableSpecialCodes = null;
        }
        if (mAvailableKeys != null) {
            mAvailableKeys = null;
        }
    }

    /**
     * Clears current available chars to input.
     */
    public void clearAvailableChars() {
        printLog("clearAvailableChars " + mAvailableKeys);
        if (mAvailableKeys != null) {
            mAvailableKeys = null;
        }
    }

    public boolean isAllCharsAvailable() {
        boolean result = Arrays.equals(mTotalKeys, mAvailableKeys);
        printLog("isAllCharsAvailable: " + result);
        return result;
    }

    private boolean isAvailableSpecialCode(int code) {
        return isAvailableCode(code);
    }

    private boolean isAvailableCharCode(int code) {
        return (Character.isValidCodePoint(code) && isAvailableChar(Character.toChars(code)[0]));
    }

    private final boolean isAvailableChar(char value) {
        return mAvailableKeys == null ? true : getArrayIndexCh(mAvailableKeys, value) >= 0;
    }

    private static int getArrayIndexCh(char[] arr, char value) {
        int k = -1;
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == value) {
                k = i;
                break;
            }
        }
        return k;
    }

    private boolean isAvailableCode(int code) {
        return isIgnoreSmartFilter() ? true : getArrayIndex(mAvailableSpecialCodes, code) >= 0;
    }

    private static int getArrayIndex(int[] arr, int code) {
        int k = -1;
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == code) {
                k = i;
                break;
            }
        }
        return k;
    }

    private void invalidateAllKeys() {
        KeyboardSwitcher keyboardSwitcher = KeyboardSwitcher.getInstance();
        MainKeyboardView mainKeyboardView = keyboardSwitcher.getMainKeyboardView();
        if (mainKeyboardView != null) {
            mainKeyboardView.setKeyboard(keyboardSwitcher.getKeyboard());
        }
        keyboardSwitcher.requestUpdatingBackspaceEnterState();
    }

    private static void printLog(String message) {
        if (Build.TYPE.equals(USER_DEBUG)) {
            Log.d(TAG, message);
        }
    }
}
