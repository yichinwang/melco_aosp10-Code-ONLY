/**
 * @file        KeyboardDialogFragment.java
 * @brief       This file contains the implementation of keyboard for ABC jump
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.RelativeLayout;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.CustomActionMode;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaStringConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.PopupLifeCycleManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keyboard.MediaSmartKeyboardManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.libkeyboard.SmartKeyboard;

import java.util.List;


/**
 * @brief   Implementation for KeyboardDialogFragment class.
 *          KeyboardDialogFragment class contains a dialog fragment for keyboard of ABC jump
 */

public class KeyboardDialogFragment extends MediaDialogFragment
        implements View.OnClickListener, TextWatcher {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * LogUtility Instance

     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Text view for displaying abc jump search char.
     */
    private EditText mTextViewAbc;

    /**
     * Instance to hold KeyboardChangeListener class.
     */
    private KeyboardChangeListener mKeyboardChangeListener;

    /**
     * Instance to hold KeyboardHideListener class.
     */
    private KeyboardHideListener mKeyboardHideListener;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Variable for getting keyboard status
     */
    private boolean mKeyboardStatus;

    /**
     * Edit Text for getting search string initializing with empty string.
     */
    private String mSearchString = "";

    /**
     * String for storing abc char initializing with empty string.
     */
    private String mCharAbcString = "";

    /**
     * Variable for storing the current source.
     */
    private int mBandType = Constants.INVALID_VALUE;

    /**
     * Variable for keeping the handler instnce.
     */
    private Handler mKeyboardHandler = new Handler();

    /**
     * Constructor of KeyboardDialogFragment.
     */
    public KeyboardDialogFragment() {
        super();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                KeyboardDialogFragment.class.getSimpleName());
        setCancelable(false);
    }

    /**
     * @brief Method to create and returns the view hierarchy associated with the fragment.
     * @param inflater : The LayoutInflater object that can be used to inflate any views
     *                  in the fragment,
     * @param container : Parent view that the fragment's UI should be attached to.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                            onSaveInstanceState(Bundle).
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        RelativeLayout buttonCancelLayout;
        List<String> charAbcList;
        if (getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        } else {
            TraceLog.log(Log.WARN, TAG, "getDialog().getWindow() is null");
        }
        View view =
                inflater.inflate(R.layout.fragment_dialog_keyboard, container, false);
        mTextViewAbc = view.findViewById(R.id.text_abc);
        buttonCancelLayout = view.findViewById(R.id.layout_cancel);
        mContext = view.getContext();
        mTextViewAbc.setShowSoftInputOnFocus(false);
        if (getArguments() != null) {
            charAbcList = getArguments().getStringArrayList(MediaStringConstants.MEDIA_TEXTVIEW_ABC_CHAR_LIST_NAME);
            TraceLog.log(Log.INFO, TAG, "Reading bundled arguments");
            for (int i = 0; i < charAbcList.size(); i++) {
                String matched;
                if (getBandType() == RadioConstants.Band.BAND_DAB) {
                    matched = charAbcList.get(i).replaceAll(MediaConstants.MEDIA_DAB_HMI_REMOVE_NUMBER_SYMBOL,
                            RadioConstants.EMPTY_STRING);
                } else {
                    matched = charAbcList.get(i).replaceAll(MediaConstants.MEDIA_HMI_REMOVE_SPL_CHAR_SYMBOL,
                            RadioConstants.EMPTY_STRING);
                }
                mCharAbcString = mCharAbcString + matched;
            }
            TraceLog.log(Log.INFO, TAG, "Flattened bundled string: " + mCharAbcString);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_KEYBOARD_DIALOG_FRAG_ON_CREATE_VIEW_ABC_STRING,
                    mCharAbcString);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "onCreateView getArguments");
            TraceLog.log(Log.WARN, TAG, "onCreateView :  getArguments");
        }
        //Disable cut,copy,paste actions on edittext
        CustomActionMode customActionMode = new CustomActionMode();
        mTextViewAbc.setCustomSelectionActionModeCallback(customActionMode);
        mTextViewAbc.setCustomInsertionActionModeCallback(customActionMode);
        TraceLog.log(Log.WARN, TAG, "onCreateView :  before call loadKeyboard()");
        mKeyboardHandler.postDelayed(() -> {
            mTextViewAbc.requestFocus();
            mTextViewAbc.requestFocusFromTouch();
            mTextViewAbc.setShowSoftInputOnFocus(true);
            loadKeyboard();
            setAvailableCharacters(mCharAbcString.toLowerCase());
        }, SHOW_KEYBOARD_DELAY);
        buttonCancelLayout.setOnClickListener(this);
        mTextViewAbc.setPrivateImeOptions("abc_jump");
        mTextViewAbc.setCustomSelectionActionModeCallback(null);
        mTextViewAbc.setLongClickable(false);
        mTextViewAbc.setTextIsSelectable(false);
        mTextViewAbc.setOnEditorActionListener((v, actionId, event) -> {
            if ((event != null && (event.getKeyCode() == KeyEvent.KEYCODE_ENTER))
                    || (actionId == EditorInfo.IME_ACTION_DONE)
                    || (actionId == SmartKeyboard.IME_ACTION_123)) {
                if ((actionId == SmartKeyboard.IME_ACTION_123)) {
                    TraceLog.log(Log.INFO, TAG, "123 Button Action Received");
                    mTextViewAbc.setText(MediaConstants.DEFAULT_NUMBER_STRING);
                }
                mSearchString = mTextViewAbc.getText().toString().trim();
                TraceLog.log(Log.INFO, TAG, "ABC keyboard key result mABCString is "
                        + mSearchString);
                if (!mSearchString.equals("")) {
                    getKeyboardChangeListener();
                } else {
                    TraceLog.log(Log.ERROR, TAG, "mABCString is empty");
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "KeyboardDialogFragment onCreateView mABCString");
                    hideKeyboard();
                }
            }
            // Return true if you have consumed the action, else false.
            return false;
        });
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Method invokes when view is created
     * @param view : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                            onSaveInstanceState(Bundle)
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onViewCreated(view, savedInstanceState);
        TraceLog.exitLog();
    }

    /**
     * @brief Default android life cycle method.
     */
    @Override
    public void onResume() {
        super.onResume();
        PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.DISAPPEARING);
    }

    /**
     * @brief Method when view clicked
     * @param view : Clicked view
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        TraceLog.log(Log.INFO, TAG, "onClick viewId : " + viewId);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_KEYBOARD_DIALOG_FRAG_ON_CLICK_VIEW_ID, viewId);
        if (viewId == R.id.layout_cancel) { // Action on close button click.
            getKeyboardChangeListener();
            //Dismiss dialog if keyboard is not active
            if (!isKeyboardActive()) {
                dismiss();
            }
            //Hide keyboard if keyboard is active and dismiss dialog
            //If keyboard is not active removes the keyboard load action from handler
            hideKeyboard();
        } else {
            TraceLog.log(Log.ERROR, TAG, "Default onClick");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_KEYBOARD_DIALOG_FRAG_ON_CLICK_DEFAULT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief onPause method to hide keyboard when Keyboard Dialog Fragment goes to background
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        mFragmentLog.logOnPause();
        //Dismiss dialog if keyboard is not active
        if (!isKeyboardActive()) {
            dismiss();
        }
        //Hide keyboard if keyboard is active and dismiss dialog
        //If keyboard is not active removes the keyboard load action from handler
        hideKeyboard();
        TraceLog.exitLog();
        super.onPause();
    }

    /**
     * @brief method call before text changed
     * @param charSequence : text before any change is applied
     * @param i : position of the beginning of the changed part in the text
     * @param i1 : length of the changed part in the s sequence since the start position
     * @param i2 : length of the new sequence which will replace the part of the s sequence from start to start+count
     */
    @Override
    public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief method call on text changed
     * @param charSequence : the text after changes have been applied
     * @param i : position of the beginning of the changed part in the text
     * @param i1 : length of the changed part in the s sequence since the start position
     * @param i2 : length of the new sequence which will replace the part of the s sequence from start to start+count
     */
    @Override
    public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
        TraceLog.entryLog();
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from
     *        the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        hideKeyboard();
        mFragmentLog.logOnDestroyView();
        TraceLog.log(Log.INFO, TAG, "onDestroyView : ");
        super.onDestroyView();
        TraceLog.exitLog();
    }

    /**
     * @brief method call after text changed
     * @param editable : Editable object
     */
    @Override
    public void afterTextChanged(Editable editable) {
        TraceLog.entryLog();
        String pressedKey = mTextViewAbc.getText().toString().trim();
        TraceLog.log(Log.INFO, TAG, "pressedKey: " + pressedKey);
        mLogUtility.info(MediaHmiLogIds.KEYBOARD_DIALOG_FRAGMENT_AFTER_TEXT_CHNGD_KEY_PRESSED, pressedKey);
        getKeyboardChangeListener();
        hideKeyboard();
        TraceLog.exitLog();

    }

    /**
     * @brief Interface for keyboard listener
     */
    public interface KeyboardChangeListener {
        void onTextChange(String textData);

    }

    /**
     * @brief Interface for keyboard listener
     */
    public interface KeyboardHideListener {

        /**
         * @brief Method to trigger hide keyboard change.
         */
        void onHideKeyboard();

    }

    /**
     * @brief Set Keyboard Change Listener for ABC jump
     * @param keyboardChangeListener : object of KeyboardChangeListener
     */
    public void setKeyboardChangeListener(KeyboardChangeListener keyboardChangeListener) {
        this.mKeyboardChangeListener = keyboardChangeListener;

    }

    /**
     * @brief Set Keyboard hide Listener for ABC jump
     * @param keyboardHideListener : object of KeyboardHideListener
     */
    public void setKeyboardHideListener(KeyboardHideListener keyboardHideListener) {
        this.mKeyboardHideListener = keyboardHideListener;

    }

    /**
     * @brief Method to send search keyword
     */
    private void  getKeyboardChangeListener() {
        TraceLog.entryLog();
        if (mKeyboardChangeListener != null) {
            mKeyboardChangeListener.onTextChange(mTextViewAbc.getText().toString().trim());
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "KeyboardDialogFragment mKeyboardChangeListener");
            TraceLog.log(TAG, "KeyboardDialogFragment mKeyboardChangeListener");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss the search dialog and keyboard.
     */
    @Override
    public void dismiss() {
        super.dismiss();
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        TraceLog.entryLog();
        super.onDetach();
        mFragmentLog.logOnDetach();
        mKeyboardChangeListener = null;
        mKeyboardHideListener = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load the keyboard
     */
    private void loadKeyboard() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Keyboard loaded ");
        mKeyboardStatus = true;
        InputMethodManager inputMethodManager = (InputMethodManager) mContext
                .getSystemService(Context.INPUT_METHOD_SERVICE);
        if (inputMethodManager != null) {
            TraceLog.log(Log.INFO, TAG, "inputMethodManager not null");
            inputMethodManager.showSoftInput(mTextViewAbc, InputMethodManager.SHOW_IMPLICIT);
        } else {
            TraceLog.log(Log.INFO, TAG, "inputMethodManager null");
        }

        mTextViewAbc.addTextChangedListener(this);
        TraceLog.exitLog();
    }


    /**
     * @brief Method to hide the keyboard
     */
    public void hideKeyboard() {
        TraceLog.entryLog();
        mKeyboardHandler.removeCallbacksAndMessages(null);
        TraceLog.log(Log.INFO, TAG, "hideKeyboard ");
        TraceLog.log(Log.INFO, TAG, "Inside isKeyboardActive check ");
        if (mKeyboardHideListener != null) {
            TraceLog.log(Log.INFO, TAG, "hide abc jumb keyboard tearing search token ");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_KEYBOARD_DIALOG_FRAG_HIDE_KEY);
            mKeyboardHideListener.onHideKeyboard();
        }
        if (isKeyboardActive()) {
            mKeyboardStatus = false;
            String searchTextAbc = mTextViewAbc.getText().toString();
            TraceLog.log(Log.INFO, TAG, "searchText:" + searchTextAbc);
            InputMethodManager inputMethodManager = (InputMethodManager) mContext
                    .getSystemService(Context.INPUT_METHOD_SERVICE);
            if (inputMethodManager != null) {
                boolean status = inputMethodManager.hideSoftInputFromWindow(
                        mTextViewAbc.getWindowToken(), 0);
                if (!status) {
                    TraceLog.log(Log.WARN, TAG, "hideKeyboard failed...");
                    retryHideKeyboard(mContext, mTextViewAbc);
                } else {
                    TraceLog.log(Log.WARN, TAG, "hideKeyboard success...");
                    dismiss();
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to set available keys
     * @param characters : array of characters from service
     */
    public void setAvailableCharacters(String characters) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setAvailableCharacters  characters " + characters);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SEARCH_DIALOG_FRAG_SET_AVAIL_CHARAS, characters);
        if (characters != null) {
            String availChar = characters.toLowerCase();
            TraceLog.log(Log.INFO, TAG, "Available characters in lower case: " + characters);
            //checking the uppercase string is duplicate or not
            for (char currentChar : characters.toUpperCase().toCharArray()) {
                if (!availChar.contains("" + currentChar)) {
                    availChar += currentChar;
                }
            }
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SEARCH_DIALOG_FRAG_SET_AVAIL_CHARAS_TO_KB, availChar);
            TraceLog.log(Log.INFO, TAG, "setAvailableCharacters availChar : " + availChar);
            MediaSmartKeyboardManager.getInstance().setAbcKeyboard(availChar.toCharArray(), getBandType());
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "setAvailableCharacters characters");
            TraceLog.log(Log.WARN, TAG, "setAvailableCharacters characters");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Callback on page selected
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "KeyboardDialogFragment onPageSelected");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_KEYBOARD_DIALOG_FRAG_PAGE_SELECTED);
        TraceLog.exitLog();
    }

    /**
     * @brief  Callback on page unselected
     */
    public void onPageUnSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "KeyboardDialogFragment onPageUnSelected");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_KEYBOARD_DIALOG_FRAG_PAGE_UNSELECTED);
        hideKeyboard();
        TraceLog.exitLog();
    }

    /**
     * Method to get band type
     * @return band
     */
    public int getBandType() {
        return mBandType;
    }

    /**
     * Method to set the current band
     * @param mBandType Band type
     */
    public void setBandType(int mBandType) {
        this.mBandType = mBandType;
    }

    /**
     * @brief Method to  get the keyboard status
     */
    private boolean isKeyboardActive() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SEARCH_DIALOG_FRAG_KEYBOARD_VIS_STATUS, mKeyboardStatus);
        TraceLog.log(Log.WARN, TAG, "isKeyboardActive:" + mKeyboardStatus);
        TraceLog.exitLog();
        return mKeyboardStatus;
    }

    /**
     * @brief method to called when dialog is dimissed.
     */
    @Override
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);
        PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.APPEARING);
    }
}
