
#include "DelegateFunc.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

std::function<void()> wrapDispatchedDelegate(std::weak_ptr<DelegateFunc> dispatched)
{
    DelegateFunc func = [dispatched]() {
        auto delegate = dispatched.lock();
        if (delegate && *delegate) {
            (*delegate)();
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::Common_wrapDispatchedDelegate_expired_delegate);
        }
    };

    return func;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
