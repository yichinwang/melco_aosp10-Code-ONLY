/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "VehicleConfigClient.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

std::mutex VehicleConfigClient::mtx_eol;
VehicleConfigClient* VehicleConfigClient::m_instance = nullptr;

VehicleConfigClient& VehicleConfigClient::getInstance()
{
    if(m_instance == nullptr)
    {
        m_instance = new VehicleConfigClient();
    }

    return *m_instance;
}

void VehicleConfigClient::initialize()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    
    m_eolResetFlag = LDD_VC_EOL_RESET_UNKNOWN;

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

bool VehicleConfigClient::isVcdRunning()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    static bool isRunning = false;

    if (!isRunning)
    {
        char value[PROPERTY_VALUE_MAX];
        property_get("vendor.vcd", value, "");
        LDD_INFO_LOG("[%s(%d)] get vendor.vcd[%s]", __FUNCTION__, __LINE__, value);
        if (strcmp(value, "running") == 0)
        {
            isRunning = true;
        }
    }

    LDD_DEBUG_LOG("[%s(%d)] end(%d).", __FUNCTION__, __LINE__, isRunning);

    return isRunning;
}

bool VehicleConfigClient::isAllLogCollection()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    bool allLogCollection = false;

    if (m_eolResetFlag == LDD_VC_EOL_RESET_UNKNOWN)
    {
        updateInnerEOLResetFlag();
    }

    
    
    if (m_eolResetFlag == LDD_VC_EOL_RESET_NOT_EXECUTED)
    {
        allLogCollection = true;
    }

    LDD_DEBUG_LOG("[%s(%d)] end(%d).", __FUNCTION__, __LINE__, allLogCollection);

    return allLogCollection;
}

int VehicleConfigClient::getEOLResetFlagStatus()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    if (m_eolResetFlag == LDD_VC_EOL_RESET_UNKNOWN)
    {
        updateInnerEOLResetFlag();
    }

    LDD_DEBUG_LOG("[%s(%d)] end(%d).", __FUNCTION__, __LINE__, m_eolResetFlag);

    return m_eolResetFlag;
}

void VehicleConfigClient::updateInnerEOLResetFlag()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::lock_guard<std::mutex> lock(mtx_eol);

    if (m_eolResetFlag == LDD_VC_EOL_RESET_UNKNOWN)
    {
        if (isVcdRunning())
        {
            uint8_t byte_value = 0;
            int result = getByte("EOL_NON_RESET_FLAG", byte_value);

            if (result == ERR_SUCCESS)
            {
                LDD_INFO_LOG("[%s(%d)] Vehicle Config 'EOL_NON_RESET_FLAG' get Success![%d]", __FUNCTION__, __LINE__, byte_value);
                m_eolResetFlag = byte_value;
            }
            else
            {
                LDD_WARN_LOG("[%s(%d)] Vehicle Config 'EOL_NON_RESET_FLAG' get failure!", __FUNCTION__, __LINE__);
                m_eolResetFlag = LDD_VC_EOL_RESET_EXECUTED;
            }

            LDD_INFO_LOG("[%s(%d)] EOL_NON_RESET_FLAG:%d", __FUNCTION__, __LINE__, m_eolResetFlag);
        }
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

IVehicleConfigReader* VehicleConfigClient::acquireVcfgReader()
{
    if (!m_reader)
    {
        m_reader = IVehicleConfigReader::create();
    }

    return m_reader.get();
}

int VehicleConfigClient::getByte(const std::string& key, uint8_t& value)
{
    return acquireVcfgReader()->getByte(key, value);
}

int VehicleConfigClient::getInt(const std::string& key, int32_t& value)
{
    return acquireVcfgReader()->getInt(key, value);
}

int VehicleConfigClient::getString(const std::string& key, std::string& value)
{
    return acquireVcfgReader()->getString(key, value);
}

int VehicleConfigClient::getByteArray(const std::string& key, std::vector<uint8_t>& value)
{
    return acquireVcfgReader()->getByteArray(key, value);
}

int VehicleConfigClient::getAllKeys(std::vector<KeyInfo>& keys)
{
    return acquireVcfgReader()->getAllKeys(keys);
}

}
}
}
