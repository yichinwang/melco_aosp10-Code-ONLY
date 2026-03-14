///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    WifiAccessPointListener.java
/// @brief   The interface of WifiAccessPoint.
/// @details The interface of WifiAccessPoint.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-30
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-30                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////


package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.wifi;

import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.WifiConnectInfo;

/**
 * The interface of WifiAccessPoint.
 */

public interface WifiAccessPointListener {

    public void onTetheringStarted(WifiConnectInfo wifiConnectInfo);

    public void onTetheringFailed();
}
