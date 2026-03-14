/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/RvcZoomPresentProvider.h"

#include <mock/mock_VehicleConfigReader.h>

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const std::string PROXI_RVC_ZOOM_PRESENT{"PNET_PROXI_RVC_ZOOM_PRESENT"};
const uint8_t PRESENT_VALUE{1};
}  // namespace

class RvcZoomPresentProviderTest : public ::testing::Test {
public:
    RvcZoomPresentProviderTest()
        : mConfigReader{}
        , mProvider{std::make_unique<RvcZoomPresentProvider>(mConfigReader)}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<RvcZoomPresentProvider> mProvider;
};

TEST_F(RvcZoomPresentProviderTest, returnIsZoomPresent)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_RVC_ZOOM_PRESENT, _))
        .WillOnce(DoAll(SetArgReferee<1>(PRESENT_VALUE), Return(Error::ERR_SUCCESS)));
    ASSERT_TRUE(mProvider->receiveParameter());
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
