/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowTransparentScreenViaSurfaceflinger.h"

#include "MockIBootdStateMachine.h"
#include "MockIEarlyHmiNotificationSender.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::ReturnRef;
using ::testing::StrEq;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

class ShowTransparentScreenViaSurfaceflingerTest : public ::testing::Test {
public:
    ShowTransparentScreenViaSurfaceflingerTest()
        : mShowTransparentScreenViaSurfaceflinger{mMockIBootdStateMachine,
                                                  mMockIEarlyHmiNotificationSender}
    {
    }
    ~ShowTransparentScreenViaSurfaceflingerTest() override;

    NiceMock<MockIBootdStateMachine> mMockIBootdStateMachine;
    NiceMock<MockIEarlyHmiNotificationSender> mMockIEarlyHmiNotificationSender;

    ShowTransparentScreenViaSurfaceflinger mShowTransparentScreenViaSurfaceflinger;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
ShowTransparentScreenViaSurfaceflingerTest::~ShowTransparentScreenViaSurfaceflingerTest() {}

TEST_F(ShowTransparentScreenViaSurfaceflingerTest, the_state_must_return_its_state_name)
{
    char expectedStateName[] = "ShowTransparentScreenViaSurfaceflinger";
    EXPECT_THAT(mShowTransparentScreenViaSurfaceflinger.getName(), StrEq(expectedStateName));
}

TEST_F(ShowTransparentScreenViaSurfaceflingerTest,
       must_call_displayTouchViaSurfaceflinger_in_onEnter_method)
{
    EXPECT_CALL(mMockIEarlyHmiNotificationSender, displayTouchViaSurfaceflinger()).Times(1);
    mShowTransparentScreenViaSurfaceflinger.onEnter();
}

TEST_F(ShowTransparentScreenViaSurfaceflingerTest,
       must_switch_to_ShowDiViaSurfacefligner_state_rvcCancelation)
{
    EXPECT_CALL(mMockIBootdStateMachine, setState(BootdStateId::ShowDiViaSurfaceflinger)).Times(1);
    mShowTransparentScreenViaSurfaceflinger.rvcCancelation();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
