/**
 * @file        EqualizerSettingsFragment.java
 * @brief       This file contains the implementation of Equalizer
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Chandni Rinu
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_FALSE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_TRUE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;

import android.content.Context;

import android.graphics.Point;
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
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.CommonTouchListener;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.view.EqualizerController;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.EqualizerValues;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SoundSettingAdjust;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Locale;
import java.util.Objects;

/**
 * @brief   Implementation for EqualizerSettingsFragment class.
 *          Equalizer fragment contains the equalizer settings like Bass,Middle and Treble
 *          and also extends MediaBaseFragment class.
 */
public class EqualizerSettingsFragment extends Fragment implements
        SeekBar.OnSeekBarChangeListener, View.OnClickListener,
        EqualizerController.EqualizerInteractionListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * Variable to store progress format.
     */
    private static final String PROGRESS_TEXT_FORMAT = "+%d";

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to store the progress value for bass.
     */
    private int mBassProgressChangedValue = MediaConstants.EQUALIZER_MINVAL;
    /**
     * Variable to store the progress value for middle.
     */
    private int mMiddleProgressChangedValue = MediaConstants.EQUALIZER_MINVAL;
    /**
     * Variable to store the progress value for treble.
     */
    private int mTrebleProgressChangedValue = MediaConstants.EQUALIZER_MINVAL;
    /**
     * Variable to store the min value touch area for image button in 7 inch.
     */
    private int mMinValueSeven = 235;
    /**
     * Variable to store the max value touch area for image button in 7 inch.
     */
    private int mMaxValueSeven = 326;
    /**
     * Variable to store the min value touch area for image button in 10.25 inch.
     */
    private int mMinValueTptf = 345;
    /**
     * Variable to store the max value touch area for image button in 10.25 inch.
     */
    private int mMaxValueTptf = 412;
    /**
     * Variable to store the min value touch area for image button in 10.1P.
     */
    private int mMinValueTpop = 260;
    /**
     * Variable to store the min value touch area for image button in 10.1P.
     */
    private int mMaxValueTpop = 350;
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
    private ImageView mButtonBassIncrement;
    /**
     * Button to decrease volume for bass.
     */
    private ImageView mButtonBassDecrement;
    /**
     * Button to increase volume for middle.
     */
    private ImageView mButtonMiddleIncrement;
    /**
     * Button to decrease volume for middle.
     */
    private ImageView mButtonMiddleDecrement;
    /**
     * Button to increase volume for treble.
     */
    private ImageView mButtonTrebleIncrement;
    /**
     * Button to decrease volume for treble.
     */
    private ImageView mButtonTrebleDecrement;
    /**
     * Parent imageview to increase volume for bass.
     */
    private ImageView mButtonBassIncrementParent;
    /**
     * Parent imageview to decrease volume for bass.
     */
    private ImageView mButtonBassDecrementParent;
    /**
     * Parent imageview to increase volume for middle.
     */
    private ImageView mButtonMiddleIncrementParent;
    /**
     * Parent imageview to decrease volume for middle.
     */
    private ImageView mButtonMiddleDecrementParent;
    /**
     * Parent imageview to increase volume for treble.
     */
    private ImageView mButtonTrebleIncrementParent;
    /**
     * Parent imageview to decrease volume for treble.
     */
    private ImageView mButtonTrebleDecrementParent;
    /**
     * TextView to display volume for bass.
     */
    private TextView mTextViewBass;

    /**
     * TextView to display volume for bass.
     */
    private TextView mBassTitle;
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
     * Parent listener object of type ISettingsView.
     */
    @Nullable
    private ISettingsView mParentListener;
    /**
     * Variable for back button parent layout
     */
    private RelativeLayout mRelativeLayoutBackButton;
    /**
     * Variable for image button bass
     */
    private LinearLayout mLinearLayoutimageButtonBass;
    /**
     * Variable for image button middle
     */
    private LinearLayout mLinearLayoutimageButtonMiddle;
    /**
     * Variable for image button treble
     */
    private LinearLayout mLinearLayoutimageButtonTreble;
    /**
     * Variable to store SoundSettingAdjest structure.
     */
    private SoundSettingAdjust mSourceSettingsAdjest;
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
     * Variable to store context of current state object.
     */
    private Context mContext;

    /**
     * Variable to store Equaliser controller instance.
     */
    private EqualizerController mEqualizerControllerMiddle;

    /**
     * Variable to store Equaliser controller instance.
     */
    private EqualizerController mEqualizerControllerBass;

    /**
     * Variable to store Equaliser controller instance.
     */
    private EqualizerController mEqualizerControllerTreble;

    /**
     * To store coordinates of a view.
     */
    private Point mSeekStartPoint;

    /**
     * Variable to store progressbar touch status.
     */
    private boolean mTouchOutside;

    /**
     * @brief EqualizerSettingsFragment  Constructor.
     */
    public EqualizerSettingsFragment() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                EqualizerSettingsFragment.class.getSimpleName());
        TraceLog.exitLog();
    }

    /**
     * @param inflater           : object of LayoutInflater.
     * @param container          : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : current view instance.
     * @brief Fragment life cycle method onCreateView.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        mInflatedView = inflater.inflate(R.layout.fragment_equalizer_settings, container, false);
        mContext = mInflatedView.getContext();
        mTextViewBass = mInflatedView.findViewById(R.id.text_bass_progress);
        mTextViewMiddle = mInflatedView.findViewById(R.id.text_middle_progress);
        mTextViewTreble = mInflatedView.findViewById(R.id.text_treble_progress);
        if (MediaUtils.isSeven(mContext)) {
            mTextViewScreenTitle = mInflatedView.findViewById(R.id.text_settings_item_title);
            mRelativeLayoutBackButton = mInflatedView.findViewById(R.id.relative_layout_back_button);
            mButtonBassIncrementParent = mInflatedView.findViewById(R.id.button_increment_bass_parent);
            mButtonMiddleIncrementParent = mInflatedView.findViewById(R.id.button_increment_middle_parent);
            mButtonTrebleIncrementParent = mInflatedView.findViewById(R.id.button_increment_treble_parent);
            mButtonBassDecrementParent = mInflatedView.findViewById(R.id.button_decrement_bass_parent);
            mButtonMiddleDecrementParent = mInflatedView.findViewById(R.id.button_decrement_middle_parent);
            mButtonTrebleDecrementParent = mInflatedView.findViewById(R.id.button_decrement_treble_parent);
            mRelativeLayoutBackButton.setOnClickListener(this);
            mButtonBassIncrementParent.setOnTouchListener((v, event) -> mButtonBassIncrement
                    .dispatchTouchEvent(event));
            mButtonBassDecrementParent.setOnTouchListener((v, event) -> mButtonBassDecrement
                    .dispatchTouchEvent(event));
            mButtonMiddleIncrementParent.setOnTouchListener((v, event) -> mButtonMiddleIncrement
                    .dispatchTouchEvent(event));
            mButtonMiddleDecrementParent.setOnTouchListener((v, event) -> mButtonMiddleDecrement
                    .dispatchTouchEvent(event));
            mButtonTrebleIncrementParent.setOnTouchListener((v, event) -> mButtonTrebleIncrement
                    .dispatchTouchEvent(event));
            mButtonTrebleDecrementParent.setOnTouchListener((v, event) -> mButtonTrebleDecrement
                    .dispatchTouchEvent(event));
        }
        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                || MediaUtils.isTenPointOneP(mContext)) {
            mSeekbarBass = mInflatedView.findViewById(R.id.seekbar_bass);
            mSeekbarMiddle = mInflatedView.findViewById(R.id.seekbar_middle);
            mSeekbarTreble = mInflatedView.findViewById(R.id.seekbar_treble);
            mButtonBassIncrement = mInflatedView.findViewById(R.id.button_increment_bass);
            mButtonMiddleIncrement = mInflatedView.findViewById(R.id.button_increment_middle);
            mButtonTrebleIncrement = mInflatedView.findViewById(R.id.button_increment_treble);
            mButtonBassDecrement = mInflatedView.findViewById(R.id.button_decrement_bass);
            mButtonMiddleDecrement = mInflatedView.findViewById(R.id.button_decrement_middle);
            mButtonTrebleDecrement = mInflatedView.findViewById(R.id.button_decrement_treble);
            mSeekbarBass.setThumb(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_equalizer_seek_thumb));
            mSeekbarMiddle.setThumb(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_equalizer_seek_thumb));
            mSeekbarTreble.setThumb(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_equalizer_seek_thumb));
            mSeekbarBass.setThumbOffset(MediaConstants.SEEKBAR_THUMB_OFFSET);
            mSeekbarMiddle.setThumbOffset(MediaConstants.SEEKBAR_THUMB_OFFSET);
            mSeekbarTreble.setThumbOffset(MediaConstants.SEEKBAR_THUMB_OFFSET);
            mSeekbarBass.setOnSeekBarChangeListener(this);
            mSeekbarMiddle.setOnSeekBarChangeListener(this);
            mSeekbarTreble.setOnSeekBarChangeListener(this);

            mLinearLayoutimageButtonBass = mInflatedView.findViewById(R.id.linear_layout_image_button_bass);
            mLinearLayoutimageButtonMiddle = mInflatedView.findViewById(R.id.linear_layout_image_button_middle);
            mLinearLayoutimageButtonTreble = mInflatedView.findViewById(R.id.linear_layout_image_button_treble);
            int minBorder;
            int maxBorder;
            if (MediaUtils.isSeven(mContext)) {
                minBorder = mMinValueSeven;
                maxBorder = mMaxValueSeven;
            } else if (MediaUtils.isTenPointTwoFive(mContext)) {
                minBorder = mMinValueTptf;
                maxBorder = mMaxValueTptf;
            } else {
                minBorder = mMinValueTpop;
                maxBorder = mMaxValueTpop;
            }

            //Since position is taken relative to parent, it is same for all seekbars.
            //Also since dimes are the same for all, only mSeekbarBass is considered here.
            mSeekStartPoint = getCoordinateOfView(mSeekbarBass);

            setTouchListener(mSeekbarBass, mLinearLayoutimageButtonBass, minBorder, maxBorder);
            setTouchListener(mSeekbarMiddle, mLinearLayoutimageButtonMiddle, minBorder, maxBorder);
            setTouchListener(mSeekbarTreble, mLinearLayoutimageButtonTreble, minBorder, maxBorder);

            mButtonBassIncrement.setOnTouchListener(new CommonTouchListener() {
                @Override
                public void onTouchAction(View view, MotionEvent event) {
                    touchEventHandler(view, event);
                }
            });
            mButtonMiddleIncrement.setOnTouchListener(new CommonTouchListener() {
                @Override
                public void onTouchAction(View view, MotionEvent event) {
                    touchEventHandler(view, event);
                }
            });
            mButtonTrebleIncrement.setOnTouchListener(new CommonTouchListener() {
                @Override
                public void onTouchAction(View view, MotionEvent event) {
                    touchEventHandler(view, event);
                }
            });
            mButtonBassDecrement.setOnTouchListener(new CommonTouchListener() {
                @Override
                public void onTouchAction(View view, MotionEvent event) {
                    touchEventHandler(view, event);
                }
            });
            mButtonMiddleDecrement.setOnTouchListener(new CommonTouchListener() {
                @Override
                public void onTouchAction(View view, MotionEvent event) {
                    touchEventHandler(view, event);
                }
            });
            mButtonTrebleDecrement.setOnTouchListener(new CommonTouchListener() {
                @Override
                public void onTouchAction(View view, MotionEvent event) {
                    touchEventHandler(view, event);
                }
            });
            mButtonBassIncrement.setOnClickListener(this);
            mButtonMiddleIncrement.setOnClickListener(this);
            mButtonTrebleIncrement.setOnClickListener(this);
            mButtonBassDecrement.setOnClickListener(this);
            mButtonMiddleDecrement.setOnClickListener(this);
            mButtonTrebleDecrement.setOnClickListener(this);
        } else {
            mEqualizerControllerMiddle = mInflatedView.findViewById(R.id.relative_layout_mid);
            mEqualizerControllerBass = mInflatedView.findViewById(R.id.relative_layout_bass);
            mEqualizerControllerTreble = mInflatedView.findViewById(R.id.relative_layout_treble);
            mEqualizerControllerTreble.addValueChangeListener(this);
            mEqualizerControllerBass.addValueChangeListener(this);
            mEqualizerControllerMiddle.addValueChangeListener(this);
        }

        mBassTitle = mInflatedView.findViewById(R.id.tvBass);
        mBassTitle.setText(MediaUtils.getStringResource(mInflatedView.getContext(),
                hmi.common.resources.R.string.vf_text_bass_text));
        TextView middleTitle = mInflatedView.findViewById(R.id.tvMiddle);
        TextView trebleTitle = mInflatedView.findViewById(R.id.tvTreble);
        middleTitle.setText(MediaUtils.getStringResource(mInflatedView.getContext(),
                hmi.common.resources.R.string.vf_text_middle_text));
        trebleTitle.setText(MediaUtils.getStringResource(mInflatedView.getContext(),
                hmi.common.resources.R.string.vf_text_treble_text));
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof ISettingsView) {
            mParentListener = (ISettingsView) parentFragment;
        } else {
            TraceLog.log(Log.ERROR, TAG, "Parent is not ISettingsView");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_EQU_SETTINGS_FRAG_ON_CREAT_VIEW_PARENT_NOT_ISETTING_VIEW);
        }
        updateView();
        TraceLog.exitLog();
        return mInflatedView;
    }

    @Override
    public void onResume() {
        super.onResume();
    }

    /**
     * @brief Method to destroy the view.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        TraceLog.log(Log.INFO, TAG, "onDestroy");
    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        super.onDetach();
        mFragmentLog.logOnDetach();
        mParentListener = null;
    }

    /**
     * @param view : object of View.
     * @brief Click listeners of the class.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int btnId = view.getId();
        if (btnId == R.id.relative_layout_back_button) {
            if (mParentListener != null) {
                mParentListener.onBackButtonSelected();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "EqualizerSettingsFragment onClick mParentListener");
            }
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
            int currentProgress = progress + MediaConstants.EQUALIZER_MINVAL;
            updateText(seekBar.getId(), currentProgress, CONST_TRUE);
            setValues(seekBar.getId(), currentProgress, true);
            TraceLog.log(Log.INFO, TAG, "onProgressChanged" + currentProgress);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EQU_SETTINGS_FRAG_PROGRESS_CHANGED, currentProgress);

        }
        TraceLog.exitLog();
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
        int progress = seekBar.getProgress() + MediaConstants.EQUALIZER_MINVAL;
        setValues(seekBar.getId(), progress, false);
        TraceLog.exitLog();
    }

    /**
     * @param view        : object of View.
     * @param motionEvent : motion event.
     * @brief Setting touch listeners of the class.
     */
    public void touchEventHandler(View view, MotionEvent motionEvent) {
        TraceLog.entryLog();
        if (view != null) {
            view.setSoundEffectsEnabled(false);
            if (mAction == null) {
                mAction = new Runnable() {
                    @Override
                    public void run() {
                        findButtonAction(mTouchedId, true);
                        mHandlerInstance.postDelayed(this, MediaConstants.REPEAT_HANDLER_DELAY);
                    }
                };
            }
            switch (motionEvent.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    TraceLog.log(Log.INFO, TAG, "Touched");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EQU_SETTINGS_FRAG_ON_TOUCH_TOUCHED);
                    mTouchedId = view.getId();
                    mTouched = true;
                    mHandlerInstance.postDelayed(mAction, MediaConstants.HANDLER_DELAY);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    TraceLog.log(Log.INFO, TAG, "Released");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EQU_SETTINGS_FRAG_ON_TOUCH_RELEASED);
                    if (mTouched) {
                        findButtonAction(mTouchedId, false);
                    }
                    if (mHandlerInstance != null) {
                        mHandlerInstance.removeCallbacks(mAction);
                    }
                    mTouched = false;
                    break;
                default:
                    TraceLog.log(Log.WARN, TAG, "Action not handled");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EQU_SETTINGS_FRAG_ON_TOUCH_ACTION_NOT_HANDLED);
                    break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param equalizerValues : Equalizer values.
     * @brief Method to updateEqualizerSettings.
     */
    public void updateEqualizerSettings(EqualizerValues equalizerValues) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (equalizerValues != null) {
                TraceLog.log(Log.INFO, TAG, "equalizerValues" + equalizerValues);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EQU_SETTINGS_FRAG_UPDATE_EQU_SETTINGS_EQU_VALUE,
                        equalizerValues.toString());
                mBassProgressChangedValue = equalizerValues.getBass();
                mMiddleProgressChangedValue = equalizerValues.getMiddle();
                mTrebleProgressChangedValue = equalizerValues.getTreble();
                // Setting equalizer volume in seekbar
                if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                        || MediaUtils.isTenPointOneP(mContext)) {
                    mSeekbarBass
                            .setProgress(mBassProgressChangedValue - MediaConstants.EQUALIZER_MINVAL);
                    mSeekbarMiddle.setProgress(mMiddleProgressChangedValue
                            - MediaConstants.EQUALIZER_MINVAL);
                    mSeekbarTreble.setProgress(mTrebleProgressChangedValue
                            - MediaConstants.EQUALIZER_MINVAL);
                }
                mTextViewBass.setText(getDisplayText(mBassProgressChangedValue));
                mTextViewMiddle.setText(getDisplayText(mMiddleProgressChangedValue));
                mTextViewTreble.setText(getDisplayText(mTrebleProgressChangedValue));
                if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                    if (mEqualizerControllerBass != null && mEqualizerControllerMiddle != null
                            && mEqualizerControllerTreble != null) {
                        mEqualizerControllerBass.setEqualizerValue(mBassProgressChangedValue);
                        mEqualizerControllerMiddle.setEqualizerValue(mMiddleProgressChangedValue);
                        mEqualizerControllerTreble.setEqualizerValue(mTrebleProgressChangedValue);
                    }
                }
                validateButtons(R.id.button_increment_bass, mBassProgressChangedValue, CONST_FALSE);
                validateButtons(R.id.button_increment_middle, mMiddleProgressChangedValue, CONST_FALSE);
                validateButtons(R.id.button_increment_treble, mTrebleProgressChangedValue, CONST_FALSE);
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_EQU_SETTINGS_FRAG_NOT_ADDED_UPDATE_EQU_SETTINGS);
        }
        TraceLog.exitLog();
    }

    /**
     * @param confirmationToneType : confirmation tone type
     * @brief Method to play confirmation tone
     */
    private void playConfirmationTone(int confirmationToneType) {
        if (mParentListener != null) {
            mParentListener.playConfirmationTone(confirmationToneType);
        }
    }

    /**
     * @param view : Object of view.
     * @return Point : coordinate points.
     * @brief Method to get coordinates of view.
     */
    private Point getCoordinateOfView(View view) {
        int[] location = new int[2];
        view.getLocationInWindow(location);
        int x = location[0];
        int y = location[1];
        return new Point(x, y);
    }

    /**
     * @brief Method to update equalizer view.
     */
    public void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            try {
                if (getContext() != null && MediaUtils.isSeven(getContext())) {
                    mTextViewScreenTitle.setText(MediaUtils.getStringResource(getContext(),
                            hmi.common.resources.R.string.vf_text_equalizer));
                }
            } catch (NoSuchFieldError nameException) {
                TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, nameException);
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_EQU_SETTINGS_FRAG_UPDATE_VIEW_EXCEPTN,
                        nameException.getMessage());
            }
            if (mParentListener != null) {
                EqualizerValues equalizerValues = mParentListener.getEqualizerSettings();
                updateEqualizerSettings(equalizerValues);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "EqualizerSettingsFragment updateView mParentListener");
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_EQU_SETTINGS_FRAG_NOT_ADDED_UPDATE_EQU_SETTINGS);
        }
        TraceLog.exitLog();
    }

    /**
     * @param id     : button id.
     * @param action : To indicate touch or release.
     * @brief Method to identify button action based on + or- buttons.
     */
    private void findButtonAction(int id, boolean action) {
        TraceLog.entryLog();
        int slider = MediaConstants.CONST_ZERO;
        int previousValue = MediaConstants.CONST_ZERO;
        int modifiedVal = MediaConstants.CONST_ZERO;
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
            TraceLog.log(Log.WARN, TAG, "invalid button touch listened");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_EQU_SETTINGS_FRAG_FIND_BTN_ACTION_INVALD_BTN_TOUCH);
        }
        if (slider != MediaConstants.CONST_ZERO) {
            updateProgress(slider, modifiedVal);
            setValues(slider, modifiedVal, action);
        } else {
            validateButtons(id, modifiedVal, Constants.CONST_FALSE);
        }
        playTone(modifiedVal, previousValue);
    }

    /**
     * @param id     : slider id.
     * @param value  : new slider values.
     * @param action : keyevent up or down.
     * @brief Method to call service events based on slider.
     */
    private void setValues(int id, int value, boolean action) {
        TraceLog.entryLog();
        if (mParentListener != null) {
            int keyEvent = MediaConstants.KeyEvents.UP_EVENT;
            if (action) {
                keyEvent = MediaConstants.KeyEvents.DOWN_EVENT;
            }
            mSourceSettingsAdjest = new SoundSettingAdjust(keyEvent, value);
            if (MediaUtils.isSeven(mContext)
                    || MediaUtils.isTenPointTwoFive(mContext)
                    || MediaUtils.isTenPointOneP(mContext)) {
                if (id == R.id.seekbar_bass) {
                    TraceLog.log(Log.INFO, TAG, "Bass :" + value);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EQU_SETTINGS_FRAG_SET_VALUE_BASS, value);
                    mParentListener.setEqualizerBassSettings(mSourceSettingsAdjest);
                } else if (id == R.id.seekbar_middle) {
                    TraceLog.log(Log.INFO, TAG, "Middle :" + value);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EQU_SETTINGS_FRAG_SET_VALUE_MIDDLE, value);
                    mParentListener.setEqualizerMiddleSettings(mSourceSettingsAdjest);
                } else if (id == R.id.seekbar_treble) {
                    TraceLog.log(Log.INFO, TAG, "Treble :" + value);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EQU_SETTINGS_FRAG_SET_VALUE_TREBLE, value);
                    mParentListener.setEqualizerTrebleSettings(mSourceSettingsAdjest);
                } else {
                    TraceLog.log(Log.INFO, TAG, "setValues SEVEN_INCH invalid id");
                }
            }
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                if (id == R.id.relative_layout_bass) {
                    TraceLog.log(Log.INFO, TAG, "Bass :" + value);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EQU_SETTINGS_FRAG_SET_VALUE_BASS, value);
                    mParentListener.setEqualizerBassSettings(mSourceSettingsAdjest);
                } else if (id == R.id.relative_layout_mid) {
                    TraceLog.log(Log.INFO, TAG, "Middle :" + value);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EQU_SETTINGS_FRAG_SET_VALUE_MIDDLE, value);
                    mParentListener.setEqualizerMiddleSettings(mSourceSettingsAdjest);
                } else if (id == R.id.relative_layout_treble) {
                    TraceLog.log(Log.INFO, TAG, "Treble :" + value);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EQU_SETTINGS_FRAG_SET_VALUE_TREBLE, value);
                    mParentListener.setEqualizerTrebleSettings(mSourceSettingsAdjest);
                } else {
                    TraceLog.log(Log.INFO, TAG, "setValues EIGHT_POINT_FOUR invalid id");
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "setValues: invalid id");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EQU_SETTINGS_FRAG_SET_VALUE_INVALD_ID);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "EqualizerSettingsFragment setValues mParentListener");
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
        if (val < MediaConstants.EQUALIZER_MAXVAL) {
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
        if (val > MediaConstants.EQUALIZER_MINVAL) {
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
        int buttonId = CONST_ZERO;
        if (id == R.id.seekbar_bass || id == R.id.relative_layout_bass) {
            mBassProgressChangedValue = value;
            mTextViewBass.setText(getDisplayText(mBassProgressChangedValue));
            buttonId = R.id.button_increment_bass;
        } else if (id == R.id.seekbar_middle || id == R.id.relative_layout_mid) {
            mMiddleProgressChangedValue = value;
            mTextViewMiddle.setText(getDisplayText(mMiddleProgressChangedValue));
            buttonId = R.id.button_increment_middle;
        } else if (id == R.id.seekbar_treble || id == R.id.relative_layout_treble) {
            mTrebleProgressChangedValue = value;
            mTextViewTreble.setText(getDisplayText(mTrebleProgressChangedValue));
            buttonId = R.id.button_increment_treble;
        } else {
            TraceLog.log(Log.WARN, TAG, "invalid id");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EQU_SETTINGS_FRAG_UPDATE_TXT_INVALD_ID);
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
        updateText(id, value, CONST_FALSE);
        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                || MediaUtils.isTenPointOneP(mContext)) {
            if (id == R.id.seekbar_bass) {
                mSeekbarBass.setProgress(value - MediaConstants.EQUALIZER_MINVAL);
            } else if (id == R.id.seekbar_middle) {
                mSeekbarMiddle.setProgress(value - MediaConstants.EQUALIZER_MINVAL);
            } else if (id == R.id.seekbar_treble) {
                mSeekbarTreble.setProgress(value - MediaConstants.EQUALIZER_MINVAL);
            } else {
                TraceLog.log(Log.WARN, TAG, "invalid id");
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_EQU_SETTINGS_FRAG_UPDATE_PROGRESS_INVALD_ID);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @param progress : current progress.
     * @brief Get the progress value with its sign.
     */
    private String getDisplayText(int progress) {
        TraceLog.entryLog();
        String progressValue = (progress > MediaConstants.CONST_ZERO)
                ? String.format(Locale.ENGLISH, PROGRESS_TEXT_FORMAT, progress)
                : Integer.toString(progress);
        TraceLog.exitLog();
        return progressValue;
    }

    /**
     * @brief : method to notify the value change
     * @param value : equalizer changed value
     * @param view  : current view
     */
    @Override
    public void onValueChange(int value, View view) {
        updateText(view.getId(), value, CONST_TRUE);
        setValues(view.getId(), value, true);
    }

    /**
     * @brief : method to notify the onTouch event
     * @param status : onTouch event status
     */
    @Override
    public void onTouchEventAction(boolean status) {
        if (status) {
            playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_1);
        } else {
            playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
        }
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
                TraceLog.log(Log.INFO, TAG, "Equalizer seetings X value : " + event.getX());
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
                            Objects.requireNonNull(getActivity()).dispatchTouchEvent(event);
                        }
                        break;
                    default:
                        TraceLog.log(Log.ERROR, TAG, "EqualizerSettingsFragment onTouch mParentListener");
                        break;
                }
                return mTouchOutside;
            }
        });
    }

    /**
     * @param modifiedValue Integer modified value.
     * @return return boolean true if value is minimum.
     * @brief Method to check value is minimum.
     */
    private boolean isMinimum(int modifiedValue) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return (Math.abs(modifiedValue - MediaConstants.EQUALIZER_MINVAL) == CONST_ZERO);
    }

    /**
     * @param modifiedValue Integer modified value.
     * @return return boolean true if value is maximum.
     * @brief Method to check value is maximum.
     */
    private boolean isMaximum(int modifiedValue) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return (Math.abs(modifiedValue - MediaConstants.EQUALIZER_MAXVAL) == CONST_ZERO);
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
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                view.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.common_image_selector));
                ((LinearLayout) view.getParent()).setSoundEffectsEnabled(true);
            } else {
                view.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.volume_bar_bt_bg));
                ((RelativeLayout) view.getParent()).setSoundEffectsEnabled(true);
            }
            view.setSoundEffectsEnabled(true);
        } else {
            updateDisabledButtons(view, isIncrement);
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                view.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.list_item_bt_1_bg_disabled));
                ((LinearLayout) view.getParent()).setSoundEffectsEnabled(false);
            } else {
                view.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.volume_bar_bt_bg_disabled));
                ((RelativeLayout) view.getParent()).setSoundEffectsEnabled(false);
            }
            view.setSoundEffectsEnabled(false);
        }
    }

    /**
     * @param view        Image view button.
     * @param isIncrement boolean is increment or decrement.
     * @brief Method to update disabled buttons based on screen variant.
     */
    private void updateDisabledButtons(ImageView view, boolean isIncrement) {
        if (isIncrement) {
            if (MediaUtils.isEightPointFour(mContext)) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_plus_disabled_24);
            } else if (MediaUtils.isTenPointOneL(mContext)) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_plus_disabled_40);
            } else if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_plus_disabled_56);
            } else {
                TraceLog.log(Log.WARN, TAG, " invalid screen variant ");
            }

        } else {
            if (MediaUtils.isEightPointFour(mContext)) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_minus_disabled_24);
            } else if (MediaUtils.isTenPointOneL(mContext)) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_minus_disabled_40);
            } else if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_minus_disabled_56);
            } else {
                TraceLog.log(Log.WARN, TAG, " invalid screen variant ");
            }

        }
    }

    /**
     * @param view        Image view button.
     * @param isIncrement boolean is increment or decrement.
     * @brief Method to update enabled buttons based on screen variant.
     */
    private void updateEnabledButtons(ImageView view, boolean isIncrement) {
        if (isIncrement) {
            if (MediaUtils.isEightPointFour(mContext)) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_plus_24);
            } else if (MediaUtils.isTenPointOneL(mContext)) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_plus_40);
            } else if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_plus_56);
            } else {
                TraceLog.log(Log.WARN, TAG, " invalid screen variant ");
            }

        } else {
            if (MediaUtils.isEightPointFour(mContext)) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_minus_24);
            } else if (MediaUtils.isTenPointOneL(mContext)) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_minus_40);
            } else if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_minus_56);
            } else {
                TraceLog.log(Log.WARN, TAG, " invalid screen variant ");
            }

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
            playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
        } else {
            playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_1);
        }
        TraceLog.exitLog();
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
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_INVALID_BUTTON_ACTION);
        }
        if (increment != null && decrement != null) {
            if (isMinimum(modifiedValue)) {
                enableDisableView(decrement,
                        Constants.CONST_FALSE, Constants.CONST_FALSE);
                if (isProgress) {
                    enableDisableView(increment,
                            Constants.CONST_TRUE, Constants.CONST_TRUE);
                }
            } else if (isMaximum(modifiedValue)) {
                enableDisableView(increment,
                        Constants.CONST_FALSE, Constants.CONST_TRUE);
                if (isProgress) {
                    enableDisableView(decrement,
                            Constants.CONST_TRUE, Constants.CONST_FALSE);
                }
            } else {
                enableDisableView(decrement,
                        Constants.CONST_TRUE, Constants.CONST_FALSE);
                enableDisableView(increment,
                        Constants.CONST_TRUE, Constants.CONST_TRUE);
            }
        }
        TraceLog.exitLog();
    }
}
