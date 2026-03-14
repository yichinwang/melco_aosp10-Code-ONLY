/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockNativeWindow.h"

using ::testing::NaggyMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

static std::weak_ptr<MockNativeWindow> spMockNativeWindow;
std::shared_ptr<MockNativeWindow> getMockNativeWindow()
{
    auto mockPtr{spMockNativeWindow.lock()};
    if (mockPtr == nullptr) {
        mockPtr = std::make_shared<MockNativeWindow>();
        spMockNativeWindow = mockPtr;
    }
    return mockPtr;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

using namespace com::mitsubishielectric::ahu::normalrvc;

int native_window_api_connect(ANativeWindow* window, int api)
{
    auto mockPtr{spMockNativeWindow.lock()};
    if (mockPtr)
        return mockPtr->native_window_api_connect(window, api);

    NaggyMock<MockNativeWindow> defaultMock;
    return defaultMock.native_window_api_connect(window, api);
}

int native_window_api_disconnect(ANativeWindow* window, int api)
{
    auto mockPtr{spMockNativeWindow.lock()};
    if (mockPtr)
        return mockPtr->native_window_api_disconnect(window, api);

    NaggyMock<MockNativeWindow> defaultMock;
    return defaultMock.native_window_api_disconnect(window, api);
}

int native_window_set_crop(ANativeWindow* window, android_native_rect_t const* crop)
{
    auto mockPtr{spMockNativeWindow.lock()};
    if (mockPtr)
        return mockPtr->native_window_set_crop(window, crop);

    NaggyMock<MockNativeWindow> defaultMock;
    return defaultMock.native_window_set_crop(window, crop);
}

int native_window_set_scaling_mode(ANativeWindow* window, int mode)
{
    auto mockPtr{spMockNativeWindow.lock()};
    if (mockPtr)
        return mockPtr->native_window_set_scaling_mode(window, mode);

    NaggyMock<MockNativeWindow> defaultMock;
    return defaultMock.native_window_set_scaling_mode(window, mode);
}

int native_window_set_buffer_count(ANativeWindow* window, size_t bufferCount)
{
    auto mockPtr{spMockNativeWindow.lock()};
    if (mockPtr)
        return mockPtr->native_window_set_buffer_count(window, bufferCount);

    NaggyMock<MockNativeWindow> defaultMock;
    return defaultMock.native_window_set_buffer_count(window, bufferCount);
}

int native_window_set_buffers_dimensions(ANativeWindow* window, int w, int h)
{
    auto mockPtr{spMockNativeWindow.lock()};
    if (mockPtr)
        return mockPtr->native_window_set_buffers_dimensions(window, w, h);

    NaggyMock<MockNativeWindow> defaultMock;
    return defaultMock.native_window_set_buffers_dimensions(window, w, h);
}
