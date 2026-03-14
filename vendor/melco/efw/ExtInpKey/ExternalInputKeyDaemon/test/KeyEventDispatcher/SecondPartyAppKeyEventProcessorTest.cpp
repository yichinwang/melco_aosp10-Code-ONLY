/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SecondPartyAppKeyEventProcessor.h"
#include "ExternalInputKeyDaemonLog.h"
#include "KeyConverter/KeyUniqueId.h"
#include "MockIKeyConverter.h"
#include "MockIKeyEventProcessor.h"
#include "MockISecondPartyAppKeyEventNotifier.h"
#include "SecondPartyAppKey.h"
#include "SecondPartyAppKeyEventNotifier.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

using ::testing::_;
using ::testing::DoAll;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::SetArgReferee;
using ::testing::Test;

class SecondPartyAppKeyEventProcessorTest : public Test {
public:
    SecondPartyAppKeyEventProcessorTest()
        : mKeyUniqueId{KeyUniqueId::BROWSE_ENTER}
        , mData{1}
        , mSecondPartyAppKey{SecondPartyAppKey::UNKNOWN}
        , mSecondPartyAppKeyEventProcessor{mMockISecondPartyAppKeyEventNotifier,
                                           mMockIKeyEventProcessor, mMockIKeyConverter}
    {
        ON_CALL(mMockIKeyConverter, keyUniqueIdToSecondPartyAppKey(mKeyUniqueId, _))
            .WillByDefault(DoAll(SetArgReferee<1>(mSecondPartyAppKey), Return(true)));
    }

    KeyUniqueId mKeyUniqueId;
    const int mData;

    NiceMock<MockIKeyEventProcessor> mMockIKeyEventProcessor;
    NiceMock<MockISecondPartyAppKeyEventNotifier> mMockISecondPartyAppKeyEventNotifier;
    NiceMock<MockIKeyConverter> mMockIKeyConverter;

    SecondPartyAppKey mSecondPartyAppKey;

    SecondPartyAppKeyEventProcessor mSecondPartyAppKeyEventProcessor;
};

TEST_F(SecondPartyAppKeyEventProcessorTest,
       must_call_keyUniqueIdToSecondPartyAppKey_in_processKeyPressEvent_method)
{
    EXPECT_CALL(mMockIKeyConverter, keyUniqueIdToSecondPartyAppKey(mKeyUniqueId, _));

    mSecondPartyAppKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
}

TEST_F(SecondPartyAppKeyEventProcessorTest,
       must_call_notifyKeyPressEvent_in_processKeyPressEvent_method_if_keyFound_true)
{
    EXPECT_CALL(mMockISecondPartyAppKeyEventNotifier, notifyKeyPressEvent(mSecondPartyAppKey))
        .WillOnce(Return(true));

    mSecondPartyAppKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
}

TEST_F(SecondPartyAppKeyEventProcessorTest,
       not_must_call_processKeyPressEvent_in_processKeyPressEvent_method_if_keyNotified_true)
{
    EXPECT_CALL(mMockISecondPartyAppKeyEventNotifier, notifyKeyPressEvent(mSecondPartyAppKey))
        .WillOnce(Return(true));
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyPressEvent(mKeyUniqueId)).Times(0);

    mSecondPartyAppKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
}

TEST_F(SecondPartyAppKeyEventProcessorTest,
       not_must_call_notifyKeyPressEvent_in_processKeyPressEvent_method_if_keyFound_false)
{
    EXPECT_CALL(mMockIKeyConverter, keyUniqueIdToSecondPartyAppKey(mKeyUniqueId, _))
        .WillOnce(Return(false));
    EXPECT_CALL(mMockISecondPartyAppKeyEventNotifier, notifyKeyPressEvent(mSecondPartyAppKey))
        .Times(0);

    mSecondPartyAppKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
}

TEST_F(SecondPartyAppKeyEventProcessorTest,
       must_call_processKeyPressEvent_in_processKeyPressEvent_method_if_keyFound_false)
{
    EXPECT_CALL(mMockIKeyConverter, keyUniqueIdToSecondPartyAppKey(mKeyUniqueId, _))
        .WillOnce(Return(false));
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyPressEvent(mKeyUniqueId)).Times(1);

    mSecondPartyAppKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
}

TEST_F(
    SecondPartyAppKeyEventProcessorTest,
    not_must_call_notifyKeyShortPressEvent_in_processKeyShortPressEvent_method_if_pressedKey_null)
{
    EXPECT_CALL(mMockISecondPartyAppKeyEventNotifier, notifyKeyShortPressEvent(mSecondPartyAppKey))
        .Times(0);

    mSecondPartyAppKeyEventProcessor.processKeyShortPressEvent(mKeyUniqueId);
}

TEST_F(SecondPartyAppKeyEventProcessorTest,
       must_call_processKeyShortPressEvent_in_processKeyShortPressEvent_method_if_pressedKey_null)
{
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyShortPressEvent(mKeyUniqueId));

    mSecondPartyAppKeyEventProcessor.processKeyShortPressEvent(mKeyUniqueId);
}

TEST_F(
    SecondPartyAppKeyEventProcessorTest,
    not_must_call_processKeyShortPressEvent_in_processKeyShortPressEvent_method_if_pressedKey_not_null)
{
    ON_CALL(mMockISecondPartyAppKeyEventNotifier, notifyKeyPressEvent(mSecondPartyAppKey))
        .WillByDefault(Return(true));

    EXPECT_CALL(mMockISecondPartyAppKeyEventNotifier, notifyKeyShortPressEvent(mSecondPartyAppKey));
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyShortPressEvent(mKeyUniqueId)).Times(0);

    mSecondPartyAppKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
    mSecondPartyAppKeyEventProcessor.processKeyShortPressEvent(mKeyUniqueId);
}

TEST_F(SecondPartyAppKeyEventProcessorTest,
       not_must_call_notifyKeyLongPressEvent_in_processKeyLongPressEvent_method_if_pressedKey_null)
{
    EXPECT_CALL(mMockISecondPartyAppKeyEventNotifier, notifyKeyLongPressEvent(mSecondPartyAppKey))
        .Times(0);

    mSecondPartyAppKeyEventProcessor.processKeyLongPressEvent(mKeyUniqueId);
}

TEST_F(SecondPartyAppKeyEventProcessorTest,
       must_call_processKeyLongPressEvent_in_processKeyLongPressEvent_method_if_pressedKey_null)
{
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyLongPressEvent(mKeyUniqueId));

    mSecondPartyAppKeyEventProcessor.processKeyLongPressEvent(mKeyUniqueId);
}

TEST_F(
    SecondPartyAppKeyEventProcessorTest,
    not_must_call_processKeyLongPressEvent_in_processKeyLongPressEvent_method_if_pressedKey_not_null)
{
    ON_CALL(mMockISecondPartyAppKeyEventNotifier, notifyKeyPressEvent(mSecondPartyAppKey))
        .WillByDefault(Return(true));

    EXPECT_CALL(mMockISecondPartyAppKeyEventNotifier, notifyKeyLongPressEvent(mSecondPartyAppKey));
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyLongPressEvent(mKeyUniqueId)).Times(0);

    mSecondPartyAppKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
    mSecondPartyAppKeyEventProcessor.processKeyLongPressEvent(mKeyUniqueId);
}

TEST_F(SecondPartyAppKeyEventProcessorTest,
       not_must_call_notifyKeyReleaseEvent_in_processKeyReleaseEvent_method_if_pressedKey_null)
{
    EXPECT_CALL(mMockISecondPartyAppKeyEventNotifier, notifyKeyReleaseEvent(mSecondPartyAppKey))
        .Times(0);

    mSecondPartyAppKeyEventProcessor.processKeyReleaseEvent(mKeyUniqueId);
}

TEST_F(SecondPartyAppKeyEventProcessorTest,
       must_call_processKeyReleaseEvent_in_processKeyReleaseEvent_method_if_pressedKey_null)
{
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyReleaseEvent(mKeyUniqueId));

    mSecondPartyAppKeyEventProcessor.processKeyReleaseEvent(mKeyUniqueId);
}

TEST_F(SecondPartyAppKeyEventProcessorTest,
       not_must_call_processKeyReleaseEvent_in_processKeyReleaseEvent_method_if_pressedKey_not_null)
{
    ON_CALL(mMockISecondPartyAppKeyEventNotifier, notifyKeyPressEvent(mSecondPartyAppKey))
        .WillByDefault(Return(true));

    EXPECT_CALL(mMockISecondPartyAppKeyEventNotifier, notifyKeyReleaseEvent(mSecondPartyAppKey));
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyReleaseEvent(mKeyUniqueId)).Times(0);

    mSecondPartyAppKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
    mSecondPartyAppKeyEventProcessor.processKeyReleaseEvent(mKeyUniqueId);
}

TEST_F(SecondPartyAppKeyEventProcessorTest,
       must_call_keyUniqueIdToSecondPartyAppKey_in_processKnobTurnEvent_method)
{
    EXPECT_CALL(mMockIKeyConverter, keyUniqueIdToSecondPartyAppKey(mKeyUniqueId, _));

    mSecondPartyAppKeyEventProcessor.processKnobTurnEvent(mKeyUniqueId, mData);
}

TEST_F(SecondPartyAppKeyEventProcessorTest,
       must_call_notifyKeyPressEvent_in_processKnobTurnEvent_method_if_keyFound_true)
{
    EXPECT_CALL(mMockISecondPartyAppKeyEventNotifier,
                notifyKnobTurnEvent(mSecondPartyAppKey, mData))
        .WillOnce(Return(true));

    mSecondPartyAppKeyEventProcessor.processKnobTurnEvent(mKeyUniqueId, mData);
}

TEST_F(SecondPartyAppKeyEventProcessorTest,
       not_must_call_processKnobTurnEvent_in_processKnobTurnEvent_method_if_keyNotified_true)
{
    EXPECT_CALL(mMockISecondPartyAppKeyEventNotifier,
                notifyKnobTurnEvent(mSecondPartyAppKey, mData))
        .WillOnce(Return(true));
    EXPECT_CALL(mMockIKeyEventProcessor, processKnobTurnEvent(mKeyUniqueId, mData)).Times(0);

    mSecondPartyAppKeyEventProcessor.processKnobTurnEvent(mKeyUniqueId, mData);
}

TEST_F(SecondPartyAppKeyEventProcessorTest,
       not_must_call_notifyKnobTurnEvent_in_processKnobTurnEvent_method_if_keyFound_false)
{
    EXPECT_CALL(mMockIKeyConverter, keyUniqueIdToSecondPartyAppKey(mKeyUniqueId, _))
        .WillOnce(Return(false));
    EXPECT_CALL(mMockISecondPartyAppKeyEventNotifier,
                notifyKnobTurnEvent(mSecondPartyAppKey, mData))
        .Times(0);

    mSecondPartyAppKeyEventProcessor.processKnobTurnEvent(mKeyUniqueId, mData);
}

TEST_F(SecondPartyAppKeyEventProcessorTest,
       must_call_processKnobTurnEvent_in_processKnobTurnEvent_method_if_keyFound_false)
{
    EXPECT_CALL(mMockIKeyConverter, keyUniqueIdToSecondPartyAppKey(mKeyUniqueId, _))
        .WillOnce(Return(false));
    EXPECT_CALL(mMockIKeyEventProcessor, processKnobTurnEvent(mKeyUniqueId, mData)).Times(1);

    mSecondPartyAppKeyEventProcessor.processKnobTurnEvent(mKeyUniqueId, mData);
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
