/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EGLWindowManagerAndroid.h"

#include "EarlyHMIDaemonLog.h"

#include <binder/IServiceManager.h>
#include <gui/ISurfaceComposer.h>
#include <ui/DisplayInfo.h>
#include <unistd.h>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

using ::android::DisplayInfo;
using ::android::IBinder;
using ::android::IServiceManager;
using ::android::ISurfaceComposer;
using ::android::PIXEL_FORMAT_RGBA_8888;
using ::android::SurfaceComposerClient;

const int EGLWindowManagerAndroid::SERVICE_WAIT_SLEEP_MS = 100;
const int EGLWindowManagerAndroid::LOG_PER_RETRIES = 10;
const String16 EGLWindowManagerAndroid::SERVICE_NAME_SF("SurfaceFlinger");
const String8 EGLWindowManagerAndroid::EARLY_SUFRACE_NAME("EarlyHmi");

enum SURFACE_LAYERS {
    CAMERA_SURFACE_LAYER = 0x40000000,
    CAMERA_HMI_SURFACE_LAYER,
    EARLY_HMI_SURFACE_LAYER
};

bool EGLWindowManagerAndroid::initializePlatform()
{
    waitForSurfaceFlinger();

    return true;
}

EGLWindowManagerAndroid::~EGLWindowManagerAndroid()
{
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::EGLWindowManagerAndroid_destructor_debug);
}  // LCOV_EXCL_BR_LINE

NativeDisplayType EGLWindowManagerAndroid::createNativeDisplay() { return EGL_DEFAULT_DISPLAY; }

NativeWindowType EGLWindowManagerAndroid::createNativeWindow()
{
    using std::vector;
    m_Session = new SurfaceComposerClient();

    vector<android::PhysicalDisplayId> displayIds = SurfaceComposerClient::getPhysicalDisplayIds();

    if (displayIds.empty()) {
        /* TODO: Add logdog log */
        return 0;
    }

    sp<IBinder> dtoken(SurfaceComposerClient::getPhysicalDisplayToken(displayIds[0]));
    DisplayInfo dinfo;

    if (dtoken == nullptr || SurfaceComposerClient::getDisplayInfo(dtoken, &dinfo)) {
        return nullptr;
    }

    // create the native surface
    sp<SurfaceControl> control =
        m_Session->createSurface(EARLY_SUFRACE_NAME, dinfo.w, dinfo.h, PIXEL_FORMAT_RGBA_8888);

    std::unique_ptr<SurfaceComposerClient::Transaction> t =
        std::make_unique<SurfaceComposerClient::Transaction>();
    t->setLayer(control, EARLY_HMI_SURFACE_LAYER);
    t->apply(true);

    sp<Surface> s = control->getSurface();

    m_FlingerSurfaceControl = control;
    m_FlingerSurface = s;

    return m_FlingerSurface.get();
}

void EGLWindowManagerAndroid::destroyNativeDisplay() {}

void EGLWindowManagerAndroid::destroyNativeWindow()
{
    m_FlingerSurface.clear();
    m_FlingerSurfaceControl.clear();
}

void EGLWindowManagerAndroid::waitForSurfaceFlinger()
{
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::EGLWindowManagerAndroid_waitForSurfaceFlinger);
    sp<IServiceManager> sm = ::android::defaultServiceManager();
    uint16_t retry = 0;

    while (sm->checkService(SERVICE_NAME_SF) == nullptr) {
        retry++;

        if ((retry % LOG_PER_RETRIES) == 0) {
            MLOGW(impl::LogFuncId::EARLYHMI,
                  impl::LogId::EGLWindowManagerAndroid_SF_waiting_for_info,
                  SERVICE_WAIT_SLEEP_MS * retry);
        }

        usleep(SERVICE_WAIT_SLEEP_MS * 1000);
    };

    if (retry) {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::EGLWindowManagerAndroid_SF_waiting_took_info,
              SERVICE_WAIT_SLEEP_MS * retry);
    }
}

// LCOV_EXCL_START
}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
// LCOV_EXCL_STOP
