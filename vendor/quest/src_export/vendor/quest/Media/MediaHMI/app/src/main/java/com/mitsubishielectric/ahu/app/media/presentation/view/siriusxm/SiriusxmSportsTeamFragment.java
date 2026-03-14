/**
 * @file        SiriusxmSportsTeamFragment.java
 * @brief       This file contains the implementation of  siriusxm sports team fragment.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Rinson Chacko
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import static com.mitsubishielectric.ahu.app.media.common.utilities.PopupLifeCycleManager.FragmentId.SIRIUSXM_SPORTS_TEAM_FRAG;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.media.AudioManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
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
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.IPopupLifecycleManager;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.PopupLifeCycleManager;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmUtils;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.CommonPopupPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.view.IMediaBaseView;
import com.mitsubishielectric.ahu.app.media.presentation.view.ISettingsView;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.adapter.SiriusxmSportsTeamAdapter;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewHelper;
import com.mitsubishielectric.ahu.lib.commoncomponents.list.overscroll.BounceViewListener;
import com.mitsubishielectric.ahu.lib.commoncomponents.resolution.ScreenResolution;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ListPageScrollerFragment;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.ScrollBarFragment;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SportsTeamAlertInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;
import java.util.List;

/**
 * This file contains the implementation of  siriusxm sports team fragment.
 */
public class SiriusxmSportsTeamFragment  extends DialogFragment implements View
        .OnClickListener, ListPageScrollerFragment.ScrollFragmentInteractionListener,
        SiriusxmSportsTeamAdapter.ISiriusxmManageTeamNotification, SiriusxmMaxNotificationReachedSports
                .ISiriusxmMaxNotReached, View.OnTouchListener, ScrollBarFragment.ScrollFragmentInteractionListener,
        IMediaBaseView, IPopupLifecycleManager {

    /**
     * Variable to store RecyclerView.
     */
    private FastScrollRecyclerView mRecyclerView;

    /**
     * Variable to store ListPageScrollerFragment instance.
     */
    private ListPageScrollerFragment mListPageScrollerFragment;

    /**
     * Variable to store the position of selected item.
     */
    private int mLeagueId;

    /**
     * Variable to store object of application context.
     */
    private Context mContext;

    /**
     * Parent listener object of type ISettingsView.
     */
    private ISettingsView mParentListener;

    /**
     * Variable to store SiriusxmSportsTeamAdapter.
     */
    private SiriusxmSportsTeamAdapter mSiriusxmSportsTeamAdapter;

    /**
     * Variable to store ISiriusxmAddSportsTeam.
     */
    private ISiriusxmAddSportsTeam mSiriusxmAddSportsTeam;

    /**
     * List variable to store team list of league .
     */
    private List<SportsTeamAlertInfo> mLeagueTeamList;

    /**
     * Variable to store instance of SiriusxmCommonViewUpdate.
     */
    private SiriusxmCommonViewUpdate mSiriusxmCommonViewUpdate;

    /**
     * Decor View for dialog.
     */
    private View mDialogDecorView;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to store selected item position.
     */
    private int mSelectedItemPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store scroll bar layout.
     */
    private FrameLayout mScrollLayout;

    /**
     * Variable check the first time scroll.
     */
    private boolean mIsFirstTimeScrolled = false;

    /**
     * Variable to store instance of grid layout manager.
     */
    private GridLayoutManager mSportsTeamLayout;

    /**
     * Variable to store bounce view event listener for intercept touch event.
     */
    private BounceViewListener mBounceViewListener;

    /**
     * Variable to store ScrollFragment instance.
     */
    private ScrollBarFragment mScroll;

    /**
     * Variable to store object of AudioManager.
     */
    private AudioManager mAudioManager;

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
     * Variable to store the value of close button clicked or not.
     */
    private boolean mIsCloseClicked = false;

    /**
     * Method to hold instance of presenter.
     */
    private CommonPopupPresenter mCommonPopupPresenter;

    /**
     * Method to hold instance of back button.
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
     * Variable to store browse enter press status.
     */
    private boolean mBrowseEnterperformed = false;

    /**
     * Variable to store MaxNotificationReached Manager button press status.
     */
    private boolean mIsManageBtn = false;

    /**
     * @brief Constructor for SiriusxmSportsTeamFragment class.
     */
    public SiriusxmSportsTeamFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mCommonPopupPresenter = new CommonPopupPresenter(this);
        mCommonPopupPresenter.start();
        setStyle(STYLE_NO_FRAME, R.style.DialogTheme);
        setCancelable(false);
    }

    /**
     * @brief Overriden function onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.DISAPPEARING);
        manageHkSubscription();
        TraceLog.entryLog();
        mSelectedItemPosition = MediaConstants.DEFAULT_INT_VALUE_INVALID;
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment lifecycle method onPause.
     */
    @Override
    public void onPause() {
        TraceLog.entryLog();
        super.onPause();
        manageHkUnsubscription();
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
        View view = inflater.inflate(R.layout.fragment_siriusxm_sports_league, container, false);
        //Method to set current fragment in Lifecycle manager.
        PopupLifeCycleManager.getInstance().setCurrentFragment(
                PopupLifeCycleManager.FragmentId.SIRIUSXM_SPORTS_TEAM_FRAG);
        mContext = view.getContext();
        mSiriusxmCommonViewUpdate = new SiriusxmCommonViewUpdate();
        mSportsTeamLayout = new GridLayoutManager(getContext(), MediaConstants.CONST_TWO);
        mRecyclerView = view.findViewById(R.id.recycler_view_sports_league);
        mScrollLayout = view.findViewById(R.id.frame_layout_scroll_bar_sports_league);
        mRecyclerView.setLayoutManager(mSportsTeamLayout);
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
            mSiriusxmAddSportsTeam = getArguments().getParcelable(MediaConstants
                    .ITEM_REMOVE_CLICK_LISTENER);
            mLeagueId = getArguments().getInt(MediaConstants.POSITION);
        }
        Fragment parentFragment = getParentFragment();
        if (parentFragment instanceof ISettingsView) {
            mParentListener = (ISettingsView) parentFragment;
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Fragment not an instance of IsettingsView");
        }
        if (mSiriusxmAddSportsTeam != null) {
            AsyncTask.execute(() -> mSiriusxmAddSportsTeam.getSportsLeagueTeamList(mLeagueId));
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_INIT_SPORTS_TEAM_FRAGMENT,
                    "mSiriusxmAddSportsTeam instance is null");
        }
        if (mParentListener != null) {
            mParentListener.addCoachingPopup(SiriusXmConstants.SPORTS_TEAM);
        }
        mRecyclerView.setOnTouchListener(this);
        mBounceViewListener = BounceViewHelper.addRecyclerView(mRecyclerView, false);
        mAudioManager = (AudioManager) mContext.getSystemService(Context.AUDIO_SERVICE);
        initView(view);
        TraceLog.exitLog();
        return view;
    }

    /**
     * @brief Method to initialise the components.
     * @param view : Object of view.
     */
    private void initView(View view) {
        TraceLog.entryLog();
        TextView sportLeagueTitle;
        ImageButton imageCloseBtn = view.findViewById(R.id.image_siriusxm_sports_league_close);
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
                hmi.common.resources.R.string.media_sirusxm_sports_add_team_title));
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
        }
    }

    /**
     * @brief Overridden function called when activity is becoming visible to the user.
     */
    @Override
    public void onStart() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_TEAM_FRAGMENT_ON_START);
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
     * @brief  Over-ride method to create dialog container.
     * @param  savedInstanceState : Contains the data that most recently supplied in
     *                              onSaveInstanceState(Bundle).
     * @return Dialog             : Returns dialog instance.
     */
    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_TEAM_FRAGMENT_ON_CREATE_DIALOG);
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
            if (mIsManageBtn) {
                mParentListener.setCurrentFragment(MediaConstants.FragmentsTag.SXM_SPORTS_NOTIFICATION_FRAGMENT);
                mIsManageBtn = false;
            } else {
                mParentListener.setCurrentFragment(MediaConstants.FragmentsTag.SXM_SPORTS_LEAGUE_FRAGMENT);

            }
        }
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_TEAM_FRAGMENT_ON_DISMISS);
        TraceLog.exitLog();
        super.dismissAllowingStateLoss();
    }

    /**
     * @brief Method to handle the click inside view.
     * @param view : Object of view.
     */
    @Override
    public void onClick(View view) {
        TraceLog.entryLog();
        if (view.getId() == R.id.button_delete) {
            dismiss();
        } else if ((MediaUtils.isSeven(mContext) ? (view.getId() == R.id.relative_layout_back_button)
                : (view.getId() == R.id.linear_layout_back_press)) || view.getId()
                == R.id.image_siriusxm_sports_league_close) {
            manageBackBtnClick();
            PopupLifeCycleManager.getInstance().notifyViewChange(MediaConstants.View.APPEARING);
            PopupLifeCycleManager.getInstance().unRegister(this);
            TraceLog.log(Log.INFO, TAG,
                    String.format("notifyViewChange has called from %s with visibility",
                            this.getClass().getName(), MediaConstants.View.APPEARING));
            TraceLog.exitLog();
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Click inside view not handled");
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
            if ((mRecyclerView.getAdapter() != null)
                    && (mSportsTeamLayout.findLastVisibleItemPosition()
                    - mSportsTeamLayout.findFirstVisibleItemPosition()
                    == mRecyclerView.getAdapter().getItemCount() - MediaConstants.CONST_ONE)) {
                mRecyclerView.smoothScrollToPosition(position);
            } else {
                mRecyclerView.scrollToPosition(position);
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_TEAM_FRAGMENT_ON_SCROLL_DONE);
        } else {
            mRecyclerView.stopScroll();
            mRecyclerView.scrollBy(MediaConstants.CONST_ZERO, position);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to add Team for notification
     * @param sportsTeamAlertInfo : selected team info.
     * @param position : selected position
     */
    @Override
    public void addTeamForNotification(SportsTeamAlertInfo sportsTeamAlertInfo, int position) {
        mSiriusxmAddSportsTeam.addTeamForNotification(sportsTeamAlertInfo, position);
    }

    /**
     * @brief Method to remove team from notification.
     * @param teamId : Id of the team.
     * @param leagueId : Id of the league.
     */
    @Override
    public void removeTeamForNotification(int teamId, int leagueId, int position) {
        mSiriusxmAddSportsTeam.removeTeamForNotification(teamId, leagueId, position);
    }

    /**
     * @brief Method to enable notification icon
     * @param position : position of item .
     */
    @Override
    public void enableNotificationIcon(int position) {
        if (mRecyclerView != null) {
            mRecyclerView.getChildAt(position).setEnabled(false);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_INIT_SPORTS_TEAM_FRAGMENT,
                    "enableNotificationIcon :mRecyclerView null");
        }
    }

    /**
     * @brief Touch event of Recyclerview item.
     * @param highlightPosition : Highlight item position.
     */
    @Override
    public void onTouch(int highlightPosition) {
        if (mSportsTeamLayout != null && mSiriusxmSportsTeamAdapter != null) {
            View itemView = mSportsTeamLayout.findViewByPosition(highlightPosition);
            mSiriusxmSportsTeamAdapter.updateHighlight(itemView);
            // Making first time scrolled false.
            mIsFirstTimeScrolled = false;
            // Making highlighted item to zero
            if (!mBrowseEnterperformed) {
                mSelectedItemPosition = MediaConstants.INVALID_POSITION;
            } else {
                mBrowseEnterperformed = false;
            }
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "Updating the adapter highlighter is failed");
        }
    }

    /**
     * @brief Touch event listener for recycler view.
     * @param view        :Indicate the click recycler view.
     * @param motionEvent : Motion of touch.
     * @return boolean : Status of receiving rest of the events.
     */
    @Override
    public boolean onTouch(View view, MotionEvent motionEvent) {
        if (mSelectedItemPosition != MediaConstants.DEFAULT_INT_VALUE_INVALID) {
            onTouch(mSelectedItemPosition);
        }
        return mBounceViewListener.onTouchView(view, motionEvent);
    }

    /**
     * @brief This method is used to dismiss the dialogs during manage click.
     */
    @Override
    public void dismissDialog(boolean isManageClicked) {
        mIsManageBtn = isManageClicked;
        if (mSiriusxmAddSportsTeam != null) {
            mSiriusxmAddSportsTeam.dismissDialog();
        }
        dismiss();
    }

    /**
     * @brief This method is invoked when the dialog closes.
     */
    @Override
    public void onDialogClosed() {
        onResume();
    }

    /**
     * @brief This method is called to notify Logo update event.
     */
    public void onNotifyLogoUpdateEvent() {
        if (mSiriusxmSportsTeamAdapter != null) {
            mSiriusxmSportsTeamAdapter.notifyDataSetChanged();
            if (mLeagueTeamList != null) {
                SiriusxmUtils.checkAndHideScrollBar(mContext,
                        mLeagueTeamList.size(), mScrollLayout, mRecyclerView);
            }
        }
    }

    /**
     * @brief Method to notify sports team alert status.
     * @param position      : Selected position.
     * @param alertStatus   : Sports team alert enable/disable value.
     */
    public void onNotifySportsTeamAlertStatus(int position, int alertStatus) {
        TraceLog.entryLog();
        if (mSiriusxmSportsTeamAdapter != null) {
            mSiriusxmSportsTeamAdapter.updateAlerts(position, alertStatus);
        }
        TraceLog.exitLog();
    }

    /**
     * Interface to pass the events from SiriusxmSportsTeamFragment to SiriusxmSportsLeagueFragment.
     */
    public interface ISiriusxmAddSportsTeam extends Parcelable {

        /**
         * @brief Method to add Team for notification
         * @param sportsTeamAlertInfo : selected team info.
         * @param position : selected position
         */
        void addTeamForNotification(SportsTeamAlertInfo sportsTeamAlertInfo, int position);

        /**
         * @brief Method to remove team from notification.
         * @param teamId    : Id of the team.
         * @param leagueId  : Id of the league.
         * @param position  : Selected position.
         */
        void removeTeamForNotification(int teamId, int leagueId, int position);

        /**
         * @brief This method is invoked when the current fragment is closed.
         */
        void onClose();

        /**
         * @brief This method for getting league team list.
         * @param leagueId : Id of selected league
         */
        void getSportsLeagueTeamList(int leagueId);

        /**
         * @brief Method to dismiss the dialog present.
         */
        void dismissDialog();
    }

    /**
     * @brief This method for setting team list of league.
     * @param list : list of team of a particular league.
     * @param leagueId : Id of a particular league.
     */
    public void setTeamForLeague(int leagueId, List<SportsTeamAlertInfo> list, int size) {
        TraceLog.entryLog();
        if (list != null) {
            mLeagueTeamList = ((List) ((ArrayList) list).clone());
            setAdapter(mLeagueTeamList, size);
            SiriusxmUtils.checkAndHideScrollBar(mContext, mLeagueTeamList.size(),
                    mScrollLayout, mRecyclerView);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This method for setting adapter
     * @param list : list of team of a particular league.
     */
    public void setAdapter(List<SportsTeamAlertInfo> list, int size) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_SET_ADAPTER_SPORTS_TEAM_FRAGMENT);
        mSiriusxmSportsTeamAdapter = new SiriusxmSportsTeamAdapter(list, size);
        mSiriusxmSportsTeamAdapter.setSiriusxmTeamNotification(this);
        mRecyclerView.setAdapter(mSiriusxmSportsTeamAdapter);
        if (MediaUtils.isSeven(mContext)) {
            mListPageScrollerFragment.addScrollFragmentInteractionListener(this);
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
                super.onScrolled(recyclerView, displacementHorizontal, displacementVertical);
                if ((MediaUtils.isEightPointFour(mContext)
                        || MediaUtils.isTenPointOneL(mContext))) {
                    if (mSiriusxmSportsTeamAdapter != null) {
                        mScrollDisplacement = mScroll.onScrollComplete(mRecyclerView);
                        mScroll.updateUpDownVisibility(mSportsTeamLayout,
                                mSiriusxmSportsTeamAdapter.getItemCount());
                    }
                } else {
                    if (isAdded() && isVisible() && mSiriusxmSportsTeamAdapter != null) {
                        mListPageScrollerFragment.updateUpDownVisibility(mSportsTeamLayout,
                                mSiriusxmSportsTeamAdapter.getItemCount());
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
            if ((MediaUtils.isEightPointFour(mContext)
                    || MediaUtils.isTenPointOneL(mContext))) {
                int initialPosition = mRecyclerView.computeVerticalScrollOffset();
                if (mScrollDisplacement > MediaConstants.CONST_ZERO) {
                    mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT,
                            mScrollDisplacement, mRecyclerView);
                } else {
                    mScroll.initialize(MediaConstants.LISTVIEW_ITEM_HIEGHT, initialPosition, mRecyclerView);
                    mScrollDisplacement = initialPosition;
                }
            } else {
                mListPageScrollerFragment.initialize(mRecyclerView.getHeight());
            }
            // removing OnGlobalLayoutListener to avoid continues call to this
            if (mRecyclerView != null && mSiriusxmCommonViewUpdate != null) {
                mSiriusxmCommonViewUpdate.unRegisterGlobalLayoutListener(mGlobalLayoutListener, mRecyclerView);
            }
        };
        if (mSiriusxmCommonViewUpdate != null) {
            mSiriusxmCommonViewUpdate.registerGlobalLayoutListener(mGlobalLayoutListener, mRecyclerView);
        }
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    public void onTuneKnobBrowseEnter() {
        if (mParentListener != null) {
            if (mParentListener.getCurrentFragment() == MediaConstants.FragmentsTag.SXM_SPORTS_TEAM_FRAGMENT) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_TEAM_TUNEKNOB_BROWSEENTER);
                //Item Selection.
                View view = mSportsTeamLayout.findViewByPosition(mSelectedItemPosition);
                mBrowseEnterperformed = true;
                if (view != null) {
                    FrameLayout rootView = view.findViewById(R.id.frame_layout_sports_container);
                    rootView.performClick();
                    rootView.setPressed(true);
                    new Handler().postDelayed(() -> rootView.setPressed(false), 100);
                }
                if (mAudioManager != null) {
                    mAudioManager.playSoundEffect(AudioManager.FX_KEY_CLICK);
                }
            }
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.log(Log.DEBUG, MediaConstants.TAG, "Tune knob scroll right action in super category fragment");
        if (mParentListener != null) {
            if (mParentListener.getCurrentFragment() == MediaConstants.FragmentsTag.SXM_SPORTS_TEAM_FRAGMENT) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_TEAM_TUNEKNOB_RIGHT_STEPSIZE, stepSize);
                // Change the selected list item position up.
                changeListItemPositionUp(stepSize);
            } else {
                // Event of scroll right.
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Tune knob scroll right action not required:"
                        + mParentListener.getCurrentFragment());
            }
        }
    }

    /**
     * @brief Method to init the Siriusxm maximum notifications reached modal.
     */
    @Override
    public void initMaxNotificationReachedModal() {
        TraceLog.entryLog();
        if (getFragmentManager() != null) {
            Fragment dialogFragment = getFragmentManager().findFragmentByTag(SiriusXmConstants
                    .SIRIUSXM_MAX_NOTIFICATION_REACHED);
            FragmentTransaction fragmentTransaction = getFragmentManager().beginTransaction();
            if (dialogFragment == null) {
                SiriusxmMaxNotificationReachedSports siriusxmMaxNotificationReachedSports = new
                        SiriusxmMaxNotificationReachedSports();
                siriusxmMaxNotificationReachedSports.show(fragmentTransaction,
                        SiriusXmConstants.SIRIUSXM_MAX_NOTIFICATION_REACHED);
                siriusxmMaxNotificationReachedSports.setSiriusxmMaxNotReachedListener(this);
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionUp(int stepSize) {
        if (mLeagueTeamList != null
                && !mLeagueTeamList.isEmpty() && mSiriusxmSportsTeamAdapter != null) {
            if (mSelectedItemPosition < mSportsTeamLayout.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mSportsTeamLayout.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mSportsTeamLayout.findFirstVisibleItemPosition();
            } else {
                mSelectedItemPosition = mSelectedItemPosition + stepSize;
                if (stepSize > (mLeagueTeamList.size() - MediaConstants.DIGIT_ONE)) {
                    mSelectedItemPosition = mSelectedItemPosition % mLeagueTeamList.size();
                } else if (mSelectedItemPosition > (mLeagueTeamList.size() - MediaConstants.DIGIT_ONE)) {
                    int value = mSelectedItemPosition - (mLeagueTeamList.size() - MediaConstants.DIGIT_ONE);
                    mSelectedItemPosition = value - MediaConstants.DIGIT_ONE;
                } else {
                    TraceLog.log(Log.INFO, MediaConstants.TAG, "Invalid list position");
                }
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_TEAM_TUNEKNOB_RIGHT_HIGHLIGHT_POS,
                    mSelectedItemPosition);
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mRecyclerView.post(() -> {
                mRecyclerView.scrollToPosition(mSelectedItemPosition);
                updateSelectedListItem(mSelectedItemPosition);
            });
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "list item selection not updated");
        }
    }

    /**
     * @brief Method to highlight list item in sports league fragment.
     * @param position : Position of selected item.
     */
    private void updateSelectedListItem(int position) {
        if (mSiriusxmSportsTeamAdapter != null) {
            mSiriusxmSportsTeamAdapter.updateSelectedListItem(position);
        }
    }

    /**
     * @brief Method to get the listener of tune knob scrolled left.
     * @param stepSize : Rotated step size of tune knob.
     */
    public void onTuneKnobScrolledLeft(int stepSize) {
        if (mParentListener != null) {
            if (mParentListener.getCurrentFragment() == MediaConstants.FragmentsTag.SXM_SPORTS_TEAM_FRAGMENT) {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_TEAM_TUNEKNOB_LEFT_STEPSIZE, stepSize);
                changeListItemPositionDown(stepSize);
            } else {
                // Event of scroll left.
                TraceLog.log(Log.INFO, MediaConstants.TAG, "Tune knob scroll left action not required:"
                        + mParentListener.getCurrentFragment());
            }
        }
    }

    /**
     * @brief Method to change the selected list item position down.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void changeListItemPositionDown(int stepSize) {
        if (mLeagueTeamList != null && !mLeagueTeamList.isEmpty() && mSiriusxmSportsTeamAdapter != null) {
            if (mSelectedItemPosition < mSportsTeamLayout.findFirstVisibleItemPosition()
                    || mSelectedItemPosition > mSportsTeamLayout.findLastVisibleItemPosition()) {
                mSelectedItemPosition = mSportsTeamLayout.findLastVisibleItemPosition();
            } else {
                int value = mSelectedItemPosition - stepSize;
                mSelectedItemPosition = value % mLeagueTeamList.size();
                if (mSelectedItemPosition < MediaConstants.CONST_ZERO) {
                    mSelectedItemPosition = mLeagueTeamList.size() + mSelectedItemPosition;
                }
            }
            mLogUtility.info(SiriusxmHmiLogIds.SXM_SPORTS_TEAM_TUNEKNOB_LEFT_HIGHLIGHT_POS,
                    mSelectedItemPosition);
            // Making first time scrolled true.
            mIsFirstTimeScrolled = true;
            mRecyclerView.post(() -> {
                mRecyclerView.scrollToPosition(mSelectedItemPosition);
                updateSelectedListItem(mSelectedItemPosition);
            });
        } else {
            TraceLog.log(Log.INFO, MediaConstants.TAG, "list item selection not updated");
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
     * @brief Method called when view is loaded.
     */
    @Override
    public void onViewLoaded() {
        TraceLog.entryLog();
        manageHkSubscription();
        //Method to set current fragment in Lifecycle manager.
        PopupLifeCycleManager.getInstance().setCurrentFragment(
                PopupLifeCycleManager.FragmentId.SIRIUSXM_SPORTS_TEAM_FRAG);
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
     * @brief Method to handle back btn action.
     */
    private void manageBackBtnClick() {
        TraceLog.entryLog();
        dismiss();
        mIsCloseClicked = true;
        TraceLog.exitLog();
    }

    /**
     * @brief Method to notify back btn click.
     */
    @Override
    public void onBackButtonPressed() {
        TraceLog.entryLog();
        int currentFragment = PopupLifeCycleManager.getInstance().getCurrentFragment();
        if (SIRIUSXM_SPORTS_TEAM_FRAG == currentFragment) {
            manageBackBtnClick();
        } else {
            TraceLog.log(Log.INFO, TAG, "current fragment is not SiriusXmSportsTeam Fragment.");
        }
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
     * @brief Method to manage hard key subscription.
     */
    private void manageHkSubscription() {
        TraceLog.entryLog();
        if (MediaUtils.isEightPointFour(mContext)) {
            if (mImageBack != null && mImageBack.getVisibility() == View.VISIBLE) {
                mCommonPopupPresenter.subscribeHkBackBtn();
                mIsHkRegistered = Boolean.TRUE;
                TraceLog.log(Log.INFO, TAG,
                        String.format("subscribeHKBackBtn called from %s", this.getClass().getName()));
            } else {
                mLogUtility.info(SiriusxmHmiLogIds.SXM_INIT_SPORTS_TEAM_FRAGMENT,
                        "manageHkSubscription :mImageBack is NULL");
            }
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_INIT_SPORTS_TEAM_FRAGMENT,
                    "manageHkSubscription :Screen variant is not 8.4");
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
                mLogUtility.info(SiriusxmHmiLogIds.SXM_INIT_SPORTS_TEAM_FRAGMENT,
                        "manageHkUnsubscription :mImageBack is NULL");
            }
        } else {
            TraceLog.log(Log.INFO, TAG, "Screen variant is not 8.4");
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
}