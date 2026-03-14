/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.fcaprofileserviceinterface;

import com.fca.uconnect.managers.IProfilesManager.FCAProfile;

import android.os.Parcel;
import android.os.Parcelable;
import java.net.URI;

public final class ParselFCAProfile implements Parcelable, FCAProfile {

    private String mProfileID;
    private String mUsername;
    private URI mAvatarURI;

    @Override
    public String getProfileID() {
        return mProfileID;
    }

    @Override
    public String getUsername() {
        return mUsername;
    }

    @Override
    public URI getAvatarURI() {
        return mAvatarURI;
    }

    public ParselFCAProfile() {
    }

    public ParselFCAProfile(String profileID, String Username, URI AvatarURI) {
        mProfileID = profileID;
        mUsername = Username;
        mAvatarURI = AvatarURI;
    }

    private ParselFCAProfile(Parcel in) {
        readFromParcel(in);
    }

    public void writeToParcel(Parcel out, int flags) {
        out.writeString(mProfileID);
        out.writeString(mUsername);
        out.writeString(mAvatarURI.toString());
    }

    public void readFromParcel(Parcel in) {
        mProfileID = in.readString();
        mUsername = in.readString();
        mAvatarURI = URI.create(in.readString());
    }

    public static final Parcelable.Creator<ParselFCAProfile> CREATOR = new Parcelable.Creator<ParselFCAProfile>() {
        public ParselFCAProfile createFromParcel(Parcel in) {
            return new ParselFCAProfile(in);
        }

        public ParselFCAProfile[] newArray(int size) {
            return new ParselFCAProfile[size];
        }
    };

    public int describeContents() {
        return 0;
    }
}
