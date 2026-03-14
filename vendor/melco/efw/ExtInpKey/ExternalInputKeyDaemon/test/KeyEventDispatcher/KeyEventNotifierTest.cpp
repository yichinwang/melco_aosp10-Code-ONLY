/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyEventNotifier.h"
#include "Keys.h"
#include "MockIMessageServer.h"
#include "MockListenerManager.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::SetArgReferee;
using ::testing::Test;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

class KeyEventNotifierTest : public Test {
public:
    using SessionID = IMessageServer::SessionID;
    using EKey = com::mitsubishielectric::ahu::extinpkey::EKey;

    KeyEventNotifierTest()
        : mKey{EKey::SCREEN_OFF}
        , mData{1}
        , mKeyEventNotifier{mMockIMessageServer, mMockListenerManager}
    {
    }

    NiceMock<MockIMessageServer> mMockIMessageServer;
    NiceMock<MockListenerManager<SessionID>> mMockListenerManager;
    EKey mKey;
    const int mData;

    const SessionID mSessionId{"some_session_id"};

    KeyEventNotifier mKeyEventNotifier;
};

TEST_F(KeyEventNotifierTest,
       must_not_call_sendKeyEventMsg_in_notifyKeyPressEvent_method_if_mListenerManager_false)
{
    EXPECT_CALL(mMockIMessageServer, sendKeyEventMsg(_, mKey, PRIORITY_MIN, PRESS_EVENT)).Times(0);
    mKeyEventNotifier.notifyKeyPressEvent(mKey);
}

TEST_F(KeyEventNotifierTest,
       must_call_sendKeyEventMsg_in_notifyKeyPressEvent_method_if_mListenerManager_true)
{
    ON_CALL(mMockListenerManager, getPressListener(_, _, _)).WillByDefault(Return(true));
    EXPECT_CALL(mMockIMessageServer, sendKeyEventMsg(_, mKey, PRIORITY_MIN, PRESS_EVENT));
    mKeyEventNotifier.notifyKeyPressEvent(mKey);
}

TEST_F(KeyEventNotifierTest, must_call_sendKeyEventMsg_in_notifyKeyShortPressEvent_method)
{
    ON_CALL(mMockListenerManager, getPressListener(_, _, _)).WillByDefault(Return(true));
    mKeyEventNotifier.notifyKeyPressEvent(mKey);
    EXPECT_CALL(mMockIMessageServer, sendKeyEventMsg(_, mKey, PRIORITY_MIN, SHORT_PRESS_EVENT));
    mKeyEventNotifier.notifyKeyShortPressEvent(mKey);
}

TEST_F(KeyEventNotifierTest, must_not_call_sendKeyEventMsg_in_notifyKeyShortPressEvent_method)
{
    EXPECT_CALL(mMockIMessageServer, sendKeyEventMsg(_, mKey, PRIORITY_MIN, SHORT_PRESS_EVENT))
        .Times(0);
    mKeyEventNotifier.notifyKeyShortPressEvent(mKey);
}

TEST_F(KeyEventNotifierTest,
       must_call_sendStandAloneKeyShortPressEventMsg_in_notifyStandAloneKeyShortPressEvent_method)
{
    ON_CALL(mMockListenerManager, getShortPressListener(_, _)).WillByDefault(Return(true));
    EXPECT_CALL(mMockIMessageServer, sendStandAloneKeyShortPressEventMsg(_, mKey));
    mKeyEventNotifier.notifyKeyShortPressEvent(mKey);
}

TEST_F(KeyEventNotifierTest, must_call_sendKeyEventMsg_in_notifyKeyLongPressEvent_method)
{
    ON_CALL(mMockListenerManager, getPressListener(_, _, _)).WillByDefault(Return(true));
    mKeyEventNotifier.notifyKeyPressEvent(mKey);
    EXPECT_CALL(mMockIMessageServer, sendKeyEventMsg(_, mKey, PRIORITY_MIN, LONG_PRESS_EVENT));
    mKeyEventNotifier.notifyKeyLongPressEvent(mKey);
}

TEST_F(KeyEventNotifierTest, must_not_call_sendKeyEventMsg_in_notifyKeyLongPressEvent_method)
{
    EXPECT_CALL(mMockIMessageServer, sendKeyEventMsg(_, mKey, PRIORITY_MIN, LONG_PRESS_EVENT))
        .Times(0);
    mKeyEventNotifier.notifyKeyLongPressEvent(mKey);
}

TEST_F(KeyEventNotifierTest,
       must_call_sendStandAloneKeyLongPressEventMsg_in_notifyStandAloneKeyLongPressEvent_method)
{
    ON_CALL(mMockListenerManager, getLongPressListener(_, _)).WillByDefault(Return(true));
    EXPECT_CALL(mMockIMessageServer, sendStandAloneKeyLongPressEventMsg(_, mKey));
    mKeyEventNotifier.notifyKeyLongPressEvent(mKey);
}

TEST_F(KeyEventNotifierTest, must_call_sendKeyEventMsg_in_notifyKeyReleaseEvent_method)
{
    ON_CALL(mMockListenerManager, getPressListener(_, _, _)).WillByDefault(Return(true));
    mKeyEventNotifier.notifyKeyPressEvent(mKey);
    EXPECT_CALL(mMockIMessageServer, sendKeyEventMsg(_, mKey, PRIORITY_MIN, RELEASE_EVENT));
    mKeyEventNotifier.notifyKeyReleaseEvent(mKey);
}

TEST_F(KeyEventNotifierTest, must_not_call_sendKeyEventMsg_in_notifyKeyReleaseEvent_method)
{
    EXPECT_CALL(mMockIMessageServer, sendKeyEventMsg(_, mKey, PRIORITY_MIN, RELEASE_EVENT))
        .Times(0);
    mKeyEventNotifier.notifyKeyReleaseEvent(mKey);
}

TEST_F(KeyEventNotifierTest,
       must_not_call_sendKeyEventMsg_in_notifyKnobTurnEvent_method_if_mListenerManager_false)
{
    EXPECT_CALL(mMockIMessageServer, sendKeyEventMsg(_, mKey, PRIORITY_MIN, PRESS_EVENT)).Times(0);
    mKeyEventNotifier.notifyKnobTurnEvent(mKey, mData);
}

TEST_F(KeyEventNotifierTest,
       must_call_sendKeyEventMsg_in_notifyKnobTurnEvent_method_if_mListenerManager_true)
{
    ON_CALL(mMockListenerManager, getPressListener(_, _, _)).WillByDefault(Return(true));
    EXPECT_CALL(mMockIMessageServer, sendKeyEventMsg(_, mKey, PRIORITY_MIN, PRESS_EVENT));
    mKeyEventNotifier.notifyKnobTurnEvent(mKey, mData);
}

TEST_F(KeyEventNotifierTest, notifyStandAloneKeyShortPressEventHigherPriority)
{
    ON_CALL(mMockListenerManager, getPressListener(_, _, _))
        .WillByDefault(DoAll(SetArgReferee<1>(PRIORITY_MAX), Return(true)));
    EXPECT_CALL(mMockListenerManager, getShortPressListener(_, _)).Times(0);
    mKeyEventNotifier.notifyKeyShortPressEvent(mKey);
}

TEST_F(KeyEventNotifierTest, notifyStandAloneKeyLongPressEventHigherPriority)
{
    ON_CALL(mMockListenerManager, getPressListener(_, _, _))
        .WillByDefault(DoAll(SetArgReferee<1>(PRIORITY_MAX), Return(true)));
    EXPECT_CALL(mMockListenerManager, getLongPressListener(_, _)).Times(0);
    mKeyEventNotifier.notifyKeyLongPressEvent(mKey);
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
