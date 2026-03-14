/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.liddataproviderinterface;

import android.os.IBinder;

import java.util.List;
import java.util.Map;

/** A stub for ILidDataProvider.aidl */
public interface ILidDataProvider {

    LidValue getLidValue(String lidName);

    List<LidValue> getLidValueList(List<String> lidNames);

    LidMatchCheckResult checkLidValue(String lidName, String expectedVal);

    List<LidMatchCheckResult> checkLidValueMap(Map expectedLidValuesMap);

    CanConfig getCanConfig();

    public static abstract class Stub implements ILidDataProvider, IBinder {

        public abstract LidMatchCheckResult checkLidValue(String lidName, String expectedVal);

        public abstract List<LidMatchCheckResult> checkLidValueMap(Map expectedLidValuesMap);

        public abstract LidValue getLidValue(String lidName);

        public abstract List<LidValue> getLidValueList(List<String> lidNames);

    }

}
