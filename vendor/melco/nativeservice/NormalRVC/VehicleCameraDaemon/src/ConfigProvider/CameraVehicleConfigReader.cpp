/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraVehicleConfigReader.h"
#include "Log/VehicleCameraDaemonLog.h"
#include <Error.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using common::ERR_FAILED;
using common::ERR_SUCCESS;

CameraVehicleConfigReader::CameraVehicleConfigReader(std::unique_ptr<IVehicleConfigReader> reader)
    : mReader(std::move(reader))
{
}

int CameraVehicleConfigReader::getByte(const std::string& key, uint8_t& value) const
{
    int result{ERR_FAILED};
    if (mReader) {
        result = mReader->getByte(key, value);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraVehicleConfigReader_getByte_Reader_is_unusable);
    }
    return result;
}

int CameraVehicleConfigReader::getInt(const std::string& key, int32_t& value) const
{
    int result{ERR_FAILED};
    if (mReader) {
        result = mReader->getInt(key, value);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraVehicleConfigReader_getInt_Reader_is_unusable);
    }
    return result;
}

int CameraVehicleConfigReader::getString(const std::string& key, std::string& value) const
{
    int result{ERR_FAILED};
    if (mReader) {
        result = mReader->getString(key, value);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraVehicleConfigReader_getString_Reader_is_unusable);
    }
    return result;
}

int CameraVehicleConfigReader::getByteArray(const std::string& key, uint8_t* value) const
{
    int result{ERR_FAILED};
    if (mReader) {
        result = mReader->getByteArray(key, value);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraVehicleConfigReader_getByteArray_Reader_is_unusable);
    }
    return result;
}

int CameraVehicleConfigReader::getByteArray(const std::string& key,
                                            std::vector<uint8_t>& value) const
{
    int result{ERR_FAILED};
    if (mReader) {
        result = mReader->getByteArray(key, value);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraVehicleConfigReader_getByteArray_Reader_is_unusable);
    }
    return result;
}

int CameraVehicleConfigReader::getValueSizeInBytes(const std::string& key, size_t& value) const
{
    int result{ERR_FAILED};
    if (mReader) {
        result = mReader->getValueSizeInBytes(key, value);
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraVehicleConfigReader_getValueSizeInBytes_Reader_is_unusable);
    }
    return result;
}

int CameraVehicleConfigReader::getAllKeys(std::vector<vehicleconfig::KeyInfo>& keys) const
{
    int result{ERR_FAILED};
    if (mReader) {
        result = mReader->getAllKeys(keys);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraVehicleConfigReader_getAllKeys_Reader_is_unusable);
    }
    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
