/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.android.systemui.service.statusbar;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.view.View;

import androidx.annotation.IntDef;
import androidx.annotation.NonNull;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;

import com.android.systemui.R;
import com.android.systemui.SysUiServiceProvider;
import com.android.systemui.SystemUIApplication;
import com.android.systemui.service.navigationbar.utils.TaskNotificationProvider;
import com.android.systemui.service.statusbar.statusbarwindows.MeaaStatusBarWindowsManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 * <p>
 * Controls the behavior of the extended bar state
 */
public final class StatusBarStateManager {
    private static final String TAG = StatusBarStateManager.class.getSimpleName();

    private View mStatusBarFooter;
    private View mExpandedStatusBarView;
    private final MeaaStatusBarWindowsManager mStatusBarWindowManager;

    private final OpenAnimationListener mOpenAnimationListener;
    private final CloseAnimationListener mCloseAnimationListener;
    private final OffsetController mCloseOffsetController;
    private final OffsetController mOpenOffsetController;

    private StatusBarDrawerState mStatusBarDrawerState = StatusBarDrawerState.CLOSED;

    private int mAnimationDuration;
    private int mExpandedStatusBarOffset;
    private Callback mCallback;
    private BroadcastReceiver mReceiver;
    private final LocalBroadcastManager mLocalBroadcastManager;
    private final TaskNotificationProvider.TopPackageChangeListener mTopPackageChangeListener =
            this::onTopPackageNameChange;
    private final boolean mShowTopFooterInStatusBarInOpenState;

    public StatusBarStateManager(@NonNull View statusBarView, @NonNull View expandedStatusBarView) {
        GLog.i(TAG, "StatusBarStateManager: constructor");
        mExpandedStatusBarView = expandedStatusBarView;
        mStatusBarFooter = statusBarView.findViewById(R.id.closed_statusbar_footer);

        Context context = expandedStatusBarView.getContext().getApplicationContext();
        Resources resources = context.getResources();

        mExpandedStatusBarOffset = resources.getDimensionPixelSize(R.dimen.expanded_layout_height);
        mShowTopFooterInStatusBarInOpenState = resources.
                getBoolean(R.bool.config_showTopFooterInStatusBarInOpenState);
        mStatusBarWindowManager =
                SysUiServiceProvider.getComponent(context, MeaaStatusBarWindowsManager.class);

        mCloseAnimationListener = new CloseAnimationListener();
        mOpenAnimationListener = new OpenAnimationListener();

        mCloseOffsetController = new OffsetController(OFFSET_FLAG_CLOSING);
        mOpenOffsetController = new OffsetController(OFFSET_FLAG_OPENING);

        mAnimationDuration = resources.getInteger(R.integer.extended_statusbar_anim_duration_ms);
        mLocalBroadcastManager = LocalBroadcastManager.getInstance(context);

        IntentFilter filter = new IntentFilter(Constants.COLLAPSE_EXPANDED_BAR_ACTION);
        mReceiver = new BroadcastReceiver() {

            @Override
            public void onReceive(Context context, Intent intent) {
                if (intent.getAction().equals(Constants.COLLAPSE_EXPANDED_BAR_ACTION)) {
                    closeStatusBar();
                }
            }
        };
        mLocalBroadcastManager.registerReceiver(mReceiver, filter);
        subscribeTopPackageChanged(context);
    }

    public void setCallback(Callback callback) {
        mCallback = callback;
    }

    public void onDestroy() {
        if (mReceiver != null) {
            mLocalBroadcastManager.unregisterReceiver(mReceiver);
            mReceiver = null;
        }
        forceClose();
        mExpandedStatusBarView = null;
        mStatusBarFooter = null;
        mCallback = null;
    }

    private void subscribeTopPackageChanged(Context context) {
        SystemUIApplication systemUIApplication =
                (SystemUIApplication) context.getApplicationContext();
        TaskNotificationProvider taskNotificationProvider =
                systemUIApplication.getComponent(TaskNotificationProvider.class);
        taskNotificationProvider.subscribeTopPackageChange(mTopPackageChangeListener);
    }

    private void onTopPackageNameChange(final String packageName, final String activityName) {
        GLog.i(TAG, "onTopPackageNameChange: package = " + packageName);
        //Close expanded status bar if application is changed.
        closeStatusBarInternal();
        disableDragAndDrop();
    }

    private void notifyStateChanged() {
        if (mCallback != null) {
            mCallback.onStateChanged(isOpen());
        }
    }

    private boolean isOpen() {
        return mStatusBarDrawerState.equals(StatusBarDrawerState.OPEN);
    }

    private void openStatusBarInternal() {
        GLog.d(TAG, " openStatusBarInternal: state=" + mStatusBarDrawerState);
        setState(StatusBarDrawerState.OPENING);
        mStatusBarWindowManager.setPanelExpanded(true);
        if (isStatusBarFooterViewCreated()) {
            mStatusBarFooter.animate()
                    .translationY(mExpandedStatusBarOffset)
                    .withLayer()
                    .setDuration(mAnimationDuration)
                    .start();
        }

        if (mExpandedStatusBarView != null) {
            mExpandedStatusBarView.setTranslationY(-mExpandedStatusBarOffset);
            mExpandedStatusBarView.animate()
                    .translationY(0)
                    .withLayer()
                    .setDuration(mAnimationDuration)
                    .setListener(mOpenAnimationListener)
                    .setUpdateListener(mOpenOffsetController)
                    .start();
        }
    }

    private void closeStatusBarInternal() {
        GLog.d(TAG, " closeStatusBarInternal: state=" + mStatusBarDrawerState);
        if (mStatusBarDrawerState == StatusBarDrawerState.CLOSED || isAnimation()) {
            GLog.d(TAG, " closeStatusBarInternal: ignored, already closed or animated");
            return;
        }
        setState(StatusBarDrawerState.CLOSING);
        if (isStatusBarFooterViewCreated()) {
            mStatusBarFooter.animate()
                    .translationY(0)
                    .withLayer()
                    .setDuration(mAnimationDuration)
                    .start();
        }

        if (mExpandedStatusBarView != null) {
            mExpandedStatusBarView.animate()
                    .translationY(-mExpandedStatusBarOffset)
                    .withLayer()
                    .setDuration(mAnimationDuration)
                    .setListener(mCloseAnimationListener)
                    .setUpdateListener(mCloseOffsetController)
                    .start();
        }
    }

    private void setState(StatusBarDrawerState newState) {
        GLog.d(TAG, "setState: " + newState + "; current:" + mStatusBarDrawerState);
        mStatusBarDrawerState = newState;
    }

    /**
     * Opens or closes expanded status bar
     */
    void changeStatusBarDrawerState() {
        GLog.d(TAG, "changeStatusBarDrawerState: " + mStatusBarDrawerState);
        if (isLocked()) {
            GLog.d(TAG, "open and close actions are disabled, ignoring expand status bar action");
            return;
        }
        if (isOpen()) {
            closeStatusBarInternal();
        } else {
            openStatusBarInternal();
        }
    }

    private boolean isLocked() {
        return isAnimation() || AntiTheftStateObserver.getInstance().isReloadedAntiTheft();
    }

    void closeStatusBar() {
        if (isOpen()) {
            closeStatusBarInternal();
        }
    }

    void disableDragAndDrop() {
        if (mCallback != null) {
            mCallback.onTopPackageChanged();
        }
    }

    private void viewsAreAnimating(boolean animating) {
        //disable views click listeners during status bar animation
        View settings = mExpandedStatusBarView.findViewById(R.id.expanded_settings);
        if (settings != null) {
            settings.setEnabled(!animating);
        }
        View date = mExpandedStatusBarView.findViewById(R.id.expanded_date);
        if (date != null) {
            date.setEnabled(!animating);
        }
    }

    void forceClose() {
        GLog.d(TAG, "forceClose: mEState: " + mStatusBarDrawerState);
        if (!isOpen() && !isAnimation() || mStatusBarDrawerState.equals(StatusBarDrawerState.CLOSING)) {
            GLog.d(TAG, " forceClose: SKIP");
            return;
        }

        mStatusBarFooter.setTranslationY(0);
        mExpandedStatusBarView.setTranslationY(-mExpandedStatusBarOffset);
        setState(StatusBarDrawerState.CLOSED);
        sendLocalBroadcast(StatusBarDrawerState.CLOSED);
        resetTopFooter();
        notifyStateChanged();
        viewsAreAnimating(false);

        mStatusBarFooter.clearAnimation();
        mExpandedStatusBarView.clearAnimation();

        mStatusBarWindowManager.setPanelExpanded(false);
        mExpandedStatusBarView.setBackground(null);
    }

    private boolean isAnimation() {
        return mStatusBarDrawerState.equals(StatusBarDrawerState.OPENING)
                || mStatusBarDrawerState.equals(StatusBarDrawerState.CLOSING);
    }

    void setFooterVisibility(int visibility) {
        GLog.d(TAG, "setFooterVisibility=" + visibility + ",view=" + mStatusBarFooter);
        if (isStatusBarFooterViewCreated()) {
            mStatusBarFooter.setVisibility(visibility);
        }
    }

    private class CloseAnimationListener extends AnimatorListenerAdapter {

        @Override
        public void onAnimationCancel(Animator animation) {
            GLog.d(TAG, " CloseAnimationListener onAnimationCancel: mEState:" + mStatusBarDrawerState);
        }

        @Override
        public void onAnimationStart(Animator animation) {
            GLog.d(TAG, " CloseAnimationListener onAnimationStart: mEState:" + mStatusBarDrawerState);
            sendLocalBroadcast(StatusBarDrawerState.CLOSED);
        }

        @Override
        public void onAnimationEnd(Animator animation) {
            GLog.d(TAG, " CloseAnimationListener onAnimationEnd: mEState:" + mStatusBarDrawerState);
            setState(StatusBarDrawerState.CLOSED);
            resetToDefaultStatusBarView();
        }

        private void resetToDefaultStatusBarView() {
            GLog.d(TAG, " CloseAnimationListener resetToDefaultStatusBarView: mEState:" + mStatusBarDrawerState);
            notifyStateChanged();
            mStatusBarWindowManager.setPanelExpanded(false);
            if (mExpandedStatusBarView != null) {
                mExpandedStatusBarView.setBackground(null);
            }
            resetTopFooter();
        }
    }

    private void showTopFooter() {
        GLog.d(TAG, " showTopFooter mStatusBarFooter=" + mStatusBarFooter);
        if (isStatusBarFooterViewCreated() && mShowTopFooterInStatusBarInOpenState) {
            mStatusBarFooter.setTranslationY(0);
            mStatusBarFooter.setBackgroundResource(
                    hmi.common.resources.R.drawable.ic_arrow_up_statusbar_icon_24);
        }
    }

    private void resetTopFooter() {
        GLog.d(TAG, " resetTopFooter mStatusBarFooter=" + mStatusBarFooter);
        if (isStatusBarFooterViewCreated() && mShowTopFooterInStatusBarInOpenState) {
            mStatusBarFooter.setTranslationY(0);
            mStatusBarFooter.setBackgroundResource(R.drawable.ic_closed_footer);
        }
    }

    private boolean isStatusBarFooterViewCreated() {
        return mStatusBarFooter != null;
    }

    private class OpenAnimationListener extends AnimatorListenerAdapter {

        @Override
        public void onAnimationStart(Animator animation) {
            GLog.d(TAG, " OpenAnimationListener onAnimationStart: mEState" + mStatusBarDrawerState);
        }

        @Override
        public void onAnimationEnd(Animator animation) {
            GLog.d(TAG, " OpenAnimationListener onAnimationEnd: mIsStateChanging:" + mStatusBarDrawerState);
            //if the animation was interrupted, the callback is called.
            //there is no need to change anything
            if (mStatusBarDrawerState != StatusBarDrawerState.CLOSED) {
                sendLocalBroadcast(StatusBarDrawerState.OPEN);
                setState(StatusBarDrawerState.OPEN);
                notifyStateChanged();
                showTopFooter();
            }
        }

        @Override
        public void onAnimationCancel(Animator animation) {
            GLog.d(TAG, "OpenAnimationListener onAnimationCancel: mIsStateChanging" + mStatusBarDrawerState);
            setState(StatusBarDrawerState.CLOSED);
        }
    }

    private final void sendLocalBroadcast(@NonNull StatusBarDrawerState state) {
        Intent intent = null;
        switch (state) {
            case OPEN:
                intent = new Intent(Constants.ANIMATION_EXPANDED_BAR_ACTION);
                intent.putExtra(Constants.ANIMATION_EXPANDED_BAR_ACTION, Constants.EXPAND_END_EXPANDED_BAR);
                break;
            case CLOSED:
                intent = new Intent(Constants.ANIMATION_EXPANDED_BAR_ACTION);
                intent.putExtra(Constants.ANIMATION_EXPANDED_BAR_ACTION, Constants.COLLAPSE_START_EXPANDED_BAR);
                break;
        }
        if (intent != null) {
            GLog.d(TAG, "sendLocalBroadcast intent=" + intent.getAction() + ",state=" + state);
            mLocalBroadcastManager.sendBroadcast(intent);
        }
    }


    private enum StatusBarDrawerState {
        CLOSED,
        OPEN,
        OPENING,
        CLOSING
    }

    private final class OffsetController implements ValueAnimator.AnimatorUpdateListener {
        @OffsetFlag private int mOffsetFlag;

        private OffsetController(@OffsetFlag int offsetFlag) {
            mOffsetFlag = offsetFlag;
        }

        @Override
        public void onAnimationUpdate(ValueAnimator animation) {
            if (mCallback != null) {
                double offset = animation.getAnimatedFraction();

                if (mOffsetFlag == OFFSET_FLAG_CLOSING) {
                    offset = 1f - offset;
                }
                mCallback.onOffsetChanged(offset);
            }
        }
    }

    @Retention(RetentionPolicy.SOURCE)
    @IntDef({OFFSET_FLAG_OPENING, OFFSET_FLAG_CLOSING})
    private @interface OffsetFlag {}
    private static final int OFFSET_FLAG_OPENING = 0;
    private static final int OFFSET_FLAG_CLOSING = 1;

    /**
     * A Callback is used to notify when the status bar changes its state.
     */
    interface Callback {

        /**
         * Called when the status bar state changes.
         *
         * @param isExpanded true if status bar expanded, otherwise collapsed
         */
        void onStateChanged(boolean isExpanded);

        /**
         * Called when the status bar's offset changes as the result of an animation.
         * The range of offset is from 0 to 1, where 0.0 means status bar is closed and
         * 1.0 means status bar is opened.
         *
         * @param offset value from 0.0 to 1.0
         */
        void onOffsetChanged(double offset);

        void onTopPackageChanged();
    }

    public static class Constants {
        /**
         * Broadcast Action: This action is closed by ExpandedBarPanel
         */
        public static final String COLLAPSE_EXPANDED_BAR_ACTION = "meaa.intent.action.COLLAPSE_EXPANDED_BAR";

        /**
         * Broadcast Action: This action starts the animation of the extended panel panel
         */
        public static final String ANIMATION_EXPANDED_BAR_ACTION = "meaa.intent.action.ANIMATION_EXPANDED_BAR";

        /**
         * End of animation opening expanded bar panel.
         */
        public static final String EXPAND_END_EXPANDED_BAR = "EXPAND_END_EXPANDED_BAR";

        /**
         * Start of animation collapsing expanded bar panel.
         */
        public static final String COLLAPSE_START_EXPANDED_BAR = "COLLAPSE_START_EXPANDED_BAR";
    }
}
