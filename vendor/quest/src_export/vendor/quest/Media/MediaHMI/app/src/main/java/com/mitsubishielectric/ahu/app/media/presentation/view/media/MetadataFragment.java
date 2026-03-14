/**
 * @file        MetadataFragment.java
 * @brief       This file contains the implementation of the metadata display fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Syamlal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.renderscript.Allocation;
import android.renderscript.Element;
import android.renderscript.RenderScript;
import android.renderscript.ScriptIntrinsicBlur;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Guideline;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.MediaMainActivity;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.IMediaPopupCallback;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupInfo;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.app.media.domain.model.MediaLiveModelImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IMetadataPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.MetadataPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.PlayingFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.DeviceConnectionInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Locale;

/**
 * @brief   Implementation for MetadataFragment class.
 *          MetadataFragment class contains the implementations of Media MetaDataFragment and
 *          also extends MediaBaseFragment class.
 */
public class MetadataFragment extends MediaBaseFragment implements IMetadataView,
        View.OnClickListener, TrackListDialogFragment.TrackListListener, IBasePager {

    /**
     * Variable for metadata maximum height.
     */
    public static final float META_DATA_MAX_HEIGHT = 1F;

    /**
     * Variable for metadata minimum height.
     */
    public static final float META_DATA_MIN_HEIGHT = 0.700F;
    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;
    /**
     * String to store artist-album format.
     */
    private static final String ARTIST_ALBUM_FORMAT = "%s - %s";
    /**
     * String to store title number format.
     */
    private static final String TITLE_INFO_FORMAT = "%s %d";
    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;
    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;
    /**
     * Application Context.
     */
    private Context mContext;
    /**
     * Image View to store Cover/Album art.
     */
    private ImageView mAlbumArt;
    /**
     * Text view to store source name.
     */
    private TextView mSourceName;
    /**
     * Text view to store info name.
     */
    private TextView mInfoName;
    /**
     * Text view to store track name.
     */
    private TextView mTrackName;
    /**
     * Text view to store song name.
     */
    private TextView mSongName;
    /**
     * Text view to store artist name.
     */
    private TextView mArtistName;
    /**
     * Text view to store track information.
     */
    private TextView mTrackInfo;
    /**
     * Image View to store Msp Logo.
     */
    private ImageView mMspLogo;
    /**
     * Interface for metadata presenter implementation.
     */
    private IMetadataPresenter mMetadataPresenter;

    /**
     * Linear layout for info button.
     */
    private LinearLayout mInfoLinearLayout;

    /**
     * Linear layout for  Title_top.
     */
    private LinearLayout mTitleLinearLayout;
    /**
     * Image view to indicate detailed metadata info is shown.
     */
    private ImageView mInfoButton;
    /**
     * Linear layout for close expanded information view.
     */
    private RelativeLayout mCloseRelativeLayout;
    /**
     * Image view to show empty album art information view.
     */
    private ImageView mAlbumArtPlayImage;
    /**
     * Tracks whether detailed metadata information is shown or not.
     */
    private boolean mIsDetailedInfoSelected = false;
    /**
     * Variable to store inflated view instance of track list dialog Fragment.
     */
    private TrackListDialogFragment mTrackListDialog;
    /**
     * Text view to update expanded artist name.
     */
    private TextView mExpandedArtistName;
    /**
     * Text view to update expanded title name.
     */
    private TextView mExpandedTitleName;
    /**
     * Text view to update expanded album name.
     */
    private TextView mExpandedAlbumName;
    /**
     * Text view to update expanded composer name.
     */
    private TextView mExpandedComposerName;
    /**
     * Text view to update label of the composer name.
     */
    private TextView mExpandedLabelComposerName;
    /**
     * Text view to update expanded genre name.
     */
    private TextView mExpandedGenreName;
    /**
     * Text view to update label of the genre name.
     */
    private TextView mExpandedLabelGenreName;
    /**
     * Text view to update expanded year.
     */
    private TextView mExpandedYear;
    /**
     * Text view to update expanded year label.
     */
    private TextView mExpandedLabelYear;

    /**
     * Linear layout of expanded information view .
     */
    private RelativeLayout mMetadataLayout;

    /**
     * Linear layout of metadata information view .
     */
    private LinearLayout mMetadataInfoLayout;

    /**
     * Linear layout of expanded information view .
     */
    private LinearLayout mExpandedInfoLayout;
    /**
     * Linear layout of album art click .
     */
    private LinearLayout mAlbumArtPlayLinearLayout;


    /**
     * Linear layout of expanded information view .
     */
    private RelativeLayout mAlbumArtBackGroundLayout;

    /**
     * Variable to store inflated view constant.
     */
    private View mInflatedView;

    /**
     * Bitmap to store album art of current song
     */
    @Nullable private Bitmap mBitmapAlbumArt;

    /**
     * Variable to store view of MediaMetaData
     */
    private MediaMetaData mMediaMetaData;

    /**
     * Variable to store calife metadata availablity status.
     */
    private boolean mIsMeatadataAvailable = MediaConstants.CONST_TRUE;

    /**
     * Runnable for setting album art.
     */
    private Runnable mAlbumArtUiAction;

    /**
     * Runnable for setting Msp Logo.
     */
    private Runnable mMspLogoUiAction;

    /**
     * Variable to store the album-art background thread runnable.
     */
    private Runnable mAlbumArtBackgroundAction;

    /**
     * Variable to store the msp logo background thread runnable.
     */
    private Runnable mMspLogoBackgroundAction;

    /**
     * Variable to lock album-art background thread runnable action.
     */
    private final Object mAlbumArtSyncBlock = new Object();

    /**
     * Variable to lock msp logo background thread runnable action.
     */
    private final Object mMspLogoSyncBlock = new Object();

    /**
     * Variable to store the default album-art loaded flag for projection sources.
     */
    private boolean mIsDefaultAlbumArtLoaded = false;

    /**
     * Variable to store the boolean value for info button enable/disable state.
     */
    private boolean mIsInfoEnableDisable = false;

    /**
     * Variable to store activity name
     */
    private String mTopActivity;

    /**
     * Variable to check view is created or not.
     */
    private boolean mIsAllViewsInitialized = false;

    /**
     * @brief Metadata fragment constructor.
     */
    public MetadataFragment() {
        // Required empty public constructor
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                MetadataFragment.class.getSimpleName());
        mMetadataPresenter = new MetadataPresenterImpl(this);
        initBaseFragment(mMetadataPresenter);
    }

    /**
     * @brief Fragment life cycle method onCreate
     * @param savedInstanceState : object of Bundle
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mFragmentLog.logOnCreate();
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : object of LayoutInflater.
     * @param container : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : view object.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            if (currentSource == Constants.SourceType.ALEXA && mMetadataPresenter.isAlexaLinked()) {
                mInflatedView = inflater.inflate(R.layout.fragment_media_alexa_metadata, container,
                        false);
            } else {
                mInflatedView = inflater.inflate(R.layout.fragment_media_metadata, container,
                        false);
            }
            mMetadataLayout = mInflatedView.findViewById(R.id.metadata_layout);
            mAlbumArt = mInflatedView.findViewById(R.id.iv_album_art);
            mSourceName = mInflatedView.findViewById(R.id.tv_source_name);
            mSongName = mInflatedView.findViewById(R.id.tv_song_name);
            mArtistName = mInflatedView.findViewById(R.id.tv_artist_name);
            mMspLogo = mInflatedView.findViewById(R.id.iv_msp_logo);
            mContext = mInflatedView.getContext();
            // label
            mExpandedArtistName = mInflatedView.findViewById(R.id.tv_artist_name_expanded);
            mExpandedTitleName = mInflatedView.findViewById(R.id.tv_title_expanded);
            mExpandedAlbumName = mInflatedView.findViewById(R.id.tv_album_name_expanded);
            mExpandedComposerName = mInflatedView.findViewById(R.id.tv_composer_name_expanded);
            mExpandedGenreName = mInflatedView.findViewById(R.id.tv_genre_expanded);
            mExpandedYear = mInflatedView.findViewById(R.id.tv_year_expanded);
            mMetadataInfoLayout = mInflatedView.findViewById(R.id.metadata_info_layout);
            mExpandedInfoLayout = mInflatedView.findViewById(R.id.expanded_info_layout);
            mCloseRelativeLayout = mInflatedView.findViewById(R.id.iv_close_relative_layout);
            mTrackInfo = mInflatedView.findViewById(R.id.tv_track_info);
            mInfoLinearLayout = mInflatedView.findViewById(R.id.iv_info_linear_layout);
            mInfoButton = mInflatedView.findViewById(R.id.iv_info);
            mAlbumArtPlayImage = mInflatedView.findViewById(R.id.iv_album_art_play_icon);
            mAlbumArtPlayLinearLayout = mInflatedView.findViewById(R.id.linear_layout_album_art_click);
            mAlbumArtBackGroundLayout = mInflatedView.findViewById(R.id.album_art_back_ground_layout);
            mSongName.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_unknown_track));
            mArtistName.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_unknown_artist));
            // setting the text
            mExpandedArtistName.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_dummy_artist_name_expanded));
            mExpandedTitleName.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_dummy_title_name_expanded));
            mExpandedAlbumName.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_dummy_album_name_expanded));
            mExpandedComposerName.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_dummy_composer_name_expanded));
            mExpandedGenreName.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_dummy_genre_name_expanded));
            mExpandedYear.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_dummy_year_expanded));
            TextView expandedLabelArtistName = mInflatedView
                    .findViewById(R.id.tv_artist_label_expanded);
            expandedLabelArtistName.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_label_artist_expanded));
            TextView expandedLabelTitleName = mInflatedView.findViewById(R.id.tv_title_label_expanded);
            expandedLabelTitleName.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_label_title_expanded));
            TextView expandedLabelAlbumName = mInflatedView.findViewById(R.id.tv_album_label_expanded);
            expandedLabelAlbumName.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_label_album_expanded));
            mExpandedLabelComposerName = mInflatedView
                    .findViewById(R.id.tv_composer_label_expanded);
            mExpandedLabelComposerName.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_label_composer_expanded));
            mExpandedLabelGenreName = mInflatedView.findViewById(R.id.tv_genre_label_expanded);
            mExpandedLabelGenreName.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_label_genre_expanded));
            mExpandedLabelYear = mInflatedView.findViewById(R.id.tv_year_label_expanded);
            mExpandedLabelYear.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_label_year_expanded));

            if (MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext)) {
                mInfoName = mInflatedView.findViewById(R.id.tv_info_list);
                mTrackName = mInflatedView.findViewById(R.id.tv_track_list);
                mTrackInfo.setVisibility(View.GONE);
                mInfoName.setText(MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_playing_info));
                mTrackName.setText(MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_playing_track));
            } else if (MediaUtils.isSeven(mContext)) {
                mTitleLinearLayout = mInflatedView.findViewById(R.id.linear_layout_title_top);
            } else {
                TraceLog.log(Log.INFO, TAG, "Failed to inflate view");
            }
        }
        setAllViewsInitialized(true);
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            int deviceType = mMetadataPresenter.getConnectedDeviceType(currentSource);
            Drawable defaultAlbumArt = MediaUtils.getDefaultAlbumArtImage(mContext, currentSource, deviceType);
            mAlbumArt.setImageDrawable(defaultAlbumArt);
            int indexingStatus = Constants.IndexingStatus.NOT_AVAILABLE;
            TraceLog.log(Log.INFO, TAG, "onCreateView: currentSource : " + currentSource);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_ON_CREAT_VIEW_CRNT_SRC, currentSource);
            if (currentSource != Constants.SourceType.ALEXA) {
                mAlbumArtPlayLinearLayout.setOnClickListener(this);
                if (currentSource != Constants.SourceType.AUX) {
                    MediaIndexingStatus indexingStatusObj = mMetadataPresenter.getIndexingStatus();
                    if (indexingStatusObj != null) {
                        indexingStatus = indexingStatusObj.getIndexingProgress();
                    } else {
                        TraceLog.log(Log.ERROR, TAG, "indexing Status Object is null");
                    }
                    // If current source is AUX, no need to listen close click events
                    mCloseRelativeLayout.setOnClickListener(this);
                }
                // For AUX, CONF2 tone should be heard when disabled.
                mInfoLinearLayout.setOnClickListener(this);
                configurePlayBtn(indexingStatus);
            }
            updateView();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MetadataFragment onCreateView sourceState");
        }
        TraceLog.exitLog();
        return mInflatedView;
    }

    /**
     * @brief Fragment lifecycle method onViewCreated.
     * @param view : Current fragment view.
     * @param savedInstanceState : Bundle saved instance.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        updateMetadataContainerHeight(PlayingFragment.EXPANDED_INFO_MIN_HEIGHT);
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        mFragmentLog.logOnResume();
        int currentFragment = mMetadataPresenter.getCurrentFragment();
        if (isVisible() && isAllViewsInitialized()
                && currentFragment == MediaConstants.FragmentsTag.PLAYING_FRAGMENT) {
            ((MediaMainActivity) mContext).updateAlbumArt(mBitmapAlbumArt);
        } else {
            TraceLog.log(Log.INFO, TAG, "onResume view not initialized");
        }
    }

    /**
     * @brief Fragment life cycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        mFragmentLog.logOnPause();
        if (mContext != null) {
            ((MediaMainActivity) mContext).updateAlbumArt(null);
        } else {
            TraceLog.log(Log.INFO, TAG, "onPause view not initialized");
        }
        if (MediaPopupManager.getInstance().isPopupVisible(MediaConstants.MediaPopupId.INFO_POPUP)) {
            MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.INFO_POPUP);
        }
        Handler handler = new Handler();
        handler.postDelayed(() -> {
            if (mTopActivity != null) {
                // if info popup is showing, then it should be dismissed on module switch.
                // If camera screen is opened, don'tt close info popup on returning to now playing.
                if (!mTopActivity.equalsIgnoreCase(Constants.NORMAL_RVC_ACTIVITY_NAME)) {
                    mIsDetailedInfoSelected = false;
                    handleInfoPopupVisibility();
                } else {
                    if (mIsDetailedInfoSelected) {
                        handleInfoPopupVisibility();
                    }
                }
            }
        }, Constants.TOP_ACTIVITY_UPDATE_DELAY);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_ON_PAUSE);
    }

    /**
     * @brief Fragment life cycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        clearAlbumArt();
        TraceLog.log(TAG, "onDestroy");
        setAllViewsInitialized(false);
        if (mAlbumArtBackgroundAction != null) {
            MediaLiveModelImpl.getInstance().getBackgroundThreadHandler()
                    .removeCallbacks(mAlbumArtBackgroundAction);
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_ON_DESTROY);
    }

    /**
     * @brief Method is used to notify track change.
     * @param trackInfo : metadata information.
     */
    @Override
    public void onNotifyTrackChange(TrackInfo trackInfo) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            loadTrackInfo(trackInfo);
            if (MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext)) {
                mTrackInfo.setVisibility(View.GONE);
            }
            if (MediaUtils.isTenPointOneP(mContext) && mAlbumArtBackGroundLayout != null) {
                adjustAlbumArtPositionForTpop();
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_FAILED_TO_ADD_FRAG_ON_NOTIFY_TRK_CHNG);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify indexing status.
     * @param indexingStatus : indexing status.
     */
    @Override
    public void onNotifyIndexingStatus(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            TrackInfo mediaTrackInfo = mMetadataPresenter.getCurrentTrackInfo();
            if (mediaTrackInfo != null && indexingStatus != null) {
                checkSourceAndUpdateTrackNumber(mediaTrackInfo.getCurrentTrack(),
                        mediaTrackInfo.getTotalTrack(), indexingStatus.getCount());
                int indexStatus = indexingStatus.getIndexingProgress();
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_ON_NOTIFY_INDEXING_STATUS, indexStatus);
                configurePlayBtn(indexStatus);
                managePopup(indexStatus);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MetadataFragment onNotifyIndexingStatus mediaTrackInfo");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_FAILED_TO_ADD_FRAG_ON_NOTIFY_INDEXING_STATUS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify file error in current source.
     * @param errorType : file error type.
     */
    @Override
    public void onNotifyFileError(int errorType) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Error Type" + errorType);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_ON_NOTIFY_FILE_ERR, errorType);
        if (isAllViewsInitialized()) {
            TrackInfo trackInfo = mMetadataPresenter.getCurrentTrackInfo();
            loadTrackInfo(trackInfo);
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_FAILED_TO_ADD_FRAG_ON_NOTIFY_FILE_ERR);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify device connection status.
     * @param deviceConnectInfo : device connection information.
     */
    @Override
    public void onNotifyDeviceConnection(DeviceConnectionInfo deviceConnectInfo) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
            if (sourceState != null && deviceConnectInfo != null) {
                int currentSource = sourceState.getSourceType();
                int connectedDevice = deviceConnectInfo.getSourceType();
                int connectionStatus = deviceConnectInfo.getConnectionStatus();
                TraceLog.log(Log.INFO, TAG, "connectedDevice : " + connectedDevice);
                TraceLog.log(Log.INFO, TAG, "connectionStatus : " + connectionStatus);
                TraceLog.log(Log.INFO, TAG, "onNotifyDeviceConnection: currentSource : "
                        + currentSource);
                mLogUtility.info(MediaHmiLogIds
                                .MEDIA_HMI_METADATA_FRAG_ON_NOTIFY_DEV_CONN_CONNECTED_DEV_CONN_STATUS_CRNT_SRC,
                        new Integer[]{connectedDevice, connectionStatus, currentSource});
                if (currentSource == connectedDevice) {
                    //Hide detailed metadata info if device disconnected
                    if (Constants.ConnectionStatus.CONNECTED != connectionStatus) {
                        if (mIsDetailedInfoSelected) {
                            mIsDetailedInfoSelected = MediaConstants.CONST_FALSE;
                            handleInfoPopupVisibility();
                        }
                        if (MediaUtils.isEightPointFour(mContext)
                                || MediaUtils.isTenPointOneL(mContext)) {
                            mAlbumArtPlayLinearLayout.setVisibility(View.INVISIBLE);
                            mInfoLinearLayout.setVisibility(View.INVISIBLE);
                            showHideTracksInfo(MediaConstants.CONST_FALSE, MediaConstants.CONST_TRUE);
                        }
                        int deviceType = mMetadataPresenter.getConnectedDeviceType(currentSource);
                        Drawable defaultAlbumArt = MediaUtils.getDefaultAlbumArtImage(mContext,
                                currentSource, deviceType);
                        mAlbumArt.setImageDrawable(defaultAlbumArt);
                        ((MediaMainActivity) mContext).clearAlbumArtWithDelay();
                        mBitmapAlbumArt = null;
                        clearMetadata();
                    }
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MetadataFragment onNotifyDeviceConnection sourceState");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_FAILED_TO_ADD_ON_NOTIFY_DEV_CONN);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify cover art change.
     * @param coverArtPath : cover art path information.
     */
    @Override
    public void onNotifyCoverArtPath(String coverArtPath) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            loadAlbumArt(MediaConstants.CONST_FALSE, coverArtPath);
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_FAILED_TO_ADD_ON_NOTIFY_COVER_ART_PATH);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify msp logo change.
     * @param mspLogoPath : msp Logo path information.
     */
    @Override
    public void onNotifyMspLogoPath(String mspLogoPath) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_SRC_MSP_LOGO_CHANGE, mspLogoPath);
        if (isAllViewsInitialized()) {
            loadMspLogo(mspLogoPath);
        } else {
            TraceLog.log(Log.INFO, TAG, "onNotifyMspLogoPath: Is added failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set playing fragment as current fragment after dismiss track list popup.
     */
    @Override
    public void setCurrentFragment() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Track list popup dismissed");
        mTrackListDialog = null;
        mMetadataPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_SET_CURRENT_FRAGMENT);
        SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            if (currentSource == Constants.SourceType.BTA && getActivity() != null) {
                MediaFragment mediaFragment = (MediaFragment) getActivity()
                        .getSupportFragmentManager().findFragmentByTag(MediaFragment.class.getSimpleName());
                if (mediaFragment != null) {
                    List<Fragment> fragments = mediaFragment.getChildFragmentManager().getFragments()
                            .get(MediaConstants.CONST_THREE).getChildFragmentManager().getFragments();
                    if (fragments.get(MediaConstants.INDEX_ZERO) instanceof MediaBrowseFragment) {
                        MediaBrowseFragment mediaBrowseFragment = (MediaBrowseFragment) fragments
                                .get(MediaConstants.INDEX_ZERO);
                        mediaBrowseFragment.showBrowseCategoryView();
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "TrackListFragment onClick mediaFragment");
                }
            } else {
                TraceLog.log(Log.WARN, TAG, "Source not BTA or getActivity() is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief click listeners of the class.
     * @param view : Object of view.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Detailed info status :" + mIsDetailedInfoSelected);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_ON_CLICK_IS_DETAILED_INFO_SELECTED,
                mIsDetailedInfoSelected);
        int viewId = view.getId();
        if (viewId == R.id.iv_info_linear_layout
                || viewId == R.id.iv_close_relative_layout) {
            SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
            if (sourceState != null) {
                int currentSource = sourceState.getSourceType();
                if (currentSource != Constants.SourceType.AUX) {
                    int errorType = mMetadataPresenter.getErrorStatus();
                    TraceLog.log(Log.INFO, TAG, "getErrorStatus " + errorType);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_ON_CLICK_ERR_TYPE, errorType);
                    if (errorType == Constants.ErrorStatus.NO_ERROR) {
                        if (mIsDetailedInfoSelected) {
                            mIsDetailedInfoSelected = MediaConstants.CONST_FALSE;
                        } else {
                            mIsDetailedInfoSelected = MediaConstants.CONST_TRUE;
                        }
                        if (MediaUtils.isTenPointOneP(mContext) && mAlbumArtBackGroundLayout != null) {
                            adjustAlbumArtPositionForTpop();
                        }
                        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                                || MediaUtils.isTenPointOneP(mContext)) {
                            showOrHideExpandedTrackInfoView();
                        } else {
                            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_ON_CLICK_IS_INFO_ENABLED,
                                    mIsInfoEnableDisable);
                            if (mIsInfoEnableDisable) {
                                MediaNowPlayingFragment mediaNowPlayingFragment
                                        = (MediaNowPlayingFragment) getParentFragment();
                                if (!MediaPopupManager.getInstance().isPopupVisible(
                                        MediaConstants.MediaPopupId.INFO_POPUP)) {
                                    showInfoPopup();
                                    if (mediaNowPlayingFragment != null && isAllViewsInitialized()) {
                                        mediaNowPlayingFragment.showHideTracksPopup(View.GONE);
                                        mAlbumArtPlayLinearLayout.setBackground(mContext.getResources().getDrawable(
                                                hmi.common.resources.R.drawable.app_grp_bt_1_bg, null));
                                    }
                                    handleInfoPopupBackground(MediaConstants.CONST_TRUE);
                                } else {
                                    MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.INFO_POPUP);
                                    handleInfoPopupBackground(MediaConstants.CONST_FALSE);
                                }
                            } else {
                                mMetadataPresenter.playConfirmationTone(
                                        Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
                            }
                        }
                    } else {
                        TraceLog.log(Log.INFO,
                                TAG, "Click not handled. Error in file: " + errorType);
                        mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_ON_CLICK_NOT_HANDLED_ERR, errorType);
                        mMetadataPresenter.playConfirmationTone(Constants.ConfirmationToneTypes.CONFIRMATION_TONE_2);
                    }
                } else {
                    mAlbumArtPlayImage.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
                    mMetadataPresenter.playConfirmationTone(Constants
                            .ConfirmationToneTypes.CONFIRMATION_TONE_2);
                }
            }
        } else if (viewId == R.id.linear_layout_album_art_click) {
            MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.INFO_POPUP);
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                handleInfoPopupBackground(MediaConstants.CONST_FALSE);
            }
            SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
            if (sourceState != null) {
                int currentSource = sourceState.getSourceType();
                if (currentSource != Constants.SourceType.AUX) {
                    MediaIndexingStatus indexingStatusObj = mMetadataPresenter.getIndexingStatus();
                    if (indexingStatusObj != null) {
                        int indexingStatus = indexingStatusObj.getIndexingProgress();
                        if (indexingStatus == Constants.IndexingStatus.IN_PROGRESS) {
                            showIndexingProgressPopup();
                            mMetadataPresenter.playConfirmationTone(Constants
                                    .ConfirmationToneTypes.CONFIRMATION_TONE_2);
                        } else if (indexingStatus == Constants.IndexingStatus.COMPLETED) {
                            if (currentSource == Constants.SourceType.BTA && getActivity() != null) {
                                MediaFragment mediaFragment = (MediaFragment) getActivity()
                                        .getSupportFragmentManager()
                                        .findFragmentByTag(MediaFragment.class.getSimpleName());
                                mediaFragment.setTracksPopupSelected();
                            } else {
                                TraceLog.log(Log.WARN, TAG, "Source not BTA or getActivity() is null");
                            }
                            if (MediaUtils.isEightPointFour(mContext)
                                    || MediaUtils.isTenPointOneL(mContext)) {
                                MediaNowPlayingFragment mediaNowPlayingFragment
                                        = (MediaNowPlayingFragment) getParentFragment();
                                if (mediaNowPlayingFragment != null) {
                                    showHideTracksInfo(MediaConstants.CONST_FALSE,
                                            mediaNowPlayingFragment.isVisibleTracksPopup());
                                }
                            } else {
                                if (mTrackListDialog == null) {
                                    mTrackListDialog = new TrackListDialogFragment();
                                    mMetadataPresenter.setCurrentFragment(MediaConstants
                                            .FragmentsTag.TRACK_LIST_POPUP_DIALOG_FRAGMENT);
                                    mTrackListDialog.setTrackListListener(this);
                                    getChildFragmentManager().beginTransaction().add(mTrackListDialog,
                                            TrackListDialogFragment.class.getSimpleName()).commitAllowingStateLoss();
                                } else {
                                    TraceLog.log(Log.INFO, TAG, "Track list dialog already created");
                                }
                            }
                        } else {
                            TraceLog.log(Log.INFO, TAG, "Invalid indexing status");
                        }
                    } else {
                        mMetadataPresenter.playConfirmationTone(Constants
                                .ConfirmationToneTypes.CONFIRMATION_TONE_2);
                    }
                } else {
                    mAlbumArtPlayImage.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
                    mMetadataPresenter.playConfirmationTone(Constants
                            .ConfirmationToneTypes.CONFIRMATION_TONE_2);
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "click event not handled");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_ON_CLICK_NOT_HANDLED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is to show info popup
     */
    public void showInfoPopup() {
        TraceLog.entryLog();
        int deviceType = Constants.DeviceType.NONE;
        SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            deviceType = mMetadataPresenter.getConnectedDeviceType(currentSource);
        }
        MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
        mediaPopupInfo.setPopupId(MediaConstants.MediaPopupId.INFO_POPUP);
        mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.INFO_POPUP);
        mediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_2);
        mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.NOT_CLOSEABLE);
        mediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.NO_TIMEOUT);
        mediaPopupInfo.setMediaMetaData(mMediaMetaData);
        mediaPopupInfo.setDeviceType(deviceType);
        mIsDetailedInfoSelected = true;
        MediaPopupManager.getInstance().showPopup(mediaPopupInfo, new IMediaPopupCallback() {

            /**
             * @brief Notify popup timeout.
             * @param popupId : popup Id.
             */
            @Override
            public void onPopupTimeout(int popupId) {
                TraceLog.entryLog();
                TraceLog.exitLog();
            }

            /**
             * @brief Notify popup button selected.
             * @param popupId : popup Id.
             * @param buttonId : button Id.
             */
            @Override
            public void onButtonSelected(int popupId, int buttonId) {
                TraceLog.entryLog();
                TraceLog.exitLog();
            }

            /**
             * @brief Notify popup button selected.
             * @param isVisible : info popup visibilty.
             */
            @Override
            public void isVisiblePopup(boolean isVisible) {
                MediaNowPlayingFragment mediaNowPlayingFragment = (MediaNowPlayingFragment) getParentFragment();
                TraceLog.log(Log.INFO, TAG, "showInfoPopup isVisiblePopup : " + isVisible);
                if (mediaNowPlayingFragment != null && isAllViewsInitialized()) {
                    if (isVisible) {
                        mInfoLinearLayout.setBackground(mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.app_grp_bt_1_bg_selected));
                        mediaNowPlayingFragment.showHidePlayControls(true);

                    } else {
                        mInfoLinearLayout.setBackground(mContext.getResources()
                                .getDrawable(hmi.common.resources.R.drawable.app_grp_bt_1_bg));
                        mediaNowPlayingFragment.showHidePlayControls(false);
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "isVisiblePopup view not initialized");
                }
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used when the page is selected to update Album art.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        int currentFragment = mMetadataPresenter.getCurrentFragment();
        if (isVisible() && isAllViewsInitialized()
                && currentFragment == MediaConstants.FragmentsTag.PLAYING_FRAGMENT) {
            ((MediaMainActivity) mContext).updateAlbumArt(mBitmapAlbumArt);
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                showHideTracksInfo(false, true);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onPageSelected view not initialized");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used when the page is unselected to update Album art with null.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            ((MediaMainActivity) mContext).updateAlbumArt(null);
            if (mIsDetailedInfoSelected) {
                mIsDetailedInfoSelected = false;
                handleInfoPopupVisibility();
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "onPageUnSelected view not initialized");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to update metadata view based on current source.
     */
    private void updateView() {
        TraceLog.entryLog();
        SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
        if (sourceState != null) {
            // To get media track info from service.
            TrackInfo mediaTrackInfo = mMetadataPresenter.getCurrentTrackInfo();
            // Method call to load track information
            loadTrackInfo(mediaTrackInfo);
            //load Album Art & MspLogo for Alexa
            int currentSource = sourceState.getSourceType();
            if (currentSource == Constants.SourceType.ALEXA) {
                String albumArtPath;
                String mspLogoPath;
                if (mediaTrackInfo != null && mediaTrackInfo.getMediaMetaData() != null) {
                    albumArtPath = mMetadataPresenter.getCurrentAlbumArt();
                    loadAlbumArt(MediaConstants.CONST_FALSE, albumArtPath);
                    mspLogoPath = mMetadataPresenter.getCurrentMspLogo();
                    loadMspLogo(mspLogoPath);
                }
            }
        }
        TraceLog.exitLog();

    }

    /**
     * @brief Method to update cover art play icon and its tone based on indexing status.
     * @param indexingStatus : Contains current indexing status
     */
    private void configurePlayBtn(int indexingStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_CONG_PLAY_BTN,
                "indexingStatus" + indexingStatus);
        Drawable drawable;
        if ((indexingStatus == Constants.IndexingStatus.IN_PROGRESS)
                || (indexingStatus == Constants.IndexingStatus.NOT_AVAILABLE)) {
            // Display album art play image from external apk
            if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                    || MediaUtils.isTenPointOneP(mContext)) {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_play_album_art_disabled_100);
            } else {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_play_disabled_80);
                mAlbumArtPlayLinearLayout.setEnabled(true);
                mTrackName.setTextColor(MediaUtils.getColorResource(getActivity(),
                        hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1));
            }
            if (drawable != null) {
                mAlbumArtPlayImage.setImageDrawable(drawable);
            }
            mAlbumArtPlayLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
        } else if (indexingStatus == Constants.IndexingStatus.COMPLETED) {
            // Display album art play image from external apk
            if (MediaUtils.isSeven(mContext)
                    || MediaUtils.isTenPointTwoFive(mContext)
                    || MediaUtils.isTenPointOneP(mContext)) {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_play_album_art_100);
            } else {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_play_80);
                mAlbumArtPlayLinearLayout.setEnabled(true);
                mTrackName.setTextColor(MediaUtils.getColorResource(getActivity(),
                        hmi.common.resources.R.color.color_app_grp_bt_1_active_fg_text_color_1));
            }
            if (drawable != null) {
                mAlbumArtPlayImage.setImageDrawable(drawable);
            }
            mAlbumArtPlayLinearLayout.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
        } else {
            TraceLog.log(Log.INFO, TAG, "configurePlayBtn indexingStatus" + indexingStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for updating the title of the track.
     * @param trackInfo : Media track information.
     * @return String : title of the song.
     */
    private String updateTitleName(TrackInfo trackInfo) {
        TraceLog.entryLog();
        String titleName = MediaConstants.UNKNOWN_METADATA;
        if (trackInfo == null) {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MetadataFragment updateTitleName trackInfo");
        } else {
            mMediaMetaData = trackInfo.getMediaMetaData();
            if (mMediaMetaData == null) {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "MetadataFragment updateTitleName mediaMetaData");
            } else {
                titleName = MediaUtils.getTruncatedString(mMediaMetaData.getAlbumSongName());
                TraceLog.log(Log.INFO, TAG, "Metadata titleName: " + titleName);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_TITLE_NAME_GET_ALBUM_SONG_NAME,
                        titleName);
                if (titleName == null
                        || titleName.equals(MediaConstants.UNKNOWN_METADATA)
                        || titleName.equals(MediaConstants.EMPTY_STRING)) {
                    String songUrl = mMediaMetaData.getSongUrl();
                    if (songUrl != null) {
                        titleName = MediaUtils.getFileNameFromUrl(songUrl);
                    }
                }
            }
        }
        TraceLog.log(Log.INFO, TAG, "Title: " + titleName);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_TITLE_NAME, titleName);
        TraceLog.exitLog();
        return titleName;
    }

    /**
     * @brief Method for updating the artist and album name of the track.
     * @param mediaMetaData : Media track metadata.
     * @return String : artistAlbumName.
     */
    private String updateArtistAndAlbumName(MediaMetaData mediaMetaData) {
        TraceLog.entryLog();

        // fetch default value of unknown album from external apk;
        final String unknownArtist = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_textview_unknown_artist);
        final String unknownAlbum = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_textview_unknown_album);
        SourceStateInfo sourceStateInfo = mMetadataPresenter.getCurrentSourceState();
        String artistName = MediaUtils.getTruncatedString(mediaMetaData.getArtist());
        TraceLog.log(Log.INFO, TAG, "artistName: " + artistName);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_ARTIST_NAME, artistName);
        if (TextUtils.isEmpty(artistName) || artistName.equals(MediaConstants.UNKNOWN_METADATA)) {
            artistName = unknownArtist;
        }

        String albumName = MediaUtils.getTruncatedString(mediaMetaData.getAlbumName());
        TraceLog.log(Log.INFO, TAG, "albumName: " + albumName);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_ALBUM_NAME, albumName);
        if (TextUtils.isEmpty(albumName) || albumName.equals(MediaConstants.UNKNOWN_METADATA)) {
            albumName = unknownAlbum;
        }

        String artistAlbumName = getResourceString(hmi.common.resources.R.string.media_textview_unknown_metadata);

        if (!(artistName.equals(unknownArtist) && albumName.equals(unknownAlbum))) {
            // Follow the framework: Artist – Album
            if (sourceStateInfo != null && Constants.SourceType.ALEXA == sourceStateInfo.getSourceType()) {
                if (artistName.trim().length() <= 0 && albumName.trim().length() > 0) {
                    artistAlbumName = albumName;
                } else if (artistName.trim().length() > 0 && albumName.trim().length() <= 0) {
                    artistAlbumName = artistName;
                } else if (artistName.trim().length() <= 0) {
                    artistAlbumName = artistName;
                } else {
                    artistAlbumName = String.format(Locale.ENGLISH, ARTIST_ALBUM_FORMAT, artistName, albumName);
                }
            } else {
                artistAlbumName = String.format(Locale.ENGLISH, ARTIST_ALBUM_FORMAT, artistName, albumName);
            }
        }

        TraceLog.log(Log.INFO, TAG, "artistAlbumName: " + artistAlbumName);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_ARTIST_ALBUM_NAME, artistAlbumName);
        TraceLog.exitLog();
        return artistAlbumName;
    }

    /**
     * @brief Method to update BT HMI when no metadata/device name is available
     */
    private void updateDeviceFriendlyName() {
        TraceLog.entryLog();
        SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            String btDeviceName = mMetadataPresenter.getDeviceName(Constants.SourceType.BTA);
            int deviceType = mMetadataPresenter.getConnectedDeviceType(currentSource);
            if (mMetadataPresenter.isProjection(sourceState.getSourceType())) {
                mSongName.setText(MediaUtils.getSourceNameUpdate(mContext, currentSource, deviceType));
            } else if ((sourceState.getSourceType() == Constants.SourceType.BTA)) {
                if (btDeviceName != null && !btDeviceName.equals(Constants.DEFAULT_DEVICE_NAME)
                        && !btDeviceName.isEmpty()) {
                    mSongName.setText(MediaUtils.unicodeWrap(btDeviceName));
                } else {
                    mSongName.setText(MediaUtils.getSourceNameUpdate(mContext, currentSource, deviceType));
                    mSourceName.setText(MediaConstants.EMPTY_STRING);
                }
                if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                    mSourceName.setText(MediaConstants.EMPTY_STRING);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "condition not satisfied");
            }
            mArtistName.setText(MediaConstants.EMPTY_STRING);
            mExpandedTitleName.setText(MediaConstants.EMPTY_STRING);
            mExpandedArtistName.setText(MediaConstants.EMPTY_STRING);
            mExpandedAlbumName.setText(MediaConstants.EMPTY_STRING);
            mExpandedComposerName.setText(MediaConstants.EMPTY_STRING);
            mExpandedGenreName.setText(MediaConstants.EMPTY_STRING);
            mExpandedYear.setText(MediaConstants.EMPTY_STRING);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for clearing meta data for sources other than Alexa.
     */
    private void clearMetadata() {
        TraceLog.entryLog();
        mMediaMetaData = null;
        mSourceName.setText(MediaConstants.EMPTY_STRING);
        mSongName.setText(MediaConstants.EMPTY_STRING);
        mTrackInfo.setText(MediaConstants.EMPTY_STRING);
        mArtistName.setText(MediaConstants.EMPTY_STRING);
        mExpandedTitleName.setText(MediaConstants.EMPTY_STRING);
        mExpandedArtistName.setText(MediaConstants.EMPTY_STRING);
        mExpandedAlbumName.setText(MediaConstants.EMPTY_STRING);
        mExpandedComposerName.setText(MediaConstants.EMPTY_STRING);
        mExpandedGenreName.setText(MediaConstants.EMPTY_STRING);
        mExpandedYear.setText(MediaConstants.EMPTY_STRING);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for clearing Alexa meta data.
     */
    private void clearAlexaMetadata() {
        TraceLog.entryLog();
        mMediaMetaData = null;
        mSongName.setText(MediaConstants.EMPTY_STRING);
        mArtistName.setText(MediaConstants.EMPTY_STRING);
        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            mSourceName.setText(MediaConstants.EMPTY_STRING);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Sets the Album cover art.
     * @param isDefaultAlbumArt : To load default cover or not.
     * @param albumArtPath : Album art path
     */
    private void loadAlbumArt(final boolean isDefaultAlbumArt, String albumArtPath) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "isDefaultAlbumArt = ["
                + isDefaultAlbumArt + "], albumArtPath = [" + albumArtPath + "]");
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_LOAD_ALBUM_ART_IS_DEFAULT, isDefaultAlbumArt);
        SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
        mInflatedView.removeCallbacks(mAlbumArtUiAction);
        if (mAlbumArtBackgroundAction != null) {
            MediaLiveModelImpl.getInstance().getBackgroundThreadHandler()
                    .removeCallbacks(mAlbumArtBackgroundAction);
        }
        setProjectionEmptyAlbumArt(albumArtPath, sourceState);
        mAlbumArtBackgroundAction = () -> {
            synchronized (mAlbumArtSyncBlock) {
                if (isAllViewsInitialized() && (mInflatedView != null)) {
                    boolean isEmptyAlbumArt = true;
                    mInflatedView.removeCallbacks(mAlbumArtUiAction);
                    mBitmapAlbumArt = null;
                    if (!isDefaultAlbumArt) {
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_LOAD_ALBUM_ART_PATH, albumArtPath);
                        final String newAlbumArtPath = albumArtPath;
                        if (newAlbumArtPath != null && !TextUtils.isEmpty(newAlbumArtPath.trim())) {
                            isEmptyAlbumArt = handleAlbumArt(newAlbumArtPath, isEmptyAlbumArt);
                        }
                    }
                    if ((mBitmapAlbumArt == null || isEmptyAlbumArt)) {
                        if (sourceState != null) {
                            int currentSource = sourceState.getSourceType();
                            int deviceType = mMetadataPresenter.getConnectedDeviceType(currentSource);
                            Drawable defaultAlbumArt = MediaUtils.getDefaultAlbumArtImage(mContext,
                                    currentSource, deviceType);
                            mInflatedView.removeCallbacks(mAlbumArtUiAction);
                            mAlbumArtUiAction = () -> {
                                mAlbumArt.setImageDrawable(defaultAlbumArt);
                                clearAlbumArt();
                            };
                            mInflatedView.post(mAlbumArtUiAction);
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "MetadataFragment loadAlbumArt sourceState");
                        }
                    }
                }
            }
        };
        MediaLiveModelImpl.getInstance().getBackgroundThreadHandler()
                .post(mAlbumArtBackgroundAction);
        mIsDefaultAlbumArtLoaded = true;
        TraceLog.exitLog();
    }

    /**
     * @brief Sets the Msp Logo
     * @param mspLogoPath : Msp Logo path
     */
    public void loadMspLogo(String mspLogoPath) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "mspLogoPath" + mspLogoPath);
        mInflatedView.removeCallbacks(mMspLogoUiAction);
        if (mMspLogoBackgroundAction != null) {
            MediaLiveModelImpl.getInstance().getBackgroundThreadHandler()
                    .removeCallbacks(mMspLogoBackgroundAction);
        }
        mMspLogoBackgroundAction = () -> {
            synchronized (mMspLogoSyncBlock) {
                if (isAllViewsInitialized()) {
                    if (mspLogoPath != null && !TextUtils.isEmpty(mspLogoPath.trim())) {
                        handleMspLogo(mspLogoPath);
                    } else {
                        mInflatedView.removeCallbacks(mMspLogoUiAction);
                        mMspLogoUiAction = () -> {
                            mMspLogo.setVisibility(View.GONE);
                            if (MediaUtils.isSeven(mContext)) {
                                mTitleLinearLayout.setVisibility(View.VISIBLE);
                            }
                        };
                        mInflatedView.post(mMspLogoUiAction);
                    }
                }
            }
        };
        MediaLiveModelImpl.getInstance().getBackgroundThreadHandler()
                .post(mMspLogoBackgroundAction);
        TraceLog.exitLog();
    }

    /**
     * @brief For all projection source after source switch will show empty album-art.
     * @param albumArtPath : album-art path.
     * @param sourceState : source state.
     */
    private void setProjectionEmptyAlbumArt(String albumArtPath, SourceStateInfo sourceState) {
        TraceLog.entryLog();
        if (!mIsDefaultAlbumArtLoaded && albumArtPath != null && !TextUtils.isEmpty(albumArtPath.trim())
                && sourceState != null
                && (sourceState.getSourceType() == Constants.SourceType.AA_PROJECTION
                || sourceState.getSourceType() == Constants.SourceType.CP_PROJECTION
                || sourceState.getSourceType() == Constants.SourceType.CL_PROJECTION)) {
            mAlbumArt.setImageDrawable(null);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update track list view.
     */
    public void updateTrackListView() {
        TraceLog.entryLog();
        if (mTrackListDialog != null && mTrackListDialog.isAdded()) {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDT_TRK_LIST_VIEW,
                    "updateTrackListView");
            mTrackListDialog.addTrackListView();
        } else {
            TraceLog.log(Log.INFO, TAG, "updateTrackListView Track list dialog not created");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle update album-art.
     * @param newAlbumArtPath : album art path.
     * @return isEmptyAlbumArt.
     */
    private boolean handleAlbumArt(String newAlbumArtPath, boolean isEmptyAlbumArt) {
        TraceLog.log(Log.INFO, TAG, "HMI AlbumArt" + newAlbumArtPath);
        Uri albumArtPathUri = Uri.parse(newAlbumArtPath);
        TraceLog.log(Log.INFO, TAG, "HMI albumArtPathUri" + albumArtPathUri);
        try {
            Bitmap myBitmap;
            if (albumArtPathUri != null && isAllViewsInitialized()) {
                myBitmap = MediaStore.Images.Media.getBitmap(mContext.getContentResolver(),
                        albumArtPathUri);
                TraceLog.log(Log.INFO, TAG, "HMImyBitmap get");
                if (myBitmap != null) {
                    isEmptyAlbumArt = false;
                    mBitmapAlbumArt = blur(myBitmap);
                    if (mInflatedView != null) {
                        mInflatedView.removeCallbacks(mAlbumArtUiAction);
                        mAlbumArtUiAction = () -> {
                            if (isAllViewsInitialized()) {
                                new Handler(Looper.getMainLooper()).post(new Runnable() {
                                    @Override
                                    public void run() {
                                        mAlbumArt.setImageBitmap(null);
                                        mAlbumArt.postInvalidate();
                                        mAlbumArt.setImageBitmap(myBitmap);
                                    }
                                });
                                showFullScreenAlbumArt(true);
                            }
                        };
                        mInflatedView.post(mAlbumArtUiAction);
                    }
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "MetaDataFragment handleAlbumArt");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "handleAlbumArt failed");
            }
        } catch (FileNotFoundException e) {
            TraceLog.exceptionLog("FileNotFoundException: ", e);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_LOAD_ALBUM_ART_EXCEPTN, e.getMessage());
        } catch (IOException e) {
            TraceLog.exceptionLog("IOException: ", e);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_LOAD_ALBUM_ART_EXCEPTN, e.getMessage());
        }
        return isEmptyAlbumArt;
    }

    /**
     * @brief Method to handle update msp logo.
     * @param newMspLogoPath : msp logo path.
     */
    public void handleMspLogo(String newMspLogoPath) {
        Uri mspLogoPathUri = Uri.parse(newMspLogoPath);
        TraceLog.log(Log.INFO, TAG, "HMI mspLogPathUri" + mspLogoPathUri);
        try {
            Bitmap myBitmap;
            if (mspLogoPathUri != null && isAllViewsInitialized()) {
                myBitmap = MediaStore.Images.Media.getBitmap(mContext.getContentResolver(),
                        mspLogoPathUri);
                TraceLog.log(Log.INFO, TAG, "HMImyBitmap get");
                if (myBitmap != null) {
                    if (mInflatedView != null) {
                        mInflatedView.removeCallbacks(mMspLogoUiAction);
                        mMspLogoUiAction = () -> {
                            if (isAllViewsInitialized()) {
                                mMspLogo.setVisibility(View.VISIBLE);
                                if (MediaUtils.isSeven(mContext)) {
                                    mTitleLinearLayout.setVisibility(View.GONE);
                                }
                                mMspLogo.setImageBitmap(myBitmap);
                            }
                        };
                        mInflatedView.post(mMspLogoUiAction);
                    }
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "MetaDataFragment handleMspLogo");
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "handleMspLogo failed");
            }
        } catch (FileNotFoundException e) {
            TraceLog.exceptionLog("FileNotFoundException: ", e);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_LOAD_MSP_LOGO_EXCEPTN, e.getMessage());
        } catch (IOException e) {
            TraceLog.exceptionLog("IOException: ", e);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_LOAD_MSP_LOGO_EXCEPTN, e.getMessage());
        }
    }


    /** @brief to blur the bitmap image
     * @param image : image
     * @return Bitmap : blurred image
     */
    public Bitmap blur(Bitmap image) {
        Bitmap outputBitmap = null;
        Bitmap converted = image;
        if (image != null) {
            Bitmap.Config config = image.getConfig();
            if (!(config == Bitmap.Config.ALPHA_8 || config == Bitmap.Config.ARGB_4444
                    || config == Bitmap.Config.ARGB_8888 || config == Bitmap.Config.RGB_565)) {
                config = Bitmap.Config.ARGB_8888;
                converted = Bitmap.createBitmap(converted.copy(config, true));
            }
            outputBitmap = Bitmap.createBitmap(converted.copy(config, true));
            final RenderScript renderScript = RenderScript.create(mContext);
            Allocation tmpIn = Allocation.createFromBitmap(renderScript, converted);
            Allocation tmpOut = Allocation.createFromBitmap(renderScript, outputBitmap);

            //Intrinsic Gausian blur filter
            ScriptIntrinsicBlur theIntrinsic = ScriptIntrinsicBlur.create(renderScript, Element.U8_4(renderScript));
            theIntrinsic.setRadius(MediaConstants.ALBUM_ART_BLUR_RADIUS);
            theIntrinsic.setInput(tmpIn);
            theIntrinsic.forEach(tmpOut);
            tmpOut.copyTo(outputBitmap);
            tmpOut.destroy();
            tmpIn.destroy();
        }
        return outputBitmap;
    }

    /**
     * @brief Method to  display fullscreen album art
     * @param isFromLoadAlbumArt : flag to check if request is maid from load album-art.
     */
    private void showFullScreenAlbumArt(boolean isFromLoadAlbumArt) {
        TraceLog.entryLog();
        int currentFragment = mMetadataPresenter.getCurrentFragment();
        int topActivity = mMetadataPresenter.getTopActivity();
        boolean showAlbumArt = topActivity == Constants.ScreenName.MEDIA
                && isAllViewsInitialized() && currentFragment == MediaConstants.FragmentsTag.PLAYING_FRAGMENT;
        String message = "currentFragment: " + currentFragment
                + " topActivity : " + topActivity
                + " isFromLoadAlbumArt : " + isFromLoadAlbumArt
                + " showAlbumArt : " + showAlbumArt;
        TraceLog.log(Log.INFO, TAG, message);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_SHOW_FULL_SCREEN_ALBUM_ART,
                message);
        if ((!isFromLoadAlbumArt && showAlbumArt)
                || (isFromLoadAlbumArt && showAlbumArt && mBitmapAlbumArt != null)) {
            if (isAllViewsInitialized()) {
                ((MediaMainActivity) mContext).updateAlbumArtWithDelayForMedia(mBitmapAlbumArt,
                        isFromLoadAlbumArt);
            } else {
                TraceLog.log(Log.INFO, TAG, "showFullScreenAlbumArt failed");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief clear stored album art
     */
    private void clearAlbumArt() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_CLR_ALBUM_ART);
        if (isAllViewsInitialized()) {
            mBitmapAlbumArt = null;
            ((MediaMainActivity) mContext).updateAlbumArtWithDelayForMedia(null,
                    false);
        } else {
            TraceLog.log(Log.INFO, TAG, "clearAlbumArt view not initialized");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load drawable to info button.
     * @param isInfoEnabled : load enabled/disabled info icon.
     * @return drawable : resource image.
     */
    private Drawable loadInfoDrawable(boolean isInfoEnabled) {
        TraceLog.entryLog();
        Drawable drawable;
        if (MediaUtils.isEightPointFour(mContext)) {
            if (isInfoEnabled) {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_info_40);
            } else {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_info_disabled_40);
            }
        } else {
            if (isInfoEnabled) {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_info_64);
            } else {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_info_disabled_64);
            }
        }
        TraceLog.entryLog();
        return drawable;
    }

    /**
     * @brief To display track information retrieved from media service.
     * @param trackInfo : track information.
     */
    private void loadTrackInfo(TrackInfo trackInfo) {
        TraceLog.entryLog();
        boolean isClearAlbumArt = true;
        mIsMeatadataAvailable = MediaConstants.CONST_TRUE;
        SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            if (currentSource != Constants.SourceType.ALEXA) {
                mInfoLinearLayout.setVisibility(View.VISIBLE);
            }
            TraceLog.log(Log.INFO, TAG, "loadTrackInfo: currentSource : " + currentSource);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_LOAD_TRK_INFO_CRNT_SRC, currentSource);
            int connectionStatus = mMetadataPresenter.getConnectionStatus(currentSource);
            TraceLog.log(Log.INFO, TAG, "connectionStatus : " + connectionStatus);
            TraceLog.log(Log.INFO, TAG, "trackInfo" + trackInfo);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_LOAD_TRK_INFO_CONN_STATUS, connectionStatus);
            if (trackInfo != null) {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_LOAD_TRK_INFO, trackInfo.toString());
            }
            if (connectionStatus != Constants.ConnectionStatus.CONNECTED
                    && currentSource != Constants.SourceType.ALEXA) {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_LOAD_TRK_INFO_FAILED);
                clearMetadata();
            } else if (currentSource == Constants.SourceType.AUX) {

                // Fetch and display source name text from external apk.
                mSourceName.setText(MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_aux_textview_metadata_source_name));
                // Fetch and display song name text from external apk.
                mSongName.setText(MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_aux_textview_metadata_song_name));
                // Fetch and display artist name text from external apk.
                mArtistName.setText(MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_aux_textview_metadata_artist_name));
                Drawable drawable;
                // Display album art image from external apk
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_media_auxiliary_cover_img);
                if (drawable != null) {
                    Drawable finalDrawable = drawable;
                    new Handler().post(() -> mAlbumArt.setImageDrawable(finalDrawable));
                }
                // Display info button image from external apk
                drawable = loadInfoDrawable(MediaConstants.CONST_FALSE);
                if (drawable != null) {
                    mInfoButton.setImageDrawable(drawable);
                }
                mInfoLinearLayout.setBackground(null);
                mInfoLinearLayout.setSoundEffectsEnabled(false);
                mTrackInfo.setVisibility(View.INVISIBLE);
            } else {
                // Update the current source name
                int deviceType = Constants.DeviceType.NONE;
                if (mMetadataPresenter.isProjectionSupportedSource(currentSource)) {
                    deviceType = mMetadataPresenter.getConnectedDeviceType(currentSource);
                }
                if (currentSource != Constants.SourceType.ALEXA && (MediaUtils.isSeven(mContext)
                        || MediaUtils.isTenPointTwoFive(mContext) || MediaUtils.isTenPointOneP(mContext))) {
                    String sourceName = MediaUtils.getSourceNameUpdate(mContext, currentSource, deviceType);
                    TraceLog.log(Log.INFO, TAG, "currentSource : " + currentSource);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_LOAD_TRK_INFO_UPDATE_CRNT_SRC,
                            currentSource);
                    mSourceName.setText(sourceName);
                }

                int fileError = mMetadataPresenter.getErrorStatus();
                TraceLog.log(Log.INFO, TAG, "fileError type : " + fileError);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_LOAD_TRK_INFO_FILE_ERR_TYPE, fileError);

                if (fileError == Constants.ErrorStatus.NO_ERROR) {
                    if (sourceState.getSourceType() != Constants.SourceType.ALEXA) {
                        mInfoLinearLayout.setSoundEffectsEnabled(true);
                    }
                    if ((sourceState.getSourceType() == Constants.SourceType.BTA)
                        || mMetadataPresenter.isProjection(sourceState.getSourceType())) {
                        if (MediaUtils.getMetaDataStatus(trackInfo)) {
                            updateDeviceFriendlyName();
                            mMediaMetaData = null;
                            if (trackInfo != null) {
                                updateTrackNumber(trackInfo.getCurrentTrack(), trackInfo.getTotalTrack());
                            } else {
                                updateTrackNumber(MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
                            }
                            loadAlbumArt(MediaConstants.CONST_TRUE, MediaConstants.EMPTY_STRING);
                            return;
                        }
                    }
                    if (trackInfo == null || trackInfo.getMediaMetaData() == null) {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "MetadataFragment loadTrackInfo trackInfo");
                        if (currentSource != Constants.SourceType.ALEXA) {
                            clearMetadata();
                        } else {
                            clearAlexaMetadata();
                        }
                    } else {
                        updateTrackDetails(trackInfo, currentSource, deviceType);
                        String albumArtPath;
                        if (deviceType != Constants.DeviceType.MTP) {
                            if (currentSource != Constants.SourceType.ALEXA) {
                                albumArtPath = mMetadataPresenter.getCurrentAlbumArt();
                                loadAlbumArt(MediaConstants.CONST_FALSE, albumArtPath);
                            }
                        } else {
                            // get cover art path after a small delay in case of MTP
                            final Handler handler = new Handler();
                            handler.postDelayed(() -> {
                                String mtpAlbumArtPath = mMetadataPresenter.getCurrentAlbumArt();
                                loadAlbumArt(MediaConstants.CONST_FALSE, mtpAlbumArtPath);
                            }, MediaConstants.DELAY_FOR_MTP_ALBUM_ART_LOAD);
                        }
                        isClearAlbumArt = false;
                        handleInfoPopupVisibility();
                        if ((MediaUtils.isEightPointFour(mContext)
                                || MediaUtils.isTenPointOneL(mContext))
                                && currentSource != Constants.SourceType.ALEXA) {
                            int tracksVisibility = View.VISIBLE;
                            SourceStateInfo sourceStateInfo = mMetadataPresenter.getCurrentSourceState();
                            if (sourceStateInfo != null && (sourceStateInfo.getSourceType()
                                    == Constants.SourceType.AA_PROJECTION
                                    || sourceStateInfo.getSourceType() == Constants.SourceType.CL_PROJECTION)) {
                                tracksVisibility = View.INVISIBLE;
                            }
                            mAlbumArtPlayImage.setVisibility(tracksVisibility);
                            mAlbumArtPlayLinearLayout.setVisibility(tracksVisibility);
                        }
                    }
                } else if (fileError == Constants.ErrorStatus.STOP_STATE_ERROR
                        || ((fileError == Constants.ErrorStatus.UNKNOWN)
                        && (deviceType == Constants.DeviceType.IPOD))) {
                    updateDeviceErrorStatus(currentSource, fileError);
                } else if (fileError == Constants.ErrorStatus.PRESS_PLAY_MESSAGE) {
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_LOAD_TRK_INFO_PRESS_PLY);
                    if (currentSource == Constants.SourceType.BTA) {
                        if ((MediaUtils.isEightPointFour(mContext)
                                || MediaUtils.isTenPointOneL(mContext))) {
                            mSourceName.setText(MediaConstants.EMPTY_STRING);
                        }
                        mArtistName.setText(MediaConstants.EMPTY_STRING);
                        mSongName.setText(MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_bt_textview_error_press_play));
                    }
                } else if (fileError == Constants.ErrorStatus.FILE_READING_ERROR
                        && deviceType == Constants.DeviceType.MTP) {
                    updateFileReadingErrorStatus(currentSource);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Update file not supported error");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_LOAD_TRK_INFO_FILE_NOT_SUPPORT);
                    updateFileErrorStatus(currentSource);
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MetadataFragment loadTrackInfo sourceState");
        }
        if (isClearAlbumArt) {
            clearAlbumArt();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Update the track details.
     * @param trackInfo : current track information.
     * @param sourceType : source type
     * @param deviceType : device type
     */
    private void updateTrackDetails(TrackInfo trackInfo, int sourceType, int deviceType) {
        TraceLog.entryLog();

        //fetch the song name
        String songName = updateTitleName(trackInfo);
        songName = MediaUtils.getTruncatedString(songName);
        TraceLog.log(Log.INFO, TAG, "songName:" + songName);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_TRK_DETAILS_SONG_NAME, songName);
        SourceStateInfo sourceStateInfo = mMetadataPresenter.getCurrentSourceState();
        if (sourceStateInfo != null && Constants.SourceType.ALEXA == sourceStateInfo.getSourceType()) {
            final String unknownMetadata = getResourceString(
                    hmi.common.resources.R.string.media_textview_unknown_metadata);
            if (songName == null || songName.isEmpty()
                    || songName.equals(MediaConstants.UNKNOWN_METADATA)) {
                songName = unknownMetadata;
            }
        }
        //set song name
        mSongName.setText(MediaUtils.unicodeWrap(songName));
        // Get media meta data from track info.
        mMediaMetaData = trackInfo.getMediaMetaData();
        if ((MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                || MediaUtils.isTenPointOneP(mContext)) && sourceType != Constants.SourceType.ALEXA) {
            String artistAlbumName = updateArtistAndAlbumName(mMediaMetaData);
            TraceLog.log(Log.INFO, TAG, "artistAlbumName: " + artistAlbumName);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_TRK_DETAILS_ARTIST_ALBUM_NAME,
                    artistAlbumName);
            mArtistName.setText(MediaUtils.unicodeWrap(artistAlbumName));
        }

        //Changing source name to Artist name in Eight point four screens
        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)
                || sourceType == Constants.SourceType.ALEXA) {
            final String unknownMetadata = getResourceString(
                    hmi.common.resources.R.string.media_textview_unknown_metadata);
            String artistName = MediaUtils.getTruncatedString(mMediaMetaData.getArtist());
            String albumName = MediaUtils.getTruncatedString(mMediaMetaData.getAlbumName());
            if (artistName == null || artistName.isEmpty()
                    || artistName.equals(MediaConstants.UNKNOWN_METADATA)) {
                artistName = unknownMetadata;
            }
            mSourceName.setText(MediaUtils.unicodeWrap(artistName));
            if (albumName == null || albumName.isEmpty()
                    || albumName.equals(MediaConstants.UNKNOWN_METADATA)) {
                albumName = unknownMetadata;
            }
            mArtistName.setText(MediaUtils.unicodeWrap(albumName));
            if (sourceStateInfo != null && Constants.SourceType.ALEXA != sourceStateInfo.getSourceType()) {
                Drawable drawable;
                if (MediaUtils.getMetaDataStatus(trackInfo)) {
                    //Info button to disabled when no fields are available #CACDF-46529
                    drawable = loadInfoDrawable(MediaConstants.CONST_FALSE);
                    if (drawable != null) {
                        mInfoButton.setImageDrawable(drawable);
                        setInfoButtonState(false);
                    }
                    mIsMeatadataAvailable = false;
                    //Changing Song name to CarLife when current device type projection carlife
                    if (deviceType == Constants.DeviceType.PROJECTION_WIRED_CL) {
                        mSongName.setText(getResourceString(hmi.common.resources.R
                                .string.media_textview_carlife_no_metadata));
                        mSourceName.setText(MediaConstants.EMPTY_STRING);
                        mArtistName.setText(MediaConstants.EMPTY_STRING);
                    }
                } else {
                    drawable = loadInfoDrawable(MediaConstants.CONST_TRUE);
                    if (drawable != null) {
                        mInfoButton.setImageDrawable(drawable);
                        setInfoButtonState(true);
                    }
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "not 8.4");
        }
        if (sourceStateInfo != null && Constants.SourceType.ALEXA != sourceStateInfo.getSourceType()) {
            //update the track number
            updateTrackNumber(trackInfo.getCurrentTrack(), trackInfo.getTotalTrack());
            //Set expanded view song name
            mExpandedTitleName.setText(MediaUtils.unicodeWrap(songName));
            //Update expanded track info view
            updateExpandedTrackInfo(mMediaMetaData, sourceType, deviceType);
        }
        TraceLog.exitLog();
    }

    /**
     *  @brief Function to check source and update the track number.
     *  @param currentTrack : currentTrack
     *  @param totalTrack : totalTrack
     *  @param count : count
     */
    private void checkSourceAndUpdateTrackNumber(int currentTrack, int totalTrack, int count) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDT_TRK_NO,
                "ct" + currentTrack + " count: " + count + "totalTrack" + totalTrack);
        SourceStateInfo currentSourceState = mMetadataPresenter.getCurrentSourceState();
        if (currentSourceState != null) {
            int sourceType = currentSourceState.getSourceType();
            if (sourceType == Constants.SourceType.BTA || isIdevicePlaying(sourceType)) {
                updateTrackNumber(currentTrack, totalTrack);
            } else if (sourceType != Constants.SourceType.ALEXA) {
                updateTrackNumber(currentTrack, count);
            } else {
                TraceLog.log(Log.INFO, TAG, "Invalid source");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Update the track number.
     * @param currentTrack : current track information.
     * @param totalTrack : total track information.
     */
    private void updateTrackNumber(int currentTrack, int totalTrack) {
        TraceLog.entryLog();
        // Set current and total track information
        if ((currentTrack <= Constants.DEFAULT_INT_VALUE_ZERO) || (totalTrack <= Constants.DEFAULT_INT_VALUE_ZERO)
                || MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            mTrackInfo.setVisibility(View.GONE);
        } else {
            String trackNumberFormat = MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.media_textview_total_song_count);
            String trackNumberInfo = String.format(trackNumberFormat, currentTrack, totalTrack);
            if (!MediaUtils.isTenPointOneP(mContext)) {
                mTrackInfo.setVisibility(View.VISIBLE);
            }

            mTrackInfo.setText(trackNumberInfo);
        }
        TraceLog.log(Log.INFO, TAG, "currentTrack: " + currentTrack);
        TraceLog.log(Log.INFO, TAG, "totalTrack: " + totalTrack);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_TRK_NUM_CRNT_TRACK, currentTrack);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_TRK_NUM_TOTAL_TRACK, totalTrack);
        TraceLog.exitLog();
    }

    /**
     * @brief Update the file error status message.
     * @param currentSource : current source.
     */
    private void updateFileErrorStatus(int currentSource) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_UPDATE_FILE_ERROR_NOT_SUPPORT, currentSource);
        clearMetadataDetails(currentSource);
        loadAlbumArt(MediaConstants.CONST_TRUE, MediaConstants.EMPTY_STRING);
        // Update files not supported status message
        final String errorMessage = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_textview_file_not_supported);
        mSongName.setText(errorMessage);
        MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
        mediaPopupInfo.setPopupId(MediaConstants.MediaPopupId.FILE_ERROR);
        mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.BUTTONLESS);
        mediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_3);
        mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.NOT_CLOSEABLE);
        mediaPopupInfo.setPopupTitle(errorMessage);
        mediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.FIVE_SEC_TIMEOUT);
        mediaPopupInfo.setButtonText(new String[]{});
        MediaPopupManager.getInstance().showPopup(mediaPopupInfo, new IMediaPopupCallback() {

            /**
             * @brief Notify popup timeout
             * @param popupId : popup Id
             */
            @Override
            public void onPopupTimeout(int popupId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "updateFileErrorStatus  POPUP_ID :" + popupId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_FILE_ERR_ON_POPUP_TIMEOUT_ID, popupId);
                TraceLog.exitLog();
            }

            /**
             * @brief Notify popup button selected
             * @param popupId : popup Id
             * @param buttonId : button Id
             */
            @Override
            public void onButtonSelected(int popupId, int buttonId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "updateFileErrorStatus POPUP ID :" + popupId);
                TraceLog.log(Log.INFO, TAG, "updateFileErrorStatus BUTTON ID :" + buttonId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_FILE_ERR_POPUP_ID_BTN_ID,
                        new Integer[]{popupId, buttonId});
                TraceLog.exitLog();
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Update the file reading error status message.
     * @param currentSource : current source.
     */
    private void updateFileReadingErrorStatus(int currentSource) {
        TraceLog.entryLog();
        clearMetadataDetails(currentSource);
        loadAlbumArt(MediaConstants.CONST_TRUE, MediaConstants.EMPTY_STRING);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_UPDATE_FILE_ERROR_READING, currentSource);
        final String errorMessage = MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_text_file_reading_error);
        mSongName.setText(errorMessage);
        MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
        mediaPopupInfo.setPopupId(MediaConstants.MediaPopupId.FILE_READING_ERROR);
        mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.BUTTONLESS);
        mediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_3);
        mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.NOT_CLOSEABLE);
        mediaPopupInfo.setPopupTitle(errorMessage);
        mediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.FIVE_SEC_TIMEOUT);
        mediaPopupInfo.setButtonText(new String[]{});
        MediaPopupManager.getInstance().showPopup(mediaPopupInfo, new IMediaPopupCallback() {

            /**
             * @brief Notify popup timeout
             * @param popupId : popup Id
             */
            @Override
            public void onPopupTimeout(int popupId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "updateFileReadingErrorStatus POPUP_ID :" + popupId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_FILE_READING_ERR_ON_POPUP_TIMEOUT_ID,
                        popupId);
                TraceLog.exitLog();
            }

            /**
             * @brief Notify popup button selected
             * @param popupId : popup Id
             * @param buttonId : button Id
             */
            @Override
            public void onButtonSelected(int popupId, int buttonId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "updateFileReadingErrorStatus POPUP ID :" + popupId);
                TraceLog.log(Log.INFO, TAG, "updateFileReadingErrorStatus BUTTON ID :" + buttonId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_FILE_READING_ERR_POPUP_ID_BTN_ID,
                        new Integer[]{popupId, buttonId});
                TraceLog.exitLog();
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Update the device error status message.
     * @param currentSource : current source.
     */
    private void updateDeviceErrorStatus(int currentSource, int errorCode) {
        TraceLog.entryLog();
        clearMetadataDetails(currentSource);
        loadAlbumArt(MediaConstants.CONST_TRUE, MediaConstants.EMPTY_STRING);
        // Update Error status message
        String errorMessage = null;
        switch (errorCode) {
            case Constants.ErrorStatus.STOP_STATE_ERROR:
            case Constants.ErrorStatus.UNKNOWN:
                errorMessage = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.text_stop_state_error);
                break;
            default:
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_DEV_ERR_STATUS_DEFAULT_NOT_HANDLED);
                break;
        }
        TraceLog.log(Log.INFO, TAG, "error message" + errorMessage);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_DEV_ERR_STATUS_MSG, errorMessage);
        mSongName.setText(errorMessage);
        TraceLog.exitLog();
    }

    /**
     * @brief Clears the metadata and cover art for error cases.
     * @param currentSource : current source
     */
    private void clearMetadataDetails(int currentSource) {
        TraceLog.entryLog();
        if (mIsDetailedInfoSelected) {
            mIsDetailedInfoSelected = false;
            handleInfoPopupVisibility();
        }
        clearMetadata();
        // Gray out info button
        // Display info button image from external apk
        Drawable drawable = loadInfoDrawable(MediaConstants.CONST_FALSE);
        if (drawable != null) {
            mInfoButton.setImageDrawable(drawable);
            if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
                setInfoButtonState(false);
            } else {
                mInfoLinearLayout.setSoundEffectsEnabled(false);
            }
        }
        // Update the current source name
        int deviceType = mMetadataPresenter.getConnectedDeviceType(currentSource);
        if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                || MediaUtils.isTenPointOneP(mContext)) {
            String sourceName = MediaUtils.getSourceNameUpdate(mContext, currentSource, deviceType);
            TraceLog.log(Log.INFO, TAG, "currentSource : " + currentSource);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_CLEAR_METADATA_CRNT_SRC, currentSource);
            mSourceName.setText(sourceName);
        }
        // Set current and total track information
        TrackInfo trackInfo = mMetadataPresenter.getCurrentTrackInfo();
        if (currentSource != Constants.SourceType.ALEXA) {
            if (trackInfo != null) {
                updateTrackNumber(trackInfo.getCurrentTrack(), trackInfo.getTotalTrack());
            } else {
                updateTrackNumber(MediaConstants.CONST_ZERO, MediaConstants.CONST_ZERO);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show or hide expanded track info view.
     * @param mediaMetaData : media metadata.
     * @param sourceType : source type
     * @param deviceType : device type
     */
    private void updateExpandedTrackInfo(MediaMetaData mediaMetaData, int sourceType, int deviceType) {
        TraceLog.entryLog();
        if (mediaMetaData == null) {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "MetadataFragment updateExpandedTrackInfo mediaMetaData");
        } else {
            // Display unknown meta-data text from external apk
            final String unknownMetadata = getResourceString(
                    hmi.common.resources.R.string.media_textview_unknown_metadata);
            String artistName = MediaUtils.getTruncatedString(mediaMetaData.getArtist());
            if (artistName == null || artistName.isEmpty()
                    || artistName.equals(MediaConstants.UNKNOWN_METADATA)) {
                artistName = unknownMetadata;
            }
            TraceLog.log(Log.INFO, TAG, "artistName: " + artistName);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_EXPANDED_TRK_INFO_ARTIST_NAME, artistName);
            mExpandedArtistName.setText(MediaUtils.unicodeWrap(artistName));

            String albumName = MediaUtils.getTruncatedString(mediaMetaData.getAlbumName());
            if (albumName == null || albumName.isEmpty()
                    || albumName.equals(MediaConstants.UNKNOWN_METADATA)) {
                albumName = unknownMetadata;
            }
            TraceLog.log(Log.INFO, TAG, "albumName: " + albumName);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_UPDATE_EXPANDED_TRK_INFO_ALBUM_NAME, albumName);
            mExpandedAlbumName.setText(MediaUtils.unicodeWrap(albumName));

            if (deviceType != Constants.DeviceType.PROJECTION_WIRELESS_AA
                    && deviceType != Constants.DeviceType.PROJECTION_WIRED_AA) {
                String composerName = MediaUtils.getTruncatedString(mediaMetaData.getComposer());
                if (composerName == null || composerName.isEmpty()
                        || composerName.equals(MediaConstants.UNKNOWN_METADATA)) {
                    composerName = unknownMetadata;
                }
                TraceLog.log(Log.INFO, TAG, "composerName: " + composerName);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_EXPANDED_TRK_INFO_COMPOSER_NAME, composerName);
                mExpandedComposerName.setText(MediaUtils.unicodeWrap(composerName));

                String genreName = MediaUtils.getTruncatedString(mediaMetaData.getGenre());
                if (genreName == null || genreName.isEmpty()
                        || genreName.equals(MediaConstants.UNKNOWN_METADATA)) {
                    genreName = unknownMetadata;
                }
                TraceLog.log(Log.INFO, TAG, "genreName: " + genreName);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_EXPANDED_TRK_INFO_GENDER_NAME, genreName);
                mExpandedGenreName.setText(MediaUtils.unicodeWrap(genreName));
            } else {
                mExpandedComposerName.setVisibility(View.INVISIBLE);
                mExpandedLabelComposerName.setVisibility(View.INVISIBLE);
                mExpandedGenreName.setVisibility(View.INVISIBLE);
                mExpandedLabelGenreName.setVisibility(View.INVISIBLE);
                mExpandedLabelYear.setVisibility(View.INVISIBLE);
                mExpandedYear.setVisibility(View.INVISIBLE);
            }

            //Year metadata need not be displayed for projection sources and ipod
            if (((sourceType == Constants.SourceType.USB1 || sourceType == Constants.SourceType.USB2)
                    && (deviceType == Constants.DeviceType.MSC || deviceType == Constants.DeviceType.MTP))
                    || sourceType == Constants.SourceType.BTA) {
                String year = MediaUtils.getTruncatedString(mediaMetaData.getYear());
                if (year == null || year.isEmpty()
                        || year.equals(MediaConstants.UNKNOWN_METADATA)) {
                    year = unknownMetadata;
                }
                TraceLog.log(Log.INFO, TAG, "year: " + year);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_EXPANDED_TRK_INFO_YEAR, year);
                mExpandedYear.setText(MediaUtils.unicodeWrap(year));
                mExpandedLabelYear.setVisibility(View.VISIBLE);
                mExpandedYear.setVisibility(View.VISIBLE);
            } else {
                mExpandedLabelYear.setVisibility(View.INVISIBLE);
                mExpandedYear.setText(MediaConstants.EMPTY_STRING);
                mExpandedYear.setVisibility(View.INVISIBLE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show or hide expanded track information view.
     */
    private void showOrHideExpandedTrackInfoView() {
        TraceLog.entryLog();
        if (mIsDetailedInfoSelected) {
            mMetadataInfoLayout.setVisibility(View.INVISIBLE);
            mExpandedInfoLayout.setVisibility(View.VISIBLE);
            mCloseRelativeLayout.setVisibility(View.VISIBLE);
            mAlbumArtPlayLinearLayout.setVisibility(View.INVISIBLE);
            mAlbumArtPlayImage.setVisibility(View.INVISIBLE);
            // Display info button image from external apk
            mInfoLinearLayout.setVisibility(View.INVISIBLE);
            if (!MediaUtils.isTenPointOneP(mContext)) {
                updateMetadataContainerHeight(PlayingFragment.EXPANDED_INFO_MAX_HEIGHT);
                updateMetadataHeight(META_DATA_MIN_HEIGHT);
            }
        } else {
            mMetadataInfoLayout.setVisibility(View.VISIBLE);
            mExpandedInfoLayout.setVisibility(View.INVISIBLE);
            int tracksVisibility = View.VISIBLE;
            SourceStateInfo sourceStateInfo = mMetadataPresenter.getCurrentSourceState();
            if (sourceStateInfo != null && (sourceStateInfo.getSourceType() == Constants.SourceType.AA_PROJECTION
                    || sourceStateInfo.getSourceType() == Constants.SourceType.CL_PROJECTION)) {
                tracksVisibility = View.INVISIBLE;
            }
            if (!MediaUtils.isTenPointOneP(mContext)) {
                mAlbumArtPlayImage.setVisibility(tracksVisibility);
                mAlbumArtPlayLinearLayout.setVisibility(tracksVisibility);
            }
            mCloseRelativeLayout.setVisibility(View.INVISIBLE);
            // Display info button image from external apk
            Drawable drawable = loadInfoDrawable(MediaConstants.CONST_TRUE);
            if (mIsMeatadataAvailable) {
                mInfoButton.setImageDrawable(drawable);
                mInfoLinearLayout.setVisibility(View.VISIBLE);
            }
            if (!MediaUtils.isTenPointOneP(mContext)) {
                updateMetadataContainerHeight(PlayingFragment.EXPANDED_INFO_MIN_HEIGHT);
                updateMetadataHeight(META_DATA_MAX_HEIGHT);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method call to show popup while indexing not complete
     */
    private void showIndexingProgressPopup() {
        MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
        mediaPopupInfo.setPopupId(MediaConstants.MediaPopupId.BROWSE_LOADING);
        mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.ONE_BUTTON);
        mediaPopupInfo.setPriority(MediaConstants.MediaPriority.CATEGORY_3);
        mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.NOT_CLOSEABLE);
        mediaPopupInfo.setPopupTitle(MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.media_text_popup_title_browse));
        mediaPopupInfo.setPopupMessage(MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.media_text_popup_body_browse));
        mediaPopupInfo.setTimeout(MediaConstants.MediaPopupTimeout.DEFAULT_TIMEOUT);
        mediaPopupInfo.setButtonText(new String[]{MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.media_text_popup_ok)});
        MediaPopupManager.getInstance().showPopup(mediaPopupInfo, new IMediaPopupCallback() {

            /**
             * @brief Notify popup timeout
             * @param popupId : popup Id
             */
            @Override
            public void onPopupTimeout(int popupId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "showIndexingProgressPopup POPUP_ID :" + popupId);
                TraceLog.exitLog();
            }

            /**
             * @brief Notify popup button selected
             * @param popupId : popup Id.
             * @param buttonId : button Id.
             */
            @Override
            public void onButtonSelected(int popupId, int buttonId) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "showIndexingProgressPopup POPUP ID :" + popupId);
                TraceLog.log(Log.INFO, TAG, "showIndexingProgressPopup BUTTON ID :" + buttonId);
                if (popupId == MediaConstants.MediaPopupId.BROWSE_LOADING) {
                    if (buttonId == MediaConstants.MediaPopupButtonId.SINGLE_BUTTON) {
                        TraceLog.log(Log.INFO, TAG, "OK button pressed");
                    }
                    MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.BROWSE_LOADING);
                }
                TraceLog.exitLog();
            }
        });
    }

    /**
     * @brief  Method to get the String value.
     * @param  stringId : string id.
     * @return String : string value of the resource name.
     */
    @NonNull
    private String getResourceString(int stringId) {
        TraceLog.entryLog();
        String text = "";
        try {
            text = MediaUtils.getStringResource(mContext, stringId);
        } catch (NoSuchFieldError noSuchFieldError) {
            TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, noSuchFieldError);
        }
        TraceLog.exitLog();
        return text;
    }

    /**
     * @brief  Method to get the Image value.
     * @param  imageId : image id.
     * @return drawable : resource image.
     */
    @Nullable
    private Drawable getResourceImage(int imageId) {
        TraceLog.entryLog();
        Drawable drawable;
        try {
            drawable = MediaUtils.getImageResource(mContext,
                    imageId);
        } catch (NoSuchFieldError nameException) {
            TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, nameException);
            drawable = null;
        }
        TraceLog.exitLog();
        return drawable;
    }

    /**
     * @brief Method to identify loading popup needs to remove or not.
     * @param indexStatus : Contains current indexing status.
     */
    private void managePopup(int indexStatus) {
        TraceLog.entryLog();
        if (indexStatus == Constants.IndexingStatus.COMPLETED) {
            MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.BROWSE_LOADING);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the background of the tracks info.
     * @param isVisibleInfo : boolean true/false.
     * @param isVisibleTrack : boolean true/false.
     */
    public void showHideTracksInfo(boolean isVisibleInfo, boolean isVisibleTrack) {
        TraceLog.entryLog();
        SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
        if (isAllViewsInitialized() && sourceState != null) {
            int currentSource = sourceState.getSourceType();
            MediaNowPlayingFragment mediaNowPlayingFragment = (MediaNowPlayingFragment) getParentFragment();
            if (mediaNowPlayingFragment != null && mContext != null
                    && currentSource != Constants.SourceType.ALEXA) {
                mediaNowPlayingFragment.showHideTracksPopup(
                        isVisibleTrack ? View.GONE : View.VISIBLE);
                mediaNowPlayingFragment.showHidePlayControls(
                        isVisibleTrack ? MediaConstants.CONST_FALSE : MediaConstants.CONST_TRUE);
                if (mediaNowPlayingFragment.isVisibleTracksPopup()) {
                    mAlbumArtPlayLinearLayout.setBackground(mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.app_grp_bt_1_bg_selected, null));
                } else {
                    mAlbumArtPlayLinearLayout.setBackground(mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.app_grp_bt_1_bg, null));
                }
                if (isVisibleInfo) {
                    mInfoLinearLayout.setBackground(mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.app_grp_bt_1_bg_selected, null));
                } else {
                    setInfoButtonEnableOrDisable();
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the background of the tracks info.
     */
    public void updateTrackInfoBackground() {
        TraceLog.entryLog();
        SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
        if (isAllViewsInitialized() && sourceState != null) {
            int currentSource = sourceState.getSourceType();
            MediaNowPlayingFragment mediaNowPlayingFragment = (MediaNowPlayingFragment) getParentFragment();
            if (mediaNowPlayingFragment != null && mContext != null
                    && currentSource != Constants.SourceType.ALEXA) {
                boolean isVisibleTrack = mediaNowPlayingFragment.isVisibleTracksPopup();
                boolean isVisibleInfo = MediaPopupManager.getInstance().isPopupVisible(
                        MediaConstants.MediaPopupId.INFO_POPUP);
                mediaNowPlayingFragment.showHidePlayControls(
                        (isVisibleTrack || isVisibleInfo) ? MediaConstants.CONST_TRUE : MediaConstants.CONST_FALSE);
                if (isVisibleTrack) {
                    mAlbumArtPlayLinearLayout.setBackground(mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.app_grp_bt_1_bg_selected, null));
                } else {
                    mAlbumArtPlayLinearLayout.setBackground(mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.app_grp_bt_1_bg, null));
                }
                if (isVisibleInfo) {
                    mInfoLinearLayout.setBackground(mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.app_grp_bt_1_bg_selected, null));
                } else {
                    setInfoButtonEnableOrDisable();
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "mediaNowPlayingFragment is not added");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Metadata fragment is not added");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the metadata container height.
     * @param heightPercent : Height percentage of the meta data layout.
     */
    private void updateMetadataContainerHeight(float heightPercent) {
        MediaNowPlayingFragment mediaNowPlayingFragment = (MediaNowPlayingFragment) getParentFragment();
        if (mediaNowPlayingFragment != null) {
            mediaNowPlayingFragment.updateMetadataHeight(heightPercent);
            mediaNowPlayingFragment.updatePlayControlContainer(View.VISIBLE);
        } else {
            TraceLog.log(Log.INFO, TAG, "Playing fragment is not added to the current activity");
        }
    }

    /**
     * @brief Method to update the metadata layout height.
     * @param heightPercent : Height percentage of the meta data layout.
     */
    private void updateMetadataHeight(float heightPercent) {
        Guideline metadataHeight = mInflatedView.findViewById(R.id.guideline_metadata_bottom);
        if (metadataHeight != null) {
            ConstraintLayout.LayoutParams params = (ConstraintLayout.LayoutParams) metadataHeight.getLayoutParams();
            params.guidePercent = heightPercent;
            metadataHeight.post(() -> metadataHeight.setLayoutParams(params));
        } else {
            TraceLog.log(Log.INFO, TAG, "View not initialized...");
        }
    }

    /**
     * @brief Method to update the position of album art.
     */
    private void adjustAlbumArtPositionForTpop() {
        TraceLog.entryLog();
        int marginTop
                = (mIsDetailedInfoSelected)
                ? (int) getResources().getDimension(R.dimen.now_playing_margin_top_info)
                :   (int) getResources().getDimension(R.dimen.now_playing_margin_top);
        int marginStart
                = (mIsDetailedInfoSelected)
                ? (int) getResources().getDimension(R.dimen.now_playing_margin_start_info)
                :   (int) getResources().getDimension(R.dimen.now_playing_margin_start);
        ConstraintLayout.LayoutParams relativeParams =
                (ConstraintLayout.LayoutParams) mAlbumArtBackGroundLayout.getLayoutParams();
        relativeParams.setMarginStart(marginStart);
        relativeParams.topMargin = marginTop;
        mAlbumArtBackGroundLayout.setLayoutParams(relativeParams);
        TraceLog.entryLog();
    }

    /**
     * @brief Method to find whether touch area is within tracks icon layout.
     * @param x : x position.
     * @param y : y position.
     * @return boolean : position of touch area.
     */
    public boolean isOnTrackButtonTouch(int x, int y) {
        TraceLog.entryLog();
        boolean position = false;
        if (isAllViewsInitialized()) {
            Rect viewRect = new Rect();
            if (mAlbumArtPlayLinearLayout != null) {
                mAlbumArtPlayLinearLayout.getGlobalVisibleRect(viewRect);
            }
            if (viewRect.contains(x, y)) {
                position = true;
            }
        }
        TraceLog.log(Log.INFO, TAG, "Touch area is within tracks icon layout " + position);
        TraceLog.exitLog();
        return position;
    }

    /**
     * @brief Method to find whether touch area is within info icon layout.
     * @param x : x position.
     * @param y : y position.
     * @return boolean : position of touch area.
     */
    public boolean isOnInfoButtonTouch(int x, int y) {
        TraceLog.entryLog();
        boolean position = false;
        if (isAllViewsInitialized()) {
            Rect viewRect = new Rect();
            if (mInfoLinearLayout != null) {
                mInfoLinearLayout.getGlobalVisibleRect(viewRect);
            }
            if (viewRect.contains(x, y)) {
                position = true;
            }
        }
        TraceLog.log(Log.INFO, TAG, "Touch area is within info icon layout " + position);
        TraceLog.exitLog();
        return position;
    }

    /**
     * @brief Method to handle info popup visibility.
     */
    private void handleInfoPopupVisibility() {
        TraceLog.entryLog();
        SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
        if (sourceState != null && sourceState.getSourceType() != Constants.SourceType.AUX
                && sourceState.getSourceType() != Constants.SourceType.ALEXA) {
            if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                    || MediaUtils.isTenPointOneP(mContext)) {
                showOrHideExpandedTrackInfoView();
            } else {
                TraceLog.log(Log.INFO, TAG,
                        "handleInfoPopupVisibility mIsDetailedInfoSelected : "
                                + mIsDetailedInfoSelected);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_INFO_POPUP_VISIBILTY,
                        mIsDetailedInfoSelected);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_METADATA_FRAG_ON_CLICK_IS_INFO_ENABLED,
                        mIsInfoEnableDisable);
                if (mIsDetailedInfoSelected && mIsInfoEnableDisable) {
                    showInfoPopup();
                    handleInfoPopupBackground(MediaConstants.CONST_TRUE);
                } else {
                    MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.INFO_POPUP);
                    handleInfoPopupBackground(MediaConstants.CONST_FALSE);
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Source state is null or source is Aux Or Alexa");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle info popup background.
     * @param isInfoVisible : Visibility of info icon.
     */
    public void handleInfoPopupBackground(boolean isInfoVisible) {
        TraceLog.entryLog();
        SourceStateInfo sourceState = mMetadataPresenter.getCurrentSourceState();
        if (isAllViewsInitialized() && sourceState != null) {
            int currentSource = sourceState.getSourceType();
            TraceLog.log(Log.INFO, TAG, "handleInfoPopupBackground  isVisibleInfo : " + isInfoVisible);
            MediaNowPlayingFragment mediaNowPlayingFragment = (MediaNowPlayingFragment) getParentFragment();
            if (mediaNowPlayingFragment != null && mContext != null
                    && currentSource != Constants.SourceType.ALEXA) {
                if (isInfoVisible) {
                    mInfoLinearLayout.setBackground(mContext.getResources()
                            .getDrawable(hmi.common.resources.R.drawable.app_grp_bt_1_bg_selected, null));
                    mediaNowPlayingFragment.showHidePlayControls(MediaConstants.CONST_TRUE);
                } else {
                    setInfoButtonEnableOrDisable();
                    if (!mediaNowPlayingFragment.isVisibleTracksPopup()) {
                        mediaNowPlayingFragment.showHidePlayControls(MediaConstants.CONST_FALSE);
                    }
                    mIsDetailedInfoSelected = false;
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update top application change event.
     * @param topActivity : top Activity
     */
    @Override
    public void notifyTopActivityChange(String topActivity) {
        TraceLog.entryLog();
        if (isAllViewsInitialized() && topActivity != null) {
            mTopActivity = topActivity;
            showFullScreenAlbumArt(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update info button state.
     * @param isEnabled : top Activity
     */
    private void setInfoButtonState(boolean isEnabled) {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            if (isEnabled) {
                mIsInfoEnableDisable = true;
                mInfoLinearLayout.setBackground(mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.app_grp_bt_1_bg, null));
                mInfoName.setTextColor(MediaUtils.getColorResource(getActivity(),
                        hmi.common.resources.R.color.color_app_grp_bt_1_active_fg_text_color_1));
                mInfoLinearLayout.setSoundEffectsEnabled(true);
            } else {
                mIsInfoEnableDisable = false;
                mInfoLinearLayout.setBackground(mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.app_grp_bt_1_bg_disabled, null));
                mInfoName.setTextColor(MediaUtils.getColorResource(getActivity(),
                        hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1));
                mInfoLinearLayout.setSoundEffectsEnabled(false);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "setInfoButtonState  failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update info button.
     */
    public void setInfoButtonEnableOrDisable() {
        TraceLog.entryLog();
        if (isAllViewsInitialized()) {
            if (mIsInfoEnableDisable) {
                mInfoLinearLayout.setBackground(mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.app_grp_bt_1_bg, null));
                mInfoLinearLayout.setSoundEffectsEnabled(true);
            } else {
                mInfoLinearLayout.setBackground(mContext.getResources()
                        .getDrawable(hmi.common.resources.R.drawable.app_grp_bt_1_bg_disabled, null));
                mInfoLinearLayout.setSoundEffectsEnabled(false);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "setInfoButtonEnableOrDisable  failed");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to check device is idevice
     * @param sourceType : source type
     * @return : idevice playing status
     */
    private boolean isIdevicePlaying(int sourceType) {
        boolean status = false;
        int deviceType = mMetadataPresenter.getConnectedDeviceType(sourceType);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_TRK_LIST_IS_IDEVICE,
                "isIdevicePlaying Device: " + deviceType);
        if (deviceType == Constants.DeviceType.IPOD
                || deviceType == Constants.DeviceType.PROJECTION_WIRELESS_CP
                || deviceType == Constants.DeviceType.PROJECTION_WIRED_CP) {
            status = true;
        }
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_TRK_LIST_IS_IDEVICE,
                "isIdevicePlaying status: " + status);
        return status;
    }

    /**
     * @brief Method to set status of view is created or not.
     * @param  status : status of view creation
     */
    private void setAllViewsInitialized(boolean status) {
        TraceLog.entryLog();
        mIsAllViewsInitialized = status;
        TraceLog.log(Log.INFO, TAG, "mIsAllViewsInitialized: " + mIsAllViewsInitialized);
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
        TraceLog.exitLog();
        return (isAdded() && mIsAllViewsInitialized);
    }
}
