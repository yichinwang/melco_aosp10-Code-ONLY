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

package jp.co.omronsoft.openwnnko.KO;

import jp.co.omronsoft.openwnnko.*;

import android.view.Gravity;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.View;
import android.content.SharedPreferences;
import android.widget.PopupWindow;
import android.widget.RadioButton;

import jp.co.omronsoft.openwnnko.Keyboard;
import jp.co.omronsoft.openwnnko.R;

import java.util.Locale;
import java.util.List;

/**
 * The default Software Keyboard class for Korean IME.
 *
 * @author Copyright (C) 2009 OMRON SOFTWARE CO., LTD.  All Rights Reserved.
 */
public class DefaultSoftKeyboardKO extends DefaultSoftKeyboard {
    /** Key code for case toggle key */
    private static final int KEYCODE_SELECT_CASE = -309;

    /** Key code for NOP (no-operation) */
    public static final int KEYCODE_NOP = -310;

    /** Definition for {@code mInputType} (toggle) */
    private static final int INPUT_TYPE_TOGGLE = 1;

    /** Definition for {@code mInputType} (commit instantly) */
    private static final int INPUT_TYPE_INSTANT = 2;

    /** Max key number of the 12 key keyboard (depends on the definition of keyboards) */
    private static final int KEY_NUMBER_12KEY = 20;

    /** The constant for mFixedKeyMode. It means that input mode is not fixed. */
    private static final int INVALID_KEYMODE = -1;

    /** KeyIndex of "Moji" key on 12 keyboard (depends on the definition of keyboards) */
    private static final int KEY_INDEX_CHANGE_MODE_12KEY = 15;
    
    /** KeyIndex of "Moji" key on QWERTY keyboard (depends on the definition of keyboards) */
    private static final int KEY_INDEX_CHANGE_MODE_QWERTY = 29;

    /** Type of input mode */
    private int mInputType = INPUT_TYPE_TOGGLE;

    /** Previous input character code */
    private int mPrevInputKeyCode = 0;

    /** Input mode that is not able to be changed. If ENABLE_CHANGE_KEYMODE is set, input mode can change. */
    private int[] mLimitedKeyMode = null;

    /** Input mode that is given the first priority. If ENABLE_CHANGE_KEYMODE is set, input mode can change. */
    private int mPreferenceKeyMode = INVALID_KEYMODE;

    /** PopupResId of "Moji" key (this is used for canceling long-press) */
    private int mPopupResId = 0;
    
    /** Whether the InputType is null */
    private boolean mIsInputTypeNull = false;
    
    /** "Moji" key (this is used for canceling long-press) */
    private Keyboard.Key mChangeModeKey = null;

    /** Keyboard Switch Popup View */
    private PopupWindow mKeyboardSwitchPopup;

    /** Previous keyboard mode */
    private int mPrevKeyMode = 0;

    /** Default constructor */
    public DefaultSoftKeyboardKO() {
        mCurrentLanguage     = LANG_KO;
        mCurrentKeyboardType = KEYBOARD_QWERTY;
        mShiftState = KEYBOARD_SHIFT_OFF;
        mCurrentKeyMode      = KEYMODE_KOREAN;
    }

    /** @see jp.co.omronsoft.openwnnko.DefaultSoftKeyboard#createKeyboards */
    @Override protected void createKeyboards(OpenWnn parent) {

        /* Keyboard[# of Languages][portrait/landscape][# of keyboard type][shift off/on][max # of key-modes][noinput/input] */
        mKeyboard = new Keyboard[3][2][4][2][8][2];

        if (mHardKeyboardHidden) {
            /* Create the suitable keyboard object */
            if (mOrientation == DefaultSoftKeyboard.PORTRAIT) {
                createKeyboardsPortrait(parent);
            } else {
                createKeyboardsLandscape(parent);
            }
            
            mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CHANGE_MODE,
                                              OpenWnnKO.ENGINE_MODE_OPT_TYPE_QWERTY));
        } else if (mEnableHardware12Keyboard) {
            mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CHANGE_MODE,
                                          OpenWnnKO.ENGINE_MODE_OPT_TYPE_12KEY));
        } else {
            mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CHANGE_MODE,
                                          OpenWnnKO.ENGINE_MODE_OPT_TYPE_QWERTY));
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

        if (mCapsLock) {
            mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.INPUT_SOFT_KEY,
                                          new KeyEvent(KeyEvent.ACTION_UP,
                                                       KeyEvent.KEYCODE_SHIFT_LEFT)));
            mCapsLock = false;
        }

        int mode = OpenWnnEvent.Mode.DIRECT;

        switch (targetMode) {
        case KEYMODE_KOREAN:
            mInputType = INPUT_TYPE_TOGGLE;
            mode = OpenWnnEvent.Mode.DEFAULT;
            mCurrentLanguage = LANG_KO;
            break;

        case KEYMODE_SYMBOLS:
            mInputType = INPUT_TYPE_INSTANT;
            mode = OpenWnnEvent.Mode.DIRECT;
            break;

        case KEYMODE_ENGLISH:
            mInputType = INPUT_TYPE_TOGGLE;
            mode = OpenWnnEvent.Mode.DIRECT;
            mCurrentLanguage = LANG_EN;
            break;

        default:
            break;
        }
        mShiftState = KEYBOARD_SHIFT_OFF;
        Keyboard kbd = getModeChangeKeyboard(targetMode);
        mPrevKeyMode = mCurrentKeyMode;
        mCurrentKeyMode = targetMode;
        mPrevInputKeyCode = 0;

        changeKeyboard(kbd);
        mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CHANGE_MODE, mode));
    }

     /** @see jp.co.omronsoft.openwnnko.DefaultSoftKeyboard#initView */
     @Override public View initView(OpenWnn parent, int width, int height) {

        View view = super.initView(parent, width, height);
        changeKeyboard(mKeyboard[mCurrentLanguage][mOrientation][mCurrentKeyboardType][mShiftState][mCurrentKeyMode][0]);

         // Popup keyboard switch button
         createKeyboardSwitchPopupButton();

        return view;
     }

    /** @see jp.co.omronsoft.openwnnko.DefaultSoftKeyboard#changeKeyboard */
    @Override protected boolean changeKeyboard(Keyboard keyboard) {
        if (keyboard != null) {
            if (mIsInputTypeNull && mChangeModeKey != null) {
                mChangeModeKey.popupResId = mPopupResId;
            }

            List<Keyboard.Key> keys = keyboard.getKeys();
            int keyIndex = (KEY_NUMBER_12KEY < keys.size())
                ? KEY_INDEX_CHANGE_MODE_QWERTY : KEY_INDEX_CHANGE_MODE_12KEY;
            mChangeModeKey = keys.get(keyIndex);

            if (mIsInputTypeNull && mChangeModeKey != null) {
                mPopupResId = mChangeModeKey.popupResId;
                mChangeModeKey.popupResId = 0;
            }
        }

        boolean result = super.changeKeyboard(keyboard);
        mKeyboardView.updateKeyEnabledState(KEYCODE_KEYBOARD_SWITCH, !mIsPasswordInput);
        if (mWnn instanceof OpenWnnKO) {
            ((OpenWnnKO) mWnn).checkAndUpdateBackspaceEnterState();
        }
        return result;
    }

    /** @see jp.co.omronsoft.openwnnko.DefaultSoftKeyboard#changeKeyboardType */
    @Override public void changeKeyboardType(int type) {
        commitText();
        Keyboard kbd = getTypeChangeKeyboard(type);
        if (kbd != null) {
            mCurrentKeyboardType = type;
            changeKeyboard(kbd);
        }
        if (type == KEYBOARD_QWERTY) {
            mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CHANGE_MODE, OpenWnnKO.ENGINE_MODE_OPT_TYPE_QWERTY));
        }
    }

    /** @see jp.co.omronsoft.openwnnko.DefaultSoftKeyboard#onKey */
    @Override public void onKey(int primaryCode, int[] keyCodes) {
        if (mDisableKeyInput || !mKeyboardView.isKeyEnabled(primaryCode)) {
            return;
        }

        switch (primaryCode) {
        case KEYCODE_QWERTY_BACKSPACE:
            mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.INPUT_SOFT_KEY,
                                          new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL)));
            break;

        case KEYCODE_QWERTY_SHIFT:
        case KEYCODE_SYMBOLS_SHIFT:
            toggleShiftLock();
            break;

        case KEYCODE_QWERTY_ALT:
            processAltKey();
            break;

        case KEYCODE_QWERTY_ENTER:
            mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.INPUT_SOFT_KEY,
                                          new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER)));
            break;

        case KEYCODE_SWITCH_QWERTY:
            toggleQwerty();
            break;

        case KEYCODE_QWERTY_SYMBOL:
            toggleSymbol();
            break;

        case KEYCODE_SELECT_CASE:
            int shifted = (mShiftState == 0) ? 1 : 0;
            Keyboard newKeyboard = getShiftChangeKeyboard(shifted);
            if (newKeyboard != null) {
                mShiftState = shifted;
                changeKeyboard(newKeyboard);
            }
            break;

        case KEYCODE_KEYBOARD_SWITCH:
            commitText();
            showKeyboardSwitchPopup();
            break;

        case KEYCODE_NOP:
            break;

        default:
            if (primaryCode >= 0) {
                if (mKeyboardView.isShifted()) {
                    primaryCode = Character.toUpperCase(primaryCode);
                }
                mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.INPUT_CHAR, (char)primaryCode));
            }
            break;
        }
    }

    /**
     * Create button in keyboard switch popup view.
     */
    private void createKeyboardSwitchPopupButton() {
        mKeyboardSwitchPopup = mKeyboardView.getKeyboardSwitchPopup();
        // hangul button
        final View koreanButton = mKeyboardSwitchPopup.getContentView().findViewById(R.id.keyboard_switch_layout_korean);
        koreanButton.setOnClickListener(v -> {
            changeKeyMode(KEYMODE_KOREAN);
            mKeyboardSwitchPopup.dismiss();
        });
        // english button
        final View englishButton = mKeyboardSwitchPopup.getContentView().findViewById(R.id.keyboard_switch_layout_english);
        englishButton.setOnClickListener(v -> {
            changeKeyMode(KEYMODE_ENGLISH);
            mKeyboardSwitchPopup.dismiss();
        });
        mKeyboardSwitchPopup.getContentView().findViewById(R.id.keyboard_switch_korean)
                .setOnClickListener(v -> koreanButton.performClick());
        mKeyboardSwitchPopup.getContentView().findViewById(R.id.keyboard_switch_english)
                .setOnClickListener(v -> englishButton.performClick());
    }

    /**
     * Toggle change the symbol state.
     */
    private void toggleSymbol() {
        if (mShiftState == KEYBOARD_SHIFT_ON) {
            mShiftState = KEYBOARD_SHIFT_OFF;
        }

        Keyboard newKeyboard = getModeChangeKeyboard(KEYMODE_SYMBOLS);
        if (newKeyboard != null) {
            changeKeyboard(newKeyboard);
            changeKeyMode(KEYMODE_SYMBOLS);
        }
    }

    /**
     * Toggle change the qwerty state.
     */
    private void toggleQwerty() {
        if (mShiftState == KEYBOARD_SHIFT_ON) {
            mShiftState = KEYBOARD_SHIFT_OFF;
        }
        int newKeymode = KEYMODE_KOREAN;
        if (mCurrentLanguage == LANG_EN) {
            newKeymode = KEYMODE_ENGLISH;
        }
        Keyboard newKeyboard = getModeChangeKeyboard(newKeymode);
        if (newKeyboard != null) {
            changeKeyboard(newKeyboard);
            changeKeyMode(newKeymode);
        }
    }

    /**
     * Show keyboard switch popup.
     */
    private void showKeyboardSwitchPopup() {
        // update button view
        RadioButton hangulButton = mKeyboardSwitchPopup.getContentView().findViewById(R.id.keyboard_switch_korean);
        RadioButton englishButton = mKeyboardSwitchPopup.getContentView().findViewById(R.id.keyboard_switch_english);

        int keyMode = mCurrentKeyMode;
        if (keyMode == KEYMODE_SYMBOLS) {
            keyMode = mPrevKeyMode;
        }
        switch (keyMode) {
            case KEYMODE_KOREAN:
                hangulButton.setChecked(true);
                englishButton.setChecked(false);
                break;
            case KEYMODE_ENGLISH:
                hangulButton.setChecked(false);
                englishButton.setChecked(true);
                break;
            default:
                break;
        }

        int y = mKeyboardSwitchPopup.getHeight() + mWnn.getResources()
                .getDimensionPixelSize(R.dimen.switch_language_popup_margin_bottom);
        mKeyboardSwitchPopup.showAtLocation(mKeyboardView, Gravity.CENTER_HORIZONTAL|Gravity.BOTTOM, 0, y);
    }

    /** @see jp.co.omronsoft.openwnnko.DefaultSoftKeyboard#setPreferences */
    @Override public void setPreferences(SharedPreferences pref, EditorInfo editor) {
        if (mCurrentKeyboardType != KEYBOARD_QWERTY) {
            changeKeyboardType(KEYBOARD_QWERTY);
        }

        super.setPreferences(pref, editor);

        int inputType = editor.inputType;
        if (mHardKeyboardHidden) {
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

            if (mIsInputTypeNull) {
                mIsInputTypeNull = false;
                if (mChangeModeKey != null) {
                    mChangeModeKey.popupResId = mPopupResId;
                }
            }
        }

        mLimitedKeyMode = null;
        mPreferenceKeyMode = INVALID_KEYMODE;
        mNoInput = true;
        mDisableKeyInput = false;
        mCapsLock = false;

        switch (inputType & EditorInfo.TYPE_MASK_CLASS) {

        case EditorInfo.TYPE_CLASS_NUMBER:
        case EditorInfo.TYPE_CLASS_DATETIME:
            if ((inputType & EditorInfo.TYPE_MASK_VARIATION) == EditorInfo.TYPE_NUMBER_VARIATION_PASSWORD) {
                mPreferenceKeyMode = KEYMODE_ENGLISH;
                mIsPasswordInput = true;
            } else if (mCurrentLanguage == LANG_KO) {
                mPreferenceKeyMode = KEYMODE_KOREAN;
            } else {
                mPreferenceKeyMode = KEYMODE_ENGLISH;
            }
            break;

        case EditorInfo.TYPE_CLASS_PHONE:
            if (mEnableHardware12Keyboard) {
                mLimitedKeyMode = new int[] {KEYMODE_SYMBOLS};
            }
            break;

        case EditorInfo.TYPE_CLASS_TEXT:
            switch (inputType & EditorInfo.TYPE_MASK_VARIATION) {

            case EditorInfo.TYPE_TEXT_VARIATION_PASSWORD:
            case EditorInfo.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD:
            case EditorInfo.TYPE_TEXT_VARIATION_WEB_PASSWORD:
                mPreferenceKeyMode = KEYMODE_ENGLISH;
                mIsPasswordInput = true;
                break;

            default:
                if (mCurrentLanguage == LANG_KO) {
                    mPreferenceKeyMode = KEYMODE_KOREAN;
                } else {
                    mPreferenceKeyMode = KEYMODE_ENGLISH;
                }
                break;
            }
            break;

        default:
            break;
        }

        setDefaultKeyboard();
    }

    /**
     * Change the keyboard to default
     */
    public void setDefaultKeyboard() {
        Locale locale = Locale.getDefault();
        int keymode = KEYMODE_KOREAN;

        if (mPreferenceKeyMode != INVALID_KEYMODE) {
            keymode = mPreferenceKeyMode;
        } else if (mLimitedKeyMode != null) {
            keymode = mLimitedKeyMode[0];
        } else {
            if (!locale.getLanguage().equals(Locale.KOREAN.getLanguage())) {
                keymode = KEYMODE_ENGLISH;
            }
        }
        changeKeyMode(keymode);
    }

    /**
     * Create the keyboard for portrait mode
     * <br>
     * @param parent  The context
     */
    private void createKeyboardsPortrait(OpenWnn parent) {
        /* Korean keyboard (shift_off) */
        mKeyboard[LANG_KO][PORTRAIT][KEYBOARD_QWERTY][KEYBOARD_SHIFT_OFF][KEYMODE_KOREAN][0] =
                new Keyboard(parent, R.xml.keyboard_ko_qwerty, DefaultSoftKeyboard.PORTRAIT);
        /* Symbol keyboard (shift_off) */
        mKeyboard[LANG_KO][PORTRAIT][KEYBOARD_QWERTY][KEYBOARD_SHIFT_OFF][KEYMODE_SYMBOLS][0] =
                new Keyboard(parent, R.xml.keyboard_ko_sym_1, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][PORTRAIT][KEYBOARD_QWERTY][KEYBOARD_SHIFT_OFF][KEYMODE_SYMBOLS][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_1, DefaultSoftKeyboard.PORTRAIT);
        /* English keyboard (shift_off) */
        mKeyboard[LANG_EN][PORTRAIT][KEYBOARD_QWERTY][KEYBOARD_SHIFT_OFF][KEYMODE_ENGLISH][0] =
                new Keyboard(parent, R.xml.keyboard_en_qwerty, DefaultSoftKeyboard.PORTRAIT);

        /* Korean keyboard (shift_on) */
        mKeyboard[LANG_KO][PORTRAIT][KEYBOARD_QWERTY][KEYBOARD_SHIFT_ON][KEYMODE_KOREAN][0] =
                new Keyboard(parent, R.xml.keyboard_ko_qwerty_uppercase, DefaultSoftKeyboard.PORTRAIT);
        /* Symbol keyboard (shift_on) */
        mKeyboard[LANG_KO][PORTRAIT][KEYBOARD_QWERTY][KEYBOARD_SHIFT_ON][KEYMODE_SYMBOLS][0] =
                new Keyboard(parent, R.xml.keyboard_ko_sym_2, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][PORTRAIT][KEYBOARD_QWERTY][KEYBOARD_SHIFT_ON][KEYMODE_SYMBOLS][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_2, DefaultSoftKeyboard.PORTRAIT);
        /* English keyboard (shift_on) */
        mKeyboard[LANG_EN][PORTRAIT][KEYBOARD_QWERTY][KEYBOARD_SHIFT_ON][KEYMODE_ENGLISH][0] =
                new Keyboard(parent, R.xml.keyboard_en_qwerty_uppercase, DefaultSoftKeyboard.PORTRAIT);
    }

    /**
     * Create the keyboard for landscape mode
     * <br>
     * @param parent  The context
     */
    private void createKeyboardsLandscape(OpenWnn parent) {
        /* Korean keyboard (shift_off) */
        mKeyboard[LANG_KO][LANDSCAPE][KEYBOARD_QWERTY][KEYBOARD_SHIFT_OFF][KEYMODE_KOREAN][0] =
                new Keyboard(parent, R.xml.keyboard_ko_qwerty, DefaultSoftKeyboard.LANDSCAPE);
        /* Symbol keyboard (shift_off) */
        mKeyboard[LANG_KO][LANDSCAPE][KEYBOARD_QWERTY][KEYBOARD_SHIFT_OFF][KEYMODE_SYMBOLS][0] =
                new Keyboard(parent, R.xml.keyboard_ko_sym_1, DefaultSoftKeyboard.LANDSCAPE);
        mKeyboard[LANG_EN][LANDSCAPE][KEYBOARD_QWERTY][KEYBOARD_SHIFT_OFF][KEYMODE_SYMBOLS][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_1, DefaultSoftKeyboard.LANDSCAPE);
        /* English keyboard (shift_off) */
        mKeyboard[LANG_EN][LANDSCAPE][KEYBOARD_QWERTY][KEYBOARD_SHIFT_OFF][KEYMODE_ENGLISH][0] =
                new Keyboard(parent, R.xml.keyboard_en_qwerty, DefaultSoftKeyboard.LANDSCAPE);

        /* Korean keyboard (shift_on) */
        mKeyboard[LANG_KO][LANDSCAPE][KEYBOARD_QWERTY][KEYBOARD_SHIFT_ON][KEYMODE_KOREAN][0] =
                new Keyboard(parent, R.xml.keyboard_ko_qwerty_uppercase, DefaultSoftKeyboard.LANDSCAPE);
        /* Symbol keyboard (shift_on) */
        mKeyboard[LANG_KO][LANDSCAPE][KEYBOARD_QWERTY][KEYBOARD_SHIFT_ON][KEYMODE_SYMBOLS][0] =
                new Keyboard(parent, R.xml.keyboard_ko_sym_2, DefaultSoftKeyboard.LANDSCAPE);
        mKeyboard[LANG_EN][LANDSCAPE][KEYBOARD_QWERTY][KEYBOARD_SHIFT_ON][KEYMODE_SYMBOLS][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_2, DefaultSoftKeyboard.LANDSCAPE);
        /* English keyboard (shift_on) */
        mKeyboard[LANG_EN][LANDSCAPE][KEYBOARD_QWERTY][KEYBOARD_SHIFT_ON][KEYMODE_ENGLISH][0] =
                new Keyboard(parent, R.xml.keyboard_en_qwerty_uppercase, DefaultSoftKeyboard.LANDSCAPE);
    }

    /** @see jp.co.omronsoft.openwnnko.DefaultSoftKeyboard#setHardKeyboardHidden */
    @Override public void setHardKeyboardHidden(boolean hidden) {
        if (mWnn != null) {
            if (!hidden) {
                if (mEnableHardware12Keyboard) {
                    mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CHANGE_MODE,
                                                  OpenWnnKO.ENGINE_MODE_OPT_TYPE_12KEY));
                } else {
                    mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CHANGE_MODE,
                                                  OpenWnnKO.ENGINE_MODE_OPT_TYPE_QWERTY));
                }
            }

            if (mHardKeyboardHidden != hidden) {
                if ((mLimitedKeyMode != null)
                    || (!mEnableHardware12Keyboard
                        && (mCurrentKeyMode != KEYMODE_KOREAN))) {

                    if (mWnn.isInputViewShown()) {
                        setDefaultKeyboard();
                    }
                }
            }
        }
        super.setHardKeyboardHidden(hidden);
    }

    /** @see jp.co.omronsoft.openwnnko.DefaultSoftKeyboard#setHardware12Keyboard */
    @Override public void setHardware12Keyboard(boolean type12Key) {
        if (mWnn != null) {
            if (mEnableHardware12Keyboard != type12Key) {
                if (type12Key) {
                    mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CHANGE_MODE,
                                                  OpenWnnKO.ENGINE_MODE_OPT_TYPE_12KEY));
                } else {
                    mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CHANGE_MODE,
                                                  OpenWnnKO.ENGINE_MODE_OPT_TYPE_QWERTY));
                }
            }
        }
        super.setHardware12Keyboard(type12Key);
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

        if (!mHardKeyboardHidden) { /* for hardware keyboard */
            if (!mEnableHardware12Keyboard && (targetMode != KEYMODE_KOREAN)) {

                Locale locale = Locale.getDefault();
                int keymode = KEYMODE_KOREAN;
                if (locale.getLanguage().equals(Locale.KOREA.getLanguage())) {
                    switch (targetMode) {
                    case KEYMODE_KOREAN:
                        keymode = KEYMODE_KOREAN;
                        break;
                    case KEYMODE_SYMBOLS:
                        keymode = KEYMODE_SYMBOLS;
                        break;
                    case KEYMODE_ENGLISH:
                        keymode = KEYMODE_ENGLISH;
                        break;
                    default:
                        /* half-alphabet */
                        break;
                    }
                }
                targetMode = keymode;
            }
        }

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
}
