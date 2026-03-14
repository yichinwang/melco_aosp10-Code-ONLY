/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockQCarCam.h"
#include <qcarcam.h>

using ::testing::NaggyMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

std::weak_ptr<MockIQCarCamFunctionProxy> wpMockIQCarCamFunctionProxyObject;

std::shared_ptr<MockIQCarCamFunctionProxy> getMockIQCarCamFunction()
{
    auto mockPtr = wpMockIQCarCamFunctionProxyObject.lock();
    if (nullptr == mockPtr) {
        mockPtr = std::make_shared<MockIQCarCamFunctionProxy>();
        wpMockIQCarCamFunctionProxyObject = mockPtr;
    }
    return mockPtr;
}

std::shared_ptr<MockIQCarCamFunctionProxy> getMockPtr()
{
    return wpMockIQCarCamFunctionProxyObject.lock()
               ? wpMockIQCarCamFunctionProxyObject.lock()
               : std::make_shared<NaggyMock<MockIQCarCamFunctionProxy>>();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

using com::mitsubishielectric::ahu::normalrvc::getMockPtr;

qcarcam_hndl_t qcarcam_open(qcarcam_input_desc_t desc) { return getMockPtr()->qcarcam_open(desc); }

qcarcam_ret_t qcarcam_close(qcarcam_hndl_t hndl) { return getMockPtr()->qcarcam_close(hndl); }
qcarcam_ret_t qcarcam_power_resume(qcarcam_hndl_t hndl)
{
    return getMockPtr()->qcarcam_power_resume(hndl);
}
qcarcam_ret_t qcarcam_power_suspend(qcarcam_hndl_t hndl)
{
    return getMockPtr()->qcarcam_power_suspend(hndl);
}

qcarcam_ret_t qcarcam_start(qcarcam_hndl_t hndl) { return getMockPtr()->qcarcam_start(hndl); }

qcarcam_ret_t qcarcam_stop(qcarcam_hndl_t hndl) { return getMockPtr()->qcarcam_stop(hndl); }

qcarcam_ret_t qcarcam_pause(qcarcam_hndl_t hndl) { return getMockPtr()->qcarcam_pause(hndl); }

qcarcam_ret_t qcarcam_resume(qcarcam_hndl_t hndl) { return getMockPtr()->qcarcam_resume(hndl); }

qcarcam_ret_t qcarcam_s_buffers(qcarcam_hndl_t hndl, qcarcam_buffers_t* p_buffers)
{
    return getMockPtr()->qcarcam_s_buffers(hndl, p_buffers);
}

qcarcam_ret_t qcarcam_release_frame(qcarcam_hndl_t hndl, unsigned int idx)
{
    return getMockPtr()->qcarcam_release_frame(hndl, idx);
}

qcarcam_ret_t qcarcam_get_frame(qcarcam_hndl_t hndl,
                                qcarcam_frame_info_t* p_frame_info,
                                unsigned long long int timeout,
                                unsigned int flags)
{
    return getMockPtr()->qcarcam_get_frame(hndl, p_frame_info, timeout, flags);
}

qcarcam_ret_t qcarcam_query_inputs(qcarcam_input_t* p_inputs,
                                   unsigned int size,
                                   unsigned int* ret_size)
{
    return getMockPtr()->qcarcam_query_inputs(p_inputs, size, ret_size);
}

qcarcam_ret_t qcarcam_g_param(qcarcam_hndl_t hndl,
                              qcarcam_param_t param,
                              qcarcam_param_value_t* p_value)
{
    return getMockPtr()->qcarcam_g_param(hndl, param, p_value);
}

qcarcam_ret_t qcarcam_s_param(qcarcam_hndl_t hndl,
                              qcarcam_param_t param,
                              const qcarcam_param_value_t* p_value)
{
    return getMockPtr()->qcarcam_s_param(hndl, param, p_value);
}

qcarcam_ret_t qcarcam_initialize(qcarcam_init_t* p_init_params)
{
    return getMockPtr()->qcarcam_initialize(p_init_params);
}

qcarcam_ret_t qcarcam_uninitialize(void) { return getMockPtr()->qcarcam_uninitialize(); }

void qcarcam_switch_to_logcat() { return getMockPtr()->qcarcam_switch_to_logcat(); }
