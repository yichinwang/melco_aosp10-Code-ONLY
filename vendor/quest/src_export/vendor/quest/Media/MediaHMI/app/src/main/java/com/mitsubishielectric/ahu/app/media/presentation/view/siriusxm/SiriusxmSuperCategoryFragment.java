/**
 * @file        SiriusxmSuperCategoryFragment.java
 * @brief       Fragment class used to show super category list of siriusXm.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      sanal
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.annotation.SuppressLint;
import android.content.Context;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmBrowseSuperCategoryPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmBrowseSuperCategoryPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.BrowseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.LoadCategory;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.LoadSubCategory;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.CategoryInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief Implementation for SiriusxmSuperCategoryFragment class. SiriusxmSuperCategoryFragment
 *        contains the implementations for Sirius Browse.
 */
public class SiriusxmSuperCategoryFragment extends MediaBaseFragment implements
        ListPageScrollerFragment.ScrollFragmentInteractionListener,
        ISiriusxmBrowseView, View.OnTouchListener {

    /**
     * Variable to store instance of GridLayoutManager.
     */
    GridLayoutManager mSuperCategoryLayout;

    /**
     * List to store object of SuperCategoryInfo.
     */
    private List<CategoryInfo> mSuperCategoryInfoList;

    /**
     * List to store object of ForYouInfo.
     */
    private List<CategoryInfo> mForYouInfoAddedList = new ArrayList<>();

    /**
     * Variable to store object of ISiriusxmBrowseSuperCategoryPresenter.
     */
    private ISiriusxmBrowseSuperCategoryPresenter mISiriusBrowsePresenter;

    /**
     * Variable to store object of FastScrollRecyclerView.
     */
    private FastScrollRecyclerView mSuperCategoryList;

    /**
     * Adapter for Super Category list.
     */
    private SuperCategoryListAdapter mSuperAdapter;

    /**
     * Variable to store the LoadSubcategory callBack.
     */
    private LoadSubCategory mLoadSubCategoryCallback;

    /**
     * Variable to store the Load category callBack.
     */
    private LoadCategory mLoadCategoryCallback;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * Variable to store global layout listener.
     */
    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener;

    /**
     * Integer value for service state.
     */
    private int mServiceStatus;

    /**
     * Member variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);

    /**
     * Variable to store scroll bar layout.
     */
    private FrameLayout mScrollLayout;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * Variable to store bounce view event listener for intercept touch event.
     */
    private BounceViewListener mBounceViewListener;

    /**
     * Variable to store instance of SiriusxmCommonViewUpdate.
     */
    private SiriusxmCommonViewUpdate mSiriusxmCommonViewUpdate;

    /**
     * Variable to store object of ListPageScrollerFragment.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;
    /**
     * Default Constructor.
     */
    public SiriusxmSuperCategoryFragment() {
    }

    /**
     * @brief Constructor for the superCategoryGrid fragment.
     * @param loadSubCategoryCallback : Callback for sub category.
     * @param loadCategory            : Callback to be invoked when super category is selected.
     */
    @SuppressLint("ValidFragment")
    public SiriusxmSuperCategoryFragment(LoadSubCategory loadSubCategoryCallback, LoadCategory loadCategory) {
        mLoadSubCategoryCallback = loadSubCategoryCallback;
        mLoadCategoryCallback = loadCategory;
        mISiriusBrowsePresenter = new
                SiriusxmBrowseSuperCategoryPresenterImpl(this);
        initBaseFragment(mISiriusBrowsePresenter);
        mSuperCategoryInfoList = new ArrayList<>();
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater           : Object of LayoutInflater.
     * @param container          : Object of ViewGroup.
     * @param savedInstanceState : Object of Bundle.
     * @return View : Object of Sirius browse View.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_siriusxm_super_category, container, false);
        mSiriusxmCommonViewUpdate = new SiriusxmCommonViewUpdate();
        initView(view);
        return view;
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
        mSuperCategoryInfoList = new ArrayList<>();
        addForYouTile();
        addPresetTile();
        mServiceStatus = mISiriusBrowsePresenter.getServiceStatusState();
        mSuperCategoryInfoList.addAll(mISiriusBrowsePresenter.getSuperCategoryList(mServiceStatus));
        mISiriusBrowsePresenter.setSuperCategoryList(mSuperCategoryInfoList);
        mAudioManager = (AudioManager) getActivity().getSystemService(Context.AUDIO_SERVICE);
        initSuperCategoryAdapter();
        int tabIndex = ServiceInterfaceManager.getInstance().getMediaHmiData().getTabIndex();
        if (MediaUtils.isSeven(getContext()) && tabIndex == MediaConstants.TabIndex.BROWSE) {
            mISiriusBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.SUPER_CATEGORY_FRAGMENT);
            if (isAdded()) {
                Fragment fragment = getParentFragment();
                if (fragment instanceof SiriusxmBrowseSinglePaneFragment) {
                    Fragment parent = fragment.getParentFragment();
                    if (parent instanceof BrowseFragment) {
                        ((BrowseFragment) parent).setMediaTabVisibility(true);
                    }
                }
            }
        }
    }

    /**
     * @brief To add for you tile to super category list.
     */
    private void addForYouTile() {
        TraceLog.entryLog();
        mForYouInfoAddedList.clear();
        CategoryInfo categoryInfoList = new CategoryInfo();
        categoryInfoList.setName(MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.media_siriusxm_for_you));
        mSuperCategoryInfoList.add(categoryInfoList);
        TraceLog.log(Log.INFO, TAG, "mSuperCategoryInfoList" + mSuperCategoryInfoList.size());
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SUPER_CATEGORY_GRID_ADD_FOR_YOU_TILE,
                mSuperCategoryInfoList.size());
        TraceLog.entryLog();
    }

    /**
     * @brief Method to add preset item to the list.
     */
    private void addPresetTile() {
        TraceLog.entryLog();
        CategoryInfo categoryInfoList = new CategoryInfo();
        categoryInfoList.setName(MediaUtils.getStringResource(getContext(),
                hmi.common.resources.R.string.radio_amfm_browse_preset_manager_all_presets));
        mSuperCategoryInfoList.add(categoryInfoList);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onViewCreated.
     * @param view               : Object of loaded view.
     * @param savedInstanceState : Object of Bundle.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        super.onViewCreated(view, savedInstanceState);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SUPER_CATEGORY_FRAGMENT);
        int superCategoryGridLayoutColSpan = MediaConstants.CONST_TWO;
        mSuperCategoryLayout = new GridLayoutManager(getContext(),
                superCategoryGridLayoutColSpan, GridLayoutManager.VERTICAL, false);
        mSuperCategoryList.setLayoutManager(mSuperCategoryLayout);
        initSuperCategoryAdapter();
        initializeScrollBar();
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onDestroy.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        if (mSuperCategoryList != null) {
            if (mGlobalLayoutListener != null) {
                if (mSiriusxmCommonViewUpdate != null) {
                    mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(mGlobalLayoutListener, mSuperCategoryList);
                    mSiriusxmCommonViewUpdate = null;
                }
            }
            if (mScrollListener != null) {
                mSuperCategoryList.removeOnScrollListener(mScrollListener);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initialize scroll bar fragment.
     */
    private void initializeScrollBar() {
        mListPageScrollerFragment = new ListPageScrollerFragment();
        getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_super_category_scroll_bar,
                mListPageScrollerFragment).commitAllowingStateLoss();
        mListPageScrollerFragment.addScrollFragmentInteractionListener(this);

        mGlobalLayoutListener = () -> {
            mListPageScrollerFragment.initialize(mSuperCategoryList.getHeight());
            // removing OnGlobalLayoutListener to avoid continues call to this
            if (mSuperCategoryList != null && mSiriusxmCommonViewUpdate != null) {
                mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(mGlobalLayoutListener, mSuperCategoryList);
            }
        };
        if (mSiriusxmCommonViewUpdate != null) {
            mSiriusxmCommonViewUpdate.registerGlobalLayoutListener(mGlobalLayoutListener, mSuperCategoryList);
        }

        // Vertical ScrollBar initialization.
        mScrollListener = new RecyclerView.OnScrollListener() {
            /**
             * @brief Method notifies the Scroll Bar that the scroll view has changed.
             * @param recyclerView           : Object of the recycler view.
             * @param displacementHorizontal : Horizontal displacement.
             * @param displacementVertical   : Vertical displacement.
             */
            @Override
            public void onScrolled(RecyclerView recyclerView, int displacementHorizontal,
                                   int displacementVertical) {
                super.onScrolled(recyclerView, displacementHorizontal, displacementVertical);
                if (isAdded() && isVisible() && mSuperAdapter != null) {
                    mListPageScrollerFragment.updateUpDownVisibility(mSuperCategoryLayout,
                            mSuperAdapter.getItemCount());
                }
            }
        };
        mSuperCategoryList.addOnScrollListener(mScrollListener);
    }

    /**
     * @brief Method to initialize views in fragment.
     * @param view : Object of View Class.
     */
    private void initView(View view) {
        mScrollLayout = view.findViewById(R.id.frame_layout_super_category_scroll_bar);
        mSuperCategoryList = view.findViewById(R.id.super_recycler_view);
        mSuperCategoryList.setOnTouchListener(this);
        mBounceViewListener = BounceViewHelper.addRecyclerView(mSuperCategoryList, false);
    }

    /**
     * @brief Method to create adapter by passing category item list.
     */
    private void initSuperCategoryAdapter() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SUPER_CATEGORY_GRID_INIT_SUPER_CATEGORY_ADAPTER);
        mSuperAdapter = new SuperCategoryListAdapter(getContext(), mISiriusBrowsePresenter, this);
        mSuperCategoryList.setAdapter(mSuperAdapter);
        if (mSuperCategoryInfoList != null) {
            if (mSuperCategoryInfoList.size() < MediaConstants.DIGIT_THREE) {
                mScrollLayout.setVisibility(View.INVISIBLE);
            } else {
                mScrollLayout.setVisibility(View.VISIBLE);
            }
        } else {
            mScrollLayout.setVisibility(View.INVISIBLE);
            TraceLog.log(Log.INFO, TAG, "Super category list empty");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Callback method when super category list data are available.
     * @param superCategoryInfo : Object of Super category list.
     */
    @Override
    public void onNotifyBrowseSuperCategoryList(List<CategoryInfo> superCategoryInfo) {
        TraceLog.entryLog();
        if (superCategoryInfo != null) {
            TraceLog.log(Log.INFO, TAG, "Super category list" + superCategoryInfo.size());
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUPER_CATEGORY_GRID_NOTIFY_SUPER_CATEGORY_LIST,
                    superCategoryInfo.size());
            mSuperCategoryInfoList.clear();
            addForYouTile();
            addPresetTile();
            for (int i = 0; i < superCategoryInfo.size(); i++) {
                mSuperCategoryInfoList.add(superCategoryInfo.get(i));
                TraceLog.log(Log.INFO, TAG, "Super category" + superCategoryInfo.get(i).getName());
            }
            mISiriusBrowsePresenter.setSuperCategoryList(mSuperCategoryInfoList);
            initSuperCategoryAdapter();
            TraceLog.exitLog();
        }
    }

    /**
     * @brief Callback method when service is ready.
     * @param serviceStatus : Service state.
     */
    @Override
    public void onNotifyServiceReady(int serviceStatus) {
        TraceLog.entryLog();
        this.mServiceStatus = serviceStatus;
        mSuperCategoryInfoList.clear();
        addForYouTile();
        addPresetTile();
        mSuperCategoryInfoList.addAll(mISiriusBrowsePresenter.getSuperCategoryList(mServiceStatus));
        initSuperCategoryAdapter();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to be invoked when scrolling completed.
     * @param position : Position offset for vertical scroll.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SUPER_CATEGORY_GRID_ON_SCROLL_DONE);
        mSuperCategoryList.stopScroll();
        mSuperCategoryList.scrollBy(MediaConstants.CONST_ZERO, position);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        if (mIsFirstTimeScrolled && (mISiriusBrowsePresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SUPER_CATEGORY_FRAGMENT)
                && mSuperCategoryInfoList != null && !mSuperCategoryInfoList.isEmpty()
                && mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_FORYOU_TUNEKNOB_BROWSEENTER_ENTRY, "SuperCategoryFragment");
            //Item selection
            View itemView = mSuperCategoryLayout.findViewByPosition(mSelectedItemPosition);
            if (itemView != null) {
                itemView.performClick();
                itemView.setPressed(true);
                mSuperAdapter.updateHighlight();
                new Handler().postDelayed(() -> itemView.setPressed(false), SiriusXmConstants.SIRIUSXM_TUNE_KNOB_DELAY);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUPER_CATEGORY_GRID_INIT_SUPER_CATEGORY_ADAPTER,
                    "Tune knob browse enter performClick invalid");
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        if (mISiriusBrowsePresenter.getCurrentFragment() == MediaConstants.FragmentsTag.SUPER_CATEGORY_FRAGMENT) {
            // Change the selected list item position up.
            changeListItemPositionUp(stepSize);
        } else {
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action not required:"
                    + mISiriusBrowsePresenter.getCurrentFragment());
        }

    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionUp(int stepSize) {
        TraceLog.entryLog();
        if (!mSuperCategoryInfoList.isEmpty() && mSuperAdapter != null) {
            if (mSelectedItemPosition < mSuperCategoryLayout.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mSuperCategoryLayout.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mSuperCategoryLayout.findFirstVisibleItemPosition();
            } else {
                mSelectedItemPosition = mSelectedItemPosition + stepSize;
                int superCategoryInfoListSize = mSuperCategoryInfoList.size();
                if (superCategoryInfoListSize > SiriusXmConstants.CONST_ZERO
                        && stepSize > (superCategoryInfoListSize - MediaConstants.DIGIT_ONE)) {
                    mSelectedItemPosition = mSelectedItemPosition % superCategoryInfoListSize;
                } else if (mSelectedItemPosition > (superCategoryInfoListSize - MediaConstants.DIGIT_ONE)) {
                    int value = mSelectedItemPosition - (superCategoryInfoListSize - MediaConstants.DIGIT_ONE);
                    mSelectedItemPosition = value - MediaConstants.DIGIT_ONE;
                } else {
                    TraceLog.log(Log.INFO, TAG, "Invalid list position");
                }
            }
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mSuperCategoryList.post(() -> {
                mSuperCategoryList.smoothScrollToPosition(mSelectedItemPosition);
                updateSelectedListItem(mSelectedItemPosition);
                if (mListPageScrollerFragment != null) {
                    mListPageScrollerFragment.updateUpDownVisibility(mSuperCategoryLayout,
                            mSuperAdapter.getItemCount());
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SUPER_CATEGORY_GRID_ON_SCROLL_DONE,
                            "listPageScrollerFragment up:null");
                }
            });
        } else {
            TraceLog.log(Log.INFO, TAG, "list item selection not updated");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to highlight preset list item in super category grid fragment.
     * @param position : position of selected item.
     */
    private void updateSelectedListItem(int position) {
        if (mSuperAdapter != null) {
            mSuperAdapter.updateSelectedListItem(position);
            TraceLog.log(Log.INFO, TAG, "updateSelectedListItem" + position);
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        if (mISiriusBrowsePresenter.getCurrentFragment() == MediaConstants.FragmentsTag.SUPER_CATEGORY_FRAGMENT) {
            changeListItemPositionDown(stepSize);
        } else {
            // Event of scroll left.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action not required:"
                    + mISiriusBrowsePresenter.getCurrentFragment());
        }
    }

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionDown(int stepSize) {
        TraceLog.entryLog();
        if (!mSuperCategoryInfoList.isEmpty() && mSuperAdapter != null) {
            if (mSelectedItemPosition < mSuperCategoryLayout.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mSuperCategoryLayout.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mSuperCategoryLayout.findLastVisibleItemPosition();
            } else {
                int value = mSelectedItemPosition - stepSize;
                mSelectedItemPosition = value % mSuperCategoryInfoList.size();
                if (mSelectedItemPosition < MediaConstants.CONST_ZERO) {
                    mSelectedItemPosition = mSuperCategoryInfoList.size() + mSelectedItemPosition;
                }
            }
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mSuperCategoryList.post(() -> {
                mSuperCategoryList.smoothScrollToPosition(mSelectedItemPosition);
                updateSelectedListItem(mSelectedItemPosition);
                if(mListPageScrollerFragment != null){
                    mListPageScrollerFragment.updateUpDownVisibility(mSuperCategoryLayout,
                            mSuperAdapter.getItemCount());
                }else {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SUPER_CATEGORY_GRID_ON_SCROLL_DONE,
                            "listPageScrollerFragment down:null" );
                }
            });
        } else {
            TraceLog.log(Log.INFO, TAG, "list item selection not updated");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify siriusxm super category fragment selected.
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        mISiriusBrowsePresenter.setCurrentFragment(MediaConstants.FragmentsTag.SUPER_CATEGORY_FRAGMENT);
        // Removing the highlighted position
        updateSelectedListItem(MediaConstants.INVALID_POSITION);
        // Making first time scrolled false.
        mIsFirstTimeScrolled = false;
        // Making highlighted item to zero
        mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        TraceLog.exitLog();
    }

    /**
     * @brief Touch event listener for recycler view.
     * @param view        : which is indicate the click recycler view.
     * @param motionEvent : it will tell the motion of touch.
     * @return boolean : status of receiving rest of the events.
     */
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        if (mSelectedItemPosition != MediaConstants.DEFAULT_INT_VALUE_INVALID) {
            onTouchEvent();
        }
        return mBounceViewListener.onTouchView(view, motionEvent);
    }

    /**
     * @brief Touch event of Recyclerview item.
     */
    public void onTouchEvent() {
        if (mSuperCategoryLayout != null && mSuperAdapter != null) {
            mSuperAdapter.updateHighlight();
            // Making first time scrolled false.
            mIsFirstTimeScrolled = false;
            // Making highlighted item to zero
            mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        } else {
            TraceLog.log(Log.INFO, TAG, "Updating the adapter highlighter is failed");
        }
    }

    /**
     * @brief This method is called to notify Logo update event.
     */
    @Override
    public void onNotifyLogoUpdateEvent() {
        if (mSuperAdapter != null) {
            mSuperAdapter.notifyDataSetChanged();
        }
    }

    /**
     * @brief SuperCategoryList Adapter class.
     */
    public class SuperCategoryListAdapter extends RecyclerView.Adapter
            <SuperCategoryListAdapter.SuperCategoryListViewHolder> {

        /**
         * Variable to store object of ISiriusxmBrowseSuperCategoryPresenter.
         */
        private ISiriusxmBrowseSuperCategoryPresenter mISiriusBrowsePresenter;

        /**
         * Variable to store selected item position.
         */
        private int mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;

        /**
         * Application context instance.
         */
        private final Context mContext;

        /**
         * Variable to store a flag value to check if TuneKnob is enabled or not.
         */
        private boolean mIsTuneKnobEnabled = false;

        /**
         * Variable to store instance of SiriusxmSuperCategoryFragment.
         */
        private SiriusxmSuperCategoryFragment mSiriusxmSuperCategoryFragment;

        /**
         * @brief Adapter to hold super category.
         * @param mISiriusBrowsePresenter : Presenter of the class.
         */
        public SuperCategoryListAdapter(Context context,
                                        ISiriusxmBrowseSuperCategoryPresenter mISiriusBrowsePresenter,
                                        SiriusxmSuperCategoryFragment siriusxmSuperCategoryFragment) {
            mContext = context;
            this.mISiriusBrowsePresenter = mISiriusBrowsePresenter;
            mSiriusxmSuperCategoryFragment = siriusxmSuperCategoryFragment;
        }

        /**
         * @brief ViewHolder for SubCategory.
         * @param parent   : Object of ViewGroup.
         * @param viewType : Object of viewType.
         * @return View : View object.
         */
        @NonNull
        @Override
        public SuperCategoryListViewHolder onCreateViewHolder(
                @NonNull ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.fragment_sxm_category_tile, parent, false);
            return new SuperCategoryListViewHolder(itemView);
        }

        /**
         * @brief Called to display the data in the setting list item.
         * @param holder   : Instance of the SubCategoryViewHolder for the corresponding list item.
         * @param position : Position of the current list item.
         */
        @Override
        public void onBindViewHolder(@NonNull SuperCategoryListViewHolder holder,
                                     int position) {
            mISiriusBrowsePresenter.onBindRepositoryRowViewAtPosition(holder, position,
                    mSelectedItemPosition, mIsTuneKnobEnabled);

        }

        /**
         * @brief Function which returns the total list item count.
         * @return int : Returns the total list count.
         */
        @Override
        public int getItemCount() {
            int rowCount = MediaConstants.CONST_ZERO;
            if (mISiriusBrowsePresenter != null) {
                rowCount = mISiriusBrowsePresenter.getRowCount();
            }
            return rowCount;
        }

        /**
         * @brief Method for updating the selected list item.
         * @param position : selected list position.
         */
        public void updateSelectedListItem(int position) {
            mLogUtility.info(MediaHmiLogIds.RADIO_PRESET_MANAGER_LISTS_ADAPTER_UPDATE_SELECTED_ITEM,
                    position);
            mSelectedItemPosition = position;
            mIsTuneKnobEnabled = mSelectedItemPosition != MediaConstants.INVALID_POSITION;
            notifyDataSetChanged();
        }

        /**
         * @brief Method for updating the highlight of list item.
         */
        public void updateHighlight() {
            if (mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
                mIsTuneKnobEnabled = false;
                notifyItemChanged(mSelectedItemPosition);
                mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
            }
        }

        /**
         * @brief Inner class for ViewHolder.
         *        It implements onCLickListener and also extends ViewHolder.
         */
        public class SuperCategoryListViewHolder extends CommonRecyclerViewHolder implements
                ISuperCategoryRecyclerRowView, View.OnTouchListener {

            /**
             * Variable to store object of super category title.
             */
            private TextView mSuperCategoryTitle;

            /**
             * Variable to store object of super category title.
             */
            private ImageView mSuperCategoryIcon;

            /**
             * variable of parent LinearLayout.
             */
            private RelativeLayout mRelativeLayoutParent;

            /**
             * @brief Constructor of SuperCategoryListViewHolder.
             * @param itemView : Object of View.
             */
            public SuperCategoryListViewHolder(View itemView) {
                super(itemView);
                mRelativeLayoutParent = itemView.findViewById(R.id.linear_layout_super_category_container);
                mSuperCategoryTitle = itemView.findViewById(R.id.text_category_title);
                mSuperCategoryIcon = itemView.findViewById(R.id.image_category_icon);
                itemView.setOnClickListener(v -> {
                    playTone();
                    CategoryInfo categoryInfo = mSuperCategoryInfoList.get(getAdapterPosition());
                    if (null != mLoadCategoryCallback) {
                        mLoadCategoryCallback.onLoadCategory(categoryInfo.getName());
                    }
                });
                setRootView(mRelativeLayoutParent);
            }

            /**
             * @brief Method for setting the title name in superCategory list.
             * @param title : Name of the super category item.
             */
            @Override
            public void setTitle(String title) {
                mSuperCategoryTitle.setText(title);

            }

            /**
             * @brief Method for setting the icon in superCategory list.
             * @param uri : Uri of the super category icon.
             */
            @Override
            public void setIcon(String uri) {
                mSuperCategoryIcon.setImageURI(null);
                if (uri != null) {
                    mSuperCategoryIcon.setImageURI(Uri.parse(uri));
                }
            }

            /**
             * @brief Method for setting the visibility for icon.
             * @param visibility : Int value for visibility.
             */
            @Override
            public void setIconVisibility(int visibility) {
                mSuperCategoryIcon.setVisibility(visibility);
            }

            /**
             * @brief Method for setting the for you icon in superCategory list.
             */
            @Override
            public void setForYouIcon() {
                mSuperCategoryIcon.setImageDrawable(MediaUtils.getImageResource(mContext,
                        hmi.common.resources.R.drawable.ic_for_you_sxm_64));
            }

            /**
             * @brief Touch event listener for recycler adapter.
             * @param view        : which is indicate the click item view.
             * @param motionEvent : it will tell the motion of touch.
             * @return boolean : status of receiving rest of the events.
             */
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                    mSiriusxmSuperCategoryFragment.onTouchEvent();
                }
                return false;
            }

            /**
             * @brief To play click tone.
             */
            public void playTone() {
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                }
            }
        }
    }
}
