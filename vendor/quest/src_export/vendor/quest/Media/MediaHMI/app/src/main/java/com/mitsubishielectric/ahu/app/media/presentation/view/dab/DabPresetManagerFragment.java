/**
 * @file        DabPresetManagerFragment.java
 * @brief       This file contains the implementation of the DAB Preset list fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Roshan K
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.dab;

import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ONE;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.INVALID_POSITION;
import static com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants.ITEM_INVALID;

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
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.SimpleItemAnimator;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.DabHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaStringConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.IRadioPresetManagerPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.radio.RadioPresetManagerPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.dab.adapters.DabPresetManagerListsAdapter;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRadioBrowseStateChangeNotification;
import com.mitsubishielectric.ahu.app.media.presentation.view.listener.IRecyclerViewClickListener;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.IRadioPresetManagerView;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.MixedPresetFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.radio.manager.RadioPresetLinearLayoutManager;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonControlConstants;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationIdInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Implementation for DabPresetManagerFragment class.
 *        DabPresetManagerFragment contains the implementation
 *        DabPresetManagerView required to fulfill the fragment.
 */
public class DabPresetManagerFragment extends MediaBaseFragment
        implements IRadioPresetManagerView, View.OnClickListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, IRecyclerViewClickListener, View.OnTouchListener,
        View.OnScrollChangeListener, IRootUpdater, ScrollBarFragment.ScrollFragmentInteractionListener {

    /**
     * Variable to store object of ScrollFragment for scrolling.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Variable to store object of RecyclerView for showing list.
     */
    private FastScrollRecyclerView mRecyclerViewPresetList;

    /**
     * Variable to store object of DabPresetManagerListsAdapter.
     */
    private DabPresetManagerListsAdapter mAdapter;

    /**
     * Variable to store object of IRadioPresetManagerPresenter.
     */
    private IRadioPresetManagerPresenter mRadioBrowsePmListPresenter;

    /**
     * Variable to store the number of items in List.
     */
    private List<PresetInfo> mPresetInfoArrayList = new ArrayList<>();

    /**
     * Variable to store object of LinearLayoutManager for recyclerview.
     */
    private LinearLayoutManager mLinearLayoutManager;

    /**
     * Variable to store Scroll View Container;
     */
    private LinearLayout mScrollViewContainer;

    /**
     * Variable to keep the object of ImageView for plus image.
     */
    private ImageView mImageViewPlus;

    /**
     * Variable to keep the object of ImageView for minus image
     */
    private ImageView mImageViewMinus;

    /**
     * Variables to store object of TextView for show the frequency counts.
     */
    private TextView mTextViewPresetItemCount;

    /**
     * Variable to store the object of textview
     */
    private TextView mTvPresetCountTitle;

    /**
     * Variable to keep the object of Linear layout parent for minus image.
     */
    private LinearLayout mLinearLayoutMinus;

    /**
     * Variable to keep the object of Linear layout for parent plus image.
     */
    private LinearLayout mLinearLayoutPlus;

    /**
     * For saving recycler view state.
     */
    private Parcelable mRecyclerViewState;

    /**
     * Variable to store bounce view event listener for intercept touch event.
     */
    private BounceViewListener mBounceViewListener;


    /**
     * Variable to store ScrollFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * Int Variable to store the displacement value for scroll bar.
     */
    private int mScrollDisplacement;

    /**
     * Variable to store status which is press preset trash icon;
     */
    private boolean mIsPressTrash = false;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable hold value 4 for showing the list.
     */
    private int mInitialSize = MediaConstants.CONST_ZERO;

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
     * Variable to store IRadioBrowseStateChangeNotification.
     */
    private IRadioBrowseStateChangeNotification mRadioBrowseStateChangeNotification;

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
     * Instance of Context
     */
    private Context mContext;

    /**
     * Variable to hold OnGlobalLayoutListener object for vertical scrollbar initialisation.
     */
    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener = () -> {
        if ((getContext() != null && mRecyclerViewPresetList != null && isAdded())
                && (MediaUtils.isTenPointOneL(getContext())
                || MediaUtils.isEightPointFour(getContext()))) {
            mScroll.initialize((int) getContext().getResources().getDimension(
                    R.dimen.dab_list_item_height), mScrollDisplacement,
                    mRecyclerViewPresetList);
        } else {
            if (getContext() != null && mRecyclerViewPresetList != null && mListPageScrollerFragment != null) {
                mListPageScrollerFragment.initialize(mRecyclerViewPresetList.getHeight());
            }
        }
    };

    /**
     * @brief Constructor of DabPresetManagerFragment.
     */
    public DabPresetManagerFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRadioBrowsePmListPresenter = new RadioPresetManagerPresenterImpl(this);
        initBaseFragment(mRadioBrowsePmListPresenter);
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater : Object of LayoutInflater.
     * @param  container : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return View : Return object of View.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_dab_browse_pm_list, container,
                false);
        mContext = view.getContext();
        initializeUi(view);
        mListPageScrollerFragment = new ListPageScrollerFragment();
        getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar,
                mListPageScrollerFragment).commitAllowingStateLoss();
        mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        mPresetInfoArrayList.clear();
        mPresetInfoArrayList = mRadioBrowsePmListPresenter.getPresetList();
        StationInfo stationInfo = mRadioBrowsePmListPresenter.getRadioStationInfo();
        storePresetIndex(stationInfo);

        if (ScreenResolution.getInstance(getContext()).getScreenSize()
                == CommonControlConstants.ScreenSize.TEN_POINT_ONE
                || ScreenResolution.getInstance(getContext()).getScreenSize()
                == CommonControlConstants.ScreenSize.EIGHT_POINT_FOUR) {

            ((SimpleItemAnimator) mRecyclerViewPresetList.getItemAnimator()).setSupportsChangeAnimations(false);
            mBounceViewListener = BounceViewHelper.addRecyclerView(mRecyclerViewPresetList, false);
            mScroll = new ScrollBarFragment();

            mScrollListener =  new RecyclerView.OnScrollListener()  {
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    super.onScrolled(recyclerView, dx, dy);
                    mScrollDisplacement = mScroll.onScrollComplete(mRecyclerViewPresetList);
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
                        mAdapter.setCursorVisibility(MediaConstants.CONST_FALSE);
                    }
                    return mBounceViewListener.onTouchView(recyclerView, event);
                }
            });
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar, mScroll)
                    .commitAllowingStateLoss();
            mScroll.addScrollFragmentInteractionListener(this);
            mRecyclerViewPresetList.getViewTreeObserver().addOnGlobalLayoutListener(
                    new ViewTreeObserver.OnGlobalLayoutListener() {
                        /**
                         * @brief Method initializes the Common Control scroll bar component.
                         */
                        @Override
                        public void onGlobalLayout() {
                            if (mRecyclerViewPresetList != null) {
                                int initialPosition = mRecyclerViewPresetList.computeVerticalScrollOffset();
                                if (mAdapter != null && isAdded()) {
                                    if (mScrollDisplacement > 0) {
                                        mScroll.initialize((int) getActivity().getResources().getDimension(
                                                R.dimen.dab_list_item_height), mScrollDisplacement,
                                                 mRecyclerViewPresetList);
                                    } else {
                                        mScroll.initialize((int) getActivity().getResources().getDimension(
                                                 R.dimen.dab_list_item_height), initialPosition,
                                                  mRecyclerViewPresetList);
                                        mScrollDisplacement = initialPosition;
                                    }
                                    mRecyclerViewPresetList.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                                }
                            }
                        }

                    });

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

        } else {
            mListPageScrollerFragment = new ListPageScrollerFragment();
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.frame_layout_scroll_bar, mListPageScrollerFragment)
                    .commitAllowingStateLoss();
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
        }

        if (mPresetInfoArrayList != null && !mPresetInfoArrayList.isEmpty()) {
            mAdapter = new DabPresetManagerListsAdapter(getContext(), this,
                    mPresetInfoArrayList, this);
            mRecyclerViewPresetList.setAdapter(mAdapter);
            mScrollViewContainer.setVisibility(View.VISIBLE);
        }

        highlightPresetItem();
        BounceViewHelper.addRecyclerView(mRecyclerViewPresetList);
        TraceLog.exitLog();
        return view;
    }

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

    /**
     * @brief Fragment Lifecycle method onResume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        registerGlobalLayoutListener();
        mAudioManager = (AudioManager) getContext().getSystemService(Context.AUDIO_SERVICE);
        highlightPresetItem();
        if (getActivity() != null && MediaUtils.isSeven(getContext())) {
            setMediaTabVisibility(false);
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
    }

    /**
     * @brief Initialize the widgets.
     * @param view : Object of View.
     */
    private void initializeUi(View view) {
        TraceLog.entryLog();
        TextView textPresetManagerTitle = view.findViewById(R.id.text_view_pm_title);
        textPresetManagerTitle.setText(MediaUtils.getStringFromResource(view.getContext(),
                hmi.common.resources.R.string.media_textview_browse_category_presets));
        mRecyclerViewPresetList = view.findViewById(R.id.recycler_view_pm_list);
        LinearLayout linearBackPress = view.findViewById(R.id.linear_layout_back_press);
        mScrollViewContainer = view.findViewById(R.id.linear_layout_right_bar_container);
        linearBackPress.setOnClickListener(this);
        mLinearLayoutManager = new RadioPresetLinearLayoutManager(getActivity());
        mRecyclerViewPresetList.setLayoutManager(mLinearLayoutManager);
        // Making highlighted item to zero
        mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        if (MediaUtils.isEightPointFour(getContext()) || MediaUtils.isTenPointOneL(getContext())) {
            mImageViewPlus = view.findViewById(R.id.image_view_plus);
            mImageViewMinus = view.findViewById(R.id.image_view_minus);
            mTextViewPresetItemCount = view.findViewById(R.id.text_chennal_count);
            mTvPresetCountTitle = view.findViewById(R.id.tv_preset_count_title);
            mLinearLayoutMinus = view.findViewById(R.id.linear_layout_image_view_minus);
            mLinearLayoutPlus = view.findViewById(R.id.linear_layout_image_view_plus);
            mTvPresetCountTitle.setText(MediaUtils.getStringResource(view.getContext(),
                    hmi.common.resources.R.string.radio_amfm_textview_text_number_of_preset_showns));
            mInitialSize = mRadioBrowsePmListPresenter.getVisibleItemCount(mContext);
            mMarketArea = mRadioBrowsePmListPresenter.getMarketType();
            mPresetMinListSize = MediaUtils.getMixedPresetCount(mMarketArea, getActivity());
            mPresetMaxListSize = MediaUtils.getMixedPresetItemCount(mMarketArea, getActivity());
            mTextViewPresetItemCount.setText(String.valueOf(mInitialSize));
            mLinearLayoutMinus.setOnClickListener(this);
            mLinearLayoutPlus.setOnClickListener(this);
            validateButtons();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method will return status if preset is store.
     * @param presetStatus : Preset status.
     */
    @Override
    public void onPresetChanged(int presetStatus) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_FRAGMENT_PRESET_CHANGED, presetStatus);
        mRecyclerViewState = mRecyclerViewPresetList.getLayoutManager().onSaveInstanceState();
        mPresetInfoArrayList = mRadioBrowsePmListPresenter.getPresetList();
        mRecyclerViewPresetList.getLayoutManager().onRestoreInstanceState(mRecyclerViewState);
        if (mPresetInfoArrayList != null) {
            mAdapter.notifyDataOnDelete(mPresetInfoArrayList);
        }
        mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "mPresetInfoArrayList");
        highlightPresetItem();

        //For getting the trashed preset item position.
        presetStatus--;
        int highlightPosition = mRadioBrowsePmListPresenter.getHighLightedIndex();
        if (mIsPressTrash && highlightPosition == presetStatus) {
            mIsPressTrash = false;
            mRadioBrowsePmListPresenter.setHighlightedIndex(INVALID_POSITION);
        }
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
     * @brief Method to get selected preset index
     * @return int : Index of selected preset.
     */
    @Override
    public int getHighLightedIndex() {
        return mRadioBrowsePmListPresenter.getHighLightedIndex();
    }

    /**
     * @brief Method to check current station is in preset list and
     *        set highlighted index in DabHmiData.
     * @param stationInfo : Object of StationInfo class.
     */
    private void storePresetIndex(StationInfo stationInfo) {
        TraceLog.entryLog();
        List<PresetInfo> presetInfoList;
        int isHighlightedSet = CONST_ZERO;
        presetInfoList = mRadioBrowsePmListPresenter.getPresetList();
        if (presetInfoList != null && stationInfo != null) {
            for (int index = CONST_ZERO; index < presetInfoList.size(); index++) {
                if ((presetInfoList.get(index) != null)
                        && (presetInfoList.get(index).getFrequency() == (stationInfo
                                .getFrequency()))) {
                    isHighlightedSet = CONST_ONE;
                    break;
                }
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "StationInfo and Preset List null");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "stationInfo");
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "presetInfoList");
        }
        if (isHighlightedSet == CONST_ZERO) {
            mRadioBrowsePmListPresenter.setHighlightedIndex(ITEM_INVALID);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to fetch highlighted index from DabHmiData and
     *        scroll the item to top in preset manager list.
     */
    private void scrollItemToTop() {
        TraceLog.entryLog();
        int currentIndexPosition = mRadioBrowsePmListPresenter.getHighLightedIndex();
        int maxPresetIndexScrolled = mPresetMaxListSize - MediaConstants.CONST_TWO;
        if (mRecyclerViewPresetList != null) {
            if (currentIndexPosition != ITEM_INVALID) {
                if (currentIndexPosition >= maxPresetIndexScrolled) {
                    mRecyclerViewPresetList.post(() ->
                        mRecyclerViewPresetList.scrollToPosition(maxPresetIndexScrolled + MediaConstants.CONST_ONE));
                } else  {
                    mRecyclerViewPresetList.post(() ->
                        mRecyclerViewPresetList.scrollToPosition(currentIndexPosition));
                }
            } else {
                mRecyclerViewPresetList.post(() ->
                    mRecyclerViewPresetList.scrollToPosition(currentIndexPosition));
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
        mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_FRAGMENT_BEFORE_SCROLL_FREQ,
                stationInfo.toString());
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
        if (MediaUtils.isEightPointFour(getContext())
                || MediaUtils.isTenPointOneL(getContext())) {
            if (isAdded()) {
                if (mLinearLayoutManager.findLastVisibleItemPosition()
                        - mLinearLayoutManager.findFirstVisibleItemPosition()
                        == mRecyclerViewPresetList.getAdapter().getItemCount() - 1) {
                    mRecyclerViewPresetList.smoothScrollToPosition(position);
                } else {
                    mRecyclerViewPresetList.scrollToPosition(position);
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
            }
        } else {
            mRecyclerViewPresetList.stopScroll();
            mRecyclerViewPresetList.scrollBy(MediaConstants.CONST_ZERO, position);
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
        if ((viewId == R.id.linear_layout_back_press) && getFragmentManager() != null) {
            // Assigning current selected fragment as browse fragment
            mRadioBrowsePmListPresenter.setCurrentFragment(MediaConstants.FragmentsTag.BROWSE_FRAGMENT);
            getFragmentManager().popBackStack();
            mRadioBrowseStateChangeNotification.popFragment(
                    RadioConstants.LastModeBrowseFragment.RADIO_BROWSE_FRAGMENT, RadioConstants.INVALID_VALUE);
        } else if (viewId == R.id.linear_layout_image_view_minus) {
            onMinusWidgetClick();
        } else if (viewId == R.id.linear_layout_image_view_plus) {
            onPlusWidgetClick();
        } else {
            TraceLog.log(Log.INFO, TAG, "Not executed if...");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Click event of Recyclerview item.
     * @param view : Object of View.
     * @param position : Item position.
     */
    @Override
    public void onClick(View view, int position) {
        TraceLog.entryLog();
        int viewId = view.getId();
        if (viewId == R.id.linear_layout_pm_list_items_info) { // Event of recyclerview station name item
            onStationNameClick(position);
        } else if (viewId == R.id.image_view_trash || viewId == R.id.linear_layout_delete_container) {
            if (view.getTag() != null) {
                if (view.getTag().equals(MediaStringConstants.DISABLED_TRASH)) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                }
            } else if (position != MediaConstants.INVALID_POSITION) {
                mRadioBrowsePmListPresenter.deletePreset(mPresetInfoArrayList.get(position)
                        .getPresetIndex());
                mIsPressTrash = true;
            } else {
                TraceLog.log(Log.INFO, TAG, "Get tag Null");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Default method invoked");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Long click event of Recyclerview item.
     * @param view : Object of View.
     * @param position : Item position.
     */
    @Override
    public void onLongClick(View view, int position) {
        TraceLog.entryLog();
        if (view.getId() == R.id.linear_layout_pm_list_items_info) {
            StationInfo stationInfo = mRadioBrowsePmListPresenter.getRadioStationInfo();
            if (stationInfo != null) {
                mRadioBrowsePmListPresenter.storePreset(mPresetInfoArrayList.get(position)
                        .getPresetIndex(), stationInfo, MediaConstants.ICON);
                int presetSelected = mPresetInfoArrayList.get(position).getPresetIndex();
                mRadioBrowsePmListPresenter.setHighlightedIndex(presetSelected - MediaConstants.CONST_ONE);
                mRadioBrowsePmListPresenter.setHighlightedIndex(position);
                int presetIndex = mPresetInfoArrayList.get(position).getPresetIndex();
                TraceLog.log(Log.INFO, TAG, "onLongClick: index : " + presetIndex + " Station info "
                        + stationInfo.getStationName() + " "
                        + stationInfo.getStationShortName());
                mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_FRAGMENT_ON_LONG_CLICK,
                        presetIndex);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "stationInfo is null");
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method for widgets minus image click event.
     */
    private void onMinusWidgetClick() {
        TraceLog.entryLog();
        minusWidgetClickAction(MediaUtils.getMixedPresetCount(mMarketArea, getActivity()));
        TraceLog.exitLog();
    }

    /**
     * @brief Method for actions to execute when minus button is clicked.
     * @param decSize : Preset item size decrement value.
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
        TraceLog.exitLog();
    }

    /**
     * @brief Method for actions to execute when plus button is clicked.
     * @param incSize : Preset item size increment value.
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
     * @brief Method to update plus and minus button images based on upper and lower limit
     */
    private void validateButtons() {
        TraceLog.entryLog();
        Drawable drawable = null;
        mInitialSize = mRadioBrowsePmListPresenter.getVisibleItemCount(mContext);
        mLogUtility.info(DabHmiLogIds.RADIO_PRESET_MANAGER_FRAGMENT_VALIDATE_BUTTONS, mInitialSize);
        if (mInitialSize == mPresetMinListSize) {
            if (MediaUtils.isEightPointFour(getContext()) || MediaUtils.isTenPointOneL(getContext())) {
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .ic_minus_disabled_40);
                mImageViewMinus.setBackground(drawable);
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .ic_plus_40);
                mImageViewPlus.setBackground(drawable);
                mImageViewMinus.setSoundEffectsEnabled(false);
                mLinearLayoutMinus.setBackground(MediaUtils.getImageResource(getContext(),
                        hmi.common.resources.R.drawable.list_item_bt_1_bg_disabled));
            } else {
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .bg_circle_disabled_with_ic_minus_disabled);
                mImageViewMinus.setBackground(drawable);
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .selector_btn_plus);
                mImageViewPlus.setBackground(drawable);
                mLinearLayoutMinus.setSoundEffectsEnabled(false);
                mLinearLayoutMinus.setBackground(MediaUtils.getImageResource(getContext(),
                        hmi.common.resources.R.drawable.list_item_bt_1_bg_disabled));
            }
            mImageViewMinus.setSoundEffectsEnabled(false);
        } else if (mInitialSize > mPresetMinListSize && mInitialSize < mPresetMaxListSize) {
            if (MediaUtils.isEightPointFour(getContext()) || MediaUtils.isTenPointOneL(getContext())) {
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .ic_minus_40);
                mImageViewMinus.setBackground(drawable);
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .ic_plus_40);
                mImageViewPlus.setBackground(drawable);
                mImageViewPlus.setSoundEffectsEnabled(true);
                mImageViewMinus.setSoundEffectsEnabled(true);
                mLinearLayoutMinus.setBackground(MediaUtils.getImageResource(getContext(),
                        hmi.common.resources.R.drawable.list_item_bt_1_bg));
                mLinearLayoutPlus.setBackground(MediaUtils.getImageResource(getContext(),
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
                mLinearLayoutMinus.setBackground(MediaUtils.getImageResource(getContext(),
                        hmi.common.resources.R.drawable.list_item_bt_1_bg));
                mLinearLayoutPlus.setBackground(MediaUtils.getImageResource(getContext(),
                        hmi.common.resources.R.drawable.list_item_bt_1_bg));

            }

        } else if (mInitialSize == mPresetMaxListSize) {
            if (MediaUtils.isEightPointFour(getContext()) || MediaUtils.isTenPointOneL(getContext())) {
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .ic_plus_disabled_40);
                mImageViewPlus.setBackground(drawable);
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .ic_minus_40);
                mImageViewMinus.setBackground(drawable);
                mImageViewPlus.setSoundEffectsEnabled(false);
                mLinearLayoutPlus.setBackground(MediaUtils.getImageResource(getContext(),
                        hmi.common.resources.R.drawable.list_item_bt_1_bg_disabled));
            } else {
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .bg_circle_disabled_with_ic_plus_disabled);
                mImageViewPlus.setBackground(drawable);
                drawable = MediaUtils.getImageResource(getContext(), hmi.common.resources.R.drawable
                        .selector_btn_minus);
                mImageViewMinus.setBackground(drawable);
                mLinearLayoutPlus.setSoundEffectsEnabled(false);
                mLinearLayoutPlus.setBackground(MediaUtils.getImageResource(getContext(),
                        hmi.common.resources.R.drawable.list_item_bt_1_bg_disabled));
            }

        } else {
            mLogUtility.warn(MediaHmiLogIds.RADIO_HMI_WARN_LOG, "Invalid value");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief  Touch event listener for recycler view.
     * @param  view : Which is indicate the click recycler view.
     * @param  motionEvent : It will tell the motion of touch.
     * @return boolean : Status of receiving rest of the events.
     */
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
            onTouch(mSelectedItemPosition);
        }
        return false;
    }

    /**
     * @brief Touch event of Recyclerview item.
     * @param highlightPosition : Highlight item position.
     */
    @Override
    public void onTouch(int highlightPosition) {
        mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_FRAGMENT_ON_TOUCH,
                highlightPosition);
        if (mLinearLayoutManager != null && mAdapter != null) {
            View itemView = mLinearLayoutManager.findViewByPosition(highlightPosition);
            mAdapter.updateHighlight(itemView);
            // Making first time scrolled false.
            mIsFirstTimeScrolled = false;
            // Making highlighted item to zero
            mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        } else {
            mLogUtility.warn(DabHmiLogIds.DAB_PRESET_MANAGER_FRAGMENT_ON_TOUCH_FAILED);
        }
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        super.onTuneKnobBrowseEnter();
        TraceLog.entryLog();
        // Checking whether the current fragment is visible or not.
        if (mRadioBrowsePmListPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.PRESET_FRAGMENT && mIsFirstTimeScrolled) {
            // Event of browse enter key press.
            TraceLog.log(Log.INFO, TAG, "Tune knob browse enter action in radio preset");
            mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_FRAGMENT_TUNE_BROWSE_ENTER_ACTION);
            // Event of selecting the item.
            onStationNameClick(mSelectedItemPosition);
        } else {
            // Event of browse enter key press.
            TraceLog.log(Log.INFO, TAG, "Tune knob browse enter action not required:"
                    + mRadioBrowsePmListPresenter.getCurrentFragment());
            mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_FRAGMENT_TUNE_ENTER_ACTION_NOT_REQ);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        super.onTuneKnobScrolledRight(stepSize);
        TraceLog.entryLog();
        // Checking whether the current fragment is visible or not.
        if (mRadioBrowsePmListPresenter.getCurrentFragment() == MediaConstants.FragmentsTag.PRESET_FRAGMENT) {
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action in radio preset");
            mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION);
            // Change the selected list item position up.
            changeListItemPositionUp(stepSize);
        } else {
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action not required:"
                    + mRadioBrowsePmListPresenter.getCurrentFragment());
            mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_FRAGMENT_TUNE_SCROLL_RIGHT_ACTION_NOT_REQ);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        super.onTuneKnobScrolledLeft(stepSize);
        TraceLog.entryLog();
        // Checking whether the current fragment is visible or not.
        if (mRadioBrowsePmListPresenter.getCurrentFragment() == MediaConstants.FragmentsTag.PRESET_FRAGMENT) {
            // Event of scroll left.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action in radio preset");
            mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_FRAGMENT_TUNE_SCROLL_LEFT_ACTION);
            // Change the selected list item position down.
            changeListItemPositionDown(stepSize);
        } else {
            // Event of scroll left.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action not required:"
                    + mRadioBrowsePmListPresenter.getCurrentFragment());
            mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_FRAGMENT_TUNE_SCROLL_LEFT_ACTION_NOT_REQ);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Ondestroy view
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        if (ScreenResolution.getInstance(getContext()).getScreenSize()
                != CommonControlConstants.ScreenSize.TEN_POINT_TWO_FIVE_INCH) {
            setMediaTabVisibility(true);
        }
        unRegisterGlobalLayoutListener();
        if (mRecyclerViewPresetList != null) {
            if (mScrollListener != null) {
                mRecyclerViewPresetList.removeOnScrollListener(mScrollListener);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DabPresetManager onDestroyView mRecyclerViewPresetList");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionUp(int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_FRAGMENT_CHANGE_LIST_ITEM_POSITION_UP,
                stepSize);
        TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action not required:"
                + mRadioBrowsePmListPresenter.getCurrentFragment());
        if (!mPresetInfoArrayList.isEmpty() && mAdapter != null) {
            if (mSelectedItemPosition < mLinearLayoutManager.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mLinearLayoutManager.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mLinearLayoutManager.findFirstVisibleItemPosition();
            } else {
                mSelectedItemPosition = mSelectedItemPosition + stepSize;
                if (mSelectedItemPosition > mPresetInfoArrayList.size() - MediaConstants.CONST_ONE) {
                    mSelectedItemPosition = mPresetInfoArrayList.size() - MediaConstants.CONST_ONE;
                }
            }
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mRecyclerViewPresetList.post(() -> {
                mRecyclerViewPresetList.scrollToPosition(mSelectedItemPosition);
                updateSelectedListItem(mSelectedItemPosition);
            });
        } else {
            TraceLog.log(Log.INFO, TAG, "list item selection not updated");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionDown(int stepSize) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_FRAGMENT_CHANGE_LIST_ITEM_POSITION_DOWN,
                stepSize);
        if (!mPresetInfoArrayList.isEmpty() && mAdapter != null) {
            if (mSelectedItemPosition < mLinearLayoutManager.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mLinearLayoutManager.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mLinearLayoutManager.findLastVisibleItemPosition();
            } else {
                mSelectedItemPosition = mSelectedItemPosition - stepSize;
                if (mSelectedItemPosition < MediaConstants.CONST_ZERO) {
                    mSelectedItemPosition = MediaConstants.CONST_ZERO;
                }
            }
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mRecyclerViewPresetList.post(() -> {
                mRecyclerViewPresetList.scrollToPosition(mSelectedItemPosition);
                updateSelectedListItem(mSelectedItemPosition);
            });
        } else {
            TraceLog.log(Log.INFO, TAG, "list item selection not updated");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Click event of recyclerview station name item.
     * @param position : Recyclerview item position.
     */
    private void onStationNameClick(int position) {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_FRAGMENT_STATION_NAME_CLICK_INDEX,
                position);
        if (mPresetInfoArrayList != null && position != MediaConstants.INVALID_POSITION) {
            if (mPresetInfoArrayList.get(position).getBand() == ITEM_INVALID) {
                mRadioBrowsePmListPresenter.playConfirmationTone(MediaConstants.ConfirmationTones
                        .CONFIRMATION_TONE_TWO);
            } else {
                mRadioBrowsePmListPresenter.requestRadioMuteState();
                StationIdInfo stationIdInfo = mPresetInfoArrayList.get(position).getId();
                mRadioBrowsePmListPresenter.setLowestIndexPreset(false);
                mRadioBrowsePmListPresenter.setTouchedPresetItemPosition(position);
                mRadioBrowsePmListPresenter.setSelectedSource(stationIdInfo.getBand());
                int tuneStatus = mRadioBrowsePmListPresenter
                        .tunePreset(mPresetInfoArrayList.get(position)
                                .getPresetIndex(), stationIdInfo);
                int presetSelected = mPresetInfoArrayList.get(position)
                        .getPresetIndex();
                TraceLog.log(Log.INFO, TAG, "tune_station_status " + tuneStatus);
                mRadioBrowsePmListPresenter.setHighlightedIndex(presetSelected - MediaConstants.CONST_ONE);
                TraceLog.log(Log.INFO, TAG, " onStationNameClick: index: "
                        + mPresetInfoArrayList.get(position) + "presetSelected: "
                        + mPresetInfoArrayList.get(position).getPresetIndex());
                // For switching to now playing screen on back press.
                if (tuneStatus == RadioConstants.TunerResult.TUNER_RESULT_SUCCESS
                        && (getFragmentManager() != null)
                        && (mRadioBrowseStateChangeNotification != null)) {
                    mRadioBrowseStateChangeNotification.switchTab(MediaConstants.TabIndex.PLAYING);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to highlight preset list item in browse preset manager.
     */
    private void highlightPresetItem() {
        TraceLog.entryLog();
        mLogUtility.info(DabHmiLogIds.DAB_PRESET_MANAGER_FRAGMENT_HIGHLIGHT_PRESET_ITEM);
        if (mAdapter != null) {
            mAdapter.setHighlightedIndex(mRadioBrowsePmListPresenter.getHighLightedIndex());
            mAdapter.notifyDataSetChanged();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to highlight preset list item in browse preset manager.
     * @param position : Position of selected item.
     */
    private void updateSelectedListItem(int position) {
        if (mAdapter != null) {
            mAdapter.updateSelectedListItem(position);
        }
    }

    /**
     * @brief Method to reload preset list on tab switching.
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        if (getContext() != null && MediaUtils.isSeven(getContext())) {
            setMediaTabVisibility(false);
        }
        // Assigning current selected fragment as browse preset fragment
        mRadioBrowsePmListPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PRESET_FRAGMENT);
        // Removing the highlighted position
        updateSelectedListItem(MediaConstants.INVALID_POSITION);
        // Making first time scrolled false.
        mIsFirstTimeScrolled = false;
        // Making highlighted item to zero
        mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        highlightPresetItem();
        if (MediaUtils.isSeven(getContext()) || MediaUtils.isTenPointTwoFive(getContext())) {
            scrollItemToTop();
        } else {
            validateButtons();
            mTextViewPresetItemCount.setText(String.valueOf(mInitialSize));
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set IDabBrowseStateChangeNotification.
     * @param stateChangeNotification : Instance of IDabBrowseStateChangeNotification.
     */
    public void setDabSwitchTabListener(IRadioBrowseStateChangeNotification
                                                  stateChangeNotification) {
        mRadioBrowseStateChangeNotification = stateChangeNotification;
    }


    /**
     * @brief Method to notify value from DabPresetManagerListsAdapter.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        if (isAdded() && mAdapter != null) {
            mAdapter.notifyDataSetChanged();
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
            if (fragment instanceof DabBrowseFragment) {
                ((DabBrowseFragment) fragment).setMediaTabVisibility(visibility);
            }
        }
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
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR_ALIVE, "DabPresetManagerFragment");
                mViewTreeObserver.addOnGlobalLayoutListener(mGlobalLayoutListener);
            } else {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_RGTR_GBL_LAYOUT_LSNR_NEW, "DabPresetManagerFragment");
                mViewTreeObserver = mRecyclerViewPresetList.getViewTreeObserver();
                mViewTreeObserver.addOnGlobalLayoutListener(mGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_TRUE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DabPresetManagerFragment SrcSltFrag:registerGlobalLayoutListener is_null");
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
                        "DabPresetManagerFragment");
                mViewTreeObserver.removeOnGlobalLayoutListener(mGlobalLayoutListener);
            } else {
                mLogUtility.info(DabHmiLogIds.MEDIA_HMI_UNRGTR_GBL_LAYOUT_LSNR_NEW,
                        "DabPresetManagerFragment");
                mViewTreeObserver = mRecyclerViewPresetList.getViewTreeObserver();
                mViewTreeObserver.removeOnGlobalLayoutListener(mGlobalLayoutListener);
            }
            mIsGlobalListenerRegistered = Constants.CONST_FALSE;
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "DabPresetManagerFragment SrcSltFrag:unregisterGlobalLayoutListener is_null");
        }
        TraceLog.exitLog();
    }
}

