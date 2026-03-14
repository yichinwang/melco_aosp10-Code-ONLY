
/**
 * @file        PersonalAccountScreenManager.java
 * @brief       This file contains implementation of PersonalAccountScreenManager
 *              Which is used to get the foreground activity.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Anila.
 */

package com.mitsubishielectric.ahu.appservice.personalaccountservice.data.personalaccount;

import android.app.ActivityManager;
import android.app.IActivityManager;
import android.app.TaskStackListener;
import android.content.Context;
import android.content.Intent;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountLogUtilityConstants;
import com.mitsubishielectric.ahu.appservice.personalaccountservice.data.common.PersonalAccountServiceConstants;
import com.mitsubishielectric.ahu.lib.personalaccountserviceinterface.PersonalAccountConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;

import java.util.List;

/**
 * This class is used to get the foreground activity.
 */
public class PersonalAccountScreenManager {

    /**
     * Instance of PersonalAccountScreenManager
     */
    private static PersonalAccountScreenManager sScreenManager;

    /**
     * Context of application
     */
    private Context mContext;

    /**
     * Instance of ActivityManager
     */
    private ActivityManager mActivityManager;

    /**
     * Instance of LogUtility
     */
    private LogUtility mLogUtility = LogUtility
            .getLogUtilityInstance(LogUtility.PA_SRV_FUNCTION_ID);

    /**
     * Instance of IActivityManager
     */
    private IActivityManager mIActivityManager;

    /**
     * Variable to store top activity
     */
    private String mTopActivity = null;

    /**
     * The TaskStackListener object definition.
     */
    private TaskStackListener mTaskStackListener = new TaskStackListener() {
        @Override
        public void onTaskStackChanged() throws RemoteException {
            List<ActivityManager.StackInfo> allStackInfo = mIActivityManager.getAllStackInfos();
            if (allStackInfo != null) {
                if (allStackInfo.get(0).topActivity != null) {
                    String packageName = allStackInfo.get(0).topActivity.getPackageName();
                    mLogUtility.info(PersonalAccountLogUtilityConstants
                            .PA_SCREEN_MNGR_TASKS_STACK_LISTNER_TOP_ACTVTY_NME, packageName);
                    updateForegroundActivity(packageName);
                }
            }
        }
    };

    /**
     * @brief Method to get instance of PersonalAccountScreenManager
     * @return sScreenManager : Instance of PersonalAccountScreenManager
     */
    public static PersonalAccountScreenManager getInstance() {
        if (sScreenManager == null) {
            sScreenManager = new PersonalAccountScreenManager();
        }
        return sScreenManager;
    }


    /**
     * @brief Initialization of screen manager
     * @param context : context
     */
    public void init(Context context) {
        mContext = context;
        mActivityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        mIActivityManager = ActivityManager.getService();
        // Register mTaskStackListener to IActivityManager.
        try {
            mIActivityManager.registerTaskStackListener(mTaskStackListener);
        } catch (RemoteException exception) {
            mLogUtility.warn(PersonalAccountLogUtilityConstants.PA_SCREEN_MANAGER_INIT_REMOTE_EXCEPTION);
        }
    }

    /**
     * @brief Method to get the package name by process Id
     * @param topActivity : top activity
     */
    private void updateForegroundActivity(String topActivity) {
        mTopActivity = topActivity;
        mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SCREEN_MNGR_UPDATFOREGROUND_TOP_ACTVTY, topActivity);
        if (topActivity.equalsIgnoreCase(PersonalAccountServiceConstants.PROJECTION_ACTIVITY_NAME)) {
            Intent intent = new Intent();
            intent.setAction(PersonalAccountServiceConstants.ACTION_CLEAR_POPUP);
            PersonalAccountManager.getAccountManagerInstance().sendBroadcastIntent(mContext, intent);
            PersonalAccountManager.getAccountManagerInstance().notifyProfilePropertyChange(
                    PersonalAccountConstants.Property.ACTION_CLEAR_POPUP,
                    PersonalAccountServiceConstants.INVALID_VALUE, PersonalAccountConstants.DEFAULT_ACCOUNT);
        } else {
            if (!topActivity.equalsIgnoreCase(PersonalAccountServiceConstants.PA_ACTIVITY_NAME)
                    && !topActivity.equalsIgnoreCase(PersonalAccountServiceConstants.KEYBOARD_SETTINGS_ACTIVITY_NAME)
                    && !topActivity.equalsIgnoreCase(PersonalAccountServiceConstants
                    .KEYBOARD_SETTINGS_ACTIVITY_NAME_LATIN)) {
                mLogUtility.info(PersonalAccountLogUtilityConstants.PA_SCREEN_MNGR_UPDATFOREGROUND_TOP_ACTVTY_NOT_PA);
                PersonalAccountManager.getAccountManagerInstance().notifyProfilePropertyChange(
                        PersonalAccountConstants.Property.CANCEL_PROFILE_SETUP,
                        PersonalAccountConstants.DEFAULT_ACCOUNT, PersonalAccountServiceConstants.INVALID_VALUE);
            }
        }
    }


    /**
     * @brief Method to get top activity
     * @return String : Top activity name
     */
    public String getTopActivity() {
        return mTopActivity;
    }

}