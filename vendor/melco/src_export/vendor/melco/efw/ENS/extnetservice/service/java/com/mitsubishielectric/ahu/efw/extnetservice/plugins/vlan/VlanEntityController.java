/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.plugins.vlan;

import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.VlanEntityController.REQUEST_SET_AVAILABLE;
import static com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogDogEvEnums.VlanEntityController.REQUEST_SET_EXTRA_DATA;
import static com.mitsubishielectric.ahu.efw.lib.extnetservice.Utils.shortenUuid;

import android.os.ParcelUuid;
import android.os.RemoteException;
import android.text.TextUtils;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapper;
import com.mitsubishielectric.ahu.efw.extnetservice.logdog.LogWrapperImpl;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Constants;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.Logger;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.IEntityController;

public class VlanEntityController extends IEntityController.Stub {
    private static final LogWrapper mLogWrapper = LogWrapperImpl.getLogWrapper();
    private static final Logger mLogger =
            new Logger(VlanEntityController.class.getSimpleName(), Constants.PumlTags.TAG_CLIENT);

    @Override
    public boolean requestSetAvailable(ParcelUuid parcelUuid, boolean available)
            throws RemoteException {
        mLogger.d(
                "requestSetAvailable(uuid: "
                        + shortenUuid(parcelUuid)
                        + ", available: "
                        + available
                        + ")");
        mLogWrapper.d(REQUEST_SET_AVAILABLE).add(parcelUuid).add(available).write();

        return true;
    }

    @Override
    public boolean requestSetExtraData(ParcelUuid parcelUuid, String key, String value)
            throws RemoteException {
        mLogger.d(
                "requestSetExtraData(uuid: "
                        + shortenUuid(parcelUuid)
                        + ", key: "
                        + key
                        + ", value: "
                        + value
                        + ")");
        mLogWrapper.d(REQUEST_SET_EXTRA_DATA).add(parcelUuid).add(key).add(value).write();

        return !TextUtils.isEmpty(key);
    }

    @Override
    public boolean requestSetFlag(ParcelUuid parcelUuid, String flag, boolean addNotRemove)
            throws RemoteException {
        mLogger.d(
                "requestSetFlag(uuid: "
                        + shortenUuid(parcelUuid)
                        + ", flag: "
                        + flag
                        + ", addNotRemove: "
                        + addNotRemove
                        + ")");
        mLogWrapper.d(REQUEST_SET_EXTRA_DATA).add(parcelUuid).add(flag).add(addNotRemove).write();

        return !TextUtils.isEmpty(flag);
    }

    @Override
    public boolean requestRemove(ParcelUuid parcelUuid) throws RemoteException {
        mLogger.d("requestRemove(uuid: " + shortenUuid(parcelUuid) + ")");
        mLogWrapper.d(REQUEST_SET_EXTRA_DATA).add(parcelUuid).write();

        return true;
    }
}
