/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LcdStatusDaemonLog.h"

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this needed solely for logging purposes
// and has no logic.

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace lcdstatus {
namespace daemon {
namespace V1_0 {
namespace implementation {

void initLogMessages()
{
    using namespace com::mitsubishielectric::ahu::common;

    constexpr int32_t STR_MAX = 128;

    const LogMessageFormats logMessages = {
        {LogId::Daemon_halStarted, "LCDSD: HAL started."},
        {LogId::Daemon_cannotStartHal, "LCDSD: Cannot start HAL!"},

        {LogId::Daemon_subscribeLcdStatusListener, "LCDSD: Subscribe lcd status listener"},
        {LogId::Daemon_subscribeLcdStatusListener_nullListener,
         "LCDSD: Lcd status listener when subscribe is NULL"},
        {LogId::Daemon_unsubscribeLcdStatusListener, "LCDSD: Unsubscribe lcd status listener"},
        {LogId::Daemon_unsubscribeLcdStatusListener_nullListener,
         "LCDSD: Lcd status listener when unsubscribe is NULL"},

        {LogId::Notifier_addListener, "LCDSD: Notifier: add lcd status listener"},
        {LogId::Notifier_addListener_nullListener,
         "LCDSD: Notifier: lcd status listener when add is NULL"},
        {LogId::Notifier_notifyStatusChanged, "LCDSD: Notifier: notify lcd status listener"},
        {LogId::Notifier_removeListener, "LCDSD: Notifier: remove lcd status listener"},
        {LogId::Notifier_removeListener_nullListener,
         "LCDSD: Notifier: lcd status listener when remove is NULL"},

        {LogId::Poller_onStatusChanged,
         "LCDSD: Poller: status changed: %s",
         {DisplayTypeString{STR_MAX, "status"}}},
        {LogId::Poller_cannotCreateEpollFd,
         "LCDSD: Poller: cannot create epoll fd, errno %d: '%s'",
         {DisplayTypeDecInt32{"errno"}, DisplayTypeString{STR_MAX, "errmsg"}}},
        {LogId::Poller_cannotCreateEventStopFd,
         "LCDSD: Poller: cannot create event fd, errno %d: '%s'",
         {DisplayTypeDecInt32{"errno"}, DisplayTypeString{STR_MAX, "errmsg"}}},
        {LogId::Poller_cannotOpenFd,
         "LCDSD: Poller: cannot open special file '%s', errno %d: '%s'",
         {DisplayTypeString{STR_MAX, "path"}, DisplayTypeDecInt32{"errno"},
          DisplayTypeString{STR_MAX, "errmsg"}}},
        {LogId::Poller_cannotAddEpollStopFd,
         "LCDSD: Poller: cannot epoll add stop fd '%d', errno %d: '%s'",
         {DisplayTypeDecInt32{"fd"}, DisplayTypeDecInt32{"errno"},
          DisplayTypeString{STR_MAX, "errmsg"}}},
        {LogId::Poller_cannotAddEpollFd,
         "LCDSD: Poller: cannot epoll add special fd '%d', errno %d: '%s'.",
         {DisplayTypeDecInt32{"fd"}, DisplayTypeDecInt32{"errno"},
          DisplayTypeString{STR_MAX, "errmsg"}}},
        {LogId::Poller_cannotWaitEpollFd,
         "LCDSD: Poller: cannot epoll wait special fd, errno %d: '%s'.",
         {DisplayTypeDecInt32{"errno"}, DisplayTypeString{STR_MAX, "errmsg"}}},
        {LogId::Poller_cannotReadBuffer,
         "LCDSD: Poller: cannot read buffer, errno %d: '%s'.",
         {DisplayTypeDecInt32{"errno"}, DisplayTypeString{STR_MAX, "errmsg"}}},
        {LogId::Poller_processReadErrorValue,
         "LCDSD: Poller: process read error value: %s",
         {DisplayTypeString{STR_MAX, "value"}}},
        {LogId::Poller_processReadDefaultValue,
         "LCDSD: Poller: process read default value: %s",
         {DisplayTypeString{STR_MAX, "value"}}},
    };

    InitializeFunctionID(LCDSD_FUNC_ID, logMessages);
}

void terminateLogMessages()
{
    using com::mitsubishielectric::ahu::common::TerminateFunctionID;
    TerminateFunctionID(LCDSD_FUNC_ID);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace lcdstatus
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
