package com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @biref Class to store the Turn by Turn Information details.
 */
public class TurnByTurnInformation implements Parcelable {

    public static final Parcelable.Creator<TurnByTurnInformation> CREATOR =
            new Parcelable.Creator<TurnByTurnInformation>() {
        @Override
        public TurnByTurnInformation createFromParcel(Parcel source) {
            return new TurnByTurnInformation(source);
        }

        @Override
        public TurnByTurnInformation[] newArray(int size) {
            return new TurnByTurnInformation[size];
        }
    };

    /**
     * Variable to store the value of direction by Pictogram Id
     */
    private int mPictogramId = 0;

    /**
     * Variable to store the value of Distance to turn
     */
    private int mDistance = 0;

    /**
     * Variable to store the value of unit
     */
    private int mUnit = 0;

    /**
     * Variable to store the value of resolution
     */
    private int mResolution = 0;

    /**
     * Variable to store the value of last announcement
     */
    private int mLastAnnouncement = 0;

    /**
     * Variable to store the value of last announcement
     */
    private int mTurnComplete = 0;

    /**
     * Variable to store the value of distance string
     */
    private String mDistanceText = "";

    /**
     * @param in Parcel Data.
     * @brief Parameter Constructor.
     */
    protected TurnByTurnInformation(Parcel in) {
        this.mPictogramId = in.readInt();
        this.mDistance = in.readInt();
        this.mUnit = in.readInt();
        this.mResolution = in.readInt();
        this.mLastAnnouncement = in.readInt();
        this.mTurnComplete = in.readInt();
        this.mDistanceText = in.readString();
    }

    /**
     * @breif Default constructor
     */
    public TurnByTurnInformation(int mPictogramId, int mDistance, int mUnit, int mResolution, int mLastAnnouncement) {
        this.mPictogramId = mPictogramId;
        this.mDistance = mDistance;
        this.mUnit = mUnit;
        this.mResolution = mResolution;
        this.mLastAnnouncement = mLastAnnouncement;
    }

    /**
     * @breif Default constructor
     */
    public TurnByTurnInformation() {
    }

    /**
     * @breif Default constructor
     */
    public TurnByTurnInformation(int mPictogramId, String mDistanceText, int mUnit,
                                 int mLastAnnouncement, int mTurnComplete) {
        this.mPictogramId = mPictogramId;
        this.mDistanceText = mDistanceText;
        this.mUnit = mUnit;
        this.mLastAnnouncement = mLastAnnouncement;
        this.mTurnComplete = mTurnComplete;
    }

    /**
     * @brief Method to get the pictogram id.
     */
    public int getPictogramId() {
        return mPictogramId;
    }

    /**
     * @param pictogramId Pictogram Id.
     * @brief Method to set the pictogram id.
     */
    public void setPictogramId(int pictogramId) {
        this.mPictogramId = pictogramId;
    }

    /**
     * @brief Method to get the distance.
     */
    public int getDistance() {
        return mDistance;
    }

    /**
     * @param distance Distance to turn.
     * @brief Method to set the distance.
     */
    public void setDistance(int distance) {
        this.mDistance = distance;
    }


    /**
     * @brief Method to get the unit.
     */
    public int getUnit() {
        return mUnit;
    }

    /**
     * @param unit Unit.
     * @brief Method to set the unit.
     */
    public void setUnit(int unit) {
        this.mUnit = unit;
    }

    /**
     * @brief Method to get the resolution.
     */
    public int getResolution() {
        return mResolution;
    }

    /**
     * @param resolution Resolution.
     * @brief Method to set the resolution.
     */
    public void setResolution(int resolution) {
        this.mResolution = resolution;
    }

    /**
     * @brief Method to get the last announcement details.
     */
    public int getLastAnnouncement() {
        return mLastAnnouncement;
    }

    /**
     * @param lastAnnouncement Last Announcement.
     * @brief Method to set the last announcement.
     */
    public void setLastAnnouncement(int lastAnnouncement) {
        this.mLastAnnouncement = lastAnnouncement;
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
     * @brief Parcelable object description
     * @return length of the description.
     */
    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief  Method to write data in parcelable object.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(this.mPictogramId);
        dest.writeInt(this.mDistance);
        dest.writeInt(this.mUnit);
        dest.writeInt(this.mResolution);
        dest.writeInt(this.mLastAnnouncement);
        dest.writeInt(this.mTurnComplete);
        dest.writeString(this.mDistanceText);
    }

    /**
     * @brief Method to print string data object.
     */
    @Override
    public String toString() {
        return mPictogramId + "," + mDistance + "," + mUnit + ","
                + mResolution + "," + mLastAnnouncement + ","  + mTurnComplete + "," + mDistanceText;
    }
}
