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

package jp.co.omronsoft.openwnnja;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Vibrator;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.view.inputmethod.EditorInfo;

import static android.view.KeyEvent.KEYCODE_SPACE;

/**
 * The default software keyboard class.
 *
 * @author Copyright (C) 2009-2011 OMRON SOFTWARE CO., LTD.  All Rights Reserved.
 */
public class DefaultSoftKeyboard implements InputViewManager, KeyboardView.OnKeyboardActionListener {
    /*
     *----------------------------------------------------------------------
     * key codes for a software keyboard
     *----------------------------------------------------------------------
     */

    /* for Japanese 12-key keyboard */
    /** Japanese 12-key keyboard [1] */
    public static final int KEYCODE_JP12_1 = -201;
    /** Japanese 12-key keyboard [2] */
    public static final int KEYCODE_JP12_2 = -202;
    /** Japanese 12-key keyboard [3] */
    public static final int KEYCODE_JP12_3 = -203;
    /** Japanese 12-key keyboard [4] */
    public static final int KEYCODE_JP12_4 = -204;
    /** Japanese 12-key keyboard [5] */
    public static final int KEYCODE_JP12_5 = -205;
    /** Japanese 12-key keyboard [6] */
    public static final int KEYCODE_JP12_6 = -206;
    /** Japanese 12-key keyboard [7] */
    public static final int KEYCODE_JP12_7 = -207;
    /** Japanese 12-key keyboard [8] */
    public static final int KEYCODE_JP12_8 = -208;
    /** Japanese 12-key keyboard [9] */
    public static final int KEYCODE_JP12_9 = -209;
    /** Japanese 12-key keyboard [0] */
    public static final int KEYCODE_JP12_0 = -210;
    /** Japanese 12-key keyboard [#] */
    public static final int KEYCODE_JP12_SHARP = -211;
    /** Japanese 12-key keyboard [*] */
    public static final int KEYCODE_JP12_ASTER = -213;
    /** Japanese 12-key keyboard [DEL] */
    public static final int KEYCODE_JP12_BACKSPACE = -214;
    /** Japanese 12-key keyboard [SPACE] */
    public static final int KEYCODE_JP12_SPACE = -215;
    /** Japanese 12-key keyboard [ENTER] */
    public static final int KEYCODE_JP12_ENTER = -216;
    /** Japanese 12-key keyboard [CLOSE] */
    public static final int KEYCODE_JP12_CLOSE   = -220;
    /** Japanese 12-key keyboard [KEYBOARD TYPE CHANGE] */
    public static final int KEYCODE_JP12_KBD   = -221;
    /** Key code for changing keyboard mode */
    public static final int KEYCODE_KEYBOARD_SWITCH = -311;

    /* for Qwerty keyboard */
    /** Qwerty keyboard [DEL] */
    public static final int KEYCODE_QWERTY_BACKSPACE = -100;
    /** Qwerty keyboard [ENTER] */
    public static final int KEYCODE_QWERTY_ENTER = -101;
    /** Qwerty keyboard [KEYBOARD TYPE CHANGE] */
    public static final int KEYCODE_QWERTY_KBD   = -104;
    /** Qwerty keyboard [SHIFT] */
    public static final int KEYCODE_QWERTY_SHIFT = Keyboard.KEYCODE_SHIFT;
    
    /** OpenWnn instance which hold this software keyboard*/
    protected OpenWnn      mWnn;
    
    /** Current keyboard view */
    protected KeyboardView mKeyboardView;
    
    /** View objects (main side) */
    protected BaseInputView mMainView;
    
    /** Current keyboard definition */
    protected Keyboard mCurrentKeyboard;
    
    /** Input restraint */
    protected boolean mDisableKeyInput = true;
    /**
     * Keyboard surfaces 
     * <br>
     * Keyboard[language][portrait/landscape][keyboard type][shift off/on][key-mode]
     */
    protected Keyboard[][][][][][] mKeyboard;

    protected Keyboard mKeyboardAbcJump;

    protected boolean mIsPasswordInput = false;

    /* languages */
    /** Current language */
    protected int mCurrentLanguage;
    /** Language (Japanese) */
    public static final int LANG_JA  = 1;

    /* portrait/landscape */
    /** State of the display */
    protected int mDisplayMode = 0;
    /** Display mode (Portrait) */
    public static final int PORTRAIT  = 0;
    /** Display mode (Landscape) */
    public static final int LANDSCAPE = 1;

    /* keyboard type */
    /** Current keyboard type */
    protected int mCurrentKeyboardType;
    /** Keyboard (QWERTY keyboard) */
    public static final int KEYBOARD_TYPE_QWERTY = 0;
    /** Keyboard (12-keys keyboard) */
    public static final int KEYBOARD_TYPE_12KEY = 1;
    /** Keyboard (ABC JUMP keyboard) */
    public static final int KEYBOARD_TYPE_ABC_JUMP = 2;
    /** State of the shift key */
    protected int mShiftState = 0;

    public static final int MASK_KEYBOARD_SHIFT = 0x0f;
    public static final int MASK_KEYBOARD_CAPS_LOCK = 0xf0;

    public static final int KEYBOARD_SHIFT_OFF = 0x00;
    public static final int KEYBOARD_SHIFT_ON = 0x01;

    public static final int KEYBOARD_SHIFT_CAPS_LOCK_OFF = 0x00;
    public static final int KEYBOARD_SHIFT_CAPS_LOCK_ON = 0x10;

    /* key-modes */
    /** Current key-mode */
    protected int mCurrentKeyMode;

    /* key-modes for Japanese */
    /** Japanese key-mode (Full-width Hiragana) */
    public static final int KEYMODE_JA_FULL_HIRAGANA = 0;
    /** Japanese key-mode (Symbol) */
    public static final int KEYMODE_JA_SYMBOL   = 1;
    /** Japanese key-mode (Full-width Hiragana) */
    public static final int KEYMODE_JA_ENGLISH_QWERTY = 2;
    /** Japanese key-mode (Full-width Hiragana) */
    public static final int KEYMODE_JA_ENGLISH_ABC = 3;

    /**
     * Status of the composing text
     * <br>
     * {@code true} if there is no composing text.
     */
    protected boolean mNoInput = true;
    
    /** Vibratior for key click vibration */
    protected Vibrator mVibrator = null;
    
    /** Key toggle cycle table currently using */
    protected String[] mCurrentCycleTable;

    /**
     * Constructor
     */
    public DefaultSoftKeyboard() { }

    /**
     * Create keyboard views
     *
     * @param parent   OpenWnn using the keyboards.
     */
    protected void createKeyboards(OpenWnn parent) {
        /*
         *  Keyboard[# of Languages][portrait/landscape][# of keyboard type]
         *          [shift off/on][max # of key-modes][non-input/input]
         */
        mKeyboard = new Keyboard[3][2][4][2][7][2];
    }

    /**
     * Get the keyboard changed the specified shift state.
     *
     * @param shift     Shift state
     * @return          Keyboard view
     */
    protected Keyboard getShiftChangeKeyboard(int shift) {
        try {
            Keyboard[] kbd = mKeyboard[mCurrentLanguage][mDisplayMode][KEYBOARD_TYPE_QWERTY][shift][mCurrentKeyMode];

            if (!mNoInput && kbd[1] != null) {
                return kbd[1];
            }
            return kbd[0];
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Get the keyboard changed the specified input mode.
     *
     * @param mode      Input mode
     * @return          Keyboard view
     */
    protected Keyboard getModeChangeKeyboard(int mode) {
        try {
            /* Keyboard always assumes "shift off" state */
            Keyboard[] kbd = mKeyboard[mCurrentLanguage][mDisplayMode][mCurrentKeyboardType][mShiftState][mode];

            if (!mNoInput && kbd[1] != null) {
                return kbd[1];
            }
            return kbd[0];
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Get the keyboard changed the specified keyboard type
     *
     * @param type      Keyboard type
     * @return          Keyboard view
     */
    protected Keyboard getTypeChangeKeyboard(int type) {
        try {
            /* Keyboard always assumes "shift off" state */
            Keyboard[] kbd = mKeyboard[mCurrentLanguage][mDisplayMode][type][mShiftState][mCurrentKeyMode];

            if (!mNoInput && kbd[1] != null) {
                return kbd[1];
            }
            return kbd[0];
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Get the keyboard when some characters are input or no character is input.
     *
     * @param inputed   {@code true} if some characters are inputed; {@code false} if no character is inputed.
     * @return          Keyboard view
     */
    protected Keyboard getKeyboardInputed(boolean inputed) {
        try {
            /* Keyboard always assumes "shift off" state */
            Keyboard[] kbd = mKeyboard[mCurrentLanguage][mDisplayMode][mCurrentKeyboardType][mShiftState][mCurrentKeyMode];

            if (inputed && kbd[1] != null) {
                return kbd[1];
            }
            return kbd[0];
        } catch (Exception ex) {
            return null;
        }
    }

    protected void toggleShift() {
        int currentShiftMode = (mShiftState & MASK_KEYBOARD_SHIFT);
        int newShiftState = currentShiftMode == KEYBOARD_SHIFT_OFF
                ? KEYBOARD_SHIFT_ON | KEYBOARD_SHIFT_CAPS_LOCK_OFF
                : KEYBOARD_SHIFT_OFF | KEYBOARD_SHIFT_CAPS_LOCK_OFF;
        updateShiftState(newShiftState);
    }

    protected void enableCapsLock() {
        int newShiftState = KEYBOARD_SHIFT_ON | KEYBOARD_SHIFT_CAPS_LOCK_ON;
        updateShiftState(newShiftState);
    }

    protected void resetShiftModeIfNeeded(final int primaryCode) {
        if (mCurrentKeyboardType == KEYBOARD_TYPE_12KEY) {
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

    protected void updateShiftState(int shiftState) {
        if (mCurrentKeyMode == KEYMODE_JA_SYMBOL && shiftState == KEYBOARD_SHIFT_ON) {
            enableCapsLock();
            return;
        }

        Keyboard kbd = getShiftChangeKeyboard(shiftState & MASK_KEYBOARD_SHIFT);
        if (kbd != null) {
            mShiftState = shiftState;
            changeKeyboard(kbd);
        }
        mWnn.setCandidatesViewShown(!mNoInput);
    }

    /**
     * Change the keyboard type.
     *
     * @param type  Type of the keyboard
     * @see jp.co.omronsoft.openwnnja.DefaultSoftKeyboard#KEYBOARD_TYPE_QWERTY
     * @see jp.co.omronsoft.openwnnja.DefaultSoftKeyboard#KEYBOARD_TYPE_12KEY
     */
    public void changeKeyboardType(int type) {
        /* ignore invalid parameter */
        if (type != KEYBOARD_TYPE_QWERTY && type != KEYBOARD_TYPE_12KEY) {
            return;
        }
        
        /* change keyboard view */
        Keyboard kbd = getTypeChangeKeyboard(type);
        if (kbd != null) {
            mCurrentKeyboardType = type;
            changeKeyboard(kbd);
        }

        /* notice that the keyboard is changed */
        mWnn.onEvent(new OpenWnnEvent(OpenWnnEvent.CHANGE_MODE,
                                      OpenWnnEvent.Mode.DEFAULT));
    }

    /**
     * Change the keyboard.
     *
     * @param keyboard  The new keyboard
     * @return          {@code true} if the keyboard is changed; {@code false} if not changed.
     */
    protected boolean changeKeyboard(Keyboard keyboard) {

        if (keyboard == null) {
            return false;
        }
        if (mCurrentKeyboard != keyboard) {
            mKeyboardView.setKeyboard(keyboard);
            mCurrentKeyboard = keyboard;
            return true;
        } else {
            return false;
        }
    }
    /** @see jp.co.omronsoft.openwnnja.InputViewManager#initView */
    public View initView(OpenWnn parent, int width, int height) {
        mWnn = parent;
        mDisplayMode = 
            (parent.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE)
            ? LANDSCAPE : PORTRAIT;

        /*
         * create keyboards & the view.
         * To re-display the input view when the display mode is changed portrait <-> landscape,
         * create keyboards every time.
         */
        createKeyboards(parent);

        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(parent);
        String skin = pref.getString("keyboard_skin", mWnn.getResources().getString(R.string.keyboard_skin_id_default));
        int id = parent.getResources().getIdentifier(skin, "layout", "jp.co.omronsoft.openwnnja");

        mKeyboardView = (KeyboardView) mWnn.getLayoutInflater().inflate(id, null);
        mKeyboardView.setOnKeyboardActionListener(this);
        mCurrentKeyboard = null;

        mMainView = (BaseInputView) parent.getLayoutInflater().inflate(R.layout.keyboard_default_main, null);

        if (mKeyboardView != null) {
            mMainView.addView(mKeyboardView);
        }

        return mMainView;
    }
    
    /** @see jp.co.omronsoft.openwnnja.InputViewManager#getCurrentView */
    public View getCurrentView() {
        return mMainView;
    }

    /** @see jp.co.omronsoft.openwnnja.InputViewManager#onUpdateState */
    public void onUpdateState(OpenWnn parent) {
        try {
            if (parent.mComposingText.size(1) == 0) {
                if (!mNoInput) {
                    /* when the mode changed to "no input" */
                    mNoInput = true;
                    Keyboard newKeyboard = getKeyboardInputed(false);
                    if (mCurrentKeyboard != newKeyboard) {
                        changeKeyboard(newKeyboard);
                    }
                }
            } else {
                if (mNoInput) {
                    /* when the mode changed to "input some characters" */
                    mNoInput = false;
                    Keyboard newKeyboard = getKeyboardInputed(true);
                    if (mCurrentKeyboard != newKeyboard) {
                        changeKeyboard(newKeyboard);
                    }
                }
            }
        } catch (Exception ex) {
        }
    }

    /** @see jp.co.omronsoft.openwnnja.InputViewManager#setPreferences */
    public void setPreferences(SharedPreferences pref, EditorInfo editor) {

        /* vibrator */
        try {
            if (pref.getBoolean("key_vibration", false)) {
                mVibrator = (Vibrator)mWnn.getSystemService(Context.VIBRATOR_SERVICE);
            } else {
                mVibrator = null;
            }
        } catch (Exception ex) {
            Log.d("OpenWnn", "NO VIBRATOR");
        }

        /* pop-up preview */
        mKeyboardView.setPreviewEnabled(pref.getBoolean("popup_preview", true));
        mKeyboardView.clearWindowInfo();
        mIsPasswordInput = false;
    }

    /** @see jp.co.omronsoft.openwnnja.InputViewManager#closing */
    public void closing() {
        if (mKeyboardView != null) {
            mKeyboardView.closing();
        }
        mDisableKeyInput = true;
    }

    /** @see jp.co.omronsoft.openwnnja.InputViewManager#showInputView */
    public void showInputView() {
        if (mKeyboardView != null) {
            mKeyboardView.setVisibility(View.VISIBLE);
        }
    }

    /** @see jp.co.omronsoft.openwnnja.InputViewManager#hideInputView */
    public void hideInputView() {
        mKeyboardView.setVisibility(View.GONE);
    }

    /***********************************************************************
     * onKeyboardActionListener
     ***********************************************************************/

    /** @see jp.co.omronsoft.openwnnja.KeyboardView.OnKeyboardActionListener#onKey */
    public void onKey(int primaryCode, int[] keyCodes) { }

    /** @see jp.co.omronsoft.openwnnja.KeyboardView.OnKeyboardActionListener#onKey */
    public void onKey(int primaryCode, int index) { }

    /** @see jp.co.omronsoft.openwnnja.KeyboardView.OnKeyboardActionListener#swipeRight */
    public void swipeRight() { }

    /** @see jp.co.omronsoft.openwnnja.KeyboardView.OnKeyboardActionListener#swipeLeft */
    public void swipeLeft() { }

    /** @see jp.co.omronsoft.openwnnja.KeyboardView.OnKeyboardActionListener#swipeDown */
    public void swipeDown() { }

    /** @see jp.co.omronsoft.openwnnja.KeyboardView.OnKeyboardActionListener#swipeUp */
    public void swipeUp() { }

    /** @see jp.co.omronsoft.openwnnja.KeyboardView.OnKeyboardActionListener#onRelease */
    public void onRelease(int x) { }

    /** @see jp.co.omronsoft.openwnnja.KeyboardView.OnKeyboardActionListener#onPress */
    public void onPress(int x) { }

    /** @see android.jp.co.omronsoft.openwnnja.KeyboardView.OnKeyboardActionListener#onLongPress */
    public boolean onLongPress(Keyboard.Key key) {
        return false;
    }

    /** @see jp.co.omronsoft.openwnnja.KeyboardView.OnKeyboardActionListener#onText */
    public void onText(CharSequence text) {}

    /**
     * Reset the current keyboard
     */
    public void resetCurrentKeyboard() {
        closing();
        Keyboard keyboard = mCurrentKeyboard;
        mCurrentKeyboard = null;
        changeKeyboard(keyboard);
    }

    /**
     * Set the normal keyboard.
     */
    public void setNormalKeyboard() {
        if (mCurrentKeyboard == null) {
            return;
        }
        mKeyboardView.setKeyboard(mCurrentKeyboard);
        mKeyboardView.setOnKeyboardActionListener(this);
    }
}
