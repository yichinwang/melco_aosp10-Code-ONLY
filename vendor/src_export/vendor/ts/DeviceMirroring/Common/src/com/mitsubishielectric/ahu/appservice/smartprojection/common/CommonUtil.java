/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CommonUtil.java
/// @brief   The util class of common .
/// @details The util class of common .
/// @version 1.0
/// @author  bing-song
/// @date    2018-06-11
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-11                  bing-song                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.common;

import android.content.Intent;

/**
 * The util class of common .
 */
public class CommonUtil {

    /**
     * The method of sleep.
     *
     * @param timeMillions The time of the thread sleep.
     */
    public static void sleep(long timeMillions) {
        try {
            Thread.sleep(timeMillions);
        } catch (InterruptedException ex) {
            ex.printStackTrace();
            Thread.currentThread().interrupt();
        }
    }

    /**
     * build Explicit Intent For Esm.
     *
     * @return Intent
     */
    public static Intent buildExplicitIntentForEsm() {
        final String ESM_PACKAGE = "com.mitsubishielectric.ahu.efw.extendedservicemanager";
        final String ESM_SERVICE = ".ExtSrvMngService";
        Intent intent = new Intent(ESM_PACKAGE + ESM_SERVICE);
        intent.setClassName(ESM_PACKAGE, ESM_PACKAGE + ESM_SERVICE);
        return intent;
    }
}
