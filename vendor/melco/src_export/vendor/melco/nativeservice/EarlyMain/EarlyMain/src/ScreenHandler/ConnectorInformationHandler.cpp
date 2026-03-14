/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConnectorInformationHandler.h"
#include <EarlyLog.h>
#include <LogConstants.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

ConnectorInformationHandler::ConnectorInformationHandler(IDrmDevice& drmDevice)
    : mDrmDevice{drmDevice}
{
}

std::vector<drmModeConnector*> ConnectorInformationHandler::getConnectedConnectors(drmModeRes* res)
{
    if (!res) {
        return std::vector<drmModeConnector*>{};
    }
    std::vector<drmModeConnector*> connectedConnectors;
    /* iterate all connectors */
    for (int iConnector = 0; iConnector < res->count_connectors; ++iConnector) {
        /* get information for each connector */
        drmModeConnector* conn = mDrmDevice.drmModeGetConnector(res->connectors[iConnector]);
        if (!conn) {
            common::EarlyLogE(EARLYMAIN_TAG, "cannot retrieve DRM connector %u:%u", iConnector,
                              res->connectors[iConnector]);
            mDrmDevice.drmModeFreeConnector(conn);
            continue;
        }

        /* check if a monitor is connected */
        if (conn->connection != DRM_MODE_CONNECTED) {
            common::EarlyLogW(EARLYMAIN_TAG, "ignoring unused connector %u", conn->connector_id);
            mDrmDevice.drmModeFreeConnector(conn);
            continue;
        }

        /* check if there is at least one valid mode */
        if (conn->count_modes == 0) {
            common::EarlyLogW(EARLYMAIN_TAG, "no valid mode for connector %u\n",
                              conn->connector_id);
            mDrmDevice.drmModeFreeConnector(conn);
            continue;
        }
        connectedConnectors.push_back(conn);
    }
    return connectedConnectors;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

void ConnectorInformationHandler::freeConnectors(std::vector<drmModeConnector*> connectors)
{
    for (auto connector : connectors) {
        mDrmDevice.drmModeFreeConnector(connector);
    }
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
