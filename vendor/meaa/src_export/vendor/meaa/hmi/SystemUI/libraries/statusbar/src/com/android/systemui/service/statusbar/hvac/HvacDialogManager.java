/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 *
 */
package com.android.systemui.service.statusbar.hvac;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Point;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.os.RemoteCallbackList;
import android.os.RemoteException;
import androidx.annotation.NonNull;
import android.os.SystemClock;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;

import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.IHvacCallback;
import com.android.systemui.service.statusbar.statusbarwindows.blackscreen.ScreenOffWindow;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.HvacData;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.HvacUpdateData;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupSeekBar;

import java.util.HashMap;
import java.util.function.Consumer;

import static android.view.WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED;
import static android.view.WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
import static android.view.WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS;
import static android.view.WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE;
import static android.view.WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL;
import static android.view.WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED;
import static android.view.WindowManager.LayoutParams.FLAG_TOUCHABLE_WHEN_WAKING;
import static android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION;
import static android.view.WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH;
import static android.view.WindowManager.LayoutParams.TYPE_BOOT_PROGRESS;

/**
 * Created by sergii.muzychuk@globallogic.com on 10.06.20.
 */
final class HvacDialogManager {

    private static final String TAG = HvacDialogManager.class.getSimpleName();
    private static final long DIALOG_SHOW_TIMEOUT_MILLIS = 5000;

    private static final String SHOW_POPUP_AT_LOCATION_TOKEN = "show_popup_at_location_token";
    private static final String SHOW_DYNAMIC_POPUP_TOKEN = "show_dynamic_popup_token";
    private static final String UPDATE_POPUP_TOKEN = "update_popup_token";
    private static final String SHOW_POPUP_TOKEN = "show_popup_token";
    private static final String DISMISS_TOKEN = "dismiss_popup_token";
    private static class InstanceHolder {
        static final HvacDialogManager sInstance = new HvacDialogManager();
    }
    private Context mContext;
    private Window mWindow;
    private Dialog mDialog;
    private final UIHandler mHandler = new UIHandler();
    private final RemoteCallbackList<IHvacCallback> mCallbacks = new RemoteCallbackList<>();
    private int mPositionX;
    private int mPositionY;
    private Point mScreenSize;
    private boolean mIsHvacPopupShown = false;

    public static HvacDialogManager getInstance() {
        return InstanceHolder.sInstance;
    }

    private HvacDialogManager() {
    }

    /**
     * Initialize the HvacDialogManager
     *
     * @param context - Context of application
     */
    public void init(@NonNull Context context) {
        mContext = context;
    }

    /**
     * Show dynamic popup
     *
     * @param hvacData  - wrapped popup data
     */
    public void showPopup(HvacData hvacData) {
        mHandler.removeCallbacksAndMessages(SHOW_DYNAMIC_POPUP_TOKEN);
        mHandler.postAtTime(() -> showPopupH(hvacData),
                SHOW_DYNAMIC_POPUP_TOKEN, SystemClock.uptimeMillis());
    }

    /**
     * Update popup
     *
     * @param hvacUpdateData  - wrapped popup update data
     */
    public void updatePopup(HvacUpdateData hvacUpdateData) {
        mHandler.removeCallbacksAndMessages(UPDATE_POPUP_TOKEN);
        mHandler.postAtTime(() -> updatePopupH(hvacUpdateData),
                UPDATE_POPUP_TOKEN, SystemClock.uptimeMillis());
    }

    /**
     * Set position of hvac popup
     *
     * @param x - horizontal position
     * @param y - vertical position
     */
    public void setPosition(int x, int y) {
        GLog.d(TAG, "setPosition: x" + x + "; y:" + y);
        Message msg = mHandler.obtainMessage(UIHandler.SET_POSITION, x, y);
        mHandler.sendMessage(msg);
    }

    /**
     * Add callback to observe dialog appearing state changes.
     *
     * @param callback listener
     * @return true if callback register successful, false otherwise
     */
    public boolean addCallback(IHvacCallback callback) {
        GLog.d(TAG, "addCallback: Before:" + callback);
        return mCallbacks.register(callback);
    }

    /**
     * Remove callback which observe dialog appearing state changes
     *
     * @param callback
     * @return true if callback unregister successful, false otherwise
     */
    public boolean removeCallback(IHvacCallback callback) {
        GLog.d(TAG, "removeCallback: callback:" + callback);
        return mCallbacks.unregister(callback);
    }

    /**
     * Dismisses previously showed dialog.
     */
    public void dismiss() {
        mHandler.removeCallbacksAndMessages(DISMISS_TOKEN);
        mHandler.postAtTime(() ->  dismissH(true),
                DISMISS_TOKEN, SystemClock.uptimeMillis());
    }

    private void rescheduleTimeoutH() {
        Message msg = mHandler.obtainMessage(UIHandler.DISMISS);
        mHandler.removeMessages(UIHandler.DISMISS);
        mHandler.sendMessageDelayed(msg, DIALOG_SHOW_TIMEOUT_MILLIS);
        GLog.d(TAG, "rescheduleTimeout " + DIALOG_SHOW_TIMEOUT_MILLIS);
    }

    private void initDialog(int width, int height, int x, int y) {
        mDialog = new Dialog(mContext);
        mWindow = mDialog.getWindow();
        mWindow.requestFeature(Window.FEATURE_NO_TITLE);
        mWindow.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        mWindow.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);

        mWindow.setAttributes(getWindowLayoutParams(width, height, x, y));
        mDialog.setCanceledOnTouchOutside(true);
        mDialog.setOnCancelListener(dialog -> {
            GLog.d(TAG, "OnCancelListener: popupClosed");
            notifyListenerOnClose();
        });
        mWindow.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_NOTHING);
    }

    private WindowManager.LayoutParams getWindowLayoutParams(int width, int height, int x, int y) {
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
                width,
                height, TYPE_BOOT_PROGRESS, flags, PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.LEFT;
        params.x = x;
        params.y = y;

        return params;
    }

    private void updateWindowsAttribute(int width, int height) {
        WindowManager.LayoutParams attributes = mWindow.getAttributes();
        if (width >= 0) {
            attributes.width = width;
        } else {
            width = attributes.width;
        }
        if (height >= 0) {
            attributes.height = height;
        } else {
            height = attributes.height;
        }

        if (mScreenSize == null) {
            Display display = mWindow.getWindowManager().getDefaultDisplay();
            mScreenSize = new Point();
            display.getRealSize(mScreenSize);
        }
        if (mPositionX + width > mScreenSize.x) {
            attributes.x = mScreenSize.x - width;
        } else {
            attributes.x = mPositionX;
        }
        if (mPositionY + height > mScreenSize.y) {
            attributes.y = mScreenSize.y - height;
        } else {
            attributes.y = mPositionY;
        }
        mWindow.setAttributes(attributes);
    }

    private void updateWindowsAttribute(int width, int height, int x, int y) {
        WindowManager.LayoutParams attributes = mWindow.getAttributes();
        if (width >= 0) {
            attributes.width = width;
        }
        if (height >= 0) {
            attributes.height = height;
        }
        if (x >= 0) {
            attributes.x = x;
        }
        if (y >= 0) {
            attributes.y = y;
        }
        mWindow.setAttributes(attributes);
    }

    private void dismissH(boolean isTimeout) {
        GLog.d(TAG, "dismissH: " + isTimeout);
        if (!mIsHvacPopupShown) {
            GLog.d(TAG, "nothing to dismiss");
            notifyListenerOnClose();
            return;
        }

        mHandler.removeMessages(UIHandler.DISMISS);
        if (mDialog != null) {
            mDialog.dismiss();
        }
        if (isTimeout) {
            ScreenOffWindow.getInstance().showTouchMeHint();
        }
        notifyListenerOnClose();
        mIsHvacPopupShown = false;
    }

    private void notifyListenerOnShow() {
        int i = mCallbacks.beginBroadcast();
        GLog.d(TAG, "notifyListenerOnShow: " + i);
        while (i > 0) {
            i--;
            IHvacCallback callback = mCallbacks.getBroadcastItem(i);
            if (callback != null) {
                try {
                    callback.onPopupShowed();
                } catch (RemoteException exception) {
                    GLog.w(TAG, "notifyListenerOnShow: error");
                }
            }
        }
        mCallbacks.finishBroadcast();
    }

    public void showPopupH(HvacData hvacData) {
        GLog.d(TAG, "showPopup() " + hvacData.getWidth() + " " + hvacData.getHeight() + " "
                + hvacData.getRemoteViews());
        rescheduleTimeoutH();
        ScreenOffWindow.getInstance().hideTouchMeHint();
        if (hvacData.getRemoteViews() != null) {
            FrameLayout frameLayout = new FrameLayout(mContext);
            View view = hvacData.getRemoteViews().apply(mContext, frameLayout);
            view.setDrawingCacheEnabled(false);
            if (mDialog == null) {
                initDialog(hvacData.getWidth(), hvacData.getHeight(), hvacData.getPositionX(), hvacData.getPositionY());
                view.getViewTreeObserver().addOnGlobalLayoutListener(
                        new ViewTreeObserver.OnGlobalLayoutListener() {
                            @Override
                            public void onGlobalLayout() {
                                view.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                                updateWindowsAttribute(hvacData.getWidth(), hvacData.getHeight(),
                                        hvacData.getPositionX(), hvacData.getPositionY());
                            }
                        });
            } else {
                updateWindowsAttribute(hvacData.getWidth(), hvacData.getHeight(),
                        hvacData.getPositionX(), hvacData.getPositionY());
            }
            mDialog.setContentView(view);
            mDialog.show();
            notifyListenerOnShow();
            setupSeekBar(hvacData.getSeekBarResourceIds(), view);
            setupButtons(hvacData.getButtonsIds(), view);
            mIsHvacPopupShown = true;
        }
    }

    private void setupButtons(int[] resourceId, View view) {
        if (!resourcesAreValid(resourceId, view)) return;
        for (int id : resourceId) {
            View button = view.findViewById(id);
            button.setOnTouchListener((v, event) -> {
                GLog.d(TAG, "Button: MotionEvent = " + event.getAction());
                notifyListenerButtonChanged(event.getAction(), button.getId());
                return false;
            });
        }
    }

    private void setupSeekBar(int[] resourceId, View view) {
        if (!resourcesAreValid(resourceId, view)) return;
        for (int id : resourceId) {
            PopupSeekBar seekBar = (PopupSeekBar)view.findViewById(id);
            seekBar.setOnSeekBarChangeListener(
                    new SeekBar.OnSeekBarChangeListener() {
                        @Override
                        public void onProgressChanged(SeekBar seekBar,
                                                      int progress, boolean fromUser) {
                            GLog.d(TAG, "OnSeekBarChangeListener onProgressChanged p= " + progress);
                            notifySeekbarProgressChanged(progress, seekBar.getId(), fromUser);
                        }

                        @Override
                        public void onStartTrackingTouch(SeekBar seekBar) {
                        }

                        @Override
                        public void onStopTrackingTouch(SeekBar seekBar) {
                        }
                    }
            );
        }
    }

    private void notifyListenerButtonChanged(int action, int id) {
        notifyAction((callback) -> {
                    try {
                        GLog.d(TAG, "onButtonChanged progress= " + action);
                        callback.onButtonStateChanged(action, id);
                    } catch (RemoteException exception) {
                        GLog.w(TAG, "notifyListenerButtonChanged: error");
                    }
                }
        );
    }

    private void notifySeekbarProgressChanged(int progress, int id, boolean fromUser){
        notifyAction((callback) -> {
                    try {
                        GLog.d(TAG, "onSeekBarProgressChanged progress= " + progress);
                        callback.onSeekBarProgressChanged(progress, id, fromUser);
                    } catch (RemoteException exception) {
                        GLog.w(TAG, "notifyListenerSeekBarChanged: error");
                    }
                }
        );
    }

    public void updatePopupH(HvacUpdateData hvacUpdateData) {
        GLog.d(TAG, "updatePopup()");
        if (mDialog == null || !mDialog.isShowing()) {
            GLog.d(TAG, "updatePopup(): mDialog not ready");
            return;
        }

        if (hvacUpdateData.getPositionX() >= 0 || hvacUpdateData.getPositionY() >= 0) {
            updateWindowsAttribute(hvacUpdateData.getWidth(), hvacUpdateData.getHeight(),
                    hvacUpdateData.getPositionX(), hvacUpdateData.getPositionY());
        } else {
            updateWindowsAttribute(hvacUpdateData.getWidth(), hvacUpdateData.getHeight());
        }

        if (hvacUpdateData.isTimeoutUpdate()) {
            rescheduleTimeoutH();
        }

        HashMap<Integer, String> textMap = hvacUpdateData.getTextMap();
        if (textMap != null && !textMap.isEmpty()) {
            for (int id : textMap.keySet()) {
                View view = mDialog.findViewById(id);
                if (view != null) {
                    try {
                        ((TextView)view).setText(textMap.get(id));
                    } catch (ClassCastException e) {
                        GLog.w(TAG, "updatePopup(): View not extend TextView. View id: " + id);
                    }
                } else {
                    GLog.w(TAG, "updatePopup(): Not found view, during setting its text. View id:" + id);
                }
            }
        }

        HashMap<Integer, Integer> backgroundMap = hvacUpdateData.getBackgroundMap();
        if (backgroundMap != null && !backgroundMap.isEmpty()) {
            for (int id : backgroundMap.keySet()) {
                View view = mDialog.findViewById(id);
                if (view != null) {
                    view.setBackgroundResource(backgroundMap.get(id));
                } else {
                    GLog.w(TAG, "updatePopup(): Not found view, during setting its background. View id:" + id);
                }
            }
        }

        HashMap<Integer, Integer> progressMap = hvacUpdateData.getProgressMap();
        if (progressMap != null && !progressMap.isEmpty()) {
            for (int id : progressMap.keySet()) {
                View view = mDialog.findViewById(id);
                if (view != null) {
                    try {
                        ((ProgressBar)view).setProgress(progressMap.get(id));
                    } catch (ClassCastException e) {
                        GLog.w(TAG, "updatePopup(): View not extend ProgressBar. View id: " + id);
                    }
                } else {
                    GLog.w(TAG, "updatePopup(): Not found view, during setting its progress. View id:" + id);
                }
            }
        }

        HashMap<Integer, Integer> imageMap = hvacUpdateData.getImageMap();
        if (imageMap != null && !imageMap.isEmpty()) {
            for (int id : imageMap.keySet()) {
                View view = mDialog.findViewById(id);
                if (view != null) {
                    try {
                        ((ImageView)view).setImageResource(imageMap.get(id));
                    } catch (ClassCastException e) {
                        GLog.w(TAG, "updatePopup(): View not extend ImageView. View id: " + id);
                    }
                } else {
                    GLog.w(TAG, "updatePopup(): Not found view, during setting image in its. View id:" + id);
                }
            }
        }

        HashMap<Integer, Integer> textColorMap = hvacUpdateData.getTextColorMap();
        if (textColorMap != null && !textColorMap.isEmpty()) {
            for (int id : textColorMap.keySet()) {
                View view = mDialog.findViewById(id);
                if (view != null) {
                    try {
                        ((TextView)view).setTextColor(textColorMap.get(id));
                    } catch (ClassCastException e) {
                        GLog.w(TAG, "updatePopup(): View not extend TextView. View id: " + id);
                    }
                } else {
                    GLog.w(TAG, "updatePopup(): Not found view, during setting its text color. View id:" + id);
                }
            }
        }

        HashMap<Integer, Integer> visibilityMap = hvacUpdateData.getVisibilityMap();
        if (visibilityMap != null && !visibilityMap.isEmpty()) {
            for (int id : visibilityMap.keySet()) {
                View view = mDialog.findViewById(id);
                if (view != null) {
                    view.setVisibility(visibilityMap.get(id));
                } else {
                    GLog.w(TAG, "updatePopup(): Not found view, during changing its visibility. View id:" + id);
                }
            }
        }

        HashMap<Integer, Boolean> enabledMap = hvacUpdateData.getEnabledMap();
        if (enabledMap != null && !enabledMap.isEmpty()) {
            for (int id : enabledMap.keySet()) {
                View view = mDialog.findViewById(id);
                if (view != null) {
                    view.setEnabled(enabledMap.get(id));
                } else {
                    GLog.d(TAG, "updatePopup(): Not found view, during to enable its. View id:" + id);
                }
            }
        }
    }

    private void notifyListenerOnClose() {
        notifyAction((callback) -> {
                    try {
                        callback.onPopupClosed();
                    } catch (RemoteException exception) {
                        GLog.w(TAG, "notifyListenerOnShow: error");
                    }
                }
        );
    }

    private void notifyAction(Consumer<IHvacCallback> consumer) {
        int i = mCallbacks.beginBroadcast();
        GLog.d(TAG, "notifyAction: " + i);
        while (i > 0) {
            i--;
            IHvacCallback callback = mCallbacks.getBroadcastItem(i);
            if (callback != null) {
                consumer.accept(callback);
            }
        }
        mCallbacks.finishBroadcast();
    }

    private boolean resourcesAreValid(int[] resourceId, View view) {
        if (resourceId == null) return false;
        if (resourceId.length == 0) return false;
        if (view == null) return false;
        return true;
    }

    private final class UIHandler extends Handler {

        private static final int DISMISS = 1;
        private static final int RESCHEDULE_TIMEOUT = 2;
        private static final int SET_POSITION = 5;
        private static final int ARG_DISMISS = 1;

        private UIHandler() {
            super(Looper.getMainLooper());
        }

        @Override
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case DISMISS:
                    dismissH(msg.arg1 != ARG_DISMISS);
                    break;
                case RESCHEDULE_TIMEOUT:
                    rescheduleTimeoutH();
                    break;
                case SET_POSITION:
                    setPositionH(msg.arg1, msg.arg2);
            }
        }
    }

    private void setPositionH(int x, int y) {
        mPositionX = x;
        mPositionY = y;
    }
}
