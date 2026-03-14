/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AndroidFwKeyEventNotifier.h"
#include "AndroidFwKey.h"
#include "Error.h"
#include "Keys.h"
#include "MockIMessageServer.h"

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

class AndroidFwKeyEventNotifierTest : public Test {
public:
    using SessionID = IMessageServer::SessionID;

    AndroidFwKeyEventNotifierTest()
        : mAndroidFwKey{AndroidFwKey::UNKNOWN}
        , mData{1}
        , mAndroidFwKeyEventNotifier{mMockIMessageServer}
    {
    }

    NiceMock<MockIMessageServer> mMockIMessageServer;

    AndroidFwKey mAndroidFwKey;
    const int mData;

    const SessionID mSessionId{"some_session_id"};

    AndroidFwKeyEventNotifier mAndroidFwKeyEventNotifier;
};

TEST_F(AndroidFwKeyEventNotifierTest,
       must_call_sendSubscribeAndroidFwKeyEventsResultMsg_in_onSubscribeAndroidFwKeyEvents_method)
{
    EXPECT_CALL(mMockIMessageServer,
                sendSubscribeAndroidFwKeyEventsResultMsg(mSessionId, common::Error::ERR_SUCCESS));
    mAndroidFwKeyEventNotifier.onSubscribeAndroidFwKeyEvents(mSessionId);
}

TEST_F(AndroidFwKeyEventNotifierTest, must_cover_onSubscribeAndroidFwKeyEvents_method)
{
    mAndroidFwKeyEventNotifier.onSubscribeAndroidFwKeyEvents(mSessionId);
    mAndroidFwKeyEventNotifier.onSubscribeAndroidFwKeyEvents(mSessionId);
}

TEST_F(AndroidFwKeyEventNotifierTest,
       not_must_call_sendAndroidFwKeyEventMsg_in_notifyKeyPressEvent_method_if_mListener_false)
{
    EXPECT_CALL(mMockIMessageServer,
                sendAndroidFwKeyEventMsg(mSessionId, mAndroidFwKey, PRESS_EVENT))
        .Times(0);
    mAndroidFwKeyEventNotifier.notifyKeyPressEvent(mAndroidFwKey);
}

TEST_F(AndroidFwKeyEventNotifierTest,
       must_call_sendAndroidFwKeyEventMsg_in_notifyKeyPressEvent_method_if_mListener_true)
{
    mAndroidFwKeyEventNotifier.onSubscribeAndroidFwKeyEvents(mSessionId);
    EXPECT_CALL(mMockIMessageServer,
                sendAndroidFwKeyEventMsg(mSessionId, mAndroidFwKey, PRESS_EVENT));
    mAndroidFwKeyEventNotifier.notifyKeyPressEvent(mAndroidFwKey);
}

TEST_F(AndroidFwKeyEventNotifierTest,
       must_call_sendAndroidFwKeyEventMsg_in_notifyKeyShortPressEvent_method)
{
    mAndroidFwKeyEventNotifier.onSubscribeAndroidFwKeyEvents(mSessionId);
    mAndroidFwKeyEventNotifier.notifyKeyPressEvent(mAndroidFwKey);
    EXPECT_CALL(mMockIMessageServer,
                sendAndroidFwKeyEventMsg(mSessionId, mAndroidFwKey, SHORT_PRESS_EVENT));
    mAndroidFwKeyEventNotifier.notifyKeyShortPressEvent(mAndroidFwKey);
}

TEST_F(AndroidFwKeyEventNotifierTest,
       not_must_call_sendAndroidFwKeyEventMsg_in_notifyKeyShortPressEvent_method)
{
    EXPECT_CALL(mMockIMessageServer,
                sendAndroidFwKeyEventMsg(mSessionId, mAndroidFwKey, SHORT_PRESS_EVENT))
        .Times(0);
    mAndroidFwKeyEventNotifier.notifyKeyShortPressEvent(mAndroidFwKey);
}

TEST_F(AndroidFwKeyEventNotifierTest,
       must_call_sendAndroidFwKeyEventMsg_in_notifyKeyLongPressEvent_method)
{
    mAndroidFwKeyEventNotifier.onSubscribeAndroidFwKeyEvents(mSessionId);
    mAndroidFwKeyEventNotifier.notifyKeyPressEvent(mAndroidFwKey);
    EXPECT_CALL(mMockIMessageServer,
                sendAndroidFwKeyEventMsg(mSessionId, mAndroidFwKey, LONG_PRESS_EVENT));
    mAndroidFwKeyEventNotifier.notifyKeyLongPressEvent(mAndroidFwKey);
}

TEST_F(AndroidFwKeyEventNotifierTest,
       not_must_call_sendAndroidFwKeyEventMsg_in_notifyKeyLongPressEvent_method)
{
    EXPECT_CALL(mMockIMessageServer,
                sendAndroidFwKeyEventMsg(mSessionId, mAndroidFwKey, LONG_PRESS_EVENT))
        .Times(0);
    mAndroidFwKeyEventNotifier.notifyKeyLongPressEvent(mAndroidFwKey);
}

TEST_F(AndroidFwKeyEventNotifierTest,
       must_call_sendAndroidFwKeyEventMsg_in_notifyKeyReleaseEvent_method)
{
    mAndroidFwKeyEventNotifier.onSubscribeAndroidFwKeyEvents(mSessionId);
    mAndroidFwKeyEventNotifier.notifyKeyPressEvent(mAndroidFwKey);
    EXPECT_CALL(mMockIMessageServer,
                sendAndroidFwKeyEventMsg(mSessionId, mAndroidFwKey, RELEASE_EVENT));
    mAndroidFwKeyEventNotifier.notifyKeyReleaseEvent(mAndroidFwKey);
}

TEST_F(AndroidFwKeyEventNotifierTest,
       not_must_call_sendAndroidFwKeyEventMsg_in_notifyKeyReleaseEvent_method)
{
    EXPECT_CALL(mMockIMessageServer,
                sendAndroidFwKeyEventMsg(mSessionId, mAndroidFwKey, RELEASE_EVENT))
        .Times(0);
    mAndroidFwKeyEventNotifier.notifyKeyReleaseEvent(mAndroidFwKey);
}

TEST_F(AndroidFwKeyEventNotifierTest, must_return_false_in_notifyKnobTurnEvent_method)
{
    bool success = mAndroidFwKeyEventNotifier.notifyKnobTurnEvent(mAndroidFwKey, mData);

    EXPECT_THAT(success, Eq(false));
    mAndroidFwKeyEventNotifier.notifyKnobTurnEvent(mAndroidFwKey, mData);
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
