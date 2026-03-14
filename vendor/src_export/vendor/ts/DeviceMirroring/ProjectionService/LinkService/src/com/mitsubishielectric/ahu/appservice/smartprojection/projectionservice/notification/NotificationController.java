/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    NotificationController.java
/// @brief    Notification controller.
/// @details  Notification controller. Used to init layout And parameters.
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

import java.util.ArrayList;
import java.util.List;
import android.content.Context;
import com.mitsubishielectric.ahu.appservice.smartprojection.R;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.NotificationManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.StatusBarNotificationController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.MediaNotificationController;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.notification.PhoneNotificationController;
/**
 * The controller of Notication.
 */
public class NotificationController {

    public static final String TAG = "NotificationController";

    private static final List<Integer> NOTIFICATION_PARAMETERS = new ArrayList<Integer>();

    private static final List<Integer> MEDIA_PARAMETERS = new ArrayList<Integer>();

    private static final List<Integer> PHONE_PARAMETERS = new ArrayList<Integer>();
    static {
        // Notification Parameters Init
        NOTIFICATION_PARAMETERS.add(StatusBarNotificationController.AAP_INDEX_IMAGEVIEW_RES,
                R.drawable.ic_android_auto);
        NOTIFICATION_PARAMETERS.add(StatusBarNotificationController.CP_INDEX_IMAGEVIEW_RES,
                R.drawable.ic_apple_carplay);
        NOTIFICATION_PARAMETERS.add(StatusBarNotificationController.INDEX_LAYOUT_ID,
                R.id.statusbar_layout);
        NOTIFICATION_PARAMETERS.add(StatusBarNotificationController.INDEX_AAP_MANUFACTURER_NAME,
                R.string.aap_manufacturer_name);
        NOTIFICATION_PARAMETERS.add(StatusBarNotificationController.INDEX_CP_MANUFACTURER_NAME,
                R.string.cp_manufacturer_name);
        NOTIFICATION_PARAMETERS.add(StatusBarNotificationController.INDEX_DEVICE_LAYOUT_ID,
                R.id.device_layout);
        NOTIFICATION_PARAMETERS.add(StatusBarNotificationController.INDEX_CP_MENUBAR_NAME,
                R.string.cp_menubar_name);
        NOTIFICATION_PARAMETERS.add(StatusBarNotificationController.CL_INDEX_IMAGEVIEW_RES,
                R.drawable.carlife_menubar_icon);
        NOTIFICATION_PARAMETERS.add(StatusBarNotificationController.INDEX_CL_MANUFACTURER_NAME,
                R.string.cl_manufacturer_name);
        NOTIFICATION_PARAMETERS.add(StatusBarNotificationController.INDEX_TEXTVIEW_ID, R.id.title_name);

        // Media Parameters Init
        MEDIA_PARAMETERS.add(MediaNotificationController.INDEX_IMAGEVIEW_ID, R.id.icon_iv);
        MEDIA_PARAMETERS.add(MediaNotificationController.AAP_INDEX_IMAGEVIEW_RES,
                R.drawable.ic_android_auto_launch_icon);
        MEDIA_PARAMETERS.add(MediaNotificationController.CP_INDEX_IMAGEVIEW_RES,
                R.drawable.ic_apple_carplay);
        MEDIA_PARAMETERS.add(MediaNotificationController.INDEX_TEXTVIEW_ID, R.id.title_name);
        MEDIA_PARAMETERS.add(MediaNotificationController.INDEX_LAYOUT_ID, R.id.statusbar_layout);
        MEDIA_PARAMETERS.add(MediaNotificationController.INDEX_AAP_MANUFACTURER_NAME,
                R.string.aap_manufacturer_name);
        MEDIA_PARAMETERS.add(MediaNotificationController.INDEX_CP_MANUFACTURER_NAME,
                R.string.cp_manufacturer_name);
        MEDIA_PARAMETERS.add(MediaNotificationController.INDEX_CARLIFE_MANUFACTURER_NAME,
                R.string.cl_manufacturer_name);
        MEDIA_PARAMETERS.add(MediaNotificationController.INDEX_CARLIFE_AUDIO,
                R.string.cl_audio);
        MEDIA_PARAMETERS.add(MediaNotificationController.CARLIFE_INDEX_IMAGEVIEW_RES,
                R.drawable.ic_carlife_icon);

        // Phone Parameters Init
        PHONE_PARAMETERS.add(PhoneNotificationController.INDEX_IMAGEVIEW_ID, R.id.icon_iv);
        PHONE_PARAMETERS.add(PhoneNotificationController.AAP_INDEX_IMAGEVIEW_RES,
                R.drawable.ic_android_auto_launch_icon);
        PHONE_PARAMETERS.add(PhoneNotificationController.CP_INDEX_IMAGEVIEW_RES,
                R.drawable.ic_apple_carplay);
        PHONE_PARAMETERS.add(PhoneNotificationController.INDEX_TEXTVIEW_ID, R.id.title_name);
        PHONE_PARAMETERS.add(PhoneNotificationController.INDEX_LAYOUT_ID, R.id.statusbar_layout);
        PHONE_PARAMETERS.add(PhoneNotificationController.INDEX_PHONE_INCALL_MESSAGE,
                R.string.phone_incall_message);
        PHONE_PARAMETERS.add(PhoneNotificationController.INDEX_TEXTVIEW_TIME_ID, R.id.title_time);
    }

    private static final int NOTIFICATION_LAYOUT = R.layout.devices_view_layout;

    private static final int MEDIA_LAYOUT = R.layout.remote_view_layout;

    private static final int CALL_STATUS_LAYOUT = R.layout.aa_cp_call_status_view;

    private static final int PROJECTION_LAYOUT = R.layout.projection_remote_view_layout;

    private static final int PHONE_LAYOUT = R.layout.remote_view_layout;

    /**
     * The construct method.
     */
    private NotificationController() {
    }

    /**
     * The method of return NoticationController object.
     *
     * @return The NoticationController object.
     */
    public static NotificationController getInstance() {
        return NotificationControllerInner.sNotificationController;
    }

    /**
     * The static class .
     */
    private static class NotificationControllerInner {
        public static NotificationController sNotificationController = new NotificationController();
    }

    NotificationManager mNotificationManager;

    /**
     * The method of init.
     */
    public void init(Context context) {
        LogUtil.info(TAG, "NoticationController init");
        mNotificationManager = NotificationManager.getInstance(context);
        mNotificationManager.initLayoutAndParameters(NotificationManager.NotificationType
                .NOTIFICATION_TYPE_STATUS_BAR, NOTIFICATION_LAYOUT, NOTIFICATION_PARAMETERS);
        mNotificationManager.initLayoutAndParameters(NotificationManager.NotificationType
                .NOTIFICATION_TYPE_MEDIA, MEDIA_LAYOUT, MEDIA_PARAMETERS);
        mNotificationManager.initLayoutAndParameters(NotificationManager.NotificationType
                .NOTIFICATION_TYPE_PHONE, PHONE_LAYOUT, PHONE_PARAMETERS);
        mNotificationManager.initLayoutAndParameters(NotificationManager.NotificationType
                .NOTIFICATION_TYPE_AA, CALL_STATUS_LAYOUT, MEDIA_PARAMETERS);
        mNotificationManager.initLayoutAndParameters(NotificationManager.NotificationType
                .NOTIFICATION_TYPE_CP, CALL_STATUS_LAYOUT, MEDIA_PARAMETERS);
        mNotificationManager.initLayoutAndParameters(NotificationManager.NotificationType
                .NOTIFICATION_TYPE_PROJECTION, PROJECTION_LAYOUT, MEDIA_PARAMETERS);
    }

}
