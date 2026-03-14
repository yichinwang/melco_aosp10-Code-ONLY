/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SplashScreenBuilder.h"
#include "app_consts.h"
#include <EGLWindowManagerAndroid.h>
#include <MockIArchiveReaderImg.h>
#include <cutils/properties.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

using ::com::mitsubishielectric::ahu::earlyhmi::impl::SplashScreenBuilder;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::SCREEN_ID_SPLASH;
using namespace lib;

using ::testing::_;
using ::testing::Return;

class SplashScreenBuilderTest : public ::testing::Test {
protected:
    MockArchiveReaderImgHolder mArchiveReader;
};

TEST_F(SplashScreenBuilderTest, testGetID)
{
    std::shared_ptr<SplashScreenBuilder> builder = std::make_shared<SplashScreenBuilder>();
    ASSERT_EQ(SCREEN_ID_SPLASH, builder->getId());
}

TEST_F(SplashScreenBuilderTest, build)
{
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return(nullptr));

    property_set("persist.sys.locale", "en-US");
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<SplashScreenBuilder>()->build(platform, queue, queueExt);
    ASSERT_TRUE(screen);
}

TEST_F(SplashScreenBuilderTest, activate)
{
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return(nullptr));

    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<SplashScreenBuilder>()->build(platform, queue, queueExt);
    screen->initialize(std::make_shared<ImageLoader>(),
                       std::make_shared<EGLWindowManagerAndroid>());
    screen->activate();
}

TEST_F(SplashScreenBuilderTest, testTimeout)
{
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return(nullptr));

    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<EventQueue> queue = std::make_shared<EventQueue>();
    std::shared_ptr<EventQueue> queueExt = std::make_shared<EventQueue>();
    std::shared_ptr<ScreenEntity> screen =
        std::make_shared<SplashScreenBuilder>()->build(platform, queue, queueExt);
    screen->initialize(std::make_shared<ImageLoader>(),
                       std::make_shared<EGLWindowManagerAndroid>());
    screen->activate();
    screen->draw();
    queueExt->waitForNextEvent();
    std::string str(queueExt->getNextEvent()->toString());
    EXPECT_EQ("SPLASH_SCREEN_DISPLAY_END", str);
}
}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
