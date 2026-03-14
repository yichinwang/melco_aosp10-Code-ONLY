/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyHMIDaemon.h"
#include "ISMDaemonConnector.h"
#include "MockFreetype.h"
#include "MockHarfbuzz.h"
#include "app_consts.h"
#include "gui/IBinder.h"
#include "libbootd/BootdClientCreator.h"
#include "libbootd/IEarlyHmiClient.h"
#include "libbootd/IEarlyHmiListener.h"
#include <EGLWindowManager.h>
#include <binder/IServiceManager.h>
#include <cpucom/CpuCom.h>
#include <cutils/properties.h>
#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <memory>

extern bool mockEglDisplayNoDisplay;
extern bool mockEglInitialize;
extern bool mockEglCreateWindowNoSurface;
extern bool mockEglCreateContextNoContext;
extern int mockEglMakeCurrentReturn;
extern int mockTimesEglMakeCurrentCalled;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace impl {

using ::android::IBinder;
using ::android::IServiceManager;
using ::android::sp;
using ::com::mitsubishielectric::ahu::bootdaemon::lib::BootdClientCreator;
using ::com::mitsubishielectric::ahu::bootdaemon::lib::IEarlyHmiClient;
using ::com::mitsubishielectric::ahu::bootdaemon::lib::IEarlyHmiListener;
using ::com::mitsubishielectric::ahu::cpucom::ICpuCom;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::EventQueue;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::PlatformType_t;
using test::MockFreetypeHolder;
using test::MockHarfbuzzHolder;

namespace {

template <typename T>
sp<T> make_sp()
{
    return new T();
}

class ThreadGuard {
public:
    explicit ThreadGuard(std::thread&& _t)
        : t(std::move(_t))
    {
    }
    ~ThreadGuard()
    {
        if (t.joinable()) {
            t.join();
        }
    }

private:
    std::thread t;
};

class TestHelper {
public:
    TestHelper()
    {
        //        inotify_mocks::setINotifyAddWatchReturn(1);
        //        char dummyDir[] = "";
        //        setOpenDirReturn(dummyDir);

        mockEglDisplayNoDisplay = false;
        mockEglCreateWindowNoSurface = false;
        mockEglInitialize = true;
        mockEglCreateContextNoContext = false;
        mockEglMakeCurrentReturn = 1;
        mockTimesEglMakeCurrentCalled = 0;
        //        inotify_mocks::setINotifyAddWatchReturn(0);

        IEarlyHmiClient::resetCounters();
        ICpuCom::resetCounter();
        IServiceManager::resetMockData();
    }
    void create()
    {
        IServiceManager::defaultManager = make_sp<IServiceManager>();
        IServiceManager::m_DummyBinder = make_sp<IBinder>();
    }

    ~TestHelper() {}
};

class EarlyHMIDaemonTest : public testing::Test {
public:
    EarlyHMIDaemonTest() {}

    virtual ~EarlyHMIDaemonTest() {}

    void expectStart() { EXPECT_EQ(EXIT_SUCCESS, mEarlyHmiDaemon.start()); }
    void expectSendToCpuComDaemon() { EXPECT_EQ(1, ICpuCom::getSendTouchEventCounter()); }

    void assertDisclaimerEndCounter()
    {
        ASSERT_EQ(1, IEarlyHmiClient::getDisclaimerIsReadyToEndCounter());
    }
    void assertSplashEndCounter()
    {
        usleep(5000);
        ASSERT_EQ(1, IEarlyHmiClient::getSplashScreenDisplayEndCounter());
    }

    void assertShutdownEndCounter()
    {
        ASSERT_EQ(2, IEarlyHmiClient::getShutdownScreenDisplayEndCounter());
    }

protected:
    EarlyHMIDaemon mEarlyHmiDaemon;
};

std::shared_ptr<IEarlyHmiListener> getListener()
{
    const int count_repeat = 20;
    int i = 0;
    std::shared_ptr<IEarlyHmiListener> listener = nullptr;
    while (i < count_repeat) {
        listener = BootdClientCreator::getListener().lock();
        if (listener) {
            return listener;
        }

        usleep(50000);
        ++i;
    }

    return nullptr;
};

};  // namespace

TEST_F(EarlyHMIDaemonTest, REF_9106_Display_screen_on_Main_DRM_Disclaimer_screen)
{
    TestHelper testHelper;

    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;
    freetype.initNormal(5, 10);
    harfbuzz.initNormal(10, 0);

    ThreadGuard j(std::thread([&] {
        auto listener = getListener();
        ASSERT_NE(listener, nullptr);
        listener->displayDisclaimerViaSurfaceflinger();
        usleep(100000);
        listener->showAcceptButton();
        sleep(6);
        listener->finishRole();
        listener->endScreen();
    }));

    testHelper.create();

    expectStart();
    assertDisclaimerEndCounter();
}

TEST_F(EarlyHMIDaemonTest, REF_9106_Display_screen_on_Main_DRM_Disclaimer_screen_with_accept_button)
{
    TestHelper testHelper;

    MockFreetypeHolder freetype;
    MockHarfbuzzHolder harfbuzz;
    freetype.initNormal(4, 8);
    harfbuzz.initNormal(8, 0);

    ThreadGuard j(std::thread([&] {
        auto listener = getListener();
        listener->displayDisclaimerWithAcceptButtonViaSurfaceflinger();
        sleep(6);
        listener->finishRole();
        listener->endScreen();
    }));

    testHelper.create();

    expectStart();
    assertDisclaimerEndCounter();
}

TEST_F(EarlyHMIDaemonTest, REF_9106_Display_screen_on_Main_DRM_Black_screen)
{
    TestHelper testHelper;

    ThreadGuard j(std::thread([] {
        auto listener = getListener();
        ASSERT_NE(listener, nullptr);
        listener->showBlackScreenViaEarlyDrm();
        usleep(100000);
        listener->finishRole();
        listener->endScreen();
    }));

    testHelper.create();

    expectStart();
}

TEST_F(EarlyHMIDaemonTest, REF_9106_Display_screen_on_Main_DRM_startup_animation_and_splash_screen)
{
    TestHelper testHelper;

    ThreadGuard j(std::thread([&] {
        auto listener = getListener();
        ASSERT_NE(listener, nullptr);
        listener->showStartupAnimationViaSurfaceflinger();
        usleep(100000);
        listener->finishRole();
        listener->endScreen();
    }));

    testHelper.create();

    expectStart();
    assertSplashEndCounter();
}

TEST_F(EarlyHMIDaemonTest, REF_9106_Display_screen_on_Main_DRM_startup_animation_splash_screen_only)
{
    TestHelper testHelper;

    ThreadGuard j(std::thread([&] {
        auto listener = getListener();
        ASSERT_NE(listener, nullptr);
        listener->showStartupAnimationViaSurfaceflinger();
        usleep(100000);
        listener->finishRole();
        listener->endScreen();
    }));

    testHelper.create();

    expectStart();
    assertSplashEndCounter();
}

TEST_F(EarlyHMIDaemonTest, REF_9106_Display_screen_on_Main_DRM_Transparent_screen)
{
    TestHelper testHelper;

    auto cpuCom = ICpuCom::create();

    ThreadGuard j(std::thread([&cpuCom] {
        auto listener = getListener();
        ASSERT_NE(listener, nullptr);
        listener->displayTouchViaSurfaceflinger();
        usleep(100000);
        cpuCom->send();
        listener->finishRole();
        listener->endScreen();
    }));

    testHelper.create();

    expectStart();
    expectSendToCpuComDaemon();
}

TEST_F(EarlyHMIDaemonTest, REF_9106_Display_screen_on_Main_DRM_Shutdown_animation)
{
    TestHelper testHelper;

    ThreadGuard j(std::thread([&] {
        auto listener = getListener();
        ASSERT_NE(listener, nullptr);
        listener->showShutdownAnimationViaSurfaceflinger();
        usleep(100000);
        listener->cancelShutdownAnimation();
        usleep(100000);
        listener->finishRole();
        listener->endScreen();
    }));

    testHelper.create();

    expectStart();
    assertShutdownEndCounter();
}

TEST_F(EarlyHMIDaemonTest, REF_9135_Finishing_of_EarlyHMIDaemon)
{
    TestHelper testHelper;

    ThreadGuard j(std::thread([] {
        auto listener = getListener();
        ASSERT_NE(listener, nullptr);
        listener->finishRole();
        listener->endScreen();
    }));

    testHelper.create();

    expectStart();
}

}  // namespace impl
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
