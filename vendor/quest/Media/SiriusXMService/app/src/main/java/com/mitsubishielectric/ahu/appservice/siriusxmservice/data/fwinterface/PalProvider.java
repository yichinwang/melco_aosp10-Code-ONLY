/*
 * @file      AppSettings.java
 * @brief     This is singleton class for PalProvider.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Sreekanth
 */

package com.mitsubishielectric.ahu.appservice.siriusxmservice.data.fwinterface;

import android.content.Context;

import com.siriusxm.emma.platform.clientinfo.ClientInfo;
import com.siriusxm.emma.platform.clientinfo.ClientInfoImpl;
import com.siriusxm.emma.platform.vehicleinfo.VehicleInfo;

/**
 * @brief This is singleton class for PalProvider.
 */
enum PalProvider {

    /**
     * Singleton instanse variable for class.
     */
    INSTANCE;

    /**
     * Member variable for demo vehicle info implementation.
     */
    private DemoVehicleInfoImpl mVehicleInfoImpl;

    /**
     * @brief This method is the initialization method for pal provider.
     * @param context : Contect of the application.
     * @param oemId : OEMID received from personal account.
     */
    public void init(Context context, String oemId) {
        ClientInfoImpl clientInfo = AppSettings.INSTANCE.buildClientInfo(context, oemId);
        ClientInfo.INSTANCE.setImpl(clientInfo);
        mVehicleInfoImpl = new DemoVehicleInfoImpl();
        VehicleInfo.INSTANCE.setVehicleInfoImpl(mVehicleInfoImpl);
    }

    /**
     * @brief Getter method for vehicle implementation class.
     * @return DemoVehicleInfoImpl : Vehicle info implementation object.
     */
    public DemoVehicleInfoImpl getVehicleInfo() {
        return mVehicleInfoImpl;
    }
}
