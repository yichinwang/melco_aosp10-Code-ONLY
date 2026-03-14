#include "DRMPropertyConfig.h"

namespace com::mitsubishielectric::ahu::earlycamera {

DRMPropertyConfig::DRMPropertyConfig()
    : mId{0}
    , mValue{0}
{
}

DRMPropertyConfig::DRMPropertyConfig(const uint32_t id)
    : mId{id}
    , mValue{0}
{
}

DRMPropertyConfig::DRMPropertyConfig(const DRMPropertyConfig& obj)
{
    this->mId = obj.mId;
    this->mValue = obj.mValue;
}

}  // namespace com::mitsubishielectric::ahu::earlycamera
