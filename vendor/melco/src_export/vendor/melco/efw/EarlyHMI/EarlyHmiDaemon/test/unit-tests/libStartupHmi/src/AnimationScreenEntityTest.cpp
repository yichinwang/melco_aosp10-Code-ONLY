/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AnimationScreenEntity.h"
#include "EGLWindowManagerAndroid.h"
#include "app_consts.h"
#include "binder/IServiceManager.h"

#include <MockDrawDestination.h>
#include <MockIArchiveReaderImg.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

using ::android::IBinder;
using ::android::IServiceManager;
using ::com::mitsubishielectric::ahu::earlyhmi::impl::appconsts::SCREEN_ID_STARTUP_ANIMATION;
using ::com::mitsubishielectric::ahu::earlyhmi::lib::PlatformType_t;

using namespace com::mitsubishielectric::ahu::earlyhmi::lib;

using ::testing::_;
using ::testing::Return;

class AnimationScreenEntityTest : public ::testing::Test {
protected:
    MockArchiveReaderImgHolder mArchiveReader;
    std::shared_ptr<MockDrawDestination> mDrawDestination = std::make_shared<MockDrawDestination>();
};

TEST_F(AnimationScreenEntityTest, AnimationScreenEntityDestructor)
{
    EXPECT_CALL(*mArchiveReader, readFile("")).WillOnce(Return(nullptr));

    std::unique_ptr<ScreenEntity> screen =
        std::make_unique<AnimationScreenEntity>(PlatformAndroid, 0, "");
    ASSERT_EQ(screen->getId(), 0U);

    EXPECT_CALL(*mArchiveReader, readFile("")).WillOnce(Return(nullptr));
    std::unique_ptr<ScreenEntity> screenPtr =
        std::make_unique<AnimationScreenEntity>(PlatformAndroid, 0, "");

    ASSERT_TRUE(screenPtr);
    screenPtr.reset(nullptr);
}

TEST_F(AnimationScreenEntityTest, testInitAnimationScreenEntity)
{
    EXPECT_CALL(*mArchiveReader, readFile(_)).WillOnce(Return(nullptr));
    PlatformType_t platform = PlatformAndroid;
    std::shared_ptr<ScreenEntity> screen = std::make_shared<AnimationScreenEntity>(
        platform, SCREEN_ID_STARTUP_ANIMATION, "st01000.img");
    ASSERT_EQ(screen->getId(), SCREEN_ID_STARTUP_ANIMATION);
    ASSERT_TRUE(screen);
}

TEST_F(AnimationScreenEntityTest, testActivateAnimationScreenEntity)
{
    std::string path("");
    EXPECT_CALL(*mArchiveReader, readFile(path)).WillOnce(Return(nullptr));

    PlatformType_t platform = PlatformAndroid;

    AnimationScreenEntity screen(platform, SCREEN_ID_STARTUP_ANIMATION, path);
    screen.initialize(std::make_shared<ImageLoader>(), mDrawDestination);
    screen.activate();
    // TODO: add method validation using listener
}
}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
