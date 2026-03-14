/**
 * @file WiFiMessageFragment.java
 * @brief Class to display WiFi messages screens
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED.
 * @author Nimitha
 */

package com.mitsubishielectric.ahu.app.wificlientsettings.presentation.view;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.wificlientsettings.R;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsHmiConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsLogIds;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsStringConstants;
import com.mitsubishielectric.ahu.app.wificlientsettings.common.WifiClientSettingsUtilities;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.IWiFiDetailsPresenter;
import com.mitsubishielectric.ahu.app.wificlientsettings.presentation.presenter.WiFiDetailsPresenter;
import com.mitsubishielectric.ahu.efw.lib.ddcontrol.ERestrictionState;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.libkeyboard.SmartKeyboard;

import java.util.Objects;

/**
 * @brief Class to display WiFi messages screens
 */
public class PasswordEntryFragment extends Fragment implements View.OnClickListener,
        IKeyBoardListener, IDriverDistractionView, IExternalInputKeyView {
    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility;

    /**
     * Ui components
     */
    private RelativeLayout mImageViewCloseLayout;
    private RelativeLayout mImageViewBackSpaceLayout;
    private EditText mEditTextPassword;
    private TextView mTextViewEnterpassword;
    private LinearLayout mMainLayout;


    /**
     * Instance of IWiFiDetailsPresenter.
     */
    private IWiFiDetailsPresenter mWiFiDetailsPresenter;

    /**
     * Storing network name.
     */
    private String mNetworkName;

    /**
     * Storing network security.
     */
    private int mNetworkSecurity;

    /**
     * variable used for mMessenger
     */
    private Messenger mMessenger;

    /**
     * Boolean value to denote bind status.
     */
    private boolean mBindStatus = false;

    /**
     * variable used for store available characters
     */
    private char[] mAvailableChars = null;

    /**
     * @brief ServiceConnection class used to handle service connection events to SmartKeyboard service.
     */
    private ServiceConnection mServiceConnection = new ServiceConnection() {

        /**
         * @brief Method used to handle when the service has been disconnected.
         * @param name : Instance of Component name.
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mMessenger = null;
            mBindStatus = false;
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_PASSWORDENTRY_DIALOG_SMARTKEYBOARD_SERVICEDISCONNECTED,
                    "onServiceDisconnected");
            TraceLog.exitLog();
        }

        /**
         * @brief Method used to handle when the service has been connected.
         * @param name : Instance of Component name.
         * @param service : Instance of IBinder.
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            TraceLog.entryLog();
            if (service != null) {
                mMessenger = new Messenger(service);
                getAvailableCharacters();
                mBindStatus = true;
            } else {
                mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_PASSWORDENTRY_DIALOG_SMARTKEYBOARD_SERVICECONNECTED,
                        "mVehiclePowerManager is null");
            }
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_PASSWORDENTRY_DIALOG_SMARTKEYBOARD_SERVICECONNECTED,
                    "onServiceConnected");
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Handler class for driver distraction related events.
     */
    public class ResponseHandler extends Handler {
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            int respCode = msg.what;
            switch (respCode) {
                case SmartKeyboard.MessageId.MSG_GETTING_AVAILABLE_CHARS:
                    mAvailableChars = msg.getData().getCharArray(SmartKeyboard.KeyId.KEY_AVAILABLE_CHARS);
                    if (isAdded()) {
                        String passwordEntered = mEditTextPassword.getText().toString().trim();
                        if (passwordEntered == null || passwordEntered.length()
                                < WifiClientSettingsHmiConstants.PASSWORD_LENGTH) {
                            onDoneKeyEnable(false);
                        } else {
                            onDoneKeyEnable(true);
                        }
                    }
                    break;
                default:
                    //do nothing
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *     view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                          onSaveInstanceState(Bundle)
     * @return Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        View view = inflater.inflate(R.layout.fragment_dialog_password_entry, container, false);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.WIFI_CLIENT_STNGS_SRV_FUNCTION_ID);
        mImageViewCloseLayout = view.findViewById(R.id.layout_image_button_close);
        mImageViewBackSpaceLayout = view.findViewById(R.id.layout_image_backspace);
        mEditTextPassword = view.findViewById(R.id.edit_text_password);
        mMainLayout = view.findViewById(R.id.linear_layout_wifi_password_entry);


        int mScreenSize = WifiClientSettingsUtilities.getScreenSize(getContext());

        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            // Do Nothing
        } else {
            mTextViewEnterpassword = view.findViewById(R.id.text_enter_password);
            mTextViewEnterpassword.setText(WifiClientSettingsUtilities
                    .getResourceString(getContext(), WifiClientSettingsStringConstants
                            .TEXT_ENTER_PASS_WORD));
        }
        mNetworkName = getArguments().getString("networkName");
        String mNetworkPassword = getArguments().getString("networkPassword");
        mLogUtility.info(WifiClientSettingsLogIds.WC_PEF_NETWORKSECRTY,
                WifiClientSettingsHmiConstants.TAG,
                "mNetworkSecurity in PEF: " + mNetworkSecurity);
        mNetworkSecurity = getArguments().getInt("networkSecurity");
        if (mNetworkPassword != null) {
            mEditTextPassword.setText(mNetworkPassword);
        }
        mEditTextPassword.setOnEditorActionListener(new PasswordEditorAction());
        mEditTextPassword.setOnKeyListener(new PasswordKeyListener());
        mEditTextPassword.requestFocus();
        mWiFiDetailsPresenter = WiFiDetailsPresenter.getInstance();
        mWiFiDetailsPresenter.initialize(this.getContext());
        mEditTextPassword.setSelection(mEditTextPassword.getText().length());
        mImageViewBackSpaceLayout.setOnClickListener(this);
        mImageViewCloseLayout.setOnClickListener(this);
        mMainLayout.setOnClickListener(this);
        initKeyboard();
        onConnectToService();
        TraceLog.exitLog();

        return view;
    }

    /**
     * @brief Method used to connect SmartKeyboard service.
     */
    public void onConnectToService() {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_CONNECT_SMARTKEYBOARD_SERVICE);
        Intent intentConnection = new Intent();
        intentConnection.setClassName(SmartKeyboard.Config.PACKAGE_NAME, SmartKeyboard.Config.CLASS_NAME);
        getActivity().bindService(intentConnection, mServiceConnection,
                Context.BIND_AUTO_CREATE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used enable or disable done button key in keyboard..
     * @param isEnableKey : Boolean for enable or disable keyboard done button.
     */
    @Override
    public void onDoneKeyEnable(Boolean isEnableKey) {
        Bundle bundle = new Bundle();
        mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_PASSWORDENTRY_DIALOG_SMARTKEYBOARD_DONE_BUTTON,
                "onDoneKeyEnable " + isEnableKey);
        if (mAvailableChars != null) {
            bundle.putCharArray(SmartKeyboard.KeyId.KEY_AVAILABLE_CHARS, mAvailableChars);
            int[] availableSpecialChars;
            if (isEnableKey) {
                availableSpecialChars = new int[]{SmartKeyboard.Codes.CODE_DELETE,
                                                  SmartKeyboard.Codes.CODE_SHIFT,
                                                  SmartKeyboard.Codes.CODE_DONE,
                                                  SmartKeyboard.Codes.CODE_SWITCH_ALPHA_SYMBOL,
                                                  SmartKeyboard.Codes.CODE_LANGUAGE_SWITCH};
                mLogUtility.info(WifiClientSettingsLogIds
                                .WCMANAGER_PASSWORDENTRY_DIALOG_SMARTKEYBOARD_DONE_BUTTON_ADDED,
                        "Done button added");
            } else {
                availableSpecialChars = new int[]{SmartKeyboard.Codes.CODE_DELETE,
                                                  SmartKeyboard.Codes.CODE_SHIFT,
                                                  SmartKeyboard.Codes.CODE_SWITCH_ALPHA_SYMBOL,
                                                  SmartKeyboard.Codes.CODE_LANGUAGE_SWITCH};
                mLogUtility.info(WifiClientSettingsLogIds
                                .WCMANAGER_PASSWORDENTRY_DIALOG_SMARTKEYBOARD_DONE_BUTTON_REMOVED,
                        "Done button removed");
            }
            bundle.putIntArray(SmartKeyboard.KeyId.KEY_AVAILABLE_SPECIAL_CODES, availableSpecialChars);
            Message msg = Message.obtain(null, SmartKeyboard.MessageId.MSG_SETTING_AVAILABLE_CHARS);
            msg.setData(bundle);
            mLogUtility.warn(WifiClientSettingsLogIds
                            .WCMANAGER_PASSWORDENTRY_DIALOG_SMARTKEYBOARD_DONE_BUTTON_AVLBLE_SPCL_CHAR,
                    "availableSpecialChars " + availableSpecialChars);
            try {
                mMessenger.send(msg);
                mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_PASSWORDENTRY_DIALOG_DONEKEYENABLE_METHOD_EXCEPTION,
                        "mMessenger message sent ");
            } catch (RemoteException exception) {
                mLogUtility.error(
                        WifiClientSettingsLogIds.WCMANAGER_PASSWORDENTRY_DIALOG_DONEKEYENABLE_METHOD_EXCEPTION,
                        exception.getMessage() + " " + exception);
            }
        }
    }

    /**
     * @brief Overridden method used to set click listeners for Ui components.
     * @param view : Instance of View
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        if (view != null) {
            switch (view.getId()) {
                case R.id.layout_image_backspace:
                    mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
                    mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_PASSWORD_ENTRY_LYT_IMG_BCK_SPCE,
                            "unhandled button click",
                            WifiClientSettingsHmiConstants.TAG
                                    + " UserInteraction_PasswordEntryFragment layout_image_backspace reschedule");
                    onKeyBoardBackSpacePress();
                    break;
                case R.id.layout_image_button_close:
                    mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
                    mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_PASSWORD_ENTRY_LYT_BTN_CLSE,
                            "unhandled button click",
                            WifiClientSettingsHmiConstants.TAG
                                    + " UserInteraction_PasswordEntryFragment "
                                    + "layout_image_button_close reschedule");
                    hideKeyboard();
                    dismiss();
                    break;
                case R.id.linear_layout_wifi_password_entry:
                    mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
                    mLogUtility.warn(WifiClientSettingsLogIds
                                    .WCMANAGER_PASSWORD_ENTRY_LYT_WIFI_PSWD_ENTY,
                            "unhandled button click",
                            WifiClientSettingsHmiConstants.TAG
                                    + " UserInteraction_PasswordEntryFragment"
                                    + " linear_layout_wifi_password_entry reschedule");
                    break;
                default:
                    mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
                    mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_PASSWORDEMTRY_DIALOG_UNHANDLED_CLICK,
                            "unhandled button click",
                            WifiClientSettingsHmiConstants.TAG + " unhandled button click");
                    break;
            }
        } else {
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_PWD_ENTRY_DIALOG_UNHDNLD_CLK_VIEW_NULL,
                    "unhandled button click",
                    WifiClientSettingsHmiConstants.TAG
                            + " View is null!");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to close the popup.
     */
    private void connectWiFiNetwork(String password) {
        TraceLog.entryLog();
        mWiFiDetailsPresenter.connectWiFiNetwork(mNetworkName,
                password, mNetworkSecurity);
        hideKeyboard();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify HMI when vehicle starts moving.
     * @param state : state of DriverDistraction RESTRICTED/NOT_RESTRICTED
     */
    @Override
    public void onVehicleMotionStateChanged(ERestrictionState state) {
        TraceLog.entryLog();
        if (state == ERestrictionState.RESTRICTED) {
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_PWDENTRYFRAG_ON_VEHICLE_MOTION_STATE_CHANGED,
                    "onVehicleMotionStateChanged",
                    WifiClientSettingsHmiConstants.TAG
                            + " onVehicleMotion Password entry");
            hideKeyboard();
        } else {
            //Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Class to handle key event listener
     */
    private class PasswordKeyListener implements View.OnKeyListener {

        @Override
        public boolean onKey(View v, int keyCode, KeyEvent event) {
            if (event != null && event.getKeyCode() == SmartKeyboard.Codes.CODE_LANGUAGE_CHANGED) {
                getAvailableCharacters();
            }
            mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_PASSWORDEMTRY_DIALOG_UNHANDLED_CLICK,
                    WifiClientSettingsHmiConstants.TAG
                            + "UserInteraction_PasswordEntryFragment PasswordKeyListener onKey reschedule");
            return false;
        }
    }

    /**
     * @brief Class to handle editor action listener
     */
    private class PasswordEditorAction implements TextView.OnEditorActionListener {

        /**
         * @brief Method to handle editor action
         * @param view : Instance of text view
         * @param actionId : action id
         * @param event : Instance of key event
         * @return boolean : status of operation
         */
        @Override
        public boolean onEditorAction(TextView view, int actionId, KeyEvent event) {
            TraceLog.entryLog();
            mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_PWDENTRYFRAG_ON_EDITOR_ACTION,
                    "actionId: " + actionId + "KeyEvent: " + event
                            + "UserInteraction_PasswordEntryFragment keyboardclick reschedule");
            mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
            if ((event != null && (event.getKeyCode() == KeyEvent.KEYCODE_ENTER))
                    || (actionId == EditorInfo.IME_ACTION_DONE)) {
                if (mEditTextPassword.getText() != null
                        && mEditTextPassword.getText().length() >= WifiClientSettingsHmiConstants.PASSWORD_LENGTH) {
                    mLogUtility.info(WifiClientSettingsLogIds.WCMANAGER_PWDENTRYFRAG_ON_EDITOR_ACTION,
                            "Done button pressed");
                    onChangeClick();
                    hideKeyboard();
                    dismiss();
                } else {
                    hideKeyboard();
                    dismiss();
                }
                mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
                mLogUtility.warn(WifiClientSettingsLogIds.WCMANAGER_PWDENTRYFRAG_ON_EDITOR_ACTION,
                        "UserInteraction_PasswordEntryFragment keyboardclick reschedule");
            }
            TraceLog.exitLog();
            return false;
        }

        /**
         * @brief Method implementing action on CHANGE button click
         */
        public void onChangeClick() {
            TraceLog.entryLog();
            String passwordEntered = mEditTextPassword.getText().toString().trim();
            if (passwordEntered.length() >= WifiClientSettingsHmiConstants.PASSWORD_LENGTH) {
                mLogUtility.info(WifiClientSettingsLogIds.WC_PWDENTRYFRAG_PASSWORD_SUBMIT);
                connectWiFiNetwork(passwordEntered);
            } else {
                mLogUtility.warn(WifiClientSettingsLogIds.WC_PWDENTRYFRAG_PASSWORD_SUBMIT,
                        "No letters entered");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to hide keyboard
     */
    public void hideKeyboard() {
        TraceLog.entryLog();
        if (getActivity() != null) {
            InputMethodManager imm = (InputMethodManager) Objects.requireNonNull(getActivity())
                    .getSystemService(Activity.INPUT_METHOD_SERVICE);
            View focusedView = getActivity().getCurrentFocus();
            if (focusedView != null) {
                if (imm != null) {
                    imm.hideSoftInputFromWindow(focusedView.getWindowToken(), 0);
                    mLogUtility.info(WifiClientSettingsLogIds.WC_PWDENTRYFRAG_HIDEKEYBOARD);
                } else {
                    mLogUtility.info(WifiClientSettingsLogIds.WC_PWDENTRYFRAG_HIDEKEYBOARD_IMM_NULL);
                }
            } else {
                mLogUtility.info(WifiClientSettingsLogIds.WC_PWDENTRYFRAG_HIDEKEYBOARD_FOCUSEDVIEW_NULL);
            }
        } else {
            mLogUtility.info(WifiClientSettingsLogIds.WC_PWDENTRYFRAG_HIDEKEYBOARD_GETACTIVITY_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get available keyboard char from the service side.
     */
    private void getAvailableCharacters() {
        mLogUtility.info(WifiClientSettingsLogIds.WC_GETAVAILABLECHARACTETERS);
        Message msg = Message.obtain(null, SmartKeyboard.MessageId.MSG_GETTING_AVAILABLE_CHARS);
        msg.replyTo = new Messenger(new ResponseHandler());
        try {
            mMessenger.send(msg);
        } catch (RemoteException exception) {
            mLogUtility.error(
                    WifiClientSettingsLogIds.WCMANAGER_PASSWORDENTRY_DIALOG_GETAVAILABLECHARS_KEYBOARD_METHOD_EXCEPTION,
                    exception.getMessage() + " " + exception);
        }
    }

    /**
     * @brief Method used to init custom keyboard.
     */
    private void initKeyboard() {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_PWDENTRYFRAG_INITKEYBOARD);
        WifiClientSettingsTextWatcher mWifiClientSettingsTextWatcher
                = new WifiClientSettingsTextWatcher();
        if (mWifiClientSettingsTextWatcher != null) {
            mWifiClientSettingsTextWatcher.setmKeyBoardListener(this);
        }
        mEditTextPassword.setOnEditorActionListener(new PasswordEditorAction());
        mEditTextPassword.setOnKeyListener(new PasswordKeyListener());
        mEditTextPassword.addTextChangedListener(mWifiClientSettingsTextWatcher);
        TraceLog.exitLog();
    }

    /**
     * @brief : Method used to Handle back space press event.
     */
    public void onKeyBoardBackSpacePress() {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_KEYBOARD_BACKSPACE_PRESSED);
        int cursorPosition = mEditTextPassword.getSelectionStart();
        String fullName = mEditTextPassword.getText().toString();
        String cursorLeftNumber = fullName.substring(0, cursorPosition);
        String cursorRightNumber = fullName.substring(cursorPosition, fullName.length());
        if (cursorLeftNumber.length() >= 1) {
            fullName = cursorLeftNumber.substring(0,
                    cursorLeftNumber.length() - 1) + cursorRightNumber;
            cursorPosition -= 1;
        }
        //If the edit text is auto filled with search result, then it need to be cleared.
        mEditTextPassword.setText(fullName);
        mEditTextPassword.setSelection(cursorPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show keyboard
     */
    public void showInputMethod() {
        mLogUtility.info(WifiClientSettingsLogIds.WC_SHOW_KEYBOARD);
        TraceLog.entryLog();
        InputMethodManager imm = (InputMethodManager) Objects.requireNonNull(getActivity())
                .getSystemService(Context.INPUT_METHOD_SERVICE);
        Objects.requireNonNull(imm).toggleSoftInput(InputMethodManager
                .SHOW_FORCED, InputMethodManager.HIDE_IMPLICIT_ONLY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss thee password entry fragment
     */
    public void dismiss() {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_DISMISS_PWDENTRY_FRAGMENT);
        if (getActivity() != null) {
            getActivity().getSupportFragmentManager().beginTransaction().remove(this).commit();
            mLogUtility.info(WifiClientSettingsLogIds.WC_DISMISS_PWDENTRY_FRAGMENT_DSMS_PWD_ENTY_SRCN,
                    WifiClientSettingsHmiConstants.TAG,
                    "dismiss Password Entry Screen");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called when view is no more visible
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        mLogUtility.info(WifiClientSettingsLogIds.WC_PWDENTRY_FRAGMENT_ONPAUSE);
        mWiFiDetailsPresenter.unSubscribeHkBackBtn();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                " WC pswdEntry onPause",
                WifiClientSettingsHmiConstants.TAG + " WC pswdEntry onPause");
        hideKeyboard();
        dismiss();
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called when view is destroyed
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        super.onDestroy();
        if (mBindStatus) {
            if (getContext() != null) {
                getContext().unbindService(mServiceConnection);
            }
        }
        mLogUtility.info(WifiClientSettingsLogIds.WC_PWDENTRY_FRAGMENT_ONDESTROY);
        hideKeyboard();
        dismiss();
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called when view is visible
     */

    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        TraceLog.entryLog();
        mWiFiDetailsPresenter.addEikView(this);
        mWiFiDetailsPresenter.subscribeHkBackBtn();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                " WC pswdEntry onResume",
                WifiClientSettingsHmiConstants.TAG + " WC pswdEntry onResume");
        mLogUtility.info(WifiClientSettingsLogIds.WC_PWDENTRY_FRAGMENT_ONRESUME);
        showInputMethod();
        TraceLog.exitLog();
    }

    /**
     * @brief Method is called when view is visible
     */

    @Override
    public void onStop() {
        TraceLog.entryLog();
        super.onStop();
        mLogUtility.info(WifiClientSettingsLogIds.WC_PWDENTRY_FRAGMENT_ONSTOP);
        hideKeyboard();
        dismiss();
        TraceLog.exitLog();
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                " WC pswdEntry onDestroy",
                WifiClientSettingsHmiConstants.TAG + " WC pswdEntry onDestroy");
        mWiFiDetailsPresenter.removeEikView(this);
        TraceLog.exitLog();
    }

    @Override
    public void onDetach() {
        super.onDetach();
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                " WC pswdEntry onDetach",
                WifiClientSettingsHmiConstants.TAG + " WC pswdEntry onDetach");
        TraceLog.exitLog();

    }

    @Override
    public void onHkBackBtnPressed() {
        TraceLog.entryLog();
        mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                " WC pswdEntry onHkBackBtnPressed",
                WifiClientSettingsHmiConstants.TAG + " WC pswdEntry onHkBackBtnPressed");
        mLogUtility.info(WifiClientSettingsLogIds.WC_PSWD_ENTRY_ONBACKBUTTONPRESSED);
        hideKeyboard();
        dismiss();
        TraceLog.exitLog();
    }

    @Override
    public void onNotifyViewChange(int status) {
        if (status == WifiClientSettingsHmiConstants.HkSubscribeStatus.SUBSCRIBE) {
            mWiFiDetailsPresenter.subscribeHkBackBtn();
            mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                    " WC pswdEntry onNotifyViewChange SUB",
                    WifiClientSettingsHmiConstants.TAG + " WC pswdEntry onNotifyViewChange SUB");
        } else if (status == WifiClientSettingsHmiConstants.HkSubscribeStatus.UNSUBSCRIBE) {
            mWiFiDetailsPresenter.unSubscribeHkBackBtn();
            mLogUtility.info(WifiClientSettingsLogIds.WC_HK_STATUS,
                    " WC pswdEntry onNotifyViewChange UNSUBSCRIBE",
                    WifiClientSettingsHmiConstants.TAG + " WC pswdEntry onNotifyViewChange UNSUBSCRIBE");
        }
    }



    /**
     * @brief Class to handle text changes in password keyboard
     */
    public class WifiClientSettingsTextWatcher implements TextWatcher {

        /**
         * Constant to represent starting index
         */
        private static final int STARTING_INDEX = 0;

        /**
         * Constant to represent space in keyboard
         */
        private static final String TEXT_SPACE = "";

        /**
         * Storing current status of done button in keyboard.
         */
        private boolean mIsKeyBoardDoneEnabled = true;

        /**
         * Instance of IKeyBoardListener.
         */
        private IKeyBoardListener mKeyBoardListener;

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            TraceLog.entryLog();
            TraceLog.exitLog();
        }

        /**
         * @brief Method to handle space in keyboard
         * @param editable : Instance of Editable
         */
        @Override
        public void afterTextChanged(Editable editable) {
            TraceLog.entryLog();
            mWiFiDetailsPresenter.rescheduleTimerToUserInteraction();
            mLogUtility.warn(WifiClientSettingsLogIds.WC_SETTINGS_UTILITIES_IS_KYBRD_DONE_ENABLED_AFTR_TXTCHNGD_RSHDLE,
                    "UserInteraction_PasswordEntryFragment afterTextChanged reschedule");
            mLogUtility.warn(WifiClientSettingsLogIds.WC_SETTINGS_UTILITIES_IS_KYBRD_DONE_ENABLED_EDTBLE,
                    "Editable : " + editable);
            int i = STARTING_INDEX;
            //remove at start
            while (i < editable.length() && Character.isWhitespace(editable.charAt(i))) {
                i++;
            }
            editable.replace(STARTING_INDEX, i, TEXT_SPACE);
            mLogUtility.warn(WifiClientSettingsLogIds.WC_SETTINGS_UTILITIES_IS_KYBRD_DONE_ENABLED_EDTBLE_LST,
                    "Editable Last: " + editable);
            if (editable.length() >= WifiClientSettingsHmiConstants.PASSWORD_LENGTH) {
                if (!mIsKeyBoardDoneEnabled) {
                    mIsKeyBoardDoneEnabled = true;
                    mLogUtility.info(WifiClientSettingsLogIds.WC_SETTINGS_UTILITIES_IS_KEYBOARD_DONE_ENABLED,
                            mIsKeyBoardDoneEnabled);
                    if (mKeyBoardListener != null) {
                        mKeyBoardListener.onDoneKeyEnable(mIsKeyBoardDoneEnabled);
                    }
                }
            } else {
                if (mIsKeyBoardDoneEnabled) {
                    mIsKeyBoardDoneEnabled = false;
                    mLogUtility.info(
                            WifiClientSettingsLogIds.WC_SETTINGS_UTILITIES_IS_KEYBOARD_DONE_ENABLED,
                            mIsKeyBoardDoneEnabled);
                    if (mKeyBoardListener != null) {
                        mKeyBoardListener.onDoneKeyEnable(mIsKeyBoardDoneEnabled);
                    }
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to set KeyBoard status Listener.
         * @param mKeyBoardListener of type IKeyBoardListener
         */
        public void setmKeyBoardListener(IKeyBoardListener mKeyBoardListener) {
            TraceLog.entryLog();
            this.mKeyBoardListener = mKeyBoardListener;
            TraceLog.exitLog();
        }
    }
}
