/**
 * @file        RadioUtils.java.
 * @brief       A Generic View Holder class.
 * @copyright   COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 *              ALL RIGHTS RESERVED.
 * @author      Hemen.
 */

package com.mitsubishielectric.ahu.app.media.common.utilities;

import android.content.Context;
import android.util.Log;

import com.mitsubishielectric.ahu.app.media.domain.hmidata.ServiceInterfaceManager;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.PresetInfo;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.RadioConstants;
import com.mitsubishielectric.ahu.lib.radioserviceinterface.StationInfo;
import com.mitsubishielectric.ahu.lib.utilities.logutils.TraceLog;

/**
 * @brief  Implementation of RadioUtils class.
 *         Contains generic factory methods for Radio module.
 */
public class RadioUtils {

    /**
     * Constant for conversion to FM mode float value.
     */
    private static final int FREQ_FACTOR = 1000;

    /**
     * Empty constructor, no initialization is allowed.
     */
    private RadioUtils(){

    }

    /**
     * @brief Method for converting station frequency.
     * @param stationInfo : StationInfo instance.
     * @return double : Station Frequency in double format.
     */
    public static double getFreqForStationInfo(StationInfo stationInfo) {
        return (double) stationInfo.getFrequency() / FREQ_FACTOR;
    }

    /**
     * @brief Method for converting preset frequency.
     * @param presetInfo : PresetInfo instance.
     * @return double : Preset Frequency in float format.
     */
    public static double getFreqForPresetInfo(PresetInfo presetInfo) {
        return (double) presetInfo.getFrequency() / FREQ_FACTOR;
    }

    /**
     * @brief  Method is used to wrap text at according to character limit.
     * @param  inputString : Input string for wrapping.
     * @param  charLimit : Character limit.
     * @return String : Wrapped text.
     */
    public static String textWrapper(String inputString, int charLimit) {
        TraceLog.entryLog();
        String wrapText;
        if (inputString.length() > charLimit) {
            wrapText = String.format("%s...",
                    inputString.substring(MediaConstants.DIGIT_ZERO,
                            charLimit));
        } else {
            wrapText = inputString;
        }
        TraceLog.exitLog();
        return wrapText;
    }

    /**
     * @brief Method to get bank scroll button index of corresponding button for radio.
     * @param context : current context.
     * @param bankScrollItem : bank scroll button text.
     * @param bandMode : Band mode of Radio source.
     * @param fm2Presence : Variable to denote dual tuner presence.
     * @return int : bank scroll button index of corresponding button.
     */
    public static int getBankScrollButtonIndex(Context context, String bankScrollItem, int bandMode, int fm2Presence) {
        TraceLog.entryLog();
        int index = MediaConstants.INDEX_ZERO;
        switch (bankScrollItem) {
            case MediaStringConstants.RADIO_BROWSE_ALL_PRESETS:
                if (bandMode == RadioConstants.Band.BAND_FM
                        && fm2Presence == RadioConstants.fm2Proxy.FM2_PROXY_PRESENT) {
                    index = MediaConstants.INDEX_TWO;
                } else {
                    index = MediaConstants.INDEX_ONE;
                }
                break;
            case MediaStringConstants.RADIO_BROWSE_ALL_STATIONS:
                if (MediaUtils.isEightPointFour(context) || MediaUtils.isTenPointOneL(context)) {
                    index = MediaConstants.INDEX_ZERO;
                } else {
                    index = MediaConstants.INDEX_ONE;
                }
                break;
            case MediaStringConstants.RADIO_STATION_SORT_BY_STRENGTH:
                index = MediaConstants.INDEX_ONE;
                break;
            case MediaStringConstants.RADIO_BROWSE_SCAN:
            case MediaStringConstants.RADIO_STATION_SORT_BY_FREQUENCY:
                index = MediaConstants.INDEX_ZERO;
                break;
            default:
                TraceLog.log(Log.WARN, MediaConstants.TAG, "getBankScrollButtonIndex default case");
        }
        TraceLog.exitLog();
        return index;
    }

    /**
     * @brief  Method used for getting the country code.
     * @return int: Returns the country code.
     */
    public static int getCountryCode() {
        TraceLog.entryLog();
        ServiceInterfaceManager serviceInterfaceManagerInstance = ServiceInterfaceManager.getInstance();
        int countryCode = serviceInterfaceManagerInstance.getRadioHmiData().getCountryCode();
        if (countryCode == MediaConstants.ITEM_INVALID) {
            countryCode = serviceInterfaceManagerInstance.getRadioHmiServiceInterface().getCountryCode();
            serviceInterfaceManagerInstance.getRadioHmiData().setCountryCode(countryCode);
        }
        TraceLog.exitLog();
        return countryCode;
    }

    /**
     * @brief   Method used to find short label is applicable or not.
     * @param   region : Proxy country code value
     * @return  boolean: Boolean showing short label is applicable or not.
     */
    public static boolean isShortLabelSupportedRegion(int region) {
        TraceLog.entryLog();
        boolean shortLabelSupport;
        TraceLog.log(Log.INFO, MediaConstants.RADIO_TAG, "countryCode: " + region);
        switch (region) {
            case RadioConstants.ProxiCountryCodeRow.UNITED_ARAB_EMIRATES:
            case RadioConstants.ProxiCountryCodeRow.SAUDI_ARABIA:
                shortLabelSupport = true;
                break;
            default:
                shortLabelSupport = false;
        }
        TraceLog.exitLog();
        return shortLabelSupport;
    }

}
