/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetResponseHandler.h"

#include "MockIChangeMessageSenderListener.h"
#include "MockIChangeMessageSenderSubscription.h"
#include "MockISettingChangeResponseSubscription.h"
#include "MockISignalChangeResponseListener.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::_;
using ::testing::Mock;
using ::testing::NiceMock;
using ::testing::Ref;

class SetResponseHandlerTest : public ::testing::Test {
protected:
    SetResponseHandlerTest()
        : mSetResponseHandler{
              mMockChangeMessageSenderSubscription, mMockChangeMessageSenderListener,
              mMockSettingChangeResponseSubscription, mMockSignalChangeResponseListener}
    {
    }
    ~SetResponseHandlerTest() override;

    NiceMock<MockIChangeMessageSenderSubscription> mMockChangeMessageSenderSubscription;
    NiceMock<MockIChangeMessageSenderListener> mMockChangeMessageSenderListener;
    NiceMock<MockISettingChangeResponseSubscription> mMockSettingChangeResponseSubscription;
    NiceMock<MockISignalChangeResponseListener> mMockSignalChangeResponseListener;

    SetResponseHandler mSetResponseHandler;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
SetResponseHandlerTest::~SetResponseHandlerTest(){};

TEST_F(SetResponseHandlerTest, must_subscribe_for_sent_Set_Request_messages_in_ctor)
{
    EXPECT_CALL(mMockChangeMessageSenderSubscription,
                subscribe(Ref(mMockChangeMessageSenderListener)))
        .Times(1);

    SetResponseHandler setResponseHandler{
        mMockChangeMessageSenderSubscription, mMockChangeMessageSenderListener,
        mMockSettingChangeResponseSubscription, mMockSignalChangeResponseListener};
}

TEST_F(SetResponseHandlerTest, must_unsubscribe_for_sent_Set_Request_messages_in_dtor)
{
    EXPECT_CALL(mMockChangeMessageSenderSubscription,
                unsubscribe(Ref(mMockChangeMessageSenderListener)))
        .Times(1);
    {
        SetResponseHandler setResponseHandler{
            mMockChangeMessageSenderSubscription, mMockChangeMessageSenderListener,
            mMockSettingChangeResponseSubscription, mMockSignalChangeResponseListener};
    }
    Mock::VerifyAndClearExpectations(&mMockChangeMessageSenderSubscription);
}

TEST_F(SetResponseHandlerTest, must_subscribe_for_response_to_sent_Set_Request_messages_in_ctor)
{
    EXPECT_CALL(mMockSettingChangeResponseSubscription,
                subscribe(&mMockSignalChangeResponseListener))
        .Times(1);

    SetResponseHandler setResponseHandler{
        mMockChangeMessageSenderSubscription, mMockChangeMessageSenderListener,
        mMockSettingChangeResponseSubscription, mMockSignalChangeResponseListener};
}

TEST_F(SetResponseHandlerTest, must_unsubscribe_for_response_to_sent_Set_Request_messages_in_dtor)
{
    EXPECT_CALL(mMockSettingChangeResponseSubscription,
                unsubscribe(&mMockSignalChangeResponseListener))
        .Times(1);
    {
        SetResponseHandler setResponseHandler{
            mMockChangeMessageSenderSubscription, mMockChangeMessageSenderListener,
            mMockSettingChangeResponseSubscription, mMockSignalChangeResponseListener};
    }
    Mock::VerifyAndClearExpectations(&mMockSettingChangeResponseSubscription);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
