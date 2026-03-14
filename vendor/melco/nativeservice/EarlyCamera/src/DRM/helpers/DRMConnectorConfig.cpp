/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "DRMConnectorConfig.h"

#include <string.h>

namespace com::mitsubishielectric::ahu::earlycamera {

DRMConnectorConfig::DRMConnectorConfig(uint32_t connectorId)
    : DRMConfigBase(connectorId)
    , mMode{}
{
}

void DRMConnectorConfig::copyModesData(drmModeModeInfoPtr copy)
{
    if (copy != nullptr) {
        if (!mMode)
            mMode = std::make_unique<drmModeModeInfo>();

        memcpy(mMode.get(), copy, sizeof(drmModeModeInfo));
    }
}

}  // namespace com::mitsubishielectric::ahu::earlycamera
