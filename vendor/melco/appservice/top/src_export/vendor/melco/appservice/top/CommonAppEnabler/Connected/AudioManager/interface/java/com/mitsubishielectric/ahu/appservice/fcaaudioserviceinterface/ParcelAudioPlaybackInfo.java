/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface;

import com.fca.uconnect.managers.IAudioManager.AudioPlaybackInfo;
import com.fca.uconnect.managers.IAudioManager.AudioPlaybackState;

import com.fca.uconnect.PropertyNotSupported;

import android.os.Parcelable;
import android.os.Parcel;

public final class ParcelAudioPlaybackInfo implements AudioPlaybackInfo, Parcelable {

    private AudioPlaybackState mAudioPlaybackStatus;
    private String mAudioMetadata;

    public ParcelAudioPlaybackInfo() {  }

    private ParcelAudioPlaybackInfo(Parcel in) {
        mAudioPlaybackStatus = (AudioPlaybackState) in.readSerializable();
        mAudioMetadata = in.readString();
    }

    @Override
    public void writeToParcel(Parcel out, int flags) {
        out.writeSerializable(mAudioPlaybackStatus);
        out.writeString(mAudioMetadata);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Parcelable.Creator<ParcelAudioPlaybackInfo> CREATOR
            = new Parcelable.Creator<ParcelAudioPlaybackInfo>() {
        public ParcelAudioPlaybackInfo createFromParcel(Parcel in) {
            return new ParcelAudioPlaybackInfo(in);
        }

        public ParcelAudioPlaybackInfo[] newArray(int size) {
            return new ParcelAudioPlaybackInfo[size];
        }
    };

    @Override
    public AudioPlaybackState getAudioPlaybackStatus() throws PropertyNotSupported {
        return mAudioPlaybackStatus;
    }

    @Override
    public String getAudioMetadata() throws PropertyNotSupported {
        return mAudioMetadata;
    }

    public void setAudioPlaybackStatus(AudioPlaybackState audioPlaybackState) {
        mAudioPlaybackStatus = audioPlaybackState;
    }

    public void setAudioMetadata(String audioMetadata) {
        mAudioMetadata = audioMetadata;
    }
}
