/**
 * @file      SearchFragment.java
 * @brief     Fragment class used to show search with keyboard screen.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Reshma C R
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.bluetooth.BluetoothProfile;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.graphics.Rect;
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
import android.widget.ImageView;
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
import com.mitsubishielectric.ahu.app.phone.common.components.CustomSelectionActionModeCursor;
import com.mitsubishielectric.ahu.app.phone.domain.popupdata.popuphandlers.DriverDistractionLockPopupHandler;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDriverDistractionPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhonePresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneFragmentPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.libkeyboard.EditActionListener;
import com.mitsubishielectric.ahu.libkeyboard.SmartKeyboard;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * @brief Class used to show contacts search.
 */
public class SearchFragment extends PhoneKeyboardDialogFragment implements View
        .OnClickListener, IDriverDistractionView,
        EditActionListener.OnKeyboardCloseClickListener, ISearchFragmentView,
        IConnectionStatusListener, PhoneMainActivity.IKeyboardListener, IBackPressView, IProfileDetailsView,
        IContactInfoCloseDialogue {

    /**
     * variable used for tag
     */
    private static final String TAG = SearchFragment.class.getClass().getCanonicalName();

    /**
     * variable to store the thread name
     */
    private static final String THREAD_SEND_DATA = "sendData";
    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Ui components
     */
    private TextView mTextViewCustomMsg;

    /**
     * Instance for close button to dismiss.
     */
    private LinearLayout mLinearLayoutButtonClose;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Instance of IDriverDistractionPresenter.
     */
    private IDriverDistractionPresenter mDriverDistractionPresenter;

    /**
     * Instance of IPhoneBookPresenter.
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * variable used for showing custom message edit view
     */
    private EditText mEditTxtCustomMessage;

    /**
     * variable used for backspace in input area of keyboard.
     */
    private ImageView mImageBackSpace;

    /**
     * Instance for backspace button in input area of keyboard.
     */

    private LinearLayout mLinearLayoutBackSpace;

    /**
     * Device id of active phone
     */
    private String mDeviceId;

    /**
     * Instance of IDeviceDetailsPresenter.
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * variable used for mMessenger
     */
    private Messenger mMessenger;

    /**
     * variable used for keyboard View
     */
    private boolean mIsKeyboardActive;

    /**
     * Instance of the ScreenResolution class
     */
    private ScreenResolution mScreenResolution;

    /**
     * variable used for storing char array
     */
    private String mRetValues = null;

    /**
     * variable used for storing market area
     */
    private int mMarketArea;

    /**
     * variable used for storing country code
     */
    private int mCountryCode;

    /**
     * Listener instance to abc dialog dismiss event listener
     */
    private SearchKeyboardDialogDissmissListener mSearchKeyboardDissmisListener;

    /**
     * variable used for storing keyboard bind service status
     */
    private boolean mIsKeyboardBinded = false;

    /**
     * Handler to perform send data logic
     */
    private Handler mHandler;

    /**
     * variable used for storing char array
     */
    private String mCharSequence = null;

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
            mLogUtility.info(PhoneHmiLogIds.KEYBOARD_SERVICE_UN_BINDED, mIsKeyboardBinded);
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
            mLogUtility.info(PhoneHmiLogIds.KEYBOARD_SERVICE_BINDED,
                    "Service has connected");
            mMessenger = new Messenger(service);
            if (mMarketArea == PhoneHmiConstants.MARKET_TYPE_APAC
                    && (mCountryCode == PhoneHmiConstants.CountryCode.CHINA
                    || mCountryCode == PhoneHmiConstants.CountryCode.KOREA)) {
                //Do nothing
            } else {
                onSendData(mRetValues);
            }
            TraceLog.exitLog();
        }
    };

    /**
     * @brief Constructor for SearchFragment.
     */
    public SearchFragment() {
        TraceLog.entryLog();
        setCancelable(false);
        mDriverDistractionPresenter = DriverDistractionPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mMarketArea = mPhoneBookPresenter.getMarketArea();
        mCountryCode = mPhoneBookPresenter.getCountryCode();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID, SearchFragment.class.getSimpleName());
        mHandlerSendDataLogicThread = new HandlerThread(THREAD_SEND_DATA);
        mHandlerSendDataLogicThread.start();
        mHandler = new Handler(mHandlerSendDataLogicThread.getLooper());
        mPhoneFragmentPresenter = PhoneFragmentPresenter.getInstance();
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface view.
     * @param inflater : LayoutInflater object that can be used to inflate
     *                   any views in the fragment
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
        Objects.requireNonNull(getDialog().getWindow()).setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        View view = inflater.inflate(R.layout.fragment_phone_keypad_dialog, container, false);
        mDriverDistractionPresenter.addDdStateChangeListener(this);
        mPhoneBookPresenter.addConnectionListener(this);
        mContext = view.getContext();
        mScreenResolution = ScreenResolution.getInstance(mContext);
        mDeviceId = mDeviceDetailsPresenter.getActivePhone();
        mDeviceDetailsPresenter.addProfileDeviceView(this);
        setIdForUiComponents(view);
        initCharSet();
        loadUiComponents();
        mKeyboardHandler.postDelayed(() -> {
            loadKeyboard();
            bindToSmartKeyboardService();
            registerTextChangeListener();
        }, SHOW_KEYBOARD_DELAY);
        registerEditorActionListener();
        PhoneMainActivity.setKeyboardListener(this);
        handleBackHkSubscription(true);
        if (mPhoneFragmentPresenter != null) {
            mPhoneFragmentPresenter.setContactListFragmentWithConstantSearch(this);
        }
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Method to initialize character set.
     */
    private void initCharSet() {
        StringBuilder characterAbcString = new StringBuilder();
        if (getArguments() != null) {
            List<String> charAbcList = getArguments().getStringArrayList(PhoneHmiConstants
                    .PHONE_TEXTVIEW_ABC_CHAR_LIST_NAME);
            mDeviceId = getArguments().getString(PhoneHmiConstants.KEY_DEVICE_ID);
            if (charAbcList != null) {
                for (int index = PhoneHmiConstants.DEFAULT_INDEX_ZERO; index < charAbcList.size();
                     index++) {
                    characterAbcString.append(charAbcList.get(index));
                }
            }
        }
        mRetValues = characterAbcString.toString();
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
                inputMethodManager.toggleSoftInput(InputMethodManager.SHOW_FORCED,
                        InputMethodManager.HIDE_IMPLICIT_ONLY);
                mLogUtility.info(PhoneHmiLogIds.PH_SF_LOAD_KEYBOARD);
            } else {
                mLogUtility.warn(PhoneHmiLogIds.PH_SF_LOAD_KEYBOARD_ELSE, "inputMethodManager null");
            }
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PH_SF_LOAD_KEYBOARD_ELSE, "context null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Mehod to handle back HK sub and unSub
     * @param doSubscribe : true - subscribe
     *                    false - unSubscribe
     */
    private void handleBackHkSubscription(boolean doSubscribe) {
        TraceLog.entryLog();
        if (doSubscribe) {
            mPhoneBookPresenter.addBackPressListener(this);
            mPhoneBookPresenter.subscribeBackButtonHk();
        } else {
            mPhoneBookPresenter.removeBackPressListener(this);
            mPhoneBookPresenter.unSubscribeBackButtonHk();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to backspace in input area of keyboard.
     */
    private void onBackSpacePress() {
        String fullName = mEditTxtCustomMessage.getText().toString().trim();
        if (fullName != null && fullName.length() > PhoneHmiConstants.CONSTANT_ZERO) {
            fullName = fullName.substring(PhoneHmiConstants.CONSTANT_ZERO, fullName.length()
                    - PhoneHmiConstants.CONSTANT_ONE);
            mEditTxtCustomMessage.setText(fullName);
            mEditTxtCustomMessage.setSelection(fullName.length());
        } else {
            mLogUtility.info(PhoneHmiLogIds.SEARCH_FRAGMENT_ON_BACK_SPACE_PRESS_NO_BACKSPACE_ACTION,
                    "No backspace action");
        }
    }

    /**
     * @brief Method to register editor action listener
     */
    private void registerEditorActionListener() {
        TraceLog.entryLog();
        if (mEditTxtCustomMessage != null) {
            mLogUtility.info(PhoneHmiLogIds.SEARCH_FRAGMENT_EDITOR_ACTION_LISTENER,
                    "Editor action registered");
            mEditTxtCustomMessage.setOnEditorActionListener(new TextView.OnEditorActionListener() {
                public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                    if ((event != null && (event.getKeyCode() == KeyEvent.KEYCODE_ENTER))
                            || (actionId == EditorInfo.IME_ACTION_DONE)) {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Message String is "
                                + mEditTxtCustomMessage.getText().toString().trim() + "View: " + v);
                        mLogUtility.info(PhoneHmiLogIds.SEARCH_FRAGMENT_KEYBOARD,
                                mEditTxtCustomMessage.getText().toString().trim());
                        onSubmitClick();
                    }
                    // Return true if you have consumed the action, else false.
                    return false;
                }
            });
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register text change listener
     */
    private void registerTextChangeListener() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.SEARCH_FRAGMENT_TEXT_CHANGE_LISTENER,
                "registerTextChangeListener ");
        if (mEditTxtCustomMessage != null) {
            mEditTxtCustomMessage.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                    // Do Nothing
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "beforeTextChanged: "
                            + charSequence.toString());
                }

                @Override
                public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "onTextChanged: "
                            + charSequence.toString());
                    //backspace button visible only after letter pressed in keyboard.
                    //CACDF-162128:Input area in 8.4" screen does not match zeplin.
                    if (PhoneUtilities.isEightPointFour(getContext())) {
                        if (charSequence.length() > PhoneHmiConstants.CONSTANT_ZERO) {
                            mLinearLayoutBackSpace.setVisibility(View.VISIBLE);
                        } else {
                            mLinearLayoutBackSpace.setVisibility(View.GONE);
                        }
                    }

                    if (mMarketArea == PhoneHmiConstants.MARKET_TYPE_APAC
                            && (mCountryCode == PhoneHmiConstants.CountryCode.CHINA
                            || mCountryCode == PhoneHmiConstants.CountryCode.KOREA)) {
                        //Do nothing
                    } else {
                        onSendData(charSequence.toString());
                    }
                    mLogUtility.info(PhoneHmiLogIds.SEARCH_FRAGMENT_ON_TEXT_CHANGE_LISTENER,
                            charSequence.toString());
                }

                @Override
                public void afterTextChanged(Editable editable) {
                    // Do Nothing
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "afterTextChanged: "
                            + editable.toString());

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
        mLogUtility.info(PhoneHmiLogIds.PH_SF_HIDE_KEYBOARD_CALLED);
        mKeyboardHandler.removeCallbacksAndMessages(null);
        if (getContext() != null) {
            InputMethodManager inputMethodManager = (InputMethodManager)
                    getContext().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (inputMethodManager != null) {
                boolean status = inputMethodManager.hideSoftInputFromWindow(
                        mEditTxtCustomMessage.getWindowToken(), PhoneHmiConstants.KEYBOARD_HIDDEN_FLAG);
                if (status) {
                    mIsKeyboardActive = false;
                    mLogUtility.info(PhoneHmiLogIds.PH_SF_HIDE_KEYBOARD);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Search hideKeyboard hide invoked ");
                    dismiss();
                } else {
                    retryHideKeyboard(mContext, mEditTxtCustomMessage);
                    TraceLog.log(Log.INFO, TAG, "Search hideKeyboard failed");
                    mLogUtility.warn(PhoneHmiLogIds.PH_SF_HIDE_KEYBOARD_ELSE, "hideKeyboard failed");
                }
            } else {
                dismiss();
                mLogUtility.warn(PhoneHmiLogIds.PH_SF_HIDE_KEYBOARD_ELSE, "inputMethodManager null");
            }
        } else {
            dismiss();
            mLogUtility.warn(PhoneHmiLogIds.PH_SF_HIDE_KEYBOARD_ELSE, "context null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to connect service
     */
    public void bindToSmartKeyboardService() {
        TraceLog.entryLog();
        // We bind to the service
        Intent intentConnection = new Intent();
        intentConnection.setClassName(SmartKeyboard.Config.PACKAGE_NAME,
                SmartKeyboard.Config.CLASS_NAME);
        mLogUtility.info(PhoneHmiLogIds.PH_SF_CONNECT_SERVICE, mIsKeyboardBinded);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mIsKeyboardBinded: " + mIsKeyboardBinded);
        if (mContext != null && !mIsKeyboardBinded) {
            mContext.bindService(intentConnection, mServiceConnection,
                    Context.BIND_AUTO_CREATE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to send data
     * @param charSequence : char sequence input
     */
    public void onSendData(String charSequence) {
        TraceLog.entryLog();
        mCharSequence =  charSequence;
        if (mHandler != null) {
            mHandler.post(new Runnable() {
                @Override
                public void run() {
                    mLogUtility.info(PhoneHmiLogIds.PH_SF_SEND_DATA);
                    Message msg = Message.obtain(null, SmartKeyboard.MessageId.MSG_SETTING_AVAILABLE_CHARS);
                    // We pass the value
                    Bundle bundle = new Bundle();
                    bundle.putCharArray(SmartKeyboard.KeyId.KEY_AVAILABLE_CHARS, setNextAvailableKeys(mDeviceId,
                            mCharSequence));
                    bundle.putIntArray(SmartKeyboard.KeyId.KEY_AVAILABLE_SPECIAL_CODES,
                            new int[]{SmartKeyboard.Codes.CODE_DELETE, SmartKeyboard.Codes.CODE_SHIFT, SmartKeyboard
                                    .Codes.CODE_DONE, SmartKeyboard.Codes.CODE_LANGUAGE_SWITCH, SmartKeyboard
                                    .Codes.CODE_SHIFT_ENTER, SmartKeyboard
                                    .Codes.CODE_ACTION_NEXT, SmartKeyboard
                                    .Codes.CODE_ACTION_PREVIOUS, SmartKeyboard
                                    .Codes.CODE_ALPHA_FROM_EMOJI, SmartKeyboard
                                    .Codes.CODE_CAPSLOCK, SmartKeyboard
                                    .Codes.CODE_LANGUAGE_SWITCH, SmartKeyboard
                                    .Codes.CODE_SETTINGS, SmartKeyboard
                                    .Codes.CODE_EMOJI, SmartKeyboard
                                    .Codes.CODE_SWITCH_ALPHA_SYMBOL, SmartKeyboard
                                    .Codes.CODE_SPACE});
                    msg.setData(bundle);
                    try {
                        if (mMessenger != null) {
                            mMessenger.send(msg);
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mMessenger: "
                                    + mMessenger + "   Msg: " + msg);
                        }
                    } catch (RemoteException e) {
                        TraceLog.exceptionLog("RemoteException", e);
                        mLogUtility.warn(PhoneHmiLogIds.REMOTE_EXCEPTION_IN_SEARCH_FRAGMENT, e.getMessage());
                    }
                }
            });
        } else {
            mLogUtility.warn(PhoneHmiLogIds.SF_ON_SEND_HANDLER_NULL);
        }
        TraceLog.exitLog();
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
        mFragmentLog.logOnActivityCreated();
        mLinearLayoutButtonClose.setOnClickListener(this);
        mImageBackSpace.setOnClickListener(this);
        if (PhoneUtilities.isEightPointFour(getContext())) {
            mLinearLayoutBackSpace.setOnClickListener(this);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PH_SF_ON_VIEW_CREATED_BACKSPACE_NOT_EIGHT_POINT_FOUR);
        }
        mEditTxtCustomMessage.setOnClickListener(this);
        view.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect r = new Rect();
                view.getWindowVisibleDisplayFrame(r);
                int heightDiff = view.getRootView().getHeight() - r.height();
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Height Diff:Search" + heightDiff);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "View Height:Search"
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
     * @brief Method to handle back button press events.
     */
    private void handleBackButtonPress() {
        mPhoneBookPresenter.setIsAlreadyClicked(false);
        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, " click search ");
        hideKeyboard();
    }

    /**
     * @brief Method to handle click events of search contact layout components.
     * @param view : Instance of view
     */
    @Override
    public void onClick(@NonNull View view) {
        TraceLog.entryLog();
        String text = mEditTxtCustomMessage.getText().toString();
        TraceLog.log(Log.DEBUG, PhoneHmiConstants.TAG, "text = " + text);
        mLogUtility.info(PhoneHmiLogIds.SEARCH_FRAGMENT_CLICK, text,
                "text = " + text);
        int id = view.getId();
        if (id == R.id.image_view_custom_message_close_layout) {
            handleBackButtonPress();
        } else if (id == R.id.edit_text_custom_message) {
            int cursorPosition = mEditTxtCustomMessage.getSelectionStart();
            mEditTxtCustomMessage.setSelection(cursorPosition);
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "mIsKeyboardActive:onClickSearch"
                    + mIsKeyboardActive);
            if (!mIsKeyboardActive) {
                loadKeyboard();
            }
        } else if (id == R.id.image_back_space || id == R.id.linear_layout_backspace_Keyboard) {
            onBackSpacePress();
        } else  {
            // Do nothing
        }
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
        DriverDistractionLockPopupHandler mDdlPopupHandler = new DriverDistractionLockPopupHandler(mContext,
                PhoneHmiConstants.DDL_POPUP_FROM_SEARCH_FRAGMENT, this);
        mDdlPopupHandler.onDdStateChanged(judgementType, state);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "JudgementState: "
                + judgementType + "   JudgementState: " + state);
        mLogUtility.info(PhoneHmiLogIds.SEARCH_FRAGMENT_STATE, new Integer[]{judgementType, state},
                "JudgementState: " + judgementType + "   JudgementState: " + state);
        if (state == PhoneHmiConstants.DRIVER_DISTRACTION_STATE_RESTRICTED) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "DriverDistractionLockPopupHandler showPopup");
            mLogUtility.info(PhoneHmiLogIds.SEARCH_FRAGMENT_DD_POPUP_SHOW);
            mDdlPopupHandler.showPopup(null);
        } else {
            // Do nothing
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This is an overridden method called when fragment is no longer in the foreground.
     */
    @Override
    public void onPause() {
        super.onPause();
        mFragmentLog.logOnPause();
        mPhoneBookPresenter.setIsAlreadyClicked(false);
        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, " pause search ");
        hideKeyboard();
        handleBackHkSubscription(false);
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
        TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, " destory search ");
        hideKeyboard();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from
     *        the fragment.
     */
    @Override
    public void onDetach() {
        super.onDetach();
        unBindService();
        PhoneMainActivity.setKeyboardListener(null);
        if (mHandler != null) {
            mHandler = null;
        }
        if (mHandlerSendDataLogicThread != null) {
            mHandlerSendDataLogicThread.quit();
            mHandlerSendDataLogicThread = null;
        }
    }

    /**
     * @brief Method to unbind keyboard service.
     */
    private void unBindService() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "unbindservice: " + mIsKeyboardBinded);
        mLogUtility.info(PhoneHmiLogIds.SEARCH_FRAGMENT_UNBIND_SERVICE, mIsKeyboardBinded);
        if (mContext != null && mIsKeyboardBinded) {
            mContext.unbindService(mServiceConnection);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will be invoked when the dialog is dismissed.
     * */
    @Override
    public void dismiss() {
        TraceLog.entryLog();
        super.dismiss();
        mLogUtility.info(PhoneHmiLogIds.PH_SF_DISMISS);
        mDriverDistractionPresenter.removeDdStateChangeListener(this);
        if (mPhoneBookPresenter != null) {
            mPhoneBookPresenter.removeConnectionListener(this);
            if (mSearchKeyboardDissmisListener != null) {
                mSearchKeyboardDissmisListener.onSearchDialogDismissHit();
            }
        }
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
     * @brief Method used to set xml id's for Ui components.
     * @param view : View object for the fragment's UI.
     */
    private void setIdForUiComponents(@NonNull View view) {
        TraceLog.entryLog();
        mTextViewCustomMsg = view.findViewById(R.id.text_view_custom_message);
        mEditTxtCustomMessage = view.findViewById(R.id.edit_text_custom_message);
        mLinearLayoutButtonClose = view.findViewById(R.id.image_view_custom_message_close_layout);
        if (PhoneUtilities.isEightPointFour(getContext())) {
            mLinearLayoutBackSpace = view.findViewById(R.id.linear_layout_backspace_Keyboard);
        } else {
            mLogUtility.warn(PhoneHmiLogIds.PH_SF_SET_UI_COMPNTS_BACKSPACE_NOT_EIGHT_POINT_FOUR);
        }
        mImageBackSpace = view.findViewById(R.id.image_back_space);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set Ui components.
     */
    private void loadUiComponents() {
        TraceLog.entryLog();
        mTextViewCustomMsg.setVisibility(View.VISIBLE);
        mTextViewCustomMsg.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.PhoneBookScreen.SEARCH));
        //Custom selection and insertion callbacks added to disable the cut,copy, paste menu popup
        mEditTxtCustomMessage.setCustomInsertionActionModeCallback(new CustomSelectionActionModeCursor());
        mEditTxtCustomMessage.setCustomSelectionActionModeCallback(new ActionModeCallBack());

        //To avoid double tap in search screen.
        mEditTxtCustomMessage.requestFocus();
        mEditTxtCustomMessage.requestFocusFromTouch();
        mEditTxtCustomMessage.setShowSoftInputOnFocus(true);
        //CACDF-173493:FIx for The START button isn't translated when changing keyboard language
        mEditTxtCustomMessage.setImeActionLabel(
                PhoneStringConstants.PhoneBookScreen.CONTACTS_KEYBOARD_START, EditorInfo.IME_ACTION_DONE);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set next available characters of contact names based on the search text
     * @param deviceId : Represents the device id of connected device
     * @param searchText : The search text
     * @return char : return available character array
     */
    private char[] setNextAvailableKeys(String deviceId, String searchText) {
        TraceLog.entryLog();
        char[] retValues = null;
        if (searchText != null && deviceId != null) {
            mLogUtility.info(PhoneHmiLogIds.PHONE_SEARCH_FRGMT_SET_AVAIABLE_KEYS_DEVICE_ID, deviceId);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deviceId = " + deviceId + " , searchText = " + searchText);
            char[] nextAvailableKeys = mPhoneBookPresenter.requestNextAvailableKeys(deviceId, searchText);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "nextAvailableKeys = " + Arrays.toString(nextAvailableKeys));
            if (nextAvailableKeys != null) {
                char[] lowerCaseKeysArray = new char[nextAvailableKeys.length];
                char[] upperCaseKeysArray = new char[nextAvailableKeys.length];
                for (int i = PhoneHmiConstants.FOR_LOOP_INITIAL_VALUE; i < nextAvailableKeys.length; i++) {
                    char lowerCaseKey = Character.toLowerCase(nextAvailableKeys[i]);
                    char upperCaseKey = Character.toUpperCase(nextAvailableKeys[i]);
                    lowerCaseKeysArray[i] = lowerCaseKey;
                    upperCaseKeysArray[i] = upperCaseKey;
                }
                StringBuilder stringBuilder = new StringBuilder(PhoneHmiConstants.ASCII_CODE_COUNT);
                stringBuilder.append(lowerCaseKeysArray);
                stringBuilder.append(upperCaseKeysArray);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                        "lowerCaseKeysArray = " + Arrays.toString(lowerCaseKeysArray));
                retValues = stringBuilder.toString().toCharArray();
            }
        } else {
            retValues = PhoneHmiConstants.KEYBOARD_CHARACTERS.toCharArray();
            mLogUtility.warn(PhoneHmiLogIds.SF_SNAK_SEARCH_TEXT_OR_DVCID_NULL);
        }
        TraceLog.exitLog();
        return retValues;
    }

    /**
     * @brief Method to handle the click of submit button.
     */
    private void onSubmitClick() {
        TraceLog.entryLog();
        String editFieldText = mEditTxtCustomMessage.getText().toString();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "_editFieldText_" + editFieldText);
        if (!editFieldText.equals(PhoneHmiConstants.EMPTY_CONTACT_NAME)) {
            mLogUtility.info(PhoneHmiLogIds.SEARCH_FRAGMENT_TEXT, editFieldText,
                    "_editFieldText_" + editFieldText);
            mPhoneBookPresenter.loadSearchInProgress();
            mPhoneBookPresenter.requestSearch(mDeviceId, editFieldText, PhoneHmiConstants.SearchType.SEARCH_BY_NAME);
            mPhoneBookPresenter.setSearchText(editFieldText);
        } else {
            mPhoneBookPresenter.changeScreen(PhoneHmiConstants.SCREEN_ID_PHONE_BOOK_FRAGMENT, null);
        }
        mPhoneBookPresenter.setIsAlreadyClicked(false);
        mLogUtility.info(PhoneHmiLogIds.PH_SF_SUBMIT_CLICK);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " submit search ");
        hideKeyboard();
        TraceLog.exitLog();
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
            mLogUtility.info(PhoneHmiLogIds.SEARCH_KEYBOARD_DISMISSED_ON_DEVICE_DISCONNECTION);
            hideKeyboard();
        }
    }

    /**
     * @brief Method to handle the close keyboard on activity pause.
     */
    @Override
    public void onKeyboardPause() {
        mLogUtility.info(PhoneHmiLogIds.PH_SF_ON_KEYBOARD_PAUSE);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " keyboardpause search ");
        hideKeyboard();
    }

    /**
     * @brief Method to dismiss Dialog Fragment
     */
    @Override
    public void dismissDialogFragment() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PH_SEARCH_DISMISS_POPUP_CALLED);
        mPhoneBookPresenter.setIsAlreadyClicked(false);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " dismiss search ");
        hideKeyboard();
        TraceLog.exitLog();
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
        mLogUtility.info(PhoneHmiLogIds.SEARCH_SCREEN_PROJECTION_STATUS_CHANGED,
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
        mLogUtility.info(PhoneHmiLogIds.SEARCH_FRAGMENT_KEYBOARD_CLOSE);
        onBackPressed();
        TraceLog.exitLog();
    }

    /**
     * @brief Call which implements interface for action modes
     */
    private class ActionModeCallBack implements ActionMode.Callback {

        /**
         * @brief Called when action mode is first created.
         * @param actionMode : ActionMode being created
         * @param menu : Menu used to populate action buttons
         * @return boolean : true if action mode created, otherwise false
         */
        public boolean onCreateActionMode(ActionMode actionMode, Menu menu) {
            return false;
        }

        /**
         * @brief Called to refresh an action mode
         * @param actionMode : ActionMode being created
         * @param menu : Menu used to populate action buttons
         * @return boolean : true if action mode prepared, otherwise false
         */
        public boolean onPrepareActionMode(ActionMode actionMode, Menu menu) {
            return false;
        }

        /**
         * @brief Called to report a user click
         * @param actionMode : ActionMode being created
         * @param item : The item that was clicked
         * @return boolean : true if action mode item clicked, otherwise false
         */
        public boolean onActionItemClicked(ActionMode actionMode, MenuItem item) {
            return false;
        }

        /**
         * @brief Called when action mode is destroyed
         * @param actionMode : ActionMode being destroyed
         */
        public void onDestroyActionMode(ActionMode actionMode) {
            //Do nothing
        }
    }

    /**
     * @brief Methods to dismiss popup
     */
    @Override
    public void dismissPopup() {
        TraceLog.entryLog();
        mLogUtility.info(PhoneHmiLogIds.PH_SF_DISMISS_POPUP_CALLED);
        mPhoneBookPresenter.setIsAlreadyClicked(false);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " dismiss search ");
        hideKeyboard();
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
     * @brief Method to set the notification of dialog dismiss Listener for search button
     * @param keyboardDialogDismissListener : object of keyboardDialogDismissListener
     */
    public void setDialogDismissListener(SearchKeyboardDialogDissmissListener keyboardDialogDismissListener) {
        this.mSearchKeyboardDissmisListener = keyboardDialogDismissListener;
    }

    /**
     * @brief Methods to perform HK back press
     */
    @Override
    public void onBackPressed() {
        TraceLog.entryLog();
        handleBackButtonPress();
        TraceLog.exitLog();

    }

    /**
     * Interface class used to communicate to views when the keyboard dismiss is hit.
     */
    public interface SearchKeyboardDialogDissmissListener {

        /**
         * @brief This function is triggered when dismiss is hit
         */
        void onSearchDialogDismissHit();
    }
}
