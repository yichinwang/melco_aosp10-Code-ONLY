/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleConfigWriterInternal.h"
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

VehicleConfigWriterInternal::VehicleConfigWriterInternal(std::unique_ptr<IDataManager> dataManager)
    : mManager(std::move(dataManager))
{
}

VehicleConfigWriterInternal::~VehicleConfigWriterInternal() {}

int VehicleConfigWriterInternal::setByte(const std::string& key, uint8_t value) const
{
    MLOGI(common::FunctionID::vc_daemon, LogID::SetByteStart, key.c_str());
    bool isOk = mManager->setData(key, KeyType::Byte, {value});
    if (isOk)
        MLOGI(common::FunctionID::vc_daemon, LogID::ResultSuccess);

    return (isOk) ? ERR_SUCCESS : ERR_FAILED;
}

int VehicleConfigWriterInternal::setInt(const std::string& key, int32_t value) const
{
    MLOGI(common::FunctionID::vc_daemon, LogID::SetIntStart, key.c_str());
    bool isOk;
    union {
        uint8_t b[sizeof(int32_t)];
        int32_t i;
    } tmp;

    tmp.i = value;

    isOk = mManager->setData(key, KeyType::Int, {std::begin(tmp.b), std::end(tmp.b)});
    if (isOk)
        MLOGI(common::FunctionID::vc_daemon, LogID::ResultSuccess);

    return (isOk) ? ERR_SUCCESS : ERR_FAILED;
}

int VehicleConfigWriterInternal::setString(const std::string& key, const std::string& value) const
{
    MLOGI(common::FunctionID::vc_daemon, LogID::SetStringStart, key.c_str());
    bool isOk;
    isOk = mManager->setData(key, KeyType::String, {value.begin(), value.end()});
    if (isOk)
        MLOGI(common::FunctionID::vc_daemon, LogID::ResultSuccess);

    return (isOk) ? ERR_SUCCESS : ERR_FAILED;
}

int VehicleConfigWriterInternal::setByteArray(const std::string& key,
                                              const uint8_t* value,
                                              size_t valueSize) const
{
    MLOGI(common::FunctionID::vc_daemon, LogID::SetByteArrayStart, key.c_str());
    bool isOk;
    isOk = mManager->setData(key, KeyType::ByteArray, {value, value + valueSize});
    if (isOk)
        MLOGI(common::FunctionID::vc_daemon, LogID::ResultSuccess);

    return (isOk) ? ERR_SUCCESS : ERR_FAILED;
}

int VehicleConfigWriterInternal::initializeAllConfig() const
{
    MLOGI(common::FunctionID::vc_daemon, LogID::InitAllConfigStart);
    bool isOk = mManager->initializeAllConfig();
    if (isOk)
        MLOGI(common::FunctionID::vc_daemon, LogID::ResultSuccess);

    return (isOk) ? ERR_SUCCESS : ERR_FAILED;
}

}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
