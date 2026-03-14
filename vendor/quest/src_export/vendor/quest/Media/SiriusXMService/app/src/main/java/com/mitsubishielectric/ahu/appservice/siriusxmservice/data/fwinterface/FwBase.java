/*
 * @file      FwBase.java
 * @brief     This class is used to frame work base class which holds service manager.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import android.util.Log;

import com.mitsubishielectric.ahu.lib.siriusxmserviceinterface.SiriusxmConstants;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

import com.siriusxm.emma.generated.ServiceManager;

/**
 * @brief his class is used to base class for framework interface.
 */
public class FwBase {

    /**
     * Member variable for keeping the instance of ServiceManager.
     */
    private ServiceManager mServiceManager;

    /**
     * @brief Parameterized constructor for the class.
     * @param serviceManager : The instance of service manager.
     */
    public FwBase(ServiceManager serviceManager) {
        mServiceManager = serviceManager;
        TraceLog.log(Log.INFO, SiriusxmConstants.TAG, "FwBase constructor.");
    }

    /**
     * @brief  Method to get service manager.
     * @return mServiceManager : Service manager object.
     */
    public ServiceManager getServiceManager() {
        return mServiceManager;
    }
}
