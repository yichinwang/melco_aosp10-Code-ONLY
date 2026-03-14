/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SurfaceHolder.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string VEHICLE = "VEHICLE";
const std::string CAMERA = "CAMERA";
}  // namespace

using android::sp;
using android::status_t;
using android::String8;
using android::Surface;
using android::SurfaceComposerClient;
using android::SurfaceControl;
using android::wp;

SurfaceHolder::SurfaceHolder(const std::string& name,
                             const int32_t surfaceLayer,
                             const int32_t scFormat,
                             wp<SurfaceComposerClient> session)
    : mSurfaceName{VEHICLE + name + CAMERA}
    , mSurfaceVisible{false}
    , mSurfaceLayer{surfaceLayer}
    , mWidth{}
    , mHeight{}
    , mScFormat{scFormat}
    , mSession{session}
{
}

bool SurfaceHolder::createSurface()
{
    bool result = false;

    do {
        if (nullptr != getSurface().get()) {
            MLOGD(LogFuncId::NRVC, LogId::SurfaceHolder_createSurface_surfaceAlreadyCreated,
                  mSurfaceName.c_str());
            result = true;

            break;
        }

        if (!mWidth || !mHeight) {
            MLOGW(LogFuncId::NRVC, LogId::SurfaceHolder_createSurface_invalidDisplayResolution,
                  mWidth, mHeight, mSurfaceName.c_str());

            break;
        }

        auto session = mSession.promote();
        if (!session) {
            MLOGW(LogFuncId::NRVC, LogId::SurfaceHolder_createSurface_mSession_is_null);
            return false;
        }
        mSurfaceControl =
            session->createSurface(String8(mSurfaceName.c_str()), mWidth, mHeight, mScFormat);

        if (nullptr == mSurfaceControl.get()) {
            MLOGE(LogFuncId::NRVC,
                  LogId::SurfaceHolder_createSurface_failed_to_create_surface_control,
                  mSurfaceName.c_str());

            break;
        }

        SurfaceComposerClient::Transaction{}
            .setLayer(mSurfaceControl, mSurfaceLayer)
            .hide(mSurfaceControl)
            .apply();

        if (nullptr == getSurface().get()) {
            MLOGE(LogFuncId::NRVC, LogId::SurfaceHolder_createSurface_Surface_is_empty,
                  mSurfaceName.c_str());

            break;
        }

        result = true;

    } while (false);

    return result;
}

void SurfaceHolder::resetSurface(android::wp<android::SurfaceComposerClient> newSession)
{
    mSession.clear();
    mSession = newSession;
    mSurfaceControl.clear();
    mSurfaceControl = nullptr;
    mSurfaceVisible = false;
}

void SurfaceHolder::setDisplayInfo(int width, int height)
{
    mWidth = width;
    mHeight = height;
}

SurfaceHolder::operator bool() const
{
    return mSurfaceControl != nullptr && mSurfaceControl->getSurface().get() != nullptr;
}

bool SurfaceHolder::isSurfaceVisible() const { return mSurfaceVisible; }

sp<Surface> SurfaceHolder::getSurface() const
{
    sp<Surface> ret = nullptr;
    if (mSurfaceControl != nullptr) {
        ret = mSurfaceControl->getSurface();
    }
    return ret;
}

const std::string& SurfaceHolder::getSurfaceName() const { return mSurfaceName; }

bool SurfaceHolder::showSurface()
{
    if (!mSurfaceVisible) {
        mSurfaceVisible = true;
        MLOGD(LogFuncId::NRVC, LogId::SurfaceHolder_showSurface, mSurfaceName.c_str());
    }
    bool ret = true;
    if (mSurfaceControl != nullptr) {
        status_t r_status = SurfaceComposerClient::Transaction{}.show(mSurfaceControl).apply();
        if (r_status != android::OK) {
            MLOGE(LogFuncId::NRVC, LogId::SurfaceHolder_showSurface_operationFailed,
                  mSurfaceName.c_str());
            ret = false;
        }
    }
    else {
        ret = false;
        MLOGD(LogFuncId::NRVC, LogId::SurfaceHolder_showSurface_surface_not_available,
              mSurfaceName.c_str());
    }
    return ret;
}

bool SurfaceHolder::hideSurface()
{
    if (mSurfaceVisible) {
        mSurfaceVisible = false;
        MLOGD(LogFuncId::NRVC, LogId::SurfaceHolder_hideSurface, mSurfaceName.c_str());
    }
    bool ret = true;
    if (mSurfaceControl != nullptr) {
        status_t r_status = SurfaceComposerClient::Transaction{}.hide(mSurfaceControl).apply();
        if (r_status != android::OK) {
            MLOGE(LogFuncId::NRVC, LogId::SurfaceHolder_hideSurface_operationFailed,
                  mSurfaceName.c_str());
            ret = false;
        }
    }
    else {
        ret = false;
        MLOGD(LogFuncId::NRVC, LogId::SurfaceHolder_hideSurface_surface_not_available,
              mSurfaceName.c_str());
    }
    return ret;
}

status_t SurfaceHolder::setPosition(float x, float y)
{
    return mSurfaceControl != nullptr
               ? SurfaceComposerClient::Transaction{}.setPosition(mSurfaceControl, x, y).apply()
               : android::BAD_VALUE;
}

status_t SurfaceHolder::setSize(uint32_t w, uint32_t h)
{
    return mSurfaceControl != nullptr
               ? SurfaceComposerClient::Transaction{}.setSize(mSurfaceControl, w, h).apply()
               : android::BAD_VALUE;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
