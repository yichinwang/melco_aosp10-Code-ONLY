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

package jp.co.omronsoft.openwnncn;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Vibrator;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.inputmethod.EditorInfo;

import java.util.List;

import jp.co.omronsoft.handwriting.HandwritingView;
import jp.co.omronsoft.openwnncn.KeyboardView.OnKeyboardActionListener;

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

    /** Chinese keyboard [GLOBE] */
    public static final int KEYCODE_GLOBE = -210;

    /* for Chinese keyboard */
    /** Chinese keyboard [SPACE] */
    public static final int KEYCODE_SPACE = -215;
    /** Chinese keyboard [CLOSE] */
    public static final int KEYCODE_CLOSE = -220;
    /** Chinese keyboard [SETTINGS] */
    public static final int KEYCODE_SETTINGS = -221;

    /* for Qwerty keyboard */
    /** Qwerty keyboard [DEL] */
    public static final int KEYCODE_QWERTY_BACKSPACE = -100;
    /** Qwerty keyboard [ENTER] */
    public static final int KEYCODE_QWERTY_ENTER = -101;

    /* SWITCHES */
    public static final int KEYCODE_SWITCH_QWERTY = -110;
    public static final int KEYCODE_SWITCH_SYM_1 = -111;
    public static final int KEYCODE_SWITCH_SYM_2 = -112;

    public static final int KEYCODE_SWITCH_PASSWORD = -113;
    public static final int KEYCODE_SWITCH_EMAIL = -114;
    public static final int KEYCODE_SWITCH_URI = -115;

    public static final int KEYCODE_SWITCH_CN = -120;
    public static final int KEYCODE_SWITCH_EN = -121;
    public static final int KEYCODE_SWITCH_HANDWRITING = -122;

    public static final int KEYCODE_SHIFT = -130;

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
     * Keyboard[language][portrait/landscape][keyboard type][input_type][shift off/on][key-mode][something?]
     */
    protected Keyboard[][][][][][][] mKeyboard;

    /* languages */
    /** Current language */
    protected int mCurrentLanguage;
    public static final int LANG_CN = 1;
    public static final int LANG_EN = 2;

    /* portrait/landscape */
    protected int mOrientation = 0;
    public static final int PORTRAIT  = 0;
    public static final int LANDSCAPE = 1;

    /* keyboard type */
    /** Current keyboard type */
    protected int mCurrentKeyboardType;
    public static final int KEYBOARD_TYPE_QWERTY = 0;
    public static final int KEYBOARD_TYPE_SYM_1 = 1;
    public static final int KEYBOARD_TYPE_SYM_2 = 2;
    public static final int KEYBOARD_TYPE_HANDWRITING = 3;
    public static final int KEYBOARD_TYPE_ABC = 4;

    /* input type */
    /** Current input type */
    protected int mCurrentInputType = INPUT_TYPE_TEXT;
    public static final int INPUT_TYPE_TEXT = 0;
    public static final int INPUT_TYPE_PASSWORD = 1;
    public static final int INPUT_TYPE_EMAIL = 2;
    public static final int INPUT_TYPE_URI = 3;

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

    /* key-modes for Chinese */
    /** Chinese key-mode (Default) */
    public static final int KEYMODE_CN_QWERTY = 0;

    /**
     * Status of the composing text
     * <br>
     * {@code true} if there is no composing text.
     */
    protected boolean mNoInput = true;

    /** Vibratior for key click vibration */
    protected Vibrator mVibrator = null;

    protected HandwritingView mHandwritingView;

    /** Event listener for symbol keyboard */
    private OnKeyboardActionListener mSymbolOnKeyboardAction = new OnKeyboardActionListener() {
        public void onKey(int primaryCode, int[] keyCodes) {
            switch (primaryCode) {
            }
        }
        public void onKey(int primaryCode, int index) { }
        public void onKeyLongPress(final int primaryCode, final int[] keyCodes) { }
        public void onPress(int primaryCode) { }
        public void onText(CharSequence text) { }
        public void onRelease(int primaryCode) { }
    };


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
         *  Keyboard[# of Languages][portrait/landscape][# of keyboard type][inputType]
         *          [shift off/on][max # of key-modes][non-input/input]
         */
        mKeyboard = new Keyboard[3][2][10][4][2][7][2];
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
            Keyboard[] kbd = mKeyboard[mCurrentLanguage][mOrientation][mCurrentKeyboardType][mCurrentInputType][KEYBOARD_SHIFT_OFF][mode];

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
     * @param keyboardType      Keyboard type
     * @return          Keyboard view
     */
    protected Keyboard getTypeChangeKeyboard(int keyboardType) {
        try {
            /* Keyboard always assumes "shift off" state */
            Keyboard[] kbd = mKeyboard[mCurrentLanguage][mOrientation][keyboardType][mCurrentInputType][KEYBOARD_SHIFT_OFF][mCurrentKeyMode];

            if (!mNoInput && kbd[1] != null) {
                return kbd[1];
            }
            return kbd[0];
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Get the keyboard changed the specified keyboard language
     *
     * @param language      Keyboard language
     * @return              Keyboard view
     */
    protected Keyboard getLanguageChangeKeyboard(int language) {
        try {
            Keyboard[] kbd = mKeyboard[language][mOrientation][mCurrentKeyboardType][mCurrentInputType][KEYBOARD_SHIFT_OFF][mCurrentKeyMode];

            if (!mNoInput && kbd[1] != null) {
                return kbd[1];
            }
            return kbd[0];
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Get the keyboard changed the specified keyboard inputType
     *
     * @param inputType      Keyboard inputType
     * @return               Keyboard view
     */
    protected Keyboard getInputTypeChangeKeyboard(int inputType) {
        try {
            Keyboard[] kbd = mKeyboard[mCurrentLanguage][mOrientation][mCurrentKeyboardType][inputType][KEYBOARD_SHIFT_OFF][mCurrentKeyMode];

            if (!mNoInput && kbd[1] != null) {
                return kbd[1];
            }
            return kbd[0];
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Get the keyboard changed the specified keyboard shiftMode
     *
     * @param shiftMode     Keyboard shift on/off (1/0)
     * @return              Keyboard view
     */
    protected Keyboard getShiftChangeKeyboard(int shiftMode) {
        try {
            Keyboard[] kbd = mKeyboard[mCurrentLanguage][mOrientation][mCurrentKeyboardType][mCurrentInputType][shiftMode][mCurrentKeyMode];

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
            Keyboard[] kbd = mKeyboard[mCurrentLanguage][mOrientation][mCurrentKeyboardType][mCurrentInputType][mShiftState][mCurrentKeyMode];

            if (inputed && kbd[1] != null) {
                return kbd[1];
            }
            return kbd[0];
        } catch (Exception ex) {
            return null;
        }
    }

    /**
     * Change the keyboard language.
     *
     * @param language  Language of the keyboard
     * @see jp.co.omronsoft.openwnncn.DefaultSoftKeyboard#LANG_CN
     */
    public void changeKeyboardLanguage(int language) {
        Keyboard kbd = getLanguageChangeKeyboard(language);
        if (kbd != null) {
            mCurrentLanguage = language;
            changeKeyboard(kbd);
        }
    }

    public void switchToAbcJumpKeyboard() {
        // implementation in sub-classes only
    }

    protected void updateEngineMode(){
        // implementation in sub-classes only
    }

    public void updateHandwritingViewVisibility(){
        // implementation in sub-classes only
    }

    /**
     * Change the keyboard type.
     *
     * @param type  Type of the keyboard
     * @see jp.co.omronsoft.openwnncn.DefaultSoftKeyboard#KEYBOARD_TYPE_QWERTY
     */
    public void changeKeyboardType(int type) {
        /* ignore invalid parameter */
        if (type != KEYBOARD_TYPE_QWERTY) {
            return;
        }

        /* change keyboard view */
        Keyboard kbd = getTypeChangeKeyboard(type);
        if (kbd != null) {
            mCurrentKeyboardType = type;
            changeKeyboard(kbd);
        }
    }

    /**
     * Change the keyboard InputType.
     *
     * @param inputType inputType parameter of the keyboard
     */
    public void changeKeyboardInputType(int inputType) {
        Keyboard kbd = getInputTypeChangeKeyboard(inputType);
        if (kbd != null) {
            mCurrentLanguage = inputType;
            changeKeyboard(kbd);
        }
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



    /** @see jp.co.omronsoft.openwnncn.InputViewManager#initView */
    public View initView(OpenWnn parent, int width, int height) {
        mWnn = parent;
        mOrientation =
            (parent.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE)
            ? LANDSCAPE : PORTRAIT;

        /*
         * create keyboards & the view.
         * To re-display the input view when the display mode is changed portrait <-> landscape,
         * create keyboards every time.
         */
        createKeyboards(parent);

        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(parent.getApplicationContext());
        String skin = pref.getString("keyboard_skin", mWnn.getResources().getString(R.string.keyboard_skin_id_default));
        int id = parent.getResources().getIdentifier(skin, "layout", "jp.co.omronsoft.openwnncn");

        mKeyboardView = (KeyboardView) mWnn.getLayoutInflater().inflate(id, null);
        mKeyboardView.setOnKeyboardActionListener(this);
        mCurrentKeyboard = null;

        mMainView = (BaseInputView) parent.getLayoutInflater().inflate(R.layout.keyboard_default_main, null);
        mHandwritingView = (HandwritingView) parent.getLayoutInflater().inflate(R.layout.keyboard_handwriting_view, null);

        if (mKeyboardView != null) {
            mMainView.addView(mKeyboardView);
        }

        return mMainView;
    }

    public int getCurrentKeyboardType() {
        return mCurrentKeyboardType;
    }

    /** @see jp.co.omronsoft.openwnncn.InputViewManager#getCurrentView */
    public View getCurrentView() {
        return mMainView;
    }

    public HandwritingView getHandwritingView() {
        return mHandwritingView;
    }

    /** @see jp.co.omronsoft.openwnncn.InputViewManager#onUpdateState */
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

    /** @see jp.co.omronsoft.openwnncn.InputViewManager#setPreferences */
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
    }

    /** @see jp.co.omronsoft.openwnncn.InputViewManager#closing */
    public void closing() {
        if (mKeyboardView != null) {
            mKeyboardView.closing();
        }
        mDisableKeyInput = true;
    }

    /** @see jp.co.omronsoft.openwnncn.InputViewManager#showInputView */
    public void showInputView() {
        if (mKeyboardView != null) {
            mKeyboardView.setVisibility(View.VISIBLE);
        }
    }

    /** @see jp.co.omronsoft.openwnncn.InputViewManager#hideInputView */
    public void hideInputView() {
        mKeyboardView.setVisibility(View.GONE);
    }

    /***********************************************************************
     * onKeyboardActionListener
     ***********************************************************************/

    /** @see jp.co.omronsoft.openwnncn.KeyboardView.OnKeyboardActionListener#onKey */
    public void onKey(int primaryCode, int[] keyCodes) { }

    /** @see jp.co.omronsoft.openwnncn.KeyboardView.OnKeyboardActionListener#onKey */
    public void onKey(int primaryCode, int index) { }

    /** @see jp.co.omronsoft.openwnncn.KeyboardView.OnKeyboardActionListener#onKeyLongPress(int, int[])  */
    public void onKeyLongPress(final int primaryCode, final int[] keyCodes) { }

    /** @see jp.co.omronsoft.openwnncn.KeyboardView.OnKeyboardActionListener#onRelease */
    public void onRelease(int x) { }

    /** @see jp.co.omronsoft.openwnncn.KeyboardView.OnKeyboardActionListener#onPress */
    public void onPress(int x) { }

    /** @see jp.co.omronsoft.openwnncn.KeyboardView.OnKeyboardActionListener#onText */
    public void onText(CharSequence text) {}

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
