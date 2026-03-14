/**
 * @file       RadioPopupPresetPagerPlayingFragment.java.
 * @brief      This file contains implementation
 *             of RadioPopupPresetPagerPlayingFragment class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Archana VG.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ExternalInputKeyServiceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPopupPresetPlayingPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPresetManagerPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioPopupPresetPlayingPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioPresetManagerPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmPopupPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IPresetPopupPagerListClickListener;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.PresetPopupPagerListFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.PresetPopupPagerListFragment.OnClickListener;
import com.mitsubishielectric.ahu.app.media.presentation.view.PresetPopupPagerListFragment.OnLongClickListener;
import com.mitsubishielectric.ahu.app.media.presentation.view.ThemeChange;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.adapters.RadioPopupPresetPagerPlayingAdapter;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.listener.RadioPopupPresetClickListener;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.listener.RefreshPresetListListener;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmBlockExplicitModalPopup;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmVehicleFavoriteModalFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.PopupOnDismiss;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.ChannelContent;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmChannelContent;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetContent;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Implementation of RadioPopupPresetPlayingFragment class.
 *        Displays PresetInfo list in Grid way.
 */
public class RadioPopupPresetPagerPlayingFragment extends DialogFragment implements
        IRadioPopupPresetPlayingView, RadioPopupPresetClickListener, IRadioPresetManagerView,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, View.OnClickListener,
        View.OnTouchListener, IRootUpdater, PresetPopupPagerListFragment.ListAdapterListener,
        OnClickListener, OnLongClickListener, PopupOnDismiss, SiriusxmVehicleFavoriteModalFragment
        .ItemSelectionClickListener, SiriusxmPopupPresenterImpl.BlockExplicitModelCloseClickListener {

    /**
     * Variable to store TAG.
     */
    private static final String TAG = MediaConstants.RADIO_TAG;


    /**
     * Constant default value for vertical spacing.
     */
    private static int sDefaultVerticalSpacing = 10;

    /**
     * Constant default value for horizontal spacing.
     */
    private static int sDefaultHorizondalSpacing = 10;

    /**
     * Application Context.
     */
    private Context mContext;


    /**
     * Variable to store Linear Layout instance for Plus Button.
     */
    private LinearLayout mLinearLayoutPlus;

    /**
     * Variable to store Linear Layout instance for Minus Button.
     */
    private LinearLayout mLinearLayoutMinus;

    /**
     * Variable to store ImageView instance for Plus button.
     */
    private ImageView mImageViewPlus;

    /**
     * Variable to store ImageView instance for Minus button.
     */
    private ImageView mImageViewMinus;


    /**
     * Variable to store TabLayout instance.
     */
    private TabLayout mTabLayout;

    /**
     * Variable to store Textview instance for ChannelCount.
     */
    private TextView mTextViewChannelCount;

    /**
     * Variable hold value 4 for showing the list.
     */
    private int mInitialSize = MediaConstants.PRESET_CONST_MIN_LIST_ITEM_SIZE;

    /**
     * Variable to store object of IRadioPresetManagerPresenter.
     */
    private IRadioPresetManagerPresenter mRadioBrowsePmListPresenter;

    /**
     * Boolean to check whether popup is opened from widget.
     */
    private boolean mIsPopupFromWidget;

    /**
     * Variable to store PresetInfo List .
     */
    private ArrayList<PresetInfo> mPresetInfoList = new ArrayList<>();

    /**
     * Variable to store IRadioPopupPresetPlayingPresenter instance.
     */
    private IRadioPopupPresetPlayingPresenter mIRadioPopupPresetPlayingPresenter;

    /**
     * Variable to store current playing preset index.
     */
    private int mCurrentPresetIndex = -1;

    /**
     * Variable to store item count.
     */
    private int mItemCount = MediaConstants.SIZE_ZERO;

    /**
     * Variable to update the vertical spacing of the list item.
     */
    private int mVerticalSpacing = sDefaultVerticalSpacing;

    /**
     * Variable to update the horizontal spacing of the list item.
     */
    private int mHorizontalSpacing = sDefaultHorizondalSpacing;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store {@link RefreshPresetListListener} instance.
     * Callback to this interface, when tuning is done successfully.
     */
    private RefreshPresetListListener mRefreshPresetListListener;

    /**
     * Variable to store instance of IWidgetStateListener.
     */
    private RadioPopupPresetPlayingFragment.IWidgetStateListener mWidgetStateListener;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * Variable to store the advance preset button press event status
     */
    private boolean mAdvancePresetButtonPressed;

    /**
     * For identifying the current selected fragment.
     */
    private int mCurrentFragment = MediaConstants.FragmentsTag.DEFAULT_FRAGMENT;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Variable to intercept recyclerView touch events.
     */
    private BounceViewListener mBounceViewListener;

    /**
     * Variable to store Audio manager object
     */
    private AudioManager mAudioManager;

    /**
     * Variable to hold the RadioPopupPresetPlayingFragment object.
     */
    private PresetPopupPagerListFragment mPresetPopupPagerListFragment;

    /**
     * Variable to store SiriusxmBlockExplicitModalPopup.
     */
    private SiriusxmBlockExplicitModalPopup mSiriusxmBlockExplicitModalPopup;

    /**
     * Variable to store RadioPopupPresetPagerPlayingAdapter.
     */
    private RadioPopupPresetPagerPlayingAdapter mRadioPopupPresetPagerPlayingAdapter;

    /**
     * For identifying the Market Area.
     */
    private int mMarketArea = Constants.MarketArea.NAFTA;

    /**
     * For identifying the Preset Minimum List Size.
     */
    private int mPresetMinListSize = MediaConstants.CONST_ZERO;

    /**
     * For identifying the Preset Maximum List Size.
     */
    private int mPresetMaxListSize = MediaConstants.CONST_ZERO;

    /**
     * Variable to store maximum preset per page.
     */
    private int mPresetPerPage;

    /**
     * Instance of SiriusxmVehicleFavoriteModalFragment.
     */
    private SiriusxmVehicleFavoriteModalFragment mSiriusxmVehicleFavoriteModalFragment;

    /**
     * Variable to store longPressIndex.
     */
    private int mLongPressItemIndex;

    /**
     * @brief Empty Constructor RadioPopupPresetPlayingFragment.
     */
    public RadioPopupPresetPagerPlayingFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                RadioPopupPresetPlayingFragment.class.getSimpleName());
        setStyle(STYLE_NO_FRAME, R.style.RadioPopupPresetDialog);
        mRadioBrowsePmListPresenter = new RadioPresetManagerPresenterImpl(this);
        mIRadioPopupPresetPlayingPresenter =
                new RadioPopupPresetPlayingPresenterImpl(this);
        setCancelable(false);
    }

    /**
     * @brief Factory method to show for RadioPopupPreset Dialog.
     *         It uses RadioPlayingFragment main container to show the Fragment.
     * @param  fragmentManager : Fragment Manager.
     * @param  refreshPresetListListener : {@link RefreshPresetListListener } instance.
     * @return RadioPopupPresetPlayingFragment : Instance of RadioPopupPresetPlayingFragment.
     */
    public static RadioPopupPresetPagerPlayingFragment initRadioPopupPresetPagerPlayingFragment(
            FragmentManager fragmentManager, RefreshPresetListListener refreshPresetListListener) {

        TraceLog.entryLog();
        RadioPopupPresetPagerPlayingFragment radioPopupPresetPagerPlayingFragment =
                (RadioPopupPresetPagerPlayingFragment) fragmentManager
                        .findFragmentByTag(MediaConstants.RADIO_POPUP_PRESET_PLAYING_TAG);
        if (radioPopupPresetPagerPlayingFragment == null) {
            radioPopupPresetPagerPlayingFragment = new RadioPopupPresetPagerPlayingFragment();
            Bundle bundle = new Bundle();
            bundle.putParcelable(MediaConstants.BUNDLE_REFRESH_POPUP_PRESET,
                    refreshPresetListListener);
            radioPopupPresetPagerPlayingFragment.setArguments(bundle);
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            radioPopupPresetPagerPlayingFragment.setShowsDialog(false);
            radioPopupPresetPagerPlayingFragment.show(fragmentTransaction,
                    MediaConstants.RADIO_POPUP_PRESET_PLAYING_TAG);
        } else {
            TraceLog.log(Log.INFO, TAG, "failed to initialize");
        }
        TraceLog.exitLog();
        return radioPopupPresetPagerPlayingFragment;
    }

    /**
     * @brief Method to get the listener of preset button pressed.
     * @param index : Highlight index of preset.
     * @param stationIdInfo : StationIdInfo of the selected preset.
     * @param presetKey : Preset key of the selected preset.
     * @param band : Band of the selected preset.
     */
    @Override
    public void onPresetButtonPressed(int index, StationIdInfo stationIdInfo, int presetKey, int band) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_ON_PRESETBUTTON_PRESSED, index);
        if (isAdded() && isVisible()) {
            mAdvancePresetButtonPressed = true;
            requestPresetList();
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG,
                    "RadioPopupPresetPagerPlayingFragment not added");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result      : seek status success or cancelled.
     * @param stationInfo : object of StationInfo
     */
    @Override
    public void onSeekComplete(int result, StationInfo stationInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_SEEK_COMPLETE_RESULT, result);
        if (isVisible() && result == RadioConstants.SeekResult.SEEK_RESULT_SUCCESS) {
            highlightPresetItem();
        } else {
            mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_INVALID_SEEK_RESULT);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method to notify tune complete.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        final Handler handler = new Handler();
        handler.postDelayed(() -> {
            if (mIRadioPopupPresetPlayingPresenter != null
                    && mRadioPopupPresetPagerPlayingAdapter != null) {
                TraceLog.log(Log.INFO, TAG, "RPPPagerF onTuneComplete: "
                        + mIRadioPopupPresetPlayingPresenter.getHighLightedIndex());
                highlightPresetItem();
            }
        }, 500);
    }

    /**
     * @brief Method to highlight the lower index of multiple same frequencies.
     */
    public void highlightPresetItem() {
        TraceLog.entryLog();
        if (mIRadioPopupPresetPlayingPresenter != null && mRadioPopupPresetPagerPlayingAdapter != null) {
            if (mIRadioPopupPresetPlayingPresenter.getCurrentSourceState().getSourceType()
                    != Constants.SourceType.SIRIUS_XM) {
                highlightStation();
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "SiriusXm source");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mIRadioPopupPresetPlayingPresenter & mRadioPopupPresetPagerPlayingAdapter ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to highlight preset list item in browse scan.
     */
    private void highlightStation() {
        TraceLog.entryLog();
        List<PresetInfo> presetInfoArrayList = mPresetInfoList;
        StationInfo stationInfo = mIRadioPopupPresetPlayingPresenter.getRadioStationInfo();
        if (stationInfo != null) {
            mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PRESET_ITEM_HIGHLIGHT_CURRENT_STATION_IS_SERVICE_LINK,
                    stationInfo.isServiceLink());
            TraceLog.log(Log.INFO, TAG, "isServiceLink : " + stationInfo.isServiceLink());
            if (presetInfoArrayList != null && !stationInfo.isServiceLink()) {
                PresetInfo presetInfo = null;
                if (stationInfo.getBandMode() == RadioConstants.Band.BAND_AM) {
                    presetInfo = presetInfoArrayList.stream()
                            .filter(item -> stationInfo.getFrequency() == item.getFrequency())
                            .findFirst().orElse(null);
                } else if (stationInfo.getBandMode() == RadioConstants.Band.BAND_FM
                        && stationInfo.getId() != null) {
                    presetInfo = presetInfoArrayList.stream().filter(item -> item.getId() != null
                            && stationInfo.getId().getPhysicalid() == item.getId().getPhysicalid())
                            .findFirst().orElse(null);
                    if (presetInfo == null) {
                        TraceLog.log(Log.INFO, TAG, "BAND FM Physicalid not same");
                        presetInfo = presetInfoArrayList.stream()
                                .filter(item -> stationInfo.getFrequency() == item.getFrequency())
                                .findFirst().orElse(null);
                    }
                } else if (stationInfo.getBandMode() == RadioConstants.Band.BAND_DAB && stationInfo.getId() != null) {
                    presetInfo = presetInfoArrayList.stream().filter(item -> item.getId() != null
                            && stationInfo.getId().getPhysicalid() == item.getId().getPhysicalid()
                            && stationInfo.getId().getLogicalid() == item.getId().getLogicalid())
                            .findFirst().orElse(null);
                } else {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Not radio band");
                }

                int highLightedIndex = mIRadioPopupPresetPlayingPresenter.getHighLightedIndex();
                if (presetInfo != null) {
                    int currentStationIndex = presetInfoArrayList.indexOf(presetInfo);
                    mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PRESET_ITEM_HIGHLIGHT_CURRENT_STATION_INDEX,
                            new Integer[]{currentStationIndex, highLightedIndex});

                    if (highLightedIndex != MediaConstants.INVALID_POSITION
                            && highLightedIndex < presetInfoArrayList.size()) {
                        PresetInfo highlightedPreset = presetInfoArrayList.get(highLightedIndex);

                        if (stationInfo.getBandMode() == RadioConstants.Band.BAND_AM
                                && presetInfo.getFrequency() == highlightedPreset.getFrequency()) {
                            currentStationIndex = highLightedIndex;
                            TraceLog.log(Log.INFO, TAG, "highlightedPreset BAND_AM");
                        } else if ((stationInfo.getBandMode() == RadioConstants.Band.BAND_FM
                                && highlightedPreset.getId() != null
                                && presetInfo.getId().getPhysicalid() == highlightedPreset.getId().getPhysicalid()
                                && presetInfo.getFrequency() == highlightedPreset.getFrequency())
                                || presetInfo.getId().getPhysicalid() == highlightedPreset.getId().getPhysicalid()
                                || (presetInfo.getId() == null
                                && presetInfo.getFrequency() == highlightedPreset.getFrequency())) {
                            currentStationIndex = highLightedIndex;
                            TraceLog.log(Log.INFO, TAG, "highlightedPreset BAND_FM");
                        } else if (stationInfo.getBandMode() == RadioConstants.Band.BAND_DAB
                                && highlightedPreset.getId() != null
                                && presetInfo.getId().getPhysicalid() == highlightedPreset.getId().getPhysicalid()
                                && presetInfo.getId().getLogicalid() == highlightedPreset.getId().getLogicalid()) {
                            currentStationIndex = highLightedIndex;
                            TraceLog.log(Log.INFO, TAG, "highlightedPreset BAND_DAB");
                        } else {
                            TraceLog.log(Log.INFO, TAG, "Same");
                        }

                    } else {
                        if (highLightedIndex != MediaConstants.INVALID_POSITION) {
                            currentStationIndex = highLightedIndex;
                        }
                        TraceLog.log(Log.INFO, TAG, "PresetHighlightIndex INVALID : "
                                + highLightedIndex + " CIDX: " + currentStationIndex);
                        mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PRESET_ITEM_HIGHLIGHT_CURRENT_HIGHLIGHT_INVALID,
                                currentStationIndex);
                    }

                    mRadioPopupPresetPagerPlayingAdapter.setHighlightedIndex(currentStationIndex);
                    mIRadioPopupPresetPlayingPresenter.setHighlightedIndex(currentStationIndex);
                    mIRadioPopupPresetPlayingPresenter.setPresetStoredStatus(false);
                    TraceLog.log(Log.INFO, TAG, "PresetHighlightIndex: " + currentStationIndex);

                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "presetHighlightOperation presetInfo NULL");
                    if (isSecondaryStationPlaying(stationInfo)
                            && mIRadioPopupPresetPlayingPresenter.getPresetStoredStatus()
                            && highLightedIndex != MediaConstants.ITEM_INVALID
                            && highLightedIndex < presetInfoArrayList.size()
                            && mPresetInfoList.get(highLightedIndex).getBand() != MediaConstants.ITEM_INVALID) {
                        mRadioPopupPresetPagerPlayingAdapter
                                .setHighlightedIndex(mIRadioPopupPresetPlayingPresenter.getHighLightedIndex());
                        mIRadioPopupPresetPlayingPresenter
                                .setHighlightedIndex(mIRadioPopupPresetPlayingPresenter.getHighLightedIndex());
                    } else if (highLightedIndex < presetInfoArrayList.size()) {
                        mRadioPopupPresetPagerPlayingAdapter.setHighlightedIndex(MediaConstants.INVALID_POSITION);
                        mIRadioPopupPresetPlayingPresenter.setHighlightedIndex(MediaConstants.INVALID_POSITION);
                        mIRadioPopupPresetPlayingPresenter.setPresetStoredStatus(false);
                    } else {
                        TraceLog.log(Log.INFO, MediaConstants.TAG, "not secondary station or incorrect index");
                    }
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "presetHighlightOperation presetInfoArrayList NULL");
            }
            mRadioPopupPresetPagerPlayingAdapter.notifyDataSetChanged();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo");
            mRadioPopupPresetPagerPlayingAdapter.setHighlightedIndex(MediaConstants.INVALID_POSITION);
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
     * @brief Fragment Lifecycle method.
     * @param savedInstanceState : object of Bundle.
     *        It has the position of Current Playing preset index,
     *        passed from RadioPlayingFragment.
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mFragmentLog.logOnCreate();
        if (getArguments() != null) {
            if (getArguments().containsKey(MediaConstants.BUNDLE_REFRESH_POPUP_PRESET)) {
                mRefreshPresetListListener = getArguments().getParcelable(MediaConstants
                        .BUNDLE_REFRESH_POPUP_PRESET);
            }
            TraceLog.log(Log.INFO, TAG, " preset Index " + mCurrentPresetIndex);
            if (mRefreshPresetListListener != null) {
                mRefreshPresetListListener.removeSecondaryPresetHighlight();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mRefreshPresetListListener");
            }
        }

        if (mIRadioPopupPresetPlayingPresenter != null) {
            mIRadioPopupPresetPlayingPresenter.start();
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        View view = inflater.inflate(R.layout.fragment_radio_popup_preset_playing, container,
                false);
        mContext = view.getContext();
        if (mContext != null) {
            mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        }
        initViewsAndListeners(view);

        // Making first time scrolled false.
        mIsFirstTimeScrolled = false;
        // Storing the current fragment as playing fragment.
        mCurrentFragment = mIRadioPopupPresetPlayingPresenter.getCurrentFragment();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Method for row clicking of Recyclerview.
     * @param position : Clicked position in the list.
     */
    @Override
    public void onItemClick(int position) {
        TraceLog.entryLog();
        if (mPresetInfoList != null && mPresetInfoList.size() > position) {
            mAdvancePresetButtonPressed = false;
            mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_ITEM_CLICK,
                    mPresetInfoList.get(position).toString());
            TraceLog.log(Log.INFO, TAG, "onItemClick: " + mPresetInfoList.get(position).toString());
            if (mIRadioPopupPresetPlayingPresenter != null && mPresetInfoList
                    .get(position).getSourceType() == SiriusxmConstants.PRESET_SOURCE_SIRIUS) {
                handleSxmItemClick(mPresetInfoList.get(position), position);
            } else if (mIRadioPopupPresetPlayingPresenter != null
                    && mPresetInfoList.get(position).getBand() != RadioConstants.INVALID_VALUE) {
                mIRadioPopupPresetPlayingPresenter.requestRadioMuteState();
                TraceLog.log(Log.INFO, TAG, "position : " + position);
                mIRadioPopupPresetPlayingPresenter.setHighlightedIndex(position);
                mIRadioPopupPresetPlayingPresenter.setPresetButtonPressStatus(true);
                mIRadioPopupPresetPlayingPresenter.setTouchedPresetItemPosition(position);
                mCurrentPresetIndex = position;
                mIRadioPopupPresetPlayingPresenter.setSelectedSource(mPresetInfoList.get(position).getBand());
                TraceLog.log(Log.INFO, TAG, mPresetInfoList.get(position).getId().toString());
                mIRadioPopupPresetPlayingPresenter.tunePreset(mPresetInfoList.get(position).getPresetIndex(),
                        mPresetInfoList.get(position).getId());
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                }
            } else {
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                }
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "invalid band or mIRadioPopupPresetPlayingPresenter");
                TraceLog.log(Log.INFO, TAG, "invalid band or mIRadioPopupPresetPlayingPresenter");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mPresetInfoList null");
            TraceLog.log(Log.INFO, TAG, "mPresetInfoList is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle the itemClick.
     * @param presetInfo : Object of PresetInfo.
     */
    private void handleSxmItemClick(PresetInfo presetInfo, int position) {
        if (mIRadioPopupPresetPlayingPresenter.requestRadioMuteState() == MediaConstants
                .RadioMuteState.MUTE_ON) {
            // Call to unmute the audio if it is muted.
            mIRadioPopupPresetPlayingPresenter.changeRadioMute(MediaConstants.RadioMuteState
                    .MUTE_OFF);
        }
        ChannelContent channelContent = presetInfo.getChannelContent();
        if (channelContent != null && channelContent.isMature()) {
            showpopUp();
        } else if (channelContent != null && channelContent.getContentType() == SiriusxmConstants
                .ChannelType.SPORTS && !channelContent.getChannelAvailability()) {
            if (mAudioManager != null) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
            ServiceInterfaceManager.getInstance().getMediaHmiData()
                    .setApplicationType(MediaConstants.ApplicationType.MEDIA_HMI);
            ServiceInterfaceManager.getInstance().getMediaHmiData()
                    .setSxmAllPresetActive(true);
            tunePreset(presetInfo, true);
        } else if (channelContent != null && channelContent.getContentType() == SiriusxmConstants.ChannelType.LIVE
                && !channelContent.getChannelAvailability()) {
            if (mAudioManager != null) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
            }
        } else {
            if (mAudioManager != null) {
                mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
            }
            mIRadioPopupPresetPlayingPresenter.setSelectedSource(presetInfo.getBand());

            int status = tunePreset(presetInfo, false);
            if (status == SiriusxmConstants.TunerResult.RESULT_SUCCESS) {
                mIRadioPopupPresetPlayingPresenter.setHighlightedIndex(position);
                mIRadioPopupPresetPlayingPresenter.setPresetButtonPressStatus(true);
                mIRadioPopupPresetPlayingPresenter.setTouchedPresetItemPosition(position);
                mCurrentPresetIndex = position;
                onSuccessTuningPresetInfo(SiriusxmConstants.TunerResult.RESULT_SUCCESS);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_TUNE_PRESET_WITH_KEY_ERROR);
                TraceLog.log(Log.INFO, TAG, "tunePresetWithKey failed");
            }
        }
    }

    /**
     * @brief Method for calling api tunePresetWithKey.
     * @param presetInfo : Preset Info instance.
     * @param presetUnavailable : SXM preset is available or not.
     * @return status : Status of the api call.
     */
    private int tunePreset(PresetInfo presetInfo, boolean presetUnavailable) {
        TraceLog.entryLog();
        int presetKey = presetInfo.getPresetKey();
        int status = mIRadioPopupPresetPlayingPresenter.tunePresetWithKey(presetKey, presetUnavailable);
        TraceLog.log(Log.INFO, TAG, "tunePresetWithKey " + presetKey
                + " Status: " + status);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_GAME_MODAL, "tunePresetWithKey"
                + presetKey + " Status: " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to show block explicit pop up.
     */
    private void showpopUp() {
        if (mAudioManager != null) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        }
        if (!mIRadioPopupPresetPlayingPresenter.getBlockExplicitPopupStatus()) {
            if (mSiriusxmBlockExplicitModalPopup == null) {
                mSiriusxmBlockExplicitModalPopup
                        = new SiriusxmBlockExplicitModalPopup(getContext(), mIsPopupFromWidget);
                mSiriusxmBlockExplicitModalPopup.showPopup(null);
                ServiceInterfaceManager.getInstance().getMediaHmiData()
                        .setApplicationType(MediaConstants.ApplicationType.MEDIA_HMI);
                SiriusxmPopupPresenterImpl.getInstance(mContext.getApplicationContext())
                        .setBlockExplicitModelCloseClickListener(this);
                SiriusxmPopupPresenterImpl.getInstance(getContext()).setDismissListener(this);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "mSiriusxmBlockExplicitModalPopup is not null");
            }
        }
    }

    /**
     * @brief Method to scroll common control.
     * @param position : Scroll the bar based on this value.
     */
    @Override
    public void onScrollDone(int position) {
        mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_ON_SCROLL_DONE, position);
        TraceLog.log(Log.INFO, TAG, "onScrollDone()");
    }

    /**
     * @brief method is called when requested PresetInfo list gets succeeded to deliver.
     * @param presetInfos : Preset Info List.
     */
    @Override
    public void onNotifyGetPresetInfoListSuccess(ArrayList<PresetInfo> presetInfos) {
        TraceLog.entryLog();
        if (presetInfos != null) {
            mPresetInfoList = (ArrayList<PresetInfo>) presetInfos.clone();
            TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "size : "
                    + presetInfos.size() + " : " + mPresetInfoList.toString());
            int itemPosition = mIRadioPopupPresetPlayingPresenter.getHighLightedIndex();
            mCurrentPresetIndex = RadioConstants.INVALID_VALUE;
            if (itemPosition != RadioConstants.INVALID_VALUE) {
                if (itemPosition < mPresetInfoList.size()) {
                    mCurrentPresetIndex = mPresetInfoList.get(itemPosition).getPresetIndex() - MediaConstants.CONST_ONE;

                } else {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Index not available");
                }
            }
            setUpAdapter();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "presetInfos");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief method is called when requested PresetInfo list gets failed to deliver.
     * @param errorMsg : Error message.
     */
    @Override
    public void onNotifyGetPresetListFailure(String errorMsg) {
        mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "onNotifyGetPresetInfoListFailure() " + errorMsg);
    }

    /**
     * @brief onclick method for removing fragment from backStack.
     * @param view : View component of ImageView.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        onClosePopup();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify status after tune presetInfo initiated successfully..
     * @param status : PresetInfo Tuning Status.
     */
    @Override
    public void onSuccessTuningPresetInfo(int status) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_SUCCESS_TUNING_STATUS, status);
        mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "RadioPopupPresetPagerPlayingFragment onSuccessTuningPresetInfo");
        if (getDialog() != null) {
            if (mWidgetStateListener != null) {
                // Boolean to check if presets hardkey is pressed
                if (!mAdvancePresetButtonPressed) {
                    mIRadioPopupPresetPlayingPresenter.setStationTunedStatus(false);
                    mLogUtility.info(DabHmiLogIds.PRESET_POPUP,
                            "RadioPopupPresetPagerPlayingFragment onSuccessTuningPresetInfo first");
                    mWidgetStateListener.onClose(getDialog());
                }
                mAdvancePresetButtonPressed = false;
            } else {
                if (!mAdvancePresetButtonPressed) {
                    getDialog().dismiss();
                    mLogUtility.info(DabHmiLogIds.PRESET_POPUP,
                            "RadioPopupPresetPagerPlayingFragment onSuccessTuningPresetInfo second");
                }
            }
            mAdvancePresetButtonPressed = false;
        }
        if (mRefreshPresetListListener != null) {
            mRefreshPresetListListener.refreshPresetInfoItemHighlightion(mCurrentPresetIndex);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify status after tune PresetInfo initiated - Failed.
     * @param status : PresetInfo Tuning Status.
     */
    @Override
    public void onFailedTuningPresetInfo(int status) {
        mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_FAILED_TUNING);
    }

    /**
     * @brief Fragment Lifecycle method onStop.
     */
    @Override
    public void onStop() {
        super.onStop();
        mFragmentLog.logOnStop();
        TraceLog.log(Log.INFO, TAG, "onStop");
    }

    /**
     * @brief Fragment Lifecycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        mFragmentLog.logOnResume();
        mIRadioPopupPresetPlayingPresenter.setPresetStoredStatus(false);
        if (mIRadioPopupPresetPlayingPresenter.getRadioPersonalAccountStatus()) {
            requestPresetList();
            highlightPresetItem();
        }
        setUpDialogSetting();
        // Assigning current selected fragment as popup fragment.
        mIRadioPopupPresetPlayingPresenter
                .setCurrentFragment(MediaConstants.FragmentsTag.PRESET_POPUP_PAGER_DIALOG_FRAGMENT);

    }

    /**
     * @brief Method to notify when radio personal account ready
     */
    @Override
    public void onRadioPersonalAccountReady() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onRadioPersonalAccountReady");
        requestPresetList();
        highlightPresetItem();
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment Lifecycle method onCreateDialog.
     */
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        TraceLog.log(Log.INFO, TAG, "onCreateDialog");
        return super.onCreateDialog(savedInstanceState);
    }

    /**
     * @brief Fragment Lifecycle method onStart.
     */
    @Override
    public void onStart() {
        TraceLog.log(Log.INFO, TAG, "onStart");
        super.onStart();
        mFragmentLog.logOnStart();
    }

    /**
     * @brief Method for handling the source update.
     * @param sourceStateInfo : source state information.
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "RadioPopupPresetPagerPlayingFragment onNotifySourceStateChange() "
                + mAdvancePresetButtonPressed);
        if (!mAdvancePresetButtonPressed) {
            onClosePopup();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment Lifecycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        if (mIRadioPopupPresetPlayingPresenter != null) {
            mIRadioPopupPresetPlayingPresenter.stop();
            mIRadioPopupPresetPlayingPresenter.releaseModelResource();
        }
        cleanupLinearTunerResources();
        TraceLog.log(Log.INFO, TAG, "onDestroyView");
    }

    /**
     * @brief This method is called to notify onPopupDismiss.
     */
    @Override
    public void onPopupDismiss() {
        mSiriusxmBlockExplicitModalPopup = null;
    }

    /**
     * @brief This method is called to notify onPopupDismiss.
     * @param shouldNavigateToWidget : Variable which specify the app should navigate to Widget
     *                               screen or not.
     */
    @Override
    public void onPopupDismiss(boolean shouldNavigateToWidget) {
        if (!shouldNavigateToWidget) {
            onClosePopup(false);
        }
    }


    /**
     * @brief This method get called when the dialog dismissed.
     * @param dialog : Object of dialog interface.
     */
    @Override
    public void onDismiss(DialogInterface dialog) {
        super.onDismiss(dialog);

        int frontActivity = ServiceInterfaceManager.getInstance()
                .getMediaHmiServiceInterface().getTopActivityName();

        if (mSiriusxmVehicleFavoriteModalFragment != null) {
            mSiriusxmVehicleFavoriteModalFragment.dismiss();
        }
        if (mIRadioPopupPresetPlayingPresenter != null) {
            // Assigning current selected fragment as last used fragment.
            mIRadioPopupPresetPlayingPresenter.setCurrentFragment(mCurrentFragment);
            if (mIRadioPopupPresetPlayingPresenter.getCurrentSourceState()
                    .getSourceType() == Constants.SourceType.SIRIUS_XM
                    && frontActivity == Constants.ScreenName.MEDIA) {
                ExternalInputKeyServiceManager.getInstance().registerSiriusXmSeekKeys();
            }
        }
    }

    /**
     * @brief Fragment life cycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        TraceLog.log(Log.INFO, TAG, "onDestroy");
    }

    /**
     * @brief Fragment Lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        super.onDetach();
        mFragmentLog.logOnDetach();
        ThemeChange.getInstance().removeRootUpdater(this);
        TraceLog.log(Log.INFO, TAG, "onDetach");
    }

    /**
     * @brief This method will be invoked when the dialog is dismissed.
     */
    @Override
    public void dismiss() {
        super.dismissAllowingStateLoss();
        TraceLog.log(Log.INFO, TAG, "dismiss");
    }

    /**
     * @brief Touch event listener for recycler view.
     * @param  view : which is indicate the click recycler view.
     * @param  motionEvent : it will tell the motion of touch.
     * @return boolean : status of receiving rest of the events.
     */
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
            onTouch(mSelectedItemPosition);
        }
        // Required only ACTION_DOWN event so returning false.
        return mBounceViewListener.onTouchView(view, motionEvent);
    }

    /**
     * @brief Touch event of Recyclerview item.
     * @param highlightPosition : Highlight item position.
     */
    @Override
    public void onTouch(int highlightPosition) {
        mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PRESET_PAGER_PLAYING_FRAGMENT_HIGHLIGHT_POSITION,
                highlightPosition);
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    public void onTuneKnobScrolledLeftSide(int stepSize) {
        TraceLog.entryLog();
        changeListItemPositionDown(stepSize);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to know he tune knob enter action.
     */
    public void onTuneKnobBrowseEnterPressed() {
        TraceLog.entryLog();
        // Checking whether the current fragment is visible or not.
        mIsFirstTimeScrolled = true;
        int mItemPosition;
        int mCurrentItem = mPresetPopupPagerListFragment.getViewPager().getCurrentItem();
        RadioPopupPresetPagerPlayingAdapter adapter =
                (RadioPopupPresetPagerPlayingAdapter) mPresetPopupPagerListFragment
                        .getCurrentPageItemAdapter(mCurrentItem);
        if (mSelectedItemPosition >= RadioConstants.PRESET_START_INDEX
                && mSelectedItemPosition <= mPresetPerPage - MediaConstants.CONST_ONE) {
            mItemPosition = mSelectedItemPosition;
        } else {
            mItemPosition = mSelectedItemPosition - mPresetPerPage;
        }
        adapter.onItemClick(mItemPosition);
        TraceLog.exitLog();

    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    public void onTuneKnobScrolledRightSide(int stepSize) {
        TraceLog.entryLog();
        changeListItemPositionUp(stepSize);
        TraceLog.exitLog();
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionUp(int stepSize) {
        if (mPresetInfoList != null) {
            int localPosition;
            mSelectedItemPosition = mCurrentPresetIndex;
            if (mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
                localPosition = mSelectedItemPosition + stepSize;
                if (localPosition > mPresetInfoList.size()) {
                    mSelectedItemPosition = MediaConstants.CONST_ZERO;
                }
            } else {
                mSelectedItemPosition = MediaConstants.CONST_ZERO;
                localPosition = MediaConstants.CONST_ZERO;
            }
            int presetInfoListSize = mPresetInfoList.size();
            for (int start = localPosition; start < presetInfoListSize; start++) {
                if (mIRadioPopupPresetPlayingPresenter != null && start < mPresetInfoList.size()) {
                    if (mPresetInfoList.get(start).getBand() != RadioConstants.INVALID_VALUE
                            && start != mIRadioPopupPresetPlayingPresenter.getHighLightedIndex()) {
                        mSelectedItemPosition = start;
                        break;
                    }
                }
            }
            // if the selected position is the old current index that means no valid data after old index position
            if (mSelectedItemPosition == mCurrentPresetIndex) {
                mCurrentPresetIndex = MediaConstants.INVALID_POSITION;
                changeListItemPositionUp(stepSize);
            } else {
                if (mSelectedItemPosition >= RadioConstants.PRESET_START_INDEX
                        && mSelectedItemPosition <= mPresetPerPage - MediaConstants.CONST_ONE) {
                    updatePage(MediaConstants.PresetPager.FIRST_PAGE);
                    updateSelectedListItem(MediaConstants.PresetPager.FIRST_PAGE, mSelectedItemPosition);
                } else {
                    updatePage(MediaConstants.PresetPager.SECOND_PAGE);
                    int page = mSelectedItemPosition - mPresetPerPage;
                    updateSelectedListItem(MediaConstants.PresetPager.SECOND_PAGE, page);
                }
                mCurrentPresetIndex = mSelectedItemPosition;
            }
        }
        TraceLog.log(Log.INFO, TAG, "mCurrentPresetIndex is : " + mCurrentPresetIndex);
    }

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionDown(int stepSize) {
        if (mPresetInfoList != null) {
            int localPosition;
            mSelectedItemPosition = mCurrentPresetIndex;
            if (mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
                localPosition = mSelectedItemPosition - stepSize;
                if (localPosition < MediaConstants.CONST_ZERO) {
                    localPosition = mPresetInfoList.size() - MediaConstants.CONST_ONE;
                }
            } else {
                mSelectedItemPosition = mPresetInfoList.size() - MediaConstants.CONST_ONE;
                localPosition = mSelectedItemPosition;
            }
            for (int start = localPosition; start >= MediaConstants.CONST_ZERO; start--) {
                if (mIRadioPopupPresetPlayingPresenter != null && start < mPresetInfoList.size()) {
                    if (mPresetInfoList.get(start).getBand() != RadioConstants.INVALID_VALUE
                            && start != mIRadioPopupPresetPlayingPresenter.getHighLightedIndex()) {
                        mSelectedItemPosition = start;
                        break;
                    }
                }
            }
            // if the selected position is the old current index that means no valid data after old index position
            if (mSelectedItemPosition == mCurrentPresetIndex) {
                mCurrentPresetIndex = MediaConstants.INVALID_POSITION;
                changeListItemPositionDown(stepSize);
            } else {
                if (mSelectedItemPosition >= RadioConstants.PRESET_START_INDEX
                        && mSelectedItemPosition <= mPresetPerPage - MediaConstants.CONST_ONE) {
                    updatePage(MediaConstants.PresetPager.FIRST_PAGE);
                    updateSelectedListItem(MediaConstants.PresetPager.FIRST_PAGE, mSelectedItemPosition);
                } else {
                    updatePage(MediaConstants.PresetPager.SECOND_PAGE);
                    int mPage2 = mSelectedItemPosition - mPresetPerPage;
                    updateSelectedListItem(MediaConstants.PresetPager.SECOND_PAGE, mPage2);
                }
                mCurrentPresetIndex = mSelectedItemPosition;
            }
        }
    }

    /**
     * @brief Method to update current page
     * @param currentPage : value of current page
     */
    public void updatePage(int currentPage) {
        if (mPresetPopupPagerListFragment != null) {
            mPresetPopupPagerListFragment.updatePage(currentPage);
        }
    }


    /**
     * @brief Method to highlight preset list item in browse preset manager.
     * @param position : position of selected item.
     */
    public void updateSelectedListItem(int page, int position) {
        RadioPopupPresetPagerPlayingAdapter adapter;
        adapter = (RadioPopupPresetPagerPlayingAdapter) mPresetPopupPagerListFragment
                .getCurrentPageItemAdapter(page);
        if (adapter != null) {
            // To get number of pages in view pager
            int mViewPagerAdapterCount = mPresetPopupPagerListFragment.getViewPager().getAdapter().getCount();
            if (mViewPagerAdapterCount > MediaConstants.CONST_ONE) {
                if (page == MediaConstants.PresetPager.FIRST_PAGE) {
                    ((RadioPopupPresetPagerPlayingAdapter) mPresetPopupPagerListFragment
                            .getCurrentPageItemAdapter(MediaConstants.PresetPager.SECOND_PAGE))
                            .clearSelectedPosition();
                } else {
                    ((RadioPopupPresetPagerPlayingAdapter) mPresetPopupPagerListFragment
                            .getCurrentPageItemAdapter(MediaConstants.PresetPager.FIRST_PAGE))
                            .clearSelectedPosition();
                }
            }
            adapter.updateSelectedListItem(position);
        }
    }

    /**
     * @brief setup the Views and Listeners.
     */
    private void initViewsAndListeners(View view) {
        TraceLog.entryLog();
        mTabLayout = view.findViewById(R.id.tab_layout_home);
        // Variable to store ImageView instance for Cancel.
        LinearLayout mImageViewCancelLinearLayout = view.findViewById(R.id.linear_layout_popup_preset_cancel);
        mImageViewCancelLinearLayout.setOnClickListener(this);
        mLinearLayoutPlus = view.findViewById(R.id.linear_layout_plus_button);
        mLinearLayoutMinus = view.findViewById(R.id.linear_layout_minus_button);
        mImageViewPlus = view.findViewById(R.id.image_view_plus);
        mImageViewMinus = view.findViewById(R.id.image_view_minus);
        mTextViewChannelCount = view.findViewById(R.id.text_view_channel_count);
        mInitialSize = mRadioBrowsePmListPresenter.getVisibleItemCount(mContext);
        mTextViewChannelCount.setText(String.valueOf(mInitialSize));
        mPresetPopupPagerListFragment = new PresetPopupPagerListFragment();
        mPresetPopupPagerListFragment.setAdapterListener(this);
        if (MediaUtils.isTenPointOneL(mContext)) {
            mPresetPopupPagerListFragment.setSpan(MediaConstants.SPAN_COUNT_TPO_L);
        } else {
            mPresetPopupPagerListFragment.setSpan(MediaConstants.SPAN_COUNT_EPF);
        }
        mItemCount = MediaUtils.getMixedPresetInitialItemCount(mMarketArea, mContext);
        mPresetPopupPagerListFragment.setItemCount(mItemCount);
        mPresetPopupPagerListFragment.setVerticalSpacing(mVerticalSpacing);
        mPresetPopupPagerListFragment.setHorizontalSpacing(mHorizontalSpacing);
        mPresetPopupPagerListFragment.setTabLayout(mTabLayout);
        mMarketArea = mRadioBrowsePmListPresenter.getMarketType();
        mPresetMinListSize = MediaUtils.getMixedPresetCount(mMarketArea, getActivity());
        mPresetMaxListSize = MediaUtils.getMixedPresetItemCount(mMarketArea, getActivity());
        //No of preset which have to show in each page
        mPresetPerPage = mPresetMaxListSize / MediaConstants.CONST_TWO;
        FragmentTransaction fragmentManager = getChildFragmentManager().beginTransaction();
        fragmentManager.add(R.id.recycler_view_popup_preset, mPresetPopupPagerListFragment);
        fragmentManager.commitAllowingStateLoss();
        mPresetPopupPagerListFragment.setOnClickListener(this);
        mPresetPopupPagerListFragment.setOnLongClickListener(this);
        validateButtons();
        mLinearLayoutPlus.setOnClickListener(view1 -> {
            int itemCount = mPresetPopupPagerListFragment.getItemCount();
            TraceLog.log(Log.INFO, TAG, "total_page_count : "
                    + mPresetPopupPagerListFragment.getPageCount()
                    + "total_item_count: " + itemCount);
            if (itemCount < mPresetMaxListSize) {
                mIRadioPopupPresetPlayingPresenter.setVisibleItemCount(itemCount + mPresetMinListSize);
                requestPresetList();
            }
            onPlusWidgetClick();
            if (itemCount < mPresetPerPage) {
                updatePage(MediaConstants.PresetPager.FIRST_PAGE);
            } else {
                updatePage(MediaConstants.PresetPager.SECOND_PAGE);
            }
        });

        mLinearLayoutMinus.setOnClickListener(view1 -> {
            int itemCount = mPresetPopupPagerListFragment.getItemCount();
            TraceLog.log(Log.INFO, TAG, "total_page_count : "
                    + mPresetPopupPagerListFragment.getPageCount()
                    + "total_item_count: " + itemCount + " mPresetMinListSize : " + mPresetMinListSize);
            if (itemCount > mPresetMinListSize) {
                mIRadioPopupPresetPlayingPresenter.setVisibleItemCount(itemCount - mPresetMinListSize);
                requestPresetList();
            }
            onMinusWidgetClick();

            if (itemCount < mPresetPerPage) {
                updatePage(MediaConstants.PresetPager.FIRST_PAGE);
            } else {
                updatePage(MediaConstants.PresetPager.SECOND_PAGE);
            }
        });
        mTextViewChannelCount.setText(String.valueOf(mInitialSize));
        // Variable to store preset shown.
        TextView presetShown = view.findViewById(R.id.text_view_preset_shown);
        presetShown.setText(MediaUtils.getStringResource(view.getContext(),
                hmi.common.resources.R.string.radio_popup_presetshown));
        TraceLog.exitLog();
    }


    /**
     * @brief Method for widgets minus image click event.
     */
    private void onMinusWidgetClick() {
        TraceLog.entryLog();
        minusWidgetClickAction(MediaUtils.getMixedPresetCount(mMarketArea, getActivity()));
        if (mAudioManager != null) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for minus image click event.
     * @param decSize : Integer decreased size.
     */
    private void minusWidgetClickAction(int decSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "mInitialSize : " + mInitialSize
                + "min list size: " + mPresetMinListSize + "dec size: " + decSize);
        if (mInitialSize > mPresetMinListSize) {
            mInitialSize = mInitialSize - decSize;
            TraceLog.log(Log.INFO, TAG, "mInitialSize : " + mInitialSize);
            mTextViewChannelCount.setText(String.valueOf(mInitialSize));
            mRadioBrowsePmListPresenter.setVisibleItemCount(mInitialSize);
            validateButtons();
            callVisibleCountChangeEvent(mInitialSize);
        } else {
            TraceLog.log("minusWidgetClickAction", "else case");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method for widgets plus image click event.
     */
    private void onPlusWidgetClick() {
        TraceLog.entryLog();
        plusWidgetClickAction(MediaUtils.getMixedPresetCount(mMarketArea, getActivity()));
        if (mAudioManager != null) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for  plus image click event.
     * @param incSize : Integer increased size.
     */
    private void plusWidgetClickAction(int incSize) {
        TraceLog.entryLog();
        if (mInitialSize < mPresetMaxListSize) {
            mInitialSize = mInitialSize + incSize;
            TraceLog.log("mInitialSize", "" + mInitialSize);
            mTextViewChannelCount.setText(String.valueOf(mInitialSize));
            mRadioBrowsePmListPresenter.setVisibleItemCount(mInitialSize);
            validateButtons();
            callVisibleCountChangeEvent(mInitialSize);
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to call visible item change event.
     * @param size : Preset list item count.
     */
    public void callVisibleCountChangeEvent(int size) {
        new Handler().post(() -> {
            MixedPresetFragment.IVisibleItemCountChangeListener changeListener
                    = MixedPresetFragment.getVisibleItemCountChangeListener();
            if (changeListener != null) {
                changeListener.onVisibleItemCountChange(size);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "changeListener is null");
            }
        });
    }




    /**
     * @brief Method to update plus and minus button images based on upper and lower limit
     */
    private void validateButtons() {
        TraceLog.entryLog();
        Drawable drawable = null;
        mLogUtility.info(DabHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_VALIDATE_BUTTONS, mInitialSize);
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mInitialSize == mPresetMinListSize) {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_minus_disabled_24);
                mImageViewMinus.setImageDrawable(drawable);
                mImageViewMinus.setSoundEffectsEnabled(false);
                mLinearLayoutMinus.setSoundEffectsEnabled(false);
                mLinearLayoutPlus.setSoundEffectsEnabled(true);
                mImageViewPlus.setSoundEffectsEnabled(true);
                TraceLog.log(Log.INFO, "Plus Icon Audio", "Audio Valid tone");
                TraceLog.log(Log.INFO, "Minus Icon Audio", "Audio Invalid tone");
                mLinearLayoutMinus.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.app_bt_2_bg_disabled));
            } else if (mInitialSize > mPresetMinListSize
                    && mInitialSize < mPresetMaxListSize) {
                drawable = MediaUtils.getImageResource(mContext,  hmi.common.resources.R.drawable.ic_minus_24);
                mImageViewMinus.setImageDrawable(drawable);
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_plus_24);
                mImageViewPlus.setImageDrawable(drawable);
                mImageViewMinus.setSoundEffectsEnabled(true);
                mLinearLayoutMinus.setSoundEffectsEnabled(true);
                mLinearLayoutPlus.setSoundEffectsEnabled(true);
                mImageViewPlus.setSoundEffectsEnabled(true);
                TraceLog.log(Log.INFO, "Plus Icon Audio", "Audio Valid tone");
                TraceLog.log(Log.INFO, "Minus Icon Audio", "Audio Valid tone");
                mLinearLayoutMinus.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.app_bt_2_bg));
                mLinearLayoutPlus.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.app_bt_2_bg));
            } else if (mInitialSize == mPresetMaxListSize) {
                drawable = MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_plus_disabled_24);
                mImageViewPlus.setImageDrawable(drawable);
                mImageViewMinus.setSoundEffectsEnabled(true);
                mLinearLayoutMinus.setSoundEffectsEnabled(true);
                mLinearLayoutPlus.setSoundEffectsEnabled(false);
                mImageViewPlus.setSoundEffectsEnabled(false);
                TraceLog.log(Log.INFO, "Plus Icon Audio", "Audio Invalid tone");
                TraceLog.log(Log.INFO, "Minus Icon Audio", "Audio Valid tone");
                mLinearLayoutPlus.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.app_bt_2_bg_disabled));
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_minus_24);
                mImageViewMinus.setImageDrawable(drawable);
            } else {
                mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                        "In else case isEightPointFour");
            }

        } else {
            if (mInitialSize == mPresetMinListSize) {
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable
                        .ic_minus_disabled_40);
                mImageViewMinus.setImageDrawable(drawable);
                mImageViewMinus.setSoundEffectsEnabled(false);
                mLinearLayoutMinus.setSoundEffectsEnabled(false);
                mLinearLayoutPlus.setSoundEffectsEnabled(true);
                mImageViewPlus.setSoundEffectsEnabled(true);
                TraceLog.log(Log.INFO, "Plus Icon Audio", "Audio Valid tone");
                TraceLog.log(Log.INFO, "Minus Icon Audio", "Audio Invalid tone");
                mLinearLayoutMinus.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.app_bt_2_bg_disabled));
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_plus_40);
                mImageViewPlus.setImageDrawable(drawable);
            } else if (mInitialSize > mPresetMinListSize
                    && mInitialSize < mPresetMaxListSize) {
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_minus_40);
                mImageViewMinus.setImageDrawable(drawable);
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_plus_40);
                mImageViewPlus.setImageDrawable(drawable);
                mImageViewMinus.setSoundEffectsEnabled(true);
                mLinearLayoutMinus.setSoundEffectsEnabled(true);
                mLinearLayoutPlus.setSoundEffectsEnabled(true);
                mImageViewPlus.setSoundEffectsEnabled(true);
                TraceLog.log(Log.INFO, "Plus Icon Audio", "Audio Valid tone");
                TraceLog.log(Log.INFO, "Minus Icon Audio", "Audio Valid tone");
                mLinearLayoutMinus.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.app_bt_2_bg));
                mLinearLayoutPlus.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.app_bt_2_bg));
            } else if (mInitialSize == mPresetMaxListSize) {
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable
                        .ic_plus_disabled_40);
                mImageViewPlus.setImageDrawable(drawable);
                mImageViewMinus.setSoundEffectsEnabled(true);
                mLinearLayoutMinus.setSoundEffectsEnabled(true);
                mLinearLayoutPlus.setSoundEffectsEnabled(false);
                mImageViewPlus.setSoundEffectsEnabled(false);
                TraceLog.log(Log.INFO, "Plus Icon Audio", "Audio Invalid tone");
                TraceLog.log(Log.INFO, "Minus Icon Audio", "Audio Valid tone");
                mLinearLayoutPlus.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.app_bt_2_bg_disabled));
                drawable = MediaUtils.getImageResource(mContext, hmi.common.resources.R.drawable.ic_minus_40);
                mImageViewMinus.setImageDrawable(drawable);
            } else {
                mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                        "In else case,mInitialSize invalid");
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the screen size.
     * @return int : screen size.
     */
    public int getScreenSize() {
        return ScreenResolution.getInstance(mContext).getScreenSize();
    }

    /**
     * @brief setup the the adapter and set the highlight index.
     */
    private void setUpAdapter() {
        TraceLog.log(Log.INFO, TAG, "setUpAdapter()");
        mPresetPopupPagerListFragment.updateAdapter(mPresetInfoList);
        validateButtons();
    }

    /**
     * @brief request PresetInfolist from {@link RadioPopupPresetPlayingPresenterImpl}Presenter.
     */
    private void requestPresetList() {
        TraceLog.entryLog();
        if (mIRadioPopupPresetPlayingPresenter != null) {
            mIRadioPopupPresetPlayingPresenter.getPresetInfoList(mContext);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "mIRadioPopupPresetPlayingPresenter is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set dialog params, gravity and flags.
     */
    private void setUpDialogSetting() {
        TraceLog.log(Log.INFO, TAG, "setUpDialogSetting");
        if (getDialog() != null && getDialog().getWindow() != null) {
            ViewGroup.LayoutParams params = getDialog().getWindow().getAttributes();
            params.width = ViewGroup.LayoutParams.MATCH_PARENT;
            params.height = ViewGroup.LayoutParams.MATCH_PARENT;
            getDialog().getWindow()
                    .setAttributes((android.view.WindowManager.LayoutParams) params);
            getDialog().getWindow().setGravity(Gravity.BOTTOM);
            getDialog().setCancelable(false);
            getDialog().setCanceledOnTouchOutside(false);

        }
    }

    /**
     * @brief Event notify preset is changed.
     * @param presetStatus : Status of tune preset.
     */
    @Override
    public void onPresetChanged(int presetStatus) {
        TraceLog.entryLog();
        if (isAdded() && isVisible()) {
            int currentPage = MediaConstants.CONST_ZERO;
            if (mPresetPopupPagerListFragment != null) {
                currentPage = mPresetPopupPagerListFragment.getViewPager().getCurrentItem();
            }
            requestPresetList();
            highlightPresetItem();
            if (mPresetPopupPagerListFragment != null) {
                mPresetPopupPagerListFragment.updatePage(currentPage);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG,
                    "RadioPopupPresetPagerPlayingFragment not added");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clean up resources
     *        listeners, adapter, list.
     */
    private void cleanupLinearTunerResources() {
        TraceLog.log(Log.INFO, TAG, "cleanupLinearTunerResources");
        if (mIRadioPopupPresetPlayingPresenter != null) {
            mIRadioPopupPresetPlayingPresenter = null;
        }
        if (mRefreshPresetListListener != null) {
            mRefreshPresetListListener = null;
        }

    }

    /**
     * @brief Method to set IWidgetStateListener.
     * @param widgetStateListener : Instance of IWidgetStateListener.
     */
    public void setWidgetStateListener(RadioPopupPresetPlayingFragment.IWidgetStateListener widgetStateListener) {
        mWidgetStateListener = widgetStateListener;
    }

    /**
     * @brief Method to set isPopupFromWidget.
     * @param isPopupFromWidget : is displayed from widget.
     */
    public void setPopupFromWidget(boolean isPopupFromWidget) {
        // This was done in onCreateView, Moved here so developer have control on it.
        mIsPopupFromWidget = isPopupFromWidget;
    }

    /**
     * @brief closing method of preset popup.
     */
    public void onClosePopup() {
        TraceLog.entryLog();
        onClosePopup(true);
        TraceLog.exitLog();
    }

    /**
     * @brief closing method of preset popup
     * @param shouldNavigateToWidget : Variable which specify the app should navigate to Widget
     *                               screen or not.
     */
    private void onClosePopup(boolean shouldNavigateToWidget) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "RadioPopupPresetPagerPlayingFragment onClosePopup()");
        if (getDialog() != null) {
            if (mWidgetStateListener != null) {
                mWidgetStateListener.onClose(getDialog(), shouldNavigateToWidget);
            }
            if (mRefreshPresetListListener != null) {
                mRefreshPresetListListener.presetPopupDialogClose();
            }
            if (mSiriusxmBlockExplicitModalPopup != null) {
                mSiriusxmBlockExplicitModalPopup.dismissPopup();
            }
            getDialog().dismiss();
        }
        TraceLog.exitLog();
    }

    @Override
    public <T> Object getAdapter(IPresetPopupPagerListClickListener pagerListClickListener, ArrayList<T> listItems) {
        mRadioPopupPresetPagerPlayingAdapter = new RadioPopupPresetPagerPlayingAdapter(getContext(), this,
                (ArrayList<PresetInfo>) listItems, pagerListClickListener, mCurrentPresetIndex);

        return mRadioPopupPresetPagerPlayingAdapter;
    }

    @Override
    public void addItem(RecyclerView.Adapter adapter, Object item) {
        ((RadioPopupPresetPagerPlayingAdapter) adapter).addItem(item);
    }

    @Override
    public void removeItem(RecyclerView.Adapter adapter, int spanCount) {
        ((RadioPopupPresetPagerPlayingAdapter) adapter).removeItem(spanCount);
    }

    @Override
    public void setHighlightedIndex(int index) {
       // Add code to set HighlightedIndex
    }

    @Override
    public int getHighLightedIndex() {
        return Constants.DEFAULT_INT_VALUE_ZERO;
    }

    /**
     * @brief Method to refresh adapter from mixed preset.
     * @param presetInfoArrayList : List of type PresetInfo.
     */
    public void refreshAdapter(ArrayList<PresetInfo> presetInfoArrayList) {
        TraceLog.entryLog();
        mPresetInfoList = (ArrayList<PresetInfo>) presetInfoArrayList.clone();
        if (mPresetPopupPagerListFragment != null) {
            mPresetPopupPagerListFragment.updateAdapter(presetInfoArrayList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Lifecycle method onAttach.
     * @param context : instance of application context.
     */
    @Override
    public void onAttach(Context context) {
        TraceLog.entryLog();
        super.onAttach(context);
        ThemeChange.getInstance().setRootUpdater(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Lifecycle method onPause.
     */
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.PRESET_POPUP,
                "RadioPopupPresetPagerPlayingFragment onPause() " + mIsPopupFromWidget);
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "RadioPopupPresetPagerPlayingFragment onPause() " + mIsPopupFromWidget);
        if (!mIsPopupFromWidget) {
            onClosePopup();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface method for theme change.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    public int getMarketArea() {
        TraceLog.entryLog();
        int marketArea = mIRadioPopupPresetPlayingPresenter.getMarketArea();
        TraceLog.exitLog();
        return marketArea;
    }

    /**
     * @brief Method will invoke while tapping the list item.
     * @param item : Object of the tapped item.
     * @param position : Current list position.
     * @param pageCount : Current page count.
     */
    @Override
    public void onClickPagerItem(Object item, int position, int pageCount) {
        TraceLog.log("onClickPagerItem", "position: " + position + "page count: " + pageCount);
        int itemPosition = position + (pageCount * mItemCount);
        onItemClick(itemPosition);
    }

    /**
     * @brief Method will invoke while long clicking the list item.
     * @param item : Object of the tapped item.
     * @param position : Current list position.
     * @param pageCount : Current page count.
     */
    @Override
    public void onLongClickPagerItem(Object item, int position, int pageCount) {
        TraceLog.entryLog();
        int itemPosition = position + (pageCount * mItemCount);
        onItemLongPress(itemPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the preset fallback status.
     * @return boolean : Status of the stored preset.
     */
    @Override
    public boolean getPresetFallbackStatus() {
        return mIRadioPopupPresetPlayingPresenter.getPresetFallbackStatus();
    }

    /**
     * @brief Method for row clicking of Recyclerview.
     * @param position : Clicked position in the list.
     */
    @Override
    public void onItemLongPress(int position) {
        TraceLog.entryLog();
        mLongPressItemIndex = position;
        mIRadioPopupPresetPlayingPresenter.requestRadioMuteState();
        int currentSource = mIRadioPopupPresetPlayingPresenter.getCurrentSourceState().getSourceType();
        mLogUtility.info(DabHmiLogIds.RADIO_POPUP_PRESET_PAGER_POSITION_AND_SOURCE,
                new Integer[] {position, currentSource});
        if (currentSource == Constants.SourceType.RADIO_AM || currentSource == Constants
                .SourceType.RADIO_FM || currentSource == Constants.SourceType.DAB) {
            storeRadioPreset(position);
        } else if (currentSource == Constants.SourceType.SIRIUS_XM) {
            storeSxmPreset(position);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid source type");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to store sxm preset.
     * @param position : Clicked position in the list.
     */
    private void storeSxmPreset(int position) {
        TraceLog.entryLog();
        SiriusxmHmiChannelData channelContent = mIRadioPopupPresetPlayingPresenter.getCurrentChannelInfo();
        if (channelContent != null && !mIRadioPopupPresetPlayingPresenter.getPresetFallbackStatus()) {
            int presetContentType = channelContent.getContentType();
            TraceLog.log(Log.INFO, TAG, "Preset content type is : " + presetContentType);
            if (presetContentType == SiriusxmConstants.ChannelType.LIVE) {
                com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.StationIdInfo
                        stationIdInfo = new com.mitsubishielectric.ahu.lib
                        .siriusxmserviceinterface.StationIdInfo();
                stationIdInfo.setBand(Constants.INVALID_VALUE);
                stationIdInfo.setLogicalid(Constants.INVALID_VALUE);
                stationIdInfo.setLogicalidtype(Constants.INVALID_VALUE);
                stationIdInfo.setPhysicalid(Constants.INVALID_VALUE);
                stationIdInfo.setPhysicalidtype(Constants.INVALID_VALUE);
                com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.StationInfo
                        stationInfo = new com.mitsubishielectric.ahu.lib
                        .siriusxmserviceinterface.StationInfo();
                stationInfo.setBandMode(Constants.INVALID_VALUE);
                stationInfo.setFrequency(Constants.INVALID_VALUE);
                stationInfo.setGenreName(MediaConstants.EMPTY_STRING);
                stationInfo.setId(stationIdInfo);
                stationInfo.setSignalStrength(Constants.INVALID_VALUE);
                stationInfo.setStationName(MediaConstants.EMPTY_STRING);
                SiriusxmPresetContent presetContent = new SiriusxmPresetContent();
                presetContent.setStationInfo(stationInfo);
                presetContent.setSetChannelContent(new SiriusxmChannelContent());
                presetContent.getChannelContent().setContentType(SiriusxmConstants
                        .ChannelType.LIVE);
                presetContent.getChannelContent().setChannelNum(channelContent.getChannelNum());
                presetContent.getChannelContent().setChannelName(channelContent.getChannelName());
                presetContent.getChannelContent().setWSID(channelContent.getWsId());
                presetContent.getChannelContent().setChannelLogo(channelContent.getChannelLogo());
                presetContent.getChannelContent().setAwayTeamId(channelContent.getAwayTeamId());
                presetContent.getChannelContent().setHomeTeamId(channelContent.getHomeTeamId());
                presetContent.getChannelContent().setAwayTeamLeague(channelContent.getAwayTeamLeague());
                presetContent.getChannelContent().setHomeTeamLeague(channelContent.getHomeTeamLeague());
                presetContent.getChannelContent().setAwayTeamKey(channelContent.getAwayTeamKey());
                presetContent.getChannelContent().setHomeTeamKey(channelContent.getHomeTeamKey());
                presetContent.getChannelContent().setIsMature(channelContent.getMature());
                if (channelContent.getChannelAvailability() == MediaConstants.CONST_ZERO) {
                    presetContent.getChannelContent().setChannelAvailability(true);
                }
                presetContent.setSourceType(SiriusxmConstants.PRESET_SOURCE_SIRIUS);
                int index = mPresetInfoList.get(position).getPresetIndex();
                mIRadioPopupPresetPlayingPresenter.storeMixedPreset(index, presetContent);
                mIRadioPopupPresetPlayingPresenter.setHighlightedIndex(index - MediaConstants.CONST_ONE);
                mIRadioPopupPresetPlayingPresenter.setTouchedPresetItemPosition(index - MediaConstants.CONST_ONE);
                mIRadioPopupPresetPlayingPresenter.setPresetButtonPressStatus(true);
                mIRadioPopupPresetPlayingPresenter.setLowestIndexPreset(false);
            } else if (presetContentType == SiriusxmConstants.ChannelType.SPORTS) {
                if (getFragmentManager() != null) {
                    initSiriusxmVehicleFavoriteModalFragment(getFragmentManager(),
                            channelContent, this);
                }
            } else {
                mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                        "In else case,presetContentType invalid");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to store radio preset.
     * @param position : Clicked position in the list.
     */
    private void storeRadioPreset(int position) {
        TraceLog.entryLog();
        StationInfo stationInfo = mIRadioPopupPresetPlayingPresenter.getRadioStationInfo();
        if (stationInfo != null) {
            int index = mPresetInfoList.get(position).getPresetIndex();
            mIRadioPopupPresetPlayingPresenter.storeMixedPreset(index, stationInfo);
            mIRadioPopupPresetPlayingPresenter.setHighlightedIndex(index - MediaConstants.CONST_ONE);
            mIRadioPopupPresetPlayingPresenter.setTouchedPresetItemPosition(index - MediaConstants.CONST_ONE);
            mIRadioPopupPresetPlayingPresenter.setPresetButtonPressStatus(true);
            //This boolean is a condition to highlight the secondary DAB station on storing as preset.
            if (isSecondaryStationPlaying(stationInfo)) {
                mIRadioPopupPresetPlayingPresenter.setPresetStoredStatus(true);
                mRefreshPresetListListener.removeSecondaryPresetHighlight();
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Factory method to show for RadioPopupPreset Dialog.
     *         It uses RadioPlayingFragment main container to show the Fragment.
     * @param  fragmentManager : Fragment Manager.
     * @param  refreshPresetListListener : {@link RefreshPresetListListener } instance.
     * @return RadioPopupPresetPlayingFragment : Instance of RadioPopupPresetPlayingFragment.
     */
    public static RadioPopupPresetPagerPlayingFragment initRadioPopupPresetPlayingFragment(
            FragmentManager fragmentManager, RefreshPresetListListener refreshPresetListListener) {

        TraceLog.entryLog();
        RadioPopupPresetPagerPlayingFragment radioPopupPresetPagerPlayingFragment =
                (RadioPopupPresetPagerPlayingFragment) fragmentManager
                        .findFragmentByTag(MediaConstants.RADIO_POPUP_PRESET_PLAYING_TAG);
        if (radioPopupPresetPagerPlayingFragment == null) {
            radioPopupPresetPagerPlayingFragment = new RadioPopupPresetPagerPlayingFragment();
            Bundle bundle = new Bundle();
            bundle.putParcelable(MediaConstants.BUNDLE_REFRESH_POPUP_PRESET,
                    refreshPresetListListener);
            radioPopupPresetPagerPlayingFragment.setArguments(bundle);
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            radioPopupPresetPagerPlayingFragment.setShowsDialog(false);
            radioPopupPresetPagerPlayingFragment.show(fragmentTransaction,
                    MediaConstants.RADIO_POPUP_PRESET_PLAYING_TAG);
        } else {
            TraceLog.log(Log.INFO, TAG, "failed to initialize Preset pager fragment");
        }

        TraceLog.exitLog();
        return radioPopupPresetPagerPlayingFragment;
    }

    /**
     * @brief  This method is used to show the vehicle preset dialog.
     * @param  fragmentManager : Fragment Manager.
     * @param  channelContent  : Instance of channel content.
     * @param  itemSelectionClickListener : Click listener for Modal to fragment.
     * {@link  SiriusxmVehicleFavoriteModalFragment.ItemSelectionClickListener} instance.
     */
    public void initSiriusxmVehicleFavoriteModalFragment(
            FragmentManager fragmentManager, SiriusxmHmiChannelData channelContent,
            SiriusxmVehicleFavoriteModalFragment.ItemSelectionClickListener itemSelectionClickListener) {
        TraceLog.entryLog();
        mSiriusxmVehicleFavoriteModalFragment =
                (SiriusxmVehicleFavoriteModalFragment) fragmentManager
                        .findFragmentByTag(SiriusXmConstants.SIRIUSXM_VEHICLE_PRESET_TAG);
        if (mSiriusxmVehicleFavoriteModalFragment == null) {
            Bundle bundle = new Bundle();
            bundle.putParcelable(MediaConstants.CHANNEL_CONTENT, channelContent);
            mSiriusxmVehicleFavoriteModalFragment = new SiriusxmVehicleFavoriteModalFragment();
            mSiriusxmVehicleFavoriteModalFragment.setArguments(bundle);
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            mSiriusxmVehicleFavoriteModalFragment.setVehicleFavItemClick(itemSelectionClickListener);
            mSiriusxmVehicleFavoriteModalFragment.show(fragmentTransaction,
                    SiriusXmConstants.SIRIUSXM_VEHICLE_PRESET_TAG);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "failed to initialize vehicle modal");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called if an item is selected from vehicle favorite modal.
     * @param item : Selected item posiion.
     * @param channelContent  : Object of SiriusxmChannelContent.
     */
    @Override
    public void onItemSelected(int item, SiriusxmChannelContent channelContent) {
        com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.StationIdInfo
                stationIdInfo = new com.mitsubishielectric.ahu.lib
                .siriusxmserviceinterface.StationIdInfo();
        stationIdInfo.setBand(Constants.INVALID_VALUE);
        stationIdInfo.setLogicalid(Constants.INVALID_VALUE);
        stationIdInfo.setLogicalidtype(Constants.INVALID_VALUE);
        stationIdInfo.setPhysicalid(Constants.INVALID_VALUE);
        stationIdInfo.setPhysicalidtype(Constants.INVALID_VALUE);
        com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.StationInfo
                stationInfo = new com.mitsubishielectric.ahu.lib
                .siriusxmserviceinterface.StationInfo();
        stationInfo.setBandMode(Constants.INVALID_VALUE);
        stationInfo.setFrequency(Constants.INVALID_VALUE);
        stationInfo.setGenreName("");
        stationInfo.setId(stationIdInfo);
        stationInfo.setSignalStrength(Constants.INVALID_VALUE);
        stationInfo.setStationName("");
        SiriusxmPresetContent presetContent = new SiriusxmPresetContent();
        presetContent.setStationInfo(stationInfo);
        presetContent.setSetChannelContent(channelContent);
        presetContent.setSourceType(SiriusxmConstants.PRESET_SOURCE_SIRIUS);
        presetContent.getChannelContent().setContentType(channelContent.getContentType());
        presetContent.getChannelContent().setIsMature(channelContent.isMature());
        TraceLog.log(Log.INFO, TAG, "ItemType is : " + item);
        presetContent = convertToItemType(item, channelContent, presetContent);
        presetContent.setSourceType(SiriusxmConstants.PRESET_SOURCE_SIRIUS);
        int index = mPresetInfoList.get(mLongPressItemIndex).getPresetIndex();
        int storeStatus;
        storeStatus = mIRadioPopupPresetPlayingPresenter.storeMixedPreset(index, presetContent);
        TraceLog.log(Log.INFO, TAG, " onItemSelected storeStatus: " + storeStatus);
        if (storeStatus == SiriusxmConstants.ApiResult.RESULT_SUCCESS) {
            mIRadioPopupPresetPlayingPresenter.setLowestIndexPreset(false);
            mIRadioPopupPresetPlayingPresenter.setHighlightedIndex(index - MediaConstants
                    .CONST_ONE);
            mIRadioPopupPresetPlayingPresenter.setTouchedPresetItemPosition(index - MediaConstants.CONST_ONE);
            mIRadioPopupPresetPlayingPresenter.setPresetButtonPressStatus(true);
        }
    }

    /**
     * @brief  Method to set the contents of preset Info.
     * @param  item : Type of the item to be converted.
     * @param  channelContent : Object of SiriusxmChannelContent.
     * @param  presetContent : Object of SiriusxmPresetContent
     * @return SiriusxmPresetContent : Type of SiriusxmPresetContent object.
     */
    private SiriusxmPresetContent convertToItemType(int item, SiriusxmChannelContent channelContent,
                                                    SiriusxmPresetContent presetContent) {
        TraceLog.entryLog();
        switch (item) {
            case SiriusxmConstants.VehicleFavType.CHANNEL:
                channelContent.setSelectedCategory(SiriusxmConstants.VehicleFavType.CHANNEL);
                presetContent.getChannelContent().setChannelAvailability(channelContent.getChannelAvailability());
                break;

            case SiriusxmConstants.VehicleFavType.HOME_TEAM:
                presetContent.getChannelContent().setChannelAvailability(channelContent.getChannelAvailability());
                presetContent.getChannelContent().setChannelNum(channelContent.getChannelNum());
                presetContent.getChannelContent().setWSID(channelContent.getWSID());
                presetContent.getChannelContent().setChannelName(channelContent.getHomeTeamAbvn());
                presetContent.getChannelContent().setChannelLogo(channelContent.getHomeTeamLogo());
                presetContent.getChannelContent().setHomeTeamId(channelContent.getHomeTeamId());
                presetContent.getChannelContent().setHomeTeamLeague(channelContent.getHomeTeamLeague());
                presetContent.getChannelContent().setHomeTeamKey(channelContent.getHomeTeamKey());
                channelContent.setSelectedCategory(SiriusxmConstants.VehicleFavType.HOME_TEAM);
                break;

            case SiriusxmConstants.VehicleFavType.AWAY_TEAM:
                presetContent.getChannelContent().setChannelNum(channelContent.getChannelNum());
                presetContent.getChannelContent().setWSID(channelContent.getWSID());
                presetContent.getChannelContent().setChannelName(channelContent.getAwayTeamAbvn());
                presetContent.getChannelContent().setChannelLogo(channelContent.getAwayTeamLogo());
                presetContent.getChannelContent().setHomeTeamId(channelContent.getAwayTeamId());
                presetContent.getChannelContent().setHomeTeamLeague(channelContent.getAwayTeamLeague());
                presetContent.getChannelContent().setHomeTeamKey(channelContent.getAwayTeamKey());
                channelContent.setSelectedCategory(SiriusxmConstants.VehicleFavType.AWAY_TEAM);
                break;

            default:
                mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                        "item is invalid");
        }
        TraceLog.exitLog();
        return presetContent;
    }

    /**
     * @brief Method gets notified when preset popup closes.
     * @param dialog : Object of Dialog
     */
    @Override
    public void onClose(Dialog dialog) {
        if (dialog != null) {
            dialog.dismiss();
        }
    }

    /**
     * @brief This method will notify SXM tune request event.
     */
    @Override
    public void notifyTuneRequest() {
        TraceLog.log(Log.INFO, TAG,  "Allpreset notifyTuneRequest event");
        presetHighlightOperationSirius(mIRadioPopupPresetPlayingPresenter.getCurrentSxmChannel());
    }

    /**
     * @brief Highlight the index of passed station index based on siriusxm channel.
     * @param channelNumber : Current channel number.
     */
    private void presetHighlightOperationSirius(long channelNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Allpreset presetHighlightOperationSirius: channel no: "
                + channelNumber);
        mLogUtility.info(SiriusxmHmiLogIds.MIXED_PRESET_HIGHLIT_OPERSIRIUS,
                "Allpreset: chNum: " + channelNumber);
        if (mPresetInfoList != null) {
            int currentStationIndex = MediaConstants.DEFAULT_INT_VALUE_INVALID;
            for (int index = MediaConstants.INDEX_ZERO; index < mPresetInfoList.size(); index++) {
                ChannelContent channelContent = mPresetInfoList.get(index).getChannelContent();
                if (channelContent != null && channelContent.getChannelNum() == channelNumber) {
                    currentStationIndex = index;
                    break;
                }
            }
            mIRadioPopupPresetPlayingPresenter.setHighlightedIndex(currentStationIndex);
            notifyAdapters(currentStationIndex);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG,
                    "Allpreset presetHighlightOperationSirius: mPresetInfoList is null");
        }
        mIRadioPopupPresetPlayingPresenter.setLowestIndexPreset(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify multi pager recyclerview adapters.
     * @param currentStationIndex : Preset highlight index value.
     */
    private void notifyAdapters(int currentStationIndex) {
        TraceLog.log(Log.INFO, TAG, "Allpreset notifyAdapters");
        int mViewPagerAdapterCount = mPresetPopupPagerListFragment.getViewPager().getAdapter().getCount();
        RadioPopupPresetPagerPlayingAdapter fistPageAdapter
                = (RadioPopupPresetPagerPlayingAdapter) mPresetPopupPagerListFragment
                .getCurrentPageItemAdapter(MediaConstants.PresetPager.FIRST_PAGE);
        fistPageAdapter.setHighlightedIndex(currentStationIndex);
        fistPageAdapter.notifyDataSetChanged();
        if (mViewPagerAdapterCount > MediaConstants.CONST_ONE) {
            RadioPopupPresetPagerPlayingAdapter secondPageAdapter
                    = (RadioPopupPresetPagerPlayingAdapter) mPresetPopupPagerListFragment
                    .getCurrentPageItemAdapter(MediaConstants.PresetPager.SECOND_PAGE);
            secondPageAdapter.setHighlightedIndex(currentStationIndex);
            secondPageAdapter.notifyDataSetChanged();
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Allpreset notifyAdapters only one page");
        }
    }

    /**
     * @brief Method to notify close event to parent activity.
     * @param shouldNavigateToWidget : boolean value to identify should navigate to widget or not.
     */
    @Override
    public void onBlockExplicitModelClose(boolean shouldNavigateToWidget) {
        // override this method only when sonBlockExplicitModelClose is needed.
    }

    /**
     * @brief Method to navigate to siriusxm settings screen.
     */
    @Override
    public void onBlockExplicitModelSettingsCall() {
        TraceLog.entryLog();
        Bundle bundle = new Bundle();
        bundle.putInt(SiriusXmConstants.BUNDLE_TAB_STRING,
                MediaConstants.TabIndex.SETTINGS);
        Intent activityIntent = mContext.getPackageManager()
                .getLaunchIntentForPackage(MediaConstants.MEDIA_PACKAGE_NAME);
        if (activityIntent != null) {
            activityIntent.putExtra(MediaConstants.VEHICLE_EXTRA, bundle);
            mContext.startActivity(activityIntent);
        }
        TraceLog.exitLog();
    }
}