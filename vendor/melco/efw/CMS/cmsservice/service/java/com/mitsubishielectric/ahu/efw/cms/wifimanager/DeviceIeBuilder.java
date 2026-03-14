/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.DeviceIeBuilderEnum.ADD2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.DeviceIeBuilderEnum.DEVICE_IE_BUILDER2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.DeviceIeBuilderEnum.GET_HEX_STRING;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_CARPLAY_2_4GHZ;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WifiModes.WIFI_CARPLAY_5GHZ;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.ArrayMap;
import com.mitsubishielectric.ahu.efw.cms.CountryCodeRecord;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.Map;

/**
 * Class which collects and compose string for vendor_elements substitute in hostapd.conf file.
 *
 * @author Serhii Perederii
 */
public class DeviceIeBuilder {

    private static final LogdogCMS mLogdog =
            new LogdogCMSImpl(LogDogEnums.LogDogClass.DEVICE_IE_BUILDER);

    private static final int FLAGS_ID = 0x00;

    private static final int DEFAULT_FLAGS = 0x0020;
    private static final int CP_5GHZ_FLAG = 0x0001;
    private static final int CP_2_4GHZ_FLAG = 0x0002;

    private static final String HEAD_ELEMENT_ID = "dd";
    private static final String OUI = "00a040";
    private static final String SUB_TYPE = "00";

    private static final int IE_HEADER_SIZE_BYTES = 4;
    private static final int ENTRY_HEADER_SIZE_BYTES = 2;

    private final Map<Integer, String> mElements = new ArrayMap<>();

    private final CountryCodeRecord mCurrentCountry;

    /**
     * Class constructor. Receive all necessary info
     *
     * @param currentCountry {@link CountryCodeRecord} instance which contains all available
     */
    public DeviceIeBuilder(@Nullable CountryCodeRecord currentCountry) {
        mLogdog.m(DEVICE_IE_BUILDER2);
        if (currentCountry != null) {
            mCurrentCountry = currentCountry;
        } else {
            throw new IllegalArgumentException();
        }
    }

    /**
     * Return composed string from the collected info
     *
     * @return formatted string for prop setting
     */
    @NonNull
    public synchronized String getHexString() {
        if (mElements.isEmpty()) {
            compose();
        }
        StringBuilder sbCompose = new StringBuilder();
        sbCompose.append(HEAD_ELEMENT_ID);
        int headLength =
                mElements.values().stream()
                                .mapToInt(s -> (s.length() / 2 + ENTRY_HEADER_SIZE_BYTES))
                                .sum()
                        + IE_HEADER_SIZE_BYTES;
        sbCompose
                .append(getFormattedHex(headLength, FormatterParam.TWO_BYTES))
                .append(OUI)
                .append(SUB_TYPE);
        for (Map.Entry<Integer, String> entry : mElements.entrySet()) {
            sbCompose
                    .append(getFormattedHex(entry.getKey(), FormatterParam.TWO_BYTES))
                    .append(
                            getFormattedHex(
                                    entry.getValue().length() / 2, FormatterParam.TWO_BYTES))
                    .append(entry.getValue());
        }
        String outString = sbCompose.toString();
        mLogdog.i(GET_HEX_STRING.ordinal(), outString);
        return outString;
    }

    private void compose() {
        int flags = DEFAULT_FLAGS;
        if ((mCurrentCountry.getAvailableModes() & WIFI_CARPLAY_2_4GHZ) > 0) {
            flags |= CP_2_4GHZ_FLAG;
        }
        if ((mCurrentCountry.getAvailableModes() & WIFI_CARPLAY_5GHZ) > 0) {
            flags |= CP_5GHZ_FLAG;
        }

        add(getFormattedHex(flags, FormatterParam.FOUR_BYTES));
    }

    private void add(@Nullable String payload) {
        mLogdog.i(ADD2.ordinal(), payload);
        if (payload == null) {
            payload = "null";
        }
        mElements.put(DeviceIeBuilder.FLAGS_ID, payload);
    }

    @NonNull
    private String getFormattedHex(int num, @NonNull FormatterParam format) {
        return String.format(format.getFormat(), num);
    }

    private enum FormatterParam {
        FOUR_BYTES("%04x"),
        TWO_BYTES("%02x");

        private final String mFormat;

        FormatterParam(@NonNull String format) {
            mFormat = format;
        }

        @NonNull
        public String getFormat() {
            return mFormat;
        }
    }
}
