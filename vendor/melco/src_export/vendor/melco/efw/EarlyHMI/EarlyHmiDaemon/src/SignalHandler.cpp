/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SignalHandler.h"

namespace {
using com::mitsubishielectric::ahu::earlyhmi::impl::SignalHandler;

SignalHandler* globalSignalHandler;

extern "C" void terminationHandler(int signo, siginfo_t* siginfo, void* context)
{
    if (globalSignalHandler)
        globalSignalHandler->handler(signo, siginfo, context);
}
}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace impl {

static constexpr int SIGNAL_LIST[] = {SIGHUP,  SIGINT,  SIGQUIT, SIGILL,  SIGABRT, SIGFPE,
                                      SIGKILL, SIGSEGV, SIGPIPE, SIGTERM, SIGUSR1, SIGUSR2};

SignalHandler::SignalHandler(ISystemSignal& systemSignal)
    : mSystemSignal(systemSignal)
{
    globalSignalHandler = this;
}

void SignalHandler::handler(int signo, siginfo_t* siginfo, void* context)
{
    for (auto& it : mFuncs) {
        it();
    }

    if (mOldActions.find(signo) == mOldActions.end())
        return;

    auto& oldact = mOldActions[signo];

    if (oldact.sa_flags & SA_SIGINFO) {
        // Call old sigaction directly for the correct stack dump
        oldact.sa_sigaction(signo, siginfo, context);
    }
    else {
        // just re-raise the signal
        mSystemSignal.sigAction(signo, &oldact, nullptr);
        mSystemSignal.raiseSignal(signo);
    }
}

void SignalHandler::registerHandlers()
{
    for (int signum : SIGNAL_LIST) {
        struct sigaction act = {}, oldact = {};

        act.sa_sigaction = terminationHandler;
        act.sa_flags = SA_SIGINFO;
        mSystemSignal.sigAction(signum, &act, &oldact);
        mOldActions[signum] = oldact;
    }
}
SignalHandler::~SignalHandler()
{
    if (globalSignalHandler == this)
        globalSignalHandler = nullptr;
}

}  // namespace impl
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
