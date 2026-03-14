/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.lib.epm;

import android.os.Parcel;
import android.os.Parcelable;

/** Implements a response which contains firmware version */
public class FwVersionResponse implements Parcelable {
    private String mMainVersion;
    private String mConfigurationVersion;

    /**
     * Set a firmware main version
     *
     * @param mainVersion firmware main version
     */
    public void setMainVersion(String mainVersion) {
        mMainVersion = mainVersion;
    }

    /**
     * Set a firmware configuration version
     *
     * @param configurationVersion firmware configuration version
     */
    public void setConfigurationVersion(String configurationVersion) {
        mConfigurationVersion = configurationVersion;
    }

    /**
     * Get a firmware main version
     *
     * @return firmware main version
     */
    public String getMainVersion() {
        return mMainVersion;
    }

    /**
     * Get a firmware configuration version
     *
     * @return firmware configuration version
     */
    public String getConfigurationVersion() {
        return mConfigurationVersion;
    }

    public static final Parcelable.Creator<FwVersionResponse> CREATOR =
            new Parcelable.Creator<FwVersionResponse>() {
                @Override
                public FwVersionResponse createFromParcel(Parcel source) {
                    FwVersionResponse fwVersionResponse = new FwVersionResponse();
                    fwVersionResponse.setMainVersion(source.readString());
                    fwVersionResponse.setConfigurationVersion(source.readString());
                    return fwVersionResponse;
                }

                @Override
                public FwVersionResponse[] newArray(int size) {
                    return new FwVersionResponse[size];
                }
            };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mMainVersion);
        dest.writeString(mConfigurationVersion);
    }

    public void readFromParcel(Parcel dest) {
        mMainVersion = dest.readString();
        mConfigurationVersion = dest.readString();
    }
}
