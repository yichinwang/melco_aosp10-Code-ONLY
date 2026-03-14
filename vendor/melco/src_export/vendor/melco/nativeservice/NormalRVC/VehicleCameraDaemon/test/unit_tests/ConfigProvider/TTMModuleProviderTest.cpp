/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/TTMModuleProvider.h"

#include <Error.h>
#include <gtest/gtest.h>
#include <mock/mock_VehicleConfigReader.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace TTMModuleProvider {

class TTMModuleProviderTest : public ::testing::Test {
public:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
};

TEST_F(TTMModuleProviderTest, successReadingPresent)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_CAN_NODE_63, _))
        .WillOnce(DoAll(SetArgReferee<1>(BED_EXTENDER_PRESENT), Return(Error::ERR_SUCCESS)));

    ASSERT_TRUE(isTTMModuleAvailable(mConfigReader));
}

TEST_F(TTMModuleProviderTest, successReadingAbsent)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_CAN_NODE_63, _))
        .WillOnce(DoAll(SetArgReferee<1>(BED_EXTENDER_ABSENT), Return(Error::ERR_SUCCESS)));

    ASSERT_FALSE(isTTMModuleAvailable(mConfigReader));
}

TEST_F(TTMModuleProviderTest, failedReading)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_CAN_NODE_63, _)).WillOnce(Return(Error::ERR_FAILED));

    ASSERT_FALSE(isTTMModuleAvailable(mConfigReader));
}

}  // namespace TTMModuleProvider
}  // namespace com::mitsubishielectric::ahu::normalrvc
