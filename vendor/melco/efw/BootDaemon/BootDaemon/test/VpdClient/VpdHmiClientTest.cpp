/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VpdHmiClient.h"
#include "IBootDaemonCallbackMock.h"
#include "NativeClientMock.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::_;
using ::testing::StrictMock;
using ::testing::Test;

class VpdHmiClientTest : public Test {
public:
    VpdHmiClientTest()
        : mVpdHmiClient{mVpdHmiSubscriptionMock}
        , mVpdHmiClientWitInvalidNativeClient{mVpdHmiSubscriptionMock}
    {
    }

protected:
    ~VpdHmiClientTest() override;

    StrictMock<NativeClientMock> mNativeClientMock;
    StrictMock<IBootDaemonCallbackMock> mVpdHmiSubscriptionMock;

    VpdHmiClient mVpdHmiClient;
    VpdHmiClient mVpdHmiClientWitInvalidNativeClient;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
VpdHmiClientTest::~VpdHmiClientTest(){};

TEST_F(VpdHmiClientTest, trigger_all_destructors)
{
    auto vpdHmiClient{std::make_unique<VpdHmiClient>(mVpdHmiSubscriptionMock)};
}

TEST_F(VpdHmiClientTest,
       must_call_subscribeBootdHmiClient_in_subscribeToVpd_if_nativeClient_is_valid)
{
    EXPECT_CALL(mNativeClientMock, subscribeBootdHmiClient(&mVpdHmiSubscriptionMock)).Times(1);

    mVpdHmiClient.subscribeToVpd(&mNativeClientMock);
}

TEST_F(VpdHmiClientTest,
       must_not_call_subscribeBootdHmiClient_in_subscribeToVpd_if_nativeClient_is_invalid)
{
    mVpdHmiClient.subscribeToVpd(nullptr);
}

TEST_F(VpdHmiClientTest, must_call_handOffResponsibility_method_if_nativeClient_is_valid)
{
    EXPECT_CALL(mNativeClientMock, subscribeBootdHmiClient(&mVpdHmiSubscriptionMock)).Times(1);
    EXPECT_CALL(mNativeClientMock, handOffResponsibility()).Times(1);

    mVpdHmiClient.subscribeToVpd(&mNativeClientMock);
    mVpdHmiClient.handOffResponsibility();
}

TEST_F(VpdHmiClientTest, must_not_call_handOffResponsibility_method_nativeClient_is_invalid)
{
    mVpdHmiClientWitInvalidNativeClient.handOffResponsibility();
}

TEST_F(VpdHmiClientTest,
       must_call_handOffResponsibilityStartupAnimationDisplayed_method_if_nativeClient_is_valid)
{
    EXPECT_CALL(mNativeClientMock, subscribeBootdHmiClient(&mVpdHmiSubscriptionMock)).Times(1);
    EXPECT_CALL(mNativeClientMock, handOffResponsibilityStartupAnimationDisplayed()).Times(1);

    mVpdHmiClient.subscribeToVpd(&mNativeClientMock);
    mVpdHmiClient.handOffResponsibilityStartupAnimationDisplayed();
}

TEST_F(VpdHmiClientTest,
       must_not_call_handOffResponsibilityStartupAnimationDisplayed_method_nativeClient_is_invalid)
{
    mVpdHmiClientWitInvalidNativeClient.handOffResponsibilityStartupAnimationDisplayed();
}

TEST_F(
    VpdHmiClientTest,
    must_call_handOffResponsibilityStartupAnimationAndDiDisplayed_method_if_nativeClient_is_valid)
{
    EXPECT_CALL(mNativeClientMock, subscribeBootdHmiClient(_)).Times(1);
    EXPECT_CALL(mNativeClientMock, handOffResponsibilityStartupAnimationAndDiDisplayed()).Times(1);

    mVpdHmiClient.subscribeToVpd(&mNativeClientMock);
    mVpdHmiClient.handOffResponsibilityStartupAnimationAndDiDisplayed();
}

TEST_F(
    VpdHmiClientTest,
    must_not_call_handOffResponsibilityStartupAnimationAndDiDisplayed_method_nativeClient_is_invalid)
{
    mVpdHmiClientWitInvalidNativeClient.handOffResponsibilityStartupAnimationAndDiDisplayed();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
