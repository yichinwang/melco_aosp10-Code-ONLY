/**
 * @file      IConnectivityInterfaceServiceManager.java
 * @brief     IConnectivityInterfaceServiceManager is an interface of ConnectivityInterfaceServiceManager class
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *            ALL RIGHTS RESERVED
 * @author    Elakiya
 */

package com.mitsubishielectric.ahu.app.dealermode.data.cms;

import android.content.Context;
import android.os.IBinder;

/**
 * @brief IConnectivityInterfaceServiceManager is an interface of ConnectivityInterfaceServiceManager class
 */

public interface IConnectivityInterfaceServiceManager {

    /**
     * @brief Called set projection channel.
     * @param channel : int value to set the channel.
     * @param propertyId : egnmode propertyId.
     */
    void setProjectionChannel(int channel, int propertyId);

    /**
     * @brief Method to set binder of CMSService.
     * @param cmsServiceBinder : Binder instance of DDService.
     */
    void setCmsBinder(IBinder cmsServiceBinder);

    /**
     * @brief Called to get selected Channels.
     * @brief  applicationContext : application context
     * @return  idName : string value to return.
     */
    String getSelectedChannel(Context applicationContext);
}
