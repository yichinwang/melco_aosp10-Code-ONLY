/**
 * @file        StatusMessageFragment.java
 * @brief       This file contains the implementation of the status/error message display fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sangeetha
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.IMediaPopupCallback;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupInfo;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.popup.MediaPopupManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IStatusMessagePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.StatusMessagePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.PlayingFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaMetaData;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.TrackInfo;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Locale;

/**
 * @brief Implementation for StatusMessageFragment class.
 *          StatusMessageFragment class contains the implementations of Media StatusMessageFragment
 *          and also extends MediaBaseFragment class.
 */
public class StatusMessageFragment extends MediaBaseFragment implements IStatusMessageView,
        View.OnClickListener {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * String to store track format.
     */
    private static final String TRACK_INFO_FORMAT = "(%02d of %02d)";

    /**
     * String to store reading-device format.
     */
    private static final String READING_DEVICE_FORMAT = "%s %s";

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
     * Interface for status message presenter implementation.
     */
    private IStatusMessagePresenter mStatusMessagePresenter;

    /**
     * Image View to store Cover/Album art.
     */
    private ImageView mAlbumArt;

    /**
     * Text view to store source name.
     */
    private TextView mSourceName;

    /**
     * View to store Get Started button
     */
    private LinearLayout mGetStartedButton;

    /**
     * Text view to store status message.
     */
    private TextView mStatusMessage;

    /**
     * Text view to store status message from title field for Alexa.
     */
    private TextView mStatusTitle;

    /**
     * Text view to store status message from artist field for Alexa.
     */
    private TextView mStatusArtist;

    /**
     * Text view to store status message from album field for Alexa.
     */
    private TextView mStatusAlbum;

    /**
     * Text view to store track count information.
     */
    private TextView mTrackCount;

    /**
     * Variable to check view is created or not.
     */
    private boolean mIsAllViewsInitialized = false;

    /**
     * Image view to indicate detailed metadata info is shown.
     */
    private ImageView mInfoButton;

    /**
     * Variable to store inflated view context.
     */
    private View mInflatedView;

    /**
     * @brief StatusMessage fragment constructor.
     */
    public StatusMessageFragment() {
        // Required empty public constructor
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                StatusMessageFragment.class.getSimpleName());
        mStatusMessagePresenter = new StatusMessagePresenterImpl(this);
        initBaseFragment(mStatusMessagePresenter);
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
     * @param  inflater : object of LayoutInflater.
     * @param  container : object of ViewGroup.
     * @param  savedInstanceState : object of Bundle.
     * @return View : view object.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        SourceStateInfo sourceState = mStatusMessagePresenter.getCurrentSourceState();
        if (sourceState != null) {
            int sourceType = sourceState.getSourceType();
            if (sourceType == Constants.SourceType.ALEXA && !mStatusMessagePresenter.isAlexaLinked()) {
                mInflatedView = inflater.inflate(R.layout.fragment_media_alexa_status_message, container,
                        false);
                mAlbumArt = mInflatedView.findViewById(R.id.image_album_art);
                mStatusTitle = mInflatedView.findViewById(R.id.alexa_status_title);
                mStatusArtist = mInflatedView.findViewById(R.id.alexa_status_artist);
                mStatusAlbum = mInflatedView.findViewById(R.id.alexa_status_album);
                mGetStartedButton = mInflatedView.findViewById(R.id.get_started_button);
                mGetStartedButton.setOnClickListener(this);
                mContext = mInflatedView.getContext();
            } else {
                mInflatedView = inflater.inflate(R.layout.fragment_media_status_message,
                        container, false);
                mStatusMessage = mInflatedView.findViewById(R.id.text_status_message);
                mAlbumArt = mInflatedView.findViewById(R.id.image_album_art);
                mStatusTitle = mInflatedView.findViewById(R.id.alexa_status_title);
                mStatusArtist = mInflatedView.findViewById(R.id.alexa_status_artist);
                mStatusAlbum = mInflatedView.findViewById(R.id.alexa_status_album);
                mStatusMessage.setText(MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_textview_default_song));

                mContext = mInflatedView.getContext();
                if (MediaUtils.isSeven(mContext) || MediaUtils.isTenPointTwoFive(mContext)
                        || MediaUtils.isTenPointOneP(mContext)) {
                    mSourceName = mInflatedView.findViewById(R.id.text_source_name);
                    mTrackCount = mInflatedView.findViewById(R.id.text_track_info);
                    mInfoButton = mInflatedView.findViewById(R.id.image_info);
                    //set text
                    if (MediaUtils.getCurrentUsbPresence() == Constants.UsbPresence.USB_1) {
                        mSourceName.setText(MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_ipod_textview_metadata_source_name));
                    } else {
                        mSourceName.setText(MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_usb_textview_metadata_source_name_one));
                    }
                    mTrackCount.setText(MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_textview_total_song_count));
                    mInfoButton.setOnClickListener(this);
                    ImageView ivTracksIcon = mInflatedView.findViewById(R.id.iv_status_msg_album_art_play_icon);
                    if (ivTracksIcon != null) {
                        if (sourceType == Constants.SourceType.AA_PROJECTION
                                || sourceType == Constants.SourceType.CP_PROJECTION
                                || sourceType == Constants.SourceType.CL_PROJECTION) {
                            ivTracksIcon.setVisibility(View.INVISIBLE);
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "screen size not seven inch");
                }
            }
            updateView();
        }
        setAllViewsInitialized(true);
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
        MediaNowPlayingFragment mediaNowPlayingFragment = (MediaNowPlayingFragment) getParentFragment();
        SourceStateInfo sourceState = mStatusMessagePresenter.getCurrentSourceState();
        if (mediaNowPlayingFragment != null && sourceState != null) {
            int currentSource = sourceState.getSourceType();
            if (currentSource != Constants.SourceType.ALEXA) {
                mediaNowPlayingFragment.updateMetadataHeight(PlayingFragment.EXPANDED_INFO_MIN_HEIGHT);
                mediaNowPlayingFragment.updatePlayControlContainer(View.VISIBLE);
            } else {
                mediaNowPlayingFragment.updateMetadataHeight(PlayingFragment.EXPANDED_INFO_MAX_HEIGHT);
                mediaNowPlayingFragment.updatePlayControlContainer(View.INVISIBLE);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Playing fragment is not added to the current activity");
        }
    }

    /**
     * @brief Android lifecycle function onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        TraceLog.log(Log.INFO, TAG, "onDestroy");
        setAllViewsInitialized(false);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_STATUS_MSG_FRAG_ON_DESTROY);
    }

    /**
     * @brief Android lifecycle function onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        if (viewId == R.id.image_info) {
            // Click event is to be handled but no action since grayed out
            TraceLog.log(Log.INFO, TAG, "Click event handled. No action to be done");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_STATUS_MSG_FRAG_ON_CLICK_EVNT_HANDLED_NO_ACTN_TO_BE_DONE);
        } else if (viewId == R.id.get_started_button) {
            mStatusMessagePresenter.getStartedButtonActivated();
        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_STATUS_MSG_FRAG_ON_CLICK_EVNT_NOT_HANDLED);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method to update status message view.
     */
    public void updateView() {
        TraceLog.entryLog();
        SourceStateInfo currentSourceStatus = mStatusMessagePresenter.getCurrentSourceState();
        if (currentSourceStatus != null) {
            int sourceStatus = currentSourceStatus.getSourceStatus();
            int sourceType = currentSourceStatus.getSourceType();
            TraceLog.log(Log.INFO, TAG, "sourceStatus : " + sourceStatus);
            TraceLog.log(Log.INFO, TAG, "sourceType : " + sourceType);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_STATUS_MSG_FRAG_UPDATE_VIEW_SRC_STATUS_SRC_TYPE,
                    new Integer[]{sourceStatus, sourceType});
            int deviceType = mStatusMessagePresenter.getLastAttachedDeviceType(sourceType);
            TraceLog.log(Log.INFO, TAG, "deviceType : " + deviceType);

            // Update default cover art for the source
            Drawable albumArt = MediaUtils.getDefaultAlbumArtImage(mContext, sourceType, deviceType);
            mAlbumArt.setImageDrawable(albumArt);
            // Update the current status/error message of the source
            updateStatusMessage(sourceStatus, sourceType);
            if (sourceType != Constants.SourceType.ALEXA && (MediaUtils.isSeven(mContext)
                    || MediaUtils.isTenPointTwoFive(mContext) || MediaUtils.isTenPointOneP(mContext))) {
                // Update the current source name
                String sourceName = MediaUtils.getSourceNameUpdate(mContext, sourceType, deviceType);
                mSourceName.setText(sourceName);
                Drawable drawable;
                // Display info button image from external apk
                try {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_info_disabled_64);
                } catch (NoSuchFieldError nameException) {
                    TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, nameException);
                    drawable = null;
                }
                mInfoButton.setImageDrawable(drawable);
            }

        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "StatusMessageFragment updateView currentSourceStatus");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify track change.
     * @param trackInfo : metadata information.
     */
    @Override
    public void onNotifyTrackChange(TrackInfo trackInfo) {
        TraceLog.entryLog();
        SourceStateInfo sourceState = mStatusMessagePresenter.getCurrentSourceState();
        if (sourceState != null) {
            int currentSource = sourceState.getSourceType();
            if (isAllViewsInitialized() && currentSource == Constants.SourceType.ALEXA) {
                updateAlexaStatusMessage(trackInfo);
            } else {
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_STATUS_MSG_FRAG_FAILED_TO_ADD_FRAG_ON_NOTIFY_TRK_CHNG);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Setting the current source status message.
     * @param sourceStatus : Current source status.
     * @param sourceType : Current source type.
     */
    private void updateStatusMessage(int sourceStatus, int sourceType) {
        TraceLog.entryLog();
        String statusMessage = MediaConstants.EMPTY_STRING;
        int connStatus = mStatusMessagePresenter.getConnectionStatus(sourceType);
        boolean isAlexaLinked = mStatusMessagePresenter.isAlexaLinked();
        TraceLog.log(Log.INFO, TAG, "connection status: " + connStatus);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_STATUS_MSG_FRAG_UPDATE_STATUS_MSG_CONN_STATUS, connStatus);
        if (sourceType == Constants.SourceType.ALEXA && !isAlexaLinked) {
            TrackInfo currentTrackInfo = mStatusMessagePresenter.getCurrentTrackInfo();
            updateAlexaStatusMessage(currentTrackInfo);
        } else if (connStatus == Constants.ConnectionStatus.DISCONNECTED) {
            if (sourceType == Constants.SourceType.BTA) {
                statusMessage = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_bt_textview_error_no_device);
            } else if (sourceType == Constants.SourceType.CP_PROJECTION) {
                statusMessage = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_connect_apple_carplay_device_message);
            } else if (sourceType == Constants.SourceType.AA_PROJECTION) {
                statusMessage = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_connect_android_auto_device_message);
            } else if (sourceType == Constants.SourceType.CL_PROJECTION) {
                statusMessage = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_connect_carlife_device_message);
            } else {
                statusMessage = MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_usb_textview_msg_connect_device);
            }
        } else {
            switch (sourceStatus) {
                case Constants.SourceState.READING:
                    if (sourceType == Constants.SourceType.BTA) {
                        statusMessage = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_bt_textview_error_no_device);
                    } else {
                        String readingString = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_textview_reading_device);

                        // Update the current source name
                        int deviceType = mStatusMessagePresenter.getConnectedDeviceType(sourceType);
                        String sourceName = mStatusMessagePresenter.getDeviceName(sourceType);
                        if (sourceName != null && !sourceName.equalsIgnoreCase(Constants.DEFAULT_DEVICE_NAME)) {
                            statusMessage = String.format(
                                    Locale.ENGLISH, READING_DEVICE_FORMAT, readingString, sourceName);
                        } else {
                            sourceName = MediaUtils.getSourceNameUpdate(mContext, sourceType, deviceType);
                            statusMessage = String.format(
                                    Locale.ENGLISH, READING_DEVICE_FORMAT, readingString, sourceName);
                        }
                        showMediaPopup(MediaConstants.MediaPopupId.READING, statusMessage,
                                MediaConstants.MediaPriority.CATEGORY_3);
                    }
                    break;
                case Constants.SourceState.NO_MEDIA_FILES:
                    statusMessage = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_textview_no_media_files);
                    break;
                case Constants.SourceState.DEVICE_ERROR:
                    if (sourceType == Constants.SourceType.USB1
                            || sourceType == Constants.SourceType.USB2) {
                        if (mStatusMessagePresenter.getConnectedDeviceType(mStatusMessagePresenter
                                .getCurrentSourceState().getSourceType()) == Constants.DeviceType.IPOD) {
                            String connectErrorString = MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.text_device_connect_error);
                            String deviceName = mStatusMessagePresenter.getDeviceName(sourceType);
                            if (deviceName != null && !deviceName.equalsIgnoreCase(Constants.DEFAULT_DEVICE_NAME)) {
                                statusMessage = String.format(
                                        Locale.ENGLISH, READING_DEVICE_FORMAT, deviceName, connectErrorString);
                            } else {
                                deviceName = MediaUtils.getSourceNameUpdate(mContext,
                                        sourceType, Constants.DeviceType.IPOD);
                                statusMessage = String.format(
                                        Locale.ENGLISH, READING_DEVICE_FORMAT, deviceName, connectErrorString);
                            }

                        } else {
                            statusMessage = MediaUtils.getStringResource(mContext,
                                    hmi.common.resources.R.string.media_textview_usb_error);
                        }
                    } else {
                        statusMessage = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_textview_device_error);
                    }
                    showMediaPopup(MediaConstants.MediaPopupId.DEVICE_ERROR, statusMessage,
                            MediaConstants.MediaPriority.CATEGORY_3);
                    break;
                case Constants.SourceState.DEVICE_DISCONNECTED:
                    if (sourceType == Constants.SourceType.BTA) {
                        MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_bt_textview_error_no_device);
                    } else {
                        statusMessage = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_usb_textview_msg_connect_device);
                    }
                    break;
                case Constants.SourceState.A2DP_CONNECTION_ERROR:
                    statusMessage = MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_textview_bt_audio_not_available);
                    showMediaBtPopup(MediaConstants.MediaPopupId.A2DP_CONNECTION_ERROR, statusMessage,
                            MediaConstants.MediaPriority.CATEGORY_2);
                    break;
                default:
                    mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_STATUS_MSG_FRAG_UPDATE_STATUS_MSG_TYPE_NOT_HANDLED);
                    break;
            }
        }
        TraceLog.log(Log.INFO, TAG, "statusMessage : " + statusMessage);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_STATUS_MSG_FRAG_UPDATE_STATUS_MSG, statusMessage);
        if (sourceType != Constants.SourceType.ALEXA) {
            mStatusMessage.setText(statusMessage);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Setting the current Alexa account not linked status message.
     * @param trackInfo : current track-info which contains the status message
     */
    public void updateAlexaStatusMessage(TrackInfo trackInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_STATUS_MSG_FRAG_UPDATE_ALEXA_STATUS_MSG);
        if (trackInfo == null || trackInfo.getMediaMetaData() == null) {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "StatusMessageFragment updateAlexaStatusMessage trackInfo");
            clearAlexaStatusMessage();
        } else {
            MediaMetaData mediaMetaData = trackInfo.getMediaMetaData();
            String statusTitle = MediaUtils.getTruncatedString(mediaMetaData.getAlbumSongName());
            String statusArtist = MediaUtils.getTruncatedString(mediaMetaData.getArtist());
            String statusAlbum = MediaUtils.getTruncatedString(mediaMetaData.getAlbumName());
            mStatusTitle.setText(MediaUtils.unicodeWrap(statusTitle));
            mStatusArtist.setText(MediaUtils.unicodeWrap(statusArtist));
            mStatusAlbum.setText(MediaUtils.unicodeWrap(statusAlbum));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for clearing Alexa status message.
     */
    private void clearAlexaStatusMessage() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_STATUS_MSG_FRAG_CLEAR_ALEXA_STATUS_MSG);
        mStatusTitle.setText(MediaConstants.EMPTY_STRING);
        mStatusArtist.setText(MediaConstants.EMPTY_STRING);
        mStatusAlbum.setText(MediaConstants.EMPTY_STRING);
        TraceLog.exitLog();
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

    /**
     * @brief to show media popup
     * @param popupId : popup Id
     * @param statusMessage : status message for popup
     * @param popupPriority : priority for popup
     */
    private void showMediaPopup(int popupId, String statusMessage, int popupPriority) {
        MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
        mediaPopupInfo.setPopupId(popupId);
        mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.BUTTONLESS);
        mediaPopupInfo.setPriority(popupPriority);
        mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.NOT_CLOSEABLE);
        mediaPopupInfo.setPopupTitle(statusMessage);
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
                TraceLog.log(Log.INFO, TAG, "showMediaPopup onPopupTimeout POPUP ID :" + popupId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_STATUS_MSG_FRAG_SHOW_MEDIA_POPUP_ON_POPUP_TIMEOUT_ID,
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
                TraceLog.log(Log.INFO, TAG, "showMediaPopup onButtonSelected POPUP ID :" + popupId);
                TraceLog.log(Log.INFO, TAG, "BUTTON ID :" + buttonId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_STATUS_MSG_FRAG_SHOW_MEDIA_POPUP_ON_BTN_SELECTED,
                        new Integer[]{popupId, buttonId});
                TraceLog.exitLog();
            }
        });
    }

    /**
     * @brief to show media bluetooth audio not available popup
     * @param popupId : popup Id
     * @param statusMessage : status message for popup
     * @param popupPriority : priority for popup
     */
    private void showMediaBtPopup(int popupId, String statusMessage, int popupPriority) {
        MediaPopupInfo mediaPopupInfo = new MediaPopupInfo();
        mediaPopupInfo.setPopupId(popupId);
        mediaPopupInfo.setPopupType(MediaConstants.MediaPopupType.ONE_BUTTON);
        mediaPopupInfo.setPriority(popupPriority);
        mediaPopupInfo.setCloseableStatus(MediaConstants.MediaPopupCloseableStatus.CLOSEABLE);
        mediaPopupInfo.setPopupMessage(statusMessage);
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
                TraceLog.log(Log.INFO, TAG, "showMediaBtPopup onPopupTimeout POPUP ID :" + popupId);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_STATUS_MSG_FRAG_SHOW_MEDIA_POPUP_ON_POPUP_TIMEOUT_ID,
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
                TraceLog.log(Log.INFO, TAG, "showMediaBtPopup onButtonSelected POPUP ID :" + popupId);
                TraceLog.log(Log.INFO, TAG, "BUTTON ID :" + buttonId);
                mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_STATUS_MSG_FRAG_SHOW_MEDIA_POPUP_ON_BTN_SELECTED,
                        new Integer[]{popupId, buttonId});
                if (popupId == MediaConstants.MediaPopupId.A2DP_CONNECTION_ERROR) {
                    if (buttonId == MediaConstants.MediaPopupButtonId.SINGLE_BUTTON) {
                        TraceLog.log(Log.INFO, TAG, "OK button pressed");
                        mLogUtility.warn(MediaHmiLogIds
                                .MEDIA_HMI_STATUS_MSG_FRAG_SHOW_BT_AUDIO_POPUP_OK_BUTTON_PRESSED);
                    }
                    MediaPopupManager.getInstance().hidePopup(MediaConstants.MediaPopupId.A2DP_CONNECTION_ERROR);
                }
                TraceLog.exitLog();
            }
        });
    }
}
