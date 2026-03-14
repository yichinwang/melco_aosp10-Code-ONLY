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

import com.mitsubishielectric.ahu.appservice.smartprojection.cp.ManeuverConst;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;
import java.util.HashMap;
import java.util.Map;

public class RouteGuidancePicIdFor363And376 {

    private static final String TAG = "RouteGuidancePicIdFor363And376";

    public static final int ROUNDABOUTSE = 25;
    public static final int ROUNDABOUT_E = 21;
    public static final int ROUNDABOUTNE = 23;
    public static final int ROUNDABOUT_N = 19;
    public static final int ROUNDABOUTNW = 24;
    public static final int ROUNDABOUT_W = 22;
    public static final int ROUNDABOUTSW = 26;
    public static final int ROUNDABOUT_S = 73;
    public static final int ROUNDABOUTSW_RHD = 40;
    public static final int ROUNDABOUT_W_RHD = 36;
    public static final int ROUNDABOUTNW_RHD = 38;
    public static final int ROUNDABOUT_N_RHD = 33;
    public static final int ROUNDABOUTNE_RHD = 37;
    public static final int ROUNDABOUT_E_RHD = 35;
    public static final int ROUNDABOUTSE_RHD = 39;
    public static final int ROUNDABOUT_S_RHD = 73;
    public static final int UTURN_LEFT = 10;
    public static final int UTURN_RIGHT = 28;
    public static final int NO_GRAPHIC = 0;
    public static final int EXIT_SLIGHT_LEFT = 71;
    public static final int EXIT_SLIGHT_RIGHT = 72;
    public static final int SLIGHT_LEFT = 71;
    public static final int SLIGHT_RIGHT = 72;
    public static final int DEPART = 66;
    public static final int DEPART_16 = 16;
    public static final int DEPART_60 = 60;
    public static final int PROCEED_STRAIGHT = 76;
    public static final int FOUR_WAY_GO_LEFT = 61;
    public static final int FOUR_WAY_GO_RIGHT = 62;
    public static final int REACHED_DESTINATION = 15;
    public static final int TAKE_FERRY = 58;
    public static final int SHARP_LEFT = 74;
    public static final int SHARP_RIGHT = 75;

    private Map<Integer, Integer> mManeuverTypeMap = new HashMap<Integer, Integer>();

    private void initRouteGuidanceDataMap() {
        if (mManeuverTypeMap != null) {
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE0, PROCEED_STRAIGHT);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE1, FOUR_WAY_GO_LEFT);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE2, FOUR_WAY_GO_RIGHT);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE3, PROCEED_STRAIGHT);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE5, PROCEED_STRAIGHT);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE10, REACHED_DESTINATION);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE11, DEPART_60);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE12, REACHED_DESTINATION);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE13, SLIGHT_LEFT);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE14, SLIGHT_RIGHT);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE15, TAKE_FERRY);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE16, NO_GRAPHIC);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE17, TAKE_FERRY);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE20, FOUR_WAY_GO_LEFT);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE21, FOUR_WAY_GO_RIGHT);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE22, EXIT_SLIGHT_LEFT);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE23, EXIT_SLIGHT_RIGHT);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE24, REACHED_DESTINATION);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE25, REACHED_DESTINATION);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE27, REACHED_DESTINATION);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE47, SHARP_LEFT);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE48, SHARP_RIGHT);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE49, SLIGHT_LEFT);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE50, SLIGHT_RIGHT);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE51, NO_GRAPHIC);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE52, NO_GRAPHIC);
            mManeuverTypeMap.put(ManeuverConst.MANEUVERTYPE53, NO_GRAPHIC);
        }
    }

    public RouteGuidancePicIdFor363And376() {
        initRouteGuidanceDataMap();
        return;
    }

    /**
     * Get RouteGuidance Pictogram ID for 363/376.
     *
     * @param maneuverType maneuverType.
     * @param drivingSide drivingSide.
     * @param exitAngle exitangle.
     * @param routeGuidanceState routeGuidanceState.
     */
    public int getPicId(int maneuverType, int drivingSide, int exitAngle, int routeGuidanceState) {
        if (routeGuidanceState == ManeuverConst.LOADING
            || routeGuidanceState == ManeuverConst.LOCATING
            || routeGuidanceState == ManeuverConst.REROUTING) {
            if (routeGuidanceState == ManeuverConst.REROUTING) {
                return DEPART_16;
            } else {
                return DEPART;
            }
        }
        if (maneuverType >= ManeuverConst.MANEUVERTYPE28
            && maneuverType <= ManeuverConst.MANEUVERTYPE46) {
            if (drivingSide == ManeuverConst.DRIVING_SIDE_RIGHT) {
                if (exitAngle >= ManeuverConst.EXITANGLE1
                    && exitAngle <= ManeuverConst.EXITANGLE67) {
                    return ROUNDABOUTSE;
                } else if (exitAngle >= ManeuverConst.EXITANGLE68
                    && exitAngle <= ManeuverConst.EXITANGLE112) {
                    return ROUNDABOUT_E;
                } else if (exitAngle >= ManeuverConst.EXITANGLE113
                    && exitAngle <= ManeuverConst.EXITANGLE157) {
                    return ROUNDABOUTNE;
                } else if ((exitAngle >= ManeuverConst.EXITANGLE158
                            && exitAngle <= ManeuverConst.EXITANGLE180)
                    || (exitAngle >= ManeuverConst.EXITANGLE_180
                            && exitAngle < ManeuverConst.EXITANGLE_158)) {
                    return ROUNDABOUT_N;
                } else if (exitAngle >= ManeuverConst.EXITANGLE_157
                    && exitAngle <= ManeuverConst.EXITANGLE_113) {
                    return ROUNDABOUTNW;
                } else if (exitAngle >= ManeuverConst.EXITANGLE_112
                    && exitAngle <= ManeuverConst.EXITANGLE_68) {
                    return ROUNDABOUT_W;
                } else if (exitAngle >= ManeuverConst.EXITANGLE_67
                    && exitAngle <= ManeuverConst.EXITANGLE_22) {
                    return ROUNDABOUTSW;
                } else if (exitAngle >= ManeuverConst.EXITANGLE_21
                    && exitAngle <= ManeuverConst.EXITANGLE_1) {
                    return ROUNDABOUT_S;
                }
            } else if (drivingSide == ManeuverConst.DRIVING_SIDE_LEFT) {
                if (exitAngle >= ManeuverConst.EXITANGLE_67
                    && exitAngle <= ManeuverConst.EXITANGLE_1) {
                    return ROUNDABOUTSW_RHD;
                } else if (exitAngle >= ManeuverConst.EXITANGLE_112
                    && exitAngle <= ManeuverConst.EXITANGLE_68) {
                    return ROUNDABOUT_W_RHD;
                } else if (exitAngle >= ManeuverConst.EXITANGLE_157
                    && exitAngle <= ManeuverConst.EXITANGLE_113) {
                    return ROUNDABOUTNW_RHD;
                } else if ((exitAngle >= ManeuverConst.EXITANGLE_180
                        && exitAngle <= ManeuverConst.EXITANGLE_158)
                    || (exitAngle >= ManeuverConst.EXITANGLE158
                        && exitAngle <= ManeuverConst.EXITANGLE180)) {
                    return ROUNDABOUT_N_RHD;
                } else if (exitAngle >= ManeuverConst.EXITANGLE113
                    && exitAngle <= ManeuverConst.EXITANGLE157) {
                    return ROUNDABOUTNE_RHD;
                } else if (exitAngle >= ManeuverConst.EXITANGLE68
                    && exitAngle <= ManeuverConst.EXITANGLE112) {
                    return ROUNDABOUT_E_RHD;
                } else if (exitAngle >= ManeuverConst.EXITANGLE22
                    && exitAngle <= ManeuverConst.EXITANGLE67) {
                    return ROUNDABOUTSE_RHD;
                } else if (exitAngle >= ManeuverConst.EXITANGLE1
                    && exitAngle <= ManeuverConst.EXITANGLE21) {
                    return ROUNDABOUT_S_RHD;
                }
            }
        } else if ((maneuverType == ManeuverConst.MANEUVERTYPE4)
                || (maneuverType == ManeuverConst.MANEUVERTYPE26)
                || ((maneuverType >= ManeuverConst.MANEUVERTYPE6)
                    && (maneuverType <= ManeuverConst.MANEUVERTYPE9))
                || (maneuverType >= ManeuverConst.MANEUVERTYPE18)
                    && (maneuverType <= ManeuverConst.MANEUVERTYPE19)) {
            if (drivingSide == ManeuverConst.DRIVING_SIDE_RIGHT) {
                if (maneuverType == ManeuverConst.MANEUVERTYPE4) {
                    return UTURN_LEFT;
                } else if (maneuverType == ManeuverConst.MANEUVERTYPE6) {
                    return NO_GRAPHIC;
                } else if (maneuverType == ManeuverConst.MANEUVERTYPE7) {
                    return NO_GRAPHIC;
                } else if (maneuverType == ManeuverConst.MANEUVERTYPE8) {
                    return EXIT_SLIGHT_LEFT;
                } else if (maneuverType == ManeuverConst.MANEUVERTYPE9) {
                    return EXIT_SLIGHT_LEFT;
                } else if (maneuverType == ManeuverConst.MANEUVERTYPE18) {
                    return UTURN_LEFT;
                } else if (maneuverType == ManeuverConst.MANEUVERTYPE19) {
                    return ROUNDABOUT_S;
                } else if (maneuverType == ManeuverConst.MANEUVERTYPE26) {
                    return UTURN_LEFT;
                }
            } else if (drivingSide == ManeuverConst.DRIVING_SIDE_LEFT) {
                if (maneuverType == ManeuverConst.MANEUVERTYPE4) {
                    return UTURN_LEFT;
                } else if (maneuverType == ManeuverConst.MANEUVERTYPE6) {
                    return NO_GRAPHIC;
                } else if (maneuverType == ManeuverConst.MANEUVERTYPE7) {
                    return NO_GRAPHIC;
                } else if (maneuverType == ManeuverConst.MANEUVERTYPE8) {
                    return EXIT_SLIGHT_RIGHT;
                } else if (maneuverType == ManeuverConst.MANEUVERTYPE9) {
                    return EXIT_SLIGHT_RIGHT;
                } else if (maneuverType == ManeuverConst.MANEUVERTYPE18) {
                    return UTURN_RIGHT;
                } else if (maneuverType == ManeuverConst.MANEUVERTYPE19) {
                    return ROUNDABOUT_S_RHD;
                } else if (maneuverType == ManeuverConst.MANEUVERTYPE26) {
                    return UTURN_RIGHT;
                }
            }
        } else if ((maneuverType >= ManeuverConst.MANEUVERTYPE0
                    && maneuverType <= ManeuverConst.MANEUVERTYPE3)
            || (maneuverType == ManeuverConst.MANEUVERTYPE5)
            || (maneuverType >= ManeuverConst.MANEUVERTYPE10
                    && maneuverType <= ManeuverConst.MANEUVERTYPE17)
            || (maneuverType >= ManeuverConst.MANEUVERTYPE20
                    && maneuverType <= ManeuverConst.MANEUVERTYPE25)
            || (maneuverType == ManeuverConst.MANEUVERTYPE27)
            || (maneuverType >= ManeuverConst.MANEUVERTYPE47
                    && maneuverType <= ManeuverConst.MANEUVERTYPE53)) {
            if (mManeuverTypeMap.containsKey(maneuverType)) {
                return (mManeuverTypeMap.get(maneuverType));
            } else {
                LogUtil.info(TAG, "maneuverType does not exist");
                return -1;
            }
        }
        return -1;
    }
}