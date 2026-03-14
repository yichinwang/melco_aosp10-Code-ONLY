/**
 * @file      SiriusxmLinearTunerFragment.java.
 * @brief     This file contains Siriusxm Linear Tuner Fragment implementation
 *            for displaying channel list.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED.
 * @author    Hemen.
 */

package com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.RecyclerView;

import com.mitsubishielectric.ahu.app.media.R;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaUtils;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusXmConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.SiriusxmHmiLogIds;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.ISiriusxmLinearTunerPresenter;
import com.mitsubishielectric.ahu.app.media.presentation.presenter.siriusxm.SiriusxmLinearTunerPresenterImpl;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaBaseFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.MediaFragment;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.adapter.SiriusxmLinearTunerChannelListAdapter;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.layoutmanager.CenterLayoutManager;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.layoutmanager.CustomLinearSnapHelper;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.layoutmanager.LinearTunerTimerTask;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.DirectTuneCallback;
import com.mitsubishielectric.ahu.app.media.presentation.view.siriusxm.listener.LinearTunerCallback;
import com.mitsubishielectric.ahu.lib.commoncomponents.scrollbar.view.FastScrollRecyclerView;
import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.Timer;
import java.util.TimerTask;

/**
 * @brief Implementation of SiriusxmLinearTunerFragment class.
 *        It displays Channel list and shows prev/next channel in focused centered zoom position.
 *        It extends MediaBaseFragment class,
 *        also implements ISiriusxmLinearTunerView class and LinearTunerClickListener.
 */
public class SiriusxmLinearTunerFragment extends MediaBaseFragment
        implements ISiriusxmLinearTunerView, View.OnClickListener, View.OnTouchListener,
        View.OnLongClickListener {

    /**
     * Variable to store TAG of class name.
     */
    private static final String TAG = SiriusXmConstants.XM_TAG;

    /**
     * Variable to store object of ISiriusxmLinearTunerPresenter.
     */
    private ISiriusxmLinearTunerPresenter mSiriusxmLinearTunerPresenter;

    /**
     * Variable to store object of Recycler view - channel list.
     */
    private FastScrollRecyclerView mRecyclerView;

    /**
     * Variable to store view of next button.
     */
    private LinearLayout mNextButton;

    /**
     * Variable to store view of previous button.
     */
    private LinearLayout mPrevButton;

    /**
     * Variable to store object of InflatedView.
     */
    private View mInflatedView = null;

    /**
     * Variable to store object of SiriusxmLinearTunerChannelListAdapter.
     */
    private SiriusxmLinearTunerChannelListAdapter mAdapter;

    /**
     * Variable to store object of CenterLayoutManager.
     */
    private CenterLayoutManager mLayoutManager;

    /**
     * Variable to store object of SnapHelper.
     */
    private CustomLinearSnapHelper mSnapHelper;

    /**
     * Variable to store the direction of scrolling.
     */
    private boolean mRightScroll = false;

    /**
     * Variable to store MyOnScrollListener instance.
     */
    private MyOnScrollListener mOnScrollListener;

    /**
     * Variable to store ui width.
     */
    private int mScreenWidth = MediaConstants.CONST_ZERO;

    /**
     * Variable to store list item width.
     */
    private int mCellWidth = MediaConstants.CONST_ZERO;

    /**
     * LogUtility Instance
     */
    private LogUtility mLogUtility;

    /**
     * Variable to delay the closing of the linear tuner tuner.
     */
    private Handler mTuneHandler;

    /**
     * Variable to store linear tuner callback.
     */
    private LinearTunerCallback mLinearTunerCallback;

    /**
     * Variable to store object of metadata.
     */
    private TextView mTextViewMetaData;

    /**
     * Variable to check click was seek up/ seek down.
     */
    private boolean mIsSeekDownClicked = false;

    /**
     * Variable to check seek up via touch is pressed or not.
     */
    private boolean mIsSeekUpDownSoftKeyPressed = false;

    /**
     * Variable to check if tune knob is scrolled.
     */
    private boolean mIsTuneKnobScrolled = false;

    /**
     * Variable to check seek up via CAN tool SWC is pressed or not.
     */
    private boolean mIsSeekUpDownHardKeyPressed = false;

    /**
     * Variable to store recycler view item scroll position.
     */
    private int mScrolledPosition = MediaConstants.INVALID_POSITION;

    /**
     * Variable to store direct tune callback.
     */
    private DirectTuneCallback mDirectTuneCallback;

    /**
     * Variable to store instance of LinearTunerTimerTask.
     */
    private LinearTunerTimerTask mLinearTunerTimerTask;

    /**
     * @brief SiriusxmLinearTunerFragment constructor.
     */
    public SiriusxmLinearTunerFragment() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mSiriusxmLinearTunerPresenter = new SiriusxmLinearTunerPresenterImpl(this);
        initBaseFragment(mSiriusxmLinearTunerPresenter);
        mTuneHandler = new Handler();
        mLinearTunerTimerTask = new LinearTunerTimerTask();
    }

    /**
     * @brief  Factory method to do transaction.
     *         It uses PlayingFragment main container to do the Transaction.
     * @param  fragmentManager : Fragment Manager.
     * @param  channelIndex : Channel Index, passed from NowPlayingScreen.
     * @param  channelMode : Channel Play head mode, either Prev or Next.
     * @return SiriusxmLinearTunerFragment : Instance of {@link SiriusxmLinearTunerFragment}.
     */
    public static SiriusxmLinearTunerFragment initLinearTunerFragment(
            FragmentManager fragmentManager, int channelIndex, int channelMode,
            DirectTuneCallback directTuneCallback) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "initLinearTunerFragment()");
        LogUtility mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_INIT, "initLinearTunerFragment()");
        SiriusxmLinearTunerFragment linearTunerFragment =
                (SiriusxmLinearTunerFragment) fragmentManager
                        .findFragmentByTag(SiriusXmConstants.LINEAR_TUNER_TAG);
        if (linearTunerFragment == null) {
            linearTunerFragment = new SiriusxmLinearTunerFragment();
            Bundle bundle = new Bundle();
            bundle.putInt(MediaConstants.BUNDLE_CHANNEL_INDEX, channelIndex);
            bundle.putInt(MediaConstants.BUNDLE_CHANNEL_MODE, channelMode);
            bundle.putParcelable(MediaConstants.BUNDLE_DIRECT_TUNE_PARCEL_KEY, directTuneCallback);
            linearTunerFragment.setArguments(bundle);
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.add(R.id.relative_layout_media_info_container,
                    linearTunerFragment, SiriusXmConstants.LINEAR_TUNER_TAG);
            fragmentTransaction.addToBackStack(null);
            fragmentTransaction.commitAllowingStateLoss();
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_FAILED_TO_INITIALIZE_THE_TRANSACTION);
        }
        TraceLog.exitLog();
        return linearTunerFragment;
    }

    /**
     * @brief Fragment Lifecycle method.
     * @param savedInstanceState : Object of Bundle.
     *        It has the index position of Current Playing Channel,
     *        passed from Now Playing.
     */
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "onCreate()");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_ON_CREATE);
        // Initialize the SiriusxmLinearTunerPresenter.
        bundleOperation(getArguments());
        // Initialize Fast scroll
        mLinearTunerTimerTask.init(() -> {
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    TraceLog.log(Log.INFO, TAG, "runOnUiThread handler executed");
                    if (mIsSeekDownClicked) {
                        onFastScroll(mPrevButton);
                    } else {
                        onFastScroll(mNextButton);
                    }
                });
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief  Fragment life cycle method onCreateView.
     * @param  inflater : Object of LayoutInflater.
     * @param  container : Object of ViewGroup.
     * @param  savedInstanceState : Object of Bundle.
     * @return view : Inflated view of the current fragment.
     */
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_ON_CREATE_VIEW);
        mInflatedView = inflater.inflate(R.layout.fragment_linear_tuner, container, false);
        if (mLinearTunerCallback != null) {
            mLinearTunerCallback.linearTunerFragmentCreated();
            TraceLog.log(Log.INFO, TAG, "SiriusxmMetadataFragment background removed");
        } else {
            mLogUtility.info(
                    SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_ON_CREATE_VIEW_METADATA_FRAGMENT_INSTANCE_NULL);
        }

        // Initialize the views.
        setUpViewsAndListener(mInflatedView);

        //Initialize the Handler for Runnable.
        mSiriusxmLinearTunerPresenter.initHandler();

        //Initialize the Runnable for exit logic.
        mSiriusxmLinearTunerPresenter.setUpRunnable();

        //For calculating current display metrics.
        displayMetricsCalculator();

        // Initialize the RecyclerView.
        setUpRecycler();

        // Initialize the SnapHelper for Center Item snapping.
        setUpSnapHelper();

        // Initialize listener for horizontal scroll.
        setUpScroll();

        // Request Channel list from Presenter
        requestListFromPresenter();

        // Start tracking user non interaction time.
        mSiriusxmLinearTunerPresenter.startTrackingIdleState();
        // Touch listener for blocking portion.
        mInflatedView.setOnTouchListener((view, event) -> onLinearTunerTouch(view));

        // Disable pager swipe.
        if (getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(MediaFragment.class.getSimpleName());
            if (fragment instanceof MediaFragment) {
                ((MediaFragment) fragment).enableOrDisablePagerSwipe(false);
                ((MediaFragment) fragment).showHideMediaTab(false);
            }
        }
        TraceLog.exitLog();
        return mInflatedView;
    }

    /**
     * @brief Fragment Lifecycle method onAttach.
     * @param context : Context object.
     */
    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        TraceLog.log(Log.INFO, TAG, "onAttach");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_ON_ATTACH);
    }

    /**
     * @brief Fragment Lifecycle method onResume.
     */
    @Override
    public void onResume() {
        super.onResume();
        mSiriusxmLinearTunerPresenter.startTrackingIdleState();
        TraceLog.log(Log.INFO, TAG, "onResume");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_ON_RESUME);
        mSiriusxmLinearTunerPresenter.setCurrentFragment(MediaConstants.FragmentsTag.SXM_LINEAR_TUNER_FRAGMENT);
    }

    /**
     * @brief Fragment Lifecycle method onPause.
     */
    @Override
    public void onPause() {
        super.onPause();
        navigateBackToNowPlaying();
        TraceLog.log(Log.INFO, TAG, "onPause");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_ON_PAUSE);
        if (mSiriusxmLinearTunerPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_LINEAR_TUNER_FRAGMENT) {
            String status = "SiriusxmLinearTunerFragment : onPause "
                    + mSiriusxmLinearTunerPresenter.getCurrentFragment();
            TraceLog.log(Log.INFO, TAG, status);
            mLogUtility.info(SiriusxmHmiLogIds.SXM_CURRFRAG_VALUE, status);
            mSiriusxmLinearTunerPresenter.setCurrentFragment(MediaConstants.FragmentsTag.PLAYING_FRAGMENT);
        }
    }

    /**
     * @brief Fragment life cycle method onStop.
     */
    @Override
    public void onStop() {
        super.onStop();
        mSiriusxmLinearTunerPresenter.stopTrackingIdleState();
        TraceLog.log(Log.INFO, TAG, "onStop");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_ON_STOP);
    }

    /**
     * @brief Method to get the listener of tune knob browse enter pressed.
     */
    @Override
    public void onTuneKnobBrowseEnter() {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_SCROLL_FOCUS_TO_POSITION,
                "onTuneKnobBrowseEnter :" + mScrolledPosition);
        if (mIsSeekUpDownSoftKeyPressed) {
            TraceLog.log(Log.INFO, TAG, "onTuneKnobBrowseEnter touch scrolling ongoing");
            if (mLinearTunerTimerTask != null) {
                TraceLog.log(Log.INFO, TAG, "Timer stopped because knob priority");
                mLinearTunerTimerTask.stopTimer();
                performBrowseEnterWithDelay();
                return;
            }
        }
        browseEnterClick();
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get the listener of tune knob scrolled right.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledRight(int stepSize) {
        TraceLog.entryLog();
        mIsTuneKnobScrolled = true;
        TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action in LinearTuner fragment"
                + " " + "mIsNextPreviousIconTouched" + " "
                + mIsSeekUpDownSoftKeyPressed + "mIsSeekUpDownPressed"
                + mIsSeekUpDownHardKeyPressed + "stepSize"
                + stepSize);

        // if seek up icon is long pressed(soft key), then knob scroll
        // should not work. But if SWC seek is pressed and knob is turned,
        // then it should cancel the scroll and on the next knob scroll, it should start to scroll.
        if (mSiriusxmLinearTunerPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_LINEAR_TUNER_FRAGMENT
                && !mIsSeekUpDownSoftKeyPressed && mIsSeekUpDownHardKeyPressed) {
            if (mLinearTunerTimerTask != null) {
                TraceLog.log(Log.INFO, TAG, "Timer stopped because nobe priority");
                mLinearTunerTimerTask.stopTimer();
                mIsSeekUpDownHardKeyPressed = false;
                return;
            }
        }
        if (mSiriusxmLinearTunerPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_LINEAR_TUNER_FRAGMENT && !mIsSeekUpDownSoftKeyPressed) {
            // Change the selected list item position up.
            scrollToRight(stepSize);
        } else {
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action not required:"
                    + mSiriusxmLinearTunerPresenter.getCurrentFragment());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Tune method to change the selected list item position up.
     * @param stepSize : Rotated step size of tune knob.
     */
    @Override
    public void onTuneKnobScrolledLeft(int stepSize) {
        TraceLog.entryLog();
        mIsTuneKnobScrolled = true;
        TraceLog.log(Log.INFO, TAG, "Tune knob scroll left action in LinearTuner fragment"
                + " " + "mIsNextPreviousIconTouched" + " "
                + mIsSeekUpDownSoftKeyPressed + "mIsSeekUpDownPressed"
                + mIsSeekUpDownHardKeyPressed + "stepSize"
                + stepSize);

        // if seek up icon is long pressed(soft key), then knob
        // scroll should not work. But if SWC seek is pressed and knob is turned,
        // then it should cancel the scroll and on the next knob scroll, it should start to scroll.
        if (mSiriusxmLinearTunerPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_LINEAR_TUNER_FRAGMENT
                && !mIsSeekUpDownSoftKeyPressed && mIsSeekUpDownHardKeyPressed) {
            if (mLinearTunerTimerTask != null) {
                TraceLog.log(Log.INFO, TAG, "Timer stopped because nobe priority");
                mLinearTunerTimerTask.stopTimer();
                mIsSeekUpDownHardKeyPressed = false;
                return;
            }
        }
        if (mSiriusxmLinearTunerPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_LINEAR_TUNER_FRAGMENT && !mIsSeekUpDownSoftKeyPressed) {
            // Change the selected list item position up.
            scrollToLeft(stepSize);
        } else {
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "Tune knob scroll right action not required:"
                    + mSiriusxmLinearTunerPresenter.getCurrentFragment());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Tune method to fast scroll channel list on seek up button long press.
     */
    @Override
    public void onSeekUpKeyLongPress() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "SWC seek up long press action"
                + " in LinearTuner fragment S/K pressed status"
                + mIsSeekUpDownSoftKeyPressed
                + "Tune knob rotated status"
                + mIsTuneKnobScrolled);
        mIsSeekUpDownHardKeyPressed = true;
        //Check if S/K touch is pressed or Tune knob is rotated.
        // Based on the that, SWC seek up is executed.
        if (mSiriusxmLinearTunerPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_LINEAR_TUNER_FRAGMENT
                && !mIsSeekUpDownSoftKeyPressed && !mIsTuneKnobScrolled) {
            mIsSeekDownClicked = false;
            // Change the selected list item position up.
            if (mLinearTunerTimerTask != null) {
                mLinearTunerTimerTask.startTimer();
                TraceLog.log(Log.INFO, TAG, "Timer started");
            }
        } else {
            // Event of scroll right.
            TraceLog.log(Log.INFO, TAG, "SWC seek up long press action not required:"
                    + mSiriusxmLinearTunerPresenter.getCurrentFragment());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Tune method to fast scroll channel list on seek down button long press.
     */
    @Override
    public void onSeekDownKeyLongPress() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "SWC seek down long press action"
                + " in LinearTuner fragment S/K pressed status"
                + mIsSeekUpDownSoftKeyPressed
                + "Tune knob rotated status"
                + mIsTuneKnobScrolled);
        mIsSeekUpDownHardKeyPressed = true;
        //Check if S/K touch is pressed or Tune knob is rotated.
        // Based on the that, SWC seek down is executed.
        if (mSiriusxmLinearTunerPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_LINEAR_TUNER_FRAGMENT
                && !mIsSeekUpDownSoftKeyPressed && !mIsTuneKnobScrolled) {
            mIsSeekDownClicked = true;
            // Change the selected list item position down.
            if (mLinearTunerTimerTask != null) {
                mLinearTunerTimerTask.startTimer();
                TraceLog.log(Log.INFO, TAG, "Timer started");
            }
        } else {
            // Event of scroll left.
            TraceLog.log(Log.INFO, TAG, "SWC seek down long press action not required:"
                    + mSiriusxmLinearTunerPresenter.getCurrentFragment());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Tune method to stopTimer fast scroll channel list on seek release.
     */
    @Override
    public void onSeekDownKeyRelease() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "Tune knob seek release press action in LinearTuner fragment");
        mIsSeekUpDownHardKeyPressed = false;

        // When seek up is pressed, then click on the soft key seek up(touch).
        // Touch should register and scrolling should keep on going. When swc is released,
        // scrolling should not stop because touch is still ongoing.
        if (mSiriusxmLinearTunerPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_LINEAR_TUNER_FRAGMENT && !mIsSeekUpDownSoftKeyPressed) {
            if (mLinearTunerTimerTask != null) {
                mLinearTunerTimerTask.stopTimer();
            }
        } else {
            // Event of stopTimer scroll.
            TraceLog.log(Log.INFO, TAG, "Tune knob seek release press action not required:"
                    + mSiriusxmLinearTunerPresenter.getCurrentFragment());
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Fragment Lifecycle method onDestroyView.
     */
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Enable pager swipe
        if (getActivity() != null) {
            Fragment fragment = getActivity().getSupportFragmentManager()
                    .findFragmentByTag(MediaFragment.class.getSimpleName());
            if (fragment instanceof MediaFragment) {
                ((MediaFragment) fragment).enableOrDisablePagerSwipe(true);
                ((MediaFragment) fragment).showHideMediaTab(true);
            }
        }
        cleanupLinearTunerResources();
        if (mLinearTunerCallback != null) {
            mLinearTunerCallback.linearTunerFragmentDestroyed();
            TraceLog.log(Log.INFO, TAG, "SiriusxmMetadataFragment background removed");
        } else {
            mLogUtility.info(
                    SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_ON_DESTROY_VIEW_METADATA_FRAGMENT_INSTANCE_NULL);
        }
        TraceLog.log(Log.INFO, TAG, "onDestroyView");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_ON_DESTROY_VIEW);
        // Quit handler thread which is used for fast scroll.
        if (mLinearTunerTimerTask != null) {
            mLinearTunerTimerTask.quitTimer();
        }
    }

    /**
     * @brief Method to handle the click of notification icon.
     * @param view : View objects.
     */
    @Override
    public void onClick(View view) {
        int viewId = view.getId();
        if (viewId == R.id.main_layout_container) {
            TraceLog.log(Log.INFO, TAG, "onClick : LT Parent layout ");
            mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_ON_CLICK_LT_PARENT_LAYOUT);
            //onclick in root - linear layout, resets the IDLE state timer.
            mSiriusxmLinearTunerPresenter.stopTrackingIdleState();
            mSiriusxmLinearTunerPresenter.startTrackingIdleState();
        } else if (viewId == R.id.button_close) {
            navigateBackToNowPlaying();
        } else if (viewId == R.id.linear_layout_sxm_direct_tune_icon) {
            mSiriusxmLinearTunerPresenter.removeTunerCallbacksAndMessages();
            mDirectTuneCallback.addDirectTune();
            mTuneHandler.postDelayed(() -> {
                navigateBackToNowPlaying();
                setBackGroundOnExit();
            }, 1000);

        } else if (viewId == R.id.linear_layout_sxm_next_icon) {
            scrollToRight(MediaConstants.SIZE_ONE);
        } else if (viewId == R.id.linear_layout_sxm_previous_icon) {
            scrollToLeft(MediaConstants.SIZE_ONE);
        } else {
            mSiriusxmLinearTunerPresenter.stopTrackingIdleState();
            mSiriusxmLinearTunerPresenter.startTrackingIdleState();
        }
    }

    /**
     * @brief Method to notify status after tune channel initiated - onSuccess.
     * @param status : Channel Tuning Status.
     */
    @Override
    public void onSuccessTuningChannel(int status) {
        TraceLog.log(Log.INFO, TAG, "onSuccessTuningChannel()");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_ON_SUCCESS_TUNING_CHANNEL);
    }

    /**
     * @brief Method to notify status after tune channel initiated - Failed.
     * @param status : Channel Tuning Status.
     */
    @Override
    public void onFailedTuningChannel(int status) {
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_ON_FAILED_TUNING_CHANNEL);
    }

    /**
     * @brief Method to setup Adapter and
     *        notify latest changes to Adapter.
     */
    @Override
    public void setAdapter() {
        TraceLog.log(Log.INFO, TAG, "setAdapter()");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_SET_ADAPTER);
        mAdapter = new SiriusxmLinearTunerChannelListAdapter(mSiriusxmLinearTunerPresenter,
                getContext());
        mRecyclerView.stopScroll();
        mRecyclerView.setAdapter(mAdapter);
    }

    /**
     * @brief Navigate Back to Sirius xm - Now Playing.
     *        Only removing from back stack, no Transaction involved.
     */
    @Override
    public void navigateBackToNowPlaying() {
        TraceLog.log(Log.INFO, TAG, "navigateBackToNowPlaying()");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_NAVIGATE_BACK_TO_NOW_PALYING);
        if (getFragmentManager() != null && !getFragmentManager().isStateSaved()) {
            getFragmentManager().popBackStack();
        } else {
            mLogUtility.info(
                    SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_NAVIGATE_BACK_TO_NOW_PLAYING_UNABLE_TO_POPSTACK);
        }
    }

    /**
     * @brief Siriusxm playing page unSelected.
     */
    public void onPageUnSelected() {
        navigateBackToNowPlaying();
    }

    /**
     * @brief To scroll the list to particular position.
     * @param position : Position of the list.
     * @param channelListSize : Channel list size.
     */
    @Override
    public void scrollFocusToPosition(int position, int channelListSize) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "scrollFocusToPosition:Position" + position);
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_SCROLL_FOCUS_TO_POSITION,
                "scrollFocusToPosition:" + position);
        mScrolledPosition = position;
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                if (channelListSize != MediaConstants.CONST_ZERO && mLayoutManager != null) {
                    int offset = ((mScreenWidth / MediaConstants.CONST_TWO) - (mCellWidth / MediaConstants.CONST_TWO));
                    int calculatedPosition = (channelListSize
                            * SiriusxmConstants.LIST_MAX_THRESHOLD / MediaConstants.CONST_TWO)
                            + (position % channelListSize);
                    TraceLog.log(Log.INFO, TAG, "scrollFocusToPosition:calculatedPosition" + calculatedPosition);
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_SCROLL_FOCUS_TO_POSITION,
                            "calculatedPosition :" + calculatedPosition);
                    mLayoutManager.scrollToPositionWithOffset(calculatedPosition, offset);
                } else {
                    mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_SCROLL_FOCUS_TO_POSITION,
                            "Channel list is empty");
                }
            });
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_SCROLL_FOCUS_TO_POSITION,
                    "getActivity() is empty");
        }
        TraceLog.exitLog();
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
     * @brief Method to set the background image while exiting linear tuner.
     */
    @Override
    public void setBackgroundImageOnExit() {
        setBackGroundOnExit();
    }

    /**
     * @brief Method to set meta data info.
     * @param artistName : Focussed channel artist name.
     * @param trackName : Focussed channel track name
     */
    @Override
    public void setMetaDataInfo(String artistName, String trackName) {
        String hyphen;
        if (artistName.trim().isEmpty() || trackName.trim().isEmpty()) {
            hyphen = MediaConstants.EMPTY_STRING;
        } else {
            hyphen = MediaConstants.EMPTY_SPACE_STRING + MediaConstants.HYPHEN_STRING
                    + MediaConstants.EMPTY_SPACE_STRING;
        }
        String metaInfo = artistName + hyphen + trackName;
        if (mTextViewMetaData != null) {
            mTextViewMetaData.setText(metaInfo);
        }
    }

    /**
     * @brief Method to scroll the list items to right.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void scrollToRight(int stepSize) {
        TraceLog.entryLog();
        mRecyclerView.post(() ->
                mRecyclerView.smoothScrollBy(mCellWidth * stepSize, MediaConstants.CONST_ZERO));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to scroll the list items to left.
     * @param stepSize : Rotated step size of tune knob.
     */
    private void scrollToLeft(int stepSize) {
        TraceLog.entryLog();
        mRecyclerView.post(() ->
                mRecyclerView.smoothScrollBy(-mCellWidth * stepSize, MediaConstants.CONST_ZERO));
        TraceLog.exitLog();
    }

    /**
     *  @brief Method for bundle operation for setting up channel Index.
     *  @param bundle : Passed bundle from Now Playing.
     */
    private void bundleOperation(Bundle bundle) {
        if (bundle != null) {
            mSiriusxmLinearTunerPresenter
                    .setChannelModeIndex(bundle.getInt(MediaConstants.BUNDLE_CHANNEL_INDEX),
                            bundle.getInt(MediaConstants.BUNDLE_CHANNEL_MODE));
            mDirectTuneCallback = bundle.getParcelable(MediaConstants.BUNDLE_DIRECT_TUNE_PARCEL_KEY);
        } else {
            mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_BUNDLE_OPERATION_BUNDLE_NULL);
        }
    }


    /**
     * @brief Method to perform browse enter after stopping the scroll when S/K seek is pressed.
     */
    private void performBrowseEnterWithDelay() {
        TraceLog.log(Log.INFO, TAG, "performBrowseEnterWithDelay entered");
        TraceLog.entryLog();
        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                browseEnterClick();
            }
        }, SiriusXmConstants.SIRIUS_BROWSE_ENTER_DELAY);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to perform the browse enter click.
     */
    private void browseEnterClick() {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "browseEnterClick entered");
        if (mSiriusxmLinearTunerPresenter.getCurrentFragment()
                == MediaConstants.FragmentsTag.SXM_LINEAR_TUNER_FRAGMENT) {
            int channelListSize = mSiriusxmLinearTunerPresenter.getChannelListSize();
            mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_SCROLL_FOCUS_TO_POSITION,
                    "onTuneKnobBrowseEnter - channelListSize:" + channelListSize);
            if (mScrolledPosition != mSiriusxmLinearTunerPresenter.getChannelIndex()
                    && mScrolledPosition != channelListSize - MediaConstants.INDEX_ONE
                    && mScrolledPosition != MediaConstants.INVALID_POSITION) {
                // Tuning to focused channel via Tune Knob.
                mSiriusxmLinearTunerPresenter.onTuneKnobTuneChannel(mScrolledPosition);
            } else {
                navigateBackToNowPlaying();
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to initiate view and add click listener interface.
     * @param view : View, inflated view.
     */
    private void setUpViewsAndListener(View view) {
        TraceLog.exitLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_SET_UP_VIEWS_AND_LISTENER);
        mRecyclerView = view.findViewById(R.id.recycler_fragment_linear_tuner_channel_list);
        ImageButton closeButton = view.findViewById(R.id.button_close);
        closeButton.setOnClickListener(this);
        ConstraintLayout mainContainer = view.findViewById(R.id.main_layout_container);
        mainContainer.setOnClickListener(this);
        mNextButton = view.findViewById(R.id.linear_layout_sxm_next_icon);
        mNextButton.setOnClickListener(this);
        mNextButton.setOnTouchListener(this);
        mNextButton.setOnLongClickListener(this);
        mPrevButton = view.findViewById(R.id.linear_layout_sxm_previous_icon);
        mPrevButton.setOnClickListener(this);
        mPrevButton.setOnTouchListener(this);
        mPrevButton.setOnLongClickListener(this);
        LinearLayout tuneButton = view.findViewById(R.id.linear_layout_sxm_direct_tune_icon);
        tuneButton.setOnClickListener(this);
        mTextViewMetaData = view.findViewById(R.id.text_top_bar_metadata);
        TextView textChannelSymbol1 = view.findViewById(R.id.text_channel_symbol1);
        textChannelSymbol1.setText(getContext().getResources()
                .getText(hmi.common.resources.R.string.media_siriusxm_channel_constant));
        TextView textChannelSymbol2 = view.findViewById(R.id.text_channel_symbol2);
        textChannelSymbol2.setText(getContext().getResources()
                .getText(hmi.common.resources.R.string.media_siriusxm_channel_constant));
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get Channel Info List from Presenter.
     */
    private void requestListFromPresenter() {
        TraceLog.log(Log.INFO, TAG, "requestListFromPresenter()");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_REQUEST_LIST_FROM_PRESENTER);
        mSiriusxmLinearTunerPresenter.getChannelList();
    }

    /**
     * @brief Method to init RecyclerView.
     */
    private void setUpRecycler() {
        TraceLog.log(Log.INFO, TAG, "setUpRecycler()");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_SETUP_RECYCLER);
        mLayoutManager = new CenterLayoutManager(
                mInflatedView.getContext(),
                CenterLayoutManager.HORIZONTAL,
                false
        );
        mRecyclerView.setHasFixedSize(true);
        mRecyclerView.setNestedScrollingEnabled(false);
        mRecyclerView.setLayoutManager(mLayoutManager);
    }

    /**
     * @brief Method to setup SnapHelper for centering items during swipe.
     */
    private void setUpSnapHelper() {
        TraceLog.log(Log.INFO, TAG, "setUpSnapHelper()");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_SETUP_SNAP_HELPER, "setUpSnapHelper");
        mSnapHelper = new CustomLinearSnapHelper();
        mSnapHelper.attachToRecyclerView(mRecyclerView);

        mRecyclerView.setOnFlingListener(new RecyclerView.OnFlingListener() {
            /**
             * @brief  Method to get fling status.
             * @param  velocityX : X height.
             * @param  velocityY : Y height.
             * @return boolean : Status of the fling.
             */
            @Override
            public boolean onFling(int velocityX, int velocityY) {
                // Variable to check if ready to fling.
                boolean isSuccess = false; // Checkstyle issue fix.
                if (Math.abs(velocityX) > MediaConstants.SNAP_HELPER) {
                    velocityX = MediaConstants.SNAP_HELPER * (int) Math.signum((double) velocityX);
                    mRecyclerView.fling(velocityX, velocityY);
                    isSuccess = true;
                }
                return isSuccess;
            }
        });
    }

    /**
     * @brief Method to to add addOnScrollListener in recycler view.
     */
    private void setUpScroll() {
        TraceLog.log(Log.INFO, TAG, "setUpScroll()");
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_SETUP_SCROLL);
        mOnScrollListener = new MyOnScrollListener();
        mRecyclerView.addOnScrollListener(mOnScrollListener);
    }

    /**
     * @brief  Handles the touch of the linear tuner fragment.
     * @param  view : View of the linear tuner fragment.
     * @return boolean : Status of the motion action.
     */
    private boolean onLinearTunerTouch(View view) {
        TraceLog.entryLog();
        mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_ON_LINEAR_TUNER_TOUCH);
        // Disabled the parent touch of linear tuner fragment.
        view.getParent().requestDisallowInterceptTouchEvent(true);
        TraceLog.exitLog();
        return true;
    }

    /**
     * @brief Method to clean up resources - listeners, adapter, list, handler.
     */
    private void cleanupLinearTunerResources() {
        mSiriusxmLinearTunerPresenter.cleanUpResources();
        if (mLayoutManager != null) {
            mLayoutManager = null;
        }
        if (mRecyclerView != null && mOnScrollListener != null) {
            mRecyclerView.removeOnScrollListener(mOnScrollListener);
        }
        if (mAdapter != null) {
            mAdapter = null;
        }
    }

    /**
     * @brief Method to calculate the display metrics.
     */
    private void displayMetricsCalculator() {
        DisplayMetrics displaymetrics = new DisplayMetrics();
        if (getActivity() != null) {
            getActivity().getWindowManager().getDefaultDisplay()
                    .getMetrics(displaymetrics);
            mScreenWidth = displaymetrics.widthPixels;
            mCellWidth = (int) getResources().getDimension(R.dimen.siriusxm_linear_tune_item_container_width);
        }
        TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "displayMetricsCalculator: " + mCellWidth);
    }

    /**
     * @brief Method to set the LinearTunerCallback instance.
     * @param linearTunerCallback : Object of LinearTunerCallback.
     */
    public void setLinearTunerCallback(LinearTunerCallback linearTunerCallback) {
        mLinearTunerCallback = linearTunerCallback;
    }

    /**
     * @brief This method is used to fast scroll through the channel lineup.
     * @param view : Object of the view.
     */
    private void onFastScroll(View view) {
        TraceLog.entryLog();
        if (view.getId() == R.id.linear_layout_sxm_next_icon) {
            scrollToRight(MediaConstants.SIZE_ONE);
        } else if (view.getId() == R.id.linear_layout_sxm_previous_icon) {
            scrollToLeft(MediaConstants.SIZE_ONE);
        } else {
            TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "scroll is not handled");
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Setting touch listeners of the class.
     * @param view : object of View.
     */
    @Override
    public boolean onTouch(View view, MotionEvent event) {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "onTouch not handled"
                + event.getAction());
        switch (event.getAction()) {
            case MotionEvent.ACTION_MOVE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "handled action MOVE event");
                break;
            case MotionEvent.ACTION_OUTSIDE:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "handled action OUTSIDE event");
                break;
            case MotionEvent.ACTION_UP:
                mIsSeekUpDownSoftKeyPressed = false;
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "handled action UP event");
                if (mLinearTunerTimerTask != null) {
                    mLinearTunerTimerTask.stopTimer();
                }
                break;
            default:
                TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "onTouch not handled"
                        + event.getAction());
                break;
        }
        TraceLog.exitLog();
        return false;
    }

    /**
     * @brief Setting long click listeners of the class.
     *       - The linear tuner will smoothly scroll forward through the channels at 1 channel/250ms
     *       until the button is released.
     *      - If a user continues to long press for 2 seconds, the scrolling shall accelerate to 1 channel/200ms.
     *      - If a user continues to long press for over 4 seconds, the scrolling shall accelerate to
     *      1 channel/150ms.
     * @param view : object of View.
     */
    @Override
    public boolean onLongClick(View view) {
        if (view.getId() == R.id.linear_layout_sxm_next_icon) {
            mIsSeekDownClicked = false;
            stopScrollAndStartTimer();
        } else if (view.getId() == R.id.linear_layout_sxm_previous_icon) {
            mIsSeekDownClicked = true;
            stopScrollAndStartTimer();
        } else {
            TraceLog.log(Log.INFO, SiriusXmConstants.XM_TAG, "scroll is not handled");
        }
        return false;
    }

    /**
     * @brief To stop the timer and start with delay.
     */
    public void stopScrollAndStartTimer() {
        mIsSeekUpDownSoftKeyPressed = true;
        boolean isReturned = false;
        // To stop the scrolling and start the backward scroll after a delay.
        if (mLinearTunerTimerTask != null && mIsSeekUpDownHardKeyPressed) {
            TraceLog.log(Log.INFO, TAG, "Timer stopped because touch priority");
            mLinearTunerTimerTask.stopTimer();
            mIsSeekUpDownHardKeyPressed = false;
            new Timer().schedule(new TimerTask() {
                @Override
                public void run() {
                    if (mLinearTunerTimerTask != null) {
                        mLinearTunerTimerTask.startTimer();
                    }
                }
            },  SiriusXmConstants.SIRIUS_START_SCROLL_WITH_DELAY);
            isReturned = true;
        }
        if (!isReturned && mLinearTunerTimerTask != null) {
            TraceLog.log(Log.INFO, TAG, "Timer started in touch ");
            mLinearTunerTimerTask.startTimer();
        }
    }


    /**
     * @brief MyOnScrollListener.
     *        Listens to scroll changes and to be added to recycler view's addOnScrollListener.
     */
    private class MyOnScrollListener extends RecyclerView.OnScrollListener {

        /**
         * @brief Method to listen during horizontal scrolling.
         *        Idle Time Tracking methods added here for listening to scroll
         *        and reconfigure.
         * @param recyclerView : Current RecyclerView instance.
         * @param dx : Horizontal right/left direction.
         * @param dy : Horizontal up/down direction.
         *
         */
        @Override
        public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
            super.onScrolled(recyclerView, dx, dy);
            mSiriusxmLinearTunerPresenter.removeTunerCallbacksAndMessages();
            mSiriusxmLinearTunerPresenter.stopTrackingIdleState();
            mSiriusxmLinearTunerPresenter.startTrackingIdleState();
            if (dx > MediaConstants.CONST_ZERO) {
                mRightScroll = true;
            } else if (dx < MediaConstants.CONST_ZERO) {
                mRightScroll = false;
            } else {
                mLogUtility.info(
                        SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_ON_SCROLLED_NO_HORIZONTAL_SCROLLED_DIRECTION);
            }
        }

        /**
         * @brief Method to listen final scroll status change.
         *        Finding out the snap view for centered item.
         * @param recyclerView : RecyclerView instance.
         * @param newState : State after scroll stopped.
         */
        @Override
        public void onScrollStateChanged(RecyclerView recyclerView, int newState) {
            super.onScrollStateChanged(recyclerView, newState);
            TraceLog.log(Log.INFO, TAG, "onScrollStateChanged");
            mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_ON_SCROLL_STATE_CHANGED);
            if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                if (mSnapHelper != null) {
                    mSnapHelper.setSnapScrollFlag(false);
                    TraceLog.log(Log.INFO, TAG, "Snap scroll set to false when scroll is idle");
                }
                TraceLog.log(Log.INFO, TAG, "SCROLL IDLE STATE:");
                mLogUtility.info(SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_ON_SCROLL_STATE_CHANGED_SCROLL_IDLE_STATE);
                mSiriusxmLinearTunerPresenter.setIsScrolling(false);
                scrollStateIdleOperation();
                TraceLog.log(Log.INFO, TAG, "scrolling stopped");
                mIsTuneKnobScrolled = false;
            } else {
                if (mSnapHelper != null && !mSnapHelper.isSnappingScroll()) {
                    TraceLog.log(Log.INFO, TAG, "snap scroll ended");
                    mScrolledPosition = MediaConstants.INVALID_POSITION;
                } else {
                    TraceLog.log(Log.INFO, TAG, "Scroll due to snap movement:");
                }
                mSiriusxmLinearTunerPresenter.setIsScrolling(true);
                TraceLog.log(Log.INFO, TAG, "Scroll is not in Idle state:");
                mLogUtility.info(
                        SiriusxmHmiLogIds.SXM_LINEAR_TUNER_FRAGMENT_ON_SCROLL_STATE_CHANGED_SCROLL_NOT_IDLE_STATE);
            }
        }

        /**
         * @brief Method to scroll the list to left or right if focused item is dummy.
         */
        private void scrollStateIdleOperation() {
            if (mLayoutManager != null && mRecyclerView != null) {

                // Variable to store actual focused centered view
                // of centered item after scroll in idle state.
                View focusedView = mSnapHelper.findSnapView(mRecyclerView.getLayoutManager());

                if (focusedView != null) {
                    int mFocusedViewPos = mLayoutManager.getPosition(focusedView);
                    int channelListSize = mSiriusxmLinearTunerPresenter.getChannelListSize();
                    mScrolledPosition = mFocusedViewPos % channelListSize;
                    if (mScrolledPosition == (channelListSize - MediaConstants.CONST_ONE)) {
                        onScrolledDirectionFinder(mFocusedViewPos);
                    }
                    if (mScrolledPosition != mSiriusxmLinearTunerPresenter.getChannelIndex()
                            && mScrolledPosition != channelListSize - MediaConstants.INDEX_ONE) {
                        // Tuning to focused channel.
                        mSiriusxmLinearTunerPresenter.onFocusChannelTuning(mScrolledPosition);
                    }
                }
            }
        }

        /**
         * @brief Method to find direction while scrolling.
         * @param mFocusedViewPos : Focused view position
         */
        private void onScrolledDirectionFinder(int mFocusedViewPos) {
            if (mRightScroll) {
                // Right scroll- reached 1st element,jump to first index.
                mRecyclerView.smoothScrollToPosition(mFocusedViewPos
                        + MediaConstants.CONST_ONE);
            } else {
                // Left scroll- reached 1st element,jump to last index.
                mRecyclerView.smoothScrollToPosition(mFocusedViewPos
                        - MediaConstants.CONST_ONE);
            }
        }
    }

    /**
     * @brief Method to set the background image while exiting linear tuner.
     */
    private void setBackGroundOnExit() {
        if (mLinearTunerCallback != null) {
            mLinearTunerCallback.setBackgroundOnExit();
        }
    }
}