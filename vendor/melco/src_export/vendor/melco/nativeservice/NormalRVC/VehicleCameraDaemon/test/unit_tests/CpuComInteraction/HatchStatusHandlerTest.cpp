/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/HatchStatusHandler.h"
#include "HatchStatus/MockIHatchStatusInternalListener.h"

#include <gtest/gtest.h>

#include <vector>

using std::vector;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const vector<uint8_t> WRONG_HATCH_STATUS_PAYLOAD{0x0F};
const vector<uint8_t> HATCH_CLOSED_PAYLOAD{HATCH_CLOSED};
const vector<uint8_t> HATCH_OPENED_PAYLOAD{HATCH_OPENED};
}  // namespace

using testing::_;

class HatchStatusHandlerTest : public ::testing::Test {
public:
    HatchStatusHandlerTest() { mHatchStatusHandler.addListener(mHatchStatusListener); }

protected:
    bool mHatchOpenedStatus{false};
    MockIHatchStatusInternalListener mHatchStatusListener;
    HatchStatusHandler mHatchStatusHandler;
};

TEST_F(HatchStatusHandlerTest, get_command_test)
{
    EXPECT_EQ(mHatchStatusHandler.getCommand(), HATCH_STATUS_NOTIFICATION);
}

TEST_F(HatchStatusHandlerTest, get_request_command_test)
{
    EXPECT_EQ(mHatchStatusHandler.getRequestCommand(), HATCH_STATUS_REQUEST);
}

TEST_F(HatchStatusHandlerTest, empty_payload_test)
{
    EXPECT_TRUE(mHatchStatusHandler.process(HATCH_OPENED_PAYLOAD));  // precondition

    EXPECT_CALL(mHatchStatusListener, onHatchStatusChanged(_)).Times(0);
    EXPECT_FALSE(mHatchStatusHandler.process({}));  // empty payload

    EXPECT_TRUE(mHatchStatusHandler.getHatchOpenedStatus(mHatchOpenedStatus));
    EXPECT_TRUE(mHatchOpenedStatus);
}

TEST_F(HatchStatusHandlerTest, same_hatch_opened_payload_test)
{
    mHatchStatusHandler.process(HATCH_CLOSED_PAYLOAD);  // precondition

    EXPECT_CALL(mHatchStatusListener, onHatchStatusChanged(true)).Times(1);
    EXPECT_TRUE(mHatchStatusHandler.process(HATCH_OPENED_PAYLOAD));
    EXPECT_TRUE(mHatchStatusHandler.process(HATCH_OPENED_PAYLOAD));

    EXPECT_TRUE(mHatchStatusHandler.getHatchOpenedStatus(mHatchOpenedStatus));
    EXPECT_TRUE(mHatchOpenedStatus);
}

TEST_F(HatchStatusHandlerTest, same_hatch_closed_payload_test)
{
    mHatchStatusHandler.process(HATCH_OPENED_PAYLOAD);  // precondition

    EXPECT_CALL(mHatchStatusListener, onHatchStatusChanged(false)).Times(1);

    EXPECT_TRUE(mHatchStatusHandler.process(HATCH_CLOSED_PAYLOAD));
    EXPECT_TRUE(mHatchStatusHandler.process(HATCH_CLOSED_PAYLOAD));

    EXPECT_TRUE(mHatchStatusHandler.getHatchOpenedStatus(mHatchOpenedStatus));
    EXPECT_FALSE(mHatchOpenedStatus);
}

TEST_F(HatchStatusHandlerTest, wrong_hatch_status_test)
{
    EXPECT_TRUE(mHatchStatusHandler.process(HATCH_OPENED_PAYLOAD));  // precondition

    EXPECT_CALL(mHatchStatusListener, onHatchStatusChanged(_)).Times(0);
    EXPECT_FALSE(mHatchStatusHandler.process(WRONG_HATCH_STATUS_PAYLOAD));

    EXPECT_FALSE(mHatchStatusHandler.getHatchOpenedStatus(mHatchOpenedStatus));
    EXPECT_FALSE(mHatchOpenedStatus);
}

TEST_F(HatchStatusHandlerTest, hatch_closed_test)
{
    EXPECT_TRUE(mHatchStatusHandler.process(HATCH_OPENED_PAYLOAD));  // precondition

    EXPECT_CALL(mHatchStatusListener, onHatchStatusChanged(false)).Times(1);
    EXPECT_TRUE(mHatchStatusHandler.process(HATCH_CLOSED_PAYLOAD));

    EXPECT_TRUE(mHatchStatusHandler.getHatchOpenedStatus(mHatchOpenedStatus));
    EXPECT_FALSE(mHatchOpenedStatus);
}

TEST_F(HatchStatusHandlerTest, hatch_open_test)
{
    EXPECT_TRUE(mHatchStatusHandler.process(HATCH_CLOSED_PAYLOAD));  // precondition

    EXPECT_CALL(mHatchStatusListener, onHatchStatusChanged(true)).Times(1);
    EXPECT_TRUE(mHatchStatusHandler.process(HATCH_OPENED_PAYLOAD));

    EXPECT_TRUE(mHatchStatusHandler.getHatchOpenedStatus(mHatchOpenedStatus));
    EXPECT_TRUE(mHatchOpenedStatus);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
