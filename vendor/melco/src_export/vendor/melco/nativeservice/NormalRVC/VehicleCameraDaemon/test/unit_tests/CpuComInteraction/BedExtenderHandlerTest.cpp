/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "CpuComInteraction/BedExtenderHandler.h"
#include "Camera/CameraControl/MockICameraActor.h"
#include <gtest/gtest.h>
#include <vector>

using ::testing::_;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
std::vector<uint8_t> PAYLOAD(BED_EXTENDER_NOTIFICATION_DATA_SIZE, 0x00);
}  // namespace

class BedExtenderHandlerTest : public ::testing::Test {
protected:
    void SetUp() override { ASSERT_TRUE(mBedExtenderActor); }
    std::shared_ptr<MockICameraActor> mBedExtenderActor{new MockICameraActor};
    BedExtenderHandler mBedExtenderHandler{mBedExtenderActor};
};

TEST_F(BedExtenderHandlerTest, get_command_test)
{
    EXPECT_EQ(mBedExtenderHandler.getCommand(), BED_EXTENDER_NOTIFICATION);
}

TEST_F(BedExtenderHandlerTest, get_request_command_test)
{
    EXPECT_EQ(mBedExtenderHandler.getRequestCommand(), BED_EXTENDER_REQUEST);
}

TEST_F(BedExtenderHandlerTest, empty_payload_test)
{
    EXPECT_CALL(*mBedExtenderActor, enable()).Times(0);
    EXPECT_CALL(*mBedExtenderActor, disable()).Times(0);
    ASSERT_FALSE(mBedExtenderHandler.process({}));  // empty payload
}

TEST_F(BedExtenderHandlerTest, payload_BED_EXTENDER_STS_active_test)
{
    EXPECT_CALL(*mBedExtenderActor, enable()).Times(1);
    PAYLOAD[BED_EXTENDER_FAIL_STS] = BED_EXTENDER_FAIL_NOT_PRESENT;
    PAYLOAD[BED_EXTENDER_STS] = BED_EXTENDER_ACTIVE;
    PAYLOAD[INCOMPLETE_BED_EXTENDER_STATUS] = INCOMPLETE_BED_EXTENDER_FALSE;
    ASSERT_TRUE(mBedExtenderHandler.process(PAYLOAD));
}

TEST_F(BedExtenderHandlerTest, payload_INCOMPLETE_BED_EXTENDER_STATUS_true_test)
{
    EXPECT_CALL(*mBedExtenderActor, enable()).Times(1);
    PAYLOAD[BED_EXTENDER_FAIL_STS] = BED_EXTENDER_FAIL_NOT_PRESENT;
    PAYLOAD[BED_EXTENDER_STS] = BED_EXTENDER_NOT_ACTIVE;
    PAYLOAD[INCOMPLETE_BED_EXTENDER_STATUS] = INCOMPLETE_BED_EXTENDER_TRUE;
    ASSERT_TRUE(mBedExtenderHandler.process(PAYLOAD));
}

TEST_F(BedExtenderHandlerTest, payload_BED_EXTENDER_FAIL_STS_present_test)
{
    EXPECT_CALL(*mBedExtenderActor, enable()).Times(0);
    EXPECT_CALL(*mBedExtenderActor, disable()).Times(0);
    PAYLOAD[BED_EXTENDER_FAIL_STS] = BED_EXTENDER_FAIL_PRESENT;
    PAYLOAD[BED_EXTENDER_STS] = BED_EXTENDER_NOT_ACTIVE;
    PAYLOAD[INCOMPLETE_BED_EXTENDER_STATUS] = INCOMPLETE_BED_EXTENDER_TRUE;
    ASSERT_TRUE(mBedExtenderHandler.process(PAYLOAD));
}

TEST_F(BedExtenderHandlerTest, payload_bed_extender_is_not_available_test)
{
    EXPECT_CALL(*mBedExtenderActor, disable()).Times(1);
    PAYLOAD[BED_EXTENDER_FAIL_STS] = BED_EXTENDER_FAIL_NOT_PRESENT;
    PAYLOAD[BED_EXTENDER_STS] = BED_EXTENDER_NOT_ACTIVE;
    PAYLOAD[INCOMPLETE_BED_EXTENDER_STATUS] = INCOMPLETE_BED_EXTENDER_FALSE;
    ASSERT_TRUE(mBedExtenderHandler.process(PAYLOAD));
}

TEST_F(BedExtenderHandlerTest, payload_fail_present_with_active_test)
{
    EXPECT_CALL(*mBedExtenderActor, enable()).Times(0);
    EXPECT_CALL(*mBedExtenderActor, disable()).Times(0);
    PAYLOAD[BED_EXTENDER_FAIL_STS] = BED_EXTENDER_FAIL_PRESENT;
    PAYLOAD[BED_EXTENDER_STS] = BED_EXTENDER_ACTIVE;
    PAYLOAD[INCOMPLETE_BED_EXTENDER_STATUS] = INCOMPLETE_BED_EXTENDER_FALSE;
    ASSERT_TRUE(mBedExtenderHandler.process(PAYLOAD));
}

TEST_F(BedExtenderHandlerTest, payload_data_is_wrong_test)
{
    EXPECT_CALL(*mBedExtenderActor, enable()).Times(0);
    EXPECT_CALL(*mBedExtenderActor, disable()).Times(0);
    PAYLOAD[BED_EXTENDER_FAIL_STS] = BED_EXTENDER_FAIL_NOT_PRESENT;
    PAYLOAD[BED_EXTENDER_STS] = 2;
    PAYLOAD[INCOMPLETE_BED_EXTENDER_STATUS] = 3;
    ASSERT_FALSE(mBedExtenderHandler.process(PAYLOAD));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
