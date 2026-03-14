/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Application.h"
#include "DrawDestination.h"
#include "EGLWindowManager.h"
#include "EarlyHMIDaemonLog.h"
#include "HmiView.h"
#include "LogChecker.h"
#include "ShutdownScreenBuilder.h"
#include "dirent.h"
#include "gui/IBinder.h"

#include "MockIFileSystemProvider.h"
#include "app_consts.h"
#include <EventHandler.h>
#include <ExitEvent.h>
#include <TransitionalEvent.h>
#include <binder/IServiceManager.h>
#include <gtest/gtest.h>

extern bool mockEglDisplayNoDisplay;
extern bool mockEglCreateContextNoContext;
extern bool mockEglCreateWindowNoSurface;
extern bool mockEglInitialize;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

using ::android::IBinder;
using ::android::IServiceManager;
using ::android::sp;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::ShutdownScreenBuilder;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::SCREEN_ID_SHUTDOWN_ANIMATION;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::Application_join_debug;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::Application_join_end;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::Application_notifying_event;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::Application_run;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::Application_switchcurrent_error;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::Application_view_error;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::Application_viewinit_error;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::Application_windowmanager_error;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::EGLWindowManager_init_eglinit_error;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::EGLWindowManager_init_getdisplay_error;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::EGLWindowManager_switch_context;
using ::com::mitsubishielectric::ahu::earlyhmi::test::getLogChecker;

TEST(libStartupHMI, ApplicationInitializeWithNullptrView)
{
    std::shared_ptr<EventQueue> eventQueueEdrm = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::unique_ptr<Application> application = nullptr;

    getLogChecker().clear();
    application = std::make_unique<Application>(nullptr);
    EXPECT_FALSE(application->initialize());
    EXPECT_TRUE(getLogChecker().check(Application_view_error));
}

TEST(libStartupHMI, ApplicationStart)
{
    SimpleMockFSHolder fileSystem;

    mockEglDisplayNoDisplay = false;
    mockEglCreateContextNoContext = false;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = true;
    IServiceManager::defaultManager = new IServiceManager();
    IServiceManager::m_DummyBinder = sp<IBinder>(new IBinder());

    std::shared_ptr<EventQueue> eventQueueAndroid = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(PlatformAndroid, eventQueueAndroid, eventQueueExternal);

    std::unique_ptr<Application> application = std::make_unique<Application>(view);

    EXPECT_TRUE(application->initialize());
    getLogChecker().clear();
    application->start();
    eventQueueAndroid->postEvent(Event::create<TransitionalEvent>(0));
    eventQueueAndroid->postEvent(Event::create<ExitEvent>());
    application->join();
    EXPECT_FALSE(getLogChecker().check(Application_switchcurrent_error));
    EXPECT_TRUE(getLogChecker().check(Application_join_debug));
    EXPECT_TRUE(getLogChecker().check(Application_join_end));
}

TEST(libStartupHMI, ApplicationJoin)
{
    SimpleMockFSHolder fileSystem;

    std::shared_ptr<EventQueue> eventQueueEdrm = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(PlatformAndroid, eventQueueEdrm, eventQueueExternal);

    std::unique_ptr<Application> application = std::make_unique<Application>(view);
    getLogChecker().clear();
    EXPECT_TRUE(application->initialize());
    application->join();
    EXPECT_TRUE(getLogChecker().check(Application_join_debug));
    EXPECT_TRUE(getLogChecker().check(Application_join_end));
}

TEST(libStartupHMI, runSwitshCurrentFalse)
{
    SimpleMockFSHolder fileSystem;
    mockEglDisplayNoDisplay = false;
    mockEglCreateContextNoContext = false;
    mockEglCreateWindowNoSurface = false;
    IServiceManager::defaultManager = new IServiceManager();
    IServiceManager::m_DummyBinder = sp<IBinder>(new IBinder());
    std::shared_ptr<EventQueue> eventQueueEdrm = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(PlatformAndroid, eventQueueEdrm, eventQueueExternal);

    getLogChecker().clear();
    std::unique_ptr<Application> application = std::make_unique<Application>(view);
    EXPECT_TRUE(application->initialize());
    mockEglCreateContextNoContext = true;
    application->start();
    eventQueueEdrm->postEvent(Event::create<ExitEvent>());
    application->join();
    EXPECT_TRUE(getLogChecker().check(Application_switchcurrent_error));
    mockEglCreateContextNoContext = false;
}

TEST(libStartupHMI, applicationInitializeWithNotInitedView)
{
    MockFileSystemHolder fileSystem;
    EXPECT_CALL(*fileSystem, inotify_init).WillRepeatedly(Return(-1));
    EXPECT_CALL(*fileSystem, inotify_add_watch(_, _, _)).WillRepeatedly(Return(-1));
    mockEglDisplayNoDisplay = false;
    mockEglCreateContextNoContext = false;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = true;

    IServiceManager::defaultManager = new IServiceManager();
    IServiceManager::m_DummyBinder = sp<IBinder>(new IBinder());
    std::shared_ptr<EventQueue> eventQueueEdrm = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(PlatformAndroid, eventQueueEdrm, eventQueueExternal);
    std::unique_ptr<Application> application = std::make_unique<Application>(view);
    getLogChecker().clear();
    EXPECT_FALSE(application->initialize());
    EXPECT_TRUE(getLogChecker().check(Application_viewinit_error));
}

TEST(libStartupHMI, runWithNullEvent)
{
    SimpleMockFSHolder fileSystem;

    mockEglDisplayNoDisplay = false;
    mockEglCreateContextNoContext = false;
    mockEglCreateWindowNoSurface = false;
    mockEglInitialize = true;
    IServiceManager::defaultManager = new IServiceManager();
    IServiceManager::m_DummyBinder = sp<IBinder>(new IBinder());

    std::shared_ptr<EventQueue> eventQueueEdrm = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(PlatformAndroid, eventQueueEdrm, eventQueueExternal);
    view->addScreenBuilder(std::make_unique<ShutdownScreenBuilder>());

    std::unique_ptr<Application> application = std::make_unique<Application>(view);
    ASSERT_TRUE(application->initialize());
    application->start();
    getLogChecker().clear();
    eventQueueEdrm->postEvent(Event::create<TransitionalEvent>(SCREEN_ID_SHUTDOWN_ANIMATION));
    usleep(1000);
    ASSERT_TRUE(getLogChecker().check(Application_notifying_event));
    eventQueueEdrm->postEvent(Event::create<ExitEvent>());
    application->join();
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
