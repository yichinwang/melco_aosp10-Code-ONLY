/*
 * COPYRIGHT (C) 2018-2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.fw.location;

import android.os.Parcel;
import android.os.Parcelable;

/**
 * Convergence levels of automatic calibration for inertial measurement
 * sensors.
 *
 * <p>InsCalibrationLevel android.location.Location#getExtras() extra
 * information is reported only if it is enabled with "gnss_ins_extras"
 * command by android.location.LocationManager#sendExtraCommand().</p>
 *
 * <pre>
 * Bundle gnssInsExtras = new Bundle();
 * // Enable InsCalibrationLevel report by extra Bundle
 * gnssInsExtras.putBoolean("calibration_level", true);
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
public final class InsCalibrationLevel implements Parcelable {
    /**
     * Convergence level of speed sensor (vehicle wheel pulse
     * aka VSP: vehicle speed pulse) calibration in the range [0, 100].
     */
    public byte speed;

    /**
     * Convergence level of gyroscope sensitivity calibration (left turn)
     * in the range [0, 100].
     */
    public byte gyroSensitivityL;

    /**
     * Convergence level of gyroscope sensitivity calibration (right turn)
     * in the range [0, 100].
     */
    public byte gyroSensitivityR;

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if ((obj == null) || (this.getClass() != obj.getClass())) {
            return false;
        }
        InsCalibrationLevel that = (InsCalibrationLevel)obj;
        return (speed == that.speed) &&
            (gyroSensitivityL == that.gyroSensitivityL) &&
            (gyroSensitivityR == that.gyroSensitivityR);
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(
            java.lang.Byte.hashCode(speed),
            java.lang.Byte.hashCode(gyroSensitivityL),
            java.lang.Byte.hashCode(gyroSensitivityR));
    }

    @Override
    public String toString() {
        return String.format(
            "{.speed=%d, .gyroSensitivityL=%d, .gyroSensitivityR=%d}",
            speed, gyroSensitivityL, gyroSensitivityR);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeByte(speed);
        dest.writeByte(gyroSensitivityL);
        dest.writeByte(gyroSensitivityR);
    }

    private void readFromParcel(Parcel source) {
        speed = source.readByte();
        gyroSensitivityL = source.readByte();
        gyroSensitivityR = source.readByte();
    }

    public static final Parcelable.Creator<InsCalibrationLevel> CREATOR =
        new Parcelable.Creator<InsCalibrationLevel>() {
            @Override
            public InsCalibrationLevel createFromParcel(Parcel source) {
                InsCalibrationLevel obj = new InsCalibrationLevel();
                obj.readFromParcel(source);
                return obj;
            }

            @Override
            public InsCalibrationLevel[] newArray(int size) {
                return new InsCalibrationLevel[size];
            }
        };
}
