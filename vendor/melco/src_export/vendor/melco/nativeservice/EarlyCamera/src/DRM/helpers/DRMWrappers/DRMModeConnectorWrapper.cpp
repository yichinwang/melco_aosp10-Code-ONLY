/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DRMModeConnectorWrapper.h"

#include "Log/LogConstants.h"

namespace com::mitsubishielectric::ahu::earlycamera {

namespace {
const size_t CONNECTOR_PROPERTIES_NUM = 1;
const std::string CONNECTOR_PROPERTIES_NAMES[CONNECTOR_PROPERTIES_NUM] = {"CRTC_ID"};
}  // namespace

DRMModeConnectorWrapper::DRMModeConnectorWrapper(int fd, uint32_t id)
    : mDeviceDescriptor{fd}
{
    mConnector = drmModeGetConnector(fd, id);
}

DRMModeConnectorWrapper::~DRMModeConnectorWrapper()
{
    if (isValid())
        drmModeFreeConnector(mConnector);
}

bool DRMModeConnectorWrapper::isValid() const { return mConnector != nullptr; }

uint32_t DRMModeConnectorWrapper::getId() const
{
    uint32_t result = 0;

    if (isValid())
        result = mConnector->connector_id;

    return result;
}

uint32_t DRMModeConnectorWrapper::getEncodersCount() const
{
    uint32_t result = 0;

    if (isValid())
        result = mConnector->count_encoders;

    return result;
}

bool DRMModeConnectorWrapper::hasEncoders() const
{
    bool result = false;

    if (isValid() && (mConnector->encoders != nullptr))
        result = true;

    return result;
}

uint32_t DRMModeConnectorWrapper::getEncoderAt(uint32_t idx) const
{
    uint32_t result = 0;

    if (isValid() && (idx < getEncodersCount()))
        result = mConnector->encoders[idx];

    return result;
}

drmModeConnection DRMModeConnectorWrapper::getConnection() const
{
    drmModeConnection result = drmModeConnection::DRM_MODE_UNKNOWNCONNECTION;

    if (isValid())
        result = mConnector->connection;

    return result;
}

uint32_t DRMModeConnectorWrapper::getModesCount() const
{
    uint32_t result = 0;

    if (isValid())
        result = mConnector->count_modes;

    return result;
}

bool DRMModeConnectorWrapper::hasModes() const
{
    bool result = false;

    if (isValid() && (mConnector->modes != nullptr))
        result = true;

    return result;
}

drmModeModeInfoPtr DRMModeConnectorWrapper::getModeAt(uint32_t idx) const
{
    drmModeModeInfoPtr result = nullptr;

    if (isValid() && idx < getModesCount())
        result = &(mConnector->modes[idx]);

    return result;
}

bool DRMModeConnectorWrapper::initProperties()
{
    bool result = 0;

    if (isValid())
        result = initProperties(mDeviceDescriptor, getId());

    return result;
}

bool DRMModeConnectorWrapper::getPropertiesConf(
    std::map<std::string, DRMPropertyConfig>& resultlist)
{
    bool result = true;

    if (mPropertiesWrapper) {
        uint32_t resultId;
        std::map<std::string, DRMPropertyConfig> tmpList{};
        for (std::string name : CONNECTOR_PROPERTIES_NAMES) {
            if (mPropertiesWrapper->getIdByName(resultId, name)) {
                tmpList.emplace(name, DRMPropertyConfig(resultId));
            }
        }

        if (tmpList.size() != CONNECTOR_PROPERTIES_NUM) {
            EarlyLogW("DRMModeConnectorWrapper::getPropertiesConf: Not all properties were found");
            result = false;
        }
        resultlist.insert(tmpList.begin(), tmpList.end());
    }

    return result;
}

bool DRMModeConnectorWrapper::initProperties(int fd, uint32_t id)
{
    bool result = true;
    if (!mPropertiesWrapper) {
        mPropertiesWrapper =
            std::make_unique<DRMObjectPropertiesWrapper>(fd, id, DRM_MODE_OBJECT_CONNECTOR);
    }

    if (!mPropertiesWrapper->isValid()) {
        result = false;
    }
    return result;
}

}  // namespace com::mitsubishielectric::ahu::earlycamera
