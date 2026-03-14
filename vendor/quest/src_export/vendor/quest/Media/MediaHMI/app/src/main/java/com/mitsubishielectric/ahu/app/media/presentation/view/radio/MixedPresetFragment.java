/**
 * @file       MixedPresetFragment.java
 * @brief      This file contains the implementation of mixed preset fragment
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Lasitha M
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Parcel;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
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
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IMixedPresetPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.MixedPresetPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmPopupPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.ThemeChange;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.adapters.MixedPresetRecyclerViewAdapter;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.listener.RefreshPresetListListener;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmBlockExplicitModalPopup;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.SiriusxmVehicleFavoriteModalFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.PopupOnDismiss;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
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
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmPresetInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;


/**
 * @brief Implementation for Mixed preset fragment class.
 *           MixedPresetFragment contains the implementations for Mixed preset buttons and their
 *           long press and short press.
 */
@SuppressLint("ParcelCreator")
public class MixedPresetFragment extends MediaBaseFragment implements IMixedPresetView,
        View.OnTouchListener, RefreshPresetListListener, View.OnClickListener, IRootUpdater,
        SiriusxmVehicleFavoriteModalFragment.ItemSelectionClickListener,
        MixedPresetRecyclerViewAdapter.IRecyclerViewClickListener, ScrollBarFragment.ScrollFragmentInteractionListener,
        PopupOnDismiss {

    /**
     * Static final string to store band mode .
     */
    public static final String BAND_MODE = "BandMode";

    /**
     * Static final string to store frequency .
     */
    public static final String FREQUENCY = "Frequency";

    /**
     * Static final string to store logical id .
     */
    public static final String LOGICAL_ID = "logicalId";

    /**
     * Static final string to store physical id .
     */
    public static final String PHYSICAL_ID = "physicalId";

    /**
     * Variable to store the constant value presetHighlightIndex
     */
    private static final String LOG_CONSTANT_HIGH_LIGHT_INDEX = "presetHighlightIndex : ";

    /**
     * Variable to store the constant value presetBankFinder".
     */
    private static final String LOG_CONSTANT_OUT_RANGE = "presetBankFinder: index out of preset range";

    /**
     * Static final string variable to store Siriusxm tag.
     */
    private static final String TAG = SiriusXmConstants.XM_TAG;

    /**
     * Constant for keeping mixed preset recycler view
     */
    private static final String TAG_MIXED_PRESET_RECYCLERVIEW = "mMixedPresetRecyclerView";

    /**
     * Constant for keeping mixed preset recycler view null
     */
    private static final String TAG_MIXED_PRESET_RECYCLERVIEW_NULL = "mMixedPresetRecyclerView getting null value";

    /**
     * Static variable to store instance of IVisibleItemCountChangeListener.
     */
    private static IVisibleItemCountChangeListener sVisibleItemCountChangeListener;

    /**
     * Static variable to store instance of IRefreshPresetItem.
     */
    private static IRefreshPresetItem sRefreshPresetItem;

    /**
     * Static final string to store mixed preset visible item count .
     */
    private static final String RADIO_PRESET_VISIBLE_ITEM_COUNT = "mixed_preset_visible_item_count";

    /**
     * Static final string to store mixed preset bank number .
     */
    private static final String RADIO_PRESET_BANK_NUMBER = "mixed_preset_bank_number";

    /**
     * Variable list height.
     */
    private int mMax;

    /**
     * Recycler view to store Preset list.
     */
    private RecyclerView mMixedPresetRecyclerView;

    /**
     * Interface of IMixedPresetPresenter.
     */
    private IMixedPresetPresenter mMixedPresetPresenter;

    /**
     * Variable to check tune preset item from preset list.
     */
    private boolean mIsTunePreset = false;

    /**
     * Variable to check scrolling status.
     */
    private boolean mIsScrolling = true;

    /**
     * Variable to check all preset popup dialog open or not.
     */
    private boolean mIsAllPresetOpen = false;

    /**
     * Int Variable to storenumber of items in one preset bank.
     */
    private int mBankSize = MediaConstants.CONST_ZERO;

    /**
     * variable to keep preset list.
     */
    private ArrayList<PresetInfo> mPresetList = new ArrayList<>();

    /**
     * Custom adapter for Linear layout Manager.
     */
    private MixedPresetCustomLayoutManager mCustomLayoutManager;

    /**
     * Adapter for Mixed preset list.
     */
    private MixedPresetRecyclerViewAdapter mPresetRecyclerViewAdapter;

    /**
     * Relative Layout for next click event
     */
    private RelativeLayout mNextViewLayout;

    /**
     * Grid Layout for next click event
     */
    private GridLayoutManager mLayoutManager;

    /**
     * Variable to keep the object of ImageView for next click event.
     */
    private ImageView mImageViewNext;


    /**
     * Variable to keep the object of ImageView for Transparant view.
     */
    private ImageView mImageViewTransparent;

    /**
     * Variable hold value for showing the list.
     */
    private int mInitialSize;

    /**
     * Variable for storing selected index.
     */
    private int mSelectedIndex = -1;

    /**
     * Variable for storing the index of the long pressed item in mixed preset.
     */
    private int mLongPressItemIndex;

    /**
     * Variable to store inflated view context.
     */
    private View mInflatedView;

    /**
     * Variable to hold current context.
     */
    private Context mContext;

    /**
     * Variable to store instance of RadioPopupPresetPlayingFragment.
     */
    private RadioPopupPresetPlayingFragment mRadioPopupPresetPlayingFragment;

    /**
     * Variable to store instance of RadioPopupPresetPlayingFragment.
     */
    private RadioPopupPresetPagerPlayingFragment mRadioPopupPresetPagerPlayingFragment;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * FragmentLog Instance.
     */
    private FragmentLog mFragmentLog;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Member variable to store item position.
     */
    private int mItemClickPosition = -1;

    /**
     * Preset info list.
     */
    private List<PresetInfo> mPresetInfoArrayList;

    /**
     * Variable to store the scrolling status of preset bank.
     */
    private boolean mIsMixedPresetSettled = true;

    /**
     * Instance of SiriusxmVehicleFavoriteModalFragment.
     */
    private SiriusxmVehicleFavoriteModalFragment mSiriusxmVehicleFavoriteModalFragment;

    /**
     * Instance of SiriusxmBlockExplicitModalPopup.
     */
    private SiriusxmBlockExplicitModalPopup mSiriusxmBlockExplicitModalPopup;

    /**
     * Variable to store previous preset index.
     */
    private int mPreviousIndex = MediaConstants.INVALID_POSITION;

    /**
     * Variable to keep track of the tune request status during itemShortPress.
     */
    private boolean mTuneRequestResponseStatus = true;

    /**
     * Variable to store CountDownTimer.
     */
    private CountDownTimer mCountDownTimer;

    /**
     * Variable to check initial load.
     */
    private boolean mIsInitialLoad = false;


    /**
     * Variable to store screen resolution for 10.1P screen
     */
    private boolean mScreenDensityTpoP = false;
    /**
     * Variable to store screen resolution for 10.25 screen
     */
    private boolean mScreenDensityTptf = false;

    /**
     * Variable to store screen resolution for 7 screen
     */
    private boolean mScreenDensitySeven = false;

    /**
     * Variable to store screen resolution for 10.1l screen
     */
    private boolean mScreenDensityTpoL = false;

    /**
     * Variable to store screen resolution for 8.4 screen
     */
    private boolean mScreenDensityEptf = false;

    /**
     * variable to store object of scroll bar container.
     */
    private ConstraintLayout mScrollContainer;

    /**
     * variable to keep the long press/hold status.
     */
    private boolean mIsItemLongPressed = MediaConstants.CONST_FALSE;

    /**
     * Variable to store ScrollFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * Variable holds the displacement value of the scroll bar.
     */
    private int mDisplacement;

    /**
     * Variable holds the preset index.
     */
    private int mBankNumber = RadioConstants.INVALID_VALUE;

    /**
     * Variable holds the visible item count.
     */
    private int mVisibleItemCount;

    /**
     * Variable to keep the object of OnGlobalLayoutListener
     */
    private ViewTreeObserver.OnGlobalLayoutListener mOnGlobalLayoutListener;

    /**
     * Variable to keep station info hash map
     */
    private HashMap<String, Object> mStationInfoMap = new HashMap<>();

    /**
     * Broadcast receiver to receiver sxm settings screen transition.
     */
    private BroadcastReceiver mSxmNotificationReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            TraceLog.entryLog();
            TraceLog.log(Log.INFO, TAG, "onReceive mSxmNotificationReceiver");
            if (mRadioPopupPresetPlayingFragment != null) {
                mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "BroadcastReceiver mRadioPopupPresetPlayingFragment");
                mRadioPopupPresetPlayingFragment.onClosePopup();
            }
            if (mRadioPopupPresetPagerPlayingFragment != null) {
                mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "BroadcastReceiver mRadioPopupPresetPagerPlayingFragment");
                mRadioPopupPresetPagerPlayingFragment.onClosePopup();
            }
            TraceLog.exitLog();
        }
    };

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * @brief MixedPresetFragment fragment Constructor.
     */
    public MixedPresetFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mMixedPresetPresenter = new MixedPresetPresenterImpl(this);
        initBaseFragment(mMixedPresetPresenter);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                MixedPresetFragment.class.getSimpleName());
    }

    /**
     * @brief Method to get object of IVisibleItemCountChangeListener.
     * @return IVisibleItemCountChangeListener : return visible item count change object.
     */
    public static IVisibleItemCountChangeListener getVisibleItemCountChangeListener() {
        return sVisibleItemCountChangeListener;
    }

    /**
     * @brief Method to get object of IRefreshPresetItem.
     * @return IRefreshPresetItem : Return the object of item refresh listener.
     */
    public static IRefreshPresetItem getRefreshPresetItem() {
        return sRefreshPresetItem;
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater           : Object of LayoutInflater.
     * @param container          : Object of ViewGroup.
     * @param savedInstanceState : Object of Bundle.
     * @return View : Object of View.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();

        // Inflate the layout for this fragment.
        mInflatedView = inflater.inflate(R.layout.fragment_radio_mixed_preset, container, false);
        mContext = getActivity().getApplicationContext();
        mScreenDensityTpoP  = MediaUtils.isTenPointOneP(mContext);
        mScreenDensityTptf  = MediaUtils.isTenPointTwoFive(mContext);
        mScreenDensitySeven = MediaUtils.isSeven(mContext);
        mScreenDensityTpoL  = MediaUtils.isTenPointOneL(mContext);
        mScreenDensityEptf  = MediaUtils.isEightPointFour(mContext);
        mMixedPresetRecyclerView = mInflatedView.findViewById(R.id.mixed_preset_list_view);
        mNextViewLayout = mInflatedView.findViewById(R.id.relative_layout_right_container);
        mImageViewNext = mInflatedView.findViewById(R.id.preset_next_button);
        mImageViewTransparent = mInflatedView.findViewById(R.id.image_view_trasparat);
        mImageViewTransparent.setVisibility(View.INVISIBLE);
        mImageViewTransparent.setImageAlpha(0);
        mNextViewLayout.setOnTouchListener(MixedPresetFragment.this);
        mBankSize = MediaUtils.getMixedPresetCount(getMarketArea(), getActivity());
        mIsInitialLoad = true;
        if (mScreenDensityTpoP) {
            mScrollContainer = mInflatedView.findViewById(R.id.constraint_layout_scroll_bar);
        }
        mImageViewTransparent.setOnClickListener(v -> {
            // While click list item during the scrolling time
            // Transparent imageview clicked which is placed top of the recyclerview
            // To avoid unnecessary scrolling.
        });
        updatePresetListView();
        RelativeLayout allPresetLayout = mInflatedView.findViewById(R.id.relative_layout_left_container);
        allPresetLayout.setOnClickListener(MixedPresetFragment.this);
        String flagStatus = "PresetBtnPressStatus:"
                + mMixedPresetPresenter.getPresetButtonPressStatus() + ",LowestIndex: "
                + mMixedPresetPresenter.getLowestIndexPreset() + ",HardKeyStatus: "
                + mMixedPresetPresenter.getHardKeyPressStatus();
        TraceLog.log(Log.INFO, TAG, "Inside onCreateView " + flagStatus);
        mLogUtility.info(SiriusxmHmiLogIds.MIXED_PRESET_ONCREATE_FLAG_STATUS, flagStatus);
        mMixedPresetPresenter.setPresetStoredStatus(false);
        boolean personalAccountStatus = mMixedPresetPresenter.getRadioPersonalAccountStatus();
        TraceLog.log(Log.INFO, TAG, "PersonalAccountStatus: " + personalAccountStatus);
        mLogUtility.info(DabHmiLogIds.MIXD_PRESET_ONCREATE_PERSONAL_ACC_STATUS,
                personalAccountStatus);
        if (personalAccountStatus) {
            // Fix for CACDF-26985.
            getPresetContents();
            //Highlight lowest preset item initial time when enter playing screen
            initPresetAdapter();
            refreshAdapter();
            highlightPresetItem();
            presetBankShifter();
        }
        clearStationInfoMap();
        setListeners();
        TraceLog.exitLog();
        return mInflatedView;
    }

    /**
     * @brief Method to set all listeners.(Sonarqube fix)
     */
    private void setListeners() {
        if (mScreenDensityTpoP) {
            mScroll = new ScrollBarFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar, mScroll)
                    .commitAllowingStateLoss();
            mScroll.addScrollFragmentInteractionListener(this);
            mMixedPresetRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    mDisplacement += dy;
                    mScroll.onScrollComplete(mMixedPresetRecyclerView);

                    mDisplacement = mScroll.onScrollComplete(mMixedPresetRecyclerView);
                    mScroll.updateUpDownVisibility(mLayoutManager, mPresetList.size());
                }

            });

            if (getActivity() != null) {
                mMax = (int) (getActivity()
                        .getResources().getDimension(R.dimen.preset_list_item_height));
            }
            mOnGlobalLayoutListener = () -> {
                if (isAdded()) {
                    int initialPosition = MediaConstants.DIGIT_ZERO;
                    if (mPresetRecyclerViewAdapter != null) {
                        if (mDisplacement > MediaConstants.DIGIT_ZERO) {
                            mScroll.initialize(mMax, mDisplacement, mMixedPresetRecyclerView);
                        } else {
                            mScroll.initialize(mMax, initialPosition, mMixedPresetRecyclerView);
                            mDisplacement = initialPosition;
                        }
                    }
                }
            };

            mMixedPresetRecyclerView.getViewTreeObserver()
                    .addOnGlobalLayoutListener(mOnGlobalLayoutListener);

            mMixedPresetRecyclerView.setOnScrollChangeListener((v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
                TraceLog.entryLog();
                if (mScroll != null) {
                    mScroll.updateUpDownVisibility(mLayoutManager,
                            mPresetRecyclerViewAdapter.getItemCount());
                }
                TraceLog.exitLog();
            });
        }

        sVisibleItemCountChangeListener = new IVisibleItemCountChangeListener() {
            /**
             * @brief Visible item count listener.
             * @param visibleItemCount : Preset visible item count.
             */
            @Override
            public void onVisibleItemCountChange(int visibleItemCount) {
                TraceLog.entryLog();
                TraceLog.log(Log.INFO, TAG, "VisibleItemCount :" + visibleItemCount);
                mVisibleItemCount = visibleItemCount;
                refreshAdapter();
                highlightPresetItem();
                if (mScreenDensityTpoP && getActivity() != null) {
                    showScrollButton();
                    mScroll.initialize((int) (getActivity().getResources()
                                    .getDimension(R.dimen.mixed_preset_item_height_toro)),
                            mDisplacement, mMixedPresetRecyclerView);

                }
                TraceLog.log(Log.INFO, TAG, RADIO_PRESET_VISIBLE_ITEM_COUNT + mVisibleItemCount);
                mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_VISIBLE_ITEM_COUNT, mVisibleItemCount);
                shifter();
                TraceLog.exitLog();
            }
        };

        sRefreshPresetItem = () -> {
            refreshAdapter();
            mPresetRecyclerViewAdapter.notifyDataSetChanged();
            shifter();
        };
    }


    /**
     * @brief Method to maintain the bank position during preset count change.
     */
    private void shifter() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_BANK_NUMBER, mBankNumber);
        TraceLog.log(Log.INFO, TAG, RADIO_PRESET_BANK_NUMBER + mBankNumber);
        if ((getHighLightedIndex() != MediaConstants.ITEM_INVALID)
                && (getHighLightedIndex() < mVisibleItemCount)) {
            presetBankShifter();
        } else if (mVisibleItemCount == MediaConstants.CONST_FIVE) {
            mBankNumber = MediaConstants.CONST_ONE;
            updateScrollPosition(getPresetBank(mBankNumber));
        } else if (mBankNumber != MediaConstants.INVALID_POSITION && (mBankNumber < (mVisibleItemCount / mBankSize))) {
            updateScrollPosition(getPresetBank(mBankNumber));
        } else {
            mBankNumber = MediaConstants.CONST_ONE;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify when radio personal account ready
     */
    @Override
    public void onRadioPersonalAccountReady() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onRadioPersonalAccountReady");
        mLogUtility.info(SiriusxmHmiLogIds.MIXED_PRESET_FRAGMENT_ON_RADIO_PA_READY);
        mVisibleItemCount = mMixedPresetPresenter.getVisibleItemCount(mContext);
        // Fix for CACDF-26985.
        getPresetContents();
        //Highlight lowest preset item initial time when enter playing screen
        initPresetAdapter();
        refreshAdapter();
        highlightPresetItem();
        presetBankShifter();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get siriusxm preset contents.
     */
    private void getPresetContents() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.MIXED_PRESET_GET_PRESET_CONTENT);
        mMixedPresetPresenter.getSiriusxmPreset();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to start the timer task for showing progress bar.
     */
    private void startTimer() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.MIXED_PRESET_START_TIMER_TUNE_REQUEST);
        mCountDownTimer = new CountDownTimer(MediaConstants.DELAY_FOR_RESPONSE,
                MediaConstants.RESPONSE_CHECK_INTERVAL) {
            @Override
            public void onTick(long millisUntilFinished) {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "mTuneRequestResponseStatus is : "
                        + mTuneRequestResponseStatus);
            }

            @Override
            public void onFinish() {
                TraceLog.entryLog();
                mLogUtility.info(SiriusxmHmiLogIds.MIXED_PRESET_START_TIMER_ONFINISH, mTuneRequestResponseStatus);
                if (!mTuneRequestResponseStatus) {
                    mImageViewTransparent.setVisibility(View.INVISIBLE);
                    mIsTunePreset = false;
                    mIsScrolling = true;
                    mMixedPresetPresenter.setHighlightedIndex(mPreviousIndex);
                    mPresetRecyclerViewAdapter.setHighlightedIndex(mPreviousIndex);
                } else {
                    mImageViewTransparent.setVisibility(View.INVISIBLE);
                    mIsTunePreset = false;
                    mIsScrolling = true;
                }
                TraceLog.exitLog();
            }
        }.start();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to kill the timer task.
     */
    private void killTimer() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.MIXED_PRESET_TUNE_REQUEST_KILL_TIMER);
        // Stop the timer, if it's not already null
        if (mCountDownTimer != null) {
            mCountDownTimer.cancel();
            mCountDownTimer = null;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment Lifecycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();
        mMixedPresetPresenter.setHardKeyPressStatus(false);
        mContext.registerReceiver(mSxmNotificationReceiver,
                new IntentFilter(SiriusXmConstants.ACTION_POPUP_SWITCH_SCREEN_SETTINGS));
        mFragmentLog.logOnResume();
        if (mIsInitialLoad) {
            mIsInitialLoad = false;
        } else {
            if (isSecondaryStationPlaying(mMixedPresetPresenter.getCurrentStationInfo())) {
                mMixedPresetPresenter.setPresetStoredStatus(false);
                mMixedPresetPresenter.setHighlightedIndex(MediaConstants.INVALID_POSITION);
            }
            adapterRefresh();
        }
        if (mMixedPresetPresenter.getRadioPersonalAccountStatus()) {
            List<PresetInfo> presetManagerInfoList = mMixedPresetPresenter.getPresetList();
            mMixedPresetPresenter.setPresetListToHmiData(presetManagerInfoList);
        }

        mAudioManager = (AudioManager) getActivity().getSystemService(Context.AUDIO_SERVICE);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment Lifecycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "MixedPreset onPause()");
        // Checking whether the RadioPopupPresetPlayingFragment fragment instance is there or not.
        if (mRadioPopupPresetPlayingFragment != null) {
            // dismissing the popup.

            mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "MixedPreset onPause() not null");
            mRadioPopupPresetPlayingFragment.onClosePopup();
            mRadioPopupPresetPlayingFragment = null;
        }
        mContext.unregisterReceiver(mSxmNotificationReceiver);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the current seek status.
     * @return boolean : returns the status of seek.
     */
    public boolean getSeekProgress() {
        return mMixedPresetPresenter.getSeekProgress();
    }

    /**
     * @brief Method to get the fast seek status.
     */
    public boolean getFastSeekProgress() {
        return mMixedPresetPresenter.getFastSeekProgress();
    }

    /**
     * @brief Method to cancel tune scan.
     */
    public void cancelTuneScan() {
        mMixedPresetPresenter.cancelTuneScan();
    }

    /**
     * @brief Method to stop fast seek.
     */
    public void stopTuneScan() {
        mMixedPresetPresenter.stopTuneScan();
    }

    /**
     * @brief Setting touch listeners of the class.
     * @param view        : Object of View.
     * @param motionEvent : Object of MotionEvent.
     * @return boolean : Determines whether the event is consumed or not.
     */
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "RADIO_PRESET_VISIBLE_ITEM_COUNT" + mVisibleItemCount);
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_VISIBLE_ITEM_COUNT_ON_TOUCH, mVisibleItemCount);
        switch (motionEvent.getAction()) {
            case MotionEvent.ACTION_DOWN:
                int viewId = view.getId();
                if (mIsScrolling) {
                    int minCount = mVisibleItemCount;
                    if (minCount <= mBankSize) {
                        mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                    } else {
                        mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                        mMixedPresetPresenter.setHardKeyPressStatus(false);
                        // For preset next touch listener.
                        previousNextButtonClicked(viewId);
                    }
                }
                break;
            case MotionEvent.ACTION_UP:
                mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_ACTION_UP_EVENT);
                TraceLog.log(Log.INFO, TAG, "event ACTION_UP");
                break;
            default:
                mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_TOUCH_EVENT_NOT_HANDLED);
                TraceLog.log(Log.INFO, TAG, "event not handled");
                break;

        }
        TraceLog.exitLog();
        return false;
    }

    /**
     * @brief Method for preset next/previous touch listeners of the class.
     */
    private void previousNextButtonClicked(int viewId) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_PREVIOUS_NEXT_BUTTON_CLICKED, viewId);
        mImageViewTransparent.setVisibility(View.VISIBLE);
        int delay = MediaConstants.DELAY_TO_SCROLL_LIST;
        int currentSource = mMixedPresetPresenter.getCurrentSourceState().getSourceType();
        int presetSourcetype = MediaConstants.ITEM_INVALID;
        if (mMixedPresetPresenter.getHighLightedIndex() != MediaConstants.ITEM_INVALID
                && mMixedPresetPresenter.getHighLightedIndex() < mPresetList.size()) {
            presetSourcetype = mPresetList.get(mMixedPresetPresenter.getHighLightedIndex())
                    .getSourceType();
        }
        if (currentSource == Constants.SourceType.SIRIUS_XM || presetSourcetype == RadioConstants
                .PRESET_SOURCE_SIRIUS) {
            delay = MediaConstants.DELAY_TO_SCROLL_LIST;
        }
        mIsScrolling = false;
        if (mIsTunePreset) {
            new Handler().postDelayed(() -> {
                if (viewId == R.id.relative_layout_right_container) {
                    // For preset next touch listener.
                    mIsMixedPresetSettled = false;
                    onPresetNextClick();
                } else if (viewId == R.id.preset_prev_button) {
                    // For preset previous touch listener.
                    onPresetPrevClick();
                } else {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid view clicked.");
                }
                mIsTunePreset = false;
            }, delay);

        } else {

            if (viewId == R.id.relative_layout_right_container) {
                // For preset next touch listener.
                mIsMixedPresetSettled = false;
                onPresetNextClick();
            } else if (viewId == R.id.preset_prev_button) {
                // For preset previous touch listener.
                onPresetPrevClick();
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid view clicked.");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update scroll position in mixed preset list.
     * @param index : Represent index to scroll.
     */
    private void updateScrollPosition(int index) {
        TraceLog.entryLog();
        int presetListSize = mBankSize * MediaConstants.TOTAL_BANK_COUNT;
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_SCROLL_POS_UPDATE_INDEX, index);
        if (mMixedPresetRecyclerView != null) {
            if (presetListSize != MediaConstants.CONST_ZERO) {
                if (!mScreenDensityTpoP && mCustomLayoutManager != null) {
                    scrollToPositionWithOffset(index);
                } else {
                    if (mLayoutManager != null) {
                        mLayoutManager.scrollToPosition((index));
                    }
                }
                // For saving preset bank position while updating scroll.
                presetPositionSaver(index);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, TAG_MIXED_PRESET_RECYCLERVIEW);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to scroll to position with offset in mixed preset list.
     * @param scrollPos : scroll position.
     */
    private void scrollToPositionWithOffset(int scrollPos) {
        TraceLog.entryLog();
        if (!mScreenDensitySeven && mCustomLayoutManager != null) {
            mCustomLayoutManager.scrollToPositionWithOffset(scrollPos, MediaConstants.CONST_ZERO);
        } else {
            if (mScreenDensitySeven && mCustomLayoutManager != null) {
                mCustomLayoutManager.scrollToPositionWithOffset(scrollPos, MediaConstants.CONST_FOUR);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update preset list.
     */
    @SuppressLint("ClickableViewAccessibility")
    private void updatePresetListView() {
        TraceLog.entryLog();
        if (mBankNumber == RadioConstants.INVALID_VALUE) {
            mBankNumber = RadioConstants.CONST_ONE;
        }
        TraceLog.log(Log.INFO, TAG, RADIO_PRESET_BANK_NUMBER + mBankNumber);
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_PRESET_NEXT_BANK_NUMBER_ON_CREATE,
                mBankNumber);
        if (mMixedPresetPresenter != null) {
            mVisibleItemCount = mMixedPresetPresenter.getVisibleItemCount(mContext);
        }
        TraceLog.log(Log.INFO, TAG, "RADIO_PRESET_VISIBLE_ITEM_COUNT" + mVisibleItemCount);
        if (mMixedPresetRecyclerView != null) {
            if (mScreenDensitySeven || mScreenDensityTptf || mScreenDensityEptf || mScreenDensityTpoL) {
                mMixedPresetRecyclerView.setHasFixedSize(true);
                mCustomLayoutManager = new MixedPresetCustomLayoutManager(mInflatedView.getContext(),
                        LinearLayoutManager.HORIZONTAL, false);
                mCustomLayoutManager.setScrollEnabled(false);
                mMixedPresetRecyclerView.setLayoutManager(mCustomLayoutManager);
            } else if (mScreenDensityTpoP) {
                mMixedPresetRecyclerView.setHasFixedSize(true);
                int spanCount = MediaConstants.CONST_THREE;
                mLayoutManager = new GridLayoutManager(mContext, spanCount);
                mMixedPresetRecyclerView.setLayoutManager(mLayoutManager);
            } else {
                mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                        "Invalid screen size");
            }
            mMixedPresetRecyclerView.addOnLayoutChangeListener((v, left, top, right, bottom,
                                                                oldLeft, oldTop, oldRight, oldBottom) -> {
                mIsTunePreset = false;
                mIsScrolling = true;
                mImageViewTransparent.setVisibility(View.INVISIBLE);
            });
            setScrollListener();
            mMixedPresetRecyclerView.addOnScrollListener(mScrollListener);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, TAG_MIXED_PRESET_RECYCLERVIEW);

        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the selected index as highlighted from PopupPreset.
     * @param position : refreshPresetInfoItemHighlightionCurrently playing preset index.
     *                   Callback happens from RadioPopupPreset during tune up and navigate
     *                   back to this screen
     *                   This refreshes the adapter and highlight appropriate item.
     */
    @Override
    public void refreshPresetInfoItemHighlightion(int position) {
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_REFRESH_PRESET_ITEM_HIGHLIGHTION_POS,
                position);
        onNotifySiriusxmPresetList(SiriusXmConstants.SiriusxmPresetFunctionType.REFRESH_ADAPTER, false);
        TraceLog.log(Log.INFO, TAG, "refreshPresetInfoItemHighlightion");
    }

    /**
     * @brief Method to reset status when all preset popup dialog is closed
     */
    @Override
    public void presetPopupDialogClose() {
        mIsAllPresetOpen = false;
    }

    @Override
    public void removeSecondaryPresetHighlight() {

    }

    /**
     * @brief Method to set scroll listener (Sonarqube fix).
     */
    private void setScrollListener() {
        mScrollListener = new RecyclerView.OnScrollListener() {

            /**
             * @brief Callback method to be invoked when RecyclerView's scroll state changes.
             * @param recyclerView : The RecyclerView whose scroll state has changed.
             * @param newState : The updated scroll state. One of SCROLL_STATE_IDLE, SCROLL_STATE_DRAGGING
             *                   or SCROLL_STATE_SETTLING.
             */
            @Override
            public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
                super.onScrollStateChanged(recyclerView, newState);
                TraceLog.log(Log.INFO, TAG, "Recyclerview is : " + newState);
                mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_RECYCLER_STATE, newState);
                if (RecyclerView.SCROLL_STATE_IDLE == newState) {
                    mIsScrolling = true;
                    mIsTunePreset = false;
                    mIsMixedPresetSettled = true;
                    mImageViewTransparent.setVisibility(View.INVISIBLE);
                    if (!mScreenDensityTpoP) {
                        mCustomLayoutManager.setScrollEnabled(false);
                    }
                } else if (RecyclerView.SCROLL_STATE_SETTLING == newState) {
                    mIsMixedPresetSettled = true;
                    mImageViewTransparent.setVisibility(View.VISIBLE);
                } else {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid recyclerview scroll state.");
                }
            }

            /**
             * @breif Callback method to be invoked when the RecyclerView has been scrolled.
             * @param recyclerView : The RecyclerView which scrolled.
             * @param dx : The amount of horizontal scroll.
             * @param dy : The amount of vertical scroll.
             */
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                mIsScrolling = false;
                mIsMixedPresetSettled = false;
                mImageViewTransparent.setVisibility(View.VISIBLE);
                if (mScreenDensityTpoP) {
                    super.onScrolled(recyclerView, dx, dy);
                    mDisplacement = mScroll.onScrollComplete(mMixedPresetRecyclerView);
                    mScroll.updateUpDownVisibility(mLayoutManager,
                            mPresetRecyclerViewAdapter.getItemCount());
                }
            }
        };
    }

    /**
     * @brief Method to called for initializing the adapter.
     */
    private void initPresetAdapter() {
        TraceLog.entryLog();
        mPresetList.clear();
        mInitialSize = mVisibleItemCount;
        List<PresetInfo> presetList = new ArrayList<>();
        if (mMixedPresetPresenter.getPresetListVisibleItems(mInitialSize) != null) {
            presetList = mMixedPresetPresenter.getPresetListVisibleItems(mInitialSize);
            mPresetList.addAll(presetList);
        }
        TraceLog.log(Log.INFO, TAG, "mPResetList Size : " + mPresetList.size());
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_PRESET_LIST_SIZE, mPresetList
                .size());
        if (mMixedPresetRecyclerView != null && getActivity() != null) {
            mPresetRecyclerViewAdapter = new MixedPresetRecyclerViewAdapter(getActivity(), this,
                    mPresetList, this, mMixedPresetPresenter, mBankSize);
            mMixedPresetRecyclerView.setAdapter(mPresetRecyclerViewAdapter);
            mPresetRecyclerViewAdapter.updatePresetList((ArrayList<PresetInfo>) presetList);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    TAG_MIXED_PRESET_RECYCLERVIEW);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to called for refresh the adapter based on visible item count.
     */
    private void refreshAdapter() {
        TraceLog.entryLog();
        Drawable drawable = null;
        mPresetList.clear();
        mInitialSize = mVisibleItemCount;
        List<PresetInfo> presetList = mMixedPresetPresenter.getPresetListVisibleItems(mInitialSize);
        if (presetList != null) {
            mPresetList.addAll(presetList);
            TraceLog.log(Log.INFO, TAG, "mPResetList Size : " + mPresetList.size());
            mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_PRESET_LIST_SIZE, mPresetList
                    .size());
            if (mMixedPresetRecyclerView != null && getActivity() != null
                    && mPresetRecyclerViewAdapter != null) {
                mLogUtility.info(SiriusxmHmiLogIds.MIXED_PRESET_REFRESHADAPTER_SETHIGHLIGHT,
                        getHighLightedIndex());
                mPresetRecyclerViewAdapter.setHighlightedIndex(getHighLightedIndex());
                mPresetRecyclerViewAdapter.updatePresetList((ArrayList<PresetInfo>) presetList);
                //mPresetRecyclerViewAdapter.notifyDataSetChanged();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        TAG_MIXED_PRESET_RECYCLERVIEW);
            }

            if (getActivity() != null) {
                // If preset manager item count is 5 and vehicle area is non-latam then grey out
                // the arrow buttons.
                int marketArea = getMarketArea();
                if (mPresetList.size() <= MediaUtils.getMixedPresetCount(marketArea, getActivity())) {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_arrow_right_disabled_64);
                    mImageViewNext.setImageDrawable(drawable);
                    mNextViewLayout.setBackground(MediaUtils.getImageResource(
                            mContext, hmi.common.resources.R.drawable.app_grp_htl_arr_end_bt_bg_disabled));
                    mNextViewLayout.setSoundEffectsEnabled(true);
                } else {
                    drawable = MediaUtils.getImageResource(mContext,
                            hmi.common.resources.R.drawable.ic_arrow_right_64);
                    mNextViewLayout.setBackground(MediaUtils.getImageResource(
                            mContext, hmi.common.resources.R.drawable.app_grp_htl_arr_end_bt_bg));
                    mImageViewNext.setImageDrawable(drawable);
                    mNextViewLayout.setClickable(true);
                    mNextViewLayout.setEnabled(true);
                    mNextViewLayout.setSoundEffectsEnabled(true);
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Preset list is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "Preset list getting null value");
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
        mLongPressItemIndex = index;
        int storeStatus = 0;
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_LONG_PRESS_INDEX, index);
        mMixedPresetPresenter.setHardKeyPressStatus(false);
        mMixedPresetPresenter.requestRadioMuteState();
        int currentSource = mMixedPresetPresenter.getCurrentSourceState().getSourceType();
        if (currentSource == Constants.SourceType.RADIO_AM || currentSource == Constants
                .SourceType.RADIO_FM || currentSource == Constants.SourceType.DAB) {
            StationInfo stationInfo = mMixedPresetPresenter.getRadioStationInfo();
            if (stationInfo != null) {
                storeStatus = mMixedPresetPresenter.storeMixedPreset(index, stationInfo);
                mMixedPresetPresenter.setHighlightedIndex(index - MediaConstants.CONST_ONE);
                mMixedPresetPresenter.setTouchedPresetItemPosition(index - MediaConstants.CONST_ONE);
                mMixedPresetPresenter.setPresetButtonPressStatus(true);
                //This boolean is a condition to highlight the secondary DAB station right after preset
                if (isSecondaryStationPlaying(stationInfo)) {
                    mMixedPresetPresenter.setPresetStoredStatus(true);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "StationInfo object getting null value");
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo is null");
            }
        } else if (currentSource == Constants.SourceType.SIRIUS_XM) {
            SiriusxmHmiChannelData channelContent = mMixedPresetPresenter.getChannelContent();
            if (channelContent != null && !mMixedPresetPresenter.getPresetFallbackStatus()) {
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
                    stationInfo.setGenreName("");
                    stationInfo.setId(stationIdInfo);
                    stationInfo.setSignalStrength(Constants.INVALID_VALUE);
                    stationInfo.setStationName("");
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
                    storeStatus = mMixedPresetPresenter.storeMixedPreset(index, presetContent);
                    TraceLog.log(Log.INFO, TAG, " SourceType.SIRIUS_XM itemLongPress storeStatus:"
                            + " " + storeStatus);
                    mMixedPresetPresenter.setHighlightedIndex(index - MediaConstants.CONST_ONE);
                    mMixedPresetPresenter.setTouchedPresetItemPosition(index - MediaConstants.CONST_ONE);
                    mMixedPresetPresenter.setPresetButtonPressStatus(true);
                    mMixedPresetPresenter.setLowestIndexPreset(false);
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
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "channelContent");
        }
        mIsItemLongPressed = MediaConstants.CONST_FALSE;
        TraceLog.exitLog();
        return storeStatus;
    }

    /**
     * @brief This method is used to show the vehicle preset dialog.
     * @param  fragmentManager : Fragment Manager.
     * @param  channelContent  : Instance of channel content.
     * @param  itemSelectionClickListener :
     * {@link SiriusxmVehicleFavoriteModalFragment.ItemSelectionClickListener} instance.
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
            TraceLog.log(Log.INFO, TAG, "failed to initialize");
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
        mMixedPresetPresenter.setHardKeyPressStatus(false);
        int callState = mMixedPresetPresenter.getPhoneCallActiveState();
        TraceLog.log(Log.INFO, TAG, "call state : " + callState);
        if (callState == RadioConstants.CallState.NOT_ACTIVE_STATE) {
            mMixedPresetPresenter.requestRadioMuteState();
            if (mPresetList.size() > MediaConstants.CONST_ZERO) {
                if (mPresetList.get(position).getSourceType() == SiriusxmConstants.PRESET_SOURCE_SIRIUS) {
                    if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                        mMixedPresetPresenter.showKeySenseEntertainmentPopup();
                    } else {
                        ChannelContent channelContent = mPresetList.get(position).getChannelContent();
                        if (channelContent != null) {
                            String channelDetail = "mature: " + channelContent.isMature()
                                    + ",chNum: " + channelContent.getChannelNum() + ",isBlock: "
                                    + mMixedPresetPresenter.getBlockExplicitPopupStatus();
                            mLogUtility.info(SiriusxmHmiLogIds.SXM_MIXED_PRESET_FRAGMENT_SHORT_PRESS_CHCONTENT,
                                    channelDetail);
                            if (mPresetList.get(position).getChannelContent().isMature()) {
                                if (mAudioManager != null) {
                                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                                }
                                if (!mMixedPresetPresenter.getBlockExplicitPopupStatus()) {
                                    mSiriusxmBlockExplicitModalPopup = null;
                                    mSiriusxmBlockExplicitModalPopup
                                            = new SiriusxmBlockExplicitModalPopup(getContext());
                                    mSiriusxmBlockExplicitModalPopup.showPopup(null);
                                    ServiceInterfaceManager.getInstance().getMediaHmiData()
                                            .setApplicationType(MediaConstants.ApplicationType.MEDIA_HMI);
                                    SiriusxmPopupPresenterImpl.getInstance(getContext()).setDismissListener(this);
                                }
                                mMixedPresetPresenter.setHighlightedIndex(mPreviousIndex);
                                mPresetRecyclerViewAdapter.setHighlightedIndex(mPreviousIndex);
                            } else if (channelContent.getContentType() == SiriusxmConstants.ChannelType.SPORTS
                                    && !channelContent.getChannelAvailability()) {
                                playRejectionTone();
                                ServiceInterfaceManager.getInstance().getMediaHmiData()
                                        .setApplicationType(MediaConstants.ApplicationType.MEDIA_HMI);
                                tunePreset(position, true);
                            } else if (channelContent.getContentType() == SiriusxmConstants.ChannelType.LIVE
                                    && !channelContent.getChannelAvailability()) {
                                playRejectionTone();
                            } else {
                                if (mAudioManager != null) {
                                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                                }
                                mTuneRequestResponseStatus = false;
                                int status = tunePreset(position, false);
                                killTimer();
                                startTimer();
                                if (status == SiriusxmConstants.TunerResult.RESULT_SUCCESS) {
                                    mIsTunePreset = true;
                                    mMixedPresetPresenter.setLowestIndexPreset(false);
                                    mMixedPresetPresenter.setSeekProgress(false);
                                    mMixedPresetPresenter.setTouchedPresetItemPosition(position);
                                    mMixedPresetPresenter.setHighlightedIndex(position);
                                    mMixedPresetPresenter.setPresetButtonPressStatus(true);
                                    mImageViewTransparent.setVisibility(View.VISIBLE);
                                } else {
                                    TraceLog.log(Log.INFO, TAG, "tunePresetWithKey failed");
                                }
                            }
                        }
                    }
                } else {
                    mIsTunePreset = true;
                    if (mPresetList.get(position) != null) {
                        if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                            mMixedPresetPresenter.showKeySenseEntertainmentPopup();
                        } else {
                            if (mAudioManager != null) {
                                mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                            }
                            mMixedPresetPresenter.setLowestIndexPreset(false);
                            mMixedPresetPresenter.setSeekProgress(false);
                            mMixedPresetPresenter.setTouchedPresetItemPosition(position);
                            mMixedPresetPresenter.setPresetButtonPressStatus(true);
                            mMixedPresetPresenter.setHighlightedIndex(position);
                            StationIdInfo stationIdInfo = mPresetList.get(position).getId();
                            int tuneStatus = mMixedPresetPresenter.tunePreset(mPresetList.get(position)
                                    .getPresetIndex(), stationIdInfo);
                            TraceLog.log(Log.INFO, TAG, "tune status : " + tuneStatus);
                            mTuneRequestResponseStatus = false;
                            killTimer();
                            startTimer();
                        }
                    } else {
                        mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "no station in preset  : ");
                    }
                }
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "unknown call state : " + callState);
        }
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
        int presetKey = mPresetList.get(position).getPresetKey();
        int status = mMixedPresetPresenter
                .tunePresetWithKey(presetKey, presetUnavailable);
        TraceLog.log(Log.INFO, TAG, "tunePresetWithKey " + presetKey
                + " Status: " + status);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_GAME_MODAL, "tunePresetWithKey"
                + presetKey + " Status: " + status);
        TraceLog.exitLog();
        return status;
    }

    /**
     * @brief Method to play rejection tone.
     */
    private void playRejectionTone() {
        TraceLog.entryLog();
        if (mAudioManager != null) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
        }
        mMixedPresetPresenter.setHighlightedIndex(mPreviousIndex);
        mPresetRecyclerViewAdapter.setHighlightedIndex(mPreviousIndex);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current Keysense status.
     * @return int : Current Keysense status.
     */
    private int getKeySenseMuteStatus() {
        return mMixedPresetPresenter.getKeySenseMuteStatus();
    }


    /**
     * @brief Method for preset previous touch listeners of the class.
     */
    private void onPresetPrevClick() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_PRESET_PREV_CLICK);
        // Calculating scroll position while click previous button.
        int prevPresetPosition = mCustomLayoutManager.findFirstVisibleItemPosition()
                - MediaConstants.RadioPresetPositions.SCROLL_POS_FOUR;
        mMixedPresetRecyclerView.smoothScrollToPosition(prevPresetPosition);
        // For saving preset bank position while click previous button.
        presetPositionSaver(prevPresetPosition);
        TraceLog.exitLog();
    }

    /**
     * @brief Method for preset next touch listeners of the class.
     */
    private void onPresetNextClick() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_PRESET_NEXT_CLICK);
        nextClickAction(MediaUtils.getMixedPresetCount(getMarketArea(), getActivity()));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle the action to be performed on preset next click.
     * @param scrollPos : Number of items to be scrolled.
     */
    private void nextClickAction(int scrollPos) {
        // Calculating scroll position while click next button.
        int firstVisibleItem = mCustomLayoutManager.findFirstCompletelyVisibleItemPosition();
        // For saving preset bank position while click next button.
        presetPositionSaver(firstVisibleItem + scrollPos);
        TraceLog.log(Log.INFO, TAG, " findFirstCompletelyVisibleItemPosition : "
                + firstVisibleItem);
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_FIND_FIRST_VISIBLE_ITEM_POSITION,
                firstVisibleItem);
        mBankNumber = mBankNumber + MediaConstants.CONST_ONE;
        //To display first bank on clicking next button after reaching last visible bank
        if (mBankNumber > (mVisibleItemCount / scrollPos)) {
            mBankNumber = MediaConstants.CONST_ONE;
        }
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_PRESET_NEXT_BANK_NUMBER,
                mBankNumber);
        TraceLog.log(Log.INFO, TAG, RADIO_PRESET_BANK_NUMBER + mBankNumber);
        int nextPresetPosition = getPresetBank(mBankNumber);
        mCustomLayoutManager.scrollToPositionWithOffset(nextPresetPosition, MediaConstants.CONST_ZERO);
        TraceLog.log(Log.INFO, TAG, " nextPresetPosition : " + nextPresetPosition);
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_PRESET_SCROLL_ITEM_POSITION,
                nextPresetPosition);
    }

    /**
     * @brief Method to reload preset list for setting highlation on seek/direct
     *        tune etc status change.
     */
    private void reloadPresetList() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_RELOAD_PRESET_LIST, mVisibleItemCount);
        TraceLog.log(Log.INFO, TAG, "RADIO_PRESET_VISIBLE_ITEM_COUNT" + mVisibleItemCount);
        synchronized (this) {
            mInitialSize = mVisibleItemCount;
            mPresetList = (ArrayList<PresetInfo>) mMixedPresetPresenter
                    .getPresetListVisibleItems(mInitialSize);
        }
        // Update the preset items in recyclerview when we preset item changed.
        if (mPresetList != null && mPresetRecyclerViewAdapter != null) {
            mPresetRecyclerViewAdapter.updatePresetList(mPresetList);
            mPresetRecyclerViewAdapter.notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to return preset popup open status
     */
    public boolean isPresetPopupOpen() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mIsAllPresetOpen;
    }

    /**
     * @brief Event notify preset is changed.
     * @param presetStatus : Status of tune preset.
     */
    @Override
    public void onPresetChanged(int presetStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_PRESET_CHANGED_STATUS, presetStatus);
        reloadPresetList();
        highlightPresetItem();
        mMixedPresetPresenter.setPresetButtonPressStatus(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Event to notify current station.
     * @param stationInfo : Object of StationInfo class.
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.MIXD_PRESET_ONCURN_STN_CHND, "onCurrentStationChanged");
        boolean presetButtonPressStatus = mMixedPresetPresenter.getPresetButtonPressStatus();
        mLogUtility.info(DabHmiLogIds.MIXD_PRESET_ONCURN_STN_CHND_PRESET_BTN_PRESS_STATUS,
                presetButtonPressStatus);
        if (!getFastSeekProgress()
                && !getSeekProgress()
                && !presetButtonPressStatus
                && (mMixedPresetPresenter.getNextSourceType() != Constants.SourceType.SIRIUS_XM)) {
            if (stationInfo != null && !isSameStationInfo(stationInfo)) {
                setStationInfoMap(stationInfo);
                highlightPresetItem();
            } else {
                mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_ON_CURRENT_STATION_CHANGE,
                        "Station info is null or same station info updated");
            }
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "stationInfo is null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set selected preset index.
     * @param index : Current index position.
     */
    @Override
    public void setHighlightedIndex(int index) {
        TraceLog.log(Log.INFO, TAG, "setHighlightedIndex presetHighlightIndex : " + index);
        mMixedPresetPresenter.setHighlightedIndex(index);
    }

    /**
     * @brief Method to get selected preset index.
     * @return int : Index of selected preset.
     */
    @Override
    public int getHighLightedIndex() {
        return mMixedPresetPresenter.getHighLightedIndex();
    }

    /**
     * @brief Method to highlight the preset item based on index.
     */
    public void highlightPresetIndex() {
        if (mPresetRecyclerViewAdapter != null) {
            int highLightedIndex = mMixedPresetPresenter.getHighLightedIndex();
            TraceLog.log(Log.INFO, TAG, "highLightedIndex : " + highLightedIndex);
            if (highLightedIndex != Constants.INVALID_VALUE) {
                mPresetRecyclerViewAdapter.setHighlightedIndex(highLightedIndex);
            }
            mPresetRecyclerViewAdapter.notifyDataSetChanged();
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "mPresetRecyclerViewAdapter is null");
        }
    }

    /**
     * @brief Event to notify mixed preset tuning completed.
     * @param stationInfo : Object of StationInfo class.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.MIXD_PRESET_ON_TUNE_CMPLTD, "onTuneComplete");
        mMixedPresetPresenter.setSeekProgress(false);
        mTuneRequestResponseStatus = true;
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_ON_TUNE_COMPLETE,
                new Integer[]{MediaUtils.booleanToInt(mMixedPresetPresenter.getPresetButtonPressStatus()),
                        MediaUtils.booleanToInt(mMixedPresetPresenter.getHardKeyPressStatus())});
        if (mMixedPresetPresenter.getPresetButtonPressStatus() && !mMixedPresetPresenter.getHardKeyPressStatus()) {
            mMixedPresetPresenter.setPresetButtonPressStatus(false);
            mMixedPresetPresenter.setLowestIndexPreset(false);
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_HIGH_LIGHT_INDEX
                    + mMixedPresetPresenter
                    .getTouchedPresetItemPosition());
            mMixedPresetPresenter.setHighlightedIndex(mMixedPresetPresenter
                    .getTouchedPresetItemPosition());
            TraceLog.log(Log.INFO, TAG, "mIsAllPresetOpen presetHighlightIndex : " + mIsAllPresetOpen);
            if (mIsAllPresetOpen) {
                mIsAllPresetOpen = false;
            } else {
                TraceLog.log(Log.INFO, TAG, "mIsAllPresetOpen is already false");
            }
            refreshAdapter();
            highlightPresetItem();
            presetBankShifter();
        } else if (mMixedPresetPresenter.getStationSelectFromBrowse()) {
            mMixedPresetPresenter.setStationSelectFromBrowse(false);
            mMixedPresetPresenter.setLowestIndexPreset(false);
            highlightPresetItem();
            if (mMixedPresetPresenter.getHighLightedIndex()
                    != MediaConstants.INVALID_POSITION) {
                refreshAdapter();
                highlightPresetItem();
                presetBankShifter();
            }
        } else if (mMixedPresetPresenter.getLowestIndexPreset()) {
            if (!mMixedPresetPresenter.getPresetButtonPressStatus()) {
                highlightPresetItem();
            }
            mMixedPresetPresenter.setLowestIndexPreset(false);
        } else if (mMixedPresetPresenter.getEnablePresetBank()) {
            mMixedPresetPresenter.setEnablePresetBank(false);
            refreshAdapter();
            highlightPresetItem();
            presetBankShifter();
        } else {
            TraceLog.log(Log.INFO, TAG, "Invalid tune status.");
        }
        mMixedPresetPresenter.setHardKeyPressStatus(false);
        mMixedPresetPresenter.setBandChangeStatus(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of preset button pressed.
     * @param index : Highlight index of preset.
     * @param stationIdInfo : Object of StationIdInfo.
     * @param presetKey : Preset key of the selected preset.
     * @param band : Band of the selected preset.
     */
    @Override
    public void onPresetButtonPressed(int index, StationIdInfo stationIdInfo, int presetKey, int band) {
        TraceLog.entryLog();
        mMixedPresetPresenter.setHardKeyPressStatus(true);
        mLogUtility.info(SiriusxmHmiLogIds.MIXED_PRESET_FRAGMENT_HARDKEY_PRESET_DETAILS,
                "index: " + index + ",stationIdInfo: " + stationIdInfo + ",presetKey: "
                        + presetKey + ",band: " + band + "hardkeyStatus: true");
        TraceLog.log(Log.INFO, TAG, "PresetBtnPress index: " + index + ",stationIdInfo: "
                + stationIdInfo + ",presetKeys: " + presetKey + ",band: " + band + ",PresetSize: "
                + mPresetList.size());
        ChannelContent channelContent;
        // Updating the status of opening preset bank as true.
        if (isVisible()) {
            mIsAllPresetOpen = index < mPresetList.size();
            if ((index > MediaConstants.CONST_ZERO)
                    && (mPresetList.size() > MediaConstants.CONST_ZERO) && mIsAllPresetOpen) {
                channelContent = mPresetList.get(index).getChannelContent();
            } else {
                channelContent = null;
            }
            if (channelContent != null && channelContent.isMature()) {
                playValidTone();
                if (!mMixedPresetPresenter.getBlockExplicitPopupStatus()) {
                    mSiriusxmBlockExplicitModalPopup = null;
                    mSiriusxmBlockExplicitModalPopup
                            = new SiriusxmBlockExplicitModalPopup(getContext());
                    mSiriusxmBlockExplicitModalPopup.showPopup(null);
                    ServiceInterfaceManager.getInstance().getMediaHmiData()
                            .setApplicationType(MediaConstants.ApplicationType.MEDIA_HMI);
                    SiriusxmPopupPresenterImpl.getInstance(getContext()).setDismissListener(this);
                }
            } else {
                mMixedPresetPresenter.setLowestIndexPreset(false);
                mMixedPresetPresenter.setPresetButtonPressStatus(true);
                mMixedPresetPresenter.setTouchedPresetItemPosition(index);
                setUpdateForHighlight();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update highlight after preset hard key press.
     */
    private void setUpdateForHighlight() {
        TraceLog.entryLog();
        if (mMixedPresetRecyclerView != null) {
            if (!mMixedPresetPresenter.getStationSelectFromBrowse()) {
                playValidTone();
                int highLightedIndex = mMixedPresetPresenter.getHighLightedIndex();
                if (highLightedIndex != Constants.INVALID_VALUE) {
                    mPresetRecyclerViewAdapter.setHighlightedIndex(highLightedIndex);
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, TAG_MIXED_PRESET_RECYCLERVIEW);
        }
        refreshAdapter();
        highlightPresetIndex();
        presetBankShifter();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to play valid tone for button clicks.
     */
    private void playValidTone() {
        if (mAudioManager != null) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
        }
    }

    /**
     * @brief Method to reload preset list on tab switching.
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_ON_PAGE_SELECT_PRESET_BUTTON_STATUS,
                mMixedPresetPresenter.getPresetButtonPressStatus());
        TraceLog.log(Log.INFO, TAG, "PresetButtonPressStatus : "
                + mMixedPresetPresenter.getPresetButtonPressStatus());
        if (isSecondaryStationPlaying(mMixedPresetPresenter.getCurrentStationInfo())) {
            mMixedPresetPresenter.setPresetStoredStatus(false);
            mMixedPresetPresenter.setHighlightedIndex(MediaConstants.INVALID_POSITION);
            adapterRefresh();
        }
        mMixedPresetPresenter.setHardKeyPressStatus(false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method which triggered while now playing page unselected.
     */
    public void onPageUnSelected() {
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to highlight the lower index of multiple same frequencies.
     */
    public void highlightPresetItem() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_HIGHLIGHT_PRESET_ITEM);
        if (mMixedPresetPresenter != null && mPresetRecyclerViewAdapter != null) {
            boolean touchStatus = mMixedPresetPresenter.getLowestIndexPreset();
            StationInfo stationInfo = mMixedPresetPresenter.getRadioStationInfo();
            if (mMixedPresetPresenter.getCurrentSourceState().getSourceType()
                    == Constants.SourceType.SIRIUS_XM) {
                presetHighlightOperationSirius(mMixedPresetPresenter.getCurrentSxmChannel(),
                        touchStatus);
            } else if (stationInfo != null && mMixedPresetPresenter
                    .getNextSourceType() != Constants.SourceType.SIRIUS_XM) {
                presetHighlightOperation(stationInfo);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo");
                mPresetRecyclerViewAdapter.setHighlightedIndex(mSelectedIndex);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mMixedPresetPresenter & mPresetRecyclerViewAdapter ");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Highlight the index of passed station index based on band mode AM or FM type.
     * @param stationInfo : Station info.
     */
    private void presetHighlightOperation(StationInfo stationInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_PRESET_HIGHLIGHT_OPERATION, stationInfo.isServiceLink());
        TraceLog.log(Log.INFO, TAG, "stationInfo.isServiceLink: " + stationInfo.isServiceLink());
        if (mPresetList != null && !stationInfo.isServiceLink()) {
            PresetInfo presetInfo = getPresetInfo(stationInfo);
            int highLightedIndex = mMixedPresetPresenter.getHighLightedIndex();
            if (presetInfo != null) {
                int currentStationIndex = mPresetList.indexOf(presetInfo);
                mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_CURRENT_STATION_FREQ,
                        new Integer[]{currentStationIndex, highLightedIndex});

                //Sonarqube fix
                setCurrentHighlightIndex(stationInfo, presetInfo, highLightedIndex, currentStationIndex);

            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "presetHighlightOperation presetInfo NULL");
                if (highLightedIndex != MediaConstants.INVALID_POSITION
                        && highLightedIndex < mPresetList.size()) {
                    mMixedPresetPresenter.setHighlightedIndex(MediaConstants.INVALID_POSITION);
                }
                mPresetRecyclerViewAdapter.setHighlightedIndex(MediaConstants.INVALID_POSITION);
                mPreviousIndex = MediaConstants.INVALID_POSITION;
            }
            mMixedPresetPresenter.setLowestIndexPreset(false);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "presetHighlightOperation mPresetList NULL");
        }
        mPresetRecyclerViewAdapter.notifyDataSetChanged();
        TraceLog.exitLog();
    }

    /**
     * @brief Method get preset info.
     * @param stationInfo   : Instance of StationInfo.
     * @return PresetInfo   : Returns instance of PresetInfo.
     */
    private PresetInfo getPresetInfo(StationInfo stationInfo) {
        PresetInfo presetInfo = null;
        if (stationInfo.getBandMode() == RadioConstants.Band.BAND_AM
                && stationInfo.getBandMode() == mMixedPresetPresenter.getCurrentSourceState()
                .getSourceType()) {
            presetInfo = mPresetList.stream()
                    .filter(item -> stationInfo.getFrequency() == item.getFrequency())
                    .findFirst().orElse(null);
        } else if (stationInfo.getBandMode() == RadioConstants.Band.BAND_FM && stationInfo.getId() != null
                && stationInfo.getBandMode() == mMixedPresetPresenter.getCurrentSourceState()
                .getSourceType()) {
            TraceLog.log(Log.INFO, TAG, "BAND FM");
            presetInfo = mPresetList.stream().filter(item -> item.getId() != null
                    && stationInfo.getId().getPhysicalid() == item.getId().getPhysicalid())
                    .findFirst().orElse(null);
            if (presetInfo == null) {
                TraceLog.log(Log.INFO, TAG, "BAND FM Physicalid not same");
                presetInfo = mPresetList.stream()
                        .filter(item -> stationInfo.getFrequency() == item.getFrequency())
                        .findFirst().orElse(null);
            }
        } else if (stationInfo.getBandMode() == RadioConstants.Band.BAND_DAB && stationInfo.getId() != null
                && stationInfo.getBandMode() == mMixedPresetPresenter.getCurrentSourceState()
                .getSourceType()) {
            presetInfo = mPresetList.stream().filter(item -> item.getId() != null
                    && stationInfo.getId().getPhysicalid() == item.getId().getPhysicalid()
                    && stationInfo.getId().getLogicalid() == item.getId().getLogicalid())
                    .findFirst().orElse(null);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Not radio band");
        }
        return presetInfo;
    }

    /**
     * @brief Method to set new highlighted index.
     * @param stationInfo              : Instance of StationInfo.
     * @param presetInfo               : Instance of PresetInfo.
     * @param highLightedIndex         : Highlighted index.
     * @param currentStationIndexVal   : Current station index.
     */
    private void setCurrentHighlightIndex(StationInfo stationInfo, PresetInfo presetInfo,
                                          int highLightedIndex, int currentStationIndexVal) {
        int currentStationIndex = currentStationIndexVal;
        if (highLightedIndex != MediaConstants.INVALID_POSITION) {
            if (highLightedIndex < mPresetList.size()) {
                currentStationIndex = getCurrentStationIndex(stationInfo, presetInfo, highLightedIndex,
                        currentStationIndex);
            } else {
                if (mMixedPresetPresenter.getHardKeyPressStatus()) {
                    currentStationIndex = highLightedIndex;
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "PresetHighlightIndex INVALID : "
                    + highLightedIndex + " CIDX: " + currentStationIndex);
            mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_CURRENT_HIGHLATION_INVALID,
                    currentStationIndex);
        }
        mPresetRecyclerViewAdapter.setHighlightedIndex(currentStationIndex);
        mMixedPresetPresenter.setHighlightedIndex(currentStationIndex);
        mPreviousIndex = currentStationIndex;
        TraceLog.log(Log.INFO, TAG, "PresetHighlightIndex: " + currentStationIndex);
        mLogUtility.info(SiriusxmHmiLogIds.MIXED_PRESET_PRESETHIGHLIGHTOP_SETINDEX,
                currentStationIndex);
    }

    /**
     * @brief Method to get current station index.
     * @param stationInfo              : Instance of StationInfo.
     * @param presetInfo               : Instance of PresetInfo.
     * @param highLightedIndex         : Highlighted index.
     * @param currentStationIndexVal   : Current station index.
     * @return Int                     : Returns current station index.
     */
    private int getCurrentStationIndex(StationInfo stationInfo, PresetInfo presetInfo,
                                       int highLightedIndex, int currentStationIndexVal) {
        int currentStationIndex = currentStationIndexVal;
        PresetInfo highlightedPreset = mPresetList.get(highLightedIndex);
        if (stationInfo.getBandMode() == RadioConstants.Band.BAND_AM
                && stationInfo.getBandMode() == mMixedPresetPresenter.getCurrentSourceState()
                .getSourceType() && presetInfo.getFrequency() == highlightedPreset.getFrequency()) {
            currentStationIndex = highLightedIndex;
            TraceLog.log(Log.INFO, TAG, "highlightedPreset BAND_AM");

        } else if (stationInfo.getBandMode() == RadioConstants.Band.BAND_FM
                && stationInfo.getBandMode() == mMixedPresetPresenter.getCurrentSourceState()
                .getSourceType() && highlightedPreset.getId() != null && presetInfo.getId() != null
                && (presetInfo.getId().getPhysicalid() == highlightedPreset.getId().getPhysicalid())
                && presetInfo.getFrequency() == highlightedPreset.getFrequency()) {
            currentStationIndex = highLightedIndex;
            TraceLog.log(Log.INFO, TAG, "highlightedPreset BAND_FM");

        } else if (stationInfo.getBandMode() == RadioConstants.Band.BAND_DAB
                && stationInfo.getBandMode() == mMixedPresetPresenter.getCurrentSourceState()
                .getSourceType() && highlightedPreset.getId() != null
                && presetInfo.getId().getPhysicalid() == highlightedPreset.getId().getPhysicalid()
                && presetInfo.getId().getLogicalid() == highlightedPreset.getId().getLogicalid()) {
            currentStationIndex = highLightedIndex;
            TraceLog.log(Log.INFO, TAG, "highlightedPreset BAND_DAB");

        } else {
            TraceLog.log(Log.INFO, TAG, "Same");
        }
        return currentStationIndex;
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
        mLogUtility.info(DabHmiLogIds.MIXED_PRESET_FRAGMENT_SECONDARY_STATION, isSecondaryStation);
        TraceLog.exitLog();
        return isSecondaryStation;
    }

    /**
     * @brief Highlight the index of passed station index based on siriusxm channel.
     * @param channelNumber : Current channel number.
     * @param touchStatus : Boolean status of lowest index Preset.
     */
    private void presetHighlightOperationSirius(long channelNumber, boolean touchStatus) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "presetHighlightOperationSirius: channel no: "
                + channelNumber + " touchStatus: " + touchStatus);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PRESET_TOUCH_STATUS, "touchStatus : "
                + touchStatus);
        if (mPresetRecyclerViewAdapter != null) {
            if (mPresetList != null && touchStatus) {
                int currentStationIndex = MediaConstants.DEFAULT_INT_VALUE_INVALID;
                for (int index = MediaConstants.INDEX_ZERO; index < mPresetList.size(); index++) {
                    ChannelContent channelContent = mPresetList.get(index).getChannelContent();
                    if (channelContent != null && channelContent.getChannelNum() == channelNumber) {
                        currentStationIndex = index;
                        break;
                    }
                }
                mLogUtility.info(SiriusxmHmiLogIds.MIXED_PRESET_HIGHLIT_OPERSIRIUS, "setindex:"
                        + currentStationIndex + ",chNum: " + channelNumber);
                mPresetRecyclerViewAdapter.setHighlightedIndex(currentStationIndex);
                mMixedPresetPresenter.setHighlightedIndex(currentStationIndex);
                mPreviousIndex = currentStationIndex;
            } else {
                mPresetRecyclerViewAdapter.setHighlightedIndex(
                        mMixedPresetPresenter.getHighLightedIndex());
                mPreviousIndex = mMixedPresetPresenter.getHighLightedIndex();
            }
            mMixedPresetPresenter.setLowestIndexPreset(false);
            mPresetRecyclerViewAdapter.notifyDataSetChanged();
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Preset Adapter is null");
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to find preset bank according to the mixed preset item index.
     * @param  presetIndex : Index of the highlighted preset item.
     * @return int : Mixed preset bank position.
     */
    private int presetBankFinder(int presetIndex) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, RADIO_PRESET_BANK_NUMBER + mBankNumber);
        // For finding the mixed preset page from the index of highlighted preset item by checking
        // in each page range.
        TraceLog.log(Log.INFO, TAG, "presetBankFinder: index " + presetIndex + " visible count"
                + mVisibleItemCount);
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_BANK_FINDER_INDEX_ITEM_COUNT,
                new Integer[]{presetIndex, mVisibleItemCount, mBankNumber});
        int bankPosition = MediaConstants.CONST_ZERO;
        if (presetIndex >= MediaConstants.INDEX_ZERO
                && presetIndex < mBankSize) {
            bankPosition = MediaConstants.CONST_ZERO;
            mBankNumber = MediaConstants.CONST_ONE;
        } else if (presetIndex >= mBankSize
                && presetIndex < (mBankSize * MediaConstants.DIGIT_TWO)) {
            bankPosition = mBankSize;
            mBankNumber = MediaConstants.CONST_TWO;
        } else if (presetIndex >= (mBankSize * MediaConstants.DIGIT_TWO)
                && presetIndex < (mBankSize * MediaConstants.DIGIT_THREE)) {
            bankPosition = mBankSize * MediaConstants.DIGIT_TWO;
            mBankNumber = MediaConstants.CONST_THREE;
        } else if (presetIndex >= (mBankSize * MediaConstants.DIGIT_THREE)
                && presetIndex < (mBankSize * MediaConstants.DIGIT_FOUR)) {
            bankPosition = mBankSize * MediaConstants.DIGIT_THREE;
            mBankNumber = MediaConstants.CONST_FOUR;
        } else if (presetIndex >= (mBankSize * MediaConstants.DIGIT_FOUR)
                && presetIndex < (mBankSize * MediaConstants.DIGIT_FIVE)) {
            bankPosition = mBankSize * MediaConstants.DIGIT_FOUR;
            mBankNumber = MediaConstants.CONST_FIVE;
        } else if (presetIndex >= (mBankSize * MediaConstants.DIGIT_FIVE)
                && presetIndex < (mBankSize * MediaConstants.DIGIT_SIX)) {
            bankPosition = mBankSize * MediaConstants.DIGIT_FIVE;
            mBankNumber = MediaConstants.CONST_SIX;
        } else {
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_OUT_RANGE);
        }
        TraceLog.exitLog();

        return bankPosition;
    }

    /**
     * @brief Method to move the preset bank according to the index of highlighted item
     *        or to previously stored preset bank position if no highlighted item available.
     */
    private void presetBankShifter() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_PRESET_BANK_SHIFTER);
        if (mMixedPresetRecyclerView != null && mMixedPresetPresenter != null) {
            if (getHighLightedIndex() != Constants.INVALID_VALUE) {
                // Scroll to currently highlighted mixed preset bank.
                updateScrollPosition(presetBankFinder(getHighLightedIndex()));
            } else {
                int band;
                int position = MediaConstants.CONST_ZERO;
                if (mMixedPresetPresenter.getCurrentSourceState().getSourceType()
                        == Constants.SourceType.SIRIUS_XM) {
                    band = Constants.SourceType.SIRIUS_XM;
                } else {
                    band = mMixedPresetPresenter.getCurrentWaveBandType();
                }

                if (mMixedPresetPresenter.getPresetBankPosition(band) != MediaConstants.DEFAULT_INT_VALUE_INVALID
                        && mCustomLayoutManager != null) {
                    // Scroll to preset bank if no item is selected.
                    if (band == Constants.SourceType.RADIO_FM || band == Constants.SourceType.RADIO_AM
                            || band == Constants.SourceType.SIRIUS_XM || band == Constants.SourceType.DAB) {
                        position = mMixedPresetPresenter.getPresetBankPosition(band);
                        updateScrollPosition(presetBankFinder(position));
                    } else {
                        mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                                "Invalid Band");
                    }
                    if (position == MediaConstants.CONST_ZERO) {
                        updateScrollPosition(position);
                    }
                } else {
                    updateScrollPosition(MediaConstants.CONST_ZERO);
                }
            }
            mMixedPresetPresenter.setPresetButtonPressStatus(false);
        } else {
            mLogUtility.info(MediaHmiLogIds.RADIO_HMI_MIXEDPRESET_OBJECT_REFEREANCE_NOT_NULL,
                    "mMixedPresetRecyclerView and mMixedPresetPresenter are null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method used for getting the market Type.
     * @return int: Returns the type of market.
     */
    public int getMarketArea() {
        TraceLog.entryLog();
        int marketArea = mMixedPresetPresenter.getMarketArea();
        TraceLog.exitLog();
        return marketArea;
    }

    /**
     * @brief Method to save current preset position.
     * @param presetPosition : Preset position index.
     */
    private void presetPositionSaver(int presetPosition) {
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_PRESET_POSITION_SAVER, presetPosition);
        if (mMixedPresetPresenter.getCurrentSourceState().getSourceType()
                == Constants.SourceType.SIRIUS_XM) {
            mMixedPresetPresenter.setPresetBankPosition(presetPosition, Constants.SourceType.SIRIUS_XM);
        } else if (mMixedPresetPresenter.getCurrentWaveBandType() == RadioConstants.Band.BAND_FM) {
            mMixedPresetPresenter.setPresetBankPosition(presetPosition, RadioConstants.Band.BAND_FM);
        } else if (mMixedPresetPresenter.getCurrentWaveBandType() == RadioConstants.Band.BAND_AM) {
            mMixedPresetPresenter.setPresetBankPosition(presetPosition, RadioConstants.Band.BAND_AM);
        } else if (mMixedPresetPresenter.getCurrentWaveBandType() == RadioConstants.Band.BAND_DAB) {
            mMixedPresetPresenter.setPresetBankPosition(presetPosition, RadioConstants.Band.BAND_DAB);
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "wave band type invalid");
        }
    }

    /**
     * @brief This callback is notified when seek is completed or cancelled.
     * @param result      : seek status success or cancelled.
     * @param stationInfo : object of StationInfo
     */
    @Override
    public void onSeekComplete(int result, StationInfo stationInfo) {
        TraceLog.entryLog();
        if (stationInfo != null) {
            mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_SEEK_COMPLETE_RESULT, result);
            if (result == RadioConstants.SeekResult.SEEK_RESULT_STOP
                    || result == RadioConstants.SeekResult.SEEK_RESULT_SUCCESS) {
                mMixedPresetPresenter.setSeekProgress(false);
                highlightPresetItem();
                mMixedPresetPresenter.setPresetButtonPressStatus(false);
            } else if (result == RadioConstants.SeekResult.SEEK_RESULT_CANCEL) {
                boolean presetButtonPressStatus = mMixedPresetPresenter.getPresetButtonPressStatus();
                mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_SEEK_RESULT_CANCEL, result);
                mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_SEEK_COMPLETE_PRESET_BTN_PRESS_STATUS,
                        presetButtonPressStatus);
                TraceLog.log(Log.INFO, TAG, "SEEK_RESULT_CANCEL");
                if (presetButtonPressStatus && mItemClickPosition != Constants.INVALID_VALUE) {
                    if (!mIsItemLongPressed) {
                        itemShortPress(mItemClickPosition);
                    } else {
                        mLogUtility.info(MediaHmiLogIds
                                .MIXED_PRESET_FRAGMENT_SEEK_COMPLETE_ITEM_LONG_PRESSED, mIsItemLongPressed);
                    }
                } else {
                    mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "SEEK_RESULT_CANCEL PresetButtonPressStatus: "
                            + presetButtonPressStatus);
                }
            } else {
                mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_INVALID_SEEK_RESULT);
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "StationInfo NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method for Parcelable.
     *        Implementation not needed.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Callback method for Parcelable.
     *        Implementation not needed.
     */

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        // Do not add logic.
    }

    /**
     * @param view : View component of ImageView.
     * @brief onclick method for opening RadioPopupPresetDialog.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_ALL_PRESET_BUTTON_CLICK, view.getId());
        view.setSoundEffectsEnabled(MediaConstants.CONST_TRUE);
        mMixedPresetPresenter.setHardKeyPressStatus(false);
        if (getFragmentManager() != null) {
            TraceLog.log(Log.INFO, TAG, "onClick disable sound true");
            if (mMixedPresetPresenter.getSeekProgress()) {
                mMixedPresetPresenter.cancelSeek();
            } else if (mMixedPresetPresenter.getFastSeekProgress()) {
                mMixedPresetPresenter.cancelTuneScan();
            } else {
                mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                        "MixedPresetPresenter  is invalid");
            }
            mIsAllPresetOpen = true;
            ExternalInputKeyServiceManager.getInstance().unRegisterSiriusXmSeekKeys();
            if (mScreenDensitySeven || mScreenDensityTptf || mScreenDensityTpoP) {
                mRadioPopupPresetPlayingFragment = RadioPopupPresetPlayingFragment
                        .initRadioPopupPresetPlayingFragment(getFragmentManager(),
                                MixedPresetFragment.this);
            } else {
                mRadioPopupPresetPagerPlayingFragment = RadioPopupPresetPagerPlayingFragment
                        .initRadioPopupPresetPagerPlayingFragment(getFragmentManager(),
                                MixedPresetFragment.this);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This callback is notified when the fast seek is cancelled or completed.
     * @param result      : Status of the fast seek.
     * @param stationInfo : Object of StationInfo.
     */
    @Override
    public void onTuneScanComplete(int result, StationInfo stationInfo) {
        TraceLog.entryLog();
        if (stationInfo != null) {
            mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_TUNE_SCAN_COMPLETE_RESULT, result);
            mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_LONG_PRESS_EVENT_STORE_PRESET,
                    "preset status : " + mMixedPresetPresenter.getPresetButtonPressStatus()
                            + "mItemClickPosition : " + mItemClickPosition);
            TraceLog.log(Log.INFO, TAG, "Preset Status : "
                    + mMixedPresetPresenter.getPresetButtonPressStatus()
                    + "mItemClickPosition : " + mItemClickPosition);
            if (result == RadioConstants.SeekResult.SEEK_RESULT_STOP) {
                highlightPresetItem();
                mMixedPresetPresenter.setPresetButtonPressStatus(false);
            } else if (result == RadioConstants.SeekResult.SEEK_RESULT_CANCEL) {
                TraceLog.log(Log.INFO, TAG, "SEEK_RESULT_CANCEL");
                // Method to tune preset item in preset list while press item during the fast seek
                if (mMixedPresetPresenter.getPresetButtonPressStatus()
                        && mItemClickPosition != Constants.INVALID_VALUE) {
                    itemShortPress(mItemClickPosition);
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Seek result not identified");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "StationInfo NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        super.onTuneKnobBrowseEnter();
        TraceLog.entryLog();
        // Checking whether the RadioPopupPresetPlayingFragment fragment instance is there or not.
        if (mRadioPopupPresetPlayingFragment != null) {
            // Checking whether the current fragment is visible or not.
            if (mMixedPresetPresenter.getCurrentFragment()
                    == MediaConstants.FragmentsTag.PRESET_POPUP_DIALOG_FRAGMENT && mIsAllPresetOpen) {
                // Event of browse enter key press.
                TraceLog.log(Log.INFO, TAG, "Tune knob browse enter action in radio preset");
                mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_TUNE_BROWSE_ENTER_ACTION);
                mRadioPopupPresetPlayingFragment.onTuneKnobBrowseEnterPressed();
            } else {
                // Event of browse enter key press.
                TraceLog.log(Log.INFO, TAG, "Tune knob browse enter action not required:"
                        + mMixedPresetPresenter.getCurrentFragment());
                mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_TUNE_ENTER_ACTION_NOT_REQ);
            }

        } else if (mRadioPopupPresetPagerPlayingFragment != null) {
            if (mMixedPresetPresenter.getCurrentFragment()
                    == MediaConstants.FragmentsTag.PRESET_POPUP_PAGER_DIALOG_FRAGMENT && mIsAllPresetOpen) {
                mRadioPopupPresetPagerPlayingFragment.onTuneKnobBrowseEnterPressed();
            } else {
                // Event of browse enter key press.
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Tune knob browse enter action not required:"
                        + mMixedPresetPresenter.getCurrentFragment());
            }
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "RadioPopupPresetPagerPlayingFragment  is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.entryLog();
        // Checking whether the RadioPopupPresetPlayingFragment fragment instance is there or not.
        if (mRadioPopupPresetPlayingFragment != null) {
            // Checking whether the current fragment is visible or not.
            if (mMixedPresetPresenter.getCurrentFragment()
                    == MediaConstants.FragmentsTag.PRESET_POPUP_DIALOG_FRAGMENT && mIsAllPresetOpen) {
                mRadioPopupPresetPlayingFragment.onTuneKnobScrolledRightSide(stepSize);
                // Event of scroll right.
                TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action in radio preset");
                mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION);
            } else {
                // Event of scroll right.
                TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action not required:"
                        + mMixedPresetPresenter.getCurrentFragment());
                mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION_NOT_REQ);
            }
        } else if (mRadioPopupPresetPagerPlayingFragment != null) {
            if (mMixedPresetPresenter.getCurrentFragment()
                    == MediaConstants.FragmentsTag.PRESET_POPUP_PAGER_DIALOG_FRAGMENT && mIsAllPresetOpen) {
                mRadioPopupPresetPagerPlayingFragment.onTuneKnobScrolledRightSide(stepSize);
            } else {
                // Event of scroll right.
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Tune knob scroll right action not required:"
                        + mMixedPresetPresenter.getCurrentFragment());

            }
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "RadioPopupPresetPagerPlayingFragment  is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        TraceLog.entryLog();
        // Checking whether the RadioPopupPresetPlayingFragment fragment instance is there or not.
        if (mRadioPopupPresetPlayingFragment != null) {
            // Checking whether the current fragment is visible or not.
            if (mMixedPresetPresenter.getCurrentFragment()
                    == MediaConstants.FragmentsTag.PRESET_POPUP_DIALOG_FRAGMENT && mIsAllPresetOpen) {
                mRadioPopupPresetPlayingFragment.onTuneKnobScrolledLeftSide(stepSize);
                // Event of scroll right.
                TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action in radio preset");
                mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_TUNE_SCROLL_LEFT_ACTION);
            } else {
                // Event of scroll right.
                TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action not required:"
                        + mMixedPresetPresenter.getCurrentFragment());
                mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_TUNE_SCROLL_LEFT_ACTION_NOT_REQ);
            }
        } else if (mRadioPopupPresetPagerPlayingFragment != null) {
            if (mMixedPresetPresenter.getCurrentFragment()
                    == MediaConstants.FragmentsTag.PRESET_POPUP_PAGER_DIALOG_FRAGMENT && mIsAllPresetOpen) {
                mRadioPopupPresetPagerPlayingFragment.onTuneKnobScrolledLeftSide(stepSize);
            } else {
                // Event of scroll left.
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Tune knob left scroll action not required:"
                        + mMixedPresetPresenter.getCurrentFragment());
            }
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "mRadioPopupPresetPagerPlayingFragment  is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to refresh the adapter
     */
    public void adapterRefresh() {
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_ADAPTER_REFRESH);
        if (mPresetRecyclerViewAdapter != null) {
            mPresetRecyclerViewAdapter.setHighlightedIndex(mMixedPresetPresenter
                    .getHighLightedIndex());
            mPresetRecyclerViewAdapter.notifyDataSetChanged();
        }
    }

    /**
     * @brief Method to notify Radio wave band change status
     * @param sourceStateInfo : object of SourceStateInfo
     */
    @Override
    public void onWaveBandChanged(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "getBandChangeStatus : "
                + mMixedPresetPresenter.getBandChangeStatus());
        TraceLog.log(Log.INFO, TAG, "getPresetButtonPressStatus : "
                + mMixedPresetPresenter.getPresetButtonPressStatus());
        mIsTunePreset = true;
        // This block wil execute when band change through the favorite bar band selection.
        mTuneRequestResponseStatus = true;
        if (sourceStateInfo != null
                && mMixedPresetPresenter.getBandChangeStatus()
                && !mMixedPresetPresenter.getPresetButtonPressStatus()) {
            mMixedPresetPresenter.setBandChangeStatus(true);
            mMixedPresetPresenter.setLowestIndexPreset(true);
            mMixedPresetRecyclerView.setAdapter(mPresetRecyclerViewAdapter);
            mLogUtility.info(DabHmiLogIds.MIXD_PRESET_ON_WAVE_BAND_CHND,
                    "not set preset button pressed");
            refreshAdapter();
            highlightPresetItem();
            presetBankShifter();
        } else if (sourceStateInfo != null
                && mMixedPresetPresenter.getBandChangeStatus()
                && mMixedPresetPresenter.getPresetButtonPressStatus()) {
            mLogUtility.info(DabHmiLogIds.MIXD_PRESET_ON_WAVE_BAND_CHND,
                    "set preset button pressed");
            refreshAdapter();
            presetBankShifter();
            mMixedPresetPresenter.setBandChangeStatus(true);
            mMixedPresetPresenter.setLowestIndexPreset(false);
            mPresetRecyclerViewAdapter.notifyDataSetChanged();
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "sourceStateInfo is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called if an item is selected from vehicle favorite modal.
     * @param item : selected item.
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
        if (channelContent != null) {
            presetContent.getChannelContent().setContentType(channelContent.getContentType());
            presetContent.getChannelContent().setIsMature(channelContent.isMature());
            mMixedPresetPresenter.getSportsAlerts();
            String keys = "";
            if (item == SiriusxmConstants.VehicleFavType.CHANNEL) {
                channelContent.setSelectedCategory(SiriusxmConstants.VehicleFavType.CHANNEL);
                presetContent.getChannelContent().setChannelAvailability(channelContent.getChannelAvailability());
            } else if (item == SiriusxmConstants.VehicleFavType.HOME_TEAM) {
                presetContent.getChannelContent().setChannelAvailability(channelContent.getChannelAvailability());
                presetContent.getChannelContent().setChannelNum(channelContent.getChannelNum());
                presetContent.getChannelContent().setWSID(channelContent.getWSID());
                presetContent.getChannelContent().setChannelName(channelContent.getHomeTeamAbvn());
                presetContent.getChannelContent().setChannelLogo(channelContent.getHomeTeamLogo());
                presetContent.getChannelContent().setHomeTeamId(channelContent.getHomeTeamId());
                presetContent.getChannelContent().setHomeTeamLeague(channelContent.getHomeTeamLeague());
                presetContent.getChannelContent().setHomeTeamKey(channelContent.getHomeTeamKey());
                keys = "HomeTeam Key : " + channelContent.getHomeTeamKey();
                channelContent.setSelectedCategory(SiriusxmConstants.VehicleFavType.HOME_TEAM);
            } else if (item == SiriusxmConstants.VehicleFavType.AWAY_TEAM) {
                presetContent.getChannelContent().setChannelNum(channelContent.getChannelNum());
                presetContent.getChannelContent().setWSID(channelContent.getWSID());
                presetContent.getChannelContent().setChannelName(channelContent.getAwayTeamAbvn());
                presetContent.getChannelContent().setChannelLogo(channelContent.getAwayTeamLogo());
                presetContent.getChannelContent().setHomeTeamId(channelContent.getAwayTeamId());
                presetContent.getChannelContent().setHomeTeamLeague(channelContent.getAwayTeamLeague());
                presetContent.getChannelContent().setHomeTeamKey(channelContent.getAwayTeamKey());
                channelContent.setSelectedCategory(SiriusxmConstants.VehicleFavType.AWAY_TEAM);
                keys = "AwayTeam key : " + channelContent.getAwayTeamKey();
            } else {
                mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                        "item is invalid");
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_PRESET_CONTENT, keys);
            presetContent.setSourceType(SiriusxmConstants.PRESET_SOURCE_SIRIUS);
            int storeStatus;
            storeStatus = mMixedPresetPresenter.storeMixedPreset(mLongPressItemIndex, presetContent);
            TraceLog.log(Log.INFO, TAG, " onItemSelected storeStatus: " + storeStatus);
            if (storeStatus == SiriusxmConstants.ApiResult.RESULT_SUCCESS) {
                mMixedPresetPresenter.setLowestIndexPreset(false);
                mMixedPresetPresenter.setHighlightedIndex(mLongPressItemIndex - MediaConstants.CONST_ONE);
                mMixedPresetPresenter.setTouchedPresetItemPosition(mLongPressItemIndex - MediaConstants.CONST_ONE);
                mMixedPresetPresenter.setPresetButtonPressStatus(true);
            }
        }
    }

    /*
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
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_ONROOT_VIEW_UPDATE);
        if (mPresetRecyclerViewAdapter != null) {
            mPresetRecyclerViewAdapter.notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set previous index position.
     * @param previousIndex : Index of the previoushighligh
     */
    public void setPreviousHighlightPosition(int previousIndex) {
        mPreviousIndex = previousIndex;
    }

    /**
     * @brief Android life cycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        if (mScreenDensityTpoP) {
            mMixedPresetRecyclerView.getViewTreeObserver()
                    .removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
        }
        clearStationInfoMap();
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        if (mMixedPresetRecyclerView != null) {
            mMixedPresetRecyclerView.setAdapter(null);
            if (mScrollListener != null) {
                mMixedPresetRecyclerView.removeOnScrollListener(mScrollListener);
            }
        }
        killTimer();
        mContext = null;
        mInflatedView = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        TraceLog.exitLog();
    }

    /**
     * @brief Method invoked during fragment onDetach
     */
    @Override
    public void onDetach() {
        TraceLog.entryLog();
        super.onDetach();
        ThemeChange.getInstance().removeRootUpdater(this);
        sVisibleItemCountChangeListener = null;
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
     * @brief Method to adjust visibilty of scroll container
     */
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        if ((mScreenDensityTpoP)) {
            if (isAdded()) {
                if (mLayoutManager.findLastVisibleItemPosition()
                        - mLayoutManager.findFirstVisibleItemPosition()
                        == mMixedPresetRecyclerView.getAdapter().getItemCount() - 1) {
                    mMixedPresetRecyclerView.smoothScrollToPosition(position);
                } else {
                    mMixedPresetRecyclerView.scrollToPosition(position);
                }
                TraceLog.log(Log.INFO, TAG, "onScrollDone : scrollValue=" + position);
            } else {
                TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called to get channel availability.
     * @param  channelNumber : Channel number for checking availability.
     * @return Boolean : Channel available or not.
     */
    public boolean getChannelAvailabilability(long channelNumber) {
        return mMixedPresetPresenter.getChannelAvailabilability(channelNumber);
    }

    /**
     * @brief This callback is notified when preset account information is updated.
     * @param index : Updated Preset number.
     */
    @Override
    public void onPresetAccountChanged(int index) {
        TraceLog.entryLog();
        mMixedPresetPresenter.setPresetButtonPressStatus(false);
        reloadPresetList();
        highlightPresetItem();
        TraceLog.exitLog();
    }

    /**
     * @brief onclick method for tune preset item.
     * @param view :  Object of View.
     */
    @Override
    public void onItemClick(View view, int position) {
        TraceLog.entryLog();
        mMixedPresetPresenter.setPresetButtonPressStatus(true);
        mIsItemLongPressed = MediaConstants.CONST_FALSE;
        mItemClickPosition = position;
        if (mMixedPresetPresenter.getSeekProgress()) {
            if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                mMixedPresetPresenter.showKeySenseEntertainmentPopup();
            } else {
                mMixedPresetPresenter.cancelSeek();
            }
        } else if (mMixedPresetPresenter.getFastSeekProgress()) {
            if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                mMixedPresetPresenter.showKeySenseEntertainmentPopup();
            } else {
                mMixedPresetPresenter.cancelTuneScan();
            }
        } else {
            itemShortPress(position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief onclick method for store preset item.
     * @param view :  Object of View.
     */
    @Override
    public void onItemLongClick(View view, int position) {
        TraceLog.entryLog();
        mMixedPresetPresenter.setPresetButtonPressStatus(true);
        mIsItemLongPressed = MediaConstants.CONST_TRUE;
        mItemClickPosition = position;
        if (mMixedPresetPresenter.getSeekProgress()) {
            mMixedPresetPresenter.stopSeek();
        } else if (mMixedPresetPresenter.getFastSeekProgress()) {
            mMixedPresetPresenter.stopTuneScan();
        } else {
            itemLongPress(position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to notify preset list.
     * @param functionType : Selected functional operation type.
     * @param isBlockExplicitCalled : Is from block explicit event or not.
     */
    @Override
    public void onNotifySiriusxmPresetList(int functionType, boolean isBlockExplicitCalled) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onNotifySiriusxmPresetList function type :"
                + functionType + " isBlockExplicitCalled: " + isBlockExplicitCalled);
        // CACDF-53642 source checking added.
        if (functionType == SiriusXmConstants.SiriusxmPresetFunctionType.REFRESH_ADAPTER
                && (mMixedPresetPresenter.getCurrentSourceState().getSourceType() == Constants.SourceType.SIRIUS_XM
                || isBlockExplicitCalled)) {
            mTuneRequestResponseStatus = true;
            setRefreshAdapterView();

            refreshAdapter();
            TraceLog.log(Log.INFO, TAG, "getPresetButtonPressStatus: "
                    + mMixedPresetPresenter.getPresetButtonPressStatus() + ", mIsHardKeyPressed: "
                    + mMixedPresetPresenter.getHardKeyPressStatus());
            if (mMixedPresetPresenter.getPresetButtonPressStatus()
                    || mMixedPresetPresenter.getHardKeyPressStatus()) {
                highlightPresetIndex();
            } else {
                highlightPresetItem();
            }
            presetBankShifter();
        } else if (functionType == SiriusXmConstants.SiriusxmPresetFunctionType.RELOAD_PRESET_LIST) {
            mTuneRequestResponseStatus = true;
            mPresetList.clear();
            mPresetInfoArrayList = mMixedPresetPresenter.getPresetListVisibleItems(mMixedPresetPresenter
                    .getVisibleItemCount(mContext));
            mPresetList.addAll(mPresetInfoArrayList);
            if (mPresetRecyclerViewAdapter != null) {
                mPresetRecyclerViewAdapter.updatePresetList((ArrayList<PresetInfo>) mPresetInfoArrayList);
            }
            adapterRefresh();
            if (mRadioPopupPresetPlayingFragment != null) {
                mRadioPopupPresetPlayingFragment.refreshPresetAdapter();
            }
            if (isBlockExplicitCalled && getHighLightedIndex() == MediaConstants.INVALID_POSITION) {
                highlightPresetItem();
            }
        } else if (functionType == SiriusXmConstants.SiriusxmPresetFunctionType.HIGHLIGHT_STATION) {
            mPresetInfoArrayList = mMixedPresetPresenter.getPresetListVisibleItems(mMixedPresetPresenter
                    .getVisibleItemCount(mContext));
            adapterRefresh();
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "functionType is invalid");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set refresh adapter view.
     */
    private void setRefreshAdapterView() {
        if (mPresetList != null) {
            TraceLog.log(Log.INFO, TAG, "REFRESH_ADAPTER mPresetList Size : " + mPresetList.size());
            if (mMixedPresetRecyclerView != null && mPresetRecyclerViewAdapter != null) {
                if (!mMixedPresetPresenter.getStationSelectFromBrowse()) {
                    int highLightedIndex = mMixedPresetPresenter.getHighLightedIndex();
                    if (highLightedIndex != Constants.INVALID_VALUE) {
                        mPresetRecyclerViewAdapter.setHighlightedIndex(highLightedIndex);
                    }
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, TAG_MIXED_PRESET_RECYCLERVIEW);
            }

            if (getActivity() != null) {
                // If preset manager item count is 4 then grey out the arrow buttons.
                setDrawableInAdapterView();
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "Preset list's value null");
        }
    }

    /**
     * @brief Method to set drawable in view.
     */
    private void setDrawableInAdapterView() {
        Drawable drawable;
        if (mPresetList.size() <= mBankSize) {
            mNextViewLayout.setBackground(MediaUtils.getImageResource(
                    mContext, hmi.common.resources.R.drawable.app_grp_htl_arr_end_bt_bg_disabled));
            mNextViewLayout.setClickable(false);
            mNextViewLayout.setEnabled(false);
            mNextViewLayout.setSoundEffectsEnabled(false);
        } else {
            drawable = MediaUtils.getImageResource(mContext,
                    hmi.common.resources.R.drawable.ic_arrow_right_64);
            mImageViewNext.setImageDrawable(drawable);
            mNextViewLayout.setClickable(true);
            mNextViewLayout.setEnabled(true);
            mNextViewLayout.setSoundEffectsEnabled(true);
        }
    }

    /**
     * @brief Method to get siriusxm game event.
     * @param presetInfo : preset info
     */
    @Override
    public void onNotifyPresetGameEventInfo(SiriusxmPresetInfo presetInfo) {
        TraceLog.entryLog();
        mTuneRequestResponseStatus = true;
        mMixedPresetPresenter.setHighlightedIndex(mPreviousIndex);
        onNotifySiriusxmPresetList(SiriusXmConstants.SiriusxmPresetFunctionType.RELOAD_PRESET_LIST, false);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify source change
     * @param sourceStateInfo : current source state
     */
    @Override
    public void onNotifySourceStateChange(SourceStateInfo sourceStateInfo) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.MIXED_PRESET_NOTIFY_SOURCE_CHANGE, mMixedPresetPresenter
                .getCurrentSourceState().getSourceType());
        if (mPresetRecyclerViewAdapter != null && (mMixedPresetPresenter
                .getCurrentSourceState().getSourceType() == Constants.SourceType.DAB
                || mMixedPresetPresenter
                .getCurrentSourceState().getSourceType() == Constants.SourceType.RADIO_FM
                || mMixedPresetPresenter
                .getCurrentSourceState().getSourceType() == Constants.SourceType.RADIO_AM)) {
            // for resetting the highlightion while selecting DAB.
            mPresetRecyclerViewAdapter.notifyDataSetChanged();
            mMixedPresetPresenter.setLowestIndexPreset(false);
            mTuneRequestResponseStatus = true;
        } else if (mPresetRecyclerViewAdapter != null && mMixedPresetPresenter
                .getCurrentSourceState().getSourceType() == Constants.SourceType.SIRIUS_XM) {
            if (!mMixedPresetPresenter.getHardKeyPressStatus()
                    && !mMixedPresetPresenter.getPresetButtonPressStatus()) {
                mMixedPresetPresenter.setLowestIndexPreset(true);
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Hard key press detected");
            }
            refreshAdapter();
            mPresetRecyclerViewAdapter.notifyDataSetChanged();
            mTuneRequestResponseStatus = true;
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "mPresetRecyclerViewAdapter is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief   Method to get next preset bank
     * @param   bankNumber : Next preset bank
     * @return  bankPosition : Next position to which preset bank have to scroll
     */
    private int getPresetBank(int bankNumber) {
        TraceLog.entryLog();
        int bankPosition = mBankSize * (bankNumber - 1);
        TraceLog.log(Log.INFO, TAG, "next_preset_position" + bankPosition);
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_FRAGMENT_PRESET_SCROLL_ITEM_POSITION,
                bankPosition);
        TraceLog.exitLog();
        return bankPosition;
    }

    /**
     * @brief Method to set the siriusxm tune preset flag to true.
     * @param isTunePreset : True or false.
     */
    @Override
    public void setIsTunepreset(boolean isTunePreset) {
        if (!mIsMixedPresetSettled) {
            mIsTunePreset = isTunePreset;
        }
    }

    /**
     * @brief  Method to set the preset fallback status.
     * @return boolean : Status of the stored preset.
     */
    public boolean getPresetFallbackStatus() {
        return mMixedPresetPresenter.getPresetFallbackStatus();
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "sxmScreenNavigationEvent in mixed preset" + screen);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_META_DATA_FRAGMENT_SCREEN_NAVIGATION_EVENT, screen);
        switch (screen) {
            case SiriusxmConstants.Screen.NOW_PLAYING:
            case SiriusxmConstants.Screen.DIRECT_TUNER:
            case SiriusxmConstants.Screen.LINEAR_TUNER:
            case SiriusxmConstants.Screen.RECOMMENDED:
            case SiriusxmConstants.Screen.DIAL_PHONE:
            case SiriusxmConstants.Screen.MANAGE_TEAMS_NOTIFICATION:
            case SiriusxmConstants.Screen.MANAGE_ARTIST_NOTIFICATION:
                if (mSiriusxmVehicleFavoriteModalFragment != null
                        && mSiriusxmVehicleFavoriteModalFragment.isAdded()) {
                    mSiriusxmVehicleFavoriteModalFragment.dismiss();
                }
                if (mSiriusxmBlockExplicitModalPopup != null) {
                    mSiriusxmBlockExplicitModalPopup.dismissPopup();
                }
                break;

            default:
                break;
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get image update state ready.
     */
    @Override
    public void onNotifyImageUpdateState() {
        adapterRefresh();
    }

    /**
     * @brief Method expand preset item size in the absence of scroll bar.
     */
    public void showScrollButton() {
        TraceLog.entryLog();
        if (mScrollContainer != null) {
            if (mPresetList.size() < MediaConstants.DIGIT_NINE) {
                mScrollContainer.setVisibility(View.GONE);
            } else {
                mScrollContainer.setVisibility(View.VISIBLE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to dismiss PopupPreset if added.
     */
    public void dismissPopupPreset() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.PRESET_POPUP, "MixedPresetFragment dismissPopupPreset");
        if (mScreenDensitySeven || mScreenDensityTptf || mScreenDensityTpoP) {
            if (mRadioPopupPresetPlayingFragment != null && mRadioPopupPresetPlayingFragment.isAdded()) {
                mRadioPopupPresetPlayingFragment.onClosePopup();
                mRadioPopupPresetPlayingFragment = null;
            }
        } else {
            if (mRadioPopupPresetPagerPlayingFragment != null && mRadioPopupPresetPagerPlayingFragment.isAdded()) {
                mRadioPopupPresetPagerPlayingFragment.onClosePopup();
                mRadioPopupPresetPagerPlayingFragment = null;
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Interface of click listener.
     */
    public interface IVisibleItemCountChangeListener {

        /**
         * @brief Visible item count listener.
         * @param visibleItemCount : Preset visible item count.
         */
        void onVisibleItemCountChange(int visibleItemCount);
    }

    /**
     * @brief Interface of sxm preset to refresh mixed preset.
     */
    public interface IRefreshPresetItem {
        /**
         *@brief Method to update the highlight when preset is tuned from browse.
         */
        void onPresetItemTuned();
    }

    /**
     * @brief Method to check whether information of same station is got updated.
     * @param stationInfo : Updated station Info.
     * @return boolean : To indicate whether information of same station is got updated or not
     */
    private boolean isSameStationInfo(StationInfo stationInfo) {
        TraceLog.entryLog();
        boolean isSame = false;
        int bandMode = ((Number) mStationInfoMap.get(BAND_MODE)).intValue();
        int frequency = ((Number) mStationInfoMap.get(FREQUENCY)).intValue();
        long logicalId = ((Number) mStationInfoMap.get(LOGICAL_ID)).longValue();
        long physicalId = ((Number) mStationInfoMap.get(PHYSICAL_ID)).longValue();
        mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "bandMode : " + bandMode + "Frequency : "
                + frequency + "logicalId : " + logicalId + "physicalId : " + physicalId);
        if (stationInfo != null && stationInfo.getBandMode() == bandMode
                && stationInfo.getId() != null
                && stationInfo.getFrequency() == frequency
                && stationInfo.getId().getPhysicalid() == physicalId
                && stationInfo.getId().getLogicalid() == logicalId) {
            isSame = true;
        }
        TraceLog.exitLog();
        return isSame;
    }

    /**
     * @brief Method to set station info to Hashmap.
     * @param stationInfo : Updated station Info.
     */
    private void setStationInfoMap(StationInfo stationInfo) {
        TraceLog.entryLog();
        clearStationInfoMap();
        mStationInfoMap.put(FREQUENCY, stationInfo.getFrequency());
        mStationInfoMap.put(BAND_MODE, stationInfo.getBandMode());
        if (stationInfo.getId() != null) {
            mStationInfoMap.put(PHYSICAL_ID, stationInfo.getId().getPhysicalid());
            mStationInfoMap.put(LOGICAL_ID, stationInfo.getId().getLogicalid());
        }
        String stationInfoHashMapDetails = ((Number) mStationInfoMap.get(BAND_MODE)).intValue()
                + MediaConstants.EMPTY_SPACE_STRING
                + ((Number) mStationInfoMap.get(FREQUENCY)).intValue()
                + MediaConstants.EMPTY_SPACE_STRING
                + ((Number) mStationInfoMap.get(LOGICAL_ID)).longValue()
                + MediaConstants.EMPTY_SPACE_STRING
                + ((Number) mStationInfoMap.get(PHYSICAL_ID)).longValue();
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_STATION_INFO_HASHMAP_DETAILS, stationInfoHashMapDetails);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear station info hash map.
     */
    private void clearStationInfoMap() {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.MIXED_PRESET_STATION_INFO_HASHMAP_CLEARED);
        mStationInfoMap.put(FREQUENCY, RadioConstants.INVALID_VALUE);
        mStationInfoMap.put(BAND_MODE, RadioConstants.INVALID_VALUE);
        mStationInfoMap.put(PHYSICAL_ID, RadioConstants.INVALID_VALUE);
        mStationInfoMap.put(LOGICAL_ID, RadioConstants.INVALID_VALUE);
        TraceLog.exitLog();
    }
}