///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    PhoneManagerFactory.java
/// @brief   The class for create PhoneManager .
/// @details The class for create PhoneManager ,for example AapManager,CarPlayManager.
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-04
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-04                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.CarPlayManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.aap.AapPhoneManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.CarLifePhoneManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.phone.PhoneManager;

/**
 * The class for create PhoneManager ,for example AapManager,CarPlayManager.
 */
public class PhoneManagerFactory {

    /**
     * The method of return PhoneManager object.
     * We will add Android Auto and CarPlay Manager in future.
     *
     * @param linkMode LinkConst.LinkMode object.
     * @return PhoneManager object which will be AapManager or CarPlayManager.
     */
    public static PhoneManager getPhoneManager(DeviceMirrorConst.DeviceMirrorMode linkMode) {
        PhoneManager phoneManager = null;
        if (linkMode != null) {
            if (linkMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_ANDROIDAUTO) {
                //refer to Android Auto module.
                phoneManager = new AapPhoneManager();
            } else if (linkMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARPLAY) {
                //refer to CarPlay moudle.
                phoneManager = new CarPlayManager();
            } else if (linkMode == DeviceMirrorConst.DeviceMirrorMode.DEVICE_MIRROR_MODE_CARLIFE) {
                //refer to CarLife moudle.
                phoneManager = new CarLifePhoneManager();
            }
        }
        return phoneManager;
    }
}
