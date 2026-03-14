/**
 * @file      RadioDirectTuneFragment.java
 * @brief     This file contains the implementation of the Direct tuning fragment
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Janet Jose
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.RadioUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPlaybackControlPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioPlaybackControlPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.animations.ButtonBounceInterpolator;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.support.systemui.FullscreenSupport;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Timer;


/**
 * @brief Implementation for RadioDirectTuneFragment class.
 *        This class contains the implementations for DirectTuning fragment UI.
 */
public class RadioDirectTuneFragment extends DialogFragment implements
        IRadioPlaybackControlView,  View.OnClickListener, View.OnLongClickListener,
        View.OnTouchListener {

    /**
     * Constant to store key as band.
     */
    private static final String KEY_BAND = "BAND";

    /**
     * Constant to store key as frequency.
     */
    private static final String KEY_FREQUENCY = "Frequency";

    /**
     * Constant to store FM valid range.
     */
    private static final int FM_VALID_RANGE = 3;

    /**
     * Constant for Europe frequency
     */
    private static final int EUROPE_FREQUENCY_RANGE = 8750;

    /**
     * Static variable to store the size of arrow widget.
     */
    private static int sLeftRightArrowSize = 60;

    /**
     * Static variable to store instance of IServiceCallBack.
     */
    private static IServiceCallBack sServiceCallBack;

    /**
     * Member variable store sRegex to to split FM frequency for Europe region
     */
    private static String sRegex = "\\.";

    /**
     * Variable to store Af status value.
     */
    int mAfStatus = RadioConstants.ZERO_VALUE;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store context instance.
     */
    private Context mContext;

    /**
     * Variable to store Seek status.
     */
    private Boolean mSeekstatus = false;

    /**
     * Interface of radio playback presenter.
     */
    private IRadioPlaybackControlPresenter mRadioPlaybackControlPresenter;

    /**
     * Runnable object.
     */
    private Runnable mRunnable;

    /**
     * Store current band selected.
     */
    private int mCurrentBand;

    /**
     * Boolean to recognize click from keyboard.
     */
    private boolean mIsFirstTimeClick = false;

    /**
     * To identify the long press click view finger move across screen status.
     */
    private boolean mIsViewMove = false;

    /**
     * To identify the long click event for fast seek.
     */
    private boolean mIsLongClickFastSeek = false;

    /**
     * Boolean to recognize tuned station with RDS.
     */
    private int mCurrentFrequency = RadioConstants.INVALID_VALUE;

    /**
     * Boolean to check if valid frequency is set.
     */
    private boolean mIsValidFreqSet = false;

    /**
     * Boolean to check if audio state changed.
     */
    private boolean mIsPresetAdvancePressed = false;

    /**
     * To identify the long press.
     */
    private boolean mTouched = false;

    /**
     * Constant to store key as amplitude.
     */
    private double mAmplitude = 0.05;

    /**
     * Constant to store key as frequency.
     */
    private double mFrequency = 20;

    /**
     * Handler for fragment dismiss.
     */
    private Handler mHandler;

    /**
     * Member for keeping the instances of Timer for fast seek
     */
    private Timer mFastSeekTimer;

    /**
     * Layout to back button.
     */
    private LinearLayout mLinearBackButton;

    /**
     * EditText to edit field text.
     */
    private EditText mTextEntryField;

    /**
     * Image button to store left arrow.
     */
    private ImageButton mButtonLeftarrow;

    /**
     * Image button to store right arrow.
     */
    private ImageButton mButtonRightarrow;

    /**
     * Image button to store tune button.
     */
    private ImageButton mTuneConfirmationButton;

    /**
     *  button to store tune keypad button.
     */
    private Button mTuneConfirmationKeypadButton;

    /**
     * Button to store button one.
     */
    private Button mButtonOne;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Button to store button two.
     */
    private Button mButtonTwo;

    /**
     * Button to store button three.
     */
    private Button mButtonThree;

    /**
     * Button to store button four.
     */
    private Button mButtonFour;

    /**
     * Button to store button five.
     */
    private Button mButtonFive;

    /**
     * Button to store button six.
     */
    private Button mButtonSix;

    /**
     * Button to store button seven.
     */
    private Button mButtonSeven;

    /**
     * Button to store button eight.
     */
    private Button mButtonEight;

    /**
     * Image button to store button nine.
     */
    private Button mButtonNine;

    /**
     * Button to store button zero.
     */
    private Button mButtonZero;

    /**
     * To store backspace button image view.
     */
    private ImageView mButtonBackspace;

    /**
     * TextView to store tune text.
     */
    private TextView mTuneText;

    /**
     * Array to store fm all digits.
     */
    private View[] mFmKeypadAll;

    /**
     * Array to store am all digits.
     */
    private View[] mAmKeypadAll;

    /**
     * Variable for keep the object of Rect
     */
    private Rect mRect;

    /**
     * CountDownTimer instance for implementing long press on backspace button
     */
    private CountDownTimer mTimer = null;

    /**
     * Timer handler to keep a delay for starting delete in backspace press.
     */
    private Handler mTimerHandler = null;

    /**
     * Runnable task to delete in backspace press.
     */
    private Runnable mClearNumberRunnable;

    /**
     * ArrayList to store the disabled numbers.
     */
    private ArrayList<Integer> mDisabledNum;

    /**
     * Member variable for keeping the frequency
     */
    private int mSelectedFrequency;

    /**
     * Member Variable to keep instance of IServiceCallBack.
     */
    private IServiceCallBack mRadioPlaybackControlFragment;

    /**
     * Array to store ending digits of fm for LATAM and BRAZIL
     */
    private int[] mCenterFrequency = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
        MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE, MediaConstants.DIGIT_FOUR,
        MediaConstants.DIGIT_FIVE, MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
        MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };

    /**
     * Array to store ending digits of fm for NAFTA region.
     */
    private int[] mCenterFrequencyNafta = new int[]{MediaConstants.DIGIT_ONE,
        MediaConstants.DIGIT_THREE, MediaConstants.DIGIT_FIVE, MediaConstants.DIGIT_SEVEN,
        MediaConstants.DIGIT_NINE, };

    /**
     * Array to store ending digit of am.
     */
    private int [] mCenterFrequencyAm = new int[]{MediaConstants.DIGIT_ZERO, };

    /**
     * Member for keeping the instances of AmSettingInfo.
     */
    private AmSettingInfo mAmSettingInfo;

    /**
     * Member for keeping the instances of AmSettingInfo.
     */
    private FmSettingInfo mFmSettingInfo;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * ScreenResolution Instance
     */
    private ScreenResolution mScreenResolution;

    /**
     * Variable to store the market area.
     */
    private int mMarketArea;


    /**
     * @brief RadioDirectTuneFragment constructor.
     */
    public RadioDirectTuneFragment() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRadioPlaybackControlPresenter
                = new RadioPlaybackControlPresenterImpl(this);
        setStyle(STYLE_NO_FRAME, R.style.DialogTheme);
        setCancelable(false);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                RadioDirectTuneFragment.class.getSimpleName());
    }

    /**
     * @brief Method is used to notify current station.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {
        // Nothing to perform
    }

    /**
     * @brief Method is used to notify band change.
     * @param sourceStateInfo : object of SourceStateInfo class.
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
     // Nothing to perform
    }

    /**
     * @brief Method is used to notify tune complete.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        TraceLog.entryLog();
        loadFrequency(stationInfo);
        mIsValidFreqSet = true;
        mButtonBackspace.setEnabled(true);
        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            mLinearBackButton.setBackground(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.numpad_bt_bg));
        }
        if (!(MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext))) {
            mLinearBackButton.setBackground(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.common_image_selector));
        }
        if (mHandler != null) {
            mHandler.postDelayed(mRunnable, MediaConstants.TIME_OUT_ON_VALID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : Seek status success or cancelled.
     * @param stationInfo : Object of StationInfo.
     */
    @Override
    public void onSeekComplete(int result, StationInfo stationInfo) {
        TraceLog.entryLog();
        if (result == RadioConstants.SeekResult.SEEK_RESULT_CANCEL) {
            mSeekstatus = false;
            loadFrequency(stationInfo);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid result");
        }
        if (mHandler != null) {
            mHandler.postDelayed(mRunnable, MediaConstants.TIME_OUT_ON_VALID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify tune scan continue.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onTuneScanContinue(StationInfo stationInfo) {
        // Nothing to perform
    }

    /**
     * @brief Method to load radio program type and frequency.
     * @param stationInfo : Station information.
     */
    public void loadFrequency(StationInfo stationInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "mCurrentBand : " + mCurrentBand);
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_LINKING_LOAD_FREQUENCY,
                new Integer[]{MediaUtils.booleanToInt(stationInfo.isDabLink()),
                        MediaUtils.booleanToInt(stationInfo.isFmLink())});
        // Checking whether the same frequency updating again or not.
        if (mSelectedFrequency != stationInfo.getFrequency() && !stationInfo.isServiceLink()) {
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    // Updating selected frequency.
                    mSelectedFrequency = stationInfo.getFrequency();
                    String frequency = MediaConstants.EMPTY_STRING;
                    if (stationInfo.getBandMode() == Constants.SourceType.RADIO_FM) {
                        frequency = String.valueOf(RadioUtils.getFreqForStationInfo(stationInfo));
                        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_LOAD_FREQ_MARKET_AREA, mMarketArea);
                        if (mMarketArea == RadioConstants.Region.REGION_VENDOR_EUROPE) {
                            frequency = String.format(Locale.ENGLISH, MediaConstants.FM_FREQUENCY_DECIMAL_FORMATTER,
                                    Double.valueOf(frequency));
                            mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_LOAD_FREQ_AFTER_FORMAT,
                                    frequency);
                        }
                    } else if (stationInfo.getBandMode() == Constants.SourceType.RADIO_AM) {
                        frequency = String.valueOf(stationInfo.getFrequency());
                    } else {
                        mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                                "Invalid BandMode");
                    }
                    mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_LOAD_FREQ, frequency);
                    TraceLog.log(Log.INFO, TAG, "loadFrequency: " + frequency);
                    String finalFrequency = frequency;
                    mTextEntryField.setText(finalFrequency);
                }
            }, 30);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo");
        }
        TraceLog.exitLog();
    }

    /**

     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater : object of LayoutInflater.
     * @param  container : object of ViewGroup.
     * @param  savedInstanceState : object of Bundle.
     * @return View : return the View.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        getDialog().getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
        View view = inflater.inflate(R.layout.fragment_radio_direct_tune, container,
                false);
        mContext = view.getContext();
        mMarketArea = ServiceInterfaceManager.getInstance().getRadioHmiData().getMarketArea();
        uiInitialization(view);
        mFmKeypadAll = new View[]{mButtonZero, mButtonOne, mButtonTwo, mButtonThree, mButtonFour,
            mButtonFive, mButtonSix, mButtonSeven, mButtonEight, mButtonNine, };
        mAmKeypadAll = new View[]{mButtonOne, mButtonTwo, mButtonThree, mButtonFour, mButtonFive,
            mButtonSix, mButtonSeven, mButtonEight, mButtonNine, mButtonZero, };
        sServiceCallBack = new IServiceCallBack() {
            /**
             * @brief Station change listener.
             * @param stationInfo : Object of stationInfo.
             */
            @Override
            public void onStationChange(StationInfo stationInfo) {
                TraceLog.entryLog();
                String text = mTextEntryField.getText().toString();
                mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_SELECTED_INDEX,
                        mSelectedFrequency);
                TraceLog.log(Log.INFO, TAG, "mSelectedFrequency: " + mSelectedFrequency);
                TraceLog.log(Log.INFO, TAG, "updateFrequency: " + stationInfo.getFrequency());
                TraceLog.log(Log.INFO, TAG, "onStationChange mIsAudioStateChange : "
                        + mIsValidFreqSet);
                if (text.length() > MediaConstants.DIGIT_ZERO) {
                    mButtonBackspace.setAlpha((float) MediaConstants.ENABLE_ALPHA);
                } else{
                        mButtonBackspace.setAlpha((float) MediaConstants.DISABLE_ALPHA);
                }
                // Checking whether the same frequency updating again or not.
                if (mSelectedFrequency != stationInfo.getFrequency()) {
                    int currentSource = stationInfo.getBandMode();
                    mCurrentBand = currentSource;
                    TraceLog.log(Log.INFO, TAG, "mCurrentBand: " + mCurrentBand);
                    if (mRadioPlaybackControlPresenter.getSeekProgress()) {
                        mCurrentFrequency = stationInfo.getFrequency();
                        // Fetch Radio Fm text from external apk
                        mSeekstatus = true;
                        loadFrequency(stationInfo);
                    } else if (mSeekstatus) {
                        mSeekstatus = false;
                        loadFrequency(stationInfo);
                    } else {
                        mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT);
                    }
                } else if (mIsValidFreqSet) {
                    if (mHandler != null) {
                        mHandler.postDelayed(mRunnable, MediaConstants.TIME_OUT_ON_VALID);
                    }
                } else {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid frequency ");
                }
                TraceLog.exitLog();
            }

            /**
             * @brief Method to get the listener of preset button pressed.
             * @param index : Highlight index of preset.
             */
            @Override
            public void onPresetButtonPressed(int index) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "onPresetButtonPressed presetIndex: " + index);
                if (isAdded()) {
                    mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_PRESET_BTN_PRESS,
                            index);
                    mIsPresetAdvancePressed = true;
                    mHandler.removeCallbacksAndMessages(null);
                    dismissDialog();
                } else {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "This is not radio direct tune screen");
                }
                TraceLog.exitLog();
            }

            /**
             * @brief Method is used to notify band change.
             * @param sourceStateInfo : object of SourceStateInfo class.
             */
            @Override
            public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "DT band : " + sourceStateInfo.getSourceType());
                mCurrentBand = sourceStateInfo.getSourceType();
                updateView();
                TraceLog.exitLog();
            }
        };
        mAmSettingInfo = mRadioPlaybackControlPresenter.getAmSettingInfo();
        mFmSettingInfo = mRadioPlaybackControlPresenter.getFmSettingInfo();
        TraceLog.log(Log.INFO, MediaConstants.TAG, "mAmSettingInfo " + mAmSettingInfo.toString());
        TraceLog.log(Log.INFO, MediaConstants.TAG, "mFmSettingInfo " + mFmSettingInfo.toString());
        return view;
    }

    /**
     * @brief onResume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        int mScreenSize = mScreenResolution.getScreenSize();
        if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            handleSystemUiVisibility();
        }
        mFragmentLog.logOnResume();
        mHandler = new Handler();
        // Initialising audio manager to play rejection tone in disabled buttons.
        mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        // Assigning current selected fragment as direct tune fragment
        mRadioPlaybackControlPresenter.setCurrentFragment(MediaConstants.FragmentsTag.DIRECT_TUNE_FRAGMENT);
        mRunnable = this::dismissDialog;
        mHandler.postDelayed(mRunnable, MediaConstants.POP_UP_TIME_OUT);
        TraceLog.exitLog();
    }

    /**
     * @brief This method get called when the dialog dismissed.
     * @param dialog : Object of dialog interface.
     */
    @Override
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);
        if (mRadioPlaybackControlFragment != null) {
            mRadioPlaybackControlFragment.onClose();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mRadioPlaybackControlFragment");
        }
        mRadioPlaybackControlPresenter.setCancelSeek(false);
        // Assigning current selected fragment as playing fragment
        mRadioPlaybackControlPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
        // Do reset timeout here
        if (mHandler != null) {
            mHandler.removeCallbacksAndMessages(null);
        }
        mIsValidFreqSet = false;
    }

    /**
     * @brief onPause.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        dismissDialog();
        // Do reset timeout here
        if (mHandler != null) {
            mHandler.removeCallbacksAndMessages(null);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        super.onDetach();
        sServiceCallBack = null;
    }

    /**
     * @brief Initialize components.
     * @param view : Object of view.
     */
    private void uiInitialization(View view) {
        TraceLog.entryLog();
        // Getting reference for components in direct tune view.
        mButtonBackspace = view.findViewById(R.id.button_backspace);
        mLinearBackButton = view.findViewById(R.id.linear_layout_backspace);
        mLinearBackButton.setOnLongClickListener(this);
        mLinearBackButton.setOnClickListener(this);
        TextView textTypeNumber = view.findViewById(R.id.text_type_number);
        ImageButton buttonClose = view.findViewById(R.id.button_close);
        buttonClose.setOnClickListener(this);
        textTypeNumber.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_textview_frequency_number));
        mButtonZero = view.findViewById(R.id.button_zero);
        mButtonNine = view.findViewById(R.id.button_nine);
        mButtonEight = view.findViewById(R.id.button_eight);
        mButtonSeven = view.findViewById(R.id.button_seven);
        mButtonSix = view.findViewById(R.id.button_six);
        mButtonFive = view.findViewById(R.id.button_five);
        mButtonFour = view.findViewById(R.id.button_four);
        mButtonThree = view.findViewById(R.id.button_three);
        mButtonTwo = view.findViewById(R.id.button_two);
        mButtonOne = view.findViewById(R.id.button_one);
        mTuneText = view.findViewById(R.id.fm_keyboard_tune_text);
        mTuneConfirmationButton = view.findViewById(R.id.button_tune);
        int screenSize = mScreenResolution.getScreenSize();
        if (screenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                || screenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mTuneConfirmationKeypadButton = view.findViewById(R.id.keypad_button_tune);
            mTuneConfirmationKeypadButton.setEnabled(true);
            mTuneConfirmationKeypadButton.setClickable(true);
            mTuneConfirmationKeypadButton.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.radio_amfm_textview_text_tune));
            mTuneConfirmationKeypadButton.setBackground(MediaUtils.getImageResource(
                    mContext, hmi.common.resources.R.drawable.numpad_bt_bg));
            mTuneConfirmationKeypadButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {

                    int viewId = v.getId();
                    String stationFreq = mTextEntryField.getText().toString();
                    if (viewId == R.id.keypad_button_tune) {
                        handleTuneButton(stationFreq);
                    }

                }
            });

        }

        mButtonRightarrow = view.findViewById(R.id.button_right_arrow);
        mButtonLeftarrow = view.findViewById(R.id.button_left_arrow);
        mTextEntryField = view.findViewById(R.id.edit_frequency);

        // Setting text for components in direct tune view.
        mTuneText.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_textview_text_tune));
        mButtonOne.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_one));
        mButtonTwo.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_two));
        mButtonThree.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_three));
        mButtonFour.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_four));
        mButtonFive.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_five));
        mButtonSix.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_six));
        mButtonSeven.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_seven));
        mButtonEight.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_eight));
        mButtonNine.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_nine));
        mButtonZero.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_zero));

        // Setting tags for buttons for intelligent speller.
        mButtonOne.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_one));
        mButtonTwo.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_two));
        mButtonThree.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_three));
        mButtonFour.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_four));
        mButtonFive.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_five));
        mButtonSix.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_six));
        mButtonSeven.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_seven));
        mButtonEight.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_eight));
        mButtonNine.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_nine));
        mButtonZero.setTag(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.radio_amfm_button_text_zero));

        // Setting listeners for components in the direct tune view.
        mButtonZero.setOnClickListener(RadioDirectTuneFragment.this);
        mButtonNine.setOnClickListener(RadioDirectTuneFragment.this);
        mButtonEight.setOnClickListener(RadioDirectTuneFragment.this);
        mButtonSeven.setOnClickListener(RadioDirectTuneFragment.this);
        mButtonSix.setOnClickListener(RadioDirectTuneFragment.this);
        mButtonFive.setOnClickListener(RadioDirectTuneFragment.this);
        mButtonFour.setOnClickListener(RadioDirectTuneFragment.this);
        mButtonThree.setOnClickListener(RadioDirectTuneFragment.this);
        mButtonTwo.setOnClickListener(RadioDirectTuneFragment.this);
        mButtonOne.setOnClickListener(RadioDirectTuneFragment.this);
        mTuneConfirmationButton.setOnClickListener(RadioDirectTuneFragment.this);
        mButtonRightarrow.setOnLongClickListener(RadioDirectTuneFragment.this);
        mButtonRightarrow.setOnClickListener(RadioDirectTuneFragment.this);
        mButtonRightarrow.setOnTouchListener(RadioDirectTuneFragment.this);
        mButtonLeftarrow.setOnLongClickListener(RadioDirectTuneFragment.this);
        mButtonLeftarrow.setOnClickListener(RadioDirectTuneFragment.this);
        mButtonLeftarrow.setOnTouchListener(RadioDirectTuneFragment.this);
        mTextEntryField.setShowSoftInputOnFocus(false);
        mTextEntryField.setLongClickable(false);
        mButtonRightarrow.setSoundEffectsEnabled(false);
        mButtonLeftarrow.setSoundEffectsEnabled(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Initial view of direct tune.
     */
    public void updateView() {
        TraceLog.entryLog();
        if (mCurrentBand == Constants.SourceType.RADIO_FM) {
            if (mFmSettingInfo != null
                    && mFmSettingInfo.getLowerFrequency() == RadioConstants.FM_LOWER_FREQUENCY_BRAZIL
                    && mFmSettingInfo.getUpperFrequency() == RadioConstants.FM_UPPER_FREQUENCY_BRAZIL) {
                int[] numbers = new int[]{MediaConstants.DIGIT_ONE, MediaConstants.DIGIT_SEVEN,
                    MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
                int[] disabledNum = new int[]{MediaConstants.DIGIT_TWO,
                    MediaConstants.DIGIT_THREE, MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                    MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_ZERO};
                disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
                enableNumbersInKeyBoard(mFmKeypadAll, numbers);
            } else if (mFmSettingInfo != null
                    && mFmSettingInfo.getLowerFrequency() == RadioConstants.FM_LOWER_FREQUENCY_JAPAN
                    && mFmSettingInfo.getUpperFrequency() == RadioConstants.FM_UPPER_FREQUENCY_JAPAN) {
                int[] numbers = new int[]{MediaConstants.DIGIT_SEVEN,
                    MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
                int[] disabledNum = new int[]{MediaConstants.DIGIT_ONE, MediaConstants.DIGIT_TWO,
                    MediaConstants.DIGIT_THREE, MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                    MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_ZERO, };
                disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
                enableNumbersInKeyBoard(mFmKeypadAll, numbers);
            } else {
                int[] numbers = new int[]{MediaConstants.DIGIT_ONE,
                    MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
                int[] disabledNum = new int[]{MediaConstants.DIGIT_TWO,
                    MediaConstants.DIGIT_THREE, MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                    MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN, MediaConstants.DIGIT_ZERO};
                disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
                enableNumbersInKeyBoard(mFmKeypadAll, numbers);
            }
        } else if (mCurrentBand == Constants.SourceType.RADIO_AM) {
            int[] numbers = new int[]{MediaConstants.DIGIT_ONE, MediaConstants.DIGIT_FIVE,
                MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
            int[] disabledNum = new int[]{MediaConstants.DIGIT_TWO,
                MediaConstants.DIGIT_THREE, MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_ZERO};
            disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mAmKeypadAll, numbers);
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "current band not valid");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to disable the numbers in the keypad.
     * @param keypad : view of all the buttons in the keyboard.
     * @param disablednumbers : array containing disable number list.
     */
    private void disableNumbersInKeyBoard(View[] keypad, int[] disablednumbers) {
        TraceLog.entryLog();
        mDisabledNum = new ArrayList<>();
        // Storing disabled numbers to an arraylist to handle it in onClick.
        for (int disable : disablednumbers) {
            mDisabledNum.add(disable);
        }
        for (int disableId : disablednumbers) {
            for (View button : keypad) {
                int buttondid = Integer.parseInt(button.getTag().toString());
                if (disableId == buttondid) {
                    Button disabledBtn = (Button) button;
                    disabledBtn.setEnabled(true);
                    disabledBtn.setSoundEffectsEnabled(false);
                    disabledBtn.setBackground(MediaUtils.getImageResource(
                            mContext, hmi.common.resources.R.drawable.numpad_bt_bg_disabled));
                    disabledBtn.setTextColor(MediaUtils.getColorResource(
                            mContext, hmi.common.resources.R.color.color_numpad_bt_disabled_fg_text_color_1));
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Called immediately after onCreateView.
     * @param view : object of LayoutInflater.
     * @param savedInstanceState : object of Bundle.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();

        TraceLog.log(Log.INFO, TAG, "Opening Class :"
                + this.getClass().getSimpleName());
        super.onViewCreated(view, savedInstanceState);
        if (isFullScreen() && getDialog() != null && getDialog().getWindow() != null) {
            getDialog().getWindow().setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }

        super.onViewCreated(view, savedInstanceState);
        // Fetch Radio Fm text from external apk
        mCurrentBand = getArguments().getInt(KEY_BAND);
        // Get the station value from being played from radio main screen
        String prevFrequency = getArguments().getString(KEY_FREQUENCY);
        if (ServiceInterfaceManager.getInstance().getRadioHmiData().getMarketArea()
                == RadioConstants.Region.REGION_VENDOR_EUROPE && mCurrentBand == Constants.SourceType.RADIO_FM) {
            if (prevFrequency != null) {
                prevFrequency = String.format(Locale.ENGLISH, MediaConstants.FM_FREQUENCY_DECIMAL_FORMATTER,
                        Double.valueOf(prevFrequency));
            }
        }
        mTextEntryField.setText(prevFrequency);
        // Updating selected frequency.
        mSelectedFrequency = mRadioPlaybackControlPresenter.getRadioStationInfo().getFrequency();
        mTuneText.setTextColor(MediaUtils.getColorResource(
                mContext, hmi.common.resources.R.color.color_text_input_fg_text_color_1));
        updateView();
        validateTunerButtons(mTextEntryField.getText().toString().trim());
        // Set cursor to the end of text
        mTextEntryField.setSelection(mTextEntryField.getText().length());
        mTextEntryField.setOnTouchListener(this::onDirectTuneIndicatorTouch);
        mTextEntryField.addTextChangedListener(new TextWatcher() {

            /**
             * @brief This method is called to notify you that, within s, the count characters
             *        beginning at start have just replaced old text that had length before.
             * @param text : charsequence.
             * @param start : length at the start.
             * @param before : length before value.
             * @param count : count value.
             */
            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "onTextChanged count : " + count);
                TraceLog.log(Log.INFO, TAG, "onTextChanged mIsAudioStateChange : "
                        + mIsPresetAdvancePressed);
                mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_TEXT_CHANGE_COUNT, count);
                mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_AUDIO_STATE, mIsPresetAdvancePressed);
                String enteredFrequency = mTextEntryField.getText().toString().trim();
                if (!enteredFrequency.isEmpty()) {
                    if (mCurrentBand == Constants.SourceType.RADIO_FM) {
                        enteredFrequency = enteredFrequency.replace(MediaConstants.CHAR_DOT,
                                MediaConstants.EMPTY_STRING);
                    }
                }
                // Continuous updates from Radio FW for station with RDS is blocked here.
                // Only on step , currentStationChange needs to be triggered.
                if (mHandler != null) {
                    if (count != MediaConstants.CONST_ZERO && !mIsPresetAdvancePressed
                            && (!isValidFrequency(Integer.valueOf(enteredFrequency))
                            || mRadioPlaybackControlPresenter.getFastSeekProgressStatus()
                            || mRadioPlaybackControlPresenter.getSeekProgress())) {
                        mHandler.removeCallbacksAndMessages(null);
                    } else if (mIsPresetAdvancePressed) {
                        mHandler.postDelayed(mRunnable, MediaConstants.TIME_OUT_ON_VALID);
                        mIsPresetAdvancePressed = false;
                        updateView();
                    } else {
                        mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "Text view is empty");
                    }
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "Handler is null");
                }

                validateTunerButtons(mTextEntryField.getText().toString().trim());
                mTextEntryField.setSelection(mTextEntryField.getText().length());
            }

            /**
             * @brief This method is called to notify that, within s,the count characters beginning
             *        at start are about to be replaced by new text with length after.
             * @param text : charsequence.
             * @param start : length at the start.
             * @param count : count value.
             * @param after : length after text change.
             */
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count,
                                          int after) {
                TraceLog.log(Log.INFO, TAG, "beforeTextChanged");
            }

            /**
             * @brief This method is called to notify you that, somewhere within s,
             *        the text has been changed.
             * @param text : charsequence.
             */
            @Override
            public void afterTextChanged(Editable text) {
                TraceLog.log(Log.INFO, TAG, "afterTextChanged");
                if (mIsValidFreqSet) {
                    if (mCurrentBand == Constants.SourceType.RADIO_FM) {
                        String textDisplayed = mTextEntryField.getText().toString();
                        if (!textDisplayed.isEmpty()) {
                            double textDouble = Double.parseDouble(textDisplayed);
                            int frequencyTuned;
                            frequencyTuned = (int) (textDouble * MediaConstants.ROUND_VALUE);
                            highlightStation(frequencyTuned);
                        }
                        // Set this boolean as true for shifting the mixed preset bank.
                        mRadioPlaybackControlPresenter.setEnablePresetBank(true);
                    } else if (mCurrentBand == Constants.SourceType.RADIO_AM) {
                        String textDisplayed = mTextEntryField.getText().toString();
                        Log.d(TAG, "afterTextChanged: " + textDisplayed);
                        if (!textDisplayed.isEmpty()) {
                            int frequencyTuned = Integer.parseInt(textDisplayed);
                            highlightStation(frequencyTuned);
                        }
                        // Set this boolean as true for shifting the mixed preset bank.
                        mRadioPlaybackControlPresenter.setEnablePresetBank(true);
                    } else {
                        mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                                "band not valid");
                    }
                    mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_AFTR_TXT_CHNGD, mCurrentBand);
                }
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Handles the touch of the direct tune fragment.
     * @param view : View of the direct tune fragment.
     * @param event : Motion event.
     * @return boolean : Status of the motion action.
     */
    public boolean onDirectTuneIndicatorTouch(View view, MotionEvent event) {
        TraceLog.entryLog();
        // Disabled the parent touch of direct tune fragment.
        view.getParent().requestDisallowInterceptTouchEvent(true);
        TraceLog.exitLog();
        return true;
    }


    /**
     * @brief Overridden function called when activity is becoming visible to the user.
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        super.onStart();
        int mScreenSize = mScreenResolution.getScreenSize();
        mFragmentLog.logOnStart();
        if (isFullScreen()) {
            Dialog dialog = getDialog();
            if (dialog != null && dialog.getWindow() != null) {
                int width = ViewGroup.LayoutParams.MATCH_PARENT;
                int height = ViewGroup.LayoutParams.MATCH_PARENT;
                dialog.getWindow().setLayout(width, height);
            }
        }
        if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            handleSystemUiVisibility();
        } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            Dialog dialog = getDialog();
            if (dialog != null) {
                int width = ViewGroup.LayoutParams.MATCH_PARENT;
                int height = ViewGroup.LayoutParams.MATCH_PARENT;
                dialog.getWindow().setLayout(width, height);
                WindowManager.LayoutParams p = getDialog().getWindow().getAttributes();
                p.x = R.dimen.layout_parameter_x;
                p.y = R.dimen.layout_parameter_y;
                getDialog().getWindow().setAttributes(p);
                setCancelable(false);
            }
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "mScreenSize not valid");
        }
        TraceLog.exitLog();
    }

    /**
     * This method is used to check whether keyboard should display in full screen or not.
     * @return boolean : Returns true if fullscreen is required or else false.
     */
    protected boolean isFullScreen() {
        TraceLog.entryLog();
        //Fullscreen condition check will be done when needed.
        TraceLog.exitLog();
        return true;
    }

    /**
     * @brief Over-ride method to create dialog container.
     * @param savedInstanceState : Contains the data that most recently supplied in
     *                             onSaveInstanceState(Bundle)
     * @return Dialog            : Returns dialog instance.
     */
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        TraceLog.entryLog();
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        mScreenResolution = ScreenResolution.getInstance(mContext);
        int mScreenSize = mScreenResolution.getScreenSize();
        if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            handleSystemUiVisibility();
            setCancelable(true);
        }
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        TraceLog.exitLog();
        return dialog;
    }

    /**
     * @brief This method will be invoked when the dialog is dismissed.
     */
    @Override
    public void dismiss() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        super.dismissAllowingStateLoss();
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        TraceLog.entryLog();
        // Checking whether the current fragment is visible or not.
        if (mRadioPlaybackControlPresenter.getCurrentFragment() == MediaConstants
                .FragmentsTag.DIRECT_TUNE_FRAGMENT && mTuneConfirmationButton.isEnabled()) {
            // Event of browse enter key press.
            TraceLog.log(Log.INFO, TAG, "Tune knob browse enter action in direct tune");
            String stationFreq = mTextEntryField.getText().toString();
            // Tune the station.
            if (!stationFreq.isEmpty()) {
                if (mCurrentBand == Constants.SourceType.RADIO_FM) {
                    stationFreq = stationFreq.replace(MediaConstants.CHAR_DOT, MediaConstants.EMPTY_STRING);
                }
                if (isValidFrequency(Integer.parseInt(stationFreq))) {
                    onClickTune();
                } else {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                }
            } else {
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
        } else {
            // Event of browse enter key press.
            mLogUtility.warn(MediaHmiLogIds.RADIO_BROWSE_SCAN_FRAGMENT_BROWSE_KNOB_EVENT_ENTER_KEY_PRESS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_TUNE_KNOB_RIGHT, stepSize);
        // Checking whether the current fragment is visible or not.
        if (mRadioPlaybackControlPresenter.getCurrentFragment() == MediaConstants
                .FragmentsTag.DIRECT_TUNE_FRAGMENT && mButtonRightarrow.isEnabled()
                && (mRadioPlaybackControlPresenter.getActiveButtonAction()
                != RadioConstants.ActiveButtonAction.TOUCH_FAST_SEEK)) {
            mHandler.removeCallbacksAndMessages(null);
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action in direct tune");
            String stationFreq = mTextEntryField.getText().toString();
            // Tune the station.
            if (!stationFreq.isEmpty()) {
                if (mCurrentBand == Constants.SourceType.RADIO_FM) {
                    stationFreq = stationFreq.replace(MediaConstants.CHAR_DOT, MediaConstants.EMPTY_STRING);
                }
                if (isValidFrequency(Integer.parseInt(stationFreq))) {
                    // Change the station up.
                    onRightArrowPress(stepSize);
                }
            }
        } else {
            // Event of scroll right.
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Tune knob scroll right action not required");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_TUNE_KNOB_LEFT, stepSize);
        // Checking whether the current fragment is visible or not.
        if (mRadioPlaybackControlPresenter.getCurrentFragment() == MediaConstants
                .FragmentsTag.DIRECT_TUNE_FRAGMENT && mButtonLeftarrow.isEnabled()
                && (mRadioPlaybackControlPresenter.getActiveButtonAction()
                != RadioConstants.ActiveButtonAction.TOUCH_FAST_SEEK)) {
            mHandler.removeCallbacksAndMessages(null);
            // Event of scroll left.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action in direct tune");
            String stationFreq = mTextEntryField.getText().toString();
            // Tune the station.
            if (!stationFreq.isEmpty()) {
                if (mCurrentBand == Constants.SourceType.RADIO_FM) {
                    stationFreq = stationFreq.replace(MediaConstants.CHAR_DOT, MediaConstants.EMPTY_STRING);
                }
                if (isValidFrequency(Integer.parseInt(stationFreq))) {
                    // Change the station down.
                    onLeftArrowPress(stepSize);
                }
            }
        } else {
            // Event of scroll left.
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Tune knob scroll left action not required");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for keypad numbers button press.
     * @param view : view.
     */
    public void onClickKeyboard(View view) {
        TraceLog.entryLog();
        Button button = (Button) view;
        if (!mIsFirstTimeClick) {
            mIsFirstTimeClick = true;
            mTextEntryField.getText().clear();
        }
        String text = mTextEntryField.getText().toString();
        text += button.getText().toString();
        keyBoardValidator(text);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to erase numbers on back button press.
     */
    public void onClickErase() {
        TraceLog.entryLog();
        String text = mTextEntryField.getText().toString();
        // Continuous updates from Radio FW for station with RDS is blocked here.
        // Only on step , currentStationChange needs to be triggered.
        if (!text.isEmpty()) {
            if (text.length() == MediaConstants.DIGIT_ONE) {
                mButtonBackspace.setAlpha((float) MediaConstants.DISABLE_ALPHA);
                if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                    mLinearBackButton.setBackground(MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.numpad_bt_bg_disabled));
                } else {
                    mLinearBackButton.setBackground(null);
                }
            }
            mButtonBackspace.setSoundEffectsEnabled(false);
            mLinearBackButton.setSoundEffectsEnabled(false);
            if (mTimer == null) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
            }
            text = text.replace(MediaConstants.CHAR_DOT, MediaConstants.EMPTY_STRING);
            text = text.substring(MediaConstants.CONST_ZERO, text.length() - MediaConstants.CONST_ONE);
            mIsFirstTimeClick = true;
            keyBoardValidator(text);
        } else {
            mButtonBackspace.setSoundEffectsEnabled(false);
            mLinearBackButton.setSoundEffectsEnabled(false);
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            //If textfield is empty then confirmation tone is played
            if (mTimer != null) {
                mTimer.cancel();
                mTimer = null;
                if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                    mLinearBackButton.setBackground(MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.numpad_bt_bg_disabled));
                }
                if (!(MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext))) {
                    mLinearBackButton.setBackground(MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.common_image_selector));
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for close button press.
     */
    public void onClickClose() {
        TraceLog.entryLog();
        mRadioPlaybackControlPresenter.setLowestIndexPreset(true);
        if (mHandler != null) {
            mHandler.removeCallbacksAndMessages(null);
        }
        dismissDialog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method for tune confirmation button press.
     */
    public void onClickTune() {
        TraceLog.entryLog();
        killTimer();
        unMuteAudio();
        mTuneConfirmationButton.setSoundEffectsEnabled(true);
        if (mTuneConfirmationKeypadButton != null) {
            mTuneConfirmationKeypadButton.setSoundEffectsEnabled(true);
        }
        if (mCurrentBand == Constants.SourceType.RADIO_FM) {
            String textDisplayed = mTextEntryField.getText().toString();
            double textDouble = Double.parseDouble(textDisplayed);
            int frequencyTuned;
            frequencyTuned = (int) (textDouble * MediaConstants.ROUND_VALUE);
            highlightStation(frequencyTuned);
            mRadioPlaybackControlPresenter.setTouchedPresetItemPosition(MediaConstants.INVALID_POSITION);
        } else if (mCurrentBand == Constants.SourceType.RADIO_AM) {
            String textDisplayed = mTextEntryField.getText().toString();
            int frequencyTuned = Integer.parseInt(textDisplayed);
            highlightStation(frequencyTuned);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Current band not defined");
        }
        if (mHandler != null) {
            mHandler.removeCallbacksAndMessages(null);
        }
        // Set this boolean as true for shifting the mixed preset bank.
        mRadioPlaybackControlPresenter.setEnablePresetBank(true);
        if (mTuneConfirmationButton.isPressed()) {
            animateButton();
        } else {
            dismissDialog();
        }
        mIsValidFreqSet = false;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to animate tune confirmation button press.
     */
    public void animateButton() {
        TraceLog.entryLog();
        // Load the animation
        final Animation myAnim = AnimationUtils.loadAnimation(mContext, R.anim.bounce_interpolator);
        // Use custom animation interpolator to achieve the bounce effect
        ButtonBounceInterpolator interpolator = new ButtonBounceInterpolator(mAmplitude, mFrequency);
        mTuneConfirmationButton.startAnimation(myAnim);
        myAnim.setInterpolator(interpolator);
        myAnim.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationStart(Animation arg0) {
                // Nothing to perform
            }

            @Override
            public void onAnimationRepeat(Animation arg0) {
                // Nothing to perform
            }

            @Override
            public void onAnimationEnd(Animation arg0) {
                dismissDialog();
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method to highlight preset list item in browse scan.
     * @param currentStationFrequency : current station frequency.
     */
    private void highlightStation(int currentStationFrequency) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HIGHLIGHTED_STATION, currentStationFrequency);
        List<PresetInfo> mPresetInfoArrayList;
        mPresetInfoArrayList = mRadioPlaybackControlPresenter.getPresetList();
        if (mPresetInfoArrayList != null) {
            PresetInfo presetInfo = mPresetInfoArrayList.stream()
                    .filter(item -> currentStationFrequency == item.getFrequency())
                    .findFirst().orElse(null);
            if (presetInfo != null) {
                int currentStationIndex = mPresetInfoArrayList.indexOf(presetInfo);
                mRadioPlaybackControlPresenter.setTouchedPresetItemPosition(currentStationIndex);
                mRadioPlaybackControlPresenter.setHighlightedIndex(currentStationIndex);
            } else {
                mRadioPlaybackControlPresenter.setHighlightedIndex(MediaConstants.ITEM_INVALID);
                mRadioPlaybackControlPresenter.setTouchedPresetItemPosition(MediaConstants.ITEM_INVALID);
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "presetInfo");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mPresetInfoArrayList");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief     Method for left arrow button press.
     * @param     stepSize : Rotated step size of tune knob.
     * @exception NumberFormatException : handled number format exception.
     */
    public void onLeftArrowPress(int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_ON_LEFT_ARROW_PRESS_PARAMS, stepSize);
        mButtonLeftarrow.setSoundEffectsEnabled(true);
        if (mAudioManager != null) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
        }
        String textDisplayed = mTextEntryField.getText().toString();
        // Only on step , we need to trigger the currentStationChange,
        // otherswise  continuous updates from Radio FW for station with RDS
        // will block the user functionaties.
        try {
            int tunedFrequency = MediaConstants.CONST_ZERO;
            if (mCurrentBand == Constants.SourceType.RADIO_FM) {
                double textDouble = Double.parseDouble(textDisplayed);
                tunedFrequency = (int) (textDouble * MediaConstants.ROUND_VALUE);
            } else if (mCurrentBand == Constants.SourceType.RADIO_AM) {
                tunedFrequency = Integer.parseInt(textDisplayed);
            } else {
                mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                        "Invalid tumedFrequency");
            }
            mRadioPlaybackControlPresenter.requestRadioMuteState();
            mRadioPlaybackControlPresenter.step(RadioConstants.Direction.DIRECTION_DOWN,
                    RadioConstants.SeekMode.SEEK_MODE_NORMAL, tunedFrequency, stepSize);
            mRadioPlaybackControlPresenter.setLowestIndexPreset(true);
            mIsValidFreqSet = true;
        } catch (NumberFormatException ex) {
            TraceLog.exceptionLog("onLeftArrowPress: ", ex);
            mLogUtility.warn(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_ON_LEFT_ARROW_PRESS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief     Method for right arrow button press.
     * @param     stepSize : Rotated step size of tune knob.
     * @exception NumberFormatException : handled number format exception.
     */
    public void onRightArrowPress(int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_ON_RIGHT_ARROW_PRESS_PARAMS, stepSize);
        // Only on step , we need to trigger the currentStationChange,
        // otherswise  continuous updates from Radio FW for station with RDS
        // will block the user functionaties.
        String textDisplayed = mTextEntryField.getText().toString();
        mButtonRightarrow.setSoundEffectsEnabled(true);
        if (mAudioManager != null) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
        }
        try {
            int tunedFrequency = MediaConstants.CONST_ZERO;
            if (mCurrentBand == Constants.SourceType.RADIO_FM) {
                double textDouble = Double.parseDouble(textDisplayed);
                tunedFrequency = (int) (textDouble * MediaConstants.ROUND_VALUE);
            } else if (mCurrentBand == Constants.SourceType.RADIO_AM) {
                tunedFrequency = Integer.parseInt(textDisplayed);
            } else {
                mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                        "tunedFrequency not valid");
            }
            mRadioPlaybackControlPresenter.requestRadioMuteState();
            mRadioPlaybackControlPresenter.step(RadioConstants.Direction.DIRECTION_UP,
                    RadioConstants.SeekMode.SEEK_MODE_NORMAL, tunedFrequency, stepSize);
            mIsValidFreqSet = true;
            mRadioPlaybackControlPresenter.setLowestIndexPreset(true);
        } catch (NumberFormatException ex) {
            TraceLog.exceptionLog("onRightArrowPress: ", ex);
            mLogUtility.warn(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_ON_RIGHT_ARROW_PRESS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Setting long click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public boolean onLongClick(View view) {
        TraceLog.entryLog();
        if (view.getId() == R.id.linear_layout_backspace) {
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
            mTimerHandler.postDelayed(mClearNumberRunnable, MediaConstants.KEYPAD_TIMER_DELAY);
        } else {
            if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                mRadioPlaybackControlPresenter.showKeySenseEntertainmentMutePopup();
            } else {
                String stationFreq = mTextEntryField.getText().toString();
                if (!stationFreq.isEmpty()) {
                    if (mCurrentBand == Constants.SourceType.RADIO_FM) {
                        stationFreq = stationFreq.replace(MediaConstants.CHAR_DOT, MediaConstants.EMPTY_STRING);
                    }
                    if (isValidFrequency(Integer.parseInt(stationFreq))) {
                        mTouched = true;
                        mRadioPlaybackControlPresenter.setFastSeekScrollStatus(mTouched);
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "Direct tune fast seek ");
                        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FAST_SEEK);
                        if (mRadioPlaybackControlPresenter.getActiveButtonAction()
                                == RadioConstants.ActiveButtonAction.SWC_FAST_SEEK) {
                            mRadioPlaybackControlPresenter.stopTuneScan();
                        } else if (mRadioPlaybackControlPresenter.getActiveButtonAction()
                                == RadioConstants.ActiveButtonAction.SWC_SEEK) {
                            mRadioPlaybackControlPresenter.cancelSeek();
                        } else {
                            TraceLog.log(Log.INFO, MediaConstants.TAG, "No active button action");
                        }
                        onRadioFastSeekPressed(view);
                    } else {
                        mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                    }
                } else {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                }
            }

        }
        TraceLog.exitLog();
        return false;
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        boolean isDisabled = false;
        String stationFreq = mTextEntryField.getText().toString();
        if (viewId == R.id.button_close) {
            onClickClose();
        } else if (viewId == R.id.button_one
                || viewId == R.id.button_two
                || viewId == R.id.button_three
                || viewId == R.id.button_four
                || viewId == R.id.button_five
                || viewId == R.id.button_six
                || viewId == R.id.button_seven
                || viewId == R.id.button_eight
                || viewId == R.id.button_nine
                || viewId == R.id.button_zero) {
            for (int number : mDisabledNum) {
                int buttondId = Integer.parseInt(view.getTag().toString());
                if (buttondId == number) {
                    isDisabled = true;
                    break;
                }
            }
            if (!mButtonBackspace.isEnabled()) {
                mButtonBackspace.setEnabled(true);
                mLinearBackButton.setEnabled(true);
                mLinearBackButton.setClickable(true);
            }
            if (!isDisabled) {
                if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                    mRadioPlaybackControlPresenter.showKeySenseEntertainmentMutePopup();
                } else {
                    mButtonBackspace.setAlpha((float) MediaConstants.ENABLE_ALPHA);
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                    if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                        mLinearBackButton.setBackground(MediaUtils.getImageResource(mContext,
                                hmi.common.resources.R.drawable.numpad_bt_bg));
                    }
                    if (!(MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext))) {
                        mLinearBackButton.setBackground(MediaUtils.getImageResource(mContext,
                                hmi.common.resources.R.drawable.common_image_selector));
                    }
                    onClickKeyboard(view);
                }
            } else {
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
        } else if (viewId == R.id.button_tune) {
            handleTuneButton(stationFreq);
        } else if (viewId == R.id.button_left_arrow) {
            if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                mRadioPlaybackControlPresenter.showKeySenseEntertainmentMutePopup();
            } else {
                mHandler.removeCallbacksAndMessages(null);
                if (!stationFreq.isEmpty()) {
                    if (mCurrentBand == Constants.SourceType.RADIO_FM) {
                        stationFreq = stationFreq.replace(MediaConstants.CHAR_DOT, MediaConstants.EMPTY_STRING);
                    }
                    if (mIsLongClickFastSeek || mRadioPlaybackControlPresenter.getFastSeekProgress()) {
                        mIsLongClickFastSeek = false;
                        mRadioPlaybackControlPresenter.stopTuneScan();
                    } else {
                        if (isValidFrequency(Integer.parseInt(stationFreq))) {
                            onLeftArrowPress(RadioConstants.DEFAULT_STEP_SIZE);
                        } else {
                            mButtonLeftarrow.setSoundEffectsEnabled(false);
                            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                        }
                    }
                } else {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                }
                mButtonLeftarrow.setEnabled(false);
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mButtonLeftarrow.setEnabled(true);
                    }
                }, 100);
            }
        } else if (viewId == R.id.button_right_arrow) {
            if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                mRadioPlaybackControlPresenter.showKeySenseEntertainmentMutePopup();
            } else {
                mHandler.removeCallbacksAndMessages(null);
                if (!stationFreq.isEmpty()) {
                    if (mCurrentBand == Constants.SourceType.RADIO_FM) {
                        stationFreq = stationFreq.replace(MediaConstants.CHAR_DOT, MediaConstants.EMPTY_STRING);
                    }
                    if (mIsLongClickFastSeek || mRadioPlaybackControlPresenter.getFastSeekProgress()) {
                        mIsLongClickFastSeek = false;
                        mRadioPlaybackControlPresenter.stopTuneScan();
                    } else {
                        if (isValidFrequency(Integer.parseInt(stationFreq))) {
                            onRightArrowPress(RadioConstants.DEFAULT_STEP_SIZE);
                        } else {
                            mButtonRightarrow.setSoundEffectsEnabled(false);
                            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                        }
                    }
                } else {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                }
                mButtonRightarrow.setEnabled(false);
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        mButtonRightarrow.setEnabled(true);
                    }
                }, 100);
            }
        } else if (viewId == R.id.linear_layout_backspace) {
            if (mTimer != null) {
                mTimer.cancel();
                mTimer = null;
            }
            if (mTimerHandler != null) {
                if (getKeySenseMuteStatus() != RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                    mTimerHandler.removeCallbacks(mClearNumberRunnable);
                }
                mTimerHandler = null;
            }
            onClickErase();
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, MediaConstants.DEFAULT_MESSAGE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current Keysense status.
     * @return int : Current Keysense status.
     */
    private int getKeySenseMuteStatus() {
        return  mRadioPlaybackControlPresenter.getKeySenseMuteStatus();
    }


    /**
     * @brief Method to handle tune button
     */
    private void handleTuneButton(String stationFreq) {
        TraceLog.entryLog();
        if (!stationFreq.isEmpty()) {
            if (mCurrentBand == Constants.SourceType.RADIO_FM) {
                stationFreq = stationFreq.replace(MediaConstants.CHAR_DOT, MediaConstants.EMPTY_STRING);
            }
            if (mRadioPlaybackControlPresenter.getFastSeekProgressStatus()) {
                mRadioPlaybackControlPresenter.stopTuneScan();
            }
            if (isValidFrequency(Integer.parseInt(stationFreq))) {
                if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                    mRadioPlaybackControlPresenter.showKeySenseEntertainmentMutePopup();
                } else {
                    onClickTune();
                }
            } else {
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
        } else {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief touch listener of the views.
     * @param view : object of view.
     */
    @Override
    public boolean onTouch(View view, MotionEvent event) {
        TraceLog.entryLog();
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                if (view.getId() == R.id.button_left_arrow
                        || view.getId() == R.id.button_right_arrow) {
                    mRect = new Rect(view.getLeft(), view.getTop(), view.getRight(), view.getBottom());
                    mIsViewMove = false;
                }
                break;
            case MotionEvent.ACTION_MOVE:
                if (view.getId() == R.id.button_left_arrow
                        || view.getId() == R.id.button_right_arrow) {
                    if (mRect != null && !mRect.contains(view.getLeft() + (int) event.getX(),
                            view.getTop() + (int) event.getY()) && !mIsViewMove) {
                        //moved to outside bounds
                        cancelFastSeekHold();
                    }
                }
                break;
            case MotionEvent.ACTION_CANCEL:
                if (!mIsViewMove) {
                    cancelFastSeekHold();
                }
                mIsViewMove = false;
                break;

            case MotionEvent.ACTION_UP:
                view.setClickable(true);
                view.setLongClickable(true);
                mIsViewMove = false;
                break;

            default:
                break;
        }
        TraceLog.exitLog();
        return false;
    }

    /**
     * @brief Method to cancel the fast seek hold while move away from widget
     */
    private void cancelFastSeekHold() {
        TraceLog.entryLog();
        if (!mIsViewMove && mIsLongClickFastSeek) {
            killTimer();
            mIsLongClickFastSeek = false;
            mIsViewMove = true;
            mRadioPlaybackControlPresenter.stopTuneScan();
            mRadioPlaybackControlPresenter.setCancelSeek(false);
            mRadioPlaybackControlPresenter.setFastSeekScrollStatus(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Validate the AM/FM frequency and keyboard.
     * @param text : text input by user.
     */
    private void keyBoardValidator(String text) {
        TraceLog.entryLog();
        if (mCurrentBand == Constants.SourceType.RADIO_FM) {
            validateFmkeyboard(text);
            validateFmfrequency(text);
        } else if (mCurrentBand == Constants.SourceType.RADIO_AM) {
            validateAmkeyboard(text);
            validateAmfrequency(text);
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "mCurrentBand not valid");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Validate the AM frequency.
     * @param text : text input by user.
     */
    private void validateAmfrequency(String text) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_AM_FREQUENCY_VALIDATOR, text);
        // Do reset timeout here
        if (mHandler != null) {
            mHandler.removeCallbacksAndMessages(null);
        }
        mIsValidFreqSet = false;
        if (text.isEmpty()) {
            mTextEntryField.setText(text);
        }
        if (!text.isEmpty()) {
            int frq = Integer.parseInt(text);
            if (mAmSettingInfo != null) {
                if (frq >= mAmSettingInfo.getLowerFrequency()
                        && frq <= mAmSettingInfo.getUpperFrequency()) {
                    mTextEntryField.setText(String.valueOf(frq));
                    unMuteAudio();
                    mRadioPlaybackControlPresenter.setLowestIndexPreset(true);
                    // Reached valid frequency. start timeout here
                    mRadioPlaybackControlPresenter.tuneFrequency(
                            Constants.SourceType.RADIO_AM, frq);
                    mIsValidFreqSet = true;
                } else {
                    if (Integer.parseInt(text) <= mAmSettingInfo.getUpperFrequency()) {
                        mTextEntryField.setText(text);
                    }
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "mAmSettingInfo is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Validate the FM frequency.
     * @param text : text input by user.
     */
    private void validateFmfrequency(String text) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_FM_FREQUENCY_VALIDATOR, text);
        // Do reset timeout here
        if (mHandler != null) {
            mHandler.removeCallbacksAndMessages(null);
        }
        mIsValidFreqSet = false;
        if (text.isEmpty()) {
            mTextEntryField.setText(text);
        }
        String textFirstLine = text.replace(MediaConstants.CHAR_DOT, MediaConstants.EMPTY_STRING);
        if (!textFirstLine.isEmpty()) {
            double frq = Double.parseDouble(textFirstLine);
            if (mFmSettingInfo != null) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Region" + mRadioPlaybackControlPresenter.getRegion());
                if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_EUROPE) {
                    if (frq >= (mFmSettingInfo.getLowerFrequency() / MediaConstants.CONST_TEN)
                            && frq <= (mFmSettingInfo.getUpperFrequency() / MediaConstants.CONST_TEN)) {
                        double chnlFrq = frq / MediaConstants.STATION_HUNDRED;
                        String formatString = String.format(Locale.ENGLISH, "%.2f", chnlFrq);
                        mTextEntryField.setText(formatString);
                        String textDisplayed = mTextEntryField.getText().toString();
                        double textDouble = Double.parseDouble(textDisplayed);
                        int frequencyTuned = (int) (textDouble * MediaConstants.ROUND_VALUE);
                        mIsValidFreqSet = true;
                        if (!textDisplayed.isEmpty()) {
                            String[] result = textDisplayed.split(sRegex);
                            TraceLog.log(Log.INFO, MediaConstants.TAG,
                                    "length" + result[RadioConstants.ONE_VALUE].length());
                            if (result[RadioConstants.ONE_VALUE].length() == RadioConstants.TWO_VALUE) {
                                unMuteAudio();
                                mRadioPlaybackControlPresenter.tuneFrequency(Constants.SourceType.RADIO_FM,
                                        frequencyTuned);
                            }
                        }

                    }
                }
                if (frq >= (mFmSettingInfo.getLowerFrequency() / RadioConstants.FM_STEP_SIZE)
                        && frq <= (mFmSettingInfo.getUpperFrequency() / RadioConstants.FM_STEP_SIZE)) {
                    double chnlFrq = frq / MediaConstants.CONST_TEN;
                    String formatString = String.format(Locale.ENGLISH, "%.1f", chnlFrq);
                    mTextEntryField.setText(formatString);
                    String textDisplayed = mTextEntryField.getText().toString();
                    double textDouble = Double.parseDouble(textDisplayed);
                    int frequencyTuned;
                    frequencyTuned = (int) (textDouble * MediaConstants.ROUND_VALUE);
                    highlightStation(frequencyTuned);
                    if (mRadioPlaybackControlPresenter.getRegion() != RadioConstants.Region.REGION_VENDOR_EUROPE) {
                        mRadioPlaybackControlPresenter.setLowestIndexPreset(true);
                        unMuteAudio();
                        mRadioPlaybackControlPresenter.tuneFrequency(Constants.SourceType.RADIO_FM,
                                frequencyTuned);
                    }
                    TraceLog.log(Log.INFO, TAG, "validateFmfrequency  : "
                            + formatString);
                    mIsValidFreqSet = true;
                } else if (frq >= MediaConstants.STATION_SEVENTY_SIX
                        && frq <= MediaConstants.STATION_HUNDRED_EIGHT) {
                    String textSecondLine = textFirstLine + MediaConstants.CHAR_DOT;
                    mTextEntryField.setText(textSecondLine);
                } else {
                    if (textFirstLine.length() < FM_VALID_RANGE
                            || (textFirstLine.length() > FM_VALID_RANGE
                            && textFirstLine.contains(MediaConstants.CHAR_DOT))) {
                        mTextEntryField.setText(textFirstLine);
                    }
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "mFmSettingInfo is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to unmute audio while tunning if it is in mute state.
     */
    private void unMuteAudio() {
        TraceLog.entryLog();
        mRadioPlaybackControlPresenter.requestRadioMuteState();
        TraceLog.exitLog();
    }

    /**
     * @brief Validate the keyboard for FM.
     * @param stationFm : station input by user.
     */
    private void validateFmkeyboard(String stationFm) {
        TraceLog.entryLog();
        String fmStation = stationFm.replace(MediaConstants.CHAR_DOT, MediaConstants.EMPTY_STRING);
        int length = fmStation.length();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_VALIDATE_KEYBOARD, length);
        switch (length) {
            case MediaConstants.SIZE_ZERO: {
                if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_BRAZIL) {
                    int[] numbers = new int[]{MediaConstants.DIGIT_ONE, MediaConstants.DIGIT_SEVEN,
                        MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
                    enableNumbersInKeyBoard(mFmKeypadAll, numbers);
                    int[] disabledNum = new int[]{MediaConstants.DIGIT_TWO,
                        MediaConstants.DIGIT_THREE, MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                        MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_ZERO, };
                    disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
                } else if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_JAPAN) {
                    int[] numbers = new int[]{MediaConstants.DIGIT_SEVEN,
                        MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
                    enableNumbersInKeyBoard(mFmKeypadAll, numbers);
                    int[] disabledNum = new int[]{MediaConstants.DIGIT_ONE, MediaConstants.DIGIT_TWO,
                        MediaConstants.DIGIT_THREE, MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                        MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_ZERO, };
                    disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
                } else {
                    int[] numbers = new int[]{MediaConstants.DIGIT_ONE,
                        MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
                    enableNumbersInKeyBoard(mFmKeypadAll, numbers);
                    int[] disabledNum = new int[]{MediaConstants.DIGIT_TWO,
                        MediaConstants.DIGIT_THREE, MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                        MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                        MediaConstants.DIGIT_ZERO, };
                    disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
                }
                break;
            }
            case MediaConstants.SIZE_ONE: {
                int station = Integer.parseInt(fmStation);
                handleOneDigitFmChannel(station);
                break;
            }
            case MediaConstants.SIZE_TWO: {
                int station = Integer.parseInt(fmStation);
                handleTwoDigitFmChannel(station);
                break;
            }
            case MediaConstants.SIZE_THREE: {
                int station = Integer.parseInt(fmStation);
                handleThreeDigitFmChannel(station);
                break;
            }
            case MediaConstants.SIZE_FOUR: {
                if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_EUROPE) {
                    int station = Integer.parseInt(fmStation);
                    handleFourDigitFmChannel(station);
                } else {
                    int[] disabledNum = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
                        MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                        MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                        MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                        MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
                    disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
                }
                break;
            }
            default: {
                int[] disabledNum = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
                    MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                    MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                    MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                    MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
                disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
                break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for FM if one digit is entered.
     * @param station : station input by user.
     */
    private void handleOneDigitFmChannel(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_ONE_DIGIT_FM_CHANNEL,
                station);
        switch (station) {
            case MediaConstants.STATION_SEVEN: {
                int[] numbers = new int[]{MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                    MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
                int[] disabledNum = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
                    MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                    MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE, };
                disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
                enableNumbersInKeyBoard(mFmKeypadAll, numbers);
            }
            break;
            case MediaConstants.STATION_EIGHT: {
                mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_ONE_DIGIT_FM_CHANNEL,
                        mRadioPlaybackControlPresenter.getRegion());
                if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_BRAZIL
                        || mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_JAPAN) {
                    int[] disabledNum = new int[]{MediaConstants.ITEM_INVALID};
                    disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
                    enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
                } else {
                    int[] numbers = new int[]{MediaConstants.DIGIT_SEVEN,
                        MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
                    int[] disabledNum = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
                        MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                        MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                        MediaConstants.DIGIT_SIX, };
                    disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
                    enableNumbersInKeyBoard(mFmKeypadAll, numbers);
                }
            }
            break;
            case MediaConstants.STATION_NINE: {
                if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_JAPAN) {
                    int[] numbers = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
                        MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                        MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE, };
                    int[] disabledNum = new int[]{MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                        MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
                    disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
                    enableNumbersInKeyBoard(mFmKeypadAll, numbers);
                } else {
                    int[] disabledNum = new int[]{MediaConstants.ITEM_INVALID};
                    disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
                    enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
                }
            }
            break;
            case MediaConstants.STATION_ONE: {
                int[] disabledNum = new int[]{MediaConstants.DIGIT_ONE,
                    MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                    MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                    MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                    MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
                disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
                int[] numbers = new int[]{MediaConstants.DIGIT_ZERO, };
                enableNumbersInKeyBoard(mFmKeypadAll, numbers);
            }
            break;
            default: {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, MediaConstants.DEFAULT_MESSAGE);
                break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for FM if two digits are entered.
     * @param station : station input by user.
     */
    private void handleTwoDigitFmChannel(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_TWO_DIGIT_FM_CHANNEL,
                station);
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_TWO_DIGIT_FM_CHANNEL,
                mRadioPlaybackControlPresenter.getRegion());
        if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_NORTH_AMERICA) {
            handleTwoDigitFmChannelNafta(station);
        } else if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_BRAZIL) {
            handleTwoDigitFmChannelBrazil(station);
        } else if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_SOUTH_AMERICA) {
            handleTwoDigitFmChannelLatam(station);
        } else if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_JAPAN) {
            handleTwoDigitFmChannelJapan(station);
        } else if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_EUROPE
                || mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_AUSTRALIA
                || mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_ROW
                || mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_CHINA
                || mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA) {
            if (station == MediaConstants.STATION_EIGHTY_SEVEN) {
                int[] numbers = new int[]{MediaConstants.DIGIT_FIVE, MediaConstants.DIGIT_SIX,
                    MediaConstants.DIGIT_SEVEN, MediaConstants.DIGIT_EIGHT,
                    MediaConstants.DIGIT_NINE, };
                int[] disabledNum = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
                    MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                    MediaConstants.DIGIT_FOUR, };
                disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
                enableNumbersInKeyBoard(mFmKeypadAll, numbers);
            } else if (station > MediaConstants.STATION_EIGHTY_SEVEN
                    && station <= MediaConstants.STATION_NINETY_NINE) {
                int[] disabledNum = new int[]{MediaConstants.ITEM_INVALID};
                disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
                enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
            } else if (station == MediaConstants.CONST_TEN) {
                int[] numbers = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
                    MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                    MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                    MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                    MediaConstants.DIGIT_EIGHT, };
                int[] disabledNum = new int[]{MediaConstants.DIGIT_NINE};
                disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
                enableNumbersInKeyBoard(mFmKeypadAll, numbers);
            } else {
                mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                        "two digit not valid");
            }
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "getRegion not valid");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for FM if two digits are entered for BRAZIL region.
     * @param station : station input by user.
     */
    private void handleTwoDigitFmChannelBrazil(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_TWO_DIGIT_FM_CHANNEL_BRAZIL_STATION,
                station);
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_TWO_DIGIT_FM_CHANNEL_BRAZIL,
                mRadioPlaybackControlPresenter.getRegion());
        if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_BRAZIL) {
            int[] disabledNum = new int[]{MediaConstants.ITEM_INVALID};
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
        }
        if (station > MediaConstants.STATION_SEVENTY_SIX
                && station <= MediaConstants.STATION_NINETY_NINE) {
            int[] disabledNum = new int[]{MediaConstants.ITEM_INVALID};
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
        } else if (station == MediaConstants.CONST_TEN) {
            int[] numbers = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
                MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                MediaConstants.DIGIT_EIGHT, };
            int[] disabledNum = new int[]{MediaConstants.DIGIT_NINE};
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, numbers);
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "fm station not valid");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for FM if two digits are entered for LATAM region.
     * @param station : station input by user.
     */
    private void handleTwoDigitFmChannelLatam(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_TWO_DIGIT_FM_CHANNEL,
                station);
        if (station == MediaConstants.STATION_EIGHTY_SEVEN) {
            int[] numbers = new int[]{MediaConstants.DIGIT_FIVE, MediaConstants.DIGIT_SIX,
                MediaConstants.DIGIT_SEVEN, MediaConstants.DIGIT_EIGHT,
                MediaConstants.DIGIT_NINE, };
            int[] disabledNum = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
                MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                MediaConstants.DIGIT_FOUR, };
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, numbers);
        } else if (station > MediaConstants.STATION_EIGHTY_SEVEN
                && station <= MediaConstants.STATION_NINETY_NINE) {
            int[] disabledNum = new int[]{MediaConstants.ITEM_INVALID};
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
        } else if (station == MediaConstants.CONST_TEN) {
            int[] numbers = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
                MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN, };
            int[] disabledNum = new int[]{MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE};
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, numbers);
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "two digit station not valid");
        }
        TraceLog.exitLog();
    }

    /**
    * @brief Handle keyboard for FM if two digits are entered for Japan region.
    * @param station : station input by user.
    */
    private void handleTwoDigitFmChannelJapan(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_TWO_DIGIT_FM_CHANNEL,
                station);
        if (station == MediaConstants.STATION_SEVENTY_SIX) {
            int[] disabledNum = new int[]{MediaConstants.ITEM_INVALID, };
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
        } else if (station > MediaConstants.STATION_SEVENTY_SIX
                && station < MediaConstants.STATION_NINETY_FIVE) {
            int[] disabledNum = new int[]{MediaConstants.ITEM_INVALID};
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
        } else if (station == MediaConstants.STATION_NINETY_FIVE) {
            int[] enabledNum = new int[]{MediaConstants.DIGIT_ZERO};
            int[] disabledNum = new int[]{MediaConstants.DIGIT_ONE,
                MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE };
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, enabledNum);
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "Invalid data");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for FM if two digits are entered for NAFTA region.
     * @param station : station input by user.
     */
    private void handleTwoDigitFmChannelNafta(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_TWO_DIGIT_FM_CHANNEL_NAFTA,
                station);
        if (station == MediaConstants.STATION_EIGHTY_SEVEN) {
            int[] numbers = new int[]{MediaConstants.DIGIT_SEVEN, MediaConstants.DIGIT_NINE, };
            int[] disabledNum = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
                MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE, MediaConstants.DIGIT_SIX,
                MediaConstants.DIGIT_EIGHT, };
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, numbers);
        } else if (station > MediaConstants.STATION_EIGHTY_SEVEN
                && station <= MediaConstants.STATION_NINETY_NINE) {
            int[] disabledNum = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_TWO,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_EIGHT};
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequencyNafta);
        } else if (station == MediaConstants.CONST_TEN) {
            int[] numbers = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
                MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN, };
            int[] disabledNum = new int[]{MediaConstants.DIGIT_NINE, MediaConstants.DIGIT_EIGHT};
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, numbers);
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "station data not valid");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for FM if three digits are entered.
     * @param station : station input by user.
     */
    private void handleThreeDigitFmChannel(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGIT_FM_CHANNEL,
                station);
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGIT_FM_CHANNEL_REGION,
                mRadioPlaybackControlPresenter.getRegion());
        if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_NORTH_AMERICA) {
            handleThreeDigitFmChannelNafta(station);
        } else if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_SOUTH_AMERICA
                || mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_BRAZIL) {
            handleThreeDigitFmChannelLatam(station);
        } else if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_JAPAN) {
            handleThreeDigitFmChannelJapan(station);
        } else if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_EUROPE) {
            handleThreeDigitFmChannelEmea(station);
        } else if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_AUSTRALIA
                || mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_ROW
                || mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_CHINA
                || mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA) {
            handleThreeDigitFmNonEmea(station);
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "region not valid");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for FM if three digits are entered for NAFTA region.
     * @param station : station input by user.
     */
    private void handleThreeDigitFmChannelNafta(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGIT_FM_CHANNEL_NAFTA,
                station);
        if (station >= MediaConstants.STATION_HUNDRED
                && station <= MediaConstants.STATION_HUNDRED_SEVEN) {
            int[] disabledNum = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_TWO,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_EIGHT};
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequencyNafta);
        } else {
            int[] disabledNum = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
                MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for FM if three digits are entered for LATAM region.
     * @param station : station input by user.
     */
    private void handleThreeDigitFmChannelLatam(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGIT_FM_CHANNEL_LATAM,
                station);
        if (station >= MediaConstants.STATION_HUNDRED
                && station <= MediaConstants.STATION_HUNDRED_SEVEN) {
            int[] disabledNum = new int[]{MediaConstants.ITEM_INVALID};
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
        } else if (station == MediaConstants.STATION_HUNDRED_EIGHT) {
            int[] numbers = new int[]{MediaConstants.DIGIT_ZERO};
            int[] disabledNum = new int[]{MediaConstants.DIGIT_ONE,
                MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE};
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, numbers);
        } else {
            int[] disabledNum = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
                MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for FM if three digits are entered for EMEA region.
     * @param station : station input by user.
     */
    private void handleThreeDigitFmChannelEmea(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGIT_FM_CHANNEL_EMEA,
                station);
        if (station >= MediaConstants.STATION_EIGHTY_SEVEN_FIVE && station <= MediaConstants.STATION_NINE_NINE_NINE) {
            int[] numbers = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_FIVE};
            int[] disabledNum = new int[]{MediaConstants.DIGIT_ONE,
                MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_SIX,
                MediaConstants.DIGIT_SEVEN, MediaConstants.DIGIT_EIGHT,
                MediaConstants.DIGIT_NINE, };
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, numbers);
        } else if (station >= MediaConstants.STATION_HUNDRED && station < MediaConstants.STATION_HUNDRED_EIGHT) {
            int[] disabledNum = new int[]{MediaConstants.ITEM_INVALID};
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
        } else if (station == MediaConstants.STATION_HUNDRED_EIGHT) {
            int[] numbers = new int[]{MediaConstants.DIGIT_ZERO, };
            int[] disabledNum = new int[]{ MediaConstants.DIGIT_ONE,
                MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, numbers);

        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "Invalid station data");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for FM if three digits are entered for china region.
     * @param station : station input by user.
     */
    private void handleThreeDigitFmNonEmea(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGIT_FM_CHANNEL_NON_EMEA,
                station);
        if (station >= MediaConstants.STATION_EIGHTY_SEVEN_FIVE && station <= MediaConstants.STATION_NINE_NINE_NINE) {
            int[] numbers = new int[]{MediaConstants.ITEM_INVALID};
            disableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
            enableNumbersInKeyBoard(mFmKeypadAll, numbers);
        } else if (station >= MediaConstants.STATION_HUNDRED && station < MediaConstants.STATION_HUNDRED_EIGHT) {
            int[] disabledNum = new int[]{MediaConstants.ITEM_INVALID};
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
        } else if (station == MediaConstants.STATION_HUNDRED_EIGHT) {
            int[] numbers = new int[]{MediaConstants.DIGIT_ZERO, };
            int[] disabledNum = new int[]{MediaConstants.DIGIT_ONE,
                MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, numbers);

        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "Invalid station data");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for FM if three digits are entered for Japan region.
     * @param station : station input by user.
     */
    private void handleThreeDigitFmChannelJapan(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGIT_FM_CHANNEL_JPN,
                station);
        if (station == MediaConstants.STATION_NINETY_FIVE) {
            int[] numbers = new int[]{MediaConstants.ITEM_INVALID};
            disableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
            enableNumbersInKeyBoard(mFmKeypadAll, numbers);
        } else if (station < MediaConstants.STATION_NINETY_FIVE) {
            int[] disabledNum = new int[]{MediaConstants.ITEM_INVALID};
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
        } else {
            disableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for FM if four digits are entered.
     * @param station : station input by user.
     */
    private void handleFourDigitFmChannel(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_FOUR_DIGIT_FM_CHANNEL,
                station);
        if (station >= MediaConstants.STATION_THOUSAND && station < MediaConstants.STATION_THOUSAND_EIGHTY) {
            int[] numbers = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_FIVE};
            int[] disabledNum = new int[]{MediaConstants.DIGIT_ONE,
                MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, numbers);
        } else if (station == MediaConstants.STATION_THOUSAND_EIGHTY) {
            int[] numbers = new int[]{MediaConstants.DIGIT_ZERO};
            int[] disabledNum = new int[]{MediaConstants.DIGIT_ONE,
                MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
            disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, numbers);
        } else {
            disableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Validate the keyboard for AM.
     * @param amStation : station input by user.
     */
    private void validateAmkeyboard(String amStation) {
        TraceLog.entryLog();
        int length = amStation.length();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_VALIDATE_KEYBOARD_STATION_LEN,
                length);
        switch (length) {
            case MediaConstants.SIZE_ZERO: {
                int[] numbers = new int[]{MediaConstants.DIGIT_ONE, MediaConstants.DIGIT_FIVE,
                    MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                    MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
                int[] disabledNum = new int[]{MediaConstants.DIGIT_TWO,
                    MediaConstants.DIGIT_THREE, MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_ZERO};
                disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
                enableNumbersInKeyBoard(mAmKeypadAll, numbers);
                break;
            }
            case MediaConstants.SIZE_ONE: {
                int station = Integer.parseInt(amStation);
                handleOneDigitAmChannel(station);
                break;
            }
            case MediaConstants.SIZE_TWO: {
                int station = Integer.parseInt(amStation);
                handleTwoDigitAmChannel(station);
                break;
            }
            case MediaConstants.SIZE_THREE: {
                int station = Integer.parseInt(amStation);
                handleThreeDigitAmChannel(station);
                break;
            }
            default: {
                int[] disabledNum = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
                    MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                    MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                    MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                    MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
                disableNumbersInKeyBoard(mFmKeypadAll, disabledNum);
                break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for AM if one digit is entered.
     * @param station : station input by user.
     */
    private void handleOneDigitAmChannel(int station) {
        TraceLog.entryLog();

        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_ONE_DIGITAL_AM_CHANNEL, station);
        switch (station) {
            case MediaConstants.STATION_FIVE: {
                int[] numbers;
                int[] disabledNum;
                if (mAmSettingInfo != null
                        && mAmSettingInfo.getLowerFrequency() == RadioConstants.AM_LOWER_FREQUENCY_JAPAN) {
                    numbers = new int[]{MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                        MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                        MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                        MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
                    disabledNum = new int[]{MediaConstants.DIGIT_ONE,
                        MediaConstants.DIGIT_ZERO};
                } else {
                    numbers = new int[]{MediaConstants.DIGIT_THREE,
                        MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                        MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                        MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
                    disabledNum = new int[]{MediaConstants.DIGIT_ONE, MediaConstants.DIGIT_TWO,
                        MediaConstants.DIGIT_ZERO};
                }
                disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
                enableNumbersInKeyBoard(mAmKeypadAll, numbers);
                break;
            }
            case MediaConstants.STATION_SIX:
            case MediaConstants.STATION_SEVEN:
            case MediaConstants.STATION_EIGHT:
            case MediaConstants.STATION_NINE: {
                int[] disabledNum = new int[]{MediaConstants.ITEM_INVALID};
                disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
                enableNumbersInKeyBoard(mAmKeypadAll, mCenterFrequency);
                break;
            }
            case MediaConstants.STATION_ONE: {
                if (mAmSettingInfo != null
                        && (mAmSettingInfo.getUpperFrequency() == RadioConstants.AM_UPPER_FREQUENCY_EUROPE
                        || mAmSettingInfo.getUpperFrequency() == RadioConstants.AM_UPPER_FREQUENCY_ROW
                        || mAmSettingInfo.getUpperFrequency() == RadioConstants.AM_UPPER_FREQUENCY_JAPAN)) {
                    int[] numbers = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
                        MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                        MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                        MediaConstants.DIGIT_SIX, };
                    int[] disabledNum = new int[]{MediaConstants.DIGIT_SEVEN, MediaConstants.DIGIT_EIGHT,
                        MediaConstants.DIGIT_NINE, };
                    disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
                    enableNumbersInKeyBoard(mAmKeypadAll, numbers);
                } else {
                    int[] numbers = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
                        MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                        MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                        MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN, };
                    int[] disabledNum = new int[]{MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
                    disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
                    enableNumbersInKeyBoard(mAmKeypadAll, numbers);
                }
                break;
            }
            default: {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, MediaConstants.DEFAULT_MESSAGE);
                break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for AM if two digits are entered.
     * @param station : station input by user.
     */
    private void handleTwoDigitAmChannel(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_TWO_DIGITAL_AM_CHANNEL, station);
        if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_EUROPE) {
            handleTwoDigitAmChannelEmea(station);
        } else if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_ROW
                || mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA) {
            handleTwoDigitAmChannelRow(station);
        } else if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_JAPAN
                || mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_CHINA) {
            handleTwoDigitAmChannelJapan(station);
        } else if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_AUSTRALIA) {
            handleTwoDigitAmChannelAustralia(station);
        } else if (station >= MediaConstants.STATION_FIFTY_THREE
                && station <= MediaConstants.STATION_NINETY_NINE) {
            int[] disabledNum = new int[]{MediaConstants.DIGIT_ONE,
                MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE, MediaConstants.DIGIT_FOUR,
                MediaConstants.DIGIT_FIVE, MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
            disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequencyAm);
        } else if (station >= MediaConstants.STATION_TEN
                && station <= MediaConstants.STATION_FIFTEEN) {
            int[] disabledNum = new int[]{MediaConstants.ITEM_INVALID};
            disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
        } else if (station == MediaConstants.STATION_SIXTHEEN) {
            if (mAmSettingInfo != null
                    && mAmSettingInfo.getUpperFrequency() == RadioConstants.AM_UPPER_FREQUENCY_EUROPE) {
                int[] numbers = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE, };
                int[] disabledNum = new int[]{MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                    MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                    MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                    MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
                disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
                enableNumbersInKeyBoard(mFmKeypadAll, numbers);
            } else {
                int[] disabledNum = new int[]{MediaConstants.ITEM_INVALID};
                disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
                enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
            }
        } else if (station == MediaConstants.STATION_SEVENTHEEN) {
            int[] numbers = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE, };
            int[] disabledNum = new int[]{MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
            disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, numbers);
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "station not a valid one");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for AM if two digits are entered for EMEA region.
     * @param station : station input by user.
     */
    private void handleTwoDigitAmChannelEmea(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_TWO_DIGITAL_AM_CHANNEL_EMEA, station);
        List<Integer> enableNumList = new ArrayList<>();
        List<Integer> disabledNumList = new ArrayList<>();
        if (station >= MediaConstants.STATION_FIFTY_THREE && station <= MediaConstants.STATION_NINETY_NINE) {
            for (int index = MediaConstants.FIVE_THIRTY_ONE; index <= MediaConstants.TRIPLE_NINE;
                 index += MediaConstants.EMEA_AM_STEP_SIZE) {
                int twoDigit = index / MediaConstants.CONST_TEN;
                int lastDigit = index % MediaConstants.CONST_TEN;
                if (twoDigit == station) {
                    enableNumList.add(lastDigit);
                }
            }
            for (int amKeypadAll : mCenterFrequency) {
                disabledNumList.add(amKeypadAll);
            }
            int[] enabledNum = new int[enableNumList.size()];
            for (int index = MediaConstants.INDEX_ZERO; index < enableNumList.size(); index++) {
                enabledNum[index] = enableNumList.get(index);
                disabledNumList.remove(enableNumList.get(index));
            }
            int [] disableNum = new int[disabledNumList.size()];
            for (int index = MediaConstants.INDEX_ZERO; index < disabledNumList.size(); index++) {
                disableNum[index] = disabledNumList.get(index);
            }
            disableNumbersInKeyBoard(mAmKeypadAll, disableNum);
            enableNumbersInKeyBoard(mAmKeypadAll, enabledNum);
        } else if (station >= MediaConstants.STATION_TEN && station < MediaConstants.STATION_SIXTHEEN) {
            int[] disabledNum = new int[]{MediaConstants.ITEM_INVALID};
            disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
        } else if (station == MediaConstants.STATION_SIXTHEEN) {
            int[] numbers = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE, };
            int[] disabledNum = new int[]{MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE, MediaConstants.DIGIT_SIX,
                MediaConstants.DIGIT_SEVEN, MediaConstants.DIGIT_EIGHT,
                MediaConstants.DIGIT_NINE, };
            disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, numbers);
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "Invalid station data");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Handle keyboard for AM if two digits are entered for Row region.
     * @param station : station input by user.
     */
    private void handleTwoDigitAmChannelRow(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGIT_FM_CHANNEL_ROW, station);
        List<Integer> enableNumList = new ArrayList<>();
        List<Integer> disabledNumList = new ArrayList<>();
        if (station >= MediaConstants.STATION_FIFTY_THREE && station <= MediaConstants.STATION_NINETY_NINE) {
            for (int index = MediaConstants.FIVE_THIRTY_ONE; index <= MediaConstants.TRIPLE_NINE;
                 index += MediaConstants.EMEA_AM_STEP_SIZE) {
                int twoDigit = index / MediaConstants.CONST_TEN;
                int lastDigit = index % MediaConstants.CONST_TEN;
                if (twoDigit == station) {
                    enableNumList.add(lastDigit);
                }
            }
            for (int amKeypadAll : mCenterFrequency) {
                disabledNumList.add(amKeypadAll);
            }
            int[] enabledNum = new int[enableNumList.size()];
            for (int index = MediaConstants.INDEX_ZERO; index < enableNumList.size(); index++) {
                enabledNum[index] = enableNumList.get(index);
                disabledNumList.remove(enableNumList.get(index));
            }
            int [] disableNum = new int[disabledNumList.size()];
            for (int index = MediaConstants.INDEX_ZERO; index < disabledNumList.size(); index++) {
                disableNum[index] = disabledNumList.get(index);
            }
            disableNumbersInKeyBoard(mAmKeypadAll, disableNum);
            enableNumbersInKeyBoard(mAmKeypadAll, enabledNum);
        } else if (station >= MediaConstants.STATION_TEN && station < MediaConstants.STATION_SIXTHEEN) {
            int[] disabledNum = new int[]{MediaConstants.ITEM_INVALID};
            disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
        } else if (station == MediaConstants.STATION_SIXTHEEN) {
            int[] numbers = new int[]{MediaConstants.DIGIT_ZERO, };
            int[] disabledNum = new int[]{MediaConstants.DIGIT_ONE, MediaConstants.DIGIT_TWO,
                MediaConstants.DIGIT_THREE, MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN, MediaConstants.DIGIT_EIGHT,
                MediaConstants.DIGIT_NINE, };
            disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, numbers);
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "Invalid station data");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for AM if two digits are entered for Australia region.
     * @param station : station input by user.
     */
    private void handleTwoDigitAmChannelAustralia(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_TWO_DIGITAL_AM_CHANNEL_AUS, station);
        List<Integer> enableNumList = new ArrayList<>();
        List<Integer> disabledNumList = new ArrayList<>();
        if (station >= MediaConstants.STATION_FIFTY_THREE && station <= MediaConstants.STATION_NINETY_NINE) {
            for (int index = MediaConstants.FIVE_THIRTY_ONE; index <= MediaConstants.TRIPLE_NINE;
                 index += MediaConstants.EMEA_AM_STEP_SIZE) {
                int twoDigit = index / MediaConstants.CONST_TEN;
                int lastDigit = index % MediaConstants.CONST_TEN;
                if (twoDigit == station) {
                    enableNumList.add(lastDigit);
                }
            }
            for (int amKeypadAll : mCenterFrequency) {
                disabledNumList.add(amKeypadAll);
            }
            int[] enabledNum = new int[enableNumList.size()];
            for (int index = MediaConstants.INDEX_ZERO; index < enableNumList.size(); index++) {
                enabledNum[index] = enableNumList.get(index);
                disabledNumList.remove(enableNumList.get(index));
            }
            int [] disableNum = new int[disabledNumList.size()];
            for (int index = MediaConstants.INDEX_ZERO; index < disabledNumList.size(); index++) {
                disableNum[index] = disabledNumList.get(index);
            }
            disableNumbersInKeyBoard(mAmKeypadAll, disableNum);
            enableNumbersInKeyBoard(mAmKeypadAll, enabledNum);
        } else if (station >= MediaConstants.STATION_TEN && station < MediaConstants.STATION_SEVENTHEEN) {
            int[] disabledNum = new int[]{MediaConstants.ITEM_INVALID};
            disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
        } else if (station == MediaConstants.STATION_SEVENTHEEN) {
            int[] numbers = new int[]{MediaConstants.DIGIT_ZERO, };
            int[] disabledNum = new int[]{MediaConstants.DIGIT_ONE, MediaConstants.DIGIT_TWO,
                MediaConstants.DIGIT_THREE,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE, MediaConstants.DIGIT_SIX,
                MediaConstants.DIGIT_SEVEN, MediaConstants.DIGIT_EIGHT,
                MediaConstants.DIGIT_NINE, };
            disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, numbers);
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "Invalid station");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for AM if two digits are entered for Japan region.
     * @param station : station input by user.
     */
    private void handleTwoDigitAmChannelJapan(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_TWO_DIGITAL_AM_CHANNEL_JPN, station);
        List<Integer> enableNumList = new ArrayList<>();
        List<Integer> disabledNumList = new ArrayList<>();
        if (station == MediaConstants.STATION_FIFTY_TWO) {
            int[] numbers = new int[]{MediaConstants.DIGIT_TWO};
            int[] disabledNum = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
                MediaConstants.DIGIT_THREE, MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
            disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, numbers);
        } else if (station >= MediaConstants.STATION_FIFTY_THREE && station <= MediaConstants.STATION_NINETY_NINE) {
            for (int index = MediaConstants.FIVE_THIRTY_ONE; index <= MediaConstants.TRIPLE_NINE;
                 index += MediaConstants.EMEA_AM_STEP_SIZE) {
                int twoDigit = index / MediaConstants.CONST_TEN;
                int lastDigit = index % MediaConstants.CONST_TEN;
                if (twoDigit == station) {
                    enableNumList.add(lastDigit);
                }
            }
            for (int amKeypadAll : mCenterFrequency) {
                disabledNumList.add(amKeypadAll);
            }
            int[] enabledNum = new int[enableNumList.size()];
            for (int index = MediaConstants.INDEX_ZERO; index < enableNumList.size(); index++) {
                enabledNum[index] = enableNumList.get(index);
                disabledNumList.remove(enableNumList.get(index));
            }
            int[] disableNum = new int[disabledNumList.size()];
            for (int index = MediaConstants.INDEX_ZERO; index < disabledNumList.size(); index++) {
                disableNum[index] = disabledNumList.get(index);
            }
            disableNumbersInKeyBoard(mAmKeypadAll, disableNum);
            enableNumbersInKeyBoard(mAmKeypadAll, enabledNum);
        } else if (station >= MediaConstants.STATION_TEN && station < MediaConstants.STATION_SIXTHEEN) {
            int[] disabledNum = new int[]{MediaConstants.ITEM_INVALID};
            disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
        } else if (station == MediaConstants.STATION_SIXTHEEN) {
            int[] numbers = new int[]{MediaConstants.DIGIT_ZERO, MediaConstants.DIGIT_ONE,
                MediaConstants.DIGIT_TWO };
            int[] disabledNum = new int[]{MediaConstants.DIGIT_THREE,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE, MediaConstants.DIGIT_SIX,
                MediaConstants.DIGIT_SEVEN, MediaConstants.DIGIT_EIGHT,
                MediaConstants.DIGIT_NINE, };
            disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, numbers);
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "station not valid");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for AM if three digits are entered.
     * @param station : station input by user.
     */
    private void handleThreeDigitAmChannel(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGITAL_AM_CHANNEL, station);
        if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_EUROPE) {
            handleThreeDigitAmChannelEmea(station);
        } else if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_ROW
                || mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_SOUTH_KOREA) {
            handleThreeDigitAmChannelRow(station);
        } else if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_JAPAN
                || mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_CHINA) {
            handleThreeDigitAmChannelJapan(station);
        } else if (mRadioPlaybackControlPresenter.getRegion() == RadioConstants.Region.REGION_VENDOR_AUSTRALIA) {
            handleThreeDigitAmChannelAustralia(station);
        } else if (station >= MediaConstants.STATION_HUNDRED
                && station <= MediaConstants.AM_STATION_DIGIT_ONES) {
            int[] numbers = new int[]{MediaConstants.DIGIT_ZERO};
            int[] disabledNum = new int[]{MediaConstants.DIGIT_ONE,
                MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE,
                MediaConstants.DIGIT_FOUR, MediaConstants.DIGIT_FIVE,
                MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
            disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mAmKeypadAll, numbers);
        } else if (station == MediaConstants.AM_STATION_HUNDRED_SEVENTHY
                || station == MediaConstants.AM_STATION_HUNDRED_SEVENTHY_ONE) {
            int[] disabledNum = new int[]{MediaConstants.DIGIT_ONE,
                MediaConstants.DIGIT_TWO, MediaConstants.DIGIT_THREE, MediaConstants.DIGIT_FOUR,
                MediaConstants.DIGIT_FIVE, MediaConstants.DIGIT_SIX, MediaConstants.DIGIT_SEVEN,
                MediaConstants.DIGIT_EIGHT, MediaConstants.DIGIT_NINE, };
            disableNumbersInKeyBoard(mAmKeypadAll, disabledNum);
            enableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequencyAm);
        } else {
            disableNumbersInKeyBoard(mFmKeypadAll, mCenterFrequency);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for AM if three digits are entered for EMEA region.
     * @param station : station input by user.
     */
    private void handleThreeDigitAmChannelEmea(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGITAL_AM_CHANNEL_EMEA, station);
        List<Integer> enableNumList = new ArrayList<>();
        List<Integer> disabledNumList = new ArrayList<>();
        if (station >= MediaConstants.STATION_HUNDRED && station <= MediaConstants.STATION_ONE_SIXTY_ONE) {
            for (int index = MediaConstants.THOUSAND_EIGHT; index <= MediaConstants.EMEA_MAX_FREQ;
                 index += MediaConstants.EMEA_AM_STEP_SIZE) {
                int threeDigit = index / MediaConstants.CONST_TEN;
                int lastDigit = index % MediaConstants.CONST_TEN;
                if (threeDigit == station) {
                    enableNumList.add(lastDigit);
                }
            }
            for (int amKeypadAll : mCenterFrequency) {
                disabledNumList.add(amKeypadAll);
            }
            int[] enabledNum = new int[enableNumList.size()];
            for (int index = MediaConstants.INDEX_ZERO; index < enableNumList.size(); index++) {
                enabledNum[index] = enableNumList.get(index);
                disabledNumList.remove(enableNumList.get(index));
            }
            int[] disableNum = new int[disabledNumList.size()];
            for (int index = MediaConstants.INDEX_ZERO; index < disabledNumList.size(); index++) {
                disableNum[index] = disabledNumList.get(index);
            }
            disableNumbersInKeyBoard(mAmKeypadAll, disableNum);
            enableNumbersInKeyBoard(mAmKeypadAll, enabledNum);
        } else {
            int[] enabledNum = new int[]{MediaConstants.ITEM_INVALID};
            disableNumbersInKeyBoard(mAmKeypadAll, mCenterFrequency);
            enableNumbersInKeyBoard(mAmKeypadAll, enabledNum);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for AM if three digits are entered for Row region.
     * @param station : station input by user.
     */
    private void handleThreeDigitAmChannelRow(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGITAL_AM_CHANNEL_ROW, station);
        List<Integer> enableNumList = new ArrayList<>();
        List<Integer> disabledNumList = new ArrayList<>();
        if (station >= MediaConstants.STATION_HUNDRED && station <= MediaConstants.STATION_ONE_SIXTY_ZERO) {
            for (int index = MediaConstants.THOUSAND_EIGHT; index <= MediaConstants.ROW_MAX_FREQ;
                 index += MediaConstants.EMEA_AM_STEP_SIZE) {
                int threeDigit = index / MediaConstants.CONST_TEN;
                int lastDigit = index % MediaConstants.CONST_TEN;
                if (threeDigit == station) {
                    enableNumList.add(lastDigit);
                }
            }
            for (int amKeypadAll : mCenterFrequency) {
                disabledNumList.add(amKeypadAll);
            }
            int[] enabledNum = new int[enableNumList.size()];
            for (int index = MediaConstants.INDEX_ZERO; index < enableNumList.size(); index++) {
                enabledNum[index] = enableNumList.get(index);
                disabledNumList.remove(enableNumList.get(index));
            }
            int[] disableNum = new int[disabledNumList.size()];
            for (int index = MediaConstants.INDEX_ZERO; index < disabledNumList.size(); index++) {
                disableNum[index] = disabledNumList.get(index);
            }
            disableNumbersInKeyBoard(mAmKeypadAll, disableNum);
            enableNumbersInKeyBoard(mAmKeypadAll, enabledNum);
        } else {
            int[] enabledNum = new int[]{MediaConstants.ITEM_INVALID};
            disableNumbersInKeyBoard(mAmKeypadAll, mCenterFrequency);
            enableNumbersInKeyBoard(mAmKeypadAll, enabledNum);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for AM if three digits are entered for Japan region.
     * @param station : station input by user.
     */
    private void handleThreeDigitAmChannelJapan(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGITAL_AM_CHANNEL_JPN, station);
        List<Integer> enableNumList = new ArrayList<>();
        List<Integer> disabledNumList = new ArrayList<>();
        if (station >= MediaConstants.STATION_HUNDRED && station < MediaConstants.STATION_ONE_SIXTY_THREE) {
            for (int index = MediaConstants.THOUSAND_EIGHT; index <= MediaConstants.JAPAN_MAX_FREQ;
                 index += MediaConstants.EMEA_AM_STEP_SIZE) {
                int threeDigit = index / MediaConstants.CONST_TEN;
                int lastDigit = index % MediaConstants.CONST_TEN;
                if (threeDigit == station) {
                    enableNumList.add(lastDigit);
                }
            }
            for (int amKeypadAll : mCenterFrequency) {
                disabledNumList.add(amKeypadAll);
            }
            int[] enabledNum = new int[enableNumList.size()];
            for (int index = MediaConstants.INDEX_ZERO; index < enableNumList.size(); index++) {
                enabledNum[index] = enableNumList.get(index);
                disabledNumList.remove(enableNumList.get(index));
            }
            int[] disableNum = new int[disabledNumList.size()];
            for (int index = MediaConstants.INDEX_ZERO; index < disabledNumList.size(); index++) {
                disableNum[index] = disabledNumList.get(index);
            }
            disableNumbersInKeyBoard(mAmKeypadAll, disableNum);
            enableNumbersInKeyBoard(mAmKeypadAll, enabledNum);
        } else {
            int[] enabledNum = new int[]{MediaConstants.ITEM_INVALID};
            disableNumbersInKeyBoard(mAmKeypadAll, mCenterFrequency);
            enableNumbersInKeyBoard(mAmKeypadAll, enabledNum);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Handle keyboard for AM if three digits are entered for Australia region.
     * @param station : station input by user.
     */
    private void handleThreeDigitAmChannelAustralia(int station) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_HANDLE_THREE_DIGITAL_AM_CHANNEL_AUS, station);
        List<Integer> enableNumList = new ArrayList<>();
        List<Integer> disabledNumList = new ArrayList<>();
        if (station >= MediaConstants.STATION_HUNDRED && station <= MediaConstants.STATION_ONE_SEVEN_ZERO) {
            for (int index = MediaConstants.THOUSAND_EIGHT; index <= MediaConstants.AUSTRALIA_MAX_FREQ;
                 index += MediaConstants.EMEA_AM_STEP_SIZE) {
                int threeDigit = index / MediaConstants.CONST_TEN;
                int lastDigit = index % MediaConstants.CONST_TEN;
                if (threeDigit == station) {
                    enableNumList.add(lastDigit);
                }
            }
            for (int amKeypadAll : mCenterFrequency) {
                disabledNumList.add(amKeypadAll);
            }
            int[] enabledNum = new int[enableNumList.size()];
            for (int index = MediaConstants.INDEX_ZERO; index < enableNumList.size(); index++) {
                enabledNum[index] = enableNumList.get(index);
                disabledNumList.remove(enableNumList.get(index));
            }
            int[] disableNum = new int[disabledNumList.size()];
            for (int index = MediaConstants.INDEX_ZERO; index < disabledNumList.size(); index++) {
                disableNum[index] = disabledNumList.get(index);
            }
            disableNumbersInKeyBoard(mAmKeypadAll, disableNum);
            enableNumbersInKeyBoard(mAmKeypadAll, enabledNum);
        } else {
            int[] enabledNum = new int[]{MediaConstants.ITEM_INVALID};
            disableNumbersInKeyBoard(mAmKeypadAll, mCenterFrequency);
            enableNumbersInKeyBoard(mAmKeypadAll, enabledNum);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Validate tuner buttons,left,right and tune if entry is valid.
     * @param stationValue : station entered.
     */
    private void validateTunerButtons(String stationValue) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "stationValue : " + stationValue);
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_TUNER_BUTTONS_VALIDATION, stationValue);
        TraceLog.log(Log.INFO, TAG, "mCurrentBand : " + mCurrentBand);
        Drawable drawable = null;
        if (!stationValue.isEmpty()) {
            if (mCurrentBand == Constants.SourceType.RADIO_FM) {
                stationValue = stationValue.replace(MediaConstants.CHAR_DOT, MediaConstants.EMPTY_STRING);
            }
            TraceLog.log(Log.INFO, TAG, "stationValue after replace : " + stationValue);
            int frequency = Integer.parseInt(stationValue);
            int mScreenSize = mScreenResolution.getScreenSize();
            if (isValidFrequency(frequency)) {
                if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    mTuneConfirmationKeypadButton.setEnabled(true);
                    mTuneConfirmationKeypadButton.setSoundEffectsEnabled(true);
                    mTuneConfirmationKeypadButton.setTextColor(MediaUtils.getColorResource(
                            mContext, hmi.common.resources.R.color.color_numpad_bt_fg_text_color_1));
                    mTuneConfirmationKeypadButton.setBackground(MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.numpad_bt_bg));

                }
                mButtonLeftarrow.setEnabled(true);
                mButtonRightarrow.setEnabled(true);
                mButtonLeftarrow.setSoundEffectsEnabled(true);
                mButtonRightarrow.setSoundEffectsEnabled(true);
                drawable = MediaUtils.getImageResource(
                        mContext, hmi.common.resources.R.drawable.media_tune_bt_bg);
                mTuneConfirmationButton.setBackground(drawable);
                mTuneConfirmationButton.setEnabled(true);
                mTuneConfirmationButton.setClickable(true);


                // Display player previous white image from external apk
                if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    drawable = MediaUtils.getImageResource(
                            mContext, hmi.common.resources.R.drawable.ic_arrow_left_40);
                } else {
                    drawable = MediaUtils.getImageResource(
                            mContext, hmi.common.resources.R.drawable.ic_previous_80);
                }
                mButtonLeftarrow.setImageDrawable(drawable);
                mButtonLeftarrow.setBackground(MediaUtils.getImageResource(
                        mContext, hmi.common.resources.R.drawable.media_controller_bt_bg));

                // Display player next white image from external apk
                if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                            || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    drawable = MediaUtils.getImageResource(
                                mContext, hmi.common.resources.R.drawable.ic_arrow_right_40);
                } else {
                    drawable = MediaUtils.getImageResource(
                                mContext, hmi.common.resources.R.drawable.ic_forward_80);
                }
                mButtonRightarrow.setImageDrawable(drawable);
                mButtonRightarrow.setBackground(MediaUtils.getImageResource(
                        mContext, hmi.common.resources.R.drawable.media_controller_bt_bg));

                // Display button tune active image from external apk

                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.media_tune_bt_bg);
                mTuneConfirmationButton.setBackground(drawable);
                mTuneConfirmationButton.setSoundEffectsEnabled(true);
                mTuneText.setTextColor(MediaUtils.getColorResource(
                        mContext, hmi.common.resources.R.color.color_text_input_fg_text_color_1));

            } else {
                if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    mTuneConfirmationKeypadButton.setBackground(MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.numpad_bt_bg_disabled));
                    mTuneConfirmationKeypadButton.setSoundEffectsEnabled(false);
                    mTuneConfirmationKeypadButton.setTextColor(MediaUtils.getColorResource(
                            mContext, hmi.common.resources.R.color.color_numpad_bt_disabled_fg_text_color_1));
                }
                // Display player previous dark image from external apk
                if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    drawable = MediaUtils.getImageResource(
                            mContext, hmi.common.resources.R.drawable.ic_arrow_left_disabled_40);
                } else {
                    drawable = MediaUtils.getImageResource(
                            mContext, hmi.common.resources.R.drawable.ic_previous_disabled_80);
                }
                mButtonLeftarrow.setImageDrawable(drawable);
                mButtonLeftarrow.setBackground(MediaUtils.getImageResource(
                        mContext, hmi.common.resources.R.drawable.media_controller_bt_bg_disabled));

                // Display player next dark image from external apk
                if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    drawable = MediaUtils.getImageResource(
                                    mContext, hmi.common.resources.R.drawable.ic_arrow_right_disabled_40);
                } else {
                    drawable = MediaUtils.getImageResource(
                                    mContext, hmi.common.resources.R.drawable.ic_forward_disabled_80);
                }
                mButtonRightarrow.setImageDrawable(drawable);
                mButtonRightarrow.setBackground(MediaUtils.getImageResource(
                        mContext, hmi.common.resources.R.drawable.media_controller_bt_bg_disabled));
                mButtonLeftarrow.setSoundEffectsEnabled(false);
                mButtonRightarrow.setSoundEffectsEnabled(false);
                // Display button tune disabled image from external apk
                drawable = MediaUtils.getImageResource(
                        mContext, hmi.common.resources.R.drawable.media_tune_bt_bg_disabled);
                mTuneConfirmationButton.setBackground(drawable);
                mTuneConfirmationButton.setSoundEffectsEnabled(false);
                mTuneText.setTextColor(MediaUtils.getColorResource(
                        mContext, hmi.common.resources.R.color.color_text_input_fg_text_color_2));
            }
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Validate AM and FM frequency depending on the input
     * @param chanelFreq : channel frequency to be validated.
     * @return boolean : Determines the input frequency is valid or not.
     */
    private boolean isValidFrequency(int chanelFreq) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_FRAGMENT_VALID_FREQ, chanelFreq);
        int fmLowerFreq;
        int fmUpperFreq;
        if (mRadioPlaybackControlPresenter.getRegion()
                == RadioConstants.Region.REGION_VENDOR_EUROPE) {
            fmLowerFreq = mFmSettingInfo.getLowerFrequency() / RadioConstants.AM_SPACING;
            fmUpperFreq = mFmSettingInfo.getUpperFrequency() / RadioConstants.AM_SPACING;
        } else {
            fmLowerFreq = mFmSettingInfo.getLowerFrequency()
                    / RadioConstants.FM_STEP_SIZE;
            fmUpperFreq = mFmSettingInfo.getUpperFrequency()
                    / RadioConstants.FM_STEP_SIZE;
        }
        TraceLog.exitLog();
        return ((mCurrentBand == Constants.SourceType.RADIO_AM && mAmSettingInfo != null
                && (chanelFreq >= mAmSettingInfo.getLowerFrequency()
                && chanelFreq <= mAmSettingInfo.getUpperFrequency()))
                || (mCurrentBand == Constants.SourceType.RADIO_FM && mFmSettingInfo != null
                && (chanelFreq >= fmLowerFreq)
                && chanelFreq <= fmUpperFreq));
    }

    /**
     * @brief Validate tuner buttons,left,right and tune if entry is valid.
     * @param keypad : view.
     * @param enableNumbers : array to store the button tag.
     */
    private void enableNumbersInKeyBoard(View[] keypad, int[] enableNumbers) {
        TraceLog.entryLog();
        for (int enableId : enableNumbers) {
            for (View button : keypad) {
                int buttondId = Integer.parseInt(button.getTag().toString());
                if (enableId == buttondId) {
                    Button enabledBtn = (Button) button;
                    enabledBtn.setEnabled(true);
                    enabledBtn.setSoundEffectsEnabled(true);
                    enabledBtn.setTextColor(MediaUtils.getColorResource(
                            mContext, hmi.common.resources.R.color.color_numpad_bt_fg_text_color_1));
                    enabledBtn.setBackground(MediaUtils.getImageResource(
                            mContext, hmi.common.resources.R.drawable.numpad_bt_bg));
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle the system ui visibility
     */
    private void handleSystemUiVisibility() {
        TraceLog.entryLog();
        if (getDialog() != null && getDialog().getWindow() != null) {
            View decorView = getDialog().getWindow().getDecorView();
            decorView.setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | FullscreenSupport.MEAA_BARS_LOCK_FULLSCREEN);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "getDialog() is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear the flags.
     */
    private void clearFlags() {
        TraceLog.entryLog();
        if (getDialog() != null && getDialog().getWindow() != null) {
            mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_CLEAR_FLAGS);
            View decorView = getDialog().getWindow().getDecorView();
            decorView.setSystemUiVisibility(View.SYSTEM_UI_FLAG_VISIBLE);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "Dialog is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss dialog.
     */
    private void dismissDialog() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_DIRECT_TUNE_DISMISS);
        clearFlags();
        new Handler().post(() -> {
            Dialog dialog = getDialog();
            if (dialog != null && dialog.isShowing()) {
                dialog.dismiss();
                mRadioPlaybackControlPresenter.setCancelSeek(false);
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief  Interface to get station change.
     * @return IStationChange : return StationChange object.
     */
    public static IServiceCallBack getIServiceCallBack() {
        return sServiceCallBack;
    }

    /**
     * @brief This method is called to stop the timer when user releases long press or
     *        after passing through the entire band two times.
     */
    private void killTimer() {
        TraceLog.entryLog();
        // stop the timer, if it's not already null.
        if (mFastSeekTimer != null) {
            mFastSeekTimer.cancel();
            mFastSeekTimer = null;
            mRadioPlaybackControlPresenter.setCancelSeek(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when request for radio fast seek.
     * @param view : Object of the view.
     */
    private void onRadioFastSeekPressed(View view) {
        TraceLog.entryLog();
        mButtonBackspace.setEnabled(false);
        if (mAudioManager != null) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
        }
        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            mLinearBackButton.setBackground(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.numpad_bt_bg));
        }
        if (!(MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext))) {
            mLinearBackButton.setBackground(null);
        }
        mIsLongClickFastSeek = true;
        int viewId = view.getId();
        unMuteAudio();
        if (viewId == R.id.button_left_arrow) {
            mRadioPlaybackControlPresenter.setFastSeekProgress(true);
            mRadioPlaybackControlPresenter.tuneScan(RadioConstants.Direction.DIRECTION_DOWN,
                    RadioConstants.SeekMode.SEEK_MODE_NORMAL, true);
        } else if (viewId == R.id.button_right_arrow) {
            mRadioPlaybackControlPresenter.setFastSeekProgress(true);
            mRadioPlaybackControlPresenter.tuneScan(RadioConstants.Direction.DIRECTION_UP,
                    RadioConstants.SeekMode.SEEK_MODE_NORMAL, true);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "click event not handled");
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
        mTimer = new CountDownTimer(MediaConstants.KEYPAD_TIMER_MAX, MediaConstants
                .KEYPAD_TIMER_INTERVAL) {
            @Override
            public void onTick(long millisUntilFinished) {
                onClickErase();
            }

            @Override
            public void onFinish() {
                // Not handled
            }
        };
        TraceLog.log(Log.INFO, RadioConstants.TAG, "mTimer not null");
        mTimer.start();

        TraceLog.exitLog();
    }

    /**
     * @brief Method to set instance of Radio playback control fragment.
     * @param radioPlaybackControlFragment : Instance of radio playback control fragment.
     */
    public void setPlaybackControlInstance(IServiceCallBack radioPlaybackControlFragment) {
        mRadioPlaybackControlFragment = radioPlaybackControlFragment;
    }

    /**
     * @brief Interface of click listener.
     */
    public interface IServiceCallBack {

        /**
         * @brief StationChange listener.
         * @param stationInfo : object of stationInfo.
         */
        default void onStationChange(StationInfo stationInfo) {

        }

        /**
         * @brief Method to get the listener of preset button pressed.
         * @param index : Highlight index of preset.
         */
        default void onPresetButtonPressed(int index) {

        }

        /**
         * @brief Method is used to notify band change.
         * @param sourceStateInfo : object of SourceStateInfo class.
         */
        default void onWaveBandChanged(SourceStateInfo sourceStateInfo) {

        }

        /**
         * @brief Method to notify the dismiss of direct tune fragment.
         */
        default void onClose() {

        }
    }
}