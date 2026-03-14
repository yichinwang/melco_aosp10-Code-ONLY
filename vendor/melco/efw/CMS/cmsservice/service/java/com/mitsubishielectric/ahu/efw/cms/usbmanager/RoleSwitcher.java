/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import java.util.Set;
import java.util.concurrent.ConcurrentSkipListSet;

public class RoleSwitcher {

    private final ICmsContext mContext;
    private Set<Integer> mRoleSwitchDevices = new ConcurrentSkipListSet<>();

    public RoleSwitcher(@NonNull ICmsContext context) {
        mContext = context;
    }

    public boolean isRoleSwitch(int deviceId) {
        return mRoleSwitchDevices.contains(deviceId);
    }

    public void clearRoleSwitchMap() {
        mRoleSwitchDevices.clear();
    }

    public void unsetSwitchModeFlag(int deviceId) {
        mRoleSwitchDevices.remove(deviceId);
    }

    public void setSwitchModeFlag(int deviceId) {
        DeviceInformation di =
                mContext.getLocalService(IDeviceInfoManager.class).getDeviceInformation(deviceId);

        if (di != null && di.getConnected().contains(CONN_USB)) {
            mRoleSwitchDevices.add(deviceId);
        }
    }
}
