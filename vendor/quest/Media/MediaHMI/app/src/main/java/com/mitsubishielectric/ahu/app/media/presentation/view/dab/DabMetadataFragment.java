/**
 * @file        DabMetadataFragment.java
 * @brief       This file contains the implementation of the Dab metadata display fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Karthika K S
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.mitsubishielectric.ahu.app.media.MediaMainActivity;
import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabUtilities;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaStringConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.RadioUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.popupdata.popuphandlers.AnnouncementHandler;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioMetadataPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioMetadataPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioMetadataView;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.MixedPresetFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabComponentInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabServiceInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;



/**
 * @brief Implementation for DabMetadataFragment class.
 *        DabMetadataFragment class contains the implementations of Dab MetaDataFragment and
 *        also extends MediaBaseFragment class.
 */
public class DabMetadataFragment extends MediaBaseFragment implements IRadioMetadataView, View.OnClickListener {


    /**
     * Static final string to store driver distraction judgement state .
     */
    public static final String DRIVER_DISTRACTION_STATE_JUDGEMENT_TYPE = "DRIVER_DISTRACTION_STATE_JUDGEMENT_TYPE ";

    /**
     * Static final string to store driver distraction restriction state.
     */
    public static final String DRIVER_DISTRACTION_STATE_RESTRICTION_STATE
            = "DRIVER_DISTRACTION_STATE_RESTRICTION_STATE ";

    /**
     * Static final string to store name of loadMetadata .
     */
    private static final String LOG_CONSTANT_LOAD_META_DATA = "loadMetadata : ";

    /**
     * Interface for metadata presenter implementation.
     */
    private IRadioMetadataPresenter mRadioMetadataPresenter;

    /**
     * Variable to store afStatus.
     */
    private int mSlideShowStatus = MediaConstants.ITEM_INVALID;

    /**
     * Linear Layout of AF status.
     */
    private LinearLayout mAfStatusIconLayout;

    /**
     * Instance of ImageView to display AF status.
     */
    private ImageView mAfStatusIconImageView;

    /**
     * Text view to store title name
     */
    private TextView mTextStationName;

    /**
     * Text view to store Dls+ information (Artist / Composer / Conductor / Band / Comment)
     */
    private TextView mTextDlsPlusInfoRowOne;

    /**
     * Text view to store linear_layout
     */
    private LinearLayout mLinearLayoutInfoIcon;

    /**
     * Text view to store Dls+ information (Title / Composition / Movement)
     */
    private TextView mTextDlsPlusInfoRowTwo;

    /**
     * Text view to store Dls information
     */
    private TextView mTextDlsInfo;

    /**
     * Image view to indicate detailed metadata info is shown.
     */
    private ImageView mImageInfoButton;

    /**
     * Image view for cover art.
     */
    private ImageView mImageCoverArt;

    /**
     * Linear layout for extra icon.
     */
    private LinearLayout mExtraIcon;

    /**
     * Image view for extra icon one.
     */
    private ImageView mExtraIconOne;

    /**
     * Image view for extra icon two.
     */
    private ImageView mExtraIconTwo;

    /**
     * Image view for extra icon three.
     */
    private ImageView mExtraIconThree;

    /**
     * Image view for extra icon.
     */
    private TextView mExtraText;

    /**
     * Instance of IBasePager interface.
     */
    private IDabInfoPopup mDabInfoPopup;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Instance of MetaInfo class
     */
    private MetaInfo mMetaInfo;

    /**
     * Image view for info  icon.
     */
    private TextView mInfoText;

    /**
     * Variable to check dab linking active status;
     */
    private Boolean mDabLinkingStatus = false;

    /**
     * Variable to check fm linking active status;
     */
    private Boolean mFmLinkingStatus = false;

    /**
     * Variable to store station station status.
     */
    private boolean mIsStationAvailable = true;

    /**
     * Variable to store status of comment from second line and disable third line comment
     */
    private boolean mCommentCheckType;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Drawable for info
     */
    private Drawable mInfoDrawable;

    /**
     * Bitmap to store the album art image.
     */
    private Bitmap mAlbumArt;

    /**
     * Bitmap to store the default image.
     */
    private Bitmap mDefaultImageBitmap;

    /**
     * Variable to keep the DabGenericPopup instance
     */
    private DabGenericPopup mDabGenericPopup;

    /**
     * Text view to display DAB link status
     */
    private TextView mTextLinkType;

    /**
     * Variable to store album art Bitmap
     */
    private Bitmap mAlbumArtBitmap;

    /**
     * Text view to display DAB source name
     */
    private TextView mTextSourceType;

    /**
     * Dl text status when antenna is disconnected.
     */
    private String mDlTextStatus = MediaConstants.DAB_STRING;

    /**
     * Variable to store the status of handler.
     */
    private boolean mIsHandlerRunning = false;

    /**
     * Instance of handler.
     */
    private Handler mHandler = new Handler();

    /**
     * Variable to check whether the playing tab is active or not.
     */
    private boolean mIsPlayingTab = true;

    /**
     * Instance of DabZoomedSlideshowFragment
     */
    private DabZoomedSlideshowFragment mDabZoomedSlideshowFragment;

    /**
     * Instance of DabNowPlayingFragment
     */
    private DabNowPlayingFragment mDabNowPlayingFragment;

    /**
     * Variable to store the Judgement Type.
     */
    private int mJudgementType;

    /**
     * Variable  to store last link status
     */
    private boolean mLinkingCheck = false;

    /**
     * Variable  to store last album art id for DAB.
     */
    private int mAlbumArtId = RadioConstants.ZERO_VALUE;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Member variable to keep object of default album art drawable.
     */
    private Drawable mDefaultAlbumArtDrawable;

    /**
     * Variable to store activity name
     */
    private String mTopActivity;

    /**
     * Implementation of runnable for station not found popup.
     */
    private Runnable mRunnable = new Runnable() {
        @Override
        public void run() {
            showPopupup();
            showStationNotAvailable();
            mIsHandlerRunning = false;
        }
    };

    /**
     * @brief Dab Metadata fragment Constructor.
     */
    public DabMetadataFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRadioMetadataPresenter = new RadioMetadataPresenterImpl(this);
        initBaseFragment(mRadioMetadataPresenter);
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater           : Object of LayoutInflater.
     * @param  container          : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return View               : Return View.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();

        View view = inflater.inflate(R.layout.fragment_dab_metadata, container,
                false);
        mContext = getContext();
        // Initialize UI components
        mLinearLayoutInfoIcon = view.findViewById(R.id.linear_layout_info_icon);
        mImageInfoButton = view.findViewById(R.id.image_info_icon);
        mImageCoverArt = view.findViewById(R.id.image_view_cover_art);
        mTextStationName = view.findViewById(R.id.text_station_name);
        mTextDlsPlusInfoRowOne = view.findViewById(R.id.text_dls_info_one);
        mTextDlsPlusInfoRowTwo = view.findViewById(R.id.text_dls_info_two);
        mTextDlsInfo = view.findViewById(R.id.text_dls_info);
        mTextLinkType = view.findViewById(R.id.text_link_type_name);
        mTextSourceType = view.findViewById(R.id.text_source_name);
        mExtraIcon = view.findViewById(R.id.linear_layout_extra_icon);
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        if (MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext)) {
            mExtraIconOne = view.findViewById(R.id.image_view_extra_icon_one);
            mExtraIconTwo = view.findViewById(R.id.image_view_extra_icon_two);
            mExtraIconThree = view.findViewById(R.id.image_view_extra_icon_three);
            mInfoText = view.findViewById(R.id.text_info);
        }
        mExtraText = view.findViewById(R.id.text_view_extra);
        mTextSourceType.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.dab_textview_label_source_type));
        // Enabling the info button for first time.
        mLinearLayoutInfoIcon.setClickable(true);
        mAfStatusIconLayout = view.findViewById(R.id.linear_layout_af_container);
        mAfStatusIconImageView = view.findViewById(R.id.image_view_af_icon);
        mAfStatusIconLayout.setVisibility(View.INVISIBLE);
        enableInfoPopupButton(true);
        mIsStationAvailable = true;
        mLinearLayoutInfoIcon.setOnClickListener(this);
        mIsPlayingTab = true;
        mImageCoverArt.setClickable(true);
        mImageCoverArt.setOnClickListener(this);
        mExtraIcon.setOnClickListener(this);
        Fragment fragment = getParentFragment();
        if (fragment instanceof DabMetadataAndPlaybackControlFragment) {
            mDabNowPlayingFragment = (DabNowPlayingFragment) fragment.getParentFragment();
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Not DabMetadataAndPlaybackControlFragment");
        }
        mDefaultAlbumArtDrawable = MediaUtils.getImageResource(getContext(),
                hmi.common.resources.R.drawable.graphics_dab_picture_not_available);
        mJudgementType = mRadioMetadataPresenter.getJudgementType();
        mDefaultImageBitmap = MediaUtils.getDefaultImageBitmap(mDefaultAlbumArtDrawable);
        mSlideShowStatus = mRadioMetadataPresenter.getDisplayImageType();
        updateView(mRadioMetadataPresenter.getCurrentMetadata());
        updateSlideShowImage(mRadioMetadataPresenter.getCurrentMetadata());
        updateViewOnSignalLoss(mRadioMetadataPresenter.getCurrentStationInfo());
        updateExtraButton();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Setting click listeners of the class.
     * @param view : Object of view.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        if (viewId == R.id.linear_layout_info_icon && !DabUtilities.isEpgListShown()
                && !DabGenericPopup.getIsShowing()) {
            handleInfoButtonClick();
        } else if (viewId == R.id.image_view_cover_art) {
            handleSlideShowClick();
        } else if (view.getId() == R.id.linear_layout_extra_icon) {
            handleExtraButtonClick();
        } else {
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_AUTO_PL_FRAG_ON_CLICK_NOT_HANDLED, view.getId());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show station not available.
     */
    private void showStationNotAvailable() {
        TraceLog.entryLog();
        if (mRadioMetadataPresenter.getReceptionStatus()
                == RadioConstants.Reception.RECEPTION_LOSS_SHORT) {
            mTextDlsInfo.setVisibility(View.VISIBLE);
            mTextDlsPlusInfoRowOne.setVisibility(View.GONE);
            mTextDlsPlusInfoRowTwo.setVisibility(View.GONE);
            mTextDlsInfo.setText(MediaUtils.getStringFromResource(mContext,
                    hmi.common.resources.R.string.radio_dab_antenna_disconnect_text));
            mDlTextStatus = MediaUtils.getStringFromResource(
                    mContext, hmi.common.resources.R.string.radio_dab_antenna_disconnect_text);
            mTextSourceType.setText(MediaUtils.getStringResource(mContext,
                    hmi.common.resources.R.string.dab_textview_label_source_type));
            if (mDabInfoPopup != null && mDlTextStatus != null) {
                mDabInfoPopup.updateFailureText(mDlTextStatus);
            }
            mIsStationAvailable = false;
            enableInfoPopupButton(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show station not found popup.
     */
    private void showPopupup() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.SHOW_POPUP_INFO,
                new Integer[] {mRadioMetadataPresenter.getReceptionStatus(),
                MediaUtils.booleanToInt(mRadioMetadataPresenter.getStationTunedStatus()),
                        MediaUtils.booleanToInt(mIsPlayingTab)});
        if ((mRadioMetadataPresenter.getReceptionStatus()
                == RadioConstants.Reception.RECEPTION_LOSS_SHORT)
                && (mRadioMetadataPresenter.getStationTunedStatus()) && mIsPlayingTab) {
            DabGenericPopup.setsIsShowing(true);
            mDabGenericPopup.showPopup(MediaConstants.MediaPopupType.BUTTONLESS,
                    MediaUtils.getStringResource(mContext,
                            hmi.common.resources.R.string.media_dab_station_not_found));
        }
        mRadioMetadataPresenter.setStationTunedStatus(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify radio metadata.
     * @param metadataInfo : Metadata information.
     */
    @Override
    public void onMetaDataChanged(MetaInfo metadataInfo) {
        TraceLog.entryLog();
        mMetaInfo = metadataInfo;
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "getAlbumArtBitmap : " + mMetaInfo.getAlbumArtBitmap());
        updateView(metadataInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is notified failed station from service.
     * @param statinInfoObj : Object of StationInfo class.
     */
    @Override
    public void onFailedServiceFollowing(StationInfo statinInfoObj) {
        mTextDlsInfo.setText(MediaUtils.getStringFromResource(getContext(),
                hmi.common.resources.R.string.radio_dab_antenna_disconnect_text));
        mIsStationAvailable = false;
        enableInfoPopupButton(false);

    }

    /**
     * @brief Method to update metadata in startup on signal loss.
     * @param receptionStatus : Signal reception status.
     */
    private void updateMetadataOnSignalLoss(int receptionStatus) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_META_DATA_FRAGMENT_INVALID_PRESET_CLICK_RECEPTION,
                receptionStatus);
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "updateMetadataOnSignalLoss reception" + receptionStatus);
        if (receptionStatus == RadioConstants.Reception.RECEPTION_LOSS_SHORT) {
            String stationName;
            if (RadioUtils.isShortLabelSupportedRegion(RadioUtils.getCountryCode())
                    && (MediaUtils.isSeven(mContext) || MediaUtils.isEightPointFour(mContext))) {
                stationName = mRadioMetadataPresenter.getTunedPresetStationShortName();
            } else {
                stationName = mRadioMetadataPresenter.getTunedPresetStationName();
            }
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "updateMetadataOnSignalLoss station name" + stationName);
            mLogUtility.info(DabHmiLogIds.DAB_META_DATA_FRAGMENT_INVALID_PRESET_STATION_NAME,
                    stationName);
            if (stationName != null && !stationName.isEmpty()) {
                mTextStationName.setText(stationName);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationName is null or empty");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when station logo changed.
     * @param stationInfo : Current station information
     */
    @Override
    public void onStationLogoChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        updateStationLogo(stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when album art changed.
     * @param metaInfo : Current metadata information
     */
    @Override
    public void onAlbumArtChanged(MetaInfo metaInfo) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_ALBUM_ART_CHANGE,
                metaInfo.toString());
        mMetaInfo = metaInfo;
        if (!metaInfo.getStationInfo().isServiceLink() || mMetaInfo.getStationInfo().isDabLink()) {
            updateAlbumArt(metaInfo);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified in response of requestAlbumArt api.
     * @param tunerResult : Tuner result value
     * @param metaInfo    : Current metadata information
     */
    @Override
    public void onRequestAlbumArt(int tunerResult, MetaInfo metaInfo) {
        TraceLog.entryLog();
        if (metaInfo != null && metaInfo.getStationInfo() != null
                && (!metaInfo.getStationInfo().isServiceLink()
                || metaInfo.getStationInfo().isDabLink())) {
            mLogUtility.info(DabHmiLogIds.DAB_REQUEST_ALBUM_ART,
                    metaInfo.getStationInfo().toString());
            updateAlbumArt(metaInfo);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "metaInfo or stationInfo is null");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Function used to get the Dd state
     * @param judgementType : judgement Type
     * @param restrictionState : State of Driver Distraction restricted/ non restricted
     */
    @Override
    public void onNotifyDdStateChanged(int judgementType, int restrictionState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, DRIVER_DISTRACTION_STATE_JUDGEMENT_TYPE
                + judgementType);
        TraceLog.log(Log.INFO, TAG, DRIVER_DISTRACTION_STATE_RESTRICTION_STATE + restrictionState);
        int state = mRadioMetadataPresenter.getJudgementState(mJudgementType);
        mLogUtility.info(DabHmiLogIds.DRIVER_DISTRACTION_RESTRICTION_STATE, state);
        if (state == Constants.JudgmentState.NOT_RESTRICTED && DabGenericPopup.getIsShowing()) {
            mDabGenericPopup.setsIsShowing(false);
            mDabGenericPopup.dismissPopup();
        } else if (state == Constants.JudgmentState.RESTRICTED) {
            if (mDabZoomedSlideshowFragment != null && mDabZoomedSlideshowFragment.isZoomedSlideshowShown()) {
                mDabGenericPopup.setsIsShowing(true);
                mDabGenericPopup.showPopup(MediaConstants.MediaPopupType.ONE_BUTTON,
                        MediaUtils.getStringFromResource(getContext(),
                                hmi.common.resources.R.string.media_text_popup_vehicle_in_motion_function));
                TraceLog.log(Log.INFO, TAG, "Zoomed slideshow showing status : "
                        + mDabZoomedSlideshowFragment.isZoomedSlideshowShown());
                mDabZoomedSlideshowFragment.onCloseDialog();
                mDabZoomedSlideshowFragment.setsZoomedSlideshowShown(false);
            } else if (mDabNowPlayingFragment != null && DabUtilities.isEpgListShown()) {
                DabGenericPopup.setsIsShowing(true);
                mDabGenericPopup.showPopup(MediaConstants.MediaPopupType.ONE_BUTTON,
                        MediaUtils.getStringFromResource(mContext,
                                hmi.common.resources.R.string.media_text_popup_vehicle_in_motion_function));
                mDabNowPlayingFragment.closeEpgListFragment();
            } else {
                TraceLog.log(Log.INFO, TAG, "Driver distraction state restricted");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Driver distraction state not Handled");
        }
        updateExtraButton();
        TraceLog.exitLog();
    }

    /**
     * @brief Update dab fragment view.
     */
    private void updateView(MetaInfo metadataInfo) {
        TraceLog.entryLog();
        if (metadataInfo != null && metadataInfo.getStationInfo() != null
                && metadataInfo.getStationInfo().isFmLink()) {
            // This is for setting the metadata after cold boot during DAB to FM linking
            MetaInfo linkedMetaInfo = mRadioMetadataPresenter.getLinkMetadataInfo();
            if (linkedMetaInfo != null && linkedMetaInfo.getStationInfo() != null) {
                mLogUtility.info(DabHmiLogIds.DAB_META_DATA_FRAGMENT_META_INFO,
                        linkedMetaInfo.getStationInfo().toString());
                //RadioText is set to null to clear the dl text during DAB-FM linking.
                linkedMetaInfo.setRadioText(null);
                loadMetadata(linkedMetaInfo);
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "linkedMetaInfo");
            }
        } else {
            loadMetadata(metadataInfo);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the view on signal loss.
     * @param currentStationInfo : current stationInfo fetched from service.
     */
    private void updateViewOnSignalLoss(StationInfo currentStationInfo) {
        TraceLog.entryLog();
        if (currentStationInfo != null) {
            int reception = currentStationInfo.getReception();
            mLogUtility.info(DabHmiLogIds.DAB_META_DATA_FRAGMENT_ON_CREATE_RECEPTION, reception);
            updateMetadataOnSignalLoss(reception);
            showInvalidPresetFallback(reception);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "currentStationInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update station logo on ui.
     * @param stationInfo : Current station info
     */
    private void updateStationLogo(StationInfo stationInfo) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_UPDATE_STATION_CHANGE_LOGO,
                stationInfo.toString());
        mLogUtility.info(DabHmiLogIds.DAB_SLIDE_SHOW_DISPLAY_STATUS_UPDATE_STATION_LOGO,
                mSlideShowStatus);
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "updateStationLogo mSlideShowStatus" + mSlideShowStatus);
        if (!stationInfo.isServiceLink()) {
            if (mSlideShowStatus == RadioConstants.DisplayImageType.DISPLAY_IMAGE_TYPE_NONE) {
                mImageCoverArt.setImageBitmap(mDefaultImageBitmap);
                mAlbumArt = mDefaultImageBitmap;
            } else if (mSlideShowStatus == RadioConstants.DisplayImageType.DISPLAY_IMAGE_TYPE_ALBUMART) {
                mAlbumArt = stationInfo.getStationLogoBitmap();
                mImageCoverArt.setImageBitmap(mAlbumArt);
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        "updateStationLogo Invalid Slideshow setting");
            }
            if (mDabZoomedSlideshowFragment != null) {
                mDabZoomedSlideshowFragment.updateSlideShowImage(mAlbumArt);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update album art on ui.
     * @param metaInfo : Current metadata info
     */
    private void updateAlbumArt(MetaInfo metaInfo) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_UPDATE_ALBUM_ART,
                metaInfo.toString());
        mAlbumArtBitmap = null;
        mLogUtility.info(DabHmiLogIds.DAB_SLIDE_SHOW_DISPLAY_STATUS_UPDATE_ALBUM_ART,
                mSlideShowStatus);
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "updateAlbumArt mSlideShowStatus" + mSlideShowStatus);
        if (metaInfo.getAlbumArtId() > RadioConstants.ALBUMART_INVALID_IMAGE) {
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "updateAlbumArt : " + metaInfo.getAlbumArtBitmap());
            if (mSlideShowStatus == RadioConstants.DisplayImageType.DISPLAY_IMAGE_TYPE_NONE) {
                mImageCoverArt.setImageBitmap(mDefaultImageBitmap);
                mAlbumArt = mDefaultImageBitmap;
                mAlbumArtBitmap = mDefaultImageBitmap;
            } else if (mSlideShowStatus == RadioConstants.DisplayImageType.DISPLAY_IMAGE_TYPE_ALBUMART) {
                mAlbumArt = metaInfo.getAlbumArtBitmap();
                mImageCoverArt.setImageBitmap(mAlbumArt);
                mAlbumArtBitmap = mAlbumArt;
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        "UpdateAlbumArt Invalid Slideshow setting");
            }
            if (mDabNowPlayingFragment != null) {
                setAlbumArtBgVisibility(!DabUtilities.isEpgListShown());
            }
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "updateAlbumArt : is null ");
            mImageCoverArt.setImageDrawable(mDefaultAlbumArtDrawable);
            if (mContext != null) {
                ((MediaMainActivity) mContext).updateAlbumArtWithDelay(null);
            }
            mAlbumArt = null;
            TraceLog.log(Log.INFO, TAG, "updateAlbumArt: default image set");
        }
        if (mDabZoomedSlideshowFragment != null) {
            mDabZoomedSlideshowFragment.updateSlideShowImage(mAlbumArt);
        }
        if (mDabNowPlayingFragment != null && DabUtilities.isEpgListShown() && mContext != null) {
            ((MediaMainActivity) mContext).updateAlbumArtWithDelay(null);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for load meta data information.
     * @param metadataInfo : Meta data information.
     */
    private void loadMetadata(MetaInfo metadataInfo) {
        TraceLog.entryLog();
        if (metadataInfo != null && metadataInfo.getStationInfo() != null
                && metadataInfo.getStationInfo().getBandMode() == Constants.SourceType.DAB) {
            mMetaInfo = metadataInfo;
            mLogUtility.info(DabHmiLogIds.DAB_META_DATA_FRAGMENT_METADATA_INFO,
                    metadataInfo.toString());
            if (metadataInfo.getRadioText() == null) {
                TraceLog.log(Log.INFO, TAG, "DL TEXT RESET");
                mTextDlsInfo.setText(MediaConstants.EMPTY_STRING);
            }

            StationInfo stationInfo = metadataInfo.getStationInfo();
            if (stationInfo != null) {
                mLogUtility.info(DabHmiLogIds.DAB_METADATA_LINKING_STATUS,
                        new Integer[]{MediaUtils.booleanToInt(stationInfo.isDabLink()),
                                MediaUtils.booleanToInt(stationInfo.isFmLink()),
                                MediaUtils.booleanToInt(stationInfo.isServiceLink())});
                int newAlbumArtId = mMetaInfo.getAlbumArtId();
                TraceLog.log(Log.INFO, TAG, "loadMetadata: mMetaInfo.getAlbumArtId() : "
                        + newAlbumArtId + " saved AlbumArtId : " + mAlbumArtId);
                if (newAlbumArtId > RadioConstants.ZERO_VALUE && newAlbumArtId != mAlbumArtId) {
                    mRadioMetadataPresenter.requestAlbumArt(newAlbumArtId);
                    TraceLog.log(Log.INFO, TAG, "requesting AlbumArt change");
                    mAlbumArtId = newAlbumArtId;
                } else {
                    if (stationInfo.isDabLink()) {
                        if (mContext != null) {
                            Drawable drawable = MediaUtils.getImageResource(mContext,
                                    hmi.common.resources.R.drawable.graphics_dab_picture_not_available);
                            mImageCoverArt.setImageDrawable(drawable);
                            ((MediaMainActivity) mContext).updateAlbumArtWithDelay(null);
                            mAlbumArt = null;
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mContext");
                        }
                    }
                }
                String genreType = stationInfo.getGenreName();
                String genreName = MediaConstants.EMPTY_STRING;
                if ((genreType != null) && (!genreType.isEmpty())) {
                    genreName = MediaUtils.getStringResource(getContext(), genreType);
                }
                if (!metadataInfo.getStationInfo().isServiceLink() || mRadioMetadataPresenter.getCurrentSourceState()
                        .getSourceType() == metadataInfo.getStationInfo().getBandMode()) {
                    if ((genreName != null) && (!genreName.isEmpty())) {
                        mTextSourceType.setText(MediaUtils.getStringResource(getContext(),
                                hmi.common.resources.R.string.dab_textview_label_source_type)
                                .concat(MediaConstants.EMPTY_SPACE_STRING.concat(genreName)));
                    } else {
                        mTextSourceType.setText(MediaUtils.getStringResource(getContext(),
                                hmi.common.resources.R.string.dab_textview_label_source_type));
                    }
                }
                DabComponentInfo dabComponentInfo = stationInfo.getDabComponentInfo();
                DabServiceInfo dabServiceInfo = stationInfo.getDabServiceInfo();
                if (dabComponentInfo != null && dabServiceInfo != null) {
                    String serviceLabel = dabServiceInfo.getLabel();
                    String serviceShortLabel = dabServiceInfo.getShortLabel();
                    mImageInfoButton.setImageDrawable(mInfoDrawable);
                    String componentLabel = dabComponentInfo.getLabel();
                    String componentShortLabel = dabComponentInfo.getShortLabel();
                    int stationComponentType = dabComponentInfo.getSCIdSType();
                    TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "DAB_STATION_TYPE : "
                            + "serviceLabel: " + serviceLabel + "serviceShortLabel: " + serviceShortLabel
                            + "stationComponentType: " + stationComponentType + "ComponentLAbel : "
                            + componentLabel + "ComponentShortLabel: " + componentShortLabel);
                    if (!metadataInfo.getStationInfo().isServiceLink()
                            || mRadioMetadataPresenter.getCurrentSourceState()
                            .getSourceType() == metadataInfo.getStationInfo().getBandMode()) {
                        if (RadioUtils.isShortLabelSupportedRegion(RadioUtils.getCountryCode())
                                && (MediaUtils.isEightPointFour(mContext) || MediaUtils.isSeven(mContext))) {
                            updateStationName(stationComponentType, serviceShortLabel, componentShortLabel);
                        } else {
                            updateStationName(stationComponentType, serviceLabel, componentShortLabel);
                        }
                    } else if (mRadioMetadataPresenter.getLinkMetadataInfo() != null
                            && mRadioMetadataPresenter.getLinkMetadataInfo().getStationInfo() != null) {
                        mLogUtility.info(DabHmiLogIds.DAB_METADAFRGMNT_LINK_STATION, "link station not null");
                        StationInfo linkStationInfo = mRadioMetadataPresenter.getLinkMetadataInfo()
                                .getStationInfo();
                        DabComponentInfo linkDabComponentInfo = linkStationInfo.getDabComponentInfo();
                        DabServiceInfo linkDabServiceInfo = linkStationInfo.getDabServiceInfo();
                        if (linkDabComponentInfo != null && linkDabServiceInfo != null) {
                            String linkServiceLabel = linkDabServiceInfo.getLabel();
                            String linkComponentShortLabel = linkDabComponentInfo.getShortLabel();
                            int linkStationComponentType = linkDabComponentInfo.getSCIdSType();
                            if (RadioUtils.isShortLabelSupportedRegion(RadioUtils.getCountryCode())
                                    && (MediaUtils.isEightPointFour(mContext) || (MediaUtils.isSeven(mContext)))) {
                                String linkServiceShortLabel = linkDabServiceInfo.getShortLabel();
                                updateStationName(linkStationComponentType, linkServiceShortLabel,
                                        linkComponentShortLabel);
                            } else {
                                updateStationName(linkStationComponentType, linkServiceLabel, linkComponentShortLabel);
                            }
                            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "DAB to FM linking");
                        }
                    } else {
                        mLogUtility.info(DabHmiLogIds.DAB_METADAFRGMNT_LINK_STATION, "link station is null");
                    }
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "dabComponentInfo or dabServiceInfo");
                }

                mTextDlsPlusInfoRowOne.setVisibility(View.GONE);
                mTextDlsPlusInfoRowTwo.setVisibility(View.GONE);
                mTextDlsInfo.setVisibility(View.GONE);

                String wordOne = getFirstLineDlsInfoPriority(metadataInfo);
                String wordTwo = getSecondLineDlsInfoPriority(metadataInfo);
                if (!wordOne.isEmpty()) {
                    mTextDlsPlusInfoRowOne.setVisibility(View.VISIBLE);
                }
                if (!wordTwo.isEmpty()) {
                    mTextDlsPlusInfoRowTwo.setVisibility(View.VISIBLE);
                }
                if (!metadataInfo.getStationInfo().isServiceLink() || mRadioMetadataPresenter.getCurrentSourceState()
                        .getSourceType() == metadataInfo.getStationInfo().getBandMode()) {
                    mTextDlsPlusInfoRowOne.setText(MediaConstants.EMPTY_SPACE_STRING.concat(wordOne));
                    mTextDlsPlusInfoRowTwo.setText(MediaConstants.EMPTY_SPACE_STRING.concat(wordTwo));
                } else {
                    mTextDlsPlusInfoRowOne.setText(RadioConstants.EMPTY_STRING);
                    mTextDlsPlusInfoRowTwo.setText(RadioConstants.EMPTY_STRING);
                }

                String dlsInfo = metadataInfo.getRadioText();
                if ((wordOne.isEmpty()) && (wordTwo.isEmpty())
                        && (dlsInfo != null && !dlsInfo.isEmpty())) {
                    mTextDlsPlusInfoRowOne.setVisibility(View.GONE);
                    mTextDlsPlusInfoRowTwo.setVisibility(View.GONE);
                    mTextDlsInfo.setVisibility(View.VISIBLE);
                    String dlText = dlsInfo.replaceAll(MediaConstants.RADIO_DAB_LINE_SEPARATOR_UNICODE,
                            System.getProperty(MediaConstants.RADIO_DAB_LINE_SEPARATOR));
                    TraceLog.log(Log.INFO, TAG, stationInfo.toString() + " mTextDlsInfo is set" + dlText);
                    if (!metadataInfo.getStationInfo().isServiceLink() || mRadioMetadataPresenter
                            .getCurrentSourceState()
                            .getSourceType() == metadataInfo.getStationInfo().getBandMode()) {
                        mTextDlsInfo.setText(dlText);
                    } else {
                        mTextDlsInfo.setText(RadioConstants.EMPTY_STRING);
                    }
                }
            }
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    // Enabling the info button after station info updated.
                    if (!mIsStationAvailable && !metadataInfo.getStationInfo().getStationName().trim().isEmpty()) {
                        mIsStationAvailable = true;
                        enableInfoPopupButton(true);
                    }
                    TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG,
                            LOG_CONSTANT_LOAD_META_DATA + mRadioMetadataPresenter
                            .getCurrentSourceState().getSourceType());
                    TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, LOG_CONSTANT_LOAD_META_DATA + metadataInfo
                            .getStationInfo().getBandMode());
                    TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, LOG_CONSTANT_LOAD_META_DATA + metadataInfo
                            .getStationInfo().toString());
                });
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "metadataInfo is null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "metadataInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update station name.
     * @param stationComponentType  : station component type.
     * @param serviceLabel          : station serviceLabel.
     * @param componentShortLabel   : station componentShortLabel.
     */
    private void updateStationName(int stationComponentType, String serviceLabel, String componentShortLabel) {
        TraceLog.entryLog();
        if ((stationComponentType == RadioConstants.dabStationComponentType.DAB_SCIDS_TYPE_PRIMARY)
                && (serviceLabel != null) && (!serviceLabel.isEmpty())) {
            mLogUtility.info(DabHmiLogIds.DAB_METADAFRGMNT_LINK_STATION,
                    "link station name " + serviceLabel);
            mTextStationName.setText(serviceLabel);
        } else {
            if (serviceLabel != null && !serviceLabel.isEmpty() && componentShortLabel != null
                    && !componentShortLabel.isEmpty()) {
                mLogUtility.info(DabHmiLogIds.DAB_METADAFRGMNT_LINK_STATION,
                        "link station name " + serviceLabel);
                mTextStationName.setText(serviceLabel
                        + MediaConstants.HYPHEN_STRING_SPACE + componentShortLabel);
            } else if (serviceLabel != null && !serviceLabel.isEmpty()) {
                mLogUtility.info(DabHmiLogIds.DAB_METADAFRGMNT_LINK_STATION,
                        "link station name " + serviceLabel);
                mTextStationName.setText(serviceLabel);
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "serviceLabel is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update slide show first time.
     * @param metadataInfo : Meta data information.
     */
    private void updateSlideShowImage(MetaInfo metadataInfo) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_SLIDE_SHOW_DISPLAY_STATUS_DAB_META_DATA_FRAG,
                mSlideShowStatus);
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "updateSlideShowImage mSlideShowStatus" + mSlideShowStatus);
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                if (metadataInfo != null && metadataInfo.getStationInfo() != null
                        && metadataInfo.getStationInfo().isFmLink()) {
                    updateSlideShowImageOnLinking();
                } else if (metadataInfo != null
                        && metadataInfo.getAlbumArtId() > RadioConstants.ALBUMART_INVALID_IMAGE
                        && metadataInfo.getAlbumArtBitmap() != null) {
                    if (mSlideShowStatus == RadioConstants.DisplayImageType.DISPLAY_IMAGE_TYPE_NONE) {
                        mImageCoverArt.setImageBitmap(mDefaultImageBitmap);
                        mAlbumArt = mDefaultImageBitmap;
                        mAlbumArtBitmap = mAlbumArt;
                    } else if (mSlideShowStatus == RadioConstants.DisplayImageType.DISPLAY_IMAGE_TYPE_ALBUMART) {
                        mAlbumArt = metadataInfo.getAlbumArtBitmap();
                        mImageCoverArt.setImageBitmap(mAlbumArt);
                        mAlbumArtBitmap = mAlbumArt;
                        TraceLog.log(Log.INFO, TAG, "ALBUM ART IS " + metadataInfo.getAlbumArtBitmap());
                    } else {
                        TraceLog.log(Log.INFO, MediaConstants.TAG,
                                "updateSlideShowImage Invalid Slideshow setting");
                    }
                    if (mDabNowPlayingFragment != null) {
                        setAlbumArtBgVisibility(!DabUtilities.isEpgListShown());
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "ALBUM ART IS NULL");
                    mImageCoverArt.setImageDrawable(mDefaultAlbumArtDrawable);
                    if (mContext != null) {
                        ((MediaMainActivity) mContext).updateAlbumArtWithDelay(null);
                    }
                    mAlbumArt = null;
                }
            });
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the slideshow image on dab to fm linking.
     */
    private void updateSlideShowImageOnLinking() {
        TraceLog.entryLog();
        mFmLinkingStatus = true;
        Drawable drawable = MediaUtils.getImageResource(mContext,
                hmi.common.resources.R.drawable.graphics_dab_linking_album_art);
        mImageCoverArt.setImageDrawable(drawable);
        mTextDlsInfo.setText(RadioConstants.EMPTY_STRING);
        if (mContext != null) {
            ((MediaMainActivity) mContext).updateAlbumArtWithDelay(null);
        }
        mAlbumArt = null;
        mLinkingCheck = true;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get first line priority Dls info from metadata
     * @param metadataInfo : Meta data information.
     * @return String      : First priority Dls info
     *                       (Artist / Composer / Conductor / Band / Comment)
     */
    private String getFirstLineDlsInfoPriority(MetaInfo metadataInfo) {
        TraceLog.entryLog();
        String dlsInfo = MediaConstants.EMPTY_STRING;

        // Word one priority: Artist / Composer / Conductor / Band / Comment.
        if (metadataInfo.getArtist() != null) {
            dlsInfo = metadataInfo.getArtist();
        } else if (metadataInfo.getComposer() != null) {
            dlsInfo = metadataInfo.getComposer();
        } else if (metadataInfo.getConductor() != null) {
            dlsInfo = metadataInfo.getConductor();
        } else if (metadataInfo.getBand() != null) {
            dlsInfo = metadataInfo.getBand();
        } else if (metadataInfo.getComment() != null) {
            dlsInfo = metadataInfo.getComment();
            mCommentCheckType = true;
        } else {
            TraceLog.log(Log.INFO, TAG, "unhandled case");
        }

        // Delete the last blank spaces from end.
        dlsInfo = dlsInfo.trim();
        TraceLog.exitLog();
        return dlsInfo;
    }

    /**
     * @brief Method to get second line priority Dls info from metadata
     * @param metadataInfo : Meta data information.
     * @return String      : Second priority Dls info (Title / Composition / Movement)
     */
    private String getSecondLineDlsInfoPriority(MetaInfo metadataInfo) {
        TraceLog.entryLog();
        String dlsInfo = MediaConstants.EMPTY_STRING;

        // Word two priority: Title / Composition / Movement.
        if (metadataInfo.getTitle() != null) {
            dlsInfo = metadataInfo.getTitle();
        } else if (metadataInfo.getComposition() != null) {
            dlsInfo = metadataInfo.getComposition();
        } else if (metadataInfo.getMovement() != null) {
            dlsInfo = metadataInfo.getMovement();
        } else if (metadataInfo.getComment() != null && !mCommentCheckType) {
            dlsInfo = MediaConstants.EMPTY_STRING;
        } else {
            mCommentCheckType = false;
            TraceLog.log(Log.INFO, TAG, "case not handled");
        }

        // Delete the last blank spaces from end.
        dlsInfo = dlsInfo.trim();
        TraceLog.exitLog();
        return dlsInfo;
    }

    /**
     * @brief Function used to set context of IBasePager Interface
     */
    public void setContext(IDabInfoPopup iDabInfoPopup) {
        mDabInfoPopup = iDabInfoPopup;
    }

    /**
     * @brief This callback is notified when currentStation information is updated.
     * @param stationInfo   :Current station information.
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (stationInfo != null) {
            if (mMetaInfo != null && mMetaInfo.getStationInfo() != null) {
                mMetaInfo.getStationInfo().setServiceLink(stationInfo.isServiceLink());
                mMetaInfo.getStationInfo().setDabLink(stationInfo.isDabLink());
                mMetaInfo.getStationInfo().setFmLink(stationInfo.isFmLink());
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "onCurrentStationChanged mMetaInfo");
            }
            mLogUtility.info(DabHmiLogIds.DAB_STATION_INFO_DAB_LINKING, stationInfo.isDabLink());
            mLogUtility.info(DabHmiLogIds.DAB_STATION_INFO_FM_LINKING, stationInfo.isFmLink());
            mDlTextStatus = MediaConstants.DAB_STRING;
            mDabLinkingStatus = false;
            mFmLinkingStatus = false;
            mTextLinkType.setText("");
            if (stationInfo.isDabLink()) {
                mDabLinkingStatus = true;
                mLinkingCheck = true;
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "onCurrentStationChanged: default image set");
            } else if (stationInfo.isFmLink()) {
                mFmLinkingStatus = true;
                Drawable drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.graphics_dab_linking_album_art);
                mImageCoverArt.setImageDrawable(drawable);
                mTextDlsInfo.setText(RadioConstants.EMPTY_STRING);
                if (mContext != null) {
                    ((MediaMainActivity) mContext).updateAlbumArtWithDelay(null);
                }
                mAlbumArt = null;
                mLinkingCheck = true;
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "onCurrentStationChanged: DAB->FM image set");
            } else {
                if (stationInfo.getBandMode() == Constants.SourceType.DAB
                        && mLinkingCheck) {
                    Drawable drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.graphics_dab_picture_not_available);
                    mImageCoverArt.setImageDrawable(drawable);
                    if (mContext != null) {
                        ((MediaMainActivity) mContext).updateAlbumArtWithDelay(null);
                    }
                    mAlbumArt = null;
                    mLinkingCheck = false;
                    mLogUtility.info(DabHmiLogIds.DAB_DEFAULT_COVER_ART_CHANGE);

                }
            }
            mTextStationName.setVisibility(View.VISIBLE);
            showInvalidPresetFallback(mRadioMetadataPresenter.getReceptionStatus());
            updateMetadataOnSignalLoss(mRadioMetadataPresenter.getReceptionStatus());
            if (mDabZoomedSlideshowFragment != null) {
                mDabZoomedSlideshowFragment.updateSlideShowImage(mAlbumArt);
            }
            if (!mIsStationAvailable) {
                // Enabling the info button after station info updated.
                enableInfoPopupButton(true);
                mIsStationAvailable = true;
                mLinearLayoutInfoIcon.setClickable(true);
            }
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "onCurrentStationChanged stationInfo");
        }



        TraceLog.exitLog();
    }

    /**
     * @brief Function used to handle info button click
     */
    private void handleInfoButtonClick() {
        TraceLog.entryLog();
        boolean isInfoPopupShown = DabInfoPopupFragment.isInfoPopupShown();
        mLogUtility.info(MediaHmiLogIds.DAB_INFO_POPUP_OPEN_STATUS_ON_CLICK, isInfoPopupShown);
        if (ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface()
                .getAnnouncementActiveStatus()) {
            AnnouncementHandler.getInstance().cancelPopup();
        }
        TraceLog.log(Log.INFO, TAG, "info popup mMetaInfo : " + mMetaInfo);
        if (mMetaInfo != null && mMetaInfo.getStationInfo() != null
                && mMetaInfo.getStationInfo().getStationName() != null
                && !mMetaInfo.getStationInfo().getStationName().isEmpty()) {
            if (mAlbumArtBitmap != null) {
                mMetaInfo.setAlbumArtBitmap(mAlbumArtBitmap);
            }
            TraceLog.log(Log.INFO, MediaConstants.TAG, "getAlbumArtBitmap : " + mMetaInfo.getAlbumArtBitmap());
            if (mDabInfoPopup != null) {
                DabInfoPopupFragment.setsInfoPopupShown(!isInfoPopupShown);
                mMetaInfo.getStationInfo().setStationName(mTextStationName.getText().toString());
                mDabInfoPopup.setMetaDataInfo(mMetaInfo, mDabLinkingStatus, mFmLinkingStatus, mDlTextStatus);
                mDabInfoPopup.onInfoClicked();
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "mIBasePager is null");
            }
        } else if (mDabInfoPopup != null) {
            DabInfoPopupFragment.setsInfoPopupShown(!isInfoPopupShown);
            mDabInfoPopup.setMetaDataInfo(mMetaInfo, mDabLinkingStatus, mFmLinkingStatus, mDlTextStatus);
            mDabInfoPopup.onInfoClicked();
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT, "In else case,mDabInfoPopup is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show invalid preset fallback.
     * @param receptionStatus : Reception status.
     */
    private void showInvalidPresetFallback(int receptionStatus) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_META_DATA_FRAGMENT_INVALID_FALLBACK,
                new Integer[] {receptionStatus, MediaUtils.booleanToInt(mIsHandlerRunning)});
        if (receptionStatus == RadioConstants.Reception.RECEPTION_LOSS_SHORT) {
            //when two invalid presets are tuned within 10sec the first handler should be removed.
            removeHandler();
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
     * @breif Method to enable and disable info popup button
     * @param enable : flag to set the current status of info button
     */
    private void enableInfoPopupButton(boolean enable) {
        TraceLog.entryLog();
        int infoTextColor;
        if (mContext != null) {
            if (enable) {
                mInfoDrawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_info_40);
                infoTextColor = MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1);
                mLinearLayoutInfoIcon.setEnabled(true);
            } else {
                mInfoDrawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_info_disabled_40);
                infoTextColor = MediaUtils.getColorResource(mContext,
                        hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1);
                mLinearLayoutInfoIcon.setEnabled(false);
            }
            if (mInfoDrawable != null) {
                mImageInfoButton.setImageDrawable(mInfoDrawable);
            }
            if ((MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext))
                    && mInfoText != null) {
                mInfoText.setTextColor(infoTextColor);
            }

        } else {
            TraceLog.log(Log.INFO, TAG, "mContext is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief onPause method of Fragment
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        if (mDabGenericPopup != null) {
            mDabGenericPopup.unRegisterReceiver();
        }
        Handler handler = new Handler();
        handler.postDelayed(() -> {
            if (mDabInfoPopup != null && DabInfoPopupFragment.isInfoPopupShown() && mTopActivity != null
                    && !mTopActivity.equalsIgnoreCase(Constants.NORMAL_RVC_ACTIVITY_NAME)) {
                // if dab info popup is showing, then it should be dismissed on module switch.
                // If camera screen is opened, dont close info popup on returning to DAB now playing
                DabInfoPopupFragment.setsInfoPopupShown(false);
                mDabInfoPopup.onInfoClicked();
            }
        }, Constants.TOP_ACTIVITY_UPDATE_DELAY);
        cancelDabGenericPopUp();
        clearAlbumArt();
        TraceLog.exitLog();
    }

    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        if (mRadioMetadataPresenter != null) {
            TraceLog.log(Log.INFO, TAG, "Presenter active ");
            handleAfStatusIconVisibility(mRadioMetadataPresenter.getAfStatus());
        }
        mIsPlayingTab = true;
        mDabGenericPopup = new DabGenericPopup(mContext);
        if (getActivity() != null && isAdded() && isVisible() && mAlbumArt != null) {
            if (mDabNowPlayingFragment != null) {
                setAlbumArtBgVisibility(!DabUtilities.isEpgListShown());
            }
            mImageCoverArt.setImageBitmap(mAlbumArt);
            TraceLog.log(Log.INFO, "mAlbumArt ", "pageSelected invoked" + mAlbumArt);
        } else {
            TraceLog.log(Log.INFO, TAG, "mAlbumArt is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief onDestroy method of Fragment
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        cancelDabGenericPopUp();
        clearAlbumArt();
        TraceLog.exitLog();
    }

    /**
     * Method to cancel DD pop up if showing
     */
    private void cancelDabGenericPopUp() {
        TraceLog.entryLog();
        if (DabGenericPopup.getIsShowing()) {
            TraceLog.log(Log.INFO, TAG, "Showing status Fn not available popup : "
                    + DabGenericPopup.getIsShowing());
            mLogUtility.info(DabHmiLogIds.DAB_FUNCTION_AVAILABILITY_POPUP_STATUS,
                    DabGenericPopup.getIsShowing());
            DabGenericPopup.setsIsShowing(false);
            if (mDabGenericPopup != null) {
                mDabGenericPopup.dismissPopup();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief clear stored album art
     */
    private void clearAlbumArt() {
        TraceLog.entryLog();
        if (isAdded() && mContext != null) {
            ((MediaMainActivity) mContext).updateAlbumArtWithDelay(null);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method get triggered when tab is selected
     */
    public void pageSelected() {
        TraceLog.entryLog();
        mIsPlayingTab = true;
        if (getActivity() != null && isVisible() && isAdded() && mAlbumArt != null) {
            if (mDabNowPlayingFragment != null) {
                setAlbumArtBgVisibility(!DabUtilities.isEpgListShown());
            }
            mImageCoverArt.setImageBitmap(mAlbumArt);
            TraceLog.log(Log.INFO, "mAlbumArt ", "pageSelected invoked" + mAlbumArt);
        } else {
            TraceLog.log(Log.INFO, TAG, "mAlbumArt is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method get triggered when tab is unselected
     */
    public void pageUnselected() {
        TraceLog.entryLog();
        if (mDabInfoPopup != null && DabInfoPopupFragment.isInfoPopupShown()) {
            // if dab info popup is showing, then it should be dismissed while loading new station
            DabInfoPopupFragment.setsInfoPopupShown(false);
            mDabInfoPopup.onInfoClicked();
        }
        mIsPlayingTab = false;
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mAlbumArt = null;
        mAlbumArtBitmap = null;
    }

    /**
     * @brief Method is used to set album art when closed
     * @param albumArt  : Album art image.
     */
    public void setAlbumArt(Bitmap albumArt) {
        TraceLog.entryLog();
        if (albumArt != null) {
            mImageCoverArt.setImageBitmap(albumArt);
            mAlbumArt = albumArt;
            TraceLog.log(Log.INFO, "setAlbumArt ", "setAlbumArt" + albumArt);
        } else {
            TraceLog.log(Log.INFO, TAG, "Album art is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return preset popup open status
     */
    private boolean isPresetPopupOpen() {
        TraceLog.exitLog();
        TraceLog.exitLog();
        MixedPresetFragment mixedPresetFragment = new MixedPresetFragment();
        return mixedPresetFragment.isPresetPopupOpen();
    }

    /**
     * @brief Method is called to set visibility of album art in background.
     * @param showHide : visibility of album art in background.
     */
    public void setAlbumArtBgVisibility(boolean showHide) {
        TraceLog.entryLog();
        if ((getActivity() != null && isVisible() && isAdded()
                && mRadioMetadataPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.PLAYING_FRAGMENT) || isPresetPopupOpen()) {
            if (showHide && mSlideShowStatus
                   == RadioConstants.DisplayImageType.DISPLAY_IMAGE_TYPE_ALBUMART) {
                if (mAlbumArt != null) {
                    ((MediaMainActivity) getActivity()).updateAlbumArtWithDelay(DabUtilities
                            .blur(mAlbumArt, getActivity()));
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "mAlbumArt");
                }
            } else {
                ((MediaMainActivity) getActivity()).updateAlbumArtWithDelay(null);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "metadata fragment is not added");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to set background of info button
     */
    public void setbackgroundIcon() {
        if (DabInfoPopupFragment.isInfoPopupShown()) {
            mLinearLayoutInfoIcon.setSelected(true);
        } else {
            mLinearLayoutInfoIcon.setSelected(false);
        }
    }


    /**
     * @brief Method to update afStatus.
     * @param afStatus : afStatus status.
     */
    private void handleAfStatusIconVisibility(int afStatus) {
        TraceLog.entryLog();
        Drawable mDrawableAf;
        if (afStatus == MediaConstants.CONST_ZERO) {
            mAfStatusIconLayout.setVisibility(View.VISIBLE);
            mDrawableAf = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_alternative_frequency_off_56);
            TraceLog.log(Log.INFO, TAG,
                    "on updateView if handleAfStatusIconVisibility afstatus" + afStatus);
            mAfStatusIconImageView.setImageDrawable(mDrawableAf);
        } else {
            mAfStatusIconLayout.setVisibility(View.INVISIBLE);
            TraceLog.log(Log.INFO, TAG,
                    "on updateView else handleAfStatusIconVisibility afstatus" + afStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to handle slideshow click
     */
    public void handleSlideShowClick() {
        int state = mRadioMetadataPresenter.getJudgementState(mJudgementType);
        if (state == Constants.JudgmentState.NOT_RESTRICTED) {
            if (getFragmentManager() != null && !DabInfoPopupFragment.isInfoPopupShown()) {
                if (mDabZoomedSlideshowFragment == null) {
                    mDabZoomedSlideshowFragment = new DabZoomedSlideshowFragment();
                }
                if (!mDabZoomedSlideshowFragment.isZoomedSlideshowShown()) {
                    if (mMetaInfo != null) {
                        mMetaInfo.setAlbumArtBitmap(mAlbumArtBitmap);
                        Bundle bundle = new Bundle();
                        bundle.putParcelable(MediaStringConstants.DAB_SLIDESHOW_BUNDLE_KEY, mMetaInfo);
                        mDabZoomedSlideshowFragment.setArguments(bundle);
                    }
                    FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
                    mDabZoomedSlideshowFragment.show(fragmentTransaction,
                            DabZoomedSlideshowFragment.class.getSimpleName());
                    mDabZoomedSlideshowFragment.setsZoomedSlideshowShown(true);
                    mLogUtility.info(DabHmiLogIds.DAB_HMI_ZOOMED_SLIDESHOW_SHOWN_STATUS,
                            mDabZoomedSlideshowFragment.isZoomedSlideshowShown());
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "getFragmentManager is null");
            }
        } else if (state == Constants.JudgmentState.RESTRICTED) {
            DabGenericPopup.setsIsShowing(true);
            mDabGenericPopup.showPopup(MediaConstants.MediaPopupType.ONE_BUTTON,
                    MediaUtils.getStringFromResource(getContext(),
                            hmi.common.resources.R.string.media_text_popup_vehicle_in_motion_function));
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Error!! State not recognised");
        }
    }

    /**
     * @brief Method is used to handle extra button click
     */
    public void handleExtraButtonClick() {
        TraceLog.entryLog();
        if (mDabNowPlayingFragment != null
                && !DabUtilities.isEpgListShown() && !DabGenericPopup.getIsShowing()) {
            int state = mRadioMetadataPresenter.getJudgementState(mJudgementType);
            mLogUtility.info(DabHmiLogIds.DAB_METAFRGMNT_HANDLE_CLICK, state);
            if (mDabInfoPopup != null && DabInfoPopupFragment.isInfoPopupShown()) {
                DabInfoPopupFragment.setsInfoPopupShown(false);
                mDabInfoPopup.onInfoClicked();
            }
            if (state == Constants.JudgmentState.NOT_RESTRICTED) {
                mDabNowPlayingFragment.onExtraButtonClick(mContext);
                mDabNowPlayingFragment.setEpgListVisibility(MediaConstants.CONST_TRUE);
            } else if (state == Constants.JudgmentState.RESTRICTED) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                DabGenericPopup.setsIsShowing(true);
                mDabGenericPopup.showPopup(MediaConstants.MediaPopupType.ONE_BUTTON,
                        MediaUtils.getStringFromResource(mContext,
                                hmi.common.resources.R.string.media_text_popup_vehicle_in_motion_function));
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Judgement state is not recognised");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "Either EPG list or DabGenericPopup is already showing or mDabNowPlayingFragment is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to update extra button.
     */
    private void updateExtraButton() {
        TraceLog.entryLog();
        int state = mRadioMetadataPresenter.getJudgementState(mJudgementType);
        int extraTextColor;
        Drawable extraIconDrawable;
        Drawable extraLayoutBackground;
        if (state == Constants.JudgmentState.NOT_RESTRICTED) {
            extraIconDrawable = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_circle_24);
            extraTextColor = MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_fg_text_color_1);
            extraLayoutBackground = MediaUtils.getImageResource(
                    mContext, hmi.common.resources.R.drawable.app_bt_1_bg);
            mExtraIcon.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
        } else {
            extraIconDrawable = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_circle_disabled_24);
            extraTextColor = MediaUtils.getColorResource(mContext,
                    hmi.common.resources.R.color.color_app_grp_bt_1_disabled_fg_text_color_1);
            extraLayoutBackground = MediaUtils.getImageResource(
                    mContext, hmi.common.resources.R.drawable.app_bt_1_bg_disabled);
            mExtraIcon.setSoundEffectsEnabled(MediaConstants.CONST_FALSE);
        }
        if ((MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext))
                && mExtraIconOne != null && mExtraIconTwo != null && mExtraIconThree != null) {
            mExtraIconOne.setImageDrawable(extraIconDrawable);
            mExtraIconTwo.setImageDrawable(extraIconDrawable);
            mExtraIconThree.setImageDrawable(extraIconDrawable);
        }
        mExtraText.setTextColor(extraTextColor);
        mExtraIcon.setBackground(extraLayoutBackground);
        TraceLog.exitLog();
    }



    /**
     * @brief Function to notify top activity change
     * @param topActivity : top Activity
     */
    @Override
    public void notifyTopActivityChange(String topActivity)  {
        TraceLog.entryLog();
        if (isAdded() && topActivity != null) {
            mTopActivity = topActivity;
            mLogUtility.info(MediaHmiLogIds.DAB_METADATA_TOP_ACT_CHANGE, topActivity);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief This callback is notified when Slide Show settings get changed.
     * @param type : Display type of Slideshow
     */
    @Override
    public void onDisplayImageTypeChanged(int type) {
        TraceLog.entryLog();
        mSlideShowStatus = type;
        mLogUtility.info(DabHmiLogIds.DAB_SLIDE_SHOW_DISPLAY_STATUS_ON_DISPLAY_TYPE_CHANGED,
                mSlideShowStatus);
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "onDisplayImageTypeChanged mSlideShowStatus" + mSlideShowStatus);
        updateSlideShowImage(mRadioMetadataPresenter.getCurrentMetadata());
        TraceLog.exitLog();
    }

}
