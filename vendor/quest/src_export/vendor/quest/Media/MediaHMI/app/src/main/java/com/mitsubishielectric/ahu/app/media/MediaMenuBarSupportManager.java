/**
 * @file        MediaMenuBarSupportManager.java
 * @brief       Class for handling MenuBar Support
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Pooja Hari
 */

package com.mitsubishielectric.ahu.app.media;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.app.media.common.utilities.MediaHmiLogIds;
import com.mitsubishielectric.ahu.hmi.support.systemui.MenuBarSupport;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief class for handling Menu Bar.
 */
public class MediaMenuBarSupportManager {

    /**
     * String to store the trace tag string.
     */
    private static final String TAG = MediaConstants.TAG;

    /**
     * Member variable for keeping the instance of MediaMenuBarSupportManager.
     */
    private static MediaMenuBarSupportManager sInstance;

    /**
     * Instance of LogUtility.
     */
    private LogUtility mLogUtility;

    /**
     * Instance of MenuBarSupport.
     */
    private MenuBarSupport mMenuBarSupport;

    /**
     * Constant to store last caret icon state.
     */
    private int mLastCaretIconState = MediaConstants.DEFAULT_INT_VALUE_INVALID;

    /**
     * @brief Constructor performs initialisation.
     * @param context : Instance of context.
     */
    private MediaMenuBarSupportManager(Context context) {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        MenuBarSupport.init(context);
        MenuBarSupport.getInstance(new MenuBarSupport.OnInitializedListener() {
            @Override
            public void onReady(MenuBarSupport menuBarSupport) {
                TraceLog.entryLog();
                mMenuBarSupport = menuBarSupport;
                TraceLog.log(Log.INFO, TAG, "MenuBarSupport : " + mMenuBarSupport);
                TraceLog.exitLog();
            }
        });
        TraceLog.exitLog();
    }

    /**
     * @brief Method to get static instance of MediaPopupManager.
     * @param context : Application context.
     * @return sInstance : MediaMenuBarSupportManager singleton object.
     */
    public static synchronized MediaMenuBarSupportManager getInstance(Context context) {
        if (context != null && sInstance == null) {
            sInstance = new MediaMenuBarSupportManager(context);
        }
        return sInstance;
    }

    /**
     * @brief This method set caret icon on media.
     * @param state : Caret icon state.
     */
    public void setCaretIconState(int state) {
        TraceLog.entryLog();
        if (mMenuBarSupport != null && state != mLastCaretIconState) {
            mMenuBarSupport.setCaretState(MenuBarSupport.ITEM_MEDIA, state);
            TraceLog.log(Log.INFO, TAG, "setCaretIconState : " + state);
            mLogUtility.info(MediaHmiLogIds.MEDIA_HMI_MENU_BAR_SET_CARET_ICON, state);
            mLastCaretIconState = state;
        }
        TraceLog.exitLog();
    }
}
