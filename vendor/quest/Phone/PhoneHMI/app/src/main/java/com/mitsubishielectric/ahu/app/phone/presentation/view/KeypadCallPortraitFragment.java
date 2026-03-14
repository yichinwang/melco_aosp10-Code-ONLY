/**
 * @file KeypadCallPortraitFragment.java
 * @brief Fragment class used to show keypad for 10.1 Portrait Variant
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Suraj Atmanandan
 */

package com.mitsubishielectric.ahu.app.phone.presentation.view;

import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.text.Editable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.ActionMode;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.phone.R;
import com.mitsubishielectric.ahu.app.phone.common.CallViewHandler;
import com.mitsubishielectric.ahu.app.phone.common.PhoneDrawableConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants.SearchType;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.common.PhoneStringConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneUtilities;
import com.mitsubishielectric.ahu.app.phone.common.components.CustomSelectionActionModeCursor;
import com.mitsubishielectric.ahu.app.phone.domain.model.PhoneBaseModel;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.CallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.DeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.ICallDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IDeviceDetailsPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.IPhoneBookPresenter;
import com.mitsubishielectric.ahu.app.phone.presentation.presenter.PhoneBookPresenter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.devicemanagerserviceinterface.DeviceData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.CallData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.PhoneConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Class used to show 10.1 Portrait variant single or nulti call keypad screen.
 */
public class KeypadCallPortraitFragment extends Fragment implements View.OnClickListener,
        View.OnLongClickListener, View.OnTouchListener, IPhoneBookView, ICallDetailsView {

    /**
     * Integer constants to identify onResume
     */
    public static final int ON_RESUME = 0;

    /**
     * Integer constants to set intial value
     */
    public static final int INTIAL_VALUE = 0;

    /**
     * Character constants to identify keyplus value
     */
    private static final char KEY_PLUS = '+';

    /**
     * String contants
     */
    private static final String KEY_SPACE = " ";
    private static final String KEY_LEFT_BRACKET = "(";
    private static final String KEY_RIGHT_BRACKET = ")";
    private static final String KEY_HYPHEN = "-";
    private static final String STRING_EMPTY = "";
    private static final String THREAD_HYPHEN = "hyphenrule";
    private static final String PARAM_DISPLAY_NAME = "searchDisplayName";
    private static final String PARAM_SEARCH_RESULT = "searchResultNumber";
    private static final String PARAM_SEARCH_TEXT = "searchText";
    private static final String PARAM_IS_AUTOFILLED = "isAutoFillSuccess";
    private static final String PARAM_UI_COMPONENT = "UIComponent";
    private static final String PARAM_DEVICE_LIST_NULL = "KeypadCallPortraitFragment mDeviceList Null";
    private static final String PARAM_CALL_LIST_NULL = "KeypadCallPortraitFragment mCallDataList Null/empty";
    private static final String PARAM_AUTOFILLED = "mIsAutoFilled ";
    private static final String PARAM_ACTIVE_DEVICE_ID = "mActiveDeviceId ";
    private static final String PARAM_DEVICE_ID = "deviceId ";

    /**
     * Instance of cyclic log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Variable used for storing keypad text without suggestion.
     */
    private String mActualKeypadText = "";

    /**
     * Handler instance to handle lifecycle methods
     */
    private final OnResumeHandler mOnResumeHandler;

    /**
     * Variable used for storing the auto filled status.
     */
    private boolean mIsSearchActive = false;

    /**
     * Audio status changed
     */
    private int mAudioState;

    /**
     * Device id
     */
    private String mDeviceId;

    /**
     * Flag variables to determine whether number is added or deleted
     */
    private boolean mIsAddNumber = false;

    /**
     * Variable used for storing last index of number in white color.
     */
    private int mWhiteTextEndPosition = 0;

    /**
     * boolean instance to store hold call status
     */
    private boolean mIsHoldCall = false;

    /**
     * CallData instance to store the active call data value
     */
    private CallData mActiveCallData;

    /**
     * String variable to store cursor left number while delete.
     */
    private String mCursorLeftNumberDelete = PhoneHmiConstants.EMPTY_SPACE;

    /**
     * Variable used for storing the left number with exta added digit.
     */
    String mCursorLeftNumberAdd = PhoneHmiConstants.STRING_EMPTY;

    /**
     * integer variable to store cursor postion on delete number
     */
    private int mCursorPositionDelete = PhoneHmiConstants.CONSTANT_ZERO;
    /**
     * boolean instance to store incoming call status
     */
    private int mKeypadState = PhoneHmiConstants.KeypadCall.ZERO;

    /**
     * Variable to store country code
     */
    private int mCountryCode;

    /**
     * Ui components
     */
    private LinearLayout mContainerBtnCallOne;
    private LinearLayout mContainerBtnCallTwo;
    private LinearLayout mLinearLayoutClear;
    private TextView mTxtCallerName;
    private EditText mEditCallNumber;
    private TextView mTxtCallOneName;
    private TextView mTxtCallTwoName;
    private TextView mImageButtonCallOne;
    private TextView mImageButtonCallTwo;

    /**
     * Integer array to identify button text ids
     */
    private int[] mButtonTxtArray = {
        R.id.txt_zero, R.id.txt_one, R.id.txt_two, R.id.txt_three, R.id.txt_four,
        R.id.txt_five, R.id.txt_six, R.id.txt_seven, R.id.txt_eight, R.id.txt_nine, R.id.txt_hash,
        R.id.txt_abc, R.id.txt_def, R.id.txt_ghi, R.id.txt_jkl, R.id.txt_mno,
        R.id.txt_pqr, R.id.txt_tuv, R.id.txt_wxy, R.id.txt_plus};

    /**
     * String array for button texts
     */
    private String[] mButtonTxtStringContantArray = {
        PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_ZERO, PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_ONE,
        PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_TWO, PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_THREE,
        PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_FOUR, PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_FIVE,
        PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_SIX, PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_SEVEN,
        PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_EIGHT, PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_NINE,
        PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_HASH, PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_ABC,
        PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_DEF, PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_GHI,
        PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_JKL, PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_MNO,
        PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_PQR, PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_TUV,
        PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_WXY, PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_PLUS};

    /**
     * Integer array to identify button container ids
     */
    private int[] mButtonContainerArray = {
        R.id.btn_container_zero, R.id.btn_container_one, R.id.btn_container_two, R.id.btn_container_three,
        R.id.btn_container_four, R.id.btn_container_five, R.id.btn_container_six, R.id.btn_container_seven,
        R.id.btn_container_eight, R.id.btn_container_nine, R.id.btn_container_star, R.id.btn_container_hash};

    /**
     * Character array corresponding to each button in keypad
     */
    private char[] mButtonTagArray = {'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', '*', '#'};

    /**
     * Values for setting dial buttons visibility
     */
    private int mButtonOneVisibility = View.GONE;
    private int mButtonTwoVisibility = View.GONE;

    /**
     * Presenter instance of active call
     */
    private ICallDetailsPresenter mCallDetailsPresenter;

    /**
     * Presenter instance of active device
     */
    private IDeviceDetailsPresenter mDeviceDetailsPresenter;

    /**
     * List to store connected devices.
     */
    private List<DeviceData> mDeviceList;

    /**
     * Screen active status.
     */
    private boolean mIsActive = false;

    /**
     * Instance of Context.
     */
    private Context mContext;

    /**
     * CountDownTimer instance for implementing long press on backspace button
     */
    private CountDownTimer mTimer = null;

    /**
     * List to store the Call details
     */
    private List<CallData> mCallDataList;

    /**
     * Timer handler to keep a delay for starting delete in backspace press.
     */
    private Handler mTimerHandler = null;

    /**
     * Handler to call hyphen rule logic
     */
    private Handler mHandlerThread;

    /**
     * Handler to perform hyphen logic
     */
    private Handler mWorkerThreadHandler;

    /**
     * Handler thread to perform hyphen logic
     */
    private HandlerThread mHandlerLogicThread;

    /**
     * Runnable task to delete in backspace press.
     */
    private Runnable mClearNumberRunnable;

    /**
     * Presenter instance of active device
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Variable used for storing the auto filled status.
     */
    private boolean mIsAutoFilled;

    /**
     * Variable used for storing the search text.
     */
    private int mSearchTextLength;

    /**
     * Variable used for storing the cursor position.
     */
    private int mCursorPosition = 0;

    /**
     * Variable used for storing active device id.
     */
    private String mActiveDeviceId;

    /**
     * Instance of FragmentLog Log
     */
    private FragmentLog mFragmentLog;

    /**
     * Flag variables to determine whether call buttons is clickable or not
     */
    private boolean mPhoneOneEnabled = false;
    private boolean mPhoneTwoEnabled = false;

    /**
     * Instance of class which handles view actions.
     */
    private CallViewHandler mCallViewHandler;

    /**
     * Boolean instance to store incoming call status
     */
    private String mActiveCallDeviceId;

    /**
     * @brief Constructor used to set KeypadCallPortraitFragment values.
     */
    public KeypadCallPortraitFragment() {
        TraceLog.entryLog();
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mCallViewHandler = new CallViewHandler(getContext());
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                KeypadCallPortraitFragment.class.getSimpleName());
        mOnResumeHandler = new OnResumeHandler(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method invoked when fragment created.
     * @param savedInstanceState : Bundle instance
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mFragmentLog.logOnCreate();
        mCallViewHandler = new CallViewHandler(getContext());
        mHandlerLogicThread = new HandlerThread(THREAD_HYPHEN);
        mHandlerLogicThread.start();
        mWorkerThreadHandler = new Handler(mHandlerLogicThread.getLooper());
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface view.
     * @param inflater           : LayoutInflater object that can be used to inflate any views in thefragment
     * @param container          : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in onSaveInstanceState(Bundle)
     * @return mView             : Return the View for the fragment's UI, or null.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        if (getActivity().getWindow() != null) {
            getActivity().getWindow().setSoftInputMode(WindowManager.LayoutParams
                    .SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Window Invalid value :" + getActivity().getWindow());
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ON_CREATE_VIEW_ACTIVE_DEVICE_ID, "onCreateView",
                    "Window Invalid value :" + getActivity().getWindow());
        }
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_keypad_call_portrait, container, false);
        if (view != null) {
            mContext = view.getContext();
            mPhoneBookPresenter.addView(this);
            initViews(view);
            setKeypadUiComponent();
            handleLogicMessage();
            setActiveStatus(true);
            mActiveDeviceId = mDeviceDetailsPresenter.getActivePhone();
            mCountryCode = PhoneBaseModel.getInstance().getVariantCountryCode();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, PARAM_ACTIVE_DEVICE_ID + mActiveDeviceId);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ON_CREATE_VIEW_ACTIVE_DEVICE_ID, mActiveDeviceId,
                    PARAM_ACTIVE_DEVICE_ID + mActiveDeviceId);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.KCPF_OCV_MVIEW_NULL);
        }
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Function is used to initialize UI Components.
     * @param view : View object for the fragment's UI.
     */
    private void initViews(View view) {
        TraceLog.entryLog();
        initButtonContainer(view);
        initTexts(view);

        mContainerBtnCallOne = view.findViewById(R.id.linear_layout_connected_device_one);
        mTxtCallOneName = view.findViewById(R.id.text_view_connected_device_one);
        mContainerBtnCallTwo = view.findViewById(R.id.linear_layout_connected_device_two);
        mTxtCallTwoName = view.findViewById(R.id.text_view_connected_device_two);
        mImageButtonCallOne = view.findViewById(R.id.image_button_call_one);
        mImageButtonCallTwo = view.findViewById(R.id.image_button_call_two);
        mImageButtonCallOne.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
        mImageButtonCallTwo.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
        mTxtCallerName = view.findViewById(R.id.text_view_caller_name);
        mEditCallNumber = view.findViewById(R.id.edit_text_call_keypad);
        mLinearLayoutClear = view.findViewById(R.id.linear_layout_backspace_call);

        // Listeners for Views
        /* Fix for CACDF-107261 */
        mLinearLayoutClear.setOnClickListener(this);
        mLinearLayoutClear.setSoundEffectsEnabled(true);
        /* Fix for CACDF-107261 */
        mLinearLayoutClear.setOnTouchListener(this);
        mLinearLayoutClear.setOnLongClickListener(this);
        mContainerBtnCallOne.setOnClickListener(this);
        mContainerBtnCallTwo.setOnClickListener(this);
        mTxtCallerName.setOnClickListener(this);
        mEditCallNumber.setOnClickListener(this);
        mEditCallNumber.setCustomInsertionActionModeCallback(new CustomSelectionActionModeCursor());
        mEditCallNumber.setCustomSelectionActionModeCallback(new ActionModeCallBack());
        mEditCallNumber.setShowSoftInputOnFocus(false);
        mActualKeypadText = mPhoneBookPresenter.getKeypadNumber();
        addTextWatcher();
        TraceLog.exitLog();
    }

    /**
     * @brief Function is used to add text watcher
     */
    private void addTextWatcher() {
        TraceLog.entryLog();
        KeypadEditWatcher keypadEditWatcher = new KeypadEditWatcher();
        mEditCallNumber.addTextChangedListener(keypadEditWatcher);
        if (mPhoneBookPresenter != null) {
            mEditCallNumber.setText(mPhoneBookPresenter.getKeypadNumber());
        } else {
            sLogUtility.warn(PhoneHmiLogIds.KCPF_ATW_MPHNBOOK_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function is used to initialize numberpad text components.
     * @param view : Instance of View
     */
    private void initTexts(View view) {
        TraceLog.entryLog();
        TextView mButtonTxt;
        // Initialise & Set Text for all number key buttons
        for (int i = INTIAL_VALUE; i < mButtonTxtArray.length; i++) {
            mButtonTxt = view.findViewById(mButtonTxtArray[i]);
            mButtonTxt.setText(mButtonTxtStringContantArray[i]);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function is used to initialize numberpad button components.
     * @param view : Instance of View
     */
    private void initButtonContainer(View view) {
        TraceLog.entryLog();
        LinearLayout mBtnContainer;
        // Initialise, Tag & Add Click Listeners for all number key buttons
        for (int i = INTIAL_VALUE; i < mButtonContainerArray.length; i++) {
            mBtnContainer = view.findViewById(mButtonContainerArray[i]);
            mBtnContainer.setTag(mButtonTagArray[i]);
            mBtnContainer.setOnClickListener(this);
            if (i == INTIAL_VALUE) {
                // Need to set long click listener with Zero Button to get '+' symbol
                mBtnContainer.setOnLongClickListener(this);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when activity is becoming visible to the user.
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        super.onStart();
        mFragmentLog.logOnStart();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method invoked on resume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        setKeypadUiComponent();
        mFragmentLog.logOnResume();
        /*Fix for CACDF-6634 Start*/
        mOnResumeHandler.sendMessage(mOnResumeHandler.obtainMessage(ON_RESUME));
        /*Fix for CACDF-6634 End*/
        TraceLog.exitLog();
    }

    /**
     * @brief This Overridden function is called to have the fragment instantiate its user interface view
     * @param view : The View for the fragment's UI.
     * @param savedInstanceState : Contains the data that most recently supplied in onSaveInstanceState(Bundle).
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onViewCreated(view, savedInstanceState);
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_POTRAIT_ON_VIEW_CREATED);
        //Set keypad call buttons corresponding to connected devices and active calls.
        setKeypadCallOption();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set Ui components.
     */
    private void loadUiComponents() {
        TraceLog.entryLog();
        mImageButtonCallOne.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
        mImageButtonCallTwo.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
        mContainerBtnCallOne.setBackground(PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.Selector.SELECTOR_KEYPAD_CALL_BTN));
        mContainerBtnCallTwo.setBackground(PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.Selector.SELECTOR_KEYPAD_CALL_BTN));
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        setActiveStatus(false);
        mPhoneBookPresenter.removeView(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method invoked on destroy.
     */
    @Override
    public void onDestroy() {
        TraceLog.entryLog();
        if (mWorkerThreadHandler != null) {
            mWorkerThreadHandler = null;
        }
        if (mHandlerLogicThread != null) {
            mHandlerLogicThread.quit();
            mHandlerLogicThread = null;
        }
        super.onDestroy();
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method used to set click listeners for Ui components.
     * @param view : Instance of View
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        if (view != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, PARAM_UI_COMPONENT + view.getId());
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ON_CLICK_UICOMPONENT_GET_ID, view.getId(),
                    PARAM_UI_COMPONENT + view.getId());
            int id = view.getId();
            if (id == R.id.linear_layout_connected_device_one) {
                if (mPhoneOneEnabled) {
                    dialNumber(PhoneHmiConstants.CONNECTED_DEVICE_ONE);
                } else {
                    mDeviceDetailsPresenter.playRejectionTone();
                }
            } else if (id == R.id.linear_layout_connected_device_two) {
                if (mPhoneTwoEnabled) {
                    dialNumber(PhoneHmiConstants.CONNECTED_DEVICE_TWO);
                } else {
                    mDeviceDetailsPresenter.playRejectionTone();
                }
            } else if (id == R.id.edit_text_call_keypad) {
                int cursorPosition = mEditCallNumber.getSelectionStart();
                mEditCallNumber.setSelection(cursorPosition);
            } else {
                if (view.getTag() != null) {
                    char digit = (char) view.getTag();
                    addNumber(digit);
                    playDtmfTone(digit);
                }
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.KCPF_OC_VIEW_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method used to set long click listeners for Ui components.
     * @param view : Instance of View
     * @return boolean Return true if the callback consumed the long click, false otherwise.
     */
    @Override
    public boolean onLongClick(View view) {
        TraceLog.entryLog();
        if (view != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, PARAM_UI_COMPONENT + view.getId());
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ON_LONG_CLICK_UICOMPONENT_GET_ID, view.getId(),
                    PARAM_UI_COMPONENT + view.getId());
            char digit = Character.MAX_VALUE;
            int id = view.getId();
            if (id == R.id.btn_container_zero) {
                digit = KEY_PLUS;
            } else if (id == R.id.linear_layout_backspace_call) {
                mEditCallNumber.setText(PhoneHmiConstants.STRING_EMPTY);
                clearKeypadTextandCursorPosition();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid value :" + view.getId());
                sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ON_LONG_CLICK_UICOMPONENT_INVALID_GET_ID, view.getId(),
                        "UIComponent Invalid value :" + view.getId());
            }
            if (!isSearchNotPossible() && digit != Character.MAX_VALUE) {
                addNumber(digit);
                playDtmfTone(digit);
            }
        }
        TraceLog.exitLog();
        return true;
    }

    /**
     * @brief Overridden method used to set touch listeners for Ui components.
     * @param view  : Instance of View
     * @param event : motion event
     * @return boolean Return true if the callback consumed the touch, false otherwise.
     */
    @Override
    public boolean onTouch(View view, MotionEvent event) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "UIComponent  : " + view.getId());
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ON_TOUCH_UICOMPONENT_GET_ID, view.getId(),
                PARAM_UI_COMPONENT + view.getId());
        int id = view.getId();
        if (id == R.id.linear_layout_backspace_call) {
            backspaceHandler(event);
            /* Fix for CACDF-107261 */
            mLinearLayoutClear.performClick();
            /* Fix for CACDF-107261 */
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid component");
            sLogUtility.warn(PhoneHmiLogIds.KEYPAD_FRAGMENT_ON_TOUCH_UICOMPONENT_INVALID_COMPONENT,
                    "Invalid UIComponent", " Invalid UIComponent");

        }
        return false;
    }

    /**
     * @brief Method used to set visibility of call buttons corresponding to connected devices and active calls.
     */
    public void setKeypadCallOption() {
        TraceLog.entryLog();
        if (mDeviceDetailsPresenter != null) {
            mDeviceList = mDeviceDetailsPresenter.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
            if (mDeviceList != null && !mDeviceList.isEmpty()) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceList size :"
                        + mDeviceList.size());
                sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_SET_KEYPAD_CALL_OPTION_DEVICE_LIST_SIZE,
                        mDeviceList.size(), "mDeviceList size :" + mDeviceList.size());
                List<CallData> callList = mCallDetailsPresenter.getCurrentCalls();
                if (callList != null && !callList.isEmpty()) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callList :" + callList.toString());
                    sLogUtility.warn(PhoneHmiLogIds.KEYPAD_FRAGMENT_SET_KEYPAD_CALL_OPTION_CALLLIST,
                            callList.toString());
                    boolean status = checkCallAvailability(callList);
                    setCallButtonVisibility();
                    if (status) {
                        if (mEditCallNumber != null && !mEditCallNumber.getText().toString().isEmpty()) {
                            setCallButtonEnable();
                        } else {
                            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mEditCallNumber Null");
                            sLogUtility.warn(PhoneHmiLogIds.KCPF_SKCO_MEDIT_CALL_NMBR_NULL);
                        }
                    } else {
                        //CACDF-87815 :Dial button not  disabled after resuming from hold.
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Call is active or dialing state");
                        setCallButtonDisable();
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callList Null");
                    sLogUtility.warn(PhoneHmiLogIds.KCPF_SKCO_CALL_LIST_NULL);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, PARAM_DEVICE_LIST_NULL);
                sLogUtility.warn(PhoneHmiLogIds.KCPF_SKCO_MDVC_LIST_NULL_OR_EMPTY);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter Null/empty");
            sLogUtility.warn(PhoneHmiLogIds.KCPF_SKCO_MDVC_DTLS_PRSNTR_NULL_OR_EMPTY);
        }
        mContainerBtnCallOne.setVisibility(mButtonOneVisibility);
        mContainerBtnCallTwo.setVisibility(mButtonTwoVisibility);

        if (mEditCallNumber != null) {
            if (mButtonOneVisibility == View.GONE && mButtonTwoVisibility == View.GONE) {
                mEditCallNumber.setFocusable(false);
            } else {
                mEditCallNumber.setFocusableInTouchMode(true);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to  disable call buttons when call is resuming from hold  For 10.1 P .
     */
    public void setCallButtonDisable() {
        TraceLog.entryLog();
        List<CallData> callList = mCallDetailsPresenter.getCurrentCalls();
        if (callList != null && !callList.isEmpty()) {
            sLogUtility.warn(PhoneHmiLogIds.KEYPAD_FRAGMENT_SET_CALL_BUTTON_DISABLE_CALLLIST,
                    callList.toString());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callList :" + callList.toString());
            CallData callData = callList.get(PhoneHmiConstants.CallListIndices.CALLLIST_INDEX_ZERO);
            if (callList.size() == PhoneHmiConstants.CallListCountIndices.CALLLIST_COUNT_ONE
                    && callData != null
                    && callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                    && !callData.getIsConference()) {
                mPhoneOneEnabled = false;
                mPhoneTwoEnabled = false;
                mContainerBtnCallOne.setSoundEffectsEnabled(mPhoneTwoEnabled);
                mContainerBtnCallTwo.setSoundEffectsEnabled(mPhoneTwoEnabled);
                mContainerBtnCallOne.setEnabled(mPhoneTwoEnabled);
                mContainerBtnCallTwo.setEnabled(mPhoneTwoEnabled);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.KEYPAD_FRAGMENT_SET_CALL_BUTTON_DISABLE_CALLLIST_NULL);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set visibility of call buttons corresponding to connected devices and active calls.
     */
    public void setCallButtonVisibility() {
        TraceLog.entryLog();
        if (mCallDetailsPresenter != null) {
            List<CallData> currentCalls = mCallDetailsPresenter.getCurrentCalls();
            if (currentCalls != null) {
                for (CallData callData : currentCalls) {
                    if (callData.getCallStatus() == CallData.CALL_STATE_HOLD) {
                        this.mActiveCallDeviceId = callData.getDeviceId();
                    }
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "CallData Null/empty");
                sLogUtility.warn(PhoneHmiLogIds.KCPF_SCBV_CALLDATA_NULL_OR_EMPTY);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mCallDetailsPresenter Null/empty");
            sLogUtility.warn(PhoneHmiLogIds.KCPF_SCBV_MCALL_DTLS_PRSNTR_NULL_OR_EMPTY);
        }
        if (mDeviceList != null) {
            if (mDeviceList.size() == PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ONE) {
                if (mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ZERO) != null) {
                    setCallButtonVisibilityForOneDevice();
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceList.get(0) Null");
                    sLogUtility.warn(PhoneHmiLogIds.KCPF_SCBV_MDVC_LIST_GET_ZERO_NULL);
                }
            } else if (mDeviceList.size() > PhoneHmiConstants.CONNECTED_DEVICE_ONE) {
                setCallButtonVisibilityForTwoDevices();
            } else {
                //Do Nothing
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, PARAM_DEVICE_LIST_NULL);
            sLogUtility.warn(PhoneHmiLogIds.KCPF_SCBV_MDVC_LIST_NULL_OR_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set visibility of call button corresponding to connected device and active call.
     */
    private void setCallButtonVisibilityForOneDevice() {
        TraceLog.entryLog();
        mButtonOneVisibility = View.VISIBLE;
        mButtonTwoVisibility = View.GONE;
        mImageButtonCallOne.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
        String deviceNameOne = null;
        if (mDeviceList != null && (mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceName() != null)) {
            deviceNameOne = mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceName();
            if (deviceNameOne != null) {
                mTxtCallOneName.setText(checkDeviceName(deviceNameOne));
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceNameOne Null/empty");
                sLogUtility.warn(PhoneHmiLogIds.KCPF_SCBVFOD_DVC_NAME_ONE_NULL_OR_EMPTY);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, PARAM_DEVICE_LIST_NULL);
            sLogUtility.warn(PhoneHmiLogIds.KCPF_SCBVFOD_MDVC_LIST_NULL_OR_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set visibility of call buttons corresponding to connected devices and active calls.
     */
    private void setCallButtonVisibilityForTwoDevices() {
        TraceLog.entryLog();
        String deviceNameOne = null;
        String deviceNameTwo = null;
        if ((mDeviceList != null)
                && (mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ZERO) != null)
                && mActiveCallDeviceId != null
                && mActiveCallDeviceId.equals(mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ZERO)
                .getDeviceId())) {
            mButtonOneVisibility = View.VISIBLE;
            mButtonTwoVisibility = View.VISIBLE;
            mImageButtonCallTwo.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
            mImageButtonCallOne.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
            deviceNameOne = mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceName();
            mTxtCallOneName.setText(checkDeviceName(deviceNameOne));
            deviceNameTwo = mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ONE).getDeviceName();
            mTxtCallTwoName.setText(checkDeviceName(deviceNameTwo));
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Phone1 Button Visible");
            sLogUtility.info(PhoneHmiLogIds.PHONE1_BUTTON_STATUS, mButtonOneVisibility,
                    "mButtonOneVisibility");
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Phone2 Button Visible");
            sLogUtility.info(PhoneHmiLogIds.PHONE2_BUTTON_STATUS, mButtonTwoVisibility,
                    "mButtonTwoVisibility");
        } else if ((mDeviceList != null)
                && (mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ONE) != null)
                && mActiveCallDeviceId != null
                && (mActiveCallDeviceId.equals(mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ONE)
                .getDeviceId()))) {
            mButtonOneVisibility = View.VISIBLE;
            mButtonTwoVisibility = View.VISIBLE;
            deviceNameTwo = mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ONE).getDeviceName();
            mTxtCallTwoName.setText(checkDeviceName(deviceNameTwo));
            mImageButtonCallTwo.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Two Button Visible :");
            sLogUtility.info(PhoneHmiLogIds.KCP_FRAGMNT_TWO_BTN_VISIBLE);
        } else if ((mDeviceList != null)) {
            deviceNameOne = mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ONE).getDeviceName();
            mTxtCallTwoName.setText(checkDeviceName(deviceNameOne));
            mImageButtonCallTwo.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
            mButtonTwoVisibility = View.VISIBLE;
            mButtonOneVisibility = View.VISIBLE;
            deviceNameTwo = mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceName();
            mTxtCallOneName.setText(checkDeviceName(deviceNameTwo));
            mImageButtonCallOne.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Else Button Visible :");
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceList.get(0) and get(1) Null");
            sLogUtility.warn(PhoneHmiLogIds.KCPF_SCBVFTD_MDVC_LIST_NULL);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.KCPF_SCBVFTD_MDEVICE_LIST_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if device name is null or not
     * @param deviceName : represents the device name from service.
     * @return String : returns the device name as String.
     */
    private String checkDeviceName(String deviceName) {
        TraceLog.entryLog();
        if (deviceName == null || deviceName.isEmpty()) {
            deviceName = PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DeviceList.DEFAULT_BLUETOOTH_DEVICE_NAME);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CHECK_DEVICE_NAME, deviceName);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "checkDeviceName Null/empty");
            sLogUtility.warn(PhoneHmiLogIds.KCPF_CDN_DVC_NAME_NULL_OR_EMPTY);
        }
        TraceLog.exitLog();
        return String.format(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.KeyPadScreen.CALL_BUTTON_NAME_PREFIX), deviceName);
    }

    /**
     * @brief Method to update components based on calls.
     */
    public void setKeypadUiComponent() {
        TraceLog.entryLog();
        List<CallData> currentCalls = mCallDetailsPresenter.getCurrentCalls();
        boolean isActiveCall = false;
        if (currentCalls != null) {
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_SET_KEYPAD_UICOMPONENT_CURRENT_CALLS,
                    currentCalls.toString(), "Current calls");
            for (CallData callData : currentCalls) {
                if (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                        || callData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                    isActiveCall = true;
                    break;
                }
                if (callData.getCallStatus() == CallData.CALL_STATE_HOLD) {
                    this.mIsHoldCall = true;
                    this.mActiveCallDeviceId = callData.getDeviceId();
                }
            }
            if (isActiveCall && ((currentCalls.size() == PhoneHmiConstants.CallListCountIndices.CALLLIST_COUNT_ONE)
                    || (currentCalls.size() == PhoneHmiConstants.CallListCountIndices.CALLLIST_COUNT_TWO))) {
                displayKeypadSingleCall();
            } else if (mIsHoldCall && ((currentCalls.size()
                    == PhoneHmiConstants.CallListCountIndices.CALLLIST_COUNT_ONE)
                    || (currentCalls.size() == PhoneHmiConstants.CallListCountIndices.CALLLIST_COUNT_TWO))) {
                displayKeypadHoldCallView();
                mIsHoldCall = false;
            } else if (currentCalls.size() >= PhoneHmiConstants.CallListCountIndices.CALLLIST_COUNT_TWO) {
                displayKeypadMultiCall();
            } else {
                displayKeypadDefaultView();
            }
        } else {
            displayKeypadDefaultView();
            sLogUtility.warn(PhoneHmiLogIds.KEYPAD_FRAGMENT_SET_KEYPAD_UI_COMPONENT_CURRENT_CALLS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To display SingleCall View in Keypad
     */
    private void displayKeypadSingleCall() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_DISPLAY_KEYPAD_SINGLE_CALL_VIEW);
        mKeypadState = PhoneHmiConstants.KeypadCall.ONE;
        if (mCallDataList != null) {
            for (CallData callData : mCallDataList) {
                if (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE) {
                    this.mActiveCallData = callData;
                    break;
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, PARAM_CALL_LIST_NULL);
            sLogUtility.warn(PhoneHmiLogIds.KCPF_DKSC_MCALL_DATA_LIST_NULL_OR_EMPTY);
        }
        mCallViewHandler.setCallData(mCallDataList);
        mCallViewHandler.keypadSingleCallAudioTransferStatusChanged(mDeviceId, mAudioState, mKeypadState);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mKeypadSingleCallLayout" + mKeypadState);
        TraceLog.exitLog();
    }

    /**
     * @brief To display SingleCall View in Keypad
     */
    private void displayKeypadMultiCall() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_DISPLAY_KEYPAD_MULTI_CALL_VIEW);
        mKeypadState = PhoneHmiConstants.KeypadCall.TWO;
        mCallViewHandler.setCallData(mCallDataList);
        if (mCallDataList != null) {
            for (CallData callData : mCallDataList) {
                if (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE) {
                    this.mActiveCallData = callData;
                    break;
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, PARAM_CALL_LIST_NULL);
            sLogUtility.warn(PhoneHmiLogIds.KCPF_DKMC_MCALL_DATA_LIST_NULL_OR_EMPTY);
        }
        mCallViewHandler.keypadSingleCallAudioTransferStatusChanged(mDeviceId, mAudioState, mKeypadState);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mKeypadMultiCallLayout" + mKeypadState);
        TraceLog.exitLog();
    }

    /**
     * @brief To display SingleCall View in Keypad
     */
    private void displayKeypadHoldCallView() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_DISPLAY_KEYPAD_HOLD_CALL_VIEW);
        mKeypadState = PhoneHmiConstants.KeypadCall.THREE;
        setKeypadCallOption();
        enableDisableCall(mEditCallNumber.getText().toString());
        mCallViewHandler.keypadSingleCallAudioTransferStatusChanged(mDeviceId, mAudioState, mKeypadState);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mKeypadHoldViewLayout" + mKeypadState);
        TraceLog.exitLog();
    }

    /**
     * @brief To display SingleCall View in Keypad
     */
    private void displayKeypadDefaultView() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_DISPLAY_KEYPAD_DEFAULT_VIEW);
        mKeypadState = PhoneHmiConstants.KeypadCall.ZERO;
        mButtonTwoVisibility = View.GONE;
        loadUiComponents();
        setKeypadCallOption();
        enableDisableCall(mEditCallNumber.getText().toString());
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mKeypadEditViewLayout" + mKeypadState);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update screen based on the call status changes.
     * @param callDataList : List value represents various call status.
     */
    public void callStatusChangedForBase(@Nullable List<CallData> callDataList) {
        TraceLog.entryLog();
        this.mCallDataList = new ArrayList<>(callDataList);
        if (callDataList != null && !callDataList.isEmpty()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callDataList : " + callDataList);
            for (CallData callData : callDataList) {
                if (callData != null) {
                    int callStatus = callData.getCallStatus();
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callStatus : " + callStatus);
                    if (callStatus == CallData.CALL_STATE_DIALING
                            || callStatus == CallData.CALL_STATE_TERMINATED) {
                        mEditCallNumber.setText(PhoneHmiConstants.STRING_EMPTY);
                        clearKeypadTextandCursorPosition();
                        mActualKeypadText = PhoneHmiConstants.STRING_EMPTY;
                        mPhoneBookPresenter.setKeypadNumber(PhoneHmiConstants.STRING_EMPTY);
                        mTxtCallerName.setText(PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
                        mPhoneBookPresenter.setKeypadTitleText(PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
                        break;
                    } else {
                        // Do Nothing
                    }
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callData Null/empty");
                    sLogUtility.warn(PhoneHmiLogIds.KCPF_CSCFB_CALL_DATA_NULL_OR_EMPTY);
                }
            }
            clearActiveCallDeviceId();
            setKeypadUiComponent();
            setKeypadCallOption();
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callDataList Null/empty");
            sLogUtility.warn(PhoneHmiLogIds.KCPF_CSCFB_CALL_DATA_LIST_NULL_OR_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used clear active call device id
     */
    private void clearActiveCallDeviceId() {
        TraceLog.entryLog();
        if (mCallDataList != null) {
            for (CallData callData : mCallDataList) {
                if (callData != null
                        && callData.getCallStatus() == CallData.CALL_STATE_TERMINATED
                        && callData.getDeviceId() != null
                        && callData.getDeviceId().equals(mActiveCallDeviceId)) {
                    mActiveCallDeviceId = null;
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, PARAM_CALL_LIST_NULL);
            sLogUtility.warn(PhoneHmiLogIds.KCPF_CACDI_MCALL_DATA_LIST_NULL_OR_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set enable or disable of call buttons corresponding to connected
     *        devices and active calls.
     */
    private void setCallButtonEnable() {
        TraceLog.entryLog();
        mPhoneOneEnabled = false;
        mPhoneTwoEnabled = false;
        if (mDeviceDetailsPresenter != null) {
            mDeviceList = mDeviceDetailsPresenter.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
            if (mDeviceList != null) {
                List<CallData> callList = mCallDetailsPresenter.getCurrentCalls();
                if (callList != null && callList.size() > PhoneHmiConstants.CallListCountIndices
                        .CALLLIST_COUNT_ZERO) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceList : " + mDeviceList);
                    sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_SET_CALL_BUTTON_ENABLE_DEVICE_LIST_SIZE,
                            mDeviceList.size(), "mDeviceList size : " + mDeviceList.size());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callList : " + callList);

                    sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_SET_CALL_BUTTON_ENABLE_CALL_LIST_SIZE,
                            callList.size(), "callList size : " + callList.size());
                    CallData callData = callList.get(PhoneHmiConstants.CallListIndices.CALLLIST_INDEX_ZERO);
                    //Checking current call size is one and call status is hold
                    if (callList.size() == PhoneHmiConstants.CallListCountIndices.CALLLIST_COUNT_ONE
                            && callData.getCallStatus() == CallData.CALL_STATE_HOLD
                            && !callData.getIsConference()) {
                        if (mDeviceList.size() > PhoneHmiConstants.DeviceListCountIndices
                                .DEVICELIST_COUNT_ZERO && callData.getDeviceId().equals(mDeviceList
                                .get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceId())) {
                            mPhoneOneEnabled = true;
                            mPhoneTwoEnabled = true;
                        } else if (mDeviceList.size() > PhoneHmiConstants.DeviceListCountIndices
                                .DEVICELIST_COUNT_ONE && callData.getDeviceId().equals(mDeviceList
                                .get(PhoneHmiConstants.DEVICE_INDEX_ONE).getDeviceId())) {
                            mPhoneTwoEnabled = true;
                            mPhoneOneEnabled = true;
                        } else {
                            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceList.size() : "
                                    + mDeviceList.size());
                        }
                    } else {
                        TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "call state not hold ");
                        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_SET_CALL_BUTTON_ENABLE_CALL_STATE_NOT_HOLD);
                    }
                } else {
                    mPhoneOneEnabled = true;
                    mPhoneTwoEnabled = true;
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callList not empty");
                    sLogUtility.warn(PhoneHmiLogIds.KCPF_SCBE_CALL_LIST_NULL);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, PARAM_DEVICE_LIST_NULL);
                sLogUtility.warn(PhoneHmiLogIds.KCPF_SCBE_MDVC_LIST_NULL_OR_EMPTY);
            }
            if (mContext != null) {
                mContainerBtnCallOne.setSoundEffectsEnabled(mPhoneOneEnabled);
                mContainerBtnCallTwo.setSoundEffectsEnabled(mPhoneTwoEnabled);
                mContainerBtnCallOne.setEnabled(mPhoneOneEnabled);
                mContainerBtnCallTwo.setEnabled(mPhoneTwoEnabled);
            } else {
                sLogUtility.warn(PhoneHmiLogIds.KCPF_SCBE_CONTEXT_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceDetailsPresenter Null/empty");
            sLogUtility.warn(PhoneHmiLogIds.KCPF_SCBE_MDVC_DTLS_PRSNTR_NULL_OR_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check whether a call is available and if it is in hold state or not
     * @param callList : Call list data
     * @return boolean : Returns true if call is empty or single call is in hold state, else false
     */
    private boolean checkCallAvailability(List<CallData> callList) {
        TraceLog.entryLog();
        boolean status = false;
        if (callList != null) {
            if (callList.isEmpty()) {
                status = true;
            } else if (callList.size() == PhoneHmiConstants.CallListCountIndices.CALLLIST_COUNT_ONE) {
                CallData callData = callList.get(PhoneHmiConstants.CallListIndices.CALLLIST_INDEX_ZERO);
                if (callData != null && (callData.getCallStatus() == CallData.CALL_STATE_HOLD
                        || callData.getCallStatus() == CallData.CALL_STATE_INCOMING)) {
                    status = true;
                }
            } else {
                //Do Nothing
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    PARAM_CALL_LIST_NULL);
            sLogUtility.warn(PhoneHmiLogIds.KCPF_CCA_MCALLDATA_LIST_NULL_OR_EMPTY);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Get function for screen active status
     * @return boolean : Return the screen active status
     */
    public boolean getActiveStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "KeypadCallPortraitFragment ActiveStatus: " + mIsActive);
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_GET_ACTIVE_STATUS_IS_ACTIVE, mIsActive,
                "KeypadCallPortraitFragment ActiveStatus: " + mIsActive);
        return mIsActive;
    }

    /**
     * @brief Set function for screen active status
     * @param isActive : Contains the screen active status
     */
    public void setActiveStatus(boolean isActive) {
        TraceLog.entryLog();
        this.mIsActive = isActive;
        mCallViewHandler.setActiveStatus(isActive);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set entered number to the edit field.
     * @param digit : The digit entered in the keypad
     */
    private void addNumber(char digit) {
        TraceLog.entryLog();
        /*boolan value stores the status of add number is clicked*/
        mIsAddNumber = true;
        if (!mIsSearchActive) {
            //Keypad input will be considered only when there is no pending aidl search to be finished
            //This flag should be set to true before initiating search aidl call
            //This flag will be reset after completing each aidl call
            String fullNumber = mEditCallNumber.getText().toString();
            int cursorPosition = mEditCallNumber.getSelectionStart();
            String cursorLeftNumber;
            String cursorRightNumber = STRING_EMPTY;
            String tempNumber;
            cursorLeftNumber = fullNumber.substring(PhoneHmiConstants.CONSTANT_ZERO, cursorPosition)
                    .replaceAll(PhoneHmiConstants.REGX_SPECIAL_CHARACTERS, STRING_EMPTY);
            /*mIsAutoFille true indicates there is an autosuggested number in the keypad at present*/
            if (mIsAutoFilled) {
                /*intermediate addition of a number in an auto-suggested case.*/
                if (cursorPosition < mWhiteTextEndPosition) {
                    cursorRightNumber = fullNumber.substring(cursorPosition, mWhiteTextEndPosition)
                            .replaceAll(PhoneHmiConstants.REGX_SPECIAL_CHARACTERS, STRING_EMPTY);
                    tempNumber = cursorLeftNumber + digit + cursorRightNumber;
                } else {
                    tempNumber = cursorLeftNumber + digit;
                }
            } else {
                if (cursorPosition < fullNumber.length()) {
                    cursorRightNumber = fullNumber.substring(cursorPosition, fullNumber.length())
                            .replaceAll(PhoneHmiConstants.REGX_SPECIAL_CHARACTERS, STRING_EMPTY);
                    tempNumber = cursorLeftNumber + digit + cursorRightNumber;
                } else {
                    tempNumber = cursorLeftNumber + digit;
                }
            }
            /*cursor left number used to find the new cursor position in result formatted number*/
            mCursorLeftNumberAdd = cursorLeftNumber + digit;

            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CALL_PORTRAIT_ADD_NUMBER_IS_AUTO_FILLED, mIsAutoFilled);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CALL_PORTRAIT_ADD_NUMBER_CURSOR_POSITION,
                    new Integer[]{cursorPosition, mWhiteTextEndPosition, fullNumber.length()});
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CALL_PORTRAIT_ADD_NUMBER_FULL_NUMBER, fullNumber);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CALL_PORTRAIT_LEFT_CURSOR_NUMBER, cursorLeftNumber);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CALL_PORTRAIT_RIGHT_CURSOR_NUMBER, cursorRightNumber);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CALL_PORTRAIT_ADD_TEMP_NUMBER, tempNumber);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CALL_PORTRAIT_CURSOR_LEFT_NUMBER_ADD,
                    mCursorLeftNumberAdd);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CALL_PORTRAIT_SEARCH_NOT_POSSIBLE_STATUS,
                    isSearchNotPossible());
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "addNumber() mIsAutoFilled:" + mIsAutoFilled
                    + " cursorPosition:" + cursorPosition + " fullNumber:" + fullNumber + "cursorLeftNumber:"
                    + cursorLeftNumber + " cursorRightNumber:" + cursorRightNumber + " tempNumber:"
                    + tempNumber + " isSearchNotPossible():" + isSearchNotPossible());

            mIsAutoFilled = false;
            if (!isSearchNotPossible() && mActiveDeviceId != null
                    && mPhoneBookPresenter.getPbapProfileConnectionStatus(mActiveDeviceId)
                    == BluetoothProfile.STATE_CONNECTED) {
                mIsSearchActive = true;
                mPhoneBookPresenter.requestSearch(mActiveDeviceId, tempNumber, SearchType.SEARCH_BY_NUMBER);
                sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CALL_PORTRAIT_ADD_NUMBER_DEVICE_ID, mActiveDeviceId);
            } else {
                notifyKeypadSearchResult(tempNumber, tempNumber, tempNumber, PhoneHmiConstants.CONSTANT_ZERO);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Active device id is null!! ");
                sLogUtility.warn(PhoneHmiLogIds.KCPF_AN_ACTIVE_DVC_ID_NULL);
            }
            mPhoneBookPresenter.setKeypadNumber(tempNumber);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update UI changes
     */
    private void handleLogicMessage() {
        TraceLog.entryLog();
        mHandlerThread = new Handler(Looper.getMainLooper()) {
            @Override
            public void handleMessage(Message msg) {
                super.handleMessage(msg);
                //Perform UI actions after APAC logic
                Bundle bundle = msg.getData();
                String searchDisplayName = bundle.getString(PARAM_DISPLAY_NAME);
                String searchResultNumber = bundle.getString(PARAM_SEARCH_RESULT, STRING_EMPTY);
                String searchText = bundle.getString(PARAM_SEARCH_TEXT);
                int searchResultNumberLength = bundle.getInt(PhoneHmiConstants.SEARCH_RESULT_NUMBER_LENGTH);
                int isAutoFillSuccess = bundle.getInt(PARAM_IS_AUTOFILLED);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "handleHyphenLogic Called"
                        + " searchText : " + searchText);
                if (isAutoFillSuccess == PhoneConstants.DEFAULT_VALUE_ONE) {
                    SpannableString spannableString = new SpannableString(searchResultNumber);
                    /*start and end position of white text in the keypad*/
                    int  startPositionWhite = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
                    int endPositionWhite = ((mCursorPosition <= searchResultNumber.length()) ? mCursorPosition
                            : searchResultNumberLength);
                    spannableString.setSpan(new ForegroundColorSpan(Color.WHITE),
                            startPositionWhite, endPositionWhite, PhoneHmiConstants.DEFAULT_INDEX_ZERO);
                    /*start and end position of grey text in the keypad*/
                    int  startPositionGrey = ((mCursorPosition <= searchResultNumber.length())
                            ? mCursorPosition : searchResultNumber.length());
                    int endPositionGrey = ((searchResultNumberLength <= searchResultNumber.length())
                            ? searchResultNumberLength : searchResultNumber.length());
                    spannableString.setSpan(new ForegroundColorSpan(Color.GRAY),
                            startPositionGrey, endPositionGrey, PhoneHmiConstants.DEFAULT_INDEX_ZERO);
                    SpannableStringBuilder builder = new SpannableStringBuilder();
                    builder.append(spannableString);
                    mIsAutoFilled = true;
                    mActualKeypadText = searchText;
                    mEditCallNumber.setText(builder, TextView.BufferType.SPANNABLE);
                    mEditCallNumber.requestFocus();
                    mEditCallNumber.setSelection(mCursorPosition >= searchResultNumberLength
                            ? searchResultNumberLength : mCursorPosition);
                    mTxtCallerName.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
                    mPhoneBookPresenter.setKeypadTitleText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
                    mTxtCallerName.setText(searchDisplayName);
                } else {
                    mEditCallNumber.setText(searchText);
                    mActualKeypadText = searchText;
                    /*setting cursor position to show in  the keypad*/
                    mEditCallNumber.requestFocus();
                    mEditCallNumber.setSelection(mCursorPosition <= searchText.length()
                            ? mCursorPosition : searchText.length());
                    mTxtCallerName.setText(searchText);
                    mIsAutoFilled = false;
                    mTxtCallerName.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
                    mPhoneBookPresenter.setKeypadTitleText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
                }
                mIsSearchActive = false;
            }
        };
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to play dtmf tone of the digit.
     * @param digit : The digit entered in the keypad
     */
    private void playDtmfTone(char digit) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "digit: " + digit);
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_PLAY_DTMF_TONE_DIGIT, digit,
                "digit " + digit);
        List<CallData> callList = mCallDetailsPresenter.getCurrentCalls();
        int audioState;
        if (callList != null && !callList.isEmpty()) {
            for (CallData callData : callList) {
                if (callData != null && callData.getCallStatus() == CallData.CALL_STATE_ACTIVE) {
                    audioState = mCallDetailsPresenter.getAudioState(callData.getDeviceId());
                    if (audioState == PhoneHmiConstants.STATE_AUDIO_CONNECTED) {
                        mCallDetailsPresenter.playDtmfTone(callData, digit);
                    }  else {
                        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_PLAY_DTMF,
                                audioState, "audiostate");
                    }
                    break;
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.KCPF_PDT_CALLDATA_NULL_OR_CALL_NOT_ACTIVE);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData is Null or call is "
                            + "not active");
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callList Null or empty");
            sLogUtility.warn(PhoneHmiLogIds.KCPF_PDT_CALL_LIST_NULL_OR_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle backspace button touch event.
     * @param event : motion event
     */
    private void backspaceHandler(MotionEvent event) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Motion Event: " + event.getAction());
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_BACK_SPACE_HANDLER_MOTION_EVENT_ACTION,
                event.getAction(), "Motion Event: " + event.getAction());
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                if (mTimerHandler != null) {
                    mTimerHandler.removeCallbacks(mClearNumberRunnable);
                    mTimerHandler = null;
                }
                mTimerHandler = new Handler();
                mClearNumberRunnable = new Runnable() {
                    @Override
                    public void run() {
                        clearNumbers();
                    }
                };
                mTimerHandler.postDelayed(mClearNumberRunnable, PhoneHmiConstants.KEYPAD_TIMER_DELAY);
                break;
            case MotionEvent.ACTION_UP:
                if (mTimer != null) {
                    mTimer.cancel();
                    mTimer = null;
                }
                if (mTimerHandler != null) {
                    mTimerHandler.removeCallbacks(mClearNumberRunnable);
                    mTimerHandler = null;
                }
                deleteNumber();
                break;
            case MotionEvent.ACTION_CANCEL:
                if (mTimer != null) {
                    mTimer.cancel();
                    mTimer = null;
                }
                if (mTimerHandler != null) {
                    mTimerHandler.removeCallbacks(mClearNumberRunnable);
                    mTimerHandler = null;
                }
                break;
            default:
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Invalid action");
                sLogUtility.warn(PhoneHmiLogIds.KEYPAD_FRAGMENT_BACK_SPACE_HANDLER_MOTION_EVENT_INVALID_ACTION,
                        "backspaceHandler Invalid action");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to delete the contents of the edit field when backspace key is pressed.
     */
    private void clearNumbers() {
        TraceLog.entryLog();
        if (mTimer != null) {
            mTimer.cancel();
            mTimer = null;
        }
        mTimer = new CountDownTimer(PhoneHmiConstants.KEYPAD_TIMER_MAX, PhoneHmiConstants
                .KEYPAD_TIMER_INTERVAL) {
            @Override
            public void onTick(long millisUntilFinished) {
                deleteNumber();
            }

            @Override
            public void onFinish() {
                // Not handled
            }
        };
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mTimer not null");
        mTimer.start();

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to delete a number in the edit field when backspace key is pressed.
     */
    private void deleteNumber() {
        TraceLog.entryLog();
        /*false of mIsAddNumber idicates delete is clicked */
        mIsAddNumber = false;
        if (!mIsSearchActive) {
            int cursorPosition = mEditCallNumber.getSelectionStart();
            String fullNumber = mEditCallNumber.getText().toString();
            String cursorLeftNumber;
            String cursorRightNumber = STRING_EMPTY;
            String tempNumber;
            cursorLeftNumber = fullNumber.substring(PhoneHmiConstants.CONSTANT_ZERO, cursorPosition).replaceAll(
                    PhoneHmiConstants.REGX_SPECIAL_CHARACTERS, STRING_EMPTY);
            /*mIsAutoFille true indicates there is an autosuggested number in the keypad at present*/
            if (mIsAutoFilled) {
                /*intermediate deletion of number in an auto-suggested cases*/
                if (cursorPosition < mWhiteTextEndPosition) {
                    int endIndex = ((cursorLeftNumber.length() > PhoneHmiConstants.CONSTANT_ZERO)
                            ? (cursorLeftNumber.length() - PhoneHmiConstants.CONSTANT_ONE)
                            : PhoneHmiConstants.CONSTANT_ZERO);
                    cursorLeftNumber = cursorLeftNumber.substring(PhoneHmiConstants.CONSTANT_ZERO, endIndex);
                    cursorRightNumber = fullNumber.substring(cursorPosition, mWhiteTextEndPosition).replaceAll(
                            PhoneHmiConstants.REGX_SPECIAL_CHARACTERS, STRING_EMPTY);
                    tempNumber = cursorLeftNumber + cursorRightNumber;
                } else {
                    /*normal deletion of numbers in auto suggested cases*/
                    int endIndex =  ((cursorLeftNumber.length() <= PhoneHmiConstants.CONSTANT_ONE)
                            ? PhoneHmiConstants.CONSTANT_ZERO : (cursorLeftNumber.length()
                            - PhoneHmiConstants.CONSTANT_ONE));
                    cursorLeftNumber = cursorLeftNumber.substring(PhoneHmiConstants.CONSTANT_ZERO, endIndex);
                    tempNumber = cursorLeftNumber;
                }
            } else {
                /*intermediate deletion of numbers in a non auto-suggested cases*/
                if (cursorPosition < fullNumber.length()) {
                    int endPosition = Math.max((cursorLeftNumber.length() - PhoneHmiConstants.CONSTANT_ONE),
                            PhoneHmiConstants.CONSTANT_ZERO);
                    cursorLeftNumber = cursorLeftNumber.substring(PhoneHmiConstants.CONSTANT_ZERO, endPosition);
                    cursorRightNumber = fullNumber.substring(cursorPosition, fullNumber.length()).replaceAll(
                            PhoneHmiConstants.REGX_SPECIAL_CHARACTERS, STRING_EMPTY);
                    tempNumber = cursorLeftNumber + cursorRightNumber;
                } else {
                    /*normal deletion of numbers in non auto-suggested cases*/
                    int endIndex = ((cursorLeftNumber.length() <= PhoneHmiConstants.CONSTANT_ONE)
                            ? PhoneHmiConstants.CONSTANT_ZERO : (cursorLeftNumber.length()
                            - PhoneHmiConstants.CONSTANT_ONE));
                    cursorLeftNumber = cursorLeftNumber.substring(PhoneHmiConstants.CONSTANT_ZERO, endIndex);
                    tempNumber = cursorLeftNumber;
                }
            }
            /*number used to search in complete formatted number to find actual cursor position
            after deleting a number*/
            mCursorLeftNumberDelete = cursorLeftNumber;

            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CALL_PORTRAIT_DELETE_NUMBER_IS_AUTO_FILLED, mIsAutoFilled);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CALL_PORTRAIT_DELETE_CURSOR_POSITION,
                    new Integer[]{cursorPosition, mWhiteTextEndPosition, fullNumber.length()});
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CALL_PORTRAIT_DELETE_NUMBER_FULL_NUMBER, fullNumber);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CALL_PORTRAIT_DELETE_LEFT_CURSOR_NUMBER, cursorLeftNumber);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CALL_PORTRAIT_DELETE_RIGHT_CURSOR_NUMBER,
                    cursorRightNumber);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CALL_PORTRAIT_DELETE_TEMP_NUMBER, tempNumber);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CALL_PORTRAIT_CURSOR_LEFT_NUMBER_DELETE,
                    mCursorLeftNumberDelete);
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deleteNumber() mIsAutoFilled:" + mIsAutoFilled
                    + " cursorPosition:" + cursorPosition + " fullNumber:" + fullNumber + "cursorLeftNumber:"
                    + cursorLeftNumber + " cursorRightNumber:" + cursorRightNumber + " tempNumber:"
                    + tempNumber + " isSearchNotPossible():" + isSearchNotPossible());
            /*deletion takes place only if there is any number in the leftside of cursor*/

            if (cursorPosition > PhoneHmiConstants.CONSTANT_ZERO) {
                mIsAutoFilled = false;
                if (!isSearchNotPossible() && mActiveDeviceId != null && mPhoneBookPresenter
                        .getPbapProfileConnectionStatus(mActiveDeviceId)
                        == BluetoothProfile.STATE_CONNECTED) {
                    mIsSearchActive = true;
                    mPhoneBookPresenter.requestSearch(mActiveDeviceId, tempNumber, SearchType.SEARCH_BY_NUMBER);

                } else {
                    notifyKeypadSearchResult(tempNumber, tempNumber, tempNumber, PhoneHmiConstants.CONSTANT_ZERO);
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Active device id is null!! ");
                    sLogUtility.warn(PhoneHmiLogIds.KCPF_DN_ACTIVE_DVC_ID_NULL);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Cursor left number empty");
            }
            mPhoneBookPresenter.setKeypadNumber(tempNumber);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to enable/disable call buttons corresponding to contents in edit field.
     *        Call buttons should be greyed out if edit field is empty.
     * @param editFieldValue : The value present in edit field.
     */
    private void enableDisableCall(String editFieldValue) {
        TraceLog.entryLog();
        if (mCallDetailsPresenter != null && mDeviceDetailsPresenter != null) {
            if (!editFieldValue.isEmpty()) {
                setCallButtonEnable();
            } else {
                mPhoneOneEnabled = false;
                mPhoneTwoEnabled = false;
                mContainerBtnCallOne.setSoundEffectsEnabled(mPhoneTwoEnabled);
                mContainerBtnCallTwo.setSoundEffectsEnabled(mPhoneTwoEnabled);
                mContainerBtnCallOne.setEnabled(mPhoneTwoEnabled);
                mContainerBtnCallTwo.setEnabled(mPhoneTwoEnabled);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "editFieldValue is null!! ");
                sLogUtility.warn(PhoneHmiLogIds.KCPF_EDC_EDIT_FIELD_VALUE_EMPTY);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mCallDetails & mDeviceDetails presenters are null");
            sLogUtility.warn(PhoneHmiLogIds.KCPF_EDC_MCALL_DTLS_AND_MDVC_DTLS_PRSNTRS_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to dial a number when call button is pressed.
     * @param buttonId : Id of the button
     */
    private void dialNumber(int buttonId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "buttonId : " + buttonId);
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_DIAL_NUMBER_BUTTON_ID, buttonId,
                "buttonId : " + buttonId);
        if (mDeviceList != null) {
            if (buttonId == PhoneHmiConstants.CONNECTED_DEVICE_ONE) {
                if (mDeviceList.size() > PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ZERO
                        && mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ZERO) != null) {
                    mDeviceDetailsPresenter
                            .userConnectedDevices(mDeviceList
                                    .get(PhoneHmiConstants.DEVICE_INDEX_ZERO)
                                    .getDeviceId(), true);
                    mCallDetailsPresenter.processDial(mContext,
                            mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceId(),
                            mEditCallNumber.getText().toString());
                }
            } else if (buttonId == PhoneHmiConstants.CONNECTED_DEVICE_TWO) {
                if (mDeviceList.size() > PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ONE
                        && mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ONE) != null) {
                    mDeviceDetailsPresenter
                            .userConnectedDevices(mDeviceList.get(PhoneHmiConstants
                                    .DEVICE_INDEX_ONE).getDeviceId(), true);
                    mCallDetailsPresenter.processDial(mContext,
                            mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ONE).getDeviceId(),
                            mEditCallNumber.getText().toString());
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceList size more than 2");
                sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_DIAL_NUMBER_DEVICE_LIST_MORE_THAN_TWO,
                        "KeypadCallPortraitFragment dialNumber mDeviceList size more than 2");
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceList Null");
            sLogUtility.warn(PhoneHmiLogIds.KCPF_DLN_MDVC_LIST_NULL);

        }
        mEditCallNumber.setText(PhoneHmiConstants.STRING_EMPTY);
        clearKeypadTextandCursorPosition();
        mActualKeypadText = PhoneHmiConstants.STRING_EMPTY;
        mPhoneBookPresenter.setKeypadNumber(PhoneHmiConstants.STRING_EMPTY);
        mTxtCallerName.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
        mPhoneBookPresenter.setKeypadTitleText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to clear keypad text and cursor position
     */
    private void clearKeypadTextandCursorPosition() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_CALL_PORTARIT_FRAGMENT_CLEAR_NUMBER_ENTRY);
        mWhiteTextEndPosition = PhoneHmiConstants.CONSTANT_ZERO;
        mCursorLeftNumberAdd = PhoneHmiConstants.STRING_EMPTY;
        mCursorLeftNumberDelete = PhoneHmiConstants.STRING_EMPTY;
        mIsAddNumber = false;
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying device data status change from PhoneBookPresenter to
     *        PhoneBookView.
     * @param deviceData : Instance of DeviceData.
     */
    @Override
    public void onPbapStateChanged(DeviceData deviceData) {
        TraceLog.entryLog();
        if (deviceData != null) {
            int pbapConnectionStatus = deviceData.getProfileMap().get(PhoneHmiConstants.KEY_PBAP_PROFILE);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ON_PBAP_STATE_CHANGED_CONNECTION_STATUS,
                    pbapConnectionStatus, "pbapConnectionStatus: " + pbapConnectionStatus);
            if (pbapConnectionStatus == BluetoothProfile.STATE_DISCONNECTED) {
                if (mActiveDeviceId != null && mActiveDeviceId.equals(deviceData.getDeviceId()) && mIsAutoFilled) {
                    // when pbap is disconnected on active device, clear the number if it is autofilled
                    mEditCallNumber.setText(PhoneHmiConstants.STRING_EMPTY);
                    clearKeypadTextandCursorPosition();
                    mIsAutoFilled = false;
                    mActualKeypadText = PhoneHmiConstants.STRING_EMPTY;
                }
                mPhoneBookPresenter.setKeypadNumber(PhoneHmiConstants.STRING_EMPTY);
                mTxtCallerName.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
                mPhoneBookPresenter.setKeypadTitleText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData Null");
            sLogUtility.warn(PhoneHmiLogIds.KCPF_OPSC_DVC_DATA_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify call status changed.
     * @param callDataList : Contains list of calls
     */
    @Override
    public void callStatusChanged(List<CallData> callDataList) {
        TraceLog.entryLog();
        this.mCallDataList = new ArrayList<>(callDataList);
        setKeypadUiComponent();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify call status changed.
     * @param callId : Contains call id
     * @param duration : Contains duration
     */
    @Override
    public void updateCallDuration(int callId, long duration) {
        //Do nothing
    }

    /**
     * @brief Method to notify when mute status changed.
     * @param micMuteStatus : mic mute status.
     */
    @Override
    public void callMuteStatusChanged(int micMuteStatus) {
        //Do nothing
    }

    /**
     * @brief Method to remove multi call screen
     * @param callDataList : Contains list of calls
     */
    @Override
    public void removeMultiCallScreen(List<CallData> callDataList) {
        //Do nothing
    }

    /**
     * @brief Method to close PU0047 popup screen
     */
    @Override
    public void closePU0047Popup() {
        //Do nothing
    }

    /**
     * @brief Method to close end call and dial popup
     */
    @Override
    public void closeEndCallAndDialPopup() {
        //Do Nothing
    }

    /**
     * @brief Function used to notify to close end call and dial popup.
     */
    @Override
    public void dismissEndCallAndDialPopup() {
        //Do Nothing
    }

    /**
     * @brief Method to notify when audio transfer status changed.
     * @param deviceId : Contains device id
     * @param state : Contains audio state
     */
    @Override
    public void callAudioTransferStatusChanged(String deviceId, int state) {
        TraceLog.entryLog();
        this.mAudioState = state;
        this.mDeviceId = deviceId;
        mCallViewHandler.keypadSingleCallAudioTransferStatusChanged(deviceId, state, mKeypadState);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the contacts list change events.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListChanged(String deviceId, int contactListSize) {
        TraceLog.entryLog();
        if (deviceId != null && mDeviceId != null && (deviceId.equals(mDeviceId) && mCallDataList != null)) {
            int callCount = PhoneUtilities.getCallCount(mCallDataList);
            if (callCount == PhoneHmiConstants.CALL_COUNT_SINGLE) {
                mCallViewHandler.updateActiveCallInformation(mActiveCallData,
                        PhoneHmiConstants.CALL_SCREEN_PHONE_SINGLE_CALL);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Single call in keypad : ");
            } else if (callCount > PhoneHmiConstants.CALL_COUNT_SINGLE) {
                mCallViewHandler.updateMultiActiveCallInformation(mActiveCallData,
                        PhoneHmiConstants.CALL_SCREEN_PHONE_MULTI_CALL);
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Multi call in keypad : ");
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Not single or multi call");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the contacts download complete event.
     * @param deviceId        : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListDownloadComplete(String deviceId, int contactListSize) {
        //Do nothing
    }

    /**
     * @brief This method will be invoked when active phone change is received from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        TraceLog.entryLog();
        if (deviceId != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mActiveDeviceId : " + mActiveDeviceId
                    + ",deviceId " + deviceId);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ON_ACTIVE_PHONE_CHANGED_DEVICE_ID,
                    deviceId, PARAM_DEVICE_ID + deviceId);
            if (!deviceId.equals(mActiveDeviceId)) {
                mEditCallNumber.setText(PhoneHmiConstants.STRING_EMPTY);
                clearKeypadTextandCursorPosition();
                mActualKeypadText = PhoneHmiConstants.STRING_EMPTY;
                mPhoneBookPresenter.setKeypadNumber(PhoneHmiConstants.STRING_EMPTY);
                mTxtCallerName.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
                mPhoneBookPresenter.setKeypadTitleText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
                mActiveDeviceId = deviceId;
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Device id is null or not equal!");
                sLogUtility.warn(PhoneHmiLogIds.KCPF_OAPC_DVC_ID_NULL_OR_NOT_EQUAL);
            }
            setKeypadCallOption();
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceId Null");
            sLogUtility.warn(PhoneHmiLogIds.KCPF_OAPC_DVC_ID_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Listener method invoked when favorite contacts is changed.
     * @param deviceId                : Device id of the connected phone.
     * @param favoriteContactDataList : List of updated favorites.
     */
    @Override
    public void onFavoriteContactsChanged(String deviceId, List<FavoriteContactData>
            favoriteContactDataList) {
        //Do nothing
    }

    /**
     * @brief This method is used to trigger when user profile changes.
     * @param updateStatus : User profile changes status value.
     */
    @Override
    public void onPersonalAccountStatusChanged(int updateStatus) {
        TraceLog.entryLog();
        //Added to clear keypad text on user profile switch.
        if (mPhoneBookPresenter != null) {
            if (mEditCallNumber != null) {
                mEditCallNumber.setText(PhoneHmiConstants.STRING_EMPTY);
                clearKeypadTextandCursorPosition();
                mActualKeypadText = PhoneHmiConstants.STRING_EMPTY;
                mPhoneBookPresenter.setKeypadNumber(PhoneHmiConstants.STRING_EMPTY);
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mEditCallNumber is null");
                sLogUtility.warn(PhoneHmiLogIds.KCPF_OPASC_MEDIT_CALL_NMBR_NULL);
            }
            if (mTxtCallerName != null) {
                mTxtCallerName.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
                mPhoneBookPresenter.setKeypadTitleText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mTxtCallerName is null");
                sLogUtility.warn(PhoneHmiLogIds.KCPF_OPASC_MTXT_CALLER_NAME_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mPhoneBookPresenter is null");
            sLogUtility.warn(PhoneHmiLogIds.KCPF_OPASC_MPHNBOOK_PRSNTR_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying emergency number change.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    @Override
    public void notifyEmergencyNumberChanged(List<String> emergencyNumbers) {
        //Do nothing.
    }

    /**
     * @brief Method used for notifying the keypad search result.
     * @param searchDisplayName  : Represents the search result display name.
     * @param searchResultNumber : Represents the search result number.
     * @param searchText         : Represents the search text.
     * @param searchResultCount  : Represents the search result count.
     */
    @Override
    public void notifyKeypadSearchResult(String searchDisplayName, String searchResultNumber,
                                         String searchText, int searchResultCount) {
        TraceLog.entryLog();
        handleHyphenLogic(searchDisplayName, searchResultNumber, searchText, searchResultCount);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle the hyphen rule logic, run on separate thread
     * @param searchDisplayName Search display name
     * @param searchResult      Search result
     * @param searchNum         Search text
     * @param searchResultCount Search result count
     */
    void handleHyphenLogic(final String searchDisplayName, final String searchResult,
                           final String searchNum, int searchResultCount) {
        TraceLog.entryLog();
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "searchText : " + searchNum
                        + ", cursorPosition : " + mCursorPosition);
                sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_NOTIFY_KEYPAD_SEARCH_RESULT_SEARCH_DISPLAY_NUMBER,
                        searchDisplayName, "searchResultNumber : " + searchResult);
                sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_NOTIFY_KEYPAD_SEARCH_RESULT_SEARCH_DISPLAY_COUNT,
                        searchDisplayName, "searchResultCount : " + searchResultCount);
                if (searchResultCount == PhoneHmiConstants.DEFAULT_INDEX_ONE) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "With result entry");
                    String searchResultNumber = null;
                    searchResultNumber = PhoneUtilities.getAsYouTypeNumberFormatForRegion(
                            mCountryCode, searchResult);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "handleHyphenLogic Runnable"
                            + "searchResultNumber " + searchResultNumber);
                    searchResultNumber = searchResultNumber != null ? searchResultNumber : STRING_EMPTY;
                    /*finds the cursor postion of text in the result formatted number */
                    int searchTextLengthFromFormattedResult;
                    /*calculate cursor position on addition/deletion using the left text of a Keypad*/
                    if (mIsAddNumber) {
                        searchTextLengthFromFormattedResult = PhoneUtilities
                                .findSearchTextLengthFromFormattedResult(mCursorLeftNumberAdd, searchResultNumber);
                    } else {
                        searchTextLengthFromFormattedResult = PhoneUtilities
                                .findSearchTextLengthFromFormattedResult(mCursorLeftNumberDelete, searchResultNumber);
                    }
                    mCursorPosition = searchTextLengthFromFormattedResult;
                    mCursorPosition = Math.max(mCursorPosition, PhoneHmiConstants.CONSTANT_ZERO);
                    mIsAddNumber = false;
                    int searchResultNumberLength = searchResultNumber.length();
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "searchTextLength : " + mSearchTextLength
                            + ", searchResultNumberLength " + searchResultNumberLength);
                    sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_NOTIFY_KEYPAD_SEARCH_RESULT_SEARCH_TEXT_LENGTH,
                            searchDisplayName, "searchTextLength : " + mSearchTextLength);
                    sLogUtility.info(
                            PhoneHmiLogIds.KEYPAD_FRAGMENT_NOTIFY_KEYPAD_SEARCH_RESULT_SEARCH_DISPLAY_NUMBER_LENGTH,
                            searchDisplayName, "searchResultNumberLength : " + searchResultNumberLength);
                    Bundle bundle = new Bundle();
                    bundle.putString(PARAM_DISPLAY_NAME, searchDisplayName);
                    bundle.putString(PARAM_SEARCH_RESULT, searchResultNumber);
                    bundle.putString(PARAM_SEARCH_TEXT, searchNum);
                    bundle.putInt(PhoneHmiConstants.SEARCH_RESULT_NUMBER_LENGTH, searchResultNumberLength);
                    bundle.putInt(PARAM_IS_AUTOFILLED, PhoneHmiConstants.CONST_NUMBER_ONE);
                    Message message = new Message();
                    message.setData(bundle);
                    mHandlerThread.sendMessage(message);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "autosuggested searchDisplayName:"
                            + searchDisplayName + " searchResultNumber " + searchResultNumber + " searchNum "
                            + searchNum + " searchResultNumberLength " + searchResultNumberLength
                            + "PARAM_IS_AUTOFILLED " + "1" + "mCursorPosition " + mCursorPosition);

                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "No result entry");
                    String searchText = PhoneUtilities.getAsYouTypeNumberFormatForRegion(mCountryCode, searchNum);
                    searchText = searchText != null ? searchText : STRING_EMPTY;
                    int searchTextLengthFromFormattedResult;
                    /*calculation of cursor position after a anumber is added.*/
                    if (mIsAddNumber) {
                        /*calculation of cursor position after addition of a number.*/
                        if (mEditCallNumber.getSelectionStart() != mEditCallNumber.getText().length()) {
                            searchTextLengthFromFormattedResult = PhoneUtilities
                                    .findSearchTextLengthFromFormattedResult(mCursorLeftNumberAdd, searchText);
                            mCursorPosition = searchTextLengthFromFormattedResult;
                        } else {
                            mCursorPosition = searchText.length();
                        }
                    } else {
                        /*calculation of cursor position after a number is deleted.*/
                        /*if a number deleted before the last cursor position*/
                        if (mEditCallNumber.getSelectionStart() != mEditCallNumber.getText().length()) {
                            searchTextLengthFromFormattedResult = PhoneUtilities
                                    .findSearchTextLengthFromFormattedResult(mCursorLeftNumberDelete, searchText);
                            mCursorPosition = searchTextLengthFromFormattedResult;
                        } else {
                            searchTextLengthFromFormattedResult = PhoneUtilities
                                    .findSearchTextLengthFromFormattedResult(searchNum, searchText);
                            mCursorPosition = searchTextLengthFromFormattedResult;
                        }
                    }
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, " handleHyphenLogic add "
                            + "mCursorPosition : " + mCursorPosition);
                    sLogUtility.info(PhoneHmiLogIds.PHONE_KEYPAD_FRAGMENT_ADD_CURSOR_POSITION, mCursorPosition);
                    mCursorPosition = Math.max(mCursorPosition, PhoneHmiConstants.CONSTANT_ZERO);

                    Bundle bundle = new Bundle();
                    bundle.putString(PARAM_DISPLAY_NAME, searchDisplayName);
                    bundle.putString(PARAM_SEARCH_TEXT, searchText);
                    bundle.putInt(PARAM_IS_AUTOFILLED, PhoneHmiConstants.CONST_NUMBER_ZERO);
                    Message message = new Message();
                    message.setData(bundle);
                    mHandlerThread.sendMessage(message);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "no autosuggestion"
                            + " searchDisplayName:" + searchDisplayName + " searchText "
                            + searchText + " PARAM_IS_AUTOFILLED 0");
                    sLogUtility.info(PhoneHmiLogIds.PHONE_KEYPAD_FRAGMENT_POTRAIT_CALL_SEARCH_TEXT,
                            searchText);
                }
            }
        };
        mWorkerThreadHandler.post(runnable);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to change the screen based on type and screen Id
     * @param screenId : Screen Id of the Screen
     * @param bundle   : bundle to store the information of device.
     */
    @Override
    public void changeScreen(int screenId, Bundle bundle) {
        //Do Nothing.
    }

    /**
     * @brief Method used for returning to Phone book Screen.
     * @param position : index position in the list.
     * @param deviceId : device Id of the device in the contact info screen.
     */
    @Override
    public void exitContactInfoScreen(int position, String deviceId) {
        //Do Nothing.
    }

    /**
     * @brief Method used for loading search in progress screen.
     */
    @Override
    public void loadSearchInProgress() {
        //Do Nothing.
    }

    /**
     * @brief Method used for notifying the keyboard search result.
     * @param searchResultCount : Represents the search result count.
     * @param searchText        : Represents the search text.
     */
    @Override
    public void notifyKeyboardSearchResult(int searchResultCount, String searchText) {
        //Do Nothing.
    }

    /**
     * @brief Method used to handle search result item click.
     * @param listPosition : Represents the list position.
     */
    @Override
    public void onSearchResultItemClicked(int listPosition) {
        //Do Nothing.
    }

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId      : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    @Override
    public void notifyDownloadStateChanged(String deviceId, int downloadState) {
        //Do Nothing.
    }

    /**
     * @brief Method to notify dnd status change.
     * @param status   : represents the status.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        //Do nothing.
    }

    /**
     * @brief Method to notify missed call count on changed.
     * @param count    : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        //Do Nothing.
    }

    /**
     * @brief Method used for checking whether the search is possible or not.
     * @return boolean : Returns the search possible status.
     */
    private boolean isSearchNotPossible() {
        TraceLog.entryLog();
        boolean searchNotPossibleStatus = false;
        if (mCallDetailsPresenter != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mCallDetailsPresenter not null");
            List<CallData> callList = mCallDetailsPresenter.getCurrentCalls();
            if (callList != null) {
                for (CallData callData : callList) {
                    if (callData != null && callData.getCallStatus() == CallData.CALL_STATE_ACTIVE) {
                        searchNotPossibleStatus = true;
                        break;
                    }
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callList is null/empty");
                sLogUtility.warn(PhoneHmiLogIds.KCPF_ISNP_CALL_LIST_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mCallDetailsPresenter is null");
            sLogUtility.warn(
                    PhoneHmiLogIds.KEYPAD_FRAGMENT_IS_SEARCH_NOT_POSSIBLE_CALL_DETAILS_PRESENTER_NULL);
        }
        sLogUtility.info(PhoneHmiLogIds.SEARCH_POSSIBLE_STATUS, searchNotPossibleStatus);
        TraceLog.exitLog();
        return searchNotPossibleStatus;
    }

    /**
     * @brief Handler class to handle events from OnResumeHandler
     */
    private class OnResumeHandler extends Handler {

        /**
         * WeakReference for KeypadCallPortraitFragment instance
         */
        private final WeakReference<KeypadCallPortraitFragment> mKeypadCallPortraitFragment;

        /**
         * @brief Constructor
         * @param keypadCallPortraitFragment : KeypadCallPortraitFragment instance
         */
        public OnResumeHandler(KeypadCallPortraitFragment keypadCallPortraitFragment) {
            mKeypadCallPortraitFragment = new WeakReference<>(keypadCallPortraitFragment);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            KeypadCallPortraitFragment keypadCallPortraitFragmentInstance = mKeypadCallPortraitFragment.get();
            if (keypadCallPortraitFragmentInstance == null) {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "keypadCallPortraitFragmentInstance instance is null");
                sLogUtility.warn(PhoneHmiLogIds.KCPF_HM_KCPF_INSTANCE_NULL);
                return;
            }
            int type = msg.what;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type = " + type);
            if (type == ON_RESUME) {
                Runnable runnable = new TimerHandleOnResume();
                Handler handler = new Handler();
                handler.postDelayed(runnable, PhoneHmiConstants.RESUME_HANDLER_TIMEOUT);
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "mKeypadCallPortraitFragment handleMessage:Unhandled type");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Call which implements interface for action modes
     */
    private class ActionModeCallBack implements ActionMode.Callback {

        /**
         * @brief Called when action mode is first created.
         * @param actionMode : ActionMode being created
         * @param menu       : Menu used to populate action buttons
         * @return boolean : true if action mode created, otherwise false
         */
        public boolean onCreateActionMode(ActionMode actionMode, Menu menu) {
            return false;
        }

        /**
         * @brief Called to refresh an action mode
         * @param actionMode : ActionMode being created
         * @param menu       : Menu used to populate action buttons
         * @return boolean : true if action mode created, otherwise false
         */
        public boolean onPrepareActionMode(ActionMode actionMode, Menu menu) {
            return false;
        }

        /**
         * @brief Called to report a user click
         * @param actionMode : ActionMode being created
         * @param item       : The item that was clicked
         * @return boolean : true if action mode created, otherwise false
         */
        public boolean onActionItemClicked(ActionMode actionMode, MenuItem item) {
            return false;
        }

        /**
         * @brief Called when action mode is destroyed
         * @param actionMode : ActionMode being created
         */
        public void onDestroyActionMode(ActionMode actionMode) {
            //Do nothing
        }
    }

    /**
     * @brief Class used to track Keypad edit field changes.
     */
    public class KeypadEditWatcher implements TextWatcher {
        /**
         * @brief This method is called to notify that text in edit field changed.
         * @param text   : The characters available in edit field.
         * @param start  : Start position of change.
         * @param before : Old length of characters in edit field.
         * @param count  : Number of characters available in edit field.
         */
        @Override
        public void onTextChanged(CharSequence text, int start, int before, int count) {
            TraceLog.entryLog();
            enableDisableCall(text.toString());
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called to notify that text in edit field is about to be changed.
         * @param text  : The characters available in edit field.
         * @param start : Start position of change.
         * @param count : Number of characters available in edit field.
         * @param after : Old length of characters in edit field.
         */
        @Override
        public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            // Do Nothing
        }

        /**
         * @brief This method is called to notify that text in edit field has been changed.
         * @param editable : The object of Editable.
         */
        @Override
        public void afterTextChanged(Editable editable) {
            // Do Nothing
        }
    }

    /**
     * @brief Class implements the Runnable interface for resume handler.
     */
    private class TimerHandleOnResume implements Runnable {

        /**
         * @brief Over ride method to execute resume handler task on time delay
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                    "Triggered after resume handler timeout");
            setKeypadUiComponent();
            TraceLog.exitLog();
        }
    }
}