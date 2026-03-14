/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "logdogd.h"
#include "CpuComClient.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {


CpuComClient::CpuComClient()
    : m_libCpuCom(ICpuCom::create())
    , m_onReceiveCommandCallback(nullptr)
{
    LDD_DEBUG_LOG("[CpuComClient::%s] CpuComClient create.", __FUNCTION__);
    if (m_libCpuCom)
    {
        m_libCpuCom->setErrorCallback(this);
    }
}

bool CpuComClient::subscribe(const CpuCommand command)
{
    LDD_DEBUG_LOG("[CpuComClient::%s(%d)] start.", __FUNCTION__, __LINE__);
    bool ret = true;
    if(m_libCpuCom)
    {
        LDD_INFO_LOG("[CpuComClient::%s(%d)] subscribe -> [%x, %x]", __FUNCTION__, __LINE__, command.first, command.second);
        m_libCpuCom->subscribe(command, this);
    }
    else
    {
        LDD_ERROR_LOG("[CpuComClient::%s(%d)] CpuCom is nullptr.", __FUNCTION__, __LINE__);
        ret = false;
    }

    LDD_DEBUG_LOG("[CpuComClient::%s(%d)] end.", __FUNCTION__, __LINE__);
    return ret;
}

bool CpuComClient::send(const CpuCommand command, const std::vector<uint8_t> &data)
{
    LDD_DEBUG_LOG("[CpuComClient::%s(%d)] start.", __FUNCTION__, __LINE__);
    bool ret = true;
    if(m_libCpuCom)
    {
        std::string tmp = CpuComClient::dataToStr(data);
        LDD_INFO_LOG("[CpuComClient::%s(%d)] M->V: cmd=%x%x, len=%lu, dat=%s", __FUNCTION__, __LINE__, command.first, command.second, data.size(), tmp.c_str());
        m_libCpuCom->send(command, data);
    }
    else
    {
        LDD_ERROR_LOG("[CpuComClient::%s(%d)] CpuCom is nullptr.", __FUNCTION__, __LINE__);
        ret = false;
    }

    LDD_DEBUG_LOG("[CpuComClient::%s(%d)] end.", __FUNCTION__, __LINE__);
    return ret;
}

std::string CpuComClient::dataToStr(const std::vector<uint8_t> &data, const std::string& separator)
{
    char buf[3];
    std::string tmp = "";
    bool hasSeparator = !separator.empty();

    for (auto itr = data.begin(); itr != data.end(); ++itr)
    {
        snprintf(buf, sizeof(buf), "%02x", *itr);
        tmp += buf;

        if (itr != std::prev(data.end(),1) && hasSeparator)
        {
            tmp += separator;
        }
    }

    return tmp;
}

void CpuComClient::onReceiveCommand(const CpuCommand &command, const std::vector<uint8_t> &payload)
{
    LDD_DEBUG_LOG("[CpuComClient::%s(%d)] start.", __FUNCTION__, __LINE__);

    if (m_onReceiveCommandCallback)
    {
        m_onReceiveCommandCallback(command, payload);
    }

    LDD_DEBUG_LOG("[CpuComClient::%s(%d)] end.", __FUNCTION__, __LINE__);
}

void CpuComClient::onError(const CpuCommand& command, int errorCode)
{
    LDD_ERROR_LOG("[CpuComClient::%s] Cmnd: 0x%2x SubCmnd: 0x%2x Error: %d\n", __FUNCTION__, command.first, command.second, errorCode);
}

} 
} 
} 
