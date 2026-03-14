/**
 * @file        SiriusxmSubCategoryFragment.java
 * @brief       Fragment class used to show Browse channel list of siriusXm
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Richu Alexander
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.annotation.SuppressLint;
import android.content.Context;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmSubCategoryPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmSubCategoryPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.SiriusBrowseStateChangeNotification;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ChannelInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief   Implementation for SiriusxmSubCategoryFragment class.
 *          SiriusxmSubCategoryFragment contains the implementations for Sirius
 *          Browse channel list
 */
public class SiriusxmSubCategoryFragment extends MediaBaseFragment implements
        ListPageScrollerFragment.ScrollFragmentInteractionListener, ISiriusxmSubCategoryView, ScrollBarFragment
        .ScrollFragmentInteractionListener, View.OnClickListener, View.OnTouchListener {

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * List to store object of SubCategoryInfo.
     */
    private List<ChannelInfo> mSubCategoryInfoList;

    /**
     * Variable to store object of FastScrollRecyclerView.
     */
    private FastScrollRecyclerView mSubCategoryRecycler;

    /**
     * Variable to store object of ListPageScrollerFragment.
     */
    private ListPageScrollerFragment mScrollFragment;

    /**
     * Variable to store the object of Subcategory title.
     */
    private String mCategoryTitleName;

    /**
     * Variable to store the object of Category title
     */
    private String mSuperCategoryTitleName;

    /**
     * List to store object of ISiriusxmSubCategoryPresenter.
     */
    private ISiriusxmSubCategoryPresenter mSiriusxmSubCategoryPresenter;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * Variable to store the object of Subcategory recyclerView adapter.
     */
    private SiriusxmSubCategoryAdapter mSubCategoryAdapter;

    /**
     * Variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Variable to store SiriusBrowseStateChangeNotification.
     */
    private SiriusBrowseStateChangeNotification mSIriusBrowseStateChangeNotification;

    /**
     *  Variable to store SiriusXm Sub category layout manager.
     */
    private GridLayoutManager mSubCategoryLayout;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store scroll bar layout.
     */
    private FrameLayout mScrollLayout;

    /**
     * Variable to store instance of SiriusxmCommonViewUpdate.
     */
    private SiriusxmCommonViewUpdate mSiriusxmCommonViewUpdate;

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
     * Variable to store ScrollFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * Variable to hold OnGlobalLayoutListener object for vertical scrollbar initialisation.
     */
    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener;

    /**
     * Int Variable to store the displacement value for scroll bar.
     */
    private int mScrollDisplacement;

    /**
     *  Variale to hold back button instance
     */
    private LinearLayout mBackArrowImage;

    /**
     * Variable to store HK registration status.
     */
    private boolean mIsHkRegistered;

    /**
     * Variable to store whether HK unsubscribed on screen OFF.
     */
    private boolean mIsUnSubscribedOnScreenOff;

    /**
     * @brief Constructor for Sirius SubCategoryFragment.
     */
    @SuppressLint("ValidFragment")
    public SiriusxmSubCategoryFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSiriusxmSubCategoryPresenter = new
                SiriusxmSubCategoryPresenterImpl(this);
        initBaseFragment(mSiriusxmSubCategoryPresenter);
        mSubCategoryInfoList = new ArrayList<>();
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater : Object of LayoutInflater.
     * @param  container : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return View : Object of Sirius browse View.
     */
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        TraceLog.log(Log.INFO, TAG, "SubCategoryFragment onCreateView");
        View view = inflater.inflate(R.layout.fragment_siriusxm_sub_category_fragment,
                container, false);
        mContext = view.getContext();
        mSiriusxmCommonViewUpdate = new SiriusxmCommonViewUpdate();
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            view = inflater.inflate(R.layout.fragment_siriusxm_sub_category_eight_point_four,
                    container, false);
            // Disable pager swipe.
            showHideMediaTab(false);
        }
        initView(view);
        return view;
    }

    /**
     * @brief Fragment lifecycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();

        manageHkSubscription();

        if (mSiriusxmSubCategoryPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SUB_CATEGORY_FRAGMENT) {
            hideMediaTab(MediaConstants.SXM_DELAY_MEDIA_TAB, true);
        } else {
            TraceLog.log(Log.INFO, TAG, "getCurrentFragment is not SubCategoryFragment");
        }
    }

    /**
     * @brief Fragment lifecycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        manageHkUnsubscription();
    }

    /**
     * @brief Fragment lifecycle method onDestroy.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        if (mSubCategoryRecycler != null) {
            if (mGlobalLayoutListener != null) {
                if (mSiriusxmCommonViewUpdate != null) {
                    mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(mGlobalLayoutListener,
                            mSubCategoryRecycler);
                    mSiriusxmCommonViewUpdate = null;
                }
            }
            if (mScrollListener != null) {
                mSubCategoryRecycler.removeOnScrollListener(mScrollListener);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Notification from the service to obtain the channel list.
     * @param channelInfoList : List of Channel info.
     */
    @Override
    public void onNotifyChannelInfoList(List<ChannelInfo> channelInfoList) {
        TraceLog.entryLog();
        if (mSubCategoryInfoList != null && channelInfoList != null) {
            TraceLog.log(Log.INFO, TAG, "SubCategoryListSize" + channelInfoList.size());
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUB_CATEGORY_ON_NOTIFY_CHANNEL,
                    channelInfoList.size());
            mSubCategoryInfoList.clear();
            mSubCategoryInfoList.addAll(channelInfoList);
            mSiriusxmSubCategoryPresenter.setSubCategoryList(mSubCategoryInfoList);
            SiriusxmUtils.checkAndHideScrollBar(mContext, mSubCategoryInfoList.size(),
                    mScrollLayout, mSubCategoryRecycler);
        }
        mSubCategoryAdapter.notifyDataSetChanged();
        handleScrollBar();
        TraceLog.exitLog();
    }

    /**
     * @brief To notify the channel tune change to view.
     */
    @Override
    public void onNotifyChannelChange() {
        TraceLog.entryLog();
        mSubCategoryAdapter.notifyDataSetChanged();
        if (mSubCategoryInfoList != null) {
            SiriusxmUtils.checkAndHideScrollBar(mContext, mSubCategoryInfoList.size(),
                    mScrollLayout, mSubCategoryRecycler);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to update the view holder item.
     */
    @Override
    public void updateOnItemClick() {
        mSubCategoryAdapter.notifyDataSetChanged();
        mSiriusxmSubCategoryPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
        mSIriusBrowseStateChangeNotification.switchTab(MediaConstants.TabIndex.PLAYING);
    }

    /**
     * @brief Fragment life cycle method onStart().
     */
    @Override
    public void onStart() {
        super.onStart();
        TraceLog.log(Log.INFO, TAG, "SubCategoryFragment onStart");
        mSubCategoryInfoList.clear();
        mSiriusxmSubCategoryPresenter.setSubCategoryList(mSubCategoryInfoList);
        mSiriusxmSubCategoryPresenter
                .getFilteredChannelList(mSuperCategoryTitleName, mCategoryTitleName);
        addSubCategories();
    }

    /**
     * @brief Fragment life cycle method onViewCreated.
     * @param view : Object of View.
     * @param savedInstanceState : Object of Bundle.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        int gridLayoutColSpan = MediaConstants.CONST_TWO;
        mSubCategoryLayout = new GridLayoutManager(getContext(),
                gridLayoutColSpan);
        mSubCategoryRecycler.setLayoutManager(mSubCategoryLayout);
        initializeScrollBar();
        mSubCategoryInfoList.clear();
    }

    /**
     * @brief Method to handle scroll bar.
     */
    private void handleScrollBar() {
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            initializeScrollBarFragment();
        } else {
            initializeListPageScrollerFragment();
        }
    }

    /**
     * @brief Method to initialize list page scroll fragment
     */
    private void initializeListPageScrollerFragment() {
        // Vertical ScrollBar initialization.
        mScrollListener = new RecyclerView.OnScrollListener() {
            /**
             * @brief Method notifies the Scroll Bar that the scroll view has changed.
             * @param recyclerView : Object of the recycler view.
             * @param displacementHorizontal : Horizontal displacement.
             * @param displacementVertical : Vertical displacement.
             */
            @Override
            public void onScrolled(RecyclerView recyclerView, int displacementHorizontal,
                                   int displacementVertical) {
                super.onScrolled(recyclerView, displacementHorizontal, displacementVertical);
                mScrollFragment.updateUpDownVisibility(mSubCategoryLayout,
                        mSubCategoryAdapter.getItemCount());
            }
        };
        mSubCategoryRecycler.addOnScrollListener(mScrollListener);

        mGlobalLayoutListener = () -> {
            if (getContext() != null && mSubCategoryRecycler != null && mSiriusxmCommonViewUpdate != null) {
                mScrollFragment.initialize(mSubCategoryRecycler.getHeight());
                mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(mGlobalLayoutListener, mSubCategoryRecycler);
            }
        };
        if (mSiriusxmCommonViewUpdate != null) {
            mSiriusxmCommonViewUpdate.registerGlobalLayoutListener(mGlobalLayoutListener, mSubCategoryRecycler);
        }
    }

    /**
     * @brief Method to add scroll bar fragment.
     */
    private void initializeScrollBar() {
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            mScroll = new ScrollBarFragment();
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.frame_layout_super_category_scroll_bar, mScroll)
                    .commitAllowingStateLoss();
            mScroll.addScrollFragmentInteractionListener(this);
            mSubCategoryRecycler.setFastScrollEnabled(false);
            mSubCategoryRecycler.setVerticalScrollBarEnabled(false);
        } else {
            mScrollFragment = new ListPageScrollerFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_super_category_scroll_bar,
                    mScrollFragment).commitAllowingStateLoss();
            mScrollFragment.addScrollFragmentInteractionListener(this);
        }
    }

    /**
     * @brief Method to initialize scroll bar fragment
     */
    private void initializeScrollBarFragment() {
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
                if (mSubCategoryAdapter != null && mScroll != null) {
                    mScrollDisplacement = mScroll.onScrollComplete(mSubCategoryRecycler);
                    mScroll.updateUpDownVisibility(mSubCategoryLayout,
                            mSubCategoryAdapter.getItemCount());
                }
            }
        };
        mSubCategoryRecycler.addOnScrollListener(mScrollListener);

        mGlobalLayoutListener = () -> {
            int initialPosition = mSubCategoryRecycler.computeVerticalScrollOffset();
            if (mScrollDisplacement > MediaConstants.CONST_ZERO) {
                mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT,
                        mScrollDisplacement, mSubCategoryRecycler);
            } else {
                mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT, initialPosition,
                        mSubCategoryRecycler);
                mScrollDisplacement = initialPosition;
            }
            if (mSiriusxmCommonViewUpdate != null) {
                mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(mGlobalLayoutListener, mSubCategoryRecycler);
            }
        };
        if (mSiriusxmCommonViewUpdate != null) {
            mSiriusxmCommonViewUpdate.registerGlobalLayoutListener(mGlobalLayoutListener, mSubCategoryRecycler);
        }
    }

    /**
     * @brief To handle the click events.
     * @param v : Object of view class.
     */
    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.linear_layout_back_press && getFragmentManager() != null) {
            manageBackBtnClick();
        }
    }

    /**
     * @brief To handle the scroll done events.
     * @param position : Position offset for vertical scroll.
     */
    @Override
    public void onScrollDone(int position) {
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            if (isAdded()) {
                if (mSubCategoryLayout.findLastVisibleItemPosition()
                        - mSubCategoryLayout.findFirstVisibleItemPosition()
                        == mSubCategoryRecycler.getAdapter().getItemCount() - MediaConstants.CONST_ONE) {
                    mSubCategoryRecycler.smoothScrollToPosition(position);
                } else {
                    mSubCategoryRecycler.scrollToPosition(position);
                }
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_SCROLL_DONE);
            } else {
                TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_SCROLL_DONE,
                        "SubCategoryFragment not attached");
            }
        } else {
            mSubCategoryRecycler.stopScroll();
            mSubCategoryRecycler.scrollBy(MediaConstants.CONST_ZERO, position);
        }
    }

    /**
     * @brief To initialize the Views.
     * @param view : Object of the view.
     */
    private void initView(View view) {
        mScrollLayout = view.findViewById(R.id.frame_layout_super_category_scroll_bar);
        mSubCategoryRecycler = view.findViewById(R.id.sub_category_recycler_view);
        mBackArrowImage = view.findViewById(R.id.linear_layout_back_press);
        mBackArrowImage.setOnClickListener(this);
        TextView subCategoryTitle = view.findViewById(R.id.sub_category_title);
        subCategoryTitle.setText(mSuperCategoryTitleName + "/" + mCategoryTitleName);
        mSubCategoryRecycler.setOnTouchListener(this);
        mBounceViewListener = BounceViewHelper.addRecyclerView(mSubCategoryRecycler, false);
        mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
    }

    /**
     * @brief Method to pass the sub category info received from service to adapter.
     */
    private void addSubCategories() {
        TraceLog.entryLog();
        mSubCategoryAdapter = new SiriusxmSubCategoryAdapter(getContext(),
                mSiriusxmSubCategoryPresenter, this);
        mSubCategoryRecycler.setAdapter(mSubCategoryAdapter);
        if (mSubCategoryInfoList != null) {
            SiriusxmUtils.checkAndHideScrollBar(mContext, mSubCategoryInfoList.size(),
                    mScrollLayout, mSubCategoryRecycler);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        TraceLog.log(Log.DEBUG, TAG, "Tune knob browse enter ");
        if (mIsFirstTimeScrolled && mSiriusxmSubCategoryPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SUB_CATEGORY_FRAGMENT) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUBCATEGORY_TUNEKNOB_BROWSEENTER_ENTRY);
            mSiriusxmSubCategoryPresenter.onItemClick(mSelectedItemPosition);
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.log(Log.DEBUG, TAG, "Tune knob scroll right action in super category fragment");
        if (mSiriusxmSubCategoryPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SUB_CATEGORY_FRAGMENT) {
            TraceLog.log(Log.DEBUG, TAG, "Tune knob scroll right entered");
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUBCATEGORY_TUNEKNOB_RIGHT_STEPSIZE, stepSize);
            // Change the selected list item position up.
            changeListItemPositionUp(stepSize);
        } else {
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action not required:"
                    + mSiriusxmSubCategoryPresenter.getCurrentFragment());
        }

    }

    /**
     *  @brief Method to get resource string.
     *  @param resourceName : Resource name.
     */
    @Override
    public String getResourceString(int resourceName) {
        String stringResource = MediaConstants.EMPTY_STRING;
        if (getContext() != null) {
            stringResource = MediaUtils.getStringResource(getContext(), resourceName);
        }
        return stringResource;
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionUp(int stepSize) {
        int position = mSubCategoryInfoList.size() - MediaConstants.DIGIT_ONE;
        if (!mSubCategoryInfoList.isEmpty() && mSubCategoryAdapter != null) {
            if (mSelectedItemPosition < mSubCategoryLayout.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mSubCategoryLayout.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mSubCategoryLayout.findFirstVisibleItemPosition();
            } else {
                mSelectedItemPosition = mSelectedItemPosition + stepSize;
                if (stepSize > position) {
                    mSelectedItemPosition = mSelectedItemPosition % mSubCategoryInfoList.size();
                } else if (mSelectedItemPosition > position) {
                    int value = mSelectedItemPosition - position;
                    mSelectedItemPosition = value - MediaConstants.DIGIT_ONE;
                } else {
                    TraceLog.log(Log.INFO, TAG, "Invalid list position");
                }
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUBCATEGORY_TUNEKNOB_RIGHT_HIGHTLIGHT_POS,
                    mSelectedItemPosition);
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mSubCategoryRecycler.post(this::updateScroll);
        } else {
            TraceLog.log(Log.INFO, TAG, "list item selection not updated");
        }
    }

    /**
     * @brief Method to update scroll
     */
    private void updateScroll() {
        if (mSelectedItemPosition != MediaConstants.INVALID_POSITION
                && mSiriusxmSubCategoryPresenter.getSignalState()) {
            mSubCategoryRecycler.smoothScrollToPosition(mSelectedItemPosition);
            updateSelectedListItem(mSelectedItemPosition);
        }
    }

    /**
     * @brief Method to highlight preset list item in sub category grid fragment.
     * @param position : position of selected item.
     */
    private void updateSelectedListItem(int position) {
        if (mSubCategoryAdapter != null) {
            mSubCategoryAdapter.updateSelectedListItem(position);
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        if (mSiriusxmSubCategoryPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SUB_CATEGORY_FRAGMENT) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUBCATEGORY_TUNEKNOB_LEFT_STEPSIZE, stepSize);
            changeListItemPositionDown(stepSize);
        } else {
            // Event of scroll left.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action not required:"
                    + mSiriusxmSubCategoryPresenter.getCurrentFragment());
        }
    }

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionDown(int stepSize) {
        if (!mSubCategoryInfoList.isEmpty() && mSubCategoryAdapter != null) {
            if (mSelectedItemPosition < mSubCategoryLayout.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mSubCategoryLayout.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mSubCategoryLayout.findLastVisibleItemPosition();
            } else {
                int value = mSelectedItemPosition - stepSize;
                mSelectedItemPosition = value % mSubCategoryInfoList.size();
                if (mSelectedItemPosition < MediaConstants.CONST_ZERO) {
                    mSelectedItemPosition = mSubCategoryInfoList.size() + mSelectedItemPosition;
                }
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUBCATEGORY_TUNEKNOB_LEFT_HIGHTLIGHT_POS,
                    mSelectedItemPosition);
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mSubCategoryRecycler.post(() -> {
                if (mSelectedItemPosition != MediaConstants.INVALID_POSITION
                        && mSiriusxmSubCategoryPresenter.getSignalState()) {
                    mSubCategoryRecycler.smoothScrollToPosition(mSelectedItemPosition);
                    updateSelectedListItem(mSelectedItemPosition);
                }
            });
        } else {
            TraceLog.log(Log.INFO, TAG, "list item selection not updated");
        }
    }

    /**
     * @brief Method to notify siriusxm sub category fragment selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        mSiriusxmSubCategoryPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SUB_CATEGORY_FRAGMENT);
        // Removing the highlighted position
        updateSelectedListItem(MediaConstants.INVALID_POSITION);
        // Making first time scrolled false.
        mIsFirstTimeScrolled = false;
        // Making highlighted item to zero
        mSelectedItemPosition = MediaConstants.INVALID_POSITION;

        // Hide Media Tab during tab switching to browse screen.
        hideMediaTab(MediaConstants.DELAY_MEDIA_TAB, false);
    }

    /**
     * @brief To show/hide the media tab with delay.
     * @param delayCount : Delay count value for hiding tab.
     * @param isFromOnResume : Boolean to identify whether the method is called from onResume or not.
     */
    private void hideMediaTab(long delayCount, boolean isFromOnResume) {
        if (getActivity() != null && !isFromOnResume) {
            // Disable pager swipe.
            showHideMediaTab(false);
        } else {
            final boolean[] isLoopOnce = {false};
            Handler handler = new Handler();
            Runnable runnable = new Runnable() {
                @Override
                public void run() {
                    if (getActivity() != null) {
                        // Disable pager swipe.
                        showHideMediaTab(false);
                    } else {
                        if (!isLoopOnce[0]) {
                            handler.postDelayed(this, delayCount);
                            isLoopOnce[0] = true;
                        } else {
                            TraceLog.log(Log.INFO, TAG, "hideMediaTab looped once");
                        }
                    }
                }
            };
            handler.postDelayed(runnable, delayCount);
        }
    }

    /**
     * @brief Method to hide/show media tab from MediaFragment.
     * @param status : Show or hide status.
     */
    private void showHideMediaTab(boolean status) {
        if (getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(MediaFragment.class.getSimpleName());
            if (fragment instanceof MediaFragment) {
                ((MediaFragment) fragment).showHideMediaTab(status);
            }
        }
    }

    /**
     * @brief Touch event of Recyclerview item.
     * @param highlightPosition : Highlight item position.
     */
    public void onTouchEvent(int highlightPosition) {
        if (mSubCategoryAdapter != null) {
            View itemView = mSubCategoryLayout.findViewByPosition(highlightPosition);
            mSubCategoryAdapter.updateHighlight(itemView);
            // Making first time scrolled false.
            mIsFirstTimeScrolled = false;
            // Making highlighted item to zero
            mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        } else {
            TraceLog.log(Log.INFO, TAG, "Updating the adapter highlighter is failed");
        }
    }

    /**
     * @param view        : which is indicate the click recycler view.
     * @param motionEvent : it will tell the motion of touch.
     * @return boolean : status of receiving rest of the events.
     * @brief Touch event listener for recycler view.
     */
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        if (mSelectedItemPosition != MediaConstants.DEFAULT_INT_VALUE_INVALID) {
            onTouchEvent(mSelectedItemPosition);
        }
        return mBounceViewListener.onTouchView(view, motionEvent);
    }

    /**
     * @brief This method is called to notify Logo update event.
     */
    @Override
    public void onNotifyLogoUpdateEvent() {
        if (mSubCategoryAdapter != null) {
            mSubCategoryAdapter.notifyDataSetChanged();
            if (mSubCategoryInfoList != null) {
                SiriusxmUtils.checkAndHideScrollBar(mContext, mSubCategoryInfoList.size(),
                        mScrollLayout, mSubCategoryRecycler);
            }
        }
    }

    /**
     * @brief Method to set the category name and super category name in channel list page..
     */
    public void setName(String categoryName, String superCategoryName) {
        mSuperCategoryTitleName = superCategoryName;
        mCategoryTitleName = categoryName;
    }

    /**
     * @brief Implementation of the subCategory recyclerView adapter.
     */
    public class SiriusxmSubCategoryAdapter extends RecyclerView.Adapter<SiriusxmSubCategoryFragment
            .SiriusxmSubCategoryAdapter
            .SiriusxmSubCategoryViewHolder> {

        /**
         * Variable to store object of ISiriusxmBrowseSuperCategoryPresenter.
         */
        private ISiriusxmSubCategoryPresenter mISiriusSubCategoryPresenter;

        /**
         * Variable to store selected item position.
         */
        private int mSelectedItemPosition = -1;

        /**
         * Application context instance.
         */
        private final Context mContext;

        /**
         * Variable to store instance of SiriusxmCategoryFragment.
         */
        private SiriusxmSubCategoryFragment mSiriusxmSubCategoryFragment;

        /**
         * @brief Adapter to hold sub category.
         * @param mISiriusSubCategoryPresenter : Presenter of the class.
         */
        public SiriusxmSubCategoryAdapter(Context context, ISiriusxmSubCategoryPresenter
                                                  mISiriusSubCategoryPresenter,
                                          SiriusxmSubCategoryFragment siriusxmSubCategoryFragment) {
            mContext = context;
            this.mISiriusSubCategoryPresenter = mISiriusSubCategoryPresenter;
            mSiriusxmSubCategoryFragment = siriusxmSubCategoryFragment;
        }

        /**
         * @brief  ViewHolder for SubCategory.
         * @param  parent : Object of ViewGroup.
         * @param  viewType : Object of viewType.
         * @return View : View object.
         */
        @NonNull
        @Override
        public SiriusxmSubCategoryFragment.SiriusxmSubCategoryAdapter
                .SiriusxmSubCategoryViewHolder onCreateViewHolder(
                @NonNull ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.fragment_sxm_sub_category_tile, parent, false);
            return new SiriusxmSubCategoryFragment.SiriusxmSubCategoryAdapter
                    .SiriusxmSubCategoryViewHolder(itemView);
        }

        /**
         * @brief Called to display the data in the setting list item.
         * @param holder : Instance of the SubCategoryViewHolder for the corresponding list item.
         * @param position : Position of the current list item.
         */
        @Override
        public void onBindViewHolder(@NonNull SiriusxmSubCategoryFragment.SiriusxmSubCategoryAdapter
                .SiriusxmSubCategoryViewHolder holder, int position) {
            mISiriusSubCategoryPresenter.onBindRepositoryRowViewAtPosition(holder, position,
                    mSelectedItemPosition);
        }

        /**
         * @brief  Function which returns the total list item count.
         * @return int : Returns the total list count.
         */
        @Override
        public int getItemCount() {
            return mSiriusxmSubCategoryPresenter.getRowCount();
        }

        /**
         * @brief Method for updating the selected list item.
         * @param position : selected list position.
         */
        public void updateSelectedListItem(int position) {
            mSelectedItemPosition = position;
            boolean isTuneKnobEnabled = mSelectedItemPosition != MediaConstants.INVALID_POSITION;
            mISiriusSubCategoryPresenter.updateTuneKnobDetails(position, isTuneKnobEnabled);
            notifyDataSetChanged();
        }

        /**
         * @brief Method for updating the highlight of list item.
         * @param view : selected item view.
         */
        public void updateHighlight(View view) {
            if (mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
                notifyItemChanged(mSelectedItemPosition);
                mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
            }
        }

        /**
         * @brief Inner class for ViewHolder.
         *        It implements onCLickListener and also extends ViewHolder.
         */
        public class SiriusxmSubCategoryViewHolder extends CommonRecyclerViewHolder implements
                ISubCategoryRecyclerRowView, View.OnTouchListener {

            /**
             * TextView component for short description.
             */
            private TextView mSubCategoryShortDesc;

            /**
             * TextView component for title.
             */
            private TextView mSubCategoryName;

            /**
             * TextView component for contextual banner.
             */
            private TextView mContextualBanner;

            /**
             * ImageView component for icon.
             */
            private ImageView mSubCategoryIcon;

            /**
             * ImageView component for now playing icon.
             */
            private ImageView mNowPlayingIcon;

            /**
             * Linear Layout container for now playing icon.
             */
            private LinearLayout mContainerLayout;

            /**
             * variable of parent RelativeLayout.
             */
            private RelativeLayout mParentLayout;

            /**
             * @brief Constructor of SourceListViewHolder.
             * @param view : View object.
             */
            private SiriusxmSubCategoryViewHolder(View view) {
                super(view);
                mSubCategoryShortDesc = view.findViewById(R.id.text_sub_category_title);
                mSubCategoryName = view.findViewById(R.id.sub_category_name);
                mSubCategoryIcon = view.findViewById(R.id.image_sub_category_icon);
                mNowPlayingIcon = view.findViewById(R.id.image_now_playing_browse_sub_category_icon);
                mContextualBanner = view.findViewById(R.id.channel_list_sub_category_contextual_banner);
                mContainerLayout = view.findViewById(R.id.linear_layout_sub_category_container);
                mParentLayout = view.findViewById(R.id.linear_layout_sub_category_tile);
                view.setOnClickListener(v -> {
                    if (getAdapterPosition() != SiriusXmConstants.SIRIUSXM_INVALID_POSITION) {
                        TraceLog.log(Log.INFO, TAG, "View holder on click");
                        mSiriusxmSubCategoryPresenter.onItemClick(getAdapterPosition());
                    }
                });
                setRootView(mParentLayout);
            }

            /**
             * @bried Method for setting the title name in channel list.
             * @param shortDesc : Short desc of the channel item.
             */
            @Override
            public void setShortDesc(String shortDesc) {
                mSubCategoryShortDesc.setText(shortDesc);
            }

            /**
             * @bried Method for setting the icon in channel list.
             * @param channelName : Name of the channel icon.
             * @param shortName : Short name of the channel.
             */
            @Override
            public void setChannelName(String channelName, String shortName) {
                String channelInfoDetails =  "channel name: " + channelName + "channel name length "
                        + channelName.length() + "short name :" + shortName + "shortName length "
                        + shortName.length();
                TraceLog.log(Log.INFO, TAG, "channel details"
                        + channelInfoDetails);
                mSubCategoryName.setVisibility(View.VISIBLE);
                mSubCategoryIcon.setVisibility(View.GONE);
                setChannelShortName(channelName, shortName);
            }

            /**
             * @brief Method for updating the Signal status.
             * @param status : Visibility status - ie:Visible or not.
             * @param text : Banner text.
             * @param alpha : View alpha value.
             * @param drawable : Background drawable.
             */
            @Override
            public void updateSignalStatus(int status, String text, float alpha, int drawable) {
                mContextualBanner.setVisibility(status);
                mContextualBanner.setText(SiriusxmUtils.textWrapper(text,
                        SiriusXmConstants.SIRIUSXM_CONTEXTUAL_CHAR_LIMIT));
                mContainerLayout.setAlpha(alpha);
                mContextualBanner.setBackgroundResource(drawable);

            }

            /**
             * @brief Method for updating the contextual banner view.
             * @param banner : Contextual banner text.
             * @param isSubscribed : Boolean value for is subscribe.
             * @param isFreeToAir : Boolean value for is Free to air.
             * @param isUpSell : Boolean value for is Upgrade to Listen.
             */
            @Override
            public void updateBannerView(String banner, Boolean isSubscribed,
                                         Boolean isFreeToAir, Boolean isUpSell) {
                SiriusxmUtils.updateCustomBanner(mContextualBanner, mContainerLayout,
                        banner, isSubscribed, isFreeToAir, mContext, false);
            }

            /**
             * @brief Method for updating the sports contextual banner view for live channel.
             * @param contextualBanner : Contextual banner text.
             */
            public void updateSportsBannerView(String contextualBanner) {
                if (contextualBanner.equalsIgnoreCase(SiriusxmConstants.SiriusxmGameState.FINAL)) {
                    mContextualBanner.setBackgroundResource(R.color.popup_primary_button_background_30);
                } else {
                    mContextualBanner.setBackground(ContextCompat.getDrawable(mContext,
                            hmi.common.resources.R.drawable.sxm_banner_darkblue_bg_active));
                }
                mContextualBanner.setVisibility(View.VISIBLE);
                mContextualBanner.setText(SiriusxmUtils.textWrapper(contextualBanner,
                        SiriusXmConstants.SIRIUSXM_CONTEXTUAL_CHAR_LIMIT));
            }

            /**
             * @bried Display the current playing logo.
             */
            @Override
            public void displayCurrentLogoTrue() {
                mSubCategoryShortDesc.setVisibility(View.GONE);
                mSubCategoryName.setVisibility(View.GONE);
                mNowPlayingIcon.setVisibility(View.VISIBLE);
            }

            /**
             * @bried Hide the current playing logo.
             */
            @Override
            public void displayCurrentLogoFalse() {
                mNowPlayingIcon.setVisibility(View.GONE);
                mSubCategoryShortDesc.setVisibility(View.VISIBLE);
                mSubCategoryName.setVisibility(View.VISIBLE);
            }

            /**
             * @brief To display the channel logo and channel name.
             * @param uri : Channel logo uri.
             * @param channelName : Channel Name
             */
            @Override
            public void displayChannelLogoTrue(String uri, String channelName, String shortName) {
                String channelInfoDetails =  "channel name: " + channelName + "channel name length "
                        + channelName.length() + "short name :" + shortName + "shortName length "
                        + shortName.length();
                TraceLog.log(Log.INFO, TAG, "channel details"
                        + channelInfoDetails);
                if (!TextUtils.isEmpty(uri)) {
                    mSubCategoryIcon.setImageURI(null);
                    mSubCategoryIcon.setImageURI(Uri.parse(uri));
                    if (mSubCategoryIcon.getDrawable() == null) {
                        mSubCategoryIcon.setVisibility(View.GONE);
                        mSubCategoryName.setVisibility(View.VISIBLE);
                        setChannelShortName(channelName, shortName);
                    } else {
                        mSubCategoryIcon.setVisibility(View.VISIBLE);
                        mSubCategoryName.setVisibility(View.GONE);
                    }
                } else {
                    mSubCategoryIcon.setVisibility(View.GONE);
                    mSubCategoryName.setVisibility(View.VISIBLE);
                    setChannelShortName(channelName, shortName);
                }
            }

            /**
             * @bried To Display the already playing message while tuning.
             */
            @Override
            public void showAlreadyPlayingChannel() {
                mSIriusBrowseStateChangeNotification.switchTab(MediaConstants.TabIndex.PLAYING);
            }

            /**
             * @brief To play click tone.
             */
            @Override
            public void playTone() {
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                }
            }

            /**
             * @brief To play error click tone.
             */
            @Override
            public void playErrorTone() {
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
                }
            }

            /**
             * @brief  Touch event listener for recycler adapter.
             * @param  view : which is indicate the click item view.
             * @param  motionEvent : it will tell the motion of touch.
             * @return boolean : status of receiving rest of the events.
             */
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                    mSiriusxmSubCategoryFragment.onTouchEvent(mSelectedItemPosition);
                }
                return false;
            }

            /**
             * @brief Method to set channel name or short  name.
             * @param channelName : channel name.
             * @param shortname : channel short name.
             */
            private void setChannelShortName(String channelName, String shortname) {
                // Channel name length limited to twelve character for 8.4 and 101L.
                if (MediaUtils.isEightPointFour(mContext) && MediaUtils.isTenPointOneL(mContext)) {
                    if (channelName.length() > MediaConstants.CONST_TWELVE) {
                        mSubCategoryName.setText(shortname);
                    } else {
                        mSubCategoryName.setText(channelName);
                    }
                } else {
                    // Channel name length limited to twelve character for 7".
                    if (channelName.length() > MediaConstants.CONST_TEN) {
                        mSubCategoryName.setText(shortname);
                    } else {
                        mSubCategoryName.setText(channelName);
                    }
                }
            }
        }
    }

    /**
     * @brief Method to set SiriusBrowseStateChangeNotification.
     * @param stateChangeNotification : Instance of SiriusBrowseStateChangeNotification.
     */
    public void setSiriusSwitchTabListener(SiriusBrowseStateChangeNotification
                                                   stateChangeNotification) {
        mSIriusBrowseStateChangeNotification = stateChangeNotification;
    }

    /**
     * @brief Method to notify back button press.
     */
    private void manageBackBtnClick() {
        TraceLog.entryLog();
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            // Enable pager swipe.
            showHideMediaTab(true);
        }
        mSiriusxmSubCategoryPresenter.setCurrentFragment(MediaConstants.FragmentsTag.CATEGORY_FRAGMENT);
        getFragmentManager().popBackStack();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify back button press.
     */
    @Override
    public void onBackButtonPressed() {
        TraceLog.exitLog();
        manageBackBtnClick();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to manage screen off status.
     * @param isScreenOn : screenoff status
     */
    @Override
    public void notifyScreenOffStatus(boolean isScreenOn) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "screen off" + isScreenOn);
        if (isScreenOn) {
            // Enters here when screen is turned ON
            if (mIsUnSubscribedOnScreenOff) {
                manageHkSubscription();
                mIsUnSubscribedOnScreenOff = Boolean.FALSE;
            } else {
                TraceLog.log(Log.INFO, TAG, "Not unSubscribed on screen off");
            }
        } else {
            if (mIsHkRegistered) {
                manageHkUnsubscription();
                mIsUnSubscribedOnScreenOff = Boolean.TRUE;
            } else {
                TraceLog.log(Log.INFO, TAG, "mIsHKRegistered is  " + mIsHkRegistered);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to manage hardkey subscription.
     */
    private void manageHkSubscription() {
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mBackArrowImage != null
                    && mBackArrowImage.getVisibility() == View.VISIBLE) {
                mSiriusxmSubCategoryPresenter.subscribeHkBackBtn();
                mIsHkRegistered = Boolean.TRUE;
                TraceLog.log(Log.INFO, TAG, "subscribeHKBackBtn called from SiriusxmSubCategoryFragment");
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "manageHkSubscription : mBtnBackButton is NULL");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Screen variant is not 8.4");
        }
    }

    /**
     * @brief Method to manage hardkey unsubscription.
     */
    private void manageHkUnsubscription() {
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mBackArrowImage != null
                    && mBackArrowImage.getVisibility() == View.VISIBLE) {
                mSiriusxmSubCategoryPresenter.unsubscribeHkBackBtn();
                mIsHkRegistered = Boolean.FALSE;
                TraceLog.log(Log.INFO, TAG, "unsubscribeHkBackBtn called from SiriusxmSubCategoryFragment");
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "manageHkUnsubscription : mBtnBackButton is NULL");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Screen variant is not 8.4");
        }
    }

    /**
     * @brief Method to notify siriusxm sub category fragment unselected.
     */
    public void onPageUnSelected() {
        mSiriusxmSubCategoryPresenter.setCurrentFragment(MediaConstants.ITEM_INVALID);
        TraceLog.log(Log.INFO, TAG, "onPageUnSelected: called");
    }
}
