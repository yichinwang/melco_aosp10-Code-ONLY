package com.mitsubishielectric.ahu.lib.ipcmanagerserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * @biref Class to store the phone status.
 */
public class PhoneStatus implements Parcelable {
    public static final Parcelable.Creator<PhoneStatus> CREATOR = new Parcelable.Creator<PhoneStatus>() {
        @Override
        public PhoneStatus createFromParcel(Parcel in) {
            return new PhoneStatus(in);
        }

        @Override
        public PhoneStatus[] newArray(int size) {
            return new PhoneStatus[size];
        }
    };

    /**
     * Instance to store the battery level.
     */
    private int mBatteryLevel;

    /**
     * Instance to store the connected phone id.
     */
    private int mConnectedPhoneId;

    /**
     * Instance to store favourite status.
     */
    private int mFavourite;

    /**
     * Instance to store network Id.
     */
    private int mNetworkId;

    /**
     * Instance to store power signal.
     */
    private int mPowerSignal;

    /**
     * @brief Parameter Constructor.
     * @param in Parcel Data.
     */
    protected PhoneStatus(Parcel in) {
        mBatteryLevel = in.readInt();
        mConnectedPhoneId = in.readInt();
        mFavourite = in.readInt();
        mNetworkId = in.readInt();
        mPowerSignal = in.readInt();
    }

    /**
     * @brief Default constructor
     */
    public PhoneStatus() {}

    /**
     * @brief Method to get battery level.
     */
    public int getBatteryLevel() {
        return mBatteryLevel;
    }

    /**
     * @brief Method to set battery level.
     * @param batteryLevel battery level to be set.
     */
    public void setBatteryLevel(int batteryLevel) {
        this.mBatteryLevel = batteryLevel;
    }

    /**
     * @brief Method to get connected phone id.
     */
    public int getConnectedPhoneId() {
        return mConnectedPhoneId;
    }

    /**
     * @brief Method to set connected phone id.
     * @param connectedPhoneId connected phone id to be set.
     */
    public void setConnectedPhoneId(int connectedPhoneId) {
        this.mConnectedPhoneId = connectedPhoneId;
    }

    /**
     * @brief Method to get favourite status.
     */
    public int getFavourite() {
        return mFavourite;
    }

    /**
     * @brief Method to set favourite status.
     * @param isFavourite favoutite status to be set.
     */
    public void setFavourite(int isFavourite) {
        this.mFavourite = isFavourite;
    }

    /**
     * @brief Method to get network id.
     */
    public int getNetworkId() {
        return mNetworkId;
    }

    /**
     * @brief Method to set network id.
     * @param networkId network Id to be set.
     */
    public void setNetworkId(int networkId) {
        this.mNetworkId = networkId;
    }

    /**
     * @brief Method to get power signal.
     */
    public int getPowerSignal() {
        return mPowerSignal;
    }

    /**
     * @brief Method to set network idpower signal.
     * @param powerSignal power signal to be set.
     */
    public void setPowerSignal(int powerSignal) {
        this.mPowerSignal = powerSignal;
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
        dest.writeInt(mBatteryLevel);
        dest.writeInt(mConnectedPhoneId);
        dest.writeInt(mFavourite);
        dest.writeInt(mNetworkId);
        dest.writeInt(mPowerSignal);
    }

    /**
     * @brief  Method to print string data object.
     */
    @Override
    public String toString() {
        return "" + mBatteryLevel + "," + mConnectedPhoneId + "," + mFavourite + ","
                + mNetworkId + "," + mPowerSignal;
    }
}
