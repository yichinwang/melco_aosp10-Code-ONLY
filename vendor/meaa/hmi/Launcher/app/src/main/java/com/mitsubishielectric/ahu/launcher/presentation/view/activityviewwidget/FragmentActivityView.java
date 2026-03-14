/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.launcher.presentation.view.activityviewwidget;

import android.annotation.SuppressLint;
import android.app.ActivityView;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.os.HandlerThread;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.launcher.R;
import com.mitsubishielectric.ahu.launcher.presentation.LauncherApp;
import com.mitsubishielectric.ahu.launcher.presentation.di.DependencyProvider;
import com.mitsubishielectric.ahu.launcher.presentation.view.pageslist.Launcher;

import com.mitsubishielectric.ahu.hmi.support.systemui.ActivityViewStateInformationManager;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.LinkedList;
import java.util.List;


/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public class FragmentActivityView extends Fragment {

    private static final String LOG_TAG = FragmentActivityView.class.getSimpleName();
    public static final String ARG_ACTIVITY_VIEW_COMPONENT_NAME = "_arg_activity_view_component_name_";
    public static final String ARG_ACTIVITY_VIEW_FULLSCREEN_COMPONENT_NAME = "_arg_activity_view_fullscreen_component_name_";
    private static final long LONG_CLICK_DURATION_MS = 500;
    private static final long CHECK_ACTIVITY_VIEW_IS_BLACK_AFTER_MS = 1500;

    private FrameLayout mActivityViewContainer;
    private ComponentName mActivityViewComponentName;
    private ComponentName mActivityViewFullScreenComponentName;
    private boolean mIsLongClick;
    private boolean mIsVisibleToUser;
    private boolean mIsActivityViewReady;
    private long mTouchStartTime;

    private final Object mCheckIfAVBrokenRunnableToken = new Object();
    private ActivityView mActivityView;
    private ActivityViewStateInformationManager mActivityViewStateInformationManager;

    private Handler mBH; //background handler
    private HandlerThread mBHT; //background handler thread
    private boolean mWasActivityViewPausedAfterStart = false;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mBHT = new HandlerThread("background");
        mBHT.start();
        mBH = new Handler(mBHT.getLooper());
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        mBHT.quit();
        mBH = null;
        mBHT = null;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        final Bundle arguments = getArguments();
        if (arguments != null) {
            mActivityViewComponentName =
                    arguments.getParcelable(ARG_ACTIVITY_VIEW_COMPONENT_NAME);
            mActivityViewFullScreenComponentName =
                    arguments.getParcelable(ARG_ACTIVITY_VIEW_FULLSCREEN_COMPONENT_NAME);
        }
        return inflater.inflate(R.layout.fragment_acitivity_view_widget, container, false);
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mActivityViewContainer = view.findViewById(R.id.activity_view_container);
    }

    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        GLog.d(LOG_TAG, "setUserVisibleHint() " + isVisibleToUser);
        mIsVisibleToUser = isVisibleToUser;
        if (mIsVisibleToUser && mIsActivityViewReady) {
            mBH.postAtTime(this::checkIfBroken, mCheckIfAVBrokenRunnableToken,
                    SystemClock.uptimeMillis() + CHECK_ACTIVITY_VIEW_IS_BLACK_AFTER_MS);
        } else {
            //could be called after onDestroy()
            if (mBH != null) {
                mBH.removeCallbacksAndMessages(mCheckIfAVBrokenRunnableToken);
            }
        }
    }

    @Override
    public void onStart() {
        GLog.d(LOG_TAG, "onStart()");
        super.onStart();
        mActivityViewStateInformationManager = ((LauncherApp) getContext().getApplicationContext())
                .getDependencyProvider().getActivityViewStateInformationManager();
        mActivityViewStateInformationManager.onActivityViewStarted();
        mActivityView = ((LauncherApp) getContext().getApplicationContext()).getDependencyProvider()
                .getActivityViewNavigationProvider().get();
        FrameLayout.LayoutParams frameLayoutParams = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);
        mActivityView.setLayoutParams(frameLayoutParams);
        mActivityView.setCallback(mActivityViewStateCallback);
        mActivityViewContainer.addView(mActivityView);
    }

    private final ActivityView.StateCallback mActivityViewStateCallback =
            new ActivityView.StateCallback() {
                @Override
                public synchronized void onActivityViewDestroyed(ActivityView activityView) {
                    GLog.d(LOG_TAG, "onActivityViewDestroyed: " + activityView);
                }

                @Override
                public synchronized void onActivityViewReady(ActivityView activityView) {
                    GLog.d(LOG_TAG, "Launching MiniNavigation");
                    final Intent intent = new Intent();
                    intent.setComponent(mActivityViewComponentName);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NO_HISTORY | Intent.FLAG_ACTIVITY_NEW_TASK);
                    mActivityView.startActivity(intent);
                    setOnTouchListener(mActivityView);
                    mActivityView.setVisibility(View.VISIBLE);
                    handleActivityViewStartPausesLauncher();
                    mBH.removeCallbacksAndMessages(mCheckIfAVBrokenRunnableToken);
                    mIsActivityViewReady = true;
                    if (mIsVisibleToUser) {
                        mBH.postAtTime(() -> checkIfBroken(), mCheckIfAVBrokenRunnableToken,
                                SystemClock.uptimeMillis() + CHECK_ACTIVITY_VIEW_IS_BLACK_AFTER_MS);
                    }
                }
            };

    private void checkIfBroken() {
        GLog.d(LOG_TAG, "checkIfBroken()");
        try {
            Process p = Runtime.getRuntime().exec("dumpsys SurfaceFlinger");
            p.waitFor();
            try (BufferedReader bf = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                boolean shouldCheck = false;
                boolean shouldRestart = true;
                while ((line = bf.readLine()) != null) {
                    if (line.contains("HWC layers:")) {
                        shouldCheck = true;
                    }

                    if (line.contains("h/w composer state:")) {
                        shouldCheck = false;
                    }
                    if (shouldCheck) {
                        if (line.contains("SurfaceView")) {
                            if (line.contains("Launcher#299")) {
                                GLog.d(LOG_TAG, "299 surface buffers allocated");
                            } else {
                                shouldRestart = false;
                                break;
                            }
                        }
                    }
                }
                if (shouldRestart) {
                    scheduleSelfLaunchAndDie();
                }
            }
        } catch (IOException ignored) {
            //ignore
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void scheduleSelfLaunchAndDie() {
        if (getContext() == null || getHost() == null) {
            return;
        }
        try {
            //suppress blink
            mActivityView.release();
        } catch (Exception ignored) {
        }
        //Schedule launcher activity restart
        Intent selfLaunchIntent = new Intent(getContext(), Launcher.class);
        PendingIntent pendingIntent =
                PendingIntent.getActivity(getContext(), 0, selfLaunchIntent, 0);

        AlarmManager alarmManager = (AlarmManager)
                getContext().getSystemService(Context.ALARM_SERVICE);
        if (alarmManager != null) {
            alarmManager.set(AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    100, pendingIntent);
        }
        //and die
        GLog.d(LOG_TAG, "Terminating due to ActivityViews' failure");
        android.os.Process.killProcess(android.os.Process.myPid());
    }

    private void handleActivityViewStartPausesLauncher() {
        //When navigation is started inside the ActivityView, Launcher goes to PAUSED state
        //and R1MiniNavigation becomes RESUMED
        //In order to return Launcher to RESUMED state we perform self launch.
        //Between attempt to start navigation and next onResume() boolean variable is set to
        //indicate that launcher is paused due to navigation start.
        //This action take fractions of second however there is functionality in some fragments that
        //rely on onPause() event as the indicator of user action.
        mWasActivityViewPausedAfterStart = false;
        requestSelfStart();
        mActivityViewStateInformationManager.onActivityViewInitialized();
    }

    private void requestSelfStart() {
        Intent self = new Intent();
        self.setComponent(new ComponentName(getContext(), Launcher.class));
        getContext().startActivity(self);
    }

    @Override
    public void onPause() {
        GLog.d(LOG_TAG, "onPause()");
        mWasActivityViewPausedAfterStart = true;
        super.onPause();
    }

    @Override
    public void onStop() {
        GLog.d(LOG_TAG, "onStop()");
        super.onStop();
        mBH.removeCallbacksAndMessages(mCheckIfAVBrokenRunnableToken);
        if (mActivityView != null) {
            mActivityView.setVisibility(View.INVISIBLE);
            mActivityView.setCallback(null);
            mActivityViewContainer.removeView(mActivityView);
            mActivityView = null;
        }
        mIsActivityViewReady = false;
    }

    @Override
    public void onDestroyView() {
        GLog.d(LOG_TAG, "onDestroyView()");
        super.onDestroyView();
    }

    public final void requestFullScreen() {
        Intent intent = new Intent();
        intent.setComponent(mActivityViewFullScreenComponentName);
        startActivity(intent);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void setOnTouchListener(ActivityView av) {
        av.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    mTouchStartTime = System.currentTimeMillis();
                    mIsLongClick = true;
                    Handler handler = new Handler();
                    handler.postDelayed(() -> {
                        if (mIsLongClick &&
                                (System.currentTimeMillis() - mTouchStartTime) >=
                                        LONG_CLICK_DURATION_MS) {
                            mIsLongClick = false;
                            if (getView() != null) {
                                GLog.d(LOG_TAG, "performLongClick()");
                                ((View) getView().getParent().getParent().getParent())
                                        .performLongClick();
                            }
                        }
                    }, LONG_CLICK_DURATION_MS);
                    break;

                case MotionEvent.ACTION_CANCEL:
                case MotionEvent.ACTION_UP:
                    mIsLongClick = false;
                    break;
                default:
                    break;
            }
            return false;
        });
    }
}
