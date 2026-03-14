/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VpdHmiSubscription.h"
#include "IEventReceiverMock.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::_;
using ::testing::StrictMock;
using ::testing::Test;

namespace vpdcommon = com::mitsubishielectric::ahu::vehiclepwrmgr::common;

class VpdHmiSubscriptionTest : public Test {
public:
    VpdHmiSubscriptionTest()
        : mVpdHmiSubscription{mEventReceiverMock}
    {
    }

protected:
    ~VpdHmiSubscriptionTest() override;

    StrictMock<IEventReceiverMock> mEventReceiverMock;

    VpdHmiSubscription mVpdHmiSubscription;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
VpdHmiSubscriptionTest::~VpdHmiSubscriptionTest(){};

TEST_F(VpdHmiSubscriptionTest, trigger_all_destructors)
{
    auto vpdHmiSubscription{std::make_unique<VpdHmiSubscription>(mEventReceiverMock)};
}

TEST_F(VpdHmiSubscriptionTest,
       must_call_onEventReceived_with_vpsReady_param_on_HmiEventVpsReady_event)
{
    EXPECT_CALL(mEventReceiverMock, onEventReceived(common::InBootdEvent::vpsReady)).Times(1);

    mVpdHmiSubscription.onHMIEvent(vpdcommon::EHmiEvent::HmiEventVpsReady);
}

TEST_F(VpdHmiSubscriptionTest,
       must_call_onEventReceived_with_endEarlyHmi_param_on_EndEarlyHmi_event)
{
    EXPECT_CALL(mEventReceiverMock, onEventReceived(common::InBootdEvent::endEarlyHmi)).Times(1);

    mVpdHmiSubscription.onHMIEvent(vpdcommon::EHmiEvent::EndEarlyHmi);
}

TEST_F(
    VpdHmiSubscriptionTest,
    must_call_onEventReceived_with_forcedCompletionEarlyServices_param_on_ForcedCompletionEarlyServices_event)
{
    EXPECT_CALL(mEventReceiverMock,
                onEventReceived(common::InBootdEvent::forcedCompletionEarlyServices))
        .Times(1);

    mVpdHmiSubscription.onHMIEvent(vpdcommon::EHmiEvent::ForcedCompletionEarlyServices);
}

TEST_F(VpdHmiSubscriptionTest, must_not_call_onEventReceived_on_invalid_event)
{
    const auto invalidEvent = vpdcommon::EHmiEvent(10);
    mVpdHmiSubscription.onHMIEvent(invalidEvent);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
