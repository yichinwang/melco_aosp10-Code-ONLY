/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleHalLog.h"

namespace vendor {
namespace hardware {
namespace automotive {
namespace vehicle {
namespace V1_0 {

void initLogMessages()
{
    using namespace com::mitsubishielectric::ahu::common;

    constexpr auto STR_MAX = 128;

    const LogMessageFormats logMessages = {
        {LogId::debug, "VHAL: %s", {DisplayTypeString{STR_MAX, "msg"}}},

        {LogId::CpuComSubscription_onReceiveCommand,
         "VHAL: CpuComSubscription::onReceive: Received [%02x,%02x] %s",
         {DisplayTypeHexUInt8{"command"}, DisplayTypeHexUInt8{"subcommand"},
          DisplayTypeString{1024, "data"}}},

        {LogId::CpuComSubscription_subscribedToCommand,
         "VHAL: CpuComSubscription::subscribe: Subscribed to cmd [%02x,%02x]",
         {DisplayTypeHexUInt8{"command"}, DisplayTypeHexUInt8{"subcommand"}}},

        {LogId::CpuComSubscription_already_subscribed,
         "VHAL: CpuComSubscription::subscribe: Already subscribed to cmd [%02x,%02x]",
         {DisplayTypeHexUInt8{"command"}, DisplayTypeHexUInt8{"subcommand"}}},

        {LogId::CpuComClient_connected,
         "VHAL: CpuComClient::connect: Connected to the CpuCom daemon"},
        {LogId::CpuComClient_onConnectionClosed, "VHAL: CpuComClient::onConnectionClosed"},
        {LogId::CpuComClient_onError,
         "VHAL: CpuComClient::onError: CMD [%02x,%02x]."
         "ErrorCode: '%d'",
         {DisplayTypeHexUInt8{"command"}, DisplayTypeHexUInt8{"subcommand"},
          DisplayTypeDecInt32{"errorCode"}}},

        {LogId::VehicleSpeedStorage_get,
         "VHAL: VehicleSpeedStorage::getVehicleSpeed: Speed: '%f'",
         {DisplayTypeFloat{"speed"}}},

        {LogId::VehicleSpeedStorage_receive,
         "VHAL: VehicleSpeedStorage::onReceive: Speed: '%f'",
         {DisplayTypeFloat{"speed"}}},
    };

    InitializeFunctionID(VHAL_FUNC_ID, logMessages);
}

void terminateLogMessages()
{
    using com::mitsubishielectric::ahu::common::TerminateFunctionID;
    TerminateFunctionID(VHAL_FUNC_ID);
}

}  // namespace V1_0
}  // namespace vehicle
}  // namespace automotive
}  // namespace hardware
}  // namespace vendor