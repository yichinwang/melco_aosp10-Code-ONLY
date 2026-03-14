/*
 * COPYRIGHT (C) 2018-2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.fw.location.provider;

import android.location.Location;
import android.os.Bundle;
import android.os.Handler;
import android.os.IHwBinder;
import android.os.RemoteException;
import android.util.Log;

import android.hardware.gnss.V1_0.GnssLocation;
import android.hardware.gnss.V1_0.GnssLocationFlags;
import vendor.mitsubishielectric.ahu.hardware.gnss.V1_0.GnssInsLocation;
import vendor.mitsubishielectric.ahu.hardware.gnss.V1_0.GnssInsLocationFlags;
import vendor.mitsubishielectric.ahu.hardware.gnss.V1_0.IGnssIns;
import vendor.mitsubishielectric.ahu.hardware.gnss.V1_0.IGnssInsCallback;
import vendor.mitsubishielectric.ahu.hardware.gnss.V1_0.NmeaGgaFixQuality;
import vendor.mitsubishielectric.ahu.hardware.gnss.V1_0.NmeaRmcStatus;

import java.util.NoSuchElementException;

import com.mitsubishielectric.ahu.fw.location.GnssInsExtras;
import com.mitsubishielectric.ahu.fw.location.NmeaGga;
import com.mitsubishielectric.ahu.fw.location.NmeaRmc;
import com.mitsubishielectric.ahu.fw.location.InsCalibrationLevel;
import com.mitsubishielectric.ahu.fw.location.InsCalibrationStatus;

/**
 * GNSS positioning with GNSS/INS extension.
 */
public class Gnss {
    private static final String TAG = "Melco:FusedLocation";

    /**
     * GnssInsLocation message.
     */
    public static final int MSG_SERVICE_DIED = 1;
    public static final int MSG_INS_LOCATION = 2;

    /**
     * GNSS/INS extra report flags.
     *
     * @see vendor.mitsubishielectric.ahu.hardware.gnss.V1_0.GnssInsLocationFlags
     */
    // public static final int INS_EXTRAS_HEADING_BIT = 1 << 0;
    // public static final int INS_EXTRAS_NMEA_GGA_FIX_QUALITY_BIT = 1 << 1;
    // public static final int INS_EXTRAS_NMEA_RMC_STATUS_BIT = 1 << 2;
    public static final int INS_EXTRAS_CALIBRATION_LEVEL_BIT = 1 << 3;
    public static final int INS_EXTRAS_CALIBRATION_STATUS_BIT = 1 << 4;

    private android.hardware.gnss.V1_0.IGnss mGnss;
    private IGnssIns mGnssIns;
    private final long mCookie = System.identityHashCode(this);

    /**
     * Connect to the GNSS positioning extension.
     *
     * @param handler a handler to receive GNSS/INS messages.
     */
    public Gnss(Handler handler) {
        mGnss = getGnssService(newDeathRecipient(handler), 0);
        if (mGnss == null) {
            return;
        }

        try {
            IGnssIns gnssIns = getExtensionGnssIns();
            if (gnssIns == null) {
                mGnssIns = null;
                return;
            }

            IGnssInsCallback.Stub callback = newIGnssInsCallback(handler);
            if (!gnssIns.setGnssInsCallback(callback, mCookie)) {
                Log.e(TAG, "IGnssIns#setGnssInsCallback returns false");
                mGnssIns = null;
                return;
            }

            mGnssIns = gnssIns;
        } catch (RemoteException e) {
            Log.e(TAG, "Gnss#Gnss:" + e);
        }
    }

    /**
     * Wrapper to retrieve IGnss HIDL service.
     *
     * @param deathRecipient death recipient implementation.
     * @param deathCookie identifier for IGnss death recipient.
     * @return IGnss interface, or null if the service is not available.
     */
    protected android.hardware.gnss.V1_0.IGnss getGnssService(IHwBinder.DeathRecipient deathRecipient, long deathCookie) {
        try {
            android.hardware.gnss.V1_0.IGnss gnss =
                android.hardware.gnss.V1_0.IGnss.getService(true /* retry */);
            if (gnss == null) {
                Log.e(TAG, "android.hardware.gnss.V1_0.IGnss#getService: returns null");
                return null;
            }
            gnss.linkToDeath(deathRecipient, deathCookie);
            return gnss;
        } catch (RemoteException e) {
            Log.e(TAG, "Gnss#getGnssService: " + e);
        } catch (NoSuchElementException e) {
            Log.e(TAG, "android.hardware.gnss.V1_0.IGnss#getService: not found: " + e);
        }
        return null;
    }

    /**
     * Wrapper to retrieve IGnssIns extension.
     *
     * @return IGnssIns interface, or null if the extension is not available.
     */
    protected IGnssIns getExtensionGnssIns() {
        IGnssIns gnssIns = getExtensionGnssInsV20();
        if (gnssIns == null) {
            gnssIns = getExtensionGnssInsV10();
        }
        return gnssIns;
    }

    /**
     * Wrapper to retrieve IGnssIns extension.
     *
     * @return IGnssIns interface, or null if the extension is not available.
     */
    protected IGnssIns getExtensionGnssInsV10() {
        try {
            vendor.mitsubishielectric.ahu.hardware.gnss.V1_0.IGnss gnss =
                vendor.mitsubishielectric.ahu.hardware.gnss.V1_0.IGnss.getService();
            if (gnss == null) {
                Log.w(TAG, "vendor.mitsubishielectric.ahu.hardware.gnss.V1_0.IGnss#getService: returns null");
                return null;
            }
            return gnss.getExtensionGnssIns();
        } catch (RemoteException e) {
            Log.e(TAG, "Gnss#getExtensionGnssInsV10: " + e);
        } catch (NoSuchElementException e) {
            Log.w(TAG, "vendor.mitsubishielectric.ahu.hardware.gnss.V1_0.IGnss#getService: not found: " + e);
        }
        return null;
    }

    /**
     * Wrapper to retrieve IGnssIns extension.
     *
     * @return IGnssIns interface, or null if the extension is not available.
     */
    protected IGnssIns getExtensionGnssInsV20() {
        try {
            vendor.mitsubishielectric.ahu.hardware.gnss.V2_0.IGnss gnss =
                vendor.mitsubishielectric.ahu.hardware.gnss.V2_0.IGnss.getService();
            if (gnss == null) {
                Log.w(TAG, "vendor.mitsubishielectric.ahu.hardware.gnss.V2_0.IGnss#getService: returns null");
                return null;
            }
            return gnss.getExtensionGnssIns();
        } catch (RemoteException e) {
            Log.e(TAG, "Gnss#getExtensionGnssInsV20: " + e);
        } catch (NoSuchElementException e) {
            Log.w(TAG, "vendor.mitsubishielectric.ahu.hardware.gnss.V2_0.IGnss#getService: not found: " + e);
        }
        return null;
    }

    /**
     * Instantiate IHwBinder.DeathRecipient for IGnss service.
     *
     * @return IHwBinder.DeathRecipient implementation.
     */
    protected IHwBinder.DeathRecipient newDeathRecipient(Handler handler) {
        return new IHwBinder.DeathRecipient() {
            private Handler mHandler = null;

            public IHwBinder.DeathRecipient init(Handler handler) {
                this.mHandler = handler;
                return this;
            }

            @Override
            public void serviceDied(long cookie) {
                if (this.mHandler == null) {
                    return;
                }
                this.mHandler
                    .obtainMessage(MSG_SERVICE_DIED)
                    .sendToTarget();
            }
        }.init(handler);
    }

    /**
     * Instantiate IGnssInsCallback for IGnssIns service.
     *
     * @return IGnssInsCallback.Stub implementation.
     */
    protected IGnssInsCallback.Stub newIGnssInsCallback(Handler handler) {
        return new IGnssInsCallback.Stub() {
            private Handler mHandler = null;

            public IGnssInsCallback.Stub init(Handler handler) {
                this.mHandler = handler;
                return this;
            }

            @Override
            public void gnssInsLocationCb(
                    long cookie, GnssInsLocation gnssInsLocation) throws RemoteException {
                if (this.mHandler == null) {
                    return;
                }
                this.mHandler
                    .obtainMessage(MSG_INS_LOCATION, gnssInsLocation)
                    .sendToTarget();
            }
        }.init(handler);
    }

    /**
     * Returns if GNSS/INS positioning message is available.
     *
     * @return true if available, failse otherwise.
     */
    public boolean isAvailable() {
        return (mGnssIns != null);
    }

    /**
     * Apply GnssInsLocation to android.location.Location.
     *
     * @param location Location instance.
     * @param gnssInsLocation GnssInsLocation to be applied.
     *
     * @return Location that the given GnssInsLocation is applied.
     */
    public static Location applyLocation(Location location, GnssInsLocation gnssInsLocation) {
        if (location == null) {
            Log.e(TAG, "Gnss#applyLocation: location == null");
            return location;
        }

        if (gnssInsLocation == null) {
            Log.e(TAG, "Gnss#applyLocation: gnssInsLocation == null");
            return location;
        }

        GnssLocation gnssLocation = gnssInsLocation.base;

        location.setTime(gnssLocation.timestamp);

        short flags = gnssLocation.gnssLocationFlags;
        if ((flags & GnssLocationFlags.HAS_LAT_LONG) == GnssLocationFlags.HAS_LAT_LONG) {
            location.setLatitude(gnssLocation.latitudeDegrees);
            location.setLongitude(gnssLocation.longitudeDegrees);
        }
        if ((flags & GnssLocationFlags.HAS_ALTITUDE) == GnssLocationFlags.HAS_ALTITUDE) {
            location.setAltitude(gnssLocation.altitudeMeters);
        }
        if ((flags & GnssLocationFlags.HAS_SPEED) == GnssLocationFlags.HAS_SPEED) {
            location.setSpeed(gnssLocation.speedMetersPerSec);
        }
        if ((flags & GnssLocationFlags.HAS_BEARING) == GnssLocationFlags.HAS_BEARING) {
            location.setBearing(gnssLocation.bearingDegrees);
        }
        if ((flags & GnssLocationFlags.HAS_HORIZONTAL_ACCURACY) == GnssLocationFlags.HAS_HORIZONTAL_ACCURACY) {
            location.setAccuracy(gnssLocation.horizontalAccuracyMeters);
        }
        if ((flags & GnssLocationFlags.HAS_VERTICAL_ACCURACY) == GnssLocationFlags.HAS_VERTICAL_ACCURACY) {
            location.setVerticalAccuracyMeters(gnssLocation.verticalAccuracyMeters);
        }
        if ((flags & GnssLocationFlags.HAS_SPEED_ACCURACY) == GnssLocationFlags.HAS_SPEED_ACCURACY) {
            location.setSpeedAccuracyMetersPerSecond(gnssLocation.speedAccuracyMetersPerSecond);
        }
        if ((flags & GnssLocationFlags.HAS_BEARING_ACCURACY) == GnssLocationFlags.HAS_BEARING_ACCURACY) {
            location.setBearingAccuracyDegrees(gnssLocation.bearingAccuracyDegrees);
        }

        return location;
    }

    /**
     * Apply GnssInsLocation to android.os.Bundle location extras.
     *
     * @param extras Location extras Bundle.
     * @param gnssInsLocation GnssInsLocation to be applied.
     * @param extraFlags Option flags.
     *
     * @return Bundle that the given GnssInsLocation is applied.
     */
    public static Bundle applyExtras(Bundle extras, GnssInsLocation gnssInsLocation, int extraFlags) {
        if (extras == null) {
            Log.e(TAG, "Gnss#applyExtras: extras == null");
            return extras;
        }

        if (gnssInsLocation == null) {
            Log.e(TAG, "Gnss#applyExtras: gnssInsLocation == null");
            return extras;
        }

        short flags = gnssInsLocation.flags;

        if ((flags & GnssInsLocationFlags.HAS_HEADING) == 0) {
            extras.remove(GnssInsExtras.EXTRA_VEHICLE_HEADING_DEGREES);
        } else {
            // Bundle#getFloat() zero (== 0.0f) means that
            // no mapping of the desired type exists for the given key.
            float heading = gnssInsLocation.headingDegrees;
            if (heading == 0.0f) {
                heading = 360.0f;
            }
            extras.putFloat(GnssInsExtras.EXTRA_VEHICLE_HEADING_DEGREES, heading);
        }

        if ((flags & GnssInsLocationFlags.HAS_NMEA_GGA_FIX_QUALITY) == 0) {
            extras.remove(GnssInsExtras.EXTRA_NMEA_GGA_FIX_QUALITY);
        } else {
            // Bundle#getInt() zero (== NmeaGgaFixQuality.NONE) means that
            // no mapping of the desired type exists for the given key.
            byte nmeaGgaFixQuality = gnssInsLocation.nmeaGgaFixQuality;
            if (nmeaGgaFixQuality == 0) {
                nmeaGgaFixQuality = NmeaGga.FIX_QUALITY_INVALID;
            }
            extras.putInt(GnssInsExtras.EXTRA_NMEA_GGA_FIX_QUALITY, nmeaGgaFixQuality);
        }

        if ((flags & GnssInsLocationFlags.HAS_NMEA_RMC_STATUS) == 0) {
            extras.remove(GnssInsExtras.EXTRA_NMEA_RMC_STATUS);
        } else {
            // Bundle#getInt() zero (== NmeaRmcStatus.NONE) means that
            // no mapping of the desired type exists for the given key.
            byte nmeaRmcStatus = gnssInsLocation.nmeaRmcStatus;
            if (nmeaRmcStatus == 0) {
                nmeaRmcStatus = NmeaRmc.STATUS_V;
            }
            extras.putInt(GnssInsExtras.EXTRA_NMEA_RMC_STATUS, nmeaRmcStatus);
        }

        if ((extraFlags & INS_EXTRAS_CALIBRATION_LEVEL_BIT) == 0) {
            extras.remove(GnssInsExtras.EXTRA_INS_CALIBRATION_LEVEL);
        } else {
            if ((flags & GnssInsLocationFlags.HAS_INS_CALIBRATION_LEVEL) == 0) {
                extras.remove(GnssInsExtras.EXTRA_INS_CALIBRATION_LEVEL);
            } else {
                InsCalibrationLevel obj = extras.getParcelable(GnssInsExtras.EXTRA_INS_CALIBRATION_LEVEL);
                if (obj == null) {
                    obj = new InsCalibrationLevel();
                }
                obj.speed = gnssInsLocation.insCalibrationLevel.speed;
                obj.gyroSensitivityL = gnssInsLocation.insCalibrationLevel.gyroSensitivityL;
                obj.gyroSensitivityR = gnssInsLocation.insCalibrationLevel.gyroSensitivityR;
                extras.putParcelable(GnssInsExtras.EXTRA_INS_CALIBRATION_LEVEL, obj);
            }
        }

        if ((extraFlags & INS_EXTRAS_CALIBRATION_STATUS_BIT) == 0) {
            extras.remove(GnssInsExtras.EXTRA_INS_CALIBRATION_STATUS);
        } else {
            if ((flags & GnssInsLocationFlags.HAS_INS_CALIBRATION_STATUS) == 0) {
                extras.remove(GnssInsExtras.EXTRA_INS_CALIBRATION_STATUS);
            } else {
                InsCalibrationStatus obj = extras.getParcelable(GnssInsExtras.EXTRA_INS_CALIBRATION_STATUS);
                if (obj == null) {
                    obj = new InsCalibrationStatus();
                }
                obj.speedScaleFactor = gnssInsLocation.insCalibrationStatus.speedScaleFactor;
                obj.gyroSensitivityCoeffL = gnssInsLocation.insCalibrationStatus.gyroSensitivityCoeffL;
                obj.gyroSensitivityCoeffR = gnssInsLocation.insCalibrationStatus.gyroSensitivityCoeffR;
                extras.putParcelable(GnssInsExtras.EXTRA_INS_CALIBRATION_STATUS, obj);
            }
        }

        return extras;
    }
}
