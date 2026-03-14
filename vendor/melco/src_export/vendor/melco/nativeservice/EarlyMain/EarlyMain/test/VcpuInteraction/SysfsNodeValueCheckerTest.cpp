/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SysfsNodeValueChecker.h"

#include "INodeValueChangeListenerMock.h"
#include "ISysfsNodeMock.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::Test;

/**
 * This override provides opportunity to stop SysfsNodeValueChecker's mainloop
 */
class INodeValueChangeListenerStopMock : public INodeValueChangeListenerMock {
public:
    void onValueChanged(const std::string& str) override
    {
        INodeValueChangeListenerMock::onValueChanged(str);
        mStopFunction();
    }

    void setStopFunc(std::function<void()> func) { mStopFunction = std::move(func); }

private:
    std::function<void()> mStopFunction;
};

class SysfsNodeValueCheckerTest : public Test {
protected:
    SysfsNodeValueCheckerTest()
        : mSysfsNodeMockPtr{std::make_shared<NiceMock<ISysfsNodeMock>>()}
    {  // without this we cannot stop SysNodeValueChecker's mainloop
        mNodeValueChangeStopListener.setStopFunc([this]() { mSysfsNodeValueChecker.stop(); });
    }

    const std::string path{"test_path"};
    const std::string value{"new_value"};

    NiceMock<INodeValueChangeListenerStopMock> mNodeValueChangeStopListener;
    NiceMock<INodeValueChangeListenerMock> mNodeValueChangeListenerMock;

    std::shared_ptr<NiceMock<ISysfsNodeMock>> mSysfsNodeMockPtr;
    SysfsNodeValueChecker mSysfsNodeValueChecker;
};

TEST_F(SysfsNodeValueCheckerTest, trigger_all_destructors)
{
    auto sysfsNodeValueChecker{std::make_unique<SysfsNodeValueChecker>()};
}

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
    EXPECT_CALL(mNodeValueChangeListenerMock, onValueChanged(_)).Times(0);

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
    EXPECT_CALL(mNodeValueChangeListenerMock, onValueChanged(_)).Times(0);

    mSysfsNodeValueChecker.subscribe(mSysfsNodeMockPtr, mNodeValueChangeListenerMock);
    mSysfsNodeValueChecker.subscribe(mSysfsNodeMockPtr, mNodeValueChangeStopListener);
    mSysfsNodeValueChecker.unsubscribe(mNodeValueChangeListenerMock);

    mSysfsNodeValueChecker.start();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
