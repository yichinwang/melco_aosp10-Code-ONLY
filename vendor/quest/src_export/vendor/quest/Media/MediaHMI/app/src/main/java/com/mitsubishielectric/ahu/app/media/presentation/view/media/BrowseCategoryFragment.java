/**
 * @file        BrowseCategoryFragment.java
 * @brief       This file contains the implementation of Browse Category fragment
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sangeetha
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.media;

import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.Handler;
import android.os.SystemClock;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;
import androidx.annotation.NonNull;

import androidx.constraintlayout.widget.ConstraintLayout;

import androidx.constraintlayout.widget.Guideline;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.media.BrowseCategoryInfo;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.BrowseCategoryPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.media.IBrowseCategoryPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.IRootUpdater;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.ThemeChange;
import com.mitsubishielectric.ahu.app.media.presentation.view.adapters.BrowseCategoryAdapter;
import com.mitsubishielectric.ahu.efw.lib.logdogcyclicclasslib.FragmentLog;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.MediaIndexingStatus;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.browse.BrowseContext;
import com.mitsubishielectric.ahu.lib.mediacommoninterface.constants.Constants;
import com.mitsubishielectric.ahu.lib.mediaserviceinterface.SourceStateInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;


/**
 * @brief   Implementation for BrowseCategoryFragment class.
 *          BrowseCategoryFragment class contains the available browsing categories for the current
 *          source and transition to each list.
 */
public class BrowseCategoryFragment extends MediaBaseFragment implements IBrowseCategoryView,
        ScrollBarFragment.ScrollFragmentInteractionListener, ListPageScrollerFragment.ScrollFragmentInteractionListener,
        IBrowseCategoryItemClickListener, IRootUpdater {

    /**
     * String to store name of tag.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Static final int to store delay for browse enter action
     */
    private static final int BROWSE_ENTER_ACTION_DELAY = MediaConstants.BROWSE_ENTER_ACTION_DELAY;

    /**
     * Static final int to store delay of cursor movement for tune knob.
     */
    private static final int DELAY_CURSOR_MOVE = MediaConstants.CONST_TEN;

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
     * Variable to store IBrowseCategoryPresenter object.
     */
    private IBrowseCategoryPresenter mBrowseCategoryPresenter;

    /**
     * Recycler view that contains the browse category items.
     */
    private FastScrollRecyclerView mBrowseCategoryRecyeclerView;

    /**
     * Activity indicator to scanning is ongoing status.
     */
    private ProgressBar mActivityIndicator;

    /**
     * Keeps the parent Media Browse fragment instance.
     */
    private MediaBrowseFragment mMediaBrowseFragment;

    /**
     * Layout for scroll bar.
     */
    private FrameLayout mLayoutScrollBar;

    /**
     * Variable to hold RelativeLayout root object.
     */
    private RelativeLayout mRelativeLayoutRoot;

    /**
     * Variable holds the count of browse categories.
     */
    private int mBrowsecategoryCount;

    /**
     * variable to store object of BrowseCategoryAdapter
     */
    private BrowseCategoryAdapter mBrowseCategoryAdapter;

    /**
     * Variable holds the array of view elements corresponding to the categories.
     */
    private List<LinearLayout> mBrowseCategoryList = new ArrayList<>();

    /**
     * Variable holds the current step size.
     */
    private int mCurrentStepSize;

    /**
     * Variable to store cursor move Handler.
     */
    private Handler mCursorMoveHandler = new Handler();

    /**
     * Variable to store ListPageScrollerFragment instance.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Layout manager for browse list recycler view.
     */
    private GridLayoutManager mGridLayoutManager;

    /**
     * GuideLine object to manage recycleview position
     */
    private Guideline mRecyclerViewGuideLine;

    /**
     * Variable to store screen resolution for 10.1 P screen
     */
    private boolean mScreenDensityTpop = false;

    /**
     * Variable to store cursor Move Runnable.
     */
    Runnable mCursorMoveRunnable = new Runnable() {
        @Override
        public void run() {
            int cursorPosition = mBrowseCategoryAdapter.getCursorItemPosition();
            int newCursorPosition = cursorPosition + mCurrentStepSize;

            if (mCurrentStepSize == MediaConstants.SIZE_ONE) {
                if (newCursorPosition >= mBrowsecategoryCount) {
                    newCursorPosition = mBrowsecategoryCount - MediaConstants.INDEX_ONE;
                }
            } else if (mCurrentStepSize == MediaConstants.ITEM_INVALID) {
                if (newCursorPosition < MediaConstants.INDEX_ZERO) {
                    newCursorPosition = MediaConstants.INDEX_ZERO;
                }
            } else {
                TraceLog.log(Log.INFO, TAG, "newCursorPosition not modified");
            }
            GridLayoutManager layoutManager = (GridLayoutManager)
                    mBrowseCategoryRecyeclerView.getLayoutManager();
            layoutManager.scrollToPosition(newCursorPosition);
            mBrowseCategoryAdapter.setCursorItemPosition(newCursorPosition);
            mBrowseCategoryAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
        }
    };

    /**
     * Variable to keep the object of OnGlobalLayoutListener
     */
    private ViewTreeObserver.OnGlobalLayoutListener mOnGlobalLayoutListener;

    /**
     * @brief Constructor for BrowseCategoryFragment fragment.
     */
    public BrowseCategoryFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mFragmentLog = new FragmentLog(LogUtility.MEDIA_HMI_FUNCTION_ID,
                BrowseCategoryFragment.class.getSimpleName());
        mBrowseCategoryPresenter = new BrowseCategoryPresenterImpl(this);
        initBaseFragment(mBrowseCategoryPresenter);
    }

    /**
     * @brief Fragment life cycle method onAttach
     * @param context : object of Context
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        TraceLog.entryLog();
        mFragmentLog.logOnAttach();
        ThemeChange.getInstance().setRootUpdater(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : object of LayoutInflater.
     * @param container : object of ViewGroup.
     * @param savedInstanceState : object of Bundle.
     * @return View : inflated view instance.
     */
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        mFragmentLog.logOnCreateView();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_media_browse_category,
                container, false);
        mRelativeLayoutRoot = view.findViewById(R.id.relative_layout_root_cointner);
        mContext = view.getContext();
        Fragment fragment = getParentFragment();
        if (fragment instanceof MediaBrowseFragment) {
            mMediaBrowseFragment = (MediaBrowseFragment) fragment;
        } else {
            TraceLog.log(Log.INFO, TAG, "MediaBrowseFragment is not the parent");
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_FRAG_ON_CREAT_PARENT_NOT_MEDIA_BROWSE_FRAG);
        }
        mScreenDensityTpop = MediaUtils.isTenPointOneP(mContext);
        mBrowseCategoryRecyeclerView = view.findViewById(R.id.recycler_view_browse_category);
        mActivityIndicator = view.findViewById(R.id.progress_bar_activity_indicator);
        int color = MediaUtils.getColorResource(getContext(), hmi.common.resources.R.color.color_selected);
        mActivityIndicator.setIndeterminateTintList(ColorStateList.valueOf(color));
        mRecyclerViewGuideLine = (Guideline) view.findViewById(R.id.rv_guide_right);
        mLayoutScrollBar = view.findViewById(R.id.frame_layout_scroll_bar);
        mLayoutScrollBar.setVisibility(View.GONE);
        mGridLayoutManager = new GridLayoutManager(mContext, MediaConstants.BROWSE_CATEGORY_COLUMN_COUNT);
        mBrowseCategoryRecyeclerView.setLayoutManager(mGridLayoutManager);
        updateView();
        mBrowseCategoryRecyeclerView.setOnScrollChangeListener(new View.OnScrollChangeListener() {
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
                if (isAdded() && isVisible() && mBrowseCategoryAdapter != null) {
                    mListPageScrollerFragment.updateUpDownVisibility(mGridLayoutManager,
                            mBrowseCategoryAdapter.getItemCount());
                }
                TraceLog.exitLog();
            }
        });
        BounceViewListener bounceViewListener = BounceViewHelper
                .addRecyclerView(mBrowseCategoryRecyeclerView, false);
        mBrowseCategoryRecyeclerView.setOnTouchListener(new View.OnTouchListener() {
            /**
             * @brief Method notifies the touch event of recycler view.
             * @param recyclerView : Object of the recycler view.
             * @param event : object of MotionEvent.
             */
            @Override
            public boolean onTouch(View recyclerView, MotionEvent event) {
                int action = event.getAction();
                if (isAdded() && mBrowseCategoryAdapter != null && action == MotionEvent.ACTION_DOWN
                        && mBrowseCategoryAdapter.getCursorVisibility()) {
                    mBrowseCategoryAdapter.setCursorVisibilityOnTouch(MediaConstants.CONST_FALSE);
                }
                return bounceViewListener.onTouchView(recyclerView, event);
            }
        });
        if (mBrowseCategoryPresenter != null && mBrowseCategoryPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.BROWSE_FRAGMENT
                && mBrowseCategoryPresenter.getAppActiveStatus()
                == MediaConstants.ActiveTag.ACTIVE && getActivity() != null) {
            MediaFragment mediaFragment = (MediaFragment) getActivity()
                    .getSupportFragmentManager().findFragmentByTag(MediaFragment.class.getSimpleName());
            mediaFragment.showHideMediaTab(MediaConstants.CONST_TRUE);
        }
        mListPageScrollerFragment = new ListPageScrollerFragment();
        FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
        fragmentTransaction.replace(R.id.frame_layout_scroll_bar, mListPageScrollerFragment);
        fragmentTransaction.commitAllowingStateLoss();
        mListPageScrollerFragment.addScrollFragmentInteractionListener(this);

        mOnGlobalLayoutListener = () ->
                mListPageScrollerFragment.initialize(mBrowseCategoryRecyeclerView.getHeight());
        mBrowseCategoryRecyeclerView.getViewTreeObserver().addOnGlobalLayoutListener(mOnGlobalLayoutListener);

        SourceStateInfo sourceStateInfo = mBrowseCategoryPresenter.getCurrentSourceState();
        if (sourceStateInfo != null) {
            int sourceType = sourceStateInfo.getSourceType();
            if (sourceType != Constants.SourceType.BTA) {
                mBrowseCategoryPresenter.exitBrowse();
            }
        }

        mBrowseCategoryRecyeclerView.setPopupBgColor(getColor(hmi.common.resources.R.color.color_selected));
        mBrowseCategoryRecyeclerView.setPopupTextColor(getColor(hmi.common.resources.R.color.color_base));
        mBrowseCategoryRecyeclerView.setThumbColor(getColor(hmi.common.resources.R.color.color_base));
        mBrowseCategoryRecyeclerView.setThumbInactiveColor(getColor(hmi.common.resources.R.color.color_base));
        mBrowseCategoryRecyeclerView.setTrackColor(getColor(hmi.common.resources.R.color.color_divider));
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Method handles the scroll operations done from scroll bar.
     * @param scrollValue : Indicates the amount of scroll to be done.
     */
    @Override
    public void onScrollDone(int scrollValue) {
        TraceLog.entryLog();
        if (isAdded()) {
            mBrowseCategoryRecyeclerView.scrollBy(MediaConstants.CONST_ZERO, scrollValue);
            TraceLog.log(Log.INFO, TAG, "onScrollDone : scrollValue=" + scrollValue);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_FRAG_ON_SCROLL_DONE_SCROLL_VALUE, scrollValue);
        } else {
            TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_FRAG_NOT_ATTACHED_ON_SCROLL_DONE);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method handles the browse category item click
     * @param categoryType : browse category type
     */
    @Override
    public void onBrowseCategoryItemClick(int categoryType) {
        TraceLog.entryLog();
        SourceStateInfo sourceStateInfo = mBrowseCategoryPresenter.getCurrentSourceState();
        if (sourceStateInfo != null) {
            int sourceType = sourceStateInfo.getSourceType();
            TraceLog.log(Log.INFO, TAG, "sourceType :" + sourceType);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_FRAG_ON_CAT_ITEM_CLICK_SRC_TYPE, sourceType);
            if (sourceType == Constants.SourceType.BTA) {
                mBrowseCategoryPresenter.exitBrowse();
            }
            if (sourceType == Constants.SourceType.USB1 || sourceType == Constants.SourceType.USB2
                    || sourceType == Constants.SourceType.BTA || sourceType == Constants.SourceType.CP_PROJECTION) {
                TraceLog.log(Log.INFO, TAG, "categoryType : " + categoryType);
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_FRAG_CAT_TYPE, categoryType);
                if (mMediaBrowseFragment != null) {
                    int partitionCount = mBrowseCategoryPresenter.getRootFolderListSize();
                    if (categoryType == Constants.BrowseCategory.BROWSE_FOLDER
                            && partitionCount > MediaConstants.SIZE_ONE) {
                        mMediaBrowseFragment.showPartitionFolderList(partitionCount);
                    } else {
                        BrowseContext browseContext = new BrowseContext();
                        browseContext.setCategoryType(categoryType);
                        browseContext.setItemId(String.valueOf(MediaConstants.ITEM_INVALID));
                        browseContext.setBrowsingType(Constants.BrowsingType.FORWARD_BROWSING);
                        BrowseCategoryInfo browseCategoryInfo = new BrowseCategoryInfo(browseContext);
                        browseCategoryInfo.setBrowseTitle(getCategoryBrowseTitle(categoryType));
                        mMediaBrowseFragment.selectCategory(browseCategoryInfo,
                                Constants.BrowsingType.FORWARD_BROWSING);
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "BrowseCategoryFragment onBrowseCategoryItemClick mMediaBrowseFragment");
                }
            } else {
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_FRAG_ON_CAT_ITEM_CLICK_NOT_HANDLED);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BrowseCategoryFragment onBrowseCategoryItemClick SourceStateInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify indexing status.
     * @param indexingStatus : indexing status.
     */
    @Override
    public void onNotifyIndexingStatus(MediaIndexingStatus indexingStatus) {
        TraceLog.entryLog();
        if (indexingStatus != null) {
            TraceLog.log(Log.INFO, TAG, "indexingStatus : " + indexingStatus);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_FRAG_ON_NOTIFY_INDEXING_STATUS,
                    indexingStatus.getIndexingProgress());
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BrowseCategoryFragment onNotifyIndexingStatus SourceStateInfo");
        }
        if (isAdded()) {
            updateView();
        } else {
            mLogUtility.warn(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_FRAG_NOT_ATTACHED_ON_NOTIFY_INDEXING_STATUS);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Android life cycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        TraceLog.entryLog();
        if (mBrowseCategoryRecyeclerView != null && mOnGlobalLayoutListener != null) {
            mBrowseCategoryRecyeclerView.getViewTreeObserver()
                    .removeOnGlobalLayoutListener(mOnGlobalLayoutListener);
        }
        super.onDestroyView();
        mFragmentLog.logOnDestroyView();
        mLayoutScrollBar = null;
        TraceLog.exitLog();
    }

    /**
     * @brief Android lifecycle function onDestroy.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        mFragmentLog.logOnDestroy();
        TraceLog.log(Log.INFO, TAG, "onDestroy");
    }

    /**
     * @brief Method invoked during fragment onDetach
     */
    @Override
    public void onDetach() {
        super.onDetach();
        TraceLog.entryLog();
        mFragmentLog.logOnDetach();
        mMediaBrowseFragment = null;
        ThemeChange.getInstance().removeRootUpdater(this);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update browse category view.
     */
    private void updateView() {
        TraceLog.entryLog();
        SourceStateInfo sourceStateInfo = mBrowseCategoryPresenter.getCurrentSourceState();
        if (sourceStateInfo != null) {
            int sourceType = sourceStateInfo.getSourceType();
            TraceLog.log(Log.INFO, TAG, "sourceType :" + sourceType);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_FRAG_UPDATE_VIEW_SRC_TYPE, sourceType);

            switch (sourceType) {
                case Constants.SourceType.USB1:
                case Constants.SourceType.USB2:
                case Constants.SourceType.CP_PROJECTION:
                    updateUsbBrowseCategories();
                    break;
                case Constants.SourceType.BTA:
                    showBrowseCategoryItems();
                    break;
                default:
                    TraceLog.log(Log.INFO, TAG, "Browse not handled for source:"
                            + sourceType);
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_FRAG_UPDATE_VIEW_DEFAULT_NOT_HNDLED,
                            sourceType);
                    break;
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BrowseCategoryFragment updateView SourceStateInfo");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update on USB browse categories.
     */
    private void updateUsbBrowseCategories() {
        TraceLog.entryLog();
        MediaIndexingStatus indexingStatusObj = mBrowseCategoryPresenter.getIndexingStatus();
        if (indexingStatusObj != null) {
            int indexingStatus = indexingStatusObj.getIndexingProgress();
            TraceLog.log(Log.INFO, TAG, "indexingStatus :" + indexingStatus);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_FRAG_UPDATE_USB_BROWSE_CAT, indexingStatus);
            if (indexingStatus == Constants.IndexingStatus.COMPLETED) {
                showBrowseCategoryItems();
            } else {
                mBrowseCategoryRecyeclerView.setVisibility(View.INVISIBLE);
                mActivityIndicator.setVisibility(View.VISIBLE);
            }
        } else {
            TraceLog.log(TAG, "indexingStatusObj is null");
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "BrowseCategoryFragment updateUsbBrowseCategories indexingStatusObj");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the available items based on source and update in screen.
     */
    private void showBrowseCategoryItems() {
        TraceLog.entryLog();
        mBrowseCategoryRecyeclerView.setVisibility(View.VISIBLE);
        mActivityIndicator.setVisibility(View.INVISIBLE);
        List<Integer> browseCategoryList =
                mBrowseCategoryPresenter.getAvailableBrowsingCategory();
        mBrowsecategoryCount = browseCategoryList.size();
        updateBrowsingCategory(browseCategoryList);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update on view the browse category based on active source.
     * @param browseCategoryList : browse category items list.
     */
    private void updateBrowsingCategory(List<Integer> browseCategoryList) {
        TraceLog.entryLog();
        mBrowseCategoryList.clear();

        if (!browseCategoryList.isEmpty()) {
            mBrowseCategoryAdapter = new BrowseCategoryAdapter(mContext, browseCategoryList, this);
            mBrowseCategoryRecyeclerView.setAdapter(mBrowseCategoryAdapter);
            if (!mScreenDensityTpop && (mBrowsecategoryCount > MediaConstants.VISIBLE_SOURCE_COUNT
                    || mBrowseCategoryRecyeclerView.getAdapter().getItemCount()
                    > MediaConstants.VISIBLE_SOURCE_COUNT)) {
                mLayoutScrollBar.setVisibility(View.VISIBLE);
                ConstraintLayout.LayoutParams params =
                        (ConstraintLayout.LayoutParams) mRecyclerViewGuideLine.getLayoutParams();
                params.guidePercent = MediaConstants.CONST_CATEGORY_RECYCLEVIEW_POSITION_SCROLL;
                mRecyclerViewGuideLine.setLayoutParams(params);
            } else {
                mLayoutScrollBar.setVisibility(View.GONE);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the category browse title.
     * @param  categoryTypeId : category type id.
     * @return String : category browse title.
     */
    private String getCategoryBrowseTitle(int categoryTypeId) {
        TraceLog.log(Log.INFO, TAG, "categoryTypeId : " + categoryTypeId);
        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_FRAG_GET_CAT_TITLE_TYPE_ID, categoryTypeId);
        String browseTitle = MediaConstants.EMPTY_STRING;
        switch (categoryTypeId) {
            case Constants.BrowseCategory.BROWSE_TRACKS:
                browseTitle = getResourceString(hmi.common.resources.R.string.media_textview_browse_category_tracks);
                break;
            case Constants.BrowseCategory.BROWSE_SONGS:
                browseTitle = getResourceString(hmi.common.resources.R.string.media_textview_browse_category_songs);
                break;
            case Constants.BrowseCategory.BROWSE_ARTIST:
                browseTitle = getResourceString(hmi.common.resources.R.string.media_textview_browse_category_artist);
                break;
            case Constants.BrowseCategory.BROWSE_ALBUM:
                browseTitle = getResourceString(hmi.common.resources.R.string.media_textview_browse_category_album);
                break;
            case Constants.BrowseCategory.BROWSE_GENRE:
                browseTitle = getResourceString(hmi.common.resources.R.string.media_textview_browse_category_genre);
                break;
            case Constants.BrowseCategory.BROWSE_FOLDER:
            case Constants.BrowseCategory.BROWSE_BTA_FOLDER:
                browseTitle = getResourceString(hmi.common.resources.R.string.media_textview_browse_category_folder);
                break;
            case Constants.BrowseCategory.BROWSE_PLAYLIST:
                browseTitle = getResourceString(hmi.common.resources.R.string
                        .media_textview_browse_category_playlist);
                break;
            case Constants.BrowseCategory.BROWSE_COMPOSER:
                browseTitle = getResourceString(hmi.common.resources.R.string
                        .media_textview_browse_category_composer);
                break;
            case Constants.BrowseCategory.BROWSE_AUDIOBOOK:
                browseTitle = getResourceString(hmi.common.resources.R.string
                        .media_textview_browse_category_audiobook);
                break;
            case Constants.BrowseCategory.BROWSE_PODCAST:
                browseTitle = getResourceString(hmi.common.resources.R.string.media_textview_browse_category_podcast);
                break;
            case Constants.BrowseCategory.BROWSE_MUSICRADIO:
                browseTitle = getResourceString(hmi.common.resources.R.string
                        .media_textview_browse_category_musicradio);
                break;
            default:
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_CAT_FRAG_GET_CAT_TITLE_DEFAULLT_NO_TYPE_ID);
                break;
        }
        TraceLog.exitLog();
        return browseTitle;
    }

    /**
     * @brief  Method to get the string id.
     * @param  stringId : string Id.
     * @return String : resource name.
     */
    @NonNull
    private String getResourceString(int stringId) {
        TraceLog.entryLog();
        String text = "";
        try {
            text = MediaUtils.getStringResource(mContext, stringId);
        } catch (NoSuchFieldError nameException) {
            TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, nameException);
        }
        TraceLog.exitLog();
        return text;
    }

    /**
     * @brief Function to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        TraceLog.entryLog();
        if (isAdded() && isBrowseCategoryFragmentActive()) {
            if (mBrowseCategoryAdapter != null && mBrowseCategoryRecyeclerView.getLayoutManager() != null
                        && mBrowseCategoryRecyeclerView.getVisibility() == View.VISIBLE) {
                int cursorPosition = mBrowseCategoryAdapter.getCursorItemPosition();
                boolean isCursorVisible = mBrowseCategoryAdapter.getCursorVisibility();
                RecyclerView.ViewHolder viewHolder = mBrowseCategoryRecyeclerView
                        .findViewHolderForAdapterPosition(cursorPosition);
                if (cursorPosition >= MediaConstants.CONST_ZERO && isCursorVisible && viewHolder != null) {
                    View view = viewHolder.itemView;
                    if (view != null) {
                        dispatchTouchEventForView(MotionEvent.ACTION_DOWN, view);
                        Handler handler = new Handler();
                        handler.postDelayed(() -> dispatchTouchEventForView(MotionEvent.ACTION_UP, view),
                                BROWSE_ENTER_ACTION_DELAY);
                    }
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the listener of tune knob scrolling right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.entryLog();
        if (isAdded() && isBrowseCategoryFragmentActive()
                && mBrowseCategoryRecyeclerView.getLayoutManager() != null
                && mBrowseCategoryAdapter != null
                && mBrowseCategoryRecyeclerView.getVisibility() == View.VISIBLE) {
            GridLayoutManager layoutManager = (GridLayoutManager)
                    mBrowseCategoryRecyeclerView.getLayoutManager();
            int firstVisiblePosition = layoutManager.findFirstVisibleItemPosition();
            int cursorPosition = mBrowseCategoryAdapter.getCursorItemPosition();
            int lastVisiblePosition = layoutManager.findLastVisibleItemPosition();
            boolean isHighlightedItemVisible = (cursorPosition >= firstVisiblePosition
                    && cursorPosition <= lastVisiblePosition);
            mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);
            if (!isHighlightedItemVisible || !mBrowseCategoryAdapter.getCursorVisibility()) {
                if (!isHighlightedItemVisible) {
                    layoutManager.scrollToPosition(firstVisiblePosition);
                    mBrowseCategoryAdapter.setCursorItemPosition(firstVisiblePosition);
                } else {
                    mBrowseCategoryAdapter.setCursorItemPosition(cursorPosition);
                }
                mBrowseCategoryAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
            } else {
                for (int i = MediaConstants.INDEX_ZERO; i < stepSize; i++) {
                    int delayMillis = i * DELAY_CURSOR_MOVE;
                    mCurrentStepSize = 1;
                    mCursorMoveHandler.postDelayed(mCursorMoveRunnable, delayMillis);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Function to get the listener of tune knob scrolling left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        TraceLog.entryLog();
        if (isAdded() && isBrowseCategoryFragmentActive()
                && mBrowseCategoryRecyeclerView.getLayoutManager() != null
                && mBrowseCategoryAdapter != null
                && mBrowseCategoryRecyeclerView.getVisibility() == View.VISIBLE) {
            GridLayoutManager layoutManager = (GridLayoutManager)
                    mBrowseCategoryRecyeclerView.getLayoutManager();
            int firstVisiblePosition = layoutManager.findFirstVisibleItemPosition();
            int lastVisiblePosition = layoutManager.findLastVisibleItemPosition();
            int cursorPosition = mBrowseCategoryAdapter.getCursorItemPosition();
            boolean isHighlightedItemVisible = (cursorPosition >= firstVisiblePosition
                    && cursorPosition <= lastVisiblePosition);
            mCursorMoveHandler.removeCallbacks(mCursorMoveRunnable);

            if (!isHighlightedItemVisible || !mBrowseCategoryAdapter.getCursorVisibility()) {
                if (!isHighlightedItemVisible) {
                    layoutManager.scrollToPosition(lastVisiblePosition);
                    mBrowseCategoryAdapter.setCursorItemPosition(lastVisiblePosition);
                } else {
                    mBrowseCategoryAdapter.setCursorItemPosition(cursorPosition);
                }
                mBrowseCategoryAdapter.setCursorVisibility(MediaConstants.CONST_TRUE);
            } else {
                for (int i = MediaConstants.INDEX_ZERO; i < stepSize; i++) {
                    int delayMillis = i * DELAY_CURSOR_MOVE;
                    mCurrentStepSize = -1;
                    mCursorMoveHandler.postDelayed(mCursorMoveRunnable, delayMillis);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Trigger touch event for view
     * @param action : Motion event action to know when action down or up
     * @param view : view on which touch is to be triggered
     */
    public void dispatchTouchEventForView(int action, View view) {
        TraceLog.entryLog();
        long systemTime = SystemClock.uptimeMillis();
        float x = MediaConstants.CONST_ZERO;
        float y = MediaConstants.CONST_ZERO;
        int metaState = MediaConstants.CONST_ZERO;
        MotionEvent motionEvent = MotionEvent.obtain(systemTime, systemTime,
                action, x, y, metaState);
        view.dispatchTouchEvent(motionEvent);
        TraceLog.exitLog();
    }

    /**
     * @brief Method call to check if BrowseFragment is active
     */
    private boolean isBrowseCategoryFragmentActive() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return (mBrowseCategoryPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.BROWSE_FRAGMENT
                && mBrowseCategoryPresenter.getAppActiveStatus()
                == MediaConstants.ActiveTag.ACTIVE);
    }

    /**
     * @brief  Method to get the color id.
     * @param  colorId : color id.
     * @return int : color value.
     */
    private int getColor(int colorId) {
        TraceLog.exitLog();
        int color = 0;
        try {
            color = MediaUtils.getColorResource(mContext,
                    colorId);
        } catch (NoSuchFieldError noSuchFieldError) {
            TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, noSuchFieldError);
        }
        TraceLog.exitLog();
        return  color;
    }

    /**
     * @brief Method to notify value from BrowseCategoryAdapter.
     */
    @Override
    public void onRootViewUpdate() {
        TraceLog.entryLog();
        if (isAdded()) {
            if (mRelativeLayoutRoot != null) {
                if (mBrowseCategoryAdapter != null) {
                    mBrowseCategoryAdapter.notifyDataSetChanged();
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to remove cursor visibility
     */
    public void removeCursorVisibility() {
        if (isAdded() && mBrowseCategoryAdapter != null) {
            if (mBrowseCategoryAdapter.getCursorVisibility()) {
                mBrowseCategoryAdapter.setCursorVisibility(MediaConstants.CONST_FALSE);
            }
        }
    }
}
