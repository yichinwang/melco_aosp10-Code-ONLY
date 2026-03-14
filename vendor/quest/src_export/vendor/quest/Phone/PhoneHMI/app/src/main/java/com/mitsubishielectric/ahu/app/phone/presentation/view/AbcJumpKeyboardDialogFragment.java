/**
 * @file        PhoneKeyboardDialogFragment.java
 * @brief       Fragment class used to display ABC Keyboard.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Ajithkumar A V
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.bluetooth.BluetoothProfile;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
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

import com.mitsubishielectric.ahu.app.phone.PhoneMainActivity;
import com.mitsubishielectric.ahu.app.phone.R;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.mitsubishielectric.ahu.libkeyboard.EditActionListener;
import com.mitsubishielectric.ahu.libkeyboard.LatinKeyboardView;
import com.mitsubishielectric.ahu.libkeyboard.SmartKeyboard;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class AbcJumpKeyboardDialogFragment extends PhoneKeyboardDialogFragment
        implements View.OnClickListener, TextWatcher, EditActionListener
        .OnKeyboardCloseClickListener, IBackPressView, IConnectionStatusListener,
        PhoneMainActivity.IKeyboardListener, IProfileDetailsView, IContactInfoCloseDialogue {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = PhoneHmiConstants.TAG;

    /**
     * variable to store the thread name
     */
    private static final String THREAD_SEND_DATA = "sendDataAbc";

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Text view for displaying abc jump search char.
     */
    private EditText mTextViewAbc;

    /**
     * variable used for keyboard View
     */
    private boolean mIsKeyboardActive;

    /**
     * Instance to hold KeyboardChangeListener class.
     */
    private KeyboardChangeListener mKeyboardChangeListener;

    /**
     * Instance to hold latin keyboard mLayoutView
     */
    private LatinKeyboardView mKeyboardView;

    /**
     * Instance to hold EditActionListener class
     */
    private EditActionListener mKeyboardController;

    /**
     * Edit Text for getting search string initializing with empty string.
     */
    private String mSearchString = PhoneHmiConstants.EMPTY_SPACE;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * Device id of active phone
     */
    private String mDeviceId;
    /**
     * variable used for mMessenger
     */
    private Messenger mMessenger;

    /**
     * variable used for storing char array
     */
    private char[] mAvailableKeys = null;

    /**
     * Listener instance to abc dialog dismiss event listener
     */
    private KeyboardDialogDissmissListener mAbcDissmisListener;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * variable used for storing keyboard bind service status
     */
    private boolean mIsKeyboardBinded = false;

    /**
     * variable used for storing keyboard dismiss flag
     */
    private int mKeyboardDismissFlag = 0;

    /**
     * Handler to perform send data logic
     */
    private Handler mHandler;

    /**
     * Handler thread to perform send data logic
     */
    private HandlerThread mHandlerSendDataLogicThread;

    /**
     * Variable for keeping the handler instnce.
     */
    private Handler mKeyboardHandler = new Handler();

    /**
     * Presenter class of PhoneFragment
     */
    private IPhonePresenter mPhoneFragmentPresenter;

    /**
     * @brief Instance of ServiceConnection
     */
    private final ServiceConnection mServiceConnection = new ServiceConnection() {

        /**
         * @brief Method to disconnect service
         * @param name : component name
         */
        @Override
        public void onServiceDisconnected(ComponentName name) {
            TraceLog.entryLog();
            mMessenger = null;
            mIsKeyboardBinded = false;
            mLogUtility.info(PhoneHmiLogIds.PH_ABC_ON_SERVICE_DISCONNECTED, mIsKeyboardBinded);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to disconnect service
         * @param name : component name
         * @param service : Binder service
         */
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            // We are connected to the service
            TraceLog.entryLog();
            mIsKeyboardBinded = true;
            mLogUtility.info(PhoneHmiLogIds.PH_ABC_ON_SERVICE_CONNECTED, mIsKeyboardBinded);
            mMessenger = new Messenger(service);
            onSendData(mAvailableKeys);
            TraceLog.exitLog();

        }
    };

    /**
     * @brief Constructor of KeyboardDialogFragment.
     */
    public AbcJumpKeyboardDialogFragment() {
        super();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mHandlerSendDataLogicThread = new HandlerThread(THREAD_SEND_DATA);
        mHandlerSendDataLogicThread.start();
        mHandler = new Handler(mHandlerSendDataLogicThread.getLooper());
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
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
        Objects.requireNonNull(getDialog().getWindow()).setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        View view =
                inflater.inflate(R.layout.fragment_dialog_keyboard, container, false);
        mContext = view.getContext();
        mTextViewAbc = view.findViewById(R.id.text_abc);
        mTextViewAbc.setShowSoftInputOnFocus(false);

        //RACDF-1680 : Fix for keyboard focus.
        mTextViewAbc.requestFocus();
        StringBuilder characterAbcString = new StringBuilder();
        if (getArguments() != null) {
            /*charAbcList used to hold abc char list*/
            List<String> charAbcList = getArguments().getStringArrayList(PhoneHmiConstants
                    .PHONE_TEXTVIEW_ABC_CHAR_LIST_NAME);
            mDeviceId = getArguments().getString(PhoneHmiConstants.KEY_DEVICE_ID);
            if (charAbcList != null) {
                for (int index = PhoneHmiConstants.DEFAULT_INDEX_ZERO; index < charAbcList.size();
                     index++) {
                    if (!Character.isDigit(charAbcList.get(index)
                            .charAt(PhoneConstants.DEFAULT_INDEX_ZERO))) {
                        characterAbcString.append(charAbcList.get(index));
                    }
                }
            }
        }
        char[] lowerCase = characterAbcString.toString().toLowerCase(Locale.getDefault()).toCharArray();
        char[] upperCase = characterAbcString.toString().toUpperCase(Locale.getDefault()).toCharArray();
        StringBuilder stringBuilder = new StringBuilder(PhoneHmiConstants.ASCII_CODE_COUNT);
        stringBuilder.append(lowerCase);
        stringBuilder.append(upperCase);
        mAvailableKeys = stringBuilder.toString().toCharArray();
        LinearLayout linearLayoutCancel = view.findViewById(R.id.linear_layout_cancel_container);
        linearLayoutCancel.setOnClickListener(this);
        mPhoneBookPresenter.addBackPressListener(this);
        mDeviceDetailsPresenter.addProfileDeviceView(this);
        mPhoneBookPresenter.subscribeBackButtonHk();
        // CACDF-115250 : Delay implemented as a work around to not open when
        // Opening search & module switch perform simultaneously.
        mKeyboardHandler.postDelayed(() -> {
            loadKeyboard();
            onConnectToService();
        }, SHOW_KEYBOARD_DELAY);
        mTextViewAbc.addTextChangedListener(this);
        registerEditorActionListener();
        mPhoneBookPresenter.addConnectionListener(this);
        if (mPhoneFragmentPresenter != null) {
            mPhoneFragmentPresenter.setContactListFragmentWithConstantSearch(this);
        }
        PhoneMainActivity.setAbcKeyboardListener(this);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Method to load keyboard
     */
    private void loadKeyboard() {
        TraceLog.entryLog();
        if (getActivity() != null) {
            InputMethodManager inputMethodManager = (InputMethodManager) Objects.requireNonNull(getActivity())
                    .getSystemService(Context.INPUT_METHOD_SERVICE);
            if (inputMethodManager != null) {
                mIsKeyboardActive = true;
                inputMethodManager.toggleSoftInput(InputMethodManager.SHOW_IMPLICIT,
                        InputMethodManager.HIDE_IMPLICIT_ONLY);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "loadKeyboard trigger");
                mLogUtility.info(PhoneHmiLogIds.PH_ABC_LOAD_KEYBOARD);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PH_ABC_LOAD_KEYBOARD_ELSE, "inputMethodManager null");
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PH_ABC_LOAD_KEYBOARD_ELSE, "context null");
        }
        mTextViewAbc.addTextChangedListener(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register editor action listener
     */
    public void registerEditorActionListener() {
        TraceLog.entryLog();
        if (mTextViewAbc != null) {
            mLogUtility.info(PhoneHmiLogIds.PH_ABC_KEYCODE_REGISTER_ACTION);
            mTextViewAbc.setOnEditorActionListener(new TextView.OnEditorActionListener() {
                public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                    if ((event != null && (event.getKeyCode() == KeyEvent.KEYCODE_ENTER))
                            || (actionId == EditorInfo.IME_ACTION_DONE)
                            || (actionId == SmartKeyboard.IME_ACTION_123)) {
                        if (actionId == SmartKeyboard.IME_ACTION_123) {
                            mTextViewAbc.setText(PhoneStringConstants.ABCJUMP_KEY_123);
                        }
                        mLogUtility.info(PhoneHmiLogIds.PH_ABC_KEYCODE_ENTER, "KEYCODE_ENTER");
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "View: " + v);
                        hideKeyboard();
                    }
                    // Return true if you have consumed the action, else false.
                    return false;
                }
            });
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to hide keyboard
     */
    private void hideKeyboard() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PH_ABC_HIDE_KEYBOARD_CALLED);
        mKeyboardHandler.removeCallbacksAndMessages(null);
        if (mContext != null) {
            InputMethodManager inputMethodManager = (InputMethodManager)
                    mContext.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (inputMethodManager != null && mTextViewAbc != null) {
                boolean status = inputMethodManager.hideSoftInputFromWindow(
                        mTextViewAbc.getWindowToken(), PhoneHmiConstants.KEYBOARD_HIDDEN_FLAG);
                //CACDF-115250 : 'status' will return true if keyboard is successfully closed.
                if (status) {
                    mLogUtility.info(PhoneHmiLogIds.PH_ABC_HIDE_KEYBOARD);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ABC hideKeyboard hide invoked ");
                    dismiss();
                } else {
                    retryHideKeyboard(mContext, mTextViewAbc);
                    TraceLog.log(Log.INFO, TAG, "ABC hideKeyboard failed");
                    mLogUtility.warn(PhoneHmiLogIds.PH_ABC_HIDE_KEYBOARD_ELSE, "hideKeyboard failed");
                }
            } else {
                dismiss();
                mLogUtility.warn(PhoneHmiLogIds.PH_ABC_HIDE_KEYBOARD_ELSE, "inputMethodManager/textview null");
            }
        } else {
            dismiss();
            mLogUtility.warn(PhoneHmiLogIds.PH_ABC_HIDE_KEYBOARD_ELSE, "context null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to connect service
     */
    public void onConnectToService() {
        TraceLog.entryLog();
        // We bind to the service
        Intent intentConnection = new Intent();
        intentConnection.setClassName(SmartKeyboard.Config.PACKAGE_NAME,
                SmartKeyboard.Config.CLASS_NAME);
        mLogUtility.info(PhoneHmiLogIds.PH_ABC_CONNECT_SERVICE, mIsKeyboardBinded);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsKeyboardBinded:Abc " + mIsKeyboardBinded);
        if (mContext != null && !mIsKeyboardBinded) {
            mContext.bindService(intentConnection, mServiceConnection,
                    Context.BIND_AUTO_CREATE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send data
     * @param retValues : Char array values
     */
    public void onSendData(char[] retValues) {
        TraceLog.entryLog();
        //To immprove the performance of getting next available characters
        if (mHandler != null) {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    mLogUtility.info(PhoneHmiLogIds.PH_ABC_SEND_DATA, Arrays.toString(retValues));
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onSendData:Abc " + Arrays.toString(retValues)
                            + " length: " + retValues.length);
                    int digitPosition = PhoneConstants.INVALID_TYPE;
                    // Checking if any name starts with digits based on display names.
                    if (mPhoneBookPresenter != null) {
                        digitPosition = mPhoneBookPresenter.getItemPositionForAbcJump123Key(mDeviceId,
                                PhoneBaseModel.getInstance().getVariantCountryCode());
                        mLogUtility.info(PhoneHmiLogIds.ABC_JUMP_KEYBOARD_DIGITS_AVAILABLE,
                                (digitPosition != PhoneConstants.INVALID_TYPE));
                    }
                    Message msg = Message.obtain(null, SmartKeyboard.MessageId.MSG_SETTING_AVAILABLE_CHARS);
                    // We pass the value
                    Bundle bundle = new Bundle();
                    bundle.putCharArray(SmartKeyboard.KeyId.KEY_AVAILABLE_CHARS, retValues);
                    if (digitPosition != PhoneConstants.INVALID_TYPE) {
                        bundle.putIntArray(SmartKeyboard.KeyId.KEY_AVAILABLE_SPECIAL_CODES,
                                new int[]{SmartKeyboard.Codes.CODE_LANGUAGE_SWITCH, SmartKeyboard
                                        .Codes.CODE_SWITCH_ALPHA_SYMBOL});
                    } else {
                        bundle.putIntArray(SmartKeyboard.KeyId.KEY_AVAILABLE_SPECIAL_CODES,
                                new int[]{SmartKeyboard.Codes.CODE_LANGUAGE_SWITCH});
                    }
                    msg.setData(bundle);
                    try {
                        mMessenger.send(msg);
                    } catch (RemoteException e) {
                        TraceLog.exceptionLog("RemoteException", e);
                        mLogUtility.warn(PhoneHmiLogIds.REMOTE_EXCEPTION_ON_SEND_DATA, e.getMessage());
                    }
                }
            });
        }
        TraceLog.exitLog();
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
     * @brief Method to perform back button action
     */
    private void performCloseButtonClick() {
        getKeyboardChangeListener();
        hideKeyboard();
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
        mLogUtility.info(PhoneHmiLogIds.MEDIA_HMI_KEYBOARD_DIALOG_FRAG_ON_CLICK_VIEW_ID, viewId);
        if (viewId == R.id.linear_layout_cancel_container) {
            // Action on close button click.
            performCloseButtonClick();
        } else {
            TraceLog.log(Log.INFO, TAG, "Default onClick");
            mLogUtility.info(PhoneHmiLogIds.MEDIA_HMI_KEYBOARD_DIALOG_FRAG_ON_CLICK_DEFAULT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief onPause method to hide keyboard when Keyboard Dialog Fragment goes to background
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.ABC_JUMP_KEYBOARD_DIALOG_ON_PAUSE_CALLED,
                "onPause invoked");
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " onPause invoked ");
        hideKeyboard();
        TraceLog.exitLog();
        mPhoneBookPresenter.removeBackPressListener(this);
        mPhoneBookPresenter.unSubscribeBackButtonHk();
        super.onPause();
    }

    /**
     * @brief method call before text changed
     * @param s : text before any change is applied
     * @param start : position of the beginning of the changed part in the text
     * @param count : length of the changed part in the s sequence since the start position
     * @param after : length of the new sequence which will replace the part of the s sequence from start to start+count
     */
    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        //Do nothing.
    }

    /**
     * @brief method call on text changed
     * @param stringSequences : the text after changes have been applied
     * @param start : position of the beginning of the changed part in the text
     * @param before : length of the changed part in the s sequence since the start position
     * @param count : length of the new sequence which will replace the part of the s sequence from start to start+count
     */
    @Override
    public void onTextChanged(CharSequence stringSequences, int start, int before, int count) {
        //Do nothing.
    }

    /**
     * @brief method call after text changed
     * @param textChanged : Editable object
     */
    @Override
    public void afterTextChanged(Editable textChanged) {
        TraceLog.entryLog();
        hideKeyboard(); // Fix for CACDF-103695
        String pressedKey = mTextViewAbc.getText().toString().trim();
        TraceLog.log(Log.INFO, TAG, "key pressed " + pressedKey);
        mLogUtility.info(PhoneHmiLogIds.KEYBOARD_DIALOG_FRAGMENT_AFTER_TEXT_CHNGD_KEY_PRESSED, pressedKey);
        getKeyboardChangeListener();
        TraceLog.exitLog();
    }

    @Override
    public void onKeyboardCloseClick() {
        //DoNothing.
    }

    /**
     * @brief This method will be invoked when HFP connection status change is received
     *        from Device manager service.
     * @param deviceId : Device address.
     * @param hfpStatus : HFP status.
     */
    @Override
    public void onHfpConnectionStatusChanged(@NonNull String deviceId, @NonNull int hfpStatus) {
        if (mDeviceId != null && deviceId.equals(mDeviceId)
                && hfpStatus == BluetoothProfile.STATE_DISCONNECTED) {
            mLogUtility.info(PhoneHmiLogIds
                    .ABC_JUMP_KEYBOARD_DIALOG_ON_DISMISS_CALLED_ON_DISCONNECTION);
            hideKeyboard();
        }
    }

    @Override
    public void onHfpStatusChanged(String deviceId, int status) {
        //Do Nothing
    }

    @Override
    public void onA2dpStatusChanged(String deviceId, int status) {
        //Do Nothing
    }

    @Override
    public void onAvrcpStatusChanged(String deviceId, int status) {
        //Do Nothing
    }

    @Override
    public void onProjectionStatusChanged(String deviceId, int status, int projectionType) {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.ABC_JUMP_SCREEN_PROJECTION_STATUS_CHANGED,
                new Integer[]{status, projectionType});
        //Checking projection status to dismiss the screen
        if (status == PhoneHmiConstants.ProjectionProfile.STATE_CONNECT) {
            hideKeyboard();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to be invoked to remove ContactListFragmentWithConstantSearch
     */
    @Override
    public void removeContactListFragmentWithConstantSearch() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.ABC_JUMP_KEYBOARD_DF_CLOSE);
        onBackPressed();
        TraceLog.exitLog();
    }

    /**
     * @brief Interface for keyboard listener
     */
    public interface KeyboardChangeListener {
        /**
         * @brief Method to notify text from ABC keyboard
         * @param textData : key pressed from ABC keyboard
         */
        void onTextChange(String textData);
    }

    /**
     * @brief Set Keyboard Change Listener for ABC jump
     * @param keyboardChangeListener : object of KeyboardChangeListener
     */
    public void setKeyboardChangeListener(KeyboardChangeListener keyboardChangeListener) {
        this.mKeyboardChangeListener = keyboardChangeListener;
    }

    /**
     * @brief Method to send search keyword
     */
    private void  getKeyboardChangeListener() {
        TraceLog.entryLog();
        if (mKeyboardChangeListener != null) {
            //Text normalized to get character without any special format
            mKeyboardChangeListener.onTextChange(PhoneUtilities
                    .getNormalisedText(mTextViewAbc.getText().toString().trim()));
        } else {
            mLogUtility.warn(PhoneHmiLogIds.ABC_KEYBOARD_LISTENER_INSTANCE_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from
     *        the fragment.
     */
    @Override
    public void onDetach() {
        super.onDetach();
        TraceLog.entryLog();
        PhoneMainActivity.setAbcKeyboardListener(null);
        if (mHandler != null) {
            mHandler = null;
        }
        if (mHandlerSendDataLogicThread != null) {
            mHandlerSendDataLogicThread.quit();
            mHandlerSendDataLogicThread = null;
        }
        unBindService();
        TraceLog.exitLog();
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
        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, " destory abc ");
        hideKeyboard();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unbind keyboard service.
     */
    private void unBindService() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "unbindservice:Abc " + mIsKeyboardBinded);
        mLogUtility.info(PhoneHmiLogIds.PH_ABC_UNBIND_SERVICE, mIsKeyboardBinded);
        if (mContext != null && mIsKeyboardBinded) {
            mContext.unbindService(mServiceConnection);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle the close keyboard on activity pause.
     */
    @Override
    public void onKeyboardPause() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PH_SF_ON_KEYBOARD_PAUSE);
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "keyboardpause abc ");
        hideKeyboard();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss Abc Dialog Fragment
     */
    @Override
    public void dismissDialogFragment() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PH_ABC_DISMISS_POPUP_CALLED);
        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, " dismiss search ");
        hideKeyboard();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss the search dialog and keyboard.
     */
    @Override
    public void dismiss() {
        super.dismiss();
        mLogUtility.info(PhoneHmiLogIds.PH_ABC_DISMISS);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " dismiss invoked ");
        mLogUtility.info(PhoneHmiLogIds.ABC_JUMP_KEYBOARD_DIALOG_ON_DISMISS_CALLED,
                "onDismiss invoked");
        if (mPhoneBookPresenter != null) {
            mPhoneBookPresenter.setAbcJumpClickStatus(false);
            mPhoneBookPresenter.removeConnectionListener(this);
            if (mAbcDissmisListener != null) {
                mAbcDissmisListener.onAbcDialogDismissHit();
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.ABC_JUMP_KEYBOARD_PHONE_BOOK_PRESENTER_NULL);
        }
    }

    /**
     * @brief Method to set the notification of dialog dismiss Listener for ABC jump
     * @param keyboardDialogDismissListener : object of keyboardDialogDismissListener
     */
    public void setDialogDismissListener(KeyboardDialogDissmissListener keyboardDialogDismissListener) {
        this.mAbcDissmisListener = keyboardDialogDismissListener;
    }

    /**
     * Interface class used to communicate to views when the keyboard dismiss is hit.
     */
    public interface KeyboardDialogDissmissListener {

        /**
         * @brief This function is triggered when dismiss is hit
         */
        void onAbcDialogDismissHit();
    }

    /**
     * @brief Function to notify hard key back press
     */
    @Override
    public void onBackPressed() {
        TraceLog.entryLog();
        performCloseButtonClick();
        TraceLog.exitLog();

    }
}


