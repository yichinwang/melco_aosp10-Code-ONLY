/**
 * @file EqualizerSettingsFragment.java
 * @brief EqualizerSettingsFragment loads view for Equalizer Settings.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Nagarjuna
 */

package com.mitsubishielectric.ahu.app.vehicle.presentation.view.settings.audio;

import android.content.Context;
import android.graphics.Point;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.vehicle.BaseActivity;
import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.view.EqualizerController;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.Locale;


/**
 * @brief Implementation for EqualizerSettingsFragment class.
   Equalizer fragment contains the equalizer settings like Bass,Middle and Treble
   and also extends MediaBaseFragment class.
 */
public class EqualizerSettingsFragment extends Fragment implements
        SeekBar.OnSeekBarChangeListener, View.OnTouchListener, View.OnClickListener,
        IAudioSettingsView, IRootUpdater, EqualizerController.EqualizerInteractionListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = VehicleHmiConstants.TAG;

    /**
     * Variable to store progress format.
     */
    private static final String PROGRESS_TEXT_FORMAT = "+%d";

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * Variable to store the progress value for bass.
     */
    private int mBassProgressChangedValue = VehicleHmiConstants.EQUALIZER_MINVAL;
    /**
     * Variable to store the progress value for middle.
     */
    private int mMiddleProgressChangedValue = VehicleHmiConstants.EQUALIZER_MINVAL;
    /**
     * Variable to store the progress value for treble.
     */
    private int mTrebleProgressChangedValue = VehicleHmiConstants.EQUALIZER_MINVAL;
    /**
     * Seekbar to adjust volume for bass.
     */
    private SeekBar mSeekbarBass;
    /**
     * Seekbar to adjust volume for middle.
     */
    private SeekBar mSeekbarMiddle;
    /**
     * Seekbar to adjust volume for treble.
     */
    private SeekBar mSeekbarTreble;
    /**
     * Button to increase volume for bass.
     */
    private LinearLayout mLlBass;
    /**
     * Button to increase volume for bass.
     */
    private LinearLayout mLlMiddle;
    /**
     * Button to increase volume for bass.
     */
    private LinearLayout mLlTreble;
    /**
     * Button to increase volume for bass.
     */
    private ImageView mButtonBassIncrement;
    /**
     * Button to increase volume for bass parent view.
     */
    private ImageView mButtonBassIncrementParentView;
    /**
     * Button to decrease volume for bass.
     */
    private ImageView mButtonBassDecrement;
    /**
     * Button to decrease volume for bass parent view.
     */
    private ImageView mButtonBassDecrementParentView;
    /**
     * Button to increase volume for middle.
     */
    private ImageView mButtonMiddleIncrement;
    /**
     * Button to increase volume for middle parent view.
     */
    private ImageView mButtonMiddleIncrementParentView;
    /**
     * Button to decrease volume for middle.
     */
    private ImageView mButtonMiddleDecrement;
    /**
     * Button to decrease volume for middle parent view.
     */
    private ImageView mButtonMiddleDecrementParentView;
    /**
     * Button to increase volume for treble.
     */
    private ImageView mButtonTrebleIncrement;
    /**
     * Button to increase volume for treble parent view.
     */
    private ImageView mButtonTrebleIncrementParentView;
    /**
     * Button to decrease volume for treble.
     */
    private ImageView mButtonTrebleDecrement;
    /**
     * Button to decrease volume for treble parent view.
     */
    private ImageView mButtonTrebleDecrementParentView;
    /**
     * TextView to display volume for bass.
     */
    private TextView mTextViewBass;
    /**
     * TextView to display volume for middle.
     */
    private TextView mTextViewMiddle;
    /**
     * TextView to display volume for treble.
     */
    private TextView mTextViewTreble;
    /**
     * TextView to display equalizer title.
     */
    private TextView mTextViewScreenTitle;
    /**
     * To identify the long press.
     */
    private boolean mTouched;
    /**
     * To hold the time when touch id.
     */
    private int mTouchedId;

    /**
     * Variable to store back button image.
     */
    private ImageView mBtnBackButton;

    /**
     * To store runnable action.
     */
    private Runnable mAction;
    /**
     * To store handler.
     */
    private Handler mHandlerInstance = new Handler();

    /**
     * Variable to store inflated view context.
     */
    private View mInflatedView;

    /**
     * Variable to hold the instance of Util class
     */
    private Util mUtil;

    /**
     * Header layout
     */
    private View mLayoutHeader;

    /**
     * Equalizer controller Bass
     */
    private EqualizerController mEqualizerControllerBass;

    /**
     * To store coordinates of a view.
     */
    private Point mSeekStartPoint;

    /**
     * Variable to store progressbar touch status.
     */
    private boolean mTouchOutside;

    /**
     * Equalizer controller middle
     */
    private EqualizerController mEqualizerControllerMiddle;

    /**
     * Application Context.
     */
    private Context mContext;
    /**
     * Equalizer controller treble
     */
    private EqualizerController mEqualizerControllerTreble;

    /**
     * Variable to store screen size
     */
    private int mScreenSize;

    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager
            = ExternalInputKeyServiceInterfaceManager.getInstance();

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Instance of VehicleSettingsDetailPresenter.
     */
    private VehicleSettingsDetailPresenter mVehicleSettingsDetailPresenter =
            new VehicleSettingsDetailPresenter(null, this);

    /**
     * @param inflater           : object of LayoutInflater.
     * @param container          : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : current view instance.
     * @brief Fragment life cycle method onCreateView.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        mInflatedView = (View) inflater.inflate(R.layout.fragment_equalizer_settings, container, false);
        mContext = mInflatedView.getContext();
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        mUtil = new Util();
        initViews();
        if (mScreenSize != CommonControlConstants.ScreenSize.SEVEN_INCH && mLayoutHeader != null) {
            mLayoutHeader.setVisibility(View.GONE);
        }
        updateView();
        TraceLog.exitLog();
        return mInflatedView;
    }

    /**
     * @param view : object of View.
     * @brief Click listeners of the class.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int btnId = view.getId();
        if (btnId == R.id.image_back_button) {
            subscribeExternalKeyListner();
            if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                mVehicleSettingsDetailPresenter.setBackButtonPressed();
            }
            mVehicleSettingsDetailPresenter.updateView();
        }
        TraceLog.exitLog();
    }

    /**
     * @param seekBar  : object of Seekbar.
     * @param progress : current progress of seekbar.
     * @param fromUser : boolean value, True if the progress change was initiated by the user.
     * @brief Callback methods to listen seek bar progress change.
     */
    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        TraceLog.entryLog();
        if (fromUser) {
            int currentProgress = progress + VehicleHmiConstants.EQUALIZER_MINVAL;
            updateText(seekBar.getId(), currentProgress, true);
            setValues(seekBar.getId(), currentProgress, true);
            TraceLog.log(Log.INFO, TAG, "onProgressChanged" + currentProgress);
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_EQUALIZER_ON_PROGRESS_CHANGE, currentProgress);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Initialize views
     */
    private void initViews() {
        mTextViewScreenTitle = mInflatedView.findViewById(R.id.text_settings_item_title);
        mBtnBackButton = mInflatedView.findViewById(R.id.image_back_button);
        mTextViewBass = mInflatedView.findViewById(R.id.text_bass_progress);
        mTextViewMiddle = mInflatedView.findViewById(R.id.text_middle_progress);
        mTextViewTreble = mInflatedView.findViewById(R.id.text_treble_progress);
        mLayoutHeader = mInflatedView.findViewById(R.id.frame_layout_settings_common_title);

        TextView bassTitle = mInflatedView.findViewById(R.id.tvBass);
        TextView middleTitle = mInflatedView.findViewById(R.id.tvMiddle);
        TextView trebleTitle = mInflatedView.findViewById(R.id.tvTreble);
        bassTitle.setText(Util.getStringResource(mInflatedView.getContext(),
                UiResourceConstant.CONST_EQUALIZER_SETTING_BASE_TEXT));
        middleTitle.setText(Util.getStringResource(mInflatedView.getContext(),
                UiResourceConstant.CONST_EQUALIZER_SETTING_MIDDLE_TEXT));
        trebleTitle.setText(Util.getStringResource(mInflatedView.getContext(),
                UiResourceConstant.CONST_EQUALIZER_SETTING_TREBLE_TEXT));
        if (mBtnBackButton != null) {
            mBtnBackButton.setOnClickListener(this);
        }
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR || mScreenSize
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mEqualizerControllerBass = mInflatedView.findViewById(R.id.eq_settings_bass);
            mEqualizerControllerMiddle = mInflatedView.findViewById(R.id.eq_settings_middle);
            mEqualizerControllerTreble = mInflatedView.findViewById(R.id.eq_settings_treb);
            mEqualizerControllerBass.addValueChangeListener(this);
            mEqualizerControllerMiddle.addValueChangeListener(this);
            mEqualizerControllerTreble.addValueChangeListener(this);

        } else {
            mLlBass = mInflatedView.findViewById(R.id.ll_bass);
            mLlMiddle = mInflatedView.findViewById(R.id.ll_middle);
            mLlTreble = mInflatedView.findViewById(R.id.ll_treble);
            mButtonBassIncrement = mInflatedView.findViewById(R.id.button_increment_bass);
            mButtonMiddleIncrement = mInflatedView.findViewById(R.id.button_increment_middle);
            mButtonTrebleIncrement = mInflatedView.findViewById(R.id.button_increment_treble);
            mButtonBassDecrement = mInflatedView.findViewById(R.id.button_decrement_bass);
            mButtonMiddleDecrement = mInflatedView.findViewById(R.id.button_decrement_middle);
            mButtonTrebleDecrement = mInflatedView.findViewById(R.id.button_decrement_treble);
            mButtonBassIncrementParentView = mInflatedView.findViewById(R.id.button_increment_bass_parent_view);
            mButtonBassDecrementParentView = mInflatedView.findViewById(R.id.button_decrement_bass_parent_view);
            mButtonMiddleIncrementParentView = mInflatedView.findViewById(R.id.button_increment_middle_parent_view);
            mButtonMiddleDecrementParentView = mInflatedView.findViewById(R.id.button_decrement_middle_parent_view);
            mButtonTrebleIncrementParentView = mInflatedView.findViewById(R.id.button_increment_treble_parent_view);
            mButtonTrebleDecrementParentView = mInflatedView.findViewById(R.id.button_decrement_treble_parent_view);



            mSeekbarBass = mInflatedView.findViewById(R.id.seekbar_bass);
            mSeekbarMiddle = mInflatedView.findViewById(R.id.seekbar_middle);
            mSeekbarTreble = mInflatedView.findViewById(R.id.seekbar_treble);
            mSeekbarBass.setThumb(Util.getImageFromResourceManager(mInflatedView.getContext(),
                    UiResourceConstant.IC_EQUALIZER_SEEK_THUMB));
            mSeekbarMiddle.setThumb(Util.getImageFromResourceManager(mInflatedView.getContext(),
                    UiResourceConstant.IC_EQUALIZER_SEEK_THUMB));
            mSeekbarTreble.setThumb(Util.getImageFromResourceManager(mInflatedView.getContext(),
                    UiResourceConstant.IC_EQUALIZER_SEEK_THUMB));
            mSeekbarBass.setThumbOffset(VehicleHmiConstants.SEEKBAR_THUMB_OFFSET);
            mSeekbarMiddle.setThumbOffset(VehicleHmiConstants.SEEKBAR_THUMB_OFFSET);
            mSeekbarTreble.setThumbOffset(VehicleHmiConstants.SEEKBAR_THUMB_OFFSET);

            mSeekbarBass.setOnSeekBarChangeListener(this);
            mSeekbarMiddle.setOnSeekBarChangeListener(this);
            mSeekbarTreble.setOnSeekBarChangeListener(this);
            mButtonBassIncrement.setOnTouchListener(this);
            mButtonMiddleIncrement.setOnTouchListener(this);
            mButtonTrebleIncrement.setOnTouchListener(this);
            mButtonBassDecrement.setOnTouchListener(this);
            mButtonMiddleDecrement.setOnTouchListener(this);
            mButtonTrebleDecrement.setOnTouchListener(this);
            mButtonBassIncrement.setOnClickListener(this);
            mButtonMiddleIncrement.setOnClickListener(this);
            mButtonTrebleIncrement.setOnClickListener(this);
            mButtonBassDecrement.setOnClickListener(this);
            mButtonMiddleDecrement.setOnClickListener(this);
            mButtonTrebleDecrement.setOnClickListener(this);
            mButtonBassIncrementParentView.setOnTouchListener((v, event) -> mButtonBassIncrement
                    .dispatchTouchEvent(event));
            mButtonBassDecrementParentView.setOnTouchListener((v, event) -> mButtonBassDecrement
                    .dispatchTouchEvent(event));
            mButtonMiddleIncrementParentView.setOnTouchListener((v, event) -> mButtonMiddleIncrement
                    .dispatchTouchEvent(event));
            mButtonMiddleDecrementParentView.setOnTouchListener((v, event) -> mButtonMiddleDecrement
                    .dispatchTouchEvent(event));
            mButtonTrebleIncrementParentView.setOnTouchListener((v, event) -> mButtonTrebleIncrement
                    .dispatchTouchEvent(event));
            mButtonTrebleDecrementParentView.setOnTouchListener((v, event) -> mButtonTrebleDecrement
                    .dispatchTouchEvent(event));


            int minBorder = 0;
            int maxBorder = 0;
            if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                minBorder = 235;
                maxBorder = 326;
            } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                minBorder = 243;
                maxBorder = 353;
            } else {
                minBorder = 354;
                maxBorder = 454;
            }
            mSeekStartPoint = getCoordinateOfView(mSeekbarBass);
            setTouchListener(mSeekbarBass, mLlBass, minBorder, maxBorder);
            setTouchListener(mSeekbarMiddle, mLlMiddle, minBorder, maxBorder);
            setTouchListener(mSeekbarTreble, mLlTreble, minBorder, maxBorder);
        }
    }

    /**
     *  @brief Method to get coordinates of view.
     */
    private Point getCoordinateOfView(View view) {
        int[] location = new int[2];
        view.getLocationInWindow(location);
        int x = location[0];
        int y = location[1];
        return new Point(x, y);
    }

    /**
     * @param seekBar   : object of Seekbar.
     * @param view      : object of view.
     * @param minBorder : object of minBorder.
     * @param maxBorder : object of maxBorder.
     * @brief method to set touch listener.
     */
    public void setTouchListener(SeekBar seekBar, LinearLayout view, int minBorder, int maxBorder) {
        seekBar.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        if (event.getX() > minBorder && event.getX() < maxBorder) {
                            view.performClick();
                            view.setPressed(true);
                        }
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        view.setPressed(false);
                        mTouchOutside = false;
                        break;
                    case MotionEvent.ACTION_MOVE:
                        if (event.getY() < mSeekStartPoint.y
                                || event.getY() > mSeekStartPoint.y + mSeekbarBass.getHeight()
                                || event.getX() < mSeekStartPoint.x
                                || event.getX() > mSeekStartPoint.x + mSeekbarBass.getWidth()) {
                            mTouchOutside = true;
                            event.setAction(MotionEvent.ACTION_CANCEL);
                            getActivity().dispatchTouchEvent(event);
                        }
                        break;
                    default:
                        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_EVENT_ACTION_NOT_HANDLED);
                        break;
                }
                return mTouchOutside;
            }
        });
    }

    /**
     * @param seekBar : object of Seekbar.
     * @brief Callback method to listen seek bar start tracking change.
     */
    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @param seekBar : object of Seekbar.
     * @brief Callback method to listen seek bar stop tracking change.
     */
    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
        TraceLog.entryLog();
        int progress = seekBar.getProgress() + VehicleHmiConstants.EQUALIZER_MINVAL;
        setValues(seekBar.getId(), progress, false);
        TraceLog.exitLog();
    }

    /**
     * @param v     : object of View.
     * @param event : object of MotionEvent.
     * @brief Touch listeners of the class.
     */
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        TraceLog.entryLog();
        if (mAction == null) {
            mAction = new Runnable() {
                @Override
                public void run() {
                    findButtonAction(mTouchedId, true);
                    mHandlerInstance.postDelayed(this, VehicleHmiConstants.REPEAT_HANDLER_DELAY);
                }
            };
        }
        if (v.getId() == R.id.image_back_button) {
            subscribeExternalKeyListner();
            if (event.getAction() == MotionEvent.ACTION_UP) {
                if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                    mVehicleSettingsDetailPresenter.setBackButtonPressed();
                }
                mVehicleSettingsDetailPresenter.updateView();
            }
        } else {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TOUCHED);
                    mTouchedId = v.getId();
                    mTouched = true;
                    mHandlerInstance.postDelayed(mAction, VehicleHmiConstants.HANDLER_DELAY);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_RELEASED);
                    if (mTouched) {
                        findButtonAction(mTouchedId, false);
                    }
                    if (mHandlerInstance != null) {
                        mHandlerInstance.removeCallbacks(mAction);
                    }
                    mTouched = false;
                    break;
                default:
                    mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_EVENT_ACTION_NOT_HANDLED);
                    break;
            }
        }
        TraceLog.exitLog();
        return false;
    }

    /**
     * @param bass   : bass value.
     * @param middle : middle value.
     * @param terble : terble value.
     * @brief Method to updateEqualizerSettings.
     */
    public void updateEqualizerSettings(int bass, int middle, int terble) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "equalizerValues" + bass + middle + terble);
        mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_EQUALIZER_VALUE,
                new Integer[]{bass, middle, terble});

        if (isAdded()) {
            mBassProgressChangedValue = bass;
            mMiddleProgressChangedValue = middle;
            mTrebleProgressChangedValue = terble;
            mTextViewBass.setText(getDisplayText(mBassProgressChangedValue));
            mTextViewMiddle.setText(getDisplayText(mMiddleProgressChangedValue));
            mTextViewTreble.setText(getDisplayText(mTrebleProgressChangedValue));
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR || mScreenSize
                    == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                mEqualizerControllerBass.setEqualizerValue(mBassProgressChangedValue);
                mEqualizerControllerMiddle.setEqualizerValue(mMiddleProgressChangedValue);
                mEqualizerControllerTreble.setEqualizerValue(mTrebleProgressChangedValue);
            } else {
                // Setting equalizer volume in seekbar
                mSeekbarBass
                        .setProgress(mBassProgressChangedValue - VehicleHmiConstants.EQUALIZER_MINVAL);
                mSeekbarMiddle.setProgress(mMiddleProgressChangedValue
                        - VehicleHmiConstants.EQUALIZER_MINVAL);
                mTextViewMiddle.setText(getDisplayText(mMiddleProgressChangedValue));
                mSeekbarTreble.setProgress(mTrebleProgressChangedValue
                        - VehicleHmiConstants.EQUALIZER_MINVAL);

            }
            validateButtons(R.id.button_increment_bass, mBassProgressChangedValue, false);
            validateButtons(R.id.button_increment_middle, mMiddleProgressChangedValue,
                    false);
            validateButtons(R.id.button_increment_treble, mTrebleProgressChangedValue,
                    false);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_EQUALIZER_FRAGMENT_NOT_ADDED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update equalizer view.
     */
    private void updateView() {
        TraceLog.entryLog();
        if (mTextViewScreenTitle != null) {
            mTextViewScreenTitle.setText(Util.getStringResource(getContext(),
                    UiResourceConstant.EQUALIZER));
        }
        updateEqualizerSettings(mVehicleSettingsDetailPresenter.getAudioSettings(
                VsmServiceInterfaceConstants.Kind.EQUALIZER_BASS),
                mVehicleSettingsDetailPresenter.getAudioSettings(VsmServiceInterfaceConstants.Kind
                        .EQUALIZER_MIDDLE), mVehicleSettingsDetailPresenter.getAudioSettings(
                        VsmServiceInterfaceConstants.Kind.EQUALIZER_TERBLE));
        TraceLog.exitLog();
    }

    /**
     * @param id     : button id.
     * @param action : To indicate touch or release.
     * @brief Method to identify button action based on + or- buttons.
     */
    private void findButtonAction(int id, boolean action) {
        TraceLog.entryLog();
        int slider = VehicleHmiConstants.ZERO_VALUE;
        int previousValue = VehicleHmiConstants.ZERO_VALUE;
        int modifiedVal = VehicleHmiConstants.ZERO_VALUE;
        if (id == R.id.button_increment_bass) {
            slider = R.id.seekbar_bass;
            previousValue = mBassProgressChangedValue;
            modifiedVal = increment(mBassProgressChangedValue);

        } else if (id == R.id.button_increment_middle) {
            slider = R.id.seekbar_middle;
            previousValue = mMiddleProgressChangedValue;
            modifiedVal = increment(mMiddleProgressChangedValue);

        } else if (id == R.id.button_increment_treble) {
            slider = R.id.seekbar_treble;
            previousValue = mTrebleProgressChangedValue;
            modifiedVal = increment(mTrebleProgressChangedValue);

        } else if (id == R.id.button_decrement_bass) {
            slider = R.id.seekbar_bass;
            previousValue = mBassProgressChangedValue;
            modifiedVal = decrement(mBassProgressChangedValue);

        } else if (id == R.id.button_decrement_middle) {
            slider = R.id.seekbar_middle;
            previousValue = mMiddleProgressChangedValue;
            modifiedVal = decrement(mMiddleProgressChangedValue);

        } else if (id == R.id.button_decrement_treble) {
            slider = R.id.seekbar_treble;
            previousValue = mTrebleProgressChangedValue;
            modifiedVal = decrement(mTrebleProgressChangedValue);

        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_EQUALIZER_FRAGMENT_INVALID_TOUCH_EVENT);
        }
        if (slider != VehicleHmiConstants.ZERO_VALUE) {
            updateProgress(slider, modifiedVal);
            setValues(slider, modifiedVal, action);
        }  else {
            validateButtons(id, modifiedVal, false);
        }
        playTone(modifiedVal, previousValue);
        TraceLog.exitLog();
    }

    /**
     * @param id     : slider id.
     * @param value  : new slider values.
     * @param action : keyevent up or down.
     * @brief Method to call service events based on slider.
     */
    private void setValues(int id, int value, boolean action) {
        TraceLog.entryLog();

        if (action) {
            return;
        }

        if (id == R.id.seekbar_bass) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_BASS, value);
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .EQUALIZER_BASS, value);
        } else if (id == R.id.seekbar_middle) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MIDDLE, +value);
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .EQUALIZER_MIDDLE, value);
        } else if (id == R.id.seekbar_treble) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TREBLE, +value);
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .EQUALIZER_TERBLE, value);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_INVALID_SETVALUE_ID);
        }
        TraceLog.exitLog();
    }

    /**
     * @param value : int value to be incremented.
     * @brief Incrementing volume.
     */
    private int increment(int value) {
        TraceLog.entryLog();
        int val = value;
        if (val < VehicleHmiConstants.EQUALIZER_MAXVAL) {
            val++;
        }
        TraceLog.exitLog();
        return val;
    }

    /**
     * @param value : int value to be decremented.
     * @brief Decrementing volume.
     */
    private int decrement(int value) {
        TraceLog.entryLog();
        int val = value;
        if (val > VehicleHmiConstants.EQUALIZER_MINVAL) {
            val--;
        }
        TraceLog.exitLog();
        return val;
    }

    /**
     * @param id    : id of seekbar.
     * @param value : int value.
     * @brief Update progress value in textview.
     */
    private void updateText(int id, int value, boolean isProgress) {
        TraceLog.entryLog();
        int buttonId = VehicleHmiConstants.ZERO_VALUE;
        if (id == R.id.seekbar_bass) {
            mBassProgressChangedValue = value;
            mTextViewBass.setText(getDisplayText(mBassProgressChangedValue));
            buttonId = R.id.button_increment_bass;

        } else if (id == R.id.seekbar_middle) {
            mMiddleProgressChangedValue = value;
            mTextViewMiddle.setText(getDisplayText(mMiddleProgressChangedValue));
            buttonId = R.id.button_increment_middle;

        } else if (id == R.id.seekbar_treble) {
            mTrebleProgressChangedValue = value;
            mTextViewTreble.setText(getDisplayText(mTrebleProgressChangedValue));
            buttonId = R.id.button_increment_treble;

        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_INVALID_UPDATE_ID);
        }
        validateButtons(buttonId, value, isProgress);
        TraceLog.exitLog();
    }

    /**
     * @param id    : id of seekbar.
     * @param value : int value.
     * @brief Update progress in seekbar.
     */
    private void updateProgress(int id, int value) {
        TraceLog.entryLog();
        updateText(id, value, false);
        if (id == R.id.seekbar_bass) {
            mSeekbarBass.setProgress(value - VehicleHmiConstants.EQUALIZER_MINVAL);
        } else if (id == R.id.seekbar_middle) {
            mSeekbarMiddle.setProgress(value - VehicleHmiConstants.EQUALIZER_MINVAL);
        } else if (id == R.id.seekbar_treble) {
            mSeekbarTreble.setProgress(value - VehicleHmiConstants.EQUALIZER_MINVAL);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_INVALID_PROGRESS_ID);
        }
        TraceLog.exitLog();
    }

    /**
     * @param progress : current progress.
     * @brief Get the progress value with its sign.
     */
    private String getDisplayText(int progress) {
        TraceLog.entryLog();
        String progressValue = (progress > VehicleHmiConstants.ZERO_VALUE)
                ? String.format(Locale.ENGLISH, PROGRESS_TEXT_FORMAT, progress)
                : Integer.toString(progress);
        TraceLog.exitLog();
        return progressValue;
    }

    /**
     * @brief Method to invoke onResume fragment.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mVehicleSettingsDetailPresenter.startObserver();
        unSubscribeExternalKeyListner();
        ExternalInputKeyServiceInterfaceManager.getInstance().setHardKeyBackPress(VehicleHmiConstants
                .SettingsViewId.EQUALIZER);
        TraceLog.exitLog();

    }

    /**
     * @brief Method to invoke onPause fragment.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        mVehicleSettingsDetailPresenter.stopObserver();
        if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            if (mExternalInputKeyServiceInterfaceManager != null) {
                mExternalInputKeyServiceInterfaceManager.setHardKeyBackPress(VehicleHmiConstants
                        .SettingsViewId.VEHICLE_SETTINGS_LIST_VIEW);
            }
        }
        TraceLog.exitLog();
        super.onPause();
    }

    /**
     * @param id    : Property Id.
     * @param value : Updated value.
     * @brief Method to update the value when notify called from service.
     */
    @Override
    public void updateAudioSettingValue(int id, int value) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (id == VsmServiceInterfaceConstants.Kind.EQUALIZER_BASS
                    || id == VsmServiceInterfaceConstants.Kind.EQUALIZER_MIDDLE
                    || id == VsmServiceInterfaceConstants.Kind.EQUALIZER_TERBLE) {
                updateView();
            } else {
                mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_EQUALIZER_ID_NOT_MATCHED);
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_UPDATE_EQUALIZER_FRAGMENT_NOT_ADDED);

        }
        TraceLog.exitLog();
    }

    @Override
    public void onBackKeyPress() {
        Log.d("EQUALIZZER", "OnBackpress");
        subscribeExternalKeyListner();
        mVehicleSettingsDetailPresenter.updateView();
    }

    /**
     * @param context : Context instance
     * @brief Method to set Root Updater to BaseActivity.
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof BaseActivity) {
            ((BaseActivity) context).setRootUpdater(this);
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_NULL, "Not an Instance");
        }
    }

    /**
     * @brief Method to update root view.
     */
    @Override
    public void onRootViewUpdate() {
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ON_THEMECHANGED, "RootView Updated");
    }

    /**
     * @param value : equalizer changed value
     * @param view  : current view
     * @brief - Callback for Equalizer value change
     */
    @Override
    public void onValueChange(int value, View view) {
        if (view.getId() == R.id.eq_settings_bass) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "onValueChange bass : " + value
                            + " mBassProgressChangedValue : " + mBassProgressChangedValue);
            if (mBassProgressChangedValue != value) {
                mBassProgressChangedValue = value;
                mTextViewBass.setText(getDisplayText(mBassProgressChangedValue));
                mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                        .EQUALIZER_BASS, value);
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                        "onValueChange base value is same " + value);
            }
        } else if (view.getId() == R.id.eq_settings_middle) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "onValueChange middle : " + value
                            + " mMiddleProgressChangedValue : " + mMiddleProgressChangedValue);
            if (mMiddleProgressChangedValue != value) {
                mMiddleProgressChangedValue = value;
                mTextViewMiddle.setText(getDisplayText(mMiddleProgressChangedValue));
                mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                        .EQUALIZER_MIDDLE, value);
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                        "onValueChange middle value is same " + value);
            }
        } else if (view.getId() == R.id.eq_settings_treb) {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "onValueChange treble : " + value
                            + " mTrebleProgressChangedValue : " + mTrebleProgressChangedValue);
            if (mTrebleProgressChangedValue != value) {
                mTrebleProgressChangedValue = value;
                mTextViewTreble.setText(getDisplayText(mTrebleProgressChangedValue));
                mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                        .EQUALIZER_TERBLE, value);
            } else {
                TraceLog.log(Log.WARN, VehicleHmiConstants.TAG,
                        "onValueChange treble value is same " + value);
            }
        } else {
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "onValueChange: Unknown ViewId");
        }
    }

    /**
     * @brief Invokes the onDestroy method
     */
    @Override
    public void onDestroy() {
        mVehicleSettingsDetailPresenter = null;
        mLoggerInstance = null;
        super.onDestroy();
    }
    /**
     *@brief Method to unsubscribe tune knob
     */

    private void unSubscribeExternalKeyListner() {
        TraceLog.entryLog();
        if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            if (mExternalInputKeyServiceInterfaceManager != null) {
                mExternalInputKeyServiceInterfaceManager.unSubscribeExternalKeyPress();
                mExternalInputKeyServiceInterfaceManager.subscribeBackKeyPress();
            }
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "unsubscribed external key manager");
        }
        TraceLog.exitLog();
    }
    /**
     *@brief Method to subscribe tune knob
     */

    private void subscribeExternalKeyListner() {
        TraceLog.entryLog();
        if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
            if (mExternalInputKeyServiceInterfaceManager != null) {
                mExternalInputKeyServiceInterfaceManager.subscribeExternalKeyPress();
                mExternalInputKeyServiceInterfaceManager.unSubScribeBackPress();
            }
            TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                    "subscribed external key manager");
        }
        TraceLog.exitLog();
    }

    /**
     * @param modifiedValue Integer modified value.
     * @return return boolean true if value is minimum.
     * @brief Method to check value is minimum.
     */
    private boolean isMinimum(int modifiedValue) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return (Math.abs(modifiedValue - VehicleHmiConstants.EQUALIZER_MINVAL)
                == VehicleHmiConstants.ZERO_VALUE);
    }

    /**
     * @param modifiedValue Integer modified value.
     * @return return boolean true if value is maximum.
     * @brief Method to check value is maximum.
     */
    private boolean isMaximum(int modifiedValue) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return (Math.abs(modifiedValue - VehicleHmiConstants.EQUALIZER_MAXVAL)
                == VehicleHmiConstants.ZERO_VALUE);
    }

    /**
     * @param view        Image view button.
     * @param isIncrement boolean is increment or decrement.
     * @brief Method to update enabled buttons based on screen variant.
     */
    private void updateEnabledButtons(ImageView view, boolean isIncrement) {
        if (isIncrement) {
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_plus_24);
            } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_plus_40);
            } else if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_plus_56);
            } else {
                TraceLog.log(Log.INFO, TAG, " invalid screen variant ");
            }
        } else {
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_minus_24);
            } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_minus_40);
            } else if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_minus_56);
            } else {
                TraceLog.log(Log.INFO, TAG, " invalid screen variant ");
            }
        }
    }

    /**
     * @param view        Image view button.
     * @param isIncrement boolean is increment or decrement.
     * @brief Method to update disabled buttons based on screen variant.
     */
    private void updateDisabledButtons(ImageView view, boolean isIncrement) {
        if (isIncrement) {
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_plus_disabled_24);
            } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_plus_disabled_40);
            } else if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_plus_disabled_56);
            } else {
                TraceLog.log(Log.INFO, TAG, " invalid screen variant ");
            }
        } else {
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_minus_disabled_24);
            } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_minus_disabled_40);
            } else if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_minus_disabled_56);
            } else {
                TraceLog.log(Log.INFO, TAG, " invalid screen variant ");
            }
        }
    }

    /**
     * @param id            Integer view id.
     * @param modifiedValue Integer modified value.
     * @param isProgress    progress change or not.
     * @brief Method to update plus and minus button images based on upper and lower limit.
     */
    private void validateButtons(int id, int modifiedValue, boolean isProgress) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, " validateButtons modifiedValue : " + modifiedValue);
        ImageView increment = null;
        ImageView decrement = null;
        if (id == R.id.button_increment_bass
                || id == R.id.button_decrement_bass) {
            increment = mButtonBassIncrement;
            decrement = mButtonBassDecrement;
        } else if (id == R.id.button_increment_middle
                || id == R.id.button_decrement_middle) {
            increment = mButtonMiddleIncrement;
            decrement = mButtonMiddleDecrement;
        } else if (id == R.id.button_increment_treble
                || id == R.id.button_decrement_treble) {
            increment = mButtonTrebleIncrement;
            decrement = mButtonTrebleDecrement;
        } else {
            TraceLog.log(Log.INFO, TAG, " validateButtons modifiedValue : "
                    + modifiedValue);
        }
        if (increment != null && decrement != null) {
            if (isMinimum(modifiedValue)) {
                enableDisableView(decrement,
                        VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE, VehicleHmiConstants
                                .CONSTANT_BOOLEAN_FALSE);
                if (isProgress) {
                    enableDisableView(increment,
                            VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE, VehicleHmiConstants
                                    .CONSTANT_BOOLEAN_TRUE);
                }
            } else if (isMaximum(modifiedValue)) {
                enableDisableView(increment,
                        VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE, VehicleHmiConstants
                                .CONSTANT_BOOLEAN_TRUE);
                if (isProgress) {
                    enableDisableView(decrement,
                            VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE, VehicleHmiConstants
                                    .CONSTANT_BOOLEAN_FALSE);
                }
            } else {
                enableDisableView(decrement,
                        VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE, VehicleHmiConstants
                                .CONSTANT_BOOLEAN_FALSE);
                enableDisableView(increment,
                        VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE, VehicleHmiConstants
                                .CONSTANT_BOOLEAN_TRUE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param view        Image view button.
     * @param isEnabled   boolean is enabled or not.
     * @param isIncrement boolean is increment or decrement.
     * @brief Method to enable or disable view state.
     */
    private void enableDisableView(ImageView view, boolean isEnabled,
                                   boolean isIncrement) {
        TraceLog.log(Log.INFO, TAG, " enableDisableView : isEnabled "
                + isEnabled + "isIncrement : " + isIncrement);
        if (isEnabled) {
            updateEnabledButtons(view, isIncrement);
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                view.setBackground(Util.getImageResource(mContext,
                        hmi.common.resources.R.drawable.common_image_selector));
                ((LinearLayout) view.getParent()).setSoundEffectsEnabled(true);
            } else {
                view.setBackground(Util.getImageResource(mContext,
                        hmi.common.resources.R.drawable.volume_bar_bt_bg));
                ((RelativeLayout) view.getParent()).setSoundEffectsEnabled(true);
            }
            view.setSoundEffectsEnabled(true);
        } else {
            updateDisabledButtons(view, isIncrement);
            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                    || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                view.setBackground(Util.getImageResource(mContext,
                        hmi.common.resources.R.drawable.list_item_bt_1_bg_disabled));
                ((LinearLayout) view.getParent()).setSoundEffectsEnabled(false);
            } else {
                view.setBackground(Util.getImageResource(mContext,
                        hmi.common.resources.R.drawable.volume_bar_bt_bg_disabled));
                ((RelativeLayout) view.getParent()).setSoundEffectsEnabled(false);
            }
            view.setSoundEffectsEnabled(false);
        }
    }

    /**
     * @param modifiedVal   Integer modified value.
     * @param previousValue Integer previous value.
     * @brief Method to play confirmation tones.
     */
    private void playTone(int modifiedVal, int previousValue) {
        TraceLog.entryLog();
        if (previousValue == modifiedVal) {
            playConfirmationTone(AudioManager.FX_KEYPRESS_INVALID);
        } else {
            playConfirmationTone(AudioManager.FX_KEY_CLICK);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to play button press tone based on the tone type.
     * @param  toneType : Type of tone to be played.
     */
    public void playConfirmationTone(int toneType) {
        TraceLog.entryLog();
        if (mAudioManager != null) {
            mAudioManager.playSoundEffect(toneType);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief : Method override from EquilizerController
     * @param status To show action done
     */
    @Override
    public void onTouchEventAction(boolean status) {
        if (status) {
            playConfirmationTone(AudioManager.FX_KEY_CLICK);
        } else {
            playConfirmationTone(AudioManager.FX_KEYPRESS_INVALID);
        }
    }
}
