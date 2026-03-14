/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockDisplayAPI.h"

using ::testing::NaggyMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

static std::weak_ptr<MockDisplayAPI> spMockDisplayAPI;

std::shared_ptr<MockDisplayAPI> getMockDisplayAPI()
{
    auto mockPtr{spMockDisplayAPI.lock()};
    if (mockPtr == nullptr) {
        mockPtr = std::make_shared<MockDisplayAPI>();
        spMockDisplayAPI = mockPtr;
    }
    return mockPtr;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

using namespace com::mitsubishielectric::ahu::normalrvc;

int32_t disp_api_deinit(DISPAPI_HANDLE hctx, uint32_t flags)
{
    auto mockPtr{spMockDisplayAPI.lock()};
    int32_t res{};
    if (mockPtr) {
        res = mockPtr->disp_api_deinit(hctx, flags);
    }
    else {
        NaggyMock<MockDisplayAPI> defaultMock;
        res = defaultMock.disp_api_deinit(hctx, flags);
    }
    return res;
}
int32_t disp_api_get_num_displays(DISPAPI_HANDLE hctx, uint32_t* num_disps, uint32_t* flags)
{
    auto mockPtr{spMockDisplayAPI.lock()};
    int32_t res{};
    if (mockPtr) {
        res = mockPtr->disp_api_get_num_displays(hctx, num_disps, flags);
    }
    else {
        NaggyMock<MockDisplayAPI> defaultMock;
        res = defaultMock.disp_api_get_num_displays(hctx, num_disps, flags);
    }
    return res;
}
int32_t disp_api_init(DISPAPI_HANDLE* hctx, uint32_t flags)
{
    auto mockPtr{spMockDisplayAPI.lock()};
    int32_t res{};
    if (mockPtr) {
        res = mockPtr->disp_api_init(hctx, flags);
    }
    else {
        NaggyMock<MockDisplayAPI> defaultMock;
        res = defaultMock.disp_api_init(hctx, flags);
    }
    return res;
}
int32_t disp_api_get_display_info(DISPAPI_HANDLE hctx, uint32_t index, struct display_info* info)
{
    auto mockPtr{spMockDisplayAPI.lock()};
    int32_t res{};
    if (mockPtr) {
        res = mockPtr->disp_api_get_display_info(hctx, index, info);
    }
    else {
        NaggyMock<MockDisplayAPI> defaultMock;
        res = defaultMock.disp_api_get_display_info(hctx, index, info);
    }
    return res;
}
int32_t disp_api_get_global_pa_range(DISPAPI_HANDLE hctx,
                                     uint32_t disp_id,
                                     struct disp_pa_range* range)
{
    auto mockPtr{spMockDisplayAPI.lock()};
    int32_t res{};
    if (mockPtr) {
        res = mockPtr->disp_api_get_global_pa_range(hctx, disp_id, range);
    }
    else {
        NaggyMock<MockDisplayAPI> defaultMock;
        res = defaultMock.disp_api_get_global_pa_range(hctx, disp_id, range);
    }
    return res;
}
int32_t disp_api_get_global_pa_config(DISPAPI_HANDLE hctx,
                                      uint32_t disp_id,
                                      uint32_t* enable,
                                      struct disp_pa_config* cfg)
{
    auto mockPtr{spMockDisplayAPI.lock()};
    int32_t res{};
    if (mockPtr) {
        res = mockPtr->disp_api_get_global_pa_config(hctx, disp_id, enable, cfg);
    }
    else {
        NaggyMock<MockDisplayAPI> defaultMock;
        res = defaultMock.disp_api_get_global_pa_config(hctx, disp_id, enable, cfg);
    }
    return res;
}
int32_t disp_api_set_global_pa_config(DISPAPI_HANDLE hctx,
                                      uint32_t disp_id,
                                      uint32_t enable,
                                      struct disp_pa_config* cfg)
{
    auto mockPtr{spMockDisplayAPI.lock()};
    int32_t res{};
    if (mockPtr) {
        res = mockPtr->disp_api_set_global_pa_config(hctx, disp_id, enable, cfg);
    }
    else {
        NaggyMock<MockDisplayAPI> defaultMock;
        res = defaultMock.disp_api_set_global_pa_config(hctx, disp_id, enable, cfg);
    }
    return res;
}
int setMetaData(struct private_handle_t* handle, enum DispParamType paramType, void* param)
{
    auto mockPtr{spMockDisplayAPI.lock()};
    int res{};
    if (mockPtr) {
        res = mockPtr->setMetaData(handle, paramType, param);
    }
    else {
        NaggyMock<MockDisplayAPI> defaultMock;
        res = defaultMock.setMetaData(handle, paramType, param);
    }
    return res;
}
