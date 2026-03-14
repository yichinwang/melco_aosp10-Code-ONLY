///////////////////////////////////////////////////////////////////////////////
/// COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
/// ALL RIGHTS RESERVED
///////////////////////////////////////////////////////////////////////////////
/// @file    TbtInfo.java
/// @brief   TbtInfo.
/// @details TbtInfo
/// @version 1.0
/// @author  yinyn
/// @date    2019-03-19
///////////////////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                        NAME                  DESCRIPTION
/// 2020-10-13                  xinying               Create.
//////////////////////////////////////////////////////////////////////////////

package com.mitsubishielectric.ahu.appservice.smartprojection.carlife.connectivity.adapter;

public class TbtInfo {
    String roadName;
    int action;
    int nextTurn;
    int totalDistance;
    int remainDistance;
    int time;

    /**
     * get RoadName.
     * @return the roadName
     */
    public String getRoadName() {
        return roadName;
    }

    /**
     * set RoadName.
     * @param roadName the roadName to set
     */
    public void setRoadName(String roadName) {
        this.roadName = roadName;
    }

    /**
     * return action.
     * @return the action
     */
    public int getAction() {
        return action;
    }

    /**
     * set action.
     * @param action the action to set
     */
    public void setAction(int action) {
        this.action = action;
    }

    /**
     * return nextTurn.
     * @return the nextTurn
     */
    public int getNextTurn() {
        return nextTurn;
    }

    /**
     * set nextTurn.
     * @param nextTurn the nextTurn to set
     */
    public void setNextTurn(int nextTurn) {
        this.nextTurn = nextTurn;
    }

    /**
     * return totalDistance.
     * @return the totalDistance
     */
    public int getTotalDistance() {
        return totalDistance;
    }

    /**
     * set totalDistance.
     * @param totalDistance the totalDistance to set
     */
    public void setTotalDistance(int totalDistance) {
        this.totalDistance = totalDistance;
    }

    /**
     * return remainDistance.
     * @return the remainDistance
     */
    public int getRemainDistance() {
        return remainDistance;
    }

    /**
     * set remainDistance.
     * @param remainDistance the remainDistance to set
     */
    public void setRemainDistance(int remainDistance) {
        this.remainDistance = remainDistance;
    }

    /**
     * return Time.
     * @return the time
     */
    public int getTime() {
        return time;
    }

    /**
     * set time.
     * @param time the time to set
     */
    public void setTime(int time) {
        this.time = time;
    }
}