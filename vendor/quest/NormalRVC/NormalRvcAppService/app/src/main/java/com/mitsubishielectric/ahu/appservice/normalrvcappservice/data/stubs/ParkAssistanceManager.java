/**
 * @file        ParkAssistanceManager.java
 * @brief       Stub class for Park Assistance interfaces.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Revathy Surendran
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IParkAssistanceListener;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.IParkAssistanceManager;

/**
 * @brief Stub class for park assistance manager interfaces.
 */
public class ParkAssistanceManager extends IParkAssistanceManager.Stub {

    /**
     * Variable to keep the object of Normal rvc service Manager
     */
    private NormalRvcAppServiceManager mNormalRvcAppServiceManager;

    /**
     * @brief default constructor.
     */
    public ParkAssistanceManager() {
        mNormalRvcAppServiceManager = NormalRvcAppServiceManager.getNormalRvcAppServiceManager();
    }

    /**
     * @brief Api to add park assistance listener.
     * @param parkAssistListener : park assist listener.
     */
    public void addParkAssistanceListener(IParkAssistanceListener parkAssistListener) {
        mNormalRvcAppServiceManager.registerAsyncConnectionForParkAssist(parkAssistListener);
    }

    /**
     * @brief Api to remove park assistance listener.
     * @param parkAssistListener : park assist listener.
     */
    public void removeParkAssistanceListener(IParkAssistanceListener parkAssistListener) {
        mNormalRvcAppServiceManager.unregisterAsyncConnectionForParkAssist(parkAssistListener);
    }
}
