/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ClientCreator.h"

#include "IVpdHmiSubscriptionMock.h"
#include "NativeClientMock.h"
#include "VpdClient/VpdClient.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::StrictMock;
namespace vpdlib = com::mitsubishielectric::ahu::vehiclepwrmgr::lib;

class VpdClientTest : public ::testing::Test {
protected:
    ~VpdClientTest() override;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
VpdClientTest::~VpdClientTest(){};

TEST_F(VpdClientTest,
       VpdClient_constructor_should_call_subscribeToVpd_methods_if_NativeClient_is_valid)
{
    NiceMock<NativeClientMock> mNativeClientMock;
    NiceMock<IVpdHmiSubscriptionMock> mVpdHmiSubscriptionMock;
    EXPECT_CALL(mVpdHmiSubscriptionMock, subscribeToVpd(&mNativeClientMock));
    VpdClient mVpdClient{&mNativeClientMock, mVpdHmiSubscriptionMock};
}

TEST_F(VpdClientTest,
       VpdClient_constructor_should_not_call_any_subscribers_if_NativeClient_is_null_pointer)
{
    StrictMock<NativeClientMock>* mNullNativeClientMock = nullptr;
    StrictMock<IVpdHmiSubscriptionMock> mVpdHmiSubscriptionMock;

    VpdClient mVpdClient{mNullNativeClientMock, mVpdHmiSubscriptionMock};
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
