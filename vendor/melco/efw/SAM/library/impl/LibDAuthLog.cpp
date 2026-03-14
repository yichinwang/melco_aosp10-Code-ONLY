/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LibDAuthLog.h"
#include "libMelcoCommon.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauthlib {

using common::MLOGD;
using common::MLOGW;

void InitializeLibDAuthLogMessages() {
    using namespace com::mitsubishielectric::ahu::common;

    const LogMessageFormats dAuthLibLogMessages = {
        {LogId::MessageReceived,                 "Message received: %s, seqId: %u, pid: %u", {DisplayTypeString(3, "msg"), DisplayTypeDecUInt32("seqId"), DisplayTypeDecUInt32("pid")}},
        {LogId::NotificationThreadStarted,       "Notification thread started"},
        {LogId::NotificationThreadStopped,       "Notification thread stopped"},
        {LogId::PollFailed,                      "poll function failed, errno: %d", {DisplayTypeDecUInt32("errno")}},
        {LogId::WaitingForConnection,            "Waiting for connection to %s. Attemps left: %d", {DisplayTypeString(50, "socket"), DisplayTypeDecUInt32("attemps")}},
        {LogId::NotificationThreadAlreadyStarted,"Notification thread already started"},
        {LogId::NotificationThreadNotStarted,    "Notification thread not started"},
        {LogId::ThreadNotJoinable,               "Notification thread not joinable"},
        {LogId::Start,                           "start(), pid: %u", {DisplayTypeDecUInt32("pid")}},
        {LogId::Stop,                            "stop(), pid: %u", {DisplayTypeDecUInt32("pid")}},
    };


    InitializeCommonLogMessages();
    InitializeFunctionID(LogFuncId::DAUTH_LIB, dAuthLibLogMessages);
}

void TerminateLibDAuthLogMessages() {
    using namespace com::mitsubishielectric::ahu::common;
    TerminateFunctionID(LogFuncId::DAUTH_LIB);
    TerminateCommonLogMessages();
}

} /* namespace dauthlib */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
