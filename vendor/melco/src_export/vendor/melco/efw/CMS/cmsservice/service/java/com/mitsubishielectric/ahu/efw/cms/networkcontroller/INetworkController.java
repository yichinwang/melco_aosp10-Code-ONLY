/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.networkcontroller;

import com.mitsubishielectric.ahu.efw.cms.service.CmsComponent;

/** Interface of Network-related operations in ConnectionManager. It's a local service */
public interface INetworkController extends CmsComponent {

    /** Sets Ip Rules and Routes for device */
    void setIpSettings();

    /** Resets Ip Rules and Routes for device */
    void resetIpSettings();
}
