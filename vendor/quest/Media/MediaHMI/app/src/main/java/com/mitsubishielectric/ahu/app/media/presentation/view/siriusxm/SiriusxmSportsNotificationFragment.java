/**
 * @file        SiriusxmSportsNotificationFragment.java
 * @brief       This file contains the implementation of  siriusxm sports notification fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import static com.mitsubishielectric.ahu.app.media.common.utilities.PopupLifeCycleManager.FragmentId.SIRIUSXM_SPORTS_NOTIFICATION_FRAG;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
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
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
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
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmArtistSongNotificationPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmArtistSongNotificationPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISettingsView;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.adapter.SiriusxmSportsNotificationAdapter;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.resourcefile.ResourceHandler;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.LeagueInfo;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * @brief This file contains the implementation of  siriusxm sports notification fragment.
 */
@SuppressLint("ParcelCreator")
public class SiriusxmSportsNotificationFragment extends MediaBaseFragment implements ListPageScrollerFragment
        .ScrollFragmentInteractionListener, View.OnClickListener, View.OnTouchListener,
        ISiriusxmArtistSongNotificationView, SiriusxmSportsNotificationAdapter.ISiriusxmSportNotificationRemove,
        SiriusxmConfirmationFragment.ItemRemoveClickListener,
        SiriusxmSportsLeagueFragment.ISiriusxmSportsTeamSelection,
        ScrollBarFragment.ScrollFragmentInteractionListener, IPopupLifecycleManager {
    /**
     * Variable to store mParentListener as null.
     */
    private static final String PARENT_LISTENER_NULL = "mParentListener is null";

    /**
     * Variable to store the value for one second.
     */
    private static final long CLICK_TIME_INTERVAL = SiriusXmConstants.SIRIUSXM_LOADING_TIMER;

    /**
     * Variable to store lastly click item time.
     */
    private long mLastClickTime = SiriusXmConstants.CONST_ZERO;

    /**
     * Variable to store lastly click item time.
     */
    private long mTimeTakenLastClick = SiriusxmConstants.ZERO_VALUE;

    /**
     * Variable to store ISiriusxmArtistSongNotificationPresenter.
     */
    private ISiriusxmArtistSongNotificationPresenter mSiriusxmArtistSongNotificationPresenter;

    /**
     * Variable to store ListPageScrollerFragment instance.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Variable to store RecyclerView.
     */
    private FastScrollRecyclerView mSiriusxmSportsRecyclerView;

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
    private SiriusxmSportsNotificationAdapter mSiriusxmSportsNotificationAdapter;

    /**
     * Variable to store position of selected item.
     */
    private int mPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store size of sports alert list.
     */
    private int mSportsAlertListSize;

    /**
     * Variable to store scroll bar container.
     */
    private FrameLayout mScrollBarContainer;

    /**
     * Variable to store notification container.
     */
    private LinearLayout mNotificationContainer;

    /**
     * variable to store scroll layout.
     */
    private LinearLayout mScrollLayout;

    /**
     * Parent listener object of type ISettingsView.
     */
    private ISettingsView mParentListener;

    /**
     * List variable to store sports alert team list
     */
    private List<SportsTeamAlertInfo> mSportsTeamAlertInfo;

    /**
     * Instance of SiriusxmSportsLeagueFragment
     */
    private SiriusxmSportsLeagueFragment mSiriusxmSportsLeagueFragment;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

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
     * Variable to store instance of grid layout manager.
     */
    private GridLayoutManager mSportsAlertListLayout;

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
     * Int Variable to store the displacement value for scroll bar.
     */
    private int mScrollDisplacement;

    /**
     * Variable to store the status fragment closed
     */
    private boolean mIsCloseClicked;

    /**
     * Variable to store the sports team alert enabled or disabled status
     */
    private boolean mIsTileClicked = false;

    /**
     * Variable to store the status fragment initialized.
     */
    private boolean mIsFragmentInitialized = false;

    /**
     * Variable to store SiriusxmConfirmationFragment instance.
     */
    private SiriusxmConfirmationFragment mSiriusxmConfirmationFragment;

    /**
     * Variable to store main layout container.
     */
    private RelativeLayout mRelativeLayout;

    /**
     * Variable to store close button.
     */
    private RelativeLayout mBtnBackButton;

    /**
     * Variable to store coaching popup handler.
     */
    private Handler mCoachingPopupHandler;

    /**
     * Variable to set Add button text.
     */
    private String mAddButtonText;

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
     * @brief Constructor for SiriusxmSportsNotificationFragment.
     */
    public SiriusxmSportsNotificationFragment() {
        mSiriusxmArtistSongNotificationPresenter = new SiriusxmArtistSongNotificationPresenterImpl(this);
        initBaseFragment(mSiriusxmArtistSongNotificationPresenter);
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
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
        View view = inflater.inflate(R.layout.fragment_siriusxm_artist_song_notification,
                container, false);
        //Method to set current fragment in Lifecycle manager.
        PopupLifeCycleManager.getInstance().setCurrentFragment(PopupLifeCycleManager
                .FragmentId.SIRIUSXM_SPORTS_NOTIFICATION_FRAG);
        mContext = view.getContext();
        mIsFragmentInitialized = true;
        mSiriusxmCommonViewUpdate = new SiriusxmCommonViewUpdate();
        mSportsTeamAlertInfo = new ArrayList<>();
        initView(view);
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext)) && getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(MediaFragment.class.getSimpleName());
            if (fragment instanceof MediaFragment) {
                ((MediaFragment) fragment).showHideMediaTab(false);
            }
        }
        addCoachingPopup();
        return view;
    }

    /**
     * @brief Method to initialise components.
     * @param view : Object of View.
     */
    private void initView(View view) {
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            mNotificationContainer = view.findViewById(R.id.linear_layout_no_notifications_container);
        }
        mTextHeader = view.findViewById(R.id.text_settings_item_title);
        mSiriusxmSportsRecyclerView = view.findViewById(R.id.recycler_view_siriusxm_arist_song_notification);
        mScrollLayout = view.findViewById(R.id.linear_layout_scroll_view_container_artist_song);
        mScrollBarContainer = view.findViewById(R.id.frame_layout_scroll_bar_siriusxm_settings);
        mRelativeLayout = view.findViewById(R.id.relative_layout_artist_song_container);
        mBtnBackButton = view.findViewById(R.id.relative_layout_back_button);
        mTextHeader.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        mAddButtonText = MediaUtils.getStringResource(mContext, hmi.common.resources
                .R.string.siriusxm_settings_list_manage_sports_notifications_add_button);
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
        mSiriusxmArtistSongNotificationPresenter
                .setCurrentFragment(MediaConstants.FragmentsTag.SXM_SPORTS_NOTIFICATION_FRAGMENT);
        PopupLifeCycleManager.getInstance().setCurrentFragment(
                PopupLifeCycleManager.FragmentId.SIRIUSXM_SPORTS_NOTIFICATION_FRAG);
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
     * @brief Fragment lifecycle method onDestroy.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        if (mCoachingPopupHandler != null) {
            mCoachingPopupHandler.removeCallbacksAndMessages(null);
        }
        if (mParentListener != null) {
            mParentListener.removeCoachingPopup();
        }
        if (mSiriusxmSportsRecyclerView != null) {
            if (mGlobalLayoutListener != null) {
                if (mSiriusxmCommonViewUpdate != null) {
                    mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(mGlobalLayoutListener,
                            mSiriusxmSportsRecyclerView);
                    mSiriusxmCommonViewUpdate = null;
                }
            }
            if (mScrollListener != null) {
                mSiriusxmSportsRecyclerView.removeOnScrollListener(mScrollListener);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Called immediately after onCreateView.
     * @param view : Object of LayoutInflater.
     * @param savedInstanceState : Object of Bundle.
     */
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mSportsAlertListLayout = new GridLayoutManager(getContext(), MediaConstants.CONST_TWO);
        mSiriusxmSportsRecyclerView.setLayoutManager(mSportsAlertListLayout);
        mSiriusxmSportsRecyclerView.setOnTouchListener(this);
        mSiriusxmSportsRecyclerView.smoothScrollToPosition(MediaConstants.CONST_ZERO);
        mBounceViewListener = BounceViewHelper.addRecyclerView(mSiriusxmSportsRecyclerView, false);

        mSiriusxmSportsNotificationAdapter = new SiriusxmSportsNotificationAdapter(getContext(),
                mSportsTeamAlertInfo, this);
        mSiriusxmSportsRecyclerView.setAdapter(mSiriusxmSportsNotificationAdapter);
        mSiriusxmSportsNotificationAdapter.setSiriusxmSportsRemove(this);

        // Calling sports notification list api
        getAllSportsFavAlerts();
        mTextHeader.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_sports_notification_text));
        initializeScrollBar();
        mBtnBackButton.setOnClickListener(this);
        mRelativeLayout.setOnClickListener(this);
    }

    /**
     * @brief Method handles the scroll operations done from scroll bar.
     * @param position : Scroll bar scroll position.
     */
    @Override
    public void onScrollDone(int position) {
        TraceLog.entryLog();
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            if (isAdded()) {
                if (mSportsAlertListLayout.findLastVisibleItemPosition()
                        - mSportsAlertListLayout.findFirstVisibleItemPosition()
                        == mSiriusxmSportsRecyclerView.getAdapter().getItemCount() - MediaConstants.CONST_ONE) {
                    mSiriusxmSportsRecyclerView.smoothScrollToPosition(position);
                } else {
                    mSiriusxmSportsRecyclerView.scrollToPosition(position);
                }
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_SCROLL_DONE);
            } else {
                TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_SCROLL_DONE,
                        "SportsNotificationFragment not attached");
            }
        } else {
            mSiriusxmSportsRecyclerView.stopScroll();
            mSiriusxmSportsRecyclerView.scrollBy(MediaConstants.CONST_ZERO, position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to handle click event.
     * @param view : Which is indicate the click item view.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_CLICK);
        if (view.getId() == R.id.relative_layout_back_button) {
            manageBackBtnPress();
            PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.APPEARING);
            PopupLifeCycleManager.getInstance().unRegister(this);
            mRegisterStatus = false;
            TraceLog.log(Log.INFO, TAG,
                    String.format("notifyViewChange has called from %s with visibility",
                            this.getClass().getName(), MediaConstants.View.APPEARING));
        } else if (view.getId() == R.id.relative_layout_artist_song_container
                || view.getId() == R.id.recycler_view_siriusxm_arist_song_notification) {
            if (mSiriusxmSportsNotificationAdapter != null
                    && mSiriusxmSportsNotificationAdapter.getPosition() != MediaConstants.INVALID_POSITION) {
                mPosition = mSiriusxmSportsNotificationAdapter.getPosition();
                mSiriusxmSportsNotificationAdapter.removeItemSelection(mPosition);
            }
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Click event not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to get the value from ResourceHandler.
     * @param  resourceName : Resource name.
     * @return String : Resource string.
     */
    @NonNull
    private String getResourceString(String resourceName) {
        TraceLog.entryLog();
        String text = "";
        try {
            text = ResourceHandler.getString(mContext, resourceName);
        } catch (PackageManager.NameNotFoundException nameException) {
            mLogUtility.warn(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT_GET_RESOURCE_STRING_EXCEPTION,
                    nameException.getMessage());
            TraceLog.exceptionLog(MediaConstants.NAME_NOT_FOUND_EXCEPTION, nameException);
        }
        TraceLog.exitLog();
        return text;
    }

    /**
     * @brief Method is invoked when an item is removed from the list.
     * @param sportsTeamAlertInfo : Current item of SportsTeamAlertInfo.
     * @param index     : Index of the item.
     */
    @Override
    public void onSiriuxmSportsNotificationRemove(SportsTeamAlertInfo sportsTeamAlertInfo,
                                                  int index) {
        if (getFragmentManager() != null) {
            mSiriusxmConfirmationFragment = SiriusxmConfirmationFragment
                    .initSiriusxmConfirmationFragment(sportsTeamAlertInfo, index, getFragmentManager(),
                            SiriusxmSportsNotificationFragment.this);
        }
    }

    /**
     * @brief This method is called when the adapter is empty.
     * @param status : True if empty or false if not.
     */
    @Override
    public void onItemEmpty(boolean status) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_ITEM_EMPTY);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is invoked when the add button is pressed.
     */
    @Override
    public void onItemAdd() {
        TraceLog.entryLog();
        if (System.currentTimeMillis() - mLastClickTime <= CLICK_TIME_INTERVAL) {
            return;
        }
        mLastClickTime = System.currentTimeMillis();
        if (getFragmentManager() != null) {
            PopupLifeCycleManager.getInstance().register(this);
            initSiriusxmSportsLeagueFragment(getFragmentManager(), this);
            if (mParentListener != null) {
                mParentListener.setCurrentFragment(MediaConstants.FragmentsTag.SXM_SPORTS_LEAGUE_FRAGMENT);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is used to show the confirmation dialog.
     * @param  fragmentManager : Fragment Manager.
     */
    public void initSiriusxmSportsLeagueFragment(
            FragmentManager fragmentManager,
            SiriusxmSportsLeagueFragment.ISiriusxmSportsTeamSelection clickTeamListener) {
        TraceLog.entryLog();
        mSiriusxmSportsLeagueFragment =
                (SiriusxmSportsLeagueFragment) fragmentManager.findFragmentByTag(SiriusXmConstants
                        .SIRIUSXM_SPORTS_LEAGUE);
        if (mSiriusxmSportsLeagueFragment == null) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_INIT_SPORTS_LEAGUE_FRAGMENT);
            TraceLog.log(Log.INFO, TAG, "initSiriusxmSportsLeagueFragment");
            Bundle bundle = new Bundle();
            bundle.putParcelable(MediaConstants.ITEM_REMOVE_CLICK_LISTENER, clickTeamListener);
            mSiriusxmSportsLeagueFragment = new SiriusxmSportsLeagueFragment();
            mSiriusxmSportsLeagueFragment.setArguments(bundle);
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            mSiriusxmSportsLeagueFragment.show(fragmentTransaction, SiriusXmConstants.SIRIUSXM_SPORTS_LEAGUE);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_INIT_SPORTS_LEAGUE_FRAGMENT_FAILED);
            TraceLog.log(Log.INFO, TAG, "SiriusxmSportsLeagueFragment failed to initialize");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to disable add button.
     */
    public void onAddDisable() {
        // Currently implementation not required.
    }

    /**
     * @brief Method to get parking  status.
     */
    public int getParkingStatus(int judgementType) {
        int state = MediaConstants.CONST_ZERO;
        if (mParentListener != null) {
            state = mParentListener.getParkingStatus(judgementType);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_INIT_SPORTS_LEAGUE_FRAGMENT,
                    "getParkingStatus :PARENT_LISTENER_NULL");
        }
        return state;
    }


    /**
     * @brief Method to remove an item from the adapter.
     * @param position : Position of the selected item.
     * @param teamId : Id of the team.
     * @param leagueId : Id of the league.
     */
    @Override
    public void itemRemove(int position, int teamId, int leagueId) {
        if (mSiriusxmSportsNotificationAdapter != null) {
            mSiriusxmSportsNotificationAdapter.removeItem(position);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_INIT_SPORTS_LEAGUE_FRAGMENT,
                    "itemRemove :mSiriusxmSportsNotificationAdapter is null");
        }
        if (mParentListener != null) {
            int status = mParentListener.removeSportsTeamAlert(teamId, leagueId,
                    MediaConstants.INVALID_POSITION);
            if (status == SiriusxmConstants.RemoveTeam.RESULT_SUCCESS
                    && mSiriusxmSportsNotificationAdapter != null) {
                int currentFavListSize = ServiceInterfaceManager.getInstance()
                        .getSiriusHmiData().getCurrentSportsAlertListSize();
                if (currentFavListSize > SiriusXmConstants.CONST_ZERO) {
                    ServiceInterfaceManager.getInstance().getSiriusHmiData()
                            .setCurrentSportsAlertListSize(currentFavListSize - SiriusXmConstants.CONST_ONE);
                }
                mSiriusxmSportsNotificationAdapter.removeItemSuccess(position);
                if (mSportsTeamAlertInfo != null) {
                    SiriusxmUtils.checkAndHideScrollBar(mContext,
                            mSportsTeamAlertInfo.size(), mScrollLayout, mSiriusxmSportsRecyclerView);
                }
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_INIT_SPORTS_LEAGUE_FRAGMENT, "itemRemove :PARENT_LISTENER_NULL");
        }

    }

    /**
     * @brief Method to remove the selection from the adapter.
     * @param position : Position of the selected item.
     */
    @Override
    public void itemRemoveSelection(int position) {
        mSiriusxmSportsNotificationAdapter.removeItemSelection(position);
    }

    /**
     * @brief Callback method for Parcelable.
     *        Implementation not needed.
     */
    @Override
    public int describeContents() {
        return MediaConstants.CONST_ZERO;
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
            if ((view.getId() == R.id.relative_layout_artist_song_container || (view.getId()
                    == R.id.recycler_view_siriusxm_arist_song_notification))
                    && mSiriusxmSportsNotificationAdapter != null) {
                mPosition = mSiriusxmSportsNotificationAdapter.getPosition();
                if (mPosition != MediaConstants.INVALID_POSITION) {
                    mSiriusxmSportsNotificationAdapter.removeItemSelection(mPosition);
                }
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT_ON_TOUCH_NOT_HANDLED);
            }
        }
        return mBounceViewListener.onTouchView(view, motionEvent);
    }

    /**
     * @brief Method to add Team for notification
     * @param sportsTeamAlertInfo : selected team info.
     * @param position : selected position
     */
    @Override
    public void onClickTeam(SportsTeamAlertInfo sportsTeamAlertInfo, int position) {
        if (mParentListener != null) {
            mParentListener.addNewSportsTeamAlerts(sportsTeamAlertInfo, position);
        }
        mSiriusxmSportsNotificationAdapter.itemChanged(sportsTeamAlertInfo);
    }

    /**
     * @brief Method to remove team from notification.
     * @param teamId    : Id of the team.
     * @param leagueId  : Id of the league.
     * @param position  : Selected position.
     */
    @Override
    public void removeTeamForNotification(int teamId, int leagueId, int position) {
        TraceLog.entryLog();
        if (mParentListener != null) {
            mParentListener.removeSportsTeamAlert(teamId, leagueId, position);
        }
        TraceLog.exitLog();
    }

    /**
     *@brief Method to get sports league list.
     */
    @Override
    public void getSportsLeagueList() {
        TraceLog.entryLog();
        if (mParentListener != null) {
            mParentListener.getSportsLeagueList();
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_INIT_SPORTS_LEAGUE_FRAGMENT,
                    "getSportsLeagueList :PARENT_LISTENER_NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method for getting league team list.
     * @param leagueId : Id of selected league.
     */
    @Override
    public void getSportsLeagueTeamList(int leagueId) {
        TraceLog.entryLog();
        if (mParentListener != null) {
            mParentListener.getSportsLeagueTeamList(leagueId);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_INIT_SPORTS_LEAGUE_FRAGMENT,
                    "getSportsLeagueTeamList :PARENT_LISTENER_NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is used to identify league fragment is dismissed.
     * @param isClicked : league close button click status.
     */
    @Override
    public void leagueDismissed(boolean isClicked) {
        TraceLog.entryLog();
        if (mParentListener != null) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "LeagueDismissed" + isClicked);
            mParentListener.getSportsAlerts();
            if (isClicked) {
                addCoachingPopup();
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_INIT_SPORTS_LEAGUE_FRAGMENT,
                    "leagueDismissed :PARENT_LISTENER_NULL");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method will disable or enable the alert at the specified index.
     * @param  teamId : Id of team.
     * @param  leagueId : League Id.
     * @return int : Status of the api call will be returned.
     */
    public int enableOrDisableSportsAlert(int teamId, int leagueId) {
        mIsTileClicked = true;
        int alertStatus = MediaConstants.CONST_ZERO;
        if (mParentListener != null) {
            alertStatus = mParentListener.enableOrDisableTeamSportsAlerts(teamId, leagueId);
        }
        return alertStatus;
    }

    /**
     * @brief Method to notify siriusxm notification fragment selected.
     */
    public void onPageSelected() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT,
                "onPageSelected is called");
        if (mSiriusxmArtistSongNotificationPresenter != null) {
            mSiriusxmArtistSongNotificationPresenter
                    .setCurrentFragment(MediaConstants.FragmentsTag.SXM_SPORTS_NOTIFICATION_FRAGMENT);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Current Fragment : "
                    + MediaConstants.FragmentsTag.SXM_SPORTS_NOTIFICATION_FRAGMENT);
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG,
                    "SiriusxmArtistSongNotificationPresenter is null ");
        }
        getAllSportsFavAlerts();
        // Removing the highlighted position
        updateSelectedListItem(MediaConstants.INVALID_POSITION);
        // Making first time scrolled false.
        mIsFirstTimeScrolled = false;
        // Making highlighted item to zero
        mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify siriusxm sports notification fragment unselected.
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
     * @brief This method will notify the team list having sports alert.
     * @param sportsTeamlist : List of team having sports alerts.
     */
    public void onNotifyFavouriteSportsTeamList(List<SportsTeamAlertInfo> sportsTeamlist) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT,
                "onNotifyFavouriteSportsTeamList method called");
        if (sportsTeamlist != null) {
            mSportsTeamAlertInfo = ((List) ((ArrayList) sportsTeamlist).clone());
            mSportsAlertListSize = sportsTeamlist.size();
            TraceLog.log(Log.INFO, MediaConstants.TAG, "onNotifyFavouriteSportsTeamList" + mSportsAlertListSize);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "onNotifyFavouriteSportsTeamList" + sportsTeamlist);
            ServiceInterfaceManager.getInstance().getSiriusHmiData()
                    .setCurrentSportsAlertListSize(mSportsAlertListSize);
            SportsTeamAlertInfo sportsTeamAlertInfo = new SportsTeamAlertInfo();
            sportsTeamAlertInfo.setName((String) mContext.getResources()
                    .getText(hmi.common.resources.R.string
                            .siriusxm_settings_list_manage_sports_notifications_add_button));
            mSportsTeamAlertInfo.add(sportsTeamAlertInfo);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT,
                    "onNotifyFavouriteSportsTeamList :after list added add button" + mSportsTeamAlertInfo.size());
            setAdapter(mSportsTeamAlertInfo);
            if (!mIsTileClicked) {
                if (mIsFragmentInitialized) {
                    mSiriusxmSportsRecyclerView.scrollToPosition(MediaConstants.CONST_ZERO);
                    mIsFragmentInitialized = false;
                } else {
                    mSiriusxmSportsRecyclerView.scrollToPosition(mSportsAlertListSize);
                }
            } else {
                mIsTileClicked = false;
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT,
                    "onNotifyFavouriteSportsTeamList :sportsTeamlist is null");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will notify the list of leagues
     * @param list : Sports league list
     */
    public void onNotifySportsLeagueList(List<LeagueInfo> list) {
        TraceLog.entryLog();
        if (list != null) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "onNotifySportsLeagueList" + list.size());
            mSiriusxmSportsLeagueFragment.setLeagueList(list);
            SiriusxmUtils.checkAndHideScrollBar(mContext, list.size(),
                    mScrollLayout, mSiriusxmSportsRecyclerView);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method will gives parking status
     * @param judgementType : judgement type
     * @param judgementState : judgement state
     */
    public void onNotifyParkingStatus(int judgementType, int judgementState) {
        mSiriusxmSportsNotificationAdapter.setParkingStatus(judgementType, judgementState);
    }

    /**
     * @brief This method will notify the list of team for a particular league.
     * @param list : League team list
     * @param leagueId :Id of a league
     */
    public void onNotifySportsTeamListForLeague(int leagueId, List<SportsTeamAlertInfo> list) {
        mSiriusxmSportsLeagueFragment.setTeamForLeague(leagueId, list, mSportsAlertListSize);
    }

    /**
     * @brief This method for setting adapter
     * @param sportsTeamAlertInfoList : list of team having sports alerts.
     */
    public void setAdapter(List<SportsTeamAlertInfo> sportsTeamAlertInfoList) {
        TraceLog.entryLog();
        if (sportsTeamAlertInfoList != null) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT,
                    "setAdapter :sportsTeamAlertInfoList size" + sportsTeamAlertInfoList.size());
            mSiriusxmSportsNotificationAdapter.updateAdapter(sportsTeamAlertInfoList);
            SiriusxmUtils.checkAndHideScrollBar(mContext, sportsTeamAlertInfoList.size(),
                    mScrollLayout, mSiriusxmSportsRecyclerView);
        }
        if (sportsTeamAlertInfoList != null && sportsTeamAlertInfoList.size() > MediaConstants.DIGIT_ZERO) {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT,
                    "sportsTeamAlertInfoList is greater than zero");
            mSiriusxmSportsRecyclerView.setVisibility(View.VISIBLE);
            mScrollBarContainer.setVisibility(View.VISIBLE);
            if ((MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext))) {
                mNotificationContainer.setVisibility(View.GONE);
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT,
                    "sportsTeamAlertInfoList is equal to zero");
            mSiriusxmSportsRecyclerView.setVisibility(View.GONE);
            mScrollBarContainer.setVisibility(View.GONE);
            if ((MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext))) {
                mNotificationContainer.setVisibility(View.VISIBLE);
            }
        }

        // Vertical ScrollBar initialization.
        mGlobalLayoutListener = () -> {
            if ((MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext))) {
                int initialPosition = mSiriusxmSportsRecyclerView.computeVerticalScrollOffset();
                initializeScroll(initialPosition); // Sonarqube bugfix
            } else {
                if (getContext() != null && mSiriusxmSportsRecyclerView != null) {
                    mListPageScrollerFragment.initialize(mSiriusxmSportsRecyclerView.getHeight());
                }
            }
            if (mSiriusxmSportsRecyclerView != null && mSiriusxmCommonViewUpdate != null) {
                mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(mGlobalLayoutListener,
                        mSiriusxmSportsRecyclerView);
            }
        };
        if (mSiriusxmCommonViewUpdate != null) {
            mSiriusxmCommonViewUpdate.registerGlobalLayoutListener(mGlobalLayoutListener,
                    mSiriusxmSportsRecyclerView);
        }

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
                if (isAdded()) {
                    super.onScrolled(recyclerView, displacementHorizontal, displacementVertical);
                    updateVisibility(); // Sonarqube bugfix
                } else {
                    TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
                    mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_NOT_ATTACHED_LOAD);
                }
            }
        };
        mSiriusxmSportsRecyclerView.addOnScrollListener(mScrollListener);
        TraceLog.exitLog();
    }

    /**
     * @brief  Method to initialize scroll bar
     * @param position : Initial position
     */
    private void initializeScroll(int position) {
        if (mScrollDisplacement > MediaConstants.CONST_ZERO) {
            mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT,
                    mScrollDisplacement, mSiriusxmSportsRecyclerView);
        } else {
            mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT, position,
                    mSiriusxmSportsRecyclerView);
            mScrollDisplacement = position;
        }
    }

    /**
     * @brief Method to update the visibility of scroll
     */
    private void updateVisibility() {
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {
            if (mSiriusxmSportsNotificationAdapter != null) {
                mScrollDisplacement = mScroll.onScrollComplete(mSiriusxmSportsRecyclerView);
                mScroll.updateUpDownVisibility(mSportsAlertListLayout,
                        mSiriusxmSportsNotificationAdapter.getItemCount());
            }
        } else {
            if (isAdded() && isVisible() && mSiriusxmSportsNotificationAdapter != null) {
                mListPageScrollerFragment.updateUpDownVisibility((LinearLayoutManager)
                                mSiriusxmSportsRecyclerView.getLayoutManager(),
                        mSiriusxmSportsNotificationAdapter.getItemCount());
            }
        }
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {

        if (mParentListener != null) {
            if (mIsFirstTimeScrolled && mParentListener.getCurrentFragment()
                    == MediaConstants.FragmentsTag.SXM_SPORTS_NOTIFICATION_FRAGMENT) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_TUNEKNOB_BROWSEENTER_ENTRY);
                //Item selection
                if (mSportsAlertListLayout != null && mSelectedItemPosition != SiriusxmConstants.INVALID_VALUE) {
                    View itemView = mSportsAlertListLayout.findViewByPosition(mSelectedItemPosition);
                    FrameLayout rootView = itemView.findViewById(R.id.frame_layout_artist_song_container);
                    rootView.performClick();
                    rootView.setPressed(true);
                    new Handler().postDelayed(() -> rootView.setPressed(false), 100);
                    if (mSiriusxmSportsNotificationAdapter != null) {
                        mSiriusxmSportsNotificationAdapter.updateHighlight(itemView);
                    }
                }
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Listener of tune knob browse enter pressed error");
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
        if (mParentListener != null) {
            if (mParentListener.getCurrentFragment()
                    == MediaConstants.FragmentsTag.SXM_SPORTS_NOTIFICATION_FRAGMENT) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_TUNEKNOB_RIGHT_STEPSIZE,
                        stepSize);
                TraceLog.log(Log.INFO, TAG, "tuneright stepsize:" + stepSize);
                // Change the selected list item position up.
                changeListItemPositionUp(stepSize);
            } else {
                // Event of scroll right.
                TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action not required:"
                        + mParentListener.getCurrentFragment());
            }
        }
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionUp(int stepSize) {
        if (mSportsTeamAlertInfo != null
                && !mSportsTeamAlertInfo.isEmpty() && mSiriusxmSportsNotificationAdapter != null) {
            TraceLog.log(Log.INFO, TAG, "Sports list size:" + mSportsTeamAlertInfo.size());
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_TUNEKNOB,
                    "Sports list size:" +  mSportsTeamAlertInfo.size());
            int mListSize = mSportsTeamAlertInfo.size() - MediaConstants.DIGIT_ONE;
            if (mSelectedItemPosition < mSportsAlertListLayout.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mSportsAlertListLayout.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mSportsAlertListLayout.findFirstVisibleItemPosition();
                TraceLog.log(Log.INFO, TAG, "Tuneright findFirstVisibleItemPosition:"
                        + mSelectedItemPosition);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_TUNEKNOB,
                        "Tuneright findFirstVisibleItemPosition:" +  mSelectedItemPosition);
            } else {
                int value = mSelectedItemPosition + stepSize;
                TraceLog.log(Log.INFO, TAG, "Tuneright pos after add:"
                        + value);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_TUNEKNOB,
                        "Tuneright pos after add:" +  value);
                if (stepSize > mListSize) {
                    mSelectedItemPosition = value % mSportsTeamAlertInfo.size();
                } else if (value > mListSize) {
                    int position = value - mListSize;
                    mSelectedItemPosition = position - MediaConstants.DIGIT_ONE;
                } else {
                    mSelectedItemPosition = value;
                    TraceLog.log(Log.INFO, TAG, "Invalid list position");
                }
            }
            SportsTeamAlertInfo sportsTeamAlertInfo = mSportsTeamAlertInfo.get(mSelectedItemPosition);
            TraceLog.log(Log.INFO, TAG, "changeListItemPositionUp sportsTeamAlertInfo.getName()"
                    + sportsTeamAlertInfo.getName() + ",sportsTeamAlertInfo.isFlashEnabled()"
                    + sportsTeamAlertInfo.isFlashEnabled() + ",Addbtn text: " + mAddButtonText);
            if (!sportsTeamAlertInfo.isFlashEnabled() && !(sportsTeamAlertInfo.getName()
                    .equals(mAddButtonText))) {
                mSelectedItemPosition = getNextOrPrevEnabledItemPosition(mSelectedItemPosition,
                        true);
                TraceLog.log(Log.INFO, TAG, "Tune right nextprev selectedpos:"
                        + mSelectedItemPosition);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_TUNEKNOB,
                        "Tune right nextprev selectedpos:" +  mSelectedItemPosition);
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_TUNEKNOB_RIGHT_HIGHLIGHT_POS,
                    "changeListItemPositionUp" + mSelectedItemPosition);
            TraceLog.log(Log.INFO, TAG, "Tune right final selectedpos:"
                    + mSelectedItemPosition);
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mSiriusxmSportsRecyclerView.post(this::updateScroll); // Sonarqube bugfix
        } else {
            TraceLog.log(Log.INFO, TAG, "list item selection not updated");
        }
    }

    /**
     * @brief Method to update scroll
     */
    private void updateScroll() {
        if (mSelectedItemPosition != MediaConstants.INVALID_POSITION) {
            mSiriusxmSportsRecyclerView.scrollToPosition(mSelectedItemPosition);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_TUNEKNOB_RIGHT_HIGHLIGHT_POS,
                    "updateScroll" + mSelectedItemPosition);
            TraceLog.log(Log.INFO, TAG, "updateScroll scrollToPos:updateScroll"
                    + mSelectedItemPosition);
            updateSelectedListItem(mSelectedItemPosition);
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
            mSiriusxmSportsRecyclerView.setFastScrollEnabled(false);
            mSiriusxmSportsRecyclerView.setVerticalScrollBarEnabled(false);
        } else {
            mListPageScrollerFragment = new ListPageScrollerFragment();
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_scroll_bar_siriusxm_settings,
                    mListPageScrollerFragment);
            fragmentTransaction.commitAllowingStateLoss();
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
        }
    }

    /**
     * @brief Method to get next enabled sports alert item position.
     * @param selectedPos  : Selected item position.
     * @param isNextOrPrev : Flag to check for next or previous item.
     * @return Int         : Returns next enabled tile item position.
     */
    private int getNextOrPrevEnabledItemPosition(int selectedPos, boolean isNextOrPrev) {
        TraceLog.entryLog();
        SportsTeamAlertInfo sportsTeamAlertInfo;
        int validPos = MediaConstants.INVALID_POSITION;
        boolean isValidPosAvailable = false;
        int listSize = mSportsTeamAlertInfo.size();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_TUNEKNOB_ENABLED_ITEM_FLAG,
                isNextOrPrev);
        TraceLog.log(Log.INFO, TAG, "selectedPos" + selectedPos);
        TraceLog.log(Log.INFO, TAG, "Add button getString: " + mAddButtonText);
        //If tile is disabled, cursor should highlight next enabled item
        if (isNextOrPrev) {
            //Next item is to be highlighted.
            for (int i = selectedPos; i < listSize; i++) {
                sportsTeamAlertInfo = mSportsTeamAlertInfo.get(i);
                TraceLog.log(Log.INFO, TAG, "isNext sportsTeamAlertInfo.getName()"
                        + sportsTeamAlertInfo.getName() + ",sportsTeamAlertInfo.isFlashEnabled()"
                        + sportsTeamAlertInfo.isFlashEnabled());
                if (sportsTeamAlertInfo.isFlashEnabled() || (sportsTeamAlertInfo.getName()
                        .equals(mAddButtonText))) {
                    validPos = i;
                    isValidPosAvailable = true;
                    break;
                }
            }
            if (!isValidPosAvailable) {
                for (int i = MediaConstants.CONST_ZERO; i < listSize; i++) {
                    sportsTeamAlertInfo = mSportsTeamAlertInfo.get(i);
                    if (sportsTeamAlertInfo.isFlashEnabled() || (sportsTeamAlertInfo.getName()
                            .equals(getResourceString(MediaUtils.getStringResource(mContext, hmi.common.resources
                                    .R.string.siriusxm_settings_list_manage_sports_notifications_add_button))))) {
                        validPos = i;
                        break;
                    }
                }
            }
        } else {
            //Previous item is to be highlighted.
            for (int i = selectedPos; i >= MediaConstants.CONST_ZERO; i--) {
                sportsTeamAlertInfo = mSportsTeamAlertInfo.get(i);
                TraceLog.log(Log.INFO, TAG, "isPrev sportsTeamAlertInfo.getName()"
                        + sportsTeamAlertInfo.getName() + ",sportsTeamAlertInfo.isFlashEnabled()"
                        + sportsTeamAlertInfo.isFlashEnabled());
                if (sportsTeamAlertInfo.isFlashEnabled() || (sportsTeamAlertInfo.getName()
                        .equals(mAddButtonText))) {
                    validPos = i;
                    isValidPosAvailable = true;
                    break;
                }
            }
            if (!isValidPosAvailable) {
                for (int i = mSportsTeamAlertInfo.size() - MediaConstants.DIGIT_ONE;
                     i >= MediaConstants.CONST_ZERO; i--) {
                    sportsTeamAlertInfo = mSportsTeamAlertInfo.get(i);
                    if (sportsTeamAlertInfo.isFlashEnabled() || (sportsTeamAlertInfo.getName()
                            .equals(getResourceString(MediaUtils.getStringResource(mContext, hmi.common.resources
                                    .R.string.siriusxm_settings_list_manage_sports_notifications_add_button))))) {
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
     * @brief Method to highlight list item in notification fragment.
     * @param position : position of selected item.
     */
    private void updateSelectedListItem(int position) {
        if (mSiriusxmSportsNotificationAdapter != null) {
            mSiriusxmSportsNotificationAdapter.updateSelectedListItem(position);
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        if (mParentListener != null) {
            if (mParentListener.getCurrentFragment()
                    == MediaConstants.FragmentsTag.SXM_SPORTS_NOTIFICATION_FRAGMENT) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_TUNEKNOB_LEFT_STEPSIZE, stepSize);
                TraceLog.log(Log.INFO, TAG, "tuneleft stepsize:"
                        + stepSize);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_TUNEKNOB,
                        "tuneleft stepsize:" + stepSize);
                changeListItemPositionDown(stepSize);
            } else {
                // Event of scroll left.
                TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action not required:"
                        + mParentListener.getCurrentFragment());
            }
        }
    }

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionDown(int stepSize) {
        if (mSportsTeamAlertInfo != null
                && !mSportsTeamAlertInfo.isEmpty() && mSiriusxmSportsNotificationAdapter != null) {
            if (mSelectedItemPosition < mSportsAlertListLayout.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mSportsAlertListLayout.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mSportsAlertListLayout.findLastVisibleItemPosition();
                TraceLog.log(Log.INFO, TAG,
                        "changeListItemPositionDown:tuneleft findLastVisibleItemPosition:"
                        + mSelectedItemPosition);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_TUNEKNOB,
                        "changeListItemPositionDown tuneleft findLastVisibleItemPosition:"
                                +  mSelectedItemPosition);
            } else {
                int value = mSelectedItemPosition - stepSize;
                TraceLog.log(Log.INFO, TAG,
                        "changeListItemPositionDown:Tuneleft after subtract:"
                                + value);
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_TUNEKNOB,
                        "changeListItemPositionDown Tuneleft after subtract:"
                                +  value);
                mSelectedItemPosition = value % mSportsTeamAlertInfo.size();
                if (mSelectedItemPosition < MediaConstants.CONST_ZERO) {
                    mSelectedItemPosition = mSportsTeamAlertInfo.size() + mSelectedItemPosition;
                }
            }
            SportsTeamAlertInfo sportsTeamAlertInfo = mSportsTeamAlertInfo.get(mSelectedItemPosition);
            TraceLog.log(Log.INFO, TAG, "changeListItemPositionDown sportsTeamAlertInfo.getName()"
                    + sportsTeamAlertInfo.getName() + ",sportsTeamAlertInfo.isFlashEnabled()"
                    + sportsTeamAlertInfo.isFlashEnabled() + ",Addbtn text: " + mAddButtonText);
            if (!sportsTeamAlertInfo.isFlashEnabled() && !(sportsTeamAlertInfo.getName()
                    .equals(mAddButtonText))) {
                mSelectedItemPosition = getNextOrPrevEnabledItemPosition(mSelectedItemPosition,
                        false);
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_TUNEKNOB_LEFT_HIGHLIGHT_POS,
                    mSelectedItemPosition);
            TraceLog.log(Log.INFO, TAG,
                    "changeListItemPositionDown:tuneleft final selectedpos:"
                            + mSelectedItemPosition);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_TUNEKNOB,
                    "changeListItemPositionDown tuneleft final selectedpos:"
                            +  mSelectedItemPosition);
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mSiriusxmSportsRecyclerView.post(this::updateScroll); // Sonarqube bugfix
        } else {
            TraceLog.log(Log.INFO, TAG, "list item selection not updated");
        }
    }

    /**
     * @brief Touch event of Recyclerview item.
     * @param highlightPosition : Highlight item position.
     */
    public void onTouchEvent(int highlightPosition) {
        if (mSportsAlertListLayout != null && mSiriusxmSportsNotificationAdapter != null) {
            View itemView = mSportsAlertListLayout.findViewByPosition(highlightPosition);
            mSiriusxmSportsNotificationAdapter.updateHighlight(itemView);
            // Making first time scrolled false.
            mIsFirstTimeScrolled = false;
            // Making highlighted item to zero
            mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_INIT_SPORTS_LEAGUE_FRAGMENT,
                    "onTouchEvent :Updating the adapter highlighter is failed");
        }
    }

    /**
     * @brief  This method is called to add sport team to alerts.
     * @param  teamId   : Team id of the sports team.
     * @param  leagueId : League id of the sports team.
     * @param  state    : Notification disable or enable state.
     * @return Integer  : Status of the api call will be returned.
     */
    public int addSportsTeamAlertState(int teamId, int leagueId, boolean state) {
        int status = MediaConstants.CONST_ZERO;
        if (mParentListener != null) {
            status = mParentListener.addSportsTeamAlertState(teamId, leagueId, state);
        }
        return status;
    }

    /**
     * @brief Method to removeItem selection on touch.
     */
    public void removeItemOnTouch() {
        int position = mSiriusxmSportsNotificationAdapter.getPosition();
        if (position != MediaConstants.ITEM_INVALID) {
            mSiriusxmSportsNotificationAdapter.removeItemSelection(position);
        }
    }

    /**
     * @brief Method to dismiss sports league fragment.
     */
    public void dismissSportsLeagueFragment() {
        if (mSiriusxmSportsLeagueFragment != null
                && mSiriusxmSportsLeagueFragment.isAdded()) {
            mSiriusxmSportsLeagueFragment.dismissSportsTeamFragment();
            mSiriusxmSportsLeagueFragment.dismissDialog();
        }
    }

    /**
     * @brief This method is called to notify Logo update event.
     * @param logoItemType : The type of logo currently updated.
     */
    public void onNotifyLogoUpdateEvent(int logoItemType) {
        if (mSiriusxmSportsNotificationAdapter != null) {
            mSiriusxmSportsNotificationAdapter.notifyDataSetChanged();
        }
        if (mSiriusxmSportsLeagueFragment != null && mSiriusxmSportsLeagueFragment.isVisible()) {
            mSiriusxmSportsLeagueFragment.onNotifyLogoUpdateEvent(logoItemType);
        }
    }

    /**
     * @brief Method to notify sports team alert status.
     * @param position      : Selected position.
     * @param alertStatus   : Sports team alert enable/disable value.
     */
    public void onNotifySportsTeamAlertStatus(int position, int alertStatus) {
        if (mSiriusxmSportsLeagueFragment != null && mSiriusxmSportsLeagueFragment.isVisible()) {
            mSiriusxmSportsLeagueFragment.onNotifySportsTeamAlertStatus(position, alertStatus);
        }
    }

    /**
     * @brief Method to getAllSportsFavAlerts
     */
    private void getAllSportsFavAlerts() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT, "getAllSportsFavAlerts() called");
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof ISettingsView) {
            mParentListener = (ISettingsView) parentFragment;
            new Thread(() -> {
                mParentListener.getSportsAlerts();
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_NOTIFICATION_FRAGMENT,
                        "getAllSportsFavAlerts :Thread executed");
            }).start();

        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Fragment not an instance of IsettingsView");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add coaching popup.
     */
    private void addCoachingPopup() {
        mCoachingPopupHandler = new Handler();
        mCoachingPopupHandler.postDelayed(() -> {
            Fragment parentFragment = getParentFragment();
            if (parentFragment instanceof ISettingsView) {
                mParentListener = (ISettingsView) parentFragment;
                mParentListener.addCoachingPopup(SiriusXmConstants.SPORTS_ARTIST);
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Fragment not an instance of IsettingsView");
            }
        }, SiriusXmConstants.SIRIUSXM_COACHING_POPUP_DELAY);
    }


    /**
     * @brief Method to notify back btn press.
     */
    private void manageBackBtnPress() {
        if (SystemClock.elapsedRealtime() - mTimeTakenLastClick
                < SiriusXmConstants.SIRIUSXM_TIMER_INTERVAL) {
            TraceLog.log(Log.INFO, TAG, "SiriusxmSportsNotificationFragment : return");
            return;
        }
        mTimeTakenLastClick = SystemClock.elapsedRealtime();
        if (getFragmentManager() != null) {
            mIsCloseClicked  = true;
            if (mCoachingPopupHandler != null) {
                mCoachingPopupHandler.removeCallbacksAndMessages(null);
            }
            if (mParentListener != null) {
                mParentListener.setCurrentFragment(MediaConstants.FragmentsTag.SXM_NOTIFICATION_FRAGMENT);
                mParentListener.removeCoachingPopup();
            }
            getFragmentManager().popBackStack();
        }
    }

    /**
     * @brief Method to notify back btn press.
     */
    @Override
    public void onBackButtonPressed() {
        TraceLog.entryLog();
        int currentFragment = PopupLifeCycleManager.getInstance().getCurrentFragment();
        if (SIRIUSXM_SPORTS_NOTIFICATION_FRAG == currentFragment) {
            manageBackBtnPress();
        } else {
            TraceLog.log(Log.INFO, TAG, "current fragment is not SiriusXmSportsNotification Fragment.");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to manage hard key subscription.
     */
    private void manageHkSubscription() {
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mBtnBackButton != null
                    && mBtnBackButton.getVisibility() == View.VISIBLE) {
                mSiriusxmArtistSongNotificationPresenter.subscribeHkBackBtn();
                mIsHkRegistered = Boolean.TRUE;
                TraceLog.log(Log.INFO, TAG, "subscribeHKBackBtn called from SiriusxmSportsNotificationFragment");
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_INIT_SPORTS_LEAGUE_FRAGMENT,
                        "manageHkSubscription :mBtnBackButton is NULL");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Screen variant is not 8.4");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to manage hard key unsubscription.
     */
    private void manageHkUnsubscription() {
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mBtnBackButton != null
                    && mBtnBackButton.getVisibility() == View.VISIBLE) {
                mSiriusxmArtistSongNotificationPresenter.unsubscribeHkBackBtn();
                mIsHkRegistered = Boolean.FALSE;
                TraceLog.log(Log.INFO, TAG, "UnSubscribeHKBackBtn called from SiriusxmSportsNotificationFragment");
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_INIT_SPORTS_LEAGUE_FRAGMENT,
                        "manageHkUnsubscription :mBtnBackButton is NULL");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Screen variant is not 8.4");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method called when view is loaded.
     */
    @Override
    public void onViewLoaded() {
        TraceLog.entryLog();
        manageHkSubscription();
        //Method to set current fragment in Lifecycle manager.
        PopupLifeCycleManager.getInstance().setCurrentFragment(
                SIRIUSXM_SPORTS_NOTIFICATION_FRAG);
        TraceLog.exitLog();
    }

    /**
     * @brief Method called when view is paused.
     */
    @Override
    public void onViewPaused() {
        TraceLog.entryLog();
        manageHkUnsubscription();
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
     * @brief Method to notify onDestroy call.
     * @param isScreenOn : Screenoff status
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