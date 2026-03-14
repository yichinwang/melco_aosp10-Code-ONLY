/**
 * @file        DabNowPlayWidgetWlFragment.java
 * @brief       This file contains the implementation of the dab widget fragment for 8.4" and 10.1"l
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Jijo CJ
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab.widgets;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils.getImageResource;

import android.content.Context;
import android.content.Intent;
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
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.CommonTouchListener;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.RadioUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioMetadataPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPlaybackControlPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioMetadataPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioPlaybackControlPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.widgets.IRadioWidgetNowPlayPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.widgets.RadioWidgetNowPlayPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaView;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.WidgetNowPlayFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioMetadataView;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioPlaybackControlView;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioPlayingView;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.widgets.IRadioWidgetNowPlayView;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.widgets.WidgetPopupPresetContainerActivity;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabComponentInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabServiceInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;
import java.util.Locale;

public class DabNowPlayWidgetWlFragment extends MeaaFragment implements IRadioPlayingView,
        IRadioMetadataView, IRadioPlaybackControlView, View.OnClickListener,
        IRootUpdater, IRadioWidgetNowPlayView, IMediaView {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Constant to indicate skip size. Will remove in future
     */
    private static final int CONST_SKIP_SIZE = 1;

    /**
     * Constant to indicate invalid skip status
     */
    private static final int CONST_INVALID_SKIP_STATUS = -1;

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
     * Constant for keeping the preset string ToSet of 8.4".
     */
    private static final String TOSET = "To Set";

    /**
     * Constant for keeping invalid radio band
     */
    private static final int INVALID_RADIO_BAND = -1;

    /**
     * Variable to check one by fouth widget in 10.1L
     */
    boolean mIsOneForthHightTpoL = false;

    /**
     * Variable to check one by fouth widget in 8.4
     */
    boolean mIsOneForthHightEpf = false;


    /**
     * Text view to store station name.
     */
    private TextView mStationName;

    /**
     * Button to show or hide preset.
     */
    private ImageView mShowHidePreset;

    /**
     * Variable to store screen resolution for 8.4 screen
     */
    private boolean mScreenDensityEpf = false;

    /**
     * Variable to store screen resolution for 10.1L screen
     */
    private boolean mScreenDensityTpoL = false;


    /**
     * Text view to store artist name.
     */
    private TextView mArtistName;



    /**
     * Variable to store context
     */
    private Context mContext;

    /**
     * R1RelativeLayout for Next button.
     */
    private RelativeLayout mNextButtonLayout;

    /**
     * R1RelativeLayout for Previous button.
     */
    private RelativeLayout mPrevButtonLayout;

    /**
     * Linear layout container for source selection icons.
     */
    private LinearLayout mSwitchNextPage;


    /**
     * Interface for metadata presenter implementation.
     */
    private IRadioMetadataPresenter mRadioMetadataPresenter;

    /**
     * Interface of PlaybackControlPresenter.
     */
    private IRadioPlaybackControlPresenter mDabPlaybackControlPresenter;

    /**
     * Variable to contain IRadioWidgetNowPlayPresenter interface.
     */
    private IRadioWidgetNowPlayPresenter mRadioWidgetNowPlayPresenter;

    /**
     * Variable to store object of IMediaPresenter interface.
     */
    private IMediaPresenter mMediaPresenter;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;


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
     * Relative layout container for displaying playback controls.
     */
    private LinearLayout mRadioWidgetStationPreset;

    /**
     * RelativeLayout for AM radio.
     */
    private RelativeLayout mDabMetadata;

    /**
     * Variable to store mAllPreset layout reference
     */
    private RelativeLayout mAllPreset;

    /**
     * Variable to store mAllPreset layout reference
     */
    private TextView mAllPresetText;

    /**
     * Text view to show preset.
     */
    private TextView mPresetShow;

    /**
     * Relative layout container for show hide preset buttons.
     */
    private RelativeLayout mShowHidePresetLayout;


    /**
     *  Variable to keep station information.
     */
    private StationInfo mStationInfo;

    /**
     * Image view to set background of widget
     */
    private ImageView mSourceBackground;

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
     * Variable to store the status of handler.
     */
    private boolean mIsHandlerRunning = false;

    /**
     * Instance of handler.
     */
    private Handler mHandler = new Handler();

    /**
     * Variable to keep touched preset position.
     */
    private int mTouchedPresetPosition;

    /**
     * Instance of handler for touch event.
     */
    private Handler mTouchHandlerInstance = new Handler();

    /**
     * Variable to store the preset stored status.
     */
    private boolean mStoredPreset = false;

    /**
     * Variable to check view is created or not.
     */
    private boolean mIsAllViewsInitialized = false;

    /**
     * Variable to store the market area.
     */
    private int mMarketArea;


    /**
     * Implementation of runnable for station not found popup.
     */
    private Runnable mRunnable = new Runnable() {
        @Override
        public void run() {
            if (mRadioMetadataPresenter.getReceptionStatus()
                    == RadioConstants.Reception.RECEPTION_LOSS_SHORT
                    && mArtistName.getContext() != null) {
                mArtistName.setText(MediaUtils.getStringFromResource(mArtistName.getContext(),
                        hmi.common.resources.R.string.radio_dab_antenna_disconnect_text));
            }
            mIsHandlerRunning = false;
        }
    };


    /**
     * @brief Constructor of DabNowPlayWidgetWlFragment
     */
    public DabNowPlayWidgetWlFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRadioMetadataPresenter = new RadioMetadataPresenterImpl(this);
        mDabPlaybackControlPresenter = new RadioPlaybackControlPresenterImpl(this);
        mRadioWidgetNowPlayPresenter = new RadioWidgetNowPlayPresenterImpl(this);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                DabWidgetNowplayFragment.class.getSimpleName());
    }

    /**
     * @brief lifecycle method of the fragment
     * @param savedInstanceState is the bundle
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.entryLog();
        mFragmentLog.logOnCreate();
        mMediaPresenter = new MediaPresenterImpl(this);
        if (!mMediaPresenter.isRadioServiceBound()) {
            mMediaPresenter.initialize(getActivity(), MediaConstants.ApplicationType.MEDIA_WIDGET);
        }
        mRadioMetadataPresenter.start();
        mDabPlaybackControlPresenter.start();
        mRadioWidgetNowPlayPresenter.start();
        mMarketArea = ServiceInterfaceManager.getInstance().getRadioHmiData().getMarketArea();
        TraceLog.exitLog();

    }

    /**
     * @brief Lifecycle method of fragment
     * @param container : Object of ViewGroup.
     * @param inflater  : Object of LayoutInflater.
     * @return View : View object.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container) {
        TraceLog.entryLog();
        View view;
        mScreenDensityEpf = MediaUtils.isEightPointFour(mContext);
        mScreenDensityTpoL = MediaUtils.isTenPointOneL(mContext);

        //Checking whether widget is 50*50 or 25*25
        WidgetNowPlayFragment widgetNowPlayFragment = (WidgetNowPlayFragment) getParentFragment();
        int height;
        if (widgetNowPlayFragment != null) {

            height = widgetNowPlayFragment.getHeight();
            mIsOneForthHightTpoL = mScreenDensityTpoL && (height
                    > MediaConstants.WIDGET_QUARTER_HEIGHT_MIN_TEN_POINT_ONE_L && height
                    < MediaConstants.WIDGET_QUARTER_HEIGHT_MAX_TEN_POINT_ONE_L);
            mIsOneForthHightEpf = mScreenDensityEpf && (height
                    > MediaConstants.WIDGET_QUARTER_HEIGHT_MIN_EIGHT_POINT_FOUR && height
                    < MediaConstants.WIDGET_QUARTER_HEIGHT_MAX_EIGHT_POINT_FOUR);
            if (mIsOneForthHightTpoL || mIsOneForthHightEpf) {
                view = inflater.inflate(R.layout.fragment_dab_now_play_widget_wl_one_fourth, container, false);
                TraceLog.log(Log.INFO, TAG, "25*25 widget is displayed");
            } else {
                view = inflater.inflate(R.layout.fragment_dab_now_play_widget_wl, container, false);
            }
        } else {
            view = inflater.inflate(R.layout.fragment_dab_now_play_widget_wl, container, false);
        }
        mContext = view.getContext();
        initView(view);
        updateInfo();
        initializeLoadingTimer();
        TraceLog.exitLog();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mFragmentLog.logOnResume();
        mOnResume = true;
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        if (isSecondaryStationPlaying(mRadioWidgetNowPlayPresenter.getRadioStationInfo())) {
            mRadioWidgetNowPlayPresenter.setHighlightedIndex(MediaConstants.INVALID_POSITION);
        }
        if (mRadioWidgetNowPlayPresenter.getRadioPersonalAccountStatus() && isAllViewsInitialized()) {
            getPresetList();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to identify if the playing station is secondary or not.
     * @param  stationInfo : Current playing station info.
     * @return boolean     : Returns true if secondary station is playing.
     */
    private boolean isSecondaryStationPlaying(StationInfo stationInfo) {
        TraceLog.entryLog();
        boolean isSecondaryStation = false;
        if (stationInfo != null && stationInfo.getDabComponentInfo() != null
                && stationInfo.getDabComponentInfo().getSCIdSType()
                != RadioConstants.dabStationComponentType.DAB_SCIDS_TYPE_PRIMARY
                && stationInfo.getDabComponentInfo().getSCIdSType()
                != RadioConstants.dabStationComponentType.DAB_SCIDS_TYPE_PRIMARYWITHSECONDARY) {
            isSecondaryStation = true;
        }
        TraceLog.exitLog();
        return isSecondaryStation;
    }

    /**
     * @brief Fragment Lifecycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        mOnResume = false;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify when radio personal account ready
     */
    @Override
    public void onRadioPersonalAccountReady() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onRadioPersonalAccountReady");
        if (isAllViewsInitialized()) {
            getPresetList();
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "View not created");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to initialize view objects
     * @param view is the layout object
     */
    private void initView(View view) {
        TraceLog.entryLog();
        mStationName = view.findViewById(R.id.text_view_widget_station_name);
        mArtistName = view.findViewById(R.id.text_view_widget_radio_artist_name);
        mPrevButtonLayout = view.findViewById(R.id.relative_layout_dab_widget_previous_icon);
        mNextButtonLayout = view.findViewById(R.id.relative_layout_dab_widget_station_next_icon);
        mSwitchNextPage = view.findViewById(R.id.linear_layout_widget_source_selection);
        mPresetShow = view.findViewById(R.id.text_view_widget_perset_show);
        mShowHidePresetLayout = view.findViewById(R.id.relative_layout_show_hide_preset);
        mLoadingContainer = view.findViewById(R.id.linear_layout_widget_loading_container);
        mMetadataContainer = view.findViewById(R.id.linear_layout_widget_metadata_top_container);
        mRadioWidgetStationPreset = view.findViewById(R.id.linear_layout_radio_widget_station_preset);
        mRadioWidgetContainer = view.findViewById(R.id.relative_layout_widget_loading);
        mDabMetadata = view.findViewById(R.id.relative_layout_dab_widget_metadata);
        mFirstPreset = view.findViewById(R.id.relative_layout_first_preset);
        mSecondPreset = view.findViewById(R.id.relative_layout_second_preset);
        mThirdPreset = view.findViewById(R.id.relative_layout_third_preset);
        mShowHidePreset = view.findViewById(R.id.image_view_widget_show_hide_preset);
        mAllPreset = view.findViewById(R.id.relative_layout_all_preset);
        mAllPresetText = view.findViewById(R.id.text_view_all_preset);
        mPlayBackCntrlContainer = view.findViewById(R.id.relative_layout_widget_playback_control_container);
        mSourceBackground = view.findViewById(R.id.image_view_radio_widget_background);

        mRadioWidgetContainer.setVisibility(View.VISIBLE);
        mDabMetadata.setVisibility(View.VISIBLE);
        mRadioWidgetStationPreset.setVisibility(View.GONE);

        mSwitchNextPage.setOnClickListener(DabNowPlayWidgetWlFragment.this);
        mPrevButtonLayout.setOnClickListener(DabNowPlayWidgetWlFragment.this);
        mNextButtonLayout.setOnClickListener(DabNowPlayWidgetWlFragment.this);
        mFirstPreset.setOnClickListener(DabNowPlayWidgetWlFragment.this);
        mSecondPreset.setOnClickListener(DabNowPlayWidgetWlFragment.this);
        mThirdPreset.setOnClickListener(DabNowPlayWidgetWlFragment.this);
        mAllPreset.setOnClickListener(DabNowPlayWidgetWlFragment.this);
        mFirstPreset.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                onPresetItemTouch(view, event);
            }
        });
        mSecondPreset.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                onPresetItemTouch(view, event);
            }
        });
        mThirdPreset.setOnTouchListener(new CommonTouchListener() {
            @Override
            public void onTouchAction(View view, MotionEvent event) {
                onPresetItemTouch(view, event);
            }
        });
        mFirstPreset.setSoundEffectsEnabled(false);
        mSecondPreset.setSoundEffectsEnabled(false);
        mThirdPreset.setSoundEffectsEnabled(false);
        mShowHidePresetLayout.setOnClickListener(DabNowPlayWidgetWlFragment.this);
        setAllViewsInitialized(true);
        showHidePreset(MediaUtils.getHomePresetVisibility());
        TraceLog.exitLog();

    }

    /**
     * @brief This method is called to run the timer,after 2000ms it checks whether station info is available.
     */
    private void initializeLoadingTimer() {
        TraceLog.entryLog();
        if (mStationInfo != null) {
            mLoadingContainer.setVisibility(View.GONE);
            mMetadataContainer.setVisibility(View.VISIBLE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show invalid preset fallback.
     * @param receptionStatus : Reception status.
     */
    private void showInvalidPresetFallback(int receptionStatus) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.ANTENNA_RECEPTION_WL_SHORT_RECEPTION,
                receptionStatus);
        if (receptionStatus == RadioConstants.Reception.RECEPTION_LOSS_SHORT) {
            //when two invalid presets are tuned within 10sec the first handler should be removed.
            removeHandler();
            if (isVisible()) {
                mRadioMetadataPresenter.setStationTunedStatus(false);
            }
            //Starting a handler.
            mHandler.postDelayed(mRunnable, MediaConstants.DELAY_STATION_NOT_FOUND);
            mIsHandlerRunning = true;
        } else {
            if (receptionStatus == RadioConstants.Reception.RECEPTION_VALID) {
                mRadioMetadataPresenter.setStationTunedStatus(false);
                removeHandler();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove the handler if running.
     */
    private void removeHandler() {
        TraceLog.entryLog();
        if (mIsHandlerRunning) {
            mHandler.removeCallbacks(mRunnable);
            mIsHandlerRunning = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Update radio fragment view.
     */
    private void updateInfo() {
        TraceLog.entryLog();
        updateInvalidStationName(mRadioMetadataPresenter.getReceptionStatus());
        showInvalidPresetFallback(mRadioMetadataPresenter.getReceptionStatus());
        loadMetadata(mRadioMetadataPresenter.getCurrentMetadata());
        loadStationInfo(mRadioMetadataPresenter.getCurrentStationInfo());
        Drawable drawable = null;
        if (mIsOneForthHightTpoL || mIsOneForthHightEpf) {
            drawable = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.graphics_media_widget_album_art_radio_dab_25);
        } else {
            drawable = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.graphics_media_widget_album_art_radio_dab);
        }
        if (drawable != null) {
            Drawable coverDrawable = drawable;
            new Handler().post(() -> mSourceBackground.setImageDrawable(coverDrawable));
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
            if (mLoadingContainer.getVisibility() == View.VISIBLE) {
                mLoadingContainer.setVisibility(View.GONE);
                mMetadataContainer.setVisibility(View.VISIBLE);
            }
            mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_METADATA_INFO,
                    metadataInfo.toString());
            TraceLog.log(Log.INFO, TAG, metadataInfo.toString());
            String thirdLine = "";
            String wordOne = "";
            String wordTwo = "";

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
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Event not handled ");
            }

            if (wordOne != null && !wordOne.isEmpty()) {
                // Delete the last blank spaces from end.
                wordOne = wordOne.trim();
            }

            // Word two priority: Title / Composition / Movement.
            if (metadataInfo.getTitle() != null) {
                wordTwo = metadataInfo.getTitle();
            } else if (metadataInfo.getComposition() != null) {
                wordTwo = metadataInfo.getComposition();
            } else if (metadataInfo.getMovement() != null) {
                wordTwo = metadataInfo.getMovement();
            } else {
                TraceLog.log(Log.INFO, TAG, "unHandled case");
            }

            if (wordTwo != null && !wordTwo.isEmpty()) {
                // Delete the last blank spaces from end.
                wordTwo = wordTwo.trim();
            }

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
            StationInfo stationInfo = metadataInfo.getStationInfo();
            if (stationInfo != null) {
                if (!stationInfo.isServiceLink()
                        || mRadioMetadataPresenter.getCurrentSourceState().getSourceType()
                        == stationInfo.getBandMode()) {
                    if (stationInfo.getStationName() != null) {
                        if (RadioUtils.isShortLabelSupportedRegion(RadioUtils.getCountryCode())) {
                            mStationName.setText(stationInfo.getStationShortName());
                        } else {
                            mStationName.setText(stationInfo.getStationName());
                        }
                    }
                    mArtistName.setText(thirdLine);
                } else {
                    mArtistName.setText(RadioConstants.EMPTY_STRING);
                }
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, " stationInfo");
            }
            TraceLog.log(Log.INFO, TAG, "mStationName " + mStationName.getText().toString());
            TraceLog.log(Log.INFO, TAG, "mArtistName " + mArtistName.getText().toString());
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "metadataInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load radio program type and frequency.
     * @param stationInfo : station information.
     */
    private void loadStationInfo(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (stationInfo != null) {
            mStationInfo = stationInfo;
            if (mLoadingContainer.getVisibility() == View.VISIBLE) {
                mLoadingContainer.setVisibility(View.GONE);
                mMetadataContainer.setVisibility(View.VISIBLE);
            }
            if (!stationInfo.isServiceLink() || mRadioMetadataPresenter.getCurrentSourceState()
                    .getSourceType() == stationInfo.getBandMode()) {
                if (stationInfo.getStationName() != null
                        && (!stationInfo.getStationName().isEmpty())
                        && (stationInfo.getReception() != RadioConstants.Reception
                        .RECEPTION_LOSS_SHORT)) {
                    if (RadioUtils.isShortLabelSupportedRegion(RadioUtils.getCountryCode())) {
                        mStationName.setText(stationInfo.getStationShortName());
                    } else {
                        mStationName.setText(stationInfo.getStationName());
                    }
                }
            } else {
                if (mRadioMetadataPresenter.getLinkMetadataInfo() != null
                        && mRadioMetadataPresenter.getLinkMetadataInfo().getStationInfo() != null) {
                    StationInfo linkStationInfo = mRadioMetadataPresenter.getLinkMetadataInfo()
                            .getStationInfo();
                    DabComponentInfo linkDabComponentInfo = linkStationInfo.getDabComponentInfo();
                    DabServiceInfo linkDabServiceInfo = linkStationInfo.getDabServiceInfo();
                    if (linkDabComponentInfo != null && linkDabServiceInfo != null) {
                        if (RadioUtils.isShortLabelSupportedRegion(RadioUtils.getCountryCode())) {
                            String linkServiceShortLabel = linkDabServiceInfo.getShortLabel();
                            mStationName.setText(linkServiceShortLabel);
                        } else {
                            mStationName.setText(linkStationInfo.getStationName());
                        }
                    }
                }
                mArtistName.setText(RadioConstants.EMPTY_STRING);
            }

            mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_NOW_PLAY_FRAGMENT_STATION_INFO,
                    stationInfo.toString());
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo");
            TraceLog.log(Log.INFO, TAG, "stationInfo is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : Object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int currentIndex = mDabPlaybackControlPresenter.getDabCurrentStationPosition();
        if (view.getId() == R.id.relative_layout_dab_widget_previous_icon) {
            mDabPlaybackControlPresenter.skipStation(RadioConstants.Direction.DIRECTION_DOWN,
                    currentIndex, CONST_SKIP_SIZE);
        } else if (view.getId() == R.id.relative_layout_dab_widget_station_next_icon) {
            mDabPlaybackControlPresenter.skipStation(RadioConstants.Direction.DIRECTION_UP,
                    currentIndex, CONST_SKIP_SIZE);
        } else if (view.getId() == R.id.linear_layout_widget_source_selection) {
            ((WidgetNowPlayFragment) getParentFragment()).switchToSourceFragment();
        } else if (view.getId() == R.id.relative_layout_all_preset) {
            view.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            Intent intent = new Intent(getContext(), WidgetPopupPresetContainerActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        } else if (view.getId() == R.id.relative_layout_show_hide_preset) {
            if (isAllViewsInitialized()) {
                showHidePreset(!MediaUtils.getHomePresetVisibility());
            }
        } else if (view.getId() == R.id.relative_layout_first_preset) {
            onPresetItemClick(MediaConstants.INDEX_ZERO);
        } else if (view.getId() == R.id.relative_layout_second_preset) {
            onPresetItemClick(MediaConstants.INDEX_ONE);
        } else if (view.getId() == R.id.relative_layout_third_preset) {
            onPresetItemClick(MediaConstants.INDEX_TWO);
        } else {
            TraceLog.log(Log.INFO, TAG, "click event not exceuted");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Setting touch listeners of the class.
     * @param view  : Object of View.
     * @param event : Touch event of an item.
     */
    private void onPresetItemTouch(View view, MotionEvent event) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.DAB_WIDGET_ON_PRESET_TOUCH, event.getAction());
        TraceLog.log(Log.INFO, MediaConstants.TAG, "Dab widget onPresetItemTouch "
                + event.getAction());
        final Runnable mAction = () -> onPresetItemLongClick(mTouchedPresetPosition);
        int viewId = view.getId();
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                mStoredPreset = false;
                if (viewId == R.id.relative_layout_first_preset) {
                    mTouchedPresetPosition = MediaConstants.INDEX_ONE;
                } else if (viewId == R.id.relative_layout_second_preset) {
                    mTouchedPresetPosition = MediaConstants.INDEX_TWO;
                } else if (viewId == R.id.relative_layout_third_preset) {
                    mTouchedPresetPosition = MediaConstants.INDEX_THREE;
                } else {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid view id");
                }
                if (viewId == R.id.relative_layout_first_preset
                        || viewId == R.id.relative_layout_second_preset
                        || viewId == R.id.relative_layout_third_preset) {
                    mTouchHandlerInstance.postDelayed(mAction, MediaConstants.PRESET_HOLD_TO_SAVE_HANDLER_DELAY);
                }
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                mTouchHandlerInstance.removeCallbacksAndMessages(null);
                break;
            default:
                TraceLog.log(Log.INFO, TAG, "DAB now play widget touch event is not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show/hide presets
     * @param visibility : boolean of preset visibility status
     */
    private void showHidePreset(boolean visibility) {
        TraceLog.entryLog();
        int start;
        int top;
        RelativeLayout.LayoutParams layoutParam;
        if (visibility) {
            mRadioWidgetStationPreset.setVisibility(View.VISIBLE);
            mPresetShow.setText(MediaUtils.getStringFromResource(mContext,
                    hmi.common.resources.R.string.media_textview_fav_bar_hide_text));
            mShowHidePreset.setImageDrawable(getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_arrow_down_24));
            MediaUtils.setHomePresetVisibility(visibility);
            layoutParam = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            start = mContext.getResources().getDimensionPixelSize(R.dimen.radio_widget_station_margin_start);
            top = mContext.getResources().getDimensionPixelSize(R.dimen.radio_widget_metadata_container_margin_top1);
            layoutParam.setMargins(start, top, start, MediaConstants.CONST_ZERO);
            mDabMetadata.setLayoutParams(layoutParam);
            int height = mContext.getResources()
                    .getDimensionPixelSize(R.dimen.widget_play_controls_button_layout_width_height);
            layoutParam = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height);
            top = mContext.getResources().getDimensionPixelSize(R.dimen.widget_radio_play_control_top1);
            layoutParam.setMargins(MediaConstants.CONST_ZERO, top, MediaConstants.CONST_ZERO,
                    MediaConstants.CONST_ZERO);
            mPlayBackCntrlContainer.setLayoutParams(layoutParam);
            getPresetList();
        } else {
            mRadioWidgetStationPreset.setVisibility(View.GONE);
            mPresetShow.setText(MediaUtils.getStringFromResource(mContext,
                    hmi.common.resources.R.string.media_textview_fav_bar_show_text));
            mShowHidePreset.setImageDrawable(getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_arrow_up_24));
            MediaUtils.setHomePresetVisibility(visibility);
            layoutParam = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            start = mContext.getResources().getDimensionPixelSize(R.dimen.radio_widget_station_margin_start);
            top = mContext.getResources().getDimensionPixelSize(R.dimen.radio_widget_metadata_container_margin_top);
            layoutParam.setMargins(start, top, start, MediaConstants.CONST_ZERO);
            mDabMetadata.setLayoutParams(layoutParam);
            int height = mContext.getResources()
                    .getDimensionPixelSize(R.dimen.widget_play_controls_button_layout_width_height);
            layoutParam = new RelativeLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height);
            top = mContext.getResources().getDimensionPixelSize(R.dimen.widget_radio_play_control_top);
            layoutParam.setMargins(MediaConstants.CONST_ZERO, top,
                    MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
            mPlayBackCntrlContainer.setLayoutParams(layoutParam);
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
            mPresetList = mRadioWidgetNowPlayPresenter.getPresetListVisibleItems(initialSize);

            if (mPresetList != null) {
                int[] indexId = new int[]{R.id.text_view_first_index,
                    R.id.text_view_second_index, R.id.text_view_third_index};
                int[] channelId = new int[]{R.id.text_view_channel_first_index,
                    R.id.text_view_channel_second_index, R.id.text_view_channel_third_index};
                int[] bandId = new int[]{R.id.text_view_band_name_first,
                    R.id.text_view_band_name_second, R.id.text_view_band_name_third};
                int[] logoId = new int[]{R.id.image_view_first_index,
                    R.id.image_view_second_index, R.id.image_view_third_index};
                TextView index;
                TextView channel;
                TextView band;
                ImageView logo;
                for (int i = MediaConstants.INDEX_ZERO; i < MediaConstants.INDEX_THREE; i++) {
                    if (getView() != null) {
                        index = getView().findViewById(indexId[i]);
                        channel = getView().findViewById(channelId[i]);
                        band = getView().findViewById(bandId[i]);
                        logo = getView().findViewById(logoId[i]);
                        setPreset(i, index, channel, band, logo);
                    }
                }

                setPresetHighLight(mRadioWidgetNowPlayPresenter.getHighLightedIndex());

            } else {
                TraceLog.log(Log.INFO, TAG, "Preset list is null");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "getPresetList() mRadioWidgetNowPlayPresenter is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the values to the widget presets.
     * @param position : int position of the preset.
     * @param index : indexing text view.
     * @param channel : channel name text vew.
     * @param frequency : frequency text view.
     */
    private void setPreset(int position, TextView index, TextView channel, TextView frequency, ImageView logo) {
        TraceLog.entryLog();
        logo.setVisibility(View.GONE);
        frequency.setVisibility(View.VISIBLE);
        frequency.setMaxLines(MediaConstants.CONST_ONE);
        frequency.setTextColor(MediaUtils.getColorResource(mContext,
                hmi.common.resources.R.color.color_widget_preset_bt_fg_text_color_1));
        if (mPresetList != null && !mPresetList.isEmpty() && position < mPresetList.size()) {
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
                    mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT, "Invalid Band type");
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
                    mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT, "In else case");
                }
                index.setVisibility(View.VISIBLE);
                channel.setVisibility(View.VISIBLE);
                ++position;
                index.setText(String.format(Locale.ENGLISH, "%d%s", position, MediaConstants.CHAR_DOT));
                channel.setText(bandName);
                if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)) {
                    frequency.setText(presetFrequency);
                } else if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                    frequency.setText(presetFrequency);
                } else {
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "Screen size other than available ones");
                }
            } else if (presetInfo.getSourceType() == SiriusxmConstants.PRESET_SOURCE_SIRIUS) {
                // inflate siriusxm contents
                index.setVisibility(View.VISIBLE);
                channel.setVisibility(View.VISIBLE);
                channel.setText(SiriusXmConstants.SXM);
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
                    if (channelContent.isMature()) {
                        index.setAlpha(MediaConstants.RELATED_ALPHA_BLUR);
                        channel.setAlpha(MediaConstants.RELATED_ALPHA_BLUR);
                        frequency.setAlpha(MediaConstants.RELATED_ALPHA_BLUR);
                        logo.setAlpha(MediaConstants.RELATED_ALPHA_BLUR);
                    } else {
                        index.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
                        channel.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
                        frequency.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
                        logo.setAlpha(MediaConstants.RELATED_ALPHA_VISIBLE);
                    }
                    ++position;
                    index.setText(String.format(Locale.ENGLISH, "%d%s", position,  MediaConstants.CHAR_DOT));
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "channelContent");
                }
            } else {
                frequency.setTextColor(MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_widget_preset_bt_disabled_fg_text_color_1));
                index.setVisibility(View.VISIBLE);
                channel.setVisibility(View.VISIBLE);
                ++position;
                index.setText(String.format(Locale.ENGLISH, "%d%s", position,  MediaConstants.CHAR_DOT));
                frequency.setText(MediaUtils.getStringFromResource(mContext,
                        hmi.common.resources.R.string.radio_empty_mixed_preset_text));
                channel.setText(MediaConstants.EMPTY_STRING);
                frequency.setMaxLines(MediaConstants.CONST_TWO);

            }
        } else {
            index.setVisibility(View.VISIBLE);
            channel.setVisibility(View.VISIBLE);
            ++position;
            index.setText(String.format(Locale.ENGLISH, "%d%s", position,  MediaConstants.CHAR_DOT));
            channel.setText(MediaUtils.getStringFromResource(mContext,
                    hmi.common.resources.R.string.radio_amfm_mixedpreset_band_text_hold));
            frequency.setText(TOSET);
        }
        TraceLog.exitLog();
    }

    @Override
    public void onPresetButtonPressed(int index, StationIdInfo stationIdInfo, int presetKey, int band) {
        mLogUtility.info(DabHmiLogIds.DAB_UNIMPLEMENTED_METHOD_LOG_CONSTANT, "onPresetButtonPressed");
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
        if (isAllViewsInitialized()) {
            getPresetList();
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "View not created");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check if current playing station is in station preset list and
     *        set highlighted index to that position.
     * @param stationInfo : Object of stationInfo class.
     */
    private void setPlayingStationIndex(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (mRadioWidgetNowPlayPresenter != null && mRadioWidgetNowPlayPresenter.getLowestIndexPreset()) {
            if (stationInfo != null) {
                float currentStationFrequency = (float) stationInfo.getFrequency();
                List<PresetInfo> presetInfoList = mRadioWidgetNowPlayPresenter.getPresetList();
                if (presetInfoList != null) {
                    PresetInfo presetInfo = presetInfoList.stream()
                            .filter(item -> currentStationFrequency == item.getFrequency())
                            .findFirst().orElse(null);
                    if (presetInfo != null) {
                        int index = presetInfo.getPresetIndex() - 1;
                        TraceLog.log(Log.INFO, TAG, "presetHighlightIndex : " + index);
                        mRadioWidgetNowPlayPresenter.setHighlightedIndex(index);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "presetHighlightIndex : "
                                + MediaConstants.INVALID_POSITION);
                        mRadioWidgetNowPlayPresenter.setHighlightedIndex(MediaConstants.INVALID_POSITION);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Current station is null");
            }
            mRadioWidgetNowPlayPresenter.setLowestIndexPreset(false);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mRadioPlaybackControlPresenter");
            TraceLog.log(Log.INFO, TAG, "mRadioPlaybackControlPresenter");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for tune preset item click event.
     * @param position :  Position of the list.
     */
    public void onPresetItemClick(int position) {
        TraceLog.entryLog();
        if (!mPresetList.isEmpty() && mPresetList.get(position).getBand() != INVALID_RADIO_BAND
                && !mStoredPreset) {
            mRadioWidgetNowPlayPresenter.setPresetButtonPressStatus(true);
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
            if (mAudioManager != null) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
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
        mStoredPreset = true;
        mLogUtility.info(MediaHmiLogIds.DAB_WIDGET_PRESET_ITEM_LONG_CLICK);
        TraceLog.log(Log.INFO, MediaConstants.TAG, "Dab widget onPresetItemLongClick");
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
                            if (mAudioManager != null) {
                                mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                            }
                        } else {
                            if (mAudioManager != null) {
                                mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                            }
                            int status = mRadioWidgetNowPlayPresenter
                                    .tunePresetWithKey(mPresetList.get(position).getPresetKey(), false);
                            TraceLog.log(Log.INFO, TAG, "tunePresetWithKey " + mPresetList
                                    .get(position).getPresetKey() + " Status: " + status);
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
                        if (mAudioManager != null) {
                            mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                        }
                        mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "tune status : " + tuneStatus);
                        setPresetHighLight(position);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "no station in preset  : ");
                    }
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "unknown call state : " + callState);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle long press of preset button.
     * @param index : Preset index.
     * @return int : Store preset call status.
     */
    public int itemLongPress(int index) {
        TraceLog.entryLog();
        int storeStatus = 0;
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
                TraceLog.log(Log.INFO, TAG, "StationInfo object getting null value");
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Channel content object getting null value");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "channelContent");
        }
        TraceLog.exitLog();
        return storeStatus;
    }


    /**
     * @brief This callback is notified when current station changed.
     * @param stationInfo : Object of StationInfo to indicate new station
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            showInvalidPresetFallback(mRadioMetadataPresenter.getReceptionStatus());
            if (stationInfo != null) {
                updateInvalidStationName(stationInfo.getReception());
            }
            loadStationInfo(stationInfo);
            setPlayingStationIndex(stationInfo);
            getPresetList();
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "View not created");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update invalid station name.
     * @param reception : Reception status.
     */
    private void updateInvalidStationName(int reception) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_WIDGET_NOW_PLAY_WL_RECEPTION, reception);
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "updateInvalidStationName wl reception" + reception);
        if (reception == RadioConstants.Reception.RECEPTION_LOSS_SHORT) {
            String stationName;
            if (RadioUtils.isShortLabelSupportedRegion(RadioUtils.getCountryCode())) {
                stationName = mRadioMetadataPresenter.getTunedPresetStationShortName();
            } else {
                stationName = mRadioMetadataPresenter.getTunedPresetStationName();
            }
            mLogUtility.info(DabHmiLogIds.DAB_WIDGET_NOW_PLAY_WL_INVALID_STATION_NAME,
                    stationName);
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "updateInvalidStationName wl station name" + stationName);
            if (stationName != null && !stationName.isEmpty()) {
                mStationName.setText(stationName);
                if (mIsHandlerRunning) {
                    mArtistName.setText(MediaConstants.EMPTY_STRING);
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationName is null or empty");
            }
        }
        TraceLog.exitLog();
    }

    @Override
    public void onTuneScanComplete(int result, StationInfo stationInfo) {
        mLogUtility.info(DabHmiLogIds.DAB_UNIMPLEMENTED_METHOD_LOG_CONSTANT, "onTuneScanComplete");
    }

    @Override
    public void onTuneScanComplete(StationInfo stationInfo) {
        mLogUtility.info(DabHmiLogIds.DAB_UNIMPLEMENTED_METHOD_LOG_CONSTANT, "onTuneScanComplete with StationInfo");
    }

    @Override
    public void onMetaDataChanged(MetaInfo metadataInfo) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            loadMetadata(metadataInfo);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "View not created");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify band change.
     * @param sourceStateInfo : object of SourceStateInfo class.
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        if (isAllViewsInitialized()) {
            getPresetList();
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "View not created");
        }
    }

    @Override
    public void onAudioStateChanged(int audioState) {
        mLogUtility.info(DabHmiLogIds.DAB_UNIMPLEMENTED_METHOD_LOG_CONSTANT, "onAudioStateChanged");
    }

    /**
     * @brief Event notify preset is changed.
     * @param presetStatus : Status of tune preset.
     */
    @Override
    public void onPresetChanged(int presetStatus) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            getPresetList();
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "View not created");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get image update state ready.
     */
    @Override
    public void onNotifyImageUpdateState() {
        TraceLog.log(Log.INFO, MediaConstants.TAG, "onNotifyImageUpdateState");
    }

    /**
     * @brief Method to switch tab view.
     * @param position : Tab position.
     */
    @Override
    public void switchTab(int position) {
        mLogUtility.info(DabHmiLogIds.DAB_UNIMPLEMENTED_METHOD_LOG_CONSTANT, " on switchTab");
    }

    /**
     * @brief Method to update view pager.
     */
    @Override
    public void updateViewPager() {
        mLogUtility.info(DabHmiLogIds.DAB_UNIMPLEMENTED_METHOD_LOG_CONSTANT, "On updateViewPager");
    }

    /**
     * @brief Method to notify media initialize.
     * @param status : Media initialise status.
     */
    @Override
    public void onMediaInitialize(boolean status) {
        mLogUtility.info(DabHmiLogIds.DAB_UNIMPLEMENTED_METHOD_LOG_CONSTANT, "onMediaInitialize");
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        mLogUtility.info(DabHmiLogIds.DAB_UNIMPLEMENTED_METHOD_LOG_CONSTANT, "On sxmScreenNavigationEvent");
    }

    /**
     * @brief Method to set the high light to the presets.
     * @param position : int position of the preset.
     */
    private void setPresetHighLight(int position) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "setPresetHighLight() position : " + position);
        mLogUtility.info(MediaHmiLogIds.RADIO_WIDGET_PRESET_HIGHLIGTH_POSITION, position);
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
        mLogUtility.info(DabHmiLogIds.DAB_WIDGET_PRESET_HIGHLIGHT_INDEX, highlightIndex);
        TraceLog.log(Log.INFO, TAG, "touch_preset_highlightIndex : " + highlightIndex);
        mFirstPreset.setBackground(MediaUtils.getImageResource(
                mContext, hmi.common.resources.R.drawable.widget_preset_bt_bg));
        mSecondPreset.setBackground(MediaUtils.getImageResource(
                mContext, hmi.common.resources.R.drawable.widget_preset_bt_bg));
        mThirdPreset.setBackground(MediaUtils.getImageResource(
                mContext, hmi.common.resources.R.drawable.widget_preset_bt_bg));
        position = highlightIndex;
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
            if (highlightIndex != MediaConstants.INVALID_POSITION) {
                mRadioWidgetNowPlayPresenter.setHighlightedIndex(highlightIndex);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "PresetInfo or StationInfo is null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "PresetInfo or StationInfo is null");
        }
        TraceLog.exitLog();
        return highlightIndex;
    }

    /**
     * @brief Fragment lifecycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        setAllViewsInitialized(false);
        mRadioMetadataPresenter.stop();
        mDabPlaybackControlPresenter.stop();
        mRadioWidgetNowPlayPresenter.stop();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set status of view is created or not.
     * @param  status : status of view creation
     */
    private void setAllViewsInitialized(boolean status) {
        TraceLog.entryLog();
        mIsAllViewsInitialized = status;
        mLogUtility.info(DabHmiLogIds.DAB_WIDGET_SET_IS_VIEW_CREATED_STATUS, mIsAllViewsInitialized);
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
        mLogUtility.info(DabHmiLogIds.DAB_WIDGET_IS_VIEW_CREATED, mIsAllViewsInitialized);
        mLogUtility.info(DabHmiLogIds.DAB_WIDGET_IS_ATTACHED, isAdded());
        TraceLog.exitLog();
        return (isAdded() && mIsAllViewsInitialized);
    }
}
