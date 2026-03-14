///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    SmartProjection.java
/// @brief   Smart Projection App.
/// @details Smart Projection Application.
/// @version 1.0
/// @author  xiaoyu-wang
/// @date    2018-06-07
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                             NAME                              DESCRIPTION
/// 2018-06-07                  xiaoyu-wang                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice;

import android.app.Application;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

public final class SmartProjection extends Application {
    private static final String TAG = "SmartProjection";

    @Override
    public void onCreate() {
        super.onCreate();
        LogUtil.init(LogUtil.FUNC_ID_LINK_SERVICE);
        LogUtil.info(TAG, "SmartProjection start!");
    }

    @Override
    public void onTerminate() {
        super.onTerminate();
        LogUtil.info(TAG, "SmartProjection terminate!");
    }

}
