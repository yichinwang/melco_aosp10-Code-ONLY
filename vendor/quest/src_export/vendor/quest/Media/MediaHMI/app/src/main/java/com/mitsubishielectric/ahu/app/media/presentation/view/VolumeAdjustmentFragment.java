/**
 * @file       VolumeAdjustmentFragment.java
 * @brief      VolumeAdjustmentFragment loads view for Volume Adjustment Setting.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Rajan Peter
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.SEEKBAR_TOUCH_BLOCK_DELAY;

import android.content.Context;

import android.graphics.Point;
import android.graphics.drawable.Drawable;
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

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.CommonTouchListener;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.efw.lib.audiomanagement.AudioModeManager;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.VolumeData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Objects;

/**
 * @brief   Implementation for VolumeAdjustment class.
 *          VolumeAdjustment contains the implementations for volume settings of Volume adjustment
 *          extends Fragment class.
 */

public class VolumeAdjustmentFragment extends Fragment
        implements
        SeekBar.OnSeekBarChangeListener, View.OnClickListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener {

    /**
     * String to store trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Parent listener object of type ISettingsView.
     */
    private ISettingsView mParentListener;

    /**
     * Instance of LogDog
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to store the progress value for Voice.
     */
    private int mVrVolumeValue = MediaConstants.VOLUME_MINVAL;
    /**
     * Variable to store the progress value for Phone.
     */
    private int mPhoneVolumeValue = MediaConstants.VOLUME_MINVAL;
    /**
     * Variable to store the progress value for Phone ring.
     */
    private int mPhoneRingVolumeValue = MediaConstants.VOLUME_MINVAL;
    /**
     * Variable to store the progress value for Media.
     */
    private int mEntertainmentVolumeValue = MediaConstants.VOLUME_MINVAL;
    /**
     * Variable to store the progress value for Media.
     */
    private int mNaviVolumeValue = MediaConstants.VOLUME_MINVAL;

    /**
     * Variable holds the displacement value of the scroll bar.
     */
    private int mDisplacement = MediaConstants.DEFAULT_PIXEL;

    /**
     * Variable holds the scroll view height.
     */
    private int mScrollHeight = MediaConstants.DEFAULT_PIXEL;

    /**
     * Variable holds the scroll view bottom.
     */
    private int mScrollBottom = MediaConstants.DEFAULT_PIXEL;

    /**
     * Instance of ListPageScrollerFragment.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Variable to store ScrollView instance.*/

    private ScrollView mVolumeScrollView;

    /**
     * Variable to store the min value touch area for image button in 7 inch.
     */
    private int mMinValueSeven = 320;
    /**
     * Variable to store the max value touch area for image button in 7 inch.
     */
    private int mMaxValueSeven = 405;
    /**
     * Variable to store the min value touch area for image button in 10.25 inch.
     */
    private int mMinValueTptf = 408;
    /**
     * Variable to store the max value touch area for image button in 10.25 inch.
     */
    private int mMaxValueTptf = 479;
    /**
     * Variable to store the min value touch area for image button in 10.1P.
     */
    private int mMinValueTpop = 351;
    /**
     * Variable to store the min value touch area for image button in 10.1P.
     */
    private int mMaxValueTpop = 422;

    /**
     * Variable block seekbar operation during popup.
     */
    private boolean mBlockSeekBar = false;

    /**
     * Seekbar to adjust volume for Voice.
     */
    private SeekBar mSeekbarVoice;

    /**
     * Seekbar to adjust volume for Voice.
     */
    private SeekBar mSeekbarMedia;

    /**
     * Seekbar to adjust volume for Phone.
     */
    private SeekBar mSeekbarPhone;

    /**
     * Seekbar to adjust volume for Phone ring.
     */
    private SeekBar mSeekbarPhoneRing;

    /**
     * Seekbar to adjust volume for Navigation.
     */
    private SeekBar mSeekbarNavigation;

    /**
     * ImageView to increase volume for Media.
     */
    private ImageView mButtonMediaIncrement;

    /**
     * ImageView to decrease volume for Media.
     */
    private ImageView mButtonMediaDecrement;

    /**
     * Parent ImageView to increase volume for Media.
     */
    private ImageView mButtonMediaIncrementParentView;

    /**
     * Parent ImageView to decrease volume for Media.
     */
    private ImageView mButtonMediaDecrementParentView;

    /**
     * ImageView to increase volume for voice.
     */
    private ImageView mButtonVoiceIncrement;

    /**
     * ImageView to decrease volume for Voice.
     */
    private ImageView mButtonVoiceDecrement;

    /**
     * Parent ImageView to increase volume for voice.
     */
    private ImageView mButtonVoiceIncrementParentView;

    /**
     * Parent ImageView to decrease volume for Voice.
     */
    private ImageView mButtonVoiceDecrementParentView;

    /**
     * ImageView to increase volume for Phone.
     */
    private ImageView mButtonPhoneIncrement;

    /**
     * Parent ImageView to increase volume for Phone.
     */
    private ImageView mButtonPhoneIncrementParentView;

    /**
     * ImageView to increase volume for Phone ring.
     */
    private ImageView mButtonPhoneRingIncrement;

    /**
     * Parent ImageView to increase volume for Phone ring.
     */
    private ImageView mButtonPhoneRingIncrementParentView;

    /**
     * ImageView to decrease volume for Phone.
     */
    private ImageView mButtonPhoneDecrement;

    /**
     * Parent ImageView to decrease volume for Phone.
     */
    private ImageView mButtonPhoneDecrementParentView;

    /**
     * ImageView to decrease volume for Phone ring.
     */
    private ImageView mButtonPhoneRingDecrement;

    /**
     * Parent ImageView to decrease volume for Phone ring.
     */
    private ImageView mButtonPhoneRingDecrementParentView;

    /**
     * ImageView to increase volume for Navigation.
     */
    private ImageView mButtonNavigationIncrement;

    /**
     * Parent ImageView to increase volume for Navigation.
     */
    private ImageView mButtonNavigationIncrementParentView;

    /**
     * ImageView to decrease volume for Navigation.
     */
    private ImageView mButtonNavigationDecrement;

    /**
     * Parent ImageView to decrease volume for Navigation.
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
     * TextView to display volume for phone ring.
     */
    private TextView mTextViewPhoneRing;
    /**
     * TextView to display volume for treble.
     */
    private TextView mTextViewMedia;
    /**
     * TextView to display volume for navigation.
     */
    private TextView mTextViewNavigation;
    /**
     * TextView to display equalizer title.
     */
    private TextView mTextViewScreenTitle;
    /**
     * TextView to display media description.
     */
    private TextView mTextViewMediaDescription;
    /**
     * TextView to display phone description.
     */
    private TextView mTextViewPhoneDescription;
    /**
     * TextView to display phone ring description.
     */
    private TextView mTextViewPhoneRingDescription;
    /**
     * TextView to display voice description.
     */
    private TextView mTextViewVoiceDescription;
    /**
     * TextView to display navigation description.
     */
    private TextView mTextViewNavigationDescription;

    /**
     * TextView to display navigation description.
     */
    private TextView mTextVolumeDescription;

    /**
     * To identify the long press.
     */
    private boolean mTouched;
    /**
     * To hold the time when touch id.
     */
    private int mTouchedId;

    /**
     * Variable to store media image.
     */
    private ImageView mImgMedia;

    /**
     * Variable to store phone image.
     */
    private ImageView mImgPhone;

    /**
     * Variable to store phone ring image.
     */
    private ImageView mImgPhoneRing;

    /**
     * Variable to store navigation image.
     */
    private ImageView mImgNavigation;

    /**
     * Variable to store voice recognition image.
     */
    private ImageView mImgVoiceRecognition;

    /**
     * Variable for media parent layout
     */
    private RelativeLayout mRelativeLayoutMedia;

    /**
     * Variable for phone parent layout
     */
    private RelativeLayout mRelativeLayoutPhone;

    /**
     * Variable for phone ring parent layout
     */
    private RelativeLayout mRelativeLayoutPhoneRing;

    /**
     * Variable for navigation parent layout
     */
    private RelativeLayout mRelativeLayoutNavigation;

    /**
     * Variable for voice recognition parent layout
     */
    private RelativeLayout mRelativeLayoutVoiceRecognition;

    /**
     * Variable for image button voice progress
     */
    private LinearLayout mLinearLayoutimageButtonVoice;

    /**
     * Variable for image button phone progress
     */
    private LinearLayout mLinearLayoutimageButtonPhone;

    /**
     * Variable for image button phone ring progress
     */
    private LinearLayout mLinearLayoutimageButtonPhoneRing;

    /**
     * Variable for image button navi progress
     */
    private LinearLayout mLinearLayoutimageButtonNavi;

    /**
     * Variable for image button volume progress
     */
    private LinearLayout mLinearLayoutimageButtonVolume;

    /**
     * R1RelativeLayout to set back button touch.
     */
    private RelativeLayout mRelativeLayoutBackButton;

    /**
     * To store coordinates of a view.
     */
    private Point mSeekStartPoint;

    /**
     * Variable to store progressbar touch status.
     */
    private boolean mTouchOutside;

    /**
     * To store runnable action.
     */
    private Runnable mAction;
    /**
     * To store handler.
     */
    private Handler mHandlerInstance = new Handler();

    /**
     * To store seekbar handler.
     */
    private Handler mSeekBarHandler = new Handler();

    /**
     * Variable to define seekbar touch block wait
     */
    private Runnable mSeekBarAction = new Runnable() {
        @Override
        public void run() {
            mBlockSeekBar = false;
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_ENT_VALUE_RESET);
        }
    };

    /**
     * Variable to store inflated view context.
     */
    private View mInflatedView;


    /**
     * @brief Constructor for SpeedAdjustedVolume fragment.
     */
    public VolumeAdjustmentFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                VolumeAdjustmentFragment.class.getSimpleName());
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : object of LayoutInflaterfragmentff
     * @param container : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : current view instance.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        mInflatedView = inflater.inflate(R.layout.fragment_volume_adjustment, container,
                false);
        mContext = mInflatedView.getContext();
        TraceLog.log(Log.INFO, TAG, "onCreateView :");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_UPDT_VIEW);
        if (MediaUtils.isSeven(mContext)) {
            mTextViewScreenTitle = mInflatedView.findViewById(R.id.text_settings_item_title);
            mRelativeLayoutBackButton = mInflatedView.findViewById(R.id.relative_layout_back_button);
            mButtonVoiceIncrementParentView = mInflatedView.findViewById(R.id
                    .button_increment_volume_voice_parent_view);
            mButtonPhoneIncrementParentView = mInflatedView.findViewById(R.id
                    .button_increment_volume_phone_parent_view);
            mButtonPhoneRingIncrementParentView = mInflatedView.findViewById(R.id
                    .button_increment_volume_phone_ring_parent_view);
            mButtonMediaIncrementParentView = mInflatedView.findViewById(R.id
                    .button_increment_volume_media_parent_view);
            mButtonNavigationIncrementParentView = mInflatedView.findViewById(R.id
                    .button_increment_volume_navigation_parent_view);
            mButtonVoiceDecrementParentView = mInflatedView.findViewById(R.id
                    .button_decrement_volume_voice_parent_view);
            mButtonPhoneDecrementParentView = mInflatedView.findViewById(R.id
                    .button_decrement_volume_phone_parent_view);
            mButtonPhoneRingDecrementParentView = mInflatedView.findViewById(R.id
                    .button_decrement_volume_phone_ring_parent_view);
            mButtonMediaDecrementParentView = mInflatedView.findViewById(R.id
                    .button_decrement_volume_media_parent_view);
            mButtonNavigationDecrementParentView = mInflatedView.findViewById(R.id
                    .button_decrement_volume_navigation_parent_view);
            mRelativeLayoutBackButton.setOnClickListener(this);
            mButtonMediaIncrementParentView.setOnTouchListener((v, event) -> mButtonMediaIncrement
                    .dispatchTouchEvent(event));
            mButtonMediaDecrementParentView.setOnTouchListener((v, event) -> mButtonMediaDecrement
                    .dispatchTouchEvent(event));
            mButtonPhoneIncrementParentView.setOnTouchListener((v, event) -> mButtonPhoneIncrement
                    .dispatchTouchEvent(event));
            mButtonPhoneDecrementParentView.setOnTouchListener((v, event) -> mButtonPhoneDecrement
                    .dispatchTouchEvent(event));
            mButtonPhoneRingIncrementParentView.setOnTouchListener((v, event) -> mButtonPhoneRingIncrement
                    .dispatchTouchEvent(event));
            mButtonPhoneRingDecrementParentView.setOnTouchListener((v, event) -> mButtonPhoneRingDecrement
                    .dispatchTouchEvent(event));
            mButtonNavigationIncrementParentView.setOnTouchListener((v, event) -> mButtonNavigationIncrement
                    .dispatchTouchEvent(event));
            mButtonNavigationDecrementParentView.setOnTouchListener((v, event) -> mButtonNavigationDecrement
                    .dispatchTouchEvent(event));
            mButtonVoiceIncrementParentView.setOnTouchListener((v, event) -> mButtonVoiceIncrement
                    .dispatchTouchEvent(event));
            mButtonVoiceDecrementParentView.setOnTouchListener((v, event) -> mButtonVoiceDecrement
                    .dispatchTouchEvent(event));
        }
        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                || MediaUtils.isTenPointOneP(mContext)) {
            mImgMedia = mInflatedView.findViewById(R.id.image_media);
            mImgPhone = mInflatedView.findViewById(R.id.image_phone);
            mImgNavigation = mInflatedView.findViewById(R.id.image_navigation);
            mImgVoiceRecognition = mInflatedView.findViewById(R.id.image_voice);
            mSeekbarMedia = mInflatedView.findViewById(R.id.seekbar_volume_media);
            mSeekbarVoice = mInflatedView.findViewById(R.id.seekbar_volume_voice);
            mSeekbarPhone = mInflatedView.findViewById(R.id.seekbar_volume_phone);
            mSeekbarNavigation = mInflatedView.findViewById(R.id.seekbar_volume_navigation);
            mLinearLayoutimageButtonVoice = mInflatedView.findViewById(R.id.linear_layout_image_button_voice_progress);
            mLinearLayoutimageButtonPhone = mInflatedView.findViewById(R.id.linear_layout_image_button_phone_progress);
            mLinearLayoutimageButtonNavi = mInflatedView.findViewById(R.id.linear_layout_image_button_navi_progress);
            mLinearLayoutimageButtonVolume = mInflatedView.findViewById(R.id.linear_layout_image_button_vol_progress);
            mImgPhoneRing = mInflatedView.findViewById(R.id.image_phone_ring);
            mSeekbarPhoneRing = mInflatedView.findViewById(R.id.seekbar_volume_phone_ring);
            mLinearLayoutimageButtonPhoneRing =
                    mInflatedView.findViewById(R.id.linear_layout_image_button_phone_ring_progress);
            if (isCustomScrollBarEnabled()) {
                mVolumeScrollView = mInflatedView.findViewById(R.id.scroll_view_volume);
            }
        }
        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            mTextViewMediaDescription = mInflatedView.findViewById(R.id.media_description);
            mTextViewPhoneDescription = mInflatedView.findViewById(R.id.phone_description);
            mTextViewPhoneRingDescription = mInflatedView.findViewById(R.id.phone_ring_description);
            mTextViewVoiceDescription = mInflatedView.findViewById(R.id.vr_description);
            mTextViewNavigationDescription = mInflatedView.findViewById(R.id.navigation_description);
            mTextVolumeDescription = mInflatedView.findViewById(R.id.text_volume_description);
            mTextVolumeDescription.setText(MediaUtils.getStringResource(mInflatedView.getContext(),
                    hmi.common.resources.R.string.media_textview_volume_description));
        }

        mButtonVoiceIncrement = mInflatedView.findViewById(R.id.button_increment_volume_voice);
        mButtonPhoneIncrement = mInflatedView.findViewById(R.id.button_increment_volume_phone);
        mButtonPhoneRingIncrement = mInflatedView.findViewById(R.id.button_increment_volume_phone_ring);
        mButtonMediaIncrement = mInflatedView.findViewById(R.id.button_increment_volume_media);
        mButtonNavigationIncrement = mInflatedView.findViewById(R.id
                .button_increment_volume_navigation);
        mButtonVoiceDecrement = mInflatedView.findViewById(R.id.button_decrement_volume_voice);
        mButtonPhoneDecrement = mInflatedView.findViewById(R.id.button_decrement_volume_phone);
        mButtonPhoneRingDecrement = mInflatedView.findViewById(R.id.button_decrement_volume_phone_ring);
        mButtonMediaDecrement = mInflatedView.findViewById(R.id.button_decrement_volume_media);
        mButtonNavigationDecrement = mInflatedView.findViewById(R.id
                .button_decrement_volume_navigation);
        mTextViewMedia = mInflatedView.findViewById(R.id.text_volume_media_progress);
        mTextViewVoice = mInflatedView.findViewById(R.id.text_volume_voice_progress);
        mTextViewPhone = mInflatedView.findViewById(R.id.text_volume_phone_progress);
        mTextViewPhoneRing = mInflatedView.findViewById(R.id.text_volume_phone_ring_progress);
        mTextViewNavigation = mInflatedView.findViewById(R.id.text_volume_navigation_progress);

        mRelativeLayoutMedia = mInflatedView.findViewById(R.id.relative_layout_media);
        mRelativeLayoutPhone = mInflatedView.findViewById(R.id.relative_layout_phone);
        mRelativeLayoutPhoneRing = mInflatedView.findViewById(R.id.relative_layout_phone_ring);
        mRelativeLayoutNavigation = mInflatedView.findViewById(R.id.relative_layout_navigation);
        mRelativeLayoutVoiceRecognition = mInflatedView.findViewById(R.id.relative_layout_vr);

        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                || MediaUtils.isTenPointOneP(mContext)) {
            mSeekbarVoice.setThumb(MediaUtils
                    .getImageResource(mContext, hmi.common.resources.R.drawable.ic_equalizer_seek_thumb));
            mSeekbarPhone.setThumb(MediaUtils
                    .getImageResource(mContext, hmi.common.resources.R.drawable.ic_equalizer_seek_thumb));
            mSeekbarMedia.setThumb(MediaUtils
                    .getImageResource(mContext, hmi.common.resources.R.drawable.ic_equalizer_seek_thumb));
            mSeekbarNavigation.setThumb(MediaUtils
                    .getImageResource(mContext, hmi.common.resources.R.drawable.ic_equalizer_seek_thumb));
            mSeekbarPhoneRing.setThumb(MediaUtils
                    .getImageResource(mContext, hmi.common.resources.R.drawable.ic_equalizer_seek_thumb));

            mSeekbarVoice.setThumbOffset(MediaConstants.SEEKBAR_THUMB_OFFSET);
            mSeekbarPhone.setThumbOffset(MediaConstants.SEEKBAR_THUMB_OFFSET);
            mSeekbarMedia.setThumbOffset(MediaConstants.SEEKBAR_THUMB_OFFSET);
            mSeekbarNavigation.setThumbOffset(MediaConstants.SEEKBAR_THUMB_OFFSET);
            mSeekbarPhoneRing.setThumbOffset(MediaConstants.SEEKBAR_THUMB_OFFSET);

            mSeekbarMedia.setOnSeekBarChangeListener(this);
            mSeekbarVoice.setOnSeekBarChangeListener(this);
            mSeekbarPhone.setOnSeekBarChangeListener(this);
            mSeekbarNavigation.setOnSeekBarChangeListener(this);
            mSeekbarPhoneRing.setOnSeekBarChangeListener(this);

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
            //Also since dimes are the same for all, only mSeekbarMedia is considered here.
            mSeekStartPoint = getCoordinateOfView(mSeekbarMedia);

            setTouchListener(mSeekbarMedia, mLinearLayoutimageButtonVoice, minBorder, maxBorder);
            setTouchListener(mSeekbarPhone, mLinearLayoutimageButtonPhone, minBorder, maxBorder);
            setTouchListener(mSeekbarNavigation, mLinearLayoutimageButtonNavi, minBorder, maxBorder);
            setTouchListener(mSeekbarVoice, mLinearLayoutimageButtonVolume, minBorder, maxBorder);
            setTouchListener(mSeekbarPhoneRing, mLinearLayoutimageButtonPhoneRing, minBorder, maxBorder);

        }
        mButtonVoiceIncrement.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mButtonPhoneIncrement.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mButtonPhoneRingIncrement.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mButtonMediaIncrement.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mButtonNavigationIncrement.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mButtonVoiceDecrement.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mButtonPhoneDecrement.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mButtonPhoneRingDecrement.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mButtonMediaDecrement.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });
        mButtonNavigationDecrement.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                touchEventHandler(view, event);
            }
        });

        mButtonVoiceIncrement.setOnClickListener(this);
        mButtonPhoneIncrement.setOnClickListener(this);
        mButtonPhoneRingIncrement.setOnClickListener(this);
        mButtonMediaIncrement.setOnClickListener(this);
        mButtonNavigationIncrement.setOnClickListener(this);
        mButtonVoiceDecrement.setOnClickListener(this);
        mButtonPhoneDecrement.setOnClickListener(this);
        mButtonPhoneRingDecrement.setOnClickListener(this);
        mButtonMediaDecrement.setOnClickListener(this);
        mButtonNavigationDecrement.setOnClickListener(this);
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof ISettingsView) {
            mParentListener = (ISettingsView) parentFragment;
        } else {
            TraceLog.log(Log.ERROR, TAG, "Parent is not ISettingsView");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_AUTO_PL_FRAG_ON_CREAT_VIEW_PARENT_NOT_ISETTING_VIEW);
        }

        addScrollBarView();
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
        int btnId = view.getId();
        if (btnId == R.id.relative_layout_back_button) {
            if (mParentListener != null) {
                mParentListener.onBackButtonSelected();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "VolumeAdjustmentFragment onClick mParentListener");
            }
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
            if (MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus()
                    == MediaConstants.KeySenseMuteStatus.MUTE_ON && seekBar.getId() == R.id.seekbar_volume_media) {
                setProgress(mSeekbarMedia, mEntertainmentVolumeValue);
                MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
            } else {
                int currentProgress = progress + MediaConstants.VOLUME_MINVAL;
                updateText(seekBar.getId(), currentProgress, Constants.CONST_TRUE);
                setValues(seekBar.getId(), currentProgress);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_CURRENT_PROGRESS, currentProgress);
            }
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
        TraceLog.log(Log.INFO, TAG, "onStartTrackingTouch " + seekBar.getId());
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        if (isCustomScrollBarEnabled()) {
            mDisplacement = mVolumeScrollView.getScrollY();
        } else {
            TraceLog.log(Log.INFO, TAG, "onPause:CustomScrollBarEnabled is not added");
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_ON_PAUSE, "onPause" + mDisplacement);
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        if (isCustomScrollBarEnabled()) {
            mVolumeScrollView.scrollTo(MediaConstants.DEFAULT_PIXEL, mDisplacement);
        } else {
            TraceLog.log(Log.INFO, TAG, "onResume:CustomScrollBarEnabled is not added");
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_ON_PAUSE, "onResume" + mDisplacement);
    }

    /**
     * @brief Callback method to listen seek bar stop tracking change.
     * @param seekBar : object of Seekbar.
     */
    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
        TraceLog.entryLog();
        int progress = seekBar.getProgress() + MediaConstants.VOLUME_MINVAL;
        setValues(seekBar.getId(), progress);
        TraceLog.exitLog();
    }

    /**
     * @brief Setting touch listeners of the class.
     * @param view : object of View.
     * @param motionEvent : motion event.
     */
    public void touchEventHandler(View view, MotionEvent motionEvent) {
        TraceLog.entryLog();
        if (view != null) {
            view.setSoundEffectsEnabled(false);
            if (mAction == null) {
                mAction = new Runnable() {
                    @Override
                    public void run() {
                        TraceLog.log(Log.INFO, TAG,
                                "touchEventHandler runnable touch id : " + mTouched);
                        findButtonAction(mTouchedId);
                        mHandlerInstance.postDelayed(this, MediaConstants.REPEAT_HANDLER_DELAY);
                    }
                };
            }
            switch (motionEvent.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    TraceLog.log(Log.INFO, TAG, "Touched");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_TOUCHED);
                    mTouchedId = view.getId();
                    mTouched = true;
                    mHandlerInstance.postDelayed(mAction, MediaConstants.HANDLER_DELAY);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    TraceLog.log(Log.INFO, TAG, "Released : " + mTouched);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_RELEASED);
                    if (mTouched) {
                        findButtonAction(mTouchedId);
                    }
                    if (mHandlerInstance != null) {
                        mHandlerInstance.removeCallbacks(mAction);
                    }
                    mTouched = false;
                    break;
                default:
                    TraceLog.log(Log.WARN, TAG, "Action not handled");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_NOT_HANDLE);

                    break;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Android lifecycle function onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        TraceLog.log(Log.INFO, TAG, "onDestroy");
    }

    /**
     * @brief Method invoked during fragment onDetach
     */
    @Override
    public void onDetach() {
        super.onDetach();
        mFragmentLog.logOnDetach();
        mParentListener = null;
    }

    /**
     * @brief Method to updateEqualizerSettings.
     * @param volumeData : volume data
     */
    public void updateVolumeSettings(VolumeData volumeData) {
        TraceLog.entryLog();
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "updateVolumeSettings " + mDisplacement);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_UPDATE_SETTING,
                    "updateVolumeSettings:" + mDisplacement);
            if (volumeData != null) {
                TraceLog.log(Log.INFO, TAG, " updateVolumeSettings " + volumeData.toString());
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_UPDATE_SETTING,
                        " updateVolumeSettings " + volumeData.toString());
                int[] volumeLevel = volumeData.getVolume();
                int volumeRequestId = volumeData.getRequestId();
                if (volumeRequestId != Constants.VolumeRequest.REQ_MED_VOL_ADJ_SET) {
                    if (isCustomScrollBarEnabled()) {
                        if (volumeRequestId == Constants.VolumeRequest.REQ_MED_VOL_ADJ_GET
                                && mDisplacement == MediaConstants.DEFAULT_PIXEL) {
                            //initialize scroll view when loading for first time
                            mScrollHeight = mVolumeScrollView.getHeight();
                            mScrollBottom = mVolumeScrollView.getChildAt(MediaConstants.INDEX_ZERO).getBottom();
                            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_LIST_SCRL_FRG_ADDED,
                                    "ScrollHeight:" + mScrollHeight + "ScrollBottom:" + mScrollBottom);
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
                            mVolumeScrollView.setScrollBarDefaultDelayBeforeFade(MediaConstants.FADE_DELAY);
                            mVolumeScrollView.scrollTo(MediaConstants.DEFAULT_PIXEL, MediaConstants.TOP_PIXEL_LIMIT);

                        } else {
                            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_LIST_SCRL_FRG_ADDED,
                                    "already initialized");
                            TraceLog.log(Log.INFO, TAG, "already initialized");
                        }
                    } else {
                        TraceLog.log(Log.WARN, TAG, "updateVolumeSettings:ScrollBar is not added");
                    }
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_UPDATE_SETTING_VOLUME_LENGTH,
                            volumeLevel.length);
                    TraceLog.log(Log.INFO, TAG, "updateVolumeSettings length" + volumeLevel.length);
                    if (AudioModeManager.VOLUME_GROUP_ENTERTAINMENT < volumeLevel.length) {
                        mEntertainmentVolumeValue = volumeLevel[AudioModeManager.VOLUME_GROUP_ENTERTAINMENT];
                        setProgress(mSeekbarMedia, mEntertainmentVolumeValue);
                        setTextValues(mTextViewMedia, mEntertainmentVolumeValue, mRelativeLayoutMedia);
                        validateButtons(R.id.button_increment_volume_media,
                                mEntertainmentVolumeValue, Constants.CONST_FALSE);
                        updateDrawableIcons(AudioModeManager.VOLUME_GROUP_ENTERTAINMENT);
                    }

                    if (AudioModeManager.VOLUME_GROUP_PHONE < volumeLevel.length) {
                        mPhoneVolumeValue = volumeLevel[AudioModeManager.VOLUME_GROUP_PHONE];
                        setProgress(mSeekbarPhone, mPhoneVolumeValue);
                        setTextValues(mTextViewPhone, mPhoneVolumeValue, mRelativeLayoutPhone);
                        validateButtons(R.id.button_increment_volume_phone, mPhoneVolumeValue, Constants.CONST_FALSE);
                        updateDrawableIcons(AudioModeManager.VOLUME_GROUP_PHONE);
                    }

                    if (AudioModeManager.VOLUME_GROUP_RINGTONE < volumeLevel.length) {
                        mPhoneRingVolumeValue = volumeLevel[AudioModeManager.VOLUME_GROUP_RINGTONE];
                        setProgress(mSeekbarPhoneRing, mPhoneRingVolumeValue);
                        setTextValues(mTextViewPhoneRing, mPhoneRingVolumeValue, mRelativeLayoutPhoneRing);
                        validateButtons(R.id.button_increment_volume_phone_ring,
                                mPhoneRingVolumeValue, Constants.CONST_FALSE);
                        updateDrawableIcons(AudioModeManager.VOLUME_GROUP_RINGTONE);
                    }

                    if (AudioModeManager.VOLUME_GROUP_NAVIGATION < volumeLevel.length) {
                        mNaviVolumeValue = volumeLevel[AudioModeManager.VOLUME_GROUP_NAVIGATION];
                        setProgress(mSeekbarNavigation, mNaviVolumeValue);
                        setTextValues(mTextViewNavigation, mNaviVolumeValue, mRelativeLayoutNavigation);
                        validateButtons(R.id.button_increment_volume_navigation,
                                mNaviVolumeValue, Constants.CONST_FALSE);
                        updateDrawableIcons(AudioModeManager.VOLUME_GROUP_NAVIGATION);
                    }

                    if (AudioModeManager.VOLUME_GROUP_VR < volumeLevel.length) {
                        mVrVolumeValue = volumeLevel[AudioModeManager.VOLUME_GROUP_VR];
                        setProgress(mSeekbarVoice, mVrVolumeValue);
                        setTextValues(mTextViewVoice, mVrVolumeValue, mRelativeLayoutVoiceRecognition);
                        validateButtons(R.id.button_increment_volume_voice, mVrVolumeValue, Constants.CONST_FALSE);
                        updateDrawableIcons(AudioModeManager.VOLUME_GROUP_VR);
                    }
                }
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "volumeData");
                TraceLog.log(Log.WARN, TAG, "volumeData is null");
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "updateVolumeSettings Fragment is not added to activity");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_FRAGMENT_NOT_ADDED);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief keysense volume limit changes
     * @param volumeLimitStatus : limit status
     * @param volumeLevel : volume level
     */
    public void updateEntertainmentVolume(int volumeLimitStatus, int volumeLevel) {
        TraceLog.entryLog();
        if (MediaUtils.isSeven(mContext) && volumeLimitStatus == Constants.KeySenseVolumeLimit.LIMIT) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_ENT_VALUE_UPDT,
                    "volumeLevel:" + volumeLevel + "mBlockSeekBar" + mBlockSeekBar);
            updateProgress(R.id.seekbar_volume_media, volumeLevel);
            if (!mBlockSeekBar) {
                mBlockSeekBar = true;
                mSeekBarHandler.removeCallbacksAndMessages(null);
                mSeekBarHandler.postDelayed(mSeekBarAction, SEEKBAR_TOUCH_BLOCK_DELAY);
            }
        } else {
            mBlockSeekBar = false;
            mSeekBarHandler.removeCallbacksAndMessages(null);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set volume values
     * @param textView volume text view
     * @param volumeValue volume value
     * @param relativeLayout volume container layout
     */
    private void setTextValues(TextView textView, int volumeValue,
                               RelativeLayout relativeLayout) {
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_SET_VOLUME_VALUE,  volumeValue);
        TraceLog.log(Log.INFO, TAG, "mVolumeValue : " + volumeValue);
        if (relativeLayout != null && textView != null) {
            relativeLayout.setVisibility(View.VISIBLE);
            textView.setText(getDisplayText(volumeValue));
        }
    }

    /**
     * @brief Method to set the progress
     * @param seekbar seek bar instance
     * @param volumeValue int volume value
     */
    private void setProgress(SeekBar seekbar, int volumeValue) {
        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                || MediaUtils.isTenPointOneP(mContext)) {
            if (seekbar != null) {
                seekbar.setProgress(volumeValue);
            }
        }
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
     * @brief Method to update drawable icons
     */
    private void updateDrawableIcons(int volumeGroup) {
        TraceLog.entryLog();
        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                || MediaUtils.isTenPointOneP(mContext)) {
            TraceLog.log(Log.INFO, TAG, " updateDrawableIcons " + volumeGroup);
            Drawable drawable;
            if (volumeGroup == AudioModeManager.VOLUME_GROUP_ENTERTAINMENT) {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_music_80);
                mImgMedia.setImageDrawable(drawable);
            }
            if (volumeGroup == AudioModeManager.VOLUME_GROUP_NAVIGATION) {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_navigation_80);
                mImgNavigation.setImageDrawable(drawable);
            }
            if (volumeGroup == AudioModeManager.VOLUME_GROUP_PHONE) {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_voice_call_80);
                mImgPhone.setImageDrawable(drawable);
            }
            if (volumeGroup == AudioModeManager.VOLUME_GROUP_VR) {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_mic_80);
                mImgVoiceRecognition.setImageDrawable(drawable);
            }
            if (volumeGroup == AudioModeManager.VOLUME_GROUP_RINGTONE) {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_ring_80);
                mImgPhoneRing.setImageDrawable(drawable);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update equalizer view.
     */
    public void updateView() {
        TraceLog.entryLog();
        if (isAdded()) {
            TraceLog.log(Log.INFO, TAG, "updateView");
            if (MediaUtils.isSeven(mContext)) {
                mTextViewScreenTitle.setText(MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.vf_text_volume_adjustment));
            }
            if (mParentListener != null) {
                mParentListener.getAllVolumeLevel(Constants.VolumeRequest.REQ_MED_VOL_ADJ_GET);
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "mParentListener");
                TraceLog.log(Log.WARN, TAG, "mParentListener is null");
            }
        } else {
            TraceLog.log(Log.WARN, TAG, "updateView Fragment is not added to activity");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_FRAGMENT_NOT_ADDED);

        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method to identify button action based on + or- buttons.
     * @param id : button id.
     */
    private void findButtonAction(int id) {
        TraceLog.entryLog();
        int slider = MediaConstants.CONST_ZERO;
        int previousValue = MediaConstants.CONST_ZERO;
        int modifiedVal = MediaConstants.CONST_ZERO;
        if (id == R.id.button_increment_volume_voice) {
            slider = R.id.seekbar_volume_voice;
            previousValue = mVrVolumeValue;
            modifiedVal = increment(mVrVolumeValue);
        } else if (id == R.id.button_increment_volume_phone) {
            slider = R.id.seekbar_volume_phone;
            previousValue = mPhoneVolumeValue;
            modifiedVal = increment(mPhoneVolumeValue);
        } else if (id == R.id.button_increment_volume_phone_ring) {
            slider = R.id.seekbar_volume_phone_ring;
            previousValue = mPhoneRingVolumeValue;
            modifiedVal = increment(mPhoneRingVolumeValue);
        } else if (id == R.id.button_increment_volume_media) {
            slider = R.id.seekbar_volume_media;
            previousValue = mEntertainmentVolumeValue;
            modifiedVal = increment(mEntertainmentVolumeValue);
        } else if (id == R.id.button_increment_volume_navigation) {
            slider = R.id.seekbar_volume_navigation;
            previousValue = mNaviVolumeValue;
            modifiedVal = increment(mNaviVolumeValue);
        } else if (id == R.id.button_decrement_volume_voice) {
            slider = R.id.seekbar_volume_voice;
            previousValue = mVrVolumeValue;
            modifiedVal = decrement(mVrVolumeValue);
        } else if (id == R.id.button_decrement_volume_phone) {
            slider = R.id.seekbar_volume_phone;
            previousValue = mPhoneVolumeValue;
            modifiedVal = decrement(mPhoneVolumeValue);
        } else if (id == R.id.button_decrement_volume_phone_ring) {
            slider = R.id.seekbar_volume_phone_ring;
            previousValue = mPhoneRingVolumeValue;
            modifiedVal = decrement(mPhoneRingVolumeValue);
        } else if (id == R.id.button_decrement_volume_media) {
            slider = R.id.seekbar_volume_media;
            previousValue = mEntertainmentVolumeValue;
            modifiedVal = decrement(mEntertainmentVolumeValue);
        } else if (id == R.id.button_decrement_volume_navigation) {
            slider = R.id.seekbar_volume_navigation;
            previousValue = mNaviVolumeValue;
            modifiedVal = decrement(mNaviVolumeValue);
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_INVALID_BUTTON_ACTION);
        }

        if (MediaKeySenseManager.getInstance().getKeySenseEntertainmentMuteStatus()
                == MediaConstants.KeySenseMuteStatus.MUTE_ON
                && (id == R.id.button_increment_volume_media || id == R.id.button_decrement_volume_media)) {
            MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
        } else {
            if (slider != MediaConstants.CONST_ZERO) {
                updateProgress(slider, modifiedVal);
                setValues(slider, modifiedVal);
            } else {
                validateButtons(id, modifiedVal, Constants.CONST_FALSE);
            }
            playTone(modifiedVal, previousValue);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to play confirmation tones.
     * @param modifiedVal Integer modified value.
     * @param previousValue Integer previous value.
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
     * @brief Method to call service events based on slider.
     * @param id : slider id.
     * @param value : new slider values.
     *
     */
    private void setValues(int id, int value) {
        TraceLog.entryLog();
        if (mParentListener != null) {
            TraceLog.log(Log.INFO, TAG, "setValues " + value);
            int[] volumes = {
                MediaConstants.ITEM_INVALID,
                MediaConstants.ITEM_INVALID,
                MediaConstants.ITEM_INVALID,
                MediaConstants.ITEM_INVALID,
                MediaConstants.ITEM_INVALID,
            };
            if (id == R.id.seekbar_volume_media) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_GROUP_ENTERTAINMENT, value);
                volumes[AudioModeManager.VOLUME_GROUP_ENTERTAINMENT] = value;
                mParentListener.setVolumeGroupVolLevel(new VolumeData(
                        AudioModeManager.VOLUME_GROUP_ENTERTAINMENT, volumes,
                        Constants.VolumeRequest.REQ_MED_VOL_ADJ_SET));
            } else if (id == R.id.seekbar_volume_navigation) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_GROUP_NAVIGATION, value);
                volumes[AudioModeManager.VOLUME_GROUP_NAVIGATION] = value;
                mParentListener.setVolumeGroupVolLevel(new VolumeData(
                        AudioModeManager.VOLUME_GROUP_NAVIGATION, volumes,
                        Constants.VolumeRequest.REQ_MED_VOL_ADJ_SET));
            } else if (id == R.id.seekbar_volume_phone) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_GROUP_PHONE, value);
                volumes[AudioModeManager.VOLUME_GROUP_PHONE] = value;
                mParentListener.setVolumeGroupVolLevel(new VolumeData(
                        AudioModeManager.VOLUME_GROUP_PHONE, volumes,
                        Constants.VolumeRequest.REQ_MED_VOL_ADJ_SET));
            } else if (id == R.id.seekbar_volume_phone_ring) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_GROUP_PHONE_RING, value);
                volumes[AudioModeManager.VOLUME_GROUP_RINGTONE] = value;
                mParentListener.setVolumeGroupVolLevel(new VolumeData(
                        AudioModeManager.VOLUME_GROUP_RINGTONE, volumes,
                        Constants.VolumeRequest.REQ_MED_VOL_ADJ_SET));
            } else if (id == R.id.seekbar_volume_voice) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_GROUP_VR, value);
                volumes[AudioModeManager.VOLUME_GROUP_VR] = value;
                mParentListener.setVolumeGroupVolLevel(new VolumeData(
                        AudioModeManager.VOLUME_GROUP_VR, volumes,
                        Constants.VolumeRequest.REQ_MED_VOL_ADJ_SET));
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUSTED_INVAILD_SETTING_ID);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "mParentListener");
            TraceLog.log(Log.WARN, TAG, "mParentListener is null");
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
        if (val < MediaConstants.VOLUME_MAXVAL) {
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
        if (val > MediaConstants.VOLUME_MINVAL) {
            val--;
        }
        TraceLog.exitLog();
        return val;
    }


    /**
     * @brief Method to update plus and minus button images based on upper and lower limit.
     * @param id Integer view id.
     * @param modifiedValue Integer modified value.
     * @param isProgress progress change or not.
     */
    private void validateButtons(int id, int modifiedValue, boolean isProgress) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, " validateButtons modifiedValue : " + modifiedValue);
        ImageView increment = null;
        ImageView decrement = null;
        if (id == R.id.button_increment_volume_voice
                || id == R.id.button_decrement_volume_voice) {
            increment = mButtonVoiceIncrement;
            decrement = mButtonVoiceDecrement;
        } else if (id == R.id.button_increment_volume_phone
                || id == R.id.button_decrement_volume_phone) {
            increment = mButtonPhoneIncrement;
            decrement = mButtonPhoneDecrement;
        } else if (id == R.id.button_increment_volume_phone_ring
                || id == R.id.button_decrement_volume_phone_ring) {
            increment = mButtonPhoneRingIncrement;
            decrement = mButtonPhoneRingDecrement;
        } else if (id == R.id.button_increment_volume_media
                || id == R.id.button_decrement_volume_media) {
            increment = mButtonMediaIncrement;
            decrement = mButtonMediaDecrement;
        } else if (id == R.id.button_increment_volume_navigation
                || id == R.id.button_decrement_volume_navigation) {
            increment = mButtonNavigationIncrement;
            decrement = mButtonNavigationDecrement;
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
     * @brief Method to check value is minimum.
     * @param modifiedValue Integer modified value.
     * @return return boolean true if value is minimum.
     */
    private boolean isMinimum(int modifiedValue) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return (Math.abs(modifiedValue - MediaConstants.VOLUME_MINVAL) == CONST_ZERO);
    }

    /**
     * @brief Method to check value is maximum.
     * @param modifiedValue Integer modified value.
     * @return return boolean true if value is maximum.
     */
    private boolean isMaximum(int modifiedValue) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return (Math.abs(modifiedValue - MediaConstants.VOLUME_MAXVAL) == CONST_ZERO);
    }

    /**
     * @brief Method to enable or disable view state.
     * @param view Image view button.
     * @param isEnabled boolean is enabled or not.
     * @param isIncrement boolean is increment or decrement.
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
     * @brief Method to update disabled buttons based on screen variant.
     * @param view Image view button.
     * @param isIncrement boolean is increment or decrement.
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
     * @brief Method to update enabled buttons based on screen variant.
     * @param view Image view button.
     * @param isIncrement boolean is increment or decrement.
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
     * @brief Update progress value in textview.
     * @param id : id of seekbar.
     * @param value : int value.
     * @param isProgress progress change or not.
     */
    private void updateText(int id, int value, boolean isProgress) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "updateText " + value);
        int buttonId = CONST_ZERO;
        if (id == R.id.seekbar_volume_voice) {
            mVrVolumeValue = value;
            mTextViewVoice.setText(getDisplayText(mVrVolumeValue));
            buttonId = R.id.button_increment_volume_voice;
        } else if (id == R.id.seekbar_volume_phone) {
            mPhoneVolumeValue = value;
            mTextViewPhone.setText(getDisplayText(mPhoneVolumeValue));
            buttonId = R.id.button_increment_volume_phone;
        } else if (id == R.id.seekbar_volume_phone_ring) {
            mPhoneRingVolumeValue = value;
            mTextViewPhoneRing.setText(getDisplayText(mPhoneRingVolumeValue));
            buttonId = R.id.button_increment_volume_phone_ring;
        } else if (id == R.id.seekbar_volume_media) {
            mEntertainmentVolumeValue = value;
            mTextViewMedia.setText(getDisplayText(mEntertainmentVolumeValue));
            buttonId = R.id.button_increment_volume_media;
        } else if (id == R.id.seekbar_volume_navigation) {
            mNaviVolumeValue = value;
            mTextViewNavigation.setText(getDisplayText(mNaviVolumeValue));
            buttonId = R.id.button_increment_volume_navigation;
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_UPDATE_TEXT_INVALID_ID);
        }
        validateButtons(buttonId, value, isProgress);
        TraceLog.exitLog();
    }

    /**
     * @brief Update progress in seekbar.
     * @param id : id of seekbar.
     * @param value : int value.
     */
    private void updateProgress(int id, int value) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, " updateProgress id : " + id + "value:" + value);
        updateText(id, value, Constants.CONST_FALSE);
        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                || MediaUtils.isTenPointOneP(mContext)) {
            if (id == R.id.seekbar_volume_voice) {
                mSeekbarVoice.setProgress(value - MediaConstants.VOLUME_MINVAL);
            } else if (id == R.id.seekbar_volume_phone) {
                mSeekbarPhone.setProgress(value - MediaConstants.VOLUME_MINVAL);
            } else if (id == R.id.seekbar_volume_phone_ring) {
                mSeekbarPhoneRing.setProgress(value - MediaConstants.VOLUME_MINVAL);
            } else if (id == R.id.seekbar_volume_media) {
                mSeekbarMedia.setProgress(value - MediaConstants.VOLUME_MINVAL);
            } else if (id == R.id.seekbar_volume_navigation) {
                mSeekbarNavigation.setProgress(value - MediaConstants.VOLUME_MINVAL);
            } else {
                TraceLog.log(Log.WARN, TAG, "updateProgress Fragment is not added to activity");
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_UPDATE_TEXT_PROGRESS_ID);
            }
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
                TraceLog.log(Log.INFO, TAG, "Volume adjustment X value : " + event.getX()
                        + "mediaseekbar touched" + mBlockSeekBar);
                boolean blockSeekBar = false;
                if (seekBar.getId() == R.id.seekbar_volume_media && mBlockSeekBar) {
                    blockSeekBar = true;
                } else {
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
                                Objects.requireNonNull(getActivity()).dispatchTouchEvent(event);
                            }
                            break;
                        default:
                            TraceLog.log(Log.ERROR, TAG, "VolumeAdjustmentSettingsFragment onTouch mParentListener");
                            break;
                    }
                }
                if (blockSeekBar || mTouchOutside) {
                    blockSeekBar = true;
                }
                return blockSeekBar;
            }
        });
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
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_ON_BTN_CLICK,
                    "onButtonClick :" + buttonId);
            if (buttonId == CommonControlConstants.DOWN_BUTTON) {
                mVolumeScrollView.post(() -> {
                    mVolumeScrollView.scrollTo(MediaConstants.DEFAULT_PIXEL, mVolumeScrollView.getBottom());
                    TraceLog.log(Log.INFO, TAG, " onButtonClick : moved to bottom");
                });

            } else if (buttonId == CommonControlConstants.UP_BUTTON) {
                mVolumeScrollView.post(() -> {
                    mVolumeScrollView.scrollTo(MediaConstants.DEFAULT_PIXEL, MediaConstants.DEFAULT_PIXEL);
                    TraceLog.log(Log.INFO, TAG, " onButtonClick : moved to top");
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
     * @brief add scroll bar view
     */
    private void addScrollBarView() {
        TraceLog.entryLog();
        if (isCustomScrollBarEnabled()) {
            mListPageScrollerFragment = new ListPageScrollerFragment();
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_scroll_bar, mListPageScrollerFragment);
            fragmentTransaction.commitNow();
            TraceLog.log(Log.INFO, TAG, "addScrollBarView ListPageScrollerFragment :");
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
            mVolumeScrollView.setOnScrollChangeListener(new View.OnScrollChangeListener() {
                @Override
                public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                    int scrollChange = mVolumeScrollView.getScrollY();
                    mDisplacement = scrollChange;
                    TraceLog.log(Log.INFO, TAG, "onScrollChange mDisplacement:" + mDisplacement
                            + "scrollYChange:" + scrollChange);
                    if (mListPageScrollerFragment.isAdded()) {
                        TraceLog.log(Log.INFO, TAG, "mListPageScrollerFragment added :");
                        if (isScrollBottom(scrollChange)) {
                            mListPageScrollerFragment.enableDisableUpDownButton(
                                    CommonControlConstants.UP_BUTTON, true);
                            mListPageScrollerFragment.enableDisableUpDownButton(
                                    CommonControlConstants.DOWN_BUTTON, false);
                        } else if (isScrollTop(scrollChange)) {
                            mListPageScrollerFragment.enableDisableUpDownButton(
                                    CommonControlConstants.UP_BUTTON, false);
                            mListPageScrollerFragment.enableDisableUpDownButton(
                                    CommonControlConstants.DOWN_BUTTON, true);
                        } else {
                            mListPageScrollerFragment.enableDisableUpDownButton(
                                    CommonControlConstants.UP_BUTTON, true);
                            mListPageScrollerFragment.enableDisableUpDownButton(
                                    CommonControlConstants.DOWN_BUTTON, true);
                        }
                    } else {
                        TraceLog.log(Log.WARN, TAG, "mListPageScrollerFragment not added :");
                        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_ON_SCRL_CHNG_FRG_NOT_ADDED);
                    }

                }
            });
        } else {
            TraceLog.log(Log.WARN, TAG, "addScrollBarView : ScrollBarEnabled is not added");
        }
        TraceLog.exitLog();
    }

    /**
     * Method to check whether scrollbar enabled for the current screen variant.
     * @return Is scroll enabled fragment boolean
     */
    private boolean isCustomScrollBarEnabled() {
        return MediaUtils.isSeven(mContext)
                || MediaUtils.isTenPointTwoFive(mContext);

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
        if ((mScrollBottom - MediaConstants.TOP_PIXEL_LIMIT)
                <= (mScrollHeight + scrollChange)) {
            isScrollEnd = true;
        } else {
            isScrollEnd = false;
        }
        TraceLog.log(Log.INFO, TAG, "onScrollDone isScrollEnd" + isScrollEnd);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_IS_SCRL_BTM,
                "isScrollBottom" + isScrollEnd);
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
        if (scrollChange <= MediaConstants.TOP_PIXEL_LIMIT) {
            isScrollTop = true;
        } else {
            isScrollTop = false;
        }
        TraceLog.log(Log.INFO, TAG, " onScrollDone isScrollTop" + isScrollTop);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_VOLUME_ADJUST_IS_SCRL_TOP,
                "isScrollTop" + isScrollTop);
        TraceLog.exitLog();
        return isScrollTop;

    }

}
