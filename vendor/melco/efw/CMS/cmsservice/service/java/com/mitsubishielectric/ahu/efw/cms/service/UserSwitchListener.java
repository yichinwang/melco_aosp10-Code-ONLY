/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.service;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_A2DP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_BT;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_HFP;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.support.annotation.NonNull;
import android.util.Pair;
import com.mitsubishielectric.ahu.efw.cms.ConnectionManagementService;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.LocalCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothProfileListenerAdapter;
import com.mitsubishielectric.ahu.efw.cms.btmanager.IBtManager;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogDogEnums;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMS;
import com.mitsubishielectric.ahu.efw.cms.logdog.LogdogCMSImpl;
import com.mitsubishielectric.ahu.efw.cms.statemachine.IStateMachine;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class UserSwitchListener extends BroadcastReceiver {

    private static final LogdogCMS mLog =
            new LogdogCMSImpl(LogDogEnums.LogDogClass.USER_SWITCH_LISTENER);

    private final ICmsContext mContext;
    private static final List<Pair<String, TransitionEvent>> ACTIONS =
            Arrays.asList(
                    new Pair<>(CONN_A2DP, TransitionEvent.EV_DISCONNECTED_A2DP_BY_PLAYER),
                    new Pair<>(CONN_HFP, TransitionEvent.EV_DISCONNECTED_HFP_BY_PHONE));

    public UserSwitchListener(@NonNull ICmsContext context) {
        mContext = context;
    }

    @NonNull
    public static IntentFilter getFilter() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_USER_SWITCHED);
        return filter;
    }

    @Override
    public void onReceive(@NonNull Context context, @NonNull Intent intent) {
        mLog.i(LogDogEnums.UserSwitchListenerEnum.ON_RECEIVE, "c=" + context + ", i=" + intent);
        if (Intent.ACTION_USER_SWITCHED.equals(intent.getAction())) {
            mLog.i(LogDogEnums.UserSwitchListenerEnum.ON_RECEIVE, "SW_USER_INTENT");
            BluetoothProfileListenerAdapter adapter =
                    mContext.getLocalService(IBtManager.class).getBtProfileAdapter();
            if (mContext instanceof ConnectionManagementService) {
                ConnectionManagementService ctx = (ConnectionManagementService) mContext;
                adapter.stopListeningProfiles(ctx);
                resetDevices(
                        mContext.getLocalService(IStateMachine.class),
                        mContext.getLocalService(IDeviceInfoManager.class));
                adapter.listenProfiles(ctx);
            }
        }
    }

    public void resetDevices(
            @NonNull IStateMachine stateMachine, @NonNull IDeviceInfoManager devManager) {
        mLog.i(LogDogEnums.UserSwitchListenerEnum.RESET_DEVICES, "resetDevices()");
        List<DeviceInformation> btDevices =
                devManager.getDevices().stream()
                        .filter(f -> f.getConnected().contains(CONN_BT))
                        .collect(Collectors.toList());
        btDevices.forEach(dev -> doActionsWithDevice(stateMachine, dev));
    }

    private void doActionsWithDevice(
            @NonNull IStateMachine stateMachine, @NonNull DeviceInformation device) {
        mLog.i(LogDogEnums.UserSwitchListenerEnum.DO_ACTIONS_WITH_DEVICE, "dev=" + device);
        Set<String> connections = device.getConnected();
        for (Pair<String, TransitionEvent> action : ACTIONS) {
            if (connections.contains(action.first)) {
                device.unsetConnected(action.first);
                stateMachine.requestAction(
                        device.getId(),
                        action.second,
                        (LocalCmsCallback)
                                (cb ->
                                        mLog.i(
                                                LogDogEnums.UserSwitchListenerEnum
                                                        .DO_ACTIONS_WITH_DEVICE,
                                                "req=" + action.second + "result=" + cb)));
            }
        }
        if (!(connections.contains(CONN_HFP) || connections.contains(CONN_A2DP))) {
            device.unsetConnected(CONN_BT);
        }
    }
}
