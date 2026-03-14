///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    CarLifeiPhone.java
/// @brief   The connectivity utils of CarLife for iPhone.
/// @details The connectivity utils of CarLife for iPhone.
/// @version 1.0
/// @author  yinyn
/// @date    2019-01-10
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                        NAME                  DESCRIPTION
/// 2019-01-10                  yinyn                 Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.common.ProjectionProperties;
import com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter.ProgressAdapter;

/**
 * iPhone carlife manager.
 */
public class CarLifeiPhone {
    private static final String TAG = "CarLifeiPhone";
    private static final String PROPERTY_NAME = "carlife.eap.server.run";
    private static final String PROPERTY_NAME_LAUNCH_APP_START = "carlife.eap.server.launch.start";
    private static final String PROPERTY_NAME_EAP_SERVER_START = "carlife.eap.server.start";
    private static final String APP_BUNDLE_ID = "com.baidu.lbs.CarLife";
    private static final int LAUNCH_ALERT_WITH_ALERT = 0;
    private static final int LAUNCH_ALERT_WITHOUT_ALERT = 1;
    private static CarLifeiPhone carLifeiPhone;
    private static final int MAX_WAIT_SERVER_COUNT = 100;

    private static final int SLEEP_TIME = 200;

    private static final int CONNECT_PROGRESS_80 = 80;
    private static final int CONNECT_PROGRESS_100 = 100;

    private static final String CONTROL_EAN_SERVER = "vendor.carlifeeanserver.daemon";
    private static final String CONTROL_EAN_SERVER_START = "start";
    private static final String CONTROL_EAN_SERVER_STOP = "stop";

    public boolean mIsIphoneClStart = false;

    /**
     * Device Handle.
     */
    protected int mDeviceHandle = -1 ;

    private CarLifeiPhone() {
        carLifeiPhone = this;
    }

    protected static synchronized CarLifeiPhone getInstance() {
        if (carLifeiPhone == null) {
            carLifeiPhone = new CarLifeiPhone();
        }
        return carLifeiPhone;
    }

    protected boolean start() {
        LogUtil.info(TAG, "enter start");
        CarLifeManager.getInstance().requestAppLaunch(mDeviceHandle,
                                                        APP_BUNDLE_ID,
                                                        LAUNCH_ALERT_WITH_ALERT);
        ProjectionProperties.getInstance().set(PROPERTY_NAME_LAUNCH_APP_START,"1");
        int waitServerCount = MAX_WAIT_SERVER_COUNT;
        int serverStarted = -1;
        mIsIphoneClStart = true;
        while (waitServerCount > 0 && mIsIphoneClStart) {
            try {
                serverStarted = ProjectionProperties.getInstance().getInt(PROPERTY_NAME_EAP_SERVER_START, 0);
                if (serverStarted == 1) {
                    LogUtil.info(TAG, "serverStarted is 1 break");
                    break;
                }
                LogUtil.info(TAG, "wait to creat socket");
                Thread.sleep(SLEEP_TIME);
                --waitServerCount;
            } catch (InterruptedException ex) {
                ex.printStackTrace();
                Thread.currentThread().interrupt();
            }
        }

        if (!mIsIphoneClStart) {
            LogUtil.info(TAG, "start already call stop return");
            return false;
        }

        if (serverStarted == 1) {
            ProgressAdapter.getInstance().updateProgress(CONNECT_PROGRESS_80);
            LogUtil.info(TAG, "serverStarted == 1 call native connect");
            CarLifeManager.getInstance().connect(Constant.CONNECT_WITH_EAP);
            ProgressAdapter.getInstance().updateProgress(CONNECT_PROGRESS_100);
            return true;
        } else {
            LogUtil.info(TAG, "serverStarted != 1 start failed do nothing ");
            return false;
        }
    }

    protected void stop() {
        LogUtil.info(TAG, "stop enter!");
        mIsIphoneClStart = false;
        ProjectionProperties.getInstance().set(PROPERTY_NAME_LAUNCH_APP_START, "0");
        ProjectionProperties.getInstance().set(PROPERTY_NAME_EAP_SERVER_START, "0");
        LogUtil.info(TAG, "stop close CarlifeEanServer!");
        ProjectionProperties.getInstance().set(CONTROL_EAN_SERVER, CONTROL_EAN_SERVER_STOP);
        ProjectionProperties.getInstance().set(CONTROL_EAN_SERVER, CONTROL_EAN_SERVER_START);
        LogUtil.info(TAG, "enter stop");
    }

    public int getDeviceHandle() {
        return mDeviceHandle;
    }

    public void setDeviceHandle(int deviceHandle) {
        mDeviceHandle = deviceHandle;
    }

    /**
     * launch ios.
     */
    public void launchIosCarlife() {
        CarLifeManager.getInstance().requestAppLaunch(mDeviceHandle,
                                                        APP_BUNDLE_ID,
                                                        LAUNCH_ALERT_WITH_ALERT);
    }
}