/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SurfaceManager.h"
#include "Log/VehicleCameraDaemonLog.h"
#include "SurfaceHolder.h"

#include <ui/PixelFormat.h>

#include <binder/IServiceManager.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {
namespace {
const std::vector<ESurfaceType> OPTION_SURFACE_TYPE_BINDER{ESurfaceType::Sub1CamSurface,
                                                           ESurfaceType::Sub2CamSurface};
const std::map<ECameraTarget, ESurfaceType> CAMERA_SURFACE_TYPE_BINDER{
    {ECameraTarget::MainCam, ESurfaceType::MainCamSurface},
    {ECameraTarget::OptionCam1, ESurfaceType::Sub1CamSurface},
    {ECameraTarget::OptionCam2, ESurfaceType::Sub2CamSurface}};
}  // namespace

SurfaceManager::SurfaceManager(ICameraTypeProvider& camTypeProvider,
                               IOptionCamTypeProvider& optionCamTypeProvider,
                               const IDisplayInfoProvider& displayInfoProvider,
                               ISurfaceHolderFactory& surfaceHolderFactory)
    : mCamTypeProvider{camTypeProvider}
    , mOptionCamTypeProvider{optionCamTypeProvider}
    , mSurfaceHolderFactory(surfaceHolderFactory)
    , mInitResult{false}
    , mSession{new android::SurfaceComposerClient()}
{
    mSurfaceHolders[ESurfaceType::HMISurface] = mSurfaceHolderFactory.createSurfaceHolder(
        ESurfaceType::HMISurface, HMI_SURFACE_NAME, CAMERA_HMI_SURFACE_LAYER,
        android::PIXEL_FORMAT_TRANSPARENT, mSession);
    mSurfaceHolders[ESurfaceType::MainCamSurface] = mSurfaceHolderFactory.createSurfaceHolder(
        ESurfaceType::MainCamSurface, MAIN_CAMERA_SURFACE_NAME, CAMERA_SURFACE_LAYER,
        HAL_PIXEL_FORMAT_CbYCrY_422_I, mSession);
    mSurfaceHolders[ESurfaceType::Sub1CamSurface] = mSurfaceHolderFactory.createSurfaceHolder(
        ESurfaceType::Sub1CamSurface, SUB1_CAMERA_SURFACE_NAME, CAMERA_SURFACE_LAYER,
        HAL_PIXEL_FORMAT_CbYCrY_422_I, mSession);
    mSurfaceHolders[ESurfaceType::Sub2CamSurface] = mSurfaceHolderFactory.createSurfaceHolder(
        ESurfaceType::Sub2CamSurface, SUB2_CAMERA_SURFACE_NAME, CAMERA_SURFACE_LAYER,
        HAL_PIXEL_FORMAT_CbYCrY_422_I, mSession);

    if (!displayInfoProvider.getDisplayResolution(mResolution)) {
        MLOGE(LogFuncId::NRVC, LogId::SurfaceManager_c_tor_get_display_resolution_failed);
    }
}

bool SurfaceManager::init()
{
    do {
        if (mInitResult) {
            MLOGD(LogFuncId::NRVC, LogId::SurfaceManager_init_surfaces_already_initialized);
            break;
        }
        auto cameraType = mCamTypeProvider.getCameraType();
        if (cameraType == CamType::CT_NOCAM) {
            MLOGW(LogFuncId::NRVC, LogId::SurfaceManager_init_camera_type_is_CT_NOCAM);
            break;
        }

        if (!initializeSurfaceHolder(ESurfaceType::HMISurface)) {
            break;
        }
        if (!initializeSurfaceHolder(ESurfaceType::MainCamSurface)) {
            break;
        }

        auto orderedSubCameras = mOptionCamTypeProvider.getOrderedOptionCameras();

        if (orderedSubCameras.size() >= OPTION_SURFACE_TYPE_BINDER.size()) {
            for (uint32_t i = 0; i < OPTION_SURFACE_TYPE_BINDER.size(); ++i) {
                if (orderedSubCameras[i] != EOptionCamType::OC_NONE) {
                    if (!initializeSurfaceHolder(OPTION_SURFACE_TYPE_BINDER[i])) {
                        break;
                    }
                }
            }
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::SurfaceManager_init_wrong_count_of_ordered_option_cameras,
                  orderedSubCameras.size());
        }

        mInitResult = true;
    } while (false);

    return mInitResult;
}

std::shared_ptr<ISurfaceHolder> SurfaceManager::getSurfaceHolder(ESurfaceType surfaceType)
{
    std::shared_ptr<ISurfaceHolder> surfaceHolder{nullptr};

    auto it = mSurfaceHolders.find(surfaceType);

    if (it != mSurfaceHolders.end()) {
        surfaceHolder = mSurfaceHolders[it->first];
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::SurfaceManager_getSurfaceHolder_surface_is_not_supported,
              static_cast<uint8_t>(surfaceType));
    }

    return surfaceHolder;
}

std::shared_ptr<ISurfaceHolder> SurfaceManager::getCameraSurfaceHolder(ECameraTarget targetCamera)
{
    std::shared_ptr<ISurfaceHolder> surfaceHolder{nullptr};

    auto it = CAMERA_SURFACE_TYPE_BINDER.find(targetCamera);

    if (it != CAMERA_SURFACE_TYPE_BINDER.end()) {
        surfaceHolder = getSurfaceHolder(it->second);
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::SurfaceManager_getCameraSurfaceHolder_wrong_target_camera,
              static_cast<uint8_t>(targetCamera));
    }

    return surfaceHolder;
}

bool SurfaceManager::initializeSurfaceHolder(const ESurfaceType surfaceType)
{
    bool result{false};

    do {
        auto it = mSurfaceHolders.find(surfaceType);

        if (it == mSurfaceHolders.end()) {
            MLOGW(LogFuncId::NRVC, LogId::SurfaceManager_createSurface_wrong_surface_type,
                  static_cast<uint8_t>(surfaceType));
            break;
        }

        auto surfaceHolder = it->second;

        if (!surfaceHolder) {
            MLOGE(LogFuncId::NRVC, LogId::SurfaceManager_createSurface_surface_holder_is_nullptr,
                  static_cast<uint8_t>(surfaceType));
            break;
        }

        surfaceHolder->setDisplayInfo(mResolution.width, mResolution.height);

        if (!surfaceHolder->createSurface()) {
            MLOGE(LogFuncId::NRVC, LogId::SurfaceManager_createSurface_failed_to_create_surface,
                  static_cast<uint8_t>(surfaceType));
            break;
        }

        MLOGD(LogFuncId::NRVC, LogId::SurfaceManager_createSurface_surface_successfully_created,
              static_cast<uint8_t>(surfaceType));

        result = true;

    } while (false);

    return result;
}

void SurfaceManager::deinitializeSurfaceHolder(const ESurfaceType surfaceType)
{
    auto it = mSurfaceHolders.find(surfaceType);

    auto surfaceHolder = it->second;

    surfaceHolder->resetSurface(mSession);
}

bool SurfaceManager::recoverSurfaces()
{
    mInitResult = false;
    mSession.clear();
    if (!android::defaultServiceManager()->getService(android::String16("SurfaceFlinger"))) {
        MLOGW(LogFuncId::NRVC, LogId::SurfaceManager_recoverSurfaces_SurfaceFlinger_not_active);
        return mInitResult;
    }

    mSession = new android::SurfaceComposerClient();
    if (mSession->initCheck() != android::NO_ERROR) {
        MLOGW(LogFuncId::NRVC,
              LogId::SurfaceManager_recoverSurfaces_SurfaceComposerClient_not_connected,
              mSession->initCheck());
        return mInitResult;
    }

    deinitializeSurfaceHolder(ESurfaceType::HMISurface);

    deinitializeSurfaceHolder(ESurfaceType::MainCamSurface);

    auto orderedSubCameras = mOptionCamTypeProvider.getOrderedOptionCameras();

    if (orderedSubCameras.size() >= OPTION_SURFACE_TYPE_BINDER.size()) {
        for (uint32_t i = 0; i < OPTION_SURFACE_TYPE_BINDER.size(); ++i) {
            if (orderedSubCameras[i] != EOptionCamType::OC_NONE) {
                deinitializeSurfaceHolder(OPTION_SURFACE_TYPE_BINDER[i]);
            }
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::SurfaceManager_init_wrong_count_of_ordered_option_cameras,
              orderedSubCameras.size());
    }
    init();

    return mInitResult;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
