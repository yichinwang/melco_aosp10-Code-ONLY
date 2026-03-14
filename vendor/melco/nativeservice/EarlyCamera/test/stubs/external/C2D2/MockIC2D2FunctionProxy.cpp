/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockIC2D2FunctionProxy.h"

using ::testing::NaggyMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

std::weak_ptr<MockIC2D2FunctionProxy> wpMockIC2D2FunctionProxyObject;

std::shared_ptr<MockIC2D2FunctionProxy> getMockIC2D2FunctionProxy()
{
    auto mockPtr = wpMockIC2D2FunctionProxyObject.lock();
    if (nullptr == mockPtr) {
        mockPtr = std::make_shared<MockIC2D2FunctionProxy>();
        wpMockIC2D2FunctionProxyObject = mockPtr;
    }
    return mockPtr;
}
std::shared_ptr<MockIC2D2FunctionProxy> getC2D2MockPtr()
{
    return wpMockIC2D2FunctionProxyObject.lock()
               ? wpMockIC2D2FunctionProxyObject.lock()
               : std::make_shared<NaggyMock<MockIC2D2FunctionProxy>>();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

using com::mitsubishielectric::ahu::earlycamera::getC2D2MockPtr;

C2D_STATUS c2dDriverInit(C2D_DRIVER_SETUP_INFO* set_driver_op)
{
    return getC2D2MockPtr()->c2dDriverInit(set_driver_op);
}

C2D_STATUS c2dDriverDeInit() { return getC2D2MockPtr()->c2dDriverDeInit(); }

C2D_STATUS c2dDraw(uint32 target_id,
                   uint32 target_config,
                   C2D_RECT* target_scissor,
                   uint32 target_mask_id,
                   uint32 target_color_key,
                   C2D_OBJECT* objects_list,
                   uint32 num_objects)
{
    return getC2D2MockPtr()->c2dDraw(target_id, target_config, target_scissor, target_mask_id,
                                     target_color_key, objects_list, num_objects);
}

C2D_STATUS c2dFlush(uint32 target_id, c2d_ts_handle* timestamp)
{
    return getC2D2MockPtr()->c2dFlush(target_id, timestamp);
}

C2D_STATUS c2dWaitTimestamp(c2d_ts_handle timestamp)
{
    return getC2D2MockPtr()->c2dWaitTimestamp(timestamp);
}

C2D_STATUS c2dMapAddr(int mem_fd,
                      void* hostptr,
                      uint32 len,
                      uint32 offset,
                      uint32 flags,
                      void** gpuaddr)
{
    return getC2D2MockPtr()->c2dMapAddr(mem_fd, hostptr, len, offset, flags, gpuaddr);
}

C2D_STATUS c2dUnMapAddr(void* gpuaddr) { return getC2D2MockPtr()->c2dUnMapAddr(gpuaddr); }

C2D_STATUS c2dCreateSurface(uint32* surface_id,
                            uint32 surface_bits,
                            C2D_SURFACE_TYPE surface_type,
                            void* surface_definition)
{
    return getC2D2MockPtr()->c2dCreateSurface(surface_id, surface_bits, surface_type,
                                              surface_definition);
}

C2D_STATUS c2dUpdateSurface(uint32 surface_id,
                            uint32 surface_bits,
                            C2D_SURFACE_TYPE surface_type,
                            void* surface_definition)
{
    return getC2D2MockPtr()->c2dUpdateSurface(surface_id, surface_bits, surface_type,
                                              surface_definition);
}

C2D_STATUS c2dDestroySurface(uint32 surface_id)
{
    return getC2D2MockPtr()->c2dDestroySurface(surface_id);
}
