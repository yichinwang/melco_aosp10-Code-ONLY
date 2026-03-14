/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SystemSignal.h"
#include "MockGlobalSigHandler.h"
#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

using lib::GlobalSigHandler;
using lib::MockGlobalSigHandler;
using lib::SystemSignal;
using testing::_;

static MockGlobalSigHandler* globalSigHandlerPtr;
extern "C" void systemSignalTestHandler(int signo, siginfo_t* info, void* context)
{
    if (globalSigHandlerPtr)
        globalSigHandlerPtr->handler(signo, info, context);
}

TEST(libStartupHMI, testSignal)
{
    SystemSignal systemSignal;
    MockGlobalSigHandler globalSigHandler;
    globalSigHandlerPtr = &globalSigHandler;

    struct sigaction noAction = {};
    noAction.sa_handler = SIG_DFL;
    struct sigaction testAction = {.sa_flags = SA_SIGINFO};
    testAction.sa_sigaction = systemSignalTestHandler;
    struct sigaction oldAction = {};

    EXPECT_CALL(globalSigHandler, handler(SIGUSR1, _, _));

    systemSignal.sigAction(SIGUSR1, &testAction, nullptr);
    systemSignal.raiseSignal(SIGUSR1);
    systemSignal.sigAction(SIGUSR1, &noAction, &oldAction);
    systemSignal.raiseSignal(-1);

    EXPECT_EQ(oldAction.sa_flags & SA_SIGINFO, testAction.sa_flags);
    EXPECT_EQ(oldAction.sa_sigaction, testAction.sa_sigaction);

    globalSigHandlerPtr = nullptr;
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
