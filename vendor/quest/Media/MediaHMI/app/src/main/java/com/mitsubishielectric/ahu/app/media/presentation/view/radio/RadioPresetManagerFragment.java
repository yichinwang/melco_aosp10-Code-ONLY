/**
 * @file        RadioPresetManagerFragment.java
 * @brief       This file contains the implementation of the radio preset manager fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sridharan N
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.radio;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ITEM_INVALID;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Parcelable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.LinearSnapHelper;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;
import androidx.recyclerview.widget.SnapHelper;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaStringConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.siriusxm.SiriusxmHmiChannelData;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPresetManagerPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioPresetManagerPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmPopupPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.ThemeChange;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.DabBrowseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRadioBrowseStateChangeNotification;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRecyclerViewClickListener;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.adapters.RadioPresetManagerListsAdapter;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.manager.RadioPresetLinearLayoutManager;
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
 * @brief   Implementation for RadioPresetManagerFragment class.
 *          RadioPresetManagerFragment contains the implementation
 *          PresetManagerView required to fulfill the fragment.
 */
public class RadioPresetManagerFragment extends MediaBaseFragment
        implements IRadioPresetManagerView, View.OnClickListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, IRecyclerViewClickListener,
        IRootUpdater, ScrollBarFragment.ScrollFragmentInteractionListener,
        PopupOnDismiss, SiriusxmVehicleFavoriteModalFragment.ItemSelectionClickListener {


    /**
     * Variable to store object of string call state.
     */
    private static final String LOG_CONSTANT_CALL_STATE = "call state : ";

    /**
     * Variable to store object of ScrollFragment for scrolling.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Variable to store ScrollFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * Variable to store object of FastScroll RecyclerView for showing list.
     */
    private FastScrollRecyclerView mRecyclerViewPresetList;

    /**
     * Variable to store object of RadioPresetListAdapter.
     */
    private RadioPresetManagerListsAdapter mAdapter;

    /**
     * Variables to store object of TextView for show the frequency counts.
     */
    private TextView mTextViewPresetItemCount;

    /**
     * Variable to store object of IRadioPresetManagerPresenter.
     */
    private IRadioPresetManagerPresenter mRadioBrowsePmListPresenter;

    /**
     * Variable to store the number of items in List.
     */
    private List<PresetInfo> mPresetInfoArrayList = new ArrayList<>();

    /**
     * For saving recycler view state.
     */
    private Parcelable mRecyclerViewState;

    /**
     * variable to store object of LinearLayoutManager for recyclerview.
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * Variable to keep the object of Linear layout parent for minus image.
     */
    private LinearLayout mLinearLayoutMinus;

    /**
     * Variable to keep the object of Linear layout for parent plus image.
     */
    private LinearLayout mLinearLayoutPlus;

    /**
     * Variable to keep the object of ImageView for plus image.
     */
    private ImageView mImageViewPlus;

    /**
     * Variable to keep the object of ImageView for minus image
     */
    private ImageView mImageViewMinus;

    /**
     * Variable hold value 5 for showing the list.
     */
    private int mInitialSize = CONST_ZERO;

    /**
     * Variable to store highlighted index.
     */
    private int mHighlightedIndex;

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
    private int mPresetMaxListSize = RadioConstants.PresetCount.MARKET_TYPE_NON_LATAM;


    /**
     * Variable to store status which is press preset trash icon;
     */
    private boolean mIsPressTrash = false;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Variable to store IRadioBrowseStateChangeNotification.
     */
    private IRadioBrowseStateChangeNotification mRadioBrowseStateChangeNotification;

    /**
     * FragmentLog Instance
     */
    private FragmentLog mFragmentLog;

    /**
     * Instance of Context
     */
    private Context mContext;

    /**
     * Variable to store bounce view event listener for intercept touch event.
     */
    private BounceViewListener mBounceViewListener;

    /**
     * Variable holds the displacement value of the scroll bar.
     */
    private int mDisplacement;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * Instance of SiriusxmBlockExplicitModalPopup.
     */
    private SiriusxmBlockExplicitModalPopup mSiriusxmBlockExplicitModalPopup;
    /**
     * Variable to store screen resolution for 10.25 screen
     */
    private boolean mIsTenPointTwoFive;
    /**
     * Variable to store screen resolution for 7 screen
     */
    private boolean mIsSevenInch;
    /**
     * Variable to store screen resolution for 8.4 screen
     */
    private boolean mIsEightPointFour;
    /**
     * Variable to store screen resolution for 10.1P screen
     */
    private boolean mIsTenPointOneP;
    /**
     * Variable to store screen resolution for 10.1L screen
     */
    private boolean mIsTenPointOneL;

    /**
     * Variable to store parent Linear Layout
     */
    private LinearLayout mLinearLayoutParent;

    /**
     * Variable to keep the value of height of recyclerview itemt.
     */
    private int mItemHeight;

    /**
     * Variable to store SiriusxmVehicleFavoriteModalFragment object.
     */
    private SiriusxmVehicleFavoriteModalFragment mSiriusxmVehicleFavoriteModalFragment;

    /**
     * Variable to store long press item index.
     */
    private int mLongPressItemIndex;

    /**
     * Variable to store instance of view tree observer
     */
    private ViewTreeObserver mViewTreeObserver = null;

    /**
     * Variable to store global layout registration status
     */
    private boolean mIsGlobalListenerRegistered = Constants.CONST_FALSE;

    /**
     * Variable holds the current step size.
     */
    private int mCurrentStepSize;

    /**
     * Variable to store cursor move Handler.
     */
    private Handler mCursorMoveHandler = new Handler();

    /**
     * Variable to store presetClicked status.
     */
    private boolean mPresetClicked = Constants.CONST_TRUE;


    /**
     * Variable to store cursor Move Runnable.
     */
    private Runnable mCursorMoveRunnable = new Runnable() {
        @Override
        public void run() {
            if (mAdapter != null && mAdapter.getScrollStatus()) {
                int prevCursorPosition = mAdapter.getCursorItemPosition();

                int nextCursorPosition = getNextCursorPosition(prevCursorPosition);
                LinearLayoutManager layoutManager = (LinearLayoutManager)
                        mRecyclerViewPresetList.getLayoutManager();
                int firstVisiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition();
                int lastVisiblePosition = layoutManager.findLastCompletelyVisibleItemPosition();
                boolean isHighlightedItemVisible = (nextCursorPosition >= firstVisiblePosition
                        && nextCursorPosition <= lastVisiblePosition);
                if (!isHighlightedItemVisible) {
                    layoutManager.scrollToPosition(nextCursorPosition);
                }
                updateSelectedListItem(nextCursorPosition);
                mAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
            }
        }
    };

    /**
     * Variable to hold OnGlobalLayoutListener object for vertical scrollbar initialisation.
     */
    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener = () -> {
        if ((mIsSevenInch || mIsTenPointTwoFive) && (getContext() != null && mRecyclerViewPresetList != null)) {
            mListPageScrollerFragment.initialize(mRecyclerViewPresetList.getHeight());
        } else {
            if (isAdded() && mAdapter != null && mRecyclerViewPresetList != null) {
                int initialPosition = RadioConstants.ZERO_VALUE;
                int max = mItemHeight;
                if (mDisplacement > RadioConstants.ZERO_VALUE) {
                    mScroll.initialize(max, mDisplacement, mRecyclerViewPresetList);
                } else {
                    mScroll.initialize(max, initialPosition, mRecyclerViewPresetList);
                    mDisplacement = initialPosition;
                }
            }
        }
    };

    /**
     * @brief Constructor of RadioPresetManagerFragment.
     */
    public RadioPresetManagerFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRadioBrowsePmListPresenter = new RadioPresetManagerPresenterImpl(this);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                RadioPresetManagerFragment.class.getSimpleName());
        initBaseFragment(mRadioBrowsePmListPresenter);
    }

    /**
     * @brief Overridden method invoked when fragment created.
     * @param savedInstanceState : Bundle instance
     */
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mFragmentLog.logOnCreate();
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater           : Object of LayoutInflater.
     * @param container          : Object of ViewGroup.
     * @param savedInstanceState : Object of Bundle.
     * @return View : Return object of View.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_radio_browse_pm_list, container,
                false);
        mContext = view.getContext();
        mIsTenPointTwoFive = MediaUtils.isTenPointTwoFive(mContext);
        mIsSevenInch = MediaUtils.isSeven(mContext);
        mIsEightPointFour = MediaUtils.isEightPointFour(mContext);
        mIsTenPointOneP = MediaUtils.isTenPointOneP(mContext);
        mIsTenPointOneL = MediaUtils.isTenPointOneL(mContext);
        initializeUi(view);
        mPresetInfoArrayList.clear();
        mTextViewPresetItemCount.setText(String.valueOf(mInitialSize));
        mPresetInfoArrayList = mRadioBrowsePmListPresenter.getPresetList();
        if (mPresetInfoArrayList != null) {
            mAdapter = new RadioPresetManagerListsAdapter(getContext(), this,
                    mPresetInfoArrayList, this);
            mAdapter.setRecyclerView(mRecyclerViewPresetList);
            mRecyclerViewPresetList.setAdapter(mAdapter);
        }
        if (mRadioBrowsePmListPresenter.getCurrentSourceState()
                .getSourceType() != Constants.SourceType.SIRIUS_XM) {
            StationInfo stationInfo = mRadioBrowsePmListPresenter.getRadioStationInfo();
            mRadioBrowsePmListPresenter.setPresetStoredStatus(false);
            storePresetIndex(stationInfo);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Source is SXM");
        }
        highlightPresetItem();

        if (!(mIsEightPointFour || mIsTenPointOneL || mIsTenPointOneP)) {
            scrollItemToTop();
        }
        if (mIsSevenInch || mIsTenPointTwoFive) {

            mListPageScrollerFragment = new ListPageScrollerFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar,
                    mListPageScrollerFragment).commitAllowingStateLoss();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);

            mRecyclerViewPresetList.setOnScrollChangeListener(new View.OnScrollChangeListener() {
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
                    if (isAdded() && isVisible() && mAdapter != null) {
                        mListPageScrollerFragment.updateUpDownVisibility(mLinearLayoutManager,
                                mAdapter.getItemCount());
                    }
                    TraceLog.exitLog();
                }
            });

        } else {

            mScroll = new ScrollBarFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar, mScroll)
                    .commitAllowingStateLoss();
            mScroll.addScrollFragmentInteractionListener(this);
            ((SimpleItemAnimator) mRecyclerViewPresetList.getItemAnimator()).setSupportsChangeAnimations(false);
            mBounceViewListener = BounceViewHelper.addRecyclerView(mRecyclerViewPresetList, false);
            mScrollListener =  new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);

                    mDisplacement = mScroll.onScrollComplete(mRecyclerViewPresetList);
                    mScroll.updateUpDownVisibility(mLinearLayoutManager, mPresetInfoArrayList.size());
                    mDisplacement += dy;
                    mScroll.onScrollComplete(mRecyclerViewPresetList);
                }

            };
            mRecyclerViewPresetList.addOnScrollListener(mScrollListener);
            mRecyclerViewPresetList.setOnTouchListener(new View.OnTouchListener() {
                /**
                 * @brief Method notifies the touch event of recycler view.
                 * @param recyclerView : Object of the recycler view.
                 * @param event        : object of MotionEvent.
                 */
                @Override
                public boolean onTouch(View recyclerView, MotionEvent event) {
                    int action = event.getAction();
                    if (isAdded() && mAdapter != null && action == MotionEvent.ACTION_DOWN
                            && mAdapter.getCursorVisibility()) {
                        mAdapter.setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
                    }
                    return mBounceViewListener.onTouchView(recyclerView, event);
                }
            });

            if (isAdded()) {
                mItemHeight = (int) getActivity().getResources().getDimension(R.dimen.browse_item_list_height);
            }

            mRecyclerViewPresetList.setVerticalScrollBarEnabled(false);
            mRecyclerViewPresetList.setFastScrollEnabled(false);

            mRecyclerViewPresetList.setOnScrollChangeListener(new View.OnScrollChangeListener() {
                @Override
                public void onScrollChange(View v, int scrollX, int scrollY, int oldScrollX, int oldScrollY) {
                    TraceLog.entryLog();
                    if (mScroll != null) {
                        mScroll.updateUpDownVisibility(mLinearLayoutManager, mAdapter.getItemCount());
                    }

                    TraceLog.exitLog();
                }
            });
        }

        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment Lifecycle method onResume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        if (isSecondaryStationPlaying(mRadioBrowsePmListPresenter.getRadioStationInfo())) {
            mRadioBrowsePmListPresenter.setPresetStoredStatus(false);
            mRadioBrowsePmListPresenter.setHighlightedIndex(MediaConstants.INVALID_POSITION);
        }
        mFragmentLog.logOnResume();
        registerGlobalLayoutListener();
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        highlightPresetItem();
        if (getActivity() != null && MediaUtils.isSeven(getContext())) {
            setMediaTabVisibilityForDab(false);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method.
     */
    @Override
    public void onPause() {
        super.onPause();
        unRegisterGlobalLayoutListener();
        if ((mIsSevenInch || mIsTenPointOneP) && getFragmentManager() != null && !getFragmentManager().isStateSaved()) {
            getFragmentManager().popBackStack();
            if (mRadioBrowseStateChangeNotification != null) {
                mRadioBrowseStateChangeNotification.popFragment(
                        RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT, RadioConstants.INVALID_VALUE);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "mRadioBrowseStateChangeNotification is null");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Screensize not 7 or 10.1P or getFragmentManager is null");
        }
    }

    /**
     * @brief Hide the parent fragment.
     */
    public void hideFragment() {
        mLinearLayoutParent.setVisibility(View.GONE);
        this.onDestroyView();
    }

    /**
     * @brief Initialize the widgets.
     * @param view : Object of View.
     */
    public void initializeUi(View view) {
        TraceLog.entryLog();
        mLinearLayoutParent = view.findViewById(R.id.linear_layout_browse_pm);
        LinearLayout linearLayoutBrowsePmContainer = view.findViewById(R.id.linear_layout_browse_pm_container);
        if (mIsTenPointTwoFive || mIsEightPointFour
                || mIsTenPointOneL) {
            linearLayoutBrowsePmContainer.setVisibility(View.GONE);
        } else {
            linearLayoutBrowsePmContainer.setVisibility(View.VISIBLE);
        }
        TextView textPresetManagerTitle = view.findViewById(R.id.text_view_pm_title);
        textPresetManagerTitle.setText(MediaUtils.getStringResource(view.getContext(),
                hmi.common.resources.R.string.radio_amfm_browse_preset_manager_all_presets));
        TextView textNumberOfPresetsShown = view.findViewById(R.id.text_view_preset_num_title);
        textNumberOfPresetsShown.setText(MediaUtils.getStringResource(view.getContext(),
                hmi.common.resources.R.string.radio_amfm_textview_text_number_of_preset_showns));
        mRecyclerViewPresetList = view.findViewById(R.id.recycler_view_pm_list);
        RelativeLayout linearBackPress = view.findViewById(R.id.relative_layout_back_press);
        linearBackPress.setOnClickListener(this);
        mLinearLayoutMinus = view.findViewById(R.id.linear_layout_image_view_minus);
        mLinearLayoutPlus = view.findViewById(R.id.linear_layout_image_view_plus);
        mImageViewMinus = view.findViewById(R.id.image_view_minus);
        mImageViewPlus = view.findViewById(R.id.image_view_plus);
        mLinearLayoutMinus.setOnClickListener(this);
        mLinearLayoutPlus.setOnClickListener(this);
        mTextViewPresetItemCount = view.findViewById(R.id.text_view_channel_count);
        mInitialSize = mRadioBrowsePmListPresenter.getVisibleItemCount(mContext);
        mTextViewPresetItemCount.setText(String.valueOf(mInitialSize));
        mLinearLayoutManager = new RadioPresetLinearLayoutManager(getActivity());
        mRecyclerViewPresetList.setLayoutManager(mLinearLayoutManager);
        mBounceViewListener = BounceViewHelper.addRecyclerView(mRecyclerViewPresetList, false);
        mMarketArea = mRadioBrowsePmListPresenter.getMarketType();

        SnapHelper snapHelper = new LinearSnapHelper();
        snapHelper.attachToRecyclerView(mRecyclerViewPresetList);

        mPresetMinListSize = MediaUtils.getMixedPresetCount(mMarketArea, getActivity());
        mPresetMaxListSize = MediaUtils.getMixedPresetItemCount(mMarketArea, getActivity());
        validateButtons();
        TraceLog.exitLog();
    }

    /**
     * @brief Method will return status if preset is store.
     * @param presetStatus : Preset status.
     */
    @Override
    public void onPresetChanged(int presetStatus) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_PRESET_CHANGED, presetStatus);
        mRecyclerViewState = mRecyclerViewPresetList.getLayoutManager().onSaveInstanceState();
        mPresetInfoArrayList = mRadioBrowsePmListPresenter.getPresetList();
        mRecyclerViewPresetList.getLayoutManager().onRestoreInstanceState(mRecyclerViewState);
        if (mPresetInfoArrayList != null) {
            mAdapter.notifyDataOnDelete(mPresetInfoArrayList);
        }
        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mPresetInfoArrayList");
        TraceLog.log(Log.INFO, TAG, "presetStatus : " + presetStatus);
        // For getting the trashed preset item position.
        presetStatus--;
        int highlightPosition = mRadioBrowsePmListPresenter.getHighLightedIndex();
        int currentSource = mRadioBrowsePmListPresenter.getCurrentSourceState().getSourceType();
        if (currentSource == Constants.SourceType.RADIO_AM || currentSource == Constants
                .SourceType.RADIO_FM || currentSource == Constants.SourceType.DAB) {
            if (mIsPressTrash && highlightPosition == presetStatus) {
                storePresetIndex(mRadioBrowsePmListPresenter.getRadioStationInfo());
            }
        } else if (currentSource == Constants.SourceType.SIRIUS_XM) {
            if (mIsPressTrash && highlightPosition == presetStatus) {
                presetHighlightOperationSirius(mRadioBrowsePmListPresenter.getCurrentSxmChannel());
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Sourcetype is invalid");
        }
        mIsPressTrash = false;
        highlightPresetItem();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get next cursor position.
     * @param prevCursorPosition : previous cursor position
     * @return int : next cursor position
     */
    private int getNextCursorPosition(int prevCursorPosition) {
        TraceLog.entryLog();
        int nextCursorPosition = prevCursorPosition + mCurrentStepSize;
        if (mCurrentStepSize == MediaConstants.CONST_ONE) {
            if (nextCursorPosition >= mPresetInfoArrayList.size()) {
                nextCursorPosition = mPresetInfoArrayList.size() - MediaConstants.CONST_ONE;
            }
        } else {
            if (mCurrentStepSize == MediaConstants.CONST_MINUS_ONE) {
                if (nextCursorPosition < MediaConstants.CONST_ZERO) {
                    nextCursorPosition = MediaConstants.CONST_ZERO;
                }
            }
        }
        TraceLog.exitLog();
        mLogUtility.info(DabHmiLogIds.RADIO_PRESET_MGR_NEXT_CURSOR_POS, nextCursorPosition);
        return nextCursorPosition;
    }

    /**
     * @brief Highlight the index of passed station index based on siriusxm channel.
     * @param channelNumber : Current channel number.
     */
    private void presetHighlightOperationSirius(long channelNumber) {
        TraceLog.entryLog();
        List<PresetInfo> presetInfoArrayList;
        presetInfoArrayList = mRadioBrowsePmListPresenter.getPresetList();
        if (presetInfoArrayList != null) {
            int currentStationIndex = MediaConstants.DEFAULT_INT_VALUE_INVALID;
            for (int index = MediaConstants.INDEX_ZERO; index < mPresetInfoArrayList.size(); index++) {
                ChannelContent channelContent = presetInfoArrayList.get(index).getChannelContent();
                if (channelContent != null && channelContent.getChannelNum() == channelNumber) {
                    currentStationIndex = index;
                    break;
                }
            }
            mRadioBrowsePmListPresenter.setHighlightedIndex(currentStationIndex);
            mRadioBrowsePmListPresenter.setTouchedPresetItemPosition(currentStationIndex);
        }
        TraceLog.exitLog();
    }



    /**
     * @brief Method to notify the siriusxm preset list change.
     */
    @Override
    public void onNotifySiriusxmPresetListChange() {
        mPresetInfoArrayList = mRadioBrowsePmListPresenter.getPresetList();
        StationInfo stationInfo = mRadioBrowsePmListPresenter.getRadioStationInfo();
        storePresetIndex(stationInfo);
        if (mPresetInfoArrayList != null) {
            mAdapter = new RadioPresetManagerListsAdapter(getContext(), this,
                    mPresetInfoArrayList, this);
            mRecyclerViewPresetList.setAdapter(mAdapter);
        }
        if (mAdapter != null) {
            mAdapter.notifyDataSetChanged();
        }
        highlightPresetItem();
        if (!(mIsEightPointFour || mIsTenPointOneL)  || mIsTenPointOneP) {
            scrollItemToTop();
        }
    }

    /**
     * @brief Method to notify the current station change.
     * @param stationInfo : Object of StationInfo class.
     */
    @Override
    public void onCurrentStationChanged(StationInfo stationInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_CURRENT_STATION_CHANGE,
                stationInfo.toString());
        TraceLog.log(Log.INFO, TAG, "StationInfo : " + stationInfo.toString());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set selected preset index.
     * @param index : Current index position.
     */
    @Override
    public void setHighlightedIndex(int index) {
        mRadioBrowsePmListPresenter.setHighlightedIndex(index);
    }

    /**
     * @brief Method to get selected preset index.
     * @return int : Index of selected preset.
     */
    @Override
    public int getHighLightedIndex() {
        return mRadioBrowsePmListPresenter.getHighLightedIndex();
    }

    /**
     * @brief Method to get the listener of preset button pressed.
     * @param index         : Highlight index of preset.
     * @param stationIdInfo : StationIdInfo of the selected preset.
     */
    @Override
    public void onPresetButtonPressed(int index, StationIdInfo stationIdInfo, int presetKey, int band) {
        mLogUtility.info(MediaHmiLogIds.RADIO_POPUP_PLAYING_FRAGMENT_ON_PRESETBUTTON_PRESSED, index);
        if (isAdded() && mAdapter != null) {
            mPresetClicked = Constants.CONST_FALSE;
            TraceLog.log(Log.INFO, TAG, "index 1 : " + index);
            mRadioBrowsePmListPresenter.setHighlightedIndex(index);
            mAdapter.setHighlightedIndex(index);
            mAdapter.notifyDataSetChanged();
            if (!(mIsEightPointFour || mIsTenPointOneL) || mIsTenPointOneP) {
                scrollItemToTop();
            }
        }
    }

    /**
     * @brief Method to check current station is in preset list and
     *        set highlighted index in RadioHmiData.
     * @param stationInfo : Object of StationInfo class.
     */
    public void storePresetIndex(StationInfo stationInfo) {
        TraceLog.entryLog();
        if (stationInfo != null && mPresetInfoArrayList != null && !stationInfo.isServiceLink()) {
            PresetInfo presetInfo = null;
            if (stationInfo.getBandMode() == RadioConstants.Band.BAND_AM) {
                presetInfo = mPresetInfoArrayList.stream()
                        .filter(item -> stationInfo.getFrequency() == item.getFrequency())
                        .findFirst().orElse(null);
            } else if (stationInfo.getBandMode() == RadioConstants.Band.BAND_FM && stationInfo.getId() != null) {
                presetInfo = mPresetInfoArrayList.stream().filter(item -> item.getId() != null
                        && stationInfo.getId().getPhysicalid() == item.getId().getPhysicalid())
                        .findFirst().orElse(null);
                if (presetInfo == null) {
                    TraceLog.log(Log.INFO, TAG, "BAND FM Physicalid not same");
                    presetInfo = mPresetInfoArrayList.stream()
                            .filter(item -> stationInfo.getFrequency() == item.getFrequency())
                            .findFirst().orElse(null);
                }
            } else if (stationInfo.getBandMode() == RadioConstants.Band.BAND_DAB && stationInfo.getId() != null) {
                presetInfo = mPresetInfoArrayList.stream().filter(item -> item.getId() != null
                        && stationInfo.getId().getPhysicalid() == item.getId().getPhysicalid()
                        && stationInfo.getId().getLogicalid() == item.getId().getLogicalid())
                        .findFirst().orElse(null);
            } else {
                TraceLog.log(Log.INFO, TAG, "Not radio band");
            }

            if (presetInfo != null) {
                int currentStationIndex = mPresetInfoArrayList.indexOf(presetInfo);
                int highLightedIndex = mRadioBrowsePmListPresenter.getHighLightedIndex();
                mLogUtility.info(MediaHmiLogIds.PRESET_MNGR_FRAGMENT_CURRENT_STATION_FREQ,
                        new Integer[]{currentStationIndex, highLightedIndex});

                if (highLightedIndex != MediaConstants.INVALID_POSITION && highLightedIndex < mPresetInfoArrayList
                        .size()) {
                    PresetInfo highlightedPreset = mPresetInfoArrayList.get(highLightedIndex);

                    if (stationInfo.getBandMode() == RadioConstants.Band.BAND_AM
                            && presetInfo.getFrequency() == highlightedPreset.getFrequency()) {
                        currentStationIndex = highLightedIndex;
                        TraceLog.log(Log.INFO, TAG, "highlightedPreset BAND_AM");
                    } else if ((stationInfo.getBandMode() == RadioConstants.Band.BAND_FM
                            && highlightedPreset.getId() != null
                            && presetInfo.getId() != null
                            && presetInfo.getId().getPhysicalid() == highlightedPreset.getId().getPhysicalid()
                            && presetInfo.getFrequency() == highlightedPreset.getFrequency())
                            || (presetInfo.getId() != null
                            && highlightedPreset.getId() != null
                            && presetInfo.getId().getPhysicalid() == highlightedPreset.getId().getPhysicalid())
                            || (presetInfo.getId() == null
                            && presetInfo.getFrequency() == highlightedPreset.getFrequency())) {
                        currentStationIndex = highLightedIndex;
                        TraceLog.log(Log.INFO, TAG, "highlightedPreset BAND_FM");
                    } else if (stationInfo.getBandMode() == RadioConstants.Band.BAND_DAB
                            && highlightedPreset.getId() != null
                            && presetInfo.getId() != null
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
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Not invalid position");
                    }
                    TraceLog.log(Log.INFO, TAG, "PresetHighlightIndex INVALID : "
                            + highLightedIndex + " CIDX: " + currentStationIndex);
                    mLogUtility.info(MediaHmiLogIds.PRESET_MNGR_FRAGMENT_CURRENT_HIGHLATION_INVALID,
                            currentStationIndex);
                }
                mRadioBrowsePmListPresenter.setHighlightedIndex(currentStationIndex);
                mRadioBrowsePmListPresenter.setPresetStoredStatus(false);
                TraceLog.log(Log.INFO, TAG, "PresetHighlightIndex: " + currentStationIndex);

            } else {
                int highLightedIndex = mRadioBrowsePmListPresenter.getHighLightedIndex();
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "presetHighlightOperation presetInfo NULL");
                if (isSecondaryStationPlaying(stationInfo)
                        && mRadioBrowsePmListPresenter.getPresetStoredStatus()
                        && highLightedIndex != MediaConstants.ITEM_INVALID
                        && highLightedIndex < mPresetInfoArrayList.size()
                        && mPresetInfoArrayList.get(highLightedIndex).getBand() != MediaConstants.ITEM_INVALID) {
                    mRadioBrowsePmListPresenter
                            .setHighlightedIndex(mRadioBrowsePmListPresenter.getHighLightedIndex());
                } else {
                    mRadioBrowsePmListPresenter.setHighlightedIndex(ITEM_INVALID);
                    mRadioBrowsePmListPresenter.setPresetStoredStatus(false);
                }
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "presetHighlightOperation mPresetInfoArrayList NULL");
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
     * @brief Method to fetch highlighted index from RadioHmiData and
     *        scroll the item to top in preset manager list.
     */
    private void scrollItemToTop() {
        TraceLog.entryLog();
        int currentIndexPosition = mRadioBrowsePmListPresenter.getHighLightedIndex();
        int maxPresetIndexScrolled = mPresetMaxListSize - MediaConstants.CONST_TWO;
        if (mRecyclerViewPresetList != null) {
            if (currentIndexPosition != ITEM_INVALID) {
                mHighlightedIndex = currentIndexPosition;
                if (mHighlightedIndex >= maxPresetIndexScrolled) {
                    mRecyclerViewPresetList.scrollToPosition(mPresetMaxListSize - MediaConstants.CONST_ONE);
                } else {
                    mLinearLayoutManager
                            .scrollToPositionWithOffset(mHighlightedIndex, MediaConstants.INDEX_ZERO);
                }
            } else {
                mHighlightedIndex = CONST_ZERO;
                mRecyclerViewPresetList.scrollToPosition(mHighlightedIndex);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify tune complete.
     * @param stationInfo : Object of StationInfo class.
     */
    @Override
    public void onTuneComplete(StationInfo stationInfo) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_TUNE_COMPLETE_STATION_INFO,
                stationInfo.toString());
        storePresetIndex(stationInfo);
        highlightPresetItem();
        TraceLog.log(Log.INFO, TAG, "StationInfo : " + stationInfo.toString());
        TraceLog.exitLog();
    }

    /**
     * @brief Method to scroll common control.
     * @param position : Scroll the bar based on this value.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onScrollDone Single param position" +  position);
        // Variable to store current seek up/down position
        int mSeekUpDown = position;
        if (mIsSevenInch || mIsTenPointTwoFive) {
            mRecyclerViewPresetList.stopScroll();
            mRecyclerViewPresetList.scrollBy(CONST_ZERO, mSeekUpDown);
            if (mAdapter != null && mAdapter.getCursorVisibility()) {
                mAdapter.setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to scroll common control.
     * @param position : scroll is done base on this value
     * @param isLongPress : boolean value to indicate the up/down button press
     * @param isThumbDragging : boolean value to indicate thumb thumb scroll
     */
    @Override
    public void onScrollDone(int position, boolean isLongPress, boolean isThumbDragging) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onScrollDone position" +  position);
        TraceLog.log(Log.INFO, TAG, "onScrollDone isLongPress" +  isLongPress);
        TraceLog.log(Log.INFO, TAG, "onScrollDone isThumbDragging" +  isThumbDragging);
        if (mIsEightPointFour || mIsTenPointOneL || mIsTenPointOneP) {
            TraceLog.log(Log.INFO, TAG, "onScrollDone LastVisibleItemPosition"
                    +  mLinearLayoutManager.findLastVisibleItemPosition());
            TraceLog.log(Log.INFO, TAG, "onScrollDone getAdapter().getItemCount()"
                    +  mRecyclerViewPresetList.getAdapter().getItemCount());
            mLinearLayoutManager.scrollToPositionWithOffset(position, CONST_ZERO);
            if (mAdapter != null && mAdapter.getCursorVisibility()) {
                mAdapter.setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Widgets click event.
     * @param view : Object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        int viewId = view.getId();
        if (viewId == R.id.relative_layout_back_press) {
            if (getFragmentManager() != null) {
                int currentSource = mRadioBrowsePmListPresenter.getCurrentSourceState().getSourceType();
                if (currentSource ==  Constants.SourceType.SIRIUS_XM && mIsSevenInch) {
                    mRadioBrowsePmListPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SUPER_CATEGORY_FRAGMENT);
                } else {
                    // Assigning current selected fragment as browse fragment
                    mRadioBrowsePmListPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
                }
                getFragmentManager().popBackStack();
                if (mRadioBrowseStateChangeNotification != null) {
                    mRadioBrowseStateChangeNotification.popFragment(MediaConstants.CONST_ZERO,
                            MediaConstants.INVALID_POSITION);
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "mRadioBrowseStateChangeNotification is null");
                }
                setMediaTabVisibility(MediaConstants.CONST_TRUE);
            }
        }
        if (viewId == R.id.linear_layout_image_view_minus) { // For widgets minus image click event.
            onMinusWidgetClick();
        } else if (viewId == R.id.linear_layout_image_view_plus) { // For widgets plus image click event
            onPlusWidgetClick();
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Default method invoked");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Click event of Recyclerview item.
     * @param view     : Object of View.
     * @param position : Item position.
     */
    @Override
    public void onClick(View view, int position) {
        TraceLog.entryLog();
        int viewId = view.getId();
        if (viewId == R.id.linear_layout_parent) { // Event of recyclerview station name item
            if (position != MediaConstants.INVALID_POSITION) {
                view.setSoundEffectsEnabled(false);
                onStationNameClick(position);
            }
        } else if (viewId == R.id.preset_list_close_layout) {
            if (view.getTag() != null) {
                if (view.getTag().equals(MediaStringConstants.DISABLED_TRASH)) {
                    if (mAudioManager != null) {
                        mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                    } else {
                        mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "Trash icon press: Audiomanager is null");
                    }
                }
            } else if (position != MediaConstants.INVALID_POSITION) {
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                } else {
                    mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "Preset delete icon press : audiomanager is null");
                }
                if (mPresetInfoArrayList.get(position).getSourceType() == RadioConstants
                        .PRESET_SOURCE_SIRIUS) {
                    int status = mRadioBrowsePmListPresenter.deleteSiriusPreset(
                            mPresetInfoArrayList.get(position).getPresetIndex());
                    if (status == SiriusxmConstants.ApiResult.RESULT_SUCCESS) {
                        mRadioBrowsePmListPresenter.deletePreset(mPresetInfoArrayList
                                .get(position).getPresetIndex());
                    }
                } else {
                    mRadioBrowsePmListPresenter.deletePreset(mPresetInfoArrayList.get(position)
                            .getPresetIndex());
                }
                mIsPressTrash = true;
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "In else case");
            }
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Default method invoked");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Long click event of Recyclerview item.
     * @param view     : Object of View.
     * @param position : Item position.
     */
    @Override
    public void onLongClick(View view, int position) {
        TraceLog.entryLog();
        if (view.getId() == R.id.linear_layout_parent) {
            StationInfo stationInfo = mRadioBrowsePmListPresenter.getRadioStationInfo();
            int currentSource = mRadioBrowsePmListPresenter.getCurrentSourceState().getSourceType();
            if (currentSource == Constants.SourceType.RADIO_AM || currentSource == Constants
                    .SourceType.RADIO_FM || currentSource == Constants.SourceType.DAB) {
                if (stationInfo != null) {
                    mRadioBrowsePmListPresenter.storePreset(mPresetInfoArrayList.get(position)
                            .getPresetIndex(), stationInfo, MediaConstants.ICON);
                    mRadioBrowsePmListPresenter.setHighlightedIndex(position);
                    TraceLog.log(Log.INFO, TAG, "onLongClick: index : " + position);
                    //This status is used as a condition check to highlight the secondary
                    // DAB station on storing as preset.
                    if (isSecondaryStationPlaying(stationInfo)) {
                        mRadioBrowsePmListPresenter.setPresetStoredStatus(true);
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "stationInfo is null");
                }
            } else if (currentSource == Constants.SourceType.SIRIUS_XM) {
                mLongPressItemIndex = mPresetInfoArrayList.get(position)
                        .getPresetIndex();
                SiriusxmHmiChannelData channelContent = mRadioBrowsePmListPresenter.getChannelContent();
                if (channelContent != null && !getPresetFallbackStatus()) {
                    int presetContentType = channelContent.getContentType();
                    if (presetContentType == SiriusxmConstants.ChannelType.LIVE) {
                        SiriusxmPresetContent presetContent = parseSxmContent(channelContent);
                        mRadioBrowsePmListPresenter.storeMixedPreset(mLongPressItemIndex, presetContent);
                        mRadioBrowsePmListPresenter.setHighlightedIndex(mLongPressItemIndex - MediaConstants.CONST_ONE);
                        mRadioBrowsePmListPresenter
                                .setTouchedPresetItemPosition(mLongPressItemIndex - MediaConstants.CONST_ONE);
                        mRadioBrowsePmListPresenter.setPresetButtonPressStatus(true);
                        mRadioBrowsePmListPresenter.setLowestIndexPreset(false);
                    } else if (presetContentType == SiriusxmConstants.ChannelType.SPORTS) {
                        if (getFragmentManager() != null) {
                            initSiriusxmVehicleFavoriteModalFragment(getFragmentManager(),
                                    channelContent, this);
                        }
                    } else {
                        mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                                "presetContentType invalid");
                    }

                }
            } else {
                mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT, "Not a valid source");
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to convert sxm content into SiriusxmPresetContent.
     * @param  channelContent : Object of SiriusxmHmiChannelData.
     * @return SiriusxmPresetContent : Object of siriusxmpresetcontent.
     */
    private SiriusxmPresetContent parseSxmContent(SiriusxmHmiChannelData channelContent) {
        com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.StationIdInfo
                stationIdInfo = new com.mitsubishielectric.ahu.lib
                .siriusxmserviceinterface.StationIdInfo();
        stationIdInfo.setBand(Constants.INVALID_VALUE);
        stationIdInfo.setLogicalid(Constants.INVALID_VALUE);
        stationIdInfo.setLogicalidtype(Constants.INVALID_VALUE);
        stationIdInfo.setPhysicalid(Constants.INVALID_VALUE);
        stationIdInfo.setPhysicalidtype(Constants.INVALID_VALUE);
        com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.StationInfo
                stationInfo1 = new com.mitsubishielectric.ahu.lib
                .siriusxmserviceinterface.StationInfo();
        stationInfo1.setBandMode(Constants.INVALID_VALUE);
        stationInfo1.setFrequency(Constants.INVALID_VALUE);
        stationInfo1.setGenreName("");
        stationInfo1.setId(stationIdInfo);
        stationInfo1.setSignalStrength(Constants.INVALID_VALUE);
        stationInfo1.setStationName("");
        SiriusxmPresetContent presetContent = new SiriusxmPresetContent();
        presetContent.setStationInfo(stationInfo1);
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
        return presetContent;
    }

    /**
     * @brief  This method is used to show the vehicle preset dialog.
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
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "failed to initialize");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Touch event of Recyclerview item.
     * @param highlightPosition : Highlight item position.
     */
    @Override
    public void onTouch(int highlightPosition) {
        mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_ON_TOUCH, highlightPosition);
        int callState = mRadioBrowsePmListPresenter.getPhoneCallActiveState();
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_CALL_STATE + callState);
        mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
        if (callState == RadioConstants.CallState.NOT_ACTIVE_STATE) {
            if (mLinearLayoutManager != null && mAdapter != null) {
                View itemView = mLinearLayoutManager.findViewByPosition(highlightPosition);
                mAdapter.updateHighlight(itemView);
                // Making first time scrolled false.
                mIsFirstTimeScrolled = false;
                // Making highlighted item to zero
                mSelectedItemPosition = MediaConstants.INVALID_POSITION;
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Updating the adapter highlighter is failed");
            }
        } else if (callState == RadioConstants.CallState.ACTIVE_STATE) {
            highlightPresetItem();
            TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_CALL_STATE + callState);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Updating the adapter highlighter is failed");
        }
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        super.onTuneKnobBrowseEnter();
        // Checking whether the current fragment is visible or not.
        if (mRadioBrowsePmListPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.PRESET_FRAGMENT && mAdapter != null
                && mAdapter.getCursorVisibility()) {
            // Event of browse enter key press.
            TraceLog.log(Log.DEBUG, TAG, "Tune knob browse enter action in radio preset");
            mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_TUNE_BROWSE_ENTER_ACTION);
            int cursorItemPosition = mAdapter.getCursorItemPosition();
            // Event of selecting the item.
            onStationNameClick(cursorItemPosition);
        } else {
            // Event of browse enter key press.
            mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_TUNE_ENTER_ACTION_NOT_REQ);
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        super.onTuneKnobScrolledRight(stepSize);
        // Checking whether the current fragment is visible or not.
        if (mRadioBrowsePmListPresenter.getCurrentFragment() == MediaConstants.FragmentsTag.PRESET_FRAGMENT) {
            // Event of scroll right.
            TraceLog.log(Log.DEBUG, TAG, "Tune knob scroll right action in radio preset");
            mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION);
            // Change the selected list item position up.
            if (mAdapter != null && mAdapter.getScrollStatus()) {
                cursorMoveDownList(stepSize);
            }
        } else {
            // Event of scroll right.
            mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION_NOT_REQ);
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        super.onTuneKnobScrolledLeft(stepSize);
        // Checking whether the current fragment is visible or not.
        if (mRadioBrowsePmListPresenter.getCurrentFragment() == MediaConstants.FragmentsTag.PRESET_FRAGMENT) {
            // Event of scroll left.
            TraceLog.log(Log.DEBUG, TAG, "Tune knob scroll left action in radio preset");
            mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_TUNE_SCROLL_LEFT_ACTION);
            // Change the selected list item position down.
            if (mAdapter != null && mAdapter.getScrollStatus()) {
                cursorMoveUpList(stepSize);
            }
        } else {
            // Event of scroll left.
            mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_TUNE_SCROLL_LEFT_ACTION_NOT_REQ);
        }
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void cursorMoveDownList(int stepSize) {
        mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP, stepSize);
        TraceLog.log(Log.INFO, TAG, "tune knob scroll size: " + stepSize);
        if (!mPresetInfoArrayList.isEmpty() && mAdapter != null
                && mRecyclerViewPresetList != null) {
            mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
            mLogUtility.info(DabHmiLogIds.RADIO_PRESET_MGR_CURSOR_DOWN,
                    new Integer[]{stepSize, MediaUtils.booleanToInt(mAdapter.getCursorVisibility())});
            if (!mAdapter.getCursorVisibility()) {
                LinearLayoutManager layoutManager = (LinearLayoutManager)
                        mRecyclerViewPresetList.getLayoutManager();
                int firstVisiblePosition = layoutManager.findFirstCompletelyVisibleItemPosition();
                updateSelectedListItem(firstVisiblePosition);
                mAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
                stepSize = stepSize - MediaConstants.CONST_ONE;
            }

            for (int index = MediaConstants.INDEX_ZERO; index < stepSize; index++) {
                int delayMillis = index * MediaConstants.CONST_TEN;
                mCurrentStepSize = MediaConstants.CONST_ONE;
                mCursorMoveHandler.postDelayed(mCursorMoveRunnable, delayMillis);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mStationList or adapter");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void cursorMoveUpList(int stepSize) {
        mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN, stepSize);
        TraceLog.log(Log.INFO, TAG, "tune knob scroll size: " + stepSize);
        if (!mPresetInfoArrayList.isEmpty() && mAdapter != null) {
            mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
            mLogUtility.info(DabHmiLogIds.RADIO_PRESET_MGR_CURSOR_UP,
                    new Integer[]{stepSize, MediaUtils.booleanToInt(mAdapter.getCursorVisibility())});
            if (!mAdapter.getCursorVisibility()) {
                LinearLayoutManager layoutManager = (LinearLayoutManager)
                        mRecyclerViewPresetList.getLayoutManager();
                int lastVisiblePosition = layoutManager.findLastCompletelyVisibleItemPosition();
                updateSelectedListItem(lastVisiblePosition);
                mAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
                stepSize = stepSize - MediaConstants.CONST_ONE;
            }

            for (int index = MediaConstants.INDEX_ZERO; index < stepSize; index++) {
                int delayMillis = index * MediaConstants.CONST_TEN;
                mCurrentStepSize = MediaConstants.CONST_MINUS_ONE;
                mCursorMoveHandler.postDelayed(mCursorMoveRunnable, delayMillis);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL, "mStationList or adapter");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Click event of recyclerview station name item.
     * @param position : Recyclerview item position.
     */
    private void onStationNameClick(int position) {
        TraceLog.entryLog();
        mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_STATION_NAME_CLICK_INDEX,
                position);
        mPresetClicked = Constants.CONST_FALSE;
        int callState = mRadioBrowsePmListPresenter.getPhoneCallActiveState();
        TraceLog.log(Log.INFO, TAG, LOG_CONSTANT_CALL_STATE + callState);
        if (callState == RadioConstants.CallState.NOT_ACTIVE_STATE) {
            if (mPresetInfoArrayList != null && position != MediaConstants.INVALID_POSITION) {
                if (mPresetInfoArrayList.get(position).getSourceType() == SiriusxmConstants.PRESET_SOURCE_SIRIUS) {
                    if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                        mRadioBrowsePmListPresenter.showKeySenseEntertainmentPopup();
                    } else {
                        if (mRadioBrowsePmListPresenter.requestRadioMuteState() == MediaConstants
                                .RadioMuteState.MUTE_ON) {
                            // Call to unmute the audio if it is muted.
                            mRadioBrowsePmListPresenter.changeRadioMute(MediaConstants.RadioMuteState
                                    .MUTE_OFF);
                        }
                        ChannelContent channelContent = mPresetInfoArrayList.get(position)
                                .getChannelContent();
                        if (channelContent != null) {
                            if (channelContent.isMature()) {
                                if (!mRadioBrowsePmListPresenter.getBlockExplicitPopupStatus()) {
                                    if (mAudioManager != null) {
                                        mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                                    }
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
                            } else if (channelContent.getContentType() == SiriusxmConstants.ChannelType.SPORTS
                                    && !channelContent.getChannelAvailability()) {
                                if (mAudioManager != null) {
                                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                                }
                                ServiceInterfaceManager.getInstance().getMediaHmiData()
                                        .setApplicationType(MediaConstants.ApplicationType.MEDIA_HMI);
                                tunePreset(position, true);
                            } else if (channelContent.getContentType() == SiriusxmConstants.ChannelType.LIVE
                                    && !channelContent.getChannelAvailability()) {
                                if (mAudioManager != null) {
                                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                                }
                            } else {
                                if (mAudioManager != null) {
                                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                                }
                                int status = tunePreset(position, false);
                                if (status == SiriusxmConstants.TunerResult.RESULT_SUCCESS) {
                                    mRadioBrowsePmListPresenter.setLowestIndexPreset(false);
                                    mRadioBrowsePmListPresenter.setHighlightedIndex(position);
                                    mRadioBrowsePmListPresenter.setPresetButtonPressStatus(true);
                                    mRadioBrowsePmListPresenter.setTouchedPresetItemPosition(position);
                                    int presetSelected = mPresetInfoArrayList.get(position).getPresetIndex();
                                    mRadioBrowsePmListPresenter.setHighlightedIndex(presetSelected - MediaConstants
                                            .DIGIT_ONE);
                                    highlightPresetItem();
                                    refreshPresetNowPlay();
                                    if (mRadioBrowseStateChangeNotification != null) {
                                        mRadioBrowseStateChangeNotification.switchTab(MediaConstants.TabIndex.PLAYING);
                                    } else {
                                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                                "mRadioBrowseStateChangeNotification is null");
                                    }
                                } else {
                                    TraceLog.log(Log.INFO, TAG, "tunePresetWithKey failed");
                                }
                            }
                        }
                    }
                } else if (mPresetInfoArrayList.get(position).getBand() == ITEM_INVALID) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                } else {
                    if (mAudioManager != null) {
                        mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                    }
                    if (getKeySenseMuteStatus() == RadioConstants.KeySenseMuteStatus.MUTE_ON) {
                        mRadioBrowsePmListPresenter.showKeySenseEntertainmentPopup();
                    } else {
                        if (mRadioBrowsePmListPresenter.requestRadioMuteState() == MediaConstants
                                .RadioMuteState.MUTE_ON) {
                            // Call to unmute the audio if it is muted.
                            mRadioBrowsePmListPresenter.changeRadioMute(MediaConstants.RadioMuteState
                                    .MUTE_OFF);
                        }
                        StationIdInfo stationIdInfo = mPresetInfoArrayList.get(position).getId();
                        mRadioBrowsePmListPresenter.setLowestIndexPreset(false);
                        mRadioBrowsePmListPresenter.setTouchedPresetItemPosition(position);
                        mRadioBrowsePmListPresenter.setSelectedSource(stationIdInfo.getBand());
                        int tuneStatus = mRadioBrowsePmListPresenter.tunePreset(mPresetInfoArrayList
                                .get(position).getPresetIndex(), stationIdInfo);
                        int presetSelected = mPresetInfoArrayList.get(position).getPresetIndex();
                        mRadioBrowsePmListPresenter.setHighlightedIndex(presetSelected - MediaConstants
                                .DIGIT_ONE);
                        TraceLog.log(Log.DEBUG, TAG, " onStationNameClick: index: "
                                + mPresetInfoArrayList.get(position) + "presetSelected: "
                                + mPresetInfoArrayList.get(position).getPresetIndex()
                                + "tune station status " + tuneStatus);
                        if (tuneStatus == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS) {
                            if (getFragmentManager() != null && mRadioBrowseStateChangeNotification
                                    != null) {
                                // For switching to now playing screen on back press.
                                mRadioBrowseStateChangeNotification.switchTab(MediaConstants.TabIndex
                                        .PLAYING);
                            }
                        }
                    }
                }
            } else {
                mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "unknown call state : " + callState);
            }
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Method for calling api tunePresetWithKey.
     * @param position : Preset index.
     * @param presetUnavailable : SXM preset is available or not.
     * @return status : Status of the api call.
     */
    private int tunePreset(int position, boolean presetUnavailable) {
        TraceLog.entryLog();
        int presetKey = mPresetInfoArrayList
                .get(position).getPresetKey();
        int status = mRadioBrowsePmListPresenter
                .tunePresetWithKey(presetKey, presetUnavailable);
        TraceLog.log(Log.INFO, TAG, "tunePresetWithKey "
                + presetKey + " Status: " + status);
        TraceLog.exitLog();
        return status;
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
     * @brief Method for handling widgets minus click action.
     * @param decSize : Preset decrees item size.
     */
    private void minusWidgetClickAction(int decSize) {
        if (mInitialSize > mPresetMinListSize) {
            mInitialSize = mInitialSize - decSize;
            mTextViewPresetItemCount.setText(String.valueOf(mInitialSize));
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
     * @brief Method for handling widgets plus click action.
     * @param incSize : Preset increase item size.
     */
    private void plusWidgetClickAction(int incSize) {
        if (mInitialSize < mPresetMaxListSize) {
            mInitialSize = mInitialSize + incSize;
            mTextViewPresetItemCount.setText(String.valueOf(mInitialSize));
            mRecyclerViewState = mRecyclerViewPresetList.getLayoutManager().onSaveInstanceState();
            if (mPresetInfoArrayList != null) {
                mAdapter.notifyDataOnWidgetClick(mPresetInfoArrayList);
            }
            mRecyclerViewPresetList.getLayoutManager().onRestoreInstanceState(mRecyclerViewState);
            mRadioBrowsePmListPresenter.setVisibleItemCount(mInitialSize);
            validateButtons();
            callVisibleCountChangeEvent(mInitialSize);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get current Keysense status.
     * @return int : Current Keysense status.
     */
    private int getKeySenseMuteStatus() {
        return mRadioBrowsePmListPresenter.getKeySenseMuteStatus();
    }

    /**
     * @brief Method to update plus and minus button images based on upper and lower limit
     */
    private void validateButtons() {
        TraceLog.entryLog();
        Drawable drawable = null;
        mInitialSize = mRadioBrowsePmListPresenter.getVisibleItemCount(mContext);
        mLogUtility.info(DabHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_VALIDATE_BUTTONS, mInitialSize);
        if (mInitialSize == mPresetMinListSize) {
            if (mIsEightPointFour || mIsTenPointOneL) {
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .ic_minus_disabled_40);
                mImageViewMinus.setBackground(drawable);
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .ic_plus_40);
                mImageViewPlus.setBackground(drawable);
                mLinearLayoutMinus.setSoundEffectsEnabled(false);
                mLinearLayoutPlus.setSoundEffectsEnabled(true);
                mLinearLayoutMinus.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.list_item_bt_1_bg_disabled));
            } else {
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .bg_circle_disabled_with_ic_minus_disabled);
                mImageViewMinus.setBackground(drawable);
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .selector_btn_plus);
                mImageViewPlus.setBackground(drawable);
                mLinearLayoutMinus.setSoundEffectsEnabled(false);
                mLinearLayoutPlus.setSoundEffectsEnabled(true);
                mLinearLayoutMinus.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.list_item_bt_1_bg_disabled));
            }
        } else if (mInitialSize > mPresetMinListSize && mInitialSize < mPresetMaxListSize) {
            if (mIsEightPointFour || mIsTenPointOneL) {
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .ic_minus_40);
                mImageViewMinus.setBackground(drawable);
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .ic_plus_40);
                mImageViewPlus.setBackground(drawable);
                mLinearLayoutPlus.setSoundEffectsEnabled(true);
                mLinearLayoutMinus.setSoundEffectsEnabled(true);
                mLinearLayoutMinus.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.list_item_bt_1_bg));
                mLinearLayoutPlus.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.list_item_bt_1_bg));
            } else {
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .selector_btn_minus);
                mImageViewMinus.setBackground(drawable);
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .selector_btn_plus);
                mImageViewPlus.setBackground(drawable);
                mLinearLayoutMinus.setSoundEffectsEnabled(true);
                mLinearLayoutPlus.setSoundEffectsEnabled(true);
                mLinearLayoutMinus.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.list_item_bt_1_bg));
                mLinearLayoutPlus.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.list_item_bt_1_bg));

            }

        } else if (mInitialSize == mPresetMaxListSize) {
            if (mIsEightPointFour || mIsTenPointOneL) {
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .ic_plus_disabled_40);
                mImageViewPlus.setBackground(drawable);
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .ic_minus_40);
                mImageViewMinus.setBackground(drawable);
                mLinearLayoutPlus.setSoundEffectsEnabled(false);
                mLinearLayoutMinus.setSoundEffectsEnabled(true);
                mLinearLayoutPlus.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.list_item_bt_1_bg_disabled));
            } else {
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .bg_circle_disabled_with_ic_plus_disabled);
                mImageViewPlus.setBackground(drawable);
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .selector_btn_minus);
                mImageViewMinus.setBackground(drawable);
                mLinearLayoutPlus.setSoundEffectsEnabled(false);
                mLinearLayoutMinus.setSoundEffectsEnabled(true);
                mLinearLayoutPlus.setBackground(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.list_item_bt_1_bg_disabled));
            }

        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "Invalid size");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to reload preset list on tab switching.
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        if (isAdded()) {
            // Disable the tab view
            if (mIsSevenInch) {
                setMediaTabVisibilityForDab(false);
            }
            if (isSecondaryStationPlaying(mRadioBrowsePmListPresenter.getRadioStationInfo())
                    && mAdapter != null) {
                mRadioBrowsePmListPresenter.setPresetStoredStatus(false);
                mRadioBrowsePmListPresenter.setHighlightedIndex(MediaConstants.INVALID_POSITION);
                mAdapter.setHighlightedIndex(MediaConstants.INVALID_POSITION);
                reloadPresetadapter();
            }
            // Assigning current selected fragment as browse preset fragment
            String status = "RadioPresetManagerFragment : onPageSelected "
                    + mRadioBrowsePmListPresenter.getCurrentFragment();
            TraceLog.log(Log.INFO, TAG, status);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, status);
            mRadioBrowsePmListPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PRESET_FRAGMENT);
            if (mIsSevenInch || mIsTenPointTwoFive) {
                scrollToHighlightedItem();
            } else {
                new Handler().postDelayed(this::scrollToHighlightedItem,
                        MediaConstants.PRESET_ON_PAGE_SELECTED_HANDLER_DELAY);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set the highlighted item index.
     */
    private void scrollToHighlightedItem() {
        TraceLog.entryLog();
        if (mRadioBrowsePmListPresenter.getCurrentSourceState()
                .getSourceType() != Constants.SourceType.SIRIUS_XM) {
            StationInfo stationInfo = mRadioBrowsePmListPresenter.getRadioStationInfo();
            storePresetIndex(stationInfo);
        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Source is SXM");
        }
        highlightPresetItem();
        if (!(mIsEightPointFour || mIsTenPointOneL || mIsTenPointOneP)) {
            scrollItemToTop();
        } else {
            validateButtons();
            mTextViewPresetItemCount.setText(String.valueOf(mInitialSize));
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
        storePresetIndex(stationInfo);
        highlightPresetItem();
        if (!(mIsEightPointFour || mIsTenPointOneL || mIsTenPointOneP)) {
            scrollItemToTop();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set multi page tab visibility.
     * @param visibility : Tab visibility.
     */
    private void setMediaTabVisibility(boolean visibility) {
        TraceLog.entryLog();
        if (isAdded()) {
            Fragment fragment = getParentFragment();
            if (fragment instanceof RadioBrowseFragment) {
                ((RadioBrowseFragment) fragment).setMediaTabVisibility(visibility);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set multi page tab visibility for Dab.
     * @param visibility : Tab visibility.
     */
    private void setMediaTabVisibilityForDab(boolean visibility) {
        TraceLog.entryLog();
        if (isAdded()) {
            Fragment fragment = getParentFragment();
            if (fragment instanceof DabBrowseFragment) {
                ((DabBrowseFragment) fragment).setMediaTabVisibility(visibility);
            } else {
                if (fragment instanceof RadioBrowseFragment) {
                    ((RadioBrowseFragment) fragment).setMediaTabVisibility(visibility);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to highlight preset list item in browse preset manager.
     */
    public void highlightPresetItem() {
        TraceLog.entryLog();
        int highlightIndex = mRadioBrowsePmListPresenter.getHighLightedIndex();
        mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_HIGHLIGHT_PRESET_ITEM, highlightIndex);
        if (mAdapter != null) {
            mAdapter.setHighlightedIndex(highlightIndex);
            mAdapter.notifyDataSetChanged();
        }
        TraceLog.exitLog();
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
     * @brief Method to set IRadioBrowseStateChangeNotification.
     * @param stateChangeNotification : Instance of IRadioBrowseStateChangeNotification.
     */
    public void setRadioSwitchTabListener(IRadioBrowseStateChangeNotification
                                                  stateChangeNotification) {
        mRadioBrowseStateChangeNotification = stateChangeNotification;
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
     * @brief Android life cycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        unRegisterGlobalLayoutListener();
        mFragmentLog.logOnDestroyView();
        unRegisterGlobalLayoutListener();
        if (mRecyclerViewPresetList != null) {
            if (mScrollListener != null) {
                mRecyclerViewPresetList.removeOnScrollListener(mScrollListener);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "RadioPresetManager onDestroyView mRecyclerViewPresetList");
        }
        int tabIndex = ServiceInterfaceManager.getInstance().getMediaHmiData().getTabIndex();
        if (mIsSevenInch && mPresetClicked && tabIndex == MediaConstants.TabIndex.BROWSE) {
            if (mRadioBrowsePmListPresenter.getCurrentSourceState().getSourceType()
                    == Constants.SourceType.SIRIUS_XM) {
                mRadioBrowsePmListPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SUPER_CATEGORY_FRAGMENT);
            } else {
                mRadioBrowsePmListPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
            }
            setMediaTabVisibility(true);
        }
        mPresetClicked = Constants.CONST_TRUE;
        super.onDestroyView();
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
        mRadioBrowseStateChangeNotification = null;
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
     * @brief This method is called to get channel availability.
     * @param channelNumber : Channel number for checking availability.
     * @return Boolean : Channel available or not.
     */
    public boolean getChannelAvailabilability(long channelNumber) {
        return mRadioBrowsePmListPresenter.getChannelAvailabilability(channelNumber);
    }

    /**
     * @brief Method to reload preset list adapter.
     */
    @Override
    public void reloadPresetadapter() {
        TraceLog.entryLog();
        if (mAdapter != null) {
            mAdapter.notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to set the preset fallback status.
     * @return boolean : Status of the stored preset.
     */
    public boolean getPresetFallbackStatus() {
        return mRadioBrowsePmListPresenter.getPresetFallbackStatus();
    }

    /**
     * @brief Method to refresh preset adapter with updated list.
     */
    @Override
    public void reloadPresetList() {
        TraceLog.entryLog();
        mPresetInfoArrayList = mRadioBrowsePmListPresenter.getPresetList();
        if (mPresetInfoArrayList != null) {
            mAdapter.updatePresetList(mPresetInfoArrayList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to navigate sxm screens while notification click.
     * @param screen : Screen name of sxm.
     */
    @Override
    public void sxmScreenNavigationEvent(String screen) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "sxmScreenNavigationEvent in mixed preset" + screen);
        switch (screen) {
            case SiriusxmConstants.Screen.NOW_PLAYING:
            case SiriusxmConstants.Screen.DIRECT_TUNER:
            case SiriusxmConstants.Screen.LINEAR_TUNER:
            case SiriusxmConstants.Screen.RECOMMENDED:
            case SiriusxmConstants.Screen.DIAL_PHONE:
            case SiriusxmConstants.Screen.MANAGE_TEAMS_NOTIFICATION:
            case SiriusxmConstants.Screen.MANAGE_ARTIST_NOTIFICATION:
                if (mSiriusxmBlockExplicitModalPopup != null) {
                    mSiriusxmBlockExplicitModalPopup.dismissPopup();
                }
                if (mSiriusxmVehicleFavoriteModalFragment != null
                        && mSiriusxmVehicleFavoriteModalFragment.isAdded()) {
                    mSiriusxmVehicleFavoriteModalFragment.dismiss();
                }
                break;

            default:
                break;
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
        presetContent.getChannelContent().setContentType(channelContent.getContentType());
        presetContent.getChannelContent().setIsMature(channelContent.isMature());
        if (item == SiriusxmConstants.VehicleFavType.CHANNEL) {
            presetContent.getChannelContent().setSelectedCategory(SiriusxmConstants.VehicleFavType.CHANNEL);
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
            presetContent.getChannelContent().setSelectedCategory(SiriusxmConstants.VehicleFavType.HOME_TEAM);
        } else if (item == SiriusxmConstants.VehicleFavType.AWAY_TEAM) {
            presetContent.getChannelContent().setChannelNum(channelContent.getChannelNum());
            presetContent.getChannelContent().setWSID(channelContent.getWSID());
            presetContent.getChannelContent().setChannelName(channelContent.getAwayTeamAbvn());
            presetContent.getChannelContent().setChannelLogo(channelContent.getAwayTeamLogo());
            presetContent.getChannelContent().setHomeTeamId(channelContent.getAwayTeamId());
            presetContent.getChannelContent().setHomeTeamLeague(channelContent.getAwayTeamLeague());
            presetContent.getChannelContent().setHomeTeamKey(channelContent.getAwayTeamKey());
            presetContent.getChannelContent().setSelectedCategory(SiriusxmConstants.VehicleFavType.AWAY_TEAM);
        } else {
            mLogUtility.info(DabHmiLogIds.DAB_ELSE_CASE_LOG_CONSTANT,
                    "Invalid item");
        }
        presetContent.setSourceType(SiriusxmConstants.PRESET_SOURCE_SIRIUS);
        int storeStatus;
        storeStatus = mRadioBrowsePmListPresenter.storeMixedPreset(mLongPressItemIndex, presetContent);
        TraceLog.log(Log.INFO, TAG, " onItemSelected storeStatus: " + storeStatus);
        if (storeStatus == SiriusxmConstants.ApiResult.RESULT_SUCCESS) {
            mRadioBrowsePmListPresenter.setLowestIndexPreset(false);
            mRadioBrowsePmListPresenter.setHighlightedIndex(mLongPressItemIndex - MediaConstants.CONST_ONE);
            mRadioBrowsePmListPresenter.setTouchedPresetItemPosition(mLongPressItemIndex - MediaConstants.CONST_ONE);
            mRadioBrowsePmListPresenter.setPresetButtonPressStatus(true);
        }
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
     * @brief Method to refresh the preset content when tuning a new channel.
     */
    @Override
    public void refreshPresetContents() {
        TraceLog.entryLog();
        highlightPresetItem();
        TraceLog.exitLog();
    }

    /**
     * @brief Function to register globalLayout listener
     */
    private void registerGlobalLayoutListener() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR, mIsGlobalListenerRegistered);
        if (mGlobalLayoutListener != null && mRecyclerViewPresetList != null && !mIsGlobalListenerRegistered) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR_ALIVE,
                        "RadioPresetManagerFragment");
                mViewTreeObserver.addOnGlobalLayoutListener(mGlobalLayoutListener);
            } else {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR_NEW,
                        "RadioPresetManagerFragment");
                mViewTreeObserver = mRecyclerViewPresetList.getViewTreeObserver();
                mViewTreeObserver.addOnGlobalLayoutListener(mGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_TRUE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "RadioPresetManagerFragment SrcSltFrag:registerGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to unregister globalLayout listener
     */
    private void unRegisterGlobalLayoutListener() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_RGTR_LAYOUT_LSNR, mIsGlobalListenerRegistered);
        if (mGlobalLayoutListener != null && mRecyclerViewPresetList != null) {
            if (mViewTreeObserver != null && mViewTreeObserver.isAlive()) {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_LAYOUT_LSNR_ALIVE,
                        "RadioPresetManagerFragment");
                mViewTreeObserver.removeOnGlobalLayoutListener(mGlobalLayoutListener);
            } else {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_LAYOUT_LSNR_NEW,
                        "RadioPresetManagerFragment");
                mViewTreeObserver = mRecyclerViewPresetList.getViewTreeObserver();
                mViewTreeObserver.removeOnGlobalLayoutListener(mGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_FALSE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "RadioPresetManagerFragment SrcSltFrag:unregisterGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to refresh the mixed preset..
     */
    public void refreshPresetNowPlay() {
        new Handler().post(() -> {
            MixedPresetFragment.IRefreshPresetItem refreshPresetItem = MixedPresetFragment
                    .getRefreshPresetItem();
            if (refreshPresetItem != null) {
                refreshPresetItem.onPresetItemTuned();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "changeListener is null");
            }
        });
    }
}