/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SecondPartyAppKeyEventNotifier.h"
#include "Error.h"
#include "Keys.h"
#include "MockIMessageServer.h"
#include "SecondPartyAppKey.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Test;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

class SecondPartyAppKeyEventNotifierTest : public Test {
public:
    using SessionID = IMessageServer::SessionID;

    SecondPartyAppKeyEventNotifierTest()
        : mSecondPartyAppKey{SecondPartyAppKey::UNKNOWN}
        , mData{1}
        , mSecondPartyAppKeyEventNotifier{mMockIMessageServer}
    {
    }

    NiceMock<MockIMessageServer> mMockIMessageServer;

    SecondPartyAppKey mSecondPartyAppKey;
    const int mData;

    const SessionID mSessionId{"some_session_id"};

    SecondPartyAppKeyEventNotifier mSecondPartyAppKeyEventNotifier;
};

TEST_F(
    SecondPartyAppKeyEventNotifierTest,
    must_call_sendSubscribeSecondPartyAppKeyEventsResultMsg_in_onSubscribeSecondPartyAppKeyEvents_method)
{
    EXPECT_CALL(mMockIMessageServer, sendSubscribeSecondPartyAppKeyEventsResultMsg(
                                         mSessionId, common::Error::ERR_SUCCESS));
    mSecondPartyAppKeyEventNotifier.onSubscribeSecondPartyAppKeyEvents(mSessionId);
}

TEST_F(SecondPartyAppKeyEventNotifierTest, must_cover_onSubscribeSecondPartyAppKeyEvents_method)
{
    mSecondPartyAppKeyEventNotifier.onSubscribeSecondPartyAppKeyEvents(mSessionId);
    mSecondPartyAppKeyEventNotifier.onSubscribeSecondPartyAppKeyEvents(mSessionId);
}

TEST_F(SecondPartyAppKeyEventNotifierTest,
       not_must_call_sendSecondPartyAppKeyEventMsg_in_notifyKeyPressEvent_method_if_mListener_false)
{
    EXPECT_CALL(mMockIMessageServer,
                sendSecondPartyAppKeyEventMsg(mSessionId, mSecondPartyAppKey, PRESS_EVENT))
        .Times(0);
    mSecondPartyAppKeyEventNotifier.notifyKeyPressEvent(mSecondPartyAppKey);
}

TEST_F(SecondPartyAppKeyEventNotifierTest,
       must_call_sendSecondPartyAppKeyEventMsg_in_notifyKeyPressEvent_method_if_mListener_true)
{
    mSecondPartyAppKeyEventNotifier.onSubscribeSecondPartyAppKeyEvents(mSessionId);
    EXPECT_CALL(mMockIMessageServer,
                sendSecondPartyAppKeyEventMsg(mSessionId, mSecondPartyAppKey, PRESS_EVENT));
    mSecondPartyAppKeyEventNotifier.notifyKeyPressEvent(mSecondPartyAppKey);
}

TEST_F(SecondPartyAppKeyEventNotifierTest,
       must_call_sendSecondPartyAppKeyEventMsg_in_notifyKeyShortPressEvent_method)
{
    mSecondPartyAppKeyEventNotifier.onSubscribeSecondPartyAppKeyEvents(mSessionId);
    mSecondPartyAppKeyEventNotifier.notifyKeyPressEvent(mSecondPartyAppKey);
    EXPECT_CALL(mMockIMessageServer,
                sendSecondPartyAppKeyEventMsg(mSessionId, mSecondPartyAppKey, SHORT_PRESS_EVENT));
    mSecondPartyAppKeyEventNotifier.notifyKeyShortPressEvent(mSecondPartyAppKey);
}

TEST_F(SecondPartyAppKeyEventNotifierTest,
       not_must_call_sendSecondPartyAppKeyEventMsg_in_notifyKeyShortPressEvent_method)
{
    EXPECT_CALL(mMockIMessageServer,
                sendSecondPartyAppKeyEventMsg(mSessionId, mSecondPartyAppKey, SHORT_PRESS_EVENT))
        .Times(0);
    mSecondPartyAppKeyEventNotifier.notifyKeyShortPressEvent(mSecondPartyAppKey);
}

TEST_F(SecondPartyAppKeyEventNotifierTest,
       must_call_sendSecondPartyAppKeyEventMsg_in_notifyKeyLongPressEvent_method)
{
    mSecondPartyAppKeyEventNotifier.onSubscribeSecondPartyAppKeyEvents(mSessionId);
    mSecondPartyAppKeyEventNotifier.notifyKeyPressEvent(mSecondPartyAppKey);
    EXPECT_CALL(mMockIMessageServer,
                sendSecondPartyAppKeyEventMsg(mSessionId, mSecondPartyAppKey, LONG_PRESS_EVENT));
    mSecondPartyAppKeyEventNotifier.notifyKeyLongPressEvent(mSecondPartyAppKey);
}

TEST_F(SecondPartyAppKeyEventNotifierTest,
       not_must_call_sendSecondPartyAppKeyEventMsg_in_notifyKeyLongPressEvent_method)
{
    EXPECT_CALL(mMockIMessageServer,
                sendSecondPartyAppKeyEventMsg(mSessionId, mSecondPartyAppKey, LONG_PRESS_EVENT))
        .Times(0);
    mSecondPartyAppKeyEventNotifier.notifyKeyLongPressEvent(mSecondPartyAppKey);
}

TEST_F(SecondPartyAppKeyEventNotifierTest,
       must_call_sendSecondPartyAppKeyEventMsg_in_notifyKeyReleaseEvent_method)
{
    mSecondPartyAppKeyEventNotifier.onSubscribeSecondPartyAppKeyEvents(mSessionId);
    mSecondPartyAppKeyEventNotifier.notifyKeyPressEvent(mSecondPartyAppKey);
    EXPECT_CALL(mMockIMessageServer,
                sendSecondPartyAppKeyEventMsg(mSessionId, mSecondPartyAppKey, RELEASE_EVENT));
    mSecondPartyAppKeyEventNotifier.notifyKeyReleaseEvent(mSecondPartyAppKey);
}

TEST_F(SecondPartyAppKeyEventNotifierTest,
       not_must_call_sendSecondPartyAppKeyEventMsg_in_notifyKeyReleaseEvent_method)
{
    EXPECT_CALL(mMockIMessageServer,
                sendSecondPartyAppKeyEventMsg(mSessionId, mSecondPartyAppKey, RELEASE_EVENT))
        .Times(0);
    mSecondPartyAppKeyEventNotifier.notifyKeyReleaseEvent(mSecondPartyAppKey);
}

TEST_F(SecondPartyAppKeyEventNotifierTest, must_return_false_in_notifyKnobTurnEvent_method)
{
    bool success = mSecondPartyAppKeyEventNotifier.notifyKnobTurnEvent(mSecondPartyAppKey, mData);

    EXPECT_THAT(success, Eq(false));
    mSecondPartyAppKeyEventNotifier.notifyKnobTurnEvent(mSecondPartyAppKey, mData);
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
