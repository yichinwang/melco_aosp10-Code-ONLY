/**
 * @file      PersonalAccountPresenter.java
 * @brief     Presenter class which process and passes personal account details
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Vijay Anand R
 */

package com.mitsubishielectric.ahu.app.phone.presentation.presenter;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiConstants;
import com.mitsubishielectric.ahu.app.phone.common.PhoneHmiLogIds;
import com.mitsubishielectric.ahu.app.phone.domain.model.IPersonalAccountModel;
import com.mitsubishielectric.ahu.app.phone.domain.model.PersonalAccountModel;
import com.mitsubishielectric.ahu.lib.phoneserviceinterface.FavoriteContactData;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import java.util.ArrayList;

/**
 *  @brief Presenter class which passes personal account details.
 */
public class PersonalAccountPresenter implements IPersonalAccountPresenter {

    /**
     * Static instance of PersonalAccountPresenter.
     */
    private static IPersonalAccountPresenter sInstance = null;

    /**
     * instance of Cyclic Log
     */
    private static LogUtility sLogUtility = LogUtility.getLogUtilityInstance(LogUtility.PONE_HMI_FUNCTION_ID);

    /**
     * Model instance of IPersonalAccountModel
     */
    private final IPersonalAccountModel mPersonalAccountModel;

    /**
     * Instance of Context class.
     */
    private final Context mContext;

    /**
     * @brief Constructor used to set personal account presenter object.
     */
    private PersonalAccountPresenter(Context context) {
        TraceLog.entryLog();
        mContext = context;
        mPersonalAccountModel = PersonalAccountModel.getInstance(mContext);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used for singleton class creation.
     * @return IPersonalAccountPresenter : Instance of personal account presenter
     */
    public static synchronized IPersonalAccountPresenter getInstance(Context context) {
        TraceLog.entryLog();
        if (sInstance == null) {
            sInstance = new PersonalAccountPresenter(context);
        } else {
            TraceLog.log(Log.INFO, PhoneHmiConstants.TAG, "Instance already exist");
            sLogUtility.info(PhoneHmiLogIds.PERSONAL_ACCOUNT_PRESENTER_GET_INSTANCE_INSTANCE_EXIST,
                    "Instance already exist");
        }
        TraceLog.exitLog();
        return sInstance;
    }

    /**
     * @brief This method is used to get stored phone data from personal account DB.
     */
    @Override
    public void getPersonalAccountPhoneData() {
        TraceLog.entryLog();
        mPersonalAccountModel.getPersonalAccountPhoneData();
        mPersonalAccountModel.syncPersonalAccountShortcutData();
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used update shortcut data to profile.
     * @param shortcutId : represents corresponding shortcut id.
     * @param isAdd : represents need to add/remove data from profile
     * @param favoriteContactData : represents the shortcut data
     */
    @Override
    public void updateShortcut(int shortcutId, boolean isAdd, FavoriteContactData favoriteContactData) {
        TraceLog.entryLog();
        mPersonalAccountModel.updateShortcut(shortcutId, isAdd, favoriteContactData);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used update widget size to profile.
     * @param shortcutId : represents corresponding shortcut id.
     * @param isAdd : represents need to add/remove data from profile
     * @param size : represents the widget size
     */
    @Override
    public void updateWidgetSize(int shortcutId, boolean isAdd, String size) {
        TraceLog.entryLog();
        mPersonalAccountModel.updateWidgetSize(shortcutId, isAdd, size);
        TraceLog.exitLog();
    }

    /**
     * @brief This method is used get widget size from profile.
     * @param shortcutId : represents corresponding shortcut id.
     * @return String  : represents the widget size
     */
    @Override
    public String readWidgetSizeFromProfile(int shortcutId) {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPersonalAccountModel.readWidgetSizeFromProfile(shortcutId);
    }

    /**
     * @brief This method is used to get shortcut data corresponds current profile.
     * @return  ArrayList : List of shortcut datas
     */
    @Override
    public ArrayList<FavoriteContactData> getPersonalAccountShortcutData() {
        TraceLog.entryLog();
        TraceLog.exitLog();
        return mPersonalAccountModel.getPersonalAccountShortcutData();
    }


    /**
     * @brief Method used to set the last viewed tab id.
     * @param lastViewedTabId : Last viewed tab id.
     */
    @Override
    public void setLastViewedTab(int lastViewedTabId) {
        TraceLog.entryLog();
        mPersonalAccountModel.setLastViewedTab(lastViewedTabId);
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to set the last viewed screen id.
     * @param lastViewedScreenId : Last viewed screen id.
     */
    @Override
    public void setLastViewedScreen(int lastViewedScreenId) {
        TraceLog.entryLog();
        // Need to implement
        TraceLog.exitLog();
    }

    /**
     * @brief Method used to get the last viewed tab id.
     * @return int : return last viewed tab id.
     */
    @Override
    public int getLastViewedTab() {
        TraceLog.entryLog();
        int lastViewedTab = mPersonalAccountModel.getLastViewedTab();
        TraceLog.exitLog();
        return lastViewedTab;
    }

    /**
     * @brief Method used to get the last viewed screen id.
     * @return int : return last viewed screen id.
     */
    @Override
    public int getLastViewedScreen() {
        TraceLog.entryLog();
        // Need to implement
        TraceLog.exitLog();
        return 0;
    }
}
