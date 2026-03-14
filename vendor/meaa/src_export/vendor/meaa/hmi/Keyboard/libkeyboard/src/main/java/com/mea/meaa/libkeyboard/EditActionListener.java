package com.mitsubishielectric.ahu.libkeyboard;

import android.content.Context;
import android.inputmethodservice.Keyboard;
import android.inputmethodservice.KeyboardView;
import androidx.annotation.NonNull;
import android.text.InputType;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;
import android.widget.EditText;
import android.widget.TextView;

/**
 * Created by Dmitry Lavrikov on 17.11.16.
 *
 * @Deprecated Use standard Android keyboard instead
 */
@Deprecated
public final class EditActionListener implements KeyboardView.OnKeyboardActionListener {

    private static final String TAG = EditActionListener.class.getSimpleName();

    private static final int SHIFT_CLICK_THRESHOLD = 800;

    private EditText mInputReceiver;
    private final LatinKeyboardView mKeyboardView;

    private InputConnection mInputConnection;

    private boolean mCapsLock;
    private long mLastShiftTime;

    private LatinKeyboard mSymbolsKeyboard;
    private LatinKeyboard mSymbolsShiftedKeyboard;
    private LatinKeyboard mQwertyKeyboard;
    private LatinKeyboard mAbcKeyboard;

    private final Context mContext;
    private EditorInfo mEditorInfo;
    private OnKeyboardCloseClickListener mCloseListener;
    private StringBuilder mComposing = new StringBuilder();

    public EditActionListener(@NonNull LatinKeyboardView keyboardView) {
        mKeyboardView = keyboardView;
        mContext = keyboardView.getContext();
        mSymbolsKeyboard = new LatinKeyboard(mContext, R.xml.symbols);
        mSymbolsShiftedKeyboard = new LatinKeyboard(mContext, R.xml.symbols_shift);
        mQwertyKeyboard = new LatinKeyboard(mContext, R.xml.qwerty);
        mAbcKeyboard = new LatinKeyboard(mContext, R.xml.abc);

        mKeyboardView.setPreviewEnabled(false);
        mKeyboardView.setKeyPreviewClippingEnabled(false);
    }

    public void setInputReceiver(EditText inputReceiver) {
        mInputReceiver = inputReceiver;


        mEditorInfo = new EditorInfo();
        mEditorInfo.fieldId = mInputReceiver.getId();
        mEditorInfo.packageName = mContext.getPackageName();
        mEditorInfo.imeOptions = mInputReceiver.getImeOptions();
        mEditorInfo.actionId = mInputReceiver.getImeActionId();
        mEditorInfo.actionLabel = mInputReceiver.getImeActionLabel();
        mEditorInfo.inputType = mInputReceiver.getInputType();

        mInputConnection = mInputReceiver.onCreateInputConnection(mEditorInfo);

        mQwertyKeyboard.setImeOptions(mContext.getResources(), mEditorInfo);
        mKeyboardView.setKeyboard(mQwertyKeyboard);

        updateShiftKeyState(mEditorInfo);
    }

    public void setCloseListener(OnKeyboardCloseClickListener listener) {
        mCloseListener = listener;
    }

    @Override
    public void onPress(int primaryCode) {
        boolean enabled = true;

        switch (primaryCode) {
            case LatinKeyboard.KEYCODE_OPTIONS:
            case LatinKeyboard.KEYCODE_ENTER:
            case LatinKeyboard.KEYCODE_SPACE:
            case LatinKeyboard.KEYCODE_CANCEL:
            case LatinKeyboard.KEYCODE_SHIFT:
            case LatinKeyboard.KEYCODE_MODE_CHANGE:
            case LatinKeyboard.KEYCODE_DELETE:
            case LatinKeyboard.KEYCODE_DONE:
            case LatinKeyboard.KEYCODE_ALT:
                enabled = false;

        }
        mKeyboardView.setPreviewEnabled(enabled);
        mKeyboardView.getOnLatinKeyboardActionListener().onPress(primaryCode);
    }

    @Override
    public void onRelease(int primaryCode) {
        boolean enabled = true;

        switch (primaryCode) {
            case LatinKeyboard.KEYCODE_SPACE:
            case LatinKeyboard.KEYCODE_DELETE:
                enabled = false;

        }
        mKeyboardView.setPreviewEnabled(enabled);
        mKeyboardView.getOnLatinKeyboardActionListener().onRelease(primaryCode);
    }

    @Override
    public void onKey(int primaryCode, int[] keyCodes) {
        Log.d(TAG, "onKey primaryCode = " + primaryCode);

        switch (primaryCode) {
            case LatinKeyboard.KEYCODE_ENTER:
                keyDownUp(KeyEvent.KEYCODE_ENTER);
                break;
            case LatinKeyboard.KEYCODE_DELETE:
                handleBackspace();
                break;
            case LatinKeyboard.KEYCODE_SHIFT:
                handleShift();
                break;
            case LatinKeyboard.KEYCODE_CANCEL:
                handleClose();
                break;
            case LatinKeyboard.KEYCODE_EMPTY_SPACE:
                break;
            case LatinKeyboard.KEYCODE_NUMBER_KEYBOARD:
                if (mKeyboardView != null) {
                    EditorInfo info = getCurrentInputEditorInfo();
                    mSymbolsKeyboard.setImeOptions(mContext.getResources(), info);
                    mKeyboardView.setKeyboard(mSymbolsKeyboard);
                    mSymbolsKeyboard.setShifted(false);
                }
                break;
            case LatinKeyboard.KEYCODE_MODE_CHANGE:
                if (mKeyboardView != null) {
                    Keyboard current = mKeyboardView.getKeyboard();
                    EditorInfo info = getCurrentInputEditorInfo();
                    if (current == mSymbolsKeyboard || current == mSymbolsShiftedKeyboard) {
                        mQwertyKeyboard.setImeOptions(mContext.getResources(), info);
                        setKeyboard(mQwertyKeyboard);
                    } else if (current == mAbcKeyboard) {
                        mQwertyKeyboard.setImeOptions(mContext.getResources(), info);
                        setKeyboard(mQwertyKeyboard);
                    } else {
                        mAbcKeyboard.setImeOptions(mContext.getResources(), info);
                        setKeyboard(mAbcKeyboard);
                    }
                    updateShiftKeyState(getCurrentInputEditorInfo());
                }
                break;
            default:
                if(Character.isValidCodePoint(primaryCode) && !mKeyboardView.isAvailableChar(Character.toChars(primaryCode)[0],
                        keyCodes)) {
                    return;
                }
                handleCharacter(primaryCode, keyCodes);
        }
        mKeyboardView.getOnLatinKeyboardActionListener().onKey(primaryCode, keyCodes);
    }

    @Override
    public void onText(CharSequence text) {
        commitText(String.valueOf(text));
        mKeyboardView.getOnLatinKeyboardActionListener().onText(text);
    }

    @Override
    public void swipeLeft() {
        mKeyboardView.getOnLatinKeyboardActionListener().swipeLeft();
    }

    @Override
    public void swipeRight() {
        mKeyboardView.getOnLatinKeyboardActionListener().swipeRight();
    }

    @Override
    public void swipeDown() {
        mKeyboardView.getOnLatinKeyboardActionListener().swipeDown();
    }

    @Override
    public void swipeUp() {
        mKeyboardView.getOnLatinKeyboardActionListener().swipeUp();
    }


    private void commitText(String string) {

        InputConnection ic = getCurrentInputConnection();
        if (ic == null) return;
        ic.beginBatchEdit();
        if (mComposing.length() > 0) {
            commitTyped(ic);
        }
        ic.commitText(string, 0);
        ic.endBatchEdit();
        updateShiftKeyState(getCurrentInputEditorInfo());
    }

    /**
     * Helper function to commit any text being composed in to the editor.
     */
    private void commitTyped(InputConnection inputConnection) {
        if (mComposing.length() > 0) {
            inputConnection.commitText(mComposing, mComposing.length());
            mComposing.setLength(0);
        }
    }

    private InputConnection getCurrentInputConnection() {
        return mInputConnection;
    }

    private EditorInfo getCurrentInputEditorInfo() {
        return mEditorInfo;
    }

    private void setKeyboard(LatinKeyboard nextKeyboard) {
        mKeyboardView.setKeyboard(nextKeyboard);
    }

    /**
     * Helper to send a key down / key up pair to the current editor.
     */
    private void keyDownUp(int keyEventCode) {
        InputConnection inputConnection = getCurrentInputConnection();
        if (inputConnection != null) {
            inputConnection.sendKeyEvent(
                    new KeyEvent(KeyEvent.ACTION_DOWN, keyEventCode));
            inputConnection.sendKeyEvent(
                    new KeyEvent(KeyEvent.ACTION_UP, keyEventCode));
        }
    }

    private void handleBackspace() {

        ExtractedText extractedText = getCurrentInputConnection().getExtractedText(new ExtractedTextRequest(), 0);

        if (extractedText.selectionStart == 0 && extractedText.selectionEnd == 0) {
            //beginning of the line and nothing is selected
            return;
        }
        if (extractedText.selectionStart == extractedText.selectionEnd) {
            //case no text selected, just delete single character before selection
            String result = extractedText.text.subSequence(0, extractedText.selectionStart - 1).toString() +
                    extractedText.text.subSequence(extractedText.selectionEnd, extractedText.text.length()).toString();

            mInputReceiver.setText(result);
            getCurrentInputConnection().setSelection(extractedText.selectionStart - 1, extractedText.selectionStart - 1);

        } else {
            //some text is selected, delete selection only
            String result = extractedText.text.subSequence(0, extractedText.selectionStart).toString() +
                    extractedText.text.subSequence(extractedText.selectionEnd, extractedText.text.length()).toString();

            mInputReceiver.setText(result);
            getCurrentInputConnection().setSelection(extractedText.selectionStart, extractedText.selectionStart);

        }
        updateShiftKeyState(getCurrentInputEditorInfo());
    }

    private void handleClose() {
        mKeyboardView.closing();
        if (mInputReceiver != null) {
            mInputReceiver.clearFocus();
        }
        if (mCloseListener != null) {
            mCloseListener.onKeyboardCloseClick();
        }
    }

    private void handleShift() {
        Keyboard currentKeyboard = mKeyboardView.getKeyboard();

        if (mQwertyKeyboard == currentKeyboard || mAbcKeyboard == currentKeyboard) {
            // Alphabet keyboard
            boolean isShifted = false;

            if (mCapsLock) {
                mCapsLock = false;
            } else {
                checkToggleCapsLock();
                isShifted = mCapsLock || !mKeyboardView.isShifted();
            }

            mKeyboardView.setShifted(isShifted);
        } else if (currentKeyboard == mSymbolsKeyboard) {
            mSymbolsKeyboard.setShifted(true);
            setKeyboard(mSymbolsShiftedKeyboard);
            mSymbolsShiftedKeyboard.setShifted(true);
            mSymbolsShiftedKeyboard.setImeOptions(mContext.getResources(), getCurrentInputEditorInfo());
        } else if (currentKeyboard == mSymbolsShiftedKeyboard) {
            mSymbolsShiftedKeyboard.setShifted(false);
            mSymbolsShiftedKeyboard.setImeOptions(mContext.getResources(), getCurrentInputEditorInfo());
            setKeyboard(mSymbolsKeyboard);
            mSymbolsKeyboard.setShifted(false);
        }
    }

    private void checkToggleCapsLock() {
        long now = System.currentTimeMillis();
        if (mLastShiftTime + SHIFT_CLICK_THRESHOLD > now) {
            mCapsLock = !mCapsLock;
            mLastShiftTime = 0;
        } else {
            mLastShiftTime = now;
        }
    }

    private void handleCharacter(int primaryCode, int[] keyCodes) {
        if (mKeyboardView.getVisibility() == View.VISIBLE) {
            if (mKeyboardView.isShifted()) {
                primaryCode = Character.toUpperCase(primaryCode);
            }
        }
        commitText(String.valueOf((char) primaryCode));
        updateShiftKeyState(getCurrentInputEditorInfo());
    }

    /**
     * Helper to update the shift state of our keyboard based on the initial
     * editor state.
     */
    private void updateShiftKeyState(EditorInfo attr) {
        if (attr != null) {
            int caps = 0;
            EditorInfo ei = getCurrentInputEditorInfo();
            if (ei != null && ei.inputType != InputType.TYPE_NULL && (mQwertyKeyboard == mKeyboardView.getKeyboard()
                    || mAbcKeyboard == mKeyboardView.getKeyboard())
                    || mSymbolsKeyboard == mKeyboardView.getKeyboard()) {
                caps = getCurrentInputConnection().getCursorCapsMode(attr.inputType);
            }
            mKeyboardView.setShifted(mCapsLock || caps != 0);
        }
    }

    public interface OnKeyboardCloseClickListener {
        void onKeyboardCloseClick();
    }
}
