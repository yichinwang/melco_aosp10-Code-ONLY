/**
 * @file        SiriusxmRelatedContentFragment.java
 * @brief       Fragment class used to show related content list of siriusXm
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.content.Context;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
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
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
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
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmRelatedContentPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmRelatedContentPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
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

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * @brief Implementation of SiriusxmRelatedContentFragment class.
 *        This class contains new content which is similar
 *        to what the user is listening.
 */
public class SiriusxmRelatedContentFragment extends DialogFragment implements View
        .OnClickListener, ISiriusxmRelatedContentView, ListPageScrollerFragment
        .ScrollFragmentInteractionListener, View.OnTouchListener,
        ScrollBarFragment.ScrollFragmentInteractionListener, IMediaBaseView {

    /**
     * Constant for Sirius Related fragment.
     */
    public static final String SIRIUS_RELATED_SCREEN_TAG = "SIRIUS RELATED";

    /**
     * Variable to store object of ScrollFragment for scrolling.
     */
    private ListPageScrollerFragment mScrollFragment;

    /**
     * Application Context.
     */
    private Context mContext;

    /**
     * Variable to store object of ConstraintLayout for progress.
     */
    private ConstraintLayout mOneMomentProgress;

    /**
     * Variable to store scroll bar layout.
     */
    private FrameLayout mScrollLayout;

    /**
     * Variable to store object of RelatedContentAdapter.
     */
    private  RelatedContentAdapter mRelatedContentAdapter;

    /**
     * Variable to store object of ISiriusxmRelatedContentPresenter.
     */
    private ISiriusxmRelatedContentPresenter mSiriusxmRelatedContentPresenter;

    /**
     * Variable to store object of RecyclerView.
     */
    private FastScrollRecyclerView mRelatedContentList;

    /**
     * Variable to store object of ConstraintLayout.
     */
    private ConstraintLayout mRelatedChannelsContainer;

    /**
     * Variable to store object of TextView for progress.
     */
    private TextView mTextViewProgress;

    /**
     * Variable to store mRelatedContentStatus.
     */
    private boolean mRelatedAvailable;

    /**
     * Variable to store timer is running.
     */
    private boolean mIsTimerRunning;

    /**
     * Variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store bounce view event listener for intercept touch event.
     */
    private BounceViewListener mBounceViewListener;

    /**
     * Variable to store ScrollFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * Variable to store instance of SiriusxmCommonViewUpdate.
     */
    private SiriusxmCommonViewUpdate mSiriusxmCommonViewUpdate;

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
     * Int Variable to store the displacement value for scroll bar.
     */
    private GridLayoutManager mGridLayoutManager;

    /**
     * Variable to store related channel list.
     */
    private List<ChannelInfo> mRelatedChannelList;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable check the first time scroll. To avoid browse enter if item not selected.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * Variable to store back btn instance.
     */
    private LinearLayout mImageBack;

    /**
     * Variable to store HK registration status.
     */
    private boolean mIsHkRegistered;

    /**
     * Variable to store whether HK unsubscribed on screen OFF.
     */
    private boolean mIsUnSubscribedOnScreenOff;

    /**
     * @brief Constructor for SiriusxmRelatedContentFragment fragment.
     */
    public SiriusxmRelatedContentFragment() {
        mSiriusxmRelatedContentPresenter = new SiriusxmRelatedContentPresenterImpl(this);
        mSiriusxmRelatedContentPresenter.start();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mRelatedChannelList = new ArrayList<>();
        setStyle(STYLE_NO_FRAME, R.style.DialogTheme);
        setCancelable(false);
    }


    /**
     * @brief  Factory method to show for Siriusxm related content dialog.
     *         It uses SiriusxmPlayingFragment main container to show the fragment.
     * @param  fragmentManager : Fragment Manager.
     */
    public static SiriusxmRelatedContentFragment initSiriusRelatedContent(FragmentManager fragmentManager) {
        TraceLog.entryLog();
        LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_CONTENT_FRAGMENT_INIT);
        SiriusxmRelatedContentFragment siriusxmRelatedContentFragment = (
                SiriusxmRelatedContentFragment) fragmentManager.findFragmentByTag(
                SIRIUS_RELATED_SCREEN_TAG);
        if (siriusxmRelatedContentFragment == null) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_CONTENT_FRAGMENT_INIT,
                    "siriusxmRelatedContentFragment null");
            siriusxmRelatedContentFragment = new SiriusxmRelatedContentFragment();
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            siriusxmRelatedContentFragment.show(fragmentTransaction, SIRIUS_RELATED_SCREEN_TAG);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_CONTENT_FRAGMENT_NOT_NULL);
        }
        TraceLog.exitLog();
        return siriusxmRelatedContentFragment;
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater           : Object of LayoutInflater.
     * @param  container          : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return View : Object of related content list View.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_sirius_related_metadata, container, false);
        mContext = view.getContext();
        mSiriusxmCommonViewUpdate = new SiriusxmCommonViewUpdate();
        try {
            mContext = view.getContext();
            initializeUi(view);
        } catch (PackageManager.NameNotFoundException e) {
            TraceLog.exceptionLog("NameNotFoundException : ", e);
            mLogUtility.warn(SiriusxmHmiLogIds.SXM_RELATED_CONTENT_FRAGMENT_NAME_FOUND_EXCEPTION, e.getMessage());
        }
        startTimer();
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Fragment lifecycle method onDestroy.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        if (mRelatedContentList != null) {
            if (mGlobalLayoutListener != null) {
                if (mSiriusxmCommonViewUpdate != null) {
                    mSiriusxmCommonViewUpdate
                            .unRegisterGlobalLayoutListener(mGlobalLayoutListener,
                            mRelatedContentList);
                    mSiriusxmCommonViewUpdate = null;
                }
            }
            if (mScrollListener != null) {
                mRelatedContentList.removeOnScrollListener(mScrollListener);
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
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_CONTENT_FRAGMENT_ON_VIEW_CREATED);
        super.onViewCreated(view, savedInstanceState);
        if (mContext != null) {
            mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        }
        int gridLayoutColSpan = MediaConstants.CONST_TWO;
        mRelatedContentList = view.findViewById(R.id.recycler_related_list);
        mGridLayoutManager = new GridLayoutManager(getContext(),
                gridLayoutColSpan);
        mRelatedContentList.setLayoutManager(mGridLayoutManager);
        mScrollFragment = new ListPageScrollerFragment();
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {

            mScroll = new ScrollBarFragment();
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.frame_layout_related_scroll_bar, mScroll)
                    .commitAllowingStateLoss();
            mScroll.addScrollFragmentInteractionListener(this);
            mRelatedContentList.setFastScrollEnabled(false);
            mRelatedContentList.setVerticalScrollBarEnabled(false);
        } else {

            mScrollFragment = new ListPageScrollerFragment();
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.frame_layout_related_scroll_bar, mScrollFragment)
                    .commitAllowingStateLoss();
        }

        mBounceViewListener = BounceViewHelper.addRecyclerView(mRelatedContentList, false);
        mSiriusxmRelatedContentPresenter.getRelatedChannelList();

        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onResume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        manageHkSubscription();
        mSiriusxmRelatedContentPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SXM_RELATED_FRAGMENT);
        // Making highlighted item to zero
        mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        // Making first time scrolled false.
        mIsFirstTimeScrolled = false;
        TraceLog.exitLog();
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
     * @brief This method is to show the loading screen for one second.
     */
    private void startTimer() {
        mIsTimerRunning = true;
        Handler handler = new Handler();
        handler.postDelayed(() -> {
            if (mRelatedAvailable) {
                mOneMomentProgress.setVisibility(View.GONE);
                mRelatedChannelsContainer.setVisibility(View.VISIBLE);
                addRelatedContent();
            }
            mIsTimerRunning = false;
        }, SiriusXmConstants.SIRIUSXM_LOADING_TIMER);
    }

    /**
     * @brief  This method is used to initialize the components.
     * @param  view : Object of View.
     * @throws PackageManager.NameNotFoundException : NameNotFound  exception.
     */
    private void initializeUi(View view) throws PackageManager.NameNotFoundException {
        TraceLog.entryLog();
        mScrollLayout = view.findViewById(R.id.frame_layout_related_scroll_bar);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_CONTENT_FRAGMENT_INITIALIZE_UI);
        mOneMomentProgress = view.findViewById(R.id.one_moment_please_layout);
        mOneMomentProgress.setVisibility(View.VISIBLE);
        mImageBack = view.findViewById(R.id.linear_layout_related_back_press);
        ImageButton imageClose = view.findViewById(R.id.close_btn);
        mImageBack.setOnClickListener(this);
        imageClose.setOnClickListener(this);
        mTextViewProgress = view.findViewById(R.id.text_progress_msg);
        mTextViewProgress.setText(mContext.getResources()
                .getText(hmi.common.resources.R.string.media_siriusxm_for_you_one_moment_please));
        TextView textViewRelatedHeader = view.findViewById(R.id.text_related_title);
        mRelatedChannelsContainer = view.findViewById(R.id.related_data_container_layout);
        mRelatedChannelsContainer.setVisibility(View.GONE);
        textViewRelatedHeader.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_now_playing_related));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to pass the related content info received from service to adapter.
     */
    private void addRelatedContent() {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_CONTENT_IS_TIMER_RUNNING, mIsTimerRunning);
        if (!mIsTimerRunning) {
            mOneMomentProgress.setVisibility(View.GONE);
            mRelatedChannelsContainer.setVisibility(View.VISIBLE);
        }
        mRelatedContentAdapter = new
                RelatedContentAdapter(this, mSiriusxmRelatedContentPresenter);
        mRelatedContentList.setAdapter(mRelatedContentAdapter);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_CONTENT_FRAGMENT_ADD_RELATED_CONTENT);

        if (MediaUtils.isSeven(mContext)) {
            mScrollFragment.addScrollFragmentInteractionListener(this);
        }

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
                if (MediaUtils.isSeven(mContext)) {
                    mScrollFragment.updateUpDownVisibility((LinearLayoutManager)
                            mRelatedContentList
                                    .getLayoutManager(), mRelatedContentAdapter.getItemCount());
                } else {
                    if (isAdded()) {
                        updateVisibility();    // Sonarqube Bugfix
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_NOT_ATTACHED_LOAD);
                    }
                }
            }
        };
        mRelatedContentList.addOnScrollListener(mScrollListener);

        mGlobalLayoutListener = () -> {
            if ((MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext))) {
                int initialPosition = mRelatedContentList.computeVerticalScrollOffset();
                initializeScroll(initialPosition); // Sonarqube Bugfix
            } else {
                if (getContext() != null && mRelatedContentList != null) {
                    mScrollFragment.initialize(mRelatedContentList.getHeight());
                }
            }
            if (mRelatedContentList != null && mSiriusxmCommonViewUpdate != null) {
                mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(mGlobalLayoutListener, mRelatedContentList);
            }
        };
        if (mSiriusxmCommonViewUpdate != null) {
            mSiriusxmCommonViewUpdate.registerGlobalLayoutListener(mGlobalLayoutListener, mRelatedContentList);
        }

        TraceLog.exitLog();
    }

    /**
     * @brief  Method to initialize scroll bar
     * @param position : Initial position
     */
    private void initializeScroll(int position) {
        if (mScrollDisplacement > MediaConstants.CONST_ZERO) {
            mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT,
                    mScrollDisplacement, mRelatedContentList);
        } else {
            mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT, position,
                    mRelatedContentList);
            mScrollDisplacement = position;
        }
    }

    /**
     * @brief Method to update the visibility of scroll
     */
    private void updateVisibility() {
        if (mRelatedContentAdapter != null) {
            mScrollDisplacement = mScroll.onScrollComplete(mRelatedContentList);
            mScroll.updateUpDownVisibility(mGridLayoutManager,
                    mRelatedContentAdapter.getItemCount());
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "updateVisibility : mRelatedContentAdapter is null");
        }
    }

    /**
     * @brief Widgets click event.
     * @param view : Object of View.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_CONTENT_FRAGMENT_ON_CLICK);
        if (((view.getId() == R.id.linear_layout_related_back_press)
                || (view.getId() == R.id.close_btn)) && (getDialog() != null)) {
            manageBackBtnClick();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to scroll list.
     * @param position : Position of the view.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            if (isAdded()) {
                if (mGridLayoutManager.findLastVisibleItemPosition()
                        - mGridLayoutManager.findFirstVisibleItemPosition()
                        == mRelatedContentList.getAdapter().getItemCount() - MediaConstants.CONST_ONE) {
                    mRelatedContentList.smoothScrollToPosition(position);
                } else {
                    mRelatedContentList.scrollToPosition(position);
                }
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_SCROLL_DONE);
            } else {
                TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_SCROLL_DONE,
                        "RelatedContentFragment not attached");
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_CONTENT_FRAGMENT_ON_SCROLL_DONE);
            mRelatedContentList.stopScroll();
            mRelatedContentList.scrollBy(MediaConstants.CONST_ZERO, position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify the related channel list.
     * @param channelInfoList : The list containing the details of related channels.
     */
    public void onNotifyRelatedChannelList(List<ChannelInfo> channelInfoList) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_CONTENT_FRAGMENT_ON_NOTIFY_RELATED_CHANNEL_LIST_ENTRY);
        if (channelInfoList != null && !channelInfoList.isEmpty()) {
            mRelatedAvailable = true;
            mRelatedChannelList.clear();
            mRelatedChannelList.addAll(channelInfoList);
            mSiriusxmRelatedContentPresenter.setChannelList(channelInfoList);
            addRelatedContent();
            mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_CONTENT_LIST_SIZE, channelInfoList.size());
            startTimer();
            SiriusxmUtils.checkAndHideScrollBar(mContext, channelInfoList.size(),
                    mScrollLayout, mRelatedContentList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to tune a channel.
     */
    public void dismissDialog() {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_CONTENT_FRAGMENT_DISMISS_DIALOG);
        if (getDialog() != null) {
            TraceLog.log(Log.INFO, TAG, "dismissDialog not null");
            // Assigning current selected fragment as playing fragment
            String status = "SiriusxmRelatedContentFragment : dismissDialog "
                    + mSiriusxmRelatedContentPresenter.getCurrentFragment();
            TraceLog.log(Log.INFO, TAG, status);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, status);
            mSiriusxmRelatedContentPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
            dismiss();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief To notify the channel tune change to view.
     */
    public void onAdapterChange() {
        if (mRelatedContentAdapter != null) {
            mRelatedContentAdapter.notifyDataSetChanged();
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
     * @brief Touch event of Recyclerview item.
     * @param highlightPosition : Highlight item position.
     */
    public void onTouchEvent(int highlightPosition) {
        if (mRelatedContentAdapter != null) {
            View itemView = mGridLayoutManager.findViewByPosition(highlightPosition);
            mRelatedContentAdapter.updateHighlight(itemView);
            // Making first time scrolled false.
            mIsFirstTimeScrolled = false;
            // Making highlighted item to zero
            mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_CONTENT_FRAGMENT,
                    "Updating the adapter highlighter is failed");
        }
    }

    /**
     * @brief This method is called to notify Logo update event.
     */
    public void onNotifyLogoUpdateEvent() {
        if (mRelatedContentAdapter != null) {
            mRelatedContentAdapter.notifyDataSetChanged();
        }
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        TraceLog.log(Log.DEBUG, TAG, "Tune knob browse enter related currfrag: "
                + mSiriusxmRelatedContentPresenter.getCurrentFragment());
        mLogUtility.info(SiriusxmHmiLogIds.SXM_REALTED_TUNEKNOB_BROWSEENTER_CURRFRAG,
                mSiriusxmRelatedContentPresenter.getCurrentFragment());
        if (mIsFirstTimeScrolled && mSiriusxmRelatedContentPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_RELATED_FRAGMENT
                && mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
            mSiriusxmRelatedContentPresenter.onItemClick(mSelectedItemPosition);
            String status = "SiriusxmRelatedContentFragment : onTuneKnobBrowseEnter "
                    + mSiriusxmRelatedContentPresenter.getCurrentFragment();
            TraceLog.log(Log.INFO, TAG, status);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, status);
            mSiriusxmRelatedContentPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    public void onHardKeyScrolledRight(int stepSize) {
        TraceLog.log(Log.DEBUG, TAG, "Tune right related fragment:"
                + mSiriusxmRelatedContentPresenter.getCurrentFragment());
        mLogUtility.info(SiriusxmHmiLogIds.SXM_REALTED_TUNEKNOB_RIGHT_CURRFRAG,
                mSiriusxmRelatedContentPresenter.getCurrentFragment());
        if (mSiriusxmRelatedContentPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_RELATED_FRAGMENT) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_REALTED_TUNEKNOB_RIGHT_STEPSIZE, stepSize);
            // Change the selected list item position up.
            changeListItemPositionUp(stepSize);
        } else {
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "Related Tune knob scroll right action not required:"
                    + mSiriusxmRelatedContentPresenter.getCurrentFragment());
        }

    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    public void onHardKeyScrolledLeft(int stepSize) {
        TraceLog.log(Log.DEBUG, TAG, "Tune left related fragment:"
                + mSiriusxmRelatedContentPresenter.getCurrentFragment());
        mLogUtility.info(SiriusxmHmiLogIds.SXM_REALTED_TUNEKNOB_LEFT_CURRFRAG,
                mSiriusxmRelatedContentPresenter.getCurrentFragment());
        if (mSiriusxmRelatedContentPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_RELATED_FRAGMENT) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_TUNEKNOB_LEFT_STEPSIZE, stepSize);
            changeListItemPositionDown(stepSize);
        } else {
            // Event of scroll left.
            TraceLog.log(Log.INFO, TAG, "Related Tune knob scroll left action not required:"
                    + mSiriusxmRelatedContentPresenter.getCurrentFragment());
        }
    }

    /**
     * @brief Method to notify related list API error.
     */
    public void onNotifyRelatedListApiError() {
        TraceLog.entryLog();
        mRelatedChannelsContainer.setVisibility(View.GONE);
        mOneMomentProgress.setVisibility(View.VISIBLE);
        mTextViewProgress.setText(mContext.getResources()
                .getText(hmi.common.resources.R.string.media_sxm_related_content_not_available_text));
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify the signal state - ie: available or not.
     * @param availability : Boolean availability true or false.
     */
    public void onNotifySignalStateChangeEvent(boolean availability) {
        if (mRelatedContentAdapter != null) {
            mRelatedContentAdapter.notifyDataSetChanged();
        }
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionUp(int stepSize) {
        int position = mRelatedChannelList.size() - MediaConstants.DIGIT_ONE;
        if (!mRelatedChannelList.isEmpty() && mRelatedContentAdapter != null) {
            if (mSelectedItemPosition < mGridLayoutManager.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mGridLayoutManager.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mGridLayoutManager.findFirstVisibleItemPosition();
            } else {
                mSelectedItemPosition = mSelectedItemPosition + stepSize;
                if (stepSize > position) {
                    mSelectedItemPosition = mSelectedItemPosition % mRelatedChannelList.size();
                } else if (mSelectedItemPosition > position) {
                    int value = mSelectedItemPosition - position;
                    mSelectedItemPosition = value - MediaConstants.DIGIT_ONE;
                } else {
                    TraceLog.log(Log.INFO, TAG, "Invalid list position");
                }
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_TUNEKNOB_RIGHT_HIGHTLIGHT_POS,
                    mSelectedItemPosition);
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mRelatedContentList.post(this::updateScroll);
        } else {
            TraceLog.log(Log.INFO, TAG, "list item selection not updated");
        }
    }

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionDown(int stepSize) {
        if (!mRelatedChannelList.isEmpty() && mRelatedContentAdapter != null) {
            if (mSelectedItemPosition < mGridLayoutManager.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mGridLayoutManager.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mGridLayoutManager.findLastVisibleItemPosition();
            } else {
                int value = mSelectedItemPosition - stepSize;
                mSelectedItemPosition = value % mRelatedChannelList.size();
                if (mSelectedItemPosition < MediaConstants.CONST_ZERO) {
                    mSelectedItemPosition = mRelatedChannelList.size() + mSelectedItemPosition;
                }
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_TUNEKNOB_LEFT_HIGHTLIGHT_POS,
                    mSelectedItemPosition);
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mRelatedContentList.post(this::updateScroll);
        } else {
            TraceLog.log(Log.INFO, TAG, "list item selection not updated");
        }
    }

    /**
     * @brief Method to update scroll
     */
    private void updateScroll() {
        if (mSelectedItemPosition != MediaConstants.INVALID_POSITION
                && mSiriusxmRelatedContentPresenter.getSignalState()) {
            mRelatedContentList.scrollToPosition(mSelectedItemPosition);
            updateSelectedListItem(mSelectedItemPosition);
        }
    }

    /**
     * @brief Method to highlight preset list item in related grid fragment.
     * @param position : position of selected item.
     */
    private void updateSelectedListItem(int position) {
        if (mRelatedContentAdapter != null) {
            mRelatedContentAdapter.updateSelectedListItem(position);
        }
    }

    /**
     * @brief Adapter class for related content RecyclerView.
     */
    public class RelatedContentAdapter extends RecyclerView.Adapter<RelatedContentAdapter.RelatedContentViewHolder> {
        /**
         * Variable to store SiriusxmRelatedContentFragment.
         */
        private SiriusxmRelatedContentFragment mSiriusxmRelatedContentFragment;

        /**
         * Variable to store ISiriusxmRelatedContentPresenter.
         */
        private ISiriusxmRelatedContentPresenter mSiriusxmRelatedContentPresenter;

        /**
         * Variable to store selected item position.
         */
        private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;

        /**
         * @brief Adapter to hold related content.
         * @param siriusxmRelatedContentFragment  : Object of SiriusxmRelatedContentFragment.
         * @param siriusxmRelatedContentPresenter : Object of ISiriusxmRelatedContentPresenter.
         */
        public RelatedContentAdapter(SiriusxmRelatedContentFragment siriusxmRelatedContentFragment,
                                     ISiriusxmRelatedContentPresenter siriusxmRelatedContentPresenter) {
            mSiriusxmRelatedContentFragment = siriusxmRelatedContentFragment;
            mSiriusxmRelatedContentPresenter = siriusxmRelatedContentPresenter;
        }

        /**
         * @brief  ViewHolder for related content category.
         * @param  parent   : Object of ViewGroup.
         * @param  viewType : Object of viewType.
         * @return RelatedContentViewHolder : Object of RelatedContentViewHolder.
         */
        @NonNull
        @Override
        public RelatedContentAdapter.RelatedContentViewHolder onCreateViewHolder(
                @NonNull ViewGroup parent, int viewType) {
            TraceLog.entryLog();
            mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_CONTENT_VIEW_HOLDER);
            View itemView = LayoutInflater.from(parent.getContext()).inflate(R.layout
                    .item_related_contents, parent, false);
            TraceLog.exitLog();
            return new RelatedContentViewHolder(itemView);
        }

        /**
         * @brief Called to display the data in the list item.
         * @param holder   : Instance of the RelatedContentViewHolder for the corresponding list item.
         * @param position : Position of the current list item.
         */
        @Override
        public void onBindViewHolder(@NonNull RelatedContentViewHolder holder, int position) {
            mSiriusxmRelatedContentPresenter.onBindRelatedViewHolderAtPosition(position, holder, mSelectedItemPosition);
            holder.mLinearLayout.setOnClickListener(v -> {
                if (v.getId() == R.id.linear_layout_related_content_container) {
                    mSiriusxmRelatedContentPresenter.onItemClick(position);
                }
            });
        }

        /**
         * @brief  Function which returns the total list item count.
         * @return int : Returns the total list count.
         */
        @Override
        public int getItemCount() {
            return mSiriusxmRelatedContentPresenter.channelListSize();
        }

        /**
         * @brief Method for updating the selected list item.
         * @param position : Selected list position.
         */
        public void updateSelectedListItem(int position) {
            mSelectedItemPosition = position;
            boolean isTuneKnobEnabled = mSelectedItemPosition != MediaConstants.INVALID_POSITION;
            mSiriusxmRelatedContentPresenter.updateTuneKnobDetails(position, isTuneKnobEnabled);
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
        public class RelatedContentViewHolder extends CommonRecyclerViewHolder
                implements ISiriusxmRelatedHolderView, View.OnTouchListener {

            /**
             * TextView component for channel short description.
             */
            private TextView mTextViewChannelDescription;

            /**
             * TextView component for channel contextual banner.
             */
            private TextView mContextualBanner;

            /**
             * ImageView component for channel icon.
             */
            private ImageView mImageViewChannelIcon;

            /**
             * TextView component for channel category title.
             */
            private TextView mTextViewChannelCategoryTitle;

            /**
             * TextView to display channel name if channel icon is not available.
             */
            private TextView mTextViewChannelName;

            /**
             * TextView to display channel number.
             */
            private TextView mTextViewChannelNumber;

            /**
             * LinearLayout of tile container.
             */
            private LinearLayout mLinearLayout;

            /**
             * LinearLayout of tile container.
             */
            private ConstraintLayout mRelatedconstraintLayout;

            /**
             * @brief Constructor of RelatedContentViewHolder.
             * @param view : View object.
             */
            private RelatedContentViewHolder(View view) {
                super(view);
                mTextViewChannelDescription = view.findViewById(R.id
                        .text_related_content_channel_title);
                mImageViewChannelIcon = view.findViewById(R.id.image_related_content_icon);
                mContextualBanner = view.findViewById(R.id.channel_list_related_contextual_banner);
                mTextViewChannelCategoryTitle = view.findViewById(R.id
                        .text_related_content_channel_category);
                mTextViewChannelName = view.findViewById(R.id.text_related_content_channel_name);
                mTextViewChannelNumber = view.findViewById(R.id
                        .text_related_content_channel_number);
                mLinearLayout = view.findViewById(R.id
                        .linear_layout_related_content_container);
                mRelatedconstraintLayout = view.findViewById(R.id
                        .constraint_related_channel_container);
                setRootView(mLinearLayout);
            }

            /**
             * @brief Method to set the channel logo.
             * @param imageUri : Uri of the image.
             * @param channelName : Channel name to be shown.
             * @param shortName : short name to be shown.
             */
            @Override
            public void setChannelLogo(String imageUri, String channelName, String shortName) {

                if (!TextUtils.isEmpty(imageUri)) {
                    mImageViewChannelIcon.setImageURI(null);
                    mImageViewChannelIcon.setImageURI(Uri.parse(imageUri));
                    if (mImageViewChannelIcon.getDrawable() == null) {
                        mImageViewChannelIcon.setVisibility(View.GONE);
                        mTextViewChannelName.setVisibility(View.VISIBLE);
                        setChannelShortName(channelName, shortName);
                    } else {
                        mImageViewChannelIcon.setVisibility(View.VISIBLE);
                        mTextViewChannelName.setVisibility(View.GONE);
                    }
                } else {
                    mImageViewChannelIcon.setVisibility(View.GONE);
                    mTextViewChannelName.setVisibility(View.VISIBLE);
                    setChannelShortName(channelName, shortName);
                }
            }

            /**
             * @brief Method to dismiss the dialog.
             */
            @Override
            public void dismissDialog() {
                mSiriusxmRelatedContentFragment.dismissDialog();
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
             * @brief To display signal loss state.
             */
            @Override
            public void displaySignalLoseState() {
                mContextualBanner.setVisibility(View.VISIBLE);
                mContextualBanner.setText(SiriusxmUtils.textWrapper(getResources()
                                .getString(R.string.siriusxm_ch_unavailable),
                        SiriusXmConstants.SIRIUSXM_CONTEXTUAL_CHAR_LIMIT));
                mContextualBanner.setBackground(ContextCompat.getDrawable(mContext,
                        hmi.common.resources.R.drawable.sxm_banner_gray_bg_active));
                mLinearLayout.setAlpha(.2F);
            }

            /**
             * @brief To dismiss the dialog fragment.
             */
            @Override
            public void tuneChannel(int position) {
                if (mSiriusxmRelatedContentFragment != null) {
                    mSiriusxmRelatedContentFragment.dismissDialog();
                }
                mSiriusxmRelatedContentPresenter.tuneChannel(position);
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                }
            }

            /**
             * @brief Method for updating the contextual banner view.
             * @param banner : Contextual banner text.
             * @param isSubscribed : Boolean value for is subscribe.
             * @param isFreeToAir : Boolean value for is Free to air.
             * @param isUpSell : Boolean value for is Upgrade to Listen..
             */
            @Override
            public void updateBannerView(String banner, Boolean isSubscribed,
                                         Boolean isFreeToAir, Boolean isUpSell) {
                SiriusxmUtils.updateCustomBanner(mContextualBanner, mLinearLayout,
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
             * @brief Method to set the channel category.
             * @param category : Category of the corresponding channel.
             */
            @Override
            public void setChannelCategory(String category) {
                mTextViewChannelCategoryTitle.setText(category);
            }

            /**
             * @brief Method to set the channel description.
             * @param description : Description of the channel.
             */
            @Override
            public void setChannelDescription(String description) {
                mTextViewChannelDescription.setText(description);
            }

            /**
             * @brie  Method to set the channel number.
             * @param number : Channel number.
             */
            @Override
            public void setChannelNumber(long number) {
                mTextViewChannelNumber.setText(String.format(String.valueOf(mContext.getResources()
                                .getText(hmi.common.resources.R.string.media_siriusxm_ch_constant)),
                        String.valueOf(number)));
            }

            /**
             * @brief Method to set the background image.
             * @param imgUri : Image uri path.
             */
            @Override
            public void setBackgroundImage(String imgUri) {
                TraceLog.entryLog();
                Uri backgroundUri = Uri.parse(imgUri);
                TraceLog.log(Log.INFO, TAG, "uri exist" + backgroundUri);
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
                    float roundPx = SiriusXmConstants.CONST_ZERO;
                    if (MediaUtils.isEightPointFour(mContext)
                            || MediaUtils.isSeven(mContext)) {
                        roundPx = (float) bitmap.getWidth() * SiriusXmConstants.SXM_EIGHT_POINT_FOUR_ROUND_CORNER;
                    } else if (MediaUtils.isTenPointOneL(mContext)) {
                        roundPx = (float) bitmap.getWidth() * SiriusXmConstants.SXM_TEN_POINT_ONE_ROUND_CORNER;
                    } else {
                        TraceLog.log(Log.INFO, TAG, "invalid screen size");
                    }
                    roundedBitmapDrawable.setCornerRadius(roundPx);
                    mRelatedconstraintLayout.setBackground(roundedBitmapDrawable);
                }
                TraceLog.exitLog();
            }

            /**
             * @brief For getting drawable icon from uri.
             * @param tileBackgroundUri : Image uri for background tile.
             * @return  drawable : Image drawable o be returned.
             */
            public Drawable getImageDrawable(String tileBackgroundUri) {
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
             * @brief  Touch event listener for recycler adapter.
             * @param  view : which is indicate the click item view.
             * @param  motionEvent : it will tell the motion of touch.
             * @return boolean : status of receiving rest of the events.
             */
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {
                if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
                    mSiriusxmRelatedContentFragment.onTouchEvent(mSelectedItemPosition);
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
                        mTextViewChannelName.setText(shortname);
                    } else {
                        mTextViewChannelName.setText(channelName);
                    }
                } else {
                    // Channel name length limited to twelve character for 7".
                    if (channelName.length() > MediaConstants.CONST_TEN) {
                        mTextViewChannelName.setText(shortname);
                    } else {
                        mTextViewChannelName.setText(channelName);
                    }
                }
            }
        }
    }

    /**
     * @brief Method to manage back btn action.
     */
    private void manageBackBtnClick() {
        TraceLog.entryLog();
        // Assigning current selected fragment as playing fragment
        mSiriusxmRelatedContentPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
        dismiss();
        TraceLog.log(Log.INFO, TAG, String.format("manageBackBtnClick called from %s", this.getClass().getName()));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify back btn click.
     */
    @Override
    public void onBackButtonPressed() {
        TraceLog.entryLog();
        if (mOneMomentProgress.getVisibility() != View.VISIBLE) {
            manageBackBtnClick();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify onDismiss.
     */
    @Override
    public void onDismiss(DialogInterface dialog) {
        TraceLog.entryLog();
        if (mSiriusxmRelatedContentPresenter != null) {
            mSiriusxmRelatedContentPresenter.stop();
        }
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
     * @brief Method to manage hard key unsubscription.
     */
    private void manageHkUnsubscription() {
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mImageBack != null && mImageBack.getVisibility() == View.VISIBLE) {
                mSiriusxmRelatedContentPresenter.unsubscribeHkBackBtn();
                mIsHkRegistered = Boolean.FALSE;
                TraceLog.log(Log.INFO, TAG,
                        String.format("UnSubscribeHKBackBtn called from %s", this.getClass().getName()));
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_CONTENT_FRAGMENT, "mImageBack is NULL");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Screen variant is not 8.4");
        }
    }

    /**
     * @brief Method to manage hard key subscription.
     */
    private void manageHkSubscription() {
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mImageBack != null && mImageBack.getVisibility() == View.VISIBLE) {
                mSiriusxmRelatedContentPresenter.subscribeHkBackBtn();
                mIsHkRegistered = Boolean.TRUE;
                TraceLog.log(Log.INFO, TAG,
                        String.format("subscribeHKBackBtn called from %s", this.getClass().getName()));
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_RELATED_CONTENT_FRAGMENT, "mImageBack is NULL");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Screen variant is not 8.4");
        }
    }

}