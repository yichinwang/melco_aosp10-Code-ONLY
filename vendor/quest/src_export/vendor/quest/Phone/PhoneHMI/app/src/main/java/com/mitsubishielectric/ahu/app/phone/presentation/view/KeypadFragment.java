/**
 * @file      KeypadFragment.java
 * @brief     Fragment class used to show keypad for dialing, SID: Touch_Tone_Entry, Dial_Keypad
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Keerthy S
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
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.ToggleButton;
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
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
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
 * @brief Class used to show keypad screen.
 */
public class KeypadFragment extends Fragment implements View.OnClickListener,
        View.OnLongClickListener, View.OnTouchListener, IPhoneBookView, ICallDetailsView {

    /**
     * Integer constants to identify onResume
     */
    public static final int ON_RESUME = 0;

    /**
     * Characters corresponding to each button in keypad
     */
    private static final char KEY_ZERO = '0';
    private static final char KEY_ONE = '1';
    private static final char KEY_TWO = '2';
    private static final char KEY_THREE = '3';
    private static final char KEY_FOUR = '4';
    private static final char KEY_FIVE = '5';
    private static final char KEY_SIX = '6';
    private static final char KEY_SEVEN = '7';
    private static final char KEY_EIGHT = '8';
    private static final char KEY_NINE = '9';
    private static final char KEY_HASH = '#';
    private static final char KEY_STAR = '*';
    private static final char KEY_PLUS = '+';

    /**
     * String contants for hyphen rule
     */
    private static final String KEY_HYPHEN = "-";
    private static final String KEY_SPACE = " ";
    private static final String KEY_LEFT_BRACKET = "(";
    private static final String KEY_RIGHT_BRACKET = ")";

    private static final String STRING_EMPTY = "";
    private static final String THREAD_HYPHEN = "hyphenrule";
    private static final String PARAM_DISPLAY_NAME = "searchDisplayName";
    private static final String PARAM_SEARCH_RESULT = "searchResultNumber";
    private static final String PARAM_SEARCH_TEXT = "searchText";
    private static final String PARAM_IS_AUTOFILLED = "isAutoFillSuccess";

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Handler instance to handle lifecycle methods
     */
    private final OnResumeHandler mOnResumeHandler;

    /**
     * Ui components
     */
    private LinearLayout mLinearBtnCallOne;
    private LinearLayout mLinearBtnCallTwo;
    private LinearLayout mLinearLayoutClear;
    /*New requirement on 7 & 10.25 Zeplin V58- CACAQ-7283 End*/
    private LinearLayout mLinearBtnCallTwoDuplicate;
    private TextView mImageButtonCallTwoDuplicate;
    private TextView mTxtCallTwoNameDuplicate;
    private int mButtonTwoDuplicateVisibility = View.GONE;
    private TextView mTxtCallerName;
    private EditText mEditNumber;
    private TextView mTxtCallOneName;
    private TextView mTxtCallTwoName;
    private TextView mImageButtonCallOne;
    private TextView mImageButtonCallTwo;
    private int mButtonOneVisibility = View.GONE;
    private int mButtonTwoVisibility = View.GONE;
    private ImageView mBtnClear;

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
     * String variable to store cursor left number while delete.
     */
    private String mCursorLeftNumberDelete = PhoneHmiConstants.EMPTY_SPACE;

    /**
     * integer variable to store cursor postion on delete number
     */
    private int mCursorPositionDelete = PhoneHmiConstants.CONSTANT_ZERO;
    /**
     * CountDownTimer instance for implementing long press on backspace button
     */
    private CountDownTimer mTimer = null;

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

    /*
     * Instance of Handler.
     */
    private Handler mHandler = new Handler();

    /**
     * Runnable instance to implement start handler
     */
    private Runnable mRunnable;

    /**
     * Presenter instance of active device
     */
    private IPhoneBookPresenter mPhoneBookPresenter;

    /**
     * Variable used for storing the auto filled status.
     */
    private boolean mIsAutoFilled;

    /**
     * Variable used for storing last index of number in white color.
     */
    private int mWhiteTextEndPosition = 0;

    /**
     * Variable used for storing the left number with exta added digit.
     */
    String mCursorLeftNumberAdd = PhoneHmiConstants.STRING_EMPTY;

    /**
     * Variable used for storing the auto filled status.
     */
    private boolean mIsSearchActive = false;

    /**
     * Variable used for storing the search text.
     */
    private int mSearchTextLength;

    /**
     * Variable used for storing the cursor position.
     */
    private int mCursorPosition = 0;

    /**
     * Variable used for storing keypad text without suggestion.
     */
    private String mActualKeypadText = "";

    /**
     * Variable used for storing active device id.
     */
    private String mActiveDeviceId;

    /**
     * instance of FragmentLog Log
     */
    private FragmentLog mFragmentLog;

    /**
     * Flag variables to determine whether call buttons is clickable or not
     */
    private boolean mPhoneOneEnabled = false;
    private boolean mPhoneTwoEnabled = false;

    /**
     * Flag variables to determine whether number is added or deleted
     */
    private boolean mIsAddNumber = false;

    /**
     * Instance of class which handles view actions.
     */
    private CallViewHandler mCallViewHandler;

    /**
     * List to store the Call details
     */
    private List<CallData> mCallDataList;


    /**
     * CallData instance to store the active call data value
     */
    private CallData mActiveCallData;

    /**
     * Instance of various layout
     */
    private RelativeLayout mKeypadDefaultViewLayout;
    private RelativeLayout mKeypadSingleCallLayout;
    private RelativeLayout mKeypadMultiCallLayout;

    /**
     *Keypad in normal views
     */
    private RelativeLayout mRelativeKeypadHoldCall;
    private TextView mTextViewCallStatus;
    private TextView mTextViewHoldContactName;

    /**
     * Keypad Single Call Views
     */
    private TextView mTextViewSingleCallContactName;
    private TextView mTextViewSingleCallDuration;
    private RelativeLayout mRelativeLayoutButtonSingleEndCall;
    private Button mButtonSingleHold;
    private RelativeLayout mRlSingleCallContactName;
    private View mCallDurationView;
    private Button mButtonResume;

    /**
     * Keypad Multi Call Views
     */
    private RelativeLayout mRelativeMultiContacName;
    private TextView mTextViewMultiCallContactName;
    private TextView mTextViewMultiCallDuration;
    private RelativeLayout mRelativeLayoutButtonMultiEndCall;
    private ToggleButton mTgBtnMultiJoin;
    private ToggleButton mTgBtnMultiSwap;

    /**
     * boolean instance to store hold call status
     */
    private boolean mIsHoldCall = false;

    /**
     * boolean instance to store incoming call status
     */
    private int mKeypadState = PhoneHmiConstants.KeypadCall.ZERO;

    /**
     * boolean instance to store incoming call status
     */
    private String mActiveCallDeviceId;

    /**
     * Audio status changed
     */
    private int mAudioState;

    /**
     * device id
     */
    private String mDeviceId;

    /**
     * Instance of callTransfer relative layout
     */
    private RelativeLayout mCallTransferMuteBtnLayout;

    /**
     * Instance of mute relative layout
     */
    private RelativeLayout mTgBtnCallMuteLayout;

    /**
     * Instance of Transfer relative layout
     */
    private RelativeLayout mTransferToPhoneLayout;

    /**
     * Instance of callTransfer button relative layout
     */
    private ToggleButton mTgBtnCallTransfer;

    /**
     * Instance of callMute button relative layout
     */
    private ToggleButton mTgBtnCallMute;

    /**
     * Integer value to denote screen size.
     */
    private int mScreenSize;

    /**
     * Instance of transfer text
     */
    private TextView mTextViewAudioTransfer;

    /**
     * Instance of transfer layout
     */
    private RelativeLayout mRLayoutSingleAudioTransferred;

    /**
     * Variable to store country code
     */
    private int mCountryCode;

    /**
     * @brief Constructor used to set KeypadFragment values.
     */
    public KeypadFragment() {
        TraceLog.entryLog();
        mCallDetailsPresenter = CallDetailsPresenter.getInstance();
        mDeviceDetailsPresenter = DeviceDetailsPresenter.getInstance();
        mPhoneBookPresenter = PhoneBookPresenter.getInstance();
        mCallViewHandler = new CallViewHandler(getContext());
        mFragmentLog = new FragmentLog(LogUtility.PONE_HMI_FUNCTION_ID,
                KeypadFragment.class.getSimpleName());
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
     * @brief This Overridden function is called to have the fragment instantiate its user interface
     *        view.
     * @param inflater : LayoutInflater object that can be used to inflate any views in the
     *                           fragment
     * @param container : Contains the view to be attached
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                           onSaveInstanceState(Bundle)
     * @return View Return the View for the fragment's UI, or null.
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
        }
        if (mCallDetailsPresenter != null) {
            mCallDetailsPresenter.addView(this);
        }
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_keypad, container, false);
        mContext = view.getContext();
        mImageButtonCallOne = view.findViewById(R.id.image_button_call_one);
        mImageButtonCallTwo = view.findViewById(R.id.image_button_call_two);
        mLinearBtnCallOne = view.findViewById(R.id.linear_layout_connected_device_one);
        mLinearBtnCallTwo = view.findViewById(R.id.linear_layout_connected_device_two);
        mImageButtonCallTwoDuplicate = view.findViewById(R.id.image_button_call_two_duplicate);
        mLinearBtnCallTwoDuplicate = view.findViewById(R.id.linear_layout_connected_device_two_duplicate);
        mTxtCallTwoNameDuplicate = view.findViewById(R.id.text_view_connected_device_two_duplicate);

        TextView txtOne = view.findViewById(R.id.txt_one);
        txtOne.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_ONE);
        TextView txtTwo = view.findViewById(R.id.txt_two);
        txtTwo.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_TWO);
        TextView txtThree = view.findViewById(R.id.txt_three);
        txtThree.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_THREE);
        TextView txtFour = view.findViewById(R.id.txt_four);
        txtFour.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_FOUR);
        TextView txtFive = view.findViewById(R.id.txt_five);
        txtFive.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_FIVE);
        TextView txtSix = view.findViewById(R.id.txt_six);
        txtSix.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_SIX);
        TextView txtSeven = view.findViewById(R.id.txt_seven);
        txtSeven.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_SEVEN);
        TextView txtEight = view.findViewById(R.id.txt_eight);
        txtEight.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_EIGHT);
        TextView txtNine = view.findViewById(R.id.txt_nine);
        txtNine.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_NINE);
        TextView txtZero = view.findViewById(R.id.txt_zero);
        txtZero.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_ZERO);
        TextView txtHash = view.findViewById(R.id.txt_hash);
        txtHash.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_HASH);
        TextView txtAbc = view.findViewById(R.id.txt_abc);
        txtAbc.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_ABC);
        TextView txtDef = view.findViewById(R.id.txt_def);
        txtDef.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_DEF);
        TextView txtGhi = view.findViewById(R.id.txt_ghi);
        txtGhi.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_GHI);
        TextView txtJkl = view.findViewById(R.id.txt_jkl);
        txtJkl.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_JKL);
        TextView txtMno = view.findViewById(R.id.txt_mno);
        txtMno.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_MNO);
        TextView txtPqr = view.findViewById(R.id.txt_pqr);
        txtPqr.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_PQR);
        TextView txtTuv = view.findViewById(R.id.txt_tuv);
        txtTuv.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_TUV);
        TextView txtWxy = view.findViewById(R.id.txt_wxy);
        txtWxy.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_WXY);
        TextView txtPlus = view.findViewById(R.id.txt_plus);
        txtPlus.setText(PhoneStringConstants.KeyPadScreen.TEXT_KEYPAD_PLUS);
        ScreenResolution mScreenResolution = ScreenResolution.getInstance(mContext);
        //Layout of default keypad screen
        mKeypadDefaultViewLayout = view.findViewById(R.id.relative_layout_keypad_display);
        initSingleCallView(view);
        initMultiCallView(view);
        initHoldCallView(view);
        initCallMuteTransferButtonView(view);
        if (mCallViewHandler != null) {
            if (mScreenResolution != null) {
                mScreenSize = mScreenResolution.getScreenSize();
                if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                        || mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                        || PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {

                    //Single Call View
                    mCallViewHandler.setViewsForSingleCall(null, null,
                            mTextViewSingleCallContactName, null, mTextViewSingleCallDuration,
                            mRelativeLayoutButtonSingleEndCall, mTgBtnCallTransfer, mTgBtnCallMute,
                            mButtonSingleHold, null,
                            null, mRlSingleCallContactName, null,
                            mCallDurationView, null, null, mTextViewAudioTransfer,
                            mRLayoutSingleAudioTransferred, mTgBtnCallMuteLayout, null, null);
                    //Multi call View
                    mCallViewHandler.setViewsForMultiCall(mRelativeLayoutButtonMultiEndCall, mTgBtnCallTransfer,
                            mTgBtnCallMute, null, null,
                            mTextViewMultiCallContactName, null, mTextViewMultiCallDuration,
                            null, null, null,
                            mTgBtnMultiJoin, mTgBtnMultiSwap, null, mRelativeMultiContacName,
                            null, null, mCallDurationView,
                            null, null, null,
                            null, null, null, null);
                } else {
                    //Single Call View
                    mCallViewHandler.setViewsForSingleCall(null, null,
                            mTextViewSingleCallContactName, null, mTextViewSingleCallDuration,
                            mRelativeLayoutButtonSingleEndCall, null, null, mButtonSingleHold, null,
                            null, mRlSingleCallContactName, null,
                            mCallDurationView, null, null, null,
                            null, null, null, null);
                    //Multi call View
                    mCallViewHandler.setViewsForMultiCall(mRelativeLayoutButtonMultiEndCall, null,
                            null, null, null,
                            mTextViewMultiCallContactName, null, mTextViewMultiCallDuration,
                            null, null, null,
                            mTgBtnMultiJoin, mTgBtnMultiSwap, null, mRelativeMultiContacName,
                            null, null, mCallDurationView,
                            null, null, null,
                            null, null, null, null);
                }
            } else {
                sLogUtility.warn(PhoneHmiLogIds.KEYPAD_FRAGMENT_CREATE_VIEW_SCREEN_RESOLUTION_NULL);
            }
            mCallViewHandler.setViewsKeypadHoldCall(mButtonResume,
                    mTextViewHoldContactName);
            mPhoneBookPresenter.addView(this);
        }

        initViews(view);
        setActiveStatus(true);
        //Fix for CACDF-111033: After theme change on active call,in place of Transfer call and Mute, HU displays OFF
        if (mCallDataList == null
                && mCallDetailsPresenter != null
                && mCallDetailsPresenter.getCurrentCalls().size() > PhoneConstants.DEFAULT_INDEX_ZERO) {
            mCallDataList = new ArrayList<>(mCallDetailsPresenter.getCurrentCalls());
        }
        setKeypadUiComponent();
        mActiveDeviceId = mDeviceDetailsPresenter.getActivePhone();
        mCountryCode = PhoneBaseModel.getInstance().getVariantCountryCode();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "ActiveDeviceId " + mActiveDeviceId);
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ON_CREATE_VIEW_ACTIVE_DEVICE_ID, mActiveDeviceId,
                "mActiveDeviceId " + mActiveDeviceId);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Overridden function called when activity is becoming visible to the user.
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        super.onStart();
        mFragmentLog.logOnStart();
        // CACDF-64112 : part of phoneHMI optimization
        // implement a runnable interface for onstart
        mRunnable = new TimerHandleKeypadOnStart();
        mHandler.postDelayed(mRunnable,
                PhoneHmiConstants.PHONE_ON_START_TIMEOUT);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set keypad screen based on audio state
     */
    private void keypadSingleCallAudioTransferStatusChanged() {
        TraceLog.entryLog();
        if (mCallViewHandler != null) {
            mActiveDeviceId = mDeviceDetailsPresenter.getActivePhone();
            mAudioState = mCallDetailsPresenter.getAudioState(mActiveDeviceId);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ON_START_ACTIVEDEVICE, mActiveDeviceId);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ON_START_AUDIO_STATE, mAudioState);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "KPF OnStart mActiveDeviceId "
                    + mActiveDeviceId + "mAudioState: " + mAudioState);
            mCallViewHandler.keypadSingleCallAudioTransferStatusChanged(mActiveDeviceId, mAudioState, mKeypadState);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mCallViewHandler is null");
            sLogUtility.warn(PhoneHmiLogIds
                    .KEYPADFRAGMENT_ONSTART_MCALLVIEWHANDLER_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Init views for single call
     * @param view : Instance of View
     */
    private void initSingleCallView(View view) {
        //Single Call Screen
        mKeypadSingleCallLayout = view.findViewById(R.id.keypad_single_call_layout);
        mTextViewSingleCallContactName = view.findViewById(R.id.text_view_contact_name);
        mTextViewSingleCallDuration = view.findViewById(R.id.text_view_connected_call_duration);
        mRelativeLayoutButtonSingleEndCall = view.findViewById(R.id.relative_layout_end_call);
        mRelativeLayoutButtonSingleEndCall.setOnClickListener(this);
        mButtonSingleHold = view.findViewById(R.id.button_hold);
        mButtonSingleHold.setOnClickListener(this);
        mRlSingleCallContactName = view.findViewById(R.id.relative_layout_contact_name);
        mCallDurationView = view.findViewById(R.id.call_duration_view);
    }


    /**
     * @brief Init views for multi call
     * @param view : Instance of View
     */
    private void initMultiCallView(View view) {
        //Multi Call Screen
        mKeypadMultiCallLayout = view.findViewById(R.id.keypad_multi_call_layout);
        mRelativeMultiContacName = view.findViewById(R.id.relative_layout_contact_name_multi_call);
        mTextViewMultiCallContactName = view.findViewById(R.id.text_view_contact_name_multi_call);
        mTextViewMultiCallDuration = view.findViewById(R.id.text_view_connected_call_duration_multi_call);
        mRelativeLayoutButtonMultiEndCall = view.findViewById(R.id.relative_layout_end_multi_call);
        mRelativeLayoutButtonMultiEndCall.setOnClickListener(this);
        mTgBtnMultiJoin = view.findViewById(R.id.toggle_button_multi_call_join_call);
        mTgBtnMultiJoin.setOnClickListener(this);
        mTgBtnMultiSwap = view.findViewById(R.id.toggle_button_multi_call_swap_resume);
        mTgBtnMultiSwap.setOnClickListener(this);
    }

    /**
     * @brief Init views for hold call
     * @param view : Instance of View
     */
    private void initHoldCallView(View view) {
        //Hold Call Screen
        mRelativeKeypadHoldCall = view.findViewById(R.id.keypad_screen_hold_call_layout);
        mButtonResume = view.findViewById(R.id.keypad_button_hold);
        mButtonResume.setOnClickListener(this);
        mTextViewCallStatus = view.findViewById(R.id. keypad_call_status_text);
        mTextViewHoldContactName = view.findViewById(R.id.keypad_text_view_contact_name);
    }

    /**
     * @brief Init views for hold call
     * @param view : Instance of View
     */
    private void initCallMuteTransferButtonView(View view) {

        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_INIT_CALL_MUTE_TRANSFER_BUTTON_VIEW_ENTRY);
        //mute transfer View
        mCallTransferMuteBtnLayout = view.findViewById(R.id.relative_layout_mute_transfer_btn);
        mTgBtnCallTransfer = view.findViewById(R.id.toggle_button_transfer_to_phone);
        mTgBtnCallTransfer.setOnClickListener(this);
        mTgBtnCallMute = view.findViewById(R.id.toggle_button_mute);
        mTgBtnCallMute.setOnClickListener(this);
        mTgBtnCallMuteLayout = view.findViewById(R.id.relative_layout_toggle_button_mute);
        mTgBtnCallMuteLayout.setOnClickListener(this);
        mTransferToPhoneLayout = view.findViewById(R.id.relative_layout_transfer_to_phone);
        mTransferToPhoneLayout.setOnClickListener(this);
        mTextViewAudioTransfer = view.findViewById(R.id.text_view_audio_transfer);
        mRLayoutSingleAudioTransferred = view.findViewById(R.id.relative_layout__audio_transfer);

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
    }

    /**
     * @brief Method used to set Ui components.
     */
    private void loadUiComponents() {
        mImageButtonCallOne.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
        mImageButtonCallTwo.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
        mLinearBtnCallOne.setBackground(PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.Selector.SELECTOR_KEYPAD_CALL_BTN));
        mLinearBtnCallTwo.setBackground(PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.Selector.SELECTOR_KEYPAD_CALL_BTN));
        mImageButtonCallTwoDuplicate.setText(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
        mLinearBtnCallTwoDuplicate.setBackground(PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.Selector.SELECTOR_KEYPAD_CALL_BTN));
    }

    /**
     * @brief Overridden function called when the previously created view has been detached from
     *        the fragment.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        setActiveStatus(false);
        mPhoneBookPresenter.removeView(this);
        mCallDetailsPresenter.removeView(this);
        TraceLog.exitLog();
    }

    @Override
    public void onDestroy() {
        if (mWorkerThreadHandler != null) {
            mWorkerThreadHandler = null;
        }
        if (mHandlerLogicThread != null) {
            mHandlerLogicThread.quit();
            mHandlerLogicThread = null;
        }
        super.onDestroy();
    }

    /**
     * @brief Overridden method used to set click listeners for Ui components.
     * @param view : Instance of View
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        char digit = Character.MAX_VALUE;
        if (view != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "uiComponent" + view.getId());
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ON_CLICK_UICOMPONENT_GET_ID, view.getId(),
                    "UIComponent-:" + view.getId());
            int id = view.getId();
            if (id == R.id.button_one) {
                digit = KEY_ONE;
            } else if (id == R.id.button_two) {
                digit = KEY_TWO;
            } else if (id == R.id.button_three) {
                digit = KEY_THREE;
            } else if (id == R.id.button_four) {
                digit = KEY_FOUR;
            } else if (id == R.id.button_five) {
                digit = KEY_FIVE;
            } else if (id == R.id.button_six) {
                digit = KEY_SIX;
            } else if (id == R.id.button_seven) {
                digit = KEY_SEVEN;
            } else if (id == R.id.button_eight) {
                digit = KEY_EIGHT;
            } else if (id == R.id.button_nine) {
                digit = KEY_NINE;
            } else if (id == R.id.button_zero) {
                digit = KEY_ZERO;
            } else if (id == R.id.button_star) {
                digit = KEY_STAR;
            } else if (id == R.id.button_hash) {
                digit = KEY_HASH;
            } else if (id == R.id.linear_layout_connected_device_one) {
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
            } else if (id == R.id.linear_layout_connected_device_two_duplicate) {
                if (mPhoneTwoEnabled) {
                    dialNumber(PhoneHmiConstants.CONNECTED_DEVICE_TWO);
                } else {
                    mDeviceDetailsPresenter.playRejectionTone();
                }
            } else if (id == R.id.edit_text_number) {
                int cursorPosition = mEditNumber.getSelectionStart();
                mEditNumber.setSelection(cursorPosition);
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid Value :" + view.getId());
                sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ON_CLICK_UICOMPONENT_INVALID_GET_ID,
                        "Invalid value",
                        "UIComponents Invalid value ");
            }
            onClickActionForKeypadCallOptions(view);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.KF_OC_VIEW_NULL);
        }
        if (digit != Character.MAX_VALUE) {
            addNumber(digit);
            playDtmfTone(digit);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden method used to set long click listeners for Ui components.
     *
     * @param view : Instance of View
     *
     * @return boolean Return true if the callback consumed the long click, false otherwise.
     */
    @Override
    public boolean onLongClick(View view) {
        TraceLog.entryLog();
        if (view != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "uicomponent" + view.getId());
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ON_LONG_CLICK_UICOMPONENT_GET_ID, view.getId(),
                    "UIComponent" + view.getId());
            char digit = Character.MAX_VALUE;
            int id = view.getId();
            if (id == R.id.button_zero) {
                digit = KEY_PLUS;
            } else if (id == R.id.linear_layout_backspace) {
                mEditNumber.setText("");
                clearKeypadTextandCursorPosition();
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid value :" + view.getId());
                sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ON_LONG_CLICK_UICOMPONENT_INVALID_GET_ID, view.getId(),
                        "UIComponent Invalid value :" + view.getId());
            }
            if (digit != Character.MAX_VALUE) {
                addNumber(digit);
                playDtmfTone(digit);
            }
        }
        TraceLog.exitLog();
        return true;
    }

    /**
     * @brief Overridden method used to set touch listeners for Ui components.
     *
     * @param view : Instance of View
     * @param event : motion event
     *
     * @return boolean Return true if the callback consumed the touch, false otherwise.
     */
    @Override
    public boolean onTouch(View view, MotionEvent event) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "UIComponent  : " + view.getId());
        sLogUtility.info(PhoneHmiLogIds. KEYPAD_FRAGMENT_ON_TOUCH_UICOMPONENT_GET_ID, view.getId(),
                "UIComponent" + view.getId());
        int id = view.getId();
        if (id == R.id.linear_layout_backspace) {
            backspaceHandler(event);
            /* Fix for CACDF-107261 */
            mLinearLayoutClear.performClick();
            /* Fix for CACDF-107261 */
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Invalid component");
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ON_TOUCH_UICOMPONENT_INVALID_COMPONENT,
                    "Invalid uIComponent",  " Invalid UIComponent");

        }
        return false;
    }

    /**
     * @brief Method used to set visibility of call buttons corresponding to connected
     *        devices and active calls.
     */
    public void setKeypadCallOption() {
        TraceLog.entryLog();
        mDeviceList = mDeviceDetailsPresenter.getConnectedDevices(PhoneHmiConstants.KEY_HFP_PROFILE);
        if (mDeviceList != null && !mDeviceList.isEmpty()) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceList size :"
                    + mDeviceList.size());
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_SET_KEYPAD_CALL_OPTION_DEVICE_LIST_SIZE,
                    mDeviceList.size(), "mDeviceList size :" + mDeviceList.size());
            List<CallData> callList = mCallDetailsPresenter.getCurrentCalls();
            checkCallList(callList);

        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceList Null/empty");
            sLogUtility.warn(PhoneHmiLogIds.KF_SKCO_MDVC_LIST_NULL_OR_EMPTY);
        }

        mLinearBtnCallOne.setVisibility(mButtonOneVisibility);
        mLinearBtnCallTwo.setVisibility(mButtonTwoVisibility);
        mLinearBtnCallTwoDuplicate.setVisibility(mButtonTwoDuplicateVisibility);

        if (mEditNumber != null) {
            if (mButtonOneVisibility == View.GONE && mButtonTwoVisibility == View.GONE
                    && mButtonTwoDuplicateVisibility == View.GONE) {
                mEditNumber.setFocusable(false);
            } else {
                mEditNumber.setFocusableInTouchMode(true);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check call list and perform various actions.
     * @param callList : callList
     */
    private void checkCallList(List<CallData> callList) {
        if (callList != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callList :" + callList.toString());
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_SET_KEYPAD_CALL_OPTION_CALLLIST,
                    callList.toString());
            boolean status = checkCallAvailability(callList);
            //Check the current active screen is keypad of 8.4 & 10.1L
            //And if active call is not in active phone
            if ((mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE)
                    && mActiveCallDeviceId != null
                    && !(mActiveCallDeviceId.equals(mDeviceDetailsPresenter.getActivePhone()))) {
                status = true;
            }
            if (status) {
                setCallButtonVisibility();

                if (mEditNumber != null && !mEditNumber.getText().toString().isEmpty()) {
                    setCallButtonEnable();
                } else {
                    // Do nothing
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callList Null");
            sLogUtility.warn(PhoneHmiLogIds.KEYPAD_FRAGMENT_SET_KEYPAD_CALL_OPTION_CALLLIST_NULL,
                    "KeypadFragment setKeypadCallOption callList is null",
                    "KeypadFragment setKeypadCallOption callList is null");
        }
    }

    /**
     * @brief Method used clear active call device id
     */
    private void clearActiveCallDeviceId() {
        if (mCallDataList != null) {
            for (CallData callData : mCallDataList) {
                if (callData != null
                        && callData.getCallStatus() == CallData.CALL_STATE_TERMINATED
                        && callData.getDeviceId() != null
                        && callData.getDeviceId().equals(mActiveCallDeviceId)) {
                    mActiveCallDeviceId = null;
                }
            }
        }
    }


    /**
     * @brief Method used to set visibility of call buttons corresponding to connected
     *        devices and active calls.
     */
    public void setCallButtonVisibility() {
        TraceLog.entryLog();
        String deviceNameOne;
        String deviceNameTwo;
        if (mDeviceList.size() == PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ONE) {
            if (mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ZERO) != null) {
                mButtonOneVisibility = View.VISIBLE;
                mButtonTwoVisibility = View.GONE;
                mButtonTwoDuplicateVisibility = View.GONE;
                deviceNameOne = mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceName();
                mTxtCallOneName.setText(checkDeviceName(deviceNameOne));
                mImageButtonCallOne.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceList.get(0) Null");
                sLogUtility.warn(PhoneHmiLogIds.KF_SCBV_MDVC_LIST_GET_ZERO_NULL);
            }
        } else if (mDeviceList.size() > PhoneHmiConstants.CONNECTED_DEVICE_ONE) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Multi phone connected");

            if ((mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ZERO) != null)
                    && mActiveCallDeviceId != null
                    && mActiveCallDeviceId.equals(mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ZERO)
                    .getDeviceId())) {
                //If 8.4 & 10.1L and if active call is not in active phone
                if ((mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE)
                        && !(mActiveCallDeviceId.equals(mDeviceDetailsPresenter.getActivePhone()))) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Phone 1 hold and keypad of phone 2");
                    mButtonOneVisibility = View.GONE;
                    mButtonTwoVisibility = View.VISIBLE;
                    mButtonTwoDuplicateVisibility = View.GONE;
                    deviceNameTwo = mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ONE).getDeviceName();
                    mTxtCallTwoName.setText(checkDeviceName(deviceNameTwo));
                    mImageButtonCallTwo.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.KeyPadScreen.TEXT_DIAL));

                } else if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    //If 8.4 & 10.1L and if active call is in active phone
                    mButtonOneVisibility = View.VISIBLE;
                    mButtonTwoVisibility = View.GONE;
                    mButtonTwoDuplicateVisibility = View.GONE;
                    deviceNameOne = mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceName();
                    mTxtCallOneName.setText(checkDeviceName(deviceNameOne));
                    mImageButtonCallOne.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Phone1 Button Visible in resume state ");

                }  else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "checkDeviceNameForHold called");

                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Phone1 Button Visible");
                    mButtonOneVisibility = View.VISIBLE;
                    sLogUtility.info(PhoneHmiLogIds.PHONE1_BUTTON_STATUS, mButtonOneVisibility,
                            "mButtonOneVisibility and mButtonTwoVisibility");
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Phone2 Button Visible");
                    mButtonTwoVisibility = View.VISIBLE;
                    mButtonTwoDuplicateVisibility = View.VISIBLE;
                    deviceNameOne = mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceName();
                    mTxtCallOneName.setText(checkDeviceNameForHold(deviceNameOne));
                    mImageButtonCallOne.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
                    deviceNameTwo = mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ONE).getDeviceName();
                    mTxtCallTwoName.setText(checkDeviceNameForHold(deviceNameTwo));
                    mImageButtonCallTwo.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
                }
            } else if ((mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ONE) != null)
                    && mActiveCallDeviceId != null
                    && (mActiveCallDeviceId.equals(mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ONE)
                    .getDeviceId()))) {
                //If 8.4 & 10.1L and if active call is not in active phone
                if ((mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE)
                        && !(mActiveCallDeviceId.equals(mDeviceDetailsPresenter.getActivePhone()))) {

                    mButtonOneVisibility = View.VISIBLE;
                    mButtonTwoVisibility = View.GONE;
                    mButtonTwoDuplicateVisibility = View.GONE;
                    deviceNameOne = mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceName();
                    mTxtCallOneName.setText(checkDeviceName(deviceNameOne));
                    mImageButtonCallOne.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Phone1  visible");

                } else if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    //If 8.4 & 10.1L and if active call is in active phone
                    mButtonOneVisibility = View.GONE;
                    mButtonTwoVisibility = View.VISIBLE;
                    mButtonTwoDuplicateVisibility = View.GONE;
                    deviceNameTwo = mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ONE).getDeviceName();
                    mTxtCallTwoName.setText(checkDeviceName(deviceNameTwo));
                    mImageButtonCallTwo.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Phone2 Button Visible in resume state");
                } else {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "checkDeviceNameForHold incoming call");
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Two Button Visible :");
                    mButtonOneVisibility = View.VISIBLE;
                    mButtonTwoVisibility = View.VISIBLE;
                    deviceNameTwo = mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ONE).getDeviceName();
                    mTxtCallTwoName.setText(checkDeviceNameForHold(deviceNameTwo));
                    mImageButtonCallTwo.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
                    mButtonTwoDuplicateVisibility = View.VISIBLE;
                    mTxtCallTwoNameDuplicate.setText(checkDeviceNameForHold(deviceNameTwo));
                    mImageButtonCallTwoDuplicate.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
                    deviceNameOne = mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceName();
                    mTxtCallOneName.setText(checkDeviceNameForHold(deviceNameOne));
                    mImageButtonCallOne.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Else Button Visible :");
                //If 8.4 & 10.1L
                if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    //Active device is Phone1
                    if (mDeviceDetailsPresenter.getActivePhone().equals(mDeviceList
                            .get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceId())) {
                        mButtonOneVisibility = View.VISIBLE;
                        mButtonTwoVisibility = View.GONE;
                        mButtonTwoDuplicateVisibility = View.GONE;
                        deviceNameOne = mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceName();
                        mTxtCallOneName.setText(checkDeviceName(deviceNameOne));
                        mImageButtonCallOne.setText(PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Default state phone1");

                    } else if (mDeviceDetailsPresenter.getActivePhone().equals(mDeviceList
                            .get(PhoneHmiConstants.DEVICE_INDEX_ONE).getDeviceId())) {
                        //Active device is Phone2
                        mButtonOneVisibility = View.GONE;
                        mButtonTwoVisibility = View.VISIBLE;
                        mButtonTwoDuplicateVisibility = View.GONE;
                        deviceNameTwo = mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ONE).getDeviceName();
                        mTxtCallTwoName.setText(checkDeviceName(deviceNameTwo));
                        mImageButtonCallTwo.setText(PhoneUtilities.getResourceString(mContext,
                                PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Default state phone2");

                    } else {
                        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Device not active");
                    }

                } else {
                    deviceNameOne = mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ONE).getDeviceName();
                    mTxtCallTwoName.setText(checkDeviceName(deviceNameOne));
                    mImageButtonCallTwo.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
                    mButtonTwoVisibility = View.GONE;
                    mButtonTwoDuplicateVisibility = View.VISIBLE;
                    mButtonOneVisibility = View.VISIBLE;
                    deviceNameTwo = mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceName();
                    mTxtCallOneName.setText(checkDeviceName(deviceNameTwo));
                    mImageButtonCallOne.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
                    mTxtCallTwoNameDuplicate.setText(checkDeviceName(deviceNameOne));
                    mImageButtonCallTwoDuplicate.setText(PhoneUtilities.getResourceString(mContext,
                            PhoneStringConstants.KeyPadScreen.TEXT_DIAL));
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceList.get(1) Null");
                    sLogUtility.warn(PhoneHmiLogIds.KF_SCBV_MDVC_LIST_GET_ONE_NULL);
                }
            }
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "DeviceList size not greater than one");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if device name is null or not
     * @param deviceName : represents the device name from service.
     * @return String : returns the device name as String.
     */
    private String checkDeviceName(String deviceName) {
        if (deviceName == null || deviceName.isEmpty()) {
            deviceName = PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DeviceList.DEFAULT_BLUETOOTH_DEVICE_NAME);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CHECK_DEVICE_NAME, deviceName);
        }
        return String.format(PhoneUtilities.getResourceString(mContext,
                PhoneStringConstants.KeyPadScreen.CALL_BUTTON_NAME_PREFIX), deviceName);
    }

    /**
     * @brief Method to check if device name is null or not
     * @param deviceName : represents the device name from service.
     * @return String : returns the device name as String.
     */

    private String checkDeviceNameForHold(String deviceName) {
        if (deviceName == null || deviceName.isEmpty()) {
            deviceName = PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.DeviceList.DEFAULT_BLUETOOTH_DEVICE_NAME);
        }
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CHECK_DEVICE_NAME, deviceName);
        String deviceNameHold;
        if (!PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            //only deviceName is set for 7" and 10.25" in call on hold scenario- CACDF-91862
            deviceNameHold = deviceName;
        } else {
            deviceNameHold = String.format(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.KeyPadScreen.CALL_BUTTON_NAME_PREFIX), deviceName);
        }
        return deviceNameHold;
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
                        mEditNumber.setText(PhoneHmiConstants.STRING_EMPTY);
                        mActualKeypadText = PhoneHmiConstants.STRING_EMPTY;
                        clearKeypadTextandCursorPosition();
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
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "callData is null");
                }

            }
            clearActiveCallDeviceId();
            setKeypadUiComponent();
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "callList is null or empty");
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
                checkCallSizeAndStatus(callList, callData);
            } else {
                mPhoneOneEnabled = true;
                mPhoneTwoEnabled = true;
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callList not empty");
                sLogUtility.warn(PhoneHmiLogIds.KF_SCBE_CALL_LIST_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceList Null/empty");
            sLogUtility.warn(PhoneHmiLogIds.KF_SCBE_MDVC_LIST_NULL_OR_EMPTY);
        }
        if (mContext != null) {
            mLinearBtnCallOne.setSoundEffectsEnabled(mPhoneOneEnabled);
            mLinearBtnCallTwo.setSoundEffectsEnabled(mPhoneTwoEnabled);
            mLinearBtnCallTwoDuplicate.setSoundEffectsEnabled(mPhoneTwoEnabled);
            mLinearBtnCallOne.setActivated(mPhoneOneEnabled);
            mLinearBtnCallOne.setSelected(mPhoneOneEnabled);
            mLinearBtnCallTwo.setActivated(mPhoneTwoEnabled);
            mLinearBtnCallTwo.setSelected(mPhoneTwoEnabled);
            mLinearBtnCallTwoDuplicate.setActivated(mPhoneTwoEnabled);
            mLinearBtnCallTwoDuplicate.setSelected(mPhoneTwoEnabled);
        } else {
            sLogUtility.warn(PhoneHmiLogIds.KF_SCBE_CONTEXT_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to check call size and status
     * @param callList : callList
     * @param callData : callData
     */
    private void checkCallSizeAndStatus(List<CallData> callList, CallData callData) {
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
        } else if ((mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE)
                && mActiveCallDeviceId != null
                && !(mActiveCallDeviceId.equals(mDeviceDetailsPresenter.getActivePhone()))) {


            if (callList.size() == PhoneHmiConstants.CallListCountIndices.CALLLIST_COUNT_ONE
                    && !callData.getIsConference()) {
                mPhoneTwoEnabled = true;
                mPhoneOneEnabled = true;
                sLogUtility.info(PhoneHmiLogIds.KF_CC_ONE_NOT_CONFERENCE);

            } else if (callList.size() == PhoneHmiConstants.CallListCountIndices.CALLLIST_COUNT_ONE
                    && callData.getIsConference()
                    && callData.getDeviceId() != null
                    && mDeviceList.size() > PhoneHmiConstants.DeviceListCountIndices
                    .DEVICELIST_COUNT_ONE
                    && (callData.getDeviceId().equals(mDeviceList
                    .get(PhoneHmiConstants.DEVICE_INDEX_ONE).getDeviceId()))) {
                mPhoneTwoEnabled = false;
                mPhoneOneEnabled = true;
                sLogUtility.info(PhoneHmiLogIds.KF_CC_ONE_IS_CONFERENCE_INDEX_ONE);

            } else if (callList.size() == PhoneHmiConstants.CallListCountIndices.CALLLIST_COUNT_ONE
                    && callData.getIsConference()
                    && callData.getDeviceId() != null
                    && mDeviceList.size() > PhoneHmiConstants.DeviceListCountIndices
                    .DEVICELIST_COUNT_ZERO
                    && (callData.getDeviceId().equals(mDeviceList
                    .get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceId()))) {
                mPhoneTwoEnabled = true;
                mPhoneOneEnabled = false;
                sLogUtility.info(PhoneHmiLogIds.KF_CC_ONE_IS_CONFERENCE_INDEX_ZERO);

            } else if (callList.size() == PhoneHmiConstants.CallListCountIndices.CALLLIST_COUNT_TWO
                    && callData.getDeviceId() != null
                    && mDeviceList.size() > PhoneHmiConstants.DeviceListCountIndices
                    .DEVICELIST_COUNT_ZERO
                    && (callData.getDeviceId().equals(mDeviceList
                    .get(PhoneHmiConstants.DEVICE_INDEX_ZERO).getDeviceId()))) {
                mPhoneTwoEnabled = true;
                mPhoneOneEnabled = false;
                sLogUtility.info(PhoneHmiLogIds.KF_CC_TWO_IS_CONFERENCE_INDEX_ZERO);

            } else if (callList.size() == PhoneHmiConstants.CallListCountIndices.CALLLIST_COUNT_TWO
                    && callData.getDeviceId() != null
                    && mDeviceList.size() > PhoneHmiConstants.DeviceListCountIndices
                    .DEVICELIST_COUNT_ONE
                    && (callData.getDeviceId().equals(mDeviceList
                    .get(PhoneHmiConstants.DEVICE_INDEX_ONE).getDeviceId()))) {
                mPhoneTwoEnabled = false;
                mPhoneOneEnabled = true;
                sLogUtility.info(PhoneHmiLogIds.KF_CC_TWO_IS_CONFERENCE_INDEX_ONE);

            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "no state assigned");

            }

        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "call state not hold ");
            sLogUtility.warn(PhoneHmiLogIds.KEYPAD_FRAGMENT_SET_CALL_BUTTON_ENABLE_CALL_STATE_NOT_HOLD);
        }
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
                        || callData.getCallStatus() == CallData.CALL_STATE_INCOMING
                        || callData.getCallStatus() == CallData.CALL_STATE_TERMINATED)) {
                    status = true;
                }
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                        "callList size not equal to one");
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                    "KeypadFragment CheckCallAvailability callList is Null");
            sLogUtility.warn(PhoneHmiLogIds.KF_CCA_CALL_LIST_NULL);
        }
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Set function for screen active status
     *
     * @param isActive : Contains the screen active status
     */
    public void setActiveStatus(boolean isActive) {
        TraceLog.entryLog();
        this.mIsActive = isActive;
        if (mCallViewHandler != null) {
            mCallViewHandler.setActiveStatus(isActive);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get function for screen active status
     *
     * @return boolean : Return the screen active status
     */
    public boolean getActiveStatus() {
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "KeypadFragment ActiveStatus: " + mIsActive);
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_GET_ACTIVE_STATUS_IS_ACTIVE, mIsActive,
                "KeypadFragment ActiveStatus: " + mIsActive);
        return mIsActive;
    }

    /**
     * @brief Function is used to initialize UI Components.
     *
     * @param view : View object for the fragment's UI.
     */
    private void initViews(View view) {
        TraceLog.entryLog();
        LinearLayout btnOne = view.findViewById(R.id.button_one);
        btnOne.setOnClickListener(this);

        LinearLayout btnTwo = view.findViewById(R.id.button_two);
        btnTwo.setOnClickListener(this);

        LinearLayout btnThree = view.findViewById(R.id.button_three);
        btnThree.setOnClickListener(this);

        LinearLayout btnFour = view.findViewById(R.id.button_four);
        btnFour.setOnClickListener(this);

        LinearLayout btnFive = view.findViewById(R.id.button_five);
        btnFive.setOnClickListener(this);

        LinearLayout btnSix = view.findViewById(R.id.button_six);
        btnSix.setOnClickListener(this);

        LinearLayout btnSeven = view.findViewById(R.id.button_seven);
        btnSeven.setOnClickListener(this);

        LinearLayout btnEight = view.findViewById(R.id.button_eight);
        btnEight.setOnClickListener(this);

        LinearLayout btnNine = view.findViewById(R.id.button_nine);
        btnNine.setOnClickListener(this);

        LinearLayout btnZero = view.findViewById(R.id.button_zero);
        btnZero.setOnClickListener(this);
        btnZero.setOnLongClickListener(this);

        LinearLayout btnStar = view.findViewById(R.id.button_star);
        btnStar.setOnClickListener(this);

        LinearLayout btnHash = view.findViewById(R.id.button_hash);
        btnHash.setOnClickListener(this);

        mLinearLayoutClear = view.findViewById(R.id.linear_layout_backspace);
        /* Fix for CACDF-107261 */
        mLinearLayoutClear.setOnClickListener(this);
        mLinearLayoutClear.setSoundEffectsEnabled(true);
        /* Fix for CACDF-107261 */
        mBtnClear = view.findViewById(R.id.image_button_backspace);
        mBtnClear.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                PhoneDrawableConstants.NavigationKey.IC_BACKSPACE_DISABLE));
        mLinearLayoutClear.setOnTouchListener(this);
        mLinearLayoutClear.setOnLongClickListener(this);

        mLinearBtnCallOne = view.findViewById(R.id.linear_layout_connected_device_one);
        mLinearBtnCallOne.setOnClickListener(this);
        mTxtCallOneName = view.findViewById(R.id.text_view_connected_device_one);

        mLinearBtnCallTwo = view.findViewById(R.id.linear_layout_connected_device_two);
        mLinearBtnCallTwo.setOnClickListener(this);
        mLinearBtnCallTwoDuplicate.setOnClickListener(this);
        mTxtCallTwoName = view.findViewById(R.id.text_view_connected_device_two);

        mTxtCallerName = view.findViewById(R.id.text_view_caller_name);
        mTxtCallerName.setOnClickListener(this);
        mTxtCallerName.setTextColor(Color.GRAY);
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mTxtCallerName.setVisibility(View.GONE);
        } else {
            mTxtCallerName.setVisibility(View.VISIBLE);
        }
        mEditNumber = view.findViewById(R.id.edit_text_number);
        mEditNumber.setOnClickListener(this);
        mEditNumber.setCustomInsertionActionModeCallback(new CustomSelectionActionModeCursor());
        mEditNumber.setCustomSelectionActionModeCallback(new ActionModeCallBack());
        mEditNumber.setShowSoftInputOnFocus(false);
        KeypadEditWatcher keypadEditWatcher = new KeypadEditWatcher();
        mEditNumber.addTextChangedListener(keypadEditWatcher);
        mEditNumber.setText(mPhoneBookPresenter.getKeypadNumber());
        mActualKeypadText = mPhoneBookPresenter.getKeypadNumber();
        handleLogicMessage();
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
            String fullNumber = mEditNumber.getText().toString();
            int cursorPosition = mEditNumber.getSelectionStart();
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
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ADD_NUMBER_IS_AUTO_FILLED, mIsAutoFilled);
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.KEYPAD_FRAGMENT_ADD_NUMBER_CURSOR_POSITION,
                    "cursorPosition : " + cursorPosition
                            + "mWhiteTextEndPosition : " + mWhiteTextEndPosition
                            + "fullNumberLength : " + fullNumber.length(), Log.INFO);
            PhoneUtilities.logPrivateData(PhoneHmiLogIds
                    .KEYPAD_FRAGMENT_ADD_NUMBER_FULL_NUMBER, fullNumber, Log.INFO);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_LEFT_CURSOR_NUMBER, cursorLeftNumber);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_RIGHT_CURSOR_NUMBER, cursorRightNumber);
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.KEYPAD_FRAGMENT_ADD_TEMP_NUMBER, tempNumber, Log.INFO);
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.KEYPAD_FRAGMENT_CURSOR_LEFT_NUMBER_ADD,
                    mCursorLeftNumberAdd, Log.INFO);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_SEARCH_NOT_POSSIBLE_STATUS, isSearchNotPossible());
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "addNumber() mIsAutoFilled:" + mIsAutoFilled
                    + " cursorPosition:" + cursorPosition + " fullNumber:" + fullNumber + "cursorLeftNumber:"
                    + cursorLeftNumber + " cursorRightNumber:" + cursorRightNumber + " tempNumber:"
                    + tempNumber + " isSearchNotPossible():" + isSearchNotPossible());
            mIsAutoFilled = false;
            if (!isSearchNotPossible() && mActiveDeviceId != null
                    && mPhoneBookPresenter.getPbapProfileConnectionStatus(mActiveDeviceId)
                    == BluetoothProfile.STATE_CONNECTED) {
                mIsSearchActive = true;
                mPhoneBookPresenter.requestSearch(mActiveDeviceId, tempNumber, SearchType.SEARCH_BY_NUMBER);
                sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ADD_DEVICE_ID, mActiveDeviceId);
            } else {
                notifyKeypadSearchResult(tempNumber, tempNumber, tempNumber, PhoneHmiConstants.CONSTANT_ZERO);
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Active device id is null!! ");
                sLogUtility.warn(PhoneHmiLogIds.KF_AN_ACTIVE_DVC_ID_NULL);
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
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "handleLogicMessage"
                        + " searchText : " + searchText + "searchResultNumber " + searchResultNumber
                        + " searchDisplayName " + searchDisplayName + " searchResultNumberLength"
                        + searchResultNumberLength + "isAutoFillSuccess " + isAutoFillSuccess);
                checkAutoFill(searchDisplayName, searchResultNumber, searchText,
                        searchResultNumberLength, isAutoFillSuccess);
                mIsSearchActive = false;
            }
        };
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check auto fill success
     * @param searchDisplayName : searchDisplayName
     * @param searchResultNumber : searchResultNumber
     * @param searchText : searchText
     * @param searchResultNumberLength : searchResultNumberLength
     * @param isAutoFillSuccess : isAutoFillSuccess
     */
    private void checkAutoFill(String searchDisplayName, String searchResultNumber,
                               String searchText, int searchResultNumberLength, int isAutoFillSuccess) {
        if (isAutoFillSuccess == PhoneConstants.DEFAULT_VALUE_ONE) {
            SpannableString spannableString = new SpannableString(searchResultNumber);
            /*start and end position of white text in the keypad*/
            int  startPositionWhite = PhoneHmiConstants.DEFAULT_INDEX_ZERO;
            int endPositionWhite = mCursorPosition <= searchResultNumber.length() ? mCursorPosition
                    : searchResultNumberLength;
            mWhiteTextEndPosition = endPositionWhite;
            spannableString.setSpan(new ForegroundColorSpan(PhoneUtilities.getResourceColor(getContext(),
                    hmi.common.resources.R.color.color_text_input_fg_text_color_1)),
                    startPositionWhite, endPositionWhite,
                    PhoneHmiConstants.DEFAULT_INDEX_ZERO);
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
            mEditNumber.setText(builder, TextView.BufferType.SPANNABLE);
            mEditNumber.requestFocus();
            /*setting cursor position to show in  the keypad*/
            mEditNumber.setSelection(mCursorPosition >= searchResultNumberLength
                    ? searchResultNumberLength : mCursorPosition);
            mTxtCallerName.setText(searchDisplayName);
            mTxtCallerName.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
            mPhoneBookPresenter.setKeypadTitleText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
        } else {
            mEditNumber.setText(searchText);
            mActualKeypadText = searchText;
            mEditNumber.requestFocus();
            mEditNumber.setSelection(mCursorPosition <= searchText.length()
                    ? mCursorPosition : searchText.length());
            mTxtCallerName.setText(searchText);
            mIsAutoFilled = false;
            mTxtCallerName.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
            mPhoneBookPresenter.setKeypadTitleText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
        }
    }

    /**
     * @brief Method used to play dtmf tone of the digit.
     *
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
                        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
                            if (mActiveCallDeviceId != null
                                    && mActiveCallDeviceId.equals(mDeviceDetailsPresenter.getActivePhone())) {
                                mCallDetailsPresenter.playDtmfTone(callData, digit);
                            } else {
                                //Do nothing
                            }
                        } else {
                            mCallDetailsPresenter.playDtmfTone(callData, digit);
                        }
                    }  else {
                        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_PLAY_DTMF,
                                audioState, "audiostate");
                    }
                    break;
                } else {
                    sLogUtility.warn(PhoneHmiLogIds.KF_PDT_CALLDATA_NULL_OR_CALL_NOT_ACTIVE);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "callData is Null or call is "
                            + "not active");
                    sLogUtility.warn(PhoneHmiLogIds.KF_PDT_CALL_DATA_NULL_OR_CALL_NOT_ACTIVE);
                }
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "callList Null or empty");
            sLogUtility.warn(PhoneHmiLogIds.KF_PDT_CALL_LIST_NULL_OR_EMPTY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to handle backspace button touch event.
     *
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
                String editText = mEditNumber.getText().toString().trim();
                if (editText.isEmpty() && mDeviceDetailsPresenter != null) {
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "play rejection tone when no number inside");
                    mDeviceDetailsPresenter.playRejectionTone();
                }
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
        /*false of mIsAddNumber indicates delete/backspace is clicked */
        mIsAddNumber = false;
        TraceLog.entryLog();
        if (!mIsSearchActive) {
            int cursorPosition = mEditNumber.getSelectionStart();
            String fullNumber = mEditNumber.getText().toString();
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

            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_DELETE_NUMBER_IS_AUTO_FILLED, mIsAutoFilled);
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.KEYPAD_FRAGMENT_ADD_NUMBER_CURSOR_POSITION,
                    "cursorPosition : " + cursorPosition
                            + "mWhiteTextEndPosition : " + mWhiteTextEndPosition
                            + "fullNumberLength : " + fullNumber.length(), Log.INFO);
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.KEYPAD_FRAGMENT_DELETE_NUMBER_FULL_NUMBER,
                    fullNumber, Log.INFO);

            PhoneUtilities.logPrivateData(PhoneHmiLogIds.KEYPAD_FRAGMENT_DELETE_LEFT_CURSOR_NUMBER,
                    cursorLeftNumber, Log.INFO);
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.KEYPAD_FRAGMENT_DELETE_RIGHT_CURSOR_NUMBER,
                    cursorRightNumber, Log.INFO);
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.KEYPAD_FRAGMENT_DELETE_TEMP_NUMBER,
                    tempNumber, Log.INFO);
            PhoneUtilities.logPrivateData(PhoneHmiLogIds.KEYPAD_FRAGMENT_CURSOR_LEFT_NUMBER_DELETE,
                    mCursorLeftNumberDelete, Log.INFO);

            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "deleteNumber() mIsAutoFilled:" + mIsAutoFilled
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
                    sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_DELETE_NUMBER_DEVICE_ID, mActiveDeviceId);
                } else {
                    notifyKeypadSearchResult(tempNumber, tempNumber, tempNumber, PhoneHmiConstants.CONSTANT_ZERO);
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Active device id is null!! ");
                    sLogUtility.warn(PhoneHmiLogIds.KF_DN_ACTIVE_DVC_ID_NULL);
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Cursor left number empty");
                sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_DELETE_LEFT_NUBER_EMPTY);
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
                mTxtCallOneName.setTextColor(PhoneUtilities.getResourceColor(mContext,
                        hmi.common.resources.R.color.color_phone_dial_bt_active_fg_text_color_1));
                mImageButtonCallOne.setTextColor(PhoneUtilities.getResourceColor(mContext,
                        hmi.common.resources.R.color.color_phone_dial_bt_active_fg_text_color_1));
                mTxtCallTwoName.setTextColor(PhoneUtilities.getResourceColor(mContext,
                        hmi.common.resources.R.color.color_phone_dial_bt_active_fg_text_color_1));
                mImageButtonCallTwo.setTextColor(PhoneUtilities.getResourceColor(mContext,
                        hmi.common.resources.R.color.color_phone_dial_bt_active_fg_text_color_1));
                mTxtCallTwoNameDuplicate.setTextColor(PhoneUtilities.getResourceColor(mContext,
                        hmi.common.resources.R.color.color_phone_dial_bt_active_fg_text_color_1));
                mImageButtonCallTwoDuplicate.setTextColor(PhoneUtilities.getResourceColor(mContext,
                        hmi.common.resources.R.color.color_phone_dial_bt_active_fg_text_color_1));
            } else {
                mPhoneOneEnabled = false;
                mPhoneTwoEnabled = false;
                mTxtCallOneName.setTextColor(PhoneUtilities.getResourceColor(mContext,
                        hmi.common.resources.R.color.color_phone_dial_bt_disabled_fg_text_color_1));
                mImageButtonCallOne.setTextColor(PhoneUtilities.getResourceColor(mContext,
                        hmi.common.resources.R.color.color_phone_dial_bt_disabled_fg_text_color_1));
                mTxtCallTwoName.setTextColor(PhoneUtilities.getResourceColor(mContext,
                        hmi.common.resources.R.color.color_phone_dial_bt_disabled_fg_text_color_1));
                mImageButtonCallTwo.setTextColor(PhoneUtilities.getResourceColor(mContext,
                        hmi.common.resources.R.color.color_phone_dial_bt_disabled_fg_text_color_1));
                mTxtCallTwoNameDuplicate.setTextColor(PhoneUtilities.getResourceColor(mContext,
                        hmi.common.resources.R.color.color_phone_dial_bt_disabled_fg_text_color_1));
                mImageButtonCallTwoDuplicate.setTextColor(PhoneUtilities.getResourceColor(mContext,
                        hmi.common.resources.R.color.color_phone_dial_bt_disabled_fg_text_color_1));

                mLinearBtnCallOne.setSoundEffectsEnabled(mPhoneTwoEnabled);
                mLinearBtnCallTwo.setSoundEffectsEnabled(mPhoneTwoEnabled);
                mLinearBtnCallTwoDuplicate.setSoundEffectsEnabled(mPhoneTwoEnabled);
                mLinearBtnCallOne.setActivated(mPhoneTwoEnabled);
                mLinearBtnCallOne.setSelected(mPhoneTwoEnabled);
                mLinearBtnCallTwo.setActivated(mPhoneTwoEnabled);
                mLinearBtnCallTwo.setSelected(mPhoneTwoEnabled);
                mLinearBtnCallTwoDuplicate.setActivated(mPhoneTwoEnabled);
                mLinearBtnCallTwoDuplicate.setSelected(mPhoneTwoEnabled);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to dial a number when call button is pressed.
     *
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
                            mEditNumber.getText().toString());
                }
            } else if (buttonId == PhoneHmiConstants.CONNECTED_DEVICE_TWO) {
                if (mDeviceList.size() > PhoneHmiConstants.CONNECTED_DEVICE_COUNT_ONE
                        && mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ONE) != null) {
                    mDeviceDetailsPresenter
                            .userConnectedDevices(mDeviceList.get(PhoneHmiConstants
                                    .DEVICE_INDEX_ONE).getDeviceId(), true);
                    mCallDetailsPresenter.processDial(mContext,
                            mDeviceList.get(PhoneHmiConstants.DEVICE_INDEX_ONE).getDeviceId(),
                            mEditNumber.getText().toString());
                }
            } else {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mDeviceList size more than 2");
                sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_DIAL_NUMBER_DEVICE_LIST_MORE_THAN_TWO,
                        "KeypadFragment dialNumber mDeviceList size more than 2");
            }
            clearKeypadTextandCursorPosition();
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mDeviceList Null");
            sLogUtility.warn(PhoneHmiLogIds.KF_DN_MDVC_LIST_NULL);

        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method used to clear keypad text and cursor position.
     */
    private void clearKeypadTextandCursorPosition() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_CLEAR_NUMBER_ENTRY);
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
        if (deviceData != null) {
            int pbapConnectionStatus = deviceData.getProfileMap().get(PhoneHmiConstants.KEY_PBAP_PROFILE);
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ON_PBAP_STATE_CHANGED_CONNECTION_STATUS,
                    pbapConnectionStatus, "pbapConnectionStatus: " + pbapConnectionStatus);
            if (pbapConnectionStatus == BluetoothProfile.STATE_DISCONNECTED) {
                if (mActiveDeviceId != null && mActiveDeviceId.equals(deviceData.getDeviceId()) && mIsAutoFilled) {
                    // when pbap is disconnected on active device, clear the number if it is autofilled
                    mEditNumber.setText(PhoneHmiConstants.STRING_EMPTY);
                    mIsAutoFilled = false;
                    mActualKeypadText = PhoneHmiConstants.STRING_EMPTY;
                    clearKeypadTextandCursorPosition();
                }
                mPhoneBookPresenter.setKeypadNumber(PhoneHmiConstants.STRING_EMPTY);
                mTxtCallerName.setText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
                mPhoneBookPresenter.setKeypadTitleText(PhoneUtilities.getResourceString(mContext,
                        PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "deviceData Null");
            sLogUtility.warn(PhoneHmiLogIds.KF_OPSC_DVC_DATA_NULL);
        }
    }

    /**
     * @brief This method is used for handling the contacts list change events.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListChanged(String deviceId, int contactListSize) {
        TraceLog.entryLog();
        if (deviceId != null && mDeviceId != null && (deviceId
                .equals(mDeviceId)) && mCallDataList != null) {
            updateKeypadActiveCall();
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "KF deviceId is null or mCallDataList is null");
            sLogUtility.warn(PhoneHmiLogIds.KF_DEVICEID_IS_NULL_OR_MCALL_DATALIST_IS_NULL);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the contacts download complete event.
     * @param deviceId : Represents the device id.
     * @param contactListSize : Size of the ContactsList.
     */
    @Override
    public void notifyContactsListDownloadComplete(String deviceId, int contactListSize) {
        //Do nothing
    }

    /**
     * @brief This method will be invoked when active phone change is received
     *        from Phone service.
     * @param deviceId : Device address.
     */
    @Override
    public void onActivePhoneChanged(String deviceId) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mActiveDeviceId : " + mActiveDeviceId
                + ",deviceId " + deviceId);
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_ON_ACTIVE_PHONE_CHANGED_DEVICE_ID,
                deviceId, "deviceId " + deviceId);
        if ((deviceId != null) && (!deviceId.equals(mActiveDeviceId))) {
            mEditNumber.setText(PhoneHmiConstants.STRING_EMPTY);
            mActualKeypadText = PhoneHmiConstants.STRING_EMPTY;
            clearKeypadTextandCursorPosition();
            mPhoneBookPresenter.setKeypadNumber(PhoneHmiConstants.STRING_EMPTY);
            mTxtCallerName.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
            mPhoneBookPresenter.setKeypadTitleText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
            mActiveDeviceId = deviceId;
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "Device id is null or not equal!");
            sLogUtility.warn(PhoneHmiLogIds.KF_OAPC_DVC_ID_NULL_OR_NOT_EQUAL);
        }
        //To handle call button visibility on 8.4 variant
        if (PhoneUtilities.isEightPointFourOrTenPointOneVariant(mContext)) {
            setKeypadUiComponent();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Listener method invoked when favorite contacts is changed.
     * @param deviceId : Device id of the connected phone.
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
        if (mEditNumber != null) {
            mEditNumber.setText(PhoneHmiConstants.STRING_EMPTY);
            mActualKeypadText = PhoneHmiConstants.STRING_EMPTY;
            clearKeypadTextandCursorPosition();
            mPhoneBookPresenter.setKeypadNumber(PhoneHmiConstants.STRING_EMPTY);
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mEditNumber is null");
            sLogUtility.warn(PhoneHmiLogIds.KF_OPASC_MEDIT_NMBR_NULL);
        }


        if (mTxtCallerName != null) {
            mTxtCallerName.setText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
            mPhoneBookPresenter.setKeypadTitleText(PhoneUtilities.getResourceString(mContext,
                    PhoneStringConstants.KeyPadScreen.LABEL_NUMBER));
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mTxtCallerName is null");
            sLogUtility.warn(PhoneHmiLogIds.KF_OPASC_MTXT_CALLER_NAME_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying emergency number change.
     * @param emergencyNumbers : List of emergency/tow numbers.
     */
    @Override
    public void notifyEmergencyNumberChanged(List<String> emergencyNumbers) {
        TraceLog.entryLog();
        if (emergencyNumbers != null && !emergencyNumbers.isEmpty() && mCallViewHandler != null) {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "KF_notifyEmergencyNumberChanged");
            mCallViewHandler.notifyEmergencyNumberChanged(emergencyNumbers);
            if (mCallDataList != null) {
                updateKeypadActiveCall();
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "KF mCallDataList is null");
                sLogUtility.warn(PhoneHmiLogIds.KF_NENC_MCALL_DATA_LIST_NULL);
            }
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "KF emergencyNumbers or mCallViewHandler null");
            sLogUtility.warn(PhoneHmiLogIds.KF_EMERGENCY_NMBR_OR_MCVH_NULL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used for handling the contacts list change events.
     */
    private void updateKeypadActiveCall() {
        TraceLog.entryLog();
        int callCount = PhoneUtilities.getCallCount(mCallDataList);
        sLogUtility.info(PhoneHmiLogIds.KF_UKAC_CALL_COUNT, callCount);
        if (callCount == PhoneHmiConstants.CALL_COUNT_SINGLE) {
            mCallViewHandler.updateActiveCallInformation(mActiveCallData,
                    PhoneHmiConstants.CALL_SCREEN_PHONE_SINGLE_CALL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Single call in keypad ");
        } else if (callCount > PhoneHmiConstants.CALL_COUNT_SINGLE) {
            mCallViewHandler.updateMultiActiveCallInformation(mActiveCallData,
                    PhoneHmiConstants.CALL_SCREEN_PHONE_MULTI_CALL);
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Multi call in keypad ");
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Not single or multi call");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for notifying the keypad search result.
     * @param searchDisplayName : Represents the search result display name.
     * @param searchResultNumber : Represents the search result number.
     * @param searchText : Represents the search text.
     * @param searchResultCount : Represents the search result count.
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
     * @param searchResult Search result
     * @param searchNum Search text
     * @param searchResultCount Search result count
     */
    void handleHyphenLogic(final String searchDisplayName, final String searchResult,
                           final String searchNum, int searchResultCount) {
        TraceLog.entryLog();
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "handleHyphenLogic Runnable"
                        + "Entry searchText : " + searchNum + ", cursorPosition : " + mCursorPosition
                        + "searchResultCount " + searchResultCount);
                PhoneUtilities.logPrivateData(PhoneHmiLogIds
                                .KEYPAD_FRAGMENT_NOTIFY_KEYPAD_SEARCH_RESULT_SEARCH_DISPLAY_NUMBER,
                        "searchResultNumber : " + searchResult, Log.INFO);
                sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_NOTIFY_KEYPAD_SEARCH_RESULT_SEARCH_DISPLAY_COUNT,
                        "searchResultCount : " + searchResultCount);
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
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds
                                    .KEYPAD_FRAGMENT_NOTIFY_KEYPAD_SEARCH_RESULT_SEARCH_TEXT_LENGTH,
                            searchDisplayName + "searchTextLength : " + mSearchTextLength, Log.INFO);
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds
                                    .KEYPAD_FRAGMENT_NOTIFY_KEYPAD_SEARCH_RESULT_SEARCH_DISPLAY_NUMBER_LENGTH,
                            searchDisplayName + "searchResultNumberLength : "
                                    + searchResultNumberLength, Log.INFO);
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
                        if (mEditNumber.getSelectionStart() != mEditNumber.getText().length()) {
                            searchTextLengthFromFormattedResult = PhoneUtilities
                                    .findSearchTextLengthFromFormattedResult(mCursorLeftNumberAdd, searchText);
                            mCursorPosition = searchTextLengthFromFormattedResult;
                        } else {
                            mCursorPosition = searchText.length();
                        }
                    } else {
                        /*calculation of cursor position after a number is deleted.*/
                        /*if a number deleted before the last cursor position*/
                        if (mEditNumber.getSelectionStart() != mEditNumber.getText().length()) {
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
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds.PHONE_KEYPAD_FRAGMENT_SEARCH_TEXT,
                            searchText, Log.INFO);
                }
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "handleHyphenLogic Runnable Exit");
            }
        };
        mWorkerThreadHandler.post(runnable);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to change the screen based on type and screen Id
     * @param screenId : Screen Id of the Screen
     * @param bundle : bundle to store the information of device.
     */
    @Override
    public void changeScreen(int screenId, Bundle bundle) {
        //Do Nothing.
    }

    /**
     *@brief Method used for returning to Phone book Screen.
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
     * @param searchText : Represents the search text.
     */
    @Override
    public void notifyKeyboardSearchResult(int searchResultCount, String searchText) {
        //Do Nothing.
    }

    /**
     *  @brief Method used to handle search result item click.
     *  @param listPosition : Represents the list position.
     */
    @Override
    public void onSearchResultItemClicked(int listPosition) {
        //Do Nothing.
    }

    /**
     * @brief Method used for notifying download state change.
     * @param deviceId : Represents the device id.
     * @param downloadState : Represents the download state.
     */
    @Override
    public void notifyDownloadStateChanged(String deviceId, int downloadState) {
        //Do Nothing.
    }

    /**
     * @brief Method to notify dnd status change.
     * @param status : represents the status.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyDndStatusChanged(boolean status, String deviceId) {
        //Do nothing.
    }

    /**
     * @brief Method to notify missed call count on changed.
     * @param count : represents the missed call count.
     * @param deviceId : represents the device id.
     */
    @Override
    public void notifyMissedCallCounterChanged(int count, String deviceId) {
        //Do Nothing.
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
        TraceLog.entryLog();
        if (mCallViewHandler != null) {
            mCallViewHandler.updateKeypadCallDuration(callId, duration);
            mCallViewHandler.updateKeypadMultiCallDuration(callId, duration);
        }
        TraceLog.exitLog();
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
        if (mCallViewHandler != null) {
            mCallViewHandler.keypadSingleCallAudioTransferStatusChanged(deviceId, state, mKeypadState);
        }
        if (state == PhoneHmiConstants.STATE_AUDIO_DISCONNECTED) {
            Float disableEndAlpha = PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.fragment_single_call_end_alpha_value);
            mRelativeLayoutButtonSingleEndCall.setClickable(false);
            mRelativeLayoutButtonSingleEndCall.setAlpha(disableEndAlpha);
            mRelativeLayoutButtonSingleEndCall.setEnabled(false);

        } else {
            Float enableAlpha = PhoneUtilities.getFloatFromId(mContext,
                    R.dimen.fragment_single_call_alpha_full_value);
            mRelativeLayoutButtonSingleEndCall.setClickable(true);
            mRelativeLayoutButtonSingleEndCall.setAlpha(enableAlpha);
            mRelativeLayoutButtonSingleEndCall.setEnabled(true);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify when mute status changed.
     * @param micMuteStatus : mic mute status.
     */
    @Override
    public void callMuteStatusChanged(int micMuteStatus) {
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENTS_CALL_MUTE_STATUS_CHANGED_ENTRY);
        mCallViewHandler
                .updateCallMuteStatus(micMuteStatus == PhoneHmiConstants.MIC_MUTE_ACTIVE);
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
     * @brief Overridden function used to end call and dial Popup
     */
    @Override
    public void closeEndCallAndDialPopup() {
        //Do nothing
    }

    /**
     * @brief Function used to notify to close end call and dial popup.
     */
    @Override
    public void dismissEndCallAndDialPopup() {
        //Do Nothing
    }

    /**
     * @brief Method used for checking whether the search is possible or not.
     * @return boolean : Returns the search possible status.
     */
    private boolean isSearchNotPossible() {
        boolean searchNotPossibleStatus = false;
        if (mCallDetailsPresenter != null) {
            List<CallData> callList = mCallDetailsPresenter.getCurrentCalls();
            if (callList != null && !callList.isEmpty()) {
                for (CallData callData : callList) {
                    if (callData != null && callData.getCallStatus() == CallData.CALL_STATE_ACTIVE) {
                        searchNotPossibleStatus = true;
                        break;
                    }
                }
            }
        } else {
            sLogUtility.warn(PhoneHmiLogIds.KEYPAD_FRAGMENT_IS_SEARCH_NOT_POSSIBLE_CALL_DETAILS_PRESENTER_NULL);
        }
        sLogUtility.info(PhoneHmiLogIds.SEARCH_POSSIBLE_STATUS, searchNotPossibleStatus);
        return searchNotPossibleStatus;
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
         * @return boolean : true if action mode created, otherwise false
         */
        public boolean onPrepareActionMode(ActionMode actionMode, Menu menu) {
            return false;
        }

        /**
         * @brief Called to report a user click
         * @param actionMode : ActionMode being created
         * @param item : The item that was clicked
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
         * @param text : The characters available in edit field.
         * @param start : Start position of change.
         * @param before : Old length of characters in edit field.
         * @param count : Number of characters available in edit field.
         */
        @Override
        public void onTextChanged(CharSequence text, int start, int before, int count) {
            TraceLog.entryLog();
            String editText = mEditNumber.getText().toString().trim();
            if (editText.isEmpty() || editText.length() == PhoneHmiConstants.DEFAULT_ZERO) {
                mBtnClear.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.NavigationKey.IC_BACKSPACE_DISABLE));
                mBtnClear.setSoundEffectsEnabled(false);
                mLinearLayoutClear.setSoundEffectsEnabled(false);
            } else {
                mBtnClear.setImageDrawable(PhoneUtilities.getDrawableResource(mContext,
                        PhoneDrawableConstants.NavigationKey.IC_BACKSPACE_WHITE));
                mBtnClear.setSoundEffectsEnabled(true);
                mLinearLayoutClear.setSoundEffectsEnabled(true);
            }
            enableDisableCall(text.toString());
            TraceLog.exitLog();
        }

        /**
         * @brief This method is called to notify that text in edit field is about to be changed.
         * @param text : The characters available in edit field.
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
            TraceLog.entryLog();
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Function used to handle onResume
     */
    private void handleOnResume() {
        TraceLog.entryLog();
        Runnable runnable = new TimerHandleOnResume();
        Handler handler = new Handler();
        handler.postDelayed(runnable, PhoneHmiConstants.RESUME_HANDLER_TIMEOUT);
        TraceLog.exitLog();
    }

    /**
     * @brief Handler class to handle events from OnResumeHandler
     */
    private static class OnResumeHandler extends Handler {

        /**
         * WeakReference for KeypadFragment instance
         */
        private final WeakReference<KeypadFragment> mKeypadFragment;

        /**
         * @brief Constructor
         * @param keypadFragment : KeypadFragment instance
         */
        public OnResumeHandler(KeypadFragment keypadFragment) {
            mKeypadFragment = new WeakReference<>(keypadFragment);
        }

        /**
         * @brief Method is invoked when handler send message.
         * @param msg : Message
         */
        @Override
        public void handleMessage(Message msg) {
            TraceLog.entryLog();
            KeypadFragment keypadFragmentInstance = mKeypadFragment.get();
            if (keypadFragmentInstance == null) {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG,
                        "keypadFragmentInstance instance is null");
                sLogUtility.warn(PhoneHmiLogIds.KF_HM_KF_INSTANCE_NULL);
                return;
            }
            int type = msg.what;
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "type = " + type);
            if (type == ON_RESUME) {
                keypadFragmentInstance.handleOnResume();
            } else {
                TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "keypadFragment handleMessage:Unhandled type");
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to set keypad screen based on calls.
     */
    public void setKeypadUiComponent() {
        TraceLog.entryLog();
        List<CallData> currentCalls = mCallDetailsPresenter.getCurrentCalls();
        boolean isActiveCall = false;
        boolean isIncomingCall = false;
        if (currentCalls != null) {
            for (CallData callData : currentCalls) {
                if (callData != null) {
                    if (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE
                            || callData.getCallStatus() == CallData.CALL_STATE_DIALING) {
                        isActiveCall = true;
                        this.mActiveCallDeviceId = callData.getDeviceId();
                        break;
                    }
                    if (callData.getCallStatus() == CallData.CALL_STATE_INCOMING) {
                        isIncomingCall = true;
                    }
                    if (callData.getCallStatus() == CallData.CALL_STATE_HOLD) {
                        this.mIsHoldCall = true;
                        this.mActiveCallDeviceId = callData.getDeviceId();
                    }
                }
            }
            checkActiveCall(currentCalls, isActiveCall, isIncomingCall);
        } else {
            displayKeypadDefaultView();
            sLogUtility.warn(PhoneHmiLogIds.KEYPAD_FRAGMENT_SET_KEYPAD_UI_COMPONENT_CURRENT_CALLS_NULL);
        }
    }

    /**
     * @brief Method to check active calls.
     * @param currentCalls : currentCalls
     * @param isActiveCall : isActiveCall
     * @param isIncomingCall : isIncomingCall
     */
    private void checkActiveCall(List<CallData> currentCalls, boolean isActiveCall, boolean isIncomingCall) {
        if (isActiveCall && ((currentCalls.size() == PhoneHmiConstants.CallListCountIndices.CALLLIST_COUNT_ONE)
                || (currentCalls.size() == PhoneHmiConstants.CallListCountIndices.CALLLIST_COUNT_TWO
                && isIncomingCall))) {

            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                if (mActiveCallDeviceId != null
                        && mActiveCallDeviceId.equals(mDeviceDetailsPresenter.getActivePhone())) {
                    displayKeypadSingleCall();
                } else {
                    displayKeypadDefaultView();
                }
            } else {
                displayKeypadSingleCall();
            }
        } else if (mIsHoldCall && ((currentCalls.size()
                == PhoneHmiConstants.CallListCountIndices.CALLLIST_COUNT_ONE)
                || (currentCalls.size() == PhoneHmiConstants.CallListCountIndices.CALLLIST_COUNT_TWO
                && isIncomingCall))) {
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                if (mActiveCallDeviceId != null
                        && mActiveCallDeviceId.equals(mDeviceDetailsPresenter.getActivePhone())) {
                    displayKeypadHoldCallView();
                    mIsHoldCall = false;
                } else {
                    displayKeypadDefaultView();
                }
            } else {
                displayKeypadHoldCallView();
                mIsHoldCall = false;
            }
        } else if (currentCalls.size() >= PhoneHmiConstants.CallListCountIndices.CALLLIST_COUNT_TWO) {
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                if (mActiveCallDeviceId != null
                        && mActiveCallDeviceId.equals(mDeviceDetailsPresenter.getActivePhone())) {
                    displayKeypadMultiCall();
                } else {
                    displayKeypadDefaultView();
                }
            } else {
                displayKeypadMultiCall();
            }
        } else {
            displayKeypadDefaultView();
        }
    }


    /**
     * @brief To display SingleCall View in Keypad
     */
    private void displayKeypadSingleCall() {
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_DISPLAY_KEYPAD_SINGLE_CALL_VIEW);
        mKeypadState = PhoneHmiConstants.KeypadCall.ONE;
        mKeypadDefaultViewLayout.setVisibility(View.GONE);
        mKeypadSingleCallLayout.setVisibility(View.VISIBLE);
        mKeypadMultiCallLayout.setVisibility(View.GONE);
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            mCallTransferMuteBtnLayout.setVisibility(View.VISIBLE);
        } else {
            mTgBtnCallMuteLayout.setVisibility(View.GONE);
            mTransferToPhoneLayout.setVisibility(View.GONE);
        }


        if (mCallDataList != null) {
            for (CallData callData : mCallDataList) {
                TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "CallData display single Call");
                if (callData != null && callData.getCallStatus() == CallData.CALL_STATE_ACTIVE) {
                    this.mActiveCallData = callData;

                    break;
                }
            }
            if (mCallViewHandler != null) {
                mCallViewHandler.setCallData(mCallDataList);

                if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH
                        || mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                    mCallViewHandler.setSingleCallViewDetails(PhoneHmiConstants.CALL_SCREEN_KEYPAD);
                    mCallViewHandler.updateScreen(PhoneHmiConstants.CALL_SCREEN_KEYPAD);
                } else {
                    mCallViewHandler.setSingleCallViewDetails(PhoneHmiConstants.CALL_SCREEN_PHONE_SINGLE_CALL);
                    mCallViewHandler.updateScreen(PhoneHmiConstants.CALL_SCREEN_PHONE_SINGLE_CALL);
                }
                mCallViewHandler.keypadSingleCallAudioTransferStatusChanged(mDeviceId, mAudioState, mKeypadState);
            }
        }

        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mKeypadSingleCallLayout" + mKeypadState);
    }

    /**
     * @brief To display SingleCall View in Keypad
     */
    private void displayKeypadMultiCall() {
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_DISPLAY_KEYPAD_MULTI_CALL_VIEW);
        mKeypadState = PhoneHmiConstants.KeypadCall.TWO;
        mKeypadDefaultViewLayout.setVisibility(View.GONE);
        mKeypadSingleCallLayout.setVisibility(View.GONE);
        mKeypadMultiCallLayout.setVisibility(View.VISIBLE);
        mCallViewHandler.setCallData(mCallDataList);
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            mCallTransferMuteBtnLayout.setVisibility(View.VISIBLE);
        } else {
            mTransferToPhoneLayout.setVisibility(View.GONE);
            mTgBtnCallMuteLayout.setVisibility(View.GONE);
        }
        if (mCallDataList != null) {
            for (CallData callData : mCallDataList) {
                if (callData.getCallStatus() == CallData.CALL_STATE_ACTIVE) {
                    this.mActiveCallData = callData;
                    break;
                }
            }
        }
        mCallViewHandler.setMultiCallViews(PhoneHmiConstants.CALL_SCREEN_KEYPAD);
        updateCallScreen();
        mCallViewHandler.keypadSingleCallAudioTransferStatusChanged(mDeviceId, mAudioState, mKeypadState);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mKeypadMultiCallLayout" + mKeypadState);
    }


    /**
     * @brief To display SingleCall View in Keypad
     */
    private void displayKeypadHoldCallView() {
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_DISPLAY_KEYPAD_HOLD_CALL_VIEW);
        mKeypadState = PhoneHmiConstants.KeypadCall.THREE;
        mKeypadDefaultViewLayout.setVisibility(View.VISIBLE);
        mKeypadSingleCallLayout.setVisibility(View.GONE);
        mKeypadMultiCallLayout.setVisibility(View.GONE);
        mRelativeKeypadHoldCall.setVisibility(View.VISIBLE);
        mCallViewHandler.setCallData(mCallDataList);
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            mCallTransferMuteBtnLayout.setVisibility(View.GONE);
        } else {
            mTransferToPhoneLayout.setVisibility(View.GONE);
            mTgBtnCallMuteLayout.setVisibility(View.GONE);
        }
        setKeypadCallOption();
        enableDisableCall(mEditNumber.getText().toString());
        mCallViewHandler.setHoldCallName();
        mCallViewHandler.keypadSingleCallAudioTransferStatusChanged(mDeviceId, mAudioState, mKeypadState);
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mKeypadHoldViewLayout" + mKeypadState);
    }

    /**
     * @brief To display SingleCall View in Keypad
     */
    private void displayKeypadDefaultView() {
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_DISPLAY_KEYPAD_DEFAULT_VIEW);
        mKeypadState = PhoneHmiConstants.KeypadCall.ZERO;
        mKeypadDefaultViewLayout.setVisibility(View.VISIBLE);
        mKeypadSingleCallLayout.setVisibility(View.GONE);
        mKeypadMultiCallLayout.setVisibility(View.GONE);
        mRelativeKeypadHoldCall.setVisibility(View.GONE);
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            mCallTransferMuteBtnLayout.setVisibility(View.GONE);
        } else {
            mTransferToPhoneLayout.setVisibility(View.GONE);
            mTgBtnCallMuteLayout.setVisibility(View.GONE);
        }

        mButtonTwoVisibility = View.GONE;
        mButtonTwoDuplicateVisibility = View.GONE;
        loadUiComponents();
        setKeypadCallOption();
        enableDisableCall(mEditNumber.getText().toString());
        TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "mKeypadEditViewLayout" + mKeypadState);
    }

    /**
     * @brief Method used to update the call details to the UI components.
     */
    private void updateCallScreen() {
        TraceLog.entryLog();
        sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_UPDATE_CALL_SCREEN);
        CallData callData;
        if (mCallDataList != null) {
            sLogUtility.info(PhoneHmiLogIds.KEYPAD_FRAGMENT_UPDATE_CALL_SCREEN_CALLDATALIST,
                    mCallDataList.toString());
            for (int i = PhoneHmiConstants.KeypadCall.ZERO; i < mCallDataList.size(); i++) {
                callData = mCallDataList.get(i);
                if (callData != null) {
                    sLogUtility.info(PhoneHmiLogIds.CALL_VIEW_HANDLER_UPDATECALL_SCREEN_CALLDATA, callData.toString());
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callData.toString() " + callData.toString());
                    PhoneUtilities.logPrivateData(PhoneHmiLogIds.PH_CVH_UPDATECALL_SCREEN_CALL_PERSNL_DATA,
                            "callNum and callName: " + callData.callDataValues(), Log.INFO);
                    TraceLog.log(Log.INFO, PhoneHmiConstants.TAG,
                            "callData.getCallId() and callData.getCallNumber()" + callData.callDataValues());
                    switch (callData.getCallStatus()) {
                        case CallData.CALL_STATE_DIALING:
                            mCallViewHandler.updateConnectingCallScreen(callData,
                                    PhoneHmiConstants.CALL_SCREEN_PHONE_SINGLE_CALL);
                            break;

                        case CallData.CALL_STATE_ACTIVE:
                            mCallViewHandler.updateActiveCallScreen(callData,
                                    PhoneHmiConstants.CALL_SCREEN_PHONE_MULTI_CALL);
                            break;

                        case CallData.CALL_STATE_HOLD:
                            mCallViewHandler.updateHoldCallScreen(callData);
                            break;

                        case CallData.CALL_STATE_TERMINATED:
                            //Call Terminated information displayed in
                            // Hold area.
                            mCallViewHandler.updateTerminatedCallScreen(callData,
                                    PhoneHmiConstants.CALL_SCREEN_PHONE_MULTI_CALL);
                            break;

                        default:
                            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "Default case : "
                                    + callData.getCallStatus());
                            break;
                    }
                } else {
                    TraceLog.log(Log.WARN, PhoneHmiConstants.TAG,
                            "updateCallScreen CallData is null");

                }
            }
        } else {
            TraceLog.log(Log.WARN, PhoneHmiConstants.TAG, "callDataList value is null");
        }
        TraceLog.exitLog();
    }

    /**
     * keypad single call view button Action
     */
    private void onClickActionForKeypadCallOptions(View view) {
        int id = view.getId();
        if (id == R.id.relative_layout_end_call) {
            mCallViewHandler.actionEndCall();
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "actionEndCall");
        } else if (id == R.id.button_hold) {
            mCallViewHandler.actionHold();
        } else if (id == R.id.toggle_button_multi_call_swap_resume) {
            mCallViewHandler.actionMultiCallSwapResume();

        } else if (id == R.id.toggle_button_multi_call_join_call) {
            mCallViewHandler.actionMultiCallJoinCallArea();

        } else if (id == R.id.keypad_button_hold) {
            mCallViewHandler.actionUnHold();
        } else if (id == R.id.relative_layout_end_multi_call) {
            mCallViewHandler.actionMultiCallEnd();
        } else if (id == R.id.toggle_button_mute || id == R.id.relative_layout_toggle_button_mute) {
            mCallViewHandler.actionMute();
        } else if (id == R.id.toggle_button_transfer_to_phone || id == R.id.relative_layout_transfer_to_phone) {
            mCallViewHandler.actionTransferToPhone();
        } else {
            TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "unhandled button");
            sLogUtility.info(PhoneHmiLogIds.SINGLE_CALL_FRAGMENT_INVALID_VIEW, view.getId());
        }
    }

    /**
     * @brief Function used to check and update the mute status of active call.
     *
     */
    public void checkMuteStatus() {
        TraceLog.entryLog();
        mCallViewHandler.checkMuteStatus();
        TraceLog.exitLog();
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

    /**
     * @brief Class implements the Runnable interface for start.
     */
    private class TimerHandleKeypadOnStart implements Runnable {

        /**
         * @brief Over ride method to execute start handler task on time delay
         */
        @Override
        public void run() {
            TraceLog.entryLog();
            // CACDF-35445 - Call information's are not updated on screen after re-startup.
            // So need to update current call details on start itself.
            if (mCallDetailsPresenter != null) {
                List<CallData> callList = mCallDetailsPresenter.getCurrentCalls();
                if (callList != null && callList.size() > PhoneHmiConstants.DEFAULT_INDEX_ZERO
                        && mCallViewHandler != null) {
                    mCallViewHandler.setCallData(callList);
                }

                //Transfer button's state is not updated due to delay in creation.
                // So it is updated in onStart life cycle.
                if (mCallViewHandler != null && callList != null && !callList.isEmpty()) {
                    mCallViewHandler.checkAudioTransferStatus();
                    checkMuteStatus();
                    mCallViewHandler.checkHoldStatus();
                    keypadSingleCallAudioTransferStatusChanged();
                } else {
                    TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mCallViewHandler is null");
                    sLogUtility.warn(PhoneHmiLogIds
                            .KEYPADFRAGMENT_ONSTART_MCALLVIEWHANDLER_NULL);
                }
            } else {
                TraceLog.qLog(Log.WARN, PhoneHmiConstants.TAG, "mCallDetailsPresenter is null");
                sLogUtility.warn(PhoneHmiLogIds.KEYPADFRAGMENT_CALLDETAILSPRESENTER_NULL);
            }
            TraceLog.exitLog();
        }
    }
}