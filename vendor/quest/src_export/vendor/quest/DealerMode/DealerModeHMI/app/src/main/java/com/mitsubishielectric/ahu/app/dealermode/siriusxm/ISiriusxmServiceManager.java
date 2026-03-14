/**
 * @file       ISiriusxmServiceManager.java
 * @brief      ISiriusxmServiceManager This class provides notify interface definitions of
 *             SiriusxmServiceInterfaceManager class.
 * @copyright  COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *             ALL RIGHTS RESERVED
 * @author     Devaraju B S
 */

package com.mitsubishielectric.ahu.app.dealermode.siriusxm;

import android.content.Context;

/**
 * @brief ISiriusxmServiceManager class provides notify interface definition of
 *        SiriusxmServiceInterfaceManager class.
 */
public interface ISiriusxmServiceManager {

    /**
     * @brief Interface to Bind the SiriusXM Service.
     * @param context : Context of FragmentActivity
     */
    void bindSiriusxmService(Context context);

}
