/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.extnetservice.logdog;

import android.net.LinkAddress;
import android.os.ParcelUuid;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.ResultCode;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.entity.ChangeAvailableEvent;
import com.mitsubishielectric.ahu.efw.lib.extnetservice.extnetdclient.NetworkDeviceInformation;

public interface LogMessageBuilder {
    LogMessageBuilder add(int integer);

    LogMessageBuilder add(boolean bool);

    LogMessageBuilder add(String string, boolean useCustomLength);

    LogMessageBuilder d(String string);

    LogMessageBuilder add(LinkAddress address);

    LogMessageBuilder add(ParcelUuid uuid);

    LogMessageBuilder add(ResultCode code);

    LogMessageBuilder add(NetworkDeviceInformation info);

    LogMessageBuilder add(ChangeAvailableEvent event);

    LogMessageBuilder add(Object o);

    int write();
}
