/**
 * @file        AuxVolumeOffsetSettingsFragment.java
 * @brief       This file contains the implementation of aux volume offset fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Chandni Rinu
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.AUX_MAXVAL;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.AUX_MINVAL;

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
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.CommonTouchListener;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.view.AuxVolumeOffset;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SoundSettingAdjust;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Locale;
import java.util.Objects;

/**
 * @brief   Implementation for AuxVolumeOffsetSettingsFragment class.
 *          AuxVolumeOffsetFragment contains the implementations for volume settings of Aux
 *          and also extends MediaBaseFragment class.
 */
public class AuxVolumeOffsetSettingsFragment extends Fragment
        implements SeekBar.OnSeekBarChangeListener, View.OnClickListener,
        AuxVolumeOffset.AuxOffsetValueIntegrationListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * String to store progress format.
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
     * Variable to store instance of application context.
     */
    private Context mContext;
    /**
     * String to store the progress value.
     */
    private int mProgressChangedValue = MediaConstants.AUX_MINVAL;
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
     * Seekbar to adjust aux volume.
     */
    private SeekBar mSeekBarAux;
    /**
     * TextView to display aux volume.
     */
    private TextView mTextViewProgress;
    /**
     * Instance of Auxvolume pffset to control aux volume for 8.4 and 10.1.
     */
    private AuxVolumeOffset mAuxController;
    /**
     * TextView to display aux volume title.
     */
    private TextView mTextViewScreenTitle;
    /**
     * To identify the long press.
     */
    private boolean mTouched;
    /**
     * To hold the time when touch detected.
     */
    private long mTouchTime;
    /**
     * To identify the long press.
     */
    private int mTouchedId;
    /**
     * Parent listener object of type ISettingsView.
     */
    @Nullable
    private ISettingsView mParentListener;
    /**
     * To store runnable action.
     */
    private Runnable mAction;
    /**
     * To store handler.
     */
    private Handler mHandlerInstance = new Handler();

    /**
     * Variable to store inflated view instance.
     */
    private View mInflatedView;

    /**
     * To store coordinates of a view.
     */
    private Point mSeekStartPoint;

    /**
     * Variable to store progressbar touch status.
     */
    private boolean mTouchOutside;

    /**
     * Button to increase aux volume.
     */
    private ImageView mButtonIncrement;

    /**
     * Button to decrease aux volume.
     */
    private ImageView mButtonDecrement;

    /**
     * Parent imageview to increase aux volume.
     */
    private ImageView mButtonIncrementParent;

    /**
     * Parent imageview to decrease aux volume.
     */
    private ImageView mButtonDecrementParent;

    /**
     * @brief AuxVolumeOffsetSettings Constructor.
     */
    public AuxVolumeOffsetSettingsFragment() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                AuxVolumeOffsetSettingsFragment.class.getSimpleName());
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : object of LayoutInflater.
     * @param container : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : current view instance.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        mInflatedView = inflater.inflate(R.layout.fragment_aux_volume_offset, container, false);
        mContext = mInflatedView.getContext();

        if (MediaUtils.isSeven(mContext) || MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext)) {
            mTextViewScreenTitle = mInflatedView.findViewById(R.id.text_settings_item_title);
        }

        if (MediaUtils.isSeven(mContext)) {
            RelativeLayout relativeLayoutBackButton = mInflatedView.findViewById(R.id.relative_layout_back_button);
            mButtonIncrementParent = mInflatedView.findViewById(R.id.button_aux_increment_parent);
            mButtonDecrementParent = mInflatedView.findViewById(R.id.button_aux_decrement_parent);
            relativeLayoutBackButton.setOnClickListener(this);
            mButtonIncrementParent.setOnTouchListener((v, event) -> mButtonIncrement
                    .dispatchTouchEvent(event));
            mButtonDecrementParent.setOnTouchListener((v, event) -> mButtonDecrement
                    .dispatchTouchEvent(event));
        }
        TextView textViewAuxDesc = mInflatedView.findViewById(R.id.text_aux_description);
        mTextViewProgress = mInflatedView.findViewById(R.id.text_aux_progress);

        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                || MediaUtils.isTenPointOneP(mContext)) {

            mButtonIncrement = mInflatedView.findViewById(R.id.button_aux_increment);
            mButtonDecrement = mInflatedView.findViewById(R.id.button_aux_decrement);
            mButtonIncrement.setOnTouchListener(new CommonTouchListener() {
                @Override
                public void onTouchAction(View view, MotionEvent event) {
                    touchEventHandler(view, event);
                }
            });
            mButtonIncrement.setOnClickListener(this);
            mButtonDecrement.setOnTouchListener(new CommonTouchListener() {
                @Override
                public void onTouchAction(View view, MotionEvent event) {
                    touchEventHandler(view, event);
                }
            });
            mButtonDecrement.setOnClickListener(this);

            mSeekBarAux = mInflatedView.findViewById(R.id.seekbar_auxvolume);
            mSeekBarAux.setThumb(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_equalizer_seek_thumb));
            mSeekBarAux.setThumbOffset(MediaConstants.SEEKBAR_THUMB_OFFSET);
            mSeekBarAux.setOnSeekBarChangeListener(this);
            LinearLayout linearLayoutimageButtonAux = mInflatedView.findViewById(R.id.linear_layout_image_button_aux);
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

            mSeekStartPoint = getCoordinateOfView(mSeekBarAux);
            setTouchListener(mSeekBarAux, linearLayoutimageButtonAux, minBorder, maxBorder);
        }

        textViewAuxDesc.setText(MediaUtils.getStringResource(mInflatedView.getContext(),
                hmi.common.resources.R.string.vf_text_aux_volume_offset_show_text));

        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof ISettingsView) {
            mParentListener = (ISettingsView) parentFragment;
        } else {
            TraceLog.log(Log.ERROR, TAG, "Parent is not ISettingsView");
            mLogUtility.warn(MediaHmiLogIds
                    .MEDIA_HMI_AUX_VOL_OFFSET_SETTINGS_FRAG_ON_CREAT_VIEW_PARENT_NOT_ISETTING_VIEW);
        }
        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            mAuxController = mInflatedView.findViewById(R.id.aux_controller);
            mAuxController.addValueChangeListener(this);
        }
        updateView();
        TraceLog.exitLog();
        return mInflatedView;
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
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
     * @brief Click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int buttonId = view.getId();
        if (buttonId == R.id.relative_layout_back_button) {
            if (mParentListener != null) {
                mParentListener.onBackButtonSelected();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "AuxVolumeOffsetSettingsFragment onClick mParentListener");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to listen seek bar progress change.
     * @param seekBar : object of Seekbar.
     * @param progress : current progress of seekbar.
     * @param fromUser : boolean value, True if the progress change was initiated by the user.
     * @brief Setting seek bar listeners of the class.
     */
    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        TraceLog.entryLog();
        if (fromUser) {
            mProgressChangedValue = progress + MediaConstants.AUX_MINVAL;
            mTextViewProgress.setText(getDisplayText(mProgressChangedValue));
            if (mParentListener != null) {
                mParentListener.setAuxVolOffsetSettings(new SoundSettingAdjust(
                        MediaConstants.KeyEvents.DOWN_EVENT, mProgressChangedValue));
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "AuxVolumeOffsetSettingsFragment onProgressChanged mParentListener");
            }
            enableDisableView(mProgressChangedValue);
            TraceLog.log(Log.INFO, TAG, "onProgressChanged" + mProgressChangedValue);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_AUX_VOL_OFFSET_SETTINGS_FRAG_ON_PROGRESS_CHNGD,
                    mProgressChangedValue);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to listen seek bar start tracking change.
     * @param seekBar : object of Seekbar.
     */
    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
        //onStartTrackingTouch API is not supported.
    }

    /**
     * @brief Callback method to listen seek bar stop tracking change.
     * @param seekBar : object of Seekbar.
     */
    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
        TraceLog.entryLog();
        if (mParentListener != null) {
            mParentListener.setAuxVolOffsetSettings(new SoundSettingAdjust(
                    MediaConstants.KeyEvents.UP_EVENT, mProgressChangedValue));
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "AuxVolumeOffsetSettingsFragment onStopTrackingTouch mParentListener");
        }
        TraceLog.log(Log.INFO, TAG, "value on Release" + mProgressChangedValue);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_AUX_VOL_OFFSET_SETTINGS_FRAG_VALUE_ON_STOP_TRKING_TOUCH,
                mProgressChangedValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Setting touch listeners of the class.
     * @param view : object of View.
     * @param motionEvent : event of View.
     */
    public void touchEventHandler(View view, MotionEvent motionEvent) {
        TraceLog.entryLog();
        if (view != null) {
            view.setSoundEffectsEnabled(false);
            if (mAction == null) {
                mAction = new Runnable() {
                    @Override
                    public void run() {
                        findAction(mTouchedId);
                        if (mParentListener != null) {
                            mParentListener.setAuxVolOffsetSettings(new SoundSettingAdjust(
                                    MediaConstants.KeyEvents.DOWN_EVENT, mProgressChangedValue));
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "AuxVolumeOffsetSettingsFragment onTouch mParentListener");
                        }
                        mHandlerInstance.postDelayed(this, MediaConstants.HANDLER_DELAY);
                    }
                };
            }
            switch (motionEvent.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    mTouchedId = view.getId();
                    mTouchTime = System.currentTimeMillis();
                    mTouched = true;
                    mHandlerInstance.postDelayed(mAction, MediaConstants.HANDLER_DELAY);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (mTouched) {
                        long releaseTime = System.currentTimeMillis();
                        long duration = releaseTime - mTouchTime;
                        TraceLog.log(Log.INFO, TAG, "duration" + duration);
                        mLogUtility.info(MediaHmiLogIds
                                        .MEDIA_HMI_AUX_VOL_OFFSET_SETTINGS_FRAG_VALUE_ON_TOUCH_DURATION,
                                String.valueOf(duration));
                        if (duration < MediaConstants.HANDLER_DELAY) {
                            findAction(mTouchedId);
                        }
                        if (mParentListener != null) {
                            mParentListener.setAuxVolOffsetSettings(new SoundSettingAdjust(
                                    MediaConstants.KeyEvents.UP_EVENT, mProgressChangedValue));
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "AuxVolumeOffsetSettingsFragment: onTouch mParentListener");
                        }
                    }
                    if (mHandlerInstance != null) {
                        mHandlerInstance.removeCallbacks(mAction);
                    }
                    mTouched = false;
                    break;
                default:
                    TraceLog.log(Log.INFO, TAG, "Action not handled");
                    mLogUtility.info(MediaHmiLogIds
                            .MEDIA_HMI_AUX_VOL_OFFSET_SETTINGS_FRAG_VALUE_ON_TOUCH_DEFAULT_ACTN_NOT_HANDLED);
                    break;
            }
        }
        TraceLog.exitLog();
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
     * @brief Method to update aux volume offset value.
     * @param auxVolOffset : aux volume offset value.
     */
    public void updateAuxVolOffsetSetting(int auxVolOffset) {
        TraceLog.entryLog();
        if (isAdded()) {
            mProgressChangedValue = auxVolOffset;
            TraceLog.log(Log.INFO, TAG, "auxVolOffset" + auxVolOffset);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_AUX_VOL_OFFSET_SETTINGS_FRAG_UPDATE_AUX_VOL_OFFSET,
                    auxVolOffset);

            // Setting aux volume in seekbar
            if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                    || MediaUtils.isTenPointOneP(mContext)) {
                mSeekBarAux.setProgress(mProgressChangedValue - MediaConstants.AUX_MINVAL);
                enableDisableView(mProgressChangedValue);
            }
            mTextViewProgress.setText(getDisplayText(mProgressChangedValue));
            if ((MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext))
                    && (mAuxController != null)) {
                mAuxController.setOffsetValue(auxVolOffset);
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_AUX_VOL_OFFSET_SETTINGS_FRAG_NOT_ADDED_UPDATE_SETTINGS);
        }
        TraceLog.exitLog();
    }

    /**
     *  @brief Method to get coordinates of view.
     *  @param view : Object of view.
     *  @return Point : coordinate points.
     */
    private Point getCoordinateOfView(View view) {
        int[] location = new int[2];
        view.getLocationInWindow(location);
        int x = location[0];
        int y = location[1];
        return new Point(x, y);
    }

    /**
     * @brief Method to play confirmation tone
     * @param confirmationToneType : confirmation tone type
     */
    private void playConfirmationTone(int confirmationToneType) {
        if (mParentListener != null) {
            mParentListener.playConfirmationTone(confirmationToneType);
        }
    }

    /**
     * @brief Method to update aux volume offset view.
     */
    public void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            if (MediaUtils.isSeven(mContext) || MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext)) {
                mTextViewScreenTitle.setText(MediaUtils.getStringResource(mInflatedView.getContext(),
                        hmi.common.resources.R.string.vf_text_aux_volume_offset));
            }
            if (mParentListener != null) {
                int auxVolOffset = mParentListener.getAuxVolOffsetSettings();
                updateAuxVolOffsetSetting(auxVolOffset);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "AuxVolumeOffsetSettingsFragment updateView mParentListener");
            }
        } else {
            TraceLog.log(Log.ERROR, TAG, "Fragment is not added to activity");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_AUX_VOL_OFFSET_SETTINGS_FRAG_NOT_ADDED_UPDATE_SETTINGS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Incrementing the volume of aux.
     * @return mProgressChangedValue
     */
    private int increment() {
        TraceLog.entryLog();
        mProgressChangedValue++;
        mProgressChangedValue = Math.min(mProgressChangedValue, MediaConstants.AUX_MAXVAL);
        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                || MediaUtils.isTenPointOneP(mContext)) {
            mSeekBarAux.setProgress(mProgressChangedValue - MediaConstants.AUX_MINVAL);
        }
        mTextViewProgress.setText(getDisplayText(mProgressChangedValue));
        enableDisableView(mProgressChangedValue);
        TraceLog.exitLog();
        return mProgressChangedValue;
    }

    /**
     * @brief Decrementing the volume of aux.
     * @return mProgressChangedValue
     */
    private int decrement() {
        TraceLog.entryLog();
        mProgressChangedValue--;
        mProgressChangedValue = Math.max(mProgressChangedValue, MediaConstants.AUX_MINVAL);
        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                || MediaUtils.isTenPointOneP(mContext)) {
            mSeekBarAux.setProgress(mProgressChangedValue - MediaConstants.AUX_MINVAL);
        }
        mTextViewProgress.setText(getDisplayText(mProgressChangedValue));
        enableDisableView(mProgressChangedValue);
        TraceLog.exitLog();
        return mProgressChangedValue;
    }

    /**
     * @brief Identify button action.
     * @param id : id of button.
     */
    private void findAction(int id) {
        TraceLog.entryLog();
        int modifiedValue = MediaConstants.CONST_ZERO;
        int previousValue = mProgressChangedValue;
        if (id == R.id.button_aux_increment) {
            modifiedValue = increment();
        } else if (id == R.id.button_aux_decrement) {
            modifiedValue = decrement();
        } else {
            TraceLog.log(Log.WARN, TAG, "Invalid id");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_AUX_VOL_OFFSET_SETTINGS_FRAG_FIND_ACTN_INVALD_ID);
        }
        playTone(modifiedValue, previousValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to play confirmation tones.
     * @param modifiedValue Integer modified value.
     * @param previousValue Integer previous value.
     */
    private void playTone(int modifiedValue, int previousValue) {
        TraceLog.entryLog();
        if (previousValue == modifiedValue) {
            playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
        } else {
            playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_1);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Get the progress value with its sign.
     * @param progress : current progress.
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
     * @brief method to set touch listener.
     * @param seekBar : object of Seekbar.
     * @param view : object of view.
     * @param minBorder : object of minBorder.
     * @param maxBorder : object of maxBorder.
     */

    public void setTouchListener(SeekBar seekBar, LinearLayout view, int minBorder, int maxBorder) {
        seekBar.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                TraceLog.log(Log.INFO, TAG, "Aux volume X value : " + event.getX());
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
                                || event.getY() > mSeekStartPoint.y + mSeekBarAux.getHeight()
                                || event.getX() < mSeekStartPoint.x
                                || event.getX() > mSeekStartPoint.x + mSeekBarAux.getWidth()) {
                            mTouchOutside = true;
                            event.setAction(MotionEvent.ACTION_CANCEL);
                            Objects.requireNonNull(getActivity()).dispatchTouchEvent(event);
                        }
                        break;
                    default:
                        TraceLog.log(Log.WARN, TAG, "AuxVolumeOffsetSettingsFragment "
                                + "onTouch mParentListener");
                        break;
                }
                return mTouchOutside;
            }
        });
    }


    /**
     * @brief Method to enable or disable view state.
     * @param progress Image view button.
     */
    private void enableDisableView(int progress) {
        TraceLog.log(Log.INFO, TAG, " enableDisableView : progress " + progress);
        if (progress == AUX_MAXVAL) {
            mButtonIncrement.setImageResource(hmi.common.resources.R.drawable
                    .ic_plus_disabled_56);
            mButtonDecrement.setImageResource(hmi.common.resources.R.drawable.ic_minus_56);
            mButtonIncrement.setBackground(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.volume_bar_bt_bg_disabled));
            mButtonDecrement.setBackground(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.volume_bar_bt_bg));
        } else if (progress == AUX_MINVAL) {
            mButtonIncrement.setImageResource(hmi.common.resources.R.drawable.ic_plus_56);
            mButtonDecrement.setImageResource(hmi.common.resources.R.drawable
                    .ic_minus_disabled_56);
            mButtonIncrement.setBackground(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.volume_bar_bt_bg));
            mButtonDecrement.setBackground(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.volume_bar_bt_bg_disabled));
        } else {
            mButtonIncrement.setImageResource(hmi.common.resources.R.drawable.ic_plus_56);
            mButtonDecrement.setImageResource(hmi.common.resources.R.drawable.ic_minus_56);
            mButtonIncrement.setBackground(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.volume_bar_bt_bg));
            mButtonDecrement.setBackground(MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.volume_bar_bt_bg));
        }
    }

    /**
     * @brief : method to notify the value change
     * @param offsetValue : Aux changed value
     */
    @Override
    public void onOffsetValueChange(int offsetValue) {
        TraceLog.entryLog();
        String progress = "";
        if (offsetValue > 0) {
            progress = progress.concat("+" + offsetValue);
        } else {
            progress = String.valueOf(offsetValue);
        }
        if (mTextViewProgress != null && mParentListener != null) {
            mTextViewProgress.setText(progress);
            mParentListener.setAuxVolOffsetSettings(new SoundSettingAdjust(
                    MediaConstants.KeyEvents.DOWN_EVENT, offsetValue));
        }
        TraceLog.exitLog();
    }
}
