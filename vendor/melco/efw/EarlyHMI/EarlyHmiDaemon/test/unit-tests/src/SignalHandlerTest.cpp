/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SignalHandler.h"
#include "ISystemSignal.h"
#include "MockGlobalSigHandler.h"
#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace impl {

using lib::GlobalSigHandler;
using lib::MockGlobalSigHandler;
using testing::_;
using testing::DoAll;
using testing::Eq;
using testing::Return;
using testing::SaveArgPointee;
using testing::SetArgPointee;

const int signalCheckList[] = {SIGHUP,  SIGINT,  SIGQUIT, SIGILL,  SIGABRT, SIGFPE,
                               SIGKILL, SIGSEGV, SIGPIPE, SIGTERM, SIGUSR1, SIGUSR2};

class MockSystemSignal : public lib::ISystemSignal {
public:
    MOCK_METHOD(int, sigAction, (int, const struct sigaction*, struct sigaction*));
    MOCK_METHOD(void, raiseSignal, (int));
};
namespace {
MockGlobalSigHandler* globalSigHandlerPtr;
extern "C" void testSignalHandler(int signo, siginfo_t* info, void* context)
{
    if (globalSigHandlerPtr)
        globalSigHandlerPtr->handler(signo, info, context);
}
// The function from the SignalHandler, for nullptr testing
extern "C" void terminationHandler(int signo, siginfo_t* siginfo, void* context);
}  // namespace

TEST(Early_HMI_Daemon, signalHandlerCreateDestroy)
{
    MockSystemSignal systemSignal;

    EXPECT_CALL(systemSignal, sigAction(_, _, _)).WillRepeatedly(Return(0));

    {
        SignalHandler signalHandler1(systemSignal), signalHandler2(systemSignal);
    }

    terminationHandler(0, nullptr, nullptr);
    // Test just should not crash
}

TEST(Early_HMI_Daemon, signalHandlerRegister)
{
    MockSystemSignal systemSignal;

    for (int signo : signalCheckList) {
        EXPECT_CALL(systemSignal, sigAction(signo, _, _)).WillOnce(Return(0));
    }

    SignalHandler signalHandler(systemSignal);

    signalHandler.registerHandlers();
}

TEST(Early_HMI_Daemon, signalHandlerCallAction)
{
    MockSystemSignal systemSignal;

    siginfo_t info;
    struct sigaction action;

    EXPECT_CALL(systemSignal, sigAction(_, _, _)).WillRepeatedly(Return(0));
    EXPECT_CALL(systemSignal, sigAction(SIGUSR1, _, _))
        .WillRepeatedly(DoAll(SaveArgPointee<1>(&action), Return(0)));
    EXPECT_CALL(systemSignal, raiseSignal(SIGUSR1)).Times(1);

    SignalHandler signalHandler(systemSignal);

    signalHandler.registerHandlers();
    action.sa_sigaction(SIGUSR1, &info, nullptr);
}

TEST(Early_HMI_Daemon, signalHandlerWrongSignal)
{
    MockSystemSignal systemSignal;

    siginfo_t info;

    EXPECT_CALL(systemSignal, sigAction(_, _, _)).WillRepeatedly(Return(0));

    SignalHandler signalHandler(systemSignal);

    signalHandler.registerHandlers();
    signalHandler.handler(SIGCONT, &info, nullptr);
}

TEST(Early_HMI_Daemon, signalHandlerNoOldActions)
{
    MockSystemSignal systemSignal;

    siginfo_t info;

    EXPECT_CALL(systemSignal, sigAction(_, _, _)).WillRepeatedly(Return(0));
    EXPECT_CALL(systemSignal, raiseSignal(SIGUSR1)).Times(1);

    SignalHandler signalHandler(systemSignal);

    signalHandler.registerHandlers();
    signalHandler.handler(SIGUSR1, &info, nullptr);
}

TEST(Early_HMI_Daemon, signalHandlerAddFunc)
{
    MockSystemSignal systemSignal;

    siginfo_t info;
    bool callFlag = false;

    EXPECT_CALL(systemSignal, sigAction(_, _, _)).WillRepeatedly(Return(0));
    EXPECT_CALL(systemSignal, raiseSignal(SIGUSR1)).Times(1);

    SignalHandler signalHandler(systemSignal);

    signalHandler.registerHandlers();
    signalHandler.addFunction([&callFlag]() { callFlag = true; });
    signalHandler.handler(SIGUSR1, &info, nullptr);

    EXPECT_TRUE(callFlag);
}

TEST(Early_HMI_Daemon, signalHandlerWithOldAction)
{
    MockSystemSignal systemSignal;
    MockGlobalSigHandler globalSigHandler;
    globalSigHandlerPtr = &globalSigHandler;

    struct sigaction oldAction = {.sa_flags = SA_SIGINFO};
    oldAction.sa_sigaction = testSignalHandler;
    siginfo_t info;

    EXPECT_CALL(systemSignal, sigAction(_, _, _)).WillRepeatedly(Return(0));
    EXPECT_CALL(systemSignal, sigAction(SIGUSR1, _, _))
        .WillOnce(DoAll(SetArgPointee<2>(oldAction), Return(0)));
    EXPECT_CALL(globalSigHandler, handler(SIGUSR1, &info, nullptr));

    SignalHandler signalHandler(systemSignal);

    signalHandler.registerHandlers();
    signalHandler.handler(SIGUSR1, &info, nullptr);

    globalSigHandlerPtr = nullptr;
}

TEST(Early_HMI_Daemon, signalHandlerWithOldDefault)
{
    MockSystemSignal systemSignal;

    struct sigaction oldAction = {};
    oldAction.sa_handler = SIG_DFL;
    siginfo_t info;

    EXPECT_CALL(systemSignal, sigAction(_, _, _)).WillRepeatedly(Return(0));
    EXPECT_CALL(systemSignal, sigAction(SIGUSR1, _, _))
        .WillOnce(DoAll(SetArgPointee<2>(oldAction), Return(0)))
        .WillOnce(Return(0));
    EXPECT_CALL(systemSignal, raiseSignal(SIGUSR1)).Times(1);

    SignalHandler signalHandler(systemSignal);

    signalHandler.registerHandlers();
    signalHandler.handler(SIGUSR1, &info, nullptr);
}

}  // namespace impl
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
