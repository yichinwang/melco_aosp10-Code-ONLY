/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EiksKeyEventProcessor.h"
#include "ExternalInputKeyDaemonLog.h"
#include "MockIKeyConverter.h"
#include "MockIKeyEventProcessor.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

class EiksKeyEventProcessorTest : public ::testing::Test {
protected:
    EiksKeyEventProcessorTest()
        : mKeyUniqueId(KeyUniqueId::BROWSE_ENTER)
        , mSecondPartyAppKey(SecondPartyAppKey::UNKNOWN)
        , m_eiksKeyEventProcessor(
              std::make_unique<EiksKeyEventProcessor>(mMockIKeyEventProcessor, mMockIKeyConverter))
    {
    }

    const KeyUniqueId mKeyUniqueId;

    MockIKeyEventProcessor mMockIKeyEventProcessor;
    MockIKeyConverter mMockIKeyConverter;
    SecondPartyAppKey mSecondPartyAppKey;

    std::unique_ptr<EiksKeyEventProcessor> m_eiksKeyEventProcessor;
};

TEST_F(EiksKeyEventProcessorTest, must_not_call_processKeyPressEvent_if_key_is_not_found)
{
    EXPECT_CALL(mMockIKeyConverter, secondPartyAppKeyToKeyUniqueId(mSecondPartyAppKey, _))
        .Times(1)
        .WillOnce(Return(false));
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyPressEvent(_)).Times(0);

    m_eiksKeyEventProcessor->processKeyPressEvent(mSecondPartyAppKey);
}

TEST_F(EiksKeyEventProcessorTest, must_call_processKeyPressEvent_if_key_found)
{
    EXPECT_CALL(mMockIKeyConverter, secondPartyAppKeyToKeyUniqueId(mSecondPartyAppKey, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(mKeyUniqueId), Return(true)));
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyPressEvent(mKeyUniqueId)).Times(1);

    m_eiksKeyEventProcessor->processKeyPressEvent(mSecondPartyAppKey);
}

TEST_F(EiksKeyEventProcessorTest, must_not_call_processKeyShortPressEvent_if_key_is_not_found)
{
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyShortPressEvent(_)).Times(0);

    m_eiksKeyEventProcessor->processKeyShortPressEvent(mSecondPartyAppKey);
}

TEST_F(EiksKeyEventProcessorTest, must_call_processKeyShortPressEvent_if_key_found)
{
    EXPECT_CALL(mMockIKeyConverter, secondPartyAppKeyToKeyUniqueId(mSecondPartyAppKey, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(mKeyUniqueId), Return(true)));
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyPressEvent(mKeyUniqueId)).Times(1);
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyShortPressEvent(mKeyUniqueId)).Times(1);

    m_eiksKeyEventProcessor->processKeyPressEvent(mSecondPartyAppKey);
    m_eiksKeyEventProcessor->processKeyShortPressEvent(mSecondPartyAppKey);
}

TEST_F(EiksKeyEventProcessorTest, must_not_call_processKeyLongPressEvent_if_key_is_not_found)
{
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyLongPressEvent(_)).Times(0);

    m_eiksKeyEventProcessor->processKeyLongPressEvent(mSecondPartyAppKey);
}

TEST_F(EiksKeyEventProcessorTest, must_call_processKeyLongPressEvent_if_key_found)
{
    EXPECT_CALL(mMockIKeyConverter, secondPartyAppKeyToKeyUniqueId(mSecondPartyAppKey, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(mKeyUniqueId), Return(true)));
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyPressEvent(mKeyUniqueId)).Times(1);
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyLongPressEvent(mKeyUniqueId)).Times(1);

    m_eiksKeyEventProcessor->processKeyPressEvent(mSecondPartyAppKey);
    m_eiksKeyEventProcessor->processKeyLongPressEvent(mSecondPartyAppKey);
}

TEST_F(EiksKeyEventProcessorTest, must_not_call_processKeyReleaseEvent_if_key_is_not_found)
{
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyReleaseEvent(_)).Times(0);

    m_eiksKeyEventProcessor->processKeyReleaseEvent(mSecondPartyAppKey);
}

TEST_F(EiksKeyEventProcessorTest, must_call_processKeyReleaseEvent_if_key_found)
{
    EXPECT_CALL(mMockIKeyConverter, secondPartyAppKeyToKeyUniqueId(mSecondPartyAppKey, _))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<1>(mKeyUniqueId), Return(true)));
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyPressEvent(mKeyUniqueId)).Times(1);
    EXPECT_CALL(mMockIKeyEventProcessor, processKeyReleaseEvent(mKeyUniqueId)).Times(1);

    m_eiksKeyEventProcessor->processKeyPressEvent(mSecondPartyAppKey);
    m_eiksKeyEventProcessor->processKeyReleaseEvent(mSecondPartyAppKey);
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
