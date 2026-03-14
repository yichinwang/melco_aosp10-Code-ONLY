/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SystemSignal.h"
#include "EarlyHMIDaemonLog.h"
#include <cerrno>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

int SystemSignal::sigAction(int signo, const struct sigaction* act, struct sigaction* oldact)
{
    return sigaction(signo, act, oldact);
}

void SystemSignal::raiseSignal(int signo)
{
    int error = raise(signo);
    if (error)
        MLOGE(impl::LogFuncId::EARLYHMI, impl::LogId::SystemSignal_raiseSignal_error,
              strerror(errno));
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
