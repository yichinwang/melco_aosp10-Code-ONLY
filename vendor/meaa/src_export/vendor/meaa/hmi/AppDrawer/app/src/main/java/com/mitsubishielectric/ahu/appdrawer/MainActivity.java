/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.RemoteException;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.Lifecycle;

import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;

import com.mitsubishielectric.ahu.appdrawer.fragments.ProgressLoadingFragment;
import com.mitsubishielectric.ahu.appdrawer.fragments.TabsFragment;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.common.appsdisabler.DisabledAppsPopupManager;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IAppDrawerService;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IOnPAStatusChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.RemoteOnPAStatusChangeListener;
import com.mitsubishielectric.ahu.lib.commonappdrawer.ServiceConnectionManager;

import java.util.concurrent.atomic.AtomicBoolean;

import static com.mitsubishielectric.ahu.appdrawer.fragments.SearchFragment.SAVE_SEARCH_TEXT;

public final class MainActivity extends FragmentActivity {

    private static final String TAG = MainActivity.class.getSimpleName();
    private static final String FRAGMENT_TAG = "AppDrawer_TAG";
    private static final String FRAGMENT_LOADING_TAG = "AppDrawer_Loading_TAG";
    private static final String PA_TOKEN = "pa_token";

    private final AtomicBoolean mIsPersonalAccountReady = new AtomicBoolean(false);
    private final AtomicBoolean mIsStarted = new AtomicBoolean(false);
    private final AtomicBoolean mIsUiShowed = new AtomicBoolean(false);
    private final Handler mH = new Handler(Looper.getMainLooper());
    private int mCurrentUIMode;
    private boolean mShouldBeRecreated;

    private Fragment mCurrentTabsFragment;
    private Fragment mCurrentLoadingFragment;
    private IAppDrawerService mAppDrawerService;
    private AppDrawerServiceManager.OnAppDrawerServiceReadyListener mOnAppDrawerServiceReadyListener;
    private IOnPAStatusChangeListener mRemoteOnPAStatusChangeListener;
    private RemoteOnPAStatusChangeListener.PAStatusChangeListener mPAStatusChangeListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        GLog.d(TAG, " onCreate()");
        mCurrentUIMode = getResources().getConfiguration().uiMode;
        initUIInsets();
        initUIFragments();
        mOnAppDrawerServiceReadyListener = appDrawerService -> {
            mAppDrawerService = appDrawerService;
            subscribeOnPAStatusChanged();
        };
        AppDrawerServiceManager.getInstance().addOnAppDrawerServiceReadyListener(
                mOnAppDrawerServiceReadyListener);
    }

    @Override
    protected void onStart() {
        GLog.d(TAG, " onStart()");
        super.onStart();
        if (mShouldBeRecreated) {
            return;
        }
        mIsStarted.set(true);
        tryShowUI();
    }

    @Override
    protected void onResume() {
        GLog.d(TAG, " onResume()");
        super.onResume();
        if (mShouldBeRecreated) {
            GLog.d(TAG, "onResume(); Configuration changed. Recreate activity");
            recreate();
            mShouldBeRecreated = false;
            return;
        }
        if (!mIsUiShowed.get()) {
            tryShowUI();
        }
    }

    @Override
    public void onConfigurationChanged(@NonNull Configuration newConfig) {
        GLog.d(TAG, "onConfigurationChanged(); newConfig = " + newConfig);
        super.onConfigurationChanged(newConfig);

        int newUIMode = newConfig.uiMode;
        GLog.d(TAG, "onConfigurationChanged(): newUIMode = " + newUIMode);
        if (newUIMode != mCurrentUIMode) {
            GLog.d(TAG, "newUIMode != mCurrentUIMode");
            mCurrentUIMode = newUIMode;
            if (getLifecycle().getCurrentState().isAtLeast(Lifecycle.State.RESUMED)) {
                recreate();
                mShouldBeRecreated = false;
            } else {
                GLog.d(TAG, "Activity is not in the resumed state. Postpone re-creation");
                mShouldBeRecreated = true;
            }
        }
    }

    @Override
    protected void onPause() {
        GLog.d(TAG, " onPause()");
        super.onPause();
    }

    @Override
    protected void onStop() {
        hideUi();
        super.onStop();
        mIsStarted.set(false);
    }

    private void hideUi() {
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        GLog.d(TAG, "Hide TabsFragment");
        fragmentTransaction.hide(mCurrentTabsFragment);
        fragmentTransaction.commitNow();
        mIsUiShowed.set(false);
    }

    private void initUIInsets() {
        @SuppressLint("InflateParams")
        FrameLayout rootView = (FrameLayout) LayoutInflater.from(this)
                .inflate(R.layout.activity_main, null);
        setContentView(rootView);
        View contentView = findViewById(R.id.content_container);
        contentView.setOnApplyWindowInsetsListener((v, insets) -> {
            v.setPadding(insets.getStableInsetLeft(),
                    insets.getStableInsetTop(),
                    insets.getStableInsetRight(),
                    insets.getStableInsetBottom());
            return insets.consumeStableInsets();
        });
    }

    private void initUIFragments() {
        mCurrentTabsFragment = getSupportFragmentManager().findFragmentByTag(FRAGMENT_TAG);
        mCurrentLoadingFragment =
                getSupportFragmentManager().findFragmentByTag(FRAGMENT_LOADING_TAG);
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        if (mCurrentTabsFragment == null) {
            GLog.d(TAG, "Add&Hide TabsFragment");
            mCurrentTabsFragment = new TabsFragment();
            fragmentTransaction.add(R.id.content_container, mCurrentTabsFragment, FRAGMENT_TAG);
            fragmentTransaction.hide(mCurrentTabsFragment);
            mIsUiShowed.set(false);
        }
        if (mCurrentLoadingFragment == null) {
            GLog.d(TAG, "Add&Hide ProgressLoadingFragment");
            mCurrentLoadingFragment = new ProgressLoadingFragment();
            fragmentTransaction.add(R.id.content_container, mCurrentLoadingFragment, FRAGMENT_LOADING_TAG);
            fragmentTransaction.hide(mCurrentLoadingFragment);
        }
        fragmentTransaction.commitNow();
    }

    private void tryShowUI() {
        GLog.d(TAG, "tryShowUI() mIsPersonalAccountReady = " + mIsPersonalAccountReady.get());
        createFragmentTransaction().commitNow();
    }

    private void tryShowUIAllowStateLoss() {
        GLog.d(TAG, "tryShowUI() mIsPersonalAccountReady = " + mIsPersonalAccountReady.get());
        createFragmentTransaction().commitAllowingStateLoss();
    }

    private FragmentTransaction createFragmentTransaction() {
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        if (mIsPersonalAccountReady.get()) {
            GLog.d(TAG, "Hide ProgressLoadingFragment");
            fragmentTransaction.hide(mCurrentLoadingFragment);
            GLog.d(TAG, "Show TabsFragment");
            fragmentTransaction.show(mCurrentTabsFragment);
            mIsUiShowed.set(true);
        } else {
            GLog.d(TAG, "Hide TabsFragment");
            fragmentTransaction.hide(mCurrentTabsFragment);
            GLog.d(TAG, "Show ProgressLoadingFragment");
            fragmentTransaction.show(mCurrentLoadingFragment);
        }
        return fragmentTransaction;
    }

    @Override
    protected void onDestroy() {
        GLog.d(TAG, "onDestroy: ");
        removeFragments();

        ServiceConnectionManager.getInstance().unsubscribeCallback();
        eraseSaveSearchQuery();
        DisabledAppsPopupManager.getInstance().onDestroy(this);
        unsubscribeOnPAStatusChanged();
        if (mOnAppDrawerServiceReadyListener != null) {
            AppDrawerServiceManager.getInstance().removeOnAppDrawerServiceReadyListener(
                    mOnAppDrawerServiceReadyListener);
            mOnAppDrawerServiceReadyListener = null;
        }
        super.onDestroy();
    }

    private void removeFragments() {
        FragmentTransaction fragmentTransaction = getSupportFragmentManager().beginTransaction();
        Fragment fragment = getSupportFragmentManager().findFragmentByTag(FRAGMENT_TAG);
        if (fragment != null) {
            fragmentTransaction.remove(fragment);
        }
        Fragment fragmentLoading = getSupportFragmentManager().findFragmentByTag(FRAGMENT_LOADING_TAG);
        if (fragmentLoading != null) {
            fragmentTransaction.remove(fragmentLoading);
        }
        fragmentTransaction.commitAllowingStateLoss();
    }

    private void eraseSaveSearchQuery() {
        SharedPreferences preferences = getSharedPreferences(getPackageName(), Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = preferences.edit();
        editor.remove(SAVE_SEARCH_TEXT);
        editor.apply();
    }

    private void subscribeOnPAStatusChanged() {
        GLog.d(TAG, "subscribeOnPAStatusChanged()");
        if (mAppDrawerService == null) {
            GLog.d(TAG, "subscribeOnPAStatusChanged() mAppDrawerService is null");
            return;
        }

        mPAStatusChangeListener = new RemoteOnPAStatusChangeListener.PAStatusChangeListener() {
            @Override
            public void onStatusChanged(int status) {
            }

            @Override
            public void onReady(boolean isReady) {
                GLog.d(TAG, "onReady() newStatus: " + isReady +
                        "; oldStatus: " + mIsPersonalAccountReady.get());
                mIsPersonalAccountReady.set(isReady);
                if (mIsStarted.get()) {
                    mH.removeCallbacksAndMessages(PA_TOKEN);
                    mH.postAtTime(() -> {
                                if (MainActivity.this.isFinishing() ||
                                        MainActivity.this.isDestroyed()) {
                                    GLog.i(TAG, "ShowUI was canceled" +
                                            " cause activity is finishing");
                                } else {
                                    tryShowUIAllowStateLoss();
                                }
                            }, PA_TOKEN,
                            SystemClock.uptimeMillis());
                }
            }
        };

        mRemoteOnPAStatusChangeListener = new RemoteOnPAStatusChangeListener(mPAStatusChangeListener);
        try {
            mAppDrawerService.subscribeOnPAStatusChanged(mRemoteOnPAStatusChangeListener);
        } catch (RemoteException e) {
            GLog.d(TAG, "subscribeOnPAStatusChanged() failed");
        }
    }

    private void unsubscribeOnPAStatusChanged() {
        GLog.d(TAG, "unsubscribeOnPAStatusChanged()");
        if (mAppDrawerService == null) {
            GLog.d(TAG, "unsubscribeOnPAStatusChanged() mAppDrawerService is null");
            return;
        }

        try {
            mAppDrawerService.unsubscribeOnPAStatusChanged(mRemoteOnPAStatusChangeListener);
        } catch (RemoteException e) {
            GLog.d(TAG, "unsubscribeOnPAStatusChanged() failed");
        }
        mRemoteOnPAStatusChangeListener = null;
        mPAStatusChangeListener = null;
    }
}
