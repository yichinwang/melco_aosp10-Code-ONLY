/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appdrawer.utils;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.Icon;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appdrawer.AppDrawerServiceManager;
import com.mitsubishielectric.ahu.appdrawer.R;
import com.mitsubishielectric.ahu.hmi.common.platformservices.PlatformServicesManager;
import com.mitsubishielectric.ahu.hmi.common.utils.GLog;
import com.mitsubishielectric.ahu.lib.commonappdrawer.PlatformServicesManagerProvider;
import com.mitsubishielectric.ahu.lib.commonappdrawer.R1LApplication;
import com.mitsubishielectric.ahu.lib.commonappdrawer.IAppDrawerService;
import com.mitsubishielectric.ahu.lib.commonappdrawer.Utils;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceInterface;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.ISystemSettingServiceListener;
import com.mitsubishielectric.ahu.lib.systemsettingserviceinterface.SysInterfaceConstant;

import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Created by Andrii Dyptan (andrii.dyptan@globallogic.com)
 */
public final class AppDrawerNotificationManager {
    private static final String TAG = AppDrawerNotificationManager.class.getSimpleName();

    public static final String UNDO_ACTION_ADD_FAVORITE = "_undo_action_add_favorite_";
    public static final String UNDO_ACTION_REMOVE_FAVORITE = "_undo_action_remove_favorite_";
    private static final String INTENT_UNDO_ACTION = "com.mitsubishielectric.ahu.AppDrawer.UNDO_ACTION";
    public static final int UNDEFINED = -1;
    private static final int UNDO_CHANGES_REQUEST_CODE = 101001;
    private static final String CHANNEL_NAME = "AppDrawer";
    private static final String APP_PACKAGE_KEY = "app_package";
    private static final String ACTION_TYPE_KEY = "action_type";
    private static final String FAVORITE_APP_POSITION_KEY = "favorite_app_position";
    private static final String FAVOURITE_APP_ICON_IC_STAR = "ic_popup_notification_star";
    private static final int SETTINGS_STATUS_ON = 1;

    private final Context mContext;

    private IAppDrawerService mAppDrawerService;
    private AppDrawerServiceManager.OnAppDrawerServiceReadyListener mOnAppDrawerServiceReadyListener;
    private BroadcastReceiver mUndoBroadcastReceiver;
    private ScreenHelper screenHelper;
    private final SystemSettingServiceListener mSystemSettingServiceListener =
            new SystemSettingServiceListener();
    private ISystemSettingServiceInterface mSystemSettingServiceInterface;
    private AtomicBoolean mIsFavoriteShown = new AtomicBoolean(true);
    private AtomicBoolean mIsUnfavoriteShown = new AtomicBoolean(true);
    private PlatformServicesManager.ServiceStateChangedCallback mSystemSettingsCallBack;

    public AppDrawerNotificationManager(Context context) {
        mContext = context;
        screenHelper = ScreenHelper.getInstance(context);
        init(context);
    }

    private void init(Context context) {
        mOnAppDrawerServiceReadyListener = appDrawerService -> {
            mAppDrawerService = appDrawerService;
            registerUndoBroadcastReceiver(context);
        };
        AppDrawerServiceManager.getInstance().addOnAppDrawerServiceReadyListener(
                mOnAppDrawerServiceReadyListener);
        bindSystemSettingsService();
    }

    private void registerUndoBroadcastReceiver(Context context) {
        if (mUndoBroadcastReceiver == null) {
            mUndoBroadcastReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(android.content.Context context, Intent intent) {
                    if (intent.hasExtra(APP_PACKAGE_KEY)) {
                        String appPackage = intent.getStringExtra(APP_PACKAGE_KEY);
                        int favoriteAppPosition =
                                intent.getIntExtra(FAVORITE_APP_POSITION_KEY, UNDEFINED);
                        String actionType = intent.getStringExtra(ACTION_TYPE_KEY);
                        switch (actionType) {
                            case UNDO_ACTION_ADD_FAVORITE:
                                if (mAppDrawerService != null) {
                                    try {
                                        mAppDrawerService.removeApplicationFromFavourites(
                                                appPackage);
                                    } catch (RemoteException e) {
                                        GLog.d(TAG, "Remote exception in registerUndoBroadcastReceiver() "
                                                + UNDO_ACTION_ADD_FAVORITE);
                                    }
                                }
                                break;
                            case UNDO_ACTION_REMOVE_FAVORITE:
                                try {
                                    mAppDrawerService.addApplicationToFavouritesToPosition(
                                            favoriteAppPosition, appPackage);
                                } catch (RemoteException e) {
                                    GLog.d(TAG, "Remote exception in registerUndoBroadcastReceiver() " +
                                            "" + UNDO_ACTION_REMOVE_FAVORITE);
                                }
                                break;
                            default:
                                break;
                        }
                    } else {
                        GLog.d(TAG, "UndoBroadcastReceiver: information extra not found");
                    }
                }
            };
            context.registerReceiver(mUndoBroadcastReceiver, new IntentFilter(INTENT_UNDO_ACTION));
        }
    }

    public void showNotificationWithUndoAction(CharSequence title, CharSequence subTitle,
                                               String action, R1LApplication app,
                                               int position, boolean isFavourite, Drawable drawable) {
        if (isFavourite && !mIsFavoriteShown.get()) {
            return;
        }
        if (!isFavourite && !mIsUnfavoriteShown.get()) {
            return;
        }
        Intent notificationExtraIntent = new Intent(INTENT_UNDO_ACTION);
        notificationExtraIntent.putExtra(APP_PACKAGE_KEY, app.getPackageName());
        notificationExtraIntent.putExtra(ACTION_TYPE_KEY, action);
        notificationExtraIntent.putExtra(FAVORITE_APP_POSITION_KEY, position);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                mContext,
                UNDO_CHANGES_REQUEST_CODE,
                notificationExtraIntent,
                PendingIntent.FLAG_UPDATE_CURRENT);

        final String actionTitle = mContext.getApplicationContext().getResources()
                .getString(hmi.common.resources.R.string.undo_button_text);

        final Drawable notificationDrawable = prepareNotificationDrawable(app, drawable);

        Icon smallIcon = getSmallIcon(notificationDrawable);
        Icon largeIcon = getLargeIcon(notificationDrawable);

        int notificationId = new Random().nextInt(Integer.MAX_VALUE);

        NotificationCommon.getInstance().showNotificationWithAction(mContext,
                CHANNEL_NAME, smallIcon, largeIcon, title, subTitle, actionTitle, pendingIntent,
                true, isFavourite, notificationId);
    }

    public void showNotificationUnableToAddFavorites(R1LApplication app, Drawable drawable) {
        final String title = mContext.getResources()
                .getString(hmi.common.resources.R.string.app_drawer_favorite_not_added_title);

        final Drawable notificationDrawable = prepareNotificationDrawable(app, drawable);

        Icon smallIcon = getSmallIcon(notificationDrawable);
        Icon largeIcon = getLargeIcon(notificationDrawable);

        int notificationId = new Random().nextInt(Integer.MAX_VALUE);

        NotificationCommon.getInstance().showNotification(mContext,
                CHANNEL_NAME, smallIcon, largeIcon, title, true, notificationId);
    }

    private final Drawable prepareNotificationDrawable(R1LApplication app, Drawable drawable) {
        final Drawable notificationDrawable;
        final String notificationRes;
        final boolean isAppInternal = !app.getImageRes().isEmpty();
        if (!isAppInternal && screenHelper.isResolution7()) {
            notificationDrawable = drawable;
        } else {
            if (screenHelper.isResolution10_1() || screenHelper.isResolution8_4()) {
                notificationRes = FAVOURITE_APP_ICON_IC_STAR;
            } else {
                notificationRes = app.getImageNotificationRes();
            }
            notificationDrawable = notificationRes != null ?
                    Utils.findDrawableByName(mContext, notificationRes) : null;

            if (drawable != null && notificationDrawable != null) {
                notificationDrawable.setLevel(drawable.getLevel());
            }
        }
        return notificationDrawable;
    }

    public void onDestroy() {
        if (mOnAppDrawerServiceReadyListener != null) {
            AppDrawerServiceManager.getInstance().removeOnAppDrawerServiceReadyListener(
                    mOnAppDrawerServiceReadyListener);
            mOnAppDrawerServiceReadyListener = null;
        }
        if (mSystemSettingsCallBack != null) {
            PlatformServicesManager psm =
                    PlatformServicesManagerProvider.getInstance().getPlatformServicesManager();
            psm.unsubscribe(mSystemSettingsCallBack);
        }
        mSystemSettingsCallBack = null;
    }

    private Icon getSmallIcon(Drawable drawable) {
        return getIcon(drawable);
    }

    private Icon getLargeIcon(Drawable drawable) {
        return getIcon(drawable);
    }

    private Icon getIcon(Drawable drawable) {
        return drawable != null ?
                Utils.convertDrawableToIcon(mContext, drawable) :
                Icon.createWithResource(mContext, R.drawable.ic_default_app);
    }

    private void bindSystemSettingsService() {
        mSystemSettingsCallBack =
                binder -> {
                    GLog.d(TAG, "subscribeSystemSettingsService(): binder = " + binder);
                    if (binder != null) {
                        mSystemSettingServiceInterface =
                                ISystemSettingServiceInterface.Stub.asInterface(binder);
                        try {
                            mSystemSettingServiceInterface.subscribe(mSystemSettingServiceListener);
                            readSettings();
                        } catch (RemoteException e) {
                            GLog.w(TAG, "subscribeSystemSettingsService(): "
                                    + e.getLocalizedMessage());
                        }
                    } else {
                        mSystemSettingServiceInterface = null;
                    }
                };
        PlatformServicesManager psm =
                PlatformServicesManagerProvider.getInstance().getPlatformServicesManager();
        psm.subscribeSystemSettingsService(mSystemSettingsCallBack);
    }

    private void readSettings() {
        if (mSystemSettingServiceInterface == null) {
            GLog.d(TAG, "readSettings: mSystemSettingServiceInterface is null");
            return;
        }
        try {
            int status = mSystemSettingServiceInterface.getStatus(
                    SysInterfaceConstant.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS);
            mIsFavoriteShown.set(status == SETTINGS_STATUS_ON);
            GLog.d(TAG, "readSettings: NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS = " + status);

            status = mSystemSettingServiceInterface.getStatus(
                    SysInterfaceConstant.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS);
            mIsUnfavoriteShown.set(status == SETTINGS_STATUS_ON);
            GLog.d(TAG, "readSettings: NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS = " + status);
        } catch (RemoteException e) {
            GLog.d(TAG, "readSettings: " + e.getLocalizedMessage());
        }
    }

    private class SystemSettingServiceListener extends ISystemSettingServiceListener.Stub {
        @Override
        public void notifyStatus(int kind, int value) {

            switch (kind) {
                case SysInterfaceConstant.Kind.NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS:
                    GLog.d(TAG, "SystemSettingServiceListener " +
                            "NOTIFICATION_APP_DRAWER_FAVORITING_POPUPS value = [" + value + "]");
                    mIsFavoriteShown.set(value == SETTINGS_STATUS_ON);
                    break;
                case SysInterfaceConstant.Kind.NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS:
                    GLog.d(TAG, "SystemSettingServiceListener " +
                            "NOTIFICATION_APP_DRAWER_UNFAVORITING_POPUPS value = [" + value + "]");
                    mIsUnfavoriteShown.set(value == SETTINGS_STATUS_ON);
                    break;
                default:
            }
        }
    }
}
