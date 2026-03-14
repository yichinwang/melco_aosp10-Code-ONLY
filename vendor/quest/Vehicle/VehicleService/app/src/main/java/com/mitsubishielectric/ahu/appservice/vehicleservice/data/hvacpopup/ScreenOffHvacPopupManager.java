package com.mitsubishielectric.ahu.appservice.vehicleservice.data.hvacpopup;

import android.content.Context;
import android.graphics.Point;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.ClimatePopUpConstant;
import com.mitsubishielectric.ahu.appservice.vehicleservice.climatepopup.controller.ClimatePopUpManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ism.IIsmManager;
import com.mitsubishielectric.ahu.appservice.vehicleservice.data.ism.IsmManager;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.HvacData;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.HvacDataBuilder;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.HvacManager;
import com.mitsubishielectric.ahu.hmi.support.systemui.hvac.HvacUpdateData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief ScreenOffHvacPopupManager provides all functionality related to ScreenOffHvacPopup.
 */
public class ScreenOffHvacPopupManager implements IScreenOffHvacPopupManager, HvacManager.IHvacManagerListener {

    /**
     * Member variable to hold the static instance of ScreenOffHvacPopupManager.
     */
    private static ScreenOffHvacPopupManager sScreenOffHVACPopupManager;

    /**
     * Member variable to store instance of IIsmManager.
     */
    private IIsmManager mIsmManager;

    /**
     * Member variable to store instance of Handler.
     */
    private Handler mHandler = new Handler(Looper.getMainLooper());

    /**
     * Variable to store object of HvacManager.
     */
    private HvacManager mHvacManager;

    /**
     * Variable to store object of HvacManager.
     */
    private boolean mIsForceClosed = false;

    /**
     * Runnable to initialise
     */
    private Runnable mRunnable = () -> {
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "IsmManager.notifyOnPopupClosed triggered");
        if (null != mIsmManager) {
            mIsmManager.notifyOnPopupClosed();
        }
    };

    /**
     * @param context : Instance of Context.
     * @brief Method to initialize class properties.
     */
    public void init(Context context) {
        TraceLog.log(ClimatePopUpConstant.TAG, "init");
        if (null != context) {
            mHvacManager = new HvacManager(context, this);
        }
        mIsmManager = IsmManager.getInstance();
    }

    /**
     * @return sScreenOffHvacPopupManager : Instance of ScreenOffHvacPopupManager.
     * @brief Method to get static instance of ScreenOffHvacPopupManager.
     */
    public static ScreenOffHvacPopupManager getInstance() {
        TraceLog.entryLog();
        if (sScreenOffHVACPopupManager == null) {
            synchronized (ScreenOffHvacPopupManager.class) {
                sScreenOffHVACPopupManager = new ScreenOffHvacPopupManager();
            }
        }
        TraceLog.exitLog();
        return sScreenOffHVACPopupManager;
    }

    /**
     * @param width  : width of HavcPopup.
     * @param height : height of HvacPopup.
     * @param x      : X position of HvacPopup.
     * @param y      : Y position of HvacPopup.
     * @param view   : Instance of RemoteView.
     * @brief Method to Show HvacPopup.
     */
    @Override
    public void showPopup(int width, int height, int x, int y, RemoteViews view, int [] buttonInfo,
                          int[] seekBarInfo) {
        TraceLog.log(ClimatePopUpConstant.TAG, "showPopup: W-" + width + " H-" + height);
        if (null != mHvacManager) {
            try {
                HvacData hvacData = new HvacDataBuilder()
                        .setHeight(height)
                        .setWidth(width)
                        .setPositionX(x)
                        .setPositionY(y)
                        .setmButtonsIds(buttonInfo)
                        .setSeekBarResourceIds(seekBarInfo)
                        .setRemoteViews(view)
                        .createHvacData();
                mHvacManager.showPopup(hvacData);
            } catch (RuntimeException ex) {
                TraceLog.exceptionLog("showPopup", ex);
            }
        }
    }

    /**
     * @param hvacData Popup X,Y popup position.
     * @breif Method to show hvac popup.
     */
    @Override
    public void showPopup(HvacData hvacData) {
        if (null != mHvacManager) {
            try {
                mHvacManager.showPopup(hvacData);
            } catch (RuntimeException ex) {
                TraceLog.exceptionLog("showPopup", ex);
            }
        }
    }

    /**
     * @param width  Current width of the view.
     * @param height Current height of the view.
     * @param point  Popup X,Y popup position.
     * @param view   Current Remote view.
     * @breif Method to show hvac popup.
     */
    @Override
    public void showPopup(int width, int height, Point point, RemoteViews view,
                          int[] buttons) {
        TraceLog.log(ClimatePopUpConstant.TAG, "showPopup: W-" + width + " H-" + height);
        if (null != mHvacManager) {
            try {
                HvacData hvacData = new HvacDataBuilder()
                    .setHeight(height)
                    .setWidth(width)
                    .setPositionX(point.x)
                    .setPositionY(point.y)
                    .setmButtonsIds(buttons)
                    .setRemoteViews(view)
                    .createHvacData();
                mHvacManager.showPopup(hvacData);
            } catch (RuntimeException ex) {
                TraceLog.exceptionLog("showPopup", ex);
            }
        }
    }

    /**
     * @param width  Current width of the view.
     * @param height Current height of the view.
     * @param point  Popup X,Y popup position.
     * @param view   Current Remote view.
     * @breif Method to show hvac popup.
     */
    @Override
    public void showPopup(int width, int height, Point point, RemoteViews view,
                          int[] buttons, int[] seekbarids) {
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "showPopup: W-" + width + " H-" + height);
        if (null != mHvacManager) {
            try {
                HvacData hvacData = new HvacDataBuilder()
                    .setHeight(height)
                    .setWidth(width)
                    .setPositionX(point.x)
                    .setPositionY(point.y)
                    .setmButtonsIds(buttons)
                    .setSeekBarResourceIds(seekbarids)
                    .setRemoteViews(view)
                    .createHvacData();
                mHvacManager.showPopup(hvacData);
            } catch (RuntimeException ex) {
                TraceLog.exceptionLog("showPopup", ex);
            }
        }
    }

    /**
     * @param updateData Popup X,Y popup position.
     * @breif Method to show hvac popup.
     */
    @Override
    public void updateLastPopup(HvacUpdateData updateData) {
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "showPopup: Update");
        if (null != mHvacManager) {
            try {
                mHvacManager.updatePopup(updateData);
            } catch (RuntimeException ex) {
                TraceLog.exceptionLog("showPopup", ex);
            }
        }
    }

    /**
     * @brief Method to Close HvacPopup.
     */
    @Override
    public void closePopup() {
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "closePopup");

        if (null != mHvacManager) {
            try {
                mIsForceClosed = true;
                mHvacManager.closePopup();
            } catch (RuntimeException ex) {
                mIsForceClosed = false;
                TraceLog.exceptionLog("closePopup", ex);
            }
        }
        ClimatePopUpManager.getInstance().resetLastPopup();
    }

    /**
     * @return boolean : Screen/User On/Off status.
     * @brief Method to get Screen/User On/Off status.
     */
    public boolean getScreenOnOffStatus() {
        TraceLog.log(ClimatePopUpConstant.TAG, "getScreenOnOffStatus");
        boolean isScreenOnOffStatus = false;
        if (null != mIsmManager) {
            isScreenOnOffStatus = mIsmManager.getScreenUserOnOfStatus();
        }
        return isScreenOnOffStatus;
    }

    /**
     * @brief PopupShowed Callback.
     */
    @Override
    public void onPopupShowed() {
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "onPopupShowed");
        if (null != mIsmManager) {
            mIsmManager.notifyOnPopupShowed();
        }
        ClimatePopUpManager.getInstance().initializePopup();
    }

    /**
     * @brief PopupClosed Callback.
     */
    @Override
    public void onPopupClosed() {
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "onPopupClosed");

        if (mIsForceClosed) {
            TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG, "mIsForceClosed:" + mIsForceClosed);
            mIsForceClosed = false;
            if (getScreenOnOffStatus()) {
                mHandler.removeCallbacks(mRunnable);
            }
        } else {
            ClimatePopUpManager.getInstance().resetLastPopup();
            if (getScreenOnOffStatus()) {
                mHandler.postDelayed(mRunnable, ClimatePopUpConstant.ISM_NOTIFY_DELAY);
            } else {
                mIsmManager.notifyOnPopupClosed();
            }
        }
    }

    @Override
    public void onSeekBarProgressChanged(int progress, int resourceId, boolean fromUser) {
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG,
            "onSeekBarProgressChanged() called with: "
                + "progress = [" + progress + "], fromUser = [" + fromUser + "]");
        if (fromUser) {
            ClimatePopUpManager.getInstance().updateProgressChange(progress, resourceId);
        }
    }

    @Override
    public void onButtonStateChanged(int action, int resourceId) {
        TraceLog.log(Log.WARN, ClimatePopUpConstant.TAG,
            "onButtonStateChanged() called with: "
                + "action = [" + action + "], resourceId = [" + resourceId + "]");
    }
}
