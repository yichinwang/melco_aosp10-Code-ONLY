/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "gmock/gmock.h"
#include <gtest/gtest.h>

#include <string>

#include "EGLWindowManagerAndroid.h"
#include "EarlyHMIDaemonLog.h"
#include "LogChecker.h"
#include "gui/IBinder.h"
#include "utils/Errors.h"
#include <binder/IServiceManager.h>
#include <gui/SurfaceComposerClient.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

using ::android::IBinder;
using ::android::IServiceManager;
using ::android::sp;
using ::android::status_t;
using ::android::Surface;
using ::android::SurfaceComposerClient;
using ::android::SurfaceControl;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::
    EGLWindowManagerAndroid_SF_waiting_for_info;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::
    EGLWindowManagerAndroid_SF_waiting_took_info;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::EGLWindowManagerAndroid;
using ::com::mitsubishielectric::ahu::earlyhmi::test::getLogChecker;

static const uint16_t STUB_CHECK_SERVICE_TRY_COUNTER = 15;
static const status_t STUB_DISPLAY_INFO_BAD_STATE = 666;
static const status_t STUB_DISPLAY_INFO_GOOD_STATE = 0;
static const int32_t STUB_DISPLAY_LAYER = 0x40000002;

class MockEGLWindowManagerAndroid : public EGLWindowManagerAndroid {
public:
    MockEGLWindowManagerAndroid()
        : EGLWindowManagerAndroid()
    {
        // reset mocks before running new test
        IServiceManager::resetMockData();
        SurfaceComposerClient::resetMockData();
        SurfaceControl::resetMockData();
    }

    bool invokeInitializePlatform() { return initializePlatform(); }

    NativeDisplayType invokeCreateNativeDisplay() { return createNativeDisplay(); }

    NativeWindowType invokeCreateNativeWindow() { return createNativeWindow(); }

    void invokeDestroyNativeDisplay() { destroyNativeDisplay(); }

    void invokeDestroyNativeWindow() { destroyNativeWindow(); }
};

TEST(libStartupHMI_Platform_Main_DRM, testInit)
{
    auto obj = new EGLWindowManagerAndroid();

    EXPECT_NE(obj, nullptr);

    delete obj;
}

TEST(libStartupHMI_Platform_Main_DRM, testInitializePlatformFast)
{
    // Mocks set up
    IServiceManager::defaultManager = new IServiceManager();

    MockEGLWindowManagerAndroid mockObj;

    IServiceManager::m_DummyBinder = sp<IBinder>(new IBinder());

    getLogChecker().clear();
    mockObj.invokeInitializePlatform();

    EXPECT_FALSE(getLogChecker().check(EGLWindowManagerAndroid_SF_waiting_took_info));
}

TEST(libStartupHMI_Platform_Main_DRM, testInitializePlatformSlow)
{
    MockEGLWindowManagerAndroid mockObj;

    IServiceManager::m_DummyBinder = sp<IBinder>(new IBinder());
    IServiceManager::checkServiceSetNullResultCounter(STUB_CHECK_SERVICE_TRY_COUNTER);

    getLogChecker().clear();
    mockObj.invokeInitializePlatform();

    EXPECT_TRUE(getLogChecker().check(EGLWindowManagerAndroid_SF_waiting_for_info));
    EXPECT_TRUE(getLogChecker().check(EGLWindowManagerAndroid_SF_waiting_took_info));
}

TEST(libStartupHMI_Platform_Main_DRM, testCreateNativeDisplay)
{
    MockEGLWindowManagerAndroid mockObj;

    EXPECT_EQ(mockObj.invokeCreateNativeDisplay(), EGL_DEFAULT_DISPLAY);
}

TEST(libStartupHMI_Platform_Main_DRM, testCreateNativeWindowBuiltinNull)
{
    MockEGLWindowManagerAndroid mockObj;

    SurfaceComposerClient::m_DummyBinder = nullptr;
    EXPECT_EQ(mockObj.invokeCreateNativeWindow(), nullptr);

    SurfaceComposerClient::m_dummyPhysicalDisplayIds.push_back(1);
    EXPECT_EQ(mockObj.invokeCreateNativeWindow(), nullptr);
}

TEST(libStartupHMI_Platform_Main_DRM, testCreateNativeWindowBuiltinNotNullDisplayInfoBad)
{
    MockEGLWindowManagerAndroid mockObj;

    SurfaceComposerClient::m_DummyBinder = sp<IBinder>(new IBinder());
    SurfaceComposerClient::m_getDisplayInfoDummyState = STUB_DISPLAY_INFO_BAD_STATE;

    EXPECT_EQ(mockObj.invokeCreateNativeWindow(), nullptr);
}

TEST(libStartupHMI_Platform_Main_DRM, testCreateNativeWindowNormal)
{
    MockEGLWindowManagerAndroid mockObj;
    auto surfacePtr = sp<Surface>(new Surface());

    SurfaceComposerClient::m_DummyBinder = sp<IBinder>(new IBinder());
    SurfaceComposerClient::m_DummySurfaceControl = sp<SurfaceControl>(new SurfaceControl());
    SurfaceComposerClient::m_getDisplayInfoDummyState = STUB_DISPLAY_INFO_GOOD_STATE;
    SurfaceComposerClient::m_dummyPhysicalDisplayIds.push_back(1);
    SurfaceControl::m_DummySurface = surfacePtr;

    EXPECT_EQ(mockObj.invokeCreateNativeWindow(), surfacePtr.get());
    EXPECT_EQ(SurfaceComposerClient::Transaction::m_DummyLayer, STUB_DISPLAY_LAYER);
}

TEST(libStartupHMI_Platform_Main_DRM, testDestroyNativeDisplay)
{
    MockEGLWindowManagerAndroid mockObj;

    mockObj.invokeDestroyNativeDisplay();
}

TEST(libStartupHMI_Platform_Main_DRM, testDestroyNativeWindow)
{
    MockEGLWindowManagerAndroid mockObj;

    mockObj.invokeDestroyNativeWindow();
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
