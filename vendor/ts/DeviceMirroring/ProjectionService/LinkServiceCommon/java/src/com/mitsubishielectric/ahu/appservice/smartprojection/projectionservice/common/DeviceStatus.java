///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    LinkConst.java
/// @brief   The Device Status class
/// @details The status of device ,include LinkConst.LinkStatus, StatusConst.AoaStatus etc.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-07
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-07                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;

/**
 * The status of device ,include LinkConst.LinkStatus, StatusConst.AoaStatus etc.
 */
public class DeviceStatus {

    private DeviceMirrorConst.DeviceMirrorStatus mLinkStatus;

    private StatusConst.AoaStatus mAoaStatus;


    public DeviceMirrorConst.DeviceMirrorStatus getLinkStatus() {
        return mLinkStatus;
    }

    public void setLinkStatus(DeviceMirrorConst.DeviceMirrorStatus linkStatus) {
        this.mLinkStatus = linkStatus;
    }

    public StatusConst.AoaStatus getAoaStatus() {
        return mAoaStatus;
    }

    public void setAoaStatus(StatusConst.AoaStatus aoaStatus) {
        this.mAoaStatus = aoaStatus;
    }
}
