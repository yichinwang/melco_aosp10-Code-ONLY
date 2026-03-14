/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.cpucom;

import com.mitsubishielectric.ahu.appservice.ota.common.unpacker.versioning.VCPUVersion;

public interface IVcpuVersionListener {

    void onVersionResolved(VCPUVersion version);
}
