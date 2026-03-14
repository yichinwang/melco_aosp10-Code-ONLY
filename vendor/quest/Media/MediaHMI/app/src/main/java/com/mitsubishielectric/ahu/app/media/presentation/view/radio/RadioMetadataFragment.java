/**
 * @file        RadioMetadataFragment.java
 * @brief       This file contains the implementation of the radio metadata display fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.AsyncTask;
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

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.RadioUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioMetadataPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioMetadataPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.AnnouncementSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.FmSettingInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.MetaInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;


/**
 * @brief Implementation for RadioMetadataFragment class.
 *        RadioMetadataFragment class contains the implementations of Radio MetaDataFragment and
 *        also extends MediaBaseFragment class.
 */
public class RadioMetadataFragment extends MediaBaseFragment implements IRadioMetadataView {

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Text view to store program type.
     */
    private TextView mPgmType;

    /**
     * Text view to store radio frequency.
     */
    private TextView mFrequency;

    /**
     * Text view to store radio station name.
     */
    private TextView mStationName;

    /**
     * Text view to store artist name and title.
     */
    private TextView mFourthLine;

    /**
     * Text view to store artist name and song.
     */
    private TextView mFifthLine;

    /**
     * Text view to store frequency unit.
     */
    private TextView mTextFrequencyUnit;

    /**
     * Text view to store Ta flag status
     */
    private TextView mTextTaflag;

    /**
     * Instance of ImageView to display cover art.
     */
    private ImageView mCoverArt;

    /**
     * Linear Layout of station name.
     */
    private LinearLayout mStationNameLayout;

    /**
     * Linear Layout of AF status.
     */
    private LinearLayout mAfStatusIconLayout;

    /**
     * Instance of ImageView to display AF status.
     */
    private ImageView mAfStatusIconImageView;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Interface for metadata presenter implementation.
     */
    private IRadioMetadataPresenter mRadioMetadataPresenter;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * For identifying the Market Type.
     */
    private int mMarketType = Constants.MarketArea.EMEA;

    /**
     * Variable to store screen resolution for 10.1P screen
     */
    private boolean mScreenDensityTpoP = false;
    /**
     * Variable to store screen resolution for 10.1L screen
     */
    private boolean mScreenDensityTpoL = false;

    /**
     * Variable to store afStatus.
     */
    private int mAfStatus = MediaConstants.CONST_ZERO;

    /**
     * Variable to store screen resolution for 10.25 screen
     */
    private boolean mScreenDensityTptf = false;

    /**
     * Variable to store frequency unit
     */
    private String mFrequencyUnit;

    /**
     * Variable to store screen resolution for 8.4 screen
     */
    private boolean mScreenDensityEpf = false;

    /**
     * Variable to store screen resolution for 7 screen
     */
    private boolean mScreenDensitySeven = false;

    /**
     * Traffic announcement status
     */
    private boolean mTrafficAnnouncementStatus = false;

    /**
     * Instance of screenresolution
     */
    private ScreenResolution mScreenResolution;

    /**
     * Variable to store value of screen size.
     */
    private int mScreenSize;

    /**
     * Variable to store the market area.
     */
    private int mMarketArea;

    /**
     * Variable to store the boolean value for unit display.
     */
    private boolean mIsShowFrequency;

    /**
     * Instance of DrawableAm
     */
    private Drawable mDrawableAm;

    /**
     * Instance of mDrawableAF
     */
    private Drawable mDrawableAf;

    /**
     * Instance of DrawableFm
     */
    private Drawable mDrawableFm;

    /**
     * Member for keeping the instances of fmSettingInfo.
     */
    private FmSettingInfo mFmSettingInfo;

    /**
     * Member for keeping the instances of amSettingInfo.
     */
    private AmSettingInfo mAmSettingInfo;

    /**
     * @brief Radio Metadata fragment constructor.
     */
    public RadioMetadataFragment() {
        // public constructor
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRadioMetadataPresenter = new RadioMetadataPresenterImpl(this);
        initBaseFragment(mRadioMetadataPresenter);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                RadioMetadataFragment.class.getSimpleName());
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater : object of LayoutInflater.
     * @param  container : object of ViewGroup.
     * @param  savedInstanceState : object of Bundle.
     * @return View : return View.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_radio_metadata, container, false);
        mContext = view.getContext();
        mScreenResolution = ScreenResolution.getInstance(view.getContext());
        mScreenSize = mScreenResolution.getScreenSize();
        mMarketArea = ServiceInterfaceManager.getInstance().getRadioHmiData().getMarketArea();
        mIsShowFrequency = MediaUtils.doShowFrequencyUnit(mMarketArea);
        mMarketType = ServiceInterfaceManager.getInstance().getRadioHmiServiceInterface().getMarketType();
        mScreenDensityTpoP = MediaUtils.isTenPointOneP(mContext);
        mScreenDensityTpoL = MediaUtils.isTenPointOneL(mContext);
        mScreenDensityTptf = MediaUtils.isTenPointTwoFive(mContext);
        mScreenDensityEpf = MediaUtils.isEightPointFour(mContext);
        mScreenDensitySeven = MediaUtils.isSeven(mContext);
        mCoverArt = view.findViewById(R.id.image_radio_cover_art);
        mPgmType = view.findViewById(R.id.text_pgm_type);
        mFrequency = view.findViewById(R.id.text_frequency);
        mStationName = view.findViewById(R.id.text_station_name);

        mAfStatusIconLayout = view.findViewById(R.id.linear_layout_af_container);
        mAfStatusIconImageView = view.findViewById(R.id.image_view_af_icon);
        mAfStatusIconLayout.setVisibility(View.INVISIBLE);

        if (mScreenDensityTpoP || mScreenDensitySeven || mScreenDensityTptf) {
            mStationNameLayout = view.findViewById(R.id.linear_layout_metadata_psinfo_layout_station);
        }
        mFourthLine = view.findViewById(R.id.text_psname);
        mTextTaflag = view.findViewById(R.id.text_ta);
        mTextFrequencyUnit = view.findViewById(R.id.text_frequency_type);
        mTextFrequencyUnit.setText(RadioConstants.EMPTY_STRING);
        mTextTaflag.setText(MediaUtils.getStringResource(view.getContext(),
                hmi.common.resources.R.string.radio_textview_ta_flag));
        mTextTaflag.setVisibility(View.INVISIBLE);
        mStationName.setVisibility(View.INVISIBLE);
        mFourthLine.setVisibility(View.INVISIBLE);
        if (mScreenDensityEpf
                || mScreenDensityTpoL) {
            mFifthLine = view.findViewById(R.id.text_rdsinfo);
            mFifthLine.setVisibility(View.INVISIBLE);
        }
        mDrawableFm = MediaUtils.getImageResource(mContext,
                hmi.common.resources.R.drawable.ic_radio_fm_64);
        mDrawableAm = MediaUtils.getImageResource(mContext,
                hmi.common.resources.R.drawable.ic_radio_am_64);
        mCoverArt.setImageDrawable(mDrawableFm);
        mFmSettingInfo = mRadioMetadataPresenter.getFmSettingInfo();
        mAmSettingInfo = mRadioMetadataPresenter.getAmSettingInfo();
        updateView();
        if (mRadioMetadataPresenter != null && mRadioMetadataPresenter.getCurrentMetadata() != null
                && mRadioMetadataPresenter.getCurrentMetadata().getStationInfo() != null) {
            StationInfo stationInfo = mRadioMetadataPresenter.getCurrentMetadata().getStationInfo();

            if (stationInfo.isServiceLink() && mRadioMetadataPresenter.getRadioLinkingData() != null) {
                List<String> radioLinkingData = mRadioMetadataPresenter.getRadioLinkingData();
                if (radioLinkingData.size() >= RadioConstants.THREE_VALUE
                        && !radioLinkingData.get(RadioConstants.ZERO_VALUE).isEmpty()) {
                    mLogUtility.info(DabHmiLogIds.DAB_STATION_INFO_SERVICE_LINKING,
                            stationInfo.toString());
                    mStationName.setText(radioLinkingData.get(RadioConstants.ZERO_VALUE));
                    mFrequency.setText(radioLinkingData.get(RadioConstants.ONE_VALUE).trim());
                    mPgmType.setText(radioLinkingData.get(RadioConstants.TWO_VALUE));
                }
                TraceLog.log(Log.INFO, TAG, "onCreate invoked " + radioLinkingData.size());
            }
        }
        if (mRadioMetadataPresenter != null) {
            mAfStatus = mRadioMetadataPresenter.getAfStatus();
        }
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Update radio fragment view.
     */
    private void updateView() {
        TraceLog.entryLog();
        loadFrequency(mRadioMetadataPresenter.getCurrentStationInfo());
        MetaInfo metaInfo = mRadioMetadataPresenter.getCurrentMetadata();
        TraceLog.log(Log.INFO, TAG, "on updateView afStatus afStatusbefore" + mRadioMetadataPresenter.getAfStatus());
        if (metaInfo != null) {
            if (metaInfo.getStationInfo() != null) {
                if (metaInfo.getStationInfo().getBandMode() == Constants.SourceType.RADIO_FM) {
                    TraceLog.log(Log.INFO, TAG, "on updateView metaInfo not null");
                    TraceLog.log(Log.INFO, TAG, "on updateView band mode"
                            + metaInfo.getStationInfo().getBandMode());
                    int afStatus = mRadioMetadataPresenter.getAfStatus();
                    TraceLog.log(Log.INFO, TAG, "on updateView afStatus"
                            + mRadioMetadataPresenter.getAfStatus());
                    if (afStatus == MediaConstants.CONST_ZERO && mMarketType == Constants.MarketArea.EMEA) {
                        mAfStatusIconLayout.setVisibility(View.VISIBLE);
                        mDrawableAf = MediaUtils.getImageResource(mContext,
                                hmi.common.resources.R.drawable.ic_alternative_frequency_off_56);
                        TraceLog.log(Log.INFO, TAG, "on updateView if afstatus"
                                + mRadioMetadataPresenter.getAfStatus());
                        mAfStatusIconImageView.setImageDrawable(mDrawableAf);
                    } else {
                        mAfStatusIconLayout.setVisibility(View.INVISIBLE);
                        TraceLog.log(Log.INFO, TAG, "on updateView entered afstatus"
                                + mRadioMetadataPresenter.getAfStatus());
                    }
                } else {
                    mAfStatusIconLayout.setVisibility(View.INVISIBLE);
                }
            }
            loadMetadata(metaInfo);
            if (metaInfo.getStationInfo() != null
                    && metaInfo.getStationInfo().isDabLink()) {
                MetaInfo linkedMetaInfo = mRadioMetadataPresenter.getLinkMetadataInfo();
                if (linkedMetaInfo != null && linkedMetaInfo.getStationInfo() != null) {
                    mLogUtility.info(MediaHmiLogIds.RADIO_META_DATA_FRAGMENT_GET_LINK,
                            new Integer[] {linkedMetaInfo.getStationInfo().getBandMode(),
                                    linkedMetaInfo.getStationInfo().getFrequency(),
                                    MediaUtils.booleanToInt(linkedMetaInfo.getStationInfo().isServiceLink())});
                    linkedMetaInfo.setRadioText(null);
                    updateFrequency(linkedMetaInfo.getStationInfo());
                    loadMetadata(linkedMetaInfo);
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "linkedMetaInfo");
                }
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "metaInfo");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();

        if (mRadioMetadataPresenter != null) {
            TraceLog.log(Log.INFO, TAG, "Presenter active ");
            handleAfStatusIconVisibility(mRadioMetadataPresenter.getAfStatus());
        }

        AsyncTask.execute(() -> {
            if (isAdded()) {
                mTrafficAnnouncementStatus = false;
                List<AnnouncementSettingInfo> mAnnouncementSettingInfoList
                        = mRadioMetadataPresenter.getAnnouncementType();
                for (AnnouncementSettingInfo announcementSettingInfo : mAnnouncementSettingInfoList) {
                    if (announcementSettingInfo.getType() == RadioConstants.AnnouncementType.TYPE_RDS_TRAFFIC) {
                        mTrafficAnnouncementStatus = true;
                        break;
                    }
                }
                TraceLog.log(Log.INFO, TAG, "TA_Settings: " + mTrafficAnnouncementStatus);
                updateTaStatus(mRadioMetadataPresenter.getCurrentStationInfo());
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
    }

    /**
     * @brief Method is used to notify radio metadata.
     * @param metadataInfo : metadata information.
     */
    @Override
    public void onMetaDataChanged(MetaInfo metadataInfo) {
        TraceLog.entryLog();
        if (!mRadioMetadataPresenter.getFastSeekProgress()
                && !mRadioMetadataPresenter.getSeekProgress()) {
            loadMetadata(metadataInfo);
            if (metadataInfo.getStationInfo().isServiceLink() && mStationName != null
                    && !mStationName.getText().toString().trim().isEmpty()) {
                mLogUtility.info(DabHmiLogIds.DAB_META_DATA_SERVICE_LINKING,
                        metadataInfo.toString());
                List<String> data = new ArrayList<>();
                data.add(mStationName.getText().toString().trim());
                data.add(mFrequency.getText().toString().trim());
                data.add(mPgmType.getText().toString().trim());
                mRadioMetadataPresenter.setRadioLinkingData(data);
                TraceLog.log(Log.INFO, TAG, "onMetaDataChanged"
                        + mStationName.getText().toString().trim() + "TEST");
            } else if (mScreenDensityTpoP && (mStationName == null
                    || mStationName.getText().toString().isEmpty())) {
                mStationNameLayout.setVisibility(View.GONE);
            } else {
                mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                        "mScreenDensityTpoP not valid");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method is used to notify radio station change.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        int currentFragment = mRadioMetadataPresenter.getCurrentFragment();
        mLogUtility.info(MediaHmiLogIds.RADIO_META_DATA_FRAGMENT_CURRENT_FRAGMENT, currentFragment);
        if (!ServiceInterfaceManager.getInstance().getRadioHmiData().getFastseekProgress()
                && !ServiceInterfaceManager.getInstance().getRadioHmiData().getSeekProgress()) {
            TraceLog.log(Log.INFO, TAG, "Received AIDL_NOTIFY_STATION_CHANGE TEST SEEK");
            mLogUtility.info(MediaHmiLogIds.RADIO_META_DATA_FRAGMENT_NO_SEEK);
            loadFrequency(stationInfo);
            updateTaStatus(stationInfo);
        } else {
            if (currentFragment == MediaConstants.FragmentsTag.PLAYING_FRAGMENT) {
                loadStationFrequency(stationInfo);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is notified when a receivable station is detected during Scan.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onTuneScanContinue(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (mRadioMetadataPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.PLAYING_FRAGMENT) {
            loadStationFrequency(stationInfo);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is notified when seek is completed or cancelled.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onTuneScanComplete(StationInfo stationInfo) {
        TraceLog.entryLog();
        loadFrequency(stationInfo);
        updateTaStatus(stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to update TA icon.
     * @param taStatus : Status of TA.
     */
    @Override
    public void onUpdateTaIcon(boolean taStatus) {
        mTrafficAnnouncementStatus = taStatus;
        updateTaStatus(mRadioMetadataPresenter.getCurrentStationInfo());
    }


    /**
     * @brief This method is used to update AfStatus.
     * @param afStatus : Status of Af.
     */
    @Override
    public void onUpdateAfStatusIcon(int afStatus) {
        TraceLog.entryLog();
        if (afStatus != MediaConstants.CONST_ZERO) {
            mAfStatus = afStatus;
            handleAfStatusIconVisibility(mAfStatus);
            TraceLog.log(Log.INFO, TAG, "on updateView entered afstatus 1" + afStatus);
        } else {
            mAfStatus = afStatus;
            handleAfStatusIconVisibility(mAfStatus);
            TraceLog.log(Log.INFO, TAG, "on updateView entered afstatus 0" + afStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result : seek status success or cancelled.
     * @param stationInfo : object of StationInfo
     */
    @Override
    public void onSeekComplete(int result, StationInfo stationInfo) {
        mLogUtility.info(MediaHmiLogIds.RADIO_META_DATA_FRAGMENT_SEEK_COMPLETE,
                result);
        if (result == RadioConstants.SeekResult.SEEK_RESULT_CANCEL) {
            loadFrequency(stationInfo);
            updateTaStatus(stationInfo);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid result");
        }
    }

    /**
     * @brief This method is notified when tuning is completed.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        TraceLog.entryLog();
        loadFrequency(stationInfo);
        updateTaStatus(stationInfo);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load radio program type and frequency.
     * @param stationInfo : station information.
     */
    private void loadFrequency(StationInfo stationInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Market Area" + mMarketArea);
        if (stationInfo != null) {
            String secondLineFreq = mFrequency.getText().toString();
            mLogUtility.info(MediaHmiLogIds.RADIO_META_DATA_FRAGMENT_STATION_INFO, secondLineFreq,
                    stationInfo.getGenreName());
            mLogUtility.info(MediaHmiLogIds.RADIO_META_DATA_FRAGMENT_LINKING_STATUS,
                    new Integer[] {MediaUtils.booleanToInt(stationInfo.isFmLink()),
                            MediaUtils.booleanToInt(stationInfo.isDabLink())});
            mLogUtility.info(MediaHmiLogIds.RADIO_META_DATA_FRAGMENT_STATION_INFO_FREQUENCY,
                    stationInfo.getFrequency());
            TraceLog.log(Log.INFO, TAG, "onCurrentStationChanged: loadFrequency" + secondLineFreq);
            switch (stationInfo.getBandMode()) {
                case Constants.SourceType.RADIO_FM:
                    mCoverArt.setImageDrawable(mDrawableFm);
                    secondLineFreq = String.valueOf(RadioUtils.getFreqForStationInfo(stationInfo));
                    if (mMarketArea == RadioConstants.Region.REGION_VENDOR_EUROPE) {
                        secondLineFreq = String.format(Locale.ENGLISH, MediaConstants.FM_FREQUENCY_DECIMAL_FORMATTER,
                                Double.valueOf(secondLineFreq));
                    }
                    mFourthLine.setVisibility(View.VISIBLE);
                    mStationName.setVisibility(View.VISIBLE);
                    if (mFifthLine != null) {
                        mFifthLine.setVisibility(View.VISIBLE);
                    }
                    break;

                case Constants.SourceType.RADIO_AM:
                    mCoverArt.setImageDrawable(mDrawableAm);
                    secondLineFreq = String.valueOf(stationInfo.getFrequency());
                    mFourthLine.setVisibility(View.INVISIBLE);
                    mStationName.setVisibility(View.INVISIBLE);
                    if (mFifthLine != null) {
                        mFifthLine.setVisibility(View.INVISIBLE);
                    }
                    break;

                default:
                    mFourthLine.setVisibility(View.INVISIBLE);
                    mStationName.setVisibility(View.INVISIBLE);
                    if (mFifthLine != null) {
                        mFifthLine.setVisibility(View.INVISIBLE);
                    }
                    TraceLog.log(Log.INFO, TAG, "invalid source");
                    break;
            }
            mLogUtility.info(MediaHmiLogIds.RADIO_META_DATA_FRAGMENT_STATION_FREQ, secondLineFreq);
            //Method to load frequency for other screen density variants.
            updateFrequency(stationInfo);
            if (isValidFrequency(stationInfo) && (!stationInfo.isServiceLink()
                    || stationInfo.isFmLink())) {
                mFrequency.setText(secondLineFreq.trim());
            } else {
                mFourthLine.setText(RadioConstants.EMPTY_STRING);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo");
            TraceLog.log(Log.INFO, TAG, "stationInfo is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update TA status.
     * @param stationInfo : station information.
     */
    private void updateTaStatus(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (stationInfo != null) {
            mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_TA_STATUS, stationInfo.getTa());
            TraceLog.log(Log.INFO, TAG, "Traffic_Announcement:" + stationInfo.getTa());
            mLogUtility.info(MediaHmiLogIds.RADIO_EVENT_LISTENER_TP_STATUS, stationInfo.getTp());
            TraceLog.log(Log.INFO, TAG, "Traffic_program: " + stationInfo.getTp()
                    + " settings:" + mTrafficAnnouncementStatus);
            if (isAdded() && getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    if (mTrafficAnnouncementStatus && stationInfo.getBandMode()
                            == Constants.SourceType.RADIO_FM) {
                        int mColorEnabled;
                        if (stationInfo.getTp()) {
                            mColorEnabled = MediaUtils.getColorResource(getActivity(),
                                    hmi.common.resources.R.color.color_list_item_fg_text_color_1);
                        } else {
                            mColorEnabled = MediaUtils.getColorResource(getActivity(),
                                    hmi.common.resources.R.color.color_list_item_fg_text_color_2);
                        }
                        mTextTaflag.setVisibility(View.VISIBLE);
                        mTextTaflag.setTextColor(mColorEnabled);
                    } else {
                        mTextTaflag.setVisibility(View.INVISIBLE);
                    }
                });
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to load frequency for other screen density variants.
     * @param stationInfo : Objects of stationInfo.
     */
    private void updateFrequency(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (stationInfo.getBandMode() == Constants.SourceType.RADIO_FM) {
            String genreName = stationInfo.getGenreName();
            TraceLog.log(Log.INFO, TAG, "genreName of 8.4: " + genreName);
            if (genreName != null && !genreName.equalsIgnoreCase(MediaConstants.NONE)) {
                String genreNameFromResourceManager = MediaUtils
                        .getStringResource(mContext, genreName);
                TraceLog.log(Log.INFO, TAG, "firstLine of 8.4: " + genreNameFromResourceManager);
                if ((genreNameFromResourceManager != null) && (!stationInfo.isServiceLink()
                        || mRadioMetadataPresenter.getCurrentSourceState()
                        .getSourceType() == stationInfo.getBandMode())) {
                    mPgmType.setText(genreNameFromResourceManager.trim());
                }
            } else {
                mPgmType.setText(MediaConstants.EMPTY_SPACE_STRING);
            }
        } else if (stationInfo.getBandMode() == Constants.SourceType.RADIO_AM) {
            mPgmType.setText(MediaConstants.EMPTY_SPACE_STRING);
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "Band mode not AM?/FM");
        }

        if (mScreenDensityTpoP && (mStationName == null
                || mStationName.getText().toString().isEmpty())) {
            mStationNameLayout.setVisibility(View.GONE);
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
            mLogUtility.info(MediaHmiLogIds.RADIO_META_DATA_FRAGMENT_METADATA_INFO,
                    metadataInfo.toString());
            mLogUtility.info(MediaHmiLogIds.RADIO_META_DATA_FRAGMENT_METADATA_INFO,
                    metadataInfo.getBand());
            TraceLog.log(Log.INFO, TAG, metadataInfo.toString());
            String wordOne = "";
            String wordTwo = "";

            String stationName = "";

            if (metadataInfo.getStationInfo() != null) {
                String frequency = "";
                if (metadataInfo.getStationInfo().getBandMode() == Constants.SourceType.RADIO_FM) {
                    if (mIsShowFrequency) {
                        mFrequencyUnit = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.radio_frequency_unit_mhz);
                        mTextFrequencyUnit.setText(mFrequencyUnit);
                    } else {
                        mTextFrequencyUnit.setText(RadioConstants.EMPTY_STRING);
                    }
                    frequency = String.valueOf(RadioUtils.getFreqForStationInfo(metadataInfo.getStationInfo()));
                    if (mMarketArea == RadioConstants.Region.REGION_VENDOR_EUROPE) {
                        frequency = String.format(Locale.ENGLISH, MediaConstants.FM_FREQUENCY_DECIMAL_FORMATTER,
                                Double.valueOf(frequency));
                    }
                } else if (metadataInfo.getStationInfo().getBandMode() == Constants.SourceType.RADIO_AM) {
                    if (mIsShowFrequency) {
                        mFrequencyUnit = MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.radio_frequency_unit_khz);
                        mTextFrequencyUnit.setText(mFrequencyUnit);
                    } else {
                        mTextFrequencyUnit.setText(RadioConstants.EMPTY_STRING);
                    }
                    frequency = String.valueOf(metadataInfo.getStationInfo().getFrequency());
                } else {
                    mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                            "Band not AM/FM");
                }
                if (isValidFrequency(metadataInfo.getStationInfo())
                        && (!metadataInfo.getStationInfo().isServiceLink()
                        || metadataInfo.getStationInfo().isFmLink())) {
                    mFrequency.setText(frequency.trim());
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "loadMetadata StationInfo");
            }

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
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "not handled");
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
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "invalid case");
            }

            // Delete the last blank spaces from end.
            wordTwo = wordTwo.trim();
            mScreenResolution = ScreenResolution.getInstance(getContext());
            loadMetadata(metadataInfo, wordOne, wordTwo, stationName);

        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "metadataInfo");
        }
    }

    /**
     * @brief Method to load Metadata for other screen density variants.
     * @param metadataInfo : Object of metadataInfo.
     * @param wordOne : String value of metadata word one.
     * @param wordTwo : String value of metadata word two.
     * @param stationName : Station name.
     */
    private void loadMetadata(MetaInfo metadataInfo, String wordOne, String wordTwo, String stationName) {
        TraceLog.entryLog();
        String thirdLine = "";
        if (mScreenDensitySeven || mScreenDensityTptf
                || mScreenDensityTpoP) {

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
                } else {
                    thirdLine = MediaConstants.EMPTY_STRING;
                }
            }
            if (!metadataInfo.getStationInfo().isServiceLink() || mRadioMetadataPresenter.getCurrentSourceState()
                    .getSourceType() == metadataInfo.getStationInfo().getBandMode()) {
                if (!stationName.isEmpty()) {
                    mStationNameLayout.setVisibility(View.VISIBLE);
                    mStationName.setText(stationName.trim());
                } else {
                    mStationName.setText(RadioConstants.EMPTY_STRING);
                    //If station Name is not available aligns Station frequency to  center of screen in 10.P"
                    if (mScreenDensityTpoP) {
                        mStationNameLayout.setVisibility(View.GONE);
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Screen size other than 10.1P");
                    }
                }
                mFourthLine.setText(thirdLine);
            } else {
                mFourthLine.setText(RadioConstants.EMPTY_STRING);
            }
        } else if (mScreenDensityEpf || mScreenDensityTpoL) {

            String fourthLine = "";
            String fifthLine = "";

            if ((wordOne != null && !wordOne.isEmpty()) && (wordTwo != null && !wordTwo.isEmpty())) {
                fourthLine = wordOne;
                fifthLine = wordTwo;
            } else if (wordOne != null && !wordOne.isEmpty()) {
                fourthLine = wordOne;
            } else if (wordTwo != null && !wordTwo.isEmpty()) {
                fourthLine = wordTwo;
            } else {
                // Shows if Radiotext+ is null
                if (metadataInfo.getRadioText() != null) {

                    // Fix of CACDF-498, Delete the last blank spaces from end.
                    fourthLine = metadataInfo.getRadioText().trim();
                } else {
                    fourthLine = MediaConstants.EMPTY_STRING;
                }
            }
            if ((!metadataInfo.getStationInfo().isServiceLink() || mRadioMetadataPresenter.getCurrentSourceState()
                    .getSourceType() == metadataInfo.getStationInfo().getBandMode())) {
                if (!stationName.isEmpty()) {
                    mStationName.setText(stationName.trim());
                } else {
                    mStationName.setText(RadioConstants.EMPTY_STRING);
                }
                mFourthLine.setText(fourthLine);
                mFifthLine.setText(fifthLine);
            } else {
                mFourthLine.setText(RadioConstants.EMPTY_STRING);
                mFifthLine.setText(RadioConstants.EMPTY_STRING);
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Screensize other than available ones");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to check whether the frequency is valid or not.
     * @param  stationInfo : station information.
     * @return boolean : Indicates frequency valid or not.
     */
    public boolean isValidFrequency(StationInfo stationInfo) {
        TraceLog.entryLog();
        boolean isValidFreq = false;
        if (mFmSettingInfo != null && mAmSettingInfo != null) {
            mLogUtility.info(MediaHmiLogIds.RADIO_META_DATA_FRAGMENT_FREQ_RANGE,
                    new Integer[] {mFmSettingInfo.getLowerFrequency(),
                            mFmSettingInfo.getUpperFrequency(), mAmSettingInfo.getLowerFrequency(),
                            mAmSettingInfo.getUpperFrequency()});
            if (stationInfo != null) {
                int freq = stationInfo.getFrequency();
                if (((stationInfo.getBandMode() == Constants.SourceType.RADIO_FM)
                        && freq >= mFmSettingInfo.getLowerFrequency()
                        && freq <= mFmSettingInfo.getUpperFrequency())
                        || ((stationInfo.getBandMode() == Constants.SourceType.RADIO_AM)
                        && freq >= mAmSettingInfo.getLowerFrequency()
                        && freq <= mAmSettingInfo.getUpperFrequency())) {
                    isValidFreq = true;
                } else {
                    mLogUtility.info(MediaHmiLogIds.RADIO_META_DATA_FRAGMENT_INVALID_BAND_OR_FREQ);
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_META_DATA_FRAGMENT_IS_VALID_FREQ_NULL);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mFmSettingInfo or mAmSettingInfo is null");
        }
        TraceLog.exitLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_META_DATA_FRAGMENT_IS_VALID_FREQ, isValidFreq);
        return isValidFreq;
    }

    /**
     * @brief Method to update frequency during fast seek.
     * @param stationInfo : station information.
     */
    private void loadStationFrequency(StationInfo stationInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_META_DATA_FRAGMENT_LOAD_STATION_FREQ);
        String stationName = "";
        if (stationInfo != null) {
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!stationInfo.isServiceLink() || mRadioMetadataPresenter.getCurrentSourceState()
                            .getSourceType() == stationInfo.getBandMode()) {
                        if (!stationName.isEmpty()) {
                            if (mStationNameLayout != null) {
                                mStationNameLayout.setVisibility(View.VISIBLE);
                            }
                            mStationName.setText(MediaConstants.EMPTY_SPACE_STRING.concat(stationName.trim()));
                        } else {
                            mStationName.setText(RadioConstants.EMPTY_STRING);
                        }
                    }

                    mPgmType.setText(MediaConstants.EMPTY_STRING);
                    mFourthLine.setText(MediaConstants.EMPTY_STRING);
                    if (mFifthLine != null) {
                        mFifthLine.setText(MediaConstants.EMPTY_STRING);
                    }
                    String frequency = "";
                    if (stationInfo.getBandMode() == Constants.SourceType.RADIO_FM) {
                        frequency = String.valueOf(RadioUtils.getFreqForStationInfo(stationInfo));
                        if (mMarketArea == RadioConstants.Region.REGION_VENDOR_EUROPE) {
                            frequency = String.format(Locale.ENGLISH,
                                    MediaConstants.FM_FREQUENCY_DECIMAL_FORMATTER, Double.valueOf(frequency));
                        }
                    } else if (stationInfo.getBandMode() == Constants.SourceType.RADIO_AM) {
                        frequency = String.valueOf(stationInfo.getFrequency());
                    } else {
                        mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "unhandled source");
                    }
                    if (isAdded() && getActivity() != null
                            && (!stationInfo.isServiceLink() || mRadioMetadataPresenter.getCurrentSourceState()
                            .getSourceType() == stationInfo.getBandMode())) {
                        String finalFrequency = frequency;
                        mFrequency.setText(finalFrequency.trim());
                    }
                }
            }, 30);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "StationInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update afStatus.
     * @param afStatus : afStatus status.
     */
    private void handleAfStatusIconVisibility(int afStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG,
                "MarketType in handleAfStatusIconVisibility " + mMarketType);
        if (afStatus == MediaConstants.CONST_ZERO && mMarketType == Constants.MarketArea.EMEA) {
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
}
