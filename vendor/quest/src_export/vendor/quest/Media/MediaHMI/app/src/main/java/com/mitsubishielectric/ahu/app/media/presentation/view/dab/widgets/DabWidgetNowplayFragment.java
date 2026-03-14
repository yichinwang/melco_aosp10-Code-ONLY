/**
 * @file DabWidgetNowplayFragment.java
 * @brief This file contains the implementation of Dab widget
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Rajan Peter
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab.widgets;

import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.RadioUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.IMediaPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.MediaPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioMetadataPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPlaybackControlPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioMetadataPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioPlaybackControlPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaView;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.WidgetNowPlayFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioMetadataView;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioPlaybackControlView;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioPlayingView;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.widgets.WidgetPopupPresetContainerActivity;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.hmi.common.fragment.MeaaFragment;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabComponentInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabServiceInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;



/**
 * @brief Implementation for DabWidgetNowplayFragment class.
 *        DabWidgetNowplayFragment class contains the implementations of Dab widget MetaDataFragment
 *        and its controls.
 */
public class DabWidgetNowplayFragment extends MeaaFragment implements IRadioPlayingView,
        IRadioMetadataView, IRadioPlaybackControlView, View.OnClickListener, IRootUpdater, IMediaView {

    /**
     * Constant to indicate skip size. Will remove in future
     */
    private static final int CONST_SKIP_SIZE = 1;

    /**
     * Constant to indicate invalid skip status
     */
    private static final int CONST_INVALID_SKIP_STATUS = -1;

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Constant for keeping invalid radio band
     */
    private static final int INVALID_RADIO_BAND = -1;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Interface for metadata presenter implementation.
     */
    private IRadioMetadataPresenter mRadioMetadataPresenter;

    /**
     * Interface of PlaybackControlPresenter.
     */
    private IRadioPlaybackControlPresenter mDabPlaybackControlPresenter;

    /**
     * Text view to store station name.
     */
    private TextView mStationName;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Text view to store artist name.
     */
    private TextView mArtistName;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store object of IMediaPresenter interface.
     */
    private IMediaPresenter mMediaPresenter;

    /**
     *  Variable to keep station information.
     */
    private StationInfo mStationInfo;

    /**
     *  Variable to keep context.
     */
    private Context mContext;

    /**
     * Linear layout container for loading indication.
     */
    private LinearLayout mLoadingContainer;

    /**
     * Button to hold the reference of preset button.
     */
    private Button mPresetButton;

    /**
     * Linear layout container for displaying metadata.
     */
    private LinearLayout mMetadataContainer;

    /**
     * Variable to store the status of handler.
     */
    private boolean mIsHandlerRunning = false;

    /**
     * Instance of handler.
     */
    private Handler mHandler = new Handler();

    /**
     * Variable to check view is created or not.
     */
    private boolean mIsAllViewsInitialized = false;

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
     * @brief Dab widget nowplay fragment Constructor.
     */
    public DabWidgetNowplayFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRadioMetadataPresenter = new RadioMetadataPresenterImpl(this);
        mDabPlaybackControlPresenter = new RadioPlaybackControlPresenterImpl(this);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                DabWidgetNowplayFragment.class.getSimpleName());
    }

    /**
     * @brief Fragment life cycle method onCreate
     * @param savedInstanceState : Object of Bundle.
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
        TraceLog.exitLog();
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
        mDabPlaybackControlPresenter.clearFilteredStationList(RadioConstants.Band.BAND_DAB);
        View view = inflater.inflate(R.layout.fragment_dab_now_play_widget, container, false);
        mContext = view.getContext();
        TextView mSourceName = view.findViewById(R.id.text_view_widget_radio_source_name);
        mSourceName.setText(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.dab_textview_label_source_type));
        TextView mStationFreq = view.findViewById(R.id.text_view_widget_station_freq);
        mStationFreq.setVisibility(View.GONE);
        mStationName = view.findViewById(R.id.text_view_widget_station_name);
        mArtistName = view.findViewById(R.id.text_view_widget_radio_artist_name);
        mPresetButton = view.findViewById(R.id.button_widget_preset);
        mPresetButton.setOnClickListener(this);
        LinearLayout mLinearLayoutNext = view.findViewById(R.id.linear_layout_next_button);
        LinearLayout mLinearLayoutPrevious = view.findViewById(R.id.linear_layout_previous_button);
        mLinearLayoutNext.setOnClickListener(this);
        mLinearLayoutPrevious.setOnClickListener(this);
        mLoadingContainer = view.findViewById(R.id.linear_layout_widget_loading_container);
        mMetadataContainer = view.findViewById(R.id.linear_layout_widget_metadata_top_container);
        LinearLayout mLinearSourceSelector = view.findViewById(R.id.linear_layout_widget_source_selection);
        mLinearSourceSelector.setOnClickListener(this);
        setAllViewsInitialized(true);
        updateInfo();
        initializeLoadingTimer();
        TraceLog.exitLog();
        return view;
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
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onResume
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mFragmentLog.logOnResume();
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        setAllViewsInitialized(false);
        mRadioMetadataPresenter.stop();
        mDabPlaybackControlPresenter.stop();
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify radio metadata.
     * @param metadataInfo : metadata information.
     */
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
     * @brief Setting click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int status = CONST_INVALID_SKIP_STATUS;
        int currentIndex = mDabPlaybackControlPresenter.getDabCurrentStationPosition();
        if (view.getId() == R.id.linear_layout_next_button) {
            status = mDabPlaybackControlPresenter.skipStation(RadioConstants.Direction.DIRECTION_UP,
                    currentIndex, CONST_SKIP_SIZE);
        } else if (view.getId() == R.id.linear_layout_previous_button) {
            status = mDabPlaybackControlPresenter.skipStation(RadioConstants.Direction.DIRECTION_DOWN,
                    currentIndex, CONST_SKIP_SIZE);
        } else if (view.getId() == R.id.button_widget_preset) {
            view.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
            Intent intent = new Intent(getContext(), WidgetPopupPresetContainerActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        } else if (view.getId() == R.id.linear_layout_widget_source_selection) {
            TraceLog.log(Log.INFO, TAG, "Switching to source page");
            ((WidgetNowPlayFragment) getParentFragment()).switchToSourceFragment();
        } else {
            TraceLog.log(Log.INFO, TAG, "Event not handled");
        }
        TraceLog.log(Log.INFO, TAG, "Skip station status :" + status);
        mLogUtility.info(DabHmiLogIds.DAB_WIDGET_PLAYBACK_CONTROL_FRAGMENT_SKIP_STATION_STATUS, status);
        TraceLog.exitLog();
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
        mLogUtility.info(DabHmiLogIds.DAB_WIDGET_NOW_PLAY_RECEPTION,
                reception);
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "updateInvalidStationName reception" + reception);
        if (reception == RadioConstants.Reception.RECEPTION_LOSS_SHORT) {
            String stationName;
            if (RadioUtils.isShortLabelSupportedRegion(RadioUtils.getCountryCode())) {
                stationName = mRadioMetadataPresenter.getTunedPresetStationShortName();
            } else {
                stationName = mRadioMetadataPresenter.getTunedPresetStationName();
            }
            mLogUtility.info(DabHmiLogIds.DAB_WIDGET_NOW_PLAY_INVALID_STATION_NAME,
                    stationName);
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "updateInvalidStationName station name" + stationName);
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

    /**
     * @brief Method is used to notify band change.
     * @param sourceStateInfo : object of SourceStateInfo class.
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        mLogUtility.info(DabHmiLogIds.DAB_UNIMPLEMENTED_METHOD_LOG_CONSTANT, "onWaveBandChanged");
    }

    /**
     * @brief Method to show invalid preset fallback.
     * @param receptionStatus : Reception status.
     */
    private void showInvalidPresetFallback(int receptionStatus) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.ANTENNA_RECEPTION_SHORT_RECEPTION,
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
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "unHandled case");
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
                    if (RadioUtils.isShortLabelSupportedRegion(RadioUtils.getCountryCode())) {
                        mStationName.setText(stationInfo.getStationShortName());
                    } else {
                        if (metadataInfo.getStationInfo().getStationName() != null) {
                            mStationName.setText(stationInfo.getStationName());
                        }
                    }
                    mArtistName.setText(thirdLine);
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
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo");
            }
            TraceLog.log(Log.INFO, TAG, "mStationName " + mStationName.getText().toString());
            TraceLog.log(Log.INFO, TAG, "mArtistName " + mArtistName.getText().toString());
        } else {
            TraceLog.log(Log.INFO, TAG, "metadataInfo is null");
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
        mLogUtility.info(DabHmiLogIds.DAB_UNIMPLEMENTED_METHOD_LOG_CONSTANT, "on updateViewPager");
    }

    /**
     * @brief Method to notify media initialize.
     * @param status : Media initialise status.
     */
    @Override
    public void onMediaInitialize(boolean status) {
        mLogUtility.info(DabHmiLogIds.DAB_UNIMPLEMENTED_METHOD_LOG_CONSTANT, "on onMediaInitialize");
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        mLogUtility.info(DabHmiLogIds.DAB_UNIMPLEMENTED_METHOD_LOG_CONSTANT, "on sxmScreenNavigationEvent");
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