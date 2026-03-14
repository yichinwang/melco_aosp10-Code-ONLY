/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.launcher.presentation.view.common.notification;

import android.content.Context;

import com.mitsubishielectric.ahu.launcher.presentation.LauncherApp;

/**
 * Created by Volodymyr Maifet <volodymyr.maifet@globallogic.com> on 03.09.20.
 */
public final class NotificationsManager {
    public static final String ACTION_REORDER_PAGES = "com.mitsubishielectric.ahu.launcher" +
            ".REORDER_PAGES_ACTION";
    public static final String ACTION_UNDO_REMOVE_PAGE = "com.mitsubishielectric.ahu.launcher" +
            ".UNDO_REMOVE_PAGE_ACTION";

    private final AddPageCommon mAddPageCommon;
    private final RemovePageCommon mRemovePageCommon;
    private final ShortcutsSavedCommon mShortcutsSavedCommon;
    private final PageOrderCommon mPageOrderCommon;
    private final NoPhoneCommon mNoPhoneCommon;


    /**
     * Is used to get instance of NotificationsManager
     *
     * @return singleton instance of NotificationsManager
     */
    public static NotificationsManager getInstance() {
        return InstanceHolder.sInstance;
    }

    /**
     * Show notification popup when new page is added
     */
    public void showPageAddedNotification() {
        mAddPageCommon.showPageAddedNotification();
    }

    /**
     * Show notification popup when max page count was reached
     */
    public void showMaxPageCountWasReachedNotification() {
        mAddPageCommon.showMaxPageCountWasReachedNotification();
    }

    /**
     * Show notification popup when page is removed
     */
    public void showPageRemovedNotification() {
        mRemovePageCommon.showPageRemovedNotification();
    }

    /**
     * Show notification popup when shortcuts saved
     */
    public void showShortcutsSavedSuccessfullyNotification() {
        mShortcutsSavedCommon.showShortcutsSavedSuccessfullyNotification();
    }

    /**
     * Show notification popup when page order was saved
     */
    public void showPageOrderSavedSuccessfullyNotification() {
        mPageOrderCommon.showPageOrderSavedSuccessfullyNotification();
    }

    /**
     * Show notification popup when no phone is connected
     */
    public void showNoPhonePopup() {
        mNoPhoneCommon.showNoPhonePopup();
    }

    private NotificationsManager() {
        Context context = LauncherApp.getContext();
        mAddPageCommon = new AddPageCommon(context);
        mRemovePageCommon = new RemovePageCommon(context);
        mShortcutsSavedCommon = new ShortcutsSavedCommon(context);
        mPageOrderCommon = new PageOrderCommon(context);
        mNoPhoneCommon = new NoPhoneCommon(context);
    }

    private static class InstanceHolder {
        static final NotificationsManager sInstance = new NotificationsManager();
    }
}
