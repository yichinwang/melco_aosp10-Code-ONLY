/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleConfigReaderInternal.h"
#include "Error.h"
#include "IDataManager.h"
#include "Log.h"
#include "libVehicleConfigInternal.h"

#include <sys/types.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {

namespace impl {

using common::ERR_FAILED;
using common::ERR_SUCCESS;
using common::MLOGI;

VehicleConfigReaderInternal::VehicleConfigReaderInternal(std::unique_ptr<IDataManager> dataManager)
    : mManager(std::move(dataManager))
{
}

VehicleConfigReaderInternal::~VehicleConfigReaderInternal() {}

int VehicleConfigReaderInternal::getByte(const std::string& key, uint8_t& value) const
{
    MLOGI(common::FunctionID::vc_daemon, LogID::GetByteStart, key.c_str());
    std::vector<uint8_t> tmp(sizeof(uint8_t));
    bool isOk = mManager->getData(key, KeyType::Byte, tmp);
    if (isOk) {
        value = *tmp.data();
        MLOGI(common::FunctionID::vc_daemon, LogID::ResultSuccess);
    }

    return (isOk) ? ERR_SUCCESS : ERR_FAILED;
}

int VehicleConfigReaderInternal::getInt(const std::string& key, int32_t& value) const
{
    MLOGI(common::FunctionID::vc_daemon, LogID::GetIntStart, key.c_str());
    std::vector<uint8_t> tmp(sizeof(int32_t));
    bool isOk = mManager->getData(key, KeyType::Int, tmp);
    if (isOk) {
        value = *reinterpret_cast<int32_t const*>(tmp.data());
        MLOGI(common::FunctionID::vc_daemon, LogID::ResultSuccess);
    }

    return (isOk) ? ERR_SUCCESS : ERR_FAILED;
}

int VehicleConfigReaderInternal::getString(const std::string& key, std::string& value) const
{
    MLOGI(common::FunctionID::vc_daemon, LogID::GetStringStart, key.c_str());
    std::vector<uint8_t> tmp;
    bool isOk = mManager->getData(key, KeyType::String, tmp);
    if (isOk) {
        value = std::string(tmp.begin(), tmp.end());
        MLOGI(common::FunctionID::vc_daemon, LogID::ResultSuccess);
    }

    return (isOk) ? ERR_SUCCESS : ERR_FAILED;
}

int VehicleConfigReaderInternal::getByteArray(const std::string& key,
                                              std::vector<uint8_t>& value) const
{
    MLOGI(common::FunctionID::vc_daemon, LogID::GetByteArrayStart, key.c_str());
    bool isOk = mManager->getData(key, KeyType::ByteArray, value);
    if (isOk) {
        MLOGI(common::FunctionID::vc_daemon, LogID::ResultSuccess);
    }

    return (isOk) ? ERR_SUCCESS : ERR_FAILED;
}

int VehicleConfigReaderInternal::getValueSizeInBytes(const std::string& key, size_t& value) const
{
    MLOGI(common::FunctionID::vc_daemon, LogID::GetValueSizeStart, key.c_str());
    bool isOk = mManager->getSize(key, KeyType::ByteArray, value);
    if (isOk)
        MLOGI(common::FunctionID::vc_daemon, LogID::ResultSuccess);

    return (isOk) ? ERR_SUCCESS : ERR_FAILED;
}

int VehicleConfigReaderInternal::getAllKeys(std::vector<KeyInfo>& keys) const
{
    MLOGI(common::FunctionID::vc_daemon, LogID::GetAllKeysStart);
    bool isOk = mManager->getAllKeys(keys);
    if (isOk)
        MLOGI(common::FunctionID::vc_daemon, LogID::ResultSuccess);

    return (isOk) ? ERR_SUCCESS : ERR_FAILED;
}

}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
