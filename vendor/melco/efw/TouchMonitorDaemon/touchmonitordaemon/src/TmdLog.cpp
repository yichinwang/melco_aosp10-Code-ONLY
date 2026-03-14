/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

void initLogMessages()
{
    using namespace com::mitsubishielectric::ahu::common;
    constexpr auto STR_MAX = 128;

    const LogMessageFormats motionEventMessages = {
        {MotionLogId::MotionEvent,
         "Type %u, Code %u, Val %d",
         {DisplayTypeDecUInt16{"type"}, DisplayTypeDecUInt16{"code"},
          DisplayTypeDecInt32{"value"}}},
    };

    const LogMessageFormats tmdMessages = {
        {LogId::debug, "TMD: %s", {DisplayTypeString{STR_MAX, "msg"}}},
        {LogId::TouchMonitorDaemonServer_cannotStart, "TMD: cannot start server"},
        {LogId::TouchMonitorDaemonServer_start,
         "TMD: TouchMonitorDaemonServer: start call from %s",
         {DisplayTypeString{STR_MAX, "uuid"}}},
        {LogId::TouchMonitorDaemonServer_stop,
         "TMD: TouchMonitorDaemonServer: stop call from %s",
         {DisplayTypeString{STR_MAX, "uuid"}}},
        {LogId::TouchMonitorDaemonServer_newConnection,
         "TMD: TouchMonitorDaemonServer: %s connected",
         {DisplayTypeString{STR_MAX, "uuid"}}},
        {LogId::TouchMonitorDaemonServer_closedConnection,
         "TMD: TouchMonitorDaemonServer: %s disconnected",
         {DisplayTypeString{STR_MAX, "uuid"}}},

        {LogId::FsPollEventHandler_unknownEvent,
         "TMD: FsPollEventHandler: Got unknown event for name %s",
         {DisplayTypeString{STR_MAX, "name"}}},
        {LogId::InotifyControl_cantInitializeInotify,
         "TMD: InotifyControl: Cannnot add inotify watch, errno %d",
         {DisplayTypeDecInt32{"errno"}}},

        {LogId::InputEventMonitor_deviceOpened,
         "TMD: InputEventMonitor: Device %s opened",
         {DisplayTypeString{STR_MAX, "device"}}},
        {LogId::InputEventMonitor_cantOpenDevice,
         "TMD: InputEventMonitor: Cannot open device %s",
         {DisplayTypeString{STR_MAX, "device"}}},
        {LogId::InputEventMonitor_closingDevice,
         "TMD: InputEventMonitor: Closing device %s",
         {DisplayTypeString{STR_MAX, "device"}}},
        {LogId::InputEventMonitor_closeDeviceNoDevice,
         "TMD: InputEventMonitor: Unknown device %s",
         {DisplayTypeString{STR_MAX, "device"}}},

        {LogId::PollController_failedToAddFd,
         "TMD: PollController: Failed to add fd, errno %d",
         {DisplayTypeDecInt32{"errno"}}},
        {LogId::PollController_failedToDeleteFd,
         "TMD: PollController: Failed to delete fd, errno %d",
         {DisplayTypeDecInt32{"errno"}}},
        {LogId::PollController_stopPolling, "TMD: PollController: Stop polling"},

        {LogId::ApiHandler_doubleStart, "TMD: ApiHandler: Attempt to double start."},
    };

    InitializeFunctionID(FuncId::MOTION_EVENT_ID, motionEventMessages);
    InitializeFunctionID(FuncId::TMD_ID, tmdMessages);
}

void terminateLogMessages()
{
    using com::mitsubishielectric::ahu::common::TerminateFunctionID;
    TerminateFunctionID(FuncId::TMD_ID);
    TerminateFunctionID(FuncId::MOTION_EVENT_ID);
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
