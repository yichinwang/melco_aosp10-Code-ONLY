/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DRMModePlaneWrapper.h"

#include "Log/LogConstants.h"

namespace com::mitsubishielectric::ahu::earlycamera {

namespace {
const size_t PLANE_PROPERTIES_NUM = 12;
const std::string PLANE_PROPERTIES_NAMES[PLANE_PROPERTIES_NUM] = {
    "FB_ID",  "CRTC_ID", "zpos",  "alpha", "CRTC_X", "CRTC_Y",
    "CRTC_W", "CRTC_H",  "SRC_X", "SRC_Y", "SRC_W",  "SRC_H"};
}  // namespace

DRMModePlaneWrapper::DRMModePlaneWrapper(int fd, uint32_t planeId)
    : mPlanePtr{nullptr}
    , mDeviceDescriptor{fd}
    , mPlaneId{planeId}
{
    mPlanePtr = drmModeGetPlane(fd, planeId);
}

bool DRMModePlaneWrapper::isValid() const { return mPlanePtr != nullptr; }

bool DRMModePlaneWrapper::initProperties() { return initProperties(mDeviceDescriptor, mPlaneId); }

uint32_t DRMModePlaneWrapper::getPossibleCrtcs() const
{
    uint32_t result = 0;
    if (isValid())
        result = mPlanePtr->possible_crtcs;
    return result;
}

uint32_t DRMModePlaneWrapper::getX() const
{
    uint32_t result = 0;
    if (isValid())
        result = mPlanePtr->x;
    return result;
}

uint32_t DRMModePlaneWrapper::getY() const
{
    uint32_t result = 0;
    if (isValid())
        result = mPlanePtr->y;
    return result;
}

std::map<std::string, DRMPropertyConfig> DRMModePlaneWrapper::getPropertiesConf()
{
    std::map<std::string, DRMPropertyConfig> properties;

    if (mPropertiesWrapper) {
        uint32_t resultId;
        for (std::string name : PLANE_PROPERTIES_NAMES) {
            if (mPropertiesWrapper->getIdByName(resultId, name)) {
                properties.emplace(name, DRMPropertyConfig(resultId));
            }
        }

        if (properties.size() != PLANE_PROPERTIES_NUM) {
            EarlyLogW("DRMModePlaneWrapper::getPropertiesConf: Not all properties were found");
        }
    }

    return properties;
}

DRMModePlaneWrapper::~DRMModePlaneWrapper()
{
    if (isValid())
        drmModeFreePlane(mPlanePtr);
}

bool DRMModePlaneWrapper::initProperties(int fd, uint32_t planeId)
{
    bool result = true;
    if (!mPropertiesWrapper) {
        mPropertiesWrapper =
            std::make_unique<DRMObjectPropertiesWrapper>(fd, planeId, DRM_MODE_OBJECT_PLANE);
    }

    if (!mPropertiesWrapper->isValid()) {
        result = false;
    }
    return result;
}

}  // namespace com::mitsubishielectric::ahu::earlycamera
