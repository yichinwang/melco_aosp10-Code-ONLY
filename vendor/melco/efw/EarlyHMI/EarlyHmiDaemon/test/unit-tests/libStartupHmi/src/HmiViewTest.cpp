/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HmiView.h"
#include "DrawDestination.h"
#include "EGLWindowManager.h"
#include "EarlyHMIDaemonLog.h"
#include "LogChecker.h"
#include "MockIFileSystemProvider.h"
#include "MockScreenBuilder.h"
#include "app_consts.h"
#include "dirent.h"
#include "gmock/gmock-matchers.h"
#include <BlackScreenBuilder.h>
#include <EarlyHMIDaemon.h>
#include <ExitEvent.h>
#include <TransitionalEvent.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

using namespace ::com::mitsubishielectric::ahu::earlyhmi::impl;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::HmiView_draw_1st_frame_info;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::HmiView_draw_activescreen_error;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::HmiView_notify_activescreen_error;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::HmiView_screenbuild_error;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::InputEventMonitor_startMonitoring_debug;
using com::mitsubishielectric::ahu::earlyhmi::impl::LogId::InputEventMonitor_stopMonitoring_debug;
using ::com::mitsubishielectric::ahu::earlyhmi::test::getLogChecker;

TEST(libStartupHMI, HmiViewDestructor)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    HmiView* view = new HmiView(platform, eventQueue, eventQueueExternal);
    delete view;
}

TEST(libStartupHMI, HmiViewInit)
{
    SimpleMockFSHolder fileSystem;
    //    inotify_mocks::setINotifyAddWatchReturn(1);
    char dummyDir[] = "";
    //    setOpenDirReturn(dummyDir);

    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(platform, eventQueue, eventQueueExternal);
    ASSERT_TRUE(view);
    std::shared_ptr<EGLWindowManager> eglWindowManager =
        PlatformIntegration::CreateEGLWindowManager(view->getPlatformType());
    EXPECT_TRUE(view->initialize(std::static_pointer_cast<DrawDestination>(eglWindowManager)));
}

TEST(libStartupHMI, HmiViewInitInputEventMonitorfailedToInit)
{
    SimpleMockFSHolder fileSystem;
    EXPECT_CALL(*fileSystem, inotify_add_watch(_, _, _)).WillRepeatedly(Return(-1));

    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(platform, eventQueue, eventQueueExternal);
    std::shared_ptr<EGLWindowManager> eglWindowManager =
        PlatformIntegration::CreateEGLWindowManager(view->getPlatformType());
    EXPECT_FALSE(view->initialize(std::static_pointer_cast<DrawDestination>(eglWindowManager)));
}

TEST(libStartupHMI, HmiViewNotifyTransitionalEvent)
{
    SimpleMockFSHolder fileSystem;
    //    inotify_mocks::setINotifyAddWatchReturn(1);
    char dummyDir[] = "";
    //    setOpenDirReturn(dummyDir);

    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(platform, eventQueue, eventQueueExternal);

    auto eglWindowManager = PlatformIntegration::CreateEGLWindowManager(view->getPlatformType());
    ASSERT_TRUE(view->initialize(std::static_pointer_cast<DrawDestination>(eglWindowManager)));

    uint32_t screenId = appconsts::SCREEN_ID_TRANSPARENT;
    std::shared_ptr<MockScreenEntity> mockScreen =
        std::make_shared<MockScreenEntity>(platform, screenId, componentList, eventQueue);
    auto builder = std::make_unique<MockScreenBuilder>();

    EXPECT_CALL(*builder, getId()).WillOnce(Return(screenId));
    EXPECT_CALL(*builder, build(Eq(platform), Eq(eventQueue), Eq(eventQueueExternal)))
        .WillOnce(Return(mockScreen));
    EXPECT_CALL(*mockScreen, activate()).Times(1);

    view->addScreenBuilder(std::move(builder));
    view->notifyEvent(Event::create<TransitionalEvent>(screenId));
}

TEST(libStartupHMI, HmiViewNotifyTransitionalEventOnActiveScreen)
{
    SimpleMockFSHolder fileSystem;
    //    inotify_mocks::setINotifyAddWatchReturn(1);
    char dummyDir[] = "";
    //    setOpenDirReturn(dummyDir);

    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(platform, eventQueue, eventQueueExternal);

    auto eglWindowManager = PlatformIntegration::CreateEGLWindowManager(view->getPlatformType());
    ASSERT_TRUE(view->initialize(std::static_pointer_cast<DrawDestination>(eglWindowManager)));

    uint32_t firstScreenId = appconsts::SCREEN_ID_TRANSPARENT;
    uint32_t secondScreenId = appconsts::SCREEN_ID_BLACK;

    std::shared_ptr<MockScreenEntity> mockFirstScreen =
        std::make_shared<MockScreenEntity>(platform, firstScreenId, componentList, eventQueue);

    std::shared_ptr<MockScreenEntity> mockSecondScreen =
        std::make_shared<MockScreenEntity>(platform, secondScreenId, componentList, eventQueue);

    auto builderFirstScreen = std::make_unique<MockScreenBuilder>();
    auto builderSecondScreen = std::make_unique<MockScreenBuilder>();

    EXPECT_CALL(*builderFirstScreen, getId()).WillOnce(Return(firstScreenId));
    // WillRepeatedly because notifyEvent(SCREEN_ID_TRANSPARENT) call twice
    EXPECT_CALL(*builderFirstScreen, build(Eq(platform), Eq(eventQueue), Eq(eventQueueExternal)))
        .WillRepeatedly(Return(mockFirstScreen));
    view->addScreenBuilder(std::move(builderFirstScreen));

    EXPECT_CALL(*builderSecondScreen, getId()).WillOnce(Return(secondScreenId));
    EXPECT_CALL(*builderSecondScreen, build(Eq(platform), Eq(eventQueue), Eq(eventQueueExternal)))
        .WillOnce(Return(mockSecondScreen));
    view->addScreenBuilder(std::move(builderSecondScreen));

    // Times(2) because notifyEvent(SCREEN_ID_TRANSPARENT) call twice
    EXPECT_CALL(*mockFirstScreen, activate()).Times(2);
    view->notifyEvent(Event::create<TransitionalEvent>(firstScreenId));

    EXPECT_CALL(*mockFirstScreen, deactivate()).Times(1);
    EXPECT_CALL(*mockSecondScreen, activate()).Times(1);
    view->notifyEvent(Event::create<TransitionalEvent>(secondScreenId));

    EXPECT_CALL(*mockSecondScreen, deactivate()).Times(1);
    view->notifyEvent(Event::create<TransitionalEvent>(firstScreenId));
}

TEST(libStartupHMI, HmiViewNotifyTransitionalEventTouchHandlingEnabled)
{
    SimpleMockFSHolder fileSystem;
    //    inotify_mocks::setINotifyAddWatchReturn(1);
    char dummyDir[] = "";
    //    setOpenDirReturn(dummyDir);

    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(platform, eventQueue, eventQueueExternal);

    auto eglWindowManager = PlatformIntegration::CreateEGLWindowManager(view->getPlatformType());
    ASSERT_TRUE(view->initialize(std::static_pointer_cast<DrawDestination>(eglWindowManager)));

    uint32_t firstScreenId = appconsts::SCREEN_ID_DISCLAIMER;
    uint32_t secondScreenId = appconsts::SCREEN_ID_DISCLAIMER_WITH_ACCEPT;

    std::shared_ptr<MockScreenEntity> mockFirstScreen =
        std::make_shared<MockScreenEntity>(platform, firstScreenId, componentList, eventQueue);

    std::shared_ptr<MockScreenEntity> mockSecondScreen =
        std::make_shared<MockScreenEntity>(platform, secondScreenId, componentList, eventQueue);

    mockFirstScreen->setTouchHandlingEnabled(true);
    mockSecondScreen->setTouchHandlingEnabled(true);

    auto builderFirstScreen = std::make_unique<MockScreenBuilder>();
    auto builderSecondScreen = std::make_unique<MockScreenBuilder>();

    EXPECT_CALL(*builderFirstScreen, getId()).WillOnce(Return(firstScreenId));
    // WillRepeatedly because notifyEvent(SCREEN_ID_TRANSPARENT) call twice
    EXPECT_CALL(*builderFirstScreen, build(Eq(platform), Eq(eventQueue), Eq(eventQueueExternal)))
        .WillRepeatedly(Return(mockFirstScreen));
    view->addScreenBuilder(std::move(builderFirstScreen));

    EXPECT_CALL(*builderSecondScreen, getId()).WillOnce(Return(secondScreenId));
    EXPECT_CALL(*builderSecondScreen, build(Eq(platform), Eq(eventQueue), Eq(eventQueueExternal)))
        .WillOnce(Return(mockSecondScreen));
    view->addScreenBuilder(std::move(builderSecondScreen));

    getLogChecker().clear();
    // Times(2) because notifyEvent(SCREEN_ID_TRANSPARENT) call twice
    EXPECT_CALL(*mockFirstScreen, activate()).Times(2);
    view->notifyEvent(Event::create<TransitionalEvent>(firstScreenId));

    EXPECT_CALL(*mockFirstScreen, deactivate()).Times(1);
    EXPECT_CALL(*mockSecondScreen, activate()).Times(1);
    view->notifyEvent(Event::create<TransitionalEvent>(secondScreenId));

    EXPECT_CALL(*mockSecondScreen, deactivate()).Times(1);
    view->notifyEvent(Event::create<TransitionalEvent>(firstScreenId));

    ASSERT_TRUE(getLogChecker().check(InputEventMonitor_startMonitoring_debug));
    ASSERT_TRUE(getLogChecker().check(InputEventMonitor_stopMonitoring_debug));
}

TEST(libStartupHMI, HmiViewNotifyTransitionalEventUnknownId)
{
    SimpleMockFSHolder fileSystem;
    //    inotify_mocks::setINotifyAddWatchReturn(1);
    char dummyDir[] = "";
    //    setOpenDirReturn(dummyDir);

    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(platform, eventQueue, eventQueueExternal);
    auto eglWindowManager = PlatformIntegration::CreateEGLWindowManager(view->getPlatformType());
    ASSERT_TRUE(view->initialize(std::static_pointer_cast<DrawDestination>(eglWindowManager)));

    getLogChecker().clear();
    view->notifyEvent(Event::create<TransitionalEvent>(appconsts::SCREEN_ID_TRANSPARENT));

    ASSERT_TRUE(getLogChecker().check(HmiView_screenbuild_error));
}

TEST(libStartupHMI, HmiViewNotifyNotTransitionalEventWithActiveScreen)
{
    SimpleMockFSHolder fileSystem;
    //    inotify_mocks::setINotifyAddWatchReturn(1);
    char dummyDir[] = "";
    //    setOpenDirReturn(dummyDir);

    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(platform, eventQueue, eventQueueExternal);
    auto eglWindowManager = PlatformIntegration::CreateEGLWindowManager(view->getPlatformType());
    ASSERT_TRUE(view->initialize(std::static_pointer_cast<DrawDestination>(eglWindowManager)));

    uint32_t screenId = appconsts::SCREEN_ID_TRANSPARENT;
    std::shared_ptr<MockScreenEntity> mockScreen =
        std::make_shared<MockScreenEntity>(platform, screenId, componentList, eventQueue);

    auto builder = std::make_unique<MockScreenBuilder>();

    EXPECT_CALL(*builder, getId()).WillOnce(Return(screenId));
    EXPECT_CALL(*builder, build(Eq(platform), Eq(eventQueue), Eq(eventQueueExternal)))
        .WillOnce(Return(mockScreen));
    view->addScreenBuilder(std::move(builder));

    EXPECT_CALL(*mockScreen, activate()).Times(1);
    view->notifyEvent(Event::create<TransitionalEvent>(screenId));

    std::shared_ptr<Event> event = Event::create<ExitEvent>();
    EXPECT_CALL(*mockScreen, notifyEvent(event)).Times(1);
    view->notifyEvent(event);
}

TEST(libStartupHMI, HmiViewNotifyNotTransitionalEventAndNoActiveScreen)
{
    SimpleMockFSHolder fileSystem;
    //    inotify_mocks::setINotifyAddWatchReturn(1);
    char dummyDir[] = "";
    //    setOpenDirReturn(dummyDir);

    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(platform, eventQueue, eventQueueExternal);
    auto eglWindowManager = PlatformIntegration::CreateEGLWindowManager(view->getPlatformType());
    ASSERT_TRUE(view->initialize(std::static_pointer_cast<DrawDestination>(eglWindowManager)));

    getLogChecker().clear();
    view->notifyEvent(Event::create<ExitEvent>());

    ASSERT_TRUE(getLogChecker().check(HmiView_notify_activescreen_error));
}

TEST(libStartupHMI, HmiViewGetEventQueue)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(platform, eventQueue, eventQueueExternal);

    EXPECT_EQ(view->getEventQueue(), eventQueue);
}

TEST(libStartupHMI, HmiViewDrawWithoutScreen)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(platform, eventQueue, eventQueueExternal);

    getLogChecker().clear();
    view->draw();
    ASSERT_TRUE(getLogChecker().check(HmiView_draw_activescreen_error));
}

TEST(libStartupHMI, HmiViewDraw)
{
    SimpleMockFSHolder fileSystem;
    //    inotify_mocks::setINotifyAddWatchReturn(1);
    char dummyDir[] = "";
    //    setOpenDirReturn(dummyDir);

    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(platform, eventQueue, eventQueueExternal);
    auto eglWindowManager = PlatformIntegration::CreateEGLWindowManager(view->getPlatformType());
    eglWindowManager->initialize();
    ASSERT_TRUE(view->initialize(std::static_pointer_cast<DrawDestination>(eglWindowManager)));

    uint32_t screenId = appconsts::SCREEN_ID_TRANSPARENT;
    std::shared_ptr<MockScreenEntity> mockScreen =
        std::make_shared<MockScreenEntity>(platform, screenId, componentList, eventQueue);

    auto builder = std::make_unique<MockScreenBuilder>();

    EXPECT_CALL(*builder, getId()).WillOnce(Return(screenId));
    EXPECT_CALL(*builder, build(Eq(platform), Eq(eventQueue), Eq(eventQueueExternal)))
        .WillOnce(Return(mockScreen));
    view->addScreenBuilder(std::move(builder));

    EXPECT_CALL(*mockScreen, activate()).Times(1);
    view->notifyEvent(Event::create<TransitionalEvent>(screenId));

    getLogChecker().clear();
    EXPECT_CALL(*mockScreen, draw()).Times(1);
    view->draw();

    ASSERT_TRUE(getLogChecker().check(HmiView_draw_1st_frame_info));
}

TEST(libStartupHMI, HmiViewDrawWithHandler)
{
    SimpleMockFSHolder fileSystem;
    //    inotify_mocks::setINotifyAddWatchReturn(1);
    char dummyDir[] = "";
    //    setOpenDirReturn(dummyDir);

    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(platform, eventQueue, eventQueueExternal);
    auto eglWindowManager = PlatformIntegration::CreateEGLWindowManager(view->getPlatformType());
    eglWindowManager->initialize();
    ASSERT_TRUE(view->initialize(std::static_pointer_cast<DrawDestination>(eglWindowManager)));

    uint32_t screenId = appconsts::SCREEN_ID_STARTUP_ANIMATION;

    std::shared_ptr<MockScreenEntity> mockScreen =
        std::make_shared<MockScreenEntity>(platform, screenId, componentList, eventQueue);
    auto eventHandler = std::make_shared<MockEventHandler>();
    view->registerFirstFrameRenderedEventListener(&MockEventHandler::eventListener, eventHandler);

    auto builder = std::make_unique<MockScreenBuilder>();
    EXPECT_CALL(*builder, getId()).WillOnce(Return(screenId));
    EXPECT_CALL(*builder, build(Eq(platform), Eq(eventQueue), Eq(eventQueueExternal)))
        .WillOnce(Return(mockScreen));
    view->addScreenBuilder(std::move(builder));
    EXPECT_CALL(*mockScreen, activate()).Times(1);
    view->notifyEvent(Event::create<TransitionalEvent>(screenId));
    EXPECT_CALL(*mockScreen, draw()).Times(2);
    view->draw();
    ASSERT_EQ(1, eventHandler->getEventCount());
    view->draw();
    ASSERT_EQ(1, eventHandler->getEventCount());
}

TEST(libStartupHMI, HmiViewWaitForDraw)
{
    SimpleMockFSHolder fileSystem;
    //    inotify_mocks::setINotifyAddWatchReturn(1);
    char dummyDir[] = "";
    //    setOpenDirReturn(dummyDir);

    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(platform, eventQueue, eventQueueExternal);
    auto eglWindowManager = PlatformIntegration::CreateEGLWindowManager(view->getPlatformType());
    eglWindowManager->initialize();
    ASSERT_TRUE(view->initialize(std::static_pointer_cast<DrawDestination>(eglWindowManager)));

    uint32_t screenId = appconsts::SCREEN_ID_SHUTDOWN_ANIMATION;

    std::shared_ptr<MockScreenEntity> mockScreen =
        std::make_shared<MockScreenEntity>(platform, screenId, componentList, eventQueue);

    auto builder = std::make_unique<MockScreenBuilder>();

    EXPECT_CALL(*builder, getId()).WillOnce(Return(screenId));
    EXPECT_CALL(*builder, build(Eq(platform), Eq(eventQueue), Eq(eventQueueExternal)))
        .WillOnce(Return(mockScreen));
    view->addScreenBuilder(std::move(builder));

    EXPECT_CALL(*mockScreen, activate()).Times(1);
    view->notifyEvent(Event::create<TransitionalEvent>(screenId));

    EXPECT_CALL(*mockScreen, waitForDraw()).Times(1);
    view->waitForDraw();
    // TODO : add check
}

TEST(libStartupHMI, HmiViewWaitForDrawSuspend)
{
    SimpleMockFSHolder fileSystem;
    //   inotify_mocks::setINotifyAddWatchReturn(1);
    char dummyDir[] = "";
    //    setOpenDirReturn(dummyDir);

    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<ComponentList> componentList = std::make_shared<ComponentList>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(platform, eventQueue, eventQueueExternal);
    auto eglWindowManager = PlatformIntegration::CreateEGLWindowManager(view->getPlatformType());
    eglWindowManager->initialize();
    ASSERT_TRUE(view->initialize(std::static_pointer_cast<DrawDestination>(eglWindowManager)));

    uint32_t screenId = appconsts::SCREEN_ID_SHUTDOWN_ANIMATION;

    std::shared_ptr<MockScreenEntity> mockScreen =
        std::make_shared<MockScreenEntity>(platform, screenId, componentList, eventQueue);

    auto builder = std::make_unique<MockScreenBuilder>();

    EXPECT_CALL(*builder, getId()).WillOnce(Return(screenId));
    EXPECT_CALL(*builder, build(Eq(platform), Eq(eventQueue), Eq(eventQueueExternal)))
        .WillOnce(Return(mockScreen));
    view->addScreenBuilder(std::move(builder));

    EXPECT_CALL(*mockScreen, activate()).Times(1);
    view->notifyEvent(Event::create<TransitionalEvent>(screenId));

    mockScreen->setSuspendedState(true);
    eventQueue->postEvent(Event::create<Event>());
    EXPECT_CALL(*mockScreen, waitForDraw()).Times(0);
    view->waitForDraw();
}

TEST(libStartupHMI, HmiViewWaitForDrawWithoutScreen)
{
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> eventQueue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> eventQueueExternal = std::make_shared<EventQueue>();
    std::shared_ptr<HmiView> view =
        std::make_shared<HmiView>(platform, eventQueue, eventQueueExternal);

    eventQueue->postEvent(Event::create<Event>());
    view->waitForDraw();
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
