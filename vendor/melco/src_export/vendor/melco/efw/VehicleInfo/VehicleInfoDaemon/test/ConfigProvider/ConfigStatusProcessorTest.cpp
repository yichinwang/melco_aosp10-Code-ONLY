/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigStatusProcessor.h"

#include "MockConfigStatusListener.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::NiceMock;
using ::testing::Test;

class ConfigStatusProcessorTest : public Test {
protected:
    NiceMock<MockConfigStatusListener> mMockConfigStatusListener;
    ConfigStatusProcessor mConfigStatusProcessor;
};

TEST_F(ConfigStatusProcessorTest, trigger_destructors_for_all_memory_types)
{
    auto configStatusProcessor{std::make_unique<ConfigStatusProcessor>()};
}

TEST_F(ConfigStatusProcessorTest, must_notify_listener_on_configUpdated)
{
    mConfigStatusProcessor.registerConfigStatusListener(mMockConfigStatusListener);

    EXPECT_CALL(mMockConfigStatusListener, onConfigUpdated());

    mConfigStatusProcessor.onConfigUpdated();
}

TEST_F(ConfigStatusProcessorTest, must_not_notify_listener_if_it_was_not_registered)
{
    EXPECT_CALL(mMockConfigStatusListener, onConfigUpdated()).Times(0);

    mConfigStatusProcessor.onConfigUpdated();
}

TEST_F(ConfigStatusProcessorTest, must_not_register_second_listener)
{
    NiceMock<MockConfigStatusListener> secondListener;

    mConfigStatusProcessor.registerConfigStatusListener(mMockConfigStatusListener);
    mConfigStatusProcessor.registerConfigStatusListener(secondListener);

    EXPECT_CALL(secondListener, onConfigUpdated()).Times(0);

    mConfigStatusProcessor.onConfigUpdated();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
