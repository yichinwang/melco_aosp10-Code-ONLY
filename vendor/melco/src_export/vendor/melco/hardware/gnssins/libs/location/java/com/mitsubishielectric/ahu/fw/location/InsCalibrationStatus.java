/*
 * COPYRIGHT (C) 2018-2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.fw.location;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Status of automatic calibration for inertial measurement sensors.
 *
 * <p>InsCalibrationStatus android.location.Location#getExtras() extra
 * information is reported only if it is enabled with "gnss_ins_extras"
 * command by android.location.LocationManager#sendExtraCommand().</p>
 *
 * <pre>
 * Bundle gnssInsExtras = new Bundle();
 * // Enable InsCalibrationStatus report by extra Bundle
 * gnssInsExtras.putBoolean("calibration_status", true);
 * // "gnss_ins_extras" command against the fused location provider
 * locationManager.sendExtraCommand("fused", "gnss_ins_extras", gnssInsExtras);
 * ..
 * // Disable all reports enabled by above
 * locationManager.sendExtraCommand("fused", "gnss_ins_extras", null);
 * </pre>
 *
 * @see android.location.LocationManager#sendExtraCommand
 * @see android.Manifest.permission.ACCESS_LOCATION_EXTRA_COMMANDS
 */
public final class InsCalibrationStatus implements Parcelable {
    /**
     * Speed sensor (vehicle wheel pulse aka VSP: vehicle speed pulse)
     * calibration scale factor.
     */
    public float speedScaleFactor;

    /**
     * Gyroscope sensitivity (left turn).
     */
    public float gyroSensitivityCoeffL;

    /**
     * Gyroscope sensitivity (right turn).
     */
    public float gyroSensitivityCoeffR;

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if ((obj == null) || (getClass() != obj.getClass())) {
            return false;
        }
        InsCalibrationStatus that = (InsCalibrationStatus)obj;
        return (speedScaleFactor == that.speedScaleFactor) &&
            (gyroSensitivityCoeffL == that.gyroSensitivityCoeffL) &&
            (gyroSensitivityCoeffR == that.gyroSensitivityCoeffR);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(
            java.lang.Float.hashCode(speedScaleFactor),
            java.lang.Float.hashCode(gyroSensitivityCoeffL),
            java.lang.Float.hashCode(gyroSensitivityCoeffR));
    }

    @Override
    public String toString() {
        return String.format(
            "{.speedScaleFactor=%f, .gyroSensitivityCoeffL=%f, .gyroSensitivityCoeffR=%f}",
            speedScaleFactor, gyroSensitivityCoeffL, gyroSensitivityCoeffR);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeFloat(speedScaleFactor);
        dest.writeFloat(gyroSensitivityCoeffL);
        dest.writeFloat(gyroSensitivityCoeffR);
    }

    private void readFromParcel(Parcel source) {
        speedScaleFactor = source.readFloat();
        gyroSensitivityCoeffL = source.readFloat();
        gyroSensitivityCoeffR = source.readFloat();
    }

    public static final Parcelable.Creator<InsCalibrationStatus> CREATOR =
        new Parcelable.Creator<InsCalibrationStatus>() {
            @Override
            public InsCalibrationStatus createFromParcel(Parcel source) {
                InsCalibrationStatus obj = new InsCalibrationStatus();
                obj.readFromParcel(source);
                return obj;
            }

            @Override
            public InsCalibrationStatus[] newArray(int size) {
                return new InsCalibrationStatus[size];
            }
        };
}
