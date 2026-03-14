/**
 * @file AuxVolumeOffsetSettingsFragment.java
 * @brief AuxVolumeOffsetSettingsFragment loads view for Aux volume offset Setting.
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
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.Nullable;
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
import com.mitsubishielectric.ahu.lib.commoncomponents.view.AuxVolumeOffset;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

import java.util.Locale;


/**
 * @brief Implementation for AuxVolumeOffsetSettingsFragment class.
 *          AuxVolumeOffsetFragment contains the implementations for volume settings of Aux
 *          and also extends MediaBaseFragment class.
 */
public class AuxVolumeOffsetSettingsFragment extends Fragment
        implements SeekBar.OnSeekBarChangeListener, View.OnTouchListener, View.OnClickListener,
        IAudioSettingsView, IRootUpdater, AuxVolumeOffset.AuxOffsetValueIntegrationListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = VehicleHmiConstants.TAG;

    /**
     * String to store progress format.
     */
    private static final String PROGRESS_TEXT_FORMAT = "+%d";

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance;

    /**
     * String to store the progress value.
     */
    private int mProgressChangedValue = VehicleHmiConstants.AUX_MINVAL;
    /**
     * Seekbar to adjust aux volume.
     */
    private SeekBar mSeekBarAux;
    /**
     * Button to increase volume.
     */
    private ImageView mButtonIncrement;
    /**
     * Button to decrease volume.
     */
    private ImageView mButtonDecrement;
    /**
     * Button to increase volume parent.
     */
    private ImageView mButtonIncrementParent;
    /**
     * Button to decrease volume parent.
     */
    private ImageView mButtonDecrementParent;
    /**
     * Button to increase volume for bass.
     */
    private LinearLayout mLlAux;
    /**
     * TextView to display aux volume.
     */
    private TextView mTextViewProgress;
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
     * To store coordinates of a view.
     */
    private Point mSeekStartPoint;
    /**
     * Variable to store progressbar touch status.
     */
    private boolean mTouchOutside;
    /**
     * To identify the long press.
     */
    private int mTouchedId;
    /**
     * Variable to store back button image.
     */
    private ImageView mImageViewBack;
    /**
     * To store runnable action.
     */
    private Runnable mAction;
    /**
     * To store handler.
     */
    private Handler mHandlerInstance = new Handler();
    /**
     * Textview to display description.
     */
    private TextView mTextViewAuxDesc;

    /**
     * Variable to store inflated view instance.
     */
    private View mInflatedView;

    /**
     * Variable to store inflated view instance.
     */
    private AuxVolumeOffset mAuxVolumeOffset;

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
     * Member variable to hold the instance of Util class
     */
    private Util mUtil;

    /**
     * Header layout
     */
    private View mHeaderLayout;

    /**
     * Variable for Screen Size
     */
    private int mScreenSize;

    /**
     * TextView to set the off set value
     */
    private TextView mTxtOffsetValue;

    /**
     * TextView to set the off set value
     */
    private TextView mTxtOffsetTitle;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager
            = ExternalInputKeyServiceInterfaceManager.getInstance();

    /**
     * Flag to know the screen loaded first time
     */
    private boolean mIsInitFirstTime = true;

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
        // Inflate the layout for this fragment
        mInflatedView = inflater.inflate(R.layout.fragment_aux_volume_offset, container, false);
        mContext = mInflatedView.getContext();
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        mTextViewScreenTitle = mInflatedView.findViewById(R.id.text_settings_item_title);
        mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        mUtil = new Util();
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        initViews();
        mTextViewAuxDesc.setText(Util.getStringResource(mInflatedView.getContext(),
                UiResourceConstant.CONST_AUX_VOL_OFFSET_TEXT));
        if (mScreenSize != CommonControlConstants.ScreenSize.SEVEN_INCH && mHeaderLayout != null) {
            mHeaderLayout.setVisibility(View.GONE);
        }

        updateView();
        TraceLog.exitLog();
        return mInflatedView;
    }

    /**
     * @brief Click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int buttonId = view.getId();
        if (buttonId == R.id.image_back_button) {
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
     * @brief - Initialize views
     */
    private void initViews() {
        mTextViewAuxDesc = mInflatedView.findViewById(R.id.text_aux_description);
        mHeaderLayout = mInflatedView.findViewById(R.id.frame_layout_settings_common_title);
        mImageViewBack = mInflatedView.findViewById(R.id.image_back_button);
        if (mImageViewBack != null) {
            mImageViewBack.setOnClickListener(this);
        }
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR || mScreenSize
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mAuxVolumeOffset = mInflatedView.findViewById(R.id.aux_volume_offset);
            mTxtOffsetValue = mInflatedView.findViewById(R.id.txt_aux_value);
            mTxtOffsetTitle = mInflatedView.findViewById(R.id.text_aux_title);
            mAuxVolumeOffset.addValueChangeListener(this);
        } else {
            mLlAux = mInflatedView.findViewById(R.id.ll_aux);
            mSeekBarAux = mInflatedView.findViewById(R.id.seekbar_auxvolume);
            mButtonIncrement = mInflatedView.findViewById(R.id.button_aux_increment);
            mButtonDecrement = mInflatedView.findViewById(R.id.button_aux_decrement);
            mButtonIncrementParent = mInflatedView.findViewById(R.id.button_aux_increment_parent);
            mButtonDecrementParent = mInflatedView.findViewById(R.id.button_aux_decrement_parent);
            mTextViewProgress = mInflatedView.findViewById(R.id.text_aux_progress);
            mSeekBarAux.setThumb(Util.getImageFromResourceManager(mInflatedView.getContext(),
                    UiResourceConstant.IC_EQUALIZER_SEEK_THUMB));
            mSeekBarAux.setThumbOffset(VehicleHmiConstants.SEEKBAR_THUMB_OFFSET_AUX_VOL);


            mSeekBarAux.setOnSeekBarChangeListener(this);
            mButtonIncrement.setOnTouchListener(this);
            mButtonIncrement.setOnClickListener(this);
            mButtonDecrement.setOnTouchListener(this);
            mButtonDecrement.setOnClickListener(this);
            mButtonIncrementParent.setOnTouchListener((v, event) -> mButtonIncrement
                    .dispatchTouchEvent(event));
            mButtonDecrementParent.setOnTouchListener((v, event) -> mButtonDecrement
                    .dispatchTouchEvent(event));
            int minBorder = 0;
            int maxBorder = 0;
            if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                minBorder = 267;
                maxBorder = 370;
            } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                minBorder = 230;
                maxBorder = 337;
            } else {
                minBorder = 407;
                maxBorder = 510;
            }
            mSeekStartPoint = getCoordinateOfView(mSeekBarAux);
            setTouchListener(mSeekBarAux, mLlAux, minBorder, maxBorder);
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
            mProgressChangedValue = progress + VehicleHmiConstants.AUX_MINVAL;
            mTextViewProgress.setText(getDisplayText(mProgressChangedValue));

            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ONPROGRESSCHANGED, mProgressChangedValue);
        }
        enableDisableView(mProgressChangedValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to listen seek bar start tracking change.
     * @param seekBar : object of Seekbar.
     */
    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to listen seek bar stop tracking change.
     * @param seekBar : object of Seekbar.
     */
    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
        TraceLog.entryLog();
        mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                .AUX_VOLUME_OFFSET, mProgressChangedValue);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VALUE_ON_RELEASE, mProgressChangedValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Setting touch listeners of the class.
     * @param v : object of View.
     * @param event : event of View.
     */
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        TraceLog.entryLog();
        if (mAction == null) {
            mAction = new Runnable() {
                @Override
                public void run() {
                    findAction(mTouchedId);
                    mHandlerInstance.postDelayed(this, VehicleHmiConstants.HANDLER_DELAY);
                }
            };
        }
        // Touch event for increment button
        if (v.getId() == R.id.image_back_button) {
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
                    mTouchedId = v.getId();
                    mTouchTime = System.currentTimeMillis();
                    mTouched = true;
                    mHandlerInstance.postDelayed(mAction, VehicleHmiConstants.HANDLER_DELAY);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (mTouched) {
                        long releaseTime = System.currentTimeMillis();
                        long duration = releaseTime - mTouchTime;
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_DURATION, "duration"
                                + duration);
                        if (duration < VehicleHmiConstants.HANDLER_DELAY) {
                            findAction(mTouchedId);
                        }
                        mVehicleSettingsDetailPresenter.setAudioSettings(
                                VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET,
                                mProgressChangedValue);
                    }
                    if (mHandlerInstance != null) {
                        mHandlerInstance.removeCallbacks(mAction);
                    }
                    mTouched = false;
                    break;
                default:
                    mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_ACTION_NOT_HANDLED);
                    break;
            }
        }
        TraceLog.exitLog();
        return false;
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
                .SettingsViewId.AUX_VOLUME_OFFSET);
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
        super.onPause();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update aux volume offset value.
     * @param auxVolOffset : aux volume offset value.
     */
    public void updateAuxVolOffsetSetting(int auxVolOffset) {
        TraceLog.entryLog();
        // To avoid null pointer exception in auto test.
        if (mLoggerInstance == null) {
            mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
        }
        if (isAdded()) {
            mProgressChangedValue = auxVolOffset;
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_AUXVOLOFFSET,
                    +auxVolOffset);

            if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR || mScreenSize
                    == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                if (mIsInitFirstTime) {
                    mAuxVolumeOffset.setOffsetValue(auxVolOffset);
                    mIsInitFirstTime = false;
                }
                mTxtOffsetValue.setText((mProgressChangedValue > 0 ? ("+" + mProgressChangedValue) : (""
                        + mProgressChangedValue)));
            } else {
                // Setting aux volume in seekbar
                mSeekBarAux.setProgress(mProgressChangedValue - VehicleHmiConstants.AUX_MINVAL);
                enableDisableView(mProgressChangedValue);
                mTextViewProgress.setText(getDisplayText(mProgressChangedValue));
            }
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_AUX_VOL_FRAGMENT_NOT_ADDED);

            TraceLog.log(Log.INFO, TAG, "Fragment is not added to activity");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to update the value when notify called from service.
     * @param id : Property Id.
     * @param value : updated value.
     */
    @Override
    public void updateAudioSettingValue(int id, int value) {
        TraceLog.entryLog();
        if (isAdded()) {
            mIsInitFirstTime = true;
            updateView();
        } else {
            if (mLoggerInstance == null) {
                mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
            }
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_UPDATE_AUX_VOL_FRAGMENT_NOT_ADDED);
            TraceLog.log(Log.INFO, TAG, "Fragment is not added to activity");
        }
        TraceLog.exitLog();
    }

    @Override
    public void onBackKeyPress() {
        Log.d("AUX", "OnBackpress");
        subscribeExternalKeyListner();
        mVehicleSettingsDetailPresenter.updateView();
    }

    /**
     * @brief Method to update aux volume offset view.
     */
    private void updateView() {
        TraceLog.entryLog();
        if (mTextViewScreenTitle != null) {
            mTextViewScreenTitle.setText(Util.getStringResource(mInflatedView.getContext(),
                    UiResourceConstant.AUX_VOLUME_OFFSET));
        }
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR || mScreenSize
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mTxtOffsetTitle.setText(Util.getStringResource(mInflatedView.getContext(),
                    UiResourceConstant.AUX_VOLUME_OFFSET));
        }
        int auxVolOffset = mVehicleSettingsDetailPresenter.getAudioSettings(
                VsmServiceInterfaceConstants.Kind.AUX_VOLUME_OFFSET);
        updateAuxVolOffsetSetting(auxVolOffset);
        TraceLog.exitLog();
    }

    /**
     * @brief Incrementing the volume of aux.
     */
    private int increment() {
        TraceLog.entryLog();
        mProgressChangedValue++;
        mProgressChangedValue = Math.min(mProgressChangedValue, VehicleHmiConstants.AUX_MAXVAL);
        mSeekBarAux.setProgress(mProgressChangedValue - VehicleHmiConstants.AUX_MINVAL);
        mTextViewProgress.setText(getDisplayText(mProgressChangedValue));
        enableDisableView(mProgressChangedValue);
        TraceLog.exitLog();
        return mProgressChangedValue;
    }

    /**
     * @brief Decrementing the volume of aux.
     */
    private int decrement() {
        TraceLog.entryLog();
        mProgressChangedValue--;
        mProgressChangedValue = Math.max(mProgressChangedValue, VehicleHmiConstants.AUX_MINVAL);
        mSeekBarAux.setProgress(mProgressChangedValue - VehicleHmiConstants.AUX_MINVAL);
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
        int modifiedValue = VehicleHmiConstants.ZERO_VALUE;
        int previousValue = mProgressChangedValue;
        TraceLog.entryLog();
        if (id == R.id.button_aux_increment) {
            modifiedValue = increment();
        } else if (id == R.id.button_aux_decrement) {
            modifiedValue = decrement();
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_INVALID_ACTION_ID);
        }
        playTone(modifiedValue, previousValue);
        TraceLog.exitLog();
    }

    /**
     * @brief Get the progress value with its sign.
     * @param progress : current progress.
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
     * @brief Method to set Root Updater to BaseActivity.
     * @param context : Context instance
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
     * @brief Callback for offset value change
     * @param offsetValue : offset change value
     */
    @Override
    public void onOffsetValueChange(int offsetValue) {
        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG,
                "onOffsetValueChange offsetValue : " + offsetValue
                        + " mProgressChangedValue : " + mProgressChangedValue);
        if (mProgressChangedValue != offsetValue) {
            mProgressChangedValue = offsetValue;
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .AUX_VOLUME_OFFSET, mProgressChangedValue);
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
     * @brief Method to enable or disable view state.
     * @param progress Image view button.
     */
    private void enableDisableView(int progress) {
        TraceLog.log(Log.INFO, TAG, " enableDisableView : progress " + progress);
        if (progress == VehicleHmiConstants.AUX_MAXVAL) {
            mButtonIncrement.setImageResource(hmi.common.resources.R.drawable
                    .ic_plus_disabled_56);
            mButtonDecrement.setImageResource(hmi.common.resources.R.drawable.ic_minus_56);
            mButtonIncrement.setBackground(Util.getImageResource(mContext,
                    hmi.common.resources.R.drawable.volume_bar_bt_bg_disabled));
            mButtonDecrement.setBackground(Util.getImageResource(mContext,
                    hmi.common.resources.R.drawable.volume_bar_bt_bg));
        } else if (progress == VehicleHmiConstants.AUX_MINVAL) {
            mButtonIncrement.setImageResource(hmi.common.resources.R.drawable.ic_plus_56);
            mButtonDecrement.setImageResource(hmi.common.resources.R.drawable
                    .ic_minus_disabled_56);
            mButtonIncrement.setBackground(Util.getImageResource(mContext,
                    hmi.common.resources.R.drawable.volume_bar_bt_bg));
            mButtonDecrement.setBackground(Util.getImageResource(mContext,
                    hmi.common.resources.R.drawable.volume_bar_bt_bg_disabled));
        } else {
            mButtonIncrement.setImageResource(hmi.common.resources.R.drawable.ic_plus_56);
            mButtonDecrement.setImageResource(hmi.common.resources.R.drawable.ic_minus_56);
            mButtonIncrement.setBackground(Util.getImageResource(mContext,
                    hmi.common.resources.R.drawable.volume_bar_bt_bg));
            mButtonDecrement.setBackground(Util.getImageResource(mContext,
                    hmi.common.resources.R.drawable.volume_bar_bt_bg));
        }
    }

    /**
     * @brief : Method to play confirmation tone
     * @param  modifiedValue Integer Modified value
     * @param  previousValue Integer Previous Value
     */
    private void playTone(int modifiedValue, int previousValue) {
        if (modifiedValue == previousValue) {
            playConfirmationTone(AudioManager.FX_KEYPRESS_INVALID);
        } else {
            playConfirmationTone(AudioManager.FX_KEY_CLICK);
        }
    }

    /**
     * @brief : Method override form AuxVolumeOffset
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
