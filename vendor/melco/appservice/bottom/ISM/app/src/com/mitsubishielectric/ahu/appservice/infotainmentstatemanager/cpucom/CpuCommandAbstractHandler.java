/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.cpucom;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import java.util.List;

public abstract class CpuCommandAbstractHandler extends ICpuComServiceListener.Stub {
    abstract List<CpuCommand> getSubscriptionList();

    abstract List<CpuCommand> getRequestList();
}
