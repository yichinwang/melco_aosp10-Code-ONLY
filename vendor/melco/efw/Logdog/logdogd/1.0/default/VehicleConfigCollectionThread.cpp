/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include "VehicleConfigCollectionThread.h"
#include "externalif/VehicleConfigClient.h"
#include "common/CommandUtil.h"
#include "logdogd.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

VehicleConfigCollectionThread::VehicleConfigCollectionThread(std::string dirPath, int msec)
 : TimeoutThreadBase("vehicleconfigco", msec),
   m_dirPath(dirPath)
{
}

void VehicleConfigCollectionThread::threadProc()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    if (VehicleConfigClient::getInstance().isVcdRunning())
    {
        execVehicleConfigCollection();
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void VehicleConfigCollectionThread::execVehicleConfigCollection()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    std::string saveDir = m_dirPath + "/" + LDD_VEHICLE_CONFIG_DIR_NAME;
    std::vector<KeyInfo> keyInfo;

    LDD_INFO_LOG("[%s(%d)] getAllKeys start.", __FUNCTION__, __LINE__);
    int resultAll = VehicleConfigClient::getInstance().getAllKeys(keyInfo);
    LDD_INFO_LOG("[%s(%d)] getAllKeys end(result:%d size:%ld).", __FUNCTION__, __LINE__, resultAll, keyInfo.size());

    if ((resultAll == ERR_SUCCESS) && (keyInfo.size() > 0))
    {
        
        CommandUtil::createDirectory(saveDir);

        int success = 0;
        for (size_t i = 0 ; i < keyInfo.size() ; i++)
        {
            int result = ERR_FAILED;

            switch(keyInfo[i].second)
            {
                case KeyType::Byte:
                {
                    uint8_t byte_value;
                    result = VehicleConfigClient::getInstance().getByte(keyInfo[i].first, byte_value);
                    if (result == ERR_SUCCESS)
                    {
                        
                        saveConfigFile(saveDir, keyInfo[i].first, LDD_VEHICLE_CONFIG_EXTENSION_BYTE, &byte_value, sizeof(byte_value));
                        ++success;
                        LDD_DEBUG_LOG("[%s(%d)] Vehicle Config Byte data get Success![key:%s]", __FUNCTION__, __LINE__, keyInfo[i].first.c_str());
                    }
                    else
                    {
                        LDD_WARN_LOG("[%s(%d)] Vehicle Config Byte data get failure![key:%s]", __FUNCTION__, __LINE__, keyInfo[i].first.c_str());
                    }
                    break;
                }
                case KeyType::Int:
                {
                    int32_t int_value;
                    result = VehicleConfigClient::getInstance().getInt(keyInfo[i].first, int_value);
                    if (result == ERR_SUCCESS)
                    {
                        
                        saveConfigFile(saveDir, keyInfo[i].first, LDD_VEHICLE_CONFIG_EXTENSION_INT, &int_value, sizeof(int_value));
                        ++success;
                        LDD_DEBUG_LOG("[%s(%d)] Vehicle Config Int data get Success![key:%s]", __FUNCTION__, __LINE__, keyInfo[i].first.c_str());
                    }
                    else
                    {
                        LDD_WARN_LOG("[%s(%d)] Vehicle Config Int data get failure![key:%s]", __FUNCTION__, __LINE__, keyInfo[i].first.c_str());
                    }
                    break;
                }
                case KeyType::String:
                {
                    std::string str_value;
                    result = VehicleConfigClient::getInstance().getString(keyInfo[i].first, str_value);
                    if (result == ERR_SUCCESS)
                    {
                        
                        saveConfigFile(saveDir, keyInfo[i].first, LDD_VEHICLE_CONFIG_EXTENSION_STRING, str_value.c_str(), str_value.size());
                        ++success;
                        LDD_DEBUG_LOG("[%s(%d)] Vehicle Config String data get Success![key:%s]", __FUNCTION__, __LINE__, keyInfo[i].first.c_str());
                    }
                    else
                    {
                        LDD_WARN_LOG("[%s(%d)] Vehicle Config String data get failure![key:%s]", __FUNCTION__, __LINE__, keyInfo[i].first.c_str());
                    }
                    break;
                }
                case KeyType::ByteArray:
                {
                    std::vector<uint8_t> byte_values;
                    result = VehicleConfigClient::getInstance().getByteArray(keyInfo[i].first, byte_values);
                    if (result == ERR_SUCCESS)
                    {
                        
                        saveConfigFile(saveDir, keyInfo[i].first, LDD_VEHICLE_CONFIG_EXTENSION_BYTE_ARRAY, byte_values.data(), sizeof(uint8_t) * byte_values.size());
                        ++success;
                        LDD_DEBUG_LOG("[%s(%d)] Vehicle Config ByteArray data get Success![key:%s]", __FUNCTION__, __LINE__, keyInfo[i].first.c_str());
                    }
                    else
                    {
                        LDD_WARN_LOG("[%s(%d)] Vehicle Config ByteArray data get failure![key:%s]", __FUNCTION__, __LINE__, keyInfo[i].first.c_str());
                    }
                    break;
                }
                default:
                {
                    LDD_WARN_LOG("[%s(%d)] Vehicle Config key type error.[key:%s keyType:%d]", __FUNCTION__, __LINE__, keyInfo[i].first.c_str(), keyInfo[i].second);
                    break;
                }
            }
        }

        LDD_INFO_LOG("[%s(%d)] Number of VehicleConfig collections.[%d/%ld]", __FUNCTION__, __LINE__, success, keyInfo.size());
    }
    else
    {
        LDD_WARN_LOG("[%s(%d)] Vehicle Config key get failure!(result:%d size:%ld)", __FUNCTION__, __LINE__, resultAll, keyInfo.size());
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void VehicleConfigCollectionThread::saveConfigFile(const std::string saveDir, const std::string key, const std::string extension, const void* data, const unsigned int dataSize)
{
    
    std::string filePath = saveDir + "/" + key + extension;
    FILE* file =  CommandUtil::openFile(filePath, "wb");
    if (file != NULL)
    {
        unsigned int written = CommandUtil::writeFile(file, data, dataSize);
        if (written != dataSize)
        {
            LDD_WARN_LOG("[%s(%d)] Vehicle Config write file error.[file:%s total:%d written:%d]",
                __FUNCTION__, __LINE__, filePath.c_str(), dataSize, written);
        }
        CommandUtil::closeFile(file);
    }
    else
    {
        LDD_WARN_LOG("[%s(%d)] Vehicle Config open file error.[file:%s errno:%d]",
            __FUNCTION__, __LINE__, filePath.c_str(), errno);
    }
}

}
}
}
