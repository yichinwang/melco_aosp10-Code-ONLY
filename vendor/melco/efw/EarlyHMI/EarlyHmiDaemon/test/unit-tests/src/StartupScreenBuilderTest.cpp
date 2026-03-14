/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StartupScreenBuilder.h"
#include "app_consts.h"
#include <MockIArchiveReaderImg.h>
#include <cutils/properties.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

using ::com::mitsubishielectric::ahu::earlyhmi::impl::StartupScreenBuilder;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::SCREEN_ID_STARTUP_ANIMATION;
using namespace com::mitsubishielectric::ahu::earlyhmi::lib;

using ::testing::_;
using ::testing::Return;

class StartupScreenBuilderTest : public ::testing::Test {
protected:
    MockArchiveReaderImgHolder mArchiveReader;
};

TEST_F(StartupScreenBuilderTest, testGetID)
{
    std::shared_ptr<StartupScreenBuilder> builder = std::make_shared<StartupScreenBuilder>();
    ASSERT_EQ(SCREEN_ID_STARTUP_ANIMATION, builder->getId());
}

TEST_F(StartupScreenBuilderTest, build)
{
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return(nullptr));

    property_set("persist.sys.locale", "en-US");
    PlatformType_t platform = PlatformAndroid;

    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();

    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<StartupScreenBuilder>()->build(platform, queue, queueExt);
    ASSERT_TRUE(screen);
}

TEST_F(StartupScreenBuilderTest, testFinishAnimation)
{
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return(nullptr));

    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();

    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<StartupScreenBuilder>()->build(platform, queue, queueExt);
    ASSERT_TRUE(screen);
    screen->draw();
    std::string str(queue->getNextEvent()->toString());
    EXPECT_EQ("SHOW SPLASH", str);
    screen = nullptr;
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com