#include "SwitchCameraControlBase.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

SwitchCameraControlBase::~SwitchCameraControlBase() {}

bool SwitchCameraControlBase::putCamera(ECameraTarget key,
                                        std::shared_ptr<ICameraActorProvider> unit)
{
    bool res = false;

    if (isValidCameraValue(key)) {
        if (unit) {
            if (mActorsList.find(key) != mActorsList.end()) {
                MLOGW(LogFuncId::NRVC, LogId::SwitchCameraControlBase_putCamera_overwriten_key,
                      static_cast<int8_t>(key));
            }
            mActorsList[key] = unit;
            res = true;
        }
    }

    return res;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
