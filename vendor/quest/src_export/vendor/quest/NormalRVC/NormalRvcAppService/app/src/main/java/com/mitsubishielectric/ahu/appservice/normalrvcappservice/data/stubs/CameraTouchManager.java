/**
 * @file        CameraTouchManager.java
 * @brief       Stub class for touch interfaces.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED
 * @author      Praveen John
 */

package com.mitsubishielectric.ahu.appservice.normalrvcappservice.data.stubs;

import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceConstants.TAG;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.CAMERA_TOUCH_MANAGER_ON_TOUCH_EVENT_BUTTON_STATE;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.CAMERA_TOUCH_MANAGER_ON_TOUCH_EVENT_POINT_X;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.CAMERA_TOUCH_MANAGER_ON_TOUCH_EVENT_POINT_Y;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.CAMERA_TOUCH_MANAGER_ON_TOUCH_EVENT_SCREEN_COORD_X;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.CAMERA_TOUCH_MANAGER_ON_TOUCH_EVENT_SCREEN_COORD_Y;
import static com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.constants.NormalRvcAppServiceInterfaceLoggerConstants.CAMERA_TOUCH_MANAGER_PASSED_COORDS_TO_NCD;

import android.os.RemoteException;
import android.util.Log;

import com.mitsubishielectric.ahu.appservice.normalrvcappservice.NormalRvcAppServiceManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.ITouchManager;
import com.mitsubishielectric.ahu.lib.normalrvcappserviceinterface.PointValues;
import com.mitsubishielectric.ahu.lib.utilities.logutils.LogUtility;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;
import com.mitsubishielectric.ahu.normalrvc.INormalRVCService;
import com.mitsubishielectric.ahu.normalrvc.Point;

/**
 * @brief Stub class for touch manager interfaces.
 */
public class CameraTouchManager extends ITouchManager.Stub {
    /**
     * Logger instance for logging logdog
     */
    private LogUtility mLogUtility;
    /**
     * Variable to keep the object of Normal rvc service Manager
     */
    private NormalRvcAppServiceManager mNormalRvcAppServiceManager;
    /**
     * Variable to keep the object of Normal rvc service
     */
    private INormalRVCService mNormalRvcService;

    /**
     * @brief default constructor.
     */
    public CameraTouchManager() {
        mLogUtility = LogUtility.getLogUtilityInstance(LogUtility.RVC_SRV_FUNCTION_ID);
        mNormalRvcAppServiceManager = NormalRvcAppServiceManager.getNormalRvcAppServiceManager();
        mNormalRvcService = mNormalRvcAppServiceManager.getNormalRvcService();
    }

    /**
     * @brief Method to set touch button press status and touch coordinates
     * @param isPressed    : boolean value to check if touch button is pressed or not
     * @param screenCoords : screen coordinate values
     */
    @Override
    public void OnTouchEvent(boolean isPressed, PointValues screenCoords) throws RemoteException {
        TraceLog.entryLog();
        TraceLog.log(Log.INFO, TAG, "isPressed: " + isPressed);
        TraceLog.log(Log.INFO, TAG, "screenCoords.getX(): " + screenCoords.getX());
        TraceLog.log(Log.INFO, TAG, "screenCoords.getY(): " + screenCoords.getY());
        mLogUtility.info(CAMERA_TOUCH_MANAGER_ON_TOUCH_EVENT_BUTTON_STATE, isPressed);
        mLogUtility.info(CAMERA_TOUCH_MANAGER_ON_TOUCH_EVENT_SCREEN_COORD_X, screenCoords.getX());
        mLogUtility.info(CAMERA_TOUCH_MANAGER_ON_TOUCH_EVENT_SCREEN_COORD_Y, screenCoords.getY());
        Point point = new Point();
        point.set(screenCoords.getX(), screenCoords.getY());
        TraceLog.log(Log.INFO, TAG, "Point.x: " + point.getX());
        TraceLog.log(Log.INFO, TAG, "Point.y: " + point.getY());
        mLogUtility.info(CAMERA_TOUCH_MANAGER_ON_TOUCH_EVENT_POINT_X, point.getX());
        mLogUtility.info(CAMERA_TOUCH_MANAGER_ON_TOUCH_EVENT_POINT_Y, point.getY());
        if (mNormalRvcService != null) {
            mNormalRvcService.getTouchEventManager().OnTouchEvent(isPressed, point);
            mLogUtility.info(CAMERA_TOUCH_MANAGER_PASSED_COORDS_TO_NCD);
        }
        TraceLog.exitLog();
    }
}
