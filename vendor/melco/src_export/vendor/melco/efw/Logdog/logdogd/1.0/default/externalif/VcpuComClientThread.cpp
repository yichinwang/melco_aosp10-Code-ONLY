/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "cutils/properties.h"

#include "logdogd.h"
#include "EventLog.h"
#include "CpuComClient.h"
#include "VcpuComClientThread.h"
#include "../common/StringUtil.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

static const CpuCommand LDD_VCPU_EVENT_LOG_NOTIFY {0xD3, 0x85};
static const CpuCommand LDD_VCPU_M_CPU_REBOOT_REQUEST {0x85, 0x17};
static const std::vector<uint8_t> LDD_VCPU_M_CPU_REBOOT_REQUEST_MODE_RESET = {0x02}; 

using mitsubishielectric::ahu::logdogdaemon::StringUtil;

VcpuComClientThread::VcpuComClientThread()
    : ThreadBase("vcpucomclient")
    , mp_cpuComClient(nullptr)
    , m_initialized(false)
{
    setSleepTime(20); 
}


void VcpuComClientThread::threadProc()
{
    if (!m_initialized)
    {
        char value[PROPERTY_VALUE_MAX] = {'\0'};
        property_get("vendor.vpstart", value, "");
        LDD_DEBUG_LOG("[VcpuComClientThread::%s] vendor.vpstart = \"%s\" .", __FUNCTION__, value);

        if (strcmp(value, "start") == 0)
        {
            mp_cpuComClient = new CpuComClient();
            mp_cpuComClient->addReceiveCommandCallback(std::bind(&VcpuComClientThread::onReceiveCommandCallback, this, std::placeholders::_1, std::placeholders::_2) ); 

            mp_cpuComClient->subscribe(LDD_VCPU_EVENT_LOG_NOTIFY);

            m_initialized = true;
            LDD_INFO_LOG("[VcpuComClientThread::%s] Initialization complete.", __FUNCTION__);
            setSleepTime(0); 
        }
    }
}

bool VcpuComClientThread::sendMCPURebootRequest()
{
    bool ret = false;
    if(mp_cpuComClient)
    {
        LDD_INFO_LOG("[VcpuComClientThread::%s] Send M-CPU reboot request.", __FUNCTION__);
        mp_cpuComClient->send(LDD_VCPU_M_CPU_REBOOT_REQUEST, LDD_VCPU_M_CPU_REBOOT_REQUEST_MODE_RESET);
        ret = true;
    }

    return ret;
}

void VcpuComClientThread::onReceiveCommandCallback(const CpuCommand &command, const std::vector<uint8_t> &payload)
{
    LDD_DEBUG_LOG("[VcpuComClientThread::%s(%d)] start.", __FUNCTION__, __LINE__);

    LDD_DEBUG_LOG("[VcpuComClientThread::%s(%d)] V->M: cmd=%x%x, len=%lu, dat=%s"
        , __FUNCTION__, __LINE__, command.first, command.second, payload.size(), CpuComClient::dataToStr(payload).c_str());

    if (command == LDD_VCPU_EVENT_LOG_NOTIFY)
    {
        
        EventLog::addEventLog(payload);
        LDD_DEBUG_LOG("[VcpuComClientThread::%s] ReceiveCommand is EVENT_LOG_NOTIFY", __FUNCTION__);
    }

    LDD_DEBUG_LOG("[VcpuComClientThread::%s(%d)] end.", __FUNCTION__, __LINE__);
}

}
}
}
