/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DRMModeEncoderWrapper.h"

namespace com::mitsubishielectric::ahu::earlycamera {

DRMModeEncoderWrapper::DRMModeEncoderWrapper(int fd, uint32_t id)
{
    mEncoder = drmModeGetEncoder(fd, id);
}

DRMModeEncoderWrapper::~DRMModeEncoderWrapper()
{
    if (isValid())
        drmModeFreeEncoder(mEncoder);
}

bool DRMModeEncoderWrapper::isValid() const { return mEncoder != nullptr; }

uint32_t DRMModeEncoderWrapper::getPossibleCrtcs() const
{
    uint32_t result = 0;

    if (isValid())
        result = mEncoder->possible_crtcs;

    return result;
}

}  // namespace com::mitsubishielectric::ahu::earlycamera
