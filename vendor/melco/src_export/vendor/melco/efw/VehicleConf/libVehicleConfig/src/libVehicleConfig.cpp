/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "libVehicleConfig.h"
#include "Log.h"
#include "VehicleConfigLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {

using common::DisplayTypeBool;
using common::DisplayTypeDecInt32;
using common::DisplayTypeDecInt8;
using common::DisplayTypeDecUInt64;
using common::DisplayTypeString;

void InitializeLibVehicleConfigLogMessages()  // LCOV_EXCL_START
{
    // clang-format off
    const common::LogMessageFormats logMessages = {
        // Info Messages
        {LogID::ReaderCreated,          "ReaderCreated, initialized = %d, connected = %d", {DisplayTypeBool("initialized"), DisplayTypeBool("connected")}},
        {LogID::WriterCreated,          "WriterCreated, initialized = %d, connected = %d", {DisplayTypeBool("initialized"), DisplayTypeBool("connected")}},

        {LogID::GetByte,                "getByte, key: %s, value: %d, result: %d", {DisplayTypeString(impl::kLogDogStrSize, "key"), DisplayTypeDecInt8("value"), DisplayTypeDecInt32("result")}},
        {LogID::GetInt,                 "getInt, key: %s, value: %d, result: %d", {DisplayTypeString(impl::kLogDogStrSize, "key"), DisplayTypeDecInt32("value"), DisplayTypeDecInt32("result")}},
        {LogID::GetString,              "getString, key: %s, value: %s, result: %d", {DisplayTypeString(impl::kLogDogStrSize, "key"), DisplayTypeString(impl::kLogDogStrSize, "value"), DisplayTypeDecInt32("result")}},
        {LogID::GetByteArray,           "getByteArray, key: %s, value: %s, result: %d", {DisplayTypeString(impl::kLogDogStrSize, "key"), DisplayTypeString(impl::kLogDogStrSize, "value"), DisplayTypeDecInt32("result")}},
        {LogID::GetValueSizeInBytes,    "getValueSizeInBytes, key: %s, value: %d, result: %d", {DisplayTypeString(impl::kLogDogStrSize, "key"), DisplayTypeDecInt32("value"), DisplayTypeDecInt32("result")}},
        {LogID::GetAllKeys,             "getAllKeys, count: %zu, result: %d", {DisplayTypeDecUInt64("count"), DisplayTypeDecInt32("result")}},

        {LogID::SetByte,                "setByte, key: %s, value: %d, result: %d", {DisplayTypeString(impl::kLogDogStrSize, "key"), DisplayTypeDecInt8("value"), DisplayTypeDecInt32("result")}},
        {LogID::SetInt,                 "setInt, key: %s, value: %d, result: %d", {DisplayTypeString(impl::kLogDogStrSize, "key"), DisplayTypeDecInt32("value"), DisplayTypeDecInt32("result")}},
        {LogID::SetString,              "setString, key: %s, value: %s, result: %d", {DisplayTypeString(impl::kLogDogStrSize, "key"), DisplayTypeString(impl::kLogDogStrSize, "value"), DisplayTypeDecInt32("result")}},
        {LogID::SetByteArray,           "setByteArray, key: %s, value: %s, result: %d", {DisplayTypeString(impl::kLogDogStrSize, "key"), DisplayTypeString(impl::kLogDogStrSize, "value"), DisplayTypeDecInt32("result")}},
        {LogID::InitializeAllConfig,    "initializeAllConfig, result: %d", {DisplayTypeDecInt32("result")}},
        {LogID::DaemonResponseTimeout,  "VC daemon response timeout, Retry number : %d", {DisplayTypeDecInt32("attempt")}},
    };
    // clang-format on

    common::InitializeFunctionID(common::FunctionID::vc_lib, logMessages);
}

void TerminateLibVehicleConfigLogMessages()
{
    common::TerminateFunctionID(common::FunctionID::vc_lib);
}

// LCOV_EXCL_STOP

}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
