#include "DtcManagerUtility.h"
#include "gtest/gtest.h"
#include "TestFlags.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace diagdaemon {

using namespace com::mitsubishielectric::ahu::common;

class DtcManagerUtilityTest : public ::testing::Test {
public:
    DtcManagerUtilityTest() {}

protected:
    void SetUp() override { dtcManagerUtility.initialize(); }

    void checkStates()
    {
        dtcManagerUtility.checkStates();
        DtcData::getInstance().mDtcTable[DTC_USB_MEDIA_HUB_OPEN_CIRCUIT_ID].mStatus =
            STATUS_NOT_TESTED;
        dtcManagerUtility.checkStates();
    }
    void sendNotifications() { dtcManagerUtility.sendNotifications(); }
    void getEvent(const std::vector<uint8_t>& data) { dtcManagerUtility.getEvent(data); }
    void disableNotification(const std::vector<uint8_t>& data)
    {
        dtcManagerUtility.disableNotification(data);
    }
    void copyHandlers(int status)
    {
        dtcManagerUtility.copySplashHandler(status);
        dtcManagerUtility.copyStartupHandler(status);
    }
    void touchScreenLockedHandler(int status)
    {
        dtcManagerUtility.touchScreenLockedHandler(status);
    }
    void usbMediaHubOpenCircuitHandler(int status)
    {
        dtcManagerUtility.usbMediaHubOpenCircuitHandler(status);
    }
    void usbMediaHubOverCurrentHandler(int status)
    {
        dtcManagerUtility.usbMediaHubOverCurrentHandler(status);
    }

private:
    DtcManagerUtility dtcManagerUtility;
};

TEST_F(DtcManagerUtilityTest, MRL_8014_UT_001) { checkStates(); }

TEST_F(DtcManagerUtilityTest, MRL_8014_UT_002) { sendNotifications(); }

TEST_F(DtcManagerUtilityTest, MRL_8014_UT_003)
{
    getEvent(std::vector<uint8_t>{0, 1, 2, 3});
    getEvent(std::vector<uint8_t>{149, 126, 0, DtcManagerUtility::GET_ONE_EVENT});
    getEvent(std::vector<uint8_t>{0, 126, 0, DtcManagerUtility::GET_ONE_EVENT});
    getEvent(std::vector<uint8_t>{10, 10, 10, DtcManagerUtility::GET_ALL_EVENTS});
}

TEST_F(DtcManagerUtilityTest, MRL_3571_UT_004)
{
    disableNotification(std::vector<uint8_t>{0});
    disableNotification(std::vector<uint8_t>{1});
    disableNotification(std::vector<uint8_t>{3});
}

TEST_F(DtcManagerUtilityTest, MRL_3571_UT_005)
{
    copyHandlers(0);
    copyHandlers(1);
}

TEST_F(DtcManagerUtilityTest, MRL_3066_UT_006)
{
    touchScreenLockedHandler(0);
    disableNotification(std::vector<uint8_t>{0});
    touchScreenLockedHandler(1);
}

TEST_F(DtcManagerUtilityTest, MRL_3066_UT_007)
{
    usbMediaHubOpenCircuitHandler(0);
    disableNotification(std::vector<uint8_t>{0});
    usbMediaHubOpenCircuitHandler(0);
}

TEST_F(DtcManagerUtilityTest, MRL_3066_UT_008)
{
    usbMediaHubOverCurrentHandler(0);
    disableNotification(std::vector<uint8_t>{1});
    usbMediaHubOverCurrentHandler(0);
}

TEST_F(DtcManagerUtilityTest, MRL_3066_UT_009)
{
    flags::set_dtc_manager_testflag(false);
    disableNotification(std::vector<uint8_t>{0});
    EXPECT_FALSE(DtcData::getInstance().mDisableNotification);
    EXPECT_TRUE(flags::get_dtc_manager_testflag());

    flags::set_dtc_manager_testflag(false);
    disableNotification(std::vector<uint8_t>{});
    EXPECT_FALSE(DtcData::getInstance().mDisableNotification);
    EXPECT_TRUE(flags::get_dtc_manager_testflag());

    flags::set_dtc_manager_testflag(false);
    disableNotification(std::vector<uint8_t>{1, 1});
    EXPECT_FALSE(DtcData::getInstance().mDisableNotification);
    EXPECT_TRUE(flags::get_dtc_manager_testflag());

    flags::set_dtc_manager_testflag(false);
    disableNotification(std::vector<uint8_t>{1});
    EXPECT_TRUE(DtcData::getInstance().mDisableNotification);
    EXPECT_TRUE(flags::get_dtc_manager_testflag());

    flags::set_dtc_manager_testflag(false);
    disableNotification(std::vector<uint8_t>{});
    EXPECT_TRUE(DtcData::getInstance().mDisableNotification);
    EXPECT_TRUE(flags::get_dtc_manager_testflag());

    flags::set_dtc_manager_testflag(false);
    disableNotification(std::vector<uint8_t>{0, 1});
    EXPECT_TRUE(DtcData::getInstance().mDisableNotification);
    EXPECT_TRUE(flags::get_dtc_manager_testflag());
}

TEST_F(DtcManagerUtilityTest, MRL_3066_UT_010)
{
    flags::set_dtc_manager_testflag(false);
    getEvent(std::vector<uint8_t>{0});
    EXPECT_TRUE(flags::get_dtc_manager_testflag());

    flags::set_dtc_manager_testflag(false);
    getEvent(std::vector<uint8_t>{0, 1});
    EXPECT_TRUE(flags::get_dtc_manager_testflag());

    flags::set_dtc_manager_testflag(false);
    getEvent(std::vector<uint8_t>{0, 1, 2});
    EXPECT_TRUE(flags::get_dtc_manager_testflag());

    flags::set_dtc_manager_testflag(false);
    getEvent(std::vector<uint8_t>{0, 1, 2, 2});
    EXPECT_TRUE(flags::get_dtc_manager_testflag());
}

}  // namespace diagdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
