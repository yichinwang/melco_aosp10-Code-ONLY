package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;

/**
 * @breif Class to provider the Lane Guidance details.
 */
public class LaneGuidanceMessage extends IpcRequestData {

    /**
     * Variable to store the Lane Guidance
     */
    private boolean[]  mLaneGuidanceList;


    /**
     * @param laneGuidanceList : List of lane guidance information
     * @brief Cnstructor of the class.
     */
    public LaneGuidanceMessage(boolean[] laneGuidanceList) {
        if (laneGuidanceList != null) {
            this.mLaneGuidanceList = laneGuidanceList.clone();
        } else {
            this.mLaneGuidanceList = null;
        }
    }

    /**
     * @brief Method to get the lane guidance.
     */
    public boolean[] getLaneGuidanceList() {
        boolean[] returnValue = null;
        if (mLaneGuidanceList != null) {
            returnValue =  mLaneGuidanceList.clone();
        }
        return returnValue;
    }

    /**
     * @brief  Method to print string data object.
     */
    @Override
    public String toString() {
        return "Lane Guidance" + mLaneGuidanceList;
    }
}
