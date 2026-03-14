#include "Log.h"

using namespace com::mitsubishielectric::ahu;

namespace flags = com::mitsubishielectric::ahu::testflags;

enum LogID {
    DaemonStarted = 1,
    DaemonTerminated = 2,
    DaemonIsAlive = 3,
    RegisterListenerNetlinkSocket = 4,
    RegisterListenerPollingEvent = 5,
    RegisterListenerCommand = 6,
    ReceivedEventFromNetlinkSocket = 7,
    ReceivedEventPollingEvent = 8,
    ReceivedEventCommand = 9,
    SendNotification = 10,
    CpuComClient_start_CpuCom_is_not_initialized = 11,
    CpuComClient_CpuCom_is_terminated = 12,
    CpuComClient_SendNotification = 13,
    CpuComClient_started = 14,
    CpuComCommandListener_Received_ClearStatus = 15,
    CpuComCommandListener_Received_GeneralEnable = 16,
    CpuComCommandListener_Received_UnknownCommand = 17,
    CpuComCommandListener_Error = 18,
    DtcManager_NotificationHandler_Called = 19,
    DtcManager_ClearAllDtcEvent_Called = 20,
    DtcManager_ClearDtcEvent_Called = 21,
    DtcManager_ClearDtcEvent_WrongParams = 22,
    DtcManager_DisableNotification_Called = 23,
    Handler_TouchScreenLocked = 24,
    Handler_UsbMediaHubOpenCircuit = 25,
    Handler_UsbMediaHubOverCurrent = 26,
};

const common::LogMessageFormats checkMap = {
    {DaemonStarted, "DiagDaemon successfully started\n"},
    {DaemonTerminated, "DiagDaemon successfully terminated\n"},
    {DaemonIsAlive, "DiagDaemon is alive...\n"},
    {RegisterListenerNetlinkSocket, "Listener for Netlink Socket is registered\n"},
    {RegisterListenerPollingEvent, "Listener for Polling Event is registered\n"},
    {RegisterListenerCommand, "Listener for CpuComm is registered\n"},
    {ReceivedEventFromNetlinkSocket, "Received EVENT:%d\n"},
    {ReceivedEventPollingEvent, "Received EVENT:%d\n"},
    {ReceivedEventCommand, "Received CMD:%d\n"},
    {SendNotification, "Send notification for DTC:%d - Status:%d\n"},
    {CpuComClient_start_CpuCom_is_not_initialized, "CpuCommClient is not initialized\n"},
    {CpuComClient_CpuCom_is_terminated, "CpuCommClient is terminated\n"},
    {CpuComClient_SendNotification, "CpuCommClient send notification: TDC:%d Status:%d\n"},
    {CpuComClient_started, "CpuCommClient successfully started\n"},
    {CpuComCommandListener_Received_ClearStatus, "CpuComCommandListener_Received_ClearStatus\n"},
    {CpuComCommandListener_Received_GeneralEnable,
     "CpuComCommandListener_Received_GeneralEnable\n"},
    {CpuComCommandListener_Received_UnknownCommand,
     "CpuComCommandListener_Received_UnknownCommand\n"},
    {CpuComCommandListener_Error, "CpuComCommandListener_Error\n"},
    {DtcManager_NotificationHandler_Called,
     "DtcManager_NotificationHandler called with: %s, status: %d\n"},
    {DtcManager_ClearAllDtcEvent_Called, "DtcManager_ClearAllDtcEvent\n"},
    {DtcManager_ClearDtcEvent_Called, "DtcManager_ClearDtcEvent: %d\n"},
    {DtcManager_ClearDtcEvent_WrongParams, "DtcManager_ClearDtcEvent_WrongParams\n"},
    {DtcManager_DisableNotification_Called,
     "DtcManager_DisableNotification called. Set disable: %d"},
    {Handler_TouchScreenLocked, "Handler of touch screen locked, status:%d\n"},
    {Handler_UsbMediaHubOpenCircuit, "Handler of usb media hub open circuit, status:%d\n"},
    {Handler_UsbMediaHubOverCurrent, "Handler of usb media hub over current, status:%d\n"},
};
void common::TerminateFunctionID(common::FunctionID functionID)
{
    flags::set_diag_daemon_testflag(true);
    if (common::FunctionID::diag_daemon != functionID) {
        flags::set_diag_daemon_testflag(false);
        return;
    }
}

void common::InitializeFunctionID(common::FunctionID functionID,
                                  const LogMessageFormats& descriptions)
{
    flags::set_diag_daemon_testflag(true);
    if (common::FunctionID::diag_daemon != functionID) {
        flags::set_diag_daemon_testflag(false);
        return;
    }
    if (checkMap.size() != descriptions.size()) {
        flags::set_diag_daemon_testflag(false);
        return;
    }
    for (auto const& checkValue : checkMap) {
        bool conteins = descriptions.find(checkValue) != descriptions.end();
        if (!conteins) {
            flags::set_diag_daemon_testflag(false);
            return;
        }
    }
}

