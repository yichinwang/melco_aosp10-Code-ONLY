package com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.navigation;

import com.mitsubishielectric.ahu.appservice.ipcmanagerservice.data.common.IpcRequestData;
import com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface.TurnByTurnInformation;

/**
 * @breif Class to provider the Turn By Turn Information details.
 */
public class TurnByTurnInfoMessage extends IpcRequestData {

    /**
     * Variable to store the info code
     */
    private int mInfoCode;

    /**
     * Variable to store the information of road/street name
     */
    private String mTextualInformation;

    /**
     * Variable to store the value of direction by Pictogram Id
     */
    private int mPictogramId;

    /**
     * Variable to store the value of Distance to turn
     */
    private int mDistance;

    /**
     * Variable to store the value of unit
     */
    private int mUnit;

    /**
     * Variable to store the value of resolution
     */
    private int mResolution;

    /**
     * Variable to store the value of last announcement
     */
    private int mLastAnnouncement;

    /**
     * Variable to store the value of turn complete
     */
    private int mTurnComplete;

    /**
     * Variable to store the value of distance string
     */
    private String mDistanceText;

    /**
     * @brief Cnstructor of the class.
     * @param infoCode : Info code from the Navigation service
     * @param textualInformation : Information of road/street name.
     * @param turnByTurnInformation : Turn by Turn informaton details.
     */
    public TurnByTurnInfoMessage(int infoCode, String textualInformation, TurnByTurnInformation turnByTurnInformation) {
        this.mInfoCode = infoCode;
        this.mTextualInformation = textualInformation;
        this.mPictogramId = turnByTurnInformation.getPictogramId();
        this.mDistance = turnByTurnInformation.getDistance();
        this.mUnit = turnByTurnInformation.getUnit();
        this.mResolution = turnByTurnInformation.getResolution();
        this.mLastAnnouncement = turnByTurnInformation.getLastAnnouncement();
        this.mTurnComplete = turnByTurnInformation.getTurnComplete();
        this.mDistanceText = turnByTurnInformation.getDistanceText();
    }

    /**
     * @brief Method to get the info code.
     */
    public int getInfoCode() {
        return mInfoCode;
    }

    /**
     * @brief Method to get road/street Name.
     */
    public String getTextualInformation() {
        return mTextualInformation;
    }

    /**
     * @brief Method to get the pictogram id for directional details
     */
    public int getPictogramId() {
        return mPictogramId;
    }

    /**
     * @brief Method to get distance to turn.
     */
    public int getDistance() {
        return mDistance;
    }

    /**
     * @brief Method to get the unit.
     */
    public int getUnit() {
        return mUnit;
    }

    /**
     * @brief Method to get the resolution.
     */
    public int getResolution() {
        return mResolution;
    }

    /**
     * @brief Method to get the last announcement.
     */
    public int getLastAnnouncement() {
        return mLastAnnouncement;
    }


    public int getTurnComplete() {
        return mTurnComplete;
    }

    public void setTurnComplete(int mTurnComplete) {
        this.mTurnComplete = mTurnComplete;
    }

    public String getDistanceText() {
        return mDistanceText;
    }

    public void setDistanceText(String mDistanceText) {
        this.mDistanceText = mDistanceText;
    }

    /**
     * @brief  Method to print string data object.
     */
    @Override
    public String toString() {
        return  mTextualInformation + "," + mPictogramId + "," + mDistance
                + "," + mUnit + "," + mResolution + "," + mLastAnnouncement;
    }
}
