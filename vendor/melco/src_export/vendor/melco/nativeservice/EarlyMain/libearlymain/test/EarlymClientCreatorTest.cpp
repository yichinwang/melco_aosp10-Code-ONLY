/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <EarlymClientCreator.h>

#include <BootdClient.h>
#include <EarlyCameraClient.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace lib {

TEST(EarlymClientCreatorTest, createBootdClient)
{
    std::weak_ptr<IBootdListener> bootdListener;

    auto result = EarlymClientCreator::createBootdClient(bootdListener);
    EXPECT_NE(result, nullptr);
}

TEST(EarlymClientCreatorTest, createEarlyCameraClient)
{
    std::weak_ptr<IEarlyCameraListener> earlyCameraListener;

    auto result = EarlymClientCreator::createEarlyCameraClient(earlyCameraListener);
    EXPECT_NE(result, nullptr);
}

}  // namespace lib
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
