package com.mitsubishielectric.ahu.efw.extnetservice;

import android.annotation.NonNull;
import android.net.NetworkCapabilities;
import android.net.NetworkPolicyRule;
import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkControllerBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IExtNetworkServiceBinder;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.IResultCallback;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.Entity;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.ArpEntry;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinkProperties;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxIpRule;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.LinuxRoute;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetFilterCommand;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.PppConnectionCommand;
import java.util.List;

public class ExtNetworkControllerBinderAdapter extends IExtNetworkControllerBinder.Stub {

    @Override
    public void addEntity(
            Entity entity, IEntityController iEntityController, IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public void addLinkMonitoringTarget(ParcelUuid parcelUuid, IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public void removeLinkMonitoringTarget(ParcelUuid parcelUuid, IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public void addTopEntity(
            Entity entity,
            List<ParcelUuid> list,
            IEntityController iEntityController,
            IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public IExtNetworkServiceBinder getService() {
        return null;
    }

    @Override
    public void removeEntity(ParcelUuid parcelUuid, IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public void setAvailable(ParcelUuid parcelUuid, boolean b, IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public void setExtraData(
            ParcelUuid parcelUuid, String s, String s1, IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public void setFlag(
            ParcelUuid parcelUuid, String s, boolean b, IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public void addRoute(LinuxRoute linuxRoute, IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public void removeRoute(LinuxRoute linuxRoute, IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public void addIpRule(LinuxIpRule linuxIpRule, IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public void removeIpRule(LinuxIpRule linuxIpRule, IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public void addVlan(String s, int i, IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public void addIpFilter(NetFilterCommand netFilterCommand, IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public void removeIpFilter(NetFilterCommand netFilterCommand, IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public void removeVlan(String s, IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public void setLinkProperties(LinkProperties linkProperties, IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public void setInterfaceStatus(String s, boolean b, IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public int setAvailableWithoutRequest(ParcelUuid parcelUuid, boolean b) {
        return 0;
    }

    @Override
    public int setExtraDataWithoutRequest(ParcelUuid parcelUuid, String s, String s1) {
        return 0;
    }

    @Override
    public int setFlagWithoutRequest(ParcelUuid parcelUuid, String s, boolean b) {
        return 0;
    }

    @Override
    public void addPpp(PppConnectionCommand pppConnectionCommand, IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public void removePpp(int i, IResultCallback iResultCallback) {
        invokeDefaultCallback(iResultCallback);
    }

    @Override
    public void setDefaultPolicy(
            int type,
            NetworkCapabilities capabilities,
            boolean isBlocked,
            IResultCallback callback) {
        invokeDefaultCallback(callback);
    }

    @Override
    public void replacePolicies(
            int type,
            NetworkCapabilities capabilities,
            List<NetworkPolicyRule> rules,
            IResultCallback callback) {
        invokeDefaultCallback(callback);
    }

    @Override
    public void changeModemControlFlag(
            String ttyPath, String flagName, boolean flagValue, IResultCallback callback) {
        invokeDefaultCallback(callback);
    }

    @Override
    public void getModemControlFlags(String ttyPath, IResultCallback callback) {
        invokeDefaultCallback(callback);
    }

    @Override
    public void addArpEntry(ArpEntry arpEntry, IResultCallback callback) {
        invokeDefaultCallback(callback);
    }

    @Override
    public void removeArpEntry(ArpEntry arpEntry, IResultCallback callback) {
        invokeDefaultCallback(callback);
    }

    @Override
    public void setMacAddress(
            @NonNull String iface, @NonNull String macAddr, @NonNull IResultCallback callback) {
        invokeDefaultCallback(callback);
    }

    @Override
    public void setMtu(@NonNull String iface, int mtu, @NonNull IResultCallback callback) {
        invokeDefaultCallback(callback);
    }

    private void invokeDefaultCallback(IResultCallback iResultCallback) {
        Utils.onFinish(iResultCallback, ResultCode.RC_OK, null);
    }
}
