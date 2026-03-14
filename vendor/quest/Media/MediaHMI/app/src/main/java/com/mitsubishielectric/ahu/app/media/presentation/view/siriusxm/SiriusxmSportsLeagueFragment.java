/**
 * @file        SiriusxmSportsLeagueFragment.java
 * @brief       This file contains the implementation of  siriusxm sports league fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import static com.mitsubishielectric.ahu.app.media.common.utilities.PopupLifeCycleManager.FragmentId.SIRIUSXM_SPORTS_LEAGUE_FRAG;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.media.AudioManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Parcel;
import android.os.Parcelable;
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
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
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
import com.mitsubishielectric.ahu.app.media.presentation.presenter.CommonPopupPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISettingsView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.adapter.SiriusxmSportsLeagueAdapter;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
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
 * @brief This file contains the implementation of  siriusxm sports league fragment.
 */
@SuppressLint("ParcelCreator")
public class SiriusxmSportsLeagueFragment extends DialogFragment implements View.OnClickListener,
        ListPageScrollerFragment.ScrollFragmentInteractionListener, SiriusxmSportsTeamFragment.ISiriusxmAddSportsTeam,
        SiriusxmSportsLeagueAdapter.ItemAddTeamListListener, IMediaBaseView, View.OnTouchListener,
        ScrollBarFragment.ScrollFragmentInteractionListener, IPopupLifecycleManager {

    /**
     * Variable to store the value for one second.
     */
    private static final long CLICK_TIME_INTERVAL = SiriusXmConstants.SIRIUSXM_LOADING_TIMER;

    /**
     * Variable to store RecyclerView.
     */
    private FastScrollRecyclerView mRecyclerView;

    /**
     * Variable to store ListPageScrollerFragment instance.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Variable to store object of application context.
     */
    private Context mContext;

    /**
     * Variable to store lastly click item time.
     */
    private long mLastClickTime = SiriusXmConstants.CONST_ZERO;

    /**
     * Variable to store SiriusxmSportsLeagueAdapter.
     */
    private SiriusxmSportsLeagueAdapter mSiriusxmSportsLeagueAdapter;

    /**
     * Variable to store ISiriusxmSportsTeamSelection.
     */
    private ISiriusxmSportsTeamSelection mClickTeamListener;

    /**
     * Decor View for dialog.
     */
    private View mDialogDecorView;

    /**
     * Parent listener object of type ISettingsView.
     */
    private ISettingsView mParentListener;

    /**
     * List variable to store sports league list
     */
    private List<LeagueInfo> mSportsLeagueList;

    /**
     * Instance of SiriusxmSportsTeamFragment
     */
    private SiriusxmSportsTeamFragment mSiriusxmSportsTeamFragment;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * Variable to store scroll bar layout.
     */
    private FrameLayout mScrollLayout;

    /**
     * Variable to store instance of grid layout manager.
     */
    private GridLayoutManager mSportsLeagueLayout;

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
     * Variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

    /**
     * Int Variable to store the displacement value for scroll bar.
     */
    private int mScrollDisplacement;

    /**
     * Variable to store the value of close button clicked or not.
     */
    private boolean mIsCloseClicked = false;

    /**
     * Variable to hold the value of back btn;
     */
    private LinearLayout mImageBack;

    /**
     * Method to hold instance of presenter.
     */
    private CommonPopupPresenter mCommonPopupPresenter;

    /**
     * Variable to store HK registration status.
     */
    private boolean mIsHkRegistered;

    /**
     * Variable to store whether HK unsubscribed on screen OFF.
     */
    private boolean mIsUnSubscribedOnScreenOff;


    /**
     * @brief Constructor for SiriusxmSportsLeagueFragment class.
     */
    public SiriusxmSportsLeagueFragment() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mCommonPopupPresenter = new CommonPopupPresenter(this);
        mCommonPopupPresenter.start();
        setStyle(STYLE_NO_FRAME, R.style.DialogTheme);
        setCancelable(false);
        TraceLog.exitLog();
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
                             Bundle savedInstanceState) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onCreateView");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_LEAGUE_FRAGMENT_ON_CREATE_VIEW);
        View view = inflater.inflate(R.layout.fragment_siriusxm_sports_league, container, false);
        //Method to set current fragment in Lifecycle manager.
        PopupLifeCycleManager.getInstance().setCurrentFragment(
                SIRIUSXM_SPORTS_LEAGUE_FRAG);
        mContext = view.getContext();
        mIsCloseClicked = false;
        mSiriusxmCommonViewUpdate = new SiriusxmCommonViewUpdate();
        mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        mSportsLeagueLayout = new GridLayoutManager(getContext(), MediaConstants.CONST_TWO);
        mRecyclerView = view.findViewById(R.id.recycler_view_sports_league);
        mScrollLayout = view.findViewById(R.id.frame_layout_scroll_bar_sports_league);
        mRecyclerView.setLayoutManager(mSportsLeagueLayout);
        if ((MediaUtils.isEightPointFour(mContext)
                || MediaUtils.isTenPointOneL(mContext))) {

            mScroll = new ScrollBarFragment();
            getChildFragmentManager().beginTransaction()
                    .replace(R.id.frame_layout_scroll_bar_sports_league, mScroll)
                    .commitAllowingStateLoss();
            mScroll.addScrollFragmentInteractionListener(this);
            mRecyclerView.setFastScrollEnabled(false);
            mRecyclerView.setVerticalScrollBarEnabled(false);
        } else {
            mListPageScrollerFragment = new ListPageScrollerFragment();
            FragmentTransaction fragmentTransaction = getChildFragmentManager().beginTransaction();
            fragmentTransaction.replace(R.id.frame_layout_scroll_bar_sports_league,
                    mListPageScrollerFragment);
            fragmentTransaction.commitAllowingStateLoss();
        }
        if (getArguments() != null && getArguments().containsKey(MediaConstants.ITEM_REMOVE_CLICK_LISTENER)) {
            mClickTeamListener = getArguments().getParcelable(MediaConstants.ITEM_REMOVE_CLICK_LISTENER);

        }
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof ISettingsView) {
            mParentListener = (ISettingsView) parentFragment;
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Fragment not an instance of IsettingsView");
        }
        // Calling league list api
        if (mClickTeamListener != null) {
            AsyncTask.execute(() -> mClickTeamListener.getSportsLeagueList());
        } else {
            mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL,
                    "SiriusxmSportsLeagueFragment : mClickTeamListener instance is null");
        }
        mRecyclerView.setOnTouchListener(this);
        mBounceViewListener = BounceViewHelper.addRecyclerView(mRecyclerView, false);
        initView(view);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Method to initialise the components
     * @param view : Object of view.
     */
    private void initView(View view) {
        TraceLog.entryLog();
        TextView sportLeagueTitle;
        LinearLayout linearClose = view.findViewById(R.id.linear_layout_close_press);
        if (MediaUtils.isSeven(mContext)) {
            RelativeLayout imageBack = view.findViewById(R.id.relative_layout_back_button);
            sportLeagueTitle = view.findViewById(R.id.text_settings_item_title);
            imageBack.setOnClickListener(this);
        } else {
            mImageBack = view.findViewById(R.id.linear_layout_back_press);
            sportLeagueTitle = view.findViewById(R.id.text_siriusxm_artist_song_header);
            mImageBack.setOnClickListener(this);
        }
        sportLeagueTitle.setText(MediaUtils.getStringResource(mContext,
                hmi.common.resources.R.string.media_siriusxm_sports_league_title));
        linearClose.setOnClickListener(this);
        ImageButton imageCloseBtn = view.findViewById(R.id.image_siriusxm_sports_league_close);
        imageCloseBtn.setOnClickListener(this);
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
        if (getDialog() != null && getDialog().getWindow() != null) {
            mDialogDecorView = getDialog().getWindow().getDecorView();
            getDialog().getWindow().setLayout(ViewGroup.LayoutParams
                    .MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_LEAGUE_FRAGMENT_ON_CREATE_DIALOG,
                    "getDialog().getWindow() is null");
        }
        if (mParentListener != null) {
            mParentListener.addCoachingPopup(SiriusXmConstants.SPORTS_LEAGUE);
        }
    }

    /**
     * @brief Overridden function called when activity is becoming visible to the user.
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_LEAGUE_FRAGMENT_ON_START);
        super.onStart();
        Dialog dialog = getDialog();
        if (dialog != null && dialog.getWindow() != null) {
            int width = ViewGroup.LayoutParams.MATCH_PARENT;
            int height = ViewGroup.LayoutParams.MATCH_PARENT;
            dialog.getWindow().setLayout(width, height);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Overriden function onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        TraceLog.entryLog();

        PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.DISAPPEARING);
        manageHkSubscription();
        mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
        PopupLifeCycleManager.getInstance().setCurrentFragment(
                PopupLifeCycleManager.FragmentId.SIRIUSXM_SPORTS_LEAGUE_FRAG);
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onDestroy.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        TraceLog.entryLog();
        if (mParentListener != null) {
            mParentListener.removeCoachingPopup();
        }
        if (mRecyclerView != null) {
            if (mGlobalLayoutListener != null) {
                if (mSiriusxmCommonViewUpdate != null) {
                    mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(mGlobalLayoutListener, mRecyclerView);
                    mSiriusxmCommonViewUpdate = null;
                }
            }
            if (mScrollListener != null) {
                mRecyclerView.removeOnScrollListener(mScrollListener);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief  Over-ride method to create dialog container.
     * @param  savedInstanceState : Contains the data that most recently supplied in
     *                              onSaveInstanceState(Bundle).
     * @return Dialog             : Returns dialog instance.
     */
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_LEAGUE_FRAGMENT_ON_CREATE_DIALOG);
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        dialog.setCancelable(true);
        setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        TraceLog.exitLog();
        return dialog;
    }

    /**
     * @brief This method will be invoked when the dialog is dismissed.
     */
    @Override
    public void dismiss() {
        TraceLog.entryLog();
        if (mParentListener != null) {
            mParentListener.setCurrentFragment(MediaConstants.FragmentsTag.SXM_SPORTS_NOTIFICATION_FRAGMENT);
        }
        mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_LEAGUE_FRAGMENT_ON_DISMISS);
        mClickTeamListener.leagueDismissed(mIsCloseClicked);
        TraceLog.exitLog();
        super.dismissAllowingStateLoss();
    }

    /**
     * @brief Method to handle the click inside view.
     * @param view : Object of view.
     */
    @Override
    public void onClick(View view) {
        if ((MediaUtils.isSeven(mContext) ? (view.getId() == R.id.relative_layout_back_button)
                : (view.getId() == R.id.linear_layout_back_press)) || view.getId() == R.id
                .image_siriusxm_sports_league_close || view.getId() == R.id
                .linear_layout_close_press) {
            manageBackBtnClick();
            PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.APPEARING);
            PopupLifeCycleManager.getInstance().unRegister(this);
            TraceLog.log(Log.INFO, TAG,
                    String.format("notifyViewChange has called from %s with visibility",
                            this.getClass().getName(), MediaConstants.View.APPEARING));
        }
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
            if (isAdded() && mRecyclerView.getAdapter() != null) {
                if (mSportsLeagueLayout.findLastVisibleItemPosition()
                        - mSportsLeagueLayout.findFirstVisibleItemPosition()
                        == mRecyclerView.getAdapter().getItemCount() - MediaConstants.CONST_ONE) {
                    mRecyclerView.smoothScrollToPosition(position);
                } else {
                    mRecyclerView.scrollToPosition(position);
                }
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_LEAGUE_FRAGMENT_ON_SCROLL_DONE);
            } else {
                TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_LEAGUE_FRAGMENT_ON_SCROLL_DONE,
                        "SportsLeagueFragment :not attached");
            }

        } else {
            mRecyclerView.stopScroll();
            mRecyclerView.scrollBy(MediaConstants.CONST_ZERO, position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add Team for notification.
     * @param sportsTeamAlertInfo : selected team info.
     * @param position : Selected position.
     */
    @Override
    public void addTeamForNotification(SportsTeamAlertInfo sportsTeamAlertInfo, int position) {
        mClickTeamListener.onClickTeam(sportsTeamAlertInfo, position);
    }

    /**
     * @brief Method to remove team from notification.
     * @param teamId : Id of the team.
     * @param leagueId : Id of the league.
     * @param position : Selected position.
     */
    @Override
    public void removeTeamForNotification(int teamId, int leagueId, int position) {
        mClickTeamListener.removeTeamForNotification(teamId, leagueId, position);
    }

    /**
     * @brief This method is invoked when SportsTeamFragment is closed.
     */
    @Override
    public void onClose() {
        TraceLog.entryLog();
        onResume();
        TraceLog.exitLog();
    }

    /**
     * @brief Android lifecycle method onPause
     */
    @Override
    public void onPause() {
        super.onPause();
        manageHkUnsubscription();
    }

    /**
     * @brief This method for getting league team list.
     * @param leagueId : Id of selected league.
     */
    @Override
    public void getSportsLeagueTeamList(int leagueId) {
        TraceLog.entryLog();
        mClickTeamListener.getSportsLeagueTeamList(leagueId);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used to dismiss the dialogs.
     */
    @Override
    public void dismissDialog() {
        dismiss();
    }

    /**
     * @brief This method is called when clicked ion an item in fragment.
     * @param leagueId : Selected league id.
     */
    @Override
    public void onItemClick(int leagueId) {
        TraceLog.entryLog();
        if (System.currentTimeMillis() - mLastClickTime <= CLICK_TIME_INTERVAL) {
            return;
        }
        mLastClickTime = System.currentTimeMillis();
        if (getFragmentManager() != null) {
            FragmentTransaction ft = getFragmentManager().beginTransaction();
            Fragment fragmentToRemove = getFragmentManager().findFragmentByTag(SiriusXmConstants
                    .SIRIUSXM_CONFIRMATION_TAG);
            if (fragmentToRemove != null) {
                ft.remove(fragmentToRemove);
            }
            ft.commitAllowingStateLoss();
            PopupLifeCycleManager.getInstance().register(this);
            initSportsTeamFragment(getFragmentManager(),
                    this, leagueId);
            if (mParentListener != null) {
                mParentListener.setCurrentFragment(MediaConstants.FragmentsTag.SXM_SPORTS_TEAM_FRAGMENT);
            }

        }
        TraceLog.exitLog();
    }

    /**
     * @brief  This method is used to show the confirmation dialog.
     * @param  fragmentManager : Fragment Manager.
     */
    public void initSportsTeamFragment(FragmentManager fragmentManager,
                                       SiriusxmSportsTeamFragment.ISiriusxmAddSportsTeam siriusxmAddSportsTeam,
                                                                    int leagueId) {
        TraceLog.entryLog();
        mSiriusxmSportsTeamFragment  =
                (SiriusxmSportsTeamFragment) fragmentManager
                        .findFragmentByTag(SiriusXmConstants.SIRIUSXM_SPORTS_TEAM);
        LogUtility logUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        if (mSiriusxmSportsTeamFragment == null) {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "initSportsTeamFragment:");
            logUtility.info(SiriusxmHmiLogIds.SXM_INIT_SPORTS_TEAM_FRAGMENT);
            Bundle bundle = new Bundle();
            bundle.putInt(MediaConstants.POSITION, leagueId);
            bundle.putParcelable(MediaConstants.ITEM_REMOVE_CLICK_LISTENER, siriusxmAddSportsTeam);
            mSiriusxmSportsTeamFragment = new SiriusxmSportsTeamFragment();
            mSiriusxmSportsTeamFragment.setArguments(bundle);
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            mSiriusxmSportsTeamFragment.show(fragmentTransaction, SiriusXmConstants.SIRIUSXM_SPORTS_TEAM);
        } else {
            logUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_TEAM_FRAGMNENT_FAILED_TO_INITIALIZE);
            TraceLog.log(Log.INFO, MediaConstants.TAG, "SportsTeamFragment failed to initialize");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Touch event of Recyclerview item.
     * @param highlightPosition : Highlight item position.
     */
    @Override
    public void onTouchEvent(int highlightPosition) {
        if (mSportsLeagueLayout != null && mSiriusxmSportsLeagueAdapter != null) {
            View itemView = mSportsLeagueLayout.findViewByPosition(highlightPosition);
            mSiriusxmSportsLeagueAdapter.updateHighlight(itemView);
            // Making first time scrolled false.
            mIsFirstTimeScrolled = false;
            // Making highlighted item to zero
            mSelectedItemPosition = MediaConstants.INVALID_POSITION;
        } else {
            TraceLog.log(Log.INFO, TAG, "Updating the adapter highlighter is failed");
        }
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
        //Implementation not required.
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
     * @brief Method to dismiss sports team fragment.
     */
    public void dismissSportsTeamFragment() {
        if (mSiriusxmSportsTeamFragment != null
                && mSiriusxmSportsTeamFragment.isAdded()) {
            mSiriusxmSportsTeamFragment.dismissDialog(false);
        }
    }

    /**
     * @brief This method is called to notify Logo update event.
     * @param logoItemType : The type of logo currently updated.
     */
    public void onNotifyLogoUpdateEvent(int logoItemType) {
        if (logoItemType == SiriusxmConstants.LogoItem.SPORTS_LEAGUE
                && mSiriusxmSportsLeagueAdapter != null) {
            mSiriusxmSportsLeagueAdapter.notifyDataSetChanged();
        } else if (logoItemType == SiriusxmConstants.LogoItem.SPORTS_TEAM
                && mSiriusxmSportsTeamFragment != null && mSiriusxmSportsTeamFragment.isVisible()) {
            mSiriusxmSportsTeamFragment.onNotifyLogoUpdateEvent();
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_LEAGUE_FRAGMENT_ON_CREATE_DIALOG,
                    "onNotifyLogoUpdateEvent :Logo not updated");
        }
    }

    /**
     * @brief Method to notify sports team alert status.
     * @param position      : Selected position.
     * @param alertStatus   : Sports team alert enable/disable value.
     */
    public void onNotifySportsTeamAlertStatus(int position, int alertStatus) {
        if (mSiriusxmSportsTeamFragment != null && mSiriusxmSportsTeamFragment.isVisible()) {
            mSiriusxmSportsTeamFragment.onNotifySportsTeamAlertStatus(position, alertStatus);
        }
    }

    /**
     * Interface for performing team selection from list.
     */
    public interface ISiriusxmSportsTeamSelection extends Parcelable {
        /**
         * @brief Method to add Team for notification
         * @param sportsTeamAlertInfo : selected team info.
         * @param position : selected position
         */
        void onClickTeam(SportsTeamAlertInfo sportsTeamAlertInfo, int position);

        /**
         * @brief Method to get sports league list.
         */
        void  getSportsLeagueList();

        /**
         * @brief Method to remove team from notification.
         * @param teamId    : Id of the team.
         * @param leagueId  : Id of the league.
         * @param position  : Selected position.
         */
        void removeTeamForNotification(int teamId, int leagueId, int position);

        /**
         * @brief Method to get team list of sports league.
         * @param leagueId : Id of selected league.
         */
        void getSportsLeagueTeamList(int leagueId);

        /**
         * @brief Method to identify the league dismissed.
         * @param isClicked : Variable to check league is closed or not.
         */
        void leagueDismissed(boolean isClicked);

    }

    /**
     * @brief This method for setting league list.
     * @param list : list of team of a particular league.
     */
    public void setLeagueList(List<LeagueInfo> list) {
        TraceLog.entryLog();
        if (list != null) {
            mSportsLeagueList = ((List) ((ArrayList) list).clone());
            SiriusxmUtils.checkAndHideScrollBar(mContext, list.size(),
                    mScrollLayout, mRecyclerView);
            setAdapter(mSportsLeagueList);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method for setting team list of league.
     * @param leagueId : Id of a particular league.
     * @param list : list of team of a particular league.
     * @param size : list size.
     */
    public void setTeamForLeague(int leagueId, List<SportsTeamAlertInfo> list, int size) {
        TraceLog.entryLog();
        mSiriusxmSportsTeamFragment.setTeamForLeague(leagueId, list, size);
        TraceLog.exitLog();
    }

    /**
     * @brief This method for setting adapter.
     * @param list : list of league list.
     */
    public void setAdapter(List<LeagueInfo> list) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "SportsLeagueList:set adapter");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_ADAPTER_SPORTS_LEAGUE_FRAGMENT);
        mSiriusxmSportsLeagueAdapter = new SiriusxmSportsLeagueAdapter(list);
        mSiriusxmSportsLeagueAdapter.setSiriusxmTeamAdd(this);
        mRecyclerView.setAdapter(mSiriusxmSportsLeagueAdapter);

        if (MediaUtils.isSeven(mContext)) {
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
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
                if ((MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext))) {
                    if (isAdded()) {
                        updateVisibility(); //Sonarqube bugfix
                    } else {
                        TraceLog.log(Log.INFO, TAG, "Fragment is not attached");
                        mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_BROWSE_LIST_FRAG_NOT_ATTACHED_LOAD);
                    }
                } else {
                    if (isAdded() && isVisible() && mSiriusxmSportsLeagueAdapter != null) {
                        mListPageScrollerFragment.updateUpDownVisibility(mSportsLeagueLayout,
                                mSiriusxmSportsLeagueAdapter.getItemCount());
                    }
                }
            }
        };
        mRecyclerView.addOnScrollListener(mScrollListener);
        setGlobalLayoutForView(); //Sonarqube fix
        TraceLog.exitLog();
    }

    /**
     * @brief Method to set global layout listener for recyclerview.
     */
    private void setGlobalLayoutForView() {
        mGlobalLayoutListener = () -> {
            if ((MediaUtils.isEightPointFour(mContext) || MediaUtils.isTenPointOneL(mContext))) {
                int initialPosition = mRecyclerView.computeVerticalScrollOffset();
                initializeScroll(initialPosition); // Sonarqube bugfix
            } else {
                if (getContext() != null && mRecyclerView != null) {
                    mListPageScrollerFragment.initialize(mRecyclerView.getHeight());
                }
            }
            if (mRecyclerView != null && mSiriusxmCommonViewUpdate != null) {
                mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(mGlobalLayoutListener, mRecyclerView);
            }
        };
        if (mSiriusxmCommonViewUpdate != null) {
            mSiriusxmCommonViewUpdate.registerGlobalLayoutListener(mGlobalLayoutListener, mRecyclerView);
        }
    }

    /**
     * @brief  Method to initialize scroll bar
     * @param position : Initial position
     */
    private void initializeScroll(int position) {
        if (mScrollDisplacement > MediaConstants.CONST_ZERO) {
            mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT,
                    mScrollDisplacement, mRecyclerView);
        } else {
            mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT, position,
                    mRecyclerView);
            mScrollDisplacement = position;
        }
    }

    /**
     * @brief Method to update the visibility of scroll
     */
    private void updateVisibility() {
        if (mSiriusxmSportsLeagueAdapter != null) {
            mScrollDisplacement = mScroll.onScrollComplete(mRecyclerView);
            mScroll.updateUpDownVisibility(mSportsLeagueLayout,
                    mSiriusxmSportsLeagueAdapter.getItemCount());
        }
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        if (mParentListener != null) {
            if (mIsFirstTimeScrolled
                    && mParentListener.getCurrentFragment() == MediaConstants.FragmentsTag.SXM_SPORTS_LEAGUE_FRAGMENT) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_LEAGUE_TUNEKNOB_BROWSEENTER_ENTRY);
                //Item Selection.
                View view = mSportsLeagueLayout.findViewByPosition(mSelectedItemPosition);
                FrameLayout rootView = view.findViewById(R.id.frame_layout_sports_container);
                rootView.performClick();
                rootView.setPressed(true);
                new Handler().postDelayed(() -> rootView.setPressed(false), 100);
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                }
            } else {
                TraceLog.log(Log.INFO, MediaConstants.TAG,
                        "Listener of tune knob browse enter pressed error");
            }
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action in super category fragment");
        if (mParentListener != null) {
            if (mParentListener.getCurrentFragment() == MediaConstants.FragmentsTag.SXM_SPORTS_LEAGUE_FRAGMENT) {
                // Change the selected list item position up.
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_LEAGUE_TUNEKNOB_RIGHT_STEPSIZE, stepSize);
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
        if (mSportsLeagueList != null && !mSportsLeagueList.isEmpty() && mSiriusxmSportsLeagueAdapter != null) {
            if (mSelectedItemPosition < mSportsLeagueLayout.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mSportsLeagueLayout.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mSportsLeagueLayout.findFirstVisibleItemPosition();
            } else {
                mSelectedItemPosition = mSelectedItemPosition + stepSize;
                if (stepSize > (mSportsLeagueList.size() - MediaConstants.DIGIT_ONE)) {
                    mSelectedItemPosition = mSelectedItemPosition % mSportsLeagueList.size();
                } else if (mSelectedItemPosition > (mSportsLeagueList.size() - MediaConstants.DIGIT_ONE)) {
                    int value = mSelectedItemPosition - (mSportsLeagueList.size() - MediaConstants.DIGIT_ONE);
                    mSelectedItemPosition = value - MediaConstants.DIGIT_ONE;
                } else {
                    TraceLog.log(Log.INFO, TAG, "Invalid list position");
                }
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_LEAGUE_TUNEKNOB_RIGHT_HIGHLIGHT_POS,
                    mSelectedItemPosition);
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mRecyclerView.post(() -> {
                mRecyclerView.scrollToPosition(mSelectedItemPosition);
                updateSelectedListItem(mSelectedItemPosition);
            });
        } else {
            TraceLog.log(Log.INFO, TAG, "list item selection not updated");
        }

    }

    /**
     * @brief Method to highlight list item in sports league fragment.
     * @param position : position of selected item.
     */
    private void updateSelectedListItem(int position) {
        if (mSiriusxmSportsLeagueAdapter != null) {
            mSiriusxmSportsLeagueAdapter.updateSelectedListItem(position);
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        if (mParentListener != null) {
            if (mParentListener.getCurrentFragment() == MediaConstants.FragmentsTag.SXM_SPORTS_LEAGUE_FRAGMENT) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_LEAGUE_TUNEKNOB_LEFT_STEPSIZE, stepSize);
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
        if (mSportsLeagueList != null && !mSportsLeagueList.isEmpty() && mSiriusxmSportsLeagueAdapter != null) {
            if (mSelectedItemPosition < mSportsLeagueLayout.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mSportsLeagueLayout.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mSportsLeagueLayout.findLastVisibleItemPosition();
            } else {
                int value = mSelectedItemPosition - stepSize;
                mSelectedItemPosition = value % mSportsLeagueList.size();
                if (mSelectedItemPosition < MediaConstants.CONST_ZERO) {
                    mSelectedItemPosition = mSportsLeagueList.size() + mSelectedItemPosition;
                }
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_LEAGUE_TUNEKNOB_LEFT_HIGHLIGHT_POS,
                    mSelectedItemPosition);
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mRecyclerView.post(() -> {
                mRecyclerView.scrollToPosition(mSelectedItemPosition);
                updateSelectedListItem(mSelectedItemPosition);
            });
        } else {
            TraceLog.log(Log.INFO, TAG, "list item selection not updated");
        }
    }

    /**
     * @brief Method to get the screen size.
     * @return int : Screen size.
     */
    public int getScreenSize() {
        return ScreenResolution.getInstance(getContext()).getScreenSize();
    }

    /**
     * @brief Method to handle back btn action.
     */
    private void manageBackBtnClick() {
        mIsCloseClicked = true;
        TraceLog.log(Log.INFO, TAG, String.format("manageBackBtnClick called from %s", this.getClass().getName()));
        dismiss();
    }

    /**
     * @brief Method to notify back btn click.
     */
    @Override
    public void onBackButtonPressed() {
        TraceLog.entryLog();
        int currentFragment = PopupLifeCycleManager.getInstance().getCurrentFragment();
        if (SIRIUSXM_SPORTS_LEAGUE_FRAG == currentFragment) {
            manageBackBtnClick();
        } else {
            TraceLog.log(Log.INFO, TAG, "current fragment is not SiriusXmSportsLeague Fragment.");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to manage hard key subscription.
     */
    private void manageHkSubscription() {
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mImageBack != null && mImageBack.getVisibility() == View.VISIBLE) {
                mCommonPopupPresenter.subscribeHkBackBtn();
                TraceLog.log(Log.INFO, TAG, String
                        .format("subscribeHKBackBtn called from %s", this.getClass().getName()));
                mIsHkRegistered = Boolean.TRUE;
                TraceLog.log(Log.INFO, TAG, String
                        .format("subscribeHKBackBtn called from %s", this.getClass().getName()));
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "manageHkSubscription : mImageBack is NULL");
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
            if (mImageBack != null && mImageBack.getVisibility() == View.VISIBLE) {
                mCommonPopupPresenter.unsubscribeHkBackBtn();
                TraceLog.log(Log.INFO, TAG, String
                        .format("UnSubscribeHKBackBtn called from %s", this.getClass().getName()));
                mIsHkRegistered = Boolean.FALSE;
                TraceLog.log(Log.INFO, TAG, String
                        .format("UnSubscribeHKBackBtn called from %s", this.getClass().getName()));
            } else {
                mLogUtility.info(LogUtility.OBJECT_REFERENCE_IS_NULL, "manageHkUnsubscription : mImageBack is NULL");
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
                PopupLifeCycleManager.FragmentId.SIRIUSXM_SPORTS_LEAGUE_FRAG);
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
     * @brief Method to notify onDismiss callback.
     */
    @Override
    public void onDismiss(DialogInterface dialog) {
        TraceLog.entryLog();
        PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.APPEARING);
        PopupLifeCycleManager.getInstance().unRegister(this);
        mCommonPopupPresenter.stop();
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
}