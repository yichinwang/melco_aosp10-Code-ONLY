///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    IapListener.java
/// @brief   iap status changed notify
/// @details iap status changed notify
/// @version 1.0
/// @author  wangbaoli
/// @date    2018-06-26
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                 DESCRIPTION
/// 2018-06-26                  wangbaoli                 Create.
/////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.ipod;

public interface IapListener {

    /**
    * iap event change callback.

    * @param mode mode.
    * @param data data.
    * @return int.
    */
    int onIapEvent(int mode, Object data);

}
