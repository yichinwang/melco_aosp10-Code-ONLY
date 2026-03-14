/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NodeSubscriber.h"

#include "INodeValueChangeListenerMock.h"
#include "ISysfsNodeMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::NiceMock;
using ::testing::Return;
using ::testing::Test;

class NodeSubscriberTest : public Test {
protected:
    NodeSubscriberTest()
        : mSysfsNodeMock{std::make_shared<NiceMock<ISysfsNodeMock>>()}
        , mNodeValueChangeListenerMock{new NiceMock<INodeValueChangeListenerMock>}
        , mNodeSubscriber{mSysfsNodeMock, mNodeValueChangeListenerMock}
    {
    }

    ~NodeSubscriberTest();

    std::shared_ptr<NiceMock<ISysfsNodeMock>> mSysfsNodeMock;

    NiceMock<INodeValueChangeListenerMock>* mNodeValueChangeListenerMock;

    NodeSubscriber mNodeSubscriber;
};

NodeSubscriberTest::~NodeSubscriberTest() { delete mNodeValueChangeListenerMock; }

TEST_F(NodeSubscriberTest, trigger_all_destructors)
{
    auto nodeSubscriber{
        std::make_unique<NodeSubscriber>(mSysfsNodeMock, mNodeValueChangeListenerMock)};
}

TEST_F(NodeSubscriberTest, must_call_read_method_from_checkNodeValue)
{
    EXPECT_CALL(*mSysfsNodeMock, read());

    mNodeSubscriber.checkNodeValue();
}

TEST_F(NodeSubscriberTest, must_call_onValueChanged_if_value_was_changed)
{
    const auto newValue{"newValue"};
    ON_CALL(*mSysfsNodeMock, read()).WillByDefault(Return(newValue));

    EXPECT_CALL(*mNodeValueChangeListenerMock, onValueChanged(newValue));

    mNodeSubscriber.checkNodeValue();
}

TEST_F(NodeSubscriberTest, must_not_notify_listener_if_value_was_not_changed)
{
    const auto newValue{"newValue"};
    ON_CALL(*mSysfsNodeMock, read()).WillByDefault(Return(newValue));

    EXPECT_CALL(*mSysfsNodeMock, read()).Times(2);
    EXPECT_CALL(*mNodeValueChangeListenerMock, onValueChanged(newValue)).Times(1);

    mNodeSubscriber.checkNodeValue();
    mNodeSubscriber.checkNodeValue();
}

TEST_F(NodeSubscriberTest, must_return_correct_listener)
{
    EXPECT_EQ(mNodeValueChangeListenerMock, mNodeSubscriber.getListener());
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
