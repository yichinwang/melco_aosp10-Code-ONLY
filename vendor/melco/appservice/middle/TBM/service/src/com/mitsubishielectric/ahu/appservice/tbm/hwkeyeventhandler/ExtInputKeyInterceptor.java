/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.hwkeyeventhandler;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ECSIKI_INTERCEPTION_OFF;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ECSIKI_INTERCEPTION_ON;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EVehicleModel;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.IHybridButtonAvailabilityProvider;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKey;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.EKeyPriority;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.ExternalInputKeyManager;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.IExternalInputKeyServiceListener;
import com.mitsubishielectric.ahu.efw.lib.externalinputkeyservice.KeyPriorityPair;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * ExtInputKeyInterceptor class used for interception keystrokes input
 */
final class ExtInputKeyInterceptor implements IExtInputKeyInterceptor {

    private final ExternalInputKeyManager mExternalInputKeyManager;
    private final IExternalInputKeyServiceListener mExternalInputKeyServiceListener;
    private final IHybridButtonAvailabilityProvider mHybridButtonAvailabilityProvider;
    private final List<KeyPriorityPair> mKeyPriorityList = new ArrayList<>();

    ExtInputKeyInterceptor(ExternalInputKeyManager externalInputKeyManager,
            IExternalInputKeyServiceListener extInpKeyServiceListener,
            IHybridButtonAvailabilityProvider hybridButtonAvailabilityProvider,
            EVehicleModel vehicleModel) {
        mExternalInputKeyManager = Objects.requireNonNull(externalInputKeyManager,
                "ExtInputKeyInterceptor() IExternalInputKeyManagerAdapter is NULL.");
        mExternalInputKeyServiceListener = Objects.requireNonNull(extInpKeyServiceListener,
                "ExtInputKeyInterceptor() IExternalInputKeyServiceListener is NULL.");
        mHybridButtonAvailabilityProvider = Objects.requireNonNull(hybridButtonAvailabilityProvider,
                "ExtInputKeyInterceptor() IHybridButtonAvailabilityProvider is NULL.");
        initializeKeyList(vehicleModel);
    }

    /**
     * Turns on interception.
     */
    @Override
    public void keyInterceptionOn() {
        mKeyPriorityList.forEach(k -> mExternalInputKeyManager.subscribeKeyPress(
                k, mExternalInputKeyServiceListener));
        MLog.i(TBM_FUNCTION_ID, ECSIKI_INTERCEPTION_ON);
    }

    /**
     * Turns off interception.
     */
    @Override
    public void keyInterceptionOff() {
        mKeyPriorityList.forEach(k -> mExternalInputKeyManager.unsubscribeKeyPress(
                k.getKeyCode(), mExternalInputKeyServiceListener));
        MLog.i(TBM_FUNCTION_ID, ECSIKI_INTERCEPTION_OFF);
    }

    private void initializeKeyList(EVehicleModel vehicleModel) {
        Set<Integer> keyIds = new HashSet<>(Arrays.asList(
                EKey.SEEK_UP,
                EKey.SEEK_DOWN,
                EKey.PHONE_ANSWER,
                EKey.PHONE_HANGUP,
                EKey.MODE_ADVANCE,
                EKey.VOICE_RECOGNITION,
                EKey.PRESET));
        if (vehicleModel == EVehicleModel.R1L_WL
                || vehicleModel == EVehicleModel.R1L_DUV
                || vehicleModel == EVehicleModel.R1L_DT25) {
            keyIds.addAll(Arrays.asList(EKey.RIGHT, EKey.LEFT, EKey.OK));
            keyIds.remove(EKey.VOICE_RECOGNITION);
        }
        if (mHybridButtonAvailabilityProvider.isHybridButtonAvailable()) {
            if (vehicleModel == EVehicleModel.R1L_DT23
                    || vehicleModel == EVehicleModel.R1L_HDCC23) {
                keyIds.remove(EKey.VOICE_RECOGNITION);
            }
        } else {
            if (vehicleModel == EVehicleModel.R1L_HDCC23) {
                keyIds.add(EKey.PHONE);
                keyIds.remove(EKey.PHONE_ANSWER);
                keyIds.remove(EKey.PHONE_HANGUP);
            }
        }
        keyIds.forEach(key -> mKeyPriorityList.add(
                new KeyPriorityPair(key, EKeyPriority.PRIORITY_INTERRUPT)));
    }
}
