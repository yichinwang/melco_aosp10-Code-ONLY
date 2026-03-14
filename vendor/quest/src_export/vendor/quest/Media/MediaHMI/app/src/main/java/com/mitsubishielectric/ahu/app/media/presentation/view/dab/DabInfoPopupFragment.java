/**
 * @file DabInfoPopupFragment.java
 * @brief This file contains the implementation
 * of the Dab fetching data and progress display fragment
 * @copyright COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Aysha Thasneem G
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaStringConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.RadioUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioMetadataPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioMetadataPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioMetadataView;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabComponentInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.DabServiceInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.EnsembleInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * A simple {@link Fragment} subclass.
 */
public class DabInfoPopupFragment extends MediaBaseFragment implements IRadioMetadataView, View.OnClickListener {

    /**
     * Image View to store SInfoPopupShown status
     */
    private static boolean sInfoPopupShown = false;

    /**
     * LogUtility Instance.
     */
    private final LogUtility mLogUtility;

    /**
     * Variable to store afStatus.
     */
    private int mSlideShowStatus = MediaConstants.ITEM_INVALID;


    /**
     * Image View to store Cover/Album art.
     */
    private ImageView mImageCoverArt;

    /**
     * Linear layout for close icon background
     */
    private LinearLayout mLinearLayoutCloseButton;

    /**
     * Linear layout for ensemble
     */
    private LinearLayout mLinearLayoutEnsemble;

    /**
     * Text view to store station name in expanded view
     */
    private TextView mTextExpandedStationName;

    /**
     * Text view to store genre name in expanded view
     */
    private TextView mTextExpandedGenreName;

    /**
     * Text view to store ensemble name in expanded view
     */
    private TextView mTextExpandedEnsembleName;

    /**
     * Text view to store Dls+ information on expanded view (Artist / Composer / Conductor / Band)
     */
    private TextView mTextExpandedDlsPlusInfoRowOne;

    /**
     * Text view to store Dls+ information on expanded view (Title / Composition / Comment)
     */
    private TextView mTextExpandedDlsPlusInfoRowTwo;

    /**
     * Text view to store Dls+ information on expanded view (Album / Movement / Comment)
     */
    private TextView mTextExpandedDlsPlusInfoRowThree;

    /**
     * Text view to store Dls information on expanded view
     */
    private TextView mTextExpandedDlsInfo;

    /**
     * Text view to store genre label
     */
    private TextView mExpandedLabelGenreName;

    /**
     * Text view to store ensemble label
     */
    private TextView mExpandedLabelEnsembleName;

    /**
     * Text view to store info label
     */
    private TextView mExpandedLabelInfoDetails;

    /**
     * Instance of class MetaInfo
     */
    private MetaInfo mMetaInfo;

    /**
     * Instance of IDabInfoPopup interface.
     */
    private IDabInfoPopup mDabInfoPopup;

    /**
     * Variable to store status of comment from second line and disable third line comment
     */
    private boolean mCommentCheckType;

    /**
     * Variable to store dl text status.
     */
    private String mDlTextStatus;

    /**
     * Member variable to keep object of default album art drawable.
     */
    private Drawable mDefaultAlbumArtDrawable;

    /**
     * Bitmap to store the default image.
     */
    private Bitmap mDefaultImageBitmap;

    /**
     * Interface for metadata presenter implementation.
     */
    private IRadioMetadataPresenter mRadioMetadataPresenter;

    /**
     * Variable to store the status of handler.
     */
    private boolean mIsHandlerRunning = false;

    /**
     * Instance of handler.
     */
    private Handler mHandler = new Handler();

    /**
     * Variable  to store album art image.
     */
    private Bitmap mAlbumArt;

    /**
     * Variable to keep context.
     */
    private Context mContext;

    /**
     * Variable  to store last link status
     */
    private boolean mLinkingCheck = false;

    /**
     * Implementation of runnable for station not found popup.
     */
    private Runnable mRunnable = new Runnable() {
        @Override
        public void run() {
            if (mRadioMetadataPresenter.getReceptionStatus()
                    == RadioConstants.Reception.RECEPTION_LOSS_SHORT) {
                mTextExpandedDlsInfo.setVisibility(View.VISIBLE);
                mTextExpandedDlsInfo.setText(MediaUtils.getStringFromResource(mTextExpandedDlsInfo.getContext(),
                        hmi.common.resources.R.string.radio_dab_antenna_disconnect_text));
            }
            mIsHandlerRunning = false;
        }
    };

    /**
     *  DabInfoPopupFragment Constructor
     */
    public DabInfoPopupFragment() {
        mRadioMetadataPresenter = new RadioMetadataPresenterImpl(this);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        initBaseFragment(mRadioMetadataPresenter);
        // Required empty public constructor
    }

    /**
     * @brief Fragment life cycle method onCreate
     * @param savedInstanceState : object of Bundle
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mMetaInfo = getArguments().getParcelable(MediaStringConstants.DAB_META_INFO_BUNDLE_KEY);
            mDlTextStatus = getArguments().getString(MediaConstants.DB_DL_TXT_STATUS);
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "getArguments null");
        }
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param  inflater           : Object of LayoutInflater.
     * @param  container          : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return View               : Return View.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_dab_info_popup, container, false);
        mContext = view.getContext();
        mImageCoverArt = view.findViewById(R.id.image_cover_art);
        mTextExpandedStationName = view.findViewById(R.id.text_expanded_station);
        mTextExpandedGenreName = view.findViewById(R.id.text_expanded_genre);
        mTextExpandedEnsembleName = view.findViewById(R.id.text_expanded_ensamble);
        mTextExpandedDlsInfo = view.findViewById(R.id.text_expanded_dls_info);
        mTextExpandedDlsPlusInfoRowOne = view.findViewById(R.id.text_expanded_dls_info_one);
        mTextExpandedDlsPlusInfoRowTwo = view.findViewById(R.id.text_expanded_dls_info_two);
        mTextExpandedDlsPlusInfoRowThree = view.findViewById(R.id.text_expanded_dls_info_three);
        TextView mExpandedLabelStationName = view.findViewById(R.id.text_expanded_station_label);
        mExpandedLabelStationName.setText(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.dab_textview_label_station_expanded));
        mExpandedLabelGenreName = view.findViewById(R.id.text_expanded_genre_label);
        mExpandedLabelGenreName.setText(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.dab_textview_label_genre_expanded));
        mExpandedLabelEnsembleName = view.findViewById(R.id.text_expanded_ensamble_label);
        mLinearLayoutEnsemble = view.findViewById(R.id.linear_layout_metadata_info_ensamble_raw);
        mExpandedLabelEnsembleName.setText(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.dab_textview_label_ensamble_expanded));
        mExpandedLabelInfoDetails = view.findViewById(R.id.text_expanded_dls_info_label);
        mExpandedLabelInfoDetails.setText(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.dab_textview_label_info_expanded));

        if (mMetaInfo != null && mMetaInfo.getStationInfo() != null) {
            if (mMetaInfo.getStationInfo().getStationName() != null) {
                mTextExpandedStationName.setText(MediaConstants.EMPTY_SPACE_STRING
                        .concat(mMetaInfo.getStationInfo()
                                .getStationName()));
            }
            if (mMetaInfo.getStationInfo().getGenreName() != null) {
                String genreName = MediaUtils.getStringResource(mContext,
                        mMetaInfo.getStationInfo().getGenreName());
                if (genreName != null) {
                    mTextExpandedGenreName.setText(genreName);
                }
            }
        }
        mSlideShowStatus = mRadioMetadataPresenter.getDisplayImageType();
        mDefaultAlbumArtDrawable = MediaUtils.getImageResource(mContext,
                hmi.common.resources.R.drawable.graphics_dab_picture_not_available);
        mDefaultImageBitmap = MediaUtils.getDefaultImageBitmap(mDefaultAlbumArtDrawable);
        updateSlideShowImage(mMetaInfo);
        loadExpandMetadata(mMetaInfo, true);
        mLinearLayoutCloseButton = view.findViewById(R.id.linear_layout_close_button);
        mLinearLayoutCloseButton.setOnClickListener(this);
        if (mDlTextStatus.equals(MediaUtils.getStringFromResource(mContext,
                hmi.common.resources.R.string.radio_dab_antenna_disconnect_text))
                || mDlTextStatus.equals(MediaConstants.EMPTY_STRING)) {
            mTextExpandedDlsInfo.setText(mDlTextStatus);
        }
        return view;
    }

    /**
     * @brief Function used to set context of IBasePager Interface
     */
    public static boolean isInfoPopupShown() {
        return sInfoPopupShown;
    }

    /**
     * @brief Function used to set context of IBasePager Interface
     */
    public static void setsInfoPopupShown(boolean sInfoPopupShown) {
        DabInfoPopupFragment.sInfoPopupShown = sInfoPopupShown;
    }

    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        if (viewId == R.id.linear_layout_close_button) {
            setsInfoPopupShown(false);
            mDabInfoPopup.onInfoClicked();
            mDabInfoPopup.setAlbumArtBitmap(mAlbumArt);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function used to set context of IBasePager Interface
     */
    public void setContext(IDabInfoPopup iDabInfoPopup) {
        mDabInfoPopup = iDabInfoPopup;
    }

    /**
     * @brief Method is used to notify radio metadata.
     * @param metadataInfo : Metadata information.
     */
    @Override
    public void onMetaDataChanged(MetaInfo metadataInfo) {
        TraceLog.entryLog();
        loadExpandMetadata(metadataInfo, false);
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
        mMetaInfo = metaInfo;
        if (!metaInfo.getStationInfo().isServiceLink() || metaInfo.getStationInfo().isDabLink()) {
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
        if (!metaInfo.getStationInfo().isServiceLink()) {
            updateAlbumArt(metaInfo);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked when station change happens.
     * @param stationInfo : Station info object
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (stationInfo != null) {
            mLogUtility.info(DabHmiLogIds.DAB_STATION_INFO_DAB_LINKING,
                    "INFO " + stationInfo.isDabLink());
            mLogUtility.info(DabHmiLogIds.DAB_STATION_INFO_FM_LINKING,
                    "INFO " + stationInfo.isFmLink());
            if (stationInfo.isDabLink()) {
                mExpandedLabelInfoDetails.setVisibility(View.VISIBLE);
                Drawable drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.graphics_dab_picture_not_available);
                mImageCoverArt.setImageDrawable(drawable);
                mAlbumArt = null;
                mLinkingCheck = true;
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "onCurrentStationChanged: default image set");
            } else if (stationInfo.isFmLink()) {
                Drawable drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.graphics_dab_linking_album_art);
                mImageCoverArt.setImageDrawable(drawable);
                mExpandedLabelInfoDetails.setVisibility(View.GONE);
                mTextExpandedDlsInfo.setText(RadioConstants.EMPTY_STRING);
                mTextExpandedDlsPlusInfoRowOne.setText(RadioConstants.EMPTY_STRING);
                mTextExpandedDlsPlusInfoRowTwo.setText(RadioConstants.EMPTY_STRING);
                mTextExpandedDlsPlusInfoRowThree.setText(RadioConstants.EMPTY_STRING);
                mAlbumArt = null;
                mLinkingCheck = true;
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "onCurrentStationChanged: DAB->FM image set");
            } else {
                if (stationInfo.getBandMode() == Constants.SourceType.DAB
                        && mLinkingCheck) {
                    mExpandedLabelInfoDetails.setVisibility(View.VISIBLE);
                    Drawable drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.graphics_dab_picture_not_available);
                    mImageCoverArt.setImageDrawable(drawable);
                    mAlbumArt = null;
                    mLinkingCheck = false;
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "onCurrentStationChanged: default image set");

                }
            }
            showStationNotFoundOnAnteenaDisconnect();
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "onCurrentStationChanged stationInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to show station not available when antenna is disconnected.
     */
    private void showStationNotFoundOnAnteenaDisconnect() {
        TraceLog.entryLog();
        if (mIsHandlerRunning) {
            mHandler.removeCallbacks(mRunnable);
        }
        if (mRadioMetadataPresenter.getReceptionStatus() == RadioConstants.Reception.RECEPTION_LOSS_SHORT) {
            mIsHandlerRunning = true;
            mHandler.postDelayed(mRunnable, MediaConstants.DELAY_STATION_NOT_FOUND);
        } else {
            mIsHandlerRunning = false;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to update station logo on ui.
     * @param stationInfo : Current station info
     */
    private void updateStationLogo(StationInfo stationInfo) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_SLIDE_SHOW_DISPLAY_STATUS_UPDATE_STATION_LOGO,
                mSlideShowStatus);
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "updateStationLogo mSlideShowStatus" + mSlideShowStatus);
        if (!stationInfo.isServiceLink()) {
            if (stationInfo.getStationLogoBitmap() != null) {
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
            } else {
                Drawable drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.graphics_dab_picture_not_available);
                mImageCoverArt.setImageDrawable(drawable);
                mAlbumArt = null;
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
        mLogUtility.info(DabHmiLogIds.DAB_SLIDE_SHOW_DISPLAY_STATUS_UPDATE_ALBUM_ART,
                mSlideShowStatus);
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "updateAlbumArt mSlideShowStatus" + mSlideShowStatus);
        if (metaInfo.getAlbumArtId() > RadioConstants.ALBUMART_INVALID_IMAGE
                && metaInfo.getAlbumArtBitmap() != null) {
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "getAlbumArtBitmap : " + metaInfo.getAlbumArtBitmap());
            if (mSlideShowStatus == RadioConstants.DisplayImageType.DISPLAY_IMAGE_TYPE_NONE) {
                mImageCoverArt.setImageBitmap(mDefaultImageBitmap);
                mAlbumArt = mDefaultImageBitmap;
            } else if (mSlideShowStatus == RadioConstants.DisplayImageType.DISPLAY_IMAGE_TYPE_ALBUMART) {
                mAlbumArt = metaInfo.getAlbumArtBitmap();
                mImageCoverArt.setImageBitmap(mAlbumArt);
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        "UpdateAlbumArt Invalid Slideshow setting");
            }

        } else {
            Drawable drawable = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.graphics_dab_picture_not_available);
            mImageCoverArt.setImageDrawable(drawable);
            mAlbumArt = null;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for load meta data information.
     * @param metadataInfo : Meta data information.
     */
    private void loadExpandMetadata(MetaInfo metadataInfo, boolean type) {
        TraceLog.entryLog();
        if (metadataInfo != null) {
            StationInfo stationInfo = metadataInfo.getStationInfo();
            if (stationInfo != null) {
                String genre;
                genre = stationInfo.getGenreName();
                DabComponentInfo dabComponentInfo = stationInfo.getDabComponentInfo();
                DabServiceInfo dabServiceInfo = stationInfo.getDabServiceInfo();
                String serviceLabel = dabServiceInfo.getLabel();
                String serviceShortLabel = dabServiceInfo.getShortLabel();
                String componentLabel = dabComponentInfo.getLabel();
                String componentShortLabel = dabComponentInfo.getShortLabel();
                int stationComponentType = dabComponentInfo.getSCIdSType();
                TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "DAB_STATION_TYPE : "
                        + "serviceLabel: " + serviceLabel + "serviceShortLabel: " + serviceShortLabel
                        + "stationComponentType: " + stationComponentType + "ComponentLAbel : " + componentLabel
                        + "ComponentShortLabel: " + componentShortLabel);
                if (!metadataInfo.getStationInfo().isServiceLink() || mRadioMetadataPresenter.getCurrentSourceState()
                        .getSourceType() == metadataInfo.getStationInfo().getBandMode()) {
                    String stationNameText = serviceLabel;
                    if (RadioUtils.isShortLabelSupportedRegion(RadioUtils.getCountryCode())
                            && (MediaUtils.isSeven(mContext))) {
                        serviceLabel = serviceShortLabel;
                    }
                    if (stationComponentType == RadioConstants.dabStationComponentType.DAB_SCIDS_TYPE_PRIMARY
                            && serviceLabel != null) {
                        stationNameText = serviceLabel;
                    } else {
                        if (componentShortLabel != null) {
                            stationNameText = serviceLabel
                                    + MediaConstants.HYPHEN_STRING_SPACE + componentShortLabel;
                        }
                    }
                    mTextExpandedStationName.setText(stationNameText);
                }
                if (genre != null && !genre.equals(MediaConstants.EMPTY_SPACE_STRING)
                        && !genre.equals(MediaConstants.EMPTY_STRING)) {
                    String genreName = MediaUtils.getStringResource(mContext, genre);
                    if (genreName != null) {
                        mExpandedLabelGenreName.setVisibility(View.VISIBLE);
                        mTextExpandedGenreName.setVisibility(View.VISIBLE);
                        if (!metadataInfo.getStationInfo().isServiceLink() || mRadioMetadataPresenter
                                .getCurrentSourceState().getSourceType() == metadataInfo.getStationInfo()
                                .getBandMode()) {
                            mTextExpandedGenreName.setText(genreName);
                        }
                    } else {
                        mExpandedLabelGenreName.setVisibility(View.GONE);
                        mTextExpandedGenreName.setVisibility(View.GONE);
                    }
                }
                EnsembleInfo ensemble;
                ensemble = stationInfo.getEnsembleInfo();
                if (ensemble != null) {
                    String ensembleName = ensemble.getName();
                    if ((ensembleName != null) && (!ensembleName.isEmpty())) {
                        mExpandedLabelEnsembleName.setVisibility(View.VISIBLE);
                        mTextExpandedEnsembleName.setVisibility(View.VISIBLE);
                        mLinearLayoutEnsemble.setVisibility(View.VISIBLE);
                        mTextExpandedEnsembleName.setText(ensembleName);
                    } else {
                        mExpandedLabelEnsembleName.setVisibility(View.GONE);
                        mTextExpandedEnsembleName.setVisibility(View.GONE);
                        mLinearLayoutEnsemble.setVisibility(View.GONE);
                    }
                }
            }

            mTextExpandedDlsPlusInfoRowOne.setVisibility(View.INVISIBLE);
            mTextExpandedDlsPlusInfoRowTwo.setVisibility(View.INVISIBLE);
            mTextExpandedDlsPlusInfoRowThree.setVisibility(View.INVISIBLE);
            mTextExpandedDlsInfo.setVisibility(View.GONE);
            mExpandedLabelInfoDetails.setVisibility(View.GONE);

            String wordOne = getFirstLineDlsInfoPriorityForPopup(metadataInfo);
            String wordTwo = getSecondLineDlsInfoPriorityForPopup(metadataInfo);
            String wordThree = getThirdLineDlsInfoPriorityForPopup(metadataInfo);
            if (!wordOne.isEmpty()) {
                mTextExpandedDlsPlusInfoRowOne.setVisibility(View.VISIBLE);
            }
            if (!wordTwo.isEmpty()) {
                mTextExpandedDlsPlusInfoRowTwo.setVisibility(View.VISIBLE);
            }
            if (!wordThree.isEmpty()) {
                mTextExpandedDlsPlusInfoRowThree.setVisibility(View.VISIBLE);
            }
            if (!metadataInfo.getStationInfo().isServiceLink() || mRadioMetadataPresenter.getCurrentSourceState()
                    .getSourceType() == metadataInfo.getStationInfo().getBandMode()) {
                mTextExpandedDlsPlusInfoRowOne.setText(MediaConstants.EMPTY_SPACE_STRING.concat(wordOne));
                mTextExpandedDlsPlusInfoRowTwo.setText(MediaConstants.EMPTY_SPACE_STRING.concat(wordTwo));
                mTextExpandedDlsPlusInfoRowThree.setText(MediaConstants.EMPTY_SPACE_STRING.concat(wordThree));
            } else {
                mTextExpandedDlsPlusInfoRowOne.setText(RadioConstants.EMPTY_STRING);
                mTextExpandedDlsPlusInfoRowTwo.setText(RadioConstants.EMPTY_STRING);
                mTextExpandedDlsPlusInfoRowThree.setText(RadioConstants.EMPTY_STRING);
            }

            String dlsInfo = metadataInfo.getRadioText();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "dlsInfo " + dlsInfo);

            if ((wordOne.isEmpty()) && (wordTwo.isEmpty()) && (wordThree.isEmpty())
                    && (dlsInfo != null && !dlsInfo.isEmpty())) {
                mTextExpandedDlsPlusInfoRowOne.setVisibility(View.GONE);
                mTextExpandedDlsPlusInfoRowTwo.setVisibility(View.GONE);
                mTextExpandedDlsPlusInfoRowThree.setVisibility(View.GONE);
                mTextExpandedDlsInfo.setVisibility(View.VISIBLE);
                String dlText = dlsInfo.replaceAll(MediaConstants.RADIO_DAB_LINE_SEPARATOR_UNICODE,
                        System.getProperty(MediaConstants.RADIO_DAB_LINE_SEPARATOR));
                if (!metadataInfo.getStationInfo().isServiceLink() || mRadioMetadataPresenter.getCurrentSourceState()
                        .getSourceType() == metadataInfo.getStationInfo().getBandMode()) {
                    mTextExpandedDlsInfo.setText(dlText);
                } else {
                    mTextExpandedDlsInfo.setText(RadioConstants.EMPTY_STRING);
                }
            }

            if ((dlsInfo != null && !dlsInfo.isEmpty()) || !wordOne.isEmpty()
                    || !wordTwo.isEmpty() || !wordThree.isEmpty()) {
                mExpandedLabelInfoDetails.setVisibility(View.VISIBLE);
            }

            if (type) {
                if (metadataInfo.getStationInfo().isDabLink()) {
                    if (metadataInfo.getAlbumArtBitmap() != null) {
                        mImageCoverArt.setImageBitmap(metadataInfo.getAlbumArtBitmap());
                    } else {
                        TraceLog.log(Log.INFO, TAG, "onCurrentStationChanged Album art is null");
                    }
                    mAlbumArt = null;
                } else if (metadataInfo.getStationInfo().isFmLink()) {
                    Drawable drawable = MediaUtils.getImageResource(getContext(),
                            hmi.common.resources.R.drawable.graphics_dab_linking_album_art);
                    mImageCoverArt.setImageDrawable(drawable);
                    mExpandedLabelInfoDetails.setVisibility(View.GONE);
                    mTextExpandedDlsInfo.setText(RadioConstants.EMPTY_STRING);
                    mTextExpandedDlsPlusInfoRowOne.setText(RadioConstants.EMPTY_STRING);
                    mTextExpandedDlsPlusInfoRowTwo.setText(RadioConstants.EMPTY_STRING);
                    mTextExpandedDlsPlusInfoRowThree.setText(RadioConstants.EMPTY_STRING);
                    mAlbumArt = null;
                } else {
                    StationInfo currentStationInfo = mRadioMetadataPresenter.getCurrentMetadata().getStationInfo();
                    if (currentStationInfo == null
                            || (metadataInfo.getStationInfo().getId().getLogicalid()
                            != currentStationInfo.getId().getLogicalid())
                            || (metadataInfo.getStationInfo().getId().getPhysicalid()
                            != currentStationInfo.getId().getPhysicalid())) {

                        Drawable drawable = MediaUtils.getImageResource(getContext(),
                                hmi.common.resources.R.drawable.graphics_dab_picture_not_available);

                        mImageCoverArt.setImageDrawable(drawable);
                        mAlbumArt = null;
                    }
                }
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, MediaConstants.TAG, "metadataInfo is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update slide show first time.
     * @param metadataInfo : Meta data information.
     */
    private void updateSlideShowImage(MetaInfo metadataInfo) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_SLIDE_SHOW_DISPLAY_STATUS_INFO_POPUP,
                mSlideShowStatus);
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "updateSlideShowImage mSlideShowStatus" + mSlideShowStatus);
        if (metadataInfo != null
                && metadataInfo.getAlbumArtId() > RadioConstants.ALBUMART_INVALID_IMAGE
                && metadataInfo.getAlbumArtBitmap() != null) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "getAlbumArtId : " + metadataInfo.getAlbumArtId());
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "getAlbumArtBitmap : " + metadataInfo.getAlbumArtBitmap());
            if (mSlideShowStatus == RadioConstants.DisplayImageType.DISPLAY_IMAGE_TYPE_NONE) {
                mImageCoverArt.setImageBitmap(mDefaultImageBitmap);
                mAlbumArt = mDefaultImageBitmap;
            } else if (mSlideShowStatus == RadioConstants.DisplayImageType.DISPLAY_IMAGE_TYPE_ALBUMART) {
                mAlbumArt = metadataInfo.getAlbumArtBitmap();
                mImageCoverArt.setImageBitmap(mAlbumArt);
                TraceLog.log(Log.INFO, TAG, "ALBUM ART IS " + metadataInfo.getAlbumArtBitmap());
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        "updateSlideShowImage Invalid Slideshow setting");
            }

        } else {
            Drawable drawable = MediaUtils.getImageResource(getContext(),
                    hmi.common.resources.R.drawable.graphics_dab_picture_not_available);
            mImageCoverArt.setImageDrawable(drawable);
            mAlbumArt = null;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get first line priority Dls info from metadata for expanded view
     * @param metadataInfo : Meta data information.
     * @return String      : First priority Dls info (Artist / Composer / Conductor / Band)
     */
    private String getFirstLineDlsInfoPriorityForPopup(MetaInfo metadataInfo) {
        TraceLog.entryLog();
        String dlsInfo = MediaConstants.EMPTY_STRING;

        // Word one priority: Artist / Composer / Conductor / Band
        if (metadataInfo.getArtist() != null) {
            dlsInfo = metadataInfo.getArtist();
        } else if (metadataInfo.getComposer() != null) {
            dlsInfo = metadataInfo.getComposer();
        } else if (metadataInfo.getConductor() != null) {
            dlsInfo = metadataInfo.getConductor();
        } else if (metadataInfo.getBand() != null) {
            dlsInfo = metadataInfo.getBand();
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, MediaConstants.TAG, "Event not handled");
        }

        // Delete the last blank spaces from end.
        dlsInfo = dlsInfo.trim();
        TraceLog.exitLog();
        return dlsInfo;
    }

    /**
     * @brief Method to get second line priority Dls info from metadata for expanded view
     * @param metadataInfo : Meta data information.
     * @return String      : Second priority Dls info (Title / Composition / Comment)
     */
    private String getSecondLineDlsInfoPriorityForPopup(MetaInfo metadataInfo) {
        TraceLog.entryLog();
        String dlsInfo = MediaConstants.EMPTY_STRING;

        // Word two priority: Title / Composition / Comment.
        if (metadataInfo.getTitle() != null) {
            dlsInfo = metadataInfo.getTitle();
        } else if (metadataInfo.getComposition() != null) {
            dlsInfo = metadataInfo.getComposition();
        } else if (metadataInfo.getComment() != null) {
            dlsInfo = metadataInfo.getComment();
            mCommentCheckType = true;
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "case not handled");
        }

        // Delete the last blank spaces from end.
        dlsInfo = dlsInfo.trim();
        TraceLog.exitLog();
        return dlsInfo;
    }

    /**
     * @brief Method to get third line priority Dls info from metadata for expanded view
     * @param metadataInfo : Meta data information.
     * @return String      : Third priority Dls info (Album / Movement / Comment)
     */
    private String getThirdLineDlsInfoPriorityForPopup(MetaInfo metadataInfo) {
        TraceLog.entryLog();
        String dlsInfo = MediaConstants.EMPTY_STRING;

        // Word third priority: Album / Movement / Comment.
        if (metadataInfo.getAlbum() != null) {
            dlsInfo = metadataInfo.getAlbum();
        } else if (metadataInfo.getMovement() != null) {
            dlsInfo = metadataInfo.getMovement();
        } else if (metadataInfo.getComment() != null && !mCommentCheckType) {
            dlsInfo = metadataInfo.getComment();
        } else {
            mCommentCheckType = false;
            TraceLog.log(Log.INFO, MediaConstants.TAG, "unHandled case");
        }

        // Delete the last blank spaces from end.
        dlsInfo = dlsInfo.trim();
        TraceLog.exitLog();
        return dlsInfo;
    }

    /**
     * @brief Method to update the metadata container height.
     * @param text : Dl text to reflect in info pop up when station lost.
     */
    public void updateFailureMsg(String text) {
        mTextExpandedDlsInfo.setText(text);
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
