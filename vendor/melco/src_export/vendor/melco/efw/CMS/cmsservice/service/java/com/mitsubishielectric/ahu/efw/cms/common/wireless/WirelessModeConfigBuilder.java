/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.common.wireless;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ALLOWED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DENIED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ENABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.IGNORE_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.WIRELESS_MODE_CONFIG_BUILDER;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WirelessModeConfigBuilderEnum.GET_WIRELESS_MODE_CONFIG;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.WirelessModeConfigBuilderEnum.IS_VALID;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.List;

public class WirelessModeConfigBuilder {
    private static final int SYS_PROP_OPTION_POS = 0;
    private static final int ADAPTER_STATE_OPTION_POS = 1;
    private static final int OPTIONS_LIST_REQUIRED_SIZE = 2;
    private static final LogdogCMS mLog = new LogdogCMSImpl(WIRELESS_MODE_CONFIG_BUILDER);

    private WirelessModeConfigBuilder() {}

    private static boolean isSysPropValue(@Nullable String option) {
        return option != null
                && (option.equals(IGNORE_VALUE)
                        || option.equals(DENIED_VALUE)
                        || option.equals(ALLOWED_VALUE));
    }

    private static boolean isAdapterStateValue(@Nullable String option) {
        return option != null
                && (option.equals(IGNORE_VALUE)
                        || option.equals(ENABLED_VALUE)
                        || option.equals(DISABLED_VALUE));
    }

    private static boolean isValidSize(@Nullable List<String> options) {
        return options != null && options.size() == OPTIONS_LIST_REQUIRED_SIZE;
    }

    private static boolean isValid(@Nullable List<String> options) {
        boolean result =
                isValidSize(options)
                        && isSysPropValue(options.get(SYS_PROP_OPTION_POS))
                        && isAdapterStateValue(options.get(ADAPTER_STATE_OPTION_POS));
        mLog.i(IS_VALID, result);
        return result;
    }

    @NonNull
    public static WirelessModeConfig getWirelessModeConfig(@Nullable List<String> options) {
        WirelessModeConfig result;
        if (options != null && isValid(options)) {
            String sysProp = options.get(SYS_PROP_OPTION_POS);
            String adapterState = options.get(ADAPTER_STATE_OPTION_POS);
            result = new WirelessModeConfig(sysProp, adapterState);
        } else {
            result = new WirelessModeConfig("", "");
        }
        mLog.i(GET_WIRELESS_MODE_CONFIG, result);
        return result;
    }
}
