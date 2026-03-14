/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShutdownScreenBuilder.h"
#include "app_consts.h"
#include "platform/PlatformIntegration.h"
#include <Event.h>
#include <ExternalEvent.h>
#include <MockIArchiveReaderImg.h>
#include <cutils/properties.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

using ::com::mitsubishielectric::ahu::earlyhmi::impl::ShutdownScreenBuilder;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::EVENT_ID_CANCEL_SHUTDOWN_ANIMATION;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::SCREEN_ID_SHUTDOWN_ANIMATION;
using namespace com::mitsubishielectric::ahu::earlyhmi::lib;

using ::testing::_;
using ::testing::Return;

class ShutdownScreenBuilderTest : public ::testing::Test {
protected:
    MockArchiveReaderImgHolder mArchiveReader;
};

TEST_F(ShutdownScreenBuilderTest, testGetID)
{
    std::shared_ptr<ShutdownScreenBuilder> builder = std::make_shared<ShutdownScreenBuilder>();
    ASSERT_EQ(SCREEN_ID_SHUTDOWN_ANIMATION, builder->getId());
}

TEST_F(ShutdownScreenBuilderTest, build)
{
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return(nullptr));

    property_set("persist.sys.locale", "en-US");
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<ShutdownScreenBuilder>()->build(platform, queue, queueExt);
    ASSERT_TRUE(screen);
}

TEST_F(ShutdownScreenBuilderTest, testCancleAnimation)
{
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return(nullptr));
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();

    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<ShutdownScreenBuilder>()->build(platform, queue, queueExt);
    ASSERT_TRUE(screen);

    std::shared_ptr<Event> event = Event::create<ExternalEvent>(EVENT_ID_CANCEL_SHUTDOWN_ANIMATION);
    screen->notifyEvent(event);
    ASSERT_TRUE(screen->getSuspendedState());
}

TEST_F(ShutdownScreenBuilderTest, testFinishAnimation)
{
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return(nullptr));
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();

    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<ShutdownScreenBuilder>()->build(platform, queue, queueExt);
    ASSERT_TRUE(screen);
    screen->draw();
    std::string str(queueExt->getNextEvent()->toString());
    EXPECT_EQ("SHUTDOWN_SCREEN_DISPLAY_END", str);
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com