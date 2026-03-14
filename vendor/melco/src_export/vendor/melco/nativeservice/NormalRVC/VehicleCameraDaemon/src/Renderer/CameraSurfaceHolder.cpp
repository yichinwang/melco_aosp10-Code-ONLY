/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraSurfaceHolder.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using android::sp;
using android::status_t;
using android::String8;
using android::Surface;
using android::SurfaceComposerClient;
using android::SurfaceControl;
using android::wp;

CameraSurfaceHolder::CameraSurfaceHolder(const std::string& name,
                                         const int32_t surfaceLayer,
                                         const int32_t scFormat,
                                         wp<SurfaceComposerClient> session)
    : mSurfaceHolder(name, surfaceLayer, scFormat, session)
    , mBackgroundSurfaceHolder(name,
                               surfaceLayer == std::numeric_limits<int32_t>::min()
                                   ? std::numeric_limits<int32_t>::min()
                                   : surfaceLayer - 1,
                               scFormat,
                               session)
{
}

bool CameraSurfaceHolder::createSurface()
{
    bool status = false;

    do {
        if (!mSurfaceHolder.createSurface()) {
            MLOGD(LogFuncId::NRVC, LogId::CameraSurfaceHolder_createSurface_errorCreateSurface,
                  mSurfaceHolder.getSurfaceName().c_str());
            break;
        }
        if (!mBackgroundSurfaceHolder.createSurface()) {
            MLOGD(LogFuncId::NRVC, LogId::CameraSurfaceHolder_createSurface_errorCreateSurface,
                  mBackgroundSurfaceHolder.getSurfaceName().c_str());
            break;
        }
        status = true;
    } while (false);

    return status;
}

void CameraSurfaceHolder::resetSurface(android::wp<android::SurfaceComposerClient> newSession)
{
    mSurfaceHolder.resetSurface(newSession);
    mBackgroundSurfaceHolder.resetSurface(newSession);
}

void CameraSurfaceHolder::setDisplayInfo(int width, int height)
{
    mSurfaceHolder.setDisplayInfo(width, height);
    mBackgroundSurfaceHolder.setDisplayInfo(width, height);
}

CameraSurfaceHolder::operator bool() const { return mSurfaceHolder.operator bool(); }

bool CameraSurfaceHolder::isSurfaceVisible() const { return mSurfaceHolder.isSurfaceVisible(); }

sp<Surface> CameraSurfaceHolder::getSurface() const { return mSurfaceHolder.getSurface(); }

const std::string& CameraSurfaceHolder::getSurfaceName() const
{
    return mSurfaceHolder.getSurfaceName();
}

bool CameraSurfaceHolder::showSurface()
{
    bool status = false;

    do {
        if (!mSurfaceHolder.showSurface()) {
            MLOGD(LogFuncId::NRVC, LogId::CameraSurfaceHolder_showSurface_errorShowSurface,
                  mSurfaceHolder.getSurfaceName().c_str());
            break;
        }
        if (!mBackgroundSurfaceHolder.showSurface()) {
            MLOGD(LogFuncId::NRVC, LogId::CameraSurfaceHolder_showSurface_errorShowSurface,
                  mBackgroundSurfaceHolder.getSurfaceName().c_str());
            break;
        }
        status = true;
    } while (false);

    return status;
}

bool CameraSurfaceHolder::hideSurface()
{
    bool status = false;

    do {
        if (!mBackgroundSurfaceHolder.hideSurface()) {
            MLOGD(LogFuncId::NRVC, LogId::CameraSurfaceHolder_hideSurface_errorHideSurface,
                  mBackgroundSurfaceHolder.getSurfaceName().c_str());
            break;
        }
        if (!mSurfaceHolder.hideSurface()) {
            MLOGD(LogFuncId::NRVC, LogId::CameraSurfaceHolder_hideSurface_errorHideSurface,
                  mSurfaceHolder.getSurfaceName().c_str());
            break;
        }
        status = true;
    } while (false);

    return status;
}

status_t CameraSurfaceHolder::setPosition(float x, float y)
{
    return mSurfaceHolder.setPosition(x, y);
}

status_t CameraSurfaceHolder::setSize(uint32_t w, uint32_t h)
{
    return mSurfaceHolder.setSize(w, h);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
