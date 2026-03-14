/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TransparentScreenBuilder.h"
#include "CpuCom.h"
#include "Event.h"
#include "MockIFileSystemProvider.h"
#include "app_consts.h"
#include "com/mitsubishielectric/ahu/normalrvc/INormalRVCService.h"
#include <TouchEvent.h>
#include <binder/IServiceManager.h>
#include <cutils/properties.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace impl {

using ::android::IServiceManager;
using ::com::mitsubishielectric::ahu::cpucom::ICpuCom;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::Event;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::EventQueue;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::PlatformAndroid;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::PlatformType_t;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::ScreenEntity;
using ::com::mitsubishielectric::ahu::normalrvc::INormalRVCService;
using ::com::mitsubishielectric::ahu::normalrvc::ITouchEventManager;

TEST(Early_HMI_Daemon_Transparent_screen, getID)
{
    std::shared_ptr<TransparentScreenBuilder> builder =
        std::make_shared<TransparentScreenBuilder>();
    EXPECT_EQ(appconsts::SCREEN_ID_TRANSPARENT, builder->getId());
}

TEST(Early_HMI_Daemon_Transparent_screen, build)
{
    property_set("persist.sys.locale", "en-US");
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<TransparentScreenBuilder>()->build(platform, queue, queueExt);
    EXPECT_TRUE(screen);
}

TEST(Early_HMI_Daemon_Transparent_screen, onClickDefaultServiceManagerNullptr)
{
    INormalRVCService::resetCounter();
    ICpuCom::resetCounter();
    IServiceManager::defaultManager = nullptr;

    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<TransparentScreenBuilder>()->build(platform, queue, queueExt);

    std::shared_ptr<TouchEvent> touchEvent =
        Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_PRESS, 0, 0, 0);
    screen->notifyEvent(touchEvent);

    // If serviceManager is null then service is not registered and
    // TouchEvenManager wouldn't be requested
    EXPECT_EQ(ICpuCom::getSendTouchEventCounter(), 0);
}

TEST(Early_HMI_Daemon_Transparent_screen, onClickWithNotregisteredService)
{
    lib::MockFileSystemHolder fileSystem;
    INormalRVCService::resetCounter();
    ICpuCom::resetCounter();
    IServiceManager::resetMockData();
    IServiceManager::defaultManager = new IServiceManager();

    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<TransparentScreenBuilder>()->build(platform, queue, queueExt);

    std::shared_ptr<TouchEvent> touchEvent =
        Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_PRESS, 0, 0, 0);
    screen->notifyEvent(touchEvent);

    // If service is not registered then screen wouldn't request touchEventManager
    EXPECT_EQ(ICpuCom::getSendTouchEventCounter(), 0);
}

TEST(Early_HMI_Daemon_Transparent_screen, onClick)
{
    // Set up mocks
    INormalRVCService::resetCounter();
    ICpuCom::resetCounter();
    IServiceManager::m_DummyBinder = new ::android::IBinder();
    IServiceManager::defaultManager = new IServiceManager();

    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<TransparentScreenBuilder>()->build(platform, queue, queueExt);

    std::shared_ptr<TouchEvent> touchEvent =
        Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_PRESS, 0, 0, 0);
    screen->notifyEvent(touchEvent);
    EXPECT_EQ(ICpuCom::getSendTouchEventCounter(), 1);

    touchEvent = Event::create<TouchEvent>(TouchEvent::ACTION_BUTTON_RELEASE, 0, 0, 0);
    screen->notifyEvent(touchEvent);

    // TouchEventManager is gotten and there is no sense to request it second time
    EXPECT_EQ(ICpuCom::getSendTouchEventCounter(), 2);
    EXPECT_EQ(INormalRVCService::getTouchEventManagerCounter(), 1);
}

}  // namespace impl
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
