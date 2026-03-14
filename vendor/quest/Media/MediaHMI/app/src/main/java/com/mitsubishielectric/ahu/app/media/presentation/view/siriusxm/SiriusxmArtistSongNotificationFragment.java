/**
 * @file        SiriusxmArtistSongNotificationFragment.java
 * @brief       This file contains the implementation of siriusxm artist/song notification fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import static com.mitsubishielectric.ahu.app.media.common.utilities.PopupLifeCycleManager.FragmentId.SIRIUSXM_ARTIST_SONG;

import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Parcel;
import android.os.SystemClock;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.IPopupLifecycleManager;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.PopupLifeCycleManager;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmArtistSongNotificationPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmArtistSongNotificationPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISettingsView;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.adapter.SiriusxmArtistSongAdapter;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.ArtistSongAlertInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.List;

/**
 * @brief This class contains the implementation of siriusxm artist/song notification fragment.
 */
@SuppressLint("ParcelCreator")
public class SiriusxmArtistSongNotificationFragment extends MediaBaseFragment implements
        ISiriusxmArtistSongNotificationView, ListPageScrollerFragment
        .ScrollFragmentInteractionListener, View.OnClickListener, SiriusxmArtistSongAdapter
        .ISiriusxmArtistSongRemove, SiriusxmConfirmationFragment.ItemRemoveClickListener,
        View.OnTouchListener, ScrollBarFragment.ScrollFragmentInteractionListener, IPopupLifecycleManager {

    /**
     * Variable to store ISiriusxmArtistSongNotificationPresenter.
     */
    private ISiriusxmArtistSongNotificationPresenter mSiriusxmArtistSongNotificationPresenter;

    /**
     * String array to store items of artist song alert info list.
     */
    private List<ArtistSongAlertInfo> mArtistSongAlertInfoList;

    /**
     * Variable to store RecyclerView.
     */
    private FastScrollRecyclerView mSiriusxmArtistSongRecyclerView;

    /**
     * Variable to store Context.
     */
    private Context mContext;

    /**
     * Variable to store header tect.
     */
    private TextView mTextHeader;

    /**
     * Variable to store SiriusxmArtistSongAdapter.
     */
    private SiriusxmArtistSongAdapter mSiriusxmArtistSongAdapter;

    /**
     * Variable to store position of selected item.
     */
    private int mPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store scroll bar container.
     */
    private FrameLayout mScrollBarContainer;

    /**
     * Parent listener object of type ISettingsView.
     */
    private ISettingsView mParentListener;

    /**
     * Variable to store notification container.
     */
    private LinearLayout mNotificationContainer;

    /**
     * Variable to store no notification container.
     */
    private RelativeLayout mNoNotificationContainer;

    /**
     * Variable to store list container.
     */
    private RelativeLayout mListContainer;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to keep the object of OnScrollListener
     */
    private RecyclerView.OnScrollListener mScrollListener;

    /**
     * Variable to store global layout listener.
     */
    private ViewTreeObserver.OnGlobalLayoutListener mGlobalLayoutListener;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;

    /**
     * Int Variable to store the displacement value for scroll bar.
     */
    private int mScrollDisplacement;

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * Variable to store object of LinearLayoutManager for recyclerview.
     */
    private GridLayoutManager mArtistSongLayout;

    /**
     * Variable to store bounce view event listener for intercept touch event.
     */
    private BounceViewListener mBounceViewListener;

    /**
     * Variable to store IArtistSongListener.
     */
    private IArtistSongListener mArtistSongListener;

    /**
     * Variable to store ScrollFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * Variable to store ListPageScrollerFragment instance.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Variable to store instance of SiriusxmCommonViewUpdate.
     */
    private SiriusxmCommonViewUpdate mSiriusxmCommonViewUpdate;

    /**
     * Variable to store the status fragment closed
     */
    private boolean mIsCloseClicked;

    /**
     * Variable to store SiriusxmConfirmationFragment instance.
     */
    private SiriusxmConfirmationFragment mSiriusxmConfirmationFragment;

    /**
     * Variable to store lastly click item time.
     */
    private long mTimeTakenLastClick = SiriusxmConstants.ZERO_VALUE;

    /**
     * Variable to store main layout container.
     */
    private RelativeLayout mRelativeLayout;

    /**
     * Variable to store close button.
     */
    private RelativeLayout mBtnBackButton;

    /**
     * Variable to store coaching popup handler object.
     */
    private Handler mCoachingPopupHandler;

    /**
     * Variable to store HK registration status.
     */
    private boolean mIsHkRegistered;

    /**
     * Variable to store whether HK unsubscribed on screen OFF.
     */
    private boolean mIsUnSubscribedOnScreenOff;

    /**
     * Variable to store whether HK register status.
     */
    private boolean mRegisterStatus;


    /**
     * @brief Constructor for SiriusxmArtistSongNotificationFragment.
     */
    public SiriusxmArtistSongNotificationFragment() {
        mSiriusxmArtistSongNotificationPresenter = new SiriusxmArtistSongNotificationPresenterImpl(this);
        initBaseFragment(mSiriusxmArtistSongNotificationPresenter);
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater : Object of LayoutInflater.
     * @param  container : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return View : Corresponding view object.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_siriusxm_artist_song_notification, container, false);
        PopupLifeCycleManager.getInstance().setCurrentFragment(PopupLifeCycleManager.FragmentId.SIRIUSXM_ARTIST_SONG);
        mContext = view.getContext();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSiriusxmCommonViewUpdate = new SiriusxmCommonViewUpdate();
        initView(view);
        initializeScrollBar();
        mSiriusxmArtistSongRecyclerView.smoothScrollToPosition(MediaConstants.CONST_ZERO);
        mBounceViewListener = BounceViewHelper.addRecyclerView(mSiriusxmArtistSongRecyclerView, false);
        mArtistSongLayout = new GridLayoutManager(getContext(), MediaConstants.CONST_TWO);
        mSiriusxmArtistSongRecyclerView.setLayoutManager(mArtistSongLayout);
        mSiriusxmArtistSongRecyclerView.setOnTouchListener(this);
        mArtistSongAlertInfoList = mSiriusxmArtistSongNotificationPresenter
                .getArtistAndSongAlerts();
        setScrollBar();
        TraceLog.log(Log.INFO, TAG, "Artist song alert list size is " + mArtistSongAlertInfoList.size());
        mLogUtility.info(
                SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_ON_CREATE_VIEW_ARTIST_SONG_ALERT_LIST_SIZE,
                mArtistSongAlertInfoList.size());
        mSiriusxmArtistSongAdapter = new SiriusxmArtistSongAdapter(mArtistSongAlertInfoList,
                getContext(), this);
        mSiriusxmArtistSongAdapter.setSiriusxmArtistSongRemove(this);
        mSiriusxmArtistSongRecyclerView.setAdapter(mSiriusxmArtistSongAdapter);


        // Vertical ScrollBar initialization.
        return view;
    }

    /**
     * @brief Method to set scroll bar
     */
    private void setScrollBar() {
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            addOrRemoveScrollBar(MediaConstants.DIGIT_SIX);
        } else {
            addOrRemoveScrollBar(MediaConstants.DIGIT_FOUR);
        }
    }

    /**
     * @brief Method to initialize scroll bar fragment
     */
    private void initializeScrollBar() {
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            mScroll = new ScrollBarFragment();
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.frame_layout_scroll_bar_siriusxm_settings, mScroll)
                    .commitAllowingStateLoss();
            mScroll.addScrollFragmentInteractionListener(this);
            mSiriusxmArtistSongRecyclerView.setFastScrollEnabled(false);
            mSiriusxmArtistSongRecyclerView.setVerticalScrollBarEnabled(false);
        } else {
            mListPageScrollerFragment = new ListPageScrollerFragment();
            getChildFragmentManager().beginTransaction().replace(R.id.frame_layout_scroll_bar_siriusxm_settings,
                    mListPageScrollerFragment).commitAllowingStateLoss();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);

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
                if (isAdded()) {
                    updateVisibility();
                } else {
                    TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_NOT_ATTACHED_LOAD);
                }
            }
        };
        mSiriusxmArtistSongRecyclerView.addOnScrollListener(mScrollListener);
        setGlobalLayoutForRecyclerView(); //Sonarqube fix
    }

    /**
     * @brief Method to set global layout for recyclerview.
     */
    private void setGlobalLayoutForRecyclerView() {
        mGlobalLayoutListener = () -> {
            if ((MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext))) {
                int initialPosition = mSiriusxmArtistSongRecyclerView.computeVerticalScrollOffset();
                initializeScroll(initialPosition);
            } else {
                if (getContext() != null && mSiriusxmArtistSongRecyclerView != null) {
                    mListPageScrollerFragment.initialize(mSiriusxmArtistSongRecyclerView.getHeight());
                }
            }
            if (mSiriusxmArtistSongRecyclerView != null && mSiriusxmCommonViewUpdate != null) {
                mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(mGlobalLayoutListener,
                        mSiriusxmArtistSongRecyclerView);
            }
        };
        if (mSiriusxmCommonViewUpdate != null) {
            mSiriusxmCommonViewUpdate.registerGlobalLayoutListener(mGlobalLayoutListener,
                    mSiriusxmArtistSongRecyclerView);
        }
    }

    /**
     * @brief Method to update the visibility of scroll
     */
    private void updateVisibility() {
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            if (mSiriusxmArtistSongRecyclerView != null && mSiriusxmArtistSongAdapter != null) {
                mScrollDisplacement = mScroll.onScrollComplete(mSiriusxmArtistSongRecyclerView);
                mScroll.updateUpDownVisibility(mArtistSongLayout,
                        mSiriusxmArtistSongAdapter.getItemCount());
                mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_LOAD_SCROLL_DISPLACEMENT,
                        mScrollDisplacement);
            }
        } else {
            if (isAdded() && isVisible() && mSiriusxmArtistSongAdapter != null) {
                mListPageScrollerFragment.updateUpDownVisibility((LinearLayoutManager)
                                mSiriusxmArtistSongRecyclerView
                                        .getLayoutManager(),
                        mSiriusxmArtistSongAdapter.getItemCount());
            }
        }
    }

    /**
     * Method to initialize scroll
     * @param position : Initial position
     */
    private void initializeScroll(int position) {
        if (mScrollDisplacement > MediaConstants.CONST_ZERO) {
            mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT,
                    mScrollDisplacement, mSiriusxmArtistSongRecyclerView);
        } else {
            mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT, position,
                    mSiriusxmArtistSongRecyclerView);
            mScrollDisplacement = position;
        }
    }

    /**
     * @brief Method to initialise components.
     * @param view : Object of View.
     */
    private void initView(View view) {
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            mNoNotificationContainer = view.findViewById(R.id.relative_layout_no_artist_container);
            mListContainer = view.findViewById(R.id.relative_list_container);
            ImageButton closeButton = view.findViewById(R.id.image_close_btn);
            closeButton.setOnClickListener(this);
            mNotificationContainer = view.findViewById(R.id.linear_layout_no_notifications_container);
        }
        mTextHeader = view.findViewById(R.id.text_settings_item_title);
        mTextHeader.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        mSiriusxmArtistSongRecyclerView = view.findViewById(R.id.recycler_view_siriusxm_arist_song_notification);
        mScrollBarContainer = view.findViewById(R.id.frame_layout_scroll_bar_siriusxm_settings);
        mRelativeLayout = view.findViewById(R.id.relative_layout_artist_song_container);
        mBtnBackButton = view.findViewById(R.id.relative_layout_back_button);
    }

    /**
     * @brief Called immediately after onCreateView.
     * @param view : Object of LayoutInflater.
     * @param savedInstanceState : Object of Bundle.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mTextHeader.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_artist_and_song_notification_text));
        mCoachingPopupHandler = new Handler();
        mCoachingPopupHandler.postDelayed(() -> {
            Fragment parentFragment = getParentFragment();
            if (parentFragment instanceof ISettingsView) {
                mParentListener = (ISettingsView) parentFragment;
                mParentListener.addCoachingPopup(SiriusXmConstants.SPORTS_ARTIST);
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        "Fragment not an instance of IsettingsView");
            }
        }, SiriusXmConstants.SIRIUSXM_COACHING_POPUP_DELAY);
        mBtnBackButton.setOnClickListener(this);
        mRelativeLayout.setOnClickListener(this);
    }

    /**
     * @brief Fragment life cycle method onResume.
     */
    @Override
    public void onResume() {
        TraceLog.entryLog();
        super.onResume();
        PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.DISAPPEARING);
        manageHkSubscription();
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "notifyViewChange called with visibility : " + MediaConstants.View.DISAPPEARING);
        mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
        PopupLifeCycleManager.getInstance().setCurrentFragment(
                PopupLifeCycleManager.FragmentId.SIRIUSXM_ARTIST_SONG);
        mSiriusxmArtistSongNotificationPresenter
                .setCurrentFragment(MediaConstants.FragmentsTag.SXM_MANAGE_ARTIST_SONG_NOTIFICATION);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment life cycle method onPause.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        manageHkUnsubscription();
        if (mSiriusxmConfirmationFragment != null) {
            Handler handler = new Handler();
            handler.postDelayed(() -> {
                if (mSiriusxmConfirmationFragment != null) {
                    mSiriusxmConfirmationFragment.dismiss();
                }
            }, MediaConstants.STATUS_BAR_CLICK_DELAY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onDestroy
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        removeCoachingPopup();
        if (mSiriusxmArtistSongRecyclerView != null) {
            if (mGlobalLayoutListener != null) {
                if (mSiriusxmCommonViewUpdate != null) {
                    mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(mGlobalLayoutListener,
                            mSiriusxmArtistSongRecyclerView);
                    mSiriusxmCommonViewUpdate = null;
                }
            }
            if (mScrollListener != null) {
                mSiriusxmArtistSongRecyclerView.removeOnScrollListener(mScrollListener);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify onDestroy call.
     */
    @Override
    public void onDestroy() {
        super.onDestroy();
        TraceLog.entryLog();
        PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.APPEARING);
        PopupLifeCycleManager.getInstance().unRegister(this);
        mRegisterStatus = false;
    }

    /**
     * @brief Method handles the scroll operations done from scroll bar.
     * @param position : Scroll bar scroll position.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_ON_SCROLL_DONE);
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            if (isAdded()) {
                if (mArtistSongLayout.findLastVisibleItemPosition()
                        - mArtistSongLayout.findFirstVisibleItemPosition()
                        == mSiriusxmArtistSongRecyclerView.getAdapter().getItemCount() - MediaConstants.CONST_ONE) {
                    mSiriusxmArtistSongRecyclerView.smoothScrollToPosition(position);
                } else {
                    mSiriusxmArtistSongRecyclerView.scrollToPosition(position);
                }
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_SCROLL_DONE);
            } else {
                TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_SCROLL_DONE,
                        "ArtistSongNotificationFragment not attached");
            }

        } else {

            mSiriusxmArtistSongRecyclerView.stopScroll();
            mSiriusxmArtistSongRecyclerView.scrollBy(MediaConstants.CONST_ZERO, position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle Click event.
     * @param view : Object of  view.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, MediaConstants.TAG,
                "Click event on" + this.getClass().getName() + "Event id" + view.getId());
        mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_ON_CLICK);
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))
                && (view.getId() == R.id.image_close_btn)
                && (getFragmentManager() != null)) {
            mIsCloseClicked = true;
            getFragmentManager().popBackStack();
            PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.APPEARING);
            TraceLog.log(Log.INFO, TAG,
                    String.format("notifyViewChange has called from %s with visibility",
                            this.getClass().getName(), MediaConstants.View.APPEARING));
        }
        if (view.getId() == R.id.relative_layout_back_button) {
            manageBackBtnPress();
            PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.APPEARING);
            PopupLifeCycleManager.getInstance().unRegister(this);
            mRegisterStatus = false;
            TraceLog.log(Log.INFO, TAG,
                    String.format("notifyViewChange has called from %s with visibility",
                            this.getClass().getName(), MediaConstants.View.APPEARING));
        } else if (view.getId() == R.id.relative_layout_artist_song_container || view.getId() == R
                .id.recycler_view_siriusxm_arist_song_notification) {
            mPosition = mSiriusxmArtistSongAdapter.getPosition();
            if (mPosition != MediaConstants.INVALID_POSITION) {
                mSiriusxmArtistSongAdapter.removeItemSelection(mPosition);
            }
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Click event cannot be handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is to initialise the confirmation dialog
     *        when an item is selected for removing.
     * @param artistSongName : Artist/song  name.
     * @param position : Position of the item.
     * @param artistSongAlertInfo : Current ArtistSongAlertInfo item.
     */
    @Override
    public void onSiriusxmArtistSongRemove(String artistSongName, int position,
                                           ArtistSongAlertInfo artistSongAlertInfo) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_ON_SIRIUSXM_ARTIST_AND_SONG_REMOVE);
        if (getFragmentManager() != null) {
            mSiriusxmConfirmationFragment = SiriusxmConfirmationFragment
                    .initSiriusxmConfirmationFragment(artistSongName, position, getFragmentManager(),
                    SiriusxmArtistSongNotificationFragment.this, artistSongAlertInfo);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method is called when the adapter is empty.
     * @param status : True if empty or false if not.
     */
    @Override
    public void onItemEmpty(boolean status) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_ON_ITEM_EMPTY);
        if (status) {
            if ((MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext))) {
                mNoNotificationContainer.setVisibility(View.VISIBLE);
                mListContainer.setVisibility(View.GONE);
            }
        } else {
            mSiriusxmArtistSongRecyclerView.setVisibility(View.VISIBLE);
            mScrollBarContainer.setVisibility(View.VISIBLE);
            if ((MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext))) {
                mNotificationContainer.setVisibility(View.GONE);
            }
        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to remove an item from the adapter.
     * @param position : Position of the selected item.
     * @param alertId : Id of the corresponding alert.
     */
    @Override
    public void itemRemove(int position, int alertId, int leagueId) {
        if (mArtistSongAlertInfoList != null && mArtistSongAlertInfoList.size() > MediaConstants.DIGIT_ZERO) {
            mArtistSongAlertInfoList.remove(position);
        }

        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            addOrRemoveScrollBar(MediaConstants.DIGIT_SIX);
        } else {
            addOrRemoveScrollBar(MediaConstants.DIGIT_FOUR);
        }
        mSiriusxmArtistSongAdapter.removeItem(position, alertId, leagueId);
    }

    /**
     * @brief Method to remove the selection from the adapter.
     * @param position : Position of the selected item.
     */
    @Override
    public void itemRemoveSelection(int position) {
        mSiriusxmArtistSongAdapter.removeItemSelection(position);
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
        // Implementation not needed.
    }

    /**
     * @brief  Touch event listener for recycler view.
     * @param  view : which is indicate the click recycler view.
     * @param  motionEvent : it will tell the motion of touch.
     * @return boolean : status of receiving rest of the events.
     */
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        if (mSelectedItemPosition != MediaConstants.DEFAULT_INT_VALUE_INVALID) {
            onTouchEvent(mSelectedItemPosition);
        }
        if (motionEvent.getAction() == MotionEvent.ACTION_DOWN) {
            if (view.getId() == R.id.relative_layout_artist_song_container || view.getId() == R
                        .id.recycler_view_siriusxm_arist_song_notification) {
                mPosition = mSiriusxmArtistSongAdapter.getPosition();
                if (mPosition != MediaConstants.INVALID_POSITION) {
                    mSiriusxmArtistSongAdapter.removeItemSelection(mPosition);
                }
            }
        } else {

            mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_ON_TOUCH_TOUCH_NOT_HANDLED);
        }
        return mBounceViewListener.onTouchView(view, motionEvent);
    }

    /**
     * @brief  This method will remove the alert at the specified index.
     * @param  index : Integer value for identifying alert index.
     * @return int  : Status of the api call will be returned.
     */
    public int removeArtistAndSongAlert(int index) {
        return mSiriusxmArtistSongNotificationPresenter.removeArtistAndSongAlert(index);
    }

    /**
     * @brief  This method will disable or enable the alert at the specified index.
     * @param  disableOrEnable : Int constant for point the operation enable or disable.
     * @param  index           : Integer value for identifying alert index.
     * @return int             : Status of the api call will be returned.
     */
    public int enableOrDisableArtistAndSongAlert(int disableOrEnable, int index) {
        return mSiriusxmArtistSongNotificationPresenter.enableOrDisableArtistAndSongAlert(disableOrEnable, index);
    }

    /**
     * @brief Method to get parking  status.
     * @param judgementType : judgement type
     */
    public int getParkingStatus(int judgementType) {
        return  mSiriusxmArtistSongNotificationPresenter.getParkingStatus(judgementType);
    }

    /**
     * @brief This method will parking status
     * @param judgementType : judgement type
     * @param judgementState : judgement status
     */
    public void onNotifyParkingStatus(int judgementType, int judgementState) {
        mSiriusxmArtistSongAdapter.setParkingStatus(judgementType, judgementState);
    }

    /**
     * @brief Method to notify siriusxm artist and song notification fragment selected.
     */
    public void onPageSelected() {
        if (mSiriusxmArtistSongNotificationPresenter != null) {
            mSiriusxmArtistSongNotificationPresenter
                    .setCurrentFragment(MediaConstants.FragmentsTag.SXM_MANAGE_ARTIST_SONG_NOTIFICATION);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Current Fragment : "
                    + MediaConstants.FragmentsTag.SXM_MANAGE_ARTIST_SONG_NOTIFICATION);
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "SiriusxmArtistSongNotificationPresenter is null ");
        }
        // Removing the highlighted position
        updateSelectedListItem(MediaConstants.INVALID_POSITION);
        // Making first time scrolled false.
        mIsFirstTimeScrolled = false;
        // Making highlighted item to zero
        mSelectedItemPosition = MediaConstants.INVALID_POSITION;
    }

    /**
     * @brief Method to notify siriusxm artist song notification fragment unselected.
     */
    public void onPageUnSelected() {
        TraceLog.entryLog();
        if (getFragmentManager() != null && !mIsCloseClicked
                && !getFragmentManager().isStateSaved()) {
            getFragmentManager().popBackStack();
        }
        if (mSiriusxmConfirmationFragment != null) {
            Handler handler = new Handler();
            handler.postDelayed(() -> {
                if (mSiriusxmConfirmationFragment != null) {
                    mSiriusxmConfirmationFragment.dismiss();
                }
            }, MediaConstants.STATUS_BAR_CLICK_DELAY);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        if (mIsFirstTimeScrolled && mSiriusxmArtistSongNotificationPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_MANAGE_ARTIST_SONG_NOTIFICATION
                && mArtistSongLayout != null) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_BROWSEENTER_ENTRY);
            //Item selection
            if (mSelectedItemPosition != SiriusxmConstants.INVALID_VALUE) {
                View view = mArtistSongLayout.findViewByPosition(mSelectedItemPosition);
                FrameLayout rootView = view.findViewById(R.id.frame_layout_artist_song_container);
                rootView.performClick();
                rootView.setPressed(true);
                new Handler().postDelayed(() -> rootView.setPressed(false), SiriusXmConstants.BROWSE_ENTER_DELAY);
            }
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.log(Log.DEBUG, TAG, "Tune knob scroll right action in super category fragment");
        if (mSiriusxmArtistSongNotificationPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_MANAGE_ARTIST_SONG_NOTIFICATION) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_RIGHT_STEPSIZE,
                    stepSize);
            // Change the selected list item position up.
            changeListItemPositionUp(stepSize);
        } else {
            // Event of scroll right.
            mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_RIGHT_STEPSIZE,
                    "Tune knob scroll right action not required:"
                            + mSiriusxmArtistSongNotificationPresenter.getCurrentFragment());
        }
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionUp(int stepSize) {
        if (mArtistSongAlertInfoList != null && !mArtistSongAlertInfoList.isEmpty()
                && mSiriusxmArtistSongAdapter != null) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_RIGHT_ITEMENABLE,
                    isTileItemEnabled());
            if (isTileItemEnabled()) {
                setPositionUp(stepSize);
                boolean isItemEnabled = false;
                ArtistSongAlertInfo alertInfo = mArtistSongAlertInfoList.get(mSelectedItemPosition);
                if (alertInfo.getSongArtistType() == SiriusxmConstants.SongArtistType.ARTIST) {
                    isItemEnabled = alertInfo.getArtist().isAlertEnabled();
                } else if (alertInfo.getSongArtistType() == SiriusxmConstants.SongArtistType.SONG) {
                    isItemEnabled = alertInfo.getSong().isAlertEnabled();
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_RIGHT_HIGHLIGHT_POS,
                            "Neither song nor artist notification enabled");
                }
                if (!isItemEnabled) {
                    mSelectedItemPosition = getNextOrPrevEnabledItemPosition(mSelectedItemPosition,
                            true);
                }
                mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_RIGHT_HIGHLIGHT_POS,
                        mSelectedItemPosition);
                // Making first time scrolled true.
                mIsFirstTimeScrolled = true;
                mSiriusxmArtistSongRecyclerView.post(this::updateScroll);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_RIGHT_HIGHLIGHT_POS,
                    "list item selection not updated");
        }
    }

    /**
     * @brief Method to change selected list item position.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void setPositionUp(int stepSize) {
        if (mSelectedItemPosition < mArtistSongLayout.findFirstVisibleItemPosition()
                || mSelectedItemPosition > mArtistSongLayout.findLastVisibleItemPosition()) {
            mSelectedItemPosition = mArtistSongLayout.findFirstVisibleItemPosition();
        } else {
            mSelectedItemPosition = mSelectedItemPosition + stepSize;
            if (stepSize > (mArtistSongAlertInfoList.size() - MediaConstants.DIGIT_ONE)) {
                mSelectedItemPosition = mSelectedItemPosition % mArtistSongAlertInfoList.size();
            } else if (mSelectedItemPosition > (mArtistSongAlertInfoList.size()
                    - MediaConstants.DIGIT_ONE)) {
                int value = mSelectedItemPosition - (mArtistSongAlertInfoList.size()
                        - MediaConstants.DIGIT_ONE);
                mSelectedItemPosition = value - MediaConstants.DIGIT_ONE;
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "setPositionUp : Invalid tile position");
            }
        }
    }

    /**
     * @brief Method to update scroll
     */
    private void updateScroll() {
        if (mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
            mSiriusxmArtistSongRecyclerView.scrollToPosition(mSelectedItemPosition);
            updateSelectedListItem(mSelectedItemPosition);
        }
    }

    /**
     * @brief Method to get next enabled artist/song alert item position.
     * @param selectedPos  : Selected item position.
     * @param isNextOrPrev : Flag to check for next or previous item.
     * @return Int         : Returns next enabled tile item position.
     */
    private int getNextOrPrevEnabledItemPosition(int selectedPos, boolean isNextOrPrev) {
        TraceLog.entryLog();
        boolean isValidPosAvailable = false;
        ArtistSongAlertInfo artistSongAlertInfo;
        int validPos = MediaConstants.INVALID_POSITION;
        boolean isItemEnabled = false;
        int listSize = mArtistSongAlertInfoList.size();
        //If tile is disabled, cursor should highlight next enabled item
        mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_ENABLED_ITEM_FLAG,
                isNextOrPrev);
        if (isNextOrPrev) {
            //Next item is to be highlighted.
            for (int i = selectedPos; i < listSize; i++) {
                artistSongAlertInfo = mArtistSongAlertInfoList.get(i);
                isItemEnabled = highlightItem(artistSongAlertInfo, isItemEnabled);
                if (isItemEnabled) {
                    validPos = i;
                    isValidPosAvailable = true;
                    break;
                }
            }
            if (!isValidPosAvailable) {
                for (int i = MediaConstants.CONST_ZERO; i < listSize; i++) {
                    artistSongAlertInfo = mArtistSongAlertInfoList.get(i);
                    isItemEnabled = highlightItem(artistSongAlertInfo, isItemEnabled);
                    if (isItemEnabled) {
                        validPos = i;
                        break;
                    }
                }
            }
        } else {
            //Previous item is to be highlighted.
            if (selectedPos == MediaConstants.CONST_ZERO) {
                selectedPos = mArtistSongAlertInfoList.size() - MediaConstants.DIGIT_ONE;
            }
            for (int i = selectedPos; i >= MediaConstants.CONST_ZERO; i--) {
                artistSongAlertInfo = mArtistSongAlertInfoList.get(i);
                isItemEnabled = highlightItem(artistSongAlertInfo, isItemEnabled);
                if (isItemEnabled) {
                    validPos = i;
                    isValidPosAvailable = true;
                    break;
                }
            }
            if (!isValidPosAvailable) {
                for (int i = mArtistSongAlertInfoList.size() - MediaConstants.DIGIT_ONE;
                     i >= MediaConstants.CONST_ZERO; i--) {
                    artistSongAlertInfo = mArtistSongAlertInfoList.get(i);
                    isItemEnabled = highlightItem(artistSongAlertInfo, isItemEnabled);
                    if (isItemEnabled) {
                        validPos = i;
                        break;
                    }
                }
            }
        }
        TraceLog.exitLog();
        return validPos;
    }

    /**
     * @brief Method to highlight next/previous item.
     * @param artistSongAlertInfo : Instance of ArtistSongAlertInfo.
     * @param isItemEnabled : Parameter to store boolean value for item enabled or not.
     * @return boolean : Flag that shows item enable or not.
     */
    private boolean highlightItem(ArtistSongAlertInfo artistSongAlertInfo, boolean isItemEnabled) {
        if (artistSongAlertInfo.getSongArtistType() == SiriusxmConstants.SongArtistType.ARTIST) {
            isItemEnabled = artistSongAlertInfo.getArtist().isAlertEnabled();
        } else if (artistSongAlertInfo.getSongArtistType() == SiriusxmConstants.SongArtistType.SONG) {
            isItemEnabled = artistSongAlertInfo.getSong().isAlertEnabled();
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_NOT_ARTIST_SONG_NOTIFICATION,
                    "highlightItem : Song or artist notification not enabled");
        }
        return isItemEnabled;
    }

    /**
     * @brief Method to check if total notification list tile is enabled/disabled.
     * @return Boolean: Flag that shows tile is enabled or not.
     */
    private boolean isTileItemEnabled() {
        TraceLog.entryLog();
        boolean isItemEnabled = false;
        for (ArtistSongAlertInfo artistSongAlertInfo: mArtistSongAlertInfoList) {
            if (artistSongAlertInfo.getSongArtistType() == SiriusxmConstants.SongArtistType.ARTIST) {
                isItemEnabled = artistSongAlertInfo.getArtist().isAlertEnabled();
            } else if (artistSongAlertInfo.getSongArtistType() == SiriusxmConstants.SongArtistType.SONG) {
                isItemEnabled = artistSongAlertInfo.getSong().isAlertEnabled();
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_ARTISTSONG_NOTIFICATION_NOT_ARTIST_SONG_NOTIFICATION,
                        "isTileItemEnabled :Notification not enabled");
            }
            if (isItemEnabled) {
                break;
            }
        }
        TraceLog.exitLog();
        return isItemEnabled;
    }

    /**
     * @brief Method to highlight list item in artist and song notification fragment.
     * @param position : position of selected item.
     */
    private void updateSelectedListItem(int position) {
        if (mSiriusxmArtistSongAdapter != null) {
            mSiriusxmArtistSongAdapter.updateSelectedListItem(position);
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        if (mSiriusxmArtistSongNotificationPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_MANAGE_ARTIST_SONG_NOTIFICATION) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_LEFT_STEPSIZE,
                    "onTuneKnobScrolledLeft:" + stepSize);
            changeListItemPositionDown(stepSize);
        } else {
            // Event of scroll left.
            mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_LEFT_STEPSIZE,
                    "Tune knob scroll left action not required:"
                            + mSiriusxmArtistSongNotificationPresenter.getCurrentFragment());
        }
    }

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionDown(int stepSize) {
        if (mArtistSongAlertInfoList != null
                && !mArtistSongAlertInfoList.isEmpty() && mSiriusxmArtistSongAdapter != null) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_LEFT_ITEMENABLE,
                    "changeListItemPositionDown:" + isTileItemEnabled());
            if (isTileItemEnabled()) {
                setPositionDown(stepSize);
                boolean isItemEnabled = false;
                ArtistSongAlertInfo alertInfo = mArtistSongAlertInfoList.get(mSelectedItemPosition);
                if (alertInfo.getSongArtistType() == SiriusxmConstants.SongArtistType.ARTIST) {
                    isItemEnabled = alertInfo.getArtist().isAlertEnabled();
                } else if (alertInfo.getSongArtistType() == SiriusxmConstants.SongArtistType.SONG) {
                    isItemEnabled = alertInfo.getSong().isAlertEnabled();
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_LEFT_ITEMENABLE,
                            "No notification enabled");
                }
                if (!isItemEnabled) {
                    mSelectedItemPosition = getNextOrPrevEnabledItemPosition(mSelectedItemPosition,
                            false);
                }
                mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_LEFT_HIGHLIGHT_POS,
                        "changeListItemPositionDown" + mSelectedItemPosition);
                // Making first time scrolled true.
                mIsFirstTimeScrolled = true;
                mSiriusxmArtistSongRecyclerView.post(this::updateScroll);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_LEFT_HIGHLIGHT_POS,
                    "changeListItemPositionDown :list item selection not updated");
        }
    }

    /**
     * @brief Method to set selected list item position.
     * @param stepSize : Rotated step size of tune knob.
     */
    public void setPositionDown(int stepSize) {
        if (mSelectedItemPosition < mArtistSongLayout.findFirstVisibleItemPosition()
                || mSelectedItemPosition > mArtistSongLayout.findLastVisibleItemPosition()) {
            mSelectedItemPosition = mArtistSongLayout.findLastVisibleItemPosition();
        } else {
            int value = mSelectedItemPosition - stepSize;
            mSelectedItemPosition = value % mArtistSongAlertInfoList.size();
            if (mSelectedItemPosition < MediaConstants.CONST_ZERO) {
                mSelectedItemPosition = mArtistSongAlertInfoList.size() + mSelectedItemPosition;
            }
        }
    }

    /**
     * @brief Touch event of Recyclerview item.
     * @param highlightPosition : Highlight item position.
     */
    public void onTouchEvent(int highlightPosition) {
        if (mArtistSongLayout != null && mSiriusxmArtistSongAdapter != null) {
            View itemView = mArtistSongLayout.findViewByPosition(highlightPosition);
            mSiriusxmArtistSongAdapter.updateHighlight(itemView);
            // Making highlighted item to zero
            mIsFirstTimeScrolled = false;
            // Making highlighted item to zero
            mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_LEFT_HIGHLIGHT_POS,
                    "onTouchEvent :Updating the adapter highlighter is failed");
        }
    }

    /**
     * @brief  Method to get artist and song alerts list.
     * @return List : List of artist and songs.
     */
    public List<ArtistSongAlertInfo> getArtistSongAlertList() {
        return mSiriusxmArtistSongNotificationPresenter.getArtistAndSongAlerts();
    }

    /**
     * @brief Method to set the coaching popup listener for
     * @param artistSongListener : Object of IArtistSongListener.
     */
    public void setCoachingPopupListener(IArtistSongListener artistSongListener) {
        mArtistSongListener = artistSongListener;
    }

    /**
     * @brief Method to remove the coaching pop up.
     */
    public void removeCoachingPopup() {
        TraceLog.entryLog();
        if (mCoachingPopupHandler != null) {
            mCoachingPopupHandler.removeCallbacksAndMessages(null);
        }
        if (mParentListener != null) {
            mParentListener.removeCoachingPopup();
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "removeCoachingPopup null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add/remove scroll bar based on list size.
     */
    private void addOrRemoveScrollBar(int tileNumber) {
        if (mArtistSongAlertInfoList != null) {
            if (mArtistSongAlertInfoList.size() <= tileNumber) {
                mScrollBarContainer.setVisibility(View.GONE);
            } else {
                mScrollBarContainer.setVisibility(View.VISIBLE);
            }
        } else {
            mScrollBarContainer.setVisibility(View.GONE);
            TraceLog.log(Log.INFO, TAG, "Artist song notification list empty");
        }
    }

    /**
     * @brief Method to notify remove list change.
     */
    public void notifyRemoveList() {
        if (getFragmentManager() != null) {
            mSiriusxmArtistSongNotificationPresenter
                    .setCurrentFragment(MediaConstants.FragmentsTag.SXM_NOTIFICATION_FRAGMENT);
            mIsCloseClicked = true;
            getFragmentManager().popBackStack();
            if (mArtistSongListener != null) {
                mArtistSongListener.notifyRemoveList();
            }
        }
    }

    /**
     * @brief Method called when view is loaded.
     */
    @Override
    public void onViewLoaded() {
        TraceLog.entryLog();
        //No logic required
        TraceLog.exitLog();
    }

    /**
     * @brief Method called when view is paused.
     */
    @Override
    public void onViewPaused() {
        TraceLog.entryLog();
        //No logic required
        TraceLog.exitLog();
    }

    /**
     * @brief Interface for removing the coaching popup.
     */
    public interface IArtistSongListener {
        /**
         * @brief This method is invoked when coaching pop up needs to be removed.
         */
        void removeCoachingPopupListener();

        /**
         * @brief Method to notify remove list change.
         */
        void notifyRemoveList();
    }


    /**
     * @brief Method to handle back press action.
     */
    public void manageBackBtnPress() {
        TraceLog.entryLog();
        if (SystemClock.elapsedRealtime() - mTimeTakenLastClick
                < SiriusXmConstants.SIRIUSXM_TIMER_INTERVAL) {
            TraceLog.log(Log.INFO, TAG, "SiriusxmArtistNotificationFragment : return");
            return;
        }
        mTimeTakenLastClick = SystemClock.elapsedRealtime();
        if (getFragmentManager() != null) {
            mSiriusxmArtistSongNotificationPresenter
                    .setCurrentFragment(MediaConstants.FragmentsTag.SXM_NOTIFICATION_FRAGMENT);
            removeCoachingPopup();
            mIsCloseClicked = true;
            getFragmentManager().popBackStack();
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify back press.
     */
    @Override
    public void onBackButtonPressed() {
        TraceLog.entryLog();
        int currentFragment = PopupLifeCycleManager.getInstance().getCurrentFragment();
        if (SIRIUSXM_ARTIST_SONG == currentFragment) {
            if (mNotificationContainer.getVisibility() != View.VISIBLE) {
                manageBackBtnPress();
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_LEFT_HIGHLIGHT_POS,
                    "current fragment is not SiriusXmArtistNotification Fragment.");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to manage hard key subscription.
     */
    private void manageHkSubscription() {
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mBtnBackButton != null
                    && mBtnBackButton.getVisibility() == View.VISIBLE) {
                mSiriusxmArtistSongNotificationPresenter.subscribeHkBackBtn();
                mIsHkRegistered = Boolean.TRUE;
                TraceLog.log(Log.INFO, TAG, "subscribeHKBackBtn called from SiriusxmArtistSongNotificationFragment");
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "manageHkSubscription : mBtnBackButton is NULL");
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_LEFT_HIGHLIGHT_POS,
                    "manageHkSubscription :Screen variant is not 8.4");
        }
    }

    /**
     * @brief Method to manage hard key unsubscription.
     */
    private void manageHkUnsubscription() {
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mBtnBackButton != null
                    && mBtnBackButton.getVisibility() == View.VISIBLE) {
                mSiriusxmArtistSongNotificationPresenter.unsubscribeHkBackBtn();
                mIsHkRegistered = Boolean.FALSE;
                TraceLog.log(Log.INFO, TAG, "UnSubscribeHKBackBtn called from SiriusxmArtistSongNotificationFragment");
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                        "manageHkUnsubscription : mBtnBackButton is NULL");
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_ARTIST_SONG_NOTIFICATION_TUNEKNOB_LEFT_HIGHLIGHT_POS,
                    "manageHkUnsubscription :Screen variant is not 8.4");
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