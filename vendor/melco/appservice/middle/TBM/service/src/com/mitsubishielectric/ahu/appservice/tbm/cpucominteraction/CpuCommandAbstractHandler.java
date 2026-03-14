/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;

import java.util.List;

abstract class CpuCommandAbstractHandler extends ICpuComServiceListener.Stub {
    abstract List<CpuCommand> getSubscriptionList();
}
