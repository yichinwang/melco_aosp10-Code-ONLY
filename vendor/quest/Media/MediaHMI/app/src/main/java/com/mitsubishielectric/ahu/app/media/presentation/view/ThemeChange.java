/**
 * @file        ThemeChange.java
 * @brief       ThemeChange is a singleton class for theme change of media fragments
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Sarath
 */

package com.mitsubishielectric.ahu.app.media.presentation.view;

import static com.mitsubishielectric.ahu.app.media.domain.hmidata.media.IMediaServiceRequests.TAG;

import android.os.Handler;

import com.mitsubishielectric.ahu.app.media.common.utilities.MediaConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 * @brief This class for implementation of ThemeChange.
 */
public class ThemeChange implements IThemeRootUpdater {

    /**
     * Instance of ThemeChange.
     */
    private static ThemeChange sInstance;

    /**
     * LogUtility Instance.
     */
    private LogUtility mLogUtility;

    /**
     * list of interfaces to change theme in child dynamically.
     */
    private ArrayList<IRootUpdater> mIRootUpdaters = new ArrayList<>();

    /**
     * @brief Constructor of MediaLiveModelImpl.
     */
    private ThemeChange() {
        TraceLog.entryLog();
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.MEDIA_HMI_FUNCTION_ID);
        TraceLog.exitLog();
    }

    /**
     * @brief Get instance of ThemeChange class.
     * @return sInstance: Instance of ThemeChange.
     */
    public static synchronized ThemeChange getInstance() {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new ThemeChange();
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief Method to update resources of all child views and fragments.
     */
    public void onThemeChanged(Handler handler) {
        TraceLog.entryLog();
        TraceLog.log(TAG, "onThemeChanged() called");
        if (!mIRootUpdaters.isEmpty()) {
            for (int i = MediaConstants.INDEX_ZERO; i < mIRootUpdaters.size(); i++) {
                IRootUpdater iRootUpdater = mIRootUpdaters.get(i);
                if (iRootUpdater != null) {
                    handler.post(iRootUpdater::onRootViewUpdate);
                }
            }
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method to register theme change listener programmatically.
     * @param rootUpdater : interface to update theme in implemented child fragment.
     */
    @Override
    public void setRootUpdater(IRootUpdater rootUpdater) {
        TraceLog.entryLog();
        mIRootUpdaters.add(rootUpdater);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to remove theme change listener programmatically.
     * @param rootUpdater : interface to update theme in implemented child fragment.
     */
    @Override
    public void removeRootUpdater(IRootUpdater rootUpdater) {
        TraceLog.entryLog();
        mIRootUpdaters.remove(rootUpdater);
        TraceLog.exitLog();
    }

    /**
     * @brief Method to clear all root updater list.
     */
    public void clearRootUpdater() {
        TraceLog.entryLog();
        mIRootUpdaters.clear();
        TraceLog.exitLog();
    }
}
