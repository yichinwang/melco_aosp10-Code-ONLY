/**
 * @file        SiriusxmSportsSubCategoryLiveSportsFragment.java
 * @brief       Fragment class used to show sports live list of siriusXm
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Richu Alexander
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Color;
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
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmSubCategorySportsLivePresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmSubCategorySportsLivePresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.SiriusBrowseStateChangeNotification;
import com.mitsubishielectric.ahu.lib.commoncomponents.common.CommonRecyclerViewHolder;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.multipager.view.IBasePager;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.MetadataInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for SiriusxmSportsSubCategoryLiveSportsFragment class.
 *        This class contains the sports live category list of siriusXm.
 *        and also extends BrowseFragment class.
 */
public class SiriusxmSportsSubCategoryLiveSportsFragment extends MediaBaseFragment implements
        ListPageScrollerFragment.ScrollFragmentInteractionListener,
        IBasePager, ISiriusxmSubCategorySportsLiveView, ScrollBarFragment
        .ScrollFragmentInteractionListener, View.OnClickListener, View.OnTouchListener {

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * List to store object of SubCategoryInfo.
     */
    private List<MetadataInfo> mSportsLiveCategoryInfoList;

    /**
     * Variable to store object of FastScrollRecyclerView.
     */
    private FastScrollRecyclerView mSubCategoryRecycler;

    /**
     * Variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Variable to store object of ListPageScrollerFragment.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Variable to store SiriusBrowseStateChangeNotification.
     */
    private SiriusBrowseStateChangeNotification mSIriusBrowseStateChangeNotification;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store scroll bar layout.
     */
    private FrameLayout mScrollLayout;

    /**
     * List to store object of ISiriusxmSubCategorySportsLivePresenter.
     */
    private ISiriusxmSubCategorySportsLivePresenter mSiriusxmSubCategorySportsLivePresenter;

    /**
     * Variable to store the object of Subcategory recyclerView adapter
     */
    private SiriusxmSportsSubCategoryLiveSportsFragment.SiriusxmSportsSubCategoryLiveSportsAdapter mSubCategoryAdapter;

    /**
     * Variable to store bounce view event listener for intercept touch event.
     */
    private BounceViewListener mBounceViewListener;

    /**
     * Variable to store ScrollFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * Variable to store global layout listener.
     */
    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener;

    /**
     * Variable to store instance of SiriusxmCommonViewUpdate.
     */
    private SiriusxmCommonViewUpdate mSiriusxmCommonViewUpdate;

    /**
     * Int Variable to store the displacement value for scroll bar.
     */
    private int mScrollDisplacement;

    /**
     * Int Variable to store GridLayoutManager.
     */
    private GridLayoutManager mSubCategoryLayout;

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store the object of Category title
     */
    private String mSuperCategoryTitleName;

    /**
     *Variable to hold the instance of back btn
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
     * Default Constructor
     */
    public SiriusxmSportsSubCategoryLiveSportsFragment() {
        mSportsLiveCategoryInfoList = new ArrayList<>();
    }

    /**
     * @brief Constructor for Sirius SucCategoryFragment
     * @param subCategoryName : String for sub category name
     * @param superCategoryName    : String for super category name
     */
    @SuppressLint("ValidFragment")
    public SiriusxmSportsSubCategoryLiveSportsFragment(String subCategoryName, String superCategoryName) {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSiriusxmSubCategorySportsLivePresenter = new SiriusxmSubCategorySportsLivePresenterImpl(this);
        initBaseFragment(mSiriusxmSubCategorySportsLivePresenter);
        mSportsLiveCategoryInfoList = new ArrayList<>();
        mSuperCategoryTitleName = superCategoryName;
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
        View view = inflater.inflate(R.layout.fragment_siriusxm_sub_category_fragment, container, false);
        mContext = view.getContext();
        mSiriusxmCommonViewUpdate = new SiriusxmCommonViewUpdate();
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext)) && getActivity() != null) {
            view = inflater.inflate(R.layout.fragment_siriusxm_sub_category_eight_point_four,
                    container, false);
            // Disable pager swipe.
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(MediaFragment.class.getSimpleName());
            if (fragment instanceof MediaFragment) {
                ((MediaFragment) fragment).showHideMediaTab(false);
            }
        }
        mSiriusxmSubCategorySportsLivePresenter = new
                SiriusxmSubCategorySportsLivePresenterImpl(this); // Presenter for SiriusCategory
        initView(view);
        addSubCategories();
        return view;
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        manageHkSubscription();
        mSiriusxmSubCategorySportsLivePresenter.getLiveSportsChannelList(); // Call to service
    }


    /**
     * @brief Fragment life cycle method onPause.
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
     * @brief Fragment life cycle method onViewCreated.
     * @param view               : Object of View.
     * @param savedInstanceState : Object of Bundle.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        int gridLayoutColSpan = MediaConstants.CONST_TWO;

        mSubCategoryLayout = new GridLayoutManager(getContext(),
                gridLayoutColSpan);
        mSubCategoryRecycler.setLayoutManager(mSubCategoryLayout);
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
            mListPageScrollerFragment = new ListPageScrollerFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_super_category_scroll_bar,
                    mListPageScrollerFragment).commitAllowingStateLoss();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        }
    }

    /**
     * @brief To initialize the Views
     * @param view : Object of the view
     */
    private void initView(View view) {
        mScrollLayout = view.findViewById(R.id.frame_layout_super_category_scroll_bar);
        mSubCategoryRecycler = view.findViewById(R.id.sub_category_recycler_view);
        mBackArrowImage = view.findViewById(R.id.linear_layout_back_press);
        mBackArrowImage.setOnClickListener(this);
        TextView subCategoryTitle = view.findViewById(R.id.sub_category_title);
        subCategoryTitle.setText(String.format("%s%s%s", mSuperCategoryTitleName,
                MediaConstants.BROWSE_CATEGORY_SLASH, MediaUtils.getStringResource(mContext,
                        hmi.common.resources.R.string.media_siriusxm_live_games_text)));
        mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        mBounceViewListener = BounceViewHelper.addRecyclerView(mSubCategoryRecycler, false);
        mSubCategoryRecycler.setOnTouchListener(this);
    }

    /**
     * @brief Method to pass the sub category info received from service to adapter.
     */
    private void addSubCategories() {
        TraceLog.entryLog();
        if (mSportsLiveCategoryInfoList != null) {
            mSubCategoryAdapter = new SiriusxmSportsSubCategoryLiveSportsFragment
                    .SiriusxmSportsSubCategoryLiveSportsAdapter(mSportsLiveCategoryInfoList,
                    mSiriusxmSubCategorySportsLivePresenter);
            mSubCategoryRecycler.setAdapter(mSubCategoryAdapter);
            SiriusxmUtils.checkAndHideScrollBar(mContext,
                    mSportsLiveCategoryInfoList.size(), mScrollLayout, mSubCategoryRecycler);
        }
        handleScrollBar();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle scroll bar fragment.
     */
    private void handleScrollBar() {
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
                if (isAdded()) {
                    super.onScrolled(recyclerView, displacementHorizontal, displacementVertical);
                    if ((MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext))) {
                        if (mSubCategoryAdapter != null) {
                            mScrollDisplacement = mScroll.onScrollComplete(mSubCategoryRecycler);
                            mScroll.updateUpDownVisibility(mSubCategoryLayout,
                                    mSubCategoryAdapter.getItemCount());
                        }
                    } else {
                        if (isAdded() && isVisible() && mSubCategoryRecycler != null) {
                            mListPageScrollerFragment.updateUpDownVisibility(mSubCategoryLayout,
                                    mSubCategoryAdapter.getItemCount());
                        }
                    }
                } else {
                    TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_NOT_ATTACHED_LOAD);
                }
            }
        };
        mSubCategoryRecycler.addOnScrollListener(mScrollListener);

        mGlobalLayoutListener = () -> {
            if ((MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext))) {
                int initialPosition = mSubCategoryRecycler.computeVerticalScrollOffset();
                initializeScroll(initialPosition);
            } else {
                if (getContext() != null && mSubCategoryRecycler != null) {
                    mListPageScrollerFragment.initialize(mSubCategoryRecycler.getHeight());
                }
            }
            if (mSubCategoryRecycler != null && mSiriusxmCommonViewUpdate != null) {
                mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(mGlobalLayoutListener, mSubCategoryRecycler);
            }
        };
        if (mSiriusxmCommonViewUpdate != null) {
            mSiriusxmCommonViewUpdate.registerGlobalLayoutListener(mGlobalLayoutListener, mSubCategoryRecycler);
        }
    }

    /**
     * @brief  Method to initialize scroll bar
     * @param position : Initial position
     */
    private void initializeScroll(int position) {
        if (mScrollDisplacement > MediaConstants.CONST_ZERO) {
            mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT,
                    mScrollDisplacement, mSubCategoryRecycler);
        } else {
            mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT, position,
                    mSubCategoryRecycler);
            mScrollDisplacement = position;
        }
    }

    /**
     *  @brief Method to get resource string.
     *  @param resourceName : Resource name.
     */
    @Override
    public String getResourceString(int resourceName) {
        return MediaUtils.getStringResource(getContext(), resourceName);
    }

    /**
     * @brief To handle the click events
     * @param v : Object of view class
     */
    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.linear_layout_back_press && getFragmentManager() != null) {
            manageBackBtnPress();
        }
    }

    /**
     * @brief Method to invoke when scrolling is finished.
     * @param position : Position offset for vertical scroll.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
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
                        "SportsSubCategoryLiveSportsFragment not attached");
            }

        } else {
            mSubCategoryRecycler.stopScroll();
            mSubCategoryRecycler.scrollBy(MediaConstants.CONST_ZERO, position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when the list is obtained from the siriusXm service
     * @param channelInfoList : List of sports live channel info.
     */
    @Override
    public void onNotifyBrowseLiveSportsList(List<MetadataInfo> channelInfoList) {
        TraceLog.entryLog();
        if (mSportsLiveCategoryInfoList != null) {
            mSportsLiveCategoryInfoList.clear();
            mSportsLiveCategoryInfoList.addAll(channelInfoList);
            TraceLog.log(Log.INFO, TAG, "LiveSports List size" + ":" + mSportsLiveCategoryInfoList.size());
            mLogUtility.info(SiriusxmHmiLogIds.SXM_LIVE_SPORTS_ON_NOTIFY_LIST, mSportsLiveCategoryInfoList.size());
            mSiriusxmSubCategorySportsLivePresenter.setLiveSportsList(mSportsLiveCategoryInfoList);
            mSubCategoryAdapter.notifyDataSetChanged();
            SiriusxmUtils.checkAndHideScrollBar(mContext, mSportsLiveCategoryInfoList.size(),
                    mScrollLayout, mSubCategoryRecycler);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To notify channel tune after click.
     */
    @Override
    public void onUpdateClick() {
        mSIriusBrowseStateChangeNotification.switchTab(MediaConstants.TabIndex.PLAYING);
        mSiriusxmSubCategorySportsLivePresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
        mSubCategoryAdapter.notifyDataSetChanged();
    }

    /**
     * @brief To notify adapter change.
     */
    @Override
    public void onNotifyAdapterChange() {
        mSubCategoryAdapter.notifyDataSetChanged();
        if (mSportsLiveCategoryInfoList != null) {
            SiriusxmUtils.checkAndHideScrollBar(mContext, mSportsLiveCategoryInfoList.size(),
                    mScrollLayout, mSubCategoryRecycler);
        }
    }

    /**
     * @brief To notify touch event.
     */
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        if (mSelectedItemPosition != MediaConstants.DEFAULT_INT_VALUE_INVALID) {
            onTouch();
        }
        return mBounceViewListener.onTouchView(view, motionEvent);
    }

    /**
     * @brief Touch event of Recyclerview item.
     */
    private void onTouch() {
        if (mSubCategoryLayout != null && mSubCategoryAdapter != null) {
            mSiriusxmSubCategorySportsLivePresenter.setCurrentFragment(MediaConstants
                    .FragmentsTag.SXM_LIVESPORTS_FRAGMENT);
            // Removing the highlighted position
            mSubCategoryAdapter.updateHighlight();
            // Making first time scrolled false.
            mIsFirstTimeScrolled = false;
            // Making highlighted item to zero
            mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        } else {
            TraceLog.log(Log.INFO, TAG, "Updating the adapter highlighter is failed");
        }
    }

    /**
     * @brief To notify on page selected.
     */
    @Override
    public void onPageSelected() {
        mSiriusxmSubCategorySportsLivePresenter.setCurrentFragment(MediaConstants
                .FragmentsTag.SXM_LIVESPORTS_FRAGMENT);
        // Hide Media Tab during tab switching to browse screen.
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            hideMediaTab();
        }
    }

    /**
     * @brief To show/hide the media tab with delay.
     */
    private void hideMediaTab() {
        if (getActivity() != null) {
            // Disable pager swipe.
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(MediaFragment.class.getSimpleName());
            if (fragment instanceof MediaFragment) {
                ((MediaFragment) fragment).showHideMediaTab(false);
            }
            mSiriusxmSubCategorySportsLivePresenter.getLiveSportsChannelList(); // Call to service
        } else {
            Handler handler = new Handler();
            handler.postDelayed(() -> {
                if (getActivity() != null) {
                    // Disable pager swipe.
                    Fragment fragment = getActivity().getSupportFragmentManager()
                            .findFragmentByTag(MediaFragment.class.getSimpleName());
                    if (fragment instanceof MediaFragment) {
                        ((MediaFragment) fragment).showHideMediaTab(false);
                    }
                    mSiriusxmSubCategorySportsLivePresenter.getLiveSportsChannelList(); // Call to service
                }
            }, MediaConstants.DELAY_MEDIA_TAB);
        }
    }

    /**
     * @brief To notify on page unselected.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.log(Log.INFO, TAG, "Page unselected");
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        TraceLog.log(Log.DEBUG, TAG, "Tune knob browse enter ");
        if (mIsFirstTimeScrolled && mSiriusxmSubCategorySportsLivePresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_LIVESPORTS_FRAGMENT) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUBCATEGORY_LIVESPORTS_TUNEKNOB_BROWSEENTER_ENTRY);
            if (mSubCategoryLayout != null && mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
                View itemView = mSubCategoryLayout.findViewByPosition(mSelectedItemPosition);
                LinearLayout subscribeContainer = itemView.findViewById(R.id.subscribe_container);
                subscribeContainer.performClick();
                subscribeContainer.setPressed(true);
                new Handler().postDelayed(() -> subscribeContainer.setPressed(false), 100);
                mSubCategoryAdapter.updateHighlight();
                mSelectedItemPosition = MediaConstants.INVALID_POSITION;
            }
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        TraceLog.log(Log.DEBUG, TAG, "Tune knob scroll left action in sports subcategory fragment");
        if (mSiriusxmSubCategorySportsLivePresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_LIVESPORTS_FRAGMENT) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUBCATEGORY_LIVESPORTS_TUNEKNOB_LEFT_STEPSIZE, stepSize);
            changeListItemPositionDown(stepSize);
        }

    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.log(Log.DEBUG, TAG, "Tune knob scroll right action in sports subcategory fragment");
        if (mSiriusxmSubCategorySportsLivePresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_LIVESPORTS_FRAGMENT) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUBCATEGORY_LIVESPORTS_TUNEKNOB_RIGHT_STEPSIZE, stepSize);
            // Change the selected list item position up.
            changeListItemPositionUp(stepSize);
        }

    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionUp(int stepSize) {
        if (!mSportsLiveCategoryInfoList.isEmpty() && mSubCategoryAdapter != null) {
            if (mSelectedItemPosition < mSubCategoryLayout.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mSubCategoryLayout.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mSubCategoryLayout.findFirstVisibleItemPosition();
            } else {
                mSelectedItemPosition = mSelectedItemPosition + stepSize;
                if (stepSize > (mSportsLiveCategoryInfoList.size() - MediaConstants.DIGIT_ONE)) {
                    mSelectedItemPosition = mSelectedItemPosition % mSportsLiveCategoryInfoList.size();
                } else if (mSelectedItemPosition > (mSportsLiveCategoryInfoList.size() - MediaConstants.DIGIT_ONE)) {
                    int value = mSelectedItemPosition - (mSportsLiveCategoryInfoList.size() - MediaConstants.DIGIT_ONE);
                    mSelectedItemPosition = value - MediaConstants.DIGIT_ONE;
                } else {
                    TraceLog.log(Log.INFO, TAG, "Invalid list position");
                }
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUBCATEGORY_LIVESPORTS_TUNEKNOB_RIGHT_HIGHLIGHT_POS,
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
                && mSiriusxmSubCategorySportsLivePresenter.getSignalState()) {
            mSubCategoryRecycler.scrollToPosition(mSelectedItemPosition);
            updateSelectedListItem(mSelectedItemPosition);
        }
    }

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionDown(int stepSize) {
        if (!mSportsLiveCategoryInfoList.isEmpty() && mSubCategoryAdapter != null) {
            if (mSelectedItemPosition < mSubCategoryLayout.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mSubCategoryLayout.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mSubCategoryLayout.findLastVisibleItemPosition();
            } else {
                int value = mSelectedItemPosition - stepSize;
                mSelectedItemPosition = value % mSportsLiveCategoryInfoList.size();
                if (mSelectedItemPosition < MediaConstants.CONST_ZERO) {
                    mSelectedItemPosition = mSportsLiveCategoryInfoList.size() + mSelectedItemPosition;
                }
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SUBCATEGORY_LIVESPORTS_TUNEKNOB_LEFT_HIGHLIGHT_POS,
                    mSelectedItemPosition);
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mSubCategoryRecycler.post(this::updateScroll);
        } else {
            TraceLog.log(Log.INFO, TAG, "list item selection not updated");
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
     * @brief Implementation of the subCategory recyclerView adapter
     */
    public class SiriusxmSportsSubCategoryLiveSportsAdapter extends RecyclerView
            .Adapter<SiriusxmSportsSubCategoryLiveSportsFragment
            .SiriusxmSportsSubCategoryLiveSportsAdapter
            .SiriusxmSportsSubCategoryLiveSportsViewHolder> {

        /**
         * List to store SubCategory.
         */
        private List<MetadataInfo> mSubCategoryAdapterList;

        /**
         * Variable to store object of ISiriusxmSubCategorySportsLivePresenter.
         */
        private ISiriusxmSubCategorySportsLivePresenter mSiriusxmSubCategorySportsLivePresenter;

        /**
         * @brief Adapter to hold sub category.
         * @param subCategory : List of SubCategoryInfo.
         * @param mSiriusxmSubCategorySportsLivePresenter : Presenter of the class.
         */
        public SiriusxmSportsSubCategoryLiveSportsAdapter(List<MetadataInfo> subCategory,
                                                          ISiriusxmSubCategorySportsLivePresenter
                                                                  mSiriusxmSubCategorySportsLivePresenter) {
            mSubCategoryAdapterList = subCategory;
            this.mSiriusxmSubCategorySportsLivePresenter = mSiriusxmSubCategorySportsLivePresenter;
        }

        /**
         * @brief ViewHolder for Sports live.
         * @param parent   : Object of ViewGroup.
         * @param viewType : Object of viewType.
         * @return View : View object.
         */
        @NonNull
        @Override
        public SiriusxmSportsSubCategoryLiveSportsFragment.SiriusxmSportsSubCategoryLiveSportsAdapter
                .SiriusxmSportsSubCategoryLiveSportsViewHolder onCreateViewHolder(
                @NonNull ViewGroup parent, int viewType) {
            View itemView = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.fragment_sxm_sports_sub_category_live_sports_tile, parent, false);
            return new SiriusxmSportsSubCategoryLiveSportsFragment
                    .SiriusxmSportsSubCategoryLiveSportsAdapter
                    .SiriusxmSportsSubCategoryLiveSportsViewHolder(itemView);
        }

        /**
         * @brief Called to display the data in the setting list item.
         * @param holder   : Instance of the SubCategoryViewHolder for the corresponding list item.
         * @param position : Position of the current list item.
         */
        @Override
        public void onBindViewHolder(@NonNull SiriusxmSportsSubCategoryLiveSportsFragment
                .SiriusxmSportsSubCategoryLiveSportsAdapter
                .SiriusxmSportsSubCategoryLiveSportsViewHolder holder, int position) {
            mSiriusxmSubCategorySportsLivePresenter.onBindRepositoryRowViewAtPosition(holder, position,
                    mSelectedItemPosition);
        }

        /**
         * @brief Function which returns the total list item count.
         * @return int : Returns the total list count.
         */
        @Override
        public int getItemCount() {
            return mSubCategoryAdapterList.size();
        }

        /**
         * @brief Method for updating the selected list item.
         * @param position : selected list position.
         */
        public void updateSelectedListItem(int position) {
            mSelectedItemPosition = position;
            boolean isTuneKnobEnabled = mSelectedItemPosition != MediaConstants.INVALID_POSITION;
            mSiriusxmSubCategorySportsLivePresenter.updateTuneKnobDetails(position, isTuneKnobEnabled);
            notifyDataSetChanged();
        }

        /**
         * @brief Method for updating the highlight of list item.
         */
        public void updateHighlight() {
            if (mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
                notifyItemChanged(mSelectedItemPosition);
                mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
            }
        }

        /**
         * @brief Inner class for ViewHolder.
         */
        public class SiriusxmSportsSubCategoryLiveSportsViewHolder extends
                CommonRecyclerViewHolder implements ISiriusLiveSportsRecyclerRowView {

            /**
             * TextView component for Away team score.
             */
            private TextView mSportsAwayTeamScore;

            /**
             * FrameLayout component for Away team abbreviation.
             */
            private FrameLayout mSportsAwayTeamAbbreviationContainer;

            /**
             * LinearLayout component for parent container.
             */
            private LinearLayout mSubscribeContainer;

            /**
             * FrameLayout component for Home team abbreviation.
             */
            private FrameLayout mSportsHomeTeamAbbreviationContainer;

            /**
             * FrameLayout component pdt container.
             */
            private FrameLayout mLiveSportsPdtContainer;

            /**
             * ConstraintLayout component for score container.
             */
            private ConstraintLayout mScoreContainer;

            /**
             * TextView component for Home team score.
             */
            private TextView mSportsHomeTeamScore;

            /**
             * TextView component for pdt text.
             */
            private TextView mPdtText;

            /**
             * TextView component for Home team score.
             */
            private TextView mSportsHomeTeamAbbreviation;

            /**
             * TextView component for Home team score.
             */
            private TextView mSportsAwayTeamAbbreviation;

            /**
             * TextView component for contextual banner.
             */
            private TextView mSportsContextualBanner;

            /**
             * TextView component for separator symbol .
             */
            private TextView mSeparator;

            /**
             * ImageView component for Away team icon.
             */
            private ImageView mSportsAwayTeamIcon;

            /**
             * ImageView component for Home team icon.
             */
            private ImageView mSportsHomeTeamIcon;

            /**
             * @param view : View object.
             * @brief Constructor of SourceListViewHolder.
             */
            private SiriusxmSportsSubCategoryLiveSportsViewHolder(View view) {
                super(view);
                mPdtText = view.findViewById(R.id.sxm_live_sports_pdt);
                mScoreContainer = view.findViewById(R.id.score_container);
                mSubscribeContainer = view.findViewById(R.id.subscribe_container);
                mLiveSportsPdtContainer = view.findViewById(R.id.sxm_live_sports_pdt_container);
                mSportsAwayTeamIcon = view.findViewById(R.id.sports_live_image_away_team_icon);
                mSportsHomeTeamIcon = view.findViewById(R.id.sports_live_image_home_team_icon);
                mSportsContextualBanner = view.findViewById(R.id.live_sports_channel_list_contextual_banner);
                mSeparator = view.findViewById(R.id.team_seperator);
                mSportsAwayTeamScore = view.findViewById(R.id.sports_live_away_team_score);
                mSportsHomeTeamScore = view.findViewById(R.id.sports_live_home_team_score);
                mSportsAwayTeamAbbreviationContainer = view.findViewById(R.id.away_team_abbreviation);
                mSportsHomeTeamAbbreviationContainer = view.findViewById(R.id.home_team_abbreviation);
                mSportsHomeTeamAbbreviation = view.findViewById(R.id.home_team_abbreviation_text);
                mSportsAwayTeamAbbreviation = view.findViewById(R.id.away_team_abbreviation_text);
                RelativeLayout mSportsParentContainer = view.findViewById(R.id.sports_parent_container);
                mSubscribeContainer.setOnClickListener(v -> {
                    TraceLog.entryLog();
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SUBCATEGORY_FRAGMENT_LIVE_SPORTS_ONCLICK,
                            getAdapterPosition());
                    mSiriusxmSubCategorySportsLivePresenter.onItemClick(getAdapterPosition());
                });
                setRootView(mSportsParentContainer);

            }

            /**
             * @brief Display the home team logo.
             * @param homeLogo : Home  team logo.
             * @param homeAbbreviation : Home team abbreviation.
             */
            @Override
            public void displayHomeLogoTrue(String homeLogo, String homeAbbreviation) {
                if (!TextUtils.isEmpty(homeLogo)) {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SUB_CATEGORY_LIVE_HOME_TEAM_ABVN,
                            homeAbbreviation);
                    mSportsHomeTeamIcon.setImageURI(Uri.parse(homeLogo));
                    if (mSportsHomeTeamIcon.getDrawable() == null) {
                        mSportsHomeTeamIcon.setVisibility(View.GONE);
                        mSportsHomeTeamAbbreviationContainer.setVisibility(View.VISIBLE);
                        mSportsHomeTeamAbbreviation.setText(homeAbbreviation);
                    } else {
                        mSportsHomeTeamIcon.setVisibility(View.VISIBLE);
                        mSportsHomeTeamAbbreviationContainer.setVisibility(View.GONE);
                    }
                } else {
                    mSportsHomeTeamIcon.setVisibility(View.GONE);
                    mSportsHomeTeamAbbreviationContainer.setVisibility(View.VISIBLE);
                    mSportsHomeTeamAbbreviation.setText(homeAbbreviation);
                }
            }

            /**
             * @brief Display the home team Abbreviation.
             * @param homeAbbreviation : Home team Abbreviation.
             */
            @Override
            public void displayHomeTeamAbvn(String homeAbbreviation) {
                mSportsHomeTeamIcon.setVisibility(View.GONE);
                mSportsHomeTeamAbbreviationContainer.setVisibility(View.VISIBLE);
                mSportsHomeTeamAbbreviation.setText(homeAbbreviation);
            }

            /**
             * @brief Display the away team Abbreviation.
             * @param awayAbbreviation : Away team Abbreviation.
             */
            @Override
            public void displayAwayTeamAbvn(String awayAbbreviation) {
                mSportsAwayTeamIcon.setVisibility(View.GONE);
                mSportsAwayTeamAbbreviationContainer.setVisibility(View.VISIBLE);
                mSportsAwayTeamAbbreviation.setText(awayAbbreviation);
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
                mSportsContextualBanner.setVisibility(status);
                mSportsContextualBanner.setText(SiriusxmUtils.textWrapper(text,
                        SiriusXmConstants.SIRIUSXM_CONTEXTUAL_CHAR_LIMIT));
                mSubscribeContainer.setAlpha(alpha);
                mSportsContextualBanner.setBackgroundResource(drawable);
            }

            /**
             * @brief Method for updating the contextual banner view.
             * @param banner : Contextual banner text.
             * @param isSubscribed : Boolean value for is subscribe.
             * @param isFreeToAir : Boolean value for is Free to air.
             * @param isUpSell : Boolean value for is Upgrade to Listen.
             */
            @Override
            public void updateBannerView(String banner, Boolean isSubscribed, Boolean isFreeToAir,
                                         Boolean isUpSell) {
                SiriusxmUtils.updateCustomBanner(mSportsContextualBanner, mSubscribeContainer,
                        banner, isSubscribed, isFreeToAir, mContext, false);
            }

            /**
             * @brief Display the away team logo.
             * @param visitorLogo : Away team logo.
             * @param visitorAbbreviation : Away team Abbreviation.
             */
            @Override
            public void displayAwayLogoTrue(String visitorLogo, String visitorAbbreviation) {
                if (!TextUtils.isEmpty(visitorLogo)) {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SUB_CATEGORY_LIVE_AWAY_TEAM_ABVN,
                            visitorAbbreviation);
                    mSportsAwayTeamIcon.setImageURI(Uri.parse(visitorLogo));
                    if (mSportsAwayTeamIcon.getDrawable() == null) {
                        mSportsAwayTeamIcon.setVisibility(View.GONE);
                        mSportsAwayTeamAbbreviationContainer.setVisibility(View.VISIBLE);
                        mSportsAwayTeamAbbreviation.setText(visitorAbbreviation);
                    } else {
                        mSportsAwayTeamIcon.setVisibility(View.VISIBLE);
                        mSportsAwayTeamAbbreviationContainer.setVisibility(View.GONE);
                    }
                } else {
                    mSportsAwayTeamIcon.setVisibility(View.GONE);
                    mSportsAwayTeamAbbreviationContainer.setVisibility(View.VISIBLE);
                    mSportsAwayTeamAbbreviation.setText(visitorAbbreviation);
                }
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
             * @brief To set the color of final game state.
             */
            @Override
            public void setFinalColor() {
                mSportsContextualBanner.setBackgroundResource(R.color.popup_primary_button_background_30);
                mSportsContextualBanner.setTextColor(Color.WHITE);
            }

            /**
             * @brief To set the color of in progress game state.
             */
            @Override
            public void setInProgressColor() {
                mSportsContextualBanner.setBackgroundResource(R.color.color_siriusxm_now_play_channel_number_blue_bg);
                mSportsContextualBanner.setTextColor(Color.WHITE);
            }

            /**
             * @brief To set the color of normal game state.
             */
            @Override
            public void setNormalColor() {
                mSportsContextualBanner.setBackgroundResource(R.color.color_siriusxm_now_play_channel_number_blue_bg);
                mSportsContextualBanner.setTextColor(Color.WHITE);
            }

            /**
             * @brief To hide the seperator view.
             */
            @Override
            public void hideView() {
                mSeparator.setVisibility(View.INVISIBLE);
            }

            /**
             * @brief To display the text for game state.
             * @param gameTime : Game time for the live game.
             */
            @Override
            public void displayPdt(String gameTime) {
                mScoreContainer.setVisibility(View.GONE);
                mLiveSportsPdtContainer.setVisibility(View.VISIBLE);
                mPdtText.setText(gameTime);
                mPdtText.setTextSize(MediaConstants.GAME_TIME_TEXT_SIZE);

            }

            /**
             * @brief For setting is contextual banner.
             * @param gameState : Game state of the channel.
             */
            @Override
            public void displayContextualBannerGameState(String gameState) {
                mSportsContextualBanner.setVisibility(View.VISIBLE);
                mSportsContextualBanner.setText(gameState);
                mSubscribeContainer.setAlpha(SiriusXmConstants.SIRIUSXM_CONTEXTUAL_FULL_ALPHA);

            }

            /**
             * @brief For setting is contextual banner.
             * @param currentDivision : Current state of the channel.
             */
            @Override
            public void displayContextualBannerCurrentDivision(String currentDivision) {
                mSportsContextualBanner.setVisibility(View.VISIBLE);
                mSportsContextualBanner.setText(currentDivision);
                mSubscribeContainer.setAlpha(SiriusXmConstants.SIRIUSXM_CONTEXTUAL_FULL_ALPHA);
            }

            /**
             * @brief For setting home team score.
             * @param gameHomeScore : Score of the home team.
             */
            @Override
            public void displayHomeTeamScore(String gameHomeScore) {
                mSportsHomeTeamScore.setVisibility(View.VISIBLE);
                mSportsHomeTeamScore.setText(gameHomeScore);
                mSeparator.setVisibility(View.VISIBLE);
                mSeparator.setText(MediaConstants.SPACE_HYPHEN_STRING);
            }

            /**
             * @brief For setting home team Name.
             * @param gameHomeName : Name of the home team.
             */
            @Override
            public void displayHomeTeamName(String gameHomeName) {
                mSportsHomeTeamScore.setVisibility(View.VISIBLE);
                mSportsHomeTeamScore.setText(gameHomeName);
                mSeparator.setVisibility(View.VISIBLE);
                mSeparator.setText("@");
            }

            /**
             * @brief For setting away team Name.
             * @param gameAwayName : Name of the away team.
             */
            @Override
            public void displayAwayTeamName(String gameAwayName) {
                mSportsAwayTeamScore.setVisibility(View.VISIBLE);
                mSportsAwayTeamScore.setText(gameAwayName);
                mSeparator.setVisibility(View.VISIBLE);
                mSeparator.setText("@");
            }

            /**
             * @brief For hiding the pdt container.
             */
            @Override
            public void hidePdtContainer() {
                mLiveSportsPdtContainer.setVisibility(View.GONE);
                mScoreContainer.setVisibility(View.VISIBLE);
            }

            /**
             * @brief For setting away team score.
             * @param gameVisitorScore : Score of the away team
             */
            @Override
            public void displayAwayTeamScore(String gameVisitorScore) {
                mSportsAwayTeamScore.setVisibility(View.VISIBLE);
                mSportsAwayTeamScore.setText(gameVisitorScore);
                mSeparator.setVisibility(View.VISIBLE);
                mSeparator.setText(MediaConstants.SPACE_HYPHEN_STRING);
            }

            /**
             * @brief For display Already playing channel.
             */
            @Override
            public void showAlreadyPlayingChannel() {
                mSIriusBrowseStateChangeNotification.switchTab(MediaConstants.TabIndex.PLAYING);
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
     * @brief Method to handle back button press.
     */
    private void manageBackBtnPress() {
        mSiriusxmSubCategorySportsLivePresenter
                .setCurrentFragment(MediaConstants.FragmentsTag.CATEGORY_FRAGMENT);
        // Enable pager swipe.
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext)) && getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(MediaFragment.class.getSimpleName());
            if (fragment instanceof MediaFragment) {
                ((MediaFragment) fragment).showHideMediaTab(true);
            }
        }
        getFragmentManager().popBackStack();
    }

    /**
     * @brief Method to handle back button press.
     */
    @Override
    public void onBackButtonPressed() {
        manageBackBtnPress();
    }

    /**
     * @brief Method to manage hardkey subscription.
     */
    private void manageHkSubscription() {
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mBackArrowImage != null
                    && mBackArrowImage.getVisibility() == View.VISIBLE) {
                mSiriusxmSubCategorySportsLivePresenter.subscribeHkBackBtn();
                mIsHkRegistered = Boolean.TRUE;
                TraceLog.log(Log.INFO, TAG, "subscribeHKBackBtn called "
                        + "from SiriusxmSportsSubCategoryLiveSportsFragment");

            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_CATEGORY_CATEGORY_LIST_WITH_LIVE_SPORTS,
                        "manageHkSubscription :mBtnBackButton is NULL");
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
                mSiriusxmSubCategorySportsLivePresenter.unsubscribeHkBackBtn();
                mIsHkRegistered = Boolean.FALSE;
                TraceLog.log(Log.INFO, TAG, "subscribeHKBackBtn called from UnSubscribeHKBackBtn");
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_CATEGORY_CATEGORY_LIST_WITH_LIVE_SPORTS,
                        "manageHkUnsubscription :mBtnBackButton is NULL");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Screen variant is not 8.4");
        }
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
}