///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    ProgressAdapter.java
/// @brief   This class used for nofity HMI CarLife connect progress
/// @details This class used for nofity HMI CarLife connect progress
/// @version 1.0
/// @author  yinyn
/// @date    2019-03-15
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                        NAME                  DESCRIPTION
/// 2019-03-15                  yinyn                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter;

import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.CarLifePhoneManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

public class ProgressAdapter {

    private static final String TAG = "ProgressAdapter";
    private static ProgressAdapter mInstance;
    private static CarLifePhoneManager mCarLifePhoneManager;

    /**
     * get ProgressAdapter instance.
     */
    public static ProgressAdapter getInstance() {
        if (mInstance == null) {
            mInstance = new ProgressAdapter();
        }
        return mInstance;
    }

    public void init(CarLifePhoneManager carLifePhoneManager) {
        mCarLifePhoneManager = carLifePhoneManager;
    }

    /**
     * Update progress value.
     */
    public void updateProgress(int progress) {
        if (mCarLifePhoneManager != null) {
            LogUtil.info(TAG, "updateProgress " + progress);
            mCarLifePhoneManager.updateProgress(progress);
        } else {
            LogUtil.info(TAG, "mCarLifePhoneManager is null");
        }
    }
}
