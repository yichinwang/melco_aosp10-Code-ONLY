/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.fcausercomfortserviceinterface;

import com.fca.uconnect.managers.IUserComfortManager.CurrentMassageStatus;
import com.fca.uconnect.managers.IUserComfortManager.MassageControlStatus;
import com.fca.uconnect.managers.IUserComfortManager.MassageType;
import com.fca.uconnect.managers.IUserComfortManager.MassageIntensity;
import com.fca.uconnect.managers.IUserComfortManager.MassageControl;

import com.fca.uconnect.PropertyNotSupported;

import android.os.Parcelable;
import android.os.Parcel;

public final class ParcelCurrentMassageStatus implements CurrentMassageStatus, Parcelable {

    private MassageControlStatus mMassageControlStatus;
    private MassageType mMassageType;
    private MassageIntensity mMassageIntensity;
    private MassageControl mMassageControl;

    public ParcelCurrentMassageStatus() {  }

    private ParcelCurrentMassageStatus(Parcel in) {
        mMassageControlStatus = (MassageControlStatus) in.readSerializable();
        mMassageType = (MassageType) in.readSerializable();
        mMassageIntensity = (MassageIntensity) in.readSerializable();
        mMassageControl = (MassageControl) in.readSerializable();
    }

    @Override
    public void writeToParcel(Parcel out, int flags) {
        out.writeSerializable(mMassageControlStatus);
        out.writeSerializable(mMassageType);
        out.writeSerializable(mMassageIntensity);
        out.writeSerializable(mMassageControl);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Parcelable.Creator<ParcelCurrentMassageStatus> CREATOR
            = new Parcelable.Creator<ParcelCurrentMassageStatus>() {
        public ParcelCurrentMassageStatus createFromParcel(Parcel in) {
            return new ParcelCurrentMassageStatus(in);
        }

        public ParcelCurrentMassageStatus[] newArray(int size) {
            return new ParcelCurrentMassageStatus[size];
        }
    };

    @Override
    public MassageControlStatus getMassageControlStatus() throws PropertyNotSupported {
        // TODO: Remove when business logic is implemented
        if (true) throw new PropertyNotSupported();
        return mMassageControlStatus;
    }

    @Override
    public MassageType getMassageType() throws PropertyNotSupported {
        // TODO: Remove when business logic is implemented
        if (true) throw new PropertyNotSupported();
        return mMassageType;
    }

    @Override
    public MassageIntensity getMassageIntensity() throws PropertyNotSupported {
        // TODO: Remove when business logic is implemented
        if (true) throw new PropertyNotSupported();
        return mMassageIntensity;
    }

    @Override
    public MassageControl getMassageControl() throws PropertyNotSupported {
        // TODO: Remove when business logic is implemented
        if (true) throw new PropertyNotSupported();
        return mMassageControl;
    }

    public void setMassageControlStatus(MassageControlStatus massageControlStatus) {
        mMassageControlStatus = massageControlStatus;
    }

    public void setMassageType(MassageType massageType) {
        mMassageType = massageType;
    }

    public void setMassageIntensity(MassageIntensity massageIntensity) {
        mMassageIntensity = massageIntensity;
    }

    public void setMassageControl(MassageControl massageControl) {
        mMassageControl = massageControl;
    }
}
