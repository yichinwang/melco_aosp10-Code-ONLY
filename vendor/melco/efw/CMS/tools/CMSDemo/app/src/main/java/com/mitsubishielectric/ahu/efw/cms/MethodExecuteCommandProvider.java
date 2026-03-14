package com.mitsubishielectric.ahu.efw.cms;

import com.mitsubishielectric.ahu.efw.cms.executors.MethodAddBtDeviceExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodChangeCapabilityExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodClearLastActivedCapabilityExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodClearLastUsedDeviceIdExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodConnectHfpDeviceExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodDefaultExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodDisconnectBtDevicesByQueryExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodDisconnectOtherBtDevicesExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodGetApInterfaceNameExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodGetAvailableBluetoothDevicesExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodGetBluetoothOobInfoExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodGetDeviceInformationExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodGetDevicesByQueryExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodGetDevicesExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodGetLastActivedCapabilityExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodGetLastUsedDeviceIdExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodGetMediaHubDescriptorsExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodGetMediaHubInformationExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodGetPairedAndConnectedBtDevicesExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodGetSupportedWiFiChannelsExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodGetSupportedWirelessModesListExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodGetUsbConnectedDevicesExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodGetUsbDeviceByIdExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodGetUsbGroupModeExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodGetWirelessModeExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodMergeDevicesExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodRemoveDeviceExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodResetWifiPasswordForProjectionExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodRestoreWirelessExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodSetBluetoothOobInfoExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodSetCapabilityExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodSetDeviceExtraDataExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodSetProjectionChannelForDebugExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodSetSwitchModeFlagExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodSetUsbGroupModeExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodSetupWifiApExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodSetupWifiApWithModeExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodStopWifiApExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodSuspendWirelessExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodSwitchBtModeExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodSwitchWifiModeExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodTurnOffBluetoothExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodTurnOffWirelessExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodTurnOnWirelessExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodUnsetCapabilityExecutor;
import com.mitsubishielectric.ahu.efw.cms.executors.MethodUnsetSwitchModeFlagExecutor;

public final class MethodExecuteCommandProvider {

    public IMethodExecuteCommand getCommand(String method) {
        IMethodExecuteCommand iMethodExecuteCommand;

        if ("setBluetoothOobInfo".equals(method)) {
            iMethodExecuteCommand = new MethodSetBluetoothOobInfoExecutor();
        } else if ("setupWifiApWithMode".equals(method)) {
            iMethodExecuteCommand = new MethodSetupWifiApWithModeExecutor();
        } else if ("setupWifiAp".equals(method)) {
            iMethodExecuteCommand = new MethodSetupWifiApExecutor();
        } else if ("stopWifiAp".equals(method)) {
            iMethodExecuteCommand = new MethodStopWifiApExecutor();
        } else if ("resetWifiPasswordForProjection".equals(method)) {
            iMethodExecuteCommand = new MethodResetWifiPasswordForProjectionExecutor();
        } else if ("disconnectOtherBtDevices".equals(method)) {
            iMethodExecuteCommand = new MethodDisconnectOtherBtDevicesExecutor();
        } else if ("setCapability".equals(method)) {
            iMethodExecuteCommand = new MethodSetCapabilityExecutor();
        } else if ("changeCapability".equals(method)) {
            iMethodExecuteCommand = new MethodChangeCapabilityExecutor();
        } else if ("unsetCapability".equals(method)) {
            iMethodExecuteCommand = new MethodUnsetCapabilityExecutor();
        } else if ("connectHfpDevice".equals(method)) {
            iMethodExecuteCommand = new MethodConnectHfpDeviceExecutor();
        } else if ("setDeviceExtraData".equals(method)) {
            iMethodExecuteCommand = new MethodSetDeviceExtraDataExecutor();
        } else if ("setProjectionChannelForDebug".equals(method)) {
            iMethodExecuteCommand = new MethodSetProjectionChannelForDebugExecutor();
        } else if ("mergeDevices".equals(method)) {
            iMethodExecuteCommand = new MethodMergeDevicesExecutor();
        } else if ("getLastUsedDeviceId".equals(method)) {
            iMethodExecuteCommand = new MethodGetLastUsedDeviceIdExecutor();
        } else if ("getUsbConnectedDevices".equals(method)) {
            iMethodExecuteCommand = new MethodGetUsbConnectedDevicesExecutor();
        } else if ("getLastActivedCapability".equals(method)) {
            iMethodExecuteCommand = new MethodGetLastActivedCapabilityExecutor();
        } else if ("getSupportedWirelessModesList".equals(method)) {
            iMethodExecuteCommand = new MethodGetSupportedWirelessModesListExecutor();
        } else if ("clearLastUsedDeviceId".equals(method)) {
            iMethodExecuteCommand = new MethodClearLastUsedDeviceIdExecutor();
        } else if ("clearLastActivedCapability".equals(method)) {
            iMethodExecuteCommand = new MethodClearLastActivedCapabilityExecutor();
        } else if ("getSupportedWiFiChannels".equals(method)) {
            iMethodExecuteCommand = new MethodGetSupportedWiFiChannelsExecutor();
        } else if ("switchWifiMode".equals(method)) {
            iMethodExecuteCommand = new MethodSwitchWifiModeExecutor();
        } else if ("switchBtMode".equals(method)) {
            iMethodExecuteCommand = new MethodSwitchBtModeExecutor();
        } else if ("setUsbGroupMode".equals(method)) {
            iMethodExecuteCommand = new MethodSetUsbGroupModeExecutor();
        } else if ("getUsbGroupMode".equals(method)) {
            iMethodExecuteCommand = new MethodGetUsbGroupModeExecutor();
        } else if ("getApInterfaceName".equals(method)) {
            iMethodExecuteCommand = new MethodGetApInterfaceNameExecutor();
        } else if ("removeDevice".equals(method)) {
            iMethodExecuteCommand = new MethodRemoveDeviceExecutor();
        } else if ("unsetSwitchModeFlag".equals(method)) {
            iMethodExecuteCommand = new MethodUnsetSwitchModeFlagExecutor();
        } else if ("setSwitchModeFlag".equals(method)) {
            iMethodExecuteCommand = new MethodSetSwitchModeFlagExecutor();
        } else if ("turnOnWireless".equals(method)) {
            iMethodExecuteCommand = new MethodTurnOnWirelessExecutor();
        } else if ("turnOffWireless".equals(method)) {
            iMethodExecuteCommand = new MethodTurnOffWirelessExecutor();
        } else if ("suspendWireless".equals(method)) {
            iMethodExecuteCommand = new MethodSuspendWirelessExecutor();
        } else if ("restoreWireless".equals(method)) {
            iMethodExecuteCommand = new MethodRestoreWirelessExecutor();
        } else if ("getUsbDeviceById".equals(method)) {
            iMethodExecuteCommand = new MethodGetUsbDeviceByIdExecutor();
        } else if ("getBluetoothOobInfo".equals(method)) {
            iMethodExecuteCommand = new MethodGetBluetoothOobInfoExecutor();
        } else if ("getAvailableBluetoothDevices".equals(method)) {
            iMethodExecuteCommand = new MethodGetAvailableBluetoothDevicesExecutor();
        } else if ("getDevices".equals(method)) {
            iMethodExecuteCommand = new MethodGetDevicesExecutor();
        } else if ("getPairedAndConnectedBtDevices".equals(method)) {
            iMethodExecuteCommand = new MethodGetPairedAndConnectedBtDevicesExecutor();
        } else if ("getDeviceInformation".equals(method)) {
            iMethodExecuteCommand = new MethodGetDeviceInformationExecutor();
        } else if ("getMediaHubDescriptors".equals(method)) {
            iMethodExecuteCommand = new MethodGetMediaHubDescriptorsExecutor();
        } else if ("addBtDevice".equals(method)) {
            iMethodExecuteCommand = new MethodAddBtDeviceExecutor();
        } else if ("getWirelessMode".equals(method)) {
            iMethodExecuteCommand = new MethodGetWirelessModeExecutor();
        } else if ("getMediaHubInformation".equals(method)) {
            iMethodExecuteCommand = new MethodGetMediaHubInformationExecutor();
        } else if ("getDevicesByQuery".equals(method)) {
            iMethodExecuteCommand = new MethodGetDevicesByQueryExecutor();
        } else if ("disconnectBtDevicesByQuery".equals(method)) {
            iMethodExecuteCommand = new MethodDisconnectBtDevicesByQueryExecutor();
        } else if ("turnOffBluetooth".equals(method)) {
            iMethodExecuteCommand = new MethodTurnOffBluetoothExecutor();
        } else {
            iMethodExecuteCommand = new MethodDefaultExecutor();
        }

        return iMethodExecuteCommand;
    }
}
