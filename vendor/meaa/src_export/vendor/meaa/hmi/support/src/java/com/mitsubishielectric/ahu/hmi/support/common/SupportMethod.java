/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.hmi.support.common;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.drawable.Icon;
import android.widget.RemoteViews;

import com.mitsubishielectric.ahu.hmi.support.systemui.StatusBarSupport;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.hmi.support.apps.ApplicationSupport;
import com.mitsubishielectric.ahu.hmi.support.homeapp.HomeSupport;

import java.util.ArrayList;

/**
 * Created by Vladyslav Naminas (vladyslav.naminas@globallogic.com)
 *
 * Public support methods' identifiers
 */
public enum SupportMethod {
    // StatusBarSupport
    /**
     * Id of {@link StatusBarSupport#setStatusBarStyle(int)}
     */
    STATUS_BAR_SET_STATUS_BAR_STYLE,
    /**
     * Id of {@link StatusBarSupport#setShortcutIcon(int, String, int, boolean)}
     */
    STATUS_BAR_SET_SHORTCUT_ICON,
    /**
     * Id of {@link StatusBarSupport#setShortcutFavoritesIcon(int, String, int, boolean)}
     */
    STATUS_BAR_SET_SHORTCUT_FAVORITES_ICON,
    /**
     * Id of {@link StatusBarSupport#setShortcutIcon(int, String, int, int, boolean)}
     */
    STATUS_BAR_SET_SHORTCUT_ICON_BOTH_ICONS,
    /**
     * Id of {@link StatusBarSupport#setShortcutIcon(int, Bitmap, boolean)}
     */
    STATUS_BAR_SET_SHORTCUT_ICON_BITMAP,
    /**
     * Id of {@link StatusBarSupport#setShortcutIcon(int, Bitmap, Bitmap, boolean)}
     */
    STATUS_BAR_SET_SHORTCUT_ICON_BOTH_ICONS_BITMAP,
    /**
     * Id of {@link StatusBarSupport#setShortcutFavoritesIcon(int, Bitmap, boolean)}
     */
    STATUS_BAR_SET_SHORTCUT_FAVORITES_ICON_BITMAP,
    /**
     * Id of {@link StatusBarSupport#setShortcutIconAvailability(int, boolean)}
     */
    STATUS_BAR_SET_SHORTCUT_ICON_AVAILABILITY,
    /**
     * Id of {@link StatusBarSupport#addStatusBarView(String, String, RemoteViews)}
     */
    STATUS_BAR_ADD_STATUS_BAR_VIEW,
    /**
     * Id of {@link StatusBarSupport#removeStatusBarView(String, String)}
     */
    STATUS_BAR_REMOVE_STATUS_BAR_VIEW,
    /**
     * Id of {@link StatusBarSupport#addStatusBarInfoView(RemoteViews, int, int)}
     */
    STATUS_BAR_ADD_STATUS_BAR_INFO_VIEW,
    /**
     * Id of {@link StatusBarSupport#addStatusBarInfoView(RemoteViews, int)}
     */
    STATUS_BAR_ADD_STATUS_BAR_INFO_VIEW2,
    /**
     * Id of {@link StatusBarSupport#addStatusBarInfoView(RemoteViews)}
     */
    STATUS_BAR_ADD_STATUS_BAR_INFO_VIEW3,
    /**
     * Id of {@link StatusBarSupport#removeStatusBarInfoView(int)}
     */
    STATUS_BAR_REMOVE_STATUS_BAR_INFO_VIEW_BY_ID,
    /**
     * Id of {@link StatusBarSupport#removeStatusBarInfoView(RemoteViews)}
     */
    STATUS_BAR_REMOVE_STATUS_BAR_INFO_VIEW,
    /**
     * Id of {@link StatusBarSupport#enableProjectionMode(boolean)}
     */
    STATUS_BAR_ENABLE_PROJECTION_MODE,
    /**
     * Id of {@link StatusBarSupport#enableCarPlayMode(boolean)}
     */
    STATUS_BAR_ENABLE_CAR_PLAY_MODE,
    /**
     * Id of {@link StatusBarSupport#enableAndroidAutoMode(boolean)}
     */
    STATUS_BAR_ENABLE_ANDROID_AUTO_MODE,
    /**
     * Id of {@link StatusBarSupport#enableCarLifeMode(boolean)}
     */
    STATUS_BAR_ENABLE_CAR_LIFE_MODE,
    /**
     * Id of {@link StatusBarSupport#updateOutsideTemperature(String)}
     */
    STATUS_BAR_UPDATE_OUTSIDE_TEMPERATURE,
    /**
     * Id of {@link StatusBarSupport#showStatusBarTimeView()}
     */
    STATUS_BAR_SHOW_STATUS_BAR_TIME_VIEW,
    /**
     * Id of {@link StatusBarSupport#hideStatusBarTimeView()}
     */
    STATUS_BAR_HIDE_STATUS_BAR_TIME_VIEW,
    /**
     * Id of {@link StatusBarSupport#setStatusBarStyle(int)}
     */
    STATUS_BAR_USE_CUSTOM_STATUS_BAR_TIME_VIEW,

    // MenuBarSupport
    /**
     * Id of {@link MenuBarSupport#updateItemIcon(String, String, String)}
     */
    MENU_BAR_UPDATE_ITEM_ICON,
    /**
     * Id of {@link MenuBarSupport#updateItemIcon(String, String, String, String)}
     */
    MENU_BAR_UPDATE_ITEM_ICON2,
    /**
     * Id of {@link MenuBarSupport#updateItemIcon(String, String, String, String, String)}
     */
    MENU_BAR_UPDATE_ITEM_ICON3,
    /**
     * Id of {@link MenuBarSupport#updateItemIcon(String, String, String, String, String, String)}
     */
    MENU_BAR_UPDATE_ITEM_ICON4,
    /**
     * Id of {@link MenuBarSupport#updateItemIcon(String, Icon)}
     */
    MENU_BAR_UPDATE_ITEM_ICON5,
    /**
     * Id of {@link MenuBarSupport#updateItemIcon(String, Icon, String)}
     */
    MENU_BAR_UPDATE_ITEM_ICON6,
    /**
     * Id of {@link MenuBarSupport#updateItemIcon(String, Icon, String, String)}
     */
    MENU_BAR_UPDATE_ITEM_ICON7,
    /**
     * Id of {@link MenuBarSupport#updateItemView(String, RemoteViews)}
     */
    MENU_BAR_UPDATE_ITEM_VIEW,
    /**
     * Id of {@link MenuBarSupport#getItemPosition(String)}
     */
    MENU_BAR_GET_ITEM_POSITION,
    /**
     * Id of {@link MenuBarSupport#setCaretState(String, int)}
     */
    MENU_BAR_SET_CARET_STATE,
    /**
     * Id of {@link MenuBarSupport#disableMenuBarItems()}
     */
    MENU_BAR_DISABLE_MENU_BAR_ITEMS,
    /**
     * Id of {@link MenuBarSupport#disableMenuBarItemsWithExceptionOf(String...)} 
     */
    MENU_BAR_DISABLE_MENU_BAR_ITEMS_WITH_EXCEPTION_OF,
    /**
     * Id of {@link MenuBarSupport#enableMenuBarItems()}
     */
    MENU_BAR_ENABLE_MENU_BAR_ITEMS,
    /**
     * Id of {@link MenuBarSupport#disableMenuBarItemsTitles()}
     */
    MENU_BAR_DISABLE_MENU_BAR_ITEMS_TITLES,
    /**
     * Id of {@link MenuBarSupport#enableMenuBarItems()}
     */
    MENU_BAR_ENABLE_MENU_BAR_ITEMS_TITLES,
    /**
     * Id of {@link MenuBarSupport#highlightMenuBarItem(String)}
     */
    MENU_BAR_HIGHLIGHT_MENU_BAR_ITEM,
    /**
     * Id of {@link MenuBarSupport#removeMenuBarItemHighlighting(String)}
     */
    MENU_BAR_REMOVE_MENU_BAR_ITEM_HIGHLIGHTING,

    // ApplicationSupport
    /**
     * Id of {@link ApplicationSupport#setApplicationEnabledByTBMWithCode(int)}
     */
    APPLICATION_SET_APPLICATION_ENABLED_BY_TBM_WITH_CODE,
    /**
     * Id of {@link ApplicationSupport#setApplicationAvailable(String, boolean)}
     */
    APPLICATION_SET_APPLICATION_AVAILABLE,
    /**
     * Id of {@link ApplicationSupport#setApplicationEnabled(String, boolean)}
     */
    APPLICATION_SET_APPLICATION_ENABLED,
    /**
     * Id of {@link ApplicationSupport#setProjectionShortcutEnabled(String, boolean)}
     */
    APPLICATION_SET_PROJECTION_SHORTCUT_ENABLED,
    /**
     * Id of {@link ApplicationSupport#updateApplicationIconByPackageName(String, Bitmap)}
     */
    APPLICATION_UPDATE_APPLICATION_ICON_BY_PACKAGE_NAME_BITMAP,
    /**
     * Id of {@link ApplicationSupport#updateApplicationIconByPackageName(String, int)}
     */
    APPLICATION_UPDATE_APPLICATION_ICON_BY_PACKAGE_NAME,
    /**
     * Id of {@link ApplicationSupport#updateApplicationIconByFeatureId(int, Bitmap)}
     */
    APPLICATION_UPDATE_APPLICATION_ICON_BY_FEATURE_ID_BITMAP,
    /**
     * Id of {@link ApplicationSupport#updateApplicationIconByFeatureId(int, int)}
     */
    APPLICATION_UPDATE_APPLICATION_ICON_BY_FEATURE_ID,
    /**
     * Id of {@link ApplicationSupport#setApplicationFavoriteStatus(String, boolean)}
     */
    APPLICATION_SET_APPLICATION_FAVORITE_STATUS,
    /**
     * Id of {@link ApplicationSupport#getApplicationFavoriteStatus(String)}
     */
    APPLICATION_GET_APPLICATION_FAVORITE_STATUS,

    // HomeSupport
    /**
     * Id of {@link HomeSupport#setLastModeSkippedPackage(String)}
     */
    HOME_SET_LAST_MODE_SKIPPED_PACKAGE,
    /**
     * Id of {@link HomeSupport#getShortcutData(Intent)}
     */
    HOME_GET_SHORTCUT_DATA,
    /**
     * Id of {@link HomeSupport#getShortcutStringId(Intent)}
     */
    HOME_GET_SHORTCUT_STRING_ID,
    /**
     * Id of {@link HomeSupport#removeShortcutsBulk(ArrayList)}
     */
    HOME_REMOVE_SHORTCUT_BULK,
    /**
     * Id of {@link HomeSupport#removeShortcut(String)}
     */
    HOME_REMOVE_SHORTCUT,
    /**
     * Id of {@link HomeSupport#updateShortcut(String, String, String, String, Icon)}
     */
    HOME_UPDATE_SHORTCUT,
    /**
     * Id of {@link HomeSupport#toggleShortcutAvailability(String, boolean)}
     */
    HOME_TOGGLE_SHORTCUT_AVAILABILITY,
    /**
     * Id of {@link HomeSupport#subscribeOnShortcutRemoved(HomeSupport.OnShortcutRemovedListenter)}
     */
    HOME_SUBSCRIBE_ON_SHORTCUT_REMOVED,
    /**
     * Id of {@link HomeSupport#subscribeOnVisibleWidgetsChanged(HomeSupport.OnVisibleWidgetsChangedListener)}
     */
    HOME_SUBSCRIBE_ON_VISIBLE_WIDGETS_CHANGED,
    /**
     * Id of {@link HomeSupport#unsubscribeOnVisibleWidgetsChanged(HomeSupport.OnVisibleWidgetsChangedListener)}
     */
    HOME_UNSUBSCRIBE_ON_VISIBLE_WIDGETS_CHANGED
}
