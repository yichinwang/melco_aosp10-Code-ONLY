/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DRMModePropertyWrapper.h"

namespace com::mitsubishielectric::ahu::earlycamera {

DRMModePropertyWrapper::DRMModePropertyWrapper(int fd, uint32_t propertyId)
    : mPropPtr{nullptr}
{
    mPropPtr = drmModeGetProperty(fd, propertyId);
}

DRMModePropertyWrapper::~DRMModePropertyWrapper()
{
    if (isValid())
        drmModeFreeProperty(mPropPtr);
}

bool DRMModePropertyWrapper::isValid() const { return mPropPtr != nullptr; }

uint32_t DRMModePropertyWrapper::getId() const
{
    uint32_t result = 0;
    if (isValid())
        result = mPropPtr->prop_id;
    return result;
}

bool DRMModePropertyWrapper::isPropertyName(const std::string name) const
{
    bool result = false;
    if (isValid()) {
        result = !name.compare(mPropPtr->name);
    }
    return result;
}

}  // namespace com::mitsubishielectric::ahu::earlycamera
