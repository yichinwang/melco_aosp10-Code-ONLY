/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    CarPlayInfo.java
/// @brief    CarPlayInfo.
/// @details  CarPlayInfo.
/// @version 1.0
/// @author  liujismin
/// @date    2020-09-03
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2020-09-03              liujiamin         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.cp;

import android.os.Parcel;
import android.os.Parcelable;
import android.os.SystemProperties;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TurnByTurnInformation;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.IpcManager;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ManeuverConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.RouteGuidancePicIdFor363And376;
import com.mitsubishielectric.ahu.appservice.smartprojection.cp.RouteGuidancePicIdFor598;
import java.util.HashMap;
import java.util.Map;
import java.math.BigDecimal;

/**
 * Route Guidance Module for CarPlay.
 */
public class RouteGuidanceManeuverUpdate {

    private static final String TAG = "RouteGuidanceManeuverUpdate";
    private static final String DEBUG_VEHICLE_TYPE = "debug.vehicle.type";

    //Distance
    public static final int HUNDRED = 100;
    public static final int TEN = 10;

    //maneuverData number
    public static final int DATA_MANEUVERTYPE = 0;
    public static final int DATA_UNITS = 1;
    public static final int DATA_DRIVINGSIDE = 2;
    public static final int DATA_EXIT_ANGLE = 3;

    public TurnByTurnInformation mTurnByTurnInformation;
    public RouteGuidancePicIdFor363And376 mRouteGuidancePicIdFor363And376;
    public RouteGuidancePicIdFor598 mRouteGuidancePicIdFor598;

    private int mDistanceBetweenManeuverDisplayStr;
    private float mDistance;
    public int mRouteGuidanceState;
    public String mCurrentRoadName;
    public int mPictogramId;

    private Map<Integer, Integer> mUnitMap = new HashMap<Integer, Integer>();

    private void initRouteGuidanceDataMap() {
        if (mUnitMap != null) {
            mUnitMap.put(ManeuverConst.KM, ManeuverConst.IPC_KM);
            mUnitMap.put(ManeuverConst.MILES, ManeuverConst.IPC_MILES);
            mUnitMap.put(ManeuverConst.METERS, ManeuverConst.IPC_METERS);
            mUnitMap.put(ManeuverConst.YARDS, ManeuverConst.IPC_YARDS);
            mUnitMap.put(ManeuverConst.FT, ManeuverConst.IPC_FT);
        }
    }

    /**
     * The construct of the class.
     */

    public RouteGuidanceManeuverUpdate() {
        mTurnByTurnInformation = new TurnByTurnInformation(0,0,0,0,0);
        mRouteGuidancePicIdFor363And376 = new RouteGuidancePicIdFor363And376();
        mRouteGuidancePicIdFor598 = new RouteGuidancePicIdFor598();
        initRouteGuidanceDataMap();
    }

    /**
     * Translate and send data to IPC.
     *
     * @param distanceBetweenManeuverDisplayString distance.
     * @param routeGuidanceState routeGuidanceState.
     * @param data data contains maneuvertype/units/exitangle/drivingside.
     */
    public void transDataToTurnByTurnInfo(
                                String distanceBetweenManeuverDisplayString,
                                int routeGuidanceState,
                                int[] data) {
        int maneuverType = data[DATA_MANEUVERTYPE];
        int drivingSide = data[DATA_DRIVINGSIDE];
        int distanceBetweenManeuverDisplayUnits = data[DATA_UNITS];
        int junctionElementExitAngle = data[DATA_EXIT_ANGLE];

        if (routeGuidanceState == ManeuverConst.LOADING) {
            mTurnByTurnInformation.setLastAnnouncement(1);
        }

        String vehicleType = SystemProperties.get(DEBUG_VEHICLE_TYPE, "500BEV");
        if (vehicleType.equals("Argox") || vehicleType.equals("376")) {
            mPictogramId = mRouteGuidancePicIdFor363And376.getPicId(maneuverType, drivingSide,
                junctionElementExitAngle, routeGuidanceState);
            mTurnByTurnInformation.setPictogramId(mPictogramId);
            if (distanceBetweenManeuverDisplayString.contains(".")) {
                int distanceDisplayStringLen = distanceBetweenManeuverDisplayString.length();
                int indexOfPoint = distanceBetweenManeuverDisplayString.indexOf(".");
                int numberOfDecimal = distanceDisplayStringLen - (indexOfPoint + 1);
                if (numberOfDecimal == 1) {
                    mDistance = Float.parseFloat(distanceBetweenManeuverDisplayString);
                    try {
                        mDistanceBetweenManeuverDisplayStr = new BigDecimal(
                                String.valueOf(mDistance))
                            .multiply(new BigDecimal(String.valueOf(TEN))).intValue();
                    } catch (NumberFormatException ex) {
                        LogUtil.info(TAG, "transDataToTurnByTurnInfo exception:" + ex);
                    } catch (ArithmeticException ariEx) {
                        LogUtil.info(TAG, "transDataToTurnByTurnInfo exception:" + ariEx);
                    }
                    mTurnByTurnInformation.setDistance(mDistanceBetweenManeuverDisplayStr);
                    mTurnByTurnInformation.setResolution(1);
                } else if (numberOfDecimal >= 2) {
                    mDistance = Float.parseFloat(distanceBetweenManeuverDisplayString);
                    try {
                        mDistanceBetweenManeuverDisplayStr = new BigDecimal(
                                String.valueOf(mDistance))
                            .multiply(new BigDecimal(String.valueOf(HUNDRED))).intValue();
                    } catch (NumberFormatException ex) {
                        LogUtil.info(TAG, "transDataToTurnByTurnInfo exception:" + ex);
                    } catch (ArithmeticException ariEx) {
                        LogUtil.info(TAG, "transDataToTurnByTurnInfo exception:" + ariEx);
                    }
                    mTurnByTurnInformation.setDistance(mDistanceBetweenManeuverDisplayStr);
                    mTurnByTurnInformation.setResolution(2);
                }
            } else {
                mDistanceBetweenManeuverDisplayStr = Integer.parseInt(distanceBetweenManeuverDisplayString);
                mTurnByTurnInformation.setDistance(mDistanceBetweenManeuverDisplayStr);
                mTurnByTurnInformation.setResolution(0);
            }
        } else if (vehicleType.equals("598")) {
            mPictogramId = mRouteGuidancePicIdFor598.getPicId(maneuverType, drivingSide,
                junctionElementExitAngle, routeGuidanceState);
            mTurnByTurnInformation.setResolution(1);
            mDistance = Float.parseFloat(distanceBetweenManeuverDisplayString);
            try {
                mDistanceBetweenManeuverDisplayStr = new BigDecimal(String.valueOf(mDistance))
                    .multiply(new BigDecimal(String.valueOf(TEN))).intValue();
            } catch (NumberFormatException ex) {
                LogUtil.info(TAG, "transDataToTurnByTurnInfo exception:" + ex);
            } catch (ArithmeticException ariEx) {
                LogUtil.info(TAG, "transDataToTurnByTurnInfo exception:" + ariEx);
            }
            mTurnByTurnInformation.setDistance(mDistanceBetweenManeuverDisplayStr);
        }

        if (distanceBetweenManeuverDisplayUnits >= ManeuverConst.KM
            && distanceBetweenManeuverDisplayUnits <= ManeuverConst.FT) {
            mTurnByTurnInformation.setUnit(mUnitMap.get(distanceBetweenManeuverDisplayUnits));
        }
    }

    /**
     * Send routeGuidanceState/currentRoadName to route guidance.
     *
     * @param routeGuidanceState routeGuidanceState
     * @param currentRoadName currentRoadName
     */
    public void sendDataToRouteGuidanceUpdate(int routeGuidanceState,
                                                    String currentRoadName) {
        mRouteGuidanceState = routeGuidanceState;
        mCurrentRoadName = currentRoadName;
    }

}