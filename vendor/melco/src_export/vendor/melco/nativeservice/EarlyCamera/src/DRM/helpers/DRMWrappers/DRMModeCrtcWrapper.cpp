/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DRMModeCrtcWrapper.h"
#include "Log/LogConstants.h"

namespace com::mitsubishielectric::ahu::earlycamera {

namespace {
const size_t CRTC_PROPERTIES_NUM = 2;
const std::string CRTC_PROPERTIES_NAMES[CRTC_PROPERTIES_NUM] = {"ACTIVE", "MODE_ID"};
}  // namespace

DRMModeCrtcWrapper::DRMModeCrtcWrapper(int fd, uint32_t id)
    : mDeviceDescriptor{fd}
{
    mCrtc = drmModeGetCrtc(fd, id);
}

DRMModeCrtcWrapper::~DRMModeCrtcWrapper()
{
    if (isValid())
        drmModeFreeCrtc(mCrtc);
}

bool DRMModeCrtcWrapper::isValid() const { return mCrtc != nullptr; }

uint32_t DRMModeCrtcWrapper::getId() const
{
    uint32_t result = 0;

    if (isValid())
        result = mCrtc->crtc_id;

    return result;
}

bool DRMModeCrtcWrapper::initProperties()
{
    bool result = 0;

    if (isValid())
        result = initProperties(mDeviceDescriptor, getId());

    return result;
}

bool DRMModeCrtcWrapper::getPropertiesConf(std::map<std::string, DRMPropertyConfig>& resultlist)
{
    bool result = true;

    if (mPropertiesWrapper) {
        uint32_t resultId;
        std::map<std::string, DRMPropertyConfig> tmpList{};
        for (std::string name : CRTC_PROPERTIES_NAMES) {
            if (mPropertiesWrapper->getIdByName(resultId, name)) {
                tmpList.emplace(name, DRMPropertyConfig(resultId));
            }
        }

        if (tmpList.size() != CRTC_PROPERTIES_NUM) {
            EarlyLogW("DRMModeCrtcWrapper::getPropertiesConf: Not all properties were found");
            result = false;
        }
        resultlist.insert(tmpList.begin(), tmpList.end());
    }

    return result;
}

bool DRMModeCrtcWrapper::initProperties(int fd, uint32_t id)
{
    bool result = true;
    if (!mPropertiesWrapper) {
        mPropertiesWrapper =
            std::make_unique<DRMObjectPropertiesWrapper>(fd, id, DRM_MODE_OBJECT_CRTC);
    }

    if (!mPropertiesWrapper->isValid()) {
        result = false;
    }
    return result;
}

}  // namespace com::mitsubishielectric::ahu::earlycamera
