///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    IpodConnectStatusListener.java
/// @brief   ipod connect status changed notify
/// @details ipod connect status changed notify
/// @version 1.0
/// @author  zhanghaifeng
/// @date    2018-10-11
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                 DESCRIPTION
/// 2018-10-11                  zhanghaifeng                 Create.
/////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.ipod.service;

public interface IpodConnectStatusListener {

    /**
    * iap event change callback.

    * @param mode mode.
    * @param data data.
    * @return int.
    */
    int onIpodConnectEvent(int mode, Object data);

    void onDeleteDeviceFromList(int handle);
}
