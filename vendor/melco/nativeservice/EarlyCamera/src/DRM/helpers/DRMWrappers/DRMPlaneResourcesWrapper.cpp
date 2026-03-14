/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DRMPlaneResourcesWrapper.h"

#include "DRM/helpers/DRMWrappers/DRMModePlaneWrapper.h"
#include "Log/LogConstants.h"

namespace com::mitsubishielectric::ahu::earlycamera {

DRMPlaneResourcesWrapper::DRMPlaneResourcesWrapper(int fd)
    : mPlaneRes{nullptr}
    , mDeviceDescriptor{fd}
{
    mPlaneRes = drmModeGetPlaneResources(fd);
}

DRMPlaneResourcesWrapper::~DRMPlaneResourcesWrapper()
{
    if (isValid())
        drmModeFreePlaneResources(mPlaneRes);
}

bool DRMPlaneResourcesWrapper::isValid() const { return mPlaneRes != nullptr; }

uint32_t DRMPlaneResourcesWrapper::planesCount() const
{
    uint32_t result = 0;
    if (isValid())
        result = mPlaneRes->count_planes;
    return result;
}

uint32_t DRMPlaneResourcesWrapper::planeIdAt(const uint32_t index) const
{
    uint32_t result = 0;
    if (isValid()) {
        if (index < planesCount())
            result = mPlaneRes->planes[index];
    }
    return result;
}

std::unique_ptr<DRMPlaneConfig> DRMPlaneResourcesWrapper::getValidPlaneConfig()
{
    std::unique_ptr<DRMPlaneConfig> planeConfig;

    for (unsigned int i = 0; i < planesCount(); i++) {
        uint32_t planeId = planeIdAt(i);

        DRMModePlaneWrapper plane = DRMModePlaneWrapper(mDeviceDescriptor, planeId);
        if (!plane.isValid()) {
            EarlyLogW("DRMPlaneResourcesWrapper::getValidPlaneConfig: drmModeGetPlane failed");
            continue;
        }

        if (!plane.initProperties()) {
            EarlyLogW(
                "DRMPlaneResourcesWrapper::getValidPlaneConfig: init DRM plane properties failed");
            continue;
        }

        planeConfig = std::make_unique<DRMPlaneConfig>(planeId);

        // store property id
        planeConfig->setPropertiesList(plane.getPropertiesConf());

        planeConfig->mX = plane.getX();
        planeConfig->mY = plane.getY();
        // update possible_crtcs
        planeConfig->mPossibleCrtcs = plane.getPossibleCrtcs();

        planeConfig->mShouldDoInitSetup = true;

        EarlyLogI("DRMPlaneResourcesWrapper::getValidPlaneConfig: Found plane id=%u [x=%u, y=%u], "
                  "possible_crtcs=%u\n",
                  planeConfig->getID(), plane.getX(), plane.getY(), planeConfig->mPossibleCrtcs);
        break;
    }

    return planeConfig;
}

}  // namespace com::mitsubishielectric::ahu::earlycamera
