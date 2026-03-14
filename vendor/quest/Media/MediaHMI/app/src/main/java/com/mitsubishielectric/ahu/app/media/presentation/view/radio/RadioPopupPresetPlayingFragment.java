/**
 * @file       RadioPopupPresetPlayingFragment.java.
 * @brief      This file contains implementation
 *             of RadioPopupPresetPlayingFragment class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED.
 * @author     Hemen.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Parcelable;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.GridLayoutManager;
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
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioPopupPresetPlayingPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmPopupPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.ThemeChange;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.adapters.RadioPopupPresetPlayingAdapter;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.listener.RadioPopupPresetClickListener;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.listener.RefreshPresetListListener;

import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmBlockExplicitModalPopup;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmVehicleFavoriteModalFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.PopupOnDismiss;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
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

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Implementation of RadioPopupPresetPlayingFragment class.
 *        Displays PresetInfo list in Grid way.
 */
public class RadioPopupPresetPlayingFragment extends DialogFragment implements
        IRadioPopupPresetPlayingView, RadioPopupPresetClickListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, View.OnClickListener,
        View.OnTouchListener, IRootUpdater, ScrollBarFragment.ScrollFragmentInteractionListener,
        PopupOnDismiss, SiriusxmVehicleFavoriteModalFragment
        .ItemSelectionClickListener  {

    /**
     * Variable to store TAG.
     */
    private static final String TAG = MediaConstants.RADIO_TAG;

    /**
     * Variable to store presetHighlightIndex string.
     */
    private static final String LOG_CONSTANT_HIGH_LIGHT_INDEX = "presetHighlightIndex : ";


    /**
     * Variable to store FastScroll Recyclerview instance.
     */
    private FastScrollRecyclerView mRecyclerView;

    /**
     * Variable to store PresetInfo List .
     */
    private ArrayList<PresetInfo> mPresetInfoList = new ArrayList<>();

    /**
     * Variable to store RadioPopupPresetPlayingAdapter instance.
     */
    private RadioPopupPresetPlayingAdapter mAdapter;

    /**
     * Variable to store object of ListPageScrollerFragment for scrolling.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Variable to store IRadioPopupPresetPlayingPresenter instance.
     */
    private IRadioPopupPresetPlayingPresenter mIRadioPopupPresetPlayingPresenter;

    /**
     * Variable to store current playing preset index.
     */
    private int mCurrentPresetIndex = -1;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Parcelable instance for storing preset focus state
     */
    private Parcelable mPresetListFocusState;

    /**
     * Variable to store {@link RefreshPresetListListener} instance.
     * Callback to this interface, when tuning is done successfully.
     */
    private RefreshPresetListListener mRefreshPresetListListener;

    /**
     * Variable to store instance of IWidgetStateListener.
     */
    private IWidgetStateListener mWidgetStateListener;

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
     * Variable to store object of GridLayoutManager for recyclerview.
     */
    private GridLayoutManager mGridLayoutManager;

    /**
     * For identifying the current selected fragment.
     */
    private int mCurrentFragment = MediaConstants.FragmentsTag.DEFAULT_FRAGMENT;

    /**
     * Variable holds the displacement value of the scroll bar.
     */
    private int mDisplacement;

    /**
     * Constraint layout for scroll bar
     */
    private ConstraintLayout mScrollContainer;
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
     * Variable to hold current context.
     */
    private Context mContext;

    /**
     * Variable to store screen resolution for 10.1P screen
     */
    private boolean mScreenDensityTpoP = false;

    /**
     * Variable to store screen resolution for 7" screen
     */
    private boolean mScreenDensitySeven = false;

    /**
     * Variable to store screen resolution for 10.25" screen
     */
    private boolean mScreenDensityTptf = false;

    /**
     * Variable to store ScrollFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * Instance of SiriusxmBlockExplicitModalPopup.
     */
    private SiriusxmBlockExplicitModalPopup mSiriusxmBlockExplicitModalPopup;

    /**
     * Variable to store instance of view tree observer
     */
    private ViewTreeObserver mViewTreeObserver = null;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * Variable to store global layout registration status
     */
    private boolean mIsGlobalListenerRegistered = Constants.CONST_FALSE;

    /**
     * Instance of SiriusxmVehicleFavoriteModalFragment.
     */
    private SiriusxmVehicleFavoriteModalFragment mSiriusxmVehicleFavoriteModalFragment;

    /**
     * Variable to store longPressIndex.
     */
    private int mLongPressItemIndex;


    /**
     * Variable to hold OnGlobalLayoutListener object for vertical scrollbar initialisation.
     */
    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener = () -> {
        if (getContext() != null && mScreenDensityTpoP && mAdapter != null) {
            if (isAdded()) {
                int initialPosition = 0;
                int mMax = (int) (getContext().getResources().getDimension(R.dimen.preset_list_item_height));
                if (mAdapter != null) {
                    if (mDisplacement > 0) {
                        mScroll.initialize(mMax, mDisplacement, mRecyclerView);
                    } else {
                        mScroll.initialize(mMax, initialPosition, mRecyclerView);
                        mDisplacement = initialPosition;
                    }
                }
            }
        } else {
            if ((getContext() != null && mRecyclerView != null
                    && mRecyclerView.getAdapter() != null
                    && mListPageScrollerFragment != null) && !mScreenDensityTpoP) {
                mListPageScrollerFragment.initialize(mRecyclerView.getHeight());
                mRecyclerView.calculatePageCount(mAdapter);
            }
        }
    };

    /**
     * @brief Empty Constructor RadioPopupPresetPlayingFragment.
     */
    public RadioPopupPresetPlayingFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                RadioPopupPresetPlayingFragment.class.getSimpleName());
        mIRadioPopupPresetPlayingPresenter =
                new RadioPopupPresetPlayingPresenterImpl(this);
        setStyle(STYLE_NO_FRAME, R.style.RadioPopupPresetDialog);
        setCancelable(false);
    }

    /**
     * @brief  Factory method to show for RadioPopupPreset Dialog.
     *         It uses RadioPlayingFragment main container to show the Fragment.
     * @param  fragmentManager : Fragment Manager.
     * @param  refreshPresetListListener : {@link RefreshPresetListListener } instance.
     * @return RadioPopupPresetPlayingFragment : Instance of RadioPopupPresetPlayingFragment.
     */
    public static RadioPopupPresetPlayingFragment initRadioPopupPresetPlayingFragment(
            FragmentManager fragmentManager, RefreshPresetListListener refreshPresetListListener) {

        TraceLog.entryLog();
        RadioPopupPresetPlayingFragment radioPopupPresetPlayingFragment =
                (RadioPopupPresetPlayingFragment) fragmentManager
                        .findFragmentByTag(MediaConstants.RADIO_POPUP_PRESET_PLAYING_TAG);
        if (radioPopupPresetPlayingFragment == null) {
            radioPopupPresetPlayingFragment = new RadioPopupPresetPlayingFragment();
            Bundle bundle = new Bundle();
            bundle.putParcelable(MediaConstants.BUNDLE_REFRESH_POPUP_PRESET,
                    refreshPresetListListener);
            radioPopupPresetPlayingFragment.setArguments(bundle);
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            radioPopupPresetPlayingFragment.setShowsDialog(false);
            radioPopupPresetPlayingFragment.show(fragmentTransaction, MediaConstants.RADIO_POPUP_PRESET_PLAYING_TAG);
        } else {
            TraceLog.log(Log.INFO, TAG, "failed to initialize");
        }

        TraceLog.exitLog();
        return radioPopupPresetPlayingFragment;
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
                    "RadioPopupPresetPlayingFragment not added");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to scroll to the position of highlighted item.
     */
    private void scrollToHiglightedPosition() {
        TraceLog.entryLog();
        if (mRecyclerView != null) {
            int currentIndexPosition = RadioConstants.INVALID_VALUE;
            if (mIRadioPopupPresetPlayingPresenter != null) {
                currentIndexPosition = mIRadioPopupPresetPlayingPresenter.getHighLightedIndex();
            }
            if (currentIndexPosition != RadioConstants.INVALID_VALUE) {
                mRecyclerView.scrollToPosition(currentIndexPosition);
            } else {
                mRecyclerView.scrollToPosition(RadioConstants.DEFAULT_VALUE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result      : seek status success or cancelled.
     * @param stationInfo : object of StationInfo.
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
     * @brief Method to highlight the lower index of multiple same frequencies.
     */
    public void highlightPresetItem() {
        TraceLog.entryLog();
        if (mIRadioPopupPresetPlayingPresenter != null && mAdapter != null) {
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
     * @brief Callback method to notify tune complete.
     * @param stationInfo : object of StationInfo class.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        mLogUtility.info(MediaHmiLogIds.POPUP_PRESET_FRAGMENT_TUNE_COMPLETE_RESULT);
        final Handler handler = new Handler();
        handler.postDelayed(() -> {
            if (mIRadioPopupPresetPlayingPresenter != null) {
                TraceLog.log(Log.INFO, TAG, "RPPF onTuneComplete: "
                        + mIRadioPopupPresetPlayingPresenter.getHighLightedIndex());
                highlightPresetItem();
            }
        }, 500);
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
                mRefreshPresetListListener = getArguments()
                        .getParcelable(MediaConstants.BUNDLE_REFRESH_POPUP_PRESET);
            }
            TraceLog.log(Log.INFO, TAG, " preset Index " + mCurrentPresetIndex);
        }
        if (mRefreshPresetListListener != null) {
            mRefreshPresetListListener.removeSecondaryPresetHighlight();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mRefreshPresetListListener");
        }

        if (mIRadioPopupPresetPlayingPresenter != null) {
            mIRadioPopupPresetPlayingPresenter.start();
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container, Bundle savedInstanceState) {
        TraceLog.log(Log.INFO, TAG, "onCreateView()");
        mFragmentLog.logOnCreateView();
        View view = inflater.inflate(R.layout.fragment_radio_popup_preset_playing, container,
                false);
        mContext = view.getContext();
        mScreenDensityTpoP = MediaUtils.isTenPointOneP(mContext);
        mScreenDensityTptf = MediaUtils.isTenPointTwoFive(mContext);
        mScreenDensitySeven = MediaUtils.isSeven(mContext);
        initViewsAndListeners(view);
        setUpRecycler();
        if (mScreenDensityTpoP) {
            mScroll = new ScrollBarFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar_popup_preset, mScroll)
                    .commitAllowingStateLoss();
            mScroll.addScrollFragmentInteractionListener(this);
            mScrollListener =  new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    mDisplacement += dy;
                    mScroll.onScrollComplete(mRecyclerView);
                    mDisplacement = mScroll.onScrollComplete(mRecyclerView);
                    mScroll.updateUpDownVisibility(mGridLayoutManager, mPresetInfoList.size());
                    showScrollButton();
                }
            };
            mRecyclerView.addOnScrollListener(mScrollListener);
        }
        if (!mScreenDensityTpoP) {
            initScrollFragmentAndListeners();
        }
        registerGlobalLayoutListener();
        // Making first time scrolled false.
        mIsFirstTimeScrolled = false;
        // Storing the current fragment as playing fragment.
        mCurrentFragment = mIRadioPopupPresetPlayingPresenter.getCurrentFragment();
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);

        if (getDialog() != null) {
            getDialog().getWindow().setBackgroundDrawable(MediaUtils.getImageResource(getActivity()
                    .getApplicationContext(), hmi.common.resources.R.drawable.apps_main_bg));
        }
        scrollToHiglightedPosition();
        return view;
    }

    /**
     * @brief Method for row clicking of Recyclerview.
     * @param position : Clicked position in the list.
     */
    @Override
    public void onItemClick(int position) {
        if (mPresetInfoList != null && mPresetInfoList.size() > position) {
            mAdvancePresetButtonPressed = false;
            mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_ITEM_CLICK,
                    mPresetInfoList.get(position).toString());
            TraceLog.log(Log.INFO, TAG, "onItemClick: " + mPresetInfoList.get(position).toString());
            if (mPresetInfoList.get(position).getSourceType() == SiriusxmConstants.PRESET_SOURCE_SIRIUS) {
                if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                    mIRadioPopupPresetPlayingPresenter.showKeySenseEntertainmentPopup();
                } else {
                    if (mIRadioPopupPresetPlayingPresenter.requestRadioMuteState() == MediaConstants
                            .RadioMuteState.MUTE_ON) {
                        // Call to unmute the audio if it is muted.
                        mIRadioPopupPresetPlayingPresenter.changeRadioMute(MediaConstants.RadioMuteState
                                .MUTE_OFF);
                    }
                    ChannelContent channelContent = mPresetInfoList.get(position)
                            .getChannelContent();
                    if (channelContent != null) {
                        if (channelContent.isMature()) {
                            if (mAudioManager != null) {
                                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                            }
                            if (!mIRadioPopupPresetPlayingPresenter.getBlockExplicitPopupStatus()) {
                                if (mSiriusxmBlockExplicitModalPopup == null) {
                                    mSiriusxmBlockExplicitModalPopup
                                            = new SiriusxmBlockExplicitModalPopup(getContext());
                                    mSiriusxmBlockExplicitModalPopup.showPopup(null);
                                    ServiceInterfaceManager.getInstance().getMediaHmiData()
                                            .setApplicationType(MediaConstants.ApplicationType.MEDIA_HMI);
                                    SiriusxmPopupPresenterImpl.getInstance(getContext()).setDismissListener(this);
                                } else {
                                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG,
                                            "mSiriusxmBlockExplicitModalPopup is not null");
                                }
                            }
                        } else if (mIRadioPopupPresetPlayingPresenter.getChannelAvailabilability(channelContent
                                .getChannelNum()) && !mIRadioPopupPresetPlayingPresenter.getPresetFallbackStatus()
                                && mPresetInfoList.get(position).getChannelContent().getChannelAvailability()) {
                            if (mAudioManager != null) {
                                mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                            }
                            mIRadioPopupPresetPlayingPresenter.setSelectedSource(
                                    mPresetInfoList.get(position).getBand());
                            SourceStateInfo sourceStateInfo
                                    = mIRadioPopupPresetPlayingPresenter.getCurrentSourceState();
                            int currentSource = MediaConstants.ITEM_INVALID;
                            if (sourceStateInfo != null) {
                                currentSource = sourceStateInfo.getSourceType();
                            }
                            int status;
                            if (mIRadioPopupPresetPlayingPresenter.getCurrentSxmChannel() != mPresetInfoList
                                    .get(position).getChannelContent().getChannelNum() || currentSource != Constants
                                    .SourceType.SIRIUS_XM) {
                                status = mIRadioPopupPresetPlayingPresenter
                                        .tunePresetWithKey(mPresetInfoList.get(position).getPresetKey(), false);
                            } else {
                                status = SiriusxmConstants.TunerResult.RESULT_SUCCESS;
                            }
                            TraceLog.log(Log.INFO, TAG, "tunePresetWithKey "
                                    + mPresetInfoList.get(position).getPresetKey() + " Status: " + status);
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
                        } else if (channelContent.getContentType() == SiriusxmConstants
                                .ChannelType.SPORTS && !channelContent.getChannelAvailability()) {
                            TraceLog.log(Log.INFO, TAG, "Sports channel not available");
                            if (mAudioManager != null) {
                                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                            }
                            ServiceInterfaceManager.getInstance().getMediaHmiData()
                                    .setApplicationType(MediaConstants.ApplicationType.MEDIA_HMI);
                            ServiceInterfaceManager.getInstance().getMediaHmiData()
                                    .setSxmAllPresetActive(true);
                            mIRadioPopupPresetPlayingPresenter
                                    .tunePresetWithKey(mPresetInfoList.get(position).getPresetKey(), true);
                        } else if (channelContent.getContentType() == SiriusxmConstants.ChannelType.LIVE
                                && !channelContent.getChannelAvailability()) {
                            TraceLog.log(Log.INFO, TAG, "Live channel not available");
                            if (mAudioManager != null) {
                                mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                            }
                        } else {
                            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "In else case");
                        }
                    }
                }
            } else if (mPresetInfoList.get(position).getBand() != RadioConstants.INVALID_VALUE) {
                if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                    mIRadioPopupPresetPlayingPresenter.showKeySenseEntertainmentPopup();
                } else {
                    mIRadioPopupPresetPlayingPresenter.requestRadioMuteState();
                    TraceLog.log(Log.INFO, TAG, "position : " + position);
                    mIRadioPopupPresetPlayingPresenter.setHighlightedIndex(position);
                    mIRadioPopupPresetPlayingPresenter.setPresetButtonPressStatus(true);
                    mIRadioPopupPresetPlayingPresenter.setTouchedPresetItemPosition(position);
                    mCurrentPresetIndex = position;
                    mIRadioPopupPresetPlayingPresenter.setSelectedSource(mPresetInfoList.get(position).getBand());
                    mIRadioPopupPresetPlayingPresenter.tunePreset(mPresetInfoList.get(position).getPresetIndex(),
                            mPresetInfoList.get(position).getId());
                    if (mAudioManager != null) {
                        mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                    }
                }
            } else {
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                }
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "invalid band");
                TraceLog.log(Log.INFO, TAG, "invalid band");
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mPresetInfoList null");
            TraceLog.log(Log.INFO, TAG, "mPresetInfoList is null");
        }
    }

    /**
     * @brief Method to indicate item long press.
     * @param position : Clicked item position.
     */
    @Override
    public void onItemLongPress(int position) {
        TraceLog.entryLog();
        mLongPressItemIndex = position;
        mIRadioPopupPresetPlayingPresenter.requestRadioMuteState();
        int currentSource = mIRadioPopupPresetPlayingPresenter.getCurrentSourceState().getSourceType();
        mLogUtility.info(DabHmiLogIds.RADIO_POPUP_PRESET_PLAYING_POSITION_AND_SOURCE,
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
     * @brief Method to get current Keysense status.
     * @return int : Current Keysense status.
     */
    private int getKeySenseMuteStatus() {
        return  mIRadioPopupPresetPlayingPresenter.getKeySenseMuteStatus();
    }

    /**
     * @brief Method to store sxm preset.
     * @param position : Clicked item position.
     */
    private void storeSxmPreset(int position) {
        TraceLog.entryLog();
        SiriusxmHmiChannelData channelContent = mIRadioPopupPresetPlayingPresenter.getCurrentChannelInfo();
        if (channelContent != null && !mIRadioPopupPresetPlayingPresenter.getPresetFallbackStatus()) {
            int presetContentType = channelContent.getContentType();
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
     * @brief Method to store radio preset.
     * @param position : Clicked item position.
     */
    private void storeRadioPreset(int position) {
        TraceLog.entryLog();
        StationInfo stationInfo = mIRadioPopupPresetPlayingPresenter.getRadioStationInfo();
        if (stationInfo != null) {
            int index = mPresetInfoList.get(position).getPresetIndex();
            mIRadioPopupPresetPlayingPresenter.storeMixedPreset(index, stationInfo);
            mIRadioPopupPresetPlayingPresenter.setHighlightedIndex(position);
            mIRadioPopupPresetPlayingPresenter.setTouchedPresetItemPosition(position);
            mIRadioPopupPresetPlayingPresenter.setPresetButtonPressStatus(true);
            //This status is used as a condition check to highlight the secondary DAB station on storing as preset.
            if (isSecondaryStationPlaying(stationInfo)) {
                mIRadioPopupPresetPlayingPresenter.setPresetStoredStatus(true);
                mRefreshPresetListListener.removeSecondaryPresetHighlight();
            }
            mPresetListFocusState = mRecyclerView.getLayoutManager().onSaveInstanceState();
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "stationInfo");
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
        if (isAdded() && isVisible()) {
            requestPresetList();
            highlightPresetItem();
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, MediaConstants.TAG,
                    "RadioPopupPresetPlayingFragment not added");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to highlight preset list item in browse scan.
     */
    private void highlightStation() {
        TraceLog.entryLog();
        List<PresetInfo> presetInfoArrayList = mPresetInfoList;
        StationInfo stationInfo;
        if (mIRadioPopupPresetPlayingPresenter != null) {
            stationInfo = mIRadioPopupPresetPlayingPresenter.getRadioStationInfo();
        } else {
            stationInfo = null;
        }
        if (stationInfo != null) {
            mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PRESET_ITEM_HIGHLIGHT_CURRENT_STATION_IS_SERVICE_LINK,
                    stationInfo.isServiceLink());
            if (presetInfoArrayList != null && !stationInfo.isServiceLink()) {
                PresetInfo presetInfo = null;
                mLogUtility.info(DabHmiLogIds.RADIO_POPUP_PRESET_PLAYING_HIGHLIGHT_BAND,
                        stationInfo.getBandMode());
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
                        mLogUtility.info(DabHmiLogIds.RADIO_POPUP_PRESET_PLAYING_FREQUENCY_FILTER);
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
                    mLogUtility.info(DabHmiLogIds.RADIO_POPUP_PRESET_PLAYING_NOT_RADIO_BAND);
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
                        } else if ((stationInfo.getBandMode() == RadioConstants.Band.BAND_FM
                                && highlightedPreset.getId() != null
                                && presetInfo.getId().getPhysicalid() == highlightedPreset.getId().getPhysicalid()
                                && presetInfo.getFrequency() == highlightedPreset.getFrequency())
                                || presetInfo.getId().getPhysicalid() == highlightedPreset.getId().getPhysicalid()
                                || (presetInfo.getId() == null
                                && presetInfo.getFrequency() == highlightedPreset.getFrequency())) {
                            currentStationIndex = highLightedIndex;
                        } else if (stationInfo.getBandMode() == RadioConstants.Band.BAND_DAB
                                && highlightedPreset.getId() != null
                                && presetInfo.getId().getPhysicalid() == highlightedPreset.getId().getPhysicalid()
                                && presetInfo.getId().getLogicalid() == highlightedPreset.getId().getLogicalid()) {
                            currentStationIndex = highLightedIndex;
                        } else {
                            mLogUtility.info(DabHmiLogIds.RADIO_POPUP_PRESET_PLAYING_NOT_RADIO_BAND);
                        }
                    } else {
                        if (highLightedIndex != MediaConstants.INVALID_POSITION) {
                            currentStationIndex = highLightedIndex;
                        }
                        mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PRESET_ITEM_HIGHLIGHT_CURRENT_HIGHLIGHT_INVALID,
                                currentStationIndex);
                    }
                    mAdapter.setHighlightedIndex(currentStationIndex);
                    mIRadioPopupPresetPlayingPresenter.setHighlightedIndex(currentStationIndex);
                    mIRadioPopupPresetPlayingPresenter.setPresetStoredStatus(false);
                    mLogUtility.info(DabHmiLogIds.RADIO_POPUP_PRESET_PLAYING_CURRENT_INDEX,
                            currentStationIndex);
                } else {
                    if (isSecondaryStationPlaying(stationInfo)
                            && mIRadioPopupPresetPlayingPresenter.getPresetStoredStatus()
                            && highLightedIndex != MediaConstants.ITEM_INVALID
                            && highLightedIndex < presetInfoArrayList.size()
                            && mPresetInfoList.get(highLightedIndex).getBand() != MediaConstants.ITEM_INVALID) {
                        mAdapter.setHighlightedIndex(mIRadioPopupPresetPlayingPresenter
                                .getHighLightedIndex());
                        mIRadioPopupPresetPlayingPresenter
                                .setHighlightedIndex(mIRadioPopupPresetPlayingPresenter.getHighLightedIndex());
                    } else if (highLightedIndex < presetInfoArrayList.size()) {
                        mAdapter.setHighlightedIndex(MediaConstants.INVALID_POSITION);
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
            mAdapter.notifyDataSetChanged();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo");
            mAdapter.setHighlightedIndex(MediaConstants.INVALID_POSITION);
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
     * @brief Method to scroll common control.
     * @param position : Scroll the bar based on this value.
     */
    @Override
    public void onScrollDone(int position) {
        if (!mScreenDensityTpoP) {
            mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_ON_SCROLL_DONE, position);
            TraceLog.log(Log.INFO, TAG, "Inside onScrollDone method");
            mRecyclerView.stopScroll();
            mRecyclerView.scrollBy(MediaConstants.DIGIT_ZERO, position);
        } else {
            if (isAdded()) {
                if (mGridLayoutManager.findLastVisibleItemPosition()
                        - mGridLayoutManager.findFirstVisibleItemPosition()
                        == mRecyclerView.getAdapter().getItemCount() - MediaConstants.DIGIT_ONE) {
                    mRecyclerView.smoothScrollToPosition(position);
                } else {
                    mRecyclerView.scrollToPosition(position);
                }
                TraceLog.log(Log.INFO, TAG, "onScrollDone : scrollValue=" + position);

            } else {
                TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
            }
        }
    }

    /**
     * @brief method is called when requested PresetInfo list gets succeeded to deliver.
     * @param presetInfos : Preset Info List.
     */
    @Override
    public void onNotifyGetPresetInfoListSuccess(ArrayList<PresetInfo> presetInfos) {
        if (presetInfos != null) {
            mPresetInfoList = (ArrayList<PresetInfo>) presetInfos.clone();
            if (!mScreenDensityTpoP) {
                if ((mScreenDensitySeven && mPresetInfoList.size() < MediaConstants.STATION_LIST_ITEM_COUNT_SIXTEEN)
                        || (mScreenDensityTptf && mPresetInfoList.size() < MediaConstants.PRESET_LIST_SIZE_NINETEEN)) {
                    mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(false);
                } else {
                    mListPageScrollerFragment.changeScrollUpAndDownButtonsVisibility(true);
                }
            }
            if (mScreenDensityTpoP) {
                showScrollButton();
            }
            TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "size : "
                    + presetInfos.size() + " : " + mPresetInfoList.toString());
            int itemPosition = RadioConstants.INVALID_VALUE;
            if (mIRadioPopupPresetPlayingPresenter != null) {
                itemPosition = mIRadioPopupPresetPlayingPresenter.getHighLightedIndex();
                TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_HIGH_LIGHT_INDEX + itemPosition);
            }
            mCurrentPresetIndex = RadioConstants.INVALID_VALUE;
            if (itemPosition != RadioConstants.INVALID_VALUE) {
                if (itemPosition < mPresetInfoList.size()) {
                    mCurrentPresetIndex = itemPosition;
                } else {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Index not available");
                }
            }
            setUpAdapter();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "presetInfos");
        }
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
        TraceLog.log(Log.INFO, TAG, "onSuccessTuningPresetInfo()" + status);
        TraceLog.log(Log.INFO, TAG, "mAdvancePresetButtonPressed()"
                + mAdvancePresetButtonPressed);
        if (getDialog() != null) {
            if (mWidgetStateListener != null) {
                // Boolean to check if presets hardkey is pressed
                if (!mAdvancePresetButtonPressed) {
                    mIRadioPopupPresetPlayingPresenter.setStationTunedStatus(false);
                    mWidgetStateListener.onClose(getDialog());
                }
                mAdvancePresetButtonPressed = false;
            } else {
                if (!mAdvancePresetButtonPressed) {
                    getDialog().dismiss();
                }
            }
            mAdvancePresetButtonPressed = false;
        }
        if (mRefreshPresetListListener != null) {
            mRefreshPresetListListener.refreshPresetInfoItemHighlightion(mCurrentPresetIndex);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "RadioPopupPresetPlayingFragment mRefreshPresetListListener");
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
     *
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
        TraceLog.log(Log.INFO, TAG, "onResume");
        super.onResume();
        mFragmentLog.logOnResume();
        mIRadioPopupPresetPlayingPresenter.setPresetStoredStatus(false);
        if (mIRadioPopupPresetPlayingPresenter.getRadioPersonalAccountStatus()) {
            requestPresetList();
            highlightPresetItem();
        }
        setUpDialogSetting();
        // Assigning current selected fragment as popup fragment.
        mIRadioPopupPresetPlayingPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PRESET_POPUP_DIALOG_FRAGMENT);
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
        mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "RadioPopupPresetPlayingFragment onNotifySourceStateChange() "
                + mAdvancePresetButtonPressed);
        TraceLog.log(Log.INFO, TAG, "source changed");
        if (!mAdvancePresetButtonPressed) {
            onClosePopup();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify SXM tune request event.
     */
    @Override
    public void notifyTuneRequest() {
        TraceLog.log(Log.INFO, TAG, "Allpreset notifyTuneRequest: popup");
        presetHighlightOperationSirius(mIRadioPopupPresetPlayingPresenter.getCurrentSxmChannel());
    }

    /**
     * @brief Highlight the index of passed station index based on siriusxm channel.
     * @param channelNumber : Current channel number.
     */
    private void presetHighlightOperationSirius(long channelNumber) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Allpreset presetHighlightOperationSirius: Channel no: "
                + channelNumber);
        mLogUtility.info(SiriusxmHmiLogIds.MIXED_PRESET_HIGHLIT_OPERSIRIUS,
                "Allpreset: ChNum: " + channelNumber);
        if (mPresetInfoList != null) {
            int currentStationIndex = MediaConstants.DEFAULT_INT_VALUE_INVALID;
            for (int index = MediaConstants.INDEX_ZERO; index < mPresetInfoList.size(); index++) {
                ChannelContent channelContent = mPresetInfoList.get(index).getChannelContent();
                if (channelContent != null && channelContent.getChannelNum() == channelNumber) {
                    currentStationIndex = index;
                    break;
                }
            }
            mAdapter.setHighlightedIndex(currentStationIndex);
            mIRadioPopupPresetPlayingPresenter.setHighlightedIndex(currentStationIndex);
            mAdapter.notifyDataSetChanged();
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG,
                    "Allpreset presetHighlightOperationSirius: mPresetInfoList is null");
        }
        mIRadioPopupPresetPlayingPresenter.setLowestIndexPreset(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment Lifecycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        mFragmentLog.logOnDestroyView();
        if (mIRadioPopupPresetPlayingPresenter != null) {
            mIRadioPopupPresetPlayingPresenter.stop();
            mIRadioPopupPresetPlayingPresenter.releaseModelResource();
        }
        unRegisterGlobalLayoutListener();
        if (mRecyclerView != null) {
            if (mScrollListener != null) {
                mRecyclerView.removeOnScrollListener(mScrollListener);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "RadiopresetPopupPlaying onDestroyView mRecyclerView");
        }
        cleanupLinearTunerResources();
        super.onDestroyView();
        TraceLog.log(Log.INFO, TAG, "onDestroyView");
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
        mRefreshPresetListListener = null;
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
     * @brief  Touch event listener for recycler view.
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
        mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_HIGHLIGHT_POSITION, highlightPosition);
        if (mGridLayoutManager != null && mAdapter != null) {
            View itemView = mGridLayoutManager.findViewByPosition(highlightPosition);
            mAdapter.updateHighlight(itemView);
            // Making first time scrolled false.
            mIsFirstTimeScrolled = false;
            // Making highlighted item to zero
            mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Updating the adapter highlighter is failed");
        }
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    public void onTuneKnobBrowseEnterPressed() {
        // Checking whether the current fragment is visible or not.
        if (mIsFirstTimeScrolled) {
            TraceLog.entryLog();
            onItemClick(mSelectedItemPosition);
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    public void onTuneKnobScrolledRightSide(int stepSize) {
        changeListItemPositionUp(stepSize);
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    public void onTuneKnobScrolledLeftSide(int stepSize) {
        changeListItemPositionDown(stepSize);
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionUp(int stepSize) {
        mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP, stepSize);
        if (!mPresetInfoList.isEmpty() && mAdapter != null) {
            if (mSelectedItemPosition < mGridLayoutManager.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mGridLayoutManager.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mGridLayoutManager.findFirstVisibleItemPosition();
            } else {
                mSelectedItemPosition = mSelectedItemPosition + stepSize;
                if (mSelectedItemPosition > mPresetInfoList.size() - 1) {
                    mSelectedItemPosition = MediaConstants.CONST_ZERO;
                }
            }
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mRecyclerView.post(() -> {
                mRecyclerView.scrollToPosition(mSelectedItemPosition);
                updateSelectedListItem(mSelectedItemPosition);
            });
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "list item selection not updated");
        }
    }

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionDown(int stepSize) {
        mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN, stepSize);
        if (!mPresetInfoList.isEmpty() && mAdapter != null) {
            if (mSelectedItemPosition < mGridLayoutManager.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mGridLayoutManager.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mGridLayoutManager.findLastVisibleItemPosition();
            } else {
                mSelectedItemPosition = mSelectedItemPosition - stepSize;
                if (mSelectedItemPosition < MediaConstants.CONST_ZERO) {
                    mSelectedItemPosition = mPresetInfoList.size() - 1;
                }
            }
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mRecyclerView.post(() -> {
                mRecyclerView.scrollToPosition(mSelectedItemPosition);
                updateSelectedListItem(mSelectedItemPosition);
            });
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "list item selection not updated");
        }
    }

    /**
     * @brief Method to highlight preset list item in browse preset manager.
     * @param position : position of selected item.
     */
    public void updateSelectedListItem(int position) {
        if (mAdapter != null) {
            mAdapter.updateSelectedListItem(position);
        }
    }

    /**
     * @brief setup the Views and Listeners.
     */
    private void initViewsAndListeners(View view) {
        TraceLog.log(Log.INFO, TAG, "initViewsAndListeners()");

        // Variable to store ImageView instance for Cancel.
        LinearLayout mImageViewCancelLinearLayout = view.findViewById(R.id.linear_layout_popup_preset_cancel);
        mRecyclerView = view.findViewById(R.id.recycler_view_popup_preset);
        mBounceViewListener = BounceViewHelper.addRecyclerView(mRecyclerView, false);
        //Variable to store Framelayout instance for common control scrolling .
        //do not remove although unassigned, container is used for scroll fragment transaction
        //from common control.
        mImageViewCancelLinearLayout.setOnClickListener(this);
        if (mScreenDensityTpoP) {
            mScrollContainer = view.findViewById(R.id.constaint_layout_scroll_bar);
        }

        // Variable to store title.
        TextView tvTitle = view.findViewById(R.id.text_view_title_popup_preset);
        tvTitle.setText(MediaUtils.getStringResource(
                getContext(), hmi.common.resources.R.string.radio_popup_preset_title_desc));
    }

    /**
     * @brief setup the Recycler view with GridLayoutManager.
     */
    private void setUpRecycler() {
        TraceLog.log(Log.INFO, TAG, "setUpRecycler()");
        int spanCount = mScreenDensityTpoP ? MediaConstants.CONST_THREE :
                MediaUtils.getMixedPresetCount(getMarketArea(), getActivity());
        mGridLayoutManager = new GridLayoutManager(getContext(), spanCount);
        mRecyclerView.setLayoutManager(mGridLayoutManager);
        mRecyclerView.setItemAnimator(new DefaultItemAnimator());
        mRecyclerView.setOnTouchListener(RadioPopupPresetPlayingFragment.this);
    }

    /**
     * @brief Method to setup the adapter and set the highlight index.
     */
    private void setUpAdapter() {
        TraceLog.log(Log.INFO, TAG, "setUpAdapter(): ");
        mAdapter = new RadioPopupPresetPlayingAdapter(getContext(), this,
                mPresetInfoList, this, mCurrentPresetIndex);
        mRecyclerView.setAdapter(mAdapter);
        mAdapter.setHighlightedIndex(mCurrentPresetIndex);
        mAdapter.notifyDataSetChanged();
        if (mPresetListFocusState != null) {
            mRecyclerView.getLayoutManager().onRestoreInstanceState(mPresetListFocusState);
        } else {
            scrollToHiglightedPosition();
        }
    }

    /**
     * @brief setup the ScrollFragment and attach listeners.
     */
    private void initScrollFragmentAndListeners() {
        TraceLog.log(Log.INFO, TAG, "initScrollFragmentAndListeners()");
        mListPageScrollerFragment = new ListPageScrollerFragment();
        getChildFragmentManager().beginTransaction()
                .replace(R.id.frame_layout_scroll_bar_popup_preset, mListPageScrollerFragment)
                .commitAllowingStateLoss();
        mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        mRecyclerView.setOnScrollChangeListener(new View.OnScrollChangeListener() {
            /**
             * @brief Method notifies the Scroll Bar that the scroll view has changed.
             * @param view : Object of the recycler view.
             * @param scrollX : new Horizontal displacement.
             * @param scrollY : new Vertical displacement.
             * @param oldScrollX : old Horizontal displacement.
             * @param oldScrollY : old Vertical displacement.
             */
            @Override
            public void onScrollChange(View view, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                TraceLog.entryLog();
                if (isAdded() && isVisible()) {
                    mListPageScrollerFragment.updateUpDownVisibility(mGridLayoutManager,
                            mAdapter.getItemCount());
                }
                TraceLog.exitLog();
            }
        });

    }

    /**
     * @brief request PresetInfolist from {@link RadioPopupPresetPlayingPresenterImpl}Presenter.
     */
    private void requestPresetList() {
        TraceLog.entryLog();
        if (mIRadioPopupPresetPlayingPresenter != null) {
            mIRadioPopupPresetPlayingPresenter.getPresetInfoList(mContext);
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mIRadioPopupPresetPlayingPresenter is null");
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
     * @brief Method to clean up resources
     *        listeners, adapter, list.
     */
    private void cleanupLinearTunerResources() {
        TraceLog.log(Log.INFO, TAG, "cleanupLinearTunerResources");
        if (mAdapter != null) {
            mAdapter = null;
        }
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
    public void setWidgetStateListener(IWidgetStateListener widgetStateListener) {
        mWidgetStateListener = widgetStateListener;
    }

    /**
     * @brief closing method of preset popup.
     */
    public void onClosePopup() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "RadioPopupPresetPlayingPresenter onClosePopup()");
        if (getDialog() != null) {
            if (mWidgetStateListener != null) {
                mWidgetStateListener.onClose(getDialog());
            }
            if (mRefreshPresetListListener != null) {
                mRefreshPresetListListener.presetPopupDialogClose();
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "RadioPopupPresetPlayingFragment mRefreshPresetListListener");
            }
            if (mSiriusxmBlockExplicitModalPopup != null) {
                mSiriusxmBlockExplicitModalPopup.dismissPopup();
            }
            getDialog().dismiss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to notify onPopupDismiss.
     */
    @Override
    public void onPopupDismiss() {
        mSiriusxmBlockExplicitModalPopup = null;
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
     * @brief Interface to interact with parent activity when launched from widget.
     */
    public interface IWidgetStateListener {
        /**
         * @brief Method to notify close event to parent activity.
         * @param dialog  : Object of Dialog
         */
        void onClose(Dialog dialog);

        /**
         * @brief Method to notify close event to parent activity.
         * @param dialog  : Object of Dialog
         * @param shouldNavigateToWidget : should navigate back to widget or not.
         */
        default void onClose(Dialog dialog, boolean shouldNavigateToWidget) {
            // override this only when its needed to include logic shouldNavigateToWidget
        }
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
     * @brief Interface method for theme change.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        if (mAdapter != null && isAdded()) {
            mAdapter.notifyDataSetChanged();
            mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PRESET_PLAYING_FRAGMENT_ONROOT_VIEW_UPDATE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    public int getMarketArea() {
        TraceLog.entryLog();
        int marketArea = mIRadioPopupPresetPlayingPresenter.getMarketArea();
        TraceLog.exitLog();
        return marketArea;
    }

    /**
     * @brief  Method to set the preset fallback status.
     * @return boolean : Status of the stored preset.
     */
    @Override
    public boolean getPresetFallbackStatus() {
        return mIRadioPopupPresetPlayingPresenter.getPresetFallbackStatus();
    }

    /**
     * @brief Method to refresh the preset adapter.
     */
    public void refreshPresetAdapter() {
        TraceLog.entryLog();
        if (mAdapter != null) {
            mAdapter.notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change visibility of scroll button.
     */
    public void showScrollButton() {
        TraceLog.entryLog();
        if (mPresetInfoList.size()
                < MediaConstants.STATION_LIST_ITEM_COUNT_SIXTEEN) {
            mScrollContainer.setVisibility(View.GONE);
        } else {
            mScrollContainer.setVisibility(View.VISIBLE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to register globalLayout listener
     */
    private void registerGlobalLayoutListener() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR, mIsGlobalListenerRegistered);
        if (mGlobalLayoutListener != null && mRecyclerView != null && !mIsGlobalListenerRegistered) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR_ALIVE,
                        "RadioPopupPresetPlayingFragment");
                mViewTreeObserver.addOnGlobalLayoutListener(mGlobalLayoutListener);
            } else {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR_NEW,
                        "RadioPopupPresetPlayingFragment");
                mViewTreeObserver = mRecyclerView.getViewTreeObserver();
                mViewTreeObserver.addOnGlobalLayoutListener(mGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_TRUE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "RadioPopupPresetPlayingFragment SrcSltFrag:registerGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unregister globalLayout listener
     */
    private void unRegisterGlobalLayoutListener() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_RGTR_LAYOUT_LSNR, mIsGlobalListenerRegistered);
        if (mGlobalLayoutListener != null && mRecyclerView != null) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_LAYOUT_LSNR_ALIVE,
                        "RadioPopupPresetPlayingFragment");
                mViewTreeObserver.removeOnGlobalLayoutListener(mGlobalLayoutListener);
            } else {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_LAYOUT_LSNR_NEW,
                        "RadioPopupPresetPlayingFragment");
                mViewTreeObserver = mRecyclerView.getViewTreeObserver();
                mViewTreeObserver.removeOnGlobalLayoutListener(mGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_FALSE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "RadioPopupPresetPlayingFragment SrcSltFrag:unregisterGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }

}