/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <FactoryAnimationLoader.h>
#include <MockIFrameTaskSource.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace test {

using ::testing::Return;

class FactoryAnimationLoaderTest : public ::testing::Test {
protected:
    std::shared_ptr<MockIFrameTaskSource> mAnimationLoader =
        std::make_shared<MockIFrameTaskSource>();
    lib::IFrameTaskSource& mIFrameTaskSource = {*mAnimationLoader};

    lib::FactoryAnimationLoader mFactoryAnimationLoader;
};

TEST_F(FactoryAnimationLoaderTest, generateFrameUnpacker)
{
    ssize_t frameSize = 10;
    int idx = 0;
    EXPECT_CALL(*mAnimationLoader, getTask()).WillOnce(Return(nullptr));

    mFactoryAnimationLoader.generateFrameUnpacker(frameSize, mIFrameTaskSource, idx);
}

TEST_F(FactoryAnimationLoaderTest, generateFrameTasks)
{
    uint32_t count = 0;
    auto tasks = mFactoryAnimationLoader.generateFrameTasks(count);
    EXPECT_NE(tasks, nullptr);
}

}  // namespace test
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
