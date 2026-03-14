/**
 * @file        SiriusxmForYouFragment.java
 * @brief       Fragment class used to show for you list of siriusXm
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Richu Alexander
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import static com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants.CONST_ZERO;
import static com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants.SIRIUSXM_CONTEXTUAL_FULL_ALPHA;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.media.AudioManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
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
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.keysense.MediaKeySenseManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmForYouPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmForYouPresenterImpl;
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
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ForYouInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation for SiriusxmForYouFragment class.
 *        This class contains the for you list of siriusXm.
 *        and also extends BrowseFragment class.
 */
public class SiriusxmForYouFragment extends MediaBaseFragment implements
        ListPageScrollerFragment.ScrollFragmentInteractionListener, IBasePager,
        ISiriusxmForYouView, ScrollBarFragment.ScrollFragmentInteractionListener, View.OnClickListener,
        View.OnTouchListener {

    /**
     * Variable to store object of FastScrollRecyclerView.
     */
    private FastScrollRecyclerView mForYouRecycler;

    /**
     * Variable to store object of FrameLayout.
     */
    private FrameLayout mContentFrame;

    /**
     * Variable to store object of FrameLayout.
     */
    private FrameLayout mLoaderFrame;

    /**
     * Variable to store object of loading screen text.
     */
    private TextView mLoadingText;

    /**
     * Variable to store SiriusBrowseStateChangeNotification.
     */
    private SiriusBrowseStateChangeNotification mSIriusBrowseStateChangeNotification;

    /**
     * Variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Variable to store object of ListPageScrollerFragment.
     */
    private ListPageScrollerFragment mScrollFragment;

    /**
     * Object of adapter class
     */
    private ForYouAdapter mForYouAdapter;

    /**
     * List to store object of ISiriusxmForYouPresenter.
     */
    private ISiriusxmForYouPresenter mSiriusxmForYouPresenter;

    /**
     * variable to store Context.
     */
    private Context mContext;

    /**
     * Variable to store super category title.
     */
    private String mTitle;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store scroll bar layout.
     */
    private FrameLayout mScrollLayout;

    /**
     * Variable to store bounce view event listener for intercept touch event.
     */
    private BounceViewListener mBounceViewListener;

    /**
     * Variable to store instance of SiriusxmCommonViewUpdate.
     */
    private SiriusxmCommonViewUpdate mSiriusxmCommonViewUpdate;

    /**
     * Variable to store ScrollFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * Variable to hold OnGlobalLayoutListener object for vertical scrollbar initialisation.
     */
    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * Int Variable to store the displacement value for scroll bar.
     */
    private int mScrollDisplacement;

    /**
     * Int Variable to store the GridLayoutManager.
     */
    private GridLayoutManager mForYouLayoutManager;

    /**
     * List to store object of ForYouInfo.
     */
    private List<ForYouInfo> mForYouList = new ArrayList<>();

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * Variable to store a flag value to check if TuneKnob is enabled or not.
     */
    private boolean mIsTuneKnobEnabled = false;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;

    /**
     * Default constructor
     */
    public SiriusxmForYouFragment() {
        mSiriusxmForYouPresenter = new
                SiriusxmForYouPresenterImpl(this); // Presenter for SiriusCategory
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        initBaseFragment(mSiriusxmForYouPresenter);
    }

    /**
     * @brief Fragment life cycle method onCreateView.
     * @param inflater : Object of LayoutInflater.
     * @param container : Object of ViewGroup.
     * @param savedInstanceState : Object of Bundle.
     * @return View : View object.
     */
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        final View view = inflater.inflate(R.layout.fragment_siriusxm_foryou_fragment, container, false);
        mContext = view.getContext();
        mSiriusxmCommonViewUpdate = new SiriusxmCommonViewUpdate();
        if (MediaUtils.isSeven(mContext) && getActivity() != null) {
            // Disable pager swipe.
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(MediaFragment.class.getSimpleName());
            if (fragment instanceof MediaFragment) {
                ((MediaFragment) fragment).showHideMediaTab(false);
            }
        }
        return view;
    }

    /**
     * @brief Fragment life cycle method onStart().
     */
    @Override
    public void onStart() {
        super.onStart();
        mLoaderFrame.setVisibility(View.VISIBLE);
        mContentFrame.setVisibility(View.GONE);
        boolean linearTunerVisibilityStatus = ServiceInterfaceManager.getInstance()
                .getMediaHmiData().getLinearTunerStatus();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_PRESET_LINEAR_TUNER_SHOWN, linearTunerVisibilityStatus);
        if (mSiriusxmForYouPresenter != null) {
            mSiriusxmForYouPresenter.getForYouList();
            if ((isVisible() || mSiriusxmForYouPresenter.getTabIndex() == MediaConstants.TabIndex.BROWSE)
            && !linearTunerVisibilityStatus) {
                mSiriusxmForYouPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SXM_FORYOU_FRAGMENT);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mSiriusxmForYouPresenter onStart");
        }
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        mSelectedItemPosition = MediaConstants.INVALID_POSITION;
    }

    /**
     * @brief Fragment life cycle method onViewCreated.
     * @param view : Object of View.
     * @param savedInstanceState : Object of Bundle.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initView(view);

        mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);

        int gridLayoutColSpan = MediaConstants.CONST_TWO;
        mForYouLayoutManager = new GridLayoutManager(getContext(),
                gridLayoutColSpan);
        mForYouRecycler.setLayoutManager(mForYouLayoutManager);
        initializeScrollBar();
        setForYouAdapter(new ArrayList<>());
    }

    /**
     * @brief Fragment lifecycle method onDestroy.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        if (mForYouRecycler != null) {
            if (mGlobalLayoutListener != null) {
                if (mSiriusxmCommonViewUpdate != null) {
                    mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(mGlobalLayoutListener, mForYouRecycler);
                    mSiriusxmCommonViewUpdate = null;
                }
            }
            if (mScrollListener != null) {
                mForYouRecycler.removeOnScrollListener(mScrollListener);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add scroll bar fragment.
     */
    private void initializeScrollBar() {
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            mScroll = new ScrollBarFragment();
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.frame_layout_for_you_scroll_bar, mScroll)
                    .commitAllowingStateLoss();
            mScroll.addScrollFragmentInteractionListener(this);
            if (mForYouRecycler != null) {
                mForYouRecycler.setFastScrollEnabled(false);
                mForYouRecycler.setVerticalScrollBarEnabled(false);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "Foryou recycler is null");
            }
        } else {
            mScrollFragment = new ListPageScrollerFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_for_you_scroll_bar,
                    mScrollFragment).commitAllowingStateLoss();
            mScrollFragment.addScrollFragmentInteractionListener(this);
        }
    }

    /**
     * @brief Method to initialize List page scroll fragment
     */
    private void initializeListPageScrollerFragment() {
        mScrollListener = new RecyclerView.OnScrollListener() {
            /**
             * @param recyclerView           : Object of the recycler view.
             * @param displacementHorizontal : Horizontal displacement.
             * @param displacementVertical   : Vertical displacement.
             * @brief Method notifies the Scroll Bar that the scroll view has changed.
             */
            @Override
            public void onScrolled(RecyclerView recyclerView, int displacementHorizontal,
                                   int displacementVertical) {
                super.onScrolled(recyclerView, displacementHorizontal, displacementVertical);
                mScrollFragment.updateUpDownVisibility((LinearLayoutManager)
                        mForYouRecycler.getLayoutManager(), mForYouAdapter.getItemCount());
            }
        };
        if (mForYouRecycler != null) {
            mForYouRecycler.addOnScrollListener(mScrollListener);
            if (mGlobalLayoutListener == null) {
                mGlobalLayoutListener = () -> {
                    if (getContext() != null && mSiriusxmCommonViewUpdate != null && mForYouRecycler != null) {
                        mScrollFragment.initialize(mForYouRecycler.getHeight());
                        mSiriusxmCommonViewUpdate
                                .unRegisterGlobalLayoutListener(mGlobalLayoutListener, mForYouRecycler);
                    }
                };
            } else {
                TraceLog.log(Log.WARN, TAG, "mGlobalLayoutListener is not null");
            }
            if (mSiriusxmCommonViewUpdate != null && mGlobalLayoutListener != null) {
                mSiriusxmCommonViewUpdate.registerGlobalLayoutListener(mGlobalLayoutListener, mForYouRecycler);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "Foryou recycler is null");
        }


    }

    /**
     * @brief Method to initialize scroll bar fragment
     */
    private void initializeScrollBarFragment() {
        // Vertical ScrollBar initialization.
        mScrollListener = new RecyclerView.OnScrollListener() {
            /**
             * @param recyclerView           : Object of the recycler view.
             * @param displacementHorizontal : Horizontal displacement.
             * @param displacementVertical   : Vertical displacement.
             * @brief Method notifies the Scroll Bar that the scroll view has changed.
             */
            @Override
            public void onScrolled(RecyclerView recyclerView, int displacementHorizontal,
                                   int displacementVertical) {
                super.onScrolled(recyclerView, displacementHorizontal, displacementVertical);
                if (isAdded()) {
                    if (mForYouAdapter != null) {
                        if (mScroll != null && mForYouRecycler != null) {
                            mScrollDisplacement = mScroll.onScrollComplete(mForYouRecycler);
                            mScroll.updateUpDownVisibility(mForYouLayoutManager,
                                    mForYouAdapter.getItemCount());
                        } else {
                            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                    "Foryou recycler is null");
                        }
                    } else {
                        TraceLog.log(Log.INFO, TAG, "mSubCategoryAdapter is null");
                    }

                } else {
                    TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_NOT_ATTACHED_LOAD);
                }
            }
        };

        if (mForYouRecycler != null) {

            mForYouRecycler.addOnScrollListener(mScrollListener);
            if (mGlobalLayoutListener == null) {
                mGlobalLayoutListener = () -> {
                    if (mForYouRecycler != null) {
                        int initialPosition = mForYouRecycler.computeVerticalScrollOffset();
                        if (mScroll != null) {
                            if (mScrollDisplacement > MediaConstants.CONST_ZERO) {
                                mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT,
                                        mScrollDisplacement, mForYouRecycler);
                            } else {
                                mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT,
                                        initialPosition, mForYouRecycler);
                                mScrollDisplacement = initialPosition;
                            }
                        }
                        if (mSiriusxmCommonViewUpdate != null) {
                            mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(
                                    mGlobalLayoutListener, mForYouRecycler);
                        }
                    } else {
                        mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                                "Foryou Recycler is nulll");
                    }
                };
            } else {
                TraceLog.log(Log.WARN, TAG, "mGlobalLayoutListener is not null");
            }
            if (mSiriusxmCommonViewUpdate != null && mGlobalLayoutListener != null) {
                mSiriusxmCommonViewUpdate.registerGlobalLayoutListener(mGlobalLayoutListener, mForYouRecycler);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "For you Recycler is null");
        }
    }

    /**
     * @brief Method to initialize the views.
     * @param view : Object of view.
     */
    private void initView(View view) {
        mScrollLayout = view.findViewById(R.id.frame_layout_for_you_scroll_bar);
        mLoaderFrame = view.findViewById(R.id.loaderFrameLayout);
        mLoadingText = view.findViewById(R.id.text_sirius_loader_title);

        //To set the loader frame text, "One moment please..."
        mLoadingText.setText(mContext.getResources()
                .getText(hmi.common.resources.R.string.media_siriusxm_for_you_one_moment_please));

        mContentFrame = view.findViewById(R.id.contentFrameLayout);
        mForYouRecycler = view.findViewById(R.id.for_you_recycler_view);
        mBounceViewListener = BounceViewHelper.addRecyclerView(mForYouRecycler, false);
        mForYouRecycler.setOnTouchListener(this);
        LinearLayout backArrowLayout = view.findViewById(R.id.linear_layout_back_press);
        backArrowLayout.setOnClickListener(this);
        TextView superCategoryTitle = view.findViewById(R.id.for_you_title);
        superCategoryTitle.setText(String.format("%s%s%s", MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_tabview_name_browse),
                MediaConstants.BROWSE_CATEGORY_SLASH,
                mTitle));
    }

    /**
     * @brief Method to pass the category info received from service to adapter.
     * @param forYouInfoList : List of for you channels.
     */
    private void setForYouAdapter(List<ForYouInfo> forYouInfoList) {
        TraceLog.entryLog();
        mForYouAdapter = new ForYouAdapter(forYouInfoList);
        if (mForYouRecycler != null) {
            mForYouRecycler.setAdapter(mForYouAdapter);
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "Foryou recycler is null");
        }
        if (forYouInfoList != null) {
            TraceLog.log(Log.INFO, TAG, "For you list" + forYouInfoList.size());
            mLogUtility.info(SiriusxmHmiLogIds.SXM_FOR_YOU_ON_NOTIFY_LIST, forYouInfoList.size());
            SiriusxmUtils.checkAndHideScrollBar(mContext, forYouInfoList.size(),
                    mScrollLayout, mForYouRecycler);
        } else {
            mScrollLayout.setVisibility(View.INVISIBLE);
            TraceLog.log(Log.INFO, TAG, "For you list empty");
        }
        handleScrollBar();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to scroll list.
     * @param position : Position of the view.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        if (mForYouRecycler != null) {
            if ((MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext))) {
                if (isAdded()) {
                    if (mForYouLayoutManager.findLastVisibleItemPosition()
                            - mForYouLayoutManager.findFirstVisibleItemPosition()
                            == mForYouRecycler.getAdapter().getItemCount() - MediaConstants.CONST_ONE) {
                        mForYouRecycler.smoothScrollToPosition(position);
                    } else {
                        mForYouRecycler.scrollToPosition(position);
                    }
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_SCROLL_DONE);
                } else {
                    TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_SCROLL_DONE,
                            "ForYouFragment not attached");
                }

            } else {
                mForYouRecycler.stopScroll();
                mForYouRecycler.scrollBy(MediaConstants.CONST_ZERO, position);
            }
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "Foryou recycler is null");
        }

        TraceLog.exitLog();
    }

    /**
     * @brief Onclick events is handled here.
     * @param view : Object of view.
     */
    @Override
    public void onClick(View view) {
        int id = view.getId();
        if (id == R.id.linear_layout_back_press && getFragmentManager() != null) {
            if (MediaUtils.isSeven(mContext) && getActivity() != null) {
                // Enable pager swipe.
                Fragment fragment = getActivity().getSupportFragmentManager()
                        .findFragmentByTag(MediaFragment.class.getSimpleName());
                if (fragment instanceof MediaFragment) {
                    ((MediaFragment) fragment).showHideMediaTab(true);
                }
            }
            if (mSiriusxmForYouPresenter != null) {
                mSiriusxmForYouPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SUPER_CATEGORY_FRAGMENT);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "mSiriusxmForYouPresenteris null");
            }
            getFragmentManager().popBackStack();
        }
    }

    /**
     * @brief  Method to get keySense value.
     * @return int : Returns keySense value.
     */
    public int getKeySenseValue() {
        int value = MediaConstants.KeySenseMuteStatus.MUTE_OFF;
        if (mSiriusxmForYouPresenter != null) {
            value = mSiriusxmForYouPresenter.getKeySenseValue();
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "mSiriusxmForYouPresenter is null");
        }
        return value;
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
                }
            }, MediaConstants.DELAY_MEDIA_TAB);
        }
    }

    /**
     * @brief Method to notify For you channel list.
     * @param forYouInfoList : List of For you channel info.
     */
    @Override
    public void onNotifyForYouList(List<ForYouInfo> forYouInfoList) {
        TraceLog.entryLog();
        if (forYouInfoList != null && mForYouList != null) {
            TraceLog.log(Log.INFO, TAG, "forYouInfoList" + "Size" + forYouInfoList.size());
            mForYouList.clear();
            mForYouList.addAll(forYouInfoList);
            startTimer(forYouInfoList);
        }
        TraceLog.exitLog();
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
     * @param forYouInfoList : For you list obtained from service.
     * @brief This method is to show the loading screen for one second.
     */
    private void startTimer(List<ForYouInfo> forYouInfoList) {
        Handler handler = new Handler();
        handler.postDelayed(() -> {
            setForYouAdapter(forYouInfoList);
            if (forYouInfoList.size() > SiriusxmConstants.ZERO_VALUE) {
                mLoaderFrame.setVisibility(View.GONE);
                mContentFrame.setVisibility(View.VISIBLE);
            } else {
                mLoaderFrame.setVisibility(View.VISIBLE);
                mContentFrame.setVisibility(View.GONE);
            }
        }, SiriusXmConstants.SIRIUSXM_LOADING_TIMER);
    }

    /**
     * @brief To notify adapter change.
     */
    @Override
    public void onNotifyAdapterChange() {
        TraceLog.entryLog();
        if (mForYouAdapter != null) {
            mForYouAdapter.notifyDataSetChanged();
        }
        TraceLog.exitLog();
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
     * @brief Touch event of Recyclerview item.
     * @param highlightPosition : Highlight item position.
     */
    public void onTouchEvent(int highlightPosition) {
        if (mForYouLayoutManager != null && mForYouAdapter != null) {
            mForYouAdapter.updateHighlight();
            // Making first time scrolled false.
            mIsFirstTimeScrolled = false;
            // Making highlighted item to zero
            mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        } else {
            TraceLog.log(Log.INFO, TAG, "Updating the adapter highlighter is failed");
        }
    }

    /**
     * @brief Method to notify siriusxm For you fragment selected.
     */
    @Override
    public void onPageSelected() {
        TraceLog.entryLog();
        if (isVisible() || (mSiriusxmForYouPresenter != null
                && mSiriusxmForYouPresenter.getTabIndex() == MediaConstants.TabIndex.BROWSE)) {
            mSiriusxmForYouPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SXM_FORYOU_FRAGMENT);
        }
        // Removing the highlighted position
        updateSelectedListItem(MediaConstants.INVALID_POSITION);
        // Making first time scrolled false.
        mIsFirstTimeScrolled = false;
        // Making highlighted item to zero
        mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        if (MediaUtils.isSeven(mContext)) {
            // Hide Media Tab during tab switching to browse screen.
            hideMediaTab();
        }
        if (mSiriusxmForYouPresenter != null) {
            mSiriusxmForYouPresenter.getForYouList(); // To refresh the list.
        } else {
            mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "Foryou recycler is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        TraceLog.log(Log.DEBUG, TAG, "Tune knob browse enter ");
        if (mIsFirstTimeScrolled && (mSiriusxmForYouPresenter != null
                && mSiriusxmForYouPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_FORYOU_FRAGMENT)
                && mForYouList != null && !mForYouList.isEmpty()
                && mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_FORYOU_TUNEKNOB_BROWSEENTER_ENTRY, "ForYouFragment");
            //Item selection
            View itemView = mForYouLayoutManager.findViewByPosition(mSelectedItemPosition);
            if (itemView != null) {
                itemView.performClick();
                itemView.setPressed(true);
                if (mForYouAdapter != null) {
                    mForYouAdapter.updateHighlight();
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "mForYouAdapter is null");
                }
                new Handler().postDelayed(() -> itemView.setPressed(false), 100);
            }
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action in For you fragment" + stepSize);
        if (mForYouList != null && !mForYouList.isEmpty() && (mSiriusxmForYouPresenter != null
                && mSiriusxmForYouPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_FORYOU_FRAGMENT)) {
            // Change the selected list item position up.
            mLogUtility.info(SiriusxmHmiLogIds.SXM_FORYOU_TUNEKNOB_RIGHT_STEPSIZE, stepSize);
            changeListItemPositionUp(stepSize);
        } else {
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action not required:");
        }
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionUp(int stepSize) {
        if (mForYouAdapter != null) {
            if (mSelectedItemPosition < mForYouLayoutManager.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mForYouLayoutManager.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mForYouLayoutManager.findFirstVisibleItemPosition();
            } else {
                mSelectedItemPosition = mSelectedItemPosition + stepSize;
                if (mForYouList != null) {
                    if (stepSize > (mForYouList.size() - MediaConstants.DIGIT_ONE)) {
                        mSelectedItemPosition = mSelectedItemPosition % mForYouList.size();
                    } else if (mSelectedItemPosition > (mForYouList.size() - MediaConstants.DIGIT_ONE)) {
                        int value = mSelectedItemPosition - (mForYouList.size() - MediaConstants.DIGIT_ONE);
                        mSelectedItemPosition = value - MediaConstants.DIGIT_ONE;
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Invalid list position");
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "mForYouList is null");
                }
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_FORYOU_TUNEKNOB_RIGHT_HIGHLIGHT_POS,
                    mSelectedItemPosition);
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            if (mForYouRecycler != null) {
                mForYouRecycler.post(this::updateScroll);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "Foryou recycler is null");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "list item selection not updated");
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        if (mForYouList != null && !mForYouList.isEmpty() && (mSiriusxmForYouPresenter != null
                && mSiriusxmForYouPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_FORYOU_FRAGMENT)) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_FORYOU_TUNEKNOB_LEFT_STEPSIZE, stepSize);
            changeListItemPositionDown(stepSize);
        } else {
            // Event of scroll left.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action not required:");

        }
    }

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionDown(int stepSize) {
        if (mForYouAdapter != null) {
            if (mSelectedItemPosition < mForYouLayoutManager.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mForYouLayoutManager.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mForYouLayoutManager.findLastVisibleItemPosition();
            } else {
                int value = mSelectedItemPosition - stepSize;
                if (mForYouList != null) {
                    mSelectedItemPosition = value % mForYouList.size();
                    if (mSelectedItemPosition < MediaConstants.CONST_ZERO) {
                        mSelectedItemPosition = mForYouList.size() + mSelectedItemPosition;
                    }
                } else {
                    mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                            "mForYouList is null");
                }
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_FORYOU_TUNEKNOB_LEFT_HIGHLIGHT_POS,
                    mSelectedItemPosition);
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            if (mForYouRecycler != null) {
                mForYouRecycler.post(this::updateScroll);
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "Foryou recycler is null");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "list item selection not updated");
        }
    }

    /**
     * @brief Method to update scroll
     */
    private void updateScroll() {
        if (mSiriusxmForYouPresenter != null && mSiriusxmForYouPresenter.getSignalState()
                && mSelectedItemPosition != MediaConstants.INVALID_POSITION && mForYouRecycler != null) {
            mForYouRecycler.scrollToPosition(mSelectedItemPosition);
            updateSelectedListItem(mSelectedItemPosition);
        }
    }

    /**
     * @brief Method to highlight preset list item in super category grid fragment.
     * @param position : position of selected item.
     */
    private void updateSelectedListItem(int position) {
        if (mForYouAdapter != null) {
            mForYouAdapter.updateSelectedListItem(position);
        }
    }

    /**
     * @brief Method to notify siriusxm For You fragment unselected.
     */
    @Override
    public void onPageUnSelected() {
        TraceLog.log(Log.INFO, TAG, "Unselected");
    }

    /**
     * @brief To set the super category name for ForYou fragment.
     * @param superCategoryName : Super category name.
     */
    public void setSuperCategoryName(String superCategoryName) {
        mTitle = superCategoryName;
    }

    /**
     * @brief Adapter class for the recycler
     */
    public class ForYouAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

        /**
         * List to store ForYouInfo.
         */
        private List<ForYouInfo> mForYouAdapterList;

        /**
         * @brief Adapter to hold For you list.
         * @param category : List of For you items.
         */
        ForYouAdapter(List<ForYouInfo> category) {
            // Sonarqube fix
            this.mForYouAdapterList = (category != null ? new ArrayList<>(category) : null);
        }

        /**
         * @brief Method to get the view type.
         * @param position : Position of the view.
         * @return viewType : View type.
         */
        @Override
        public int getItemViewType(int position) {
            int viewType = SiriusXmConstants.ForYouTileTypes.LIVE_CHANNEL;
            ForYouInfo forYouInfoLiveChannel = mForYouAdapterList.get(position);
            if (forYouInfoLiveChannel.getForYouTileType().equalsIgnoreCase(SiriusXmConstants.SXM_SPORTS)) {
                viewType = SiriusXmConstants.ForYouTileTypes.LIVE_SPORTS;
            }
            return viewType;
        }

        /**
         * @brief ViewHolder for For you list.
         * @param parent : Object of ViewGroup.
         * @param viewType : Object of viewType.
         * @return ForYouAdapter.ForYouLiveChannelViewHolder : Object of View.
         */
        @NonNull
        @Override
        public RecyclerView.ViewHolder onCreateViewHolder(
                @NonNull ViewGroup parent, int viewType) {
            View itemView = null;
            RecyclerView.ViewHolder viewHolder = null;

            switch (viewType) {
                case SiriusXmConstants.ForYouTileTypes.LIVE_CHANNEL:
                    itemView = LayoutInflater.from(parent.getContext())
                            .inflate(R.layout.fragment_sxm_for_you_live_tile, parent, false);
                    viewHolder = new ForYouLiveChannelViewHolder(itemView);
                    break;
                case SiriusXmConstants.ForYouTileTypes.LIVE_SPORTS:
                    itemView = LayoutInflater.from(parent.getContext())
                            .inflate(R.layout.fragment_sxm_for_you_sports_tile, parent, false);
                    viewHolder = new ForYouSportsViewHolder(itemView);
                    break;
                default:
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "invalid");
                    itemView = LayoutInflater.from(parent.getContext())
                            .inflate(R.layout.fragment_sxm_for_you_live_tile, parent, false);
                    viewHolder = new ForYouLiveChannelViewHolder(itemView);
                    break;
            }
            return viewHolder;
        }

        /**
         * @brief Called to display the data in the setting list item.
         * @param holder : Instance of the ForYouLiveChannelViewHolder for the corresponding list item.
         * @param position : Position of the current list item.
         */
        @Override
        public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, final int position) {
            switch (holder.getItemViewType()) {
                // For live channel
                case SiriusXmConstants.ForYouTileTypes.LIVE_CHANNEL:
                    ForYouLiveChannelViewHolder forYouLiveChannelViewHolder = (ForYouLiveChannelViewHolder) holder;
                    ForYouInfo forYouInfoLiveChannel = mForYouAdapterList.get(position);
                    if (forYouInfoLiveChannel != null) {
                        // Set contextual banner for live channel
                        setContextualBannerForLiveChannel(forYouLiveChannelViewHolder, forYouInfoLiveChannel);
                        //  For setting channel description
                        forYouLiveChannelViewHolder.mChannelDescription
                                .setText(forYouInfoLiveChannel.getChannelDescription());
                        // For setting channel category
                        forYouLiveChannelViewHolder.mTitleCategory
                                .setText(forYouInfoLiveChannel.getChannelCategory());
                        // For setting channel number
                        long channelNumber = forYouInfoLiveChannel.getChannelNumber();
                        forYouLiveChannelViewHolder.mChannelNumber
                                .setText(String.format(String.valueOf(mContext.getResources()
                                                .getText(hmi.common.resources.R.string.media_siriusxm_ch_constant)),
                                        String.valueOf(channelNumber)));
                        // For setting channel logo
                        setChannelLogo(forYouInfoLiveChannel, forYouLiveChannelViewHolder);
                        // For setting live tile background image.
                        Uri backgroundUri = Uri.parse(forYouInfoLiveChannel.getTileBackgroundUri());
                        Bitmap bitmap = null;
                        try {
                            bitmap = MediaStore.Images.Media.getBitmap(mContext.getContentResolver(), backgroundUri);
                        } catch (IOException exception) {
                            TraceLog.log(Log.INFO, MediaConstants.TAG, "IOException "
                                    + exception);
                        }
                        if (bitmap != null) {
                            RoundedBitmapDrawable roundedBitmapDrawable
                                    = RoundedBitmapDrawableFactory.create(getResources(), bitmap);
                            float roundPx = CONST_ZERO;
                            if (MediaUtils.isEightPointFour(mContext)
                                    || MediaUtils.isSeven(mContext)) {
                                roundPx = (float) bitmap.getWidth()
                                        * SiriusXmConstants.SXM_EIGHT_POINT_FOUR_ROUND_CORNER;
                            } else if (MediaUtils.isTenPointOneL(mContext)) {
                                roundPx = (float) bitmap.getWidth()
                                        * SiriusXmConstants.SXM_TEN_POINT_ONE_ROUND_CORNER;
                            } else {
                                mLogUtility.info(SiriusxmHmiLogIds.SXM_FOR_YOU_AWAY_TEAM_ABVB,
                                        "onBindViewHolder :invalid screen size");
                            }
                            roundedBitmapDrawable.setCornerRadius(roundPx);
                            forYouLiveChannelViewHolder.mChannelTileBackGround
                                    .setBackground(roundedBitmapDrawable);
                        }

                        // Checking selected item for highlighting items - TuneKnob
                        forYouLiveChannelViewHolder
                                .updateTuneKnobForGridLayout(position, mSelectedItemPosition, mIsTuneKnobEnabled);
                    }
                    break;
                // For sports channel
                case SiriusXmConstants.ForYouTileTypes.LIVE_SPORTS:
                    ForYouSportsViewHolder forYouSportsViewHolder = (ForYouSportsViewHolder) holder;
                    ForYouInfo forYouInfoLiveSports = mForYouAdapterList.get(position);

                    if (forYouInfoLiveSports != null) {
                        // To set category name.
                        forYouSportsViewHolder.mTitleSportsLive.setText(MediaUtils
                                .getStringFromResource(mContext,
                                        hmi.common.resources.R.string.media_sxm_for_you_sports));
                        // For setting home and away team name
                        forYouSportsViewHolder.mTitleCategoryLiveSports
                                .setText(forYouInfoLiveSports.getChannelCategory());
                        // For setting sports logo
                        setSportsLogo(forYouInfoLiveSports, forYouSportsViewHolder);
                        // For setting team score
                        setTeamScore(forYouInfoLiveSports, forYouSportsViewHolder);
                        // To set live sports game state.
                        setLiveSportsGameState(forYouSportsViewHolder, forYouInfoLiveSports);
                        // For setting sports tile background image.
                        forYouSportsViewHolder.mSportsTileBackGround
                                .setBackground(getImageDrawable(forYouInfoLiveSports.getTileBackgroundUri()));
                        // Checking selected item for highlighting items - TuneKnob
                        forYouSportsViewHolder
                                .updateTuneKnobForGridLayout(position, mSelectedItemPosition, mIsTuneKnobEnabled);
                    }
                    break;
                default:
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_FOR_YOU_AWAY_TEAM_ABVB, "onBindViewHolder :Invalid");
                    break;
            }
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
         * @brief Method for updating the selected list item.
         * @param position : selected list position.
         */
        public void updateSelectedListItem(int position) {
            mSelectedItemPosition = position;
            mIsTuneKnobEnabled = mSelectedItemPosition != MediaConstants.INVALID_POSITION;
            notifyDataSetChanged();
        }

        /**
         * @brief Method to set team score for sports channel
         * @param forYouInfoLiveSports : Object of ForYou info class.
         * @param forYouSportsViewHolder : View holder for sports.
         */
        private void setTeamScore(ForYouInfo forYouInfoLiveSports, ForYouSportsViewHolder forYouSportsViewHolder) {
            if (SiriusXmConstants.SiriusxmGameState.IN_PROGRESS
                    .equalsIgnoreCase(forYouInfoLiveSports.getGameState())
                    || SiriusXmConstants.SiriusxmGameState.FINAL
                    .equalsIgnoreCase(forYouInfoLiveSports.getGameState())) {
                int visitorScore = Integer.parseUnsignedInt(String
                        .valueOf(forYouInfoLiveSports.getAwayTeamScore()));
                int homeScore = Integer.parseUnsignedInt(String
                        .valueOf(forYouInfoLiveSports.getHomeTeamScore()));
                String gameTeam = forYouInfoLiveSports.getAwayTeamName() + SiriusXmConstants
                        .INVALID_STRING_VALUE + SiriusXmConstants.TEAM_SCORE_SEPERATOR_VALUE
                        + forYouInfoLiveSports.getHomeTeamName();
                if (homeScore != MediaConstants.ITEM_INVALID && visitorScore != MediaConstants.ITEM_INVALID) {

                    String homeTeamScore = String.valueOf(forYouInfoLiveSports.getHomeTeamScore());
                    String awayTeamScore = String.valueOf(forYouInfoLiveSports.getAwayTeamScore());
                    String dynamicText = gameTeam + SiriusXmConstants
                            .INVALID_STRING_VALUE + homeTeamScore
                            + MediaConstants.HYPHEN_STRING + awayTeamScore;
                    forYouSportsViewHolder.mSportsDynamicText.setText(dynamicText);
                }
            } else {
                forYouSportsViewHolder.mSportsDynamicText.setText(forYouInfoLiveSports.getAlbumPDT());
            }
        }

        /**
         * @brief Method to set game state for sports channel
         * @param forYouSportsViewHolder : View holder for sports.
         * @param forYouInfoLiveSports : Object of ForYou info class.
         */
        private void setLiveSportsGameState(ForYouSportsViewHolder forYouSportsViewHolder,
                                            ForYouInfo forYouInfoLiveSports) {
            if (mSiriusxmForYouPresenter != null && !mSiriusxmForYouPresenter.getSignalState()) {
                forYouSportsViewHolder.updateSignalStatus(View.VISIBLE,
                        MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_siriusxm_contextual_banner_unavailable),
                        SiriusXmConstants.SIRIUSXM_CONTEXTUAL_LOW_ALPHA,
                        ContextCompat.getDrawable(mContext,
                                hmi.common.resources.R.drawable.sxm_banner_gray_bg_active));
            } else {
                if (forYouInfoLiveSports.getGameState().equalsIgnoreCase(SiriusXmConstants
                        .SiriusxmGameState.IN_PROGRESS)) {
                    forYouSportsViewHolder.mContextualBannerLiveSports
                            .setText(forYouInfoLiveSports.getCurrentDivison());
                    forYouSportsViewHolder.mContextualBannerLiveSports.setVisibility(View.VISIBLE);
                    forYouSportsViewHolder.mSportsTileBackGround.setAlpha(SIRIUSXM_CONTEXTUAL_FULL_ALPHA);
                    forYouSportsViewHolder.mContextualBannerLiveSports
                            .setBackground(ContextCompat.getDrawable(mContext,
                                    hmi.common.resources.R.drawable.sxm_banner_gray_bg_active));

                } else {
                    forYouSportsViewHolder.mContextualBannerLiveSports
                            .setText(forYouInfoLiveSports.getGameState());
                    forYouSportsViewHolder.mContextualBannerLiveSports.setVisibility(View.VISIBLE);
                }
            }
        }

        /**
         * @brief Method to check if sports logo is available and to set the logo.
         * @param forYouInfoLiveSports : Object of ForYou info class.
         * @param forYouSportsViewHolder : View holder for sports.
         */
        private void setSportsLogo(ForYouInfo forYouInfoLiveSports, ForYouSportsViewHolder forYouSportsViewHolder) {
            TraceLog.entryLog();
            //Away Team Logo and abbreviation.
            if (forYouInfoLiveSports.getAwayTeamLogoUri() != null
                    && !TextUtils.isEmpty(forYouInfoLiveSports.getAwayTeamLogoUri())) {
                forYouSportsViewHolder.mIconSportsAwayTeam
                        .setImageURI(Uri.parse(forYouInfoLiveSports.getAwayTeamLogoUri()));
                setAwayTeamLogo(forYouSportsViewHolder, forYouInfoLiveSports);
            } else {
                if (forYouInfoLiveSports.getAwayTeamAbvn() != null) {
                    setAbbreviation(forYouInfoLiveSports.getAwayTeamAbvn(),
                            forYouSportsViewHolder.mIconSportsAwayTeam,
                            forYouSportsViewHolder.mAwayTeamShortName);
                    TraceLog.log(Log.INFO, TAG, "AwayTeam Abvn" + ":"
                            + forYouInfoLiveSports.getAwayTeamAbvn());
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_FOR_YOU_AWAY_TEAM_ABVB,
                            "setSportsLogo :" + forYouInfoLiveSports.getAwayTeamAbvn());
                }
            }
            //Home Team logo and abbreviation
            if (forYouInfoLiveSports.getHomeTeamLogoUri() != null
                    && !TextUtils.isEmpty(forYouInfoLiveSports.getHomeTeamLogoUri())) {
                forYouSportsViewHolder.mIconSportsHomeTeam
                        .setImageURI(Uri.parse(forYouInfoLiveSports.getHomeTeamLogoUri()));
                setHomeTeamLogo(forYouSportsViewHolder, forYouInfoLiveSports);
            } else {
                if (forYouInfoLiveSports.getHomeTeamAbvn() != null) {
                    setAbbreviation(forYouInfoLiveSports.getHomeTeamAbvn(),
                            forYouSportsViewHolder.mIconSportsHomeTeam,
                            forYouSportsViewHolder.mHomeTeamShortName);
                    TraceLog.log(Log.INFO, TAG, "HomeTeam Abvn" + ":"
                            + forYouInfoLiveSports.getHomeTeamAbvn());
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_FOR_YOU_HOME_TEAM_ABVB,
                            forYouInfoLiveSports.getHomeTeamAbvn());
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief Method to set away team logo.
         * @param forYouSportsViewHolder : View holder for sports.
         * @param forYouInfo : Object of ForYou info class.
         */
        private void setAwayTeamLogo(ForYouSportsViewHolder forYouSportsViewHolder, ForYouInfo forYouInfo) {
            if (forYouSportsViewHolder.mIconSportsAwayTeam.getDrawable() != null) {
                forYouSportsViewHolder.mIconSportsAwayTeam.setVisibility(View.VISIBLE);
                forYouSportsViewHolder.mAwayTeamShortName.setVisibility(View.GONE);
                TraceLog.log(Log.INFO, TAG, "AwayTeam Logo" + ":"
                        + forYouInfo.getAwayTeamLogoUri());
                mLogUtility.info(SiriusxmHmiLogIds.SXM_FOR_YOU_AWAY_TEAM_LOGO,
                        forYouInfo.getAwayTeamLogoUri());
            } else if (forYouInfo.getAwayTeamAbvn() != null) {
                setAbbreviation(forYouInfo.getAwayTeamAbvn(),
                        forYouSportsViewHolder.mIconSportsAwayTeam,
                        forYouSportsViewHolder.mAwayTeamShortName);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_FOR_YOU_AWAY_TEAM_ABVB,
                        "Away Team Logo and abbreviation is null");
            }
        }

        /**
         * @brief Method to set home team logo.
         * @param forYouSportsViewHolder : View holder for sports.
         * @param forYouInfo : Object of ForYou info class.
         */
        private void setHomeTeamLogo(ForYouSportsViewHolder forYouSportsViewHolder, ForYouInfo forYouInfo) {
            if (forYouSportsViewHolder.mIconSportsHomeTeam.getDrawable() != null) {
                forYouSportsViewHolder.mIconSportsHomeTeam.setVisibility(View.VISIBLE);
                forYouSportsViewHolder.mHomeTeamShortName.setVisibility(View.GONE);
                TraceLog.log(Log.INFO, TAG, "HomeTeam Logo" + ":"
                        + forYouInfo.getHomeTeamLogoUri());
                mLogUtility.info(SiriusxmHmiLogIds.SXM_FOR_YOU_HOME_TEAM_LOGO,
                        forYouInfo.getHomeTeamLogoUri());

            } else if (forYouInfo.getHomeTeamAbvn() != null) {
                setAbbreviation(forYouInfo.getHomeTeamAbvn(),
                        forYouSportsViewHolder.mIconSportsHomeTeam,
                        forYouSportsViewHolder.mHomeTeamShortName);
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_FOR_YOU_AWAY_TEAM_ABVB,
                        "Home Team Logo and abbreviation is null");
            }
        }

        /**
         * @brief Method to sports team abbreviation if logo is not available.
         * @param teamAbbreviation : Team abbreviation text.
         * @param teamIcon : Team logo ImageView
         * @param teamAbrvText : Team Abbreviation TextView.
         */
        private void setAbbreviation(String teamAbbreviation, ImageView teamIcon, TextView teamAbrvText) {
            teamIcon.setVisibility(View.GONE);
            teamAbrvText.setVisibility(View.VISIBLE);
            teamAbrvText.setText(teamAbbreviation);
        }

        /**
         * @brief Method to set the setChannelLogo for live channel
         * @param forYouInfoLiveChannel : Object of ForYou info class.
         * @param forYouLiveChannelViewHolder : View holder for live channel.
         */
        private void setChannelLogo(ForYouInfo forYouInfoLiveChannel,
                                    ForYouLiveChannelViewHolder forYouLiveChannelViewHolder) {
            TraceLog.entryLog();
            String channelName  = forYouInfoLiveChannel.getChannelName();
            String channelShortName = forYouInfoLiveChannel.getShortName();
            String logoUri = forYouInfoLiveChannel.getChannelLogoUri();
            int channelNameLength = CONST_ZERO;
            if (logoUri != null
                    && !TextUtils.isEmpty(logoUri)) {
                forYouLiveChannelViewHolder.mIcon.setImageURI(Uri.parse(logoUri));
                if (forYouLiveChannelViewHolder.mIcon.getDrawable() == null
                        && channelName != null) {
                    channelNameLength = channelName.length();
                    forYouLiveChannelViewHolder.mIcon.setVisibility(View.GONE);
                    forYouLiveChannelViewHolder.mChannelName.setVisibility(View.VISIBLE);
                    setChannelShortName(forYouLiveChannelViewHolder, channelName, channelShortName);
                } else {
                    forYouLiveChannelViewHolder.mIcon.setVisibility(View.VISIBLE);
                    forYouLiveChannelViewHolder.mChannelName.setVisibility(View.GONE);
                }
            } else {
                if (channelName != null) {
                    channelNameLength = channelName.length();
                    forYouLiveChannelViewHolder.mIcon.setVisibility(View.GONE);
                    forYouLiveChannelViewHolder.mChannelName.setVisibility(View.VISIBLE);
                    setChannelShortName(forYouLiveChannelViewHolder, channelName, channelShortName);
                }
            }
            String channelInfoDetails =  "channel name: " + channelName + "channel name length "
                    + channelNameLength + "short name :" + channelShortName
                    + "shortName length " + channelShortName.length();
            TraceLog.log(Log.INFO, TAG, "channel details"
                    + channelInfoDetails);
            TraceLog.exitLog();
        }

        /**
         * @brief Method to set the contextual banner for live channel
         * @param forYouLiveChannelViewHolder : View holder for live channel.
         * @param forYouInfoLiveChannel : Object of ForYou info class.
         */
        private void setContextualBannerForLiveChannel(ForYouLiveChannelViewHolder forYouLiveChannelViewHolder,
                                                       ForYouInfo forYouInfoLiveChannel) {
            TraceLog.entryLog();
            if (mSiriusxmForYouPresenter != null && !mSiriusxmForYouPresenter.getSignalState()) {
                forYouLiveChannelViewHolder.updateSignalStatus(View.VISIBLE,
                        MediaUtils.getStringResource(mContext,
                                hmi.common.resources.R.string.media_siriusxm_contextual_banner_unavailable),
                        ContextCompat.getDrawable(mContext,
                                hmi.common.resources.R.drawable.sxm_banner_gray_bg_active));
            } else {
                String contextualBanner = forYouInfoLiveChannel.getContextualBanner();
                if (!TextUtils.isEmpty(contextualBanner)) {
                    TraceLog.log(Log.INFO, TAG, "Live channel Contextual banner" + ":"
                            + contextualBanner);
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_FOR_YOU_LIVE_CHANNEL_CONTEXTUAL_BANNER,
                            contextualBanner);
                    if (forYouInfoLiveChannel.getGameState() != null && forYouInfoLiveChannel
                            .getGameState().equalsIgnoreCase(SiriusXmConstants.SXM_SPORTS)) {
                        forYouLiveChannelViewHolder
                                .updateSportsBannerView(contextualBanner);
                    } else {
                        forYouLiveChannelViewHolder
                                .updateLiveChannelBannerView(contextualBanner,
                                        forYouInfoLiveChannel.isSubscribed(), forYouInfoLiveChannel.isFreeToAir());
                    }
                }
            }
            TraceLog.exitLog();
        }

        /**
         * @brief For getting drawable icon from uri.
         * @param tileBackgroundUri : Image uri for background tile.
         * @return  drawable : Image drawable o be returned.
         */
        private Drawable getImageDrawable(String tileBackgroundUri) {
            Drawable drawable = null;
            try {
                if (tileBackgroundUri != null && getActivity() != null) {
                    InputStream inputStream = getActivity().getContentResolver()
                            .openInputStream(Uri.parse(tileBackgroundUri));
                    drawable = Drawable.createFromStream(inputStream, tileBackgroundUri);
                } else {
                    TraceLog.log(Log.INFO, TAG, "tileBackgroundUri is null");
                }
            } catch (FileNotFoundException e) {
                TraceLog.log(Log.INFO, TAG, "FileNotFoundException drawable is null" + e);
                mLogUtility.warn(SiriusxmHmiLogIds.SXM_FOR_YOU_FRAGMENT_GET_IMAGE_DRAWABLE_FILE_NOT_FOUND_EXCEPTION,
                        e.getMessage());
            }
            return drawable;
        }

        /**
         * @brief Method to set channel name or short  name.
         * @param channelName : channel name.
         * @param shortname : channel short name.
         */
        private void setChannelShortName(ForYouLiveChannelViewHolder forYouLiveChannelViewHolder,
                                         String channelName, String shortname) {
            // Channel name length limited to twelve character for 8.4 and 101L.
            if (MediaUtils.isEightPointFour(mContext) && MediaUtils.isTenPointOneL(mContext)) {
                if (channelName.length() > MediaConstants.CONST_TWELVE) {
                    TraceLog.log(Log.INFO, TAG, "short name displayed");
                    forYouLiveChannelViewHolder.mChannelName.setText(shortname);
                } else {
                    TraceLog.log(Log.INFO, TAG, "channel name displayed ");
                    forYouLiveChannelViewHolder.mChannelName.setText(channelName);
                }
            } else {
                // Channel name length limited to ten character for 7".
                if (channelName.length() > MediaConstants.CONST_TEN) {
                    TraceLog.log(Log.INFO, TAG, "short name displayed in 7");
                    forYouLiveChannelViewHolder.mChannelName.setText(shortname);
                } else {
                    TraceLog.log(Log.INFO, TAG, "channel name displayed in 7 ");
                    forYouLiveChannelViewHolder.mChannelName.setText(channelName);
                }
            }
        }

        /**
         * @brief Function which returns the total list item count.
         * @return int : Returns the total list count.
         */
        @Override
        public int getItemCount() {
            return mForYouAdapterList.size();
        }

        /**
         * @brief Inner class for ViewHolder.It implements onCLickListener and also extends ViewHolder.
         */
        public class ForYouLiveChannelViewHolder extends CommonRecyclerViewHolder {

            /**
             * RelativeLayout for background logo.
             */
            private RelativeLayout mChannelTileBackGround;

            /**
             * TextView component for channel description.
             */
            private TextView mChannelDescription;

            /**
             * TextView component for channel name.
             */
            private TextView mChannelName;

            /**
             * TextView component for title.
             */
            private TextView mTitleCategory;

            /**
             * TextView component for title.
             */
            private TextView mChannelNumber;

            /**
             * ImageView component for icon.
             */
            private ImageView mIcon;

            /**
             * TextView component for Contextual banner.
             */
            private TextView mContextualBanner;

            /**
             * RelativeLayout for parent container.
             */
            private RelativeLayout mParentContainer;

            /**
             * @brief Constructor of SourceListViewHolder.
             * @param view : View object.
             */
            ForYouLiveChannelViewHolder(View view) {
                super(view);
                // For music and other super category
                mChannelDescription = view.findViewById(R.id.text_for_you_title);
                mChannelTileBackGround = view.findViewById(R.id.linear_layout_for_you_container);
                mChannelName = view.findViewById(R.id.text_for_you_channel_name);
                mTitleCategory = view.findViewById(R.id.text_for_you_category_name);
                mIcon = view.findViewById(R.id.image_for_you_icon);
                mContextualBanner = view.findViewById(R.id.channel_list_for_you_contextual_banner);
                mChannelNumber = view.findViewById(R.id.text_for_you_channel_number);
                mParentContainer = view.findViewById(R.id.linear_layout_for_you_live_tile_parent_container);

                view.setOnClickListener(v -> {
                    TraceLog.log(Log.INFO, TAG, "KeySense value" + getKeySenseValue());
                    if (getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
                        mLogUtility.info(SiriusxmHmiLogIds.SXM_FOR_YOU_KEY_SENSE_MUTE_STATE_ON,
                                "ForYouLiveChannelViewHolder");
                        MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
                        TraceLog.log(Log.INFO, TAG, "KeySense mute ON");
                    } else {
                        TraceLog.log(Log.INFO, TAG, "KeySense mute OFF");
                        int position = getAdapterPosition();
                        if (position != SiriusXmConstants.SIRIUSXM_INVALID_POSITION) {
                            ForYouInfo forYouInfo = mForYouAdapterList.get(position);
                            if (forYouInfo != null
                                    && mSiriusxmForYouPresenter != null
                                    && mSiriusxmForYouPresenter.getCurrentChannelInfo() != null) {
                                checkForSubscription(forYouInfo, null, false);
                            }
                        } else {
                            mLogUtility.info(SiriusxmHmiLogIds.SXM_FOR_YOU_AWAY_TEAM_ABVB,
                                    "ForYouLiveChannelViewHolder : invalid adapter position");
                        }
                    }
                });
                setRootView(mParentContainer);
            }

            /**
             * @brief Method for updating the signal state.
             * @param status : Visibility status - ie:Visible or not.
             * @param text   : Banner text.
             * @param drawable  : Background drawable.
             */
            private void updateSignalStatus(int status, String text, Drawable drawable) {
                mContextualBanner.setVisibility(status);
                mContextualBanner.setText(SiriusxmUtils.textWrapper(text,
                        SiriusXmConstants.SIRIUSXM_CONTEXTUAL_CHAR_LIMIT));
                mContextualBanner.setBackground(drawable);
            }

            /**
             * @brief Method for updating the contextual banner view for live channel.
             * @param banner : Contextual banner text.
             * @param isSubscribed : Boolean value for is subscribe.
             * @param isFreeToAir : Boolean value for is Free to air..
             */
            private void updateLiveChannelBannerView(String banner, Boolean isSubscribed,
                                                     Boolean isFreeToAir) {
                SiriusxmUtils.updateCustomBanner(mContextualBanner, mParentContainer,
                        banner, isSubscribed, isFreeToAir, mContext, false);
            }

            /**
             * @brief Method for updating the sports contextual banner view for live channel.
             * @param contextualBanner : Contextual banner text.
             */
            private void updateSportsBannerView(String contextualBanner) {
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
        }

        /**
         * @brief Inner class for ViewHolder.It implements onCLickListener and also extends ViewHolder.
         */
        public class ForYouSportsViewHolder extends CommonRecyclerViewHolder {

            /**
             * LinearLayout for background logo for live sports.
             */
            private LinearLayout mSportsTileBackGround;

            /**
             * TextView component for super category title.
             */
            private TextView mTitleSportsLive;

            /**
             * TextView component for away team short name.
             */
            private TextView mAwayTeamShortName;

            /**
             * TextView component for home team short name.
             */
            private TextView mHomeTeamShortName;

            /**
             * TextView component for category title.
             */
            private TextView mTitleCategoryLiveSports;

            /**
             * TextView component for home team score .
             */
            private TextView mSportsDynamicText;

            /**
             * ImageView component for sports icon for awayTeam.
             */
            private ImageView mIconSportsAwayTeam;

            /**
             * TextView component for Contextual banner for live sports.
             */
            private TextView mContextualBannerLiveSports;

            /**
             * ImageView component for sports icon for homeTeam.
             */
            private ImageView mIconSportsHomeTeam;

            /**
             * RelativeLayout for parent container.
             */
            private RelativeLayout mParentContainerSports;

            /**
             * @brief Constructor of SourceListViewHolder.
             * @param view : View object.
             */
            ForYouSportsViewHolder(View view) {
                super(view);

                // For live sports
                mSportsTileBackGround = view.findViewById(R.id.linear_layout_for_you_container_sports);
                mTitleSportsLive = view.findViewById(R.id.for_you_super_category_name);
                mAwayTeamShortName = view.findViewById(R.id.for_you_away_team_short_name);
                mHomeTeamShortName = view.findViewById(R.id.for_you_home_team_short_name);
                mTitleCategoryLiveSports = view.findViewById(R.id.for_you_category_name);
                mIconSportsAwayTeam = view.findViewById(R.id.for_you_image_away_team_icon);
                mIconSportsHomeTeam = view.findViewById(R.id.for_you_image_home_team_icon);
                mSportsDynamicText = view.findViewById(R.id.for_you_sports_score_dynamic_text);
                mContextualBannerLiveSports = view.findViewById(R.id.channel_list_for_you_contextual_banner_sports);
                mParentContainerSports = view.findViewById(R.id.linear_layout_for_you_sports_tile_parent_container);

                view.setOnClickListener(v -> {
                    TraceLog.log(Log.INFO, TAG, "KeySense value" + getKeySenseValue());
                    if (getKeySenseValue() == SiriusXmConstants.KeySenseMuteStatus.MUTE_ON) {
                        mLogUtility.info(SiriusxmHmiLogIds.SXM_FOR_YOU_KEY_SENSE_MUTE_STATE_ON,
                                "ForYouSportsViewHolder");
                        MediaKeySenseManager.getInstance().showKeySenseEntertainmentMutePopup();
                        TraceLog.log(Log.INFO, TAG, "KeySense mute ON");
                    } else {
                        TraceLog.log(Log.INFO, TAG, "KeySense mute OFF");
                        int position = getAdapterPosition();
                        if (position != SiriusXmConstants.SIRIUSXM_INVALID_POSITION) {
                            ForYouInfo forYouInfo = mForYouAdapterList.get(position);
                            if (forYouInfo != null
                                    && mSiriusxmForYouPresenter != null
                                    && mSiriusxmForYouPresenter.getCurrentChannelInfo() != null) {
                                checkForSubscription(forYouInfo, mSportsTileBackGround, true);
                            }
                        } else {
                            mLogUtility.info(SiriusxmHmiLogIds.SXM_FOR_YOU_AWAY_TEAM_ABVB,
                                    "ForYouSportsViewHolder : invalid adapter position");
                        }
                    }
                });
                setRootView(mParentContainerSports);
            }

            /**
             * @brief Method for updating the signal state.
             * @param status : Visibility status - ie:Visible or not.
             * @param text   : Banner text.
             * @param alpha  : View alpha value.
             * @param drawable  : Background drawable.
             */
            private void updateSignalStatus(int status, String text, float alpha, Drawable drawable) {
                mContextualBannerLiveSports.setVisibility(status);
                mContextualBannerLiveSports.setText(SiriusxmUtils.textWrapper(text,
                        SiriusXmConstants.SIRIUSXM_CONTEXTUAL_CHAR_LIMIT));
                mSportsTileBackGround.setAlpha(alpha);
                mContextualBannerLiveSports.setBackground(drawable);
            }
        }
    }

    /**
     * @brief Method for checking isSubscribed for sports channel.
     * @param channelNumber : Channel number to be passed.
     */
    private void setClickForIsSubscribedSports(long channelNumber) {
        TraceLog.log(Log.INFO, TAG, "Channel is Subscribed");
        if (mSIriusBrowseStateChangeNotification != null) {
            if (mSiriusxmForYouPresenter != null
                    && mSiriusxmForYouPresenter.getChannelNumberInHmiData() != channelNumber) {
                if (mSiriusxmForYouPresenter.tuneChannel(channelNumber)
                        == SiriusXmConstants.TUNE_SUCCESS) {
                    mSIriusBrowseStateChangeNotification.switchTab(MediaConstants.TabIndex.PLAYING);
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds
                            .SXM_FOR_YOU_FRAGMENT_ERROR_WHILE_TUNING_CHANNEL, "setClickForIsSubscribedSports");
                }
            } else {
                mSIriusBrowseStateChangeNotification.switchTab(MediaConstants.TabIndex.PLAYING);
            }
        }
    }

    /**
     * @brief Method to check for subscription (live channel/sports).
     * @param forYouInfo    : Instance of ForYouInfo.
     * @param sportsBg      : View for sports background tile.
     * @param isSports      : Flag to check for sports.
     */
    private void checkForSubscription(ForYouInfo forYouInfo, View sportsBg, boolean isSports) {
        long channelNumber = forYouInfo.getChannelNumber();
        if (mSiriusxmForYouPresenter != null && mSiriusxmForYouPresenter.getSignalState()) {
            if (!isSports) {
                checkSubscription(forYouInfo, channelNumber);
            } else {
                setClickForIsSubscribedSports(channelNumber);
            }
            playTone(AudioManager.FX_KEY_CLICK);
        } else {
            playTone(AudioManager.FX_KEYPRESS_INVALID);
            if (isSports && sportsBg != null) {
                sportsBg.setSoundEffectsEnabled(false);
            }
        }
    }

    /**
     * @brief Method for checking subscription for live channel.
     * @param channelNumber : Channel number to be passed.
     */
    private void checkSubscription(ForYouInfo forYouInfo, long channelNumber) {
        if (forYouInfo.isFreeToAir()) {
            setClickForIsFreeToAir(channelNumber);
        } else if (!forYouInfo.isSubscribed()) {
            if (mSiriusxmForYouPresenter != null) {
                if (forYouInfo.isUpSell()) {
                    TraceLog.log(Log.INFO, TAG, "Channel is Upgrade to Listen");
                    mSiriusxmForYouPresenter.getUpSellModal();
                } else {
                    mSiriusxmForYouPresenter.getSubscribeModal();
                }
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "mSiriusxmForYouPresenter is null");
            }
        } else if (forYouInfo.isUpSell()) {
            TraceLog.log(Log.INFO, TAG, "Channel is Upgrade to Listen");
            if (mSiriusxmForYouPresenter != null) {
                mSiriusxmForYouPresenter.getUpSellModal();
            } else {
                mLogUtility.warn(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "mSiriusxmForYouPresenter is null");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Channel is not subscribed");
            setClickForIsSubscribed(channelNumber);
        }
    }

    /**
     * @brief Fragment lifecycle method onDetach.
     */
    @Override
    public void onDetach() {
        super.onDetach();
        mSIriusBrowseStateChangeNotification = null;
        mForYouAdapter = null;
        mSiriusxmForYouPresenter = null;
        mScroll = null;
        mForYouList = null;
        mForYouRecycler = null;
        mAudioManager = null;
        mScrollListener = null;
        mGlobalLayoutListener = null;
    }

    /**
     * @brief Method for checking isFree to Air for live channel.
     * @param channelNumber : Channel number to be passed.
     */
    private void setClickForIsFreeToAir(long channelNumber) {
        TraceLog.log(Log.INFO, TAG, "Channel is FreeToAir");
        if (mSIriusBrowseStateChangeNotification != null) {
            if (mSiriusxmForYouPresenter != null
                    && mSiriusxmForYouPresenter.getChannelNumberInHmiData() != channelNumber) {
                if (mSiriusxmForYouPresenter.tuneChannel(channelNumber)
                        == SiriusXmConstants.TUNE_SUCCESS) {
                    mSIriusBrowseStateChangeNotification.switchTab(MediaConstants.TabIndex.PLAYING);
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_FOR_YOU_FRAGMENT_ERROR_WHILE_TUNING_CHANNEL,
                            "setClickForIsFreeToAir"
                                    + getResources().getString(R.string.error_while_tuning_the_channel));
                }
            } else {
                mSIriusBrowseStateChangeNotification.switchTab(MediaConstants.TabIndex.PLAYING);
            }
        }
    }

    /**
     * @brief Method for checking isSubscribed for live channel.
     * @param channelNumber : Channel number to be passed.
     */
    private void setClickForIsSubscribed(long channelNumber) {
        TraceLog.log(Log.INFO, TAG, "Channel is Subscribed");
        if (mSIriusBrowseStateChangeNotification != null) {
            if (mSiriusxmForYouPresenter != null
                    && mSiriusxmForYouPresenter.getChannelNumberInHmiData() != channelNumber) {
                if (mSiriusxmForYouPresenter.tuneChannel(channelNumber)
                        == SiriusXmConstants.TUNE_SUCCESS) {
                    mSIriusBrowseStateChangeNotification.switchTab(MediaConstants.TabIndex.PLAYING);
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds
                            .SXM_FOR_YOU_FRAGMENT_ERROR_WHILE_TUNING_CHANNEL, "setClickForIsSubscribed");
                }
            } else {
                mSIriusBrowseStateChangeNotification.switchTab(MediaConstants.TabIndex.PLAYING);
            }
        }
    }

    /**
     * @brief To play click tone.
     */
    public void playTone(int sound) {
        if (mAudioManager != null) {
            mAudioManager.playSoundEffect(sound);
        }
    }

    /**
     * @brief To play error click tone.
     */
    public void playErrorTone() {
        if (mAudioManager != null) {
            mAudioManager.playSoundEffect(AudioManager.FX_KEYPRESS_INVALID);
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
}