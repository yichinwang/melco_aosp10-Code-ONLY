/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/CameraTypeProvider.h"
#include "ConfigProvider/Config.h"
#include "ConfigProvider/MockIConfigProvider.h"
#include "ConfigProvider/MockIMeVehicleLineProvider.h"
#include "ConfigProvider/MockIVehicleLineIDProvider.h"

#include <Error.h>
#include <gtest/gtest.h>
#include <mock/mock_VehicleConfigReader.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using ::testing::_;
using ::testing::AnyNumber;
using ::testing::Return;
using ::testing::SetArgReferee;

using common::Error;

namespace {
const uint8_t CAMERA_PRESENT{1};
const uint8_t CAMERA_ABSENT{0};
const uint8_t DGTL_RVC_DIGITAL{1};
const uint8_t DGTL_RVC_ANALOG{0};
const uint8_t FULL_CENTRAL_VISION_PROCESSING_PRESENT{1};
const uint8_t FULL_CENTRAL_VISION_PROCESSING_ABSENT{0};
const uint8_t CVPM_PRESENT{1};
const uint8_t RVCM_ABSENT{0};
const uint8_t CHMSL_PRESENT{1};
const uint8_t SVC_ABSENT{0};

const uint8_t TRAILER_HITCH_ASSIST_PRESENT{1};
const uint8_t TRAILER_REVERSE_STEERING_PRESENT{1};
const uint8_t TRAILER_REVERSE_STEERING_ABSENT{0};
const uint8_t CAN_NODE_24_PRESENT{1};
const uint8_t TRAILER_HITCH_ASSIST_ABSENT{0};

const std::string PROXI_CVPAM_PRESENCE{"PROXI_CVPAM_PRESENCE"};
const std::string PROXI_CAN_NODE_81{"PROXI_CAN_NODE_81"};
const std::string PROXI_CAN_NODE_24{"PROXI_CAN_NODE_24"};
const std::string PROXI_REAR_VIEW_CAMERA{"PROXI_REAR_VIEW_CAMERA"};
const std::string PROXI_SURROUND_VIEW_CAMERA{"PROXI_SURROUND_VIEW_CAMERA"};
const std::string PROXI_FORWARD_FACING_CAMERA{"PROXI_FORWARD_FACING_CAMERA"};

// SR22 carlines
const std::string PNET_PROXI_REAR_CAMERA_PRESENT{"PNET_PROXI_REAR_CAMERA_PRESENT"};
const std::string PNET_PROXI_REAR_VIEW_CAMERA{"PNET_PROXI_REAR_VIEW_CAMERA"};
const std::string PNET_PROXI_DGTL_RVC_PRSNT{
    "PNET_PROXI_DGTL_RVC_PRSNT_DIGITAL_REAR_VIEW_CAMERA_PRESENT"};
const std::string PNET_PROXI_FULL_CENTRAL_VISION{
    "PNET_PROXI_FULL_CENTRAL_VISION_PROCESSING_PRESENT"};
const std::string PNET_PROXI_CVPM{"PNET_PROXI_CVPM"};
const std::string PNET_PROXI_CHMSL_CAMERA{"PNET_PROXI_CHMSL_CAMERA"};

// SR23 carlines
const std::string PROXI_TRAILER_HITCH_ASSIST_PRESENCE{"PROXI_TRAILER_HITCH_ASSIST_PRESENCE"};

// SR24 carlines
const std::string PROXI_TRAILER_REVERSE_STEERING_PRESENCE{
    "PROXI_TRAILER_REVERSE_STEERING_PRESENCE"};

}  // namespace

class CameraTypeProviderTest : public ::testing::Test {
public:
    MockIVehicleLineIDProvider mVehicleLineIDProvider;
    MockIMeVehicleLineProvider mMeVehicleLineProvider;
    vehicleconfig::mock_VehicleConfigReader mVehicleConfigReader;
    MockIConfigProvider<bool> mTrscmProvider;
};

TEST_F(CameraTypeProviderTest, errFailedWhileConfigReadingFailed)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineID::VL_WL)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(false));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(Return(Error::ERR_FAILED));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_NOCAM);
}

TEST_F(CameraTypeProviderTest, detectDigitalRearViewCameraWl)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineID::VL_WL)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(false));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_DRVC);
}

TEST_F(CameraTypeProviderTest, detectForwardFacingCamera)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineID::VL_WL)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(false));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_CVPAM_PRESENCE, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_SURROUND_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_FORWARD_FACING_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_FFC);
}

TEST_F(CameraTypeProviderTest, detectNoCamWl)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineID::VL_WL)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(false));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_CVPAM_PRESENCE, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_SURROUND_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_FORWARD_FACING_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_NOCAM);
}

TEST_F(CameraTypeProviderTest, UndefinedCarlineOnCameraPresent)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineID::VL_INVALID)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(false));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_CAN_NODE_81, _)).Times(0);

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_NOCAM);
}

TEST_F(CameraTypeProviderTest, UndefinedCarlineOnCameraAbsent)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineID::VL_INVALID)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(false));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_CAN_NODE_81, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_NOCAM);
}

TEST_F(CameraTypeProviderTest, UndefinedCarlineOnCameraPresentNodePresent)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineID::VL_INVALID)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(false));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_CAN_NODE_81, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_SURROUND_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_FORWARD_FACING_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_NOCAM);
}

TEST_F(CameraTypeProviderTest, UndefinedCarlineAllPresent)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineID::VL_INVALID)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(false));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_CAN_NODE_81, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_SURROUND_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_FORWARD_FACING_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_NOCAM);
}

TEST_F(CameraTypeProviderTest, detectARVC_DS)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_DS)));

    EXPECT_CALL(mMeVehicleLineProvider, getMeVehicleLineID())
        .WillRepeatedly(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_DS)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(true));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_DGTL_RVC_PRSNT, _))
        .WillOnce(DoAll(SetArgReferee<1>(DGTL_RVC_ANALOG), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_ARVC);
}

TEST_F(CameraTypeProviderTest, detectARVC_HDCC)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_D2)));

    EXPECT_CALL(mMeVehicleLineProvider, getMeVehicleLineID())
        .WillRepeatedly(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_D2)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(true));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_DGTL_RVC_PRSNT, _))
        .WillOnce(DoAll(SetArgReferee<1>(DGTL_RVC_ANALOG), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_ARVC);
}

TEST_F(CameraTypeProviderTest, detectDRVC_HDCC_DJ)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_DJ)));

    EXPECT_CALL(mMeVehicleLineProvider, getMeVehicleLineID())
        .WillRepeatedly(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_DJ)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(true));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_REAR_VIEW_CAMERA, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_DGTL_RVC_PRSNT, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(DGTL_RVC_DIGITAL), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_DRVC);
}

TEST_F(CameraTypeProviderTest, detectDRVC_DT)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_DT)));

    EXPECT_CALL(mMeVehicleLineProvider, getMeVehicleLineID())
        .WillRepeatedly(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_DT)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(true));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_DRVC);
}

TEST_F(CameraTypeProviderTest, detectTRSC_RVCM_DT)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_DT)));

    EXPECT_CALL(mMeVehicleLineProvider, getMeVehicleLineID())
        .WillRepeatedly(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_DT)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(true));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(true));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_TRSC_RVCM);
}

TEST_F(CameraTypeProviderTest, detectDRVC_HDCC_D2)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_D2)));

    EXPECT_CALL(mMeVehicleLineProvider, getMeVehicleLineID())
        .WillRepeatedly(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_D2)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(true));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_REAR_VIEW_CAMERA, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_DGTL_RVC_PRSNT, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(DGTL_RVC_DIGITAL), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_DRVC);
}

TEST_F(CameraTypeProviderTest, detectSVC_HDCC_DJ)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_DJ)));

    EXPECT_CALL(mMeVehicleLineProvider, getMeVehicleLineID())
        .WillRepeatedly(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_DJ)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(true));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_REAR_VIEW_CAMERA, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_DGTL_RVC_PRSNT, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(DGTL_RVC_DIGITAL), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CVPM, _))
        .WillOnce(DoAll(SetArgReferee<1>(CVPM_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_FULL_CENTRAL_VISION, _))
        .WillOnce(DoAll(SetArgReferee<1>(FULL_CENTRAL_VISION_PROCESSING_PRESENT),
                        Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_SVC);
}

TEST_F(CameraTypeProviderTest, detectSVC_DT)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_DT)));

    EXPECT_CALL(mMeVehicleLineProvider, getMeVehicleLineID())
        .WillRepeatedly(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_DT)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(true));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CVPM, _))
        .WillOnce(DoAll(SetArgReferee<1>(CVPM_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_FULL_CENTRAL_VISION, _))
        .WillOnce(DoAll(SetArgReferee<1>(FULL_CENTRAL_VISION_PROCESSING_PRESENT),
                        Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_SVC);
}

TEST_F(CameraTypeProviderTest, detectTRSC_CVPM_DT)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_DT)));

    EXPECT_CALL(mMeVehicleLineProvider, getMeVehicleLineID())
        .WillRepeatedly(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_DT)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(true));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CVPM, _))
        .WillOnce(DoAll(SetArgReferee<1>(CVPM_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_FULL_CENTRAL_VISION, _))
        .WillOnce(DoAll(SetArgReferee<1>(FULL_CENTRAL_VISION_PROCESSING_PRESENT),
                        Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(true));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_TRSC_CVPM);
}

TEST_F(CameraTypeProviderTest, detectSVC_HDCC_D2)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_D2)));

    EXPECT_CALL(mMeVehicleLineProvider, getMeVehicleLineID())
        .WillRepeatedly(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_DT)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(true));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_REAR_VIEW_CAMERA, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_DGTL_RVC_PRSNT, _))
        .WillOnce(DoAll(SetArgReferee<1>(DGTL_RVC_DIGITAL), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CVPM, _))
        .WillOnce(DoAll(SetArgReferee<1>(CVPM_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_FULL_CENTRAL_VISION, _))
        .WillOnce(DoAll(SetArgReferee<1>(FULL_CENTRAL_VISION_PROCESSING_PRESENT),
                        Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_SVC);
}

TEST_F(CameraTypeProviderTest, detectARVC_RU)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_RU)));

    EXPECT_CALL(mMeVehicleLineProvider, getMeVehicleLineID())
        .WillRepeatedly(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_RU)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(true));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_ARVC);
}

TEST_F(CameraTypeProviderTest, detectDRVC_DT25)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineID::VL_DT25)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(false));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_SURROUND_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(SVC_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_TRAILER_REVERSE_STEERING_PRESENCE, _))
        .WillOnce(
            DoAll(SetArgReferee<1>(TRAILER_REVERSE_STEERING_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_TRAILER_HITCH_ASSIST_PRESENCE, _))
        .WillOnce(DoAll(SetArgReferee<1>(TRAILER_HITCH_ASSIST_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_DRVC);
}

TEST_F(CameraTypeProviderTest, detectTRSC_RVCM_DT25)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineID::VL_DT25)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(false));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_SURROUND_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(SVC_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_TRAILER_REVERSE_STEERING_PRESENCE, _))
        .WillOnce(
            DoAll(SetArgReferee<1>(TRAILER_REVERSE_STEERING_ABSENT), Return(Error::ERR_SUCCESS)));
    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_TRAILER_HITCH_ASSIST_PRESENCE, _))
        .WillOnce(
            DoAll(SetArgReferee<1>(TRAILER_HITCH_ASSIST_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(true));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_TRSC_RVCM);
}

TEST_F(CameraTypeProviderTest, detectCVADAS_DT25)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineID::VL_DT25)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(false));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_SURROUND_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(SVC_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_TRAILER_REVERSE_STEERING_PRESENCE, _))
        .WillOnce(
            DoAll(SetArgReferee<1>(TRAILER_REVERSE_STEERING_PRESENT), Return(Error::ERR_SUCCESS)));
    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_CAN_NODE_24, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAN_NODE_24_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(true));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_CVADAS);
}

TEST_F(CameraTypeProviderTest, detectNoCam1)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineID::VL_WL)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(false));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_CVPAM_PRESENCE, _))
        .WillOnce(Return(Error::ERR_FAILED));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    auto provider = std::make_unique<CameraTypeProvider>(
        mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider, mVehicleConfigReader);
    ASSERT_EQ(provider->getCameraType(), CamType::CT_NOCAM);
}

TEST_F(CameraTypeProviderTest, detectNoCam3)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineID::VL_WL)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(false));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_CVPAM_PRESENCE, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_SURROUND_VIEW_CAMERA, _))
        .WillOnce(Return(Error::ERR_FAILED));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    auto provider = std::make_unique<CameraTypeProvider>(
        mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider, mVehicleConfigReader);
    ASSERT_EQ(provider->getCameraType(), CamType::CT_NOCAM);
}

TEST_F(CameraTypeProviderTest, detectNoCam4)
{
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(VehicleLineID::VL_WL)));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(false));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_CVPAM_PRESENCE, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_SURROUND_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_FORWARD_FACING_CAMERA, _))
        .WillOnce(Return(Error::ERR_FAILED));

    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    auto provider = std::make_unique<CameraTypeProvider>(
        mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider, mVehicleConfigReader);
    ASSERT_EQ(provider->getCameraType(), CamType::CT_NOCAM);
}

class HDCCCameraTypeProviderTest : public ::testing::TestWithParam<VehicleLineIdSR22> {
public:
    MockIVehicleLineIDProvider mVehicleLineIDProvider;
    vehicleconfig::mock_VehicleConfigReader mVehicleConfigReader;
    MockIConfigProvider<bool> mTrscmProvider;
    MockIMeVehicleLineProvider mMeVehicleLineProvider;
};

TEST_P(HDCCCameraTypeProviderTest, detectARVC)
{
    VehicleLineIdSR22 vehicleLineId = GetParam();
    if (vehicleLineId == VehicleLineIdSR22::VL_DJ || vehicleLineId == VehicleLineIdSR22::VL_D2) {
        EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
            .WillOnce(Return(static_cast<uint8_t>(GetParam())));
    }
    else {
        EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
            .WillOnce(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_D2)));
    }
    EXPECT_CALL(mMeVehicleLineProvider, getMeVehicleLineID())
        .WillRepeatedly(Return(static_cast<uint8_t>(GetParam())));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).WillRepeatedly(Return(true));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_FULL_CENTRAL_VISION, _))
        .WillRepeatedly(Return(Error::ERR_FAILED));
    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CVPM, _))
        .WillRepeatedly(Return(Error::ERR_FAILED));
    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_REAR_VIEW_CAMERA, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));
    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_DGTL_RVC_PRSNT, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(DGTL_RVC_ANALOG), Return(Error::ERR_SUCCESS)));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_ARVC);
}

TEST_P(HDCCCameraTypeProviderTest, detectDRVC)
{
    VehicleLineIdSR22 vehicleLineId = GetParam();
    if (vehicleLineId == VehicleLineIdSR22::VL_DJ || vehicleLineId == VehicleLineIdSR22::VL_D2) {
        EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
            .WillOnce(Return(static_cast<uint8_t>(GetParam())));
    }
    else {
        EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
            .WillOnce(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_D2)));
    }
    EXPECT_CALL(mMeVehicleLineProvider, getMeVehicleLineID())
        .WillRepeatedly(Return(static_cast<uint8_t>(GetParam())));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(true));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_FULL_CENTRAL_VISION, _))
        .WillRepeatedly(Return(Error::ERR_FAILED));
    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CVPM, _))
        .WillRepeatedly(Return(Error::ERR_FAILED));
    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_REAR_VIEW_CAMERA, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));
    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_DGTL_RVC_PRSNT, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(DGTL_RVC_DIGITAL), Return(Error::ERR_SUCCESS)));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_DRVC);
}

TEST_P(HDCCCameraTypeProviderTest, detectSVC)
{
    VehicleLineIdSR22 vehicleLineId = GetParam();
    if (vehicleLineId == VehicleLineIdSR22::VL_DJ || vehicleLineId == VehicleLineIdSR22::VL_D2) {
        EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
            .WillOnce(Return(static_cast<uint8_t>(GetParam())));
    }
    else {
        EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
            .WillOnce(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_D2)));
    }
    EXPECT_CALL(mMeVehicleLineProvider, getMeVehicleLineID())
        .WillRepeatedly(Return(static_cast<uint8_t>(GetParam())));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).WillRepeatedly(Return(true));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_REAR_VIEW_CAMERA, _))
        .WillRepeatedly(Return(Error::ERR_FAILED));
    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_DGTL_RVC_PRSNT, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(DGTL_RVC_DIGITAL), Return(Error::ERR_SUCCESS)));
    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_FULL_CENTRAL_VISION, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(FULL_CENTRAL_VISION_PROCESSING_PRESENT),
                              Return(Error::ERR_SUCCESS)));
    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CVPM, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(CVPM_PRESENT), Return(Error::ERR_SUCCESS)));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_SVC);
}

TEST_P(HDCCCameraTypeProviderTest, detectTRSC_CVPM)
{
    VehicleLineIdSR22 vehicleLineId = GetParam();
    if (vehicleLineId == VehicleLineIdSR22::VL_DJ || vehicleLineId == VehicleLineIdSR22::VL_D2) {
        EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
            .WillOnce(Return(static_cast<uint8_t>(GetParam())));
    }
    else {
        EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
            .WillOnce(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_D2)));
    }
    EXPECT_CALL(mMeVehicleLineProvider, getMeVehicleLineID())
        .WillRepeatedly(Return(static_cast<uint8_t>(GetParam())));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(true));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_REAR_VIEW_CAMERA, _))
        .WillRepeatedly(Return(Error::ERR_FAILED));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_DGTL_RVC_PRSNT, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(DGTL_RVC_DIGITAL), Return(Error::ERR_SUCCESS)));
    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_FULL_CENTRAL_VISION, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(FULL_CENTRAL_VISION_PROCESSING_PRESENT),
                              Return(Error::ERR_SUCCESS)));
    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CVPM, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(CVPM_PRESENT), Return(Error::ERR_SUCCESS)));
    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(true));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_TRSC_CVPM);
}

TEST_P(HDCCCameraTypeProviderTest, detectTRSC_RVCM)
{
    VehicleLineIdSR22 vehicleLineId = GetParam();
    if (vehicleLineId == VehicleLineIdSR22::VL_DJ || vehicleLineId == VehicleLineIdSR22::VL_D2) {
        EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
            .WillOnce(Return(static_cast<uint8_t>(GetParam())));
    }
    else {
        EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
            .WillOnce(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_D2)));
    }
    EXPECT_CALL(mMeVehicleLineProvider, getMeVehicleLineID())
        .WillRepeatedly(Return(static_cast<uint8_t>(GetParam())));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).Times(2).WillRepeatedly(Return(true));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_FULL_CENTRAL_VISION, _))
        .WillRepeatedly(Return(Error::ERR_FAILED));
    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CVPM, _))
        .WillRepeatedly(Return(Error::ERR_FAILED));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_REAR_VIEW_CAMERA, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));
    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_DGTL_RVC_PRSNT, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(DGTL_RVC_DIGITAL), Return(Error::ERR_SUCCESS)));
    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(true));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_TRSC_RVCM);
}

TEST_P(HDCCCameraTypeProviderTest, detectCHMSL)
{
    VehicleLineIdSR22 vehicleLineId = GetParam();
    if (vehicleLineId == VehicleLineIdSR22::VL_DJ || vehicleLineId == VehicleLineIdSR22::VL_D2) {
        EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
            .WillOnce(Return(static_cast<uint8_t>(GetParam())));
    }
    else {
        EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
            .WillOnce(Return(static_cast<uint8_t>(VehicleLineIdSR22::VL_D2)));
    }
    EXPECT_CALL(mMeVehicleLineProvider, getMeVehicleLineID())
        .WillRepeatedly(Return(static_cast<uint8_t>(GetParam())));

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).WillRepeatedly(Return(true));
    EXPECT_CALL(mTrscmProvider, receiveParameter()).WillRepeatedly(Return(false));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_REAR_VIEW_CAMERA, _))
        .WillRepeatedly(Return(Error::ERR_FAILED));
    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_DGTL_RVC_PRSNT, _))
        .WillRepeatedly(Return(Error::ERR_FAILED));
    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_FULL_CENTRAL_VISION, _))
        .WillRepeatedly(Return(Error::ERR_FAILED));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_REAR_CAMERA_PRESENT, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(RVCM_ABSENT), Return(Error::ERR_SUCCESS)));
    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CHMSL_CAMERA, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(CHMSL_PRESENT), Return(Error::ERR_SUCCESS)));

    CameraTypeProvider provider{mVehicleLineIDProvider, mMeVehicleLineProvider, mTrscmProvider,
                                mVehicleConfigReader};
    ASSERT_EQ(provider.getCameraType(), CamType::CT_CHMSL);
}

INSTANTIATE_TEST_CASE_P(HDCCGen4CameraDetection,
                        HDCCCameraTypeProviderTest,
                        ::testing::Values(VehicleLineIdSR22::VL_DJ,
                                          VehicleLineIdSR22::VL_D2,
                                          VehicleLineIdSR22::VL_DD,
                                          VehicleLineIdSR22::VL_DP,
                                          VehicleLineIdSR22::VL_DF));

}  // namespace com::mitsubishielectric::ahu::normalrvc
