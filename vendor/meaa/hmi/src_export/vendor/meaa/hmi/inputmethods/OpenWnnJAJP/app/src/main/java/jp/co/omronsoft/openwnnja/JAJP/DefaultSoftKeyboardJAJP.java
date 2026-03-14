/*
 * Copyright (C) 2008-2012  OMRON SOFTWARE Co., Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package jp.co.omronsoft.openwnnja.JAJP;

import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.PopupWindow;
import android.widget.RadioButton;

import java.util.HashMap;
import java.util.List;

import jp.co.omronsoft.openwnnja.DefaultSoftKeyboard;
import jp.co.omronsoft.openwnnja.Keyboard;
import jp.co.omronsoft.openwnnja.OpenWnn;
import jp.co.omronsoft.openwnnja.OpenWnnEvent;
import jp.co.omronsoft.openwnnja.OpenWnnJAJP;
import jp.co.omronsoft.openwnnja.R;

import static jp.co.omronsoft.openwnnja.Keyboard.KEYCODE_SHIFT;

/**
 * The default Software Keyboard class for Japanese IME.
 *
 * @author Copyright (C) 2009 OMRON SOFTWARE CO., LTD.  All Rights Reserved.
 */
public class DefaultSoftKeyboardJAJP extends DefaultSoftKeyboard {


    private static final int KEYCODE_AT = 64;

    /** Key code for switching to Symbol */
    private static final int KEYCODE_SWITCH_SYMBOL= -307;

    /** Key code for switching to Symbol */
    private static final int KEYCODE_SWITCH_ENGLISH= -308;

    /** Key code for NOP (no-operation) */
    public static final int KEYCODE_NOP = -310;

    /** Key code for switching to Email/Password keyboard type */
    public static final int KEYCODE_SWITCH_EMAIL_PASSWORD_ENABLE = -312;
    public static final int KEYCODE_SWITCH_EMAIL_PASSWORD_DISABLE = -313;

    /** Key code for switching to URL keyboard type */
    public static final int KEYCODE_URL_ENABLE = -314;

    /** Definition for {@code mInputType} (toggle) */
    private static final int INPUT_TYPE_TOGGLE = 1;

    /** Definition for {@code mInputType} (commit instantly) */
    private static final int INPUT_TYPE_INSTANT = 2;

    /** Max key number of the 12 key keyboard (depends on the definition of keyboards) */
    private static final int KEY_NUMBER_12KEY = 20;

    /** Toggle cycle table for full-width HIRAGANA */
    private static final String[][] JP_FULL_HIRAGANA_CYCLE_TABLE = {
        {"\u3042", "\u3044", "\u3046", "\u3048", "\u304a", "\u3041", "\u3043", "\u3045", "\u3047", "\u3049"},
        {"\u304b", "\u304d", "\u304f", "\u3051", "\u3053"},
        {"\u3055", "\u3057", "\u3059", "\u305b", "\u305d"},
        {"\u305f", "\u3061", "\u3064", "\u3066", "\u3068", "\u3063"},
        {"\u306a", "\u306b", "\u306c", "\u306d", "\u306e"},
        {"\u306f", "\u3072", "\u3075", "\u3078", "\u307b"},
        {"\u307e", "\u307f", "\u3080", "\u3081", "\u3082"},
        {"\u3084", "\u3086", "\u3088", "\u3083", "\u3085", "\u3087"},
        {"\u3089", "\u308a", "\u308b", "\u308c", "\u308d"},
        {"\u308f", "\u3092", "\u3093", "\u308e"},
        {"\u30fc", "\u3001", "\u3002", "\uff1f", "\uff01", "\u30fb", "\u3000"},
    };

    /** Flick cycle table for full-width HIRAGANA */
    public static final String[][] JP_FULL_HIRAGANA_FLICK_TABLE = {
        {"\u3042", "\u3044", "\u3046", "\u3048", "\u304a"},
        {"\u304b", "\u304d", "\u304f", "\u3051", "\u3053"},
        {"\u3055", "\u3057", "\u3059", "\u305b", "\u305d"},
        {"\u305f", "\u3061", "\u3064", "\u3066", "\u3068"},
        {"\u306a", "\u306b", "\u306c", "\u306d", "\u306e"},
        {"\u306f", "\u3072", "\u3075", "\u3078", "\u307b"},
        {"\u307e", "\u307f", "\u3080", "\u3081", "\u3082"},
        {"\u3084", "\uff08", "\u3086", "\uff09", "\u3088"},
        {"\u3089", "\u308a", "\u308b", "\u308c", "\u308d"},
        {"\u308f", "\u3092", "\u3093", "", ""},
        {"\u30fc", "\u3001", "\u3002", "\uff1f", "\uff01", "\u30fb", "\u3000"},
    };

    /** Replace table for full-width HIRAGANA */
    private static final HashMap<String, String> JP_FULL_HIRAGANA_REPLACE_TABLE = new HashMap<String, String>() {{
          put("\u3042", "\u3041"); put("\u3044", "\u3043"); put("\u3046", "\u30f4"); put("\u3048", "\u3047"); put("\u304a", "\u3049");
          put("\u3041", "\u3042"); put("\u3043", "\u3044"); put("\u30f4", "\u3045"); put("\u3047", "\u3048"); put("\u3049", "\u304a");
          put("\u304b", "\u304c"); put("\u304d", "\u304e"); put("\u304f", "\u3050"); put("\u3051", "\u3052"); put("\u3053", "\u3054");
          put("\u304c", "\u304b"); put("\u304e", "\u304d"); put("\u3050", "\u304f"); put("\u3052", "\u3051"); put("\u3054", "\u3053");
          put("\u3055", "\u3056"); put("\u3057", "\u3058"); put("\u3059", "\u305a"); put("\u305b", "\u305c"); put("\u305d", "\u305e");
          put("\u3056", "\u3055"); put("\u3058", "\u3057"); put("\u305a", "\u3059"); put("\u305c", "\u305b"); put("\u305e", "\u305d");
          put("\u305f", "\u3060"); put("\u3061", "\u3062"); put("\u3064", "\u3065"); put("\u3066", "\u3067"); put("\u3068", "\u3069");
          put("\u3060", "\u305f"); put("\u3062", "\u3061"); put("\u3065", "\u3063"); put("\u3067", "\u3066"); put("\u3069", "\u3068");
          put("\u3063", "\u3064"); put("\u3045", "\u3046");
          put("\u306f", "\u3070"); put("\u3072", "\u3073"); put("\u3075", "\u3076"); put("\u3078", "\u3079"); put("\u307b", "\u307c");
          put("\u3070", "\u3071"); put("\u3073", "\u3074"); put("\u3076", "\u3077"); put("\u3079", "\u307a"); put("\u307c", "\u307d");
          put("\u3071", "\u306f"); put("\u3074", "\u3072"); put("\u3077", "\u3075"); put("\u307a", "\u3078"); put("\u307d", "\u307b");
          put("\u3084", "\u3083"); put("\u3086", "\u3085"); put("\u3088", "\u3087");
          put("\u3083", "\u3084"); put("\u3085", "\u3086"); put("\u3087", "\u3088");
          put("\u308f", "\u308e");
          put("\u308e", "\u308f");
          put("\u309b", "\u309c");
          put("\u309c", "\u309b");
    }};

    /** Character table for half-width number */
    private static final char[] INSTANT_CHAR_CODE_HALF_NUMBER =
        "1234567890#*".toCharArray();

    /** The constant for mFixedKeyMode. It means that input mode is not fixed. */
    private static final int INVALID_KEYMODE = -1;

    /** KeyIndex of "Moji" key on 12 keyboard (depends on the definition of keyboards) */
    private static final int KEY_INDEX_CHANGE_MODE_12KEY = 15;

    /** KeyIndex of "Moji" key on QWERTY keyboard (depends on the definition of keyboards) */
    private static final int KEY_INDEX_CHANGE_MODE_QWERTY = 29;

    /** Pref key for last using english mode */
    private static final String KEY_LAST_USED_ENGLISH_MODE = "LAST_USED_ENGLISH_MODE";
    /** Index of symbol switch key */
    private static final int KEYBOARD_SYMBOL_KEY_INDEX = 40;

    /** Index of symbol space key */
    private static final int KEYBOARD_SPACE_KEY_INDEX = 41;


    /** Symbol key label (Japanese mode) */
    private static final String LABEL_SYMBOL_KEY_JAPANESE = "あいう";
    /** Symbol key label (English mode) */
    private static final String LABEL_SYMBOL_KEY_ENGLISH = "ABC\nQWERTY";

    /** Space key label (Japanese mode) */
    private static final String LABEL_SPACE_KEY_JAPANESE = "空白";
    /** Space key label (English mode) */
    private static final String LABEL_SPACE_KEY_ENGLISH = "Space";

    private static final String TAG = DefaultSoftKeyboardJAJP.class.getSimpleName();

    private static final String PREF_KEY_KEYBOARD_TYPE = "keyboard_type";
    private static final String PREF_KEY_KEYBOARD_MODE = "keyboard_mode";
    private static final String PREF_KEY_PREV_KEYBOARD_MODE = "previous_keyboard_mode";
    private static final String PREF_KEY_KEYBOARD_SHIFT_STATE = "keyboard_shift_state";

    /** Type of input mode */
    private int mInputType = INPUT_TYPE_TOGGLE;

    /** Previous input character code */
    private int mPrevInputKeyCode = 0;

    /**
     * Character table to input when mInputType becomes INPUT_TYPE_INSTANT.
     * (Either INSTANT_CHAR_CODE_FULL_NUMBER or INSTANT_CHAR_CODE_HALF_NUMBER)
     */
    private char[] mCurrentInstantTable = null;

    /** Input mode that is not able to be changed. If ENABLE_CHANGE_KEYMODE is set, input mode can change. */
    private int[] mLimitedKeyMode = null;

    /** PopupResId of "Moji" key (this is used for canceling long-press) */
    private int mPopupResId = 0;

    /** Whether the InputType is null */
    private boolean mIsInputTypeNull = false;

    /** {@code SharedPreferences} for save the keyboard type */
    private SharedPreferences.Editor mPrefEditor = null;

    /** "Moji" key (this is used for canceling long-press) */
    private Keyboard.Key mChangeModeKey = null;

    /** Keyboard switch popup view */
    private PopupWindow mKeybaordSwitchPopup;
    /** Key mode before change */
    private int mPrevKeyMode = 0;

    private boolean mShowAtKey = true;

    /** Default constructor */
    public DefaultSoftKeyboardJAJP() {
        mCurrentLanguage     = LANG_JA;
        mCurrentKeyboardType = KEYBOARD_TYPE_QWERTY;
        mCurrentKeyMode      = KEYMODE_JA_FULL_HIRAGANA;
        mShiftState = KEYBOARD_SHIFT_OFF;
    }

    /** @see jp.co.omronsoft.openwnnja.DefaultSoftKeyboard#createKeyboards */
    @Override protected void createKeyboards(OpenWnn parent) {

        /* Keyboard[# of Languages][portrait/landscape][# of keyboard type][shift off/on][max # of key-modes][noinput/input] */
        mKeyboard = new Keyboard[3][2][4][2][8][2];

        /* Create the suitable keyboard object */
        if (mDisplayMode == DefaultSoftKeyboard.PORTRAIT) {
            createKeyboardsPortrait(parent);
        } else {
            createKeyboardsLandscape(parent);
        }

        if (mCurrentKeyboardType == KEYBOARD_TYPE_12KEY) {
            mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CHANGE_MODE,
                                          OpenWnnJAJP.ENGINE_MODE_OPT_TYPE_12KEY));
        } else {
            mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CHANGE_MODE,
                                          OpenWnnJAJP.ENGINE_MODE_OPT_TYPE_QWERTY));
        }
    }

    /**
     * Commit the pre-edit string for committing operation that is not explicit
     * (ex. when a candidate is selected)
     */
    private void commitText() {
        if (!mNoInput) {
            mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.COMMIT_COMPOSING_TEXT));
        }
    }

    /**
     * Change input mode
     * <br>
     * @param keyMode   The type of input mode
     */
    public void changeKeyMode(int keyMode) {
        int targetMode = filterKeyMode(keyMode);
        if (targetMode == INVALID_KEYMODE) {
            return;
        }

        commitText();

        mShiftState = KEYBOARD_SHIFT_OFF;
        Keyboard kbd = getModeChangeKeyboard(targetMode);
        if (targetMode == KEYMODE_JA_SYMBOL) {
            kbd = getQwertyChangeKeyboard(targetMode);
        }
        mPrevKeyMode = mCurrentKeyMode;
        mCurrentKeyMode = targetMode;
        ((OpenWnnJAJP) mWnn).setKeyboardmode(mCurrentKeyMode);
        mPrevInputKeyCode = 0;

        int mode = OpenWnnEvent.Mode.DIRECT;

        switch (mCurrentKeyMode) {
        case KEYMODE_JA_FULL_HIRAGANA:
        case KEYMODE_JA_ENGLISH_QWERTY:
        case KEYMODE_JA_ENGLISH_ABC:
            if (!mWnn.isEnableTouchLanguageSwitchField()) {
                mInputType = INPUT_TYPE_INSTANT;
                mode = OpenWnnEvent.Mode.DIRECT;
                break;
            }
            mInputType = INPUT_TYPE_TOGGLE;
            mode = OpenWnnEvent.Mode.DEFAULT;
            break;

        case KEYMODE_JA_SYMBOL:
            mInputType = INPUT_TYPE_INSTANT;
            mode = OpenWnnEvent.Mode.DIRECT;
            mCurrentInstantTable = INSTANT_CHAR_CODE_HALF_NUMBER;
            break;

        default:
            break;
        }

        if (mCurrentKeyMode == KEYMODE_JA_ENGLISH_QWERTY || mCurrentKeyMode == KEYMODE_JA_ENGLISH_ABC) {
            mPrefEditor.putInt(KEY_LAST_USED_ENGLISH_MODE, targetMode);
        }

        mPrefEditor.putInt(PREF_KEY_PREV_KEYBOARD_MODE, mPrevKeyMode);
        mPrefEditor.putInt(PREF_KEY_KEYBOARD_MODE, mCurrentKeyMode);
        mPrefEditor.putInt(PREF_KEY_KEYBOARD_SHIFT_STATE, mShiftState);
        mPrefEditor.commit();
        changeKeyboard(kbd);
        mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CHANGE_MODE, mode));
    }

     /** @see jp.co.omronsoft.openwnnja.DefaultSoftKeyboard#initView */
     @Override public View initView(OpenWnn parent, int width, int height) {

        View view = super.initView(parent, width, height);

        /* Always select shiftoff keyboard */
        updateShiftState(KEYBOARD_SHIFT_OFF);
        changeKeyboard(mKeyboard[mCurrentLanguage][mDisplayMode][mCurrentKeyboardType][mShiftState][mCurrentKeyMode][0]);

        // Popup keyboard switch button
        createKeyboardSwitchPopupButton();
        
        return view;
     }

    /** @see jp.co.omronsoft.openwnnja.DefaultSoftKeyboard#changeKeyboard */
    @Override protected boolean changeKeyboard(Keyboard keyboard) {
        if (keyboard != null) {
            if (mIsInputTypeNull && mChangeModeKey != null) {
                mChangeModeKey.popupResId = mPopupResId;
            }

            List<Keyboard.Key> keys = keyboard.getKeys();
            int keyIndex = (KEY_NUMBER_12KEY < keys.size())
                    ? KEY_INDEX_CHANGE_MODE_QWERTY : KEY_INDEX_CHANGE_MODE_12KEY;
            if (keyIndex < keys.size()) {
                mChangeModeKey = keys.get(keyIndex);
            } else {
                mChangeModeKey = keys.get(0);
            }

            if (mIsInputTypeNull && mChangeModeKey != null) {
                mPopupResId = mChangeModeKey.popupResId;
                mChangeModeKey.popupResId = 0;
            }
        }

        boolean result = super.changeKeyboard(keyboard);
        mKeyboardView.updateKeyState(KEYCODE_KEYBOARD_SWITCH, !mIsPasswordInput);
        if (mWnn instanceof OpenWnnJAJP) {
            ((OpenWnnJAJP) mWnn).checkAndUpdateBackspaceEnterState();

        }
        return result;
    }

    /** @see jp.co.omronsoft.openwnnja.DefaultSoftKeyboard#changeKeyboardType */
    @Override public void changeKeyboardType(int type) {
        if (type == KEYBOARD_TYPE_ABC_JUMP) {
            commitText();
            changeKeyboard(mKeyboardAbcJump);
            mInputType = INPUT_TYPE_INSTANT;
            mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CHANGE_MODE, OpenWnnEvent.Mode.DIRECT));
            return;
        }

        commitText();
        Keyboard kbd = getTypeChangeKeyboard(type);
        if (kbd != null) {
            mCurrentKeyboardType = type;
            mPrefEditor.putInt(PREF_KEY_KEYBOARD_TYPE, type);
            mPrefEditor.commit();
            changeKeyboard(kbd);
        }
        if (type == KEYBOARD_TYPE_12KEY) {
            mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CHANGE_MODE, OpenWnnJAJP.ENGINE_MODE_OPT_TYPE_12KEY));
        } else {
            mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CHANGE_MODE, OpenWnnJAJP.ENGINE_MODE_OPT_TYPE_QWERTY));
        }
    }

    /** @see jp.co.omronsoft.openwnnja.DefaultSoftKeyboard#onKey */
    @Override public void onKey(int primaryCode, int[] keyCodes) {

        if (mDisableKeyInput) {
            return;
        }

        Log.d(TAG, "onKey(): " + primaryCode + ",mIsPasswordInput="+mIsPasswordInput);
        switch (primaryCode) {
        case DefaultSoftKeyboard.KEYCODE_QWERTY_BACKSPACE:
        case KEYCODE_JP12_BACKSPACE:
            mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.INPUT_SOFT_KEY,
                                          new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL)));
            break;

        case KEYCODE_QWERTY_ENTER:
        case KEYCODE_JP12_ENTER:
            mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.INPUT_SOFT_KEY,
                                          new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER)));
            break;

        case KEYCODE_JP12_1:
        case KEYCODE_JP12_2:
        case KEYCODE_JP12_3:
        case KEYCODE_JP12_4:
        case KEYCODE_JP12_5:
        case KEYCODE_JP12_6:
        case KEYCODE_JP12_7:
        case KEYCODE_JP12_8:
        case KEYCODE_JP12_9:
        case KEYCODE_JP12_0:
        case KEYCODE_JP12_SHARP:
            /* Processing to input by ten key */
            if (mInputType == INPUT_TYPE_INSTANT) {
                /* Send a input character directly if instant input type is selected */
                commitText();
                mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.INPUT_CHAR,
                                              mCurrentInstantTable[getTableIndex(primaryCode)]));
            } else {
                if ((mPrevInputKeyCode != primaryCode)) {
                    mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.TOUCH_OTHER_KEY));
                }

                /* Convert the key code to the table index and send the toggle event with the table index */
                String[][] cycleTable = getCycleTable();
                if (cycleTable == null) {
                    Log.e("OpenWnn", "not founds cycle table");
                } else {
                    int index = getTableIndex(primaryCode);
                    mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.TOGGLE_CHAR, cycleTable[index]));
                    mCurrentCycleTable = cycleTable[index];
                }
                mPrevInputKeyCode = primaryCode;
            }
            break;

        case KEYCODE_JP12_ASTER:
            if (mInputType == INPUT_TYPE_INSTANT) {
                commitText();
                mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.INPUT_CHAR,
                        mCurrentInstantTable[getTableIndex(primaryCode)]));
            } else {
                if (!mNoInput) {
                    /* Processing to toggle Dakuten, Handakuten, and capital */
                    HashMap replaceTable = getReplaceTable();
                    if (replaceTable == null) {
                        Log.e("OpenWnn", "not founds replace table");
                    } else {
                        mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.REPLACE_CHAR, replaceTable));
                        mPrevInputKeyCode = primaryCode;
                    }
                }
            }
            break;

        case KEYCODE_JP12_SPACE:
            if ((mCurrentKeyMode == KEYMODE_JA_FULL_HIRAGANA) && !mNoInput) {
                mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CONVERT));
            } else {
                mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.INPUT_CHAR, ' '));
            }
            break;

        case KEYCODE_JP12_CLOSE:
            commitText();
            mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.INPUT_KEY,
                                          new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK)));
            break;

            case DefaultSoftKeyboard.KEYCODE_QWERTY_SHIFT:
                toggleShift();
                if (mCurrentKeyMode == KEYMODE_JA_SYMBOL) {
                    changeKeyLabels(mPrevKeyMode);
                }
                break;

        case KEYCODE_SWITCH_SYMBOL:
            if(mIsPasswordInput) {
                switchToEnglish();
            } else {
                toggleSymbol();
            }
            break;

        case KEYCODE_SWITCH_ENGLISH:
            toggleEnglish();
            break;
        case KEYCODE_SWITCH_EMAIL_PASSWORD_ENABLE:
        case KEYCODE_SWITCH_EMAIL_PASSWORD_DISABLE:
        case KEYCODE_URL_ENABLE:
            switchToEnglish();
            break;
        case KEYCODE_KEYBOARD_SWITCH:
            commitText();
            showKeyboardSwitchPopup();
            break;

        case KEYCODE_NOP:
            break;

        default:
            if (primaryCode >= 0) {
                mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.INPUT_CHAR, (char)primaryCode));
            }
            break;
        }


        if (primaryCode == KEYCODE_SWITCH_EMAIL_PASSWORD_ENABLE) {
            mShowAtKey = true;
        } else if (primaryCode == KEYCODE_SWITCH_EMAIL_PASSWORD_DISABLE || primaryCode == KEYCODE_URL_ENABLE) {
            mShowAtKey = false;
        }

        updateAtKeyVisibility();
        resetShiftModeIfNeeded(primaryCode);
    }

    private void updateAtKeyVisibility() {

        if (!mCurrentKeyboard.isLatin()) {
            return;
        }

        int atKeyIndex = findKeyIndex(KEYCODE_AT);
        if (atKeyIndex == -1) {
            return;
        }

        Keyboard.Key atKey = mCurrentKeyboard.getKeys().get(atKeyIndex);
        if (mShowAtKey) {
            atKey.isDisablePressKey = false;
            atKey.label = "@";
        } else {
            atKey.isDisablePressKey = true;
            atKey.label = " ";
        }

        mKeyboardView.invalidateKey(atKeyIndex);
    }

    private int findKeyIndex(int keyCode) {
        List<Keyboard.Key> keys = mCurrentKeyboard.getKeys();
        for (int i = 0; i < keys.size(); i++) {
            if (keys.get(i).codes[0] == keyCode) {
                return i;
            }
        }

        return -1;
    }

    /** @see jp.co.omronsoft.openwnnja.DefaultSoftKeyboard#onKey */
    @Override public void onKey(int primaryCode, int index) {

        if (mDisableKeyInput) {
            return;
        }

        switch (primaryCode) {

        case KEYCODE_JP12_1:
        case KEYCODE_JP12_2:
        case KEYCODE_JP12_3:
        case KEYCODE_JP12_4:
        case KEYCODE_JP12_5:
        case KEYCODE_JP12_6:
        case KEYCODE_JP12_7:
        case KEYCODE_JP12_8:
        case KEYCODE_JP12_9:
        case KEYCODE_JP12_0:
        case KEYCODE_JP12_SHARP:
            /* Processing to input by ten key */
            mPrevInputKeyCode = 0;
            mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.TOUCH_OTHER_KEY));

            /* Convert the key code to the table index and send the toggle event with the table index */
            String[][] cycleTable = JP_FULL_HIRAGANA_FLICK_TABLE;

            int column = getTableIndex(primaryCode);
            if (index >= cycleTable[column].length ||
                    cycleTable[column].length <= 0 ||
                    cycleTable[column][index].length() <= 0) {
                break;
            }

            char inputText = cycleTable[column][index].charAt(0);
            if (String.valueOf(inputText) != "") {
                mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.INPUT_CHAR, inputText));
            }
            break;

        case KEYCODE_NOP:
            break;

        default:
            if (primaryCode >= 0) {
                mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.INPUT_CHAR, (char)primaryCode));
            }
            break;
        }
    }

    @Override
    public boolean onLongPress(final Keyboard.Key key) {
        if (mDisableKeyInput) {
            return false;
        }

        if (key.codes[0] == KEYCODE_SHIFT) {
            enableCapsLock();
            return true;
        } else {
            return false;
        }
    }

    /** @see jp.co.omronsoft.openwnnja.DefaultSoftKeyboard#setPreferences */
    @Override public void setPreferences(SharedPreferences pref, EditorInfo editor) {
        mPrefEditor = pref.edit();
        mCurrentKeyboardType = pref.getInt(PREF_KEY_KEYBOARD_TYPE, KEYBOARD_TYPE_QWERTY);

        int currentKeyMode = pref.getInt(PREF_KEY_KEYBOARD_MODE, KEYMODE_JA_FULL_HIRAGANA);
        int previousKeyMode = pref.getInt(PREF_KEY_PREV_KEYBOARD_MODE, KEYMODE_JA_FULL_HIRAGANA);
        int shiftState = pref.getInt(PREF_KEY_KEYBOARD_SHIFT_STATE, 0);
        if (currentKeyMode == KEYMODE_JA_ENGLISH_QWERTY
                || currentKeyMode == KEYMODE_JA_ENGLISH_ABC) {
            setEnglishKeyboard();
        }

        super.setPreferences(pref, editor);

        int inputType = editor.inputType;
        Log.d(TAG, "setPreferences, type=" + inputType);
        if (inputType == EditorInfo.TYPE_NULL) {
            if (!mIsInputTypeNull) {
                mIsInputTypeNull = true;
                if (mChangeModeKey != null) {
                    mPopupResId = mChangeModeKey.popupResId;
                    mChangeModeKey.popupResId = 0;
                }
            }
            return;
        }

        switch (inputType & EditorInfo.TYPE_MASK_CLASS) {
            case EditorInfo.TYPE_CLASS_NUMBER:
            case EditorInfo.TYPE_CLASS_DATETIME:
                if ((inputType & EditorInfo.TYPE_MASK_VARIATION) == EditorInfo.TYPE_NUMBER_VARIATION_PASSWORD) {
                    mIsPasswordInput = true;
                }
                break;
            case EditorInfo.TYPE_CLASS_TEXT:
                switch (inputType & EditorInfo.TYPE_MASK_VARIATION) {
                    case EditorInfo.TYPE_TEXT_VARIATION_PASSWORD:
                    case EditorInfo.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD:
                    case EditorInfo.TYPE_TEXT_VARIATION_WEB_PASSWORD:
                        mIsPasswordInput = true;
                }
                break;
        }

        if (mIsInputTypeNull) {
            mIsInputTypeNull = false;
            if (mChangeModeKey != null) {
                mChangeModeKey.popupResId = mPopupResId;
            }
        }

        mLimitedKeyMode = null;
        mNoInput = true;
        mDisableKeyInput = false;

        changeKeyMode(previousKeyMode);
        changeKeyMode(currentKeyMode);
        if (mCurrentKeyMode == KEYMODE_JA_SYMBOL) {
            changeKeyLabels(mPrevKeyMode);
        }

        if (mCurrentKeyboardType == KEYBOARD_TYPE_12KEY) {
            return;
        }

        int capsLock = (shiftState & MASK_KEYBOARD_CAPS_LOCK);
        if (capsLock == KEYBOARD_SHIFT_CAPS_LOCK_ON) {
            enableCapsLock();
        } else {
            updateShiftState(shiftState);
        }
    }

    @Override
    protected void toggleShift() {
        super.toggleShift();
        mPrefEditor.putInt(PREF_KEY_KEYBOARD_SHIFT_STATE, mShiftState);
        mPrefEditor.commit();
    }

    /** @see jp.co.omronsoft.openwnnja.DefaultSoftKeyboard#onUpdateState */
    @Override public void onUpdateState(OpenWnn parent) {
        super.onUpdateState(parent);
    }

    /**
     * Create the keyboard for portrait mode
     * <br>
     * @param parent  The context
     */
    private void createKeyboardsPortrait(OpenWnn parent) {
        Keyboard[][] keyList;

        /* qwerty shift_off (portrait) */
        keyList = mKeyboard[LANG_JA][PORTRAIT][KEYBOARD_TYPE_QWERTY][KEYBOARD_SHIFT_OFF];
        keyList[KEYMODE_JA_FULL_HIRAGANA][0] = new Keyboard(parent, R.xml.keyboard_qwerty_jp, KEYMODE_JA_FULL_HIRAGANA);
        keyList[KEYMODE_JA_SYMBOL][0]   = new Keyboard(parent, R.xml.keyboard_jp_half_symbols, KEYMODE_JA_SYMBOL);
        keyList[KEYMODE_JA_ENGLISH_QWERTY][0] = new Keyboard(parent, R.xml.keyboard_jp_qwerty_alphabet, KEYMODE_JA_ENGLISH_QWERTY);
        keyList[KEYMODE_JA_ENGLISH_ABC][0] = new Keyboard(parent, R.xml.keyboard_jp_alphabet, KEYMODE_JA_ENGLISH_ABC);

        /* 12-keys shift_off (portrait) */
        keyList = mKeyboard[LANG_JA][PORTRAIT][KEYBOARD_TYPE_12KEY][KEYBOARD_SHIFT_OFF];
        keyList[KEYMODE_JA_FULL_HIRAGANA][0] = new Keyboard(parent, R.xml.keyboard_12key_jp, KEYMODE_JA_FULL_HIRAGANA);

        /* qwerty shift_on (portrait) */
        keyList = mKeyboard[LANG_JA][PORTRAIT][KEYBOARD_TYPE_QWERTY][KEYBOARD_SHIFT_ON];
        keyList[KEYMODE_JA_SYMBOL][0] = new Keyboard(parent, R.xml.keyboard_jp_half_symbols_shift, KEYMODE_JA_SYMBOL);
        keyList[KEYMODE_JA_ENGLISH_QWERTY][0] = new Keyboard(parent, R.xml.keyboard_jp_qwerty_alphabet_shift, KEYMODE_JA_ENGLISH_QWERTY);
        keyList[KEYMODE_JA_ENGLISH_ABC][0] = new Keyboard(parent, R.xml.keyboard_jp_alphabet_shift, KEYMODE_JA_ENGLISH_ABC);

        mKeyboardAbcJump = new Keyboard(parent, R.xml.keyboard_abc_jump);
    }

    /**
     * Create the keyboard for landscape mode
     * <br>
     * @param parent  The context
     */
    private void createKeyboardsLandscape(OpenWnn parent) {
        Keyboard[][] keyList;
        /* qwerty shift_off (landscape) */
        keyList = mKeyboard[LANG_JA][LANDSCAPE][KEYBOARD_TYPE_QWERTY][KEYBOARD_SHIFT_OFF];
        keyList[KEYMODE_JA_FULL_HIRAGANA][0] = new Keyboard(parent, R.xml.keyboard_qwerty_jp, KEYMODE_JA_FULL_HIRAGANA);
        keyList[KEYMODE_JA_SYMBOL][0]   = new Keyboard(parent, R.xml.keyboard_jp_half_symbols, KEYMODE_JA_SYMBOL);
        keyList[KEYMODE_JA_ENGLISH_QWERTY][0] = new Keyboard(parent, R.xml.keyboard_jp_qwerty_alphabet, KEYMODE_JA_ENGLISH_QWERTY);
        keyList[KEYMODE_JA_ENGLISH_ABC][0] = new Keyboard(parent, R.xml.keyboard_jp_alphabet, KEYMODE_JA_ENGLISH_ABC);

        /* 12-keys shift_off (landscape) */
        keyList = mKeyboard[LANG_JA][LANDSCAPE][KEYBOARD_TYPE_12KEY][KEYBOARD_SHIFT_OFF];
        keyList[KEYMODE_JA_FULL_HIRAGANA][0] = new Keyboard(parent, R.xml.keyboard_12key_jp, KEYMODE_JA_FULL_HIRAGANA);

        /* qwerty shift_on (landscape) */
        keyList = mKeyboard[LANG_JA][LANDSCAPE][KEYBOARD_TYPE_QWERTY][KEYBOARD_SHIFT_ON];
        keyList[KEYMODE_JA_SYMBOL][0] = new Keyboard(parent, R.xml.keyboard_jp_half_symbols_shift, KEYMODE_JA_SYMBOL);
        keyList[KEYMODE_JA_ENGLISH_QWERTY][0] = new Keyboard(parent, R.xml.keyboard_jp_qwerty_alphabet_shift, KEYMODE_JA_ENGLISH_QWERTY);
        keyList[KEYMODE_JA_ENGLISH_ABC][0] = new Keyboard(parent, R.xml.keyboard_jp_alphabet_shift, KEYMODE_JA_ENGLISH_ABC);

        mKeyboardAbcJump = new Keyboard(parent, R.xml.keyboard_abc_jump);
    }

    /**
     * Convert the key code to the index of table
     * <br>
     * @param keyCode     The key code
     * @return          The index of the toggle table for input
     */
    public static int getTableIndex(int keyCode) {
        int index =
            (keyCode == KEYCODE_JP12_1)     ?  0 :
            (keyCode == KEYCODE_JP12_2)     ?  1 :
            (keyCode == KEYCODE_JP12_3)     ?  2 :
            (keyCode == KEYCODE_JP12_4)     ?  3 :
            (keyCode == KEYCODE_JP12_5)     ?  4 :
            (keyCode == KEYCODE_JP12_6)     ?  5 :
            (keyCode == KEYCODE_JP12_7)     ?  6 :
            (keyCode == KEYCODE_JP12_8)     ?  7 :
            (keyCode == KEYCODE_JP12_9)     ?  8 :
            (keyCode == KEYCODE_JP12_0)     ?  9 :
            (keyCode == KEYCODE_JP12_SHARP) ? 10 :
            (keyCode == KEYCODE_JP12_ASTER) ? 11 :
            0;

        return index;
    }

    /**
     * Get the toggle table for input that is appropriate in current mode.
     *
     * @return      The toggle table for input
     */
    private String[][] getCycleTable() {
        String[][] cycleTable = null;
        switch (mCurrentKeyMode) {
        case KEYMODE_JA_FULL_HIRAGANA:
            cycleTable = JP_FULL_HIRAGANA_CYCLE_TABLE;
            break;
        default:
            break;
        }
        return cycleTable;
    }

    /**
     * Get the replace table that is appropriate in current mode.
     *
     * @return      The replace table
     */
    private HashMap getReplaceTable() {
        HashMap hashTable = null;
        switch (mCurrentKeyMode) {
        case KEYMODE_JA_FULL_HIRAGANA:
            hashTable = JP_FULL_HIRAGANA_REPLACE_TABLE;
            break;

        default:
            break;
        }
        return hashTable;
    }

    /**
     * Change the key-mode to the allowed one which is restricted
     *  by the text input field or the type of the keyboard.
     * @param keyMode The key-mode
     * @return the key-mode allowed
     */
    private int filterKeyMode(int keyMode) {
        int targetMode = keyMode;
        int[] limits = mLimitedKeyMode;

        /* restrict by the type of the text field */
        if (limits != null) {
            boolean hasAccepted = false;
            boolean hasRequiredChange = true;
            int size = limits.length;
            int nowMode = mCurrentKeyMode;

            for (int i = 0; i < size; i++) {
                if (targetMode == limits[i]) {
                    hasAccepted = true;
                    break;
                }
                if (nowMode == limits[i]) {
                    hasRequiredChange = false;
                }
            }

            if (!hasAccepted) {
                if (hasRequiredChange) {
                    targetMode = mLimitedKeyMode[0];
                } else {
                    targetMode = INVALID_KEYMODE;
                }
            }
        }

        return targetMode;
    }

    /**
     * Create button in keyboard switch popup view.
     */
    private void createKeyboardSwitchPopupButton() {
        mKeybaordSwitchPopup = mKeyboardView.getKeybaordSwitchPopup();
        // japanese kana button
        View japaneseKanaView = mKeybaordSwitchPopup.getContentView().findViewById(R.id.keyboard_switch_layout_japanese_kana);
        japaneseKanaView.setOnClickListener(v -> {
            mCurrentKeyboardType = KEYBOARD_TYPE_QWERTY;
            mPrefEditor.putInt(PREF_KEY_KEYBOARD_TYPE, mCurrentKeyboardType);
            mPrefEditor.commit();
            changeKeyMode(KEYMODE_JA_FULL_HIRAGANA);
            mKeybaordSwitchPopup.dismiss();
        });
        // english button
        View englishView = mKeybaordSwitchPopup.getContentView().findViewById(R.id.keyboard_switch_layout_english);
        englishView.setOnClickListener(v -> {
            mCurrentKeyboardType = KEYBOARD_TYPE_QWERTY;
            mPrefEditor.putInt(PREF_KEY_KEYBOARD_TYPE, mCurrentKeyboardType);
            mPrefEditor.commit();
            setEnglishKeyboard();
            mKeybaordSwitchPopup.dismiss();
        });
        // japanese 10 key button
        View japanese10View = mKeybaordSwitchPopup.getContentView().findViewById(R.id.keyboard_switch_layout_japanese_10);
        japanese10View.setOnClickListener(v -> {
            mCurrentKeyboardType = KEYBOARD_TYPE_12KEY;
            mPrefEditor.putInt(PREF_KEY_KEYBOARD_TYPE, mCurrentKeyboardType);
            mPrefEditor.commit();
            changeKeyMode(KEYMODE_JA_FULL_HIRAGANA);
            mKeybaordSwitchPopup.dismiss();
        });
    }

    /**
     * Show keyboard switch popup.
     */
    private void showKeyboardSwitchPopup() {
        /* update button view */
        RadioButton japaneseKanaButton = mKeybaordSwitchPopup.getContentView().findViewById(R.id.keyboard_switch_japanese_kana);
        RadioButton englishButton = mKeybaordSwitchPopup.getContentView().findViewById(R.id.keyboard_switch_english);
        RadioButton japanese10Button = mKeybaordSwitchPopup.getContentView().findViewById(R.id.keyboard_switch_japanese_10);

        int keyMode = mCurrentKeyMode;
        if (keyMode == KEYMODE_JA_SYMBOL) {
            keyMode = mPrevKeyMode;
        }
        switch (keyMode) {
        case KEYMODE_JA_FULL_HIRAGANA:
            if (mCurrentKeyboardType == KEYBOARD_TYPE_QWERTY) {
                japaneseKanaButton.setChecked(true);
                englishButton.setChecked(false);
                japanese10Button.setChecked(false);
            } else if (mCurrentKeyboardType == KEYBOARD_TYPE_12KEY) {
                japaneseKanaButton.setChecked(false);
                englishButton.setChecked(false);
                japanese10Button.setChecked(true);
            }
            break;
        case KEYMODE_JA_ENGLISH_QWERTY:
        case KEYMODE_JA_ENGLISH_ABC:
            japaneseKanaButton.setChecked(false);
            englishButton.setChecked(true);
            japanese10Button.setChecked(false);
            break;
        default:
            break;
        }

        int y = mWnn.getResources()
                .getDimensionPixelSize(R.dimen.switch_language_popup_margin_bottom);
        mKeybaordSwitchPopup.showAtLocation(mKeyboardView, Gravity.CENTER_HORIZONTAL|Gravity.BOTTOM, 0, y);
    }

    /**
     * Change the keyboard to English
     */
    public void setEnglishKeyboard() {
        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(mWnn);
        int keymode = pref.getInt(KEY_LAST_USED_ENGLISH_MODE, KEYMODE_JA_ENGLISH_QWERTY);

        Keyboard newKeyboard = getQwertyChangeKeyboard(keymode);
        if (newKeyboard != null) {
            changeKeyboard(newKeyboard);
            changeKeyMode(keymode);
        }
    }

    /**
     * Get the qwerty keyboard changed the specified input mode.
     *
     * @param mode Input mode
     * @return Keyboard view
     */
    private Keyboard getQwertyChangeKeyboard(int mode) {
        try {
            Keyboard[] kbd = mKeyboard[mCurrentLanguage][mDisplayMode][KEYBOARD_TYPE_QWERTY][KEYBOARD_SHIFT_OFF][mode];

            if (!mNoInput && kbd[1] != null) {
                return kbd[1];
            }
            return kbd[0];
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Toggle change the symbol state.
     */
    private void toggleSymbol() {
        if (mShiftState == KEYBOARD_SHIFT_ON) {
            mShiftState = KEYBOARD_SHIFT_OFF;
        }
        if (mCurrentKeyMode == KEYMODE_JA_SYMBOL) {
            Keyboard newKeyboard = getQwertyChangeKeyboard(mPrevKeyMode);
            if (newKeyboard != null) {
                changeKeyboard(newKeyboard);
                changeKeyMode(mPrevKeyMode);
            }
        } else {
            /* To switch symbol keyboard */
            Keyboard newKeyboard = getQwertyChangeKeyboard(KEYMODE_JA_SYMBOL);
            if (newKeyboard != null) {
                int keyMode = mCurrentKeyMode;
                changeKeyboard(newKeyboard);
                changeKeyMode(KEYMODE_JA_SYMBOL);

                changeKeyLabels(keyMode);
            }
        }
    }

    /**
     * Toggle change the english state.
     */
    private void toggleEnglish() {
        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(mWnn.getApplicationContext());
        SharedPreferences.Editor editor = pref.edit();
        int shiftState = mShiftState;

        if (mShiftState == KEYBOARD_SHIFT_ON) {
            mShiftState = KEYBOARD_SHIFT_OFF;
        }
        if (mCurrentKeyMode == KEYMODE_JA_ENGLISH_QWERTY) {
            /* To switch english keyboard */
            Keyboard newKeyboard = getQwertyChangeKeyboard(KEYMODE_JA_ENGLISH_ABC);
            if (newKeyboard != null) {
                changeKeyboard(newKeyboard);
                changeKeyMode(KEYMODE_JA_ENGLISH_ABC);
                editor.putInt(KEY_LAST_USED_ENGLISH_MODE, KEYMODE_JA_ENGLISH_ABC);
            }
        } else if (mCurrentKeyMode == KEYMODE_JA_ENGLISH_ABC) {
            /* To switch abc keyboard */
            Keyboard newKeyboard = getQwertyChangeKeyboard(KEYMODE_JA_ENGLISH_QWERTY);
            if (newKeyboard != null) {
                changeKeyboard(newKeyboard);
                changeKeyMode(KEYMODE_JA_ENGLISH_QWERTY);
                editor.putInt(KEY_LAST_USED_ENGLISH_MODE, KEYMODE_JA_ENGLISH_QWERTY);
            }
        }
        editor.commit();

        updateShiftState(shiftState);
    }

    private void changeKeyLabels(int keyMode) {
        Log.d(TAG, "changeKeyLabels() keyMode:" + keyMode);
        changeSymbolSwitchKeyLabel(keyMode);
        changeSpaceKeyLabel(keyMode);
    }

    /**
     * Switch to the english state.
     */
    private void switchToEnglish() {
        if (mCurrentKeyMode == KEYMODE_JA_ENGLISH_QWERTY
                || mCurrentKeyMode == KEYMODE_JA_ENGLISH_ABC) {
            return;
        }

        Keyboard newKeyboard = getQwertyChangeKeyboard(KEYMODE_JA_ENGLISH_QWERTY);
        if (newKeyboard != null) {
            SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(
                    mWnn.getApplicationContext());
            SharedPreferences.Editor editor = pref.edit();
            changeKeyboard(newKeyboard);
            changeKeyboardType(KEYBOARD_TYPE_QWERTY);
            changeKeyMode(KEYMODE_JA_ENGLISH_QWERTY);
            editor.putInt(KEY_LAST_USED_ENGLISH_MODE, KEYMODE_JA_ENGLISH_QWERTY);
            editor.commit();
        }
    }

    /**
     * Change symbol switch key label.
     *
     * @param keyMode keyboard mode
     */
    private void changeSymbolSwitchKeyLabel(int keyMode) {
        Keyboard.Key key = mCurrentKeyboard.getKeys().get(KEYBOARD_SYMBOL_KEY_INDEX);
        switch (keyMode) {
            case KEYMODE_JA_FULL_HIRAGANA:
                key.label = LABEL_SYMBOL_KEY_JAPANESE;
                break;
            case KEYMODE_JA_ENGLISH_QWERTY:
            case KEYMODE_JA_ENGLISH_ABC:
                key.label = LABEL_SYMBOL_KEY_ENGLISH;
                break;
            default:
                break;
        }

        mKeyboardView.invalidateKey(KEYBOARD_SYMBOL_KEY_INDEX);
    }

    /**
     * Change symbol space key label.
     *
     * @param keyMode keyboard mode
     */
    private void changeSpaceKeyLabel(int keyMode) {
        Keyboard.Key key = mCurrentKeyboard.getKeys().get(KEYBOARD_SPACE_KEY_INDEX);
        switch (keyMode) {
            case KEYMODE_JA_FULL_HIRAGANA:
                key.label = LABEL_SPACE_KEY_JAPANESE;
                break;
            case KEYMODE_JA_ENGLISH_QWERTY:
            case KEYMODE_JA_ENGLISH_ABC:
                key.label = LABEL_SPACE_KEY_ENGLISH;
                break;
            default:
                break;
        }

        mKeyboardView.invalidateKey(KEYBOARD_SPACE_KEY_INDEX);
    }
}