/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "libVehicleConfigInternal.h"
#include "Log.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {
namespace impl {

using common::DisplayTypeDecInt32;
using common::DisplayTypeString;

void InitializeLibVehicleConfigInternalLogMessages()
{
    // clang-format off
    const common::LogMessageFormats logMessages = {
        // Error messages
        {LogID::KeyNotExist,         "error: key does not exist: errno: %d, key: %-64.64s\n", {DisplayTypeDecInt32("Errno"), DisplayTypeString(64, "Key")}},
        {LogID::InvalidKey,          "error: invalid key: %-64.64s\n", {DisplayTypeString(64, "Key")}},
        {LogID::GetSizeError,        "error: get size: errno: %d, key: %-64.64s\n", {DisplayTypeDecInt32("Errno"), DisplayTypeString(64, "Key")}},
        {LogID::GetDataError,        "error: get data: errno: %d, key: %-64.64s\n", {DisplayTypeDecInt32("Errno"), DisplayTypeString(64, "Key")}},
        {LogID::GetProxiConfigError, "error: get PROXI config: errno: %d\n", {DisplayTypeDecInt32("Errno")}},
        {LogID::SetDataError,        "error: set data: errno: %d,  key: %-64.64s\n", {DisplayTypeDecInt32("Errno"), DisplayTypeString(64, "Key")}},
        {LogID::InitAllConfigsError, "error: initialize all configs: errno: %d\n", {DisplayTypeDecInt32("Errno")}},
        {LogID::GetAllKeysError,     "error: get all keys: errno: %d\n", {DisplayTypeDecInt32("Errno")}},
        {LogID::BitLimitError,       "error: bit limit: value: %d out of bounds: [0..%d]\n", {DisplayTypeDecInt32("Value"), DisplayTypeDecInt32("Upper bound")}},
        {LogID::NumericLimitError,   "error: PROXI numeric limit: out of int16_t bounds\n"},
        {LogID::BitConfigError,      "error: bit config: bitsize: %d + bitoffset: %d > 8\n", {DisplayTypeDecInt32("Bit size"), DisplayTypeDecInt32("Bit offset")}},
        {LogID::UnknownType,         "error: unknown PROXI config type\n"},
        {LogID::UnableParseKey,      "error: unable to parse PROXI config, key: %-64.64s\n", {DisplayTypeString(64, "Key")}},
        {LogID::InvalidProxiConfig,  "error: invalid PROXI config\n"},
        {LogID::InvalidProxiType,    "error: PROXI config has incompatible type with calling function\n"},
        {LogID::UnableMakeDirs,      "error: unable to create dirs: errno: %d\n", {DisplayTypeDecInt32("Errno")}},
        {LogID::BrokenData,          "error: data of the following key is broken: %-64.64s\n", {DisplayTypeString(64, "Key")}},
        // Info Messages
        {LogID::ResultSuccess,       "result: success\n"},
        {LogID::GetByteStart,        "get Byte with key: %-64.64s\n", {DisplayTypeString(64, "Key")}},
        {LogID::GetIntStart,         "get Int with key: %-64.64s\n", {DisplayTypeString(64, "Key")}},
        {LogID::GetStringStart,      "get String with key: %-64.64s\n", {DisplayTypeString(64, "Key")}},
        {LogID::GetByteArrayStart,   "get ByteArray with key: %-64.64s\n", {DisplayTypeString(64, "Key")}},
        {LogID::GetValueSizeStart,   "get Value Size with key: %-64.64s\n", {DisplayTypeString(64, "Key")}},
        {LogID::GetAllKeysStart,     "get All Keys\n"},
        {LogID::SetByteStart,        "set Byte with key: %-64.64s\n", {DisplayTypeString(64, "Key")}},
        {LogID::SetIntStart,         "set Int with key: %-64.64s\n", {DisplayTypeString(64, "Key")}},
        {LogID::SetStringStart,      "set String with key: %-64.64s\n", {DisplayTypeString(64, "Key")}},
        {LogID::SetByteArrayStart,   "set ByteArray with key: %-64.64s\n", {DisplayTypeString(64, "Key")}},
        {LogID::InitAllConfigStart,  "initialize all configs to default\n"},
        {LogID::DaemonStarted,       "Daemon Started\n"},
        {LogID::DaemonStopped,       "Daemon Stopped\n"},
    };
    // clang-format on
    common::InitializeFunctionID(common::FunctionID::vc_daemon, logMessages);
}

void TerminateLibVehicleConfigInternalLogMessages()
{
    common::TerminateFunctionID(common::FunctionID::vc_daemon);
}

}  // namespace impl
}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
