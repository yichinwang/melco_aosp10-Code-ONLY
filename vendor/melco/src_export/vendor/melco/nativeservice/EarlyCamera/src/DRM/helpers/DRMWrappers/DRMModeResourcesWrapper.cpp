#include "DRMModeResourcesWrapper.h"

#include "Log/LogConstants.h"
#include <errno.h>

#include "DRM/helpers/DRMWrappers/DRMModeConnectorWrapper.h"
#include "DRM/helpers/DRMWrappers/DRMModeCrtcWrapper.h"
#include "DRM/helpers/DRMWrappers/DRMModeEncoderWrapper.h"

namespace com::mitsubishielectric::ahu::earlycamera {

DRMModeResourcesWrapper::DRMModeResourcesWrapper(int deviceFd)
    : mDeviceDescriptor{deviceFd}
{
    mResources = drmModeGetResources(deviceFd);

    if (!mResources) {
        EarlyLogW("DRMModeResourcesWrapper::constructor: Cannot retrieve DRM resources (%d): %m\n",
                  deviceFd, errno);
    }
}

DRMModeResourcesWrapper::~DRMModeResourcesWrapper()
{
    if (isValid()) {
        drmModeFreeResources(mResources);
        mResources = nullptr;
    }
}

bool DRMModeResourcesWrapper::isValid() const { return mResources != nullptr; }

bool DRMModeResourcesWrapper::hasConnectors() const
{
    bool result = false;
    if (isValid())
        result = mResources->connectors != nullptr;
    return result;
}

bool DRMModeResourcesWrapper::hasCRTCs() const
{
    bool result = false;
    if (isValid())
        result = mResources->crtcs != nullptr;
    return result;
}

uint32_t DRMModeResourcesWrapper::countConnectors() const
{
    uint32_t result = 0;
    if (isValid())
        result = mResources->count_connectors;
    return result;
}

uint32_t DRMModeResourcesWrapper::getConnectorIdAt(uint32_t idx) const
{
    uint32_t result = 0;
    if (isValid() && (idx < countConnectors()))
        result = mResources->connectors[idx];
    return result;
}

uint32_t DRMModeResourcesWrapper::countCRTCs() const
{
    uint32_t result = 0;
    if (isValid())
        result = mResources->count_crtcs;
    return result;
}

uint32_t DRMModeResourcesWrapper::getCRTCIdAt(uint32_t idx) const
{
    uint32_t result = 0;
    if (isValid() && (idx < countCRTCs()))
        result = mResources->crtcs[idx];
    return result;
}

std::unique_ptr<DRMConnectorConfig> DRMModeResourcesWrapper::getValidConnector()
{
    std::unique_ptr<DRMConnectorConfig> config;

    if (hasConnectors()) {
        for (uint32_t i = 0; i < countConnectors(); ++i) {
            DRMModeConnectorWrapper conn =
                DRMModeConnectorWrapper(mDeviceDescriptor, getConnectorIdAt(i));

            if (!conn.isValid() || !conn.hasEncoders()) {
                EarlyLogW(
                    "DRMModeResourcesWrapper::getValidConnector: drmModeGetConnector failed\n");
                continue;
            }

            if (conn.getConnection() != DRM_MODE_CONNECTED) {
                EarlyLogW(
                    "DRMModeResourcesWrapper::getValidConnector: Connector is not connected, try "
                    "other one\n");
                continue;
            }

            if (!conn.hasModes()) {
                EarlyLogW("DRMModeResourcesWrapper::getValidConnector: Connector has no modes, try "
                          "other one\n");
                continue;
            }

            // ---- store connector property id ----
            // store property id
            if (!conn.initProperties()) {
                EarlyLogW(
                    "DRMModeResourcesWrapper::getValidConnector: init connector properties failed");
                continue;
            }

            std::map<std::string, DRMPropertyConfig> resultlist;
            if (!conn.getPropertiesConf(resultlist)) {
                EarlyLogE("DRMModeResourcesWrapper::getValidConnector: Failed to init connector, "
                          "CRTC_ID property is not found\n");
                continue;
            }

            config = std::make_unique<DRMConnectorConfig>(conn.getId());
            config->setPropertiesList(resultlist);

            if (conn.getModesCount() > 0) {
                config->copyModesData(conn.getModeAt(0));
            }

            EarlyLogI(
                "DRMModeResourcesWrapper::getValidConnector: Succesfully found connector_id=%d\n",
                config->getID());
            break;  // found
        }
    }
    else {
        EarlyLogE("DRMModeResourcesWrapper::getValidConnector: Connectors are empty\n");
    }

    return config;
}

std::unique_ptr<DRMCrtcConfig> DRMModeResourcesWrapper::getValidCRTC(uint32_t connectorId)
{
    std::unique_ptr<DRMCrtcConfig> resultCrtc;

    do {
        if (!mResources) {
            EarlyLogW("DRMModeResourcesWrapper::getValidCRTC: Resources were not initialized\n");
            break;
        }

        if (!hasCRTCs()) {
            EarlyLogW("DRMModeResourcesWrapper::getValidCRTC: Has no available CRTCs\n");
            break;
        }

        DRMModeConnectorWrapper conn = DRMModeConnectorWrapper(mDeviceDescriptor, connectorId);
        if (!conn.isValid()) {
            EarlyLogW("DRMModeResourcesWrapper::getValidCRTC: drmModeGetConnector failed \n");
            break;
        }
        for (uint32_t i = 0; i < conn.getEncodersCount(); ++i) {
            DRMModeEncoderWrapper encoder =
                DRMModeEncoderWrapper(mDeviceDescriptor, conn.getEncoderAt(i));

            if (!encoder.isValid()) {
                continue;
            }

            for (uint32_t j = 0; j < countCRTCs(); j++) {
                // check whether this CRTC works with the encoder
                if (!(encoder.getPossibleCrtcs() & (1 << j))) {
                    continue;
                }

                DRMModeCrtcWrapper crtc = DRMModeCrtcWrapper(mDeviceDescriptor, getCRTCIdAt(j));
                if (!crtc.isValid()) {
                    EarlyLogW(
                        "DRMModeResourcesWrapper::getValidCRTC: drmModeGetCrtc returned null.");
                    continue;
                }

                // store property id
                if (!crtc.initProperties()) {
                    EarlyLogW(
                        "DRMModeResourcesWrapper::getValidCRTC: drmModeObjectGetProperties failed");
                    continue;
                }

                resultCrtc = std::make_unique<DRMCrtcConfig>(crtc.getId());

                std::map<std::string, DRMPropertyConfig> resultlist;
                crtc.getPropertiesConf(resultlist);
                resultCrtc->setPropertiesList(resultlist);

                auto id = resultCrtc->getID();
                auto propIdActive = resultCrtc->getPropertyId("ACTIVE");
                auto propIdMode = resultCrtc->getPropertyId("MODE_ID");
                EarlyLogI("DRMModeResourcesWrapper::getValidCRTC: Found mCrtcId = %d at i=%d "
                          "mActivePropId = %d, mModeIdPropId =%d",
                          id, j, propIdActive, propIdMode);

                break;  // found
            }

            if (resultCrtc)
                break;  // found
        }

    } while (false);

    return resultCrtc;
}

}  // namespace com::mitsubishielectric::ahu::earlycamera
