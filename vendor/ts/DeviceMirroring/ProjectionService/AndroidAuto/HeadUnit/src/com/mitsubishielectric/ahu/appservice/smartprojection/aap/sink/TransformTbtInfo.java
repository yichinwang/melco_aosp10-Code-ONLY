/////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
/////////////////////////////////////////////////////////////////
/// @file    TransformTbtInfo.java
/// @brief    TransformTbtInfo.
/// @details  Transform information from AA to IPC.
/// @version 1.0
/// @author  zhangjw
/// @date    2020-11-21
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2020-11-21            zhangjw         Create.
/////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.aap.sink;

import com.google.android.projection.proto.Protos.NavigationNextTurnEvent;
import com.google.android.projection.proto.Protos.NavigationNextTurnDistanceEvent;
import com.mitsubishielectric.ahu.appservice.smartprojection.projectionservice.vehicle.VehicleDataProvider;
import com.mitsubishielectric.ahu.appservice.smartprojection.common.LogUtil;

import android.content.Context;

import java.util.Map;
import java.util.HashMap;

public class TransformTbtInfo {

    private static final String TAG = TransformTbtInfo.class.getSimpleName();

    //Unit.
    private static final int CLEARUNIT = 0;
    private static final int KILOMETER = 1;
    private static final int METER = 2;
    private static final int MILE = 3;
    private static final int FEET = 4;
    private static final int YARD = 5;
    //Resolution.
    private static final int ONE = 0;
    private static final int ZEROPOINTONE = 1;
    private static final int ZEROPOINTZEROONE = 2;
    //LastAnnouncement.
    private static final int NOT_LAST = 0;
    private static final int LAST = 1;
    //TurnSide.
    private static final int UNSPECIFIED = 3;
    private static final int RIGHT = 2;
    private static final int LEFT = 1;
    //androidAuto's information.
    private static final int DEPART = NavigationNextTurnEvent.NextTurnEnum.DEPART.getNumber();
    private static final int NAME_CHANGE = NavigationNextTurnEvent.NextTurnEnum.NAME_CHANGE.getNumber();
    private static final int SLIGHT_TURN  = NavigationNextTurnEvent.NextTurnEnum.SLIGHT_TURN.getNumber();
    private static final int TURN = NavigationNextTurnEvent.NextTurnEnum.TURN.getNumber();
    private static final int SHARP_TURN = NavigationNextTurnEvent.NextTurnEnum.SHARP_TURN.getNumber();
    private static final int U_TURN = NavigationNextTurnEvent.NextTurnEnum.U_TURN.getNumber();
    private static final int ON_RAMP = NavigationNextTurnEvent.NextTurnEnum.ON_RAMP.getNumber();
    private static final int OFF_RAMP = NavigationNextTurnEvent.NextTurnEnum.OFF_RAMP.getNumber();
    private static final int FORK = NavigationNextTurnEvent.NextTurnEnum.FORK.getNumber();
    private static final int MERGE = NavigationNextTurnEvent.NextTurnEnum.MERGE.getNumber();
    private static final int ROUNDABOUT_ENTER = NavigationNextTurnEvent.NextTurnEnum.ROUNDABOUT_ENTER .getNumber();
    private static final int ROUNDABOUT_EXIT = NavigationNextTurnEvent.NextTurnEnum.ROUNDABOUT_EXIT.getNumber();
    private static final int ROUNDABOUT_ENTER_AND_EXIT =
                                        NavigationNextTurnEvent.NextTurnEnum.ROUNDABOUT_ENTER_AND_EXIT.getNumber();
    private static final int STRAIGHT = NavigationNextTurnEvent.NextTurnEnum.STRAIGHT.getNumber();
    private static final int FERRY_BOAT = NavigationNextTurnEvent.NextTurnEnum.FERRY_BOAT.getNumber();
    private static final int FERRY_TRAIN = NavigationNextTurnEvent.NextTurnEnum.FERRY_TRAIN.getNumber();
    private static final int DESTINATION = NavigationNextTurnEvent.NextTurnEnum.DESTINATION.getNumber();

    //vehicle mode.
    private static final String ARGOX_363 = "363";
    private static final String BUV_376 = "376";
    private static final String DUV_598 = "598";

    //needed when useing array.
    private static final int HEAD = 1;
    private static final int TAIL = 67;
    private static final int ARRAYSIZE = 8;
    private static final int RANGE = 45;
    private static final int FIRST_RANGE = 68;
    private static final int LAST_RANGE = 360;
    private static final int NOTHING = -1;
    private static final int SCALE = 1000;

    private static TransformTbtInfo mTransformTbtInfo;
    private static Context mContext;

    private String mVehicle;
    private IpcNameOfArrow mIpcNameOfArrow;

    //hashMap of pictogram id.
    private Map<Integer, Integer> mGoForward  = new HashMap<>();
    private Map<Integer, Integer> mGoRight = new HashMap<>();
    private Map<Integer, Integer> mGoLeft = new HashMap<>();
    //array of loopRaod pictogram id.
    private int[] mLoopRoadRight;
    private int[] mLoopRoadLeft;

    //pictogram id of different car.
    private int[] mCar363Or376 = {60,76,72,71,62,61,75,74,28,10,72,71,72,71,0,58,15};
    private int[] mLoopRoadRight363Or376 = {25,21,23,19,24,22,26,73};
    private int[] mLoopRoadLeft363Or376 = {40,36,38,33,37,35,39,73};

    private int[] mCar598 = {66,9,4,3,2,1,6,5,28,10,12,11,8,7,0,67,27};
    private int[] mLoopRoadRight598 = {25,21,23,19,24,22,26,20};
    private int[] mLoopRoadLeft598 = {43,39,41,36,40,38,42,37};

    //information that needed by IPC.
    private int mInfoCode = 0;
    private String mTextInformation = null;
    private int mPictogramId = 0;
    private int mDistance = 0;
    private int mUnit = 0;
    private int mResolution = 0;
    private int mLastAnnouncement = 0;

    /**
    * setInfoCode.
    * @param infoCode infoCode.
    */
    public void setInfoCode(int infoCode) {
        mInfoCode = infoCode;
    }

    /**
    * getInfoCode.
    * @return infoCode.
    */
    public int getInfoCode() {
        return mInfoCode;
    }

    /**
    * setTextInformation.
    * @param textInformation textInformation.
    */
    public void setTextInformation(String textInformation) {
        mTextInformation = textInformation;
    }

    /**
    * getTextInformation.
    * @return textInformation.
    */
    public String getTextInformation() {
        return mTextInformation;
    }

    /**
    * setPictogramId.
    * @param pictogramId pictogramId.
    */
    public void setPictogramId(int pictogramId) {
        mPictogramId = pictogramId;
    }

    /**
    * getPicgramId.
    * @return pictogramId.
    */
    public int getPicgramId() {
        return mPictogramId;
    }

    /**
    * setDistance.
    * @param distance distance.
    */
    public void setDistance(int distance) {
        mDistance = distance;
    }

    /**
    * getDistance.
    * @return distance.
    */
    public int getDistance() {
        return mDistance;
    }

    /**
    * setUnit.
    * @param unit unit.
    */
    public void setUnit(int unit) {
        mUnit = unit;
    }

    /**
    * getUnit.
    * @return unit.
    */
    public int getUnit() {
        return mUnit;
    }

    /**
    * setResolution.
    * @param resolution resolution.
    */
    public void setResolution(int resolution) {
        mResolution = resolution;
    }

    /**
    * getResolution.
    * @return resolution.
    */
    public int getResolution() {
        return mResolution;
    }

    /**
    * setLastAnnouncement.
    * @param lastAnnouncement lastAnnouncement.
    */
    public void setLastAnnouncement(int lastAnnouncement) {
        mLastAnnouncement = lastAnnouncement;
    }

    /**
    * getLastAnnouncement.
    * @return lastAnnouncement.
    */
    public int getLastAnnouncement() {
        return mLastAnnouncement;
    }

    /**
    * Get instance of Transform.
    * @param context context.
    * @return TransformTbtInfo.
    */
    public static synchronized TransformTbtInfo getInstance(Context context) {
        if (mTransformTbtInfo == null) {
            mTransformTbtInfo = new TransformTbtInfo();
            mContext = context;
        }
        return mTransformTbtInfo;
    }

    /**
    *   init TransformTbtInfo.
    */
    public TransformTbtInfo() {
        LogUtil.info(TAG, "init of TransformTbtInfo");
        mVehicle = VehicleDataProvider.getInstance(mContext).getVehicleMode();
        LogUtil.info(TAG,"get Vehicl = " + mVehicle);
        setVehicle();
    }

    /**
    * this class for different car.
    * the attribute is corresponding to index of arrayCar according to one by one.
    * index of arrayLoopRoad means [1-67, 68-112, 113-157, 158-202, 203-247, 248-292, 293-337, 338-360]
    * index of arrayLoopRoad's unit is angle
    */
    class IpcNameOfArrow {
        int depart;
        int proceedStraight;
        int slightRight;
        int slightLeft;
        int fourWayGoRight;
        int fourWayGoLeft;
        int sharpRight;
        int sharpLeft;
        int uturnRight;
        int uturnLeft;
        int exitSlightRight;
        int exitSlightLeft;
        int keepRightAtFork;
        int keepLeftAtFork;
        int noGraphic;
        int takeFerry;
        int reachedDestination;

        //init car
        IpcNameOfArrow(int[] carMode, int[] loopRoadRight, int[] loopRoadLeft) {
            int index = 0;
            this.depart = carMode[index++];
            this.proceedStraight = carMode[index++];
            this.slightRight = carMode[index++];
            this.slightLeft = carMode[index++];
            this.fourWayGoRight = carMode[index++];
            this.fourWayGoLeft = carMode[index++];
            this.sharpRight = carMode[index++];
            this.sharpLeft = carMode[index++];
            this.uturnRight = carMode[index++];
            this.uturnLeft = carMode[index++];
            this.exitSlightRight = carMode[index++];
            this.exitSlightLeft = carMode[index++];
            this.keepRightAtFork = carMode[index++];
            this.keepLeftAtFork = carMode[index++];
            this.noGraphic = carMode[index++];
            this.takeFerry = carMode[index++];
            this.reachedDestination = carMode[index++];
            //init array of loopRoad
            mLoopRoadRight = loopRoadRight;
            mLoopRoadLeft = loopRoadLeft;
        }

    }

    private void setVehicle() {
        switch (mVehicle) {
            case ARGOX_363:
            case BUV_376:
                mIpcNameOfArrow = new IpcNameOfArrow(mCar363Or376, mLoopRoadRight363Or376, mLoopRoadLeft363Or376);
                LogUtil.info(TAG, "newIPCNameOfArrow of 363/376");
                initTbtData();
                break;
            case DUV_598:
                mIpcNameOfArrow = new IpcNameOfArrow(mCar598, mLoopRoadRight598, mLoopRoadLeft598);
                LogUtil.info(TAG, "newIPCNameOfArrow of 598");
                initTbtData();
                break;
            default :
                break;
        }
    }

    private void initTbtData() {
        initGoForwardData();
        initGoRightData();
        initGoLeftData();
    }

    private void initGoForwardData() {
        mGoForward.put(DEPART, mIpcNameOfArrow.depart);
        mGoForward.put(NAME_CHANGE, mIpcNameOfArrow.proceedStraight);
        mGoForward.put(STRAIGHT, mIpcNameOfArrow.proceedStraight);
        mGoForward.put(MERGE, mIpcNameOfArrow.noGraphic);
        mGoForward.put(FERRY_BOAT, mIpcNameOfArrow.takeFerry);
        mGoForward.put(FERRY_TRAIN, mIpcNameOfArrow.noGraphic);
        mGoForward.put(DESTINATION, mIpcNameOfArrow.reachedDestination);
    }
    private void initGoRightData() {
        mGoRight.put(SLIGHT_TURN, mIpcNameOfArrow.slightRight);
        mGoRight.put(TURN, mIpcNameOfArrow.fourWayGoRight);
        mGoRight.put(SHARP_TURN, mIpcNameOfArrow.sharpRight);
        mGoRight.put(U_TURN, mIpcNameOfArrow.uturnRight);
        mGoRight.put(ON_RAMP, mIpcNameOfArrow.exitSlightRight);
        mGoRight.put(OFF_RAMP, mIpcNameOfArrow.exitSlightRight);
        mGoRight.put(FORK, mIpcNameOfArrow.keepRightAtFork);
        mGoRight.put(ROUNDABOUT_ENTER, mIpcNameOfArrow.noGraphic);
        mGoRight.put(ROUNDABOUT_EXIT, mIpcNameOfArrow.noGraphic);
        mGoRight.put(MERGE, mIpcNameOfArrow.noGraphic);
        mGoRight.put(FERRY_BOAT, mIpcNameOfArrow.takeFerry);
        mGoRight.put(FERRY_TRAIN, mIpcNameOfArrow.noGraphic);
        mGoRight.put(DESTINATION, mIpcNameOfArrow.reachedDestination);
    }

    private void initGoLeftData() {
        mGoLeft.put(SLIGHT_TURN, mIpcNameOfArrow.slightLeft);
        mGoLeft.put(TURN, mIpcNameOfArrow.fourWayGoLeft);
        mGoLeft.put(SHARP_TURN, mIpcNameOfArrow.sharpLeft);
        mGoLeft.put(U_TURN, mIpcNameOfArrow.uturnLeft);
        mGoLeft.put(ON_RAMP, mIpcNameOfArrow.exitSlightLeft);
        mGoLeft.put(OFF_RAMP, mIpcNameOfArrow.exitSlightLeft);
        mGoLeft.put(FORK, mIpcNameOfArrow.keepLeftAtFork);
        mGoLeft.put(ROUNDABOUT_ENTER, mIpcNameOfArrow.noGraphic);
        mGoLeft.put(ROUNDABOUT_EXIT, mIpcNameOfArrow.noGraphic);
        mGoLeft.put(MERGE, mIpcNameOfArrow.noGraphic);
        mGoLeft.put(FERRY_BOAT, mIpcNameOfArrow.takeFerry);
        mGoLeft.put(FERRY_TRAIN, mIpcNameOfArrow.noGraphic);
        mGoLeft.put(DESTINATION, mIpcNameOfArrow.reachedDestination);
    }

    private void setLoopRoad(Map<Integer, Integer> loopRoad, int turnSide, int turnAngle) {

        int head = HEAD; //head of range
        int tail = TAIL; //tail of range
        int index = 0; //index of loopRoad's array

        switch (turnSide) {
            case UNSPECIFIED:
                break;
            case RIGHT:
                do {
                    loopRoad.put(ROUNDABOUT_ENTER_AND_EXIT,
                        (turnAngle >= head && turnAngle < tail) ? mLoopRoadRight[index] : NOTHING);
                    head += RANGE;
                    head = (head < FIRST_RANGE) ? FIRST_RANGE : head; //update head of range
                    tail += RANGE;
                    tail = (tail > LAST_RANGE) ? LAST_RANGE : tail; //update tail of range
                    index++;
                } while (loopRoad.get(ROUNDABOUT_ENTER_AND_EXIT) == NOTHING && index < ARRAYSIZE);
                break;
            case LEFT:
                do {
                    loopRoad.put(ROUNDABOUT_ENTER_AND_EXIT,
                        (turnAngle >= head && turnAngle < tail) ? mLoopRoadLeft[index] : NOTHING);
                    head += RANGE;
                    head = (head < FIRST_RANGE) ? FIRST_RANGE : head; //update head of range
                    tail += RANGE;
                    tail = (tail > LAST_RANGE) ? LAST_RANGE : tail; //update tail of range
                    index++;
                } while (loopRoad.get(ROUNDABOUT_ENTER_AND_EXIT) == NOTHING && index < ARRAYSIZE);
                break;
            default:
                break;
        }
    }

    /**
    * trasformOfNextTurn.
    * @param road road.
    * @param image image.
    * @param nextTurnInfo [turnSide, event, turnAngle, turnNumber]
    */
    public void trasformOfNextTurn(String road,byte[] image, int[] nextTurnInfo) {

        LogUtil.info(TAG, "transformation");
        switch (mVehicle) {
            case ARGOX_363:
            case BUV_376:
            case DUV_598:
                int index = 0;
                int turnSide = nextTurnInfo[index++];
                int event = nextTurnInfo[index++];
                int turnAngle = nextTurnInfo[index++];
                int turnNumber = nextTurnInfo[index++];

                setTextInformation(road);

                if (event == ROUNDABOUT_ENTER_AND_EXIT) {
                    Map<Integer, Integer> loopRoad = new HashMap<>();
                    setLoopRoad(loopRoad, turnSide, turnAngle);
                    setPictogramId(loopRoad.get(event));
                } else {
                    switch (turnSide) {
                        case UNSPECIFIED:
                            setPictogramId(mGoForward.get(event));
                            break;
                        case RIGHT:
                            setPictogramId(mGoRight.get(event));
                            break;
                        case LEFT:
                            setPictogramId(mGoLeft.get(event));
                            break;
                        default:
                            break;
                    }
                }
                break;
            default:

                break;
        }
    }

    /**
    * transformOfNextTurnDistance.
    * @param distanceMeters distanceMeters.
    * @param timeSeconds timeSeconds.
    * @param displayDistanceE3 displayDistanceE3.
    * @param displayDistanceUnit displayDistanceUnit.
    */
    public void transformOfNextTurnDistance(int distanceMeters,
                                            int timeSeconds, int displayDistanceE3, int displayDistanceUnit) {

        switch (mVehicle) {
            case ARGOX_363:
            case BUV_376:
            case DUV_598:
                setDistance(displayDistanceE3 / SCALE);
                if (mVehicle.equals(DUV_598)
                        || displayDistanceE3 == NavigationNextTurnDistanceEvent.DistanceUnits.KILOMETERS_P1.getNumber()
                        || displayDistanceE3 == NavigationNextTurnDistanceEvent.DistanceUnits.MILES_P1.getNumber()) {
                    setResolution(ZEROPOINTONE);
                } else {
                    setResolution(ONE);
                }
                setUnit(displayDistanceUnit);
                break;
            default:
                break;
        }
    }
}