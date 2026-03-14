///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarPlayTransportListener.java
/// @brief   transport status changed notify
/// @details transport status changed notify
/// @version 1.0
/// @author  chaoyankai
/// @date    2018-09-06
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                 DESCRIPTION
/// 2018-09-06                  chaoyankai                Create.
/////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp.transport;

public interface CarPlayTransportListener {

    /**
    * transport status change callback.
    * @param status.
    * @param errorcode.
    * @return int.
    */
    int onStatusChanged(int status, int errorCode);

}

