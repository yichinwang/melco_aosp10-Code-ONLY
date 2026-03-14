/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "utils/Errors.h"
#include <SurfaceComposerClient.h>
#include <vector>

namespace android {

using ::android::NO_ERROR;
using std::vector;

sp<IBinder> SurfaceComposerClient::m_DummyBinder = nullptr;
sp<SurfaceControl> SurfaceComposerClient::m_DummySurfaceControl = nullptr;
status_t SurfaceComposerClient::m_getDisplayInfoDummyState = 0;
vector<PhysicalDisplayId> SurfaceComposerClient::m_dummyPhysicalDisplayIds;
int32_t SurfaceComposerClient::Transaction::m_DummyLayer = 0;

SurfaceComposerClient::SurfaceComposerClient() {}

sp<IBinder> SurfaceComposerClient::getBuiltInDisplay(int32_t id)
{
    (void)id;
    return m_DummyBinder;
}

void SurfaceComposerClient::openGlobalTransaction() {}

void SurfaceComposerClient::closeGlobalTransaction(bool synchronous) { (void)synchronous; }

status_t SurfaceComposerClient::getDisplayInfo(const sp<IBinder>& display, DisplayInfo* info)
{
    (void)display;
    (void)info;
    return m_getDisplayInfoDummyState;
}

//! Create a surface
sp<SurfaceControl> SurfaceComposerClient::createSurface(
    const String8& name,     // name of the surface
    uint32_t w,              // width in pixel
    uint32_t h,              // height in pixel
    PixelFormat format,      // pixel-format desired
    uint32_t flags,          // usage flags
    SurfaceControl* parent,  // parent
    uint32_t windowType,     // from WindowManager.java (STATUS_BAR, INPUT_METHOD, etc.)
    uint32_t ownerUid        // UID of the task
)
{
    (void)name;
    (void)w;
    (void)h;
    (void)format;
    (void)flags;
    (void)parent;
    (void)windowType;
    (void)ownerUid;
    return m_DummySurfaceControl;
}

void SurfaceComposerClient::resetMockData()
{
    m_DummyBinder = nullptr;
    m_DummySurfaceControl = nullptr;
    m_getDisplayInfoDummyState = 0;
}

vector<PhysicalDisplayId> SurfaceComposerClient::getPhysicalDisplayIds()
{
    return m_dummyPhysicalDisplayIds;
}

sp<IBinder> SurfaceComposerClient::getPhysicalDisplayToken(PhysicalDisplayId displayId)
{
    (void)displayId;
    return m_DummyBinder;
}

status_t SurfaceComposerClient::Transaction::apply(bool synchronous)
{
    (void)synchronous;
    return OK;
}

SurfaceComposerClient::Transaction& SurfaceComposerClient::Transaction::setLayer(
    const sp<SurfaceControl>& sc,
    int32_t z)
{
    (void)sc;
    m_DummyLayer = z;
    return *this;
}

};  // namespace android
