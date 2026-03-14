/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SurfaceControl.h"

namespace android {

sp<Surface> SurfaceControl::m_DummySurface = nullptr;
int32_t SurfaceControl::m_DummyLayer = 0;

status_t SurfaceControl::setLayer(int32_t layer)
{
    m_DummyLayer = layer;
    return NO_ERROR;
}

sp<Surface> SurfaceControl::getSurface() const { return m_DummySurface; }

void SurfaceControl::resetMockData()
{
    m_DummySurface = nullptr;
    m_DummyLayer = 0;
}

};  // namespace android
