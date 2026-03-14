/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.statemachine;

import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.DeferredActionsHandlerEnum.ADD_ACTION;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.DeferredActionsHandlerEnum.REMOVE_ACTION2;
import static com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums.LogDogClass.DEFERRED_ACTIONS_HANDLER;

import android.support.annotation.NonNull;
import android.support.annotation.Nullable;
import android.util.Pair;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

public class DeferredActionsHandler implements IDeferedTriggers {

    public static final int FOR_ALL_DEVICES = -1;
    private static final LogdogCMS mLog = new LogdogCMSImpl(DEFERRED_ACTIONS_HANDLER);

    private final Map<Pair<StateMachineNotifier, Integer>, Runnable> mDeferredMap =
            new ConcurrentHashMap<>();

    public void addAction(
            @NonNull Runnable action, @NonNull StateMachineNotifier trigger, int deviceId) {
        mLog.i(ADD_ACTION, "action, " + trigger + ", " + deviceId);
        mDeferredMap.put(new Pair<>(trigger, deviceId), action);
    }

    public void removeAction(@NonNull StateMachineNotifier trigger, int deviceId) {
        mLog.m(REMOVE_ACTION2, trigger);
        if (deviceId == FOR_ALL_DEVICES) {
            mDeferredMap.entrySet().removeIf(defer -> defer.getKey().first == trigger);
        } else {
            mDeferredMap
                    .entrySet()
                    .removeIf(
                            defer ->
                                    defer.getKey().first == trigger
                                            && defer.getKey().second == deviceId);
        }
    }

    @Override
    public void notifyBtDeviceAddForUsbConnectedDevice(@Nullable String mac, int deviceId) {
        StateMachineNotifier trigger =
                StateMachineNotifier.findStateByName("notifyBtDeviceAddForUsbConnectedDevice");

        mDeferredMap.entrySet().stream()
                .filter(
                        defer ->
                                defer.getKey().first == trigger
                                        && defer.getKey().second == deviceId)
                .forEach(d -> d.getValue().run());

        removeAction(Objects.requireNonNull(trigger), deviceId);
    }
}
