/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MonitorNotifier.h"
#include "MockIMessageServer.h"
#include "MockIMonitorListenerProvider.h"

#include <gtest/gtest.h>
#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

using testing::Return;

class MonitorNotifierTest : public ::testing::Test {
protected:
    using SessionID = IMessageServer::SessionID;

    MonitorNotifierTest()
        : mKey(BROWSE_ENTER)
        , mAndroidFwKey(AndroidFwKey::UNKNOWN)
        , mSecondPartyAppKey(SecondPartyAppKey::UNKNOWN)
        , mMonitorNotifier(
              std::make_unique<MonitorNotifier>(mMessageServer, mMonitorListenerProvider))
    {
        mListeners.push_back(mId);

        mMonitorNotifier->notifyKeyShortPressEvent(mAndroidFwKey);
        mMonitorNotifier->notifyKeyLongPressEvent(mAndroidFwKey);
        mMonitorNotifier->notifyKeyReleaseEvent(mAndroidFwKey);

        mMonitorNotifier->notifyKeyShortPressEvent(mSecondPartyAppKey);
        mMonitorNotifier->notifyKeyLongPressEvent(mSecondPartyAppKey);
        mMonitorNotifier->notifyKeyReleaseEvent(mSecondPartyAppKey);
    }

    EKey mKey;
    AndroidFwKey mAndroidFwKey;
    SecondPartyAppKey mSecondPartyAppKey;
    SessionID mId;
    std::vector<SessionID> mListeners;

    MockIMessageServer mMessageServer;
    MockIMonitorListenerProvider<SessionID> mMonitorListenerProvider;

    std::unique_ptr<MonitorNotifier> mMonitorNotifier;
};

TEST_F(MonitorNotifierTest, notifyKeyPressEvent_emptyListeners)
{
    EXPECT_CALL(mMonitorListenerProvider, getMonitorListeners(mKey)).Times(1);

    ASSERT_FALSE(mMonitorNotifier->notifyKeyPressEvent(mKey));
}

TEST_F(MonitorNotifierTest, notifyKeyShortPressEvent_emptyListeners)
{
    EXPECT_CALL(mMonitorListenerProvider, getMonitorListeners(mKey)).Times(1);

    mMonitorNotifier->notifyKeyShortPressEvent(mKey);
}

TEST_F(MonitorNotifierTest, notifyKeyLongPressEvent_emptyListeners)
{
    EXPECT_CALL(mMonitorListenerProvider, getMonitorListeners(mKey)).Times(1);

    mMonitorNotifier->notifyKeyLongPressEvent(mKey);
}

TEST_F(MonitorNotifierTest, notifyKeyReleaseEvent_emptyListeners)
{
    EXPECT_CALL(mMonitorListenerProvider, getMonitorListeners(mKey)).Times(1);

    mMonitorNotifier->notifyKeyReleaseEvent(mKey);
}

TEST_F(MonitorNotifierTest, notifyKeyPressEvent_AndroidFwKey_alwaysReturnsFalse)
{
    ASSERT_FALSE(mMonitorNotifier->notifyKeyPressEvent(mAndroidFwKey));
}

TEST_F(MonitorNotifierTest, notifyKnobTurnEvent_AndroidFwKey_alwaysReturnsFalse)
{
    ASSERT_FALSE(mMonitorNotifier->notifyKnobTurnEvent(mAndroidFwKey, 0));
}

TEST_F(MonitorNotifierTest, notifyKeyPressEvent_SecondPartyAppKey_alwaysReturnsFalse)
{
    ASSERT_FALSE(mMonitorNotifier->notifyKeyPressEvent(mSecondPartyAppKey));
}

TEST_F(MonitorNotifierTest, notifyKnobTurnEvent_SecondPartyAppKey_alwaysReturnsFalse)
{
    ASSERT_FALSE(mMonitorNotifier->notifyKnobTurnEvent(mSecondPartyAppKey, 0));
}

TEST_F(MonitorNotifierTest, notifyKnobTurnEvent_emptyListeners)
{
    EXPECT_CALL(mMonitorListenerProvider, getMonitorListeners(mKey)).Times(1);

    ASSERT_FALSE(mMonitorNotifier->notifyKnobTurnEvent(mKey, 0));
}

TEST_F(MonitorNotifierTest, notifyKeyPressEvent_hasListeners)
{
    EXPECT_CALL(mMonitorListenerProvider, getMonitorListeners(mKey)).WillOnce(Return(mListeners));
    EXPECT_CALL(mMessageServer, sendMonitorKeyEventMsg(mId, mKey, PRESS_EVENT)).Times(1);

    ASSERT_TRUE(mMonitorNotifier->notifyKeyPressEvent(mKey));
}

TEST_F(MonitorNotifierTest, notifyKnobTurnEvent_hasListeners)
{
    EXPECT_CALL(mMonitorListenerProvider, getMonitorListeners(mKey)).WillOnce(Return(mListeners));
    EXPECT_CALL(mMessageServer, sendMonitorKeyEventMsg(mId, mKey, 0)).Times(1);

    ASSERT_TRUE(mMonitorNotifier->notifyKnobTurnEvent(mKey, 0));
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
