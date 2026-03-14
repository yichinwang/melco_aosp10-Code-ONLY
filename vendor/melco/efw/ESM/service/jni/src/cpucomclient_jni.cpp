/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "cpucomclient_jni.h"

#include "cpucom_provider.h"

#include "CpuCommand.h"

#include <vector>

using namespace com::mitsubishielectric::ahu::common;

JNIEXPORT void JNICALL
Java_com_mitsubishielectric_ahu_efw_extendedservicemanager_ExtSrvMngService_notifyVcpuAboutReRegisterService()
{
    // Send "Main Status Change notification (0x858F)"
    // to the V-CPU with "Self reboot" as "True".
    // Data1 = 10 (Self reboot)
    // Data2:Data3 = 1 (True)
    std::vector<uint8_t> data = {10, 0, 1};
    const CpuCommand SELF_REBOOT_COMMAND{0x85, 0x8F};

    auto cpuCom = getCpuCom();
    if (cpuCom) {
        cpuCom->send(SELF_REBOOT_COMMAND, data);
    }
}
