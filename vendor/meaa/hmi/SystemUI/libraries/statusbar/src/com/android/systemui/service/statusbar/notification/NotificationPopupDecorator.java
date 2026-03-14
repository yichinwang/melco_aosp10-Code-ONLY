/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.android.systemui.service.statusbar.notification;

import android.app.Notification;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Bundle;
import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import android.text.TextUtils;
import android.util.Pair;
import android.view.View;
import android.widget.RemoteViews;

import com.android.systemui.R;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupReqInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.ExtPopupUpdateInfo;
import com.mitsubishielectric.ahu.efw.lib.popupservice.PopupManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;

import java.util.ArrayList;
import java.util.List;

import static com.android.systemui.service.statusbar.view.notificationlist.MeaaNotificationActivity.EMPTY_FIELD;

/**
 * Created by Oleksandr Stetsko (oleksandr.stetsko@globallogic.com)
 */
public final class NotificationPopupDecorator {

    static final String EXTRA_NOTIFICATION = "_meaa_notification_";
    static final String EXTRA_NOTIFICATION_ACTION = "_meaa_notification_action_";
    private static final int REQUEST_CODE = 13;
    private static final String TAG = NotificationPopupDecorator.class.getSimpleName();

    private RemoteViews mRemoteViews;
    private Context mContext;

    private RemoteViews mNestedView;

    public NotificationPopupDecorator(RemoteViews view, Context context) {
        mRemoteViews = view;
        mContext = context;
        addNestedView();
    }

    private void addNestedView() {
        mNestedView = new RemoteViews(mContext.getPackageName(), R.layout.notification_popup_content_layout);
        mRemoteViews.addView(R.id.main_group, mNestedView);
    }

    private void addNestedViewTitleOnly() {
        mNestedView = new RemoteViews(mContext.getPackageName(), R.layout.notification_popup_content_layout_title_only);
        mRemoteViews.addView(R.id.main_group, mNestedView);
    }

    public final List<Intent> attachNotificationToView(@NonNull MeaaNotification meaaNotification, ExtPopupReqInfo reqInfo) {
        List<Intent> intentList = new ArrayList<>();

        int[] buttonIds = {R.id.close_button, R.id.main_group};
        reqInfo.setOperationEnabledParts(buttonIds);

        if (meaaNotification.hasBigStyle()) {
            RemoteViews bigContent = meaaNotification.getBigContentView();
            GLog.d(TAG, "meaaNotification.hasBigStyle(): true, bigContent = " + bigContent);
            if (bigContent != null) {
                //use custom popup view
                mRemoteViews.removeAllViews(R.id.main_group);
                mRemoteViews.addView(R.id.main_group, bigContent);
            }
        } else {
                mRemoteViews.removeAllViews(R.id.main_group);
            GLog.d(TAG, "meaaNotification.hasBigStyle(): false, meaaNotification.getContentView() = " + meaaNotification.getContentView());
            if (meaaNotification.getContentView() != null) {
                //use custom content
                RemoteViews content = meaaNotification.getContentView();
                mRemoteViews.addView(R.id.main_group, content);
            } else {
                //common behavior
                if (meaaNotification.getText().equals(EMPTY_FIELD)) {
                    addNestedViewTitleOnly();
                } else {
                    addNestedView();
                    mRemoteViews.setTextViewText(R.id.notification_text, meaaNotification.getText());
                }
                mRemoteViews.setTextViewText(R.id.notification_title, meaaNotification.getTitle());

                updateIconView(meaaNotification);

                Notification.Action[] actions = meaaNotification.getActions();

                //Main Click
                final Intent mainIntent = PopupManager.getInstance().createIntent();
                mainIntent.putExtra(EXTRA_NOTIFICATION, meaaNotification);
                mainIntent.setClass(mContext, NotificationPopupManager.PopupResultReceiver.class);
                mainIntent.setAction(NotificationPopupManager.ACTION_POPUP_MAIN);

                final PendingIntent mainPendingIntent = PendingIntent.getBroadcast(mContext,
                        REQUEST_CODE, mainIntent, PendingIntent
                                .FLAG_UPDATE_CURRENT);
                mRemoteViews.setOnClickPendingIntent(R.id.main_group, mainPendingIntent);
                intentList.add(mainIntent);

                if (actions == null || actions.length == 0) {
                    //close button
                    mRemoteViews.setViewVisibility(R.id.action1, View.GONE);
                    mRemoteViews.setViewVisibility(R.id.action2, View.GONE);
                    mRemoteViews.setViewVisibility(R.id.close_button, View.VISIBLE);

                    final Intent onClickIntentClose = PopupManager.getInstance().createIntent();
                    onClickIntentClose.setClass(mContext, NotificationPopupManager.PopupResultReceiver.class);
                    onClickIntentClose.setAction(NotificationPopupManager.ACTION_POPUP_CLOSE);

                    intentList.add(onClickIntentClose);

                    final PendingIntent onClickPendingIntentClose = PendingIntent.getBroadcast(mContext, REQUEST_CODE,
                            onClickIntentClose, PendingIntent.FLAG_UPDATE_CURRENT);

                    mRemoteViews.setOnClickPendingIntent(R.id.close_button, onClickPendingIntentClose);
                } else {
                    if (actions.length == 1) {
                        //close button +action
                        mRemoteViews.setViewVisibility(R.id.action1, View.VISIBLE);
                        mRemoteViews.setViewVisibility(R.id.close_button, View.VISIBLE);
                        mRemoteViews.setViewVisibility(R.id.action2, View.GONE);

                        final Notification.Action action = actions[0];
                        mRemoteViews.setTextViewText(R.id.action_text1, TextUtils.isEmpty(action.title) ? "" : action.title);

                        Icon icon = action.getIcon();
                        if (icon != null) {
                            mRemoteViews.setImageViewIcon(R.id.action_image1, icon);
                        }
                        final Pair<Intent, PendingIntent> intentPair = prepareIntents(meaaNotification, action, NotificationPopupManager.ACTION_POPUP_ACTION1);
                        final PendingIntent pendingIntent = intentPair.second;
                        mRemoteViews.setOnClickPendingIntent(R.id.action1, pendingIntent);
                        intentList.add(intentPair.first);

                        final Intent onClickIntentClose = PopupManager.getInstance().createIntent();
                        onClickIntentClose.setClass(mContext, NotificationPopupManager.PopupResultReceiver.class);
                        onClickIntentClose.setAction(NotificationPopupManager.ACTION_POPUP_CLOSE);

                        intentList.add(onClickIntentClose);

                        final PendingIntent onClickPendingIntentClose = PendingIntent.getBroadcast(mContext, REQUEST_CODE,
                                onClickIntentClose, PendingIntent.FLAG_UPDATE_CURRENT);

                        mRemoteViews.setOnClickPendingIntent(R.id.close_button, onClickPendingIntentClose);
                    } else {
                        //only 2 actions supported
                        mRemoteViews.setViewVisibility(R.id.action1, View.VISIBLE);
                        mRemoteViews.setViewVisibility(R.id.action2, View.VISIBLE);
                        mRemoteViews.setViewVisibility(R.id.close_button, View.GONE);

                        Notification.Action action1 = actions[0];
                        Notification.Action action2 = actions[1];
                        mRemoteViews.setTextViewText(R.id.action_text1, TextUtils.isEmpty(action1.title) ? "" : action1.title);
                        mRemoteViews.setTextViewText(R.id.action_text2, TextUtils.isEmpty(action2.title) ? "" : action2.title);

                        Icon icon1 = action1.getIcon();
                        if (icon1 != null) {
                            mRemoteViews.setImageViewIcon(R.id.action_image1, icon1);
                        }
                        Icon icon2 = action2.getIcon();
                        if (icon2 != null) {
                            mRemoteViews.setImageViewIcon(R.id.action_image2, icon2);
                        }

                        final Pair<Intent, PendingIntent> intentPair = prepareIntents(meaaNotification, action1, NotificationPopupManager.ACTION_POPUP_ACTION1);
                        final PendingIntent pendingIntent = intentPair.second;
                        mRemoteViews.setOnClickPendingIntent(R.id.action1, pendingIntent);
                        intentList.add(intentPair.first);

                        final Pair<Intent, PendingIntent> intentPair2 = prepareIntents(meaaNotification, action2, NotificationPopupManager.ACTION_POPUP_ACTION2);
                        final PendingIntent pendingIntent2 = intentPair2.second;
                        mRemoteViews.setOnClickPendingIntent(R.id.action2, pendingIntent2);
                        intentList.add(intentPair2.first);
                    }

                }
            }
        }
        return intentList;
    }

    private void updateIconView(MeaaNotification meaaNotification) {

        Icon iconNotification = meaaNotification.getLargeIcon();
        if (iconNotification == null) {
            Notification notification = meaaNotification.getStatusBarNotification().getNotification();
            String kye = StatusBarSupport.EXTRA_NOTIFICATION_SHOW_SMALL_ICON;
            boolean isUseSmallIcon = notification.extras.getBoolean(kye, true);
            if (isUseSmallIcon) {
                iconNotification = meaaNotification.getSmallIcon();
            }
        }

        if (iconNotification == null) {
            mRemoteViews.setViewVisibility(R.id.notification_large_icon, View.INVISIBLE);
        } else {
            mRemoteViews.setViewVisibility(R.id.notification_large_icon, View.VISIBLE);
            mRemoteViews.setImageViewIcon(R.id.notification_large_icon, iconNotification);
        }
    }

    final ExtPopupUpdateInfo updateNotificationPopupView(boolean isCarInMotion) {
        ExtPopupUpdateInfo updateInfo = new ExtPopupUpdateInfo();
        @ColorInt int colorEnabled = mContext.getResources().getColor(
                hmi.common.resources.R.color.color_popup_notification_bt_2_active_fg_text_color_1,
                mContext.getTheme());
        @ColorInt int colorDisabled = mContext.getResources().getColor(
                hmi.common.resources.R.color.color_popup_notification_bt_2_disabled_fg_text_color_1,
                mContext.getTheme());
        Bundle textColorBundle = new Bundle();
        textColorBundle.putInt(String.valueOf(R.id.action_text1), isCarInMotion ? colorDisabled : colorEnabled);
        updateInfo.setTextColor(textColorBundle);
        return updateInfo;
    }

    private Pair<Intent, PendingIntent> prepareIntents(MeaaNotification meaaNotification, Notification.Action action, String actionName) {
        final Intent actionIntent = PopupManager.getInstance().createIntent();
        actionIntent.setClass(mContext, NotificationPopupManager.PopupResultReceiver.class);
        actionIntent.setAction(actionName);
        actionIntent.putExtra(EXTRA_NOTIFICATION, meaaNotification);
        actionIntent.putExtra(EXTRA_NOTIFICATION_ACTION, action);
        final PendingIntent actionPendingIntent = PendingIntent.getBroadcast(mContext,
                REQUEST_CODE, actionIntent, PendingIntent
                        .FLAG_UPDATE_CURRENT);
        return new Pair<>(actionIntent, actionPendingIntent);
    }
}
