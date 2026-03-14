/**
 * @file        FCAProfile.java
 * @brief       FCAProfile class defines cloud account properties.
 * @copyright   COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Jesto.
 */

package com.mitsubishielectric.ahu.lib.personalaccountserviceinterface;

import android.net.Uri;
import android.os.Parcel;
import android.os.Parcelable;

public class FCAProfile implements Parcelable {

    /**
     * @brief Interface that must be implemented and provided as a public CREATOR
     *        field that generates instances of your Parcelable class from a Parcel.
     */
    public static final Creator<FCAProfile> CREATOR = new
            Creator<FCAProfile>() {
                @Override
                public FCAProfile createFromParcel(Parcel in) {
                    return new FCAProfile(in);
                }

                @Override
                public FCAProfile[] newArray(int size) {
                    return new FCAProfile[size];
                }
            };


    /**
     * Variable to store account id
     */
    private String ProfileID;

    /**
     * Variable to store account name
     */
    private String UserName;

    /**
     * Variable to store account avatar uri
     */
    private Uri AvatarURI;

    /**
     * @brief Default constructor.
     */
    public FCAProfile() {
    }

    public String getProfileId() {
        return ProfileID;
    }

    public void setProfileId(String mProfileId) {
        this.ProfileID = mProfileId;
    }

    public String getUserName() {
        return UserName;
    }

    public void setUserName(String mUserName) {
        this.UserName = mUserName;
    }

    public Uri getAvatarUri() {
        return AvatarURI;
    }

    public void setAvatarUri(Uri mAvatarUri) {
        this.AvatarURI = mAvatarUri;
    }

    /**
     * @brief Parameterized constructor.
     * @param in: Parcel type.
     */
    protected FCAProfile(Parcel in) {
       ProfileID = in.readString();
       UserName = in.readString();
       AvatarURI = (Uri) in.readValue(Uri.class.getClassLoader());
    }

    @Override
    public int describeContents() {
        return 0;
    }

    /**
     * @brief Overridden method for writing data to parcel.
     * @param dest: parcel type.
     * @param flags: int type.
     */
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(ProfileID);
        dest.writeString(UserName);
        dest.writeValue(AvatarURI);

    }

}
