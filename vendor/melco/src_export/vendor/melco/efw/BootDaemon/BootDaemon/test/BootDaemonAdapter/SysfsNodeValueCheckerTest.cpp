/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SysfsNodeValueChecker.h"
#include "INodeValueChangeListenerMock.h"
#include "MockSysfsNode.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::StrictMock;

/**
 * This override provides opportunity to stop SysfsNodeValueChecker's mainloop
 */
class INodeValueChangeListenerStopMock : public INodeValueChangeListenerMock {
public:
    ~INodeValueChangeListenerStopMock() override;
    void onValueChanged(const std::string& str) override
    {
        INodeValueChangeListenerMock::onValueChanged(str);
        mStopFunction();
    }

    void setStopFunc(std::function<void()> func) { mStopFunction = std::move(func); }

private:
    std::function<void()> mStopFunction;
};

INodeValueChangeListenerStopMock::~INodeValueChangeListenerStopMock() {}

class SysfsNodeValueCheckerTest : public ::testing::Test {
protected:
    SysfsNodeValueCheckerTest()
        : mSysfsNodeMockPtr{std::make_shared<NiceMock<MockSysfsNode>>()}
    {  // without this we cannot stop SysNodeValueChecker's mainloop
        mNodeValueChangeStopListener.setStopFunc([this]() { mSysfsNodeValueChecker.stop(); });
    }
    ~SysfsNodeValueCheckerTest() override;

    const std::string path{"test_path"};
    const std::string value{"new_value"};

    NiceMock<INodeValueChangeListenerStopMock> mNodeValueChangeStopListener;
    StrictMock<INodeValueChangeListenerMock> mNodeValueChangeListenerMock;

    std::shared_ptr<NiceMock<MockSysfsNode>> mSysfsNodeMockPtr;
    SysfsNodeValueChecker mSysfsNodeValueChecker;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
SysfsNodeValueCheckerTest::~SysfsNodeValueCheckerTest() {}

TEST_F(SysfsNodeValueCheckerTest, trigger_all_destructors)
{
    auto sysfsNodeValueChecker{std::make_unique<SysfsNodeValueChecker>()};
}

/**
 * This test verifies that subscribe() method adds listener to list of subscribers and as result
 * onValueChanged() method will be called from corresponding listener if path exist.
 */
TEST_F(SysfsNodeValueCheckerTest,
       should_subscribe_listeners_and_call_checkNodeValue_from_subscribers_if_node_exist)
{
    EXPECT_CALL(*mSysfsNodeMockPtr, isExist()).WillOnce(Return(true));
    EXPECT_CALL(*mSysfsNodeMockPtr, read()).WillOnce(Return(value));  // emulate changing of value
    EXPECT_CALL(mNodeValueChangeStopListener, onValueChanged(value)).Times(1);

    mSysfsNodeValueChecker.subscribe(mSysfsNodeMockPtr, mNodeValueChangeStopListener);
    mSysfsNodeValueChecker.start();
}

/**
 * This test verifies that subscribe() method does not add listener to the list of subscribers if
 * path does not exist. As result, onValueChanged() should not be called from the listener.
 */
TEST_F(
    SysfsNodeValueCheckerTest,
    should_not_subscribe_listeners_and_not_call_checkNodeValue_from_subscribers_if_node_is_absent)
{
    EXPECT_CALL(*mSysfsNodeMockPtr, isExist()).WillOnce(Return(false));

    mSysfsNodeValueChecker.subscribe(mSysfsNodeMockPtr, mNodeValueChangeListenerMock);
    mSysfsNodeValueChecker.start();
    mNodeValueChangeStopListener.onValueChanged(value);  // stop mainloop
}

/**
 * This test verifies, that unsubscribe() method removes listeners from subscribers list and does
 * not call any method from this listener.
 */
TEST_F(SysfsNodeValueCheckerTest, should_not_call_checkNodeValue_after_unsubscribe)
{
    EXPECT_CALL(*mSysfsNodeMockPtr, isExist()).WillRepeatedly(Return(true));
    EXPECT_CALL(*mSysfsNodeMockPtr, read()).WillOnce(Return(value));  // emulate changing of value
    EXPECT_CALL(mNodeValueChangeStopListener, onValueChanged(value)).Times(1);

    mSysfsNodeValueChecker.subscribe(mSysfsNodeMockPtr, mNodeValueChangeListenerMock);
    mSysfsNodeValueChecker.subscribe(mSysfsNodeMockPtr, mNodeValueChangeStopListener);
    mSysfsNodeValueChecker.unsubscribe(mNodeValueChangeListenerMock);

    mSysfsNodeValueChecker.start();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
