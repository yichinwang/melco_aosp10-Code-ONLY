/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DRMConfigBase.h"

namespace com::mitsubishielectric::ahu::earlycamera {

DRMConfigBase::DRMConfigBase(uint32_t id)
    : mId{id}
{
}

uint32_t DRMConfigBase::getID() const { return mId; }

void DRMConfigBase::setPropertiesList(const std::map<std::string, DRMPropertyConfig>& properties)
{
    mProperties = properties;
}

uint32_t DRMConfigBase::getPropertyId(const std::string key)
{
    uint32_t result = 0;
    if (mProperties.find(key) != mProperties.cend()) {
        result = mProperties[key].mId;
    }
    return result;
}

uint64_t DRMConfigBase::getPropertyValue(const std::string key)
{
    uint32_t result = 0;
    if (mProperties.find(key) != mProperties.cend()) {
        result = mProperties[key].mValue;
    }
    return result;
}

bool DRMConfigBase::setPropertyValue(const std::string key, const uint64_t value)
{
    bool result = false;
    if (mProperties.find(key) != mProperties.cend()) {
        mProperties[key].mValue = value;
        result = true;
    }
    return result;
}

bool DRMConfigBase::setPropertyValueAndUpdate(const drmModeAtomicReqPtr atomicRec,
                                              const std::string key,
                                              const uint64_t value)
{
    bool result = false;
    if (mProperties.find(key) != mProperties.cend()) {
        mProperties[key].mValue = value;

        drmModeAtomicAddProperty(atomicRec, mId, mProperties[key].mId, mProperties[key].mValue);
        result = true;
    }
    return result;
}

void DRMConfigBase::updateDRMProperties(const drmModeAtomicReqPtr atomicRec)
{
    // This operations always return error, so skipped to check. Important is to check
    // drmModeAtomicCommit general result

    for (const auto& pair : mProperties) {
        drmModeAtomicAddProperty(atomicRec, mId, pair.second.mId, pair.second.mValue);
    }
}

}  // namespace com::mitsubishielectric::ahu::earlycamera
