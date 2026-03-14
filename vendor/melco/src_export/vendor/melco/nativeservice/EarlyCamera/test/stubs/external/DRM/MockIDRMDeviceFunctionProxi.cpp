/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockIDRMDeviceFunctionProxi.h"

using ::testing::NaggyMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

std::weak_ptr<MockIDRMDeviceFunctionProxi> wpMockIDRMFunctionProxyObject;

std::shared_ptr<MockIDRMDeviceFunctionProxi> getMockIDRMDeviceFunction()
{
    auto mockPtr = wpMockIDRMFunctionProxyObject.lock();
    if (nullptr == mockPtr) {
        mockPtr = std::make_shared<MockIDRMDeviceFunctionProxi>();
        wpMockIDRMFunctionProxyObject = mockPtr;
    }
    return mockPtr;
}

std::shared_ptr<MockIDRMDeviceFunctionProxi> getDRMMockPtr()
{
    return wpMockIDRMFunctionProxyObject.lock()
               ? wpMockIDRMFunctionProxyObject.lock()
               : std::make_shared<NaggyMock<MockIDRMDeviceFunctionProxi>>();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

using com::mitsubishielectric::ahu::earlycamera::getDRMMockPtr;

int drmGetCap(int fd, uint64_t capability, uint64_t* value)
{
    return getDRMMockPtr()->drmGetCap(fd, capability, value);
}

int drmSetClientCap(int fd, uint64_t capability, uint64_t value)
{
    return getDRMMockPtr()->drmSetClientCap(fd, capability, value);
}

drmModeResPtr drmModeGetResources(int fd) { return getDRMMockPtr()->drmModeGetResources(fd); }

drmModeConnectorPtr drmModeGetConnector(int fd, uint32_t connectorId)
{
    return getDRMMockPtr()->drmModeGetConnector(fd, connectorId);
}

drmModePropertyPtr drmModeGetProperty(int fd, uint32_t propertyId)
{
    return getDRMMockPtr()->drmModeGetProperty(fd, propertyId);
}

void drmModeFreeProperty(drmModePropertyPtr ptr)
{
    return getDRMMockPtr()->drmModeFreeProperty(ptr);
}

drmModeEncoderPtr drmModeGetEncoder(int fd, uint32_t encoder_id)
{
    return getDRMMockPtr()->drmModeGetEncoder(fd, encoder_id);
}

drmModeCrtcPtr drmModeGetCrtc(int fd, uint32_t crtcId)
{
    return getDRMMockPtr()->drmModeGetCrtc(fd, crtcId);
}

drmModePlaneResPtr drmModeGetPlaneResources(int fd)
{
    return getDRMMockPtr()->drmModeGetPlaneResources(fd);
}

drmModePlanePtr drmModeGetPlane(int fd, uint32_t plane_id)
{
    return getDRMMockPtr()->drmModeGetPlane(fd, plane_id);
}

drmModeObjectPropertiesPtr drmModeObjectGetProperties(int fd,
                                                      uint32_t object_id,
                                                      uint32_t object_type)
{
    return getDRMMockPtr()->drmModeObjectGetProperties(fd, object_id, object_type);
}

void drmModeFreeObjectProperties(drmModeObjectPropertiesPtr ptr)
{
    getDRMMockPtr()->drmModeFreeObjectProperties(ptr);
}

drmModeAtomicReqPtr drmModeAtomicAlloc(void) { return getDRMMockPtr()->drmModeAtomicAlloc(); }

void drmModeFreeModeInfo(drmModeModeInfoPtr ptr) { getDRMMockPtr()->drmModeFreeModeInfo(ptr); }

void drmModeFreeResources(drmModeResPtr ptr) { getDRMMockPtr()->drmModeFreeResources(ptr); }

void drmModeFreeFB(drmModeFBPtr ptr) { getDRMMockPtr()->drmModeFreeFB(ptr); }

void drmModeFreeCrtc(drmModeCrtcPtr ptr) { getDRMMockPtr()->drmModeFreeCrtc(ptr); }

void drmModeFreeConnector(drmModeConnectorPtr ptr) { getDRMMockPtr()->drmModeFreeConnector(ptr); }

void drmModeFreeEncoder(drmModeEncoderPtr ptr) { getDRMMockPtr()->drmModeFreeEncoder(ptr); }

void drmModeFreePlane(drmModePlanePtr ptr) { getDRMMockPtr()->drmModeFreePlane(ptr); }

void drmModeFreePlaneResources(drmModePlaneResPtr ptr)
{
    getDRMMockPtr()->drmModeFreePlaneResources(ptr);
}
void drmModeAtomicFree(drmModeAtomicReqPtr req) { getDRMMockPtr()->drmModeAtomicFree(req); }

int drmModeAtomicAddProperty(drmModeAtomicReqPtr req,
                             uint32_t object_id,
                             uint32_t property_id,
                             uint64_t value)
{
    return getDRMMockPtr()->drmModeAtomicAddProperty(req, object_id, property_id, value);
}

int drmModeAtomicCommit(int fd, drmModeAtomicReqPtr req, uint32_t flags, void* user_data)
{
    return getDRMMockPtr()->drmModeAtomicCommit(fd, req, flags, user_data);
}

void drmModeAtomicSetCursor(drmModeAtomicReqPtr req, int cursor)
{
    getDRMMockPtr()->drmModeAtomicSetCursor(req, cursor);
}

int drmModeCreatePropertyBlob(int fd, const void* data, size_t size, uint32_t* id)
{
    return getDRMMockPtr()->drmModeCreatePropertyBlob(fd, data, size, id);
}

int drmModeAddFB2(int fd,
                  uint32_t width,
                  uint32_t height,
                  uint32_t pixel_format,
                  const uint32_t bo_handles[4],
                  const uint32_t pitches[4],
                  const uint32_t offsets[4],
                  uint32_t* buf_id,
                  uint32_t flags)
{
    return getDRMMockPtr()->drmModeAddFB2(fd, width, height, pixel_format, bo_handles, pitches,
                                          offsets, buf_id, flags);
}

int drmModeRmFB(int fd, uint32_t bufferId) { return getDRMMockPtr()->drmModeRmFB(fd, bufferId); }

int drmIoctl(int fd, unsigned long request, void* arg)
{
    return getDRMMockPtr()->drmIoctl(fd, request, arg);
}

void* drm_mmap(void* addr, size_t length, int prot, int flags, int fd, loff_t offset)
{
    return getDRMMockPtr()->drm_mmap(addr, length, prot, flags, fd, offset);
}
