/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LibBootdLog.h"

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this needed solely for logging purposes
// and has no logic.

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace lib {

void InitializeLogMessages()
{
    using namespace ::com::mitsubishielectric::ahu::common;

    const LogMessageFormats libBootdLogMessages = {
        {LogId::SocketClient_listeningStarted, "libBootd: SocketClient: listening started."},
        {LogId::SocketClient_invalidSocket,
         "libBootd: SocketClient: can't start listening, invalid socket"},
        {LogId::IpcSender_sendingEvent,
         "libBootd: IpcSender: sending event '%s'",
         {DisplayTypeString{128, "event"}}},
        {LogId::IpcSender_invalidSocket, "libBootd: IpcSender: invalid socket"},
        {LogId::EarlyHmiClientImpl_onEventReceived_eventReceived,
         "libBootd: EarlyHmiClientImpl: Received known event '%s'",
         {DisplayTypeString{256, "eventName"}}},
        {LogId::EarlyHmiClientImpl_onEventReceived_invalidListener,
         "libBootd: EarlyHmiClientImpl: Pointer to listener is invalid, event - ''%s'",
         {DisplayTypeString{256, "eventName"}}},
        {LogId::EarlyHmiClientImpl_onEventReceived_unrecognizedEvent,
         "libBootd: EarlyHmiClientImpl: Received unrecognized event with code '%d', name - '%s'",
         {DisplayTypeDecInt32{"eventCode"}, DisplayTypeString{256, "eventName"}}},
        {LogId::VpsClientImpl_onEventReceived_eventReceived,
         "libBootd: VpsClientImpl: Received known event '%s'",
         {DisplayTypeString{256, "eventName"}}},
        {LogId::VpsClientImpl_onEventReceived_invalidListener,
         "libBootd: VpsClientImpl: Pointer to listener is invalid, event - ''%s'",
         {DisplayTypeString{256, "eventName"}}},
        {LogId::VpsClientImpl_onEventReceived_unrecognizedEvent,
         "libBootd: VpsClientImpl: Received unrecognized event with code '%d', name - '%s'",
         {DisplayTypeDecInt32{"eventCode"}, DisplayTypeString{256, "eventName"}}},
        {LogId::CameraDaemonClientImpl_onEventReceived_eventReceived,
         "libBootd: CameraDaemonClientImpl: Received known event '%s'",
         {DisplayTypeString{256, "eventName"}}},
        {LogId::CameraDaemonClientImpl_onEventReceived_invalidListener,
         "libBootd: CameraDaemonClientImpl: Pointer to listener is invalid, event - ''%s'",
         {DisplayTypeString{256, "eventName"}}},
        {LogId::CameraDaemonClientImpl_onEventReceived_unrecognizedEvent,
         "libBootd: CameraDaemonClientImpl: Received unrecognized event with code '%d', name - "
         "'%s'",
         {DisplayTypeDecInt32{"eventCode"}, DisplayTypeString{256, "eventName"}}},
    };

    InitializeFunctionID(LogFuncId::BOOTDL, libBootdLogMessages);
}

void TerminateLogMessages()
{
    using ::com::mitsubishielectric::ahu::common::TerminateFunctionID;
    TerminateFunctionID(LogFuncId::BOOTDL);
}

}  // namespace lib
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
