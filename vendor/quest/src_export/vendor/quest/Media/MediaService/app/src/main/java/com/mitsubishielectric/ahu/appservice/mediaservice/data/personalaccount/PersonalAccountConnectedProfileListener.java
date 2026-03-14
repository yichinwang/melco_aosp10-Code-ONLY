/**
 * @file        PersonalAccountConnectedProfileListener.java
 * @brief       PersonalAccountConnectedProfileListener is used to receive PA Cloud related notifications.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION ALL RIGHTS RESERVED
 * @author      Resmi T M
 */

package com.mitsubishielectric.ahu.appservice.mediaservice.data.personalaccount;

import com.mitsubishielectric.ahu.lib.personalaccountservicecallback.IPersonalAccountConnectedProfileListener;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;


/**
 * @brief This interface used to notify Personal account cloud data change events to PersonaAccountCloudDataManager.
 */

public class PersonalAccountConnectedProfileListener  extends IPersonalAccountConnectedProfileListener.Stub {

    /**
     * Member variable to send data from personal account change events to MediaServiceManager.
     */
    private IPersonalAccountConnectedProfileListener mListener;

    /**
     * @brief Default constructor
     */
    public PersonalAccountConnectedProfileListener() {
        //Empty constructor
    }


    /**
     * @brief Method to register PA callback listener
     * @param listener : PA listener
     */
    public void register(IPersonalAccountConnectedProfileListener listener) {
        TraceLog.entryLog();
        mListener = listener;
        TraceLog.exitLog();
    }

    /**
     * @brief Method which will be invoked when there is profile property is changed from cloud
     * @param profilePropertyData : Profile property data
     */
    public void notifyProfilePropertyChangeFromCloud(String profilePropertyData) {
        TraceLog.entryLog();
        if (mListener != null) {
            mListener.notifyProfilePropertyChangeFromCloud(profilePropertyData);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief Method which will be invoked when profile property changes
     * @param type : Type value for cloud data update notification
     */
    public void notifyProfilePropertyChanges(int type) {
        TraceLog.entryLog();
        if (mListener != null) {
            mListener.notifyProfilePropertyChanges(type);
        }
        TraceLog.exitLog();
    }

    /**
     * @brief This interface used to notify Personal account cloud related events
     */
    public interface IPersonalAccountConnectedProfileListener {


        /**
         * @brief This method is used to Notify cloud profile data
         * @param profilePropertyData : cloud profile data
         */
        void notifyProfilePropertyChangeFromCloud(String profilePropertyData);

        /**
         * @brief This method is used to fetch latest data from database
         * @param type : type = CLOUD_ACCOUNT_DATA_LOADED(21)
         */
        void notifyProfilePropertyChanges(int type);
    }

}

