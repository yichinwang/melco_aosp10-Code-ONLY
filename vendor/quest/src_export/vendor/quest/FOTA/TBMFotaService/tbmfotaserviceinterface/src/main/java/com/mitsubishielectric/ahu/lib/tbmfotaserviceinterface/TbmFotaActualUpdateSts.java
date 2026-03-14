/**
 * @file TbmFotaActualUpdateSts
 * @brief Object class representing status of TBM update.
 * @copyright COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 * @author Nidheesh
 */
package com.mitsubishielectric.ahu.lib.tbmfotaserviceinterface;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Object class representing status of TBM update.
 */
public class TbmFotaActualUpdateSts implements Parcelable {

    /**
     * @brief status of TBM update
     */
    private boolean available;

    public boolean isAvailable() {
        return available;
    }

    public TbmFotaActualUpdateSts(boolean available) {
        this.available = available;
    }

    private TbmFotaActualUpdateSts(Parcel in) {
        available = in.readInt() == 1;
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeInt(available ? 1 : 0);
    }

    public static final Creator<TbmFotaActualUpdateSts> CREATOR =
            new Creator<TbmFotaActualUpdateSts>() {
                @Override
                public TbmFotaActualUpdateSts createFromParcel(Parcel in) {
                    return new TbmFotaActualUpdateSts(in);
                }

                @Override
                public TbmFotaActualUpdateSts[] newArray(int size) {
                    return new TbmFotaActualUpdateSts[size];
                }
            };

}
