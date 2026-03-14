/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CountryCodeRecordEnum.GET_BAND3;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CountryCodeRecordEnum.GET_MODE_BAND;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.CountryCodeRecordEnum.IS_MODE_SUPPORTED;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.COUNTRY_CODE_RECORD;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.CountryCodeTableSpecialValues.MODE_NOT_SUPPORTED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_ANDROID_AUTO_2_4_GHZ;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_ANDROID_AUTO_5GHZ;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_CARPLAY_2_4GHZ;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_CARPLAY_5GHZ;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_MODE_NONE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;

public class CountryCodeRecord {
    private static final LogdogCMS mLogdog = new LogdogCMSImpl(COUNTRY_CODE_RECORD);
    public static final String WORLD_ISO_CODE = "00";

    private final int mId;
    private final String mISO;

    private final int mAndroidAutoBand;
    private final int mCarPlayBand;
    private final int mAndroidAutoBand2_4;
    private final int mCarPlayBand2_4;
    private String mComment;

    public CountryCodeRecord(
            int id,
            @NonNull String isoId,
            int androidAutoBand,
            int carPlayBand,
            int androidAutoBand2_4,
            int carPlayBand2_4) {
        mId = id;
        mISO = isoId;
        mAndroidAutoBand = androidAutoBand;
        mCarPlayBand = carPlayBand;
        mAndroidAutoBand2_4 = androidAutoBand2_4;
        mCarPlayBand2_4 = carPlayBand2_4;
    }

    public CountryCodeRecord(
            int id,
            @NonNull String isoId,
            int androidAutoBand,
            int carPlayBand,
            int androidAutoBand2_4,
            int carPlayBand2_4,
            @NonNull String comment) {
        this(id, isoId, androidAutoBand, carPlayBand, androidAutoBand2_4, carPlayBand2_4);
        mComment = comment;
    }

    public int getId() {
        return mId;
    }

    @NonNull
    public String getISO() {
        return mISO;
    }

    public int getAndroidAutoBand() {
        return mAndroidAutoBand;
    }

    public int getCarPlayBand() {
        return mCarPlayBand;
    }

    public int getAndroidAutoBand2_4() {
        return mAndroidAutoBand2_4;
    }

    public int getCarPlayBand2_4() {
        return mCarPlayBand2_4;
    }

    public String getComment() {
        return mComment;
    }

    public int getBand(@NonNull String mode, int wifiMode) {
        int band = MODE_NOT_SUPPORTED;
        if (wifiMode == Constants.WIFI_5HGZ_BAND) {
            switch (mode) {
                case CAP_WIFI_CARPLAY:
                    band = mCarPlayBand;
                    break;
                case CAP_WIFI_ANDROIDAUTO:
                    band = mAndroidAutoBand;
                    break;
                default:
                    break;
            }
        } else if (wifiMode == Constants.WIFI_2HGZ_BAND) {
            switch (mode) {
                case CAP_WIFI_CARPLAY:
                    band = mCarPlayBand2_4;
                    break;
                case CAP_WIFI_ANDROIDAUTO:
                    band = mAndroidAutoBand2_4;
                    break;
                default:
                    break;
            }
        } else {
            mLogdog.i(GET_BAND3, "Unknown wifiMode: " + wifiMode);
        }
        return band;
    }

    public int getAvailableModes() {
        int modes = WIFI_MODE_NONE;
        if (mAndroidAutoBand != MODE_NOT_SUPPORTED) {
            modes += WIFI_ANDROID_AUTO_5GHZ;
        }
        if (mCarPlayBand != MODE_NOT_SUPPORTED) {
            modes += WIFI_CARPLAY_5GHZ;
        }
        if (mAndroidAutoBand2_4 != MODE_NOT_SUPPORTED) {
            modes += WIFI_ANDROID_AUTO_2_4_GHZ;
        }
        if (mCarPlayBand2_4 != MODE_NOT_SUPPORTED) {
            modes += WIFI_CARPLAY_2_4GHZ;
        }
        return modes;
    }

    public boolean isModeSupported(int mode) {
        boolean retValue = false;
        switch (mode) {
            case WIFI_ANDROID_AUTO_5GHZ:
                {
                    retValue = mAndroidAutoBand != MODE_NOT_SUPPORTED;
                }
                break;
            case WIFI_ANDROID_AUTO_2_4_GHZ:
                {
                    retValue = mAndroidAutoBand2_4 != MODE_NOT_SUPPORTED;
                }
                break;
            case WIFI_CARPLAY_5GHZ:
                {
                    retValue = mCarPlayBand != MODE_NOT_SUPPORTED;
                }
                break;
            case WIFI_CARPLAY_2_4GHZ:
                {
                    retValue = mCarPlayBand2_4 != MODE_NOT_SUPPORTED;
                }
                break;
            default:
                {
                    mLogdog.i(IS_MODE_SUPPORTED, "Unknown mode: " + mode);
                }
                break;
        }
        return retValue;
    }

    public int getModeBand(int mode) {
        int retValue = MODE_NOT_SUPPORTED;
        switch (mode) {
            case WIFI_ANDROID_AUTO_5GHZ:
                {
                    retValue = mAndroidAutoBand;
                }
                break;
            case WIFI_ANDROID_AUTO_2_4_GHZ:
                {
                    retValue = mAndroidAutoBand2_4;
                }
                break;
            case WIFI_CARPLAY_5GHZ:
                {
                    retValue = mCarPlayBand;
                }
                break;
            case WIFI_CARPLAY_2_4GHZ:
                {
                    retValue = mCarPlayBand2_4;
                }
                break;
            default:
                {
                    mLogdog.i(GET_MODE_BAND, "Unknown mode: " + mode);
                }
                break;
        }
        return retValue;
    }

    @Override
    @NonNull
    public String toString() {
        return "CCR["
                + "id:"
                + mId
                + ",iso:"
                + mISO
                + ",AA:"
                + mAndroidAutoBand
                + ",CP:"
                + mCarPlayBand
                + ",AA24:"
                + mAndroidAutoBand2_4
                + ",CP24:"
                + mCarPlayBand2_4
                + "]";
    }
}
