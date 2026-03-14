///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarLifeMicAdapter.java
/// @brief   CarLife mic focus adapter.
/// @details CarLife mic focus adapter.
/// @version 1.0
/// @author  yinyn
/// @date    2019-01-28
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                        NAME                  DESCRIPTION
/// 2019-01-28                  yinyn                 Create.
//////////////////////////////////////////////////////////////////////////////


package com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter;

import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.ConnectivityManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceChangeNotify;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.resource.ResourceConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.bluetooth.BluetoothConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

/**
 * mic focus adapter.
 */
public class CarLifeMicAdapter {

    private static final String TAG = "CarLifeMicAdapter";
    private static CarLifeMicAdapter mInstance;
    private static ResourceManager mResourceManager;

    private static final int REQUEST_MIC_FOCUS_GRANTED = 0;
    private static final int REQUEST_MIC_FOCUS_FAILED = 1;

    private static boolean hasMicFocus = false;

    /**
     * get CarLifeMicAdapter instance.
     * @return CarLifeMicAdapter instance
     */
    public static CarLifeMicAdapter getInstance() {
        if (mInstance == null) {
            mInstance = new CarLifeMicAdapter();
        }
        return mInstance;
    }

    /**
     * init.
     * @param resourceManager resourceManager handler
     */
    public void init(ResourceManager resourceManager) {
        LogUtil.info(TAG, "init resourceManager:" + resourceManager);
        mResourceManager = resourceManager;
        hasMicFocus = false;
    }

    public void unInit() {
        LogUtil.info(TAG,"unInit");
        abondomMicFocus();
    }

    private CarLifeMicAdapter() {


    }

    /**
     * inputStreamCheck.
     * @return check result
     */
    public boolean inputStreamCheck() {
        boolean checkResult = mResourceManager.inputStreamCheck();
        LogUtil.info(TAG, "inputStreamCheck checkResult " + checkResult);
        return checkResult;
    }

    /**
     * requestMicFocus.
     * @return request result
     */
    public int requestMicFocus() {
        if (hasMicFocus) {
            LogUtil.info(TAG,"requestMicFocus hasMicFocus is true,return REQUEST_MIC_FOCUS_GRANTED");
            return REQUEST_MIC_FOCUS_GRANTED;
        }

        if (ConnectivityManager.getInstance().getPhoneStatus()
                == BluetoothConst.BtPhoneStatus.PHONE_STATUS_ACTIVE) {
            LogUtil.info(TAG, "requestMicFocus Phone status is active return");
            return REQUEST_MIC_FOCUS_FAILED;
        }

        int result = mResourceManager.requestMicFocus(ResourceConst
                // .MicFocusRequest.MICFOCUS_REQUEST_ANDROIDAUTO_VR);
                .MicFocusRequest.MICFOCUS_REQUEST_CARLIFE_VR);
        LogUtil.debug(TAG, "requestMicFocus result : " + result);

        if (result != ResourceConst
                .MicFocusReqResult.MICFOCUS_REQUEST_GRANTED.ordinal()) {
            LogUtil.debug(TAG, "requestMicFocus failed");
            return REQUEST_MIC_FOCUS_FAILED;
        } else {
            hasMicFocus = true;
            return REQUEST_MIC_FOCUS_GRANTED;
        }
    }

    /**
     * abondomMicFocus.
     * @return abondom result
     */
    public int abondomMicFocus() {
        if (mResourceManager == null) {
            LogUtil.debug(TAG, "abondomMicFocus mResourceManager is null");
            return REQUEST_MIC_FOCUS_FAILED;
        }

        if (!hasMicFocus) {
            LogUtil.info(TAG,"requestMicFocus hasMicFocus is true,return REQUEST_MIC_FOCUS_GRANTED");
            return REQUEST_MIC_FOCUS_GRANTED;
        }

        int result = mResourceManager.requestMicFocus(ResourceConst
                // .MicFocusRequest.MICFOCUS_RELEASE_ANDROIDAUTO_VR);
                .MicFocusRequest.MICFOCUS_RELEASE_CARLIFE_VR);
        LogUtil.debug(TAG, "abondomMicFocus result : " + result);

        if (result != ResourceConst
                .MicFocusReqResult.MICFOCUS_REQUEST_GRANTED.ordinal()) {
            LogUtil.debug(TAG, "abondomMicFocus failed");
            return REQUEST_MIC_FOCUS_FAILED;
        } else {
            hasMicFocus = false;
            return REQUEST_MIC_FOCUS_GRANTED;
        }
    }
}
