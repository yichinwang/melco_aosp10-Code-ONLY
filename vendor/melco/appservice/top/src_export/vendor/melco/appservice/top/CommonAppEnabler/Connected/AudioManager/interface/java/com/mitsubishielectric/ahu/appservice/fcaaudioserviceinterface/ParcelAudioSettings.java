/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcaaudioserviceinterface;

import com.fca.uconnect.managers.IAudioManager.AudioSettings;

import com.fca.uconnect.PropertyNotSupported;

import android.os.Parcelable;
import android.os.Parcel;

public final class ParcelAudioSettings implements AudioSettings, Parcelable {

    private int mTone;
    private int mHighFreqEQSettings;
    private int mMidFreqEQSettings;
    private int mLowFreqEQSettings;
    private int mBalanceSettings;
    private int mFaderSettings;

    public ParcelAudioSettings() {  }

    private ParcelAudioSettings(Parcel in) {
        mTone = in.readInt();
        mHighFreqEQSettings = in.readInt();
        mMidFreqEQSettings = in.readInt();
        mLowFreqEQSettings = in.readInt();
        mBalanceSettings = in.readInt();
        mFaderSettings = in.readInt();
    }

    @Override
    public void writeToParcel(Parcel out, int flags) {
        out.writeInt(mTone);
        out.writeInt(mHighFreqEQSettings);
        out.writeInt(mMidFreqEQSettings);
        out.writeInt(mLowFreqEQSettings);
        out.writeInt(mBalanceSettings);
        out.writeInt(mFaderSettings);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Parcelable.Creator<ParcelAudioSettings> CREATOR
            = new Parcelable.Creator<ParcelAudioSettings>() {
        public ParcelAudioSettings createFromParcel(Parcel in) {
            return new ParcelAudioSettings(in);
        }

        public ParcelAudioSettings[] newArray(int size) {
            return new ParcelAudioSettings[size];
        }
    };

    @Override
    public int getHighFreqEQSettings() throws PropertyNotSupported {
        return mHighFreqEQSettings;
    }

    @Override
    public int getMidFreqEQSettings() throws PropertyNotSupported {
        return mMidFreqEQSettings;
    }

    @Override
    public int getLowFreqEQSettings() throws PropertyNotSupported {
        return mLowFreqEQSettings;
    }

    @Override
    public int getBalanceSettings() throws PropertyNotSupported {
        return mBalanceSettings;
    }

    @Override
    public int getFaderSettings() throws PropertyNotSupported {
        return mFaderSettings;
    }

    public void setTone(int tone) {
        mTone = tone;
    }

    public void setHighFreqEQSettings(int highFreqEQSettings) {
        mHighFreqEQSettings = highFreqEQSettings;
    }

    public void setMidFreqEQSettings(int midFreqEQSettings) {
        mMidFreqEQSettings = midFreqEQSettings;
    }

    public void setLowFreqEQSettings(int lowFreqEQSettings) {
        mLowFreqEQSettings = lowFreqEQSettings;
    }

    public void setBalanceSettings(int balanceSettings) {
        mBalanceSettings = balanceSettings;
    }

    public void setFaderSettings(int faderSettings) {
        mFaderSettings = faderSettings;
    }
}
