/**
 * @file VolumeAdjustmentFragment.java
 * @brief VolumeAdjustmentFragment loads view for Volume Adjustment Setting.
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
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.vehicle.BaseActivity;
import com.mitsubishielectric.ahu.app.vehicle.R;
import com.mitsubishielectric.ahu.app.vehicle.common.components.INumberPicker;
import com.mitsubishielectric.ahu.app.vehicle.common.components.Util;
import com.mitsubishielectric.ahu.app.vehicle.common.components.VolumeNumberPicker;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.UiResourceConstant;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiConstants;
import com.mitsubishielectric.ahu.app.vehicle.common.constant.VehicleHmiLogId;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.ExternalInputKeyServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.vehicle.domain.model.trip.VehicleTripPropertyPool;
import com.mitsubishielectric.ahu.app.vehicle.presentation.presenter.settings.VehicleSettingsDetailPresenter;
import com.mitsubishielectric.ahu.app.vehicle.presentation.view.IRootUpdater;

import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.lib.vsmserviceinterface.VsmServiceInterfaceConstants;

/**
 * @brief Implementation for VolumeAdjustment class.
 *          VolumeAdjustment contains the implementations for volume settings of Volume adjustment
 *          extends Fragment class.
 */
public class VolumeAdjustmentFragment extends Fragment implements
        SeekBar.OnSeekBarChangeListener, View.OnTouchListener, View.OnClickListener,
        IAudioSettingsView, IRootUpdater,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, ListPageScrollerFragment
        .IListPageScrollerAddListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = VehicleHmiConstants.TAG;

    /**
     * Variable to store minimum value of centre touch area of seekbar.
     */
    private static final int MINIMUM_CENTRE_TOUCH_AREA_VALUE_OF_SEEK_BAR_FOR_SEVEN_INCH = 320;

    /**
     * Variable to store maximum value of centre touch area of seekbar.
     */
    private static final int MAXIMUM_CENTRE_TOUCH_AREA_VALUE_OF_SEEK_BAR_FOR_SEVEN_INCH = 405;

    /**
     * Variable to store minimum value of centre touch area of seekbar.
     */
    private static final int MINIMUM_CENTRE_TOUCH_AREA_VALUE_OF_SEEK_BAR_FOR_TEN_POINT_TWO_FIVE_INCH = 408;

    /**
     * Variable to store maximum value of centre touch area of seekbar.
     */
    private static final int MAXIMUM_CENTRE_TOUCH_AREA_VALUE_OF_SEEK_BAR_FOR_TEN_POINT_TWO_FIVE_INCH = 479;

    /**
     * Variable to store minimum value of centre touch area of seekbar.
     */
    private static final int MINIMUM_CENTRE_TOUCH_AREA_VALUE_OF_SEEK_BAR_FOR_TEN_POINT_ONE_P = 351;

    /**
     * Variable to store maximum value of centre touch area of seekbar.
     */
    private static final int MAXIMUM_CENTRE_TOUCH_AREA_VALUE_OF_SEEK_BAR_FOR_TEN_POINT_ONE_P = 422;

    /**
     * Instance of LogDog
     */
    private LogUtility mLoggerInstance
            = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);

    /**
     * Variable to store the progress value for Voice.
     */
    private int mVoiceChangesValue = VehicleHmiConstants.VOLUME_MINVAL;

    /**
     * Variable to store the progress value for Phone.
     */
    private int mPhoneChangesValue = VehicleHmiConstants.VOLUME_MINVAL;

    /**
     * Variable to store the progress value for Ringtone.
     */
    private int mRingtoneChangesValue = VehicleHmiConstants.VOLUME_MINVAL;

    /**
     * Variable to store the progress value for Media.
     */
    private int mMediaChangesValue = VehicleHmiConstants.VOLUME_MINVAL;

    /**
     * Variable to store the progress value for Media.
     */
    private int mNavigationChangesValue = VehicleHmiConstants.VOLUME_MINVAL;

    /**
     * Variable holds the displacement value of the scroll bar.
     */
    private int mDisplacement = VehicleHmiConstants.ZERO_VALUE;

    /**
     * Variable holds the scroll view height.
     */
    private int mScrollHeight = VehicleHmiConstants.ZERO_VALUE;

    /**
     * Variable holds the scroll view bottom.
     */
    private int mScrollBottom = VehicleHmiConstants.ZERO_VALUE;

    /**
     * Instance of ListPageScrollerFragment.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Variable to store ScrollView instance.
     */
    private ScrollView mVolumeScrollView;

    /**
     * Seekbar to adjust volume for Mic.
     */
    private SeekBar mSeekbarMedia;

    /**
     * Seekbar to adjust volume for Phone.
     */
    private SeekBar mSeekbarPhone;

    /**
     * Seekbar to adjust volume for ringtone.
     */
    private SeekBar mSeekbarRingtone;

    /**
     * Seekbar to adjust volume for Navigation.
     */
    private SeekBar mSeekbarNavigation;

    /**
     * Seekbar to adjust volume for Voice.
     */
    private SeekBar mSeekbarVoice;

    /**
     * ImageView to increase volume for Media.
     */
    private ImageView mButtonMediaIncrement;

    /**
     * ImageView to increase volume for Media parent view.
     */
    private ImageView mButtonMediaIncrementParentView;

    /**
     * ImageView to decrease volume for Media.
     */
    private ImageView mButtonMediaDecrement;

    /**
     * ImageView to decrease volume for Media parent view.
     */
    private ImageView mButtonMediaDecrementParentView;

    /**
     * ImageView to increase volume for voice.
     */
    private ImageView mButtonVoiceIncrement;

    /**
     * ImageView to increase volume for voice parent view.
     */
    private ImageView mButtonVoiceIncrementParentView;

    /**
     * ImageView to decrease volume for Voice.
     */
    private ImageView mButtonVoiceDecrement;

    /**
     * ImageView to decrease volume for Voice parent view.
     */
    private ImageView mButtonVoiceDecrementParentView;

    /**
     * ImageView to increase volume for Phone.
     */
    private ImageView mButtonPhoneIncrement;

    /**
     * ImageView to decrease volume for Phone.
     */
    private ImageView mButtonPhoneDecrement;

    /**
     * ImageView to increase volume for Phone parent view.
     */
    private ImageView mButtonPhoneIncrementParentView;

    /**
     * ImageView to decrease volume for Phone parent view.
     */
    private ImageView mButtonPhoneDecrementParentView;

    /**
     * ImageView to increase volume for Ringtone.
     */
    private ImageView mButtonRingtoneIncrement;

    /**
     * ImageView to decrease volume for Ringtone.
     */
    private ImageView mButtonRingtoneDecrement;

    /**
     * ImageView to increase volume for Navigation.
     */
    private ImageView mButtonNavigationIncrement;

    /**
     * ImageView to decrease volume for Navigation.
     */
    private ImageView mButtonNavigationDecrement;

    /**
     * ImageView to increase volume for Ringtone parent view.
     */
    private ImageView mButtonRingtoneIncrementParentView;

    /**
     * ImageView to decrease volume for Ringtone parent view.
     */
    private ImageView mButtonRingtoneDecrementParentView;

    /**
     * ImageView to increase volume for Navigation parent view.
     */
    private ImageView mButtonNavigationIncrementParentView;

    /**
     * ImageView to decrease volume for Navigation parent view.
     */
    private ImageView mButtonNavigationDecrementParentView;

    /**
     * TextView to display volume for bass.
     */
    private TextView mTextViewVoice;

    /**
     * TextView to display volume for middle.
     */
    private TextView mTextViewPhone;

    /**
     * TextView to display volume for ringtone.
     */
    private TextView mTextViewRingtone;

    /**
     * TextView to display volume for treble.
     */
    private TextView mTextViewMedia;

    /**
     * TextView to display volume for navigation.
     */
    private TextView mTextViewNavigation;

    /**
     * Variable to store media image.
     */
    private ImageView mImgMedia;

    /**
     * Variable to store phone image.
     */
    private ImageView mImgPhone;

    /**
     * Variable to store voice recognition image.
     */
    private ImageView mImgRingtone;

    /**
     * Variable to store navigation image.
     */
    private ImageView mImgNavigation;
    /**
     * Instance of ExternalInputKeyServiceInterfaceManager
     */
    private ExternalInputKeyServiceInterfaceManager mExternalInputKeyServiceInterfaceManager
            = ExternalInputKeyServiceInterfaceManager.getInstance();

    /**
     * Variable to store voice recognition image.
     */
    private ImageView mImgVoiceRecognition;

    /**
     * RelativeLayout to display volume for bass.
     */
    private View mRelativeLayoutVoice;

    /**
     * RelativeLayout to display volume for middle.
     */
    private View mRelativeLayoutPhone;

    /**
     * Variable for ringtone parent layout
     */
    private View mRelativeLayoutRingtone;

    /**
     * RelativeLayout to display volume for treble.
     */
    private View mRelativeLayoutMedia;

    /**
     * RelativeLayout to display volume for navigation.
     */
    private View mRelativeLayoutNavigation;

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
    private View mHeaderLayout;

    /**
     * Screen Size
     */
    private int mScreenSize;

    /**
     * TextView Phone Head
     */
    private TextView mTextViewPhoneHead;

    /**
     * TextView Voice Head
     */
    private TextView mTextViewRingtoneHead;

    /**
     * TextView Media Head
     */
    private TextView mTextViewMediaHead;

    /**
     * TextView Navigation Head
     */
    private TextView mTextViewNavigationHead;

    /**
     * TextView Voice Head
     */
    private TextView mTextViewVoiceHead;

    /**
     * Phone Number picker
     */
    private VolumeNumberPicker mPhoneNumberPicker;

    /**
     * Ringtone Number picker
     */
    private VolumeNumberPicker mRingtoneNumberPicker;

    /**
     * Media Number picker
     */
    private VolumeNumberPicker mMediaNumberPicker;

    /**
     * Voice Number picker
     */
    private VolumeNumberPicker mVoiceNumberPicker;

    /**
     * Navigation Number picker
     */
    private VolumeNumberPicker mNavNumberPicker;

    /**
     * To store coordinates of a view.
     */
    private Point mSeekStartPoint;

    /**
     * Variable to store progressbar touch status.
     */
    private boolean mTouchOutside;

    /**
     * TextView Descreption
     */
    private TextView mTextDescreption;

    /**
     * LinearLayout to media container.
     */
    private LinearLayout mLlMedia;
    /**
     * LinearLayout to phone container.
     */
    private LinearLayout mLlPhone;

    /**
     * LinearLayout for ringtone container.
     */
    private LinearLayout mLlRingtone;

    /**
     * LinearLayout to navigation container.
     */
    private LinearLayout mLlNavigation;
    /**
     * LinearLayout to voice container.
     */
    private LinearLayout mLlVoice;

    /**
     * Application Context.
     */
    private Context mContext;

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
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : object of LayoutInflater.
     * @param container : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : current view instance.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        mInflatedView = inflater.inflate(R.layout.fragment_volume_adjustment, container,
                false);
        mContext = mInflatedView.getContext();
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        mScreenSize = VehicleTripPropertyPool.getInstance().getObservable(
                VehicleHmiConstants.ScreenPropertyId.SCREEN_SIZE).getData();
        mUtil = new Util();
        if (isCustomScrollBarEnabled()) {
            mVolumeScrollView = mInflatedView.findViewById(R.id.scroll_view_volume);
            mListPageScrollerFragment = new ListPageScrollerFragment();
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_scroll_bar, mListPageScrollerFragment);
            mListPageScrollerFragment.setListPagerAddListener(this);
            fragmentTransaction.commitNow();
            TraceLog.log(Log.INFO, TAG, "onCreateView ListPageScrollerFragment :");
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        } else {
            TraceLog.log(Log.INFO, TAG, "CustomScrollBarEnabled is not added");
        }
        initView();
        if (mScreenSize != CommonControlConstants.ScreenSize.SEVEN_INCH && mHeaderLayout != null) {
            mHeaderLayout.setVisibility(View.GONE);
        }
        updateView();
        TraceLog.exitLog();
        return mInflatedView;
    }

    /**
     * @brief - Initialize Views
     */
    private void initView() {
        mHeaderLayout = mInflatedView.findViewById(R.id.frame_layout_settings_common_title);
        mRelativeLayoutVoice = mInflatedView.findViewById(R.id.relative_layout_volume_voice);
        mRelativeLayoutPhone = mInflatedView.findViewById(R.id.relative_layout_volume_phone);
        mRelativeLayoutRingtone = mInflatedView.findViewById(R.id.relative_layout_volume_ringtone);
        mRelativeLayoutMedia = mInflatedView.findViewById(R.id.relative_layout_volume_media);
        mRelativeLayoutNavigation = mInflatedView.findViewById(R.id.relative_layout_volume_navigation);
        if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR || mScreenSize
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            mTextViewMediaHead = mInflatedView.findViewById(R.id.txt_media_content);
            mTextViewPhoneHead = mInflatedView.findViewById(R.id.txt_phone_content);
            mTextViewRingtoneHead = mInflatedView.findViewById(R.id.txt_ringtone_content);
            mTextViewVoiceHead = mInflatedView.findViewById(R.id.txt_voice_content);
            mTextViewNavigationHead = mInflatedView.findViewById(R.id.txt_nav_content);
            mPhoneNumberPicker = mInflatedView.findViewById(R.id.num_phone);
            mRingtoneNumberPicker = mInflatedView.findViewById(R.id.num_ringtone);
            mMediaNumberPicker = mInflatedView.findViewById(R.id.num_media);
            mVoiceNumberPicker = mInflatedView.findViewById(R.id.num_voice);
            mNavNumberPicker = mInflatedView.findViewById(R.id.num_nav);
            mTextDescreption = mInflatedView.findViewById(R.id.txt_Descreption);
            int[] minMax = new int[VehicleHmiConstants.VOLUME_ADJUST_MAX_VALUE];
            for (int index = 0; index < VehicleHmiConstants.VOLUME_ADJUST_MAX_VALUE; index++) {
                minMax[index] = index;
            }
            mPhoneNumberPicker.setMinMax(minMax);
            mRingtoneNumberPicker.setMinMax(minMax);
            mMediaNumberPicker.setMinMax(minMax);
            mVoiceNumberPicker.setMinMax(minMax);
            mNavNumberPicker.setMinMax(minMax);


            mPhoneNumberPicker.addPresenterListener(new INumberPicker() {
                @Override
                public void onClick() {
                    mPhoneChangesValue = mPhoneNumberPicker.getNumberPickerValue();
                    mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                            .VOLUME_PHONE, mPhoneChangesValue);
                }

                @Override
                public void onLongClick(int value) {
                    mPhoneChangesValue = mPhoneNumberPicker.getNumberPickerValue();
                    mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                            .VOLUME_PHONE, mPhoneChangesValue);
                }

                @Override
                public void onLongClickRelease() {
                    mPhoneChangesValue = mPhoneNumberPicker.getNumberPickerValue();
                    mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                            .VOLUME_PHONE, mPhoneChangesValue);
                }

                @Override
                public void onTouch(MotionEvent event) {
                }
            });

            mRingtoneNumberPicker.addPresenterListener(new INumberPicker() {
                @Override
                public void onClick() {
                    mRingtoneChangesValue = mRingtoneNumberPicker.getNumberPickerValue();
                    mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                            .VOLUME_RINGTONE, mRingtoneChangesValue);
                }

                @Override
                public void onLongClick(int value) {
                    mRingtoneChangesValue = mRingtoneNumberPicker.getNumberPickerValue();
                    mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                            .VOLUME_RINGTONE, mRingtoneChangesValue);
                }

                @Override
                public void onLongClickRelease() {
                    mRingtoneChangesValue = mRingtoneNumberPicker.getNumberPickerValue();
                    mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                            .VOLUME_RINGTONE, mRingtoneChangesValue);
                }

                @Override
                public void onTouch(MotionEvent event) {
                }
            });

            mMediaNumberPicker.addPresenterListener(new INumberPicker() {
                @Override
                public void onClick() {
                    mMediaChangesValue = mMediaNumberPicker.getNumberPickerValue();
                    mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                            .VOLUME_MEDIA, mMediaChangesValue);
                }

                @Override
                public void onLongClick(int value) {
                    mMediaChangesValue = mMediaNumberPicker.getNumberPickerValue();
                    mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                            .VOLUME_MEDIA, mMediaChangesValue);
                }

                @Override
                public void onLongClickRelease() {
                    mMediaChangesValue = mMediaNumberPicker.getNumberPickerValue();
                    mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                            .VOLUME_MEDIA, mMediaChangesValue);
                }

                @Override
                public void onTouch(MotionEvent event) {
                }
            });

            mVoiceNumberPicker.addPresenterListener(new INumberPicker() {
                @Override
                public void onClick() {
                    mVoiceChangesValue = mVoiceNumberPicker.getNumberPickerValue();
                    mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                            .VOLUME_VOICE, mVoiceChangesValue);
                }

                @Override
                public void onLongClick(int value) {
                    mVoiceChangesValue = mVoiceNumberPicker.getNumberPickerValue();
                    mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                            .VOLUME_VOICE, mVoiceChangesValue);
                }

                @Override
                public void onLongClickRelease() {
                    mVoiceChangesValue = mVoiceNumberPicker.getNumberPickerValue();
                    mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                            .VOLUME_VOICE, mVoiceChangesValue);
                }

                @Override
                public void onTouch(MotionEvent event) {
                }
            });

            mNavNumberPicker.addPresenterListener(new INumberPicker() {
                @Override
                public void onClick() {
                    mNavigationChangesValue = mNavNumberPicker.getNumberPickerValue();
                    mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                            .VOLUME_NAVIGATION, mNavigationChangesValue);
                }

                @Override
                public void onLongClick(int value) {
                    mNavigationChangesValue = mNavNumberPicker.getNumberPickerValue();
                    mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                            .VOLUME_NAVIGATION, mNavigationChangesValue);
                }

                @Override
                public void onLongClickRelease() {
                    mNavigationChangesValue = mNavNumberPicker.getNumberPickerValue();
                    mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                            .VOLUME_NAVIGATION, mNavigationChangesValue);
                }

                @Override
                public void onTouch(MotionEvent event) {
                }
            });

            mTextViewNavigationHead.setText(Util.getStringResource(getContext(), UiResourceConstant
                    .VF_TEXT_VOLUME_NAVIGATION_TEXT));
            mTextViewMediaHead.setText(Util.getStringResource(getContext(), UiResourceConstant
                    .VF_TEXT_VOLUME_MEDIA_TEXT));
            mTextViewRingtoneHead.setText(Util.getStringResource(getContext(), UiResourceConstant
                    .VF_TEXT_VOLUME_RINGTONE_TEXT));
            mTextViewPhoneHead.setText(Util.getStringResource(getContext(), UiResourceConstant
                    .VF_TEXT_VOLUME_PHONE_TEXT));
            mTextViewVoiceHead.setText(Util.getStringResource(getContext(), UiResourceConstant
                    .VF_TEXT_VOLUME_VOICE_TEXT));
            mTextDescreption.setText(Util.getStringResource(getContext(), UiResourceConstant
                    .VF_TEXT_VOLUME_DESCRIPTION));

        } else {
            mTextViewScreenTitle = mInflatedView.findViewById(R.id.text_settings_item_title);
            mBtnBackButton = mInflatedView.findViewById(R.id.image_back_button);
            if (mBtnBackButton != null) {
                mBtnBackButton.setOnClickListener(this);
            }
            mImgMedia = mInflatedView.findViewById(R.id.image_media);
            mImgPhone = mInflatedView.findViewById(R.id.image_phone);
            mImgRingtone = mInflatedView.findViewById(R.id.image_ringtone);
            mImgNavigation = mInflatedView.findViewById(R.id.image_navigation);
            mImgVoiceRecognition = mInflatedView.findViewById(R.id.image_voice);

            mSeekbarMedia = mInflatedView.findViewById(R.id.seekbar_volume_media);
            mSeekbarVoice = mInflatedView.findViewById(R.id.seekbar_volume_voice);
            mSeekbarPhone = mInflatedView.findViewById(R.id.seekbar_volume_phone);
            mSeekbarRingtone = mInflatedView.findViewById(R.id.seekbar_volume_ringtone);
            mSeekbarNavigation = mInflatedView.findViewById(R.id.seekbar_volume_navigation);
            mButtonVoiceIncrement = mInflatedView.findViewById(R.id.button_increment_volume_voice);
            mButtonPhoneIncrement = mInflatedView.findViewById(R.id.button_increment_volume_phone);
            mButtonRingtoneIncrement = mInflatedView.findViewById(R.id.button_increment_volume_ringtone);
            mButtonMediaIncrement = mInflatedView.findViewById(R.id.button_increment_volume_media);
            mButtonNavigationIncrement = mInflatedView.findViewById(R.id
                    .button_increment_volume_navigation);
            mButtonVoiceDecrement = mInflatedView.findViewById(R.id.button_decrement_volume_voice);
            mButtonPhoneDecrement = mInflatedView.findViewById(R.id.button_decrement_volume_phone);
            mButtonRingtoneDecrement = mInflatedView.findViewById(R.id.button_decrement_volume_ringtone);
            mButtonMediaDecrement = mInflatedView.findViewById(R.id.button_decrement_volume_media);
            mButtonNavigationDecrement = mInflatedView.findViewById(R.id
                    .button_decrement_volume_navigation);

            mButtonVoiceIncrementParentView = mInflatedView.findViewById(R.id.button_increment_volume_voice_parent);
            mButtonPhoneIncrementParentView = mInflatedView.findViewById(R.id.button_increment_volume_phone_parent);
            mButtonRingtoneIncrementParentView = mInflatedView.findViewById(R.id
                    .button_increment_volume_ringtone_parent);
            mButtonMediaIncrementParentView = mInflatedView.findViewById(R.id.button_increment_volume_media_parent);
            mButtonNavigationIncrementParentView = mInflatedView.findViewById(R.id
                    .button_increment_volume_navigation_parent);
            mButtonVoiceDecrementParentView = mInflatedView.findViewById(R.id.button_decrement_volume_voice_parent);
            mButtonPhoneDecrementParentView = mInflatedView.findViewById(R.id.button_decrement_volume_phone_parent);
            mButtonRingtoneDecrementParentView = mInflatedView.findViewById(R.id
                    .button_decrement_volume_ringtone_parent);
            mButtonMediaDecrementParentView = mInflatedView.findViewById(R.id.button_decrement_volume_media_parent);
            mButtonNavigationDecrementParentView = mInflatedView.findViewById(R.id
                    .button_decrement_volume_navigation_parent);

            mTextViewMedia = mInflatedView.findViewById(R.id.text_volume_media_progress);
            mTextViewVoice = mInflatedView.findViewById(R.id.text_volume_voice_progress);
            mTextViewPhone = mInflatedView.findViewById(R.id.text_volume_phone_progress);
            mTextViewRingtone = mInflatedView.findViewById(R.id.text_volume_ringtone_progress);
            mTextViewNavigation = mInflatedView.findViewById(R.id.text_volume_navigation_progress);
            mSeekbarVoice.setThumb(Util.getImageFromResourceManager(mInflatedView.getContext(),
                    UiResourceConstant.IC_EQUALIZER_SEEK_THUMB));
            mSeekbarPhone.setThumb(Util.getImageFromResourceManager(mInflatedView.getContext(),
                    UiResourceConstant.IC_EQUALIZER_SEEK_THUMB));
            mSeekbarMedia.setThumb(Util.getImageFromResourceManager(mInflatedView.getContext(),
                    UiResourceConstant.IC_EQUALIZER_SEEK_THUMB));
            mSeekbarNavigation.setThumb(Util.getImageFromResourceManager(mInflatedView.getContext(),
                    UiResourceConstant.IC_EQUALIZER_SEEK_THUMB));
            mSeekbarRingtone.setThumb(Util.getImageFromResourceManager(mInflatedView.getContext(),
                    UiResourceConstant.IC_EQUALIZER_SEEK_THUMB));

            mSeekbarVoice.setThumbOffset(VehicleHmiConstants.SEEKBAR_THUMB_OFFSET_VOL_ADJ);
            mSeekbarPhone.setThumbOffset(VehicleHmiConstants.SEEKBAR_THUMB_OFFSET_VOL_ADJ);
            mSeekbarMedia.setThumbOffset(VehicleHmiConstants.SEEKBAR_THUMB_OFFSET_VOL_ADJ);
            mSeekbarNavigation.setThumbOffset(VehicleHmiConstants.SEEKBAR_THUMB_OFFSET_VOL_ADJ);
            mSeekbarRingtone.setThumbOffset(VehicleHmiConstants.SEEKBAR_THUMB_OFFSET_VOL_ADJ);

            mSeekbarMedia.setOnSeekBarChangeListener(this);
            mSeekbarVoice.setOnSeekBarChangeListener(this);
            mSeekbarPhone.setOnSeekBarChangeListener(this);
            mSeekbarRingtone.setOnSeekBarChangeListener(this);
            mSeekbarNavigation.setOnSeekBarChangeListener(this);
            mButtonVoiceIncrement.setOnTouchListener(this);
            mButtonPhoneIncrement.setOnTouchListener(this);
            mButtonRingtoneIncrement.setOnTouchListener(this);
            mButtonMediaIncrement.setOnTouchListener(this);
            mButtonNavigationIncrement.setOnTouchListener(this);
            mButtonVoiceDecrement.setOnTouchListener(this);
            mButtonPhoneDecrement.setOnTouchListener(this);
            mButtonRingtoneDecrement.setOnTouchListener(this);
            mButtonMediaDecrement.setOnTouchListener(this);
            mButtonNavigationDecrement.setOnTouchListener(this);
            mButtonVoiceIncrement.setOnClickListener(this);
            mButtonPhoneIncrement.setOnClickListener(this);
            mButtonRingtoneIncrement.setOnClickListener(this);
            mButtonMediaIncrement.setOnClickListener(this);
            mButtonNavigationIncrement.setOnClickListener(this);
            mButtonVoiceDecrement.setOnClickListener(this);
            mButtonPhoneDecrement.setOnClickListener(this);
            mButtonRingtoneDecrement.setOnClickListener(this);
            mButtonMediaDecrement.setOnClickListener(this);
            mButtonNavigationDecrement.setOnClickListener(this);

            mButtonVoiceIncrementParentView.setOnTouchListener(this);
            mButtonPhoneIncrementParentView.setOnTouchListener(this);
            mButtonRingtoneIncrementParentView.setOnTouchListener(this);
            mButtonMediaIncrementParentView.setOnTouchListener(this);
            mButtonNavigationIncrementParentView.setOnTouchListener(this);
            mButtonVoiceDecrementParentView.setOnTouchListener(this);
            mButtonPhoneDecrementParentView.setOnTouchListener(this);
            mButtonRingtoneDecrementParentView.setOnTouchListener(this);
            mButtonMediaDecrementParentView.setOnTouchListener(this);
            mButtonNavigationDecrementParentView.setOnTouchListener(this);
            mButtonVoiceIncrementParentView.setOnClickListener(this);
            mButtonPhoneIncrementParentView.setOnClickListener(this);
            mButtonRingtoneIncrementParentView.setOnClickListener(this);
            mButtonMediaIncrementParentView.setOnClickListener(this);
            mButtonNavigationIncrementParentView.setOnClickListener(this);
            mButtonVoiceDecrementParentView.setOnClickListener(this);
            mButtonPhoneDecrementParentView.setOnClickListener(this);
            mButtonRingtoneDecrementParentView.setOnClickListener(this);
            mButtonMediaDecrementParentView.setOnClickListener(this);
            mButtonNavigationDecrementParentView.setOnClickListener(this);

            int minTouchArea = 0;
            int maxTouchArea = 0;
            if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH) {
                minTouchArea = MINIMUM_CENTRE_TOUCH_AREA_VALUE_OF_SEEK_BAR_FOR_SEVEN_INCH;
                maxTouchArea = MAXIMUM_CENTRE_TOUCH_AREA_VALUE_OF_SEEK_BAR_FOR_SEVEN_INCH;
            } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                minTouchArea = MINIMUM_CENTRE_TOUCH_AREA_VALUE_OF_SEEK_BAR_FOR_TEN_POINT_ONE_P;
                maxTouchArea = MAXIMUM_CENTRE_TOUCH_AREA_VALUE_OF_SEEK_BAR_FOR_TEN_POINT_ONE_P;
            } else if (mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
                minTouchArea = MINIMUM_CENTRE_TOUCH_AREA_VALUE_OF_SEEK_BAR_FOR_TEN_POINT_TWO_FIVE_INCH;
                maxTouchArea = MAXIMUM_CENTRE_TOUCH_AREA_VALUE_OF_SEEK_BAR_FOR_TEN_POINT_TWO_FIVE_INCH;
            } else {
                TraceLog.log(VehicleHmiConstants.TAG, "mScreenSize : " + mScreenSize);
            }
            mLlMedia = mInflatedView.findViewById(R.id.ll_media);
            mLlPhone = mInflatedView.findViewById(R.id.ll_phone);
            mLlRingtone = mInflatedView.findViewById(R.id.ll_ringtone);
            mLlNavigation = mInflatedView.findViewById(R.id.ll_navigation);
            mLlVoice = mInflatedView.findViewById(R.id.ll_voice);
            mSeekStartPoint = getCoordinateOfView(mSeekbarMedia);

            setTouchListener(mSeekbarMedia, mLlMedia, minTouchArea, maxTouchArea);
            setTouchListener(mSeekbarPhone, mLlPhone, minTouchArea, maxTouchArea);
            setTouchListener(mSeekbarRingtone, mLlRingtone, minTouchArea, maxTouchArea);
            setTouchListener(mSeekbarNavigation, mLlNavigation, minTouchArea, maxTouchArea);
            setTouchListener(mSeekbarVoice, mLlVoice, minTouchArea, maxTouchArea);
            //initialize scroll bar
            TraceLog.log(Log.INFO, TAG, "vertical scrollbar drawed");
            mVolumeScrollView.setVerticalScrollBarEnabled(true);
            mVolumeScrollView.setScrollbarFadingEnabled(true);
            mVolumeScrollView.setScrollBarDefaultDelayBeforeFade(VehicleHmiConstants.FADE_DELAY);
            mVolumeScrollView.scrollTo(VehicleHmiConstants.ZERO_VALUE, VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
            if (isCustomScrollBarEnabled()) {
                mVolumeScrollView.setOnScrollChangeListener(new View.OnScrollChangeListener() {
                    @Override
                    public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                        int scrollChange = mVolumeScrollView.getScrollY();
                        mDisplacement = scrollChange;
                        TraceLog.log(Log.INFO, TAG, "onScrollChange mDisplacement:" + mDisplacement
                                + "scrollYChange:" + scrollChange);
                        if (mListPageScrollerFragment.isAdded()) {
                            TraceLog.log(Log.INFO, TAG, "mListPageScrollerFragment added :");
                            if (isScrollTop(scrollChange)) {
                                mListPageScrollerFragment.enableDisableUpDownButton(
                                        CommonControlConstants.UP_BUTTON, false);
                                mListPageScrollerFragment.enableDisableUpDownButton(
                                        CommonControlConstants.DOWN_BUTTON, true);
                            } else if (isScrollBottom(scrollChange)) {
                                mListPageScrollerFragment.enableDisableUpDownButton(
                                        CommonControlConstants.UP_BUTTON, true);
                                mListPageScrollerFragment.enableDisableUpDownButton(
                                        CommonControlConstants.DOWN_BUTTON, false);
                            } else {
                                mListPageScrollerFragment.enableDisableUpDownButton(
                                        CommonControlConstants.UP_BUTTON, true);
                                mListPageScrollerFragment.enableDisableUpDownButton(
                                        CommonControlConstants.DOWN_BUTTON, true);
                            }
                        } else {
                            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUST_FRAGMENT_NOT_ADDED);
                        }
                    }
                });
                new Handler().postDelayed(new Runnable() {
                    @Override
                    public void run() {

                        if (isCustomScrollBarEnabled()) {
                            if (mDisplacement == VehicleHmiConstants.ZERO_VALUE) {
                                //initialize scroll view when loading for first time
                                mScrollHeight = mVolumeScrollView.getHeight();
                                mScrollBottom = mVolumeScrollView.getChildAt(VehicleHmiConstants
                                        .ZERO_VALUE).getBottom();
                                TraceLog.log(Log.INFO, TAG,
                                        "ScrollHeight:" + mScrollHeight + "ScrollBottom:" + mScrollBottom);
                                mListPageScrollerFragment.initialize(mScrollHeight);
                                if (mListPageScrollerFragment.isAdded()) {
                                    TraceLog.log(Log.INFO, TAG, "updateVolumeSettings butn visiblity");
                                    mListPageScrollerFragment.enableDisableUpDownButton(
                                            CommonControlConstants.UP_BUTTON, false);
                                    mListPageScrollerFragment.enableDisableUpDownButton(
                                            CommonControlConstants.DOWN_BUTTON, true);
                                }
                                //initialize scroll bar
                                TraceLog.log(Log.INFO, TAG, "vertical scrollbar drawed");
                                mVolumeScrollView.setVerticalScrollBarEnabled(true);
                                mVolumeScrollView.setScrollbarFadingEnabled(true);
                                mVolumeScrollView.setScrollBarDefaultDelayBeforeFade(VehicleHmiConstants.FADE_DELAY);
                                mVolumeScrollView.scrollTo(VehicleHmiConstants.ZERO_VALUE,
                                        VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
                            } else {
                                TraceLog.log(Log.INFO, TAG, "already initialized");
                            }
                        } else {
                            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CUSTOM_SCROLLBAR_ENABLED_NOT_ADDED);
                        }
                    }
                }, 2000);

            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_CUSTOM_SCROLLBAR_ENABLED_NOT_ADDED);
            }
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
     * @brief method for handling number picker outside touch for 7 inch varient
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
                                || event.getY() > mSeekStartPoint.y + mSeekbarMedia.getHeight()
                                || event.getX() < mSeekStartPoint.x
                                || event.getX() > mSeekStartPoint.x + mSeekbarMedia.getWidth()) {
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
     * @brief Click listeners of the class.
     * @param view : object of View.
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
     * @brief Callback methods to listen seek bar progress change.
     * @param seekBar : object of Seekbar.
     * @param progress : current progress of seekbar.
     * @param fromUser : boolean value, True if the progress change was initiated by the user.
     */
    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        TraceLog.entryLog();
        if (fromUser) {
            int currentProgress = progress + VehicleHmiConstants.VOLUME_MINVAL;
            updateText(seekBar.getId(), currentProgress);
            setValues(seekBar.getId(), currentProgress);
            TraceLog.log(Log.INFO, TAG, "onProgressChanged" + currentProgress);
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUST_CURRENT_PROGRESS, currentProgress);

        }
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
        int progress = seekBar.getProgress() + VehicleHmiConstants.VOLUME_MINVAL;
        setValues(seekBar.getId(), progress);
        TraceLog.exitLog();
    }

    /**
     * @brief Touch listeners of the class.
     * @param v : object of View.
     * @param event : object of MotionEvent.
     */
    @Override
    public boolean onTouch(View v, MotionEvent event) {
        TraceLog.entryLog();
        if (v != null) {
            if (mAction == null) {
                mAction = new Runnable() {
                    @Override
                    public void run() {
                        findButtonAction(mTouchedId);
                        mHandlerInstance.postDelayed(this, VehicleHmiConstants.REPEAT_HANDLER_DELAY);
                    }
                };
            }
            if (v.getId() == R.id.image_back_button) {
                subscribeExternalKeyListner();
                v.setSoundEffectsEnabled(true);
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                            || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE_P) {
                        mVehicleSettingsDetailPresenter.setBackButtonPressed();
                    }
                    mVehicleSettingsDetailPresenter.updateView();
                }
            } else {
                v.setSoundEffectsEnabled(false);
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        TraceLog.log(Log.INFO, TAG, "Touched");
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUST_TOUCHED);
                        v.performClick();
                        mTouchedId = v.getId();
                        mTouched = true;
                        mHandlerInstance.postDelayed(mAction, VehicleHmiConstants.HANDLER_DELAY);
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        TraceLog.log(Log.INFO, TAG, "Released");
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUST_RELEASED);

                        if (mTouched) {
                            findButtonAction(mTouchedId);
                        }
                        if (mHandlerInstance != null) {
                            mHandlerInstance.removeCallbacks(mAction);
                        }
                        mTouched = false;
                        break;
                    default:
                        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUST_NOT_HANDLE);

                        break;
                }
            }
        }
        TraceLog.exitLog();
        return false;
    }

    /**
     * @brief Method to updateEqualizerSettings.
     * @param voice : voice value.
     * @param phone : phone value.
     * @param ring : ringtone value.
     * @param media : media value.
     * @param navi : navigation value.
     */
    public void updateEqualizerSettings(int voice, int phone, int ring, int media, int navi) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "equalizerValues" + voice + phone + ring + media + navi);
        mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUST_EQUALIZER_VALUE,
                new Integer[]{voice, phone, media, navi});

        if (isAdded()) {
            mVoiceChangesValue = voice;
            mPhoneChangesValue = phone;
            mMediaChangesValue = media;
            mNavigationChangesValue = navi;
            mRingtoneChangesValue = ring;
            // Setting equalizer volume in seekbar

            if (mMediaChangesValue == VehicleHmiConstants.INVALID_INT_VALUE) {
                mRelativeLayoutMedia.setVisibility(View.GONE);
            } else {
                if (mRelativeLayoutMedia.getVisibility() != View.VISIBLE) {
                    mRelativeLayoutMedia.setVisibility(View.VISIBLE);
                }
                if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    mMediaNumberPicker.setNumberPickerCurrentValue(mMediaChangesValue);
                } else {
                    mSeekbarMedia.setProgress(mMediaChangesValue
                            - VehicleHmiConstants.VOLUME_MINVAL);
                    mTextViewMedia.setText(getDisplayText(mMediaChangesValue));
                    validateButtons(R.id.button_increment_volume_media_parent, mMediaChangesValue);
                    updateDrawableIcons(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT);
                }
            }

            if (mVoiceChangesValue == VehicleHmiConstants.INVALID_INT_VALUE) {
                mRelativeLayoutVoice.setVisibility(View.GONE);
            } else {
                if (mRelativeLayoutVoice.getVisibility() != View.VISIBLE) {
                    mRelativeLayoutVoice.setVisibility(View.VISIBLE);
                }
                if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    mVoiceNumberPicker.setNumberPickerCurrentValue(mVoiceChangesValue);
                } else {
                    mSeekbarVoice
                            .setProgress(mVoiceChangesValue - VehicleHmiConstants.VOLUME_MINVAL);
                    mTextViewVoice.setText(getDisplayText(mVoiceChangesValue));
                    validateButtons(R.id.button_increment_volume_voice_parent, mVoiceChangesValue);
                    updateDrawableIcons(AudioModeManager.VOLUME_GROUP_VR);
                }
            }

            if (mPhoneChangesValue == VehicleHmiConstants.INVALID_INT_VALUE) {
                mRelativeLayoutPhone.setVisibility(View.GONE);
            } else {
                if (mRelativeLayoutPhone.getVisibility() != View.VISIBLE) {
                    mRelativeLayoutPhone.setVisibility(View.VISIBLE);
                }
                if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    mPhoneNumberPicker.setNumberPickerCurrentValue(mPhoneChangesValue);
                } else {
                    mSeekbarPhone.setProgress(mPhoneChangesValue
                            - VehicleHmiConstants.VOLUME_MINVAL);
                    mTextViewPhone.setText(getDisplayText(mPhoneChangesValue));
                    validateButtons(R.id.button_increment_volume_phone_parent, mPhoneChangesValue);
                    updateDrawableIcons(AudioModeManager.VOLUME_GROUP_PHONE);
                }
            }

            if (mRingtoneChangesValue == VehicleHmiConstants.INVALID_INT_VALUE) {
                mRelativeLayoutRingtone.setVisibility(View.GONE);
            } else {
                if (mRelativeLayoutRingtone.getVisibility() != View.VISIBLE) {
                    mRelativeLayoutRingtone.setVisibility(View.VISIBLE);
                }
                if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    mRingtoneNumberPicker.setNumberPickerCurrentValue(mRingtoneChangesValue);
                } else {
                    mSeekbarRingtone.setProgress(mRingtoneChangesValue
                            - VehicleHmiConstants.VOLUME_MINVAL);
                    mTextViewRingtone.setText(getDisplayText(mRingtoneChangesValue));
                    validateButtons(R.id.button_increment_volume_ringtone_parent, mRingtoneChangesValue);
                    updateDrawableIcons(AudioModeManager.VOLUME_GROUP_RINGTONE);
                }
            }


            if (mNavigationChangesValue == VehicleHmiConstants.INVALID_INT_VALUE) {
                mRelativeLayoutNavigation.setVisibility(View.GONE);
            } else {
                if (mRelativeLayoutNavigation.getVisibility() != View.VISIBLE) {
                    mRelativeLayoutNavigation.setVisibility(View.VISIBLE);
                }
                if (mScreenSize == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                        || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
                    mNavNumberPicker.setNumberPickerCurrentValue(mNavigationChangesValue);
                } else {
                    mSeekbarNavigation.setProgress(mNavigationChangesValue
                            - VehicleHmiConstants.VOLUME_MINVAL);
                    mTextViewNavigation.setText(getDisplayText(mNavigationChangesValue));
                    validateButtons(R.id.button_increment_volume_navigation_parent, mNavigationChangesValue);
                    updateDrawableIcons(AudioModeManager.VOLUME_GROUP_NAVIGATION);
                }
            }
        } else {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUST_FRAGMENT_NOT_ADDED);

        }
        TraceLog.exitLog();
    }

    /**
     * Method to check whether scrollbar enabled for the current screen variant.
     * @return Is scroll enabled fragment boolean
     */
    private boolean isCustomScrollBarEnabled() {
        boolean isCustomScrollBarEnabled;
        if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH
                || mScreenSize == CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            isCustomScrollBarEnabled = true;
        } else {
            isCustomScrollBarEnabled = false;
        }
        return isCustomScrollBarEnabled;
    }

    /**
     * @brief Method to update drawable icons
     */
    private void updateDrawableIcons(int volumeGroup) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "volumeGroup" + volumeGroup);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update equalizer view.
     */
    private void updateView() {
        TraceLog.entryLog();
        if (mScreenSize == CommonControlConstants.ScreenSize.SEVEN_INCH && mTextViewScreenTitle != null) {
            mTextViewScreenTitle.setText(Util.getStringResource(getContext(),
                    UiResourceConstant.VOLUME_ADJUSTMENT));
        }
        updateEqualizerSettings(mVehicleSettingsDetailPresenter.getAudioSettings(
                VsmServiceInterfaceConstants.Kind.VOLUME_VOICE),
                mVehicleSettingsDetailPresenter.getAudioSettings(VsmServiceInterfaceConstants.Kind
                        .VOLUME_PHONE), mVehicleSettingsDetailPresenter.getAudioSettings(
                        VsmServiceInterfaceConstants.Kind.VOLUME_RINGTONE), mVehicleSettingsDetailPresenter
                        .getAudioSettings(VsmServiceInterfaceConstants.Kind.VOLUME_MEDIA),
                mVehicleSettingsDetailPresenter.getAudioSettings(VsmServiceInterfaceConstants.Kind
                        .VOLUME_NAVIGATION));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to identify button action based on + or- buttons.
     * @param id : button id.
     */
    private void findButtonAction(int id) {
        TraceLog.entryLog();
        int slider = VehicleHmiConstants.ZERO_VALUE;
        int modifiedVal = VehicleHmiConstants.ZERO_VALUE;
        int previousVal = VehicleHmiConstants.ZERO_VALUE;
        if (id == R.id.button_increment_volume_voice_parent) {
            slider = R.id.seekbar_volume_voice;
            previousVal = mVoiceChangesValue;
            modifiedVal = increment(mVoiceChangesValue);

        } else if (id == R.id.button_increment_volume_phone_parent) {
            slider = R.id.seekbar_volume_phone;
            previousVal = mPhoneChangesValue;
            modifiedVal = increment(mPhoneChangesValue);

        } else if (id == R.id.button_increment_volume_ringtone_parent) {
            slider = R.id.seekbar_volume_ringtone;
            modifiedVal = increment(mRingtoneChangesValue);

        } else if (id == R.id.button_increment_volume_media_parent) {
            slider = R.id.seekbar_volume_media;
            previousVal = mMediaChangesValue;
            modifiedVal = increment(mMediaChangesValue);

        } else if (id == R.id.button_increment_volume_navigation_parent) {
            slider = R.id.seekbar_volume_navigation;
            previousVal = mNavigationChangesValue;
            modifiedVal = increment(mNavigationChangesValue);

        } else if (id == R.id.button_decrement_volume_voice_parent) {
            slider = R.id.seekbar_volume_voice;
            previousVal = mVoiceChangesValue;
            modifiedVal = decrement(mVoiceChangesValue);

        } else if (id == R.id.button_decrement_volume_phone_parent) {
            slider = R.id.seekbar_volume_phone;
            previousVal = mPhoneChangesValue;
            modifiedVal = decrement(mPhoneChangesValue);

        } else if (id == R.id.button_decrement_volume_ringtone_parent) {
            slider = R.id.seekbar_volume_ringtone;
            modifiedVal = decrement(mRingtoneChangesValue);

        } else if (id == R.id.button_decrement_volume_media_parent) {
            slider = R.id.seekbar_volume_media;
            previousVal = mMediaChangesValue;
            modifiedVal = decrement(mMediaChangesValue);

        } else if (id == R.id.button_decrement_volume_navigation_parent) {
            slider = R.id.seekbar_volume_navigation;
            previousVal = mNavigationChangesValue;
            modifiedVal = decrement(mNavigationChangesValue);

        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_INVALID_BUTTON_ACTION);

        }
        if (slider != VehicleHmiConstants.ZERO_VALUE) {
            updateProgress(slider, modifiedVal);
            setValues(slider, modifiedVal);
        }
        playTone(modifiedVal, previousVal);
        validateButtons(id, modifiedVal);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to play confirmation/rejection tones.
     * @param modifiedVal Integer modified value.
     * @param previousValue Integer previous value.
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
     * @brief Method to update plus and minus button images based on upper and lower limit.
     * @param id : Integer view id.
     * @param modifiedValue : Integer modified value.
     */
    private void validateButtons(int id, int modifiedValue) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, " validateButtons modifiedValue : " + modifiedValue);
        if (mScreenSize != CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR
                && mScreenSize != CommonControlConstants.ScreenSize.TEN_POINT_ONE) {
            ImageView increment = null;
            ImageView decrement = null;
            if (id == R.id.button_increment_volume_voice_parent
                    || id == R.id.button_decrement_volume_voice_parent) {
                increment = mButtonVoiceIncrementParentView;
                decrement = mButtonVoiceDecrementParentView;
            } else if (id == R.id.button_increment_volume_phone_parent
                    || id == R.id.button_decrement_volume_phone_parent) {
                increment = mButtonPhoneIncrementParentView;
                decrement = mButtonPhoneDecrementParentView;
            } else if (id == R.id.button_increment_volume_media_parent
                    || id == R.id.button_decrement_volume_media_parent) {
                increment = mButtonMediaIncrementParentView;
                decrement = mButtonMediaDecrementParentView;
            } else if (id == R.id.button_increment_volume_navigation_parent
                    || id == R.id.button_decrement_volume_navigation_parent) {
                increment = mButtonNavigationIncrementParentView;
                decrement = mButtonNavigationDecrementParentView;
            } else if (id == R.id.button_increment_volume_ringtone_parent
                    || id == R.id.button_decrement_volume_ringtone_parent) {
                increment = mButtonRingtoneIncrementParentView;
                decrement = mButtonRingtoneDecrementParentView;
            } else {
                mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_INVALID_ACTION_ID);
            }
            if (increment != null && decrement != null) {
                if (isMinimum(modifiedValue)) {
                    enableDisableView(decrement, VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE,
                            VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                    if (modifiedValue == VehicleHmiConstants.VOLUME_MINVAL) {
                        enableDisableView(increment, VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE,
                                VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                    }
                } else if (isMaximum(modifiedValue)) {
                    enableDisableView(increment, VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE,
                            VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                    if (modifiedValue == VehicleHmiConstants.VOLUME_MAXVAL) {
                        enableDisableView(decrement, VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE,
                                VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                    }

                } else {
                    enableDisableView(decrement, VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE,
                            VehicleHmiConstants.CONSTANT_BOOLEAN_FALSE);
                    enableDisableView(increment, VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE,
                            VehicleHmiConstants.CONSTANT_BOOLEAN_TRUE);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to enable or disable view state.
     * @param view : Image view button.
     * @param isEnabled : Boolean is enabled or not.
     * @param isIncrement : Boolean is increment or decrement.
     */
    private void enableDisableView(ImageView view, boolean isEnabled, boolean isIncrement) {
        TraceLog.log(Log.INFO, "VolumeAdjustment", "isEnabled: " + isEnabled
                + ",isIncrement: " + isIncrement);
        if (isEnabled) {
            if (isIncrement) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_plus_24);
            } else {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_minus_24);
            }
            if (mContext != null) {
                view.setBackground(Util.getImageResource(mContext,
                        hmi.common.resources.R.drawable.volume_bar_bt_bg));
            }
            ((RelativeLayout) view.getParent()).setSoundEffectsEnabled(true);
            view.setSoundEffectsEnabled(true);
        } else {
            if (isIncrement) {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_plus_disabled_24);
            } else {
                view.setImageResource(hmi.common.resources.R.drawable
                        .ic_minus_disabled_24);
            }
            if (mContext != null) {
                view.setBackground(Util.getImageResource(mContext,
                        hmi.common.resources.R.drawable.volume_bar_bt_bg_disabled));
            }
            ((RelativeLayout) view.getParent()).setSoundEffectsEnabled(false);
            view.setSoundEffectsEnabled(false);
        }
    }

    /**
     * @brief Method to call service events based on slider.
     * @param id : slider id.
     * @param value : new slider values.
     *
     */
    private void setValues(int id, int value) {
        TraceLog.entryLog();

        TraceLog.log(Log.INFO, VehicleHmiConstants.TAG, "set Vol.Adj Values : id " + id
                + ", value " + value);
        if (id == R.id.seekbar_volume_voice) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_BASS_ID, value);
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .VOLUME_VOICE, value);
        } else if (id == R.id.seekbar_volume_phone) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_MIDDLE_ID, value);
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .VOLUME_PHONE, value);
        } else if (id == R.id.seekbar_volume_ringtone) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TREBLE_ID, value);
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .VOLUME_RINGTONE, value);
        } else if (id == R.id.seekbar_volume_media) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TREBLE_MEDIA_ID, value);
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .VOLUME_MEDIA, value);
        } else if (id == R.id.seekbar_volume_navigation) {
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_TREBLE_ID, value);
            mVehicleSettingsDetailPresenter.setAudioSettings(VsmServiceInterfaceConstants.Kind
                    .VOLUME_NAVIGATION, value);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_VOLUME_ADJUSTED_INVAILD_SETTING_ID);
        }


        TraceLog.exitLog();
    }

    /**
     * @brief Incrementing volume.
     * @param value : int value to be incremented.
     */
    private int increment(int value) {
        TraceLog.entryLog();
        int val = value;
        if (val < VehicleHmiConstants.VOLUME_MAXVAL) {
            val++;
        }
        TraceLog.exitLog();
        return val;
    }

    /**
     * @brief Decrementing volume.
     * @param value : int value to be decremented.
     */
    private int decrement(int value) {
        TraceLog.entryLog();
        int val = value;
        if (val > VehicleHmiConstants.VOLUME_MINVAL) {
            val--;
        }
        TraceLog.exitLog();
        return val;
    }

    /**
     * @brief Method to check value is minimum.
     * @param modifiedValue Integer modified value.
     * @return Return boolean true if value is minimum.
     */
    private boolean isMinimum(int modifiedValue) {
        return (Math.abs(modifiedValue - VehicleHmiConstants.VOLUME_MINVAL)
                == VehicleHmiConstants.ZERO_VALUE);
    }

    /**
     * @brief Method to check value is maximum.
     * @param modifiedValue Integer modified value.
     * @return Return boolean true if value is maximum.
     */
    private boolean isMaximum(int modifiedValue) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return (Math.abs(modifiedValue - VehicleHmiConstants.VOLUME_MAXVAL)
                == VehicleHmiConstants.ZERO_VALUE);
    }

    /**
     * @brief Update progress value in textview.
     * @param id : id of seekbar.
     * @param value : int value.
     */
    private void updateText(int id, int value) {
        TraceLog.entryLog();
        if (id == R.id.seekbar_volume_voice) {
            mVoiceChangesValue = value;
            mTextViewVoice.setText(getDisplayText(mVoiceChangesValue));

        } else if (id == R.id.seekbar_volume_phone) {
            mPhoneChangesValue = value;
            mTextViewPhone.setText(getDisplayText(mPhoneChangesValue));

        } else if (id == R.id.seekbar_volume_ringtone) {
            mRingtoneChangesValue = value;
            mTextViewRingtone.setText(getDisplayText(mRingtoneChangesValue));

        } else if (id == R.id.seekbar_volume_media) {
            mMediaChangesValue = value;
            mTextViewMedia.setText(getDisplayText(mMediaChangesValue));

        } else if (id == R.id.seekbar_volume_navigation) {
            mNavigationChangesValue = value;
            mTextViewNavigation.setText(getDisplayText(mNavigationChangesValue));

        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_UPDATE_TEXT_INVALID_ID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Update progress in seekbar.
     * @param id : id of seekbar.
     * @param value : int value.
     */
    private void updateProgress(int id, int value) {
        TraceLog.entryLog();
        updateText(id, value);
        if (id == R.id.seekbar_volume_voice) {
            mSeekbarVoice.setProgress(value - VehicleHmiConstants.VOLUME_MINVAL);
        } else if (id == R.id.seekbar_volume_phone) {
            mSeekbarPhone.setProgress(value - VehicleHmiConstants.VOLUME_MINVAL);
        } else if (id == R.id.seekbar_volume_ringtone) {
            mSeekbarRingtone.setProgress(value - VehicleHmiConstants.VOLUME_MINVAL);
        } else if (id == R.id.seekbar_volume_media) {
            mSeekbarMedia.setProgress(value - VehicleHmiConstants.VOLUME_MINVAL);
        } else if (id == R.id.seekbar_volume_navigation) {
            mSeekbarNavigation.setProgress(value - VehicleHmiConstants.VOLUME_MINVAL);
        } else {
            mLoggerInstance.warn(VehicleHmiLogId.VEHICLE_HMI_UPDATE_TEXT_PROGRESS_ID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Get the progress value with its sign.
     * @param progress : current progress.
     */
    private String getDisplayText(int progress) {
        TraceLog.entryLog();
        String progressValue = Integer.toString(progress);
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
                .SettingsViewId.VOLUME_ADJUSTMENT);
        if (isCustomScrollBarEnabled()) {
            mVolumeScrollView.scrollTo(VehicleHmiConstants.ZERO_VALUE, mDisplacement);
        } else {
            TraceLog.log(Log.INFO, TAG, "CustomScrollBarEnabled is not added");
        }
        mVehicleSettingsDetailPresenter.getAllVolumeLevel();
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
        if (isCustomScrollBarEnabled()) {
            mDisplacement = mVolumeScrollView.getScrollY();
        } else {
            TraceLog.log(Log.INFO, TAG, "CustomScrollBarEnabled is not added");
        }
        super.onPause();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the value when notify called from service.
     * @param id : Property Id.
     * @param value : Updated value.
     */
    @Override
    public void updateAudioSettingValue(int id, int value) {
        TraceLog.entryLog();
        if (isAdded()) {
            if (id == VsmServiceInterfaceConstants.Kind.VOLUME_VOICE
                    || id == VsmServiceInterfaceConstants.Kind.VOLUME_PHONE
                    || id == VsmServiceInterfaceConstants.Kind.VOLUME_RINGTONE
                    || id == VsmServiceInterfaceConstants.Kind.VOLUME_MEDIA
                    || id == VsmServiceInterfaceConstants.Kind.VOLUME_NAVIGATION) {
                updateView();
            } else {
                mLoggerInstance.info(VehicleHmiLogId
                        .VEHICLE_HMI_VOLUME_ADJUSTMENT_EQUALIZER_ID_NOT_MATCHED);
            }
        } else {
            if (mLoggerInstance == null) {
                mLoggerInstance = LogUtility.getLogUtilityInstance(LogUtility.VF_HMI_FUNCTION_ID);
            }
            mLoggerInstance.info(VehicleHmiLogId.VEHICLE_HMI_UPDATE_VOLUME_ADJUST_FRAGMENT_NOT_ADDED);

        }
        TraceLog.exitLog();
    }

    @Override
    public void onBackKeyPress() {
        Log.d("VOLUME_ADJUDT", "OnBack press");
        subscribeExternalKeyListner();
        mVehicleSettingsDetailPresenter.updateView();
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
     * @brief Overridden function called on button click
     * @param buttonId : button id
     */
    @Override
    public void onButtonClick(int buttonId) {
        TraceLog.entryLog();
        if (isCustomScrollBarEnabled()) {
            TraceLog.log(Log.INFO, TAG, "onButtonClick :" + buttonId);
            if (buttonId == CommonControlConstants.DOWN_BUTTON) {
                mVolumeScrollView.post(new Runnable() {
                    @Override
                    public void run() {
                        mVolumeScrollView.scrollTo(VehicleHmiConstants.ZERO_VALUE, mVolumeScrollView.getBottom());
                        TraceLog.log(Log.INFO, TAG, " onButtonClick : moved to bottom");
                    }
                });
            } else if (buttonId == CommonControlConstants.UP_BUTTON) {
                mVolumeScrollView.post(new Runnable() {
                    @Override
                    public void run() {
                        mVolumeScrollView.scrollTo(VehicleHmiConstants.ZERO_VALUE, VehicleHmiConstants.ZERO_VALUE);
                        TraceLog.log(Log.INFO, TAG, " onButtonClick : moved to top");
                    }
                });
            } else {
                TraceLog.log(Log.INFO, TAG, "onScrollDone : not top or bottom");
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "onButtonClick : not 7 or 10.25");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overridden function called on scroll completed
     * @param position : scroll position
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, " onScrollDone :" + position);
        TraceLog.exitLog();
    }

    /**
     * Method to check whether scrollview reached bottom.
     * @param scrollChange : scroll change
     * @return Is scroll view bottom boolean
     */
    private boolean isScrollBottom(int scrollChange) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onScrollDone isScrollEnd getScrollY :"
                + scrollChange);
        boolean isScrollEnd;
        if ((mScrollBottom - VehicleHmiConstants.DEFAULT_INT_VALUE_ONE)
                <= (mScrollHeight + scrollChange)) {
            isScrollEnd = true;
        } else {
            isScrollEnd = false;
        }
        TraceLog.log(Log.INFO, TAG, "onScrollDone isScrollEnd" + isScrollEnd);
        TraceLog.exitLog();
        return isScrollEnd;
    }

    /**
     * Method to check whether scrollview reached top.
     * @param scrollChange : scroll change
     * @return Is scroll view top boolean
     */
    private boolean isScrollTop(int scrollChange) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, " onScrollDone isScrollTop getScrollY :"
                + scrollChange);
        boolean isScrollTop;
        if (scrollChange <= VehicleHmiConstants.DEFAULT_INT_VALUE_ONE) {
            isScrollTop = true;
        } else {
            isScrollTop = false;
        }
        TraceLog.exitLog();

        return isScrollTop;
    }

    @Override
    public void onListPageScrollerAdded() {
        if (isCustomScrollBarEnabled()) {
            if (mDisplacement == VehicleHmiConstants.ZERO_VALUE) {
                //initialize scroll view when loading for first time
                mScrollHeight = mVolumeScrollView.getHeight();
                mScrollBottom = mVolumeScrollView.getChildAt(VehicleHmiConstants.ZERO_VALUE).getBottom();
                TraceLog.log(Log.INFO, TAG,
                        "ScrollHeight:" + mScrollHeight + "ScrollBottom:" + mScrollBottom);
                mListPageScrollerFragment.initialize(mScrollHeight);
                if (mListPageScrollerFragment.isAdded()) {
                    TraceLog.log(Log.INFO, TAG, "updateVolumeSettings butn visiblity");
                    mListPageScrollerFragment.enableDisableUpDownButton(
                            CommonControlConstants.UP_BUTTON, false);
                    mListPageScrollerFragment.enableDisableUpDownButton(
                            CommonControlConstants.DOWN_BUTTON, true);
                }
                //initialize scroll bar
                TraceLog.log(Log.INFO, TAG, "vertical scrollbar drawed");
                mVolumeScrollView.setVerticalScrollBarEnabled(true);
                mVolumeScrollView.setScrollbarFadingEnabled(true);
                mVolumeScrollView.setScrollBarDefaultDelayBeforeFade(VehicleHmiConstants.FADE_DELAY);
                mVolumeScrollView.scrollTo(VehicleHmiConstants.ZERO_VALUE, VehicleHmiConstants.DEFAULT_INT_VALUE_ONE);
            } else {
                TraceLog.log(Log.INFO, TAG, "already initialized");
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "CustomScrollBarEnabled is not added");
        }
    }

    /**
     * @brief Invokes the onDestroy method
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mHandlerInstance = null;
        mVehicleSettingsDetailPresenter = null;
        mLoggerInstance = null;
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
}
