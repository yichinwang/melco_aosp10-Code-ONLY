/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "INodeValueChangeListenerMock.h"
#include "MockSysfsNode.h"

#include "NodeSubscriber.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Pointee;
using ::testing::Return;

class NodeSubscriberTest : public ::testing::Test {
protected:
    NodeSubscriberTest()
        : mSysfsNodeMock{std::make_shared<NiceMock<MockSysfsNode>>()}
        , mNodeSubscriber{mSysfsNodeMock, mNodeValueChangeListenerMock}
    {
    }
    ~NodeSubscriberTest() override;

    std::shared_ptr<NiceMock<MockSysfsNode>> mSysfsNodeMock;
    NiceMock<INodeValueChangeListenerMock>* mNodeValueChangeListenerMock =
        new NiceMock<INodeValueChangeListenerMock>;

    NodeSubscriber mNodeSubscriber;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
NodeSubscriberTest::~NodeSubscriberTest() { delete mNodeValueChangeListenerMock; }

/**
 * This test verifies that ValueChangeListener would be notifing only that time, when value was
 * changed.
 */
TEST_F(NodeSubscriberTest, should_notify_listener_if_value_was_changed)
{
    auto firstValue = "first_value";
    auto secondValue = "second_value";
    EXPECT_CALL(*mSysfsNodeMock, read())
        .WillOnce(Return(firstValue))
        .WillRepeatedly(Return(secondValue));

    EXPECT_CALL(*mNodeValueChangeListenerMock, onValueChanged(firstValue)).Times(1);
    EXPECT_CALL(*mNodeValueChangeListenerMock, onValueChanged(secondValue)).Times(1);

    mNodeSubscriber.checkNodeValue();
    mNodeSubscriber.checkNodeValue();
    mNodeSubscriber.checkNodeValue();
}

/**
 * This test verifies that ValueChangeListener would not be notifing if value was not changed.
 */
TEST_F(NodeSubscriberTest, should_NOT_notify_listener_if_value_was_NOT_changed)
{
    const auto initialValue = "";
    ON_CALL(*mSysfsNodeMock, read()).WillByDefault(Return(initialValue));

    EXPECT_CALL(*mNodeValueChangeListenerMock, onValueChanged(_)).Times(0);

    mNodeSubscriber.checkNodeValue();
}

/**
 * This test verifies, that getListener() method will return correct pointer.
 */
TEST_F(NodeSubscriberTest, getListener_test)
{
    EXPECT_EQ(mNodeValueChangeListenerMock, mNodeSubscriber.getListener());
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
