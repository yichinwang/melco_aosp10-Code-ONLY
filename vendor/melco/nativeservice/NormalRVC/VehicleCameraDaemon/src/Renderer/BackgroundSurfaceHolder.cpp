/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BackgroundSurfaceHolder.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace {

constexpr const uint32_t BLACK_COLOR = 0xFF000000;
const std::string BACKGROUND = "BACKGROUND";

};  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

BackgroundSurfaceHolder::BackgroundSurfaceHolder(
    const std::string& name,
    const int32_t surfaceLayer,
    const int32_t scFormat,
    android::wp<android::SurfaceComposerClient> session)
    : SurfaceHolder(name + BACKGROUND, surfaceLayer, scFormat, session)
{
}

bool BackgroundSurfaceHolder::showSurface()
{
    processBackground();
    return SurfaceHolder::showSurface();
}

void BackgroundSurfaceHolder::processBackground()
{
    do {
        ANativeWindow* window = this->getSurface().get();
        if (!window) {
            MLOGW(LogFuncId::NRVC,
                  LogId::BackgroundSurfaceHolder_processBackground_SurfaceWindowIsNULL);
            break;
        }

        auto result =
            ANativeWindow_setBuffersGeometry(window, mWidth, mHeight, WINDOW_FORMAT_RGBA_8888);
        if (result < 0) {
            MLOGW(LogFuncId::NRVC,
                  LogId::BackgroundSurfaceHolder_processBackground_FailedToSetBufferGeometry);
            ANativeWindow_release(window);
            window = nullptr;
            break;
        }

        ANativeWindow_acquire(window);

        ANativeWindow_Buffer buffer;
        if (ANativeWindow_lock(window, &buffer, NULL) < 0) {
            MLOGW(LogFuncId::NRVC,
                  LogId::BackgroundSurfaceHolder_processBackground_FailedToLockWindow);
            ANativeWindow_release(window);
            window = nullptr;
            break;
        }

        uint32_t* line = (uint32_t*)buffer.bits;
        for (int y = 0; y < buffer.height; y++) {
            for (int x = 0; x < buffer.width; x++) {
                line[x] = BLACK_COLOR;
            }

            line = line + buffer.stride;
        }

        if (ANativeWindow_unlockAndPost(window) < 0) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    BackgroundSurfaceHolder_processBackground_FailedToUnlockAndPostToNativeWindow);
        }

        ANativeWindow_release(window);
    } while (false);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
