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
import android.os.Handler;
import android.os.Message;
import android.preference.PreferenceManager;
import android.text.Html;
import android.text.InputType;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.method.MetaKeyKeyListener;
import android.text.style.BackgroundColorSpan;
import android.text.style.CharacterStyle;
import android.text.style.ForegroundColorSpan;
import android.text.style.UnderlineSpan;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;

import java.util.ArrayList;
import java.util.Locale;

import java.util.List;

import jp.co.omronsoft.openwnncn.ZHCN.DefaultSoftKeyboardZHCN;
import jp.co.omronsoft.openwnncn.ZHCN.OpenWnnEngineZHCN;
import jp.co.omronsoft.openwnncn.theme.Theme;

import static android.text.Html.FROM_HTML_MODE_LEGACY;
import static android.view.inputmethod.InputConnection.GET_EXTRACTED_TEXT_MONITOR;
import static jp.co.omronsoft.openwnncn.Constants.KEY_CODE_BACK_SPACE;
import static jp.co.omronsoft.openwnncn.Constants.KEY_CODE_EMPTY;
import static jp.co.omronsoft.openwnncn.Constants.KEY_CODE_ENTER;
import static jp.co.omronsoft.openwnncn.Constants.KEY_CODE_SPACE;
import static jp.co.omronsoft.openwnncn.Constants.KEY_CODE_TAB;
import static jp.co.omronsoft.openwnncn.DefaultSoftKeyboard.KEYBOARD_TYPE_HANDWRITING;
import static jp.co.omronsoft.openwnncn.DefaultSoftKeyboard.KEYBOARD_TYPE_SYM_1;
import static jp.co.omronsoft.openwnncn.DefaultSoftKeyboard.KEYBOARD_TYPE_SYM_2;
import static jp.co.omronsoft.openwnncn.DefaultSoftKeyboard.KEYCODE_QWERTY_BACKSPACE;
import static jp.co.omronsoft.openwnncn.DefaultSoftKeyboard.KEYCODE_QWERTY_ENTER;
import static jp.co.omronsoft.openwnncn.DefaultSoftKeyboard.KEYCODE_SWITCH_EMAIL;
import static jp.co.omronsoft.openwnncn.DefaultSoftKeyboard.KEYCODE_SWITCH_PASSWORD;
import static jp.co.omronsoft.openwnncn.DefaultSoftKeyboard.KEYCODE_SWITCH_URI;
import static jp.co.omronsoft.openwnncn.DefaultSoftKeyboard.LANG_EN;
import static jp.co.omronsoft.openwnncn.OpenWnnDictionaryImpl.HANDWRITING_MODE;
import static jp.co.omronsoft.openwnncn.OpenWnnDictionaryImpl.PINYIN_MODE;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.utils.Logger;

/**
 * The OpenWnn Chinese IME class
 *
 * @author Copyright (C) 2009-2011 OMRON SOFTWARE CO., LTD.  All Rights Reserved.
 */
public class OpenWnnZHCN extends OpenWnn {
    /**
     * Mode of the convert engine (Keyboard type is QWERTY).
     * Use with {@code OpenWnn.CHANGE_MODE} event to change ambiguous searching pattern.
     */
    public static final int ENGINE_MODE_OPT_TYPE_QWERTY = 105;

    /**
     * Mode of the convert engine (Keyboard type is HANDWRITING).
     * Use with {@code OpenWnn.CHANGE_MODE} event to change ambiguous searching pattern.
     */
    public static final int ENGINE_MODE_OPT_TYPE_HANDWRITING = 106;

    private static final String TAG = OpenWnnZHCN.class.getSimpleName();

    private static final String PRIVATE_IME_OPTIONS_ABC_JUMP = "abc_jump";

    /** Never move cursor in to the composing text (adapting to IMF's specification change) */
    private static final boolean FIX_CURSOR_TEXT_END = true;

    /** Highlight color style for the converted clause */
    private static final CharacterStyle SPAN_CONVERT_BGCOLOR_HL   = new BackgroundColorSpan(0xFF8888FF);
    /** Highlight color style for the selected string  */
    private static final CharacterStyle SPAN_EXACT_BGCOLOR_HL     = new BackgroundColorSpan(0xFF66CDAA);
    /** Highlight color style for the composing text */
    private static final CharacterStyle SPAN_REMAIN_BGCOLOR_HL    = new BackgroundColorSpan(0xFFF0FFFF);
    /** Highlight text color */
    private static final CharacterStyle SPAN_TEXTCOLOR  = new ForegroundColorSpan(0xFF000000);
    /** Underline style for the composing text */
    private static final CharacterStyle SPAN_UNDERLINE            = new UnderlineSpan();

    /** IME's status for {@code mStatus} input/no candidates). */
    private static final int STATUS_INIT            = 0x0000;
    /** IME's status for {@code mStatus}(input characters). */
    private static final int STATUS_INPUT           = 0x0001;
    /** IME's status for {@code mStatus}(input functional keys). */
    private static final int STATUS_INPUT_EDIT      = 0x0003;
    /** IME's status for {@code mStatus}(all candidates are displayed). */
    private static final int STATUS_CANDIDATE_FULL  = 0x0010;

    /** Maximum length of input string */
    private static final int LIMIT_INPUT_NUMBER = 30;

    /** Message for {@code mHandler} (execute prediction) */
    private static final int MSG_PREDICTION = 0;

    /** Message for {@code mHandler} (execute tutorial) */
    private static final int MSG_START_TUTORIAL = 1;

    /** Message for {@code mHandler} (close) */
    private static final int MSG_CLOSE = 2;

    /** Delay time(msec.) to start prediction after key input when the candidates view is not shown. */
    private static final int PREDICTION_DELAY_MS_1ST = 200;

    /** Delay time(msec.) to start prediction after key input when the candidates view is shown. */
    private static final int PREDICTION_DELAY_MS_SHOWING_CANDIDATE = 200;

    private SystemSettingsManager mSystemSettingsManager;

    /** Convert engine's state */
    private class EngineState {
        /** Definition for {@code EngineState.*} (invalid) */
        public static final int INVALID = -1;

        /** Definition for {@code EngineState.dictionarySet} (Chinese) */
        public static final int DICTIONARYSET_CN = 0;

        /** Definition for {@code EngineState.convertType} (prediction/no conversion) */
        public static final int CONVERT_TYPE_NONE = 0;

        /** Definition for {@code EngineState.temporaryMode} (change back to the normal dictionary) */
        public static final int TEMPORARY_DICTIONARY_MODE_NONE = 0;

        /** Definition for {@code EngineState.keyboard} (QWERTY) */
        public static final int KEYBOARD_QWERTY = 1;

        /** Definition for {@code EngineState.keyboard} (HANDWRITING) */
        public static final int KEYBOARD_HANDWRITING = 2;

        /** Set of dictionaries */
        public int dictionarySet = INVALID;

        /** Type of conversion */
        public int convertType = INVALID;

        /** Temporary mode */
        public int temporaryMode = INVALID;

        /** Preference dictionary setting */
        public int preferenceDictionary = INVALID;

        /** keyboard */
        public int keyboard = INVALID;

        /**
         * Returns whether current type of conversion is no conversion.
         *
         * @return {@code true} if no conversion is executed currently.
         */
        public boolean isConvertState() {
            return convertType != CONVERT_TYPE_NONE;
        }
    }

    /** IME's status */
    protected int mStatus = STATUS_INIT;

    /** Whether exact match searching or not */
    protected boolean mExactMatchMode = false;

    /** Spannable string builder for displaying the composing text */
    protected SpannableStringBuilder mDisplayText;

    /** Instance of this service */
    private static OpenWnnZHCN mSelf = null;

    /** Backup for switching the converter */
    private WnnEngine mConverterBack;

    /** OpenWnn conversion engine for Chinese */
    private OpenWnnEngineZHCN mConverterZHCN;

    /** Conversion Engine's state */
    private EngineState mEngineState = new EngineState();

    /** Whether learning function is active of not. */
    private boolean mEnableLearning = true;

    /** Whether prediction is active or not. */
    private boolean mEnablePrediction = true;

    /** Whether using the converter */
    private boolean mEnableConverter = true;

    /** Whether dismissing the keyboard when the enter key is pressed */
    private boolean mEnableAutoHideKeyboard = true;

    /** Target layer of the {@link ComposingText} */
    private int mTargetLayer = 1;

    /** Current normal dictionary set */
    private int mPrevDictionarySet = OpenWnnEngineZHCN.DIC_LANG_INIT;

    /** Cursor position in the composing text */
    private int mComposingStartCursor = 0;

    /** Cursor position before committing text */
    private int mCommitStartCursor = 0;

    /** Previous committed text */
    private StringBuffer mPrevCommitText = null;

    /** Call count of {@code commitText} */
    private int mPrevCommitCount = 0;

    /** Whether there is a continued predicted candidate */
    private boolean mHasContinuedPrediction = false;

    /** Whether text selection has started */
    private boolean mHasStartedTextSelection = true;

    private ExtractedTextRequest mDefaultExtractedTextRequest;

    // Undetermined character(s)
    private String mHandwritingComposingText = "";

    /** {@code Handler} for drawing candidates/displaying tutorial */
    Handler mHandler = new Handler() {
            @Override
                public void handleMessage(Message msg) {
                switch (msg.what) {
                case MSG_PREDICTION:
                    updatePrediction();
                    break;
                case MSG_CLOSE:
                    if (mConverterZHCN != null) mConverterZHCN.close();
                    break;
                }
            }
        };

    /**
     * Constructor
     */
    public OpenWnnZHCN() {
        super();
        mSelf = this;
        mComposingText = new ComposingText();
        mCandidatesViewManager = new TextCandidatesViewManager(-1);
        mInputViewManager  = new DefaultSoftKeyboardZHCN();

        if (OpenWnn.getCurrentIme() != null) {
            if (mConverter == null || mConverterZHCN == null) {
                mConverter = mConverterZHCN = new OpenWnnEngineZHCN();
            }
        }
        mDisplayText = new SpannableStringBuilder();
        mAutoHideMode = false;

        mPrevCommitText = new StringBuffer();
    }

    /**
     * Constructor
     *
     * @param context       The context
     */
    public OpenWnnZHCN(Context context) {
        this();
        attachBaseContext(context);
    }

    /** @see jp.co.omronsoft.openwnncn.OpenWnn#onCreate */
    @Override public void onCreate() {
        GLog.initLogdog(Logger.MEAA_OPENWNN_IME_FUNCTION_ID);
        super.onCreate();
        Theme.getInstance().updateResources(this);
        mSystemSettingsManager = SystemSettingsManager.getInstance(getApplicationContext());

        if (mConverter == null || mConverterZHCN == null) {
            mConverter = mConverterZHCN = new OpenWnnEngineZHCN();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        SystemSettingsManager.destroy();
    }

    @Override
    public void onWindowShown() {
        super.onWindowShown();
    }

    @Override public void onConfigurationChanged(final Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        Theme.getInstance().updateResources(this);
    }

    /** @see jp.co.omronsoft.openwnncn.OpenWnn#onCreateInputView */
    @Override public View onCreateInputView() {
        return super.onCreateInputView();
    }

    /** @see jp.co.omronsoft.openwnncn.OpenWnn#onStartInputView */
    @Override public void onStartInputView(EditorInfo attribute, boolean restarting) {
        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        if (restarting) {
            super.onStartInputView(attribute, restarting);
        } else {
            EngineState state = new EngineState();
            state.temporaryMode = EngineState.TEMPORARY_DICTIONARY_MODE_NONE;
            updateEngineState(state);

            mPrevCommitCount = 0;
            clearCommitInfo();

            super.onStartInputView(attribute, restarting);

            mTextCandidatesViewManager.setPreferences(pref);

            mCandidatesViewManager.clearCandidates();
            mStatus = STATUS_INIT;
            mExactMatchMode = false;

            int inputType = attribute.inputType;
            if (inputType == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)
                    || inputType == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD)
                    || inputType == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)
                    || inputType == (InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD)) {
                int[] keyCodes = {KEYCODE_SWITCH_PASSWORD};
                mInputViewManager.onKey(KEYCODE_SWITCH_PASSWORD, keyCodes);
            } else if (inputType == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS)
                    || inputType == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS)) {
                int[] keyCodes = {KEYCODE_SWITCH_EMAIL};
                mInputViewManager.onKey(KEYCODE_SWITCH_EMAIL, keyCodes);
            } else if (inputType == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI)) {
                int[] keyCodes = {KEYCODE_SWITCH_URI};
                mInputViewManager.onKey(KEYCODE_SWITCH_URI, keyCodes);
            }

            if (attribute.privateImeOptions != null
                    && attribute.privateImeOptions.equals(PRIVATE_IME_OPTIONS_ABC_JUMP)) {
                mInputViewManager.switchToAbcJumpKeyboard();
            }
        }

        /* initialize the engine's state */
        fitInputType(attribute);

        mTextCandidates1LineViewManager.setAutoHide(true);

        if (isEnableL2Converter()) {
            breakSequence();
        }

        subscribeTextUpdates();
        mInputViewManager.updateHandwritingViewVisibility();
    }

    /** @see jp.co.omronsoft.openwnncn.OpenWnn#hideWindow */
    @Override public void hideWindow() {
        GLog.d(TAG, "hideWindow: ");

        mCandidatesViewManager.setCandidateMsgRemove();

        BaseInputView baseInputView = ((BaseInputView)((DefaultSoftKeyboard) mInputViewManager).getCurrentView());
        if (baseInputView != null) {
            baseInputView.closeDialog();
        }
        mComposingText.clear();
        mInputViewManager.onUpdateState(this);
        clearCommitInfo();
        mHandler.removeMessages(MSG_START_TUTORIAL);
        mInputViewManager.closing();

        super.hideWindow();
    }

    /** @see jp.co.omronsoft.openwnncn.OpenWnn#onUpdateSelection */
    @Override public void onUpdateSelection(int oldSelStart, int oldSelEnd, int newSelStart, int newSelEnd, int candidatesStart, int candidatesEnd) {
        String logString = String.format(Locale.US, "onUpdateSelection(%d, %d, %d, %d, %d, %d)",
                oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd);
        GLog.d(TAG, logString);

        mComposingStartCursor = (candidatesStart < 0) ? newSelEnd : candidatesStart;

        boolean prevSelection = mHasStartedTextSelection;
        if (newSelStart != newSelEnd) {
            clearCommitInfo();
            mHasStartedTextSelection = true;
        } else {
            mHasStartedTextSelection = false;
        }

        if (mHasContinuedPrediction) {
            mHasContinuedPrediction = false;
            if (0 < mPrevCommitCount) {
                mPrevCommitCount--;
            }
            return;
        }

        /* When the inside of the text input box is touched, the input cursor is moved. */
        if (newSelEnd != candidatesEnd) {
            if ((mInputConnection != null) && (mComposingText.size(ComposingText.LAYER1) != 0)) {
                mInputConnection.finishComposingText();
                mComposingText.clear();
                updateViewStatusForPrediction(true, true);
            }
        }

        boolean isNotComposing = ((candidatesStart < 0) && (candidatesEnd < 0));
        if ((mComposingText.size(ComposingText.LAYER1) != 0)
            && !isNotComposing) {
            updateViewStatus(mTargetLayer, false, true);
        } else {
            if (0 < mPrevCommitCount) {
                mPrevCommitCount--;
            } else {
                int commitEnd = mCommitStartCursor + mPrevCommitText.length();
                if ((((newSelEnd < oldSelEnd) || (commitEnd < newSelEnd)) && clearCommitInfo())
                    || isNotComposing) {
                    if (isEnableL2Converter()) {
                        breakSequence();
                    }

                    if (mInputConnection != null) {
                        if (isNotComposing && (mComposingText.size(ComposingText.LAYER1) != 0)) {
                            mInputConnection.finishComposingText();
                        }
                    }
                    if ((prevSelection != mHasStartedTextSelection) || !mHasStartedTextSelection) {
                        initializeScreen();
                    }
                }
            }
        }
    }

    /** @see jp.co.omronsoft.openwnncn.OpenWnn#onEvent */
    @Override synchronized public boolean onEvent(OpenWnnEvent ev) {

        EngineState state;

        /* handling events which are valid when InputConnection is not active. */
        switch (ev.code) {

        case OpenWnnEvent.KEYUP:
            return true;

        case OpenWnnEvent.KEYLONGPRESS:
            return false;

        case OpenWnnEvent.INITIALIZE_LEARNING_DICTIONARY:
            return true;

        case OpenWnnEvent.CHANGE_MODE:
            changeEngineMode(ev.mode);
            initializeScreen();
            return true;

        case OpenWnnEvent.UPDATE_CANDIDATE:
            updateViewStatus(mTargetLayer, true, true);
            return true;

        case OpenWnnEvent.CHANGE_INPUT_VIEW:
            setInputView(onCreateInputView());
            return true;

        case OpenWnnEvent.CANDIDATE_VIEW_TOUCH:
            boolean ret;
            ret = ((TextCandidatesViewManager)mCandidatesViewManager).onTouchSync();
            return ret;

        case OpenWnnEvent.TOUCH_OTHER_KEY:
            mStatus |= STATUS_INPUT_EDIT;
            return true;

        case OpenWnnEvent.CANDIDATE_VIEW_SCROLL_UP:
            if (mCandidatesViewManager instanceof TextCandidatesViewManager) {
                ((TextCandidatesViewManager) mCandidatesViewManager).setScrollUp();
            }
            return true;

        case OpenWnnEvent.CANDIDATE_VIEW_SCROLL_DOWN:
            if (mCandidatesViewManager instanceof TextCandidatesViewManager) {
                ((TextCandidatesViewManager) mCandidatesViewManager).setScrollDown();
            }
            return true;

        case OpenWnnEvent.CANDIDATE_VIEW_SCROLL_FULL_UP:
            if (mCandidatesViewManager instanceof TextCandidatesViewManager) {
                ((TextCandidatesViewManager) mCandidatesViewManager).setScrollFullUp();
            }
            return true;

        case OpenWnnEvent.CANDIDATE_VIEW_SCROLL_FULL_DOWN:
            if (mCandidatesViewManager instanceof TextCandidatesViewManager) {
                ((TextCandidatesViewManager) mCandidatesViewManager).setScrollFullDown();
            }
            return true;

        case OpenWnnEvent.FOCUS_CANDIDATE_START:
            return true;

        case OpenWnnEvent.FOCUS_CANDIDATE_END:
            mInputViewManager.onUpdateState(this);
            return true;

        default:
            break;
        }

        KeyEvent keyEvent = ev.keyEvent;
        int keyCode = 0;
        if (keyEvent != null) {
            keyCode = keyEvent.getKeyCode();
        }

        if (mDirectInputMode) {
            if (mInputConnection != null) {
                switch (ev.code) {
                case OpenWnnEvent.INPUT_SOFT_KEY:
                    if (keyCode == KeyEvent.KEYCODE_ENTER) {
                        sendKeyChar('\n');
                    } else {
                        mInputConnection.sendKeyEvent(keyEvent);
                        mInputConnection.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP,
                                                                   keyEvent.getKeyCode()));
                    }
                    break;
                case OpenWnnEvent.INPUT_CHAR:
                    sendKeyChar(ev.chars[0]);
                    break;
                default:
                    break;
                }
            }
            /* return if InputConnection is not active */
            return false;
        }

        if (keyCode == KeyEvent.KEYCODE_SPACE) {
            clearHandwritingView();
        }

        if (!((ev.code == OpenWnnEvent.COMMIT_COMPOSING_TEXT)
              || ((keyEvent != null) && ((keyCode == KeyEvent.KEYCODE_SHIFT_LEFT)
                      || (keyCode == KeyEvent.KEYCODE_SHIFT_RIGHT)
                      || (keyCode == KeyEvent.KEYCODE_ALT_LEFT)
                      || (keyCode == KeyEvent.KEYCODE_ALT_RIGHT)
                      || (keyEvent.isAltPressed() && (keyCode == KeyEvent.KEYCODE_SPACE)))))) {

            clearCommitInfo();
        }

        /* change back the dictionary if necessary */
        if (!((ev.code == OpenWnnEvent.SELECT_CANDIDATE)
              || (ev.code == OpenWnnEvent.LIST_CANDIDATES_NORMAL)
              || (ev.code == OpenWnnEvent.LIST_CANDIDATES_FULL)
              || ((keyEvent != null)
                  && ((keyCode == KeyEvent.KEYCODE_SHIFT_LEFT)
                      ||(keyCode == KeyEvent.KEYCODE_SHIFT_RIGHT)
                      ||(keyCode == KeyEvent.KEYCODE_ALT_LEFT)
                      ||(keyCode == KeyEvent.KEYCODE_ALT_RIGHT)
                      ||(keyCode == KeyEvent.KEYCODE_BACK && mCandidatesViewManager.getViewType() == CandidatesViewManager.VIEW_TYPE_FULL)
                      ||(keyEvent.isAltPressed() && (keyCode == KeyEvent.KEYCODE_SPACE)))))) {

            state = new EngineState();
            state.temporaryMode = EngineState.TEMPORARY_DICTIONARY_MODE_NONE;
            updateEngineState(state);
        }

        if (ev.code == OpenWnnEvent.LIST_CANDIDATES_FULL) {
            mStatus |= STATUS_CANDIDATE_FULL;
            mCandidatesViewManager.setViewType(CandidatesViewManager.VIEW_TYPE_FULL);
            mInputViewManager.hideInputView();
            return true;
        } else if (ev.code == OpenWnnEvent.LIST_CANDIDATES_NORMAL) {
            mStatus &= ~STATUS_CANDIDATE_FULL;
            mCandidatesViewManager.setViewType(CandidatesViewManager.VIEW_TYPE_NORMAL);
            mInputViewManager.showInputView();
            return true;
        }

        boolean ret = false;
        switch (ev.code) {
        case OpenWnnEvent.INPUT_CHAR:
            int keyboardType = mInputViewManager.mCurrentKeyboardType;
            int keyboardLanguage = mInputViewManager.mCurrentLanguage;
            if (keyboardLanguage == LANG_EN
                    || keyboardType == KEYBOARD_TYPE_SYM_1
                    || keyboardType == KEYBOARD_TYPE_SYM_2) {
                /* direct input (= full-width alphabet/number input) */
                commitText(false);
                String str = Html.fromHtml(new String(ev.chars), FROM_HTML_MODE_LEGACY).toString();
                commitText(str);
                mCandidatesViewManager.clearCandidates();
            } else if (!isEnableL2Converter()) {
                processSoftKeyboardCodeWithoutConversion(ev.chars);
            } else {
                processSoftKeyboardCode(ev.chars);
            }
            ret = true;
            break;

        case OpenWnnEvent.TOGGLE_CHAR:
            processSoftKeyboardToggleChar(ev.toggleTable);
            ret = true;
            break;

        case OpenWnnEvent.REPLACE_CHAR:
            int cursor = mComposingText.getCursor(ComposingText.LAYER1);
            if ((cursor > 0)
                && !(mEngineState.isConvertState())) {

                String search = mComposingText.getStrSegment(ComposingText.LAYER1, cursor - 1).string;
                String c = (String)ev.replaceTable.get(search);
                if (c != null) {
                    mComposingText.delete(1, false);
                    appendStrSegment(new StrSegment(c));
                    updateViewStatusForPrediction(true, true);
                    ret = true;
                    mStatus = STATUS_INPUT_EDIT;
                    break;
                }
            }
            break;

        case OpenWnnEvent.INPUT_KEY:
            /* handle other key event */
            ret = processKeyEvent(keyEvent);
            break;

        case OpenWnnEvent.INPUT_SOFT_KEY:
            ret = processKeyEvent(keyEvent);
            if (!ret) {
                int code = keyEvent.getKeyCode();
                if (code == KeyEvent.KEYCODE_ENTER) {
                    sendKeyChar('\n');
                } else {
                    mInputConnection.sendKeyEvent(keyEvent);
                    mInputConnection.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, code));
                }
                ret = true;
            }
            break;

        case OpenWnnEvent.SELECT_CANDIDATE:
            initCommitInfoForWatchCursor();

            mStatus = commitText(ev.word);
            checkCommitInfo();
            clearHandwritingView();

            break;

        case OpenWnnEvent.COMMIT_COMPOSING_TEXT:
            commitAllText();
            break;
        }

        return ret;
    }

    /** @see jp.co.omronsoft.openwnncn.OpenWnn#onEvaluateFullscreenMode */
    @Override public boolean onEvaluateFullscreenMode() {
        /* never use full-screen mode */
        return false;
    }

    /** @see jp.co.omronsoft.openwnncn.OpenWnn#onEvaluateInputViewShown */
    @Override public boolean onEvaluateInputViewShown() {
        return true;
    }

    /**
     * Get the instance of this service.
     * <br>
     * Before using this method, the constructor of this service must be invoked.
     *
     * @return      The instance of this service
     */
    public static OpenWnnZHCN getInstance() {
        return mSelf;
    }

    /**
     * Create a {@link StrSegment} from a character code.
     * <br>
     * @param charCode           A character code
     * @return                  {@link StrSegment} created; {@code null} if an error occurs.
     */
    private StrSegment createStrSegment(int charCode) {
        if (charCode == 0) {
            return null;
        }
        return new StrSegment(Character.toChars(charCode));
    }

    /**
     * Key event handler.
     *
     * @param ev        A key event
     * @return  {@code true} if the event is handled in this method.
     */
    private boolean processKeyEvent(KeyEvent ev) {
        int key = ev.getKeyCode();

        /* keys which produce a glyph */
        if (ev.isPrintingKey()) {
            if (!ev.isNumLockOn()) {
                return false;
            }
            if (ev.isCtrlPressed()){
                if (key == KeyEvent.KEYCODE_A || key == KeyEvent.KEYCODE_F || key == KeyEvent.KEYCODE_C ||
                    key == KeyEvent.KEYCODE_V || key == KeyEvent.KEYCODE_X || key == KeyEvent.KEYCODE_Z) {
                    if (mComposingText.size(ComposingText.LAYER1) < 1) {
                        return false;
                    } else {
                        return true;
                    }
                }
            }

            commitConvertingText();

            EditorInfo edit = getCurrentInputEditorInfo();
            StrSegment str;

            /* get the key character */
            if ((key >= KeyEvent.KEYCODE_A && key <= KeyEvent.KEYCODE_Z)) {
                /* handling auto caps for a alphabet character */
                str = createStrSegment(ev.getUnicodeChar(MetaKeyKeyListener.META_SHIFT_ON));
            } else {
                str = createStrSegment(ev.getUnicodeChar());
            }

            if (str == null) {
                return true;
            }

            /* append the character to the composing text if the character is not TAB */
            if (str.string.charAt(0) != '\u0009') {
                return true;
            } else {
                commitText(true);
                commitText(str.string);
                initializeScreen();
                return true;
            }

        } else if (key == KeyEvent.KEYCODE_SPACE) {
            ExtractedText inputText = getCurrentInputConnection()
                    .getExtractedText(mDefaultExtractedTextRequest, 0);

            WnnWord firstCandidate = ((TextCandidates1LineViewManager) mCandidatesViewManager).getWnnWord(0);
            if (firstCandidate != null) {
                commitText(firstCandidate);
            } else {
                //commit SPACE to InputConnection
                commitTextThroughInputConnection(" ");
            }
            return true;
        }

        /* Functional key */
        if (mComposingText.size(ComposingText.LAYER1) > 0) {
            switch (key) {
            case KeyEvent.KEYCODE_DEL:
                boolean isHandwriting = mInputViewManager.getCurrentKeyboardType() == KEYBOARD_TYPE_HANDWRITING;
                if (isHandwriting) {
                    handwritingBackspace();
                }

                mStatus = STATUS_INPUT_EDIT;
                if (mEngineState.isConvertState()) {
                    mComposingText.setCursor(ComposingText.LAYER1,
                                             mComposingText.toString(ComposingText.LAYER1).length());
                    mExactMatchMode = false;
                } else {
                    if ((mComposingText.size(ComposingText.LAYER1) == 1 && !isHandwriting)
                        && mComposingText.getCursor(ComposingText.LAYER1) != 0) {
                        initializeScreen();
                    } else {
                        mComposingText.delete(ComposingText.LAYER1, false);
                    }
                }

                updateViewStatusForPrediction(!isHandwriting, !isHandwriting);
                return true;

            case KeyEvent.KEYCODE_BACK:
                if (mCandidatesViewManager.getViewType() == CandidatesViewManager.VIEW_TYPE_FULL) {
                    mStatus &= ~STATUS_CANDIDATE_FULL;
                    mCandidatesViewManager.setViewType(CandidatesViewManager.VIEW_TYPE_NORMAL);
                    mInputViewManager.showInputView();
                } else {
                    if (!mEngineState.isConvertState()) {
                        initializeScreen();
                        if (mConverter != null) {
                            mConverter.init();
                        }
                    } else {
                        mCandidatesViewManager.clearCandidates();
                        mStatus = STATUS_INPUT_EDIT;
                        mExactMatchMode = false;
                        mComposingText.setCursor(ComposingText.LAYER1,
                                                 mComposingText.toString(ComposingText.LAYER1).length());
                        updateViewStatusForPrediction(true, true);
                    }
                }
                return true;

            case KeyEvent.KEYCODE_DPAD_LEFT:
                if (!isEnableL2Converter()) {
                    commitText(false);
                    return false;
                } else {
                    processLeftKeyEvent();
                    return true;
                }

            case KeyEvent.KEYCODE_DPAD_RIGHT:
                if (isEnableL2Converter()) {
                    processRightKeyEvent();
                }
                return true;

            case KeyEvent.KEYCODE_DPAD_DOWN:
                processDownKeyEvent();
                return true;

            case KeyEvent.KEYCODE_DPAD_UP:
                updateViewStatusForPrediction(true, true);
                return true;

            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
                if (mInputViewManager.getCurrentKeyboardType() == KEYBOARD_TYPE_HANDWRITING) {
                    clearHandwritingView();
                }
                if (mCandidatesViewManager.isFocusCandidate()) {
                    mCandidatesViewManager.selectFocusCandidate();
                    return true;
                }

                int cursor = mComposingText.getCursor(ComposingText.LAYER1);
                if (cursor < 1) {
                    return true;
                }

                initCommitInfoForWatchCursor();
                mStatus = commitText(false);
                mCandidatesViewManager.clearCandidates();
                checkCommitInfo();

                if (mEnableAutoHideKeyboard) {
                    mInputViewManager.closing();
                    requestHideSelf(0);
                }
                return true;

            case KeyEvent.KEYCODE_CALL:
            case KeyEvent.KEYCODE_VOLUME_DOWN:
            case KeyEvent.KEYCODE_VOLUME_UP:
                return false;

            default:
                return !isThroughKeyCode(key);
            }
        } else {
            /* if there is no composing string. */
            if (mCandidatesViewManager.getCurrentView().isShown()) {
                /* displaying relational prediction candidates */
                switch (key) {
                case KeyEvent.KEYCODE_DEL:
                    if (mInputViewManager.getCurrentKeyboardType() == KEYBOARD_TYPE_HANDWRITING) {
                        handwritingBackspace();
                        return true;
                    } else {
                        return false;
                    }
                case KeyEvent.KEYCODE_DPAD_LEFT:
                    if (mCandidatesViewManager.isFocusCandidate()) {
                        mCandidatesViewManager.processMoveKeyEvent(KeyEvent.KEYCODE_DPAD_LEFT);
                        return true;
                    }
                    if (isEnableL2Converter()) {
                        /* initialize the converter */
                        mConverter.init();
                    }
                    mStatus = STATUS_INPUT_EDIT;
                    updateViewStatusForPrediction(true, true);
                    return false;

                case KeyEvent.KEYCODE_DPAD_RIGHT:
                    if (mCandidatesViewManager.isFocusCandidate()) {
                        mCandidatesViewManager.processMoveKeyEvent(KeyEvent.KEYCODE_DPAD_RIGHT);
                        return true;
                    }
                    if (isEnableL2Converter()) {
                        /* initialize the converter */
                        mConverter.init();
                    }
                    mStatus = STATUS_INPUT_EDIT;
                    updateViewStatusForPrediction(true, true);
                    return false;

                case KeyEvent.KEYCODE_DPAD_DOWN:
                    processDownKeyEvent();
                    return true;

                case KeyEvent.KEYCODE_DPAD_UP:
                    if (mCandidatesViewManager.isFocusCandidate()) {
                        processUpKeyEvent();
                        return true;
                    }
                    break;

                case KeyEvent.KEYCODE_DPAD_CENTER:
                case KeyEvent.KEYCODE_ENTER:
                case KeyEvent.KEYCODE_NUMPAD_ENTER:
                    if (mInputViewManager.getCurrentKeyboardType() == KEYBOARD_TYPE_HANDWRITING) {
                        handwritingEnter();
                        return true;
                    } else {
                        if (mCandidatesViewManager.isFocusCandidate()) {
                            mCandidatesViewManager.selectFocusCandidate();
                            return true;
                        }
                    }

                    break;

                case KeyEvent.KEYCODE_BACK:
                    /*
                     * If 'BACK' key is pressed when the SW-keyboard is shown
                     * and the candidates view is not shown, dismiss the SW-keyboard.
                     */
                    if (isInputViewShown()) {
                        mInputViewManager.closing();
                        requestHideSelf(0);
                        return true;
                    }
                    break;

                default:
                    return processKeyEventNoInputCandidateShown(ev);
                }
            } else {
                switch (key) {
                case KeyEvent.KEYCODE_BACK:
                    /*
                     * If 'BACK' key is pressed when the SW-keyboard is shown
                     * and the candidates view is not shown, dismiss the SW-keyboard.
                     */
                    if (isInputViewShown()) {
                        mInputViewManager.closing();
                        requestHideSelf(0);
                        return true;
                    }
                    break;
                default:
                    break;
                }
            }
        }

        return false;
    }

    /** Thread for updating the candidates view */
    private void updatePrediction() {
        int candidates = 0;
        int cursor = mComposingText.getCursor(ComposingText.LAYER1);

        if (isEnableL2Converter()) {
            if (mExactMatchMode) {
                /* exact matching */
                candidates = mConverter.predict(mComposingText, 0, cursor);
            } else {
                /* normal prediction */
                candidates = mConverter.predict(mComposingText, 0, -1);
            }
        }

        /* update the candidates view */
        if (candidates > 0) {
            mHasContinuedPrediction = (mComposingText.size(ComposingText.LAYER1) == 0);
            mCandidatesViewManager.displayCandidates(mConverter);
        } else {
            mCandidatesViewManager.clearCandidates();
        }
    }

    /**
     * Handle a left key event.
     */
    private void processLeftKeyEvent() {
        if (mCandidatesViewManager.isFocusCandidate()) {
            mCandidatesViewManager.processMoveKeyEvent(KeyEvent.KEYCODE_DPAD_LEFT);
            return;
        }

        if (mEngineState.isConvertState()) {
            if (1 < mComposingText.getCursor(ComposingText.LAYER1)) {
                mComposingText.moveCursor(ComposingText.LAYER1, -1);
            }
        } else if (mExactMatchMode) {
            mComposingText.moveCursor(ComposingText.LAYER1, -1);
        } else {
            mExactMatchMode = true;
        }

        mStatus = STATUS_INPUT_EDIT;
        updateViewStatus(mTargetLayer, true, true);
    }

    /**
     * Handle a right key event.
     */
    private void processRightKeyEvent() {
        if (mCandidatesViewManager.isFocusCandidate()) {
            mCandidatesViewManager.processMoveKeyEvent(KeyEvent.KEYCODE_DPAD_RIGHT);
            return;
        }

        int layer = mTargetLayer;
        ComposingText composingText = mComposingText;
        if (mExactMatchMode || (mEngineState.isConvertState())) {
            int textSize = composingText.size(ComposingText.LAYER1);
            if (composingText.getCursor(ComposingText.LAYER1) == textSize) {
                mExactMatchMode = false;
                layer = ComposingText.LAYER1; /* convert -> prediction */
                EngineState state = new EngineState();
                state.convertType = EngineState.CONVERT_TYPE_NONE;
                updateEngineState(state);
            } else {
                composingText.moveCursor(ComposingText.LAYER1, 1);
            }
        } else {
            if (composingText.getCursor(ComposingText.LAYER1)
                    < composingText.size(ComposingText.LAYER1)) {
                composingText.moveCursor(ComposingText.LAYER1, 1);
            }
        }

        mStatus = STATUS_INPUT_EDIT;

        updateViewStatus(layer, true, true);
    }

    /**
     * Handle a down key event.
     */
    private void processDownKeyEvent() {
        mCandidatesViewManager.processMoveKeyEvent(KeyEvent.KEYCODE_DPAD_DOWN);
    }

    /**
     * Handle a up key event.
     */
    private void processUpKeyEvent() {
        mCandidatesViewManager.processMoveKeyEvent(KeyEvent.KEYCODE_DPAD_UP);
    }

    /**
     * Handle a key event which is not right or left key when the
     * composing text is empty and some candidates are shown.
     *
     * @param ev        A key event
     * @return          {@code true} if this consumes the event; {@code false} if not.
     */
    boolean processKeyEventNoInputCandidateShown(KeyEvent ev) {
        boolean ret = true;
        int key = ev.getKeyCode();

        switch (key) {
        case KeyEvent.KEYCODE_DEL:
            ret = true;
            break;
        case KeyEvent.KEYCODE_ENTER:
        case KeyEvent.KEYCODE_NUMPAD_ENTER:
        case KeyEvent.KEYCODE_DPAD_UP:
        case KeyEvent.KEYCODE_DPAD_DOWN:
        case KeyEvent.KEYCODE_MENU:
            ret = false;
            break;

        case KeyEvent.KEYCODE_CALL:
        case KeyEvent.KEYCODE_VOLUME_DOWN:
        case KeyEvent.KEYCODE_VOLUME_UP:
            return false;

        case KeyEvent.KEYCODE_DPAD_CENTER:
            ret = true;
            break;

        case KeyEvent.KEYCODE_BACK:
            if (mCandidatesViewManager.getViewType() == CandidatesViewManager.VIEW_TYPE_FULL) {
                mStatus &= ~STATUS_CANDIDATE_FULL;
                mCandidatesViewManager.setViewType(CandidatesViewManager.VIEW_TYPE_NORMAL);
                mInputViewManager.showInputView();
                return true;
            } else {
                ret = true;
            }
            break;

        default:
            return !isThroughKeyCode(key);
        }

        if (mConverter != null) {
            /* initialize the converter */
            mConverter.init();
        }
        updateViewStatusForPrediction(true, true);
        return ret;
    }

    /**
     * Update views and the display of the composing text for predict mode.
     *
     * @param updateCandidates  {@code true} to update the candidates view
     * @param updateEmptyText   {@code false} to update the composing text if it is not empty; {@code true} to update always.
     */
    private void updateViewStatusForPrediction(boolean updateCandidates, boolean updateEmptyText) {
        EngineState state = new EngineState();
        state.convertType = EngineState.CONVERT_TYPE_NONE;
        updateEngineState(state);

        updateViewStatus(ComposingText.LAYER1, updateCandidates, updateEmptyText);
    }

    /**
     * Update views and the display of the composing text.
     *
     * @param layer                      Display layer of the composing text
     * @param updateCandidates  {@code true} to update the candidates view
     * @param updateEmptyText   {@code false} to update the composing text if it is not empty; {@code true} to update always.
     */
    private void updateViewStatus(int layer, boolean updateCandidates, boolean updateEmptyText) {
        mTargetLayer = layer;

        if (updateCandidates) {
            updateCandidateView();
        }
        /* notice to the input view */
        mInputViewManager.onUpdateState(this);

        /* set the text for displaying as the composing text */
        mDisplayText.clear();
        mDisplayText.insert(0, mComposingText.toString(layer));

        /* add decoration to the text */
        int cursor = mComposingText.getCursor(layer);
        if ((mInputConnection != null) && (mDisplayText.length() != 0 || updateEmptyText)) {
            if (cursor != 0) {
                int highlightEnd = 0;

                if (mExactMatchMode) {
                    mDisplayText.setSpan(SPAN_EXACT_BGCOLOR_HL, 0, cursor,
                                         Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    highlightEnd = cursor;

                } else if (layer == ComposingText.LAYER2) {
                    highlightEnd = mComposingText.toString(layer, 0, 0).length();

                    /* highlights the first segment */
                    mDisplayText.setSpan(SPAN_CONVERT_BGCOLOR_HL, 0,
                                         highlightEnd,
                                         Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }

                if (FIX_CURSOR_TEXT_END && (highlightEnd != 0)) {
                    /* highlights remaining text */
                    mDisplayText.setSpan(SPAN_REMAIN_BGCOLOR_HL, highlightEnd,
                                         mComposingText.toString(layer).length(),
                                         Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

                    /* text color in the highlight */
                    mDisplayText.setSpan(SPAN_TEXTCOLOR, 0,
                                         mComposingText.toString(layer).length(),
                                         Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
            }

            mDisplayText.setSpan(SPAN_EXACT_BGCOLOR_HL, 0, mDisplayText.length(),
                                 Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

            mDisplayText.setSpan(SPAN_TEXTCOLOR, 0, mDisplayText.length(),
                                 Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

            mDisplayText.setSpan(SPAN_UNDERLINE, 0, mDisplayText.length(),
                                 Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

            int displayCursor = mComposingText.toString(layer, 0, cursor - 1).length();
            if (FIX_CURSOR_TEXT_END) {
                displayCursor = (cursor == 0) ?  0 : 1;
            }
            /* update the composing text on the EditView */
            if ((mDisplayText.length() != 0) || !mHasStartedTextSelection) {
                mInputConnection.setComposingText(mDisplayText, displayCursor);
            }
        }
    }

    /**
     * Update the candidates view.
     */
    private void updateCandidateView() {
        switch (mTargetLayer) {
        case ComposingText.LAYER0:
        case ComposingText.LAYER1: /* prediction */
            if (mEnablePrediction) {
                /* update the candidates view */
                if ((mComposingText.size(ComposingText.LAYER1) != 0)
                    && !mEngineState.isConvertState()) {

                    mHandler.removeMessages(MSG_PREDICTION);
                    if (mCandidatesViewManager.getCurrentView().isShown()) {
                        mHandler.sendMessageDelayed(mHandler.obtainMessage(MSG_PREDICTION),
                                                    PREDICTION_DELAY_MS_SHOWING_CANDIDATE);
                    } else {
                        mHandler.sendMessageDelayed(mHandler.obtainMessage(MSG_PREDICTION),
                                                    PREDICTION_DELAY_MS_1ST);
                    }
                } else {
                    mHandler.removeMessages(MSG_PREDICTION);
                    updatePrediction();
                }
            } else {
                mHandler.removeMessages(MSG_PREDICTION);
                mCandidatesViewManager.clearCandidates();
            }
            break;
        default:
            break;
        }
    }

    /**
     * Commit the displaying composing text.
     *
     * @param learn  {@code true} to register the committed string to the learning dictionary.
     * @return          IME's status after commit
     */
    private int commitText(boolean learn) {

        int layer = mTargetLayer;
        int cursor = mComposingText.getCursor(layer);
        if (cursor == 0) {
            return mStatus;
        }
        String tmp = mComposingText.toString(layer, 0, cursor - 1);

        if (mConverter != null) {
            if (learn) {
                if (mComposingText.size(ComposingText.LAYER1) != 0) {
                    String stroke = mComposingText.toString(ComposingText.LAYER1, 0, mComposingText.getCursor(layer) - 1);
                    WnnWord word = new WnnWord(tmp, stroke);

                    learnWord(word);
                }
            } else {
                breakSequence();
            }
        }
        return commitTextThroughInputConnection(tmp);
    }

    /**
     * Commit all uncommitted words.
     */
    private void commitAllText() {
        initCommitInfoForWatchCursor();
        if (mEngineState.isConvertState()) {
            commitConvertingText();
        } else {
            mComposingText.setCursor(ComposingText.LAYER1,
                                     mComposingText.size(ComposingText.LAYER1));
            mStatus = commitText(false);
        }
        checkCommitInfo();
    }

    /**
     * Commit a word.
     *
     * @param word              A word to commit
     * @return                  IME's status after commit
     */
    private int commitText(WnnWord word) {
        if (mConverter != null) {
            learnWord(word);
        }
        return commitTextThroughInputConnection(word.candidate);
    }

    /**
     * Commit a string.
     *
     * @param str  A string to commit
     */
    private void commitText(String str) {
        mInputConnection.commitText(str, (FIX_CURSOR_TEXT_END ? 1 : str.length()));
        mPrevCommitText.append(str);
        mPrevCommitCount++;
        updateViewStatusForPrediction(false, false);
    }

    /**
     * Commit a string through {@link InputConnection}.
     *
     * @param string  A string to commit
     * @return                  IME's status after commit
     */
    private int commitTextThroughInputConnection(String string) {
        int layer = mTargetLayer;

        mInputConnection.commitText(string, (FIX_CURSOR_TEXT_END ? 1 : string.length()));
        mPrevCommitText.append(string);
        mPrevCommitCount++;

        int cursor = mComposingText.getCursor(layer);
        if (cursor > 0) {
            mComposingText.deleteStrSegment(layer, 0, mComposingText.getCursor(layer) - 1);
            mComposingText.setCursor(layer, mComposingText.size(layer));
        }
        mExactMatchMode = false;

        if ((layer == ComposingText.LAYER2) && (mComposingText.size(layer) == 0)) {
            layer = 1; /* for connected prediction */
        }

        boolean committed = false;

        if (layer == ComposingText.LAYER2) {
            EngineState state = new EngineState();
            updateEngineState(state);
            updateViewStatus(layer, !committed, false);
        } else {
            updateViewStatusForPrediction(!committed, false);
        }

        if (mComposingText.size(ComposingText.LAYER0) == 0) {
            return STATUS_INIT;
        } else {
            return STATUS_INPUT_EDIT;
        }
    }

    /**
     * Change the conversion engine and the letter converter.
     *
     * @param mode  Engine's mode to be changed
     * @see jp.co.omronsoft.openwnncn.OpenWnnEvent.Mode
     * @see jp.co.omronsoft.openwnncn.ZHCN.DefaultSoftKeyboardZHCN
     */
    private void changeEngineMode(int mode) {
        EngineState state = new EngineState();

        switch (mode) {
            case ENGINE_MODE_OPT_TYPE_QWERTY:
                state.keyboard = EngineState.KEYBOARD_QWERTY;
                updateEngineState(state);
                clearCommitInfo();
                mConverterZHCN.changeKeyboardMode(getApplicationContext(), PINYIN_MODE);
                return;
            case ENGINE_MODE_OPT_TYPE_HANDWRITING:
                state.keyboard = EngineState.KEYBOARD_HANDWRITING;
                updateEngineState(state);
                clearCommitInfo();
                mConverterZHCN.changeKeyboardMode(getApplicationContext(), HANDWRITING_MODE);
                return;
            default:
                break;
        }

        state = new EngineState();
        state.temporaryMode = EngineState.TEMPORARY_DICTIONARY_MODE_NONE;
        updateEngineState(state);

        SharedPreferences pref = PreferenceManager.getDefaultSharedPreferences(getApplicationContext());
        state = new EngineState();
        switch (mode) {
        case OpenWnnEvent.Mode.DIRECT:
            /* Full/Half-width number or Full-width alphabet */
            mConverter = null;
            break;
        case OpenWnnEvent.Mode.NO_LV2_CONV:
            mConverter = null;
            break;

        default:
            /* input mode */
            state.dictionarySet = EngineState.DICTIONARYSET_CN;
            updateEngineState(state);
            mConverter = mConverterZHCN;

            mEnableLearning   = pref.getBoolean("opt_enable_learning_cn", true);
            mEnablePrediction = pref.getBoolean("opt_prediction_cn", true);
            break;
        }

        mConverterBack = mConverter;
    }

    /**
     * Update the conversion engine's state.
     *
     * @param state  Engine's state to be updated
     */
    private void updateEngineState(EngineState state) {
        EngineState myState = mEngineState;

        /* language */
        if ((state.dictionarySet != EngineState.INVALID)
            && (myState.dictionarySet != state.dictionarySet)) {

            switch (state.dictionarySet) {
            case EngineState.DICTIONARYSET_CN:
            default:
                setDictionary(OpenWnnEngineZHCN.DIC_LANG_CN);
                break;
            }
            myState.dictionarySet = state.dictionarySet;
            breakSequence();

            /* update keyboard setting */
            if (state.keyboard == EngineState.INVALID) {
                state.keyboard = myState.keyboard;
            }
        }

        /* type of conversion */
        if ((state.convertType != EngineState.INVALID)
            && (myState.convertType != state.convertType)) {

            switch (state.convertType) {
            case EngineState.CONVERT_TYPE_NONE:
                setDictionary(mPrevDictionarySet);
                break;

            default:
                setDictionary(OpenWnnEngineZHCN.DIC_LANG_CN);
                break;
            }
            myState.convertType = state.convertType;
        }

        /* temporary dictionary */
        if (state.temporaryMode != EngineState.INVALID) {

            switch (state.temporaryMode) {
            case EngineState.TEMPORARY_DICTIONARY_MODE_NONE:
                if (myState.temporaryMode != EngineState.TEMPORARY_DICTIONARY_MODE_NONE) {
                    setDictionary(mPrevDictionarySet);
                    mConverter = mConverterBack;
                    ((DefaultSoftKeyboard)mInputViewManager).setNormalKeyboard();
                    mCandidatesViewManager = mTextCandidates1LineViewManager;
                    View view = mTextCandidates1LineViewManager.getCurrentView();
                    if (view != null) {
                        setCandidatesView(view);
                    }
                }
                break;

            default:
                break;
            }
            myState.temporaryMode = state.temporaryMode;
        }

        /* preference dictionary */
        if ((state.preferenceDictionary != EngineState.INVALID)
            && (myState.preferenceDictionary != state.preferenceDictionary)) {

            myState.preferenceDictionary = state.preferenceDictionary;
            setDictionary(mPrevDictionarySet);
        }

        /* keyboard type */
        if (state.keyboard != EngineState.INVALID) {
            myState.keyboard = state.keyboard;
        }
    }

    /**
     * Set dictionaries to be used.
     *
     * @param mode  Definition of dictionaries
     */
    private void setDictionary(int mode) {
        switch (mode) {
        case OpenWnnEngineZHCN.DIC_LANG_CN:
            mPrevDictionarySet = mode;
            break;
        default:
            break;
        }

        int recognitionMode = (mInputViewManager.getCurrentKeyboardType() == KEYBOARD_TYPE_HANDWRITING)
                ? HANDWRITING_MODE : PINYIN_MODE;
        mConverterZHCN.setDictionary(mode, recognitionMode);
    }

    /**
     * Handle a toggle key input event.
     *
     * @param table  Table of toggle characters
     */
    private void processSoftKeyboardToggleChar(String[] table) {
        if (table == null) {
            return;
        }

        commitConvertingText();

        boolean toggled = false;
        if ((mStatus & ~STATUS_CANDIDATE_FULL) == STATUS_INPUT) {
            int cursor = mComposingText.getCursor(ComposingText.LAYER1);
            if (cursor > 0) {
                String prevChar = mComposingText.getStrSegment(ComposingText.LAYER1,
                                                               cursor - 1).string;
                String c = searchToggleCharacter(prevChar, table, false);
                if (c != null) {
                    mComposingText.delete(ComposingText.LAYER1, false);
                    appendStrSegment(new StrSegment(c));
                    toggled = true;
                }
            }
        }

        if (!toggled) {
            if (!isEnableL2Converter()) {
                commitText(false);
            }

            String str = table[0];
            appendStrSegment(new StrSegment(str));
        }

        mStatus = STATUS_INPUT;

        updateViewStatusForPrediction(true, true);
    }

    /**
     * Handle character input from the software keyboard without listing candidates.
     *
     * @param chars  The input character(s)
     */
    private void processSoftKeyboardCodeWithoutConversion(char[] chars) {
        if (chars == null) {
            return;
        }

        appendStrSegment(new StrSegment(chars));
        commitText(false);
    }

    /**
     * Handle character input from the software keyboard.
     *
     * @param chars   The input character(s)
     */
    private void processSoftKeyboardCode(char[] chars) {
        if (chars == null) {
            return;
        }

        if ((chars[0] == ' ') || (chars[0] == '\u3000' /* Full-width space */)) {
            if (mComposingText.size(0) == 0) {
                mCandidatesViewManager.clearCandidates();
                commitText(new String(chars));
                breakSequence();
            } else {
                /* ConfirmSpace */
                commitText(false);
                commitText(new String(chars));
                mComposingText.clear();

                mCandidatesViewManager.clearCandidates();
            }
        } else {
            commitConvertingText();
            boolean commit = false;

            if (commit) {
                commitText(true);

                appendStrSegment(new StrSegment(chars));
                commitText(true);
            } else {
                appendStrSegment(new StrSegment(chars));
                updateViewStatusForPrediction(true, true);
            }
        }
    }

    /**
     * Memory a selected word.
     *
     * @param word  A selected word
     */
    private void learnWord(WnnWord word) {
        if (mEnableLearning && word != null) {
            mConverter.learn(word);
        }
    }

    /**
     * Memory a clause which is generated by consecutive clause conversion.
     *
     * @param index  Index of a clause
     */
    private void learnWord(int index) {
        ComposingText composingText = mComposingText;

        if (mEnableLearning && composingText.size(ComposingText.LAYER2) > index) {
            StrSegment seg = composingText.getStrSegment(ComposingText.LAYER2, index);
            String stroke = composingText.toString(ComposingText.LAYER1, seg.from, seg.to);
            mConverter.learn(new WnnWord(seg.string, stroke));
        }
    }
    /**
     * Fits an editor info.
     *
     * @param info              The editor info.
     */
    private void fitInputType(EditorInfo info) {
        if (info.inputType == EditorInfo.TYPE_NULL) {
            mDirectInputMode = true;
            return;
        }

        mEnableConverter = true;
        mEnableAutoHideKeyboard = false;

        switch (info.inputType & EditorInfo.TYPE_MASK_CLASS) {
        case EditorInfo.TYPE_CLASS_NUMBER:
        case EditorInfo.TYPE_CLASS_DATETIME:
            mEnableConverter = false;
            break;

        case EditorInfo.TYPE_CLASS_PHONE:
            mEnableConverter = false;
            mEnablePrediction = false;
            break;

        case EditorInfo.TYPE_CLASS_TEXT:

            switch (info.inputType & EditorInfo.TYPE_MASK_VARIATION) {
            case EditorInfo.TYPE_TEXT_VARIATION_PASSWORD:
            case EditorInfo.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD:
            case EditorInfo.TYPE_TEXT_VARIATION_WEB_PASSWORD:
            case EditorInfo.TYPE_TEXT_VARIATION_PHONETIC:
                mEnableLearning = false;
                mEnableConverter = false;
                mEnablePrediction = false;
                break;
            default:
                break;
            }
        default:
            break;
        }

        EngineState state = new EngineState();
        state.convertType = EngineState.CONVERT_TYPE_NONE;
        state.keyboard = mEngineState.keyboard;
        updateEngineState(state);
    }

    /**
     * Append a {@link StrSegment} to the composing text
     * <br>
     * If the length of the composing text exceeds
     * {@code LIMIT_INPUT_NUMBER}, the appending operation is ignored.
     *
     * @param  str  Input segment
     */
    private void appendStrSegment(StrSegment str) {
        ComposingText composingText = mComposingText;

        if (composingText.size(ComposingText.LAYER1) >= LIMIT_INPUT_NUMBER) {
            return; /* do nothing */
        }
        composingText.insertStrSegment(ComposingText.LAYER0, ComposingText.LAYER1, str);
        return;
    }

    /**
     * Commit the consecutive clause conversion.
     */
    private void commitConvertingText() {
        if (mEngineState.isConvertState()) {
            int size = mComposingText.size(ComposingText.LAYER2);
            for (int i = 0; i < size; i++) {
                learnWord(i);
            }

            String text = mComposingText.toString(ComposingText.LAYER2);
            mInputConnection.commitText(text, (FIX_CURSOR_TEXT_END ? 1 : text.length()));
            mPrevCommitText.append(text);
            mPrevCommitCount++;
            initializeScreen();
        }
    }

    /**
     * Initialize the screen displayed by IME
     */
    private void initializeScreen() {
        if (mComposingText.size(ComposingText.LAYER0) != 0) {
            mInputConnection.setComposingText("", 0);
        }
        mComposingText.clear();
        mExactMatchMode = false;
        mStatus = STATUS_INIT;
        mHandler.removeMessages(MSG_PREDICTION);
        View candidateView = mCandidatesViewManager.getCurrentView();
        if ((candidateView != null) && candidateView.isShown()) {
            mCandidatesViewManager.clearCandidates();
        }
        mInputViewManager.onUpdateState(this);

        EngineState state = new EngineState();
        state.temporaryMode = EngineState.TEMPORARY_DICTIONARY_MODE_NONE;
        updateEngineState(state);
    }

    /** @see jp.co.omronsoft.openwnncn.OpenWnn#onFinishInput */
    @Override public void onFinishInput() {
        if (mInputConnection != null) {
            initializeScreen();
        }
        super.onFinishInput();
    }

    /**
     * Check whether or not the converter is active.
     *
     * @return {@code true} if the converter is active.
     */
    private boolean isEnableL2Converter() {
        if (mConverter == null || !mEnableConverter) {
            return false;
        }
        return true;
    }

    /**
     * Initialize the committed text's information.
     */
    private void initCommitInfoForWatchCursor() {
        if (!isEnableL2Converter()) {
            return;
        }

        mCommitStartCursor = mComposingStartCursor;
        mPrevCommitText.delete(0, mPrevCommitText.length());
    }

    /**
     * Clear the commit text's info.
     * @return {@code true}:cleared, {@code false}:has already cleared.
     */
    private boolean clearCommitInfo() {
        if (mCommitStartCursor < 0) {
            return false;
        }

        mCommitStartCursor = -1;
        return true;
    }

    /**
     * Verify the commit text.
     */
    private void checkCommitInfo() {
        if (mCommitStartCursor < 0) {
            return;
        }

        int composingLength = mComposingText.toString(mTargetLayer).length();
        CharSequence seq = mInputConnection.getTextBeforeCursor(mPrevCommitText.length() + composingLength, 0);
        seq = seq.subSequence(0, seq.length() - composingLength);
        if (!seq.equals(mPrevCommitText.toString())) {
            mPrevCommitCount = 0;
            clearCommitInfo();
        }
    }

    /** @see OpenWnn#close */
    @Override protected void close() {
        mHandler.sendMessageDelayed(mHandler.obtainMessage(MSG_CLOSE), 0);
    }

    /**
     * Break the sequence of words.
     */
    private void breakSequence() {
        mConverterZHCN.breakSequence();
    }

    /**
     * Set keyboard mode.
     * @param keymode keyboard mode
     */
    public void setKeyboardmode(int keymode) {
        mConverterZHCN.setKeyboardmode(keymode);
    }

    private void subscribeTextUpdates() {
        GLog.d(TAG, "subscribeTextUpdates()");
        mDefaultExtractedTextRequest = new ExtractedTextRequest();
        InputConnection currentInputConnection = getCurrentInputConnection();
        if (currentInputConnection != null) {
            ExtractedText extractedText = currentInputConnection
                    .getExtractedText(mDefaultExtractedTextRequest, GET_EXTRACTED_TEXT_MONITOR);
            if (extractedText != null) {
                updateBackspaceEnterState(!TextUtils.isEmpty(extractedText.text));
            }
        } else {
            GLog.d(TAG, "subscribeTextUpdates() Input connection is null");
            updateBackspaceEnterState(false);
        }
    }

    @Override
    public void onUpdateExtractedText(final int token, final ExtractedText text) {
        super.onUpdateExtractedText(token, text);
        checkAndUpdateBackspaceEnterState();
    }

    public void checkAndUpdateBackspaceEnterState() {
        GLog.d(TAG, "checkAndUpdateBackspaceEnterState()");
        if (mInputViewManager.getCurrentKeyboardType() == KEYBOARD_TYPE_HANDWRITING
                && !mHandwritingComposingText.isEmpty()) {
            updateBackspaceEnterState(true);
        } else {
            InputConnection currentInputConnection = getCurrentInputConnection();
            if (currentInputConnection != null) {
                ExtractedText extractedText = currentInputConnection
                        .getExtractedText(mDefaultExtractedTextRequest, 0);
                if (extractedText != null) {
                    GLog.d(TAG, "checkAndUpdateBackspaceEnterState: extractedText = " + extractedText.text.toString());
                    updateBackspaceEnterState(!TextUtils.isEmpty(extractedText.text));
                }
            } else {
                GLog.d(TAG, "checkAndUpdateBackspaceEnterState() Input connection is null");
                updateBackspaceEnterState(false);
            }
        }
    }

    private void updateBackspaceEnterState(boolean enabled) {
        GLog.d(TAG, "updateBackspaceEnterState: enabled = " + enabled);

        KeyboardView keyboardView = mInputViewManager.mKeyboardView;
        keyboardView.updateKeyEnabledState(KEYCODE_QWERTY_ENTER, enabled);
        keyboardView.updateKeyEnabledState(KEYCODE_QWERTY_BACKSPACE, enabled);
    }

    public void setInputCoordinate(short[] coordinate) {
        StringBuffer sb = new StringBuffer(mHandwritingComposingText);

        // To get the recognized character by passing 'coordinate' to engine
        String result = mConverterZHCN.forecastByTrace(coordinate, mHandwritingComposingText);
        if (result == null) {
            return;
        }

        if (result.equals(KEY_CODE_ENTER) && !result.equals(KEY_CODE_EMPTY)) {
            handwritingEnter();
            return;
        } else if (result.equals(KEY_CODE_BACK_SPACE)) {
            handwritingBackspace();
            return;
        } else if (result.equals(KEY_CODE_SPACE) || result.equals(KEY_CODE_TAB)) {
            // To fix undetermined character(s) and input space or tab character
            InputConnection currentInputConnection = getCurrentInputConnection();
            currentInputConnection.commitText(sb.append(result).toString(),1);
            clearHandwritingView();
            return;
        }

        sb.append(result);
        mHandwritingComposingText = sb.toString();
        showHandwritingCandidates();

        ExtractedText extractedText = getCurrentInputConnection()
                .getExtractedText(mDefaultExtractedTextRequest, 0);
        boolean extractedTextAvailable = extractedText != null
                && !TextUtils.isEmpty(extractedText.text);
        updateBackspaceEnterState(!mHandwritingComposingText.isEmpty()
                || extractedTextAvailable);
    }

    public void clearHandwritingView() {
        if (mInputViewManager != null && mInputViewManager.getHandwritingView() != null) {
            mInputViewManager.getHandwritingView().clear();
        }
        mHandwritingComposingText = "";
    }

    public void handwritingEnter(){
        InputConnection currentInputConnection = getCurrentInputConnection();
        EditorInfo currentEditorInfo = getCurrentInputEditorInfo();
        if (currentInputConnection != null) {
            if (!mHandwritingComposingText.equals("")) {
                currentInputConnection.commitText(mHandwritingComposingText,1);
                clearHandwritingView();
                return;
            }
            int type = currentEditorInfo.imeOptions & EditorInfo.IME_MASK_ACTION;
            switch (type) {
                case EditorInfo.IME_ACTION_UNSPECIFIED:
                case EditorInfo.IME_ACTION_NONE:
                    currentInputConnection.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
                    break;
                default:
                    if ((currentEditorInfo.inputType & EditorInfo.TYPE_TEXT_FLAG_MULTI_LINE) != 0) {
                        currentInputConnection.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
                    } else {
                        currentInputConnection.performEditorAction(type);
                    }
                    break;
            }
        }
    }

    public void handwritingBackspace(){
        InputConnection currentInputConnection = getCurrentInputConnection();
        if (currentInputConnection != null) {
            if (mHandwritingComposingText.length() > 1) {
                mHandwritingComposingText = mHandwritingComposingText.substring(0,mHandwritingComposingText.length()-1);
                // To set the input information for engine again
                setInputCoordinate(null);
            } else if (!mHandwritingComposingText.equals("")){
                currentInputConnection.commitText("",1);
                clearHandwritingView();
                setCandidatesViewShown(false);
            } else {
                currentInputConnection.deleteSurroundingText(1, 0);
                setCandidatesViewShown(false);
            }
        }

        checkAndUpdateBackspaceEnterState();
    }

    public void showHandwritingCandidates() {
        List<String> candidates = mConverterZHCN.getCandidates();
        if (candidates.isEmpty()) {
            return;
        }

        List<WnnWord> wnnWords = new ArrayList<>();
        for (String candidate : candidates) {
            WnnWord wnnWord = new WnnWord(candidate, mHandwritingComposingText);
            wnnWords.add(wnnWord);
        }
        mCandidatesViewManager.displayCandidates(wnnWords);
        setCandidatesViewShown(!wnnWords.isEmpty());

        mComposingText.clear();
        appendStrSegment(new StrSegment(candidates.get(0)));
        updateViewStatus(ComposingText.LAYER1, false, false);
    }

    @Override
    public void onViewClicked(final boolean focusChanged) {
        super.onViewClicked(focusChanged);
        clearHandwritingView();
    }
}
