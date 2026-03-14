/**
 * @file        SearchDialogFragment.java
 * @brief       This file contains the implementation of keyboard for Search
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jimmy Venattu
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
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.CustomActionMode;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.PopupLifeCycleManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keyboard.MediaSmartKeyboardManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief   Implementation for SearchDialogFragment class.
 *          SearchDialogFragment class contains a dialog fragment for Search
 */

public class SearchDialogFragment extends MediaDialogFragment implements View.OnClickListener, TextWatcher {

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
     * Edit Text for getting search string.
     */
    private EditText mEditTextSearch;

    /**
     * Edit Text for getting search string initializing with empty string.
     */
    private String mSearchString = "";

    /**
     * Edit Text for getting search string initializing with empty string.
     */
    private String mAvailableChars = "";

    /**
     * Instance to hold SearchTextChangeListener class.
     */
    @Nullable
    private SearchTextChangeListener mSearchTextChangeListener;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Variable for getting keyboard status
     */
    private boolean mKeyboardStatus;

    /**
     * Variable for keeping done press status
     */
    private boolean mIsDonePressed = false;

    /**
     * Variable for keeping the handler instnce.
     */
    private Handler mKeyboardHandler = new Handler();

    /**
     * Constructor of SearchDialogFragment.
     */
    public SearchDialogFragment() {
        super();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                SearchDialogFragment.class.getSimpleName());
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
        TextView textHintSearch;
        View view = inflater.inflate(R.layout.fragment_dialog_search, container, false);
        textHintSearch = view.findViewById(R.id.text_search);
        LinearLayout buttonCancelLayout = view.findViewById(R.id.linear_layout_cancelbtn);
        buttonCancelLayout.setOnClickListener(this);
        mEditTextSearch = view.findViewById(R.id.edit_text_searchString);
        textHintSearch.setText(MediaUtils.getStringFromResource(getContext(),
                hmi.common.resources.R.string.media_textview_title_search));
        mContext = view.getContext();
        if (getArguments() != null) {
            mAvailableChars = getArguments().getString(MediaConstants.BUNDLE_SEARCH_CHAR_CANDIDATES);
            TraceLog.log(Log.INFO, TAG, "initial searchcharcandidates" + mAvailableChars);
        }
        //Disable cut,copy,paste actions on edittext
        CustomActionMode customActionMode =  new CustomActionMode();
        mEditTextSearch.setCustomSelectionActionModeCallback(customActionMode);
        mEditTextSearch.setCustomInsertionActionModeCallback(customActionMode);
        mKeyboardHandler.postDelayed(() -> {
            mEditTextSearch.requestFocus();
            mEditTextSearch.requestFocusFromTouch();
            mEditTextSearch.setShowSoftInputOnFocus(true);
            loadKeyboard();
            setAvailableCharacters(mAvailableChars);
        }, SHOW_KEYBOARD_DELAY);
        mEditTextSearch.setOnEditorActionListener((v, actionId, event) -> {
            if ((event != null && (event.getKeyCode() == KeyEvent.KEYCODE_ENTER))
                    || (actionId == EditorInfo.IME_ACTION_DONE)) {
                mSearchString = mEditTextSearch.getText().toString();
                TraceLog.log(Log.INFO, TAG, "onEditorAction setOnEditorActionListener ");
                TraceLog.log(Log.INFO, TAG, "Message String is : " + mSearchString);
                if (!mSearchString.equals("")) {
                    mIsDonePressed = true;
                    getSearchChangeListener();
                } else {
                    TraceLog.log(Log.ERROR, TAG, "mSearchString is empty");
                    hideKeyboard();
                }
            }
            // Return true if you have consumed the action, else false.
            return false;
        });
        mEditTextSearch.setCustomSelectionActionModeCallback(null);
        mEditTextSearch.setLongClickable(false);
        mEditTextSearch.setTextIsSelectable(false);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Setting click listeners of the class
     * @param view : Object of view
     */
    @Override
    public void onClick(View view) {
        int viewId = view.getId();
        TraceLog.log(Log.INFO, TAG, "onClick viewId : " + viewId);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SEARCH_DIALOG_FRAG_ON_CLICK_VIEW_ID, viewId);
        if (viewId == R.id.linear_layout_cancelbtn) {
            //Dismiss dialog if keyboard is not active
            if (!isKeyboardActive()) {
                dismiss();
            }
            //Hide keyboard if keyboard is active and dismiss dialog
            //If keyboard is not active removes the keyboard load action from handler
            hideKeyboard();
        } else {
            TraceLog.log(Log.ERROR, TAG, "Default onClick");
        }
    }

    /**
     * @brief Method to dismiss the search dialog and keyboard.
     */
    @Override
    public void dismiss() {
        super.dismiss();
        TraceLog.log(Log.INFO, TAG, " DISMISS > HIDE KEYBOARD ");

    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.DISAPPEARING);
        TraceLog.entryLog();
    }

    /**
     * @brief onPause method to hide keyboard when Search Dialog Fragment goes to background
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        mFragmentLog.logOnPause();
        TraceLog.log(Log.INFO, TAG, "pause ");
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
     * @brief Overridden function called when the previously created view has been detached from
     *        the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        hideKeyboard();
        mEditTextSearch.removeTextChangedListener(this);
        mFragmentLog.logOnDestroyView();
        TraceLog.log(Log.INFO, TAG, "onDestroyView : ");
        super.onDestroyView();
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
        mSearchTextChangeListener = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Android lifecycle function onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        TraceLog.log(Log.INFO, TAG, "onDestroy");
    }

    /**
     * @brief Method to hide keyboard
     */
    public void hideKeyboard() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "hideKeyboard ");
        mKeyboardHandler.removeCallbacksAndMessages(null);
        if (mSearchTextChangeListener != null) {
            TraceLog.log(Log.INFO, TAG, "hide keyboard tearing search token ");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SEARCH_DIALOG_FRAG_HIDE_KEY);
            mSearchTextChangeListener.onHideKeyboard(mIsDonePressed);
        }
        if (isKeyboardActive()) {
            mKeyboardStatus = false;
            TraceLog.log(Log.INFO, TAG, " DISMISS > HIDE KEYBOARD ");
            String searchText = mEditTextSearch.getText().toString();
            TraceLog.log(Log.INFO, TAG, "searchText:" + searchText);
            InputMethodManager inputMethodManager = (InputMethodManager) mContext
                    .getSystemService(Context.INPUT_METHOD_SERVICE);
            if (inputMethodManager != null) {
                boolean status = inputMethodManager.hideSoftInputFromWindow(
                        mEditTextSearch.getWindowToken(), 0);
                if (!status) {
                    TraceLog.log(Log.WARN, TAG, "hideKeyboard failed...");
                    retryHideKeyboard(mContext, mEditTextSearch);
                } else {
                    TraceLog.log(Log.WARN, TAG, "hideKeyboard success...");
                    dismiss();
                }
            }
        } else {
            //Dismiss dialog if keyboard is not active
            dismiss();
        }
        TraceLog.exitLog();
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
        TraceLog.exitLog();
    }

    /**
     * @brief method call after text changed
     * @param editable : Editable object
     */
    @Override
    public void afterTextChanged(Editable editable) {
        if (mSearchTextChangeListener != null) {
            String enteredText = mEditTextSearch.getText().toString();
            TraceLog.log(Log.INFO, TAG, "SearchCharacterCandidates mSearchString : "
                    + enteredText);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SEARCH_DIALOG_FRAG_AFTER_TXT_CHNGD_ENTRD_TXT,
                    enteredText);
            mSearchTextChangeListener.onSearchCharacterChange(enteredText);
        }
    }

    /**
     * @brief method to set available keys
     * @param characters : array of characters from service
     */
    public void setAvailableCharacters(String characters) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, " characters : " + characters);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SEARCH_DIALOG_FRAG_SET_AVAIL_CHARAS, characters);
        //need to update the available the characters when getting the callback from browse list.
        mAvailableChars = characters;
        if (characters != null) {
            String availChar = characters.toLowerCase();
            //checking the uppercase string is duplicate or not
            for (char currentChar : characters.toUpperCase().toCharArray()) {
                if (!availChar.contains("" + currentChar)) {
                    availChar += currentChar;
                }
            }
            TraceLog.log(Log.INFO, TAG, " availChar : " + availChar);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SEARCH_DIALOG_FRAG_SET_AVAIL_CHARAS_TO_KB, availChar);
            MediaSmartKeyboardManager.getInstance().setSearchKeyboard(availChar.toCharArray());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Callback on page selected
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "SearchDialogFragment onPageSelected");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SEARCH_DIALOG_FRAG_PAGE_SELECTED);
        TraceLog.exitLog();
    }

    /**
     * @brief  Callback on page unselected
     */
    public void onPageUnSelected() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "SearchDialogFragment onPageUnSelected");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SEARCH_DIALOG_FRAG_PAGE_UNSELECTED);
        hideKeyboard();
        TraceLog.exitLog();
    }

    /**
     * @brief Interface for search text listener
     */
    public interface SearchTextChangeListener {

        /**
         * @brief Method to trigger keyword search.
         * @param textData : keyword data for searching
         */
        void onSearchTextChange(String textData);

        /**
         * @brief Method to trigger character change in intelligent keyboard.
         * @param searchData : search data entered on each key press
         */
        void onSearchCharacterChange(String searchData);

        /**
         * @brief Method to trigger hide keyboard change.
         * @param isDonePressed : done press status
         */
        void onHideKeyboard(boolean isDonePressed);

    }

    /**
     * @brief Set Change Listener for search
     * @param searchChangeListener : object of SearchTextChangeListener
     */
    public void setSearchChangeListener(SearchTextChangeListener searchChangeListener) {
        this.mSearchTextChangeListener = searchChangeListener;
    }

    /**
     * @brief Method to send search keyword
     */
    private void getSearchChangeListener() {
        TraceLog.entryLog();
        if (mSearchTextChangeListener != null) {
            TraceLog.log(Log.INFO, TAG, "mSearchString : " + mSearchString);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SEARCH_DIALOG_FRAG_SEARCH_STRING, mSearchString);
            mSearchTextChangeListener.onSearchTextChange(mSearchString);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load the keyboard
     */
    private void loadKeyboard() {
        TraceLog.entryLog();
        mKeyboardStatus = true;
        InputMethodManager inputMethodManager = (InputMethodManager) mContext
                .getSystemService(Context.INPUT_METHOD_SERVICE);
        if (inputMethodManager != null) {
            inputMethodManager.showSoftInput(mEditTextSearch, InputMethodManager.SHOW_IMPLICIT);
        }
        TraceLog.log(Log.INFO, TAG, "loadKeyboard : ");
        mEditTextSearch.addTextChangedListener(this);
        TraceLog.exitLog();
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

    @Override
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);
        PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.APPEARING);
    }
}