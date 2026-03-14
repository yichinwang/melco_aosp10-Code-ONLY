/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DisplayInfoProvider.h"
#include "Log/VehicleCameraDaemonLog.h"

#include "gui/ISurfaceComposer.h"
#include "gui/SurfaceComposerClient.h"
#include "ui/DisplayInfo.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

bool DisplayInfoProvider::getDisplayResolution(Resolution& resolution) const
{
    using namespace android;

    bool success = false;

    // TODO: test
    //    sp<IBinder>
    //    display(SurfaceComposerClient::getBuiltInDisplay(ISurfaceComposer::eDisplayIdMain));

    sp<IBinder> display = SurfaceComposerClient::getInternalDisplayToken();
    DisplayInfo displayInfo;
    status_t err = SurfaceComposerClient::getDisplayInfo(display, &displayInfo);
    if (err != OK) {
        MLOGW(LogFuncId::NRVC,
              LogId::DisplayInfoProvider_getDisplayResolution_FailedToGetDisplayInfo);
    }
    else {
        resolution.width = displayInfo.w;
        resolution.height = displayInfo.h;
        success = true;
    }

    return success;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
