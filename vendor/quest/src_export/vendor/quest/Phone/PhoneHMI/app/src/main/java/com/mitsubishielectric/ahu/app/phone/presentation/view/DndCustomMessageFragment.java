/**
 * @file      DndCustomMessageFragment.java
 * @brief     Fragment class used to show custom message screen and edit the message.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    M Ganesh
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.content.Context;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.ActionMode;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.phone.BaseActivity;

import com.mitsubishielectric.ahu.app.phone.IRootUpdater;
import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.common.components.CustomSelectionActionModeCursor;
import com.mitsubishielectric.ahu.app.phone.domain.model.ListData;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceSettingsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.mitsubishielectric.ahu.libkeyboard.EditActionListener;

import java.util.Objects;

/**
 * @brief Class used to show custom message screen and edit the message also.
 */
public class DndCustomMessageFragment extends PhoneKeyboardDialogFragment implements View
        .OnClickListener, IDriverDistractionView, IProfileDetailsView,
        EditActionListener.OnKeyboardCloseClickListener, IRootUpdater, IBackPressView, IContactInfoCloseDialogue {

    /**
     * Ui components
     */
    private TextView mTextViewCustomMsg;
    private LinearLayout mLinearLayoutButtonClose;
    private View mViewLayoutSearch;

    /**
     * variable used for showing custom message edit view
     */
    private EditText mEditTxtCustomMessage;

    /**
     * Instance of IDeviceSettingsPresenter
     */
    private IDeviceSettingsPresenter mDeviceSettingsPresenter;

    /**
     * Instance of IDeviceDetailsPresenter
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * Instance of IDriverDistractionPresenter
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * Store a member variable for selected device information
     */
    private DeviceData mDeviceData;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Edit text length.
     */
    private int mTextLength;

    /**
     * Dnd default message
     */
    private String mDefaultMsg;

    /**
     * variable used for keyboard View
     */
    private boolean mIsKeyboardActive;

    /**
     * variable used for storing keyboard dismiss flag
     */
    private int mKeyboardDismissFlag = 0;

    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * instance of FragmentLog Log
     */
    private FragmentLog mFragmentLog;

    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogUtility;

    /**
     * Instance of IRefreshDndSettingsDialogListener
     */
    private IRefreshDndSettingsDialogListener mRefreshDndSettingsDialogListener;

    /**
     * Instance of IPhoneBookPresenter
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Variable for keeping the handler instnce.
     */
    private Handler mKeyboardHandler = new Handler();

    /**
     * @brief Constructor method of DndCustomMessageFragment class.
     */
    public DndCustomMessageFragment() {
        super();
        TraceLog.entryLog();
        setCancelable(false);
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mDeviceSettingsPresenter = DeviceSettingsPresenter.getInstance(getContext());
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                DndCustomMessageFragment.class.getSimpleName());
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its
     *        user interface view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                             onSaveInstanceState(Bundle)
     * @return View : Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        mDeviceDetailsPresenter.addProfileDeviceView(this);
        // After accepting the incoming call, this custom message screen is automatically destroyed
        // and again getting open.
        // we need to close this custom message screen while displaying the call tab in Phone module,
        // because devices tab is replaced with call tab.
        if (!mDeviceSettingsPresenter.getIsCustomMessageScreenActive()) {
            dismiss();
        }
        Objects.requireNonNull(getDialog().getWindow()).setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        View view = inflater.inflate(R.layout.fragment_phone_keypad_dialog, container, false);
        mContext = view.getContext();
        mScreenResolution = ScreenResolution.getInstance(mContext);
        setIdForUiComponents(view);
        loadUiComponents();
        mKeyboardHandler.postDelayed(() -> {
            loadKeyboard();
            initKeyboard();
        }, SHOW_KEYBOARD_DELAY);
        mDriverDistractionPresenter.addDdStateChangeListener(this);
        if (mDeviceSettingsPresenter != null) {
            ListData selectedListData = mDeviceSettingsPresenter.getSelectedDevice();
            mDeviceData = selectedListData.getDeviceData();
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceSettingsPresenter is null");
            mLogUtility.warn(PhoneHmiLogIds.DCMF_OCV_DVC_SETTINGS_PRSNTR_NULL);
        }
        if (mPhoneFragmentPresenter != null) {
            mPhoneFragmentPresenter.setContactListFragmentWithConstantSearch(this);
        }
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief This over-ride function will trigger once the particular view is created.
     * @param view : variable to hold view
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                             onSaveInstanceState(Bundle)
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onViewCreated(view, savedInstanceState);
        mLinearLayoutButtonClose.setOnClickListener(this);
        mEditTxtCustomMessage.setOnClickListener(this);
        if (mDeviceData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, mDeviceData.getCustomAutoReplyMessage());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "getAutoReplyMsgOption" + mDeviceData.getAutoReplyMsgOption());
            mLogUtility.info(PhoneHmiLogIds.PH_DND_ON_VIEW_DND_CUSTOM_MSG,
                    mDeviceData.getCustomAutoReplyMessage());
            mLogUtility.info(PhoneHmiLogIds.PH_DND_ON_VIEW_DND_MSG_OPTION,
                    mDeviceData.getAutoReplyMsgOption());
            // Fix for CACDF-30054 - Custom message need to be changed basis on
            // the language if user doesn't edited custom message.

            // This if case is to check default option is selected in auto reply
            if (mDeviceData.getAutoReplyMsgOption() == DeviceData
                    .AUTO_REPLY_DEFAULT_MESSAGE) {
                mDefaultMsg = PhoneUtilities
                        .getResourceString(getActivity(),
                                PhoneStringConstants.DndDefaultMessage.DND_AUTO_REPLY_DEFAULT_MESSAGE);
                mDeviceData.setDefaultAutoReplyMessage(mDefaultMsg);
                mDeviceSettingsPresenter.setAutoReplyMessage(mDeviceData);
            }
            // Fix for CACDF-30054 - Custom message need to be changed basis on
            // the language if user doesn't edited custom message.

            // This if case is to check whether user has edited the custom message
            if (mDeviceData.getCustomAutoReplyMessage()
                    .equalsIgnoreCase(PhoneHmiConstants.CUSTOM_AUTO_DND_MSG)) {
                mDefaultMsg = PhoneUtilities
                        .getResourceString(mContext,
                                PhoneStringConstants.DndDefaultMessage.DND_AUTO_REPLY_DEFAULT_MESSAGE);
                mEditTxtCustomMessage.setText(mDefaultMsg);
                if (mDeviceSettingsPresenter != null) {
                    mDeviceData.setDefaultAutoReplyMessage(mDefaultMsg);
                    mDeviceSettingsPresenter.setAutoReplyMessage(mDeviceData);
                }
            } else {
                mEditTxtCustomMessage.setText(mDeviceData.getCustomAutoReplyMessage());
            }
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDefaultMsg -:" + mDefaultMsg);
            mEditTxtCustomMessage.setSelection(mEditTxtCustomMessage.getText().length());
            mLogUtility.info(PhoneHmiLogIds.DND_CUSTOM_MSG_FRAGMENT_CUSTOM_TEXT, "custom text : "
                    + mEditTxtCustomMessage.getText().toString());
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceData is null");
            mLogUtility.warn(PhoneHmiLogIds.DCMF_OVC_MDVC_DATA_NULL);
        }
        view.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect r = new Rect();
                view.getWindowVisibleDisplayFrame(r);
                int heightDiff = view.getRootView().getHeight() - r.height();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Height Diff: " + heightDiff);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "View Height:"
                        + PhoneHmiConstants.KEYBOARD_SHOWN_DIFF_VALUE * view.getRootView().getHeight());
                if (heightDiff > PhoneHmiConstants.KEYBOARD_SHOWN_DIFF_VALUE * view.getRootView().getHeight()) {
                    if (mScreenResolution != null) {
                        int screenSize = mScreenResolution.getScreenSize();
                        if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                            mIsKeyboardActive = false;
                        } else {
                            mIsKeyboardActive = true;
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Height Diff is less");
                    mIsKeyboardActive = false;
                }
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set xml id's for Ui components.
     * @param view : View object for the fragment's UI.
     */
    private void setIdForUiComponents(@NonNull View view) {
        TraceLog.entryLog();
        mViewLayoutSearch = view.findViewById(R.id.view_layout_search);
        mTextViewCustomMsg = view.findViewById(R.id.text_view_custom_message);
        mEditTxtCustomMessage = view.findViewById(R.id.edit_text_custom_message);
        mLinearLayoutButtonClose = view.findViewById(R.id.image_view_custom_message_close_layout);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set Ui components.
     */
    private void loadUiComponents() {
        TraceLog.entryLog();
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            mViewLayoutSearch.setVisibility(View.VISIBLE);
        }
        mTextViewCustomMsg.setVisibility(View.VISIBLE);
        mTextViewCustomMsg.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.DndCustomMessage.DND_SETTINGS_CUSTOM_MESSAGE));
        //RACDF-2110 : Fix for text focus.
        mEditTxtCustomMessage.requestFocus();
        mEditTxtCustomMessage.requestFocusFromTouch();
        mEditTxtCustomMessage.setShowSoftInputOnFocus(true);
        //CACDF-84290 : disable double tap edit text selection
        mEditTxtCustomMessage.setCustomInsertionActionModeCallback(new CustomSelectionActionModeCursor());
        mEditTxtCustomMessage.setCustomSelectionActionModeCallback(new ActionMode.Callback() {
            @Override
            public boolean onCreateActionMode(ActionMode actionMode, Menu menu) {
                //CACDF-84290 : to prevent the menu from appearing
                menu.clear();
                return false;
            }

            @Override
            public boolean onPrepareActionMode(ActionMode actionMode, Menu menu) {
                //CACDF-84290 : to prevent the menu from appearing
                menu.clear();
                return false;
            }

            @Override
            public boolean onActionItemClicked(ActionMode actionMode, MenuItem menuItem) {
                return false;
            }

            @Override
            public void onDestroyActionMode(ActionMode actionMode) {
                //do nothing
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method
     * @param context : Instance of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof BaseActivity) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Valid context");
            mLogUtility.info(PhoneHmiLogIds.DND_CUSTOM_MSG_FRAGMENT_VALID_CONTEXT);
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid context");
            mLogUtility.info(PhoneHmiLogIds.DND_CUSTOM_MSG_FRAGMENT_INVALID_CONTEXT);
        }
    }


    /**
     * @brief  Method to handle configuration change
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        if (mLinearLayoutButtonClose != null) {
            mLinearLayoutButtonClose.performClick();
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method used to init custom keyboard.
     */
    private void initKeyboard() {
        TraceLog.entryLog();
        // Listener for LatinKeyboardView's Keyboard actions
        mEditTxtCustomMessage.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if ((event != null && (event.getKeyCode() == KeyEvent.KEYCODE_ENTER))
                        || (actionId == EditorInfo.IME_ACTION_DONE)) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Message String is "
                            + mEditTxtCustomMessage.getText().toString().trim() + "View: " + v);
                    mLogUtility.info(PhoneHmiLogIds.DND_CUSTOM_MESSAGE_FRAGMENT_INIT_KEYBOARD_EDIT_TXT_CUSTOM_MESSAGE,
                            mEditTxtCustomMessage.getText().toString().trim());
                    onSubmitClick();
                }
                // Return true if you have consumed the action, else false.
                return false;
            }
        });
        TraceLog.exitLog();
    }

    /**
     * Method to load keyboard
     */
    private void loadKeyboard() {
        TraceLog.entryLog();
        if (getActivity() != null) {
            InputMethodManager inputMethodManager = (InputMethodManager) Objects.requireNonNull(getActivity())
                    .getSystemService(Context.INPUT_METHOD_SERVICE);
            if (inputMethodManager != null) {
                mIsKeyboardActive = true;
                inputMethodManager.toggleSoftInput(InputMethodManager.SHOW_FORCED,
                        InputMethodManager.HIDE_IMPLICIT_ONLY);
                mLogUtility.info(PhoneHmiLogIds.PH_DND_LOAD_KEYBOARD);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PH_DND_LOAD_KEYBOARD_ELSE, "inputMethodManager null");
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PH_DND_LOAD_KEYBOARD_ELSE, "context null");
        }
        TraceLog.exitLog();
    }

    /**
     * Method to hide keyboard
     */
    private void hideKeyboard() {
        TraceLog.entryLog();
        mKeyboardHandler.removeCallbacksAndMessages(null);
        if (getContext() != null) {
            InputMethodManager inputMethodManager = (InputMethodManager)
                    getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (inputMethodManager != null) {
                boolean status = inputMethodManager.hideSoftInputFromWindow(
                        mEditTxtCustomMessage.getWindowToken(), PhoneHmiConstants.KEYBOARD_HIDDEN_FLAG);
                if (status) {
                    mLogUtility.info(PhoneHmiLogIds.PH_DND_HIDE_KEYBOARD);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Search hideKeyboard hide invoked ");
                    dismiss();
                } else {
                    retryHideKeyboard(mContext, mEditTxtCustomMessage);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Search hideKeyboard failed");
                    mLogUtility.warn(PhoneHmiLogIds.PH_DND_HIDE_KEYBOARD_ELSE, "hideKeyboard failed");
                }
            } else {
                dismiss();
                mLogUtility.warn(PhoneHmiLogIds.PH_DND_HIDE_KEYBOARD_ELSE, "inputMethodManager null");
            }
        } else {
            dismiss();
            mLogUtility.warn(PhoneHmiLogIds.PH_DND_HIDE_KEYBOARD_ELSE, "context null");
        }
        mIsKeyboardActive = false;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle click events of DND custom message layout components.
     * @param view : Instance of view
     */
    @Override
    public void onClick(@NonNull View view) {
        TraceLog.entryLog();
        String text = mEditTxtCustomMessage.getText().toString();
        mTextLength = text.length();
        TraceLog.log(Log.DEBUG, PhoneHmiConstants.TAG, "mTextLength = " + mTextLength);
        mLogUtility.info(PhoneHmiLogIds.DND_CUSTOM_MESSAGE_FRAGMENT_ON_CLICK_TEXT_LENGTH,
                mTextLength, "mTextLength = " + mTextLength);
        int id = view.getId();
        if (id == R.id.image_view_custom_message_close_layout) {
            onCloseButtonClick();
        } else if (id == R.id.edit_text_custom_message) {
            int cursorPosition = mEditTxtCustomMessage.getSelectionStart();
            mEditTxtCustomMessage.setSelection(cursorPosition);
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mIsKeyboardActive:DndonClick"
                    + mIsKeyboardActive);
            if (!mIsKeyboardActive) {
                loadKeyboard();
            }
        } else {
            //Do Nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to Handle back space press event.
     */
    public void onKeyBoardBackSpacePress() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mTextLength : " + mTextLength);
        mLogUtility.info(PhoneHmiLogIds.DND_CUSTOM_MESSAGE_FRAGMENT_ON_KEYBOARD_BACK_SPACE_PRESS_TEXT_LENGTH,
                mTextLength, "mTextLength = " + mTextLength);
        TraceLog.entryLog();
        int cursorPosition = mEditTxtCustomMessage.getSelectionStart();
        String fullName = mEditTxtCustomMessage.getText().toString();
        String cursorLeftNumber = fullName.substring(PhoneHmiConstants.CUSTOM_DND_MESSAGE_BEGIN_INDEX,
                cursorPosition);
        String cursorRightNumber = fullName.substring(cursorPosition, fullName.length());
        if (cursorLeftNumber.length() >= PhoneHmiConstants.CUSTOM_DND_MESSAGE_FIRST_INDEX) {
            fullName = cursorLeftNumber.substring(PhoneHmiConstants.CUSTOM_DND_MESSAGE_BEGIN_INDEX,
                    cursorLeftNumber.length() - PhoneHmiConstants
                            .CUSTOM_DND_MESSAGE_FIRST_INDEX) + cursorRightNumber;
            cursorPosition -= PhoneHmiConstants.CUSTOM_DND_MESSAGE_FIRST_INDEX;
        }
        //If the edit text is auto filled with search result, then it need to be cleared.
        mEditTxtCustomMessage.setText(fullName);
        mEditTxtCustomMessage.setSelection(cursorPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when the dialog is dismissed.
     */
    @Override
    public void dismiss() {
        TraceLog.entryLog();
        super.dismiss();
        mLogUtility.info(PhoneHmiLogIds.PH_DND_DISMISS);
        mDriverDistractionPresenter.removeDdStateChangeListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when the dialog is open.
     */
    @Override
    public void onResume() {
        super.onResume();
        mPhoneBookPresenter.addBackPressListener(this);
    }

    /**
     * @brief This is an overridden method called when fragment is no longer in the foreground.
     */
    @Override
    public void onPause() {
        super.onPause();
        mPhoneBookPresenter.removeBackPressListener(this);
        hideKeyboard();
        if (mDeviceSettingsPresenter != null) {
            mDeviceSettingsPresenter.setIsCustomMessageScreenActive(false);
        }
        dismiss();
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from
     *        the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        mDeviceDetailsPresenter.removeProfileDeviceView(this);
        if (mPhoneFragmentPresenter != null) {
            mPhoneFragmentPresenter.removeContactListFragmentWithConstantSearch(this);
        }
        hideKeyboard();
        dismiss();
        TraceLog.exitLog();
    }

    /**
     * @brief Override method to change the driver distraction status .
     * @param judgementType : judgementType Type of Driver Distraction is 3
     * @param state : State of Driver Distraction zero/one
     */
    @Override
    public void onDdStateChanged(int judgementType, int state) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: "
                + judgementType + "   JudgementState: " + state);
        mLogUtility.info(PhoneHmiLogIds.DND_CUSTOM_MESSAGE_FRAGMENT_ON_DD_STATE_CHANGED_JUDGEMENT_STATE,
                new Integer[] {judgementType, state},
                "JudgementType: " + judgementType + "   JudgementState: " + state);

        if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
            onCloseButtonClick();
        } else {
            // Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to add the DismissListener.
     * @param listener : DND settings details view class reference
     */
    public void addDismissListener(@NonNull IOnDismissListener listener) {
        TraceLog.entryLog();
        super.addDismissListener(listener);
        TraceLog.exitLog();
    }

    /**
     * @brief The function is to add the RefreshDndSettingsDialogListener.
     * @param refreshDndSettingsDialogListener : RefreshDndSettingsDialogListener view class reference
     */
    public void addRefreshSettingListener(IRefreshDndSettingsDialogListener refreshDndSettingsDialogListener) {
        TraceLog.entryLog();
        mRefreshDndSettingsDialogListener = refreshDndSettingsDialogListener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to close keyboard
     */
    @Override
    public void onKeyboardCloseClick() {
        // Do nothing
    }

    /**
     * @brief Method to handle the click of submit button.
     */
    private void onSubmitClick() {
        TraceLog.entryLog();
        if (mDeviceSettingsPresenter != null && mDeviceData != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mEditTxtCustomMessage -:"
                    + mEditTxtCustomMessage.getText().toString());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDefaultMsg -:"
                    + mDefaultMsg);
            mLogUtility.info(PhoneHmiLogIds.PH_DND_SUBMIT_CLICK_CUSTOM_MSG,
                    mEditTxtCustomMessage.getText().toString());
            mLogUtility.info(PhoneHmiLogIds.PH_DND_SUBMIT_CLICK_DEFAULT_MSG, mDefaultMsg);
            // This if case is to check whether user has edited the custom message
            // and compare custom message and default message.if both messages are different
            // then only we need to update custom message in DB
            if (mEditTxtCustomMessage.getText().toString().trim().equals(mDefaultMsg)) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mEditTxtCustomMessage -:"
                        + mEditTxtCustomMessage.getText().toString());
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mEditTxtCustomMessage -:"
                        + mEditTxtCustomMessage.getText().toString());
                mDeviceData.setCustomAutoReplyMessage(mEditTxtCustomMessage.getText().toString());
                mDeviceSettingsPresenter.setAutoReplyMessage(mDeviceData);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "DeviceSettingsPresenter"
                    + " or mDeviceData is null");
            mLogUtility.warn(PhoneHmiLogIds.DCMF_OSC_DVC_SETTINGS_PRSNTR_MDVC_DATA_NULL);
        }
        onCloseButtonClick();
        mLogUtility.info(PhoneHmiLogIds.PH_DND_SUBMIT_CLICK);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle the click of close button.
     */
    private void onCloseButtonClick() {
        TraceLog.entryLog();
        hideKeyboard();
        mDeviceSettingsPresenter.setIsCustomMessageScreenActive(false);
        // this function call will update the DndSettingListFragment after DndCustomMessageFragment close
        if (mRefreshDndSettingsDialogListener != null) {
            mRefreshDndSettingsDialogListener.refreshDndSettingsDialog();
        }
        dismiss();
        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to get the Hfp connection status changed.
     * @param deviceId : Paired device details.
     * @param status : Hfp status.
     */
    @Override
    public void onHfpStatusChanged(String deviceId, int status) {
        TraceLog.entryLog();
        if (mDeviceData != null) {
            mLogUtility.info(PhoneHmiLogIds.DND_CUSTOM_ON_HFP_STATUS_CHANGED_STATUS, status);
            mLogUtility.info(PhoneHmiLogIds.DND_CUSTOM_ON_HFP_STATUS_CHANGED_DEV_ID, deviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DndCustom_OnHfp_Status" + status);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DndCustom_OnHfp_Dev_Id" + deviceId);
            String selectedDeviceId = mDeviceData.getDeviceId();
            if (selectedDeviceId != null && selectedDeviceId.equals(deviceId)
                    && status == PhoneHmiConstants.FUNCTION_STATE_DISCONNECT) {
                mLogUtility.info(PhoneHmiLogIds.DND_CUSTOM_ON_HFP_STATUS_CHANGED_SELECTED_DEV_ID,
                        selectedDeviceId);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DndCustom_OnHfp_Selected_Dev_Id"
                        + selectedDeviceId);
                onCloseButtonClick();
                // Closing DND settings screen since all options will be greyed out when HFP is disconnected
                if (mDeviceDetailsPresenter.getDndDialogPopupStatus() != null) {
                    mDeviceDetailsPresenter.getDndDialogPopupStatus().closeDndSettingsDialog();
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                            "Instance of DndSettingsListFragment null");
                    mLogUtility.warn(PhoneHmiLogIds.DND_CUSTOM_DND_SETTINGS_INSTANCE_NULL);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "mDeviceData null:");
            mLogUtility.warn(PhoneHmiLogIds.DND_CUSTOM_ON_HFP_DEVICEDATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief The function is used to get the A2dp connection status changed.
     * @param deviceId : Paired device details.
     * @param status : A2dp status.
     */
    @Override
    public void onA2dpStatusChanged(String deviceId, int status) {
        //Do nothing
    }

    /**
     * @brief The function is used to get the AVRCP connection status changed.
     * @param deviceId : Paired device details.
     * @param status : Avrcp status.
     */
    @Override
    public void onAvrcpStatusChanged(String deviceId, int status) {
        //Do nothing
    }

    /**
     * @brief The function is used to get the Projection connection status changed.
     * @param deviceId : Paired device details.
     * @param status : Projection status.
     * @param projectionType : type of projection used.
     */
    @Override
    public void onProjectionStatusChanged(String deviceId, int status, int projectionType) {
        //Do nothing
    }

    /**
     * @brief Function to notify hard key back press
     */
    @Override
    public void onBackPressed() {
        TraceLog.entryLog();
        onCloseButtonClick();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to be invoked to remove ContactListFragmentWithConstantSearch
     */
    @Override
    public void removeContactListFragmentWithConstantSearch() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.DND_CUSTOM_MESSAGE_FRAGMENT_CLOSE);
        onBackPressed();
        TraceLog.exitLog();
    }
}
