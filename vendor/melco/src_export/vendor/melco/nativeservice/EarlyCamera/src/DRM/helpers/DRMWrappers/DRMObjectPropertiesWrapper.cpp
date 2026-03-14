/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DRMObjectPropertiesWrapper.h"

#include "Log/LogConstants.h"

namespace com::mitsubishielectric::ahu::earlycamera {

DRMObjectPropertiesWrapper::DRMObjectPropertiesWrapper(int fd,
                                                       uint32_t objectId,
                                                       uint32_t objectType)
    : mPropsPtr{nullptr}
    , mDeviceDescriptor{fd}
{
    mPropsPtr = drmModeObjectGetProperties(fd, objectId, objectType);

    initProperties();
}

DRMObjectPropertiesWrapper::~DRMObjectPropertiesWrapper()
{
    if (isValid())
        drmModeFreeObjectProperties(mPropsPtr);
}

bool DRMObjectPropertiesWrapper::isValid() const { return mPropsPtr != nullptr; }

bool DRMObjectPropertiesWrapper::getIdByName(uint32_t& resultId, const std::string& name) const
{
    bool result = false;
    for (size_t j = 0; j < mProperties.size(); j++) {
        if (!mProperties[j]->isValid()) {
            continue;
        }

        if (mProperties[j]->isPropertyName(name)) {
            resultId = mProperties[j]->getId();
            result = true;
            break;
        }
    }
    return result;
}

void DRMObjectPropertiesWrapper::initProperties()
{
    if (isValid()) {
        for (uint32_t j = 0; j < mPropsPtr->count_props; j++) {
            std::unique_ptr<DRMModePropertyWrapper> prop =
                std::make_unique<DRMModePropertyWrapper>(mDeviceDescriptor, mPropsPtr->props[j]);
            if (!prop->isValid()) {
                EarlyLogW("DRMObjectPropertiesWrapper::initProperties: drmModeGetProperty failed");
                continue;
            }

            mProperties.push_back(std::move(prop));
        }
    }
}

}  // namespace com::mitsubishielectric::ahu::earlycamera
