/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LdtCommunicationRestartHandler.h"
#include "MockLdtControl.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::InSequence;
using testing::NiceMock;

class LdtCommunicationRestartHandlerTest : public testing::Test {
public:
    LdtCommunicationRestartHandlerTest()
        : mLdtCommunicationRestartHandler{mMockLdtControl}
    {
    }

    NiceMock<MockLdtControl> mMockLdtControl;
    LdtCommunicationRestartHandler mLdtCommunicationRestartHandler;
};

TEST_F(LdtCommunicationRestartHandlerTest, trigger_all_destructors_for_different_memory_types)
{
    std::make_unique<LdtCommunicationRestartHandler>(mMockLdtControl);
}

TEST_F(LdtCommunicationRestartHandlerTest, must_stop_ldt_communication_if_restart_requested)
{
    EXPECT_CALL(mMockLdtControl, cyclicDataReceiveStopNotify());
    mLdtCommunicationRestartHandler.restartCommunicationWithLdt();
}

TEST_F(LdtCommunicationRestartHandlerTest, must_start_ldt_communication_if_restart_requested)
{
    EXPECT_CALL(mMockLdtControl, cyclicDataReceiveRequest());
    mLdtCommunicationRestartHandler.restartCommunicationWithLdt();
}

TEST_F(LdtCommunicationRestartHandlerTest,
       must_handle_next_request_if_current_request_is_in_progress)
{
    {
        InSequence seq;
        EXPECT_CALL(mMockLdtControl, cyclicDataReceiveStopNotify());
        EXPECT_CALL(mMockLdtControl, cyclicDataReceiveRequest());

        EXPECT_CALL(mMockLdtControl, cyclicDataReceiveStopNotify());
        EXPECT_CALL(mMockLdtControl, cyclicDataReceiveRequest());
    }

    mLdtCommunicationRestartHandler.restartCommunicationWithLdt();
    mLdtCommunicationRestartHandler.restartCommunicationWithLdt();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
