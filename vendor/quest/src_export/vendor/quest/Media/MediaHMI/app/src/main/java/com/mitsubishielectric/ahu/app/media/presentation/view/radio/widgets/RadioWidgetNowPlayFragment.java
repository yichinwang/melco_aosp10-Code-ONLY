/**
 * @file        RadioWidgetNowPlayFragment.java
 * @brief       This file contains the implementation of the radio widget fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rahul H
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio.widgets;

import android.content.Context;
import android.content.Intent;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.CommonTouchListener;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.RadioUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.widgets.IRadioWidgetNowPlayPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.widgets.RadioWidgetNowPlayPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaView;
import com.mitsubishielectric.ahu.app.media.presentation.view.WidgetNowPlayFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.widget.SiriusxmWidgetPopupActivity;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;
import java.util.Locale;

/**
 * @brief   Implementation for RadioWidgetNowPlayFragment class.
 */
public class RadioWidgetNowPlayFragment extends MeaaFragment implements View.OnLongClickListener,
       View.OnClickListener, IRadioWidgetNowPlayView, IMediaView {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Constant to store error message for event not handled.
     */
    private static final String ERROR_MESSAGE_NOT_HANDLED = "Event not handled";

    /**
     * Constant to store error message for click event not handled.
     */
    private static final String ERROR_MESSAGE_NOT_CLICK_HANDLED = "click event not handled";


    /**
     * Constant for keeping the Radio band Am.
     */
    private static final String BAND_AM = "AM";

    /**
     * Constant for keeping the Radio band Fm.
     */
    private static final String BAND_FM = "FM";

    /**
     * Constant for keeping the DAB.
     */
    private static final String DAB = "DAB";

    /**
     * Constant for keeping invalid radio band
     */
    private static final int INVALID_RADIO_BAND = -1;

    /**
     * Variable to check one by third widget in 10.25
     */
    boolean mIsOneThirdWidgetTptf = false;

    /**
     * Variable to check  full widget in 10.1P
     */
    boolean mIsFullWidgetTpoP = false;

    /**
     * Variable to check one by fouth widget in 10.1L
     */
    boolean mIsOneFourthHightTpoL = false;

    /**
     * Variable to check one by fouth widget in 8.4
     */
    boolean mIsOneFourthHightEpf = false;

    /**
     * Text view to store source name.
     */
    private TextView mSourceName;

    /**
     * Text view to store station frequency.
     */
    private TextView mStationFreq;

    /**
     * Constant to store Resources object.
     */
    private Resources mResources;

    /**
     * Constant to store Frequency String.
     */
    private String mFrequencyUnit;

    /**
     * Constant to store formatter String.
     */
    private String mFormatString;

    /**
     * Text view to store station name.
     */
    private TextView mStationName;

    /**
     * Variable to store the boolean value for unit display.
     */
    private boolean mIsShowFrequency;

    /**
     * To identify the showhide button status
     */
    private boolean mShowHide = false;

    /**
     * Button to show or hide preset.
     */
    private ImageView mShowHidePreset;

    /**
     * Text view to store artist name.
     */
    private TextView mArtistName;

    /**
     * To identify the touch view.
     */
    private View mTouchView;

    /**
     * To identify the long press next click view.
     */
    private boolean mIsNextLongClicked = false;

    /**
     * To identify the long press previous click view.
     */
    private boolean mIsPrevLongClicked = false;

    /**
     * To identify the long press click view finger move across screen status.
     */
    private boolean mIsViewMove = false;

    /**
     * Variable to store context
     */
    private Context mContext;

    /**
     * Button view to store presets button.
     */
    private Button mPresetButton;

    /**
     * To identify the long click event for fast seek.
     */
    private boolean mIsLongClickFastSeek = false;

    /**
     * Variable to keep the long click pressed status.
     */
    private boolean mIsLongClickPressed = false;

    /**
     * RelativeLayout for Next button.
     */
    private RelativeLayout mNextButtonLayout;

    /**
     * RelativeLayout for Previous button.
     */
    private RelativeLayout mPrevButtonLayout;

    /**
     * RelativeLayout to switch between source and widget now play screen
     */
    private RelativeLayout mSwitchNextPage;

    /**
     * Variable to contain IRadioWidgetNowPlayPresenter interface.
     */
    private IRadioWidgetNowPlayPresenter mRadioWidgetNowPlayPresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * variable to keep the preset item long press status.
     */
    private boolean mIsPresetTuned = MediaConstants.CONST_FALSE;

    /**
     * Variable to store object of IMediaPresenter interface.
     */
    private IMediaPresenter mMediaPresenter;

    /**
     * Variable to keep status if in current fragment.
     */
    private boolean mIsCurrentFrag = false;

    /**
     * Linear layout container for loading indication.
     */
    private LinearLayout mLoadingContainer;

    /**
     * Linear layout container for loading indication.
     */
    private RelativeLayout mRadioWidgetContainer;

    /**
     * Linear layout container for displaying metadata.
     */
    private LinearLayout mMetadataContainer;

    /**
     * Relative layout container for displaying playback controls.
     */
    private RelativeLayout mPlayBackCntrlContainer;

    /**
     * Relative layout container for show hide preset buttons.
     */
    private RelativeLayout mShowHidePresetLayout;

    /**
     * Relative layout container for displaying playback controls.
     */
    private LinearLayout mRadioWidgetStationPreset;

    /**
     * variable to store linearlayout reference
     */
    private LinearLayout mSelectedRadioImage;

    /**
     * R1RelativeLayout for AM radio.
     */
    private RelativeLayout mRadioAmImage;

    /**
     * R1RelativeLayout for AM radio.
     */
    private RelativeLayout mFmMetadata;

    /**
     * Text view to show preset.
     */
    private TextView mPresetShow;

    /**
     * Image view of Radio source.
     */
    private ImageView mSourceImage;

    /**
     * Image view to set background of widget
     */
    private ImageView mSourceBackground;

    /**
     * Linear layout container for source selection icons.
     */
    private LinearLayout mSourceSelectionContainer;

    /**
     *  Variable to keep station information.
     */
    private StationInfo mStationInfo;

    /**
     * Variable to check whether loading timer execution completed.
     */
    private boolean mLoadingTimerExecuted;

    /**
     * Variable to store instance of onResume.
     */
    private boolean mOnResume;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Member variable to store preset data.
     */
    private List<PresetInfo> mPresetList;

    /**
     * Member variable to store the first preset value.
     */
    private RelativeLayout mFirstPreset;

    /**
     * Member variable to store the second preset value.
     */
    private RelativeLayout mSecondPreset;

    /**
     * Member variable to store the third preset value.
     */
    private RelativeLayout mThirdPreset;

    /**
     * Member variable to store the All preset layout for 8.4" and 10.25" devices
     */
    private RelativeLayout mAllPreset;

    /**
     * Member variable to store the All preset text for 8.4" and 10.25" devices
     */
    private TextView mAllPresetText;

    /**
     * Variable to store the market area.
     */
    private int mMarketArea;

    /**
     * Variable to store screen resolution for 7 screen
     */
    private boolean mScreenDensitySeven = false;

    /**
     * Variable to store screen resolution for 10.25 screen
     */
    private boolean mScreenDensityTptf = false;

    /**
     * Variable to store screen resolution for 8.4 screen
     */
    private boolean mScreenDensityEpf = false;

    /**
     * Variable to store screen resolution for 10.1L screen
     */
    private boolean mScreenDensityTpoL = false;

    /**
     * Variable to store screen resolution for 10.1P screen
     */
    private boolean mScreenDensityTpoP = false;

    /**
     * Instance of ImageView to display cover art.
     */
    private ImageView mCoverArt;

    /**
     * Variable to keep touched preset position.
     */
    private int mTouchedPresetPosition;

    /**
     * Instance of handler for touch event.
     */
    private Handler mHandlerInstance = new Handler();

    /**
     * Variable to store previous preset index.
     */
    private int mPreviousIndex = MediaConstants.INVALID_POSITION;

    /**
     * Member for keeping the instances of fmSettingInfo.
     */
    private FmSettingInfo mFmSettingInfo;
    /**
     * Member for keeping the instances of amSettingInfo.
     */
    private AmSettingInfo mAmSettingInfo;

    /**
     * Variable to check view is created or not.
     */
    private boolean mIsAllViewsInitialized = false;


    /**
     * @brief RadioWidgetNowPlayFragment constructor.
     */
    public RadioWidgetNowPlayFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRadioWidgetNowPlayPresenter = new RadioWidgetNowPlayPresenterImpl(this);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                RadioWidgetNowPlayFragment.class.getSimpleName());
    }

    /**
     * @brief Fragment life cycle method onCreate
     * @param savedInstanceState : Object of Bundle.
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mFragmentLog.logOnCreate();
        mMediaPresenter = new MediaPresenterImpl(this);
        if (!mMediaPresenter.isRadioServiceBound()) {
            mMediaPresenter.initialize(getActivity(), MediaConstants.ApplicationType.MEDIA_WIDGET);
        }
        if (mRadioWidgetNowPlayPresenter != null) {
            mRadioWidgetNowPlayPresenter.start();
        }
        mMarketArea = ServiceInterfaceManager.getInstance().getRadioHmiData().getMarketArea();
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_MARKET_AREA,
                mMarketArea);
    }

    /**
     * @brief Fragment life cycle method onResume
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mOnResume = true;
        mFragmentLog.logOnResume();
        mIsCurrentFrag = true;
        TraceLog.log(Log.INFO, TAG, "RadioWidgetNowPlayFragment onResume");
        boolean radioPersonalAccountStatus = mRadioWidgetNowPlayPresenter.getRadioPersonalAccountStatus();
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_RESUME_PERSONAL_ACC_STATUS,
                radioPersonalAccountStatus);
        TraceLog.log(Log.INFO, TAG, "RadioPersonalAccountStatus"
                + radioPersonalAccountStatus);
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        if (radioPersonalAccountStatus && (mScreenDensityEpf || mScreenDensityTpoL) && isAllViewsInitialized()) {
            List<PresetInfo> presetInfoList = mRadioWidgetNowPlayPresenter.getPresetList();
            mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_RESUME_GET_PRESET_LIST);
            TraceLog.log(Log.INFO, TAG, "onResume called getPresetList");
            mRadioWidgetNowPlayPresenter.setPresetListToHmiData(presetInfoList);
            getPresetList();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onAttach
     * @param context : object of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        TraceLog.entryLog();
        mContext = context;
    }

    /**
     * @brief Method to notify when radio personal account ready
     */
    @Override
    public void onRadioPersonalAccountReady() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onRadioPersonalAccountReady");
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_PERSONAL_ACCOUNT_READY, "onRadioPersonalAccountReady");
        if ((mScreenDensityEpf || mScreenDensityTpoL) && isAllViewsInitialized()) {
            TraceLog.log(Log.INFO, TAG, "executed getPresetList from onRadioPersonalAccountReady");
            mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_PERSONAL_ACCOUNT_READY,
                    "executed getPresetList from onRadioPersonalAccountReady");
            getPresetList();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of preset button pressed.
     * @param index : Highlight index of preset.
     * @param stationIdInfo : StationIdInfo of the selected preset.
     */
    @Override
    public void onPresetButtonPressed(int index, StationIdInfo stationIdInfo, int presetKey, int band) {
        TraceLog.entryLog();
        synchronized (getActivity()) {
            SourceStateInfo sourceState = mRadioWidgetNowPlayPresenter.getCurrentSourceState();
            if (sourceState != null) {
                mRadioWidgetNowPlayPresenter.requestRadioMuteState();
                mRadioWidgetNowPlayPresenter.setLowestIndexPreset(false);
                mRadioWidgetNowPlayPresenter.setHighlightedIndex(index);
                mRadioWidgetNowPlayPresenter.setTouchedPresetItemPosition(index);
                mRadioWidgetNowPlayPresenter.setHardKeyPressStatus(true);
            }
        }
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param container : Object of ViewGroup.
     * @param inflater  : Object of LayoutInflater.
     * @return View : View object.
     */

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        View view;
        mShowHide = MediaUtils.getHomePresetVisibility();
        mScreenDensitySeven = MediaUtils.isSeven(mContext);
        mScreenDensityTptf = MediaUtils.isTenPointTwoFive(mContext);
        mScreenDensityEpf = MediaUtils.isEightPointFour(mContext);
        mScreenDensityTpoL = MediaUtils.isTenPointOneL(mContext);
        mScreenDensityTpoP = MediaUtils.isTenPointOneP(mContext);
        mResources = getResources();
        mMarketArea = ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface().getMarketArea();
        mIsShowFrequency = MediaUtils.doShowFrequencyUnit(mMarketArea);
        //Checking whether widget is 50*50 or 33*33 or 25*25
        WidgetNowPlayFragment widgetNowPlayFragment = (WidgetNowPlayFragment) getParentFragment();
        int width;
        int height;
        if (widgetNowPlayFragment != null) {

            width = widgetNowPlayFragment.getWidth();
            height = widgetNowPlayFragment.getHeight();

            mIsOneThirdWidgetTptf = mScreenDensityTptf && (width > MediaConstants.WIDGET_ONE_THIRD_WIDTH_MIN && width
                    < MediaConstants.WIDGET_ONE_THIRD_WIDTH_MAX);
            mIsFullWidgetTpoP = mScreenDensityTpoP && (width > MediaConstants.WIDGET_HALF_WIDTH_MIN && width
                    < MediaConstants.WIDGET_HALF_WIDTH_MAX);
            mIsOneFourthHightTpoL = mScreenDensityTpoL && (height
                    > MediaConstants.WIDGET_QUARTER_HEIGHT_MIN_TEN_POINT_ONE_L && height
                    < MediaConstants.WIDGET_QUARTER_HEIGHT_MAX_TEN_POINT_ONE_L);
            mIsOneFourthHightEpf = mScreenDensityEpf && (height
                    > MediaConstants.WIDGET_QUARTER_HEIGHT_MIN_EIGHT_POINT_FOUR && height
                    < MediaConstants.WIDGET_QUARTER_HEIGHT_MAX_EIGHT_POINT_FOUR);

            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "width of widget " + width);

            if (mIsOneThirdWidgetTptf) {
                view = inflater.inflate(R.layout.fragment_radio_nowplay_widget_one_third, container, false);
                TraceLog.log(Log.INFO, TAG, "33*33 widget is displayed");
            } else if (mIsFullWidgetTpoP) {
                view = inflater.inflate(R.layout.fragment_radio_nowplay_widget_full, container, false);
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "50*50 widget is displayed");
            } else if (mIsOneFourthHightTpoL || mIsOneFourthHightEpf) {
                view = inflater.inflate(R.layout.fragment_radio_nowplay_widget_one_fourth, container, false);
                TraceLog.log(Log.INFO, TAG, "25*25 widget is displayed");
            } else {
                view = inflater.inflate(R.layout.fragment_radio_nowplay_widget, container, false);
                TraceLog.log(Log.INFO, TAG, "Normal WidgetNowPlayFragment");
            }
        } else {
            view = inflater.inflate(R.layout.fragment_radio_nowplay_widget, container, false);
            TraceLog.log(Log.INFO, TAG, "WidgetNowPlayFragment is null");
        }

        mContext = view.getContext();
        mFormatString = MediaUtils.getStringFromResource(mContext, R.string.frequency_with_unit);
        TraceLog.log(Log.INFO, TAG, "FormatString " + mFormatString);
        mFmSettingInfo = mRadioWidgetNowPlayPresenter.getFmSettingInfo();
        mAmSettingInfo = mRadioWidgetNowPlayPresenter.getAmSettingInfo();
        mSwitchNextPage = view.findViewById(R.id.relative_layout_widget_source_selection_icon);
        mSourceBackground = view.findViewById(R.id.image_view_radio_widget_background);
        if (mScreenDensitySeven || mScreenDensityTptf || mScreenDensityTpoP) {
            mSourceName = view.findViewById(R.id.text_view_widget_radio_source_name);
            mPresetButton = view.findViewById(R.id.button_widget_preset);
            if (mIsFullWidgetTpoP) {

                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "50*50 widget cover art is displayed");
                mCoverArt = view.findViewById(R.id.image_view_radio_cover_art);
            }
            mPresetButton.setOnClickListener(this);
            mSwitchNextPage.setOnClickListener(this);
        } else if (mScreenDensityEpf || mScreenDensityTpoL) {
            mRadioWidgetStationPreset = view.findViewById(R.id.linear_layout_radio_widget_station_preset);
            mPresetShow = view.findViewById(R.id.text_view_widget_perset_show);
            mSelectedRadioImage = view.findViewById(R.id.linear_layout_selected_radio_image);
            mShowHidePreset = view.findViewById(R.id.image_view_widget_show_hide_preset);
            mRadioAmImage = view.findViewById(R.id.relative_layout_radio_widget_am_image);
            mFmMetadata = view.findViewById(R.id.relative_layout_radio_widget_metadata);
            mRadioWidgetContainer = view.findViewById(R.id.linear_layout_widget_loading);
            mShowHidePresetLayout = view.findViewById(R.id.relative_layout_show_hide_preset);
            mFirstPreset = view.findViewById(R.id.relative_layout_first_preset);
            mSecondPreset = view.findViewById(R.id.relative_layout_second_preset);
            mThirdPreset = view.findViewById(R.id.relative_layout_third_preset);
            mSourceSelectionContainer = view.findViewById(R.id.linear_layout_widget_source_selection);
            mFirstPreset.setOnClickListener(RadioWidgetNowPlayFragment.this);
            mSecondPreset.setOnClickListener(RadioWidgetNowPlayFragment.this);
            mThirdPreset.setOnClickListener(RadioWidgetNowPlayFragment.this);
            mFirstPreset.setOnTouchListener(new CommonTouchListener() {
                @Override
                public void onTouchAction(View view, MotionEvent event) {
                    onItemTouchAction(view, event);

                }
            });
            mSecondPreset.setOnTouchListener(new CommonTouchListener() {
                @Override
                public void onTouchAction(View view, MotionEvent event) {
                    onItemTouchAction(view, event);
                }
            });
            mThirdPreset.setOnTouchListener(new CommonTouchListener() {
                @Override
                public void onTouchAction(View view, MotionEvent event) {
                    onItemTouchAction(view, event);
                }
            });
            mSelectedRadioImage.setSelected(false);
            mAllPreset = view.findViewById(R.id.relative_layout_all_preset);
            mAllPresetText = view.findViewById(R.id.text_view_all_preset);
            mAllPreset.setOnClickListener(this);
            mShowHidePresetLayout.setOnClickListener(RadioWidgetNowPlayFragment.this);
            mSourceSelectionContainer.setOnClickListener(RadioWidgetNowPlayFragment.this);
            mFirstPreset.setSoundEffectsEnabled(false);
            mSecondPreset.setSoundEffectsEnabled(false);
            mThirdPreset.setSoundEffectsEnabled(false);
        }  else {
            mLogUtility.warn(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "Screen size invalid");
        }
        mStationFreq = view.findViewById(R.id.text_view_widget_station_freq);
        mStationName = view.findViewById(R.id.text_view_widget_station_name);
        mArtistName = view.findViewById(R.id.text_view_widget_radio_artist_name);
        mNextButtonLayout = view.findViewById(R.id.relative_layout_radio_widget_station_next_icon);
        mPrevButtonLayout = view.findViewById(R.id.relative_layout_radio_widget_previous_icon);
        mLoadingContainer = view.findViewById(R.id.linear_layout_widget_loading_container);
        mMetadataContainer = view.findViewById(R.id.linear_layout_widget_metadata_top_container);
        mPlayBackCntrlContainer = view.findViewById(R.id.relative_layout_widget_playback_control_container);
        mSourceImage = view.findViewById(R.id.image_view_selected_radio);
        mNextButtonLayout.setOnClickListener(RadioWidgetNowPlayFragment.this);
        mPrevButtonLayout.setOnClickListener(RadioWidgetNowPlayFragment.this);
        mNextButtonLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                onItemTouchAction(view, event);
            }
        });
        mPrevButtonLayout.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                onItemTouchAction(view, event);
            }
        });
        mPrevButtonLayout.setOnLongClickListener(RadioWidgetNowPlayFragment.this);
        mNextButtonLayout.setOnLongClickListener(RadioWidgetNowPlayFragment.this);
        setAllViewsInitialized(true);
        if (mScreenDensityEpf || mScreenDensityTpoL) {
            showHidePreset(mShowHide);
        }
        initializeLoadingTimer();
        updateInfo();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief This method is called to run the timer,after 2000ms it checks whether station info is available.
     */
    private void initializeLoadingTimer() {
        TraceLog.entryLog();
        if (mStationInfo != null) {
            mLoadingContainer.setVisibility(View.GONE);
            showRadioWidgetContainer();
            mMetadataContainer.setVisibility(View.VISIBLE);
            mPlayBackCntrlContainer.setVisibility(View.VISIBLE);
        }
        mLoadingTimerExecuted = true;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current Keysense status.
     * @return int : Current Keysense status.
     */
    private int getKeySenseMuteStatus() {
        int keysenseStatus;
        if (MediaUtils.isSeven(getContext())) {
            keysenseStatus = mRadioWidgetNowPlayPresenter.getKeySenseMuteStatus();
        } else {
            keysenseStatus = RadioConstants.KeySenseMuteStatus.MUTE_OFF;
        }
        return keysenseStatus;
    }


    /**
     * @brief Fragment life cycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        setAllViewsInitialized(false);
        mFragmentLog.logOnDestroy();
        MediaUtils.setHomePresetVisibility(mShowHide);
        if (mRadioWidgetNowPlayPresenter != null) {
            mRadioWidgetNowPlayPresenter.stop();
            mRadioWidgetNowPlayPresenter.releaseModelResource();
        }
        mMediaPresenter.stop();
        TraceLog.exitLog();
    }

    /**
     * @brief Update radio fragment view.
     */
    private void updateInfo() {
        TraceLog.entryLog();
        loadStationInfo(mRadioWidgetNowPlayPresenter.getCurrentStationInfo());
        loadMetadata(mRadioWidgetNowPlayPresenter.getCurrentMetadata());
        setPlayingStationIndex(mRadioWidgetNowPlayPresenter.getCurrentStationInfo());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show or hide the am and  fm radio now playing layouts.
     * @param amVisibility : int AM visible or not.
     * @param fmVisibility : int now playing visible or not.
     */
    private void showHideFmMetadata(int amVisibility, int fmVisibility) {
        if (mScreenDensityEpf || mScreenDensityTpoL) {
            mRadioAmImage.setVisibility(amVisibility);
            mFmMetadata.setVisibility(fmVisibility);
        }
    }

    /**
     * @brief Method to load radio program type and frequency.
     * @param stationInfo : station information.
     */
    private void loadStationInfo(StationInfo stationInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Market Area" + mMarketArea);
        if (stationInfo != null) {
            mStationInfo = stationInfo;
            if (mLoadingTimerExecuted && mLoadingContainer.getVisibility() == View.VISIBLE) {
                mLoadingContainer.setVisibility(View.GONE);
                showRadioWidgetContainer();
                mMetadataContainer.setVisibility(View.VISIBLE);
                mPlayBackCntrlContainer.setVisibility(View.VISIBLE);
            }

            if (stationInfo.getBandMode() == Constants.SourceType.RADIO_FM) {
                mFrequencyUnit = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.radio_frequency_unit_mhz);
                TraceLog.log(Log.INFO, TAG, "Inside FM" + mFrequencyUnit);

            } else if (stationInfo.getBandMode() == Constants.SourceType.RADIO_AM) {
                mFrequencyUnit = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.radio_frequency_unit_khz);
                TraceLog.log(Log.INFO, TAG, "Inside AM" + mFrequencyUnit);

            } else {
                TraceLog.log(Log.INFO, TAG, "Invalid source: ");
            }
            String secondLineFreq = "";
            if (stationInfo.getBandMode() == Constants.SourceType.RADIO_FM) {
                if (mScreenDensityTpoP && mCoverArt != null) {
                    Drawable drawableCoverArt;
                    drawableCoverArt = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_radio_fm_64);
                    mCoverArt.setImageDrawable(drawableCoverArt);
                }
                secondLineFreq = String.valueOf(RadioUtils.getFreqForStationInfo(stationInfo));
                if (mMarketArea == RadioConstants.Region.REGION_VENDOR_EUROPE) {
                    secondLineFreq = String.format(Locale.ENGLISH, MediaConstants.FM_FREQUENCY_DECIMAL_FORMATTER,
                            Double.valueOf(secondLineFreq));
                }
                showHideFmMetadata(View.GONE, View.VISIBLE);
            } else if (stationInfo.getBandMode() == Constants.SourceType.RADIO_AM) {
                if (mScreenDensityTpoP && mCoverArt != null) {
                    Drawable drawableCoverArt;
                    drawableCoverArt = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_radio_am_64);
                    mCoverArt.setImageDrawable(drawableCoverArt);
                }
                secondLineFreq = String.valueOf(stationInfo.getFrequency());
            } else {
                TraceLog.log(Log.INFO, TAG, "Invalid band mode");
            }

            TraceLog.log(Log.INFO, TAG, "frequency: " + stationInfo.getFrequency()
                    + " station name: " + stationInfo.getStationName());
            mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_STATION_INFO,
                    stationInfo.toString());
            if (stationInfo.getBandMode() == Constants.SourceType.RADIO_AM && mSourceName != null) {
                String firstLine = MediaUtils.getStringFromResource(mContext,
                        hmi.common.resources.R.string.radio_amfm_textview_src_am_metadata);
                mSourceName.setText(firstLine.trim());
            } else if ((stationInfo.getBandMode() == Constants.SourceType.RADIO_FM
                    || stationInfo.isServiceLink())
                    && mSourceName != null) {
                String firstLine = MediaUtils.getStringFromResource(mContext,
                        hmi.common.resources.R.string.radio_amfm_textview_src_metadata_fm);
                TraceLog.log(Log.INFO, TAG, "firstLine: " + firstLine);
                mSourceName.setText(firstLine.trim());
            } else {
                TraceLog.log(Log.INFO, TAG, "Invalid band");
            }
            if (mSourceImage != null && stationInfo.getBandMode() == Constants.SourceType.RADIO_FM) {
                Drawable drawable;
                if (mScreenDensityEpf) {
                    drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_radio_fm_56);
                } else if (mScreenDensityTpoL) {
                    drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_radio_fm_80);
                } else {
                    drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_radio_fm_64);
                }

                mSourceImage.setImageDrawable(drawable);
            }
            if (mSourceImage != null && stationInfo.getBandMode() == Constants.SourceType.RADIO_AM) {
                Drawable drawable;
                if (mScreenDensityEpf) {
                    drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_radio_am_56);
                } else if (mScreenDensityTpoL) {
                    drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_radio_am_80);
                } else {
                    drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_radio_am_64);
                }

                mSourceImage.setImageDrawable(drawable);
            }
            if (mSourceImage != null && stationInfo.getBandMode() == Constants.SourceType.RADIO_FM) {
                Drawable drawable = null;
                if (mScreenDensityEpf || mScreenDensityTpoL) {
                    if (mIsOneFourthHightTpoL || mIsOneFourthHightEpf) {
                        drawable = MediaUtils.getImageResource(mContext,
                                hmi.common.resources.R.drawable.graphics_media_widget_album_art_radio_fm_25);
                    } else if (!(mIsOneThirdWidgetTptf || mIsFullWidgetTpoP)) {
                        drawable = MediaUtils.getImageResource(mContext,
                                hmi.common.resources.R.drawable.graphics_media_widget_album_art_radio_fm);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Invalid widget size");
                    }
                    if (drawable != null) {
                        Drawable coverDrawable = drawable;
                        new Handler().post(() -> mSourceBackground.setImageDrawable(coverDrawable));
                    }

                }
            } else if (mSourceImage != null && stationInfo.getBandMode() == Constants.SourceType.RADIO_AM) {
                Drawable drawable = null;
                if (mScreenDensityEpf || mScreenDensityTpoL) {
                    if (mIsOneFourthHightTpoL || mIsOneFourthHightEpf) {
                        drawable = MediaUtils.getImageResource(mContext,
                                hmi.common.resources.R.drawable.graphics_media_widget_album_art_radio_am_25);
                    } else if (!(mIsOneThirdWidgetTptf || mIsFullWidgetTpoP)) {
                        drawable = MediaUtils.getImageResource(mContext,
                                hmi.common.resources.R.drawable.graphics_media_widget_album_art_radio_am);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Invalid widget size");
                    }
                    if (drawable != null) {
                        Drawable coverDrawable = drawable;
                        new Handler().post(() -> mSourceBackground.setImageDrawable(coverDrawable));
                    }
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Invalid Band");
            }

            if (mStationFreq != null && mRadioWidgetNowPlayPresenter != null) {
                if (isValidFrequency(stationInfo) && (!stationInfo.isServiceLink() || stationInfo.isFmLink())) {
                    if (secondLineFreq != null && !secondLineFreq.isEmpty()) {
                        if (mIsShowFrequency) {
                            TraceLog.log(Log.INFO, TAG, "FrequencyUnit " + mFrequencyUnit);
                            TraceLog.log(Log.INFO, TAG, "mFormatString in set " + mFormatString);
                            mStationFreq.setText(String.format(mFormatString,
                                    secondLineFreq, mFrequencyUnit));
                            TraceLog.log(Log.INFO, TAG, "String in textview" + String.format(mFormatString,
                                    secondLineFreq, mFrequencyUnit));

                        } else {
                            mStationFreq.setText(secondLineFreq);
                        }
                    } else {
                        mStationFreq.setText(RadioConstants.EMPTY_STRING);
                    }
                } else {
                    setLinkFrequency(stationInfo);
                    mArtistName.setText(RadioConstants.EMPTY_STRING);
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for load meta data information.
     * @param metadataInfo : meta data information.
     */
    private void loadMetadata(MetaInfo metadataInfo) {
        TraceLog.entryLog();
        if (metadataInfo != null) {
            mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_METADATA_INFO,
                    metadataInfo.toString());
            TraceLog.log(Log.INFO, TAG, metadataInfo.toString());
            String thirdLine = "";
            String wordOne = "";
            String wordTwo = "";
            String stationName = "";
            if (metadataInfo.getProgramName() != null) {
                stationName = RadioUtils.textWrapper(metadataInfo.getProgramName().trim(),
                        MediaConstants.MAX_PS_CHARACTER_LIMIT);
            }

            // Word one priority: Artist / Composer / Conductor / Band / Comment.
            if (metadataInfo.getArtist() != null) {
                wordOne = metadataInfo.getArtist();
            } else if (metadataInfo.getComposer() != null) {
                wordOne = metadataInfo.getComposer();
            } else if (metadataInfo.getConductor() != null) {
                wordOne = metadataInfo.getConductor();
            } else if (metadataInfo.getBand() != null) {
                wordOne = metadataInfo.getBand();
            } else if (metadataInfo.getComment() != null) {
                wordOne = metadataInfo.getComment();
            } else {
                TraceLog.log(Log.INFO, TAG, "MetadataInfo null");
            }

            // Delete the last blank spaces from end.
            wordOne = wordOne.trim();

            // Word two priority: Title / Composition / Movement.
            if (metadataInfo.getTitle() != null) {
                wordTwo = metadataInfo.getTitle();
            } else if (metadataInfo.getComposition() != null) {
                wordTwo = metadataInfo.getComposition();
            } else if (metadataInfo.getMovement() != null) {
                wordTwo = metadataInfo.getMovement();
            } else {
                TraceLog.log(Log.INFO, TAG, "Info not valid for wordTwo");
            }

            // Delete the last blank spaces from end.
            wordTwo = wordTwo.trim();

            if ((wordOne != null && !wordOne.isEmpty()) && (wordTwo != null && !wordTwo.isEmpty())) {
                thirdLine = wordOne + "-" + wordTwo;
            } else if (wordOne != null && !wordOne.isEmpty()) {
                thirdLine = wordOne;
            } else if (wordTwo != null && !wordTwo.isEmpty()) {
                thirdLine = wordTwo;
            } else {
                // Shows if Radiotext+ is null
                if (metadataInfo.getRadioText() != null) {

                    // Fix of CACDF-498, Delete the last blank spaces from end.
                    thirdLine = metadataInfo.getRadioText().trim();
                }
            }
            if (mStationName != null && mArtistName != null && mRadioWidgetNowPlayPresenter != null) {
                if (!metadataInfo.getStationInfo().isServiceLink() || mRadioWidgetNowPlayPresenter
                        .getCurrentSourceState().getSourceType() == metadataInfo.getStationInfo()
                        .getBandMode()) {
                    mStationName.setText(MediaConstants.EMPTY_SPACE_STRING.concat(stationName));
                    mArtistName.setText(thirdLine);
                } else {
                    mArtistName.setText(RadioConstants.EMPTY_STRING);
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "metadataInfo is null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "metadataInfo");
        }
    }

    /**
     * @brief Method to update frequency during fast seek.
     * @param stationInfo : station information.
     */
    private void loadStationFrequency(StationInfo stationInfo) {
        TraceLog.entryLog();
        String stationName = "";
        mStationName.setText(MediaConstants.EMPTY_SPACE_STRING.concat(stationName));
        mArtistName.setText("");
        String frequency = "";
        if (stationInfo != null) {
            if (stationInfo.getBandMode() == Constants.SourceType.RADIO_FM) {
                frequency = String.valueOf(RadioUtils.getFreqForStationInfo(stationInfo));
                mFrequencyUnit = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.radio_frequency_unit_mhz);
                if (mMarketArea == RadioConstants.Region.REGION_VENDOR_EUROPE) {
                    frequency = String.format(Locale.ENGLISH,
                            MediaConstants.FM_FREQUENCY_DECIMAL_FORMATTER, Double.valueOf(frequency));
                }
            } else if (stationInfo.getBandMode() == Constants.SourceType.RADIO_AM) {
                mFrequencyUnit = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.radio_frequency_unit_khz);
                frequency = String.valueOf(stationInfo.getFrequency());
            } else {
                TraceLog.log(Log.INFO, TAG, "StationInfo band mode not recognised");
            }
            if (mStationFreq != null && mRadioWidgetNowPlayPresenter != null) {
                if (isValidFrequency(stationInfo) && (!stationInfo.isServiceLink()
                        || stationInfo.isFmLink()) && getActivity() != null) {
                    String finalFrequency = frequency;
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            if (finalFrequency != null && !finalFrequency.isEmpty()) {
                                if (mIsShowFrequency) {
                                    mStationFreq.setText(String.format(
                                            mFormatString,
                                            finalFrequency.trim(), mFrequencyUnit));
                                    TraceLog.log(Log.INFO, TAG, "FrequencyUnit run method" + mFrequencyUnit);
                                    TraceLog.log(Log.INFO, TAG, "mFormatString run method " + mFormatString);
                                    TraceLog.log(Log.INFO, TAG, "String in run method" + String.format(mFormatString,
                                            finalFrequency.trim(), mFrequencyUnit));

                                } else {
                                    mStationFreq.setText(finalFrequency.trim());
                                }
                            } else {
                                mStationFreq.setText(RadioConstants.EMPTY_STRING);
                            }
                        }
                    });
                } else {
                    setLinkFrequency(stationInfo);
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "StationInfo");

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify radio metadata.
     * @param metadataInfo : metadata information.
     */
    @Override
    public void onMetaDataChanged(MetaInfo metadataInfo) {
        TraceLog.entryLog();
        if (!mRadioWidgetNowPlayPresenter.getFastSeekProgress()
                && !mRadioWidgetNowPlayPresenter.getSeekProgress() && isAllViewsInitialized()) {
            loadMetadata(metadataInfo);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Event notify preset is changed.
     * @param presetStatus : Status of tune preset.
     */
    @Override
    public void onPresetChanged(int presetStatus) {
        TraceLog.entryLog();
        if ((mScreenDensityEpf || mScreenDensityTpoL) && isAllViewsInitialized()) {
            TraceLog.log(Log.INFO, TAG, "Called getPresetList from onPresetChanged");
            mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_PRESET_CHANGED_GET_PRESET);
            getPresetList();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get image update state ready.
     */
    @Override
    public void onNotifyImageUpdateState() {
        if ((mScreenDensityEpf || mScreenDensityTpoL) && isAllViewsInitialized()) {
            getPresetList();
        }
    }

    /**
     * @brief Method is used to notify radio station change.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            if (!mRadioWidgetNowPlayPresenter.getFastSeekProgress()
                    && !mRadioWidgetNowPlayPresenter.getSeekProgress()) {
                loadStationInfo(stationInfo);
                if (mScreenDensityEpf || mScreenDensityTpoL) {
                    getPresetList();
                }
            } else {
                loadStationFrequency(stationInfo);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "View not Created");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment Lifecycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        mIsCurrentFrag = false;
        mOnResume = false;
        TraceLog.exitLog();
    }

    /**
     * @brief This method is notified when a receivable station is detected during Scan.
     * @param stationInfo : Object of StationInfo class.
     */
    @Override
    public void onTuneScanContinue(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            loadStationFrequency(stationInfo);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "View not Created");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is notified when the fast seek is cancelled or stopped.
     * @param result : Status of the fast seek.
     * @param stationInfo : Object of StationInfo.
     */
    @Override
    public void onTuneScanComplete(int result, StationInfo stationInfo) {
        TraceLog.entryLog();
        boolean isTouchFastSeek = (mRadioWidgetNowPlayPresenter.getActiveButtonAction()
                == RadioConstants.ActiveButtonAction.TOUCH_FAST_SEEK);
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_TUNE_SCAN_COMPLETE_TOUCH_FAST_SEEK, isTouchFastSeek);
        if (isAllViewsInitialized()) {
            loadStationInfo(stationInfo);
            if (!isTouchFastSeek) {
                mRadioWidgetNowPlayPresenter.setSeekProgress(false);
                mRadioWidgetNowPlayPresenter.setFastSeekProgress(false);
                mRadioWidgetNowPlayPresenter.setFastSeekScrollStatus(false);
                mIsPrevLongClicked = false;
                mIsNextLongClicked = false;
                mIsLongClickFastSeek = false;
                if (result == RadioConstants.SeekResult.SEEK_RESULT_CANCEL) {
                    mRadioWidgetNowPlayPresenter.setCancelSeek(true);
                    mNextButtonLayout.setEnabled(true);
                    mPrevButtonLayout.setEnabled(true);
                    if (mRadioWidgetNowPlayPresenter.getPresetButtonPressStatus()
                            && mTouchedPresetPosition != RadioConstants.INVALID_VALUE) {
                        if (mIsPresetTuned) {
                            itemShortPress(mTouchedPresetPosition);
                        }
                    }
                } else {
                    if (result == RadioConstants.SeekResult.SEEK_RESULT_STOP) {
                        mRadioWidgetNowPlayPresenter.setCancelSeek(true);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        "onTuneScanComplete isTouchFastSeek ongoing widget");
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "View not Created");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to switch tab view.
     * @param position : Tab position.
     */
    @Override
    public void switchTab(int position) {
        // Method to handle tab switch
    }

    /**
     * @brief Method to update view pager.
     */
    @Override
    public void updateViewPager() {
        // Method to handle updateViewPager
    }

    /**
     * @brief Method to notify media initialize.
     * @param status : Media initialise status.
     */
    @Override
    public void onMediaInitialize(boolean status) {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify band change.
     * @param sourceStateInfo : object of SourceStateInfo class.
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onWaveBandChanged : mIsCurrentFrag : " + mIsCurrentFrag);
        StationInfo stationInfo = mRadioWidgetNowPlayPresenter.getCurrentStationInfo();
        if (stationInfo != null && mIsCurrentFrag) {
            setPlayingStationIndex(stationInfo);
        }
        if ((mScreenDensityEpf || mScreenDensityTpoL) && isAllViewsInitialized()) {
            if (!mRadioWidgetNowPlayPresenter.getPresetButtonPressStatus()
                    && !mRadioWidgetNowPlayPresenter.getHardKeyPressStatus()) {
                mRadioWidgetNowPlayPresenter.setHighlightedIndex(RadioConstants.INVALID_VALUE);
            }
            getPresetList();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
         // Add code to handle sxmScreenNavigationEvent
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : Object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        mTouchView = view;
        mRadioWidgetNowPlayPresenter.setHardKeyPressStatus(false);
        if (view.getId() == R.id.relative_layout_radio_widget_station_next_icon
                || view.getId() == R.id.relative_layout_radio_widget_previous_icon) {
            if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                mRadioWidgetNowPlayPresenter.showKeySenseEntertainmentMutePopup();
            } else {
                mRadioWidgetNowPlayPresenter.requestRadioMuteState();
                mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_CLICK_IS_LONG_CLICK_PRESSED,
                        mIsLongClickPressed);
                if (!mIsLongClickPressed || mRadioWidgetNowPlayPresenter.getFastSeekProgress()) {
                    onActionCancel(view);
                } else {
                    mRadioWidgetNowPlayPresenter.setFastSeekScrollStatus(false);
                    mRadioWidgetNowPlayPresenter.setFastSeekProgress(false);
                    mIsNextLongClicked = false;
                    mIsPrevLongClicked = false;
                    mIsLongClickFastSeek = false;
                }
            }
        } else if (view.getId() == R.id.button_widget_preset || view.getId() == R.id.relative_layout_all_preset) {
            // For 8.4" Button is used for all preset and 10.1" Relative layout with a textview is used for all preset
            if (mRadioWidgetNowPlayPresenter.getSeekProgress()) {
                mRadioWidgetNowPlayPresenter.cancelSeek();
                mRadioWidgetNowPlayPresenter.setSeekProgress(false);
                view.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            }
            Intent intent = new Intent(getContext(), WidgetPopupPresetContainerActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        } else if (view.getId() == R.id.relative_layout_widget_source_selection_icon
                || view.getId() == R.id.linear_layout_widget_source_selection) {
            TraceLog.log(Log.INFO, TAG, "Switching to source page");
            ((WidgetNowPlayFragment) getParentFragment()).switchToSourceFragment();
        } else if (view.getId() == R.id.relative_layout_show_hide_preset) {
            if (isAllViewsInitialized()) {
                showHidePreset(!mShowHide);
            }
        } else if (view.getId() == R.id.relative_layout_first_preset) {
            onPresetItemClick(MediaConstants.INDEX_ZERO);
        } else if (view.getId() == R.id.relative_layout_second_preset) {
            onPresetItemClick(MediaConstants.INDEX_ONE);
        } else if (view.getId() == R.id.relative_layout_third_preset) {
            onPresetItemClick(MediaConstants.INDEX_TWO);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE_NOT_CLICK_HANDLED);
        }
        mIsLongClickPressed = false;
        TraceLog.exitLog();
    }


    /**
     * @brief Setting touch listeners of the class.
     * @param view  : object of View.
     * @param event : touch event of an item.
     */
    private void onItemTouchAction(View view, MotionEvent event) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_ITEM_TOUCH_ACTION, event.getAction());
        TraceLog.log(Log.INFO, MediaConstants.TAG, "Radio Widget onItemTouchAction "
                + event.getAction());
        final Runnable mAction = () -> onPresetItemLongClick(mTouchedPresetPosition);
        int viewId = view.getId();
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                if (viewId == R.id.relative_layout_first_preset) {
                    mTouchedPresetPosition = MediaConstants.INDEX_ONE;
                } else if (viewId == R.id.relative_layout_second_preset) {
                    mTouchedPresetPosition = MediaConstants.INDEX_TWO;
                } else if (viewId == R.id.relative_layout_third_preset) {
                    mTouchedPresetPosition = MediaConstants.INDEX_THREE;
                } else {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid index");
                }
                if (viewId == R.id.relative_layout_first_preset
                        || viewId == R.id.relative_layout_second_preset
                        || viewId == R.id.relative_layout_third_preset) {
                    mHandlerInstance.postDelayed(mAction, MediaConstants.PRESET_HOLD_TO_SAVE_HANDLER_DELAY);
                }
                break;

            case MotionEvent.ACTION_CANCEL:
                cancelFastSeekHold(view);
                mIsViewMove = false;
                mHandlerInstance.removeCallbacksAndMessages(null);
                break;

            case MotionEvent.ACTION_UP:
                mIsViewMove = false;
                mHandlerInstance.removeCallbacksAndMessages(null);
                break;

            default:
                TraceLog.log(Log.INFO, TAG, "Radio now play widget touch event is not handled");
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to cancel the fast seek hold while move away from widget
     */
    private void cancelFastSeekHold(View view) {
        TraceLog.entryLog();
        if (!mIsViewMove && mIsLongClickFastSeek && mRadioWidgetNowPlayPresenter.getFastSeekProgress()) {
            mIsLongClickFastSeek = false;
            view.setLongClickable(false);
            killTimer();
            mIsViewMove = true;
            int viewId = view.getId();
            if (viewId == R.id
                    .relative_layout_radio_widget_previous_icon) { // Called when the previous touch is released
                onPrevActionCanceled();
            } else if (viewId == R.id
                    .relative_layout_radio_widget_station_next_icon) { // Called when the next touch is released
                onNextActionCanceled();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE_NOT_HANDLED);
            }
            mRadioWidgetNowPlayPresenter.setCancelSeek(false);
            mRadioWidgetNowPlayPresenter.setFastSeekScrollStatus(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : Object of View.
     * @return Boolean true or false.
     */
    @Override
    public boolean onLongClick(View view) {
        TraceLog.entryLog();
        mTouchView = view;
        mIsLongClickPressed = true;
        if (view.getId() == R.id.relative_layout_radio_widget_station_next_icon
                || view.getId() == R.id.relative_layout_radio_widget_previous_icon) {
            if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                mRadioWidgetNowPlayPresenter.showKeySenseEntertainmentMutePopup();
            } else {
                mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_LONG_CLICK);
                if (mRadioWidgetNowPlayPresenter.getActiveButtonAction()
                        == RadioConstants.ActiveButtonAction.SWC_FAST_SEEK) {
                    mRadioWidgetNowPlayPresenter.stopTuneScan();
                } else if (mRadioWidgetNowPlayPresenter.getActiveButtonAction()
                        == RadioConstants.ActiveButtonAction.SWC_SEEK) {
                    mRadioWidgetNowPlayPresenter.cancelSeek();
                } else {
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "No active button action");
                }
                mRadioWidgetNowPlayPresenter.requestRadioMuteState();
                startTimer(view);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE_NOT_CLICK_HANDLED);
        }
        TraceLog.exitLog();
        return false;
    }

    /**
     * @brief This method is called when the touch is released.
     * @param view : Object of the view.
     */
    private void onActionCancel(View view) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_ACTION_CANCEL);
        if (mRadioWidgetNowPlayPresenter.getSeekProgress()) {
            mRadioWidgetNowPlayPresenter.cancelSeek();
        } else if (mRadioWidgetNowPlayPresenter.getFastSeekProgress() && !mIsLongClickFastSeek) {
            mRadioWidgetNowPlayPresenter.cancelTuneScan();
        } else {
            if (!mRadioWidgetNowPlayPresenter.getCancelSeek()
                    || mRadioWidgetNowPlayPresenter.getFastSeekProgress()) {
                int viewId = view.getId();
                mIsLongClickFastSeek = false;
                if (viewId == R.id
                        .relative_layout_radio_widget_previous_icon) { // Called when the previous touch is released
                    onPrevActionCanceled();
                } else if (viewId == R.id
                        .relative_layout_radio_widget_station_next_icon) { // Called when the next touch is released
                    onNextActionCanceled();
                } else {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE_NOT_HANDLED);
                }
                killTimer();
                mRadioWidgetNowPlayPresenter.setFastSeekScrollStatus(false);
                mRadioWidgetNowPlayPresenter.setFastSeekProgress(false);
            }
            mRadioWidgetNowPlayPresenter.setCancelSeek(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when the next touch is released.
     */
    private void onNextActionCanceled() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_NXT_ACT_CANCELED_IS_PREV_LONG_CLICKED,
            mIsNextLongClicked);
        if (mIsPrevLongClicked) {
            mIsPrevLongClicked = false;
            mRadioWidgetNowPlayPresenter.cancelTuneScan();
        } else {
            mIsNextLongClicked = false;
            mRadioWidgetNowPlayPresenter.setSeekProgress(true);
            mRadioWidgetNowPlayPresenter.setLowestIndexPreset(true);
            mRadioWidgetNowPlayPresenter.setCancelSeek(false);
            mRadioWidgetNowPlayPresenter.setHighlightedIndex(MediaConstants.INVALID_POSITION);
            TraceLog.log(Log.INFO, TAG, "onNextActionCanceled : position"
                    + (MediaConstants.INVALID_POSITION));
            mRadioWidgetNowPlayPresenter.setFastSeekProgress(false);
            mRadioWidgetNowPlayPresenter.seek(RadioConstants.Direction.DIRECTION_UP,
                    RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when the previous touch is released.
     */
    private void onPrevActionCanceled() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_PREV_ACT_CANCELED_IS_NXT_LONG_CLICKED,
            mIsNextLongClicked);
        if (mIsNextLongClicked) {
            mIsNextLongClicked = false;
            mRadioWidgetNowPlayPresenter.cancelTuneScan();
        } else {
            mIsPrevLongClicked = false;
            mRadioWidgetNowPlayPresenter.setSeekProgress(true);
            mRadioWidgetNowPlayPresenter.setLowestIndexPreset(true);
            mRadioWidgetNowPlayPresenter.setCancelSeek(false);
            mRadioWidgetNowPlayPresenter.setFastSeekProgress(false);
            mRadioWidgetNowPlayPresenter.setHighlightedIndex(MediaConstants.INVALID_POSITION);
            mRadioWidgetNowPlayPresenter.seek(RadioConstants.Direction.DIRECTION_DOWN,
                    RadioConstants.SeekMode.SEEK_MODE_NORMAL);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to start timer while the user long press on the seek button.
     * @param view : Object of the view.
     */
    private void startTimer(View view) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_START_TIMER);
        if (mRadioWidgetNowPlayPresenter.getSeekProgress()) {
            mRadioWidgetNowPlayPresenter.cancelSeek();
        } else if (mRadioWidgetNowPlayPresenter.getFastSeekProgress()) {
            mRadioWidgetNowPlayPresenter.cancelTuneScan();
        } else {
            // Called when request for radio fast seek
            onRadioFastSeekPressed(view);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when request for radio fast seek.
     * @param view : Object of the view.
     */
    private void onRadioFastSeekPressed(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_RADIO_FASTSEEK_PRESSED);
        mIsLongClickFastSeek = true;
        if (viewId == R.id.relative_layout_radio_widget_previous_icon) {
            mIsPrevLongClicked = true;
            mRadioWidgetNowPlayPresenter.setFastSeekScrollStatus(true);
            mRadioWidgetNowPlayPresenter.setCancelSeek(false);
            mRadioWidgetNowPlayPresenter.tuneScan(RadioConstants.Direction.DIRECTION_DOWN,
                    RadioConstants.SeekMode.SEEK_MODE_NORMAL, false);
            mRadioWidgetNowPlayPresenter.setFastSeekProgress(true);
        } else if (viewId == R.id.relative_layout_radio_widget_station_next_icon) {
            mIsNextLongClicked = true;
            mRadioWidgetNowPlayPresenter.setFastSeekScrollStatus(true);
            mRadioWidgetNowPlayPresenter.setCancelSeek(false);
            mRadioWidgetNowPlayPresenter.tuneScan(RadioConstants.Direction.DIRECTION_UP,
                    RadioConstants.SeekMode.SEEK_MODE_NORMAL, false);
            mRadioWidgetNowPlayPresenter.setFastSeekProgress(true);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, ERROR_MESSAGE_NOT_CLICK_HANDLED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to stop the timer when user releases long press or
     *        after passing through the entire band two times
     */
    private void killTimer() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_KILL_TIMER);
        mIsLongClickFastSeek = false;
        mIsPrevLongClicked = false;
        mIsNextLongClicked = false;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if current playing station is in station preset list and
     *        set highlighted index to that position.
     * @param stationInfo : Object of stationInfo class.
     */
    private void setPlayingStationIndex(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (mRadioWidgetNowPlayPresenter != null) {
            boolean presetHardKeyPressStatus = mRadioWidgetNowPlayPresenter.getHardKeyPressStatus();
            mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_PRESET_BUTTON_STATUS,
                mRadioWidgetNowPlayPresenter.getPresetButtonPressStatus());
            mLogUtility.info(DabHmiLogIds.RADIO_WIDGET_PRESET_LOWEST_INDEX,
                    mRadioWidgetNowPlayPresenter.getLowestIndexPreset());
            mLogUtility.info(DabHmiLogIds.RADIO_WIDGET_PRESET_GET_HIGHLIGHT_INDEX,
                    mRadioWidgetNowPlayPresenter.getHighLightedIndex());
            mLogUtility.info(DabHmiLogIds.RADIO_WIDGET_PRESET_SOURCE_TYPE,
                    mRadioWidgetNowPlayPresenter.getNextSourceType());
            mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_PRESET_BUTTON_STATUS,
                    presetHardKeyPressStatus);
            if ((mRadioWidgetNowPlayPresenter.getLowestIndexPreset()
                    || mRadioWidgetNowPlayPresenter.getHighLightedIndex() == RadioConstants.INVALID_VALUE)
                    && mRadioWidgetNowPlayPresenter.getNextSourceType() != Constants.SourceType.SIRIUS_XM) {
                if (stationInfo != null) {
                    float currentStationFrequency = (float) stationInfo.getFrequency();
                    List<PresetInfo> presetInfoList = mRadioWidgetNowPlayPresenter.getPresetListFromHmiData();
                    if (presetInfoList != null && !presetHardKeyPressStatus) {
                        PresetInfo presetInfo = presetInfoList.stream()
                                .filter(item -> currentStationFrequency == item.getFrequency())
                                .findFirst().orElse(null);
                        if (presetInfo != null) {
                            int index = presetInfo.getPresetIndex() - 1;
                            mLogUtility.info(DabHmiLogIds.RADIO_WIDGET_PRESET_HIGHLIGHT_INDEX, index);
                            TraceLog.log(Log.INFO, TAG, "presetHighlightIndex : " + index);
                            mRadioWidgetNowPlayPresenter.setHighlightedIndex(index);
                        } else {
                            TraceLog.log(Log.INFO, TAG, "presetHighlightIndex : "
                                    + MediaConstants.INVALID_POSITION);
                            mLogUtility.info(DabHmiLogIds.RADIO_WIDGET_PRESET_INFO_NULL);
                            mRadioWidgetNowPlayPresenter.setHighlightedIndex(MediaConstants.INVALID_POSITION);
                        }
                    } else {
                        mLogUtility.info(DabHmiLogIds.RADIO_WIDGET_PRESET_LIST_NULL);
                    }
                } else {
                    mLogUtility.info(DabHmiLogIds.RADIO_WIDGET_PRESET_STATION_NULL);
                }
                mRadioWidgetNowPlayPresenter.setLowestIndexPreset(false);
            } else {
                mLogUtility.info(DabHmiLogIds.RADIO_WIDGET_PRESET_HIGHLIGHT_FAILED);
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "mRadioPlaybackControlPresenter");
            }
            mPreviousIndex = mRadioWidgetNowPlayPresenter.getHighLightedIndex();
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "mRadioWidgetNowPlayPresenter is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : Seek status success or cancelled.
     * @param  stationInfo : Object of StationInfo.
     */
    @Override
    public void onSeekComplete(int result, StationInfo stationInfo) {
        if (isAllViewsInitialized()) {
            mNextButtonLayout.setEnabled(true);
            mPrevButtonLayout.setEnabled(true);
            mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_SEEK_COMPLETE_RESULT,
                    result);
            mRadioWidgetNowPlayPresenter.setCancelSeek(false);
            if (result == RadioConstants.SeekResult.SEEK_RESULT_STOP) {
                mRadioWidgetNowPlayPresenter.setSeekProgress(false);
            } else if (result == RadioConstants.SeekResult.SEEK_RESULT_CANCEL) {
                loadStationInfo(stationInfo);
                mRadioWidgetNowPlayPresenter.setSeekProgress(false);
                mRadioWidgetNowPlayPresenter.setLowestIndexPreset(false);
                mRadioWidgetNowPlayPresenter.setCancelSeek(false);
                boolean isTouchFastSeek = (mRadioWidgetNowPlayPresenter.getActiveButtonAction()
                        == RadioConstants.ActiveButtonAction.TOUCH_FAST_SEEK);
                mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_SEEK_COMPLETE_TOUCH_FAST_SEEK, isTouchFastSeek);
                TraceLog.log(Log.INFO, MediaConstants.TAG, "widget onSeekComplete isTouchFastSeek "
                        + isTouchFastSeek);
                if (mIsLongClickFastSeek && !isTouchFastSeek) {
                    mIsLongClickFastSeek = false;
                    mIsPrevLongClicked = false;
                    mIsNextLongClicked = false;
                    startTimer(mTouchView);
                }
                mLogUtility.info(DabHmiLogIds.RADIO_WIDGET_SEEK_CANCEL_PRESET_PRESS_STATUS,
                        "Preset_button_press_status" + mRadioWidgetNowPlayPresenter.getPresetButtonPressStatus()
                                + "mIsPresetTuned :"
                        + mIsPresetTuned);
                if (mRadioWidgetNowPlayPresenter.getPresetButtonPressStatus()
                        && mTouchedPresetPosition != RadioConstants.INVALID_VALUE) {
                    TraceLog.log(Log.INFO, TAG, "Preset_button_press_status"
                            + mRadioWidgetNowPlayPresenter.getPresetButtonPressStatus() + "mIsPresetTuned :"
                            + mIsPresetTuned);
                    if (mIsPresetTuned) {
                        itemShortPress(mTouchedPresetPosition);
                    }
                }
            } else if (result == RadioConstants.SeekResult.SEEK_RESULT_SUCCESS) {
                TraceLog.log(Log.INFO, TAG, "seek success");
                mRadioWidgetNowPlayPresenter.setSeekProgress(false);
                setPlayingStationIndex(stationInfo);
                if (mScreenDensityEpf || mScreenDensityTpoL) {
                    getPresetList();
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Current status of the seek" + result);
            }
        }
    }

    /**
     * @brief Event to notify mixed preset tuning completed.
     * @param stationInfo : Object of StationInfo class.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onTuneComplete mOnResume : " + mOnResume);
        TraceLog.log(Log.INFO, TAG, "onTuneComplete lowest : "
                + mRadioWidgetNowPlayPresenter.getLowestIndexPreset());
        if (mRadioWidgetNowPlayPresenter.getLowestIndexPreset() && mOnResume) {
            setPlayingStationIndex(stationInfo);
        }
        if ((mScreenDensityEpf || mScreenDensityTpoL) && isAllViewsInitialized()) {
            if (mRadioWidgetNowPlayPresenter != null) {
                boolean pressButtonStatus = mRadioWidgetNowPlayPresenter.getPresetButtonPressStatus();
                mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_ON_TUNE_COMPLETE,
                        pressButtonStatus);
                if (pressButtonStatus) {
                    mRadioWidgetNowPlayPresenter.setPresetButtonPressStatus(false);
                }
                setPresetHighLight(mRadioWidgetNowPlayPresenter.getHighLightedIndex());
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide presets
     * @param visibility : boolean of preset visibility status
     */
    private void showHidePreset(boolean visibility) {
        TraceLog.entryLog();
        if (visibility) {
            mRadioWidgetStationPreset.setVisibility(View.VISIBLE);
            mPresetShow.setText(MediaUtils.getStringFromResource(mContext,
                    hmi.common.resources.R.string.media_textview_fav_bar_hide_text));
            mShowHidePreset.setImageDrawable(MediaUtils.getImageResource(
                    mContext, hmi.common.resources.R.drawable.ic_arrow_down_24));
            mShowHide = visibility;
            getPresetList();
        } else {
            mRadioWidgetStationPreset.setVisibility(View.INVISIBLE);
            mPresetShow.setText(MediaUtils.getStringFromResource(mContext,
                    hmi.common.resources.R.string.media_textview_fav_bar_show_text));
            mShowHidePreset.setImageDrawable(MediaUtils.getImageResource(
                    mContext, hmi.common.resources.R.drawable.ic_arrow_up_24));
            mShowHide = visibility;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get and set values for preset list.
     */
    private void getPresetList() {
        TraceLog.entryLog();
        if (mRadioWidgetNowPlayPresenter != null) {
            int initialSize = mRadioWidgetNowPlayPresenter.getVisibleItemCount(mContext);
            TraceLog.log(Log.INFO, TAG, "VisibleItemCount " + initialSize);
            mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_GET_PRESET_LIST_VISIBLE_ITEMS_COUNT,
                    initialSize);
            mPresetList = mRadioWidgetNowPlayPresenter.getPresetListVisibleItems(initialSize);
            if (mPresetList != null) {
                TraceLog.log(Log.INFO, TAG, "PresetListVisibleItems " + mPresetList.size());
                mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_GET_PRESET_LIST_SIZE,
                        mPresetList.size());
                int[] indexId = new int[]{R.id.text_view_first_index, R.id
                        .text_view_second_index, R.id.text_view_third_index};
                int[] channelId = new int[]{R.id.text_view_channel_first_index, R.id
                        .text_view_channel_second_index,
                    R.id.text_view_channel_third_index};
                int[] bandId = new int[]{R.id.text_view_band_name_first, R.id
                        .text_view_band_name_second, R.id.text_view_band_name_third};
                int[] logoId = new int[]{R.id.image_view_first_index, R.id
                        .image_view_second_index, R.id.image_view_third_index};
                int[] bgId = new int[]{R.id.relative_layout_first_preset, R.id
                        .relative_layout_second_preset, R.id.relative_layout_third_preset};

                TextView index;
                TextView channel;
                TextView band;
                ImageView logo;
                RelativeLayout background;
                for (int i = MediaConstants.INDEX_ZERO; i < MediaConstants.INDEX_THREE; i++) {
                    if (getView() != null) {
                        index = getView().findViewById(indexId[i]);
                        channel = getView().findViewById(channelId[i]);
                        band = getView().findViewById(bandId[i]);
                        logo = getView().findViewById(logoId[i]);
                        background = getView().findViewById(bgId[i]);
                        setPreset(i, index, channel, band, logo, background);
                    } else {
                        mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "getView is null ");
                        TraceLog.log(Log.INFO, TAG, "getView is null");
                    }
                }
                setPresetHighLight(mRadioWidgetNowPlayPresenter.getHighLightedIndex());

            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "Preset list is null in getPresetList");
                TraceLog.log(Log.INFO, TAG, "Preset list is null in getPresetList");
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mRadioWidgetNowPlayPresenter is null in getPresetList");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the values to the widget presets.
     * @param position : int position of the preset.
     * @param index : indexing text view.
     * @param channel : channel name text vew.
     * @param frequency : frequency text view.
     * @param background : Background of the item.
     */
    private void setPreset(int position, TextView index, TextView channel, TextView frequency, ImageView logo,
                           RelativeLayout background) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "On setPreset");
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_SET_PRESET);
        logo.setVisibility(View.GONE);
        frequency.setVisibility(View.VISIBLE);
        background.setBackground(ContextCompat.getDrawable(mContext,
                hmi.common.resources.R.drawable.widget_preset_bt_bg));
        index.setTextColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_widget_preset_bt_fg_text_color_1));
        logo.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
        channel.setTextColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_widget_preset_bt_fg_text_color_1));
        frequency.setTextColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_widget_preset_bt_fg_text_color_1));
        frequency.setMaxLines(MediaConstants.CONST_ONE);
        if (mPresetList != null && !mPresetList.isEmpty()) {
            PresetInfo presetInfo = mPresetList.get(position);
            if (presetInfo.getSourceType() == SiriusxmConstants.PRESET_SOURCE_RADIO) {
                String presetFrequency = "";
                if (presetInfo.getBand() == Constants.SourceType.RADIO_FM) {
                    if ((mMarketArea == RadioConstants.Region.REGION_VENDOR_EUROPE
                            || mMarketArea == RadioConstants.Region.REGION_VENDOR_AUSTRALIA)
                            && presetInfo.getStationName() != null
                            && !presetInfo.getStationName().isEmpty()) {
                        presetFrequency = String.valueOf(presetInfo.getStationName());
                    } else {
                        presetFrequency = String.valueOf(RadioUtils.getFreqForPresetInfo(
                                presetInfo));
                    }
                } else if (presetInfo.getBand() == Constants.SourceType.RADIO_AM) {
                    presetFrequency = String.valueOf(presetInfo.getFrequency());
                } else {
                    TraceLog.log(Log.INFO, TAG, "Band not AM/FM");
                }
                TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG,
                        "Preset frequency : " + presetFrequency);
                mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_ADAPTER_PRESET_FREQ, presetFrequency);
                int band = presetInfo.getBand();
                String bandName = "";
                if (band == Constants.SourceType.RADIO_AM) {
                    bandName = BAND_AM;
                } else if (band == Constants.SourceType.RADIO_FM) {
                    bandName = BAND_FM;
                } else if (band == Constants.SourceType.DAB) {
                    bandName = DAB;
                    if (RadioUtils.isShortLabelSupportedRegion(RadioUtils.getCountryCode())) {
                        presetFrequency = String.valueOf(RadioUtils.getFreqForPresetInfo(presetInfo));
                    } else if (presetInfo.getStationShortName() != null && !mPresetList.get(position)
                            .getStationShortName().isEmpty()) {
                        presetFrequency = presetInfo.getStationShortName();
                        TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "Short label : " + presetFrequency);
                        mLogUtility.info(DabHmiLogIds.DAB_STATION_NAME_SHORT_LABEL, presetFrequency);
                    } else {
                        TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "Short label not available");
                    }
                } else if (band == INVALID_RADIO_BAND) {
                    frequency.setTextColor(MediaUtils.getColorResource(mContext,
                            hmi.common.resources.R.color.color_widget_preset_bt_disabled_fg_text_color_1));
                    presetFrequency = MediaUtils.getStringFromResource(mContext,
                            hmi.common.resources.R.string.radio_empty_mixed_preset_text);
                    bandName = MediaConstants.EMPTY_STRING;
                    frequency.setMaxLines(MediaConstants.CONST_TWO);
                } else {
                    TraceLog.log(Log.INFO, TAG, "In Else case");
                }
                index.setVisibility(View.VISIBLE);
                channel.setVisibility(View.VISIBLE);
                position = position + RadioConstants.CONST_ONE;
                index.setText(String.format(Locale.ENGLISH, "%d" + MediaConstants.CHAR_DOT, position));
                channel.setText(bandName);
                frequency.setText(presetFrequency);
                TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG,
                        "Preset frequency : " + presetFrequency
                                + "Band Name" + bandName + "Index" + position);
            } else if (mPresetList.get(position).getSourceType() == SiriusxmConstants.PRESET_SOURCE_SIRIUS) {
                // inflate siriusxm contents
                background.setSoundEffectsEnabled(false);
                index.setVisibility(View.VISIBLE);
                channel.setVisibility(View.VISIBLE);
                channel.setText(MediaConstants.EMPTY_STRING);
                frequency.setText(MediaConstants.EMPTY_STRING);
                ChannelContent channelContent = presetInfo.getChannelContent();
                if (channelContent != null) {
                    if (channelContent.getContentType() == SiriusxmConstants.ChannelType.LIVE || channelContent
                            .getContentType() == SiriusxmConstants.ChannelType.SPORTS) {
                        Uri imageUri = null;
                        if (channelContent.getChannelLogo() != null) {
                            imageUri = Uri.parse(channelContent.getChannelLogo());
                        }
                        logo.setVisibility(View.GONE);
                        frequency.setVisibility(View.GONE);
                        if (imageUri != null) {
                            logo.setImageURI(null);
                            logo.setImageURI(imageUri);
                            if (logo.getDrawable() == null) {
                                frequency.setVisibility(View.VISIBLE);
                                frequency.setText(channelContent.getChannelName());
                            } else {
                                logo.setVisibility(View.VISIBLE);
                            }
                        } else {
                            frequency.setVisibility(View.VISIBLE);
                            frequency.setText(channelContent.getChannelName());
                        }
                    }
                    if (channelContent.isMature() || !SiriusxmUtils.handleTeamAndChannelAvailability(presetInfo)) {
                        background.setBackground(ContextCompat.getDrawable(mContext,
                                hmi.common.resources.R.drawable.widget_preset_bt_bg_disabled));
                        index.setTextColor(MediaUtils.getColorResource(mContext,
                                hmi.common.resources.R.color.color_widget_preset_bt_disabled_fg_text_color_1));
                        logo.setAlpha(SiriusXmConstants.SIRIUSXM_CONTEXTUAL_LOW_ALPHA);
                        channel.setTextColor(MediaUtils.getColorResource(mContext,
                                hmi.common.resources.R.color.color_widget_preset_bt_disabled_fg_text_color_1));
                        frequency.setTextColor(MediaUtils.getColorResource(mContext,
                                hmi.common.resources.R.color.color_widget_preset_bt_disabled_fg_text_color_1));
                    } else {
                        background.setBackground(ContextCompat.getDrawable(mContext,
                                hmi.common.resources.R.drawable.widget_preset_bt_bg));
                        index.setTextColor(MediaUtils.getColorResource(mContext,
                                hmi.common.resources.R.color.color_widget_preset_bt_fg_text_color_1));
                        logo.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
                        channel.setTextColor(MediaUtils.getColorResource(mContext,
                                hmi.common.resources.R.color.color_widget_preset_bt_fg_text_color_1));
                        frequency.setTextColor(MediaUtils.getColorResource(mContext,
                                hmi.common.resources.R.color.color_widget_preset_bt_fg_text_color_1));
                    }
                    position = position + RadioConstants.CONST_ONE;
                    index.setText(String.valueOf(position));
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "channelContent");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "On setPreset empty preset");
                mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_SET_PRESET_EMPTY_PRESET);
                frequency.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_widget_preset_bt_disabled_fg_text_color_1));
                index.setVisibility(View.VISIBLE);
                channel.setVisibility(View.VISIBLE);
                position = position + RadioConstants.CONST_ONE;
                index.setText(String.format(Locale.ENGLISH, "%d", position));
                frequency.setText(MediaUtils.getStringFromResource(mContext,
                        hmi.common.resources.R.string.radio_empty_mixed_preset_text));
                channel.setText(MediaConstants.EMPTY_STRING);
                frequency.setMaxLines(MediaConstants.CONST_TWO);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method for tune preset item click event.
     * @param position :  Position of the list.
     */
    public void onPresetItemClick(int position) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onPresetItemClick");
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_ON_PRESET_ITEM_CLICKED, position);
        if (!mPresetList.isEmpty() && mPresetList.get(position).getBand() != INVALID_RADIO_BAND) {
            mRadioWidgetNowPlayPresenter.setPresetButtonPressStatus(true);
            mTouchedPresetPosition = position;
            mIsPresetTuned = MediaConstants.CONST_TRUE;
            if (mRadioWidgetNowPlayPresenter.getSeekProgress()) {
                mRadioWidgetNowPlayPresenter.cancelSeek();
            } else if (mRadioWidgetNowPlayPresenter.getFastSeekProgress()) {
                mRadioWidgetNowPlayPresenter.cancelTuneScan();
            } else {
                if (isAllViewsInitialized()) {
                    itemShortPress(position);
                }
            }
        } else {
            playInvalidTone();
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "Preset is empty or size is greater than the position");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Meethod for store preset item long click.
     * @param position : int position of the preset.
     */
    public void onPresetItemLongClick(int position) {
        TraceLog.entryLog();
        mRadioWidgetNowPlayPresenter.setHardKeyPressStatus(false);
        mRadioWidgetNowPlayPresenter.setPresetButtonPressStatus(true);
        if (mRadioWidgetNowPlayPresenter.getSeekProgress()) {
            mRadioWidgetNowPlayPresenter.stopSeek();
        } else if (mRadioWidgetNowPlayPresenter.getFastSeekProgress()) {
            mRadioWidgetNowPlayPresenter.stopTuneScan();
        } else {
            itemLongPress(position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle short press of preset button.
     * @param position : Preset position where station should be stored.
     */
    public void itemShortPress(int position) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_SHORT_PRESS_POS, position);
        int callState = mRadioWidgetNowPlayPresenter.getPhoneCallActiveState();
        TraceLog.log(Log.INFO, TAG, "call state : " + callState);
        if (callState == RadioConstants.CallState.NOT_ACTIVE_STATE) {
            mRadioWidgetNowPlayPresenter.requestRadioMuteState();
            if (mPresetList.size() > MediaConstants.CONST_ZERO) {
                if (mPresetList.get(position).getSourceType() == SiriusxmConstants.PRESET_SOURCE_SIRIUS) {
                    ChannelContent channelContent = mPresetList.get(position).getChannelContent();
                    if (channelContent != null) {
                        if (mPresetList.get(position).getChannelContent().isMature()) {
                            showExplicitPopUp();
                            mRadioWidgetNowPlayPresenter.setHighlightedIndex(mPreviousIndex);
                            playInvalidTone();
                        } else if (channelContent.getContentType() == SiriusxmConstants.ChannelType.SPORTS
                                && !channelContent.getChannelAvailability()) {
                            playInvalidTone();
                            ServiceInterfaceManager.getInstance().getMediaHmiData()
                                    .setSxmAllPresetActive(false);
                            ServiceInterfaceManager.getInstance().getMediaHmiData()
                                    .setApplicationType(MediaConstants.ApplicationType.MEDIA_WIDGET);
                            tunePreset(position, true);
                        } else if (channelContent.getContentType() == SiriusxmConstants.ChannelType.LIVE
                                && !channelContent.getChannelAvailability()) {
                            playInvalidTone();
                        } else {
                            if (mAudioManager != null) {
                                mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                            }
                            int status = tunePreset(position, false);
                            if (status == SiriusxmConstants.TunerResult.RESULT_SUCCESS) {
                                mRadioWidgetNowPlayPresenter.setLowestIndexPreset(false);
                                mRadioWidgetNowPlayPresenter.setSeekProgress(false);
                                mRadioWidgetNowPlayPresenter.setTouchedPresetItemPosition(position);
                                mRadioWidgetNowPlayPresenter.setHighlightedIndex(position);
                                mRadioWidgetNowPlayPresenter.setPresetButtonPressStatus(true);
                                setPresetHighLight(position);
                            } else {
                                TraceLog.log(Log.INFO, TAG, "tunePresetWithKey failed");
                            }
                        }
                    }
                } else {
                    if (mPresetList.get(position) != null) {
                        int presetSelected = mPresetList.get(position).getPresetIndex();
                        mRadioWidgetNowPlayPresenter.setHighlightedIndex(presetSelected - MediaConstants.CONST_ONE);
                        mRadioWidgetNowPlayPresenter.setLowestIndexPreset(false);
                        mRadioWidgetNowPlayPresenter.setSeekProgress(false);
                        mRadioWidgetNowPlayPresenter.setTouchedPresetItemPosition(position);
                        mRadioWidgetNowPlayPresenter.setPresetButtonPressStatus(true);
                        mRadioWidgetNowPlayPresenter.setHighlightedIndex(position);
                        StationIdInfo stationIdInfo = mPresetList.get(position).getId();
                        int tuneStatus = mRadioWidgetNowPlayPresenter.tunePreset(mPresetList.get(position)
                                .getPresetIndex(), stationIdInfo);
                        setPresetHighLight(position);
                        if (mAudioManager != null) {
                            mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                        }
                        TraceLog.log(Log.INFO, TAG, "setPresetHighLight :itemShortPress()"
                                + position + " tuneStatus: " + tuneStatus);
                        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_TUNED_PRESET_INDEX, tuneStatus);
                        killTimer();
                    } else {
                        mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "no station in preset  : ");
                    }
                }
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "unknown call state : " + callState);
        }
        mIsPresetTuned = MediaConstants.CONST_FALSE;
        TraceLog.exitLog();
    }

    /**
     * @brief Method for calling api tunePresetWithKey.
     * @param position : Preset index.
     * @param presetUnavailable : SXM preset is available or not.
     * @return status : Status of the api call.
     */
    private int tunePreset(int position, boolean presetUnavailable) {
        TraceLog.entryLog();
        int presetKey = mPresetList
                .get(position).getPresetKey();
        int status = mRadioWidgetNowPlayPresenter
                .tunePresetWithKey(presetKey, presetUnavailable);
        TraceLog.log(Log.INFO, TAG, "tunePresetWithKey " + presetKey
                + " Status: " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief This method is used to play invalid tone.
     */
    private void playInvalidTone() {
        if (mAudioManager != null) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Audio manager is null");
        }
    }

    /**
     * @brief Method to handle long press of preset button.
     * @param index : Preset index.
     * @return int : Store preset call status.
     */
    public int itemLongPress(int index) {
        TraceLog.entryLog();
        int storeStatus = RadioConstants.DEFAULT_VALUE;
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_LONG_PRESS_INDEX, index);
        mRadioWidgetNowPlayPresenter.requestRadioMuteState();
        int currentSource = mRadioWidgetNowPlayPresenter.getCurrentSourceState().getSourceType();
        if (currentSource == Constants.SourceType.RADIO_AM || currentSource == Constants
                .SourceType.RADIO_FM || currentSource == Constants.SourceType.DAB) {
            StationInfo stationInfo = mRadioWidgetNowPlayPresenter.getRadioStationInfo();
            if (stationInfo != null) {
                storeStatus = mRadioWidgetNowPlayPresenter.storeMixedPreset(index, stationInfo);
                mRadioWidgetNowPlayPresenter.setHighlightedIndex(index - MediaConstants.CONST_ONE);
                mRadioWidgetNowPlayPresenter.setTouchedPresetItemPosition(index - MediaConstants.CONST_ONE);
                mRadioWidgetNowPlayPresenter.setPresetButtonPressStatus(true);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "channelContent");
        }
        TraceLog.exitLog();
        return storeStatus;
    }


    /**
     * @brief This method is used to show blocked modal popup.
     */
    private void showExplicitPopUp() {
        SiriusxmHmiChannelData sxmChannelData = new SiriusxmHmiChannelData();
        if (!mRadioWidgetNowPlayPresenter.getBlockExplicitPopupStatus()) {
            Intent intent = new Intent(getContext(), SiriusxmWidgetPopupActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            intent.putExtra(MediaConstants.CHANNEL_CONTENT, sxmChannelData);
            intent.putExtra(SiriusXmConstants.POPUP_MODEL_BLOCK_EXPLICIT, true);
            startActivity(intent);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Explicit status is true");
        }
    }

    /**
     * @brief Method to show the widget container.
     */
    private void showRadioWidgetContainer() {
        if (mScreenDensityEpf || mScreenDensityTpoL) {
            mRadioWidgetContainer.setVisibility(View.VISIBLE);
        }
    }

    /**
     * @brief Method to set the high light to the presets.
     * @param position : int position of the preset.
     */
    private void setPresetHighLight(int position) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.RADIO_WIDGET_PRESET_POSITION, position);
        TraceLog.log(Log.INFO, TAG, "setPresetHighLight() position : " + position);
        int highlightIndex = MediaConstants.INVALID_POSITION;
        if (position != RadioConstants.INVALID_VALUE && mPresetList != null
                && position < mPresetList.size()) {
            highlightIndex = highlightIndex(position);
        } else if (position == MediaConstants.INVALID_POSITION) {
            for (int index = MediaConstants.CONST_ZERO; index <= MediaConstants.CONST_TWO; index++) {
                if (highlightIndex == RadioConstants.INVALID_VALUE) {
                    highlightIndex = highlightIndex(index);
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "setPresetHighLight() position greater than list size");
        }
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_PRESET_HIGHLIGHT_INDEX, highlightIndex);
        TraceLog.log(Log.INFO, TAG, "touch_preset_highlightIndex : " + highlightIndex);
        mFirstPreset.setBackground(MediaUtils.getImageResource(
                mContext, hmi.common.resources.R.drawable.widget_preset_bt_bg));
        mSecondPreset.setBackground(MediaUtils.getImageResource(
                mContext, hmi.common.resources.R.drawable.widget_preset_bt_bg));
        mThirdPreset.setBackground(MediaUtils.getImageResource(
                mContext, hmi.common.resources.R.drawable.widget_preset_bt_bg));
        position = highlightIndex;
        mFirstPreset.setPressed(false);
        mSecondPreset.setPressed(false);
        mThirdPreset.setPressed(false);
        if (position == MediaConstants.INDEX_ZERO) {
            mFirstPreset.setSelected(true);
            mSecondPreset.setSelected(false);
            mThirdPreset.setSelected(false);
        } else if (position == MediaConstants.INDEX_ONE) {
            mFirstPreset.setSelected(false);
            mSecondPreset.setSelected(true);
            mThirdPreset.setSelected(false);
        } else if (position == MediaConstants.INDEX_TWO) {
            mFirstPreset.setSelected(false);
            mSecondPreset.setSelected(false);
            mThirdPreset.setSelected(true);
        } else {
            mFirstPreset.setSelected(false);
            mSecondPreset.setSelected(false);
            mThirdPreset.setSelected(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to find current station preset index.
     * @param position : highlight index.
     * @return highlightIndex : current station preset index
     */
    private int highlightIndex(int position) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "touch_preset_position" + position);
        int highlightIndex = RadioConstants.INVALID_VALUE;
        if (!mPresetList.isEmpty()) {
            PresetInfo presetInfo = mPresetList.get(position);
            StationInfo stationInfo = mRadioWidgetNowPlayPresenter.getRadioStationInfo();
            if (presetInfo != null && stationInfo != null) {
                mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_HIGHLIGHT_PRESET_INFO, presetInfo.toString());
                mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_CURRENT_STATION_INFO, stationInfo.toString());
                if (stationInfo.getBandMode() == RadioConstants.Band.BAND_AM
                        && stationInfo.getFrequency() == presetInfo.getFrequency()) {
                    highlightIndex = position;
                } else if (stationInfo.getBandMode() == RadioConstants.Band.BAND_FM
                        && stationInfo.getId() != null && presetInfo.getId() != null
                        && (presetInfo.getId().getPhysicalid() == stationInfo.getId().getPhysicalid())
                        && presetInfo.getFrequency() == stationInfo.getFrequency()) {
                    highlightIndex = position;
                } else if (stationInfo.getBandMode() == RadioConstants.Band.BAND_DAB
                        && presetInfo.getId() != null && stationInfo.getId() != null
                        && stationInfo.getId().getPhysicalid() == presetInfo.getId().getPhysicalid()
                        && stationInfo.getId().getLogicalid() == presetInfo.getId().getLogicalid()) {
                    highlightIndex = position;
                } else {
                    mLogUtility.info(MediaHmiLogIds.DIFF_STATION_PLAYING);
                }
                if (highlightIndex != RadioConstants.INVALID_VALUE) {
                    mRadioWidgetNowPlayPresenter.setHighlightedIndex(highlightIndex);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "PresetInfo or StationInfo is null");
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "PresetInfo or StationInfo is null");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "PresetList is empty");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "PresetList is empty");
        }
        TraceLog.exitLog();
        return highlightIndex;
    }

    /**
     * @brief Method to get siriusxm game event.
     * @param presetInfo : The game event info.
     */
    @Override
    public void onNotifyPresetGameEventInfo(SiriusxmPresetInfo presetInfo) {
        TraceLog.entryLog();
        int frontActivityValue = ServiceInterfaceManager.getInstance().getMediaHmiServiceInterface()
                .getTopActivityName();
        TraceLog.log(Log.INFO, TAG, "TopActivity: " + frontActivityValue);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_GAME_MODAL, "TopActivity:onNotifyPresetGameEventInfo radio "
                + frontActivityValue);
        if (frontActivityValue == Constants.ScreenName.HOME && presetInfo != null) {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "HOME:: Widget");
            Intent intent = new Intent(getContext(), SiriusxmWidgetPopupActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            intent.putExtra(SiriusXmConstants.PRESET_INFO_CHANNEL_CONTENT, presetInfo.getChannelContent());
            intent.putExtra(SiriusXmConstants.POPUP_MODEL_GAME_SCHEDULED, true);
            startActivity(intent);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "presetInfo is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to check whether the frequency is valid or not.
     * @param  stationInfo : station information.
     * @return boolean : Indicates frequency valid or not.
     */

    private boolean isValidFrequency(StationInfo stationInfo) {
        TraceLog.entryLog();
        boolean isValidFreq = false;
        if ((mFmSettingInfo != null && mAmSettingInfo != null)) {
            mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_FRAGMENT_FREQ_RANGE,
                    new Integer[] {mFmSettingInfo.getLowerFrequency(),
                            mFmSettingInfo.getUpperFrequency(), mAmSettingInfo.getLowerFrequency(),
                            mAmSettingInfo.getUpperFrequency()});
        }
        if (stationInfo != null) {
            int freq = stationInfo.getFrequency();
            if (((stationInfo.getBandMode() == Constants.SourceType.RADIO_FM)
                    && mFmSettingInfo != null
                    && freq >= mFmSettingInfo.getLowerFrequency()
                    && freq <= mFmSettingInfo.getUpperFrequency())
                    || ((stationInfo.getBandMode() == Constants.SourceType.RADIO_AM)
                    && mAmSettingInfo != null
                    && freq >= mAmSettingInfo.getLowerFrequency()
                    && freq <= mAmSettingInfo.getUpperFrequency())) {
                isValidFreq = true;
            } else {
                mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_FRAGMENT_INVALID_BAND_OR_FREQ);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_WIDGET_FRAGMENT_IS_VALID_FREQ_NULL);
        }
        TraceLog.exitLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_FRAGMENT_IS_VALID_FREQ, isValidFreq);
        return isValidFreq;
    }

    /**
     * @brief  Method to set linked fm frequency while FM->DAB link.
     * @param  stationInfo : station information.
     */
    private void setLinkFrequency(StationInfo stationInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_DAB_LINK_STATUS, stationInfo.isDabLink());
        if (stationInfo.isDabLink()) {
            if (mRadioWidgetNowPlayPresenter.getLinkMetadataInfo() != null) {
                StationInfo linkStationInfo = mRadioWidgetNowPlayPresenter.getLinkMetadataInfo()
                        .getStationInfo();
                if (linkStationInfo != null) {
                    String secondLineFreq = String.valueOf(RadioUtils.getFreqForStationInfo(linkStationInfo));
                    if (mMarketArea == RadioConstants.Region.REGION_VENDOR_EUROPE) {
                        secondLineFreq = String.format(Locale.ENGLISH, MediaConstants.FM_FREQUENCY_DECIMAL_FORMATTER,
                                Double.valueOf(secondLineFreq));
                    }
                    if (mIsShowFrequency) {
                        TraceLog.log(Log.INFO, TAG, "FrequencyUnit " + mFrequencyUnit);
                        TraceLog.log(Log.INFO, TAG, "mFormatString in set " + mFormatString);
                        mFrequencyUnit = MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.radio_frequency_unit_mhz);
                        mStationFreq.setText(String.format(mFormatString,
                                secondLineFreq, mFrequencyUnit));
                        TraceLog.log(Log.INFO, TAG, "String in textview" + String.format(mFormatString,
                                secondLineFreq, mFrequencyUnit));

                    } else {
                        mStationFreq.setText(secondLineFreq);
                    }
                    mStationName.setText(RadioConstants.EMPTY_STRING);
                    mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_LINK_FEQUENCY, linkStationInfo.getFrequency());
                    TraceLog.log(Log.INFO, TAG, "linkStationInfo.getFrequency() " + linkStationInfo.getFrequency());
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "linkStationInfo");
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "getLinkMetadataInfo");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set status of view is created or not.
     * @param  status : status of view creation
     */
    private void setAllViewsInitialized(boolean status) {
        TraceLog.entryLog();
        mIsAllViewsInitialized = status;
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_SET_IS_VIEW_CREATED_STATUS, mIsAllViewsInitialized);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return boolean to check whether view is created or not.
     * @return boolean : status of view creation
     */
    private boolean isAllViewsInitialized() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "isAdded(): " + isAdded());
        TraceLog.log(Log.INFO, TAG, "mIsAllViewsInitialized(): " + mIsAllViewsInitialized);
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_IS_VIEW_CREATED, mIsAllViewsInitialized);
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_IS_ATTACHED, isAdded());
        TraceLog.exitLog();
        return (isAdded() && mIsAllViewsInitialized);
    }

}
