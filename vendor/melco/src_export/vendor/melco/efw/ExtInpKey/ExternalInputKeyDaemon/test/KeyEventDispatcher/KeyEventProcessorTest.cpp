/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyEventProcessor.h"
#include "ExternalInputKeyDaemonLog.h"
#include "KeyConverter/KeyUniqueId.h"
#include "Keys.h"
#include "MockIKeyConverter.h"
#include "MockIKeyEventNotifier.h"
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

class KeyEventProcessorTest : public Test {
public:
    KeyEventProcessorTest()
        : mKeyUniqueId{KeyUniqueId::BROWSE_ENTER}
        , mData{1}
        , mEKey{EKey::BROWSE_ENTER}
        , mKeyEventProcessor{mMockIKeyEventNotifier, mMockIKeyConverter}
    {
        ON_CALL(mMockIKeyConverter, keyUniqueIdToEkey(mKeyUniqueId, _))
            .WillByDefault(DoAll(SetArgReferee<1>(mEKey), Return(true)));
    }

    KeyUniqueId mKeyUniqueId;
    const int mData;

    NiceMock<MockIKeyEventNotifier> mMockIKeyEventNotifier;
    NiceMock<MockIKeyConverter> mMockIKeyConverter;

    EKey mEKey;

    KeyEventProcessor mKeyEventProcessor;
};

TEST_F(KeyEventProcessorTest, must_call_keyUniqueIdToEkey_in_processKeyPressEvent_method)
{
    EXPECT_CALL(mMockIKeyConverter, keyUniqueIdToEkey(mKeyUniqueId, _));

    mKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
}

TEST_F(KeyEventProcessorTest,
       must_call_notifyKeyPressEvent_in_processKeyPressEvent_method_if_keyFound_true)
{
    EXPECT_CALL(mMockIKeyEventNotifier, notifyKeyPressEvent(mEKey)).WillOnce(Return(true));

    mKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
}

TEST_F(KeyEventProcessorTest,
       not_must_call_notifyKeyPressEvent_in_processKeyPressEvent_method_if_keyFound_false)
{
    EXPECT_CALL(mMockIKeyConverter, keyUniqueIdToEkey(mKeyUniqueId, _)).WillOnce(Return(false));
    EXPECT_CALL(mMockIKeyEventNotifier, notifyKeyPressEvent(mEKey)).Times(0);

    mKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
}

TEST_F(
    KeyEventProcessorTest,
    not_must_call_notifyKeyShortPressEvent_in_processKeyShortPressEvent_method_if_pressedKey_null)
{
    EXPECT_CALL(mMockIKeyEventNotifier, notifyKeyShortPressEvent(mEKey)).Times(0);

    mKeyEventProcessor.processKeyShortPressEvent(mKeyUniqueId);
}

TEST_F(
    KeyEventProcessorTest,
    must_call_notifyKeyShortPressEvent_in_processKeyShortPressEvent_method_if_pressedKey_not_null)
{
    ON_CALL(mMockIKeyEventNotifier, notifyKeyPressEvent(mEKey)).WillByDefault(Return(true));

    EXPECT_CALL(mMockIKeyEventNotifier, notifyKeyShortPressEvent(mEKey));

    mKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
    mKeyEventProcessor.processKeyShortPressEvent(mKeyUniqueId);
}

TEST_F(KeyEventProcessorTest,
       not_must_call_notifyKeyLongPressEvent_in_processKeyLongPressEvent_method_if_pressedKey_null)
{
    EXPECT_CALL(mMockIKeyEventNotifier, notifyKeyLongPressEvent(mEKey)).Times(0);

    mKeyEventProcessor.processKeyLongPressEvent(mKeyUniqueId);
}

TEST_F(KeyEventProcessorTest,
       must_call_notifyKeyLongPressEvent_in_processKeyLongPressEvent_method_if_pressedKey_not_null)
{
    ON_CALL(mMockIKeyEventNotifier, notifyKeyPressEvent(mEKey)).WillByDefault(Return(true));

    EXPECT_CALL(mMockIKeyEventNotifier, notifyKeyLongPressEvent(mEKey));

    mKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
    mKeyEventProcessor.processKeyLongPressEvent(mKeyUniqueId);
}

TEST_F(KeyEventProcessorTest,
       not_must_call_notifyKeyReleaseEvent_in_processKeyReleaseEvent_method_if_pressedKey_null)
{
    EXPECT_CALL(mMockIKeyEventNotifier, notifyKeyReleaseEvent(mEKey)).Times(0);

    mKeyEventProcessor.processKeyReleaseEvent(mKeyUniqueId);
}

TEST_F(KeyEventProcessorTest,
       must_call_notifyKeyReleaseEvent_in_processKeyReleaseEvent_method_if_pressedKey_not_null)
{
    ON_CALL(mMockIKeyEventNotifier, notifyKeyPressEvent(mEKey)).WillByDefault(Return(true));

    EXPECT_CALL(mMockIKeyEventNotifier, notifyKeyReleaseEvent(mEKey));

    mKeyEventProcessor.processKeyPressEvent(mKeyUniqueId);
    mKeyEventProcessor.processKeyReleaseEvent(mKeyUniqueId);
}

TEST_F(KeyEventProcessorTest, must_call_keyUniqueIdToEkey_in_processKnobTurnEvent_method)
{
    EXPECT_CALL(mMockIKeyConverter, keyUniqueIdToEkey(mKeyUniqueId, _));

    mKeyEventProcessor.processKnobTurnEvent(mKeyUniqueId, mData);
}

TEST_F(KeyEventProcessorTest,
       must_call_notifyKnobTurnEvent_in_processKnobTurnEvent_method_if_keyFound_true)
{
    EXPECT_CALL(mMockIKeyEventNotifier, notifyKnobTurnEvent(mEKey, mData)).WillOnce(Return(true));

    mKeyEventProcessor.processKnobTurnEvent(mKeyUniqueId, mData);
}

TEST_F(KeyEventProcessorTest,
       not_must_call_notifyKnobTurnEvent_in_processKnobTurnEvent_method_if_keyFound_false)
{
    EXPECT_CALL(mMockIKeyConverter, keyUniqueIdToEkey(mKeyUniqueId, _)).WillOnce(Return(false));
    EXPECT_CALL(mMockIKeyEventNotifier, notifyKnobTurnEvent(mEKey, mData)).Times(0);

    mKeyEventProcessor.processKnobTurnEvent(mKeyUniqueId, mData);
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
