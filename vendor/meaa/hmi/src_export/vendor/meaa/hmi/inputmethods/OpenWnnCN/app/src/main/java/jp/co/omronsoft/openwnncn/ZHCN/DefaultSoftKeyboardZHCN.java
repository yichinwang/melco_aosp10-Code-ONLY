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

package jp.co.omronsoft.openwnncn.ZHCN;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.preference.PreferenceManager;
import androidx.core.app.ActivityOptionsCompat;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.inputmethod.EditorInfo;

import java.util.List;

import jp.co.omronsoft.openwnncn.DefaultSoftKeyboard;
import jp.co.omronsoft.openwnncn.Keyboard;
import jp.co.omronsoft.openwnncn.OpenWnn;
import jp.co.omronsoft.openwnncn.OpenWnnEvent;
import jp.co.omronsoft.openwnncn.OpenWnnZHCN;
import jp.co.omronsoft.openwnncn.R;
import jp.co.omronsoft.openwnncn.settings.SettingsKeyboardActivity;

import static jp.co.omronsoft.openwnncn.OpenWnnZHCN.ENGINE_MODE_OPT_TYPE_HANDWRITING;
import static jp.co.omronsoft.openwnncn.OpenWnnZHCN.ENGINE_MODE_OPT_TYPE_QWERTY;

/**
 * The default Software Keyboard class for Chinese IME.
 *
 * @author Copyright (C) 2009 OMRON SOFTWARE CO., LTD.  All Rights Reserved.
 */
public class DefaultSoftKeyboardZHCN extends DefaultSoftKeyboard {

    private static final String PREF_KEY_LANGUAGE = "pref_language";
    private static final String PREF_KEY_TYPE = "pref_type";
    private static final String PREF_KEY_SHIFT = "pref_shift";
    private static final String PREF_KEY_MODE = "pref_key_mode";

    /** Key code for NOP (no-operation) */
    private static final int KEYCODE_NOP = -310;

    /** Key code for changeing keyboard mode */
    public static final int KEYCODE_KEYBOARD_SWITCH = -311;

    /** The constant for mFixedKeyMode. It means that input mode is not fixed. */
    private static final int INVALID_KEYMODE = -1;
    
    /** KeyIndex of "Moji" key on QWERTY keyboard (depends on the definition of keyboards) */
    private static final int KEY_INDEX_CHANGE_MODE_QWERTY = 0;

    /** Input mode that is not able to be changed. If ENABLE_CHANGE_KEYMODE is set, input mode can change. */
    private int[] mLimitedKeyMode = null;

    /** Input mode that is given the first priority. If ENABLE_CHANGE_KEYMODE is set, input mode can change. */
    private int mPreferenceKeyMode = INVALID_KEYMODE;

    /** PopupResId of "Moji" key (this is used for canceling long-press) */
    private int mPopupResId = 0;
    
    /** Whether the InputType is null */
    private boolean mIsInputTypeNull = false;
    
    /** {@code SharedPreferences} for save the keyboard type */
    private SharedPreferences.Editor mPrefEditor = null;
    
    /** "Moji" key (this is used for canceling long-press) */
    private Keyboard.Key mChangeModeKey = null;

    /** Default constructor */
    public DefaultSoftKeyboardZHCN() {
        mCurrentLanguage     = LANG_CN;
        mCurrentKeyboardType = KEYBOARD_TYPE_QWERTY;
        mCurrentKeyMode      = KEYMODE_CN_QWERTY;
        mShiftState = KEYBOARD_SHIFT_OFF | KEYBOARD_SHIFT_CAPS_LOCK_OFF;
    }

    /** @see jp.co.omronsoft.openwnncn.DefaultSoftKeyboard#createKeyboards */
    @Override protected void createKeyboards(OpenWnn parent) {

        /* Keyboard[# of Languages][portrait/landscape][# of keyboard type][shift off/on][max # of key-modes][noinput/input] */
        mKeyboard = new Keyboard[3][2][10][4][2][8][2];

        /* Create the suitable keyboard object */
        if (mOrientation == DefaultSoftKeyboard.PORTRAIT) {
            createKeyboardsPortrait(parent);
        } else {
            createKeyboardsLandscape(parent);
        }

        mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CHANGE_MODE, ENGINE_MODE_OPT_TYPE_QWERTY));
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

        mShiftState = KEYBOARD_SHIFT_OFF | KEYBOARD_SHIFT_CAPS_LOCK_OFF;
        Keyboard kbd = getModeChangeKeyboard(targetMode);
        mCurrentKeyMode = targetMode;
        ((OpenWnnZHCN) mWnn).setKeyboardmode(mCurrentKeyMode);
        
        int mode = OpenWnnEvent.Mode.DIRECT;
        
        switch (targetMode) {
        case KEYMODE_CN_QWERTY:
            if (!mWnn.isEnableTouchLanguageSwitchField()) {
                mode = OpenWnnEvent.Mode.DIRECT;
                break;
            }
            mode = OpenWnnEvent.Mode.DEFAULT;
            break;

        default:
            break;
        }

        changeKeyboard(kbd);
        mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CHANGE_MODE, mode));
    }

     /** @see jp.co.omronsoft.openwnncn.DefaultSoftKeyboard#initView */
     @Override public View initView(OpenWnn parent, int width, int height) {

        View view = super.initView(parent, width, height);

        /* Always select shiftoff keyboard */
        restoreKeyboard(PreferenceManager.getDefaultSharedPreferences(parent));

        return view;
     }

    /** @see jp.co.omronsoft.openwnncn.DefaultSoftKeyboard#changeKeyboard */
    @Override protected boolean changeKeyboard(Keyboard keyboard) {
        if (keyboard != null) {
            if (mIsInputTypeNull && mChangeModeKey != null) {
                mChangeModeKey.popupResId = mPopupResId;
            }

            List<Keyboard.Key> keys = keyboard.getKeys();
            mChangeModeKey = keys.get(KEY_INDEX_CHANGE_MODE_QWERTY);

            if (mIsInputTypeNull && mChangeModeKey != null) {
                mPopupResId = mChangeModeKey.popupResId;
                mChangeModeKey.popupResId = 0;
            }
        }

        mWnn.setCandidatesViewShown(false);
        boolean result = super.changeKeyboard(keyboard);

        ((OpenWnnZHCN) mWnn).clearHandwritingView();
        ((OpenWnnZHCN) mWnn).checkAndUpdateBackspaceEnterState();
        saveKeyboardState();
        return result;
    }

    private void saveKeyboardState() {
        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(mWnn.getApplicationContext());

        pref.edit()
                .putInt(PREF_KEY_LANGUAGE, mCurrentLanguage)
                .putInt(PREF_KEY_TYPE, mCurrentKeyboardType)
                .putInt(PREF_KEY_SHIFT, mShiftState)
                .putInt(PREF_KEY_MODE, mCurrentKeyMode)
                .apply();
    }

    @Override
    protected void updateEngineMode() {
        int recognitionMode = mCurrentKeyboardType == KEYBOARD_TYPE_HANDWRITING ? ENGINE_MODE_OPT_TYPE_HANDWRITING : ENGINE_MODE_OPT_TYPE_QWERTY;
        mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CHANGE_MODE, recognitionMode));
    }

    @Override
    public void updateHandwritingViewVisibility() {
        if (mMainView != null && mHandwritingView != null) {

            if (mCurrentKeyboardType == KEYBOARD_TYPE_HANDWRITING) {
                mMainView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override
                    public void onGlobalLayout() {
                        List<Keyboard.Key> keys = mKeyboardView.getKeyboard().getKeys();
                        Keyboard.Key firstKey = keys.get(0);
                        Keyboard.Key lastKey = keys.get(keys.size() - 1);
                        int width = firstKey.x - firstKey.gap;
                        int height = lastKey.y - lastKey.gap;
                        mMainView.removeView(mHandwritingView);
                        mMainView.addView(mHandwritingView, width, height);
                        mMainView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                    }
                });
            } else {
                mMainView.removeView(mHandwritingView);
            }
        }
    }

    /** @see jp.co.omronsoft.openwnncn.DefaultSoftKeyboard#changeKeyboardType */
    @Override public void changeKeyboardType(int type) {
        commitText();
        Keyboard kbd = getTypeChangeKeyboard(type);
        if (kbd != null && mPrefEditor != null) {
            //reset shift state
            mShiftState = KEYBOARD_SHIFT_OFF | KEYBOARD_SHIFT_CAPS_LOCK_OFF;
            mCurrentKeyboardType = type;
            mPrefEditor.putBoolean("opt_enable_qwerty", type == KEYBOARD_TYPE_QWERTY);
            mPrefEditor.commit();
            changeKeyboard(kbd);
        }

        updateEngineMode();
        updateHandwritingViewVisibility();
    }

    /** @see jp.co.omronsoft.openwnncn.DefaultSoftKeyboard#changeKeyboardInputType(int)  */
    @Override public void changeKeyboardInputType(int inputType) {
        commitText();
        Keyboard kbd = getInputTypeChangeKeyboard(inputType);
        if (kbd != null) {
            mCurrentInputType = inputType;
            changeKeyboard(kbd);
        }
    }

    @Override public void changeKeyboardLanguage(int language) {
        commitText();
        super.changeKeyboardLanguage(language);
    }

    /**
     * Do not save ABC_JUMP as current keyboard into SharedPreferences
     */
    @Override
    public void switchToAbcJumpKeyboard() {
        commitText();
        mWnn.setCandidatesViewShown(false);
        ((OpenWnnZHCN) mWnn).clearHandwritingView();

        Keyboard abcJumpKeyboard = mKeyboard[LANG_EN][mOrientation][KEYBOARD_TYPE_ABC][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_OFF][mCurrentKeyMode][0];
        mCurrentKeyboard = abcJumpKeyboard;
        mKeyboardView.setKeyboard(abcJumpKeyboard);

        updateEngineMode();
        updateHandwritingViewVisibility();
    }

    /** @see jp.co.omronsoft.openwnncn.DefaultSoftKeyboard#onKey */
    @Override public void onKey(int primaryCode, int[] keyCodes) {
        if (mDisableKeyInput) {
            return;
        }

        switch (primaryCode) {
            case KEYCODE_SWITCH_CN:
                changeKeyboardLanguage(LANG_CN);
                changeKeyboardType(KEYBOARD_TYPE_QWERTY);
                changeKeyboardInputType(INPUT_TYPE_TEXT);
                break;

            case KEYCODE_SWITCH_HANDWRITING:
                changeKeyboardLanguage(LANG_CN);
                changeKeyboardType(KEYBOARD_TYPE_HANDWRITING);
                changeKeyboardInputType(INPUT_TYPE_TEXT);
                break;

            case KEYCODE_SWITCH_EN:
                //type must be changed first because handwriting is only supported for CH
                changeKeyboardType(KEYBOARD_TYPE_QWERTY);
                changeKeyboardLanguage(LANG_EN);
                changeKeyboardInputType(INPUT_TYPE_TEXT);
                break;

            case KEYCODE_SWITCH_PASSWORD:
                changeKeyboardLanguage(LANG_EN);
                changeKeyboardType(KEYBOARD_TYPE_QWERTY);
                changeKeyboardInputType(INPUT_TYPE_PASSWORD);
                break;

            case KEYCODE_SWITCH_EMAIL:
                changeKeyboardLanguage(LANG_EN);
                changeKeyboardType(KEYBOARD_TYPE_QWERTY);
                changeKeyboardInputType(INPUT_TYPE_EMAIL);
                break;

            case KEYCODE_SWITCH_URI:
                changeKeyboardLanguage(LANG_EN);
                changeKeyboardType(KEYBOARD_TYPE_QWERTY);
                changeKeyboardInputType(INPUT_TYPE_URI);
                break;

            case KEYCODE_SHIFT:
                toggleShift();
                break;

            case KEYCODE_SWITCH_QWERTY:
                changeKeyboardType(KEYBOARD_TYPE_QWERTY);
                break;

            case KEYCODE_SWITCH_SYM_1:
                changeKeyboardType(KEYBOARD_TYPE_SYM_1);
                break;

            case KEYCODE_SWITCH_SYM_2:
                changeKeyboardType(KEYBOARD_TYPE_SYM_2);
                break;

            case DefaultSoftKeyboard.KEYCODE_QWERTY_BACKSPACE:
                mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.INPUT_SOFT_KEY,
                        new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DEL)));
                break;

            case KEYCODE_QWERTY_ENTER:
                mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.INPUT_SOFT_KEY,
                        new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER)));
                break;

            case KEYCODE_SPACE:
                mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.INPUT_KEY,
                        new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_SPACE)));
                break;

            case KEYCODE_SETTINGS:
                launchKeyboardSettings();
                break;

            case KEYCODE_CLOSE:
                commitText();
                mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.INPUT_KEY,
                        new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_BACK)));
                break;

            case KEYCODE_GLOBE:
                int keyboardType = KEYBOARD_TYPE_QWERTY;
                if (mCurrentKeyboardType == KEYBOARD_TYPE_HANDWRITING) {
                    keyboardType = KEYBOARD_TYPE_HANDWRITING;
                }
                mKeyboardView.onLanguageSwitchRequested(mCurrentLanguage, keyboardType);
                mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.INPUT_KEY,
                        new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_UNKNOWN)));
                break;
            case KEYCODE_NOP:
                break;

            default:
                if (primaryCode >= 0) {
                    mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.INPUT_CHAR, (char) primaryCode));
                }
                break;
        }

        switch (mCurrentInputType) {
            case INPUT_TYPE_PASSWORD:
                mKeyboardView.updateKeyEnabledState(KEYCODE_SHIFT, true);
                mKeyboardView.updateKeyEnabledState(KEYCODE_GLOBE, false);
                mKeyboardView.updateKeyEnabledState(KEYCODE_SETTINGS, false);
                break;
            case INPUT_TYPE_EMAIL:
            case INPUT_TYPE_URI:
                mKeyboardView.updateKeyEnabledState(KEYCODE_SHIFT, false);
                mKeyboardView.updateKeyEnabledState(KEYCODE_GLOBE, false);
                mKeyboardView.updateKeyEnabledState(KEYCODE_SETTINGS, false);
                break;
            default:
            case INPUT_TYPE_TEXT:
                mKeyboardView.updateKeyEnabledState(KEYCODE_SHIFT, true);
                mKeyboardView.updateKeyEnabledState(KEYCODE_GLOBE, true);
                mKeyboardView.updateKeyEnabledState(KEYCODE_SETTINGS, true);
                break;
        }

        resetShiftModeIfNeeded(primaryCode);
    }

    private void toggleShift() {
        int currentShiftMode = (mShiftState & MASK_KEYBOARD_SHIFT);
        int newShiftState = currentShiftMode == KEYBOARD_SHIFT_OFF
                ? KEYBOARD_SHIFT_ON | KEYBOARD_SHIFT_CAPS_LOCK_OFF
                : KEYBOARD_SHIFT_OFF | KEYBOARD_SHIFT_CAPS_LOCK_OFF;
        updateShiftState(newShiftState);
    }

    private void enableCapsLock() {
        int newShiftState = KEYBOARD_SHIFT_ON | KEYBOARD_SHIFT_CAPS_LOCK_ON;
        updateShiftState(newShiftState);
    }

    private void resetShiftModeIfNeeded(final int primaryCode) {
        if (mCurrentKeyboardType == KEYBOARD_TYPE_HANDWRITING) {
            return;
        }

        int currentCapsLockMode = mShiftState & MASK_KEYBOARD_CAPS_LOCK;
        if (currentCapsLockMode == (KEYBOARD_SHIFT_CAPS_LOCK_ON)) {
            return;
        }

        if (primaryCode == KEYCODE_SPACE
                || primaryCode == KEYCODE_QWERTY_BACKSPACE
                || primaryCode == KEYCODE_QWERTY_ENTER
                || primaryCode > 0) {
            updateShiftState(KEYBOARD_SHIFT_OFF | KEYBOARD_SHIFT_CAPS_LOCK_ON);
        }
    }

    private void updateShiftState(final int shiftState) {
        Keyboard kbd = getShiftChangeKeyboard(shiftState & MASK_KEYBOARD_SHIFT);
        if (kbd != null) {
            mShiftState = shiftState;
            changeKeyboard(kbd);
        }
        mWnn.setCandidatesViewShown(!mNoInput);
    }

    /** @see jp.co.omronsoft.openwnncn.DefaultSoftKeyboard#onKey */
    @Override public void onKey(int primaryCode, int index) {

        if (mDisableKeyInput) {
            return;
        }

        switch (primaryCode) {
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
    public void onKeyLongPress(final int primaryCode, final int[] keyCodes) {
        if (mDisableKeyInput) {
            return;
        }

        switch (primaryCode) {
            case KEYCODE_SHIFT:
                enableCapsLock();
                break;
        }
    }

    /** @see jp.co.omronsoft.openwnncn.DefaultSoftKeyboard#setPreferences */
    @Override public void setPreferences(SharedPreferences pref, EditorInfo editor) {
        mPrefEditor = pref.edit();

        super.setPreferences(pref, editor);

        int inputType = editor.inputType;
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

        mLimitedKeyMode = null;
        mPreferenceKeyMode = INVALID_KEYMODE;
        mNoInput = true;
        mDisableKeyInput = false;

        setDefaultKeyboard();
        restoreKeyboard(pref);
    }

    /**
     * Restore the keyboard to previous state
     */
    private void restoreKeyboard(SharedPreferences pref) {
        mCurrentLanguage = pref.getInt(PREF_KEY_LANGUAGE, LANG_CN);
        mCurrentKeyboardType = pref.getInt(PREF_KEY_TYPE, KEYBOARD_TYPE_QWERTY);
        mCurrentKeyMode = pref.getInt(PREF_KEY_MODE, KEYMODE_CN_QWERTY);
        mShiftState = pref.getInt(PREF_KEY_SHIFT, KEYBOARD_SHIFT_OFF);
        mCurrentInputType = INPUT_TYPE_TEXT;

        changeKeyboard(mKeyboard[mCurrentLanguage][mOrientation][mCurrentKeyboardType][mCurrentInputType][KEYBOARD_SHIFT_OFF][mCurrentKeyMode][0]);


        int capsLock = (mShiftState & MASK_KEYBOARD_CAPS_LOCK);
        if (capsLock == KEYBOARD_SHIFT_CAPS_LOCK_ON) {
            enableCapsLock();
        } else {
            updateShiftState(mShiftState);
        }

        updateEngineMode();
        updateHandwritingViewVisibility();
    }

    /** @see jp.co.omronsoft.openwnncn.DefaultSoftKeyboard#onUpdateState */
    @Override public void onUpdateState(OpenWnn parent) {
        super.onUpdateState(parent);
    }

    /**
     * Change the keyboard to default
     */
    public void setDefaultKeyboard() {
        int keymode = KEYMODE_CN_QWERTY;

        if (mPreferenceKeyMode != INVALID_KEYMODE) {
            keymode = mPreferenceKeyMode;
        } else if (mLimitedKeyMode != null) {
            keymode = mLimitedKeyMode[0];
        }
        changeKeyMode(keymode);
    }

    /**
     * Create the keyboard for portrait mode
     * <br>
     * @param parent  The context
     */
    private void createKeyboardsPortrait(OpenWnn parent) {
        mKeyboard[LANG_CN][PORTRAIT][KEYBOARD_TYPE_QWERTY][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_cn_qwerty, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_CN][PORTRAIT][KEYBOARD_TYPE_QWERTY][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_ON][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_cn_qwerty_uppercase, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_CN][PORTRAIT][KEYBOARD_TYPE_HANDWRITING][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_ON][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_cn_handwriting, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_CN][PORTRAIT][KEYBOARD_TYPE_SYM_1][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_cn_sym_1, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_CN][PORTRAIT][KEYBOARD_TYPE_SYM_2][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_cn_sym_2, DefaultSoftKeyboard.PORTRAIT);

        mKeyboard[LANG_EN][PORTRAIT][KEYBOARD_TYPE_QWERTY][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_qwerty, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][PORTRAIT][KEYBOARD_TYPE_QWERTY][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_ON][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_qwerty_uppercase, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][PORTRAIT][KEYBOARD_TYPE_QWERTY][INPUT_TYPE_PASSWORD][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_qwerty, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][PORTRAIT][KEYBOARD_TYPE_QWERTY][INPUT_TYPE_PASSWORD][KEYBOARD_SHIFT_ON][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_qwerty_uppercase, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][PORTRAIT][KEYBOARD_TYPE_QWERTY][INPUT_TYPE_EMAIL][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_email, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][PORTRAIT][KEYBOARD_TYPE_QWERTY][INPUT_TYPE_URI][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_uri, DefaultSoftKeyboard.PORTRAIT);

        mKeyboard[LANG_EN][PORTRAIT][KEYBOARD_TYPE_ABC][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_abc_jump, DefaultSoftKeyboard.PORTRAIT);

        mKeyboard[LANG_EN][PORTRAIT][KEYBOARD_TYPE_SYM_1][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_1, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][PORTRAIT][KEYBOARD_TYPE_SYM_1][INPUT_TYPE_PASSWORD][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_1, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][PORTRAIT][KEYBOARD_TYPE_SYM_1][INPUT_TYPE_EMAIL][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_1, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][PORTRAIT][KEYBOARD_TYPE_SYM_1][INPUT_TYPE_URI][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_1, DefaultSoftKeyboard.PORTRAIT);

        mKeyboard[LANG_EN][PORTRAIT][KEYBOARD_TYPE_SYM_2][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_2, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][PORTRAIT][KEYBOARD_TYPE_SYM_2][INPUT_TYPE_PASSWORD][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_2, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][PORTRAIT][KEYBOARD_TYPE_SYM_2][INPUT_TYPE_EMAIL][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_2, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][PORTRAIT][KEYBOARD_TYPE_SYM_2][INPUT_TYPE_URI][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_2, DefaultSoftKeyboard.PORTRAIT);
    }

    /**
     * Create the keyboard for landscape mode
     * <br>
     * @param parent  The context
     */
    private void createKeyboardsLandscape(OpenWnn parent) {
        mKeyboard[LANG_CN][LANDSCAPE][KEYBOARD_TYPE_QWERTY][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_cn_qwerty, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_CN][LANDSCAPE][KEYBOARD_TYPE_QWERTY][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_ON][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_cn_qwerty_uppercase, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_CN][LANDSCAPE][KEYBOARD_TYPE_HANDWRITING][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_cn_handwriting, DefaultSoftKeyboard.LANDSCAPE);
        mKeyboard[LANG_CN][LANDSCAPE][KEYBOARD_TYPE_SYM_1][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_cn_sym_1, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_CN][LANDSCAPE][KEYBOARD_TYPE_SYM_2][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_cn_sym_2, DefaultSoftKeyboard.PORTRAIT);

        mKeyboard[LANG_EN][LANDSCAPE][KEYBOARD_TYPE_QWERTY][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_qwerty, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][LANDSCAPE][KEYBOARD_TYPE_QWERTY][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_ON][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_qwerty_uppercase, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][LANDSCAPE][KEYBOARD_TYPE_QWERTY][INPUT_TYPE_PASSWORD][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_qwerty, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][LANDSCAPE][KEYBOARD_TYPE_QWERTY][INPUT_TYPE_PASSWORD][KEYBOARD_SHIFT_ON][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_qwerty_uppercase, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][LANDSCAPE][KEYBOARD_TYPE_QWERTY][INPUT_TYPE_EMAIL][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_email, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][LANDSCAPE][KEYBOARD_TYPE_QWERTY][INPUT_TYPE_URI][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_uri, DefaultSoftKeyboard.PORTRAIT);

        mKeyboard[LANG_EN][LANDSCAPE][KEYBOARD_TYPE_ABC][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_abc_jump, DefaultSoftKeyboard.PORTRAIT);

        mKeyboard[LANG_EN][LANDSCAPE][KEYBOARD_TYPE_SYM_1][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_1, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][LANDSCAPE][KEYBOARD_TYPE_SYM_1][INPUT_TYPE_PASSWORD][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_1, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][LANDSCAPE][KEYBOARD_TYPE_SYM_1][INPUT_TYPE_EMAIL][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_1, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][LANDSCAPE][KEYBOARD_TYPE_SYM_1][INPUT_TYPE_URI][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_1, DefaultSoftKeyboard.PORTRAIT);

        mKeyboard[LANG_EN][LANDSCAPE][KEYBOARD_TYPE_SYM_2][INPUT_TYPE_TEXT][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_2, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][LANDSCAPE][KEYBOARD_TYPE_SYM_2][INPUT_TYPE_PASSWORD][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_2, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][LANDSCAPE][KEYBOARD_TYPE_SYM_2][INPUT_TYPE_EMAIL][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_2, DefaultSoftKeyboard.PORTRAIT);
        mKeyboard[LANG_EN][LANDSCAPE][KEYBOARD_TYPE_SYM_2][INPUT_TYPE_URI][KEYBOARD_SHIFT_OFF][KEYMODE_CN_QWERTY][0] =
                new Keyboard(parent, R.xml.keyboard_en_sym_2, DefaultSoftKeyboard.PORTRAIT);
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

    private void launchKeyboardSettings() {
        Context context = getCurrentView().getContext();
        Intent intent = new Intent();
        intent.setClass(context, SettingsKeyboardActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        Bundle bundle = new Bundle();
        bundle.putInt(SettingsKeyboardActivity.KEY_START_SCREEN, SettingsKeyboardActivity.PARAM_START_SETTINGS_ID);
        intent.putExtras(bundle);
        ActivityOptionsCompat activityOptions = ActivityOptionsCompat.makeCustomAnimation(
                context, hmi.common.resources.R.anim.fade_in,
                hmi.common.resources.R.anim.fade_out);
        context.startActivity(intent, activityOptions.toBundle());
    }
}
