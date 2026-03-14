/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 */

package com.android.systemui.service.statusbar.volume;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.SystemClock;
import android.transition.AutoTransition;
import android.transition.Transition;
import android.transition.TransitionManager;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import com.android.systemui.Interpolators;
import com.android.systemui.R;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;

import java.util.ArrayList;
import java.util.List;

import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;
import static android.view.WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED;
import static android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
import static android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;
import static android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
import static android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
import static android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED;
import static android.view.WindowManager.LayoutParams.FLAG_TOUCHABLE_WHEN_WAKING;
import static android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION;
import static android.view.WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH;
import static android.view.WindowManager.LayoutParams.TYPE_SYSTEM_ERROR;

/**
 * Created by Oleksandr Strelchuk (oleksandr.strelchuk@globallogic.com)
 */
public final class VolumeDialog {
    public static final long DIALOG_SHOW_TIMEOUT_MILLIS = 3000;
    public static final long EXPANDED_DIALOG_SHOW_TIMEOUT_MILLIS = 5000;
    private static final String TAG = VolumeDialog.class.getSimpleName();
    private static final int PRE_DISMISS_DELAY = 50;

    private static class InstanceHolder {
        static final VolumeDialog sInstance = new VolumeDialog();
    }
    private Context mContext;
    private Window mWindow;
    private ViewGroup mDialogView;
    private boolean mShowing;
    private VolumeDialogImpl mDialog;
    private final UIHandler mHandler = new UIHandler();
    private final List<Callback> mCallbacks = new ArrayList<>();
    private VolumeDialogAnimator mVolumeDialogAnimator;
    private long mCurrentTimeout = DIALOG_SHOW_TIMEOUT_MILLIS;

    public static VolumeDialog getInstance() {
        return InstanceHolder.sInstance;
    }

    public void setContext(Context context) {
        GLog.d(TAG, "setContext" + context);
        mContext = context;
        Runnable dismissDialogRunnable = () -> {
            forceDismissIfNeeded();
            if (mVolumeDialogAnimator != null) {
                mVolumeDialogAnimator.clear();
                mVolumeDialogAnimator = null;
            }
        };
        mHandler.postAtTime(dismissDialogRunnable, SystemClock.uptimeMillis());

    }

    private VolumeDialog() {
    }

    private void forceDismissIfNeeded() {
        if (mDialog != null) {
            mDialog.dismiss();
            mDialog = null;
        }
        mHandler.removeMessages(UIHandler.DISMISS);
        mHandler.removeMessages(UIHandler.SHOW);
    }

    /**
     * Sets content view for the volume dialog.
     */
    public void setContentView(ViewGroup view) {
        mHandler.sendMessage(mHandler.obtainMessage(UIHandler.SET_VIEW_MSG, view));
    }

    /**
     * Adds callback to observe dialog appearing changes.
     */
    public void addCallback(Callback callback) {
        if (!mCallbacks.contains(callback)) {
            mCallbacks.add(callback);
        }
    }

    /**
     * removes callback which observes dialog appearing changes.
     */
    public void removeCallback(Callback callback) {
        mCallbacks.remove(callback);
    }

    /**
     * Shows volume dialog with specified content view.
     */
    public void show() {
        mHandler.obtainMessage(UIHandler.SHOW).sendToTarget();
    }

    /**
     * Dismisses previously showed dialog.
     */
    public void dismiss() {
        mHandler.obtainMessage(UIHandler.DISMISS).sendToTarget();
    }


    public void rescheduleTimeoutH() {
        mHandler.removeMessages(UIHandler.DISMISS);
        mHandler.sendMessageDelayed(mHandler
                .obtainMessage(UIHandler.DISMISS), mCurrentTimeout);
        GLog.d(TAG, "rescheduleTimeout " + mCurrentTimeout);
    }

    public void setDialogTimeout(long dialogTimeout) {
        mCurrentTimeout = dialogTimeout;
    }

    private void initDialog() {
        if (mDialog != null) {
            return;
        }
        mDialog = new VolumeDialogImpl(mContext);
        mShowing = false;
        mWindow = mDialog.getWindow();
        mWindow.requestFeature(Window.FEATURE_NO_TITLE);
        mWindow.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        mWindow.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);

        mWindow.setAttributes(getWindowLayoutParams());
        mDialog.setCanceledOnTouchOutside(true);
        mWindow.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
    }

    private WindowManager.LayoutParams getWindowLayoutParams() {
        final int flags = FLAG_NOT_FOCUSABLE
                | FLAG_LAYOUT_NO_LIMITS
                | FLAG_TRANSLUCENT_NAVIGATION
                | FLAG_NOT_TOUCH_MODAL
                | FLAG_TOUCHABLE_WHEN_WAKING
                | FLAG_SHOW_WHEN_LOCKED
                | FLAG_WATCH_OUTSIDE_TOUCH
                | FLAG_HARDWARE_ACCELERATED
                | FLAG_LAYOUT_IN_SCREEN;

        final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                mContext.getResources().getDimensionPixelSize(R.dimen.volume_dialog_width),
                mContext.getResources().getDimensionPixelSize(R.dimen.volume_dialog_height), TYPE_SYSTEM_ERROR, flags, PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.END | Gravity.TOP;
        params.windowAnimations = -1;
        return params;
    }

    private void updateWindowWidth() {
        Point size = new Point();
        Display display = mWindow.getWindowManager().getDefaultDisplay();
        display.getRealSize(size);

        final ViewGroup.LayoutParams lp = mDialogView.getLayoutParams();
        int w = size.x;

        GLog.d(TAG, "updateWindowWidth w = " + w);
        lp.width = w;
        mDialogView.setLayoutParams(lp);

        WindowManager.LayoutParams attributes = mWindow.getAttributes();
        attributes.height = mContext.getResources().getDimensionPixelSize(R.dimen.volume_dialog_height);
        attributes.width = mContext.getResources().getDimensionPixelSize(R.dimen.volume_dialog_width);
        mWindow.setAttributes(attributes);
    }

    private void dismissH() {
        GLog.d(TAG, "dismissH: ");
        if (mVolumeDialogAnimator == null || mVolumeDialogAnimator.isAnimating()) {
            return;
        }
        mHandler.removeMessages(UIHandler.DISMISS);
        mHandler.removeMessages(UIHandler.SHOW);
        if (!mShowing) {
            return;
        }
        mShowing = false;
        mVolumeDialogAnimator.startDismiss();
    }

    private void setContentViewH(ViewGroup view) {
        GLog.d(TAG, "setContentViewH: view: " + view + "; mDialogView: " + mDialogView);
        if (mDialogView == view) {
            GLog.d(TAG, "setContentViewH: SKIP" );
            return;
        }
        mHandler.removeMessages(UIHandler.DISMISS);
        if (view != null) {
            initDialog();
            mDialogView = view;
            mDialog.setContentView(view);
            updateWindowWidth();
            mVolumeDialogAnimator = new VolumeDialogAnimator(mDialog, mDialogView, animating -> {
                if (animating) return;
                notifyStateChanged(mShowing);
            });
        }
    }

    final void showH() {
        if (mVolumeDialogAnimator == null) {
            return;
        }
        mHandler.removeMessages(UIHandler.SHOW);
        mHandler.removeMessages(UIHandler.DISMISS);
        rescheduleTimeoutH();

        if (mShowing) {
            return;
        }
        mShowing = true;
        mVolumeDialogAnimator.startShow();
    }

    public void onChangeHeight(int height) {
        TransitionManager.endTransitions(mDialogView);
        mWindow.setLayout(mWindow.getAttributes().width, height);
        TransitionManager.beginDelayedTransition(mDialogView, getTransition(height));
    }

    private AutoTransition getTransition(int height) {
        AutoTransition transition = new AutoTransition();
        transition.setDuration(300);
        transition.setInterpolator(Interpolators.LINEAR_OUT_SLOW_IN);
        transition.addListener(new Transition.TransitionListener() {
            @Override
            public void onTransitionStart(Transition transition) {}

            @Override
            public void onTransitionEnd(Transition transition) {
                mWindow.setLayout(mWindow.getAttributes().width, height);
            }

            @Override
            public void onTransitionCancel(Transition transition) {}

            @Override
            public void onTransitionPause(Transition transition) {
                mWindow.setLayout(mWindow.getAttributes().width, height);
            }

            @Override
            public void onTransitionResume(Transition transition) {}
        });
        return transition;
    }

    private final class VolumeDialogImpl extends Dialog {

        private VolumeDialogImpl(Context context) {
            super(context);
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (isShowing()) {
                if (event.getAction() == MotionEvent.ACTION_OUTSIDE) {
                    mHandler.sendEmptyMessageDelayed(UIHandler.DISMISS, PRE_DISMISS_DELAY);
                    return true;
                }
            }
            return false;
        }

        @Override
        public boolean dispatchTouchEvent(MotionEvent ev) {
            rescheduleTimeoutH();
            return super.dispatchTouchEvent(ev);
        }
    }

    private void notifyStateChanged(boolean isDialogShown) {
        for (Callback callback : mCallbacks) {
            callback.onDialogStateChanged(isDialogShown);
        }
    }

    private final class UIHandler extends Handler {

        private static final int SHOW = 1;
        private static final int DISMISS = 2;
        private static final int RESCHEDULE_TIMEOUT = 3;
        private static final int SET_VIEW_MSG = 4;

        private UIHandler() {
            super(Looper.getMainLooper());
        }

        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case SHOW: showH(); break;
                case DISMISS: dismissH(); break;
                case RESCHEDULE_TIMEOUT: rescheduleTimeoutH(); break;
                case SET_VIEW_MSG: setContentViewH((ViewGroup) msg.obj);break;
            }
        }
    }


    /**
     * This callback is used to observe the appearance and disappearance of the dialog.
     */
    public interface Callback {
        /**
         * Notifies when dialog state changes
         * @param isDialogShown true if dialog is shown, false if dialog is hidden
         */
        void onDialogStateChanged(boolean isDialogShown);
    }
}
