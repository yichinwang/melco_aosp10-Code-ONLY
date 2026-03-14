/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    AbsNotificationController.java.java
/// @brief    The abstract class for Notification Controller.
/// @details  The abstract class for Notification Controller.
/// @version 1.0
/// @author  xufusheng
/// @date    2018-11-12
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2018-11-12            xufusheng         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification;

import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.TimeZone;
import java.text.SimpleDateFormat;
import android.os.SystemClock;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Message;
import android.os.Looper;
import android.content.Context;
import android.content.Intent;
import android.widget.RemoteViews;
import android.app.PendingIntent;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.NotificationManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaStatus;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.subdisplay.ProjectionMediaMetadata;


/**
 * The controller of Media Notification for Android Auto or CarPlay.
 */
public abstract class AbsNotificationController {

    private static final String TAG = "AbsNotificationController";

    protected Object mLock = new Object();

    /** status of no device connection. */
    public static final int STATUS_CONNECTION_NO_DEVICE = 0;

    /** status of aap connection. */
    public static final int STATUS_CONNECTION_AAP = 1;

    /** status of cp connection. */
    public static final int STATUS_CONNECTION_CP = 2;

    /** status of cp connection. */
    public static final int STATUS_CONNECTION_CARLIFE = 3;

    /** Currently in a call. */
    public static final int PHONE_IN_CALL = 0;

    /** Call is on hold. */
    public static final int PHONE_ON_HOLD = 1;

    /** No on going calls. */
    public static final int PHONE_INACTIVE = 2;

    /** Call is incoming. */
    public static final int PHONE_INCOMING = 3;

    /** Call is conferenced. */
    public static final int PHONE_CONFERENCED = 4;

    /** Call is muted. */
    public static final int PHONE_MUTED = 5;

    /**
     * int LayoutId.
     */
    protected int mLayoutId;

    /**
     * boolean Notification Showing.
     */
    protected boolean mNotificationShowing;

    /**
     * int connection state.
     */
    protected int mConnectionState;

    /**
     * boolean Screen Focused.
     */
    protected boolean mScreenFocused;

    /**
     * boolean current device disconnected.
     */
    protected boolean mDisconnect = false;

    /**
     * The method of update Notification.
     */
    protected abstract void updateNotificationLocked();

    /**
     * The method of update Notification.
     */
    protected abstract void updateManufacturerInfo(int state);

    /**
     * The method of update Screen Focus State.
     *
     * @param hasFocus hasFocus
     *
     */
    protected void updateScreenFocusState(boolean hasFocus, boolean isDisconnect) {
        synchronized (mLock) {
            if (mDisconnect != isDisconnect) {
                mDisconnect = isDisconnect;
                LogUtil.info(TAG, "Screen Focus changed, isDisconnect: " + mDisconnect);
            }
            if (mScreenFocused != hasFocus) {
                mScreenFocused = hasFocus;
                LogUtil.info(TAG,"Screen Focus changed, hasFocus: " + mScreenFocused);
                updateNotificationLocked();
                LogUtil.info(TAG,"update Media Screen Display end");
            }
        }
    }

    /**
     * The method of update LinkStatus.
     *
     * @param isDisconnect isDisconnect
     *
     */
    protected void updateDeviceLinkStatus(boolean isDisconnect) {
        synchronized (mLock) {
            if (mDisconnect != isDisconnect) {
                mDisconnect = isDisconnect;
                LogUtil.info(TAG, "LinkStatus changed, isDisconnect: " + mDisconnect);
            }
        }
    }

}
