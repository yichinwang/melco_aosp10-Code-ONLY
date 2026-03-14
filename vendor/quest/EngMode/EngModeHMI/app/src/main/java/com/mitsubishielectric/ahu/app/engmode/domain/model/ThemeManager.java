/**
 * @file       ThemeManager.java
 * @brief      ThemeManager provides all functionality related to themes Setting
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Oleksandr Stetsko
 */

package com.mitsubishielectric.ahu.app.engmode.domain.model;

import android.content.Context;

import com.mitsubishielectric.ahu.app.engmode.common.constants.EngModeLogIds;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.mitsubishielectric.ahu.thememanager.MeaaTheme;
import com.mitsubishielectric.ahu.thememanager.MeaaThemeManagerService;
import com.mitsubishielectric.ahu.thememanager.ThemeManagerServiceConnector;

import java.util.ArrayList;
import java.util.List;

/**
 *  ThemeManager provides all functionality related to themes Setting.
 */
public final class ThemeManager {


    private static ThemeManager sThemeManger;


    /**
     * Member variable to hold the context.
     */
    private Context mContext;

    /**
     * Member variable to hold the Current Theme instance.
     */
    private MeaaTheme mActiveTheme;

    /**
     * Member variable to hold MeaaThemeManagerService instance
     */
    private MeaaThemeManagerService mMeaaThemeManagerService = null;


    /**
     * instance of Cyclic Log
     */
    private LogUtility mLogerInstance;

    /**
     * instance of Theme List
     */
    private List<MeaaTheme> mThemeList = new ArrayList<>();


    private final ThemeManagerServiceConnector.Connection mConnector = new ThemeManagerServiceConnector.Connection() {

        @Override
        public void onServiceConnected(MeaaThemeManagerService meaaThemeManagerService) {
            mMeaaThemeManagerService = meaaThemeManagerService;
        }


        @Override
        public void onServiceDisconnected() {
            mMeaaThemeManagerService = null;

        }
    };

    private ThemeManager(Context context) {
        if (context != null) {
            mContext = context;
        }
        if (mMeaaThemeManagerService == null) {
            ThemeManagerServiceConnector.getInstance(mContext).connect(mConnector);
        }
        mLogerInstance = LogUtility.getLogUtilityInstance(LogUtility.ENG_MODE_HMI_FUNCTION_ID);
    }


    /**
     * @brief Method to get static instance of ThemeManager.
     * @return ThemeManager : Instance of ThemeManager.
     */
    public static ThemeManager getInstance(Context context) {
        if (sThemeManger == null) {
            sThemeManger = new ThemeManager(context);
        }
        return sThemeManger;
    }

    /**
     * @brief Method to get all installed themes.
     * @return  List MeaaTheme  : List of themes.
     */
    public List<MeaaTheme> getAllInstallThemes() {
        if (mMeaaThemeManagerService != null) {
            mThemeList = mMeaaThemeManagerService.getAllThemesInTheSystem();
            mLogerInstance.debug(EngModeLogIds.ENG_MODE_THEME_MANAGER_THEME_COUNT, mThemeList.size());
        } else {
            mLogerInstance.debug(EngModeLogIds.ENG_MODE_THEME_MANAGER_SERVICE_NULL);
        }


        return new ArrayList<>(mThemeList);

    }

    /**
     * @brief Method to install selected theme.
     * @param propertyValue : int propertyValue.
     */
    public void installTheme(int propertyValue) {
        TraceLog.entryLog();
        MeaaTheme meaaTheme = mThemeList.get(propertyValue);
        mLogerInstance.debug(EngModeLogIds.ENG_MODE_THEME_MANAGER_INSTALL_THEME_NAME, meaaTheme.getName());
        if (!meaaTheme.equals(mActiveTheme)) {
            mMeaaThemeManagerService.enableTheme(meaaTheme);
        } else {
            mLogerInstance.debug(EngModeLogIds.ENG_MODE_THEME_MANAGER_ALREADY_INSTALLED);

        }
        TraceLog.exitLog();
    }


    /**
     * @brief Method to get all installed themes.
     * @return  MeaaTheme : ActiveTheme.
     */
    public MeaaTheme getActiveTheme() {
        if (mMeaaThemeManagerService != null) {
            mActiveTheme = mMeaaThemeManagerService.getActiveTheme();
        }
        return mActiveTheme;
    }

}
