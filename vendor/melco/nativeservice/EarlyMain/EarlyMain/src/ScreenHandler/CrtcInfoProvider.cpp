/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CrtcInfoProvider.h"
#include <EarlyLog.h>
#include <LogConstants.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

CrtcInfoProvider::CrtcInfoProvider(IDrmDevice& drmDevice)
    : mDrmDevice{drmDevice}
{
}

int CrtcInfoProvider::getCrtc(const drmModeConnector& conn, const std::vector<uint32_t>& savedCrtc)
{
    int crtc = findConnectedCrtcEncoder(conn, savedCrtc);
    if (crtc < 0) {
        crtc = getUnconnectedCrtcEncoder(conn, savedCrtc);
        if (crtc < 0) {
            common::EarlyLogE(EARLYMAIN_TAG, "no valid crtc for connector %u", conn.connector_id);
            constexpr auto ERROR_VALUE = -1;
            return ERROR_VALUE;
        }
    }

    return crtc;
}

int CrtcInfoProvider::findConnectedCrtcEncoder(const drmModeConnector& connector,
                                               const std::vector<uint32_t>& savedCrtcs)
{
    drmModeEncoder* enc = nullptr;
    constexpr auto INVALID_CRTC_VALUE = -1;
    int32_t crtc = INVALID_CRTC_VALUE;

    if (connector.encoder_id) {
        enc = mDrmDevice.drmModeGetEncoder(connector.encoder_id);
    }
    else {
        enc = nullptr;
    }

    if (enc) {
        if (enc->crtc_id) {
            crtc = enc->crtc_id;
            for (const auto& savedCrtcId : savedCrtcs) {
                if (static_cast<int>(savedCrtcId) == crtc) {
                    crtc = INVALID_CRTC_VALUE;
                    break;
                }
            }

            if (crtc >= 0) {
                mDrmDevice.drmModeFreeEncoder(enc);
                return crtc;
            }
        }
    }

    if (enc) {
        mDrmDevice.drmModeFreeEncoder(enc);
    }

    return crtc;
}

int CrtcInfoProvider::getUnconnectedCrtcEncoder(const drmModeConnector& connector,
                                                const std::vector<uint32_t>& savedCrtcs)
{
    drmModeEncoder* enc = nullptr;
    constexpr auto INVALID_CRTC_VALUE = -1;
    int crtc = INVALID_CRTC_VALUE;
    drmModeRes* res = mDrmDevice.drmModeGetResources();
    /* If the connector is not currently bound to an encoder or if the
     * encoder+crtc is already used by another connector (actually unlikely
     * but lets be safe), iterate all other available encoders to find a
     * matching CRTC. */
    for (int iEncoder = 0; iEncoder < connector.count_encoders; ++iEncoder) {
        enc = mDrmDevice.drmModeGetEncoder(connector.encoders[iEncoder]);
        if (!enc) {
            common::EarlyLogE(EARLYMAIN_TAG, "cannot retrieve encoder %u:%u", iEncoder,
                              connector.encoders[iEncoder]);
            continue;
        }

        /* iterate all global CRTCs */
        for (int iCrtc = 0; iCrtc < res->count_crtcs; ++iCrtc) {
            /* check whether this CRTC works with the encoder */
            if (!(enc->possible_crtcs & (1 << iCrtc))) {
                continue;
            }

            /* check that no other device already uses this CRTC */
            crtc = res->crtcs[iCrtc];
            for (const auto& savedCrtcId : savedCrtcs) {
                if (static_cast<int>(savedCrtcId) == crtc) {
                    crtc = INVALID_CRTC_VALUE;
                    break;
                }
            }

            /* we have found a CRTC, so save it and return */
            if (crtc >= 0) {
                mDrmDevice.drmModeFreeEncoder(enc);
                mDrmDevice.drmModeFreeResources(res);
                return crtc;
            }
        }

        mDrmDevice.drmModeFreeEncoder(enc);
    }

    mDrmDevice.drmModeFreeResources(res);
    common::EarlyLogE(EARLYMAIN_TAG, "cannot find suitable CRTC for connector %u\n",
                      connector.connector_id);
    return crtc;
}

drmModeCrtcPtr CrtcInfoProvider::getConnectorRelatedCrtc(const drmModeConnector& connector)
{
    drmModeCrtcPtr returnValue = nullptr;
    auto encoderPtr = mDrmDevice.drmModeGetEncoder(connector.encoder_id);
    if (encoderPtr) {
        returnValue = mDrmDevice.drmModeGetCrtc(encoderPtr->crtc_id);
        mDrmDevice.drmModeFreeEncoder(encoderPtr);
    }
    return returnValue;
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
