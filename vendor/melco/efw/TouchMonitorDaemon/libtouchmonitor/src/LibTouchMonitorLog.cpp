/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LibTouchMonitorLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

void initLogMessages()
{
    using namespace com::mitsubishielectric::ahu::common;

    constexpr auto STR_MAX = 128;

    const LogMessageFormats logMessages = {
        {LogId::debug, "TMDLIB: %s", {DisplayTypeString{STR_MAX, "msg"}}},

        {LogId::TouchMonitor_clientConnected,
         "TMDLIB[%d]: client connected",
         {DisplayTypeDecInt32{"pid"}}},
        {LogId::TouchMonitor_cannotConnect,
         "TMDLIB[%d]: cannot connect to daemon socket",
         {DisplayTypeDecInt32{"pid"}}},
        {LogId::TouchMonitor_subscribeListener,
         "TMDLIB[%d]: subscribe listener",
         {DisplayTypeDecInt32{"pid"}}},
        {LogId::TouchMonitor_unsubscribeListener,
         "TMDLIB[%d]: unsubscribe listener",
         {DisplayTypeDecInt32{"pid"}}},
    };

    InitializeFunctionID(FuncId::LIBTM_ID, logMessages);
}

void terminateLogMessages()
{
    using com::mitsubishielectric::ahu::common::TerminateFunctionID;
    TerminateFunctionID(FuncId::LIBTM_ID);
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
