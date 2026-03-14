/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/OptionCamTypeProvider.h"
#include "ConfigProvider/CameraTypeProvider.h"
#include "ConfigProvider/CarLineDetector.h"
#include "ConfigProvider/MockIVehicleLineIDProvider.h"
#include <Error.h>
#include <gtest/gtest.h>
#include <mock/mock_VehicleConfigReader.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

using common::Error;

namespace {

const uint8_t CHMSL_PRESENT{1};
const uint8_t CHMSL_ABSENT{0};
const uint8_t AUX_PRESENT{1};
const uint8_t AUX_ABSENT{0};
const uint8_t TGWM_PRESENT{1};
const uint8_t TGWM_ABSENT{0};

const std::string CAN_ARCHI_CONFIG_KEY("CAN_ARCHI");
const std::string PROXI_CVPAM_PRESENCE{"PROXI_CVPAM_PRESENCE"};
const std::string PROXI_CAN_NODE_81{"PROXI_CAN_NODE_81"};
const std::string PROXI_REAR_VIEW_CAMERA{"PROXI_REAR_VIEW_CAMERA"};
const std::string PROXI_SURROUND_VIEW_CAMERA{"PROXI_SURROUND_VIEW_CAMERA"};
const std::string PROXI_FORWARD_FACING_CAMERA{"PROXI_FORWARD_FACING_CAMERA"};
const std::string PNET_PROXI_TRSCM{"PNET_PROXI_TRSCM"};
const std::string PROXI_AUXILIARY_TRAILER_CAMERA{"PROXI_AUXILIARY_TRAILER_CAMERA"};

const std::string PNET_PROXI_REAR_VIEW_CAMERA{"PNET_PROXI_REAR_VIEW_CAMERA"};
const std::string PNET_PROXI_DGTL_RVC_PRSNT{
    "PNET_PROXI_DGTL_RVC_PRSNT_DIGITAL_REAR_VIEW_CAMERA_PRESENT"};
const std::string PNET_PROXI_FULL_CENTRAL_VISION{
    "PNET_PROXI_FULL_CENTRAL_VISION_PROCESSING_PRESENT"};
const std::string PNET_PROXI_CVPM{"PNET_PROXI_CVPM"};

const std::string PNET_PROXI_CHMSL_CAMERA{"PNET_PROXI_CHMSL_CAMERA"};
const std::string PNET_PROXI_AUXILIARY_TRAILER_CAMERA{"PNET_PROXI_AUXILIARY_TRAILER_CAMERA"};
const std::string PNET_PROXI_TGWM{"PNET_PROXI_TGWM"};

}  // namespace

class OptionCamTypeProviderTest : public ::testing::Test {
public:
    MockIVehicleLineIDProvider mVehicleLineIDProvider;
    vehicleconfig::mock_VehicleConfigReader mVehicleConfigReader;
};

TEST_F(OptionCamTypeProviderTest, detectARVC_NONE_NONE)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CHMSL_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CHMSL_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_ABSENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_D2, CamType::CT_ARVC,
                                             mVehicleConfigReader};

    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_NONE);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_NONE);
}

TEST_F(OptionCamTypeProviderTest, detectDRVC_NONE_NONE)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CHMSL_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CHMSL_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_ABSENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_D2, CamType::CT_ARVC,
                                             mVehicleConfigReader};

    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_NONE);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_NONE);
}

TEST_F(OptionCamTypeProviderTest, detectARVC_CHMSL_HDCC_D2)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CHMSL_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CHMSL_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_ABSENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_D2, CamType::CT_ARVC,
                                             mVehicleConfigReader};

    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_NONE);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_CHMSL);
}

TEST_F(OptionCamTypeProviderTest, detectARVC_AUX1_HDCC_D2)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CHMSL_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CHMSL_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_PRESENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_D2, CamType::CT_ARVC,
                                             mVehicleConfigReader};

    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_NONE);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_AUX1);
}

TEST_F(OptionCamTypeProviderTest, detectDRVC_AUX1_CHMSL_HDCC_DJ)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CHMSL_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CHMSL_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_PRESENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_DJ, CamType::CT_DRVC,
                                             mVehicleConfigReader};
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_AUX1);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_CHMSL);
}

TEST_F(OptionCamTypeProviderTest, detectDRVC_CHMSL_HDCC_DJ)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CHMSL_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CHMSL_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_ABSENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_DJ, CamType::CT_DRVC,
                                             mVehicleConfigReader};
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_NONE);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_CHMSL);
}

TEST_F(OptionCamTypeProviderTest, detectDRVC_AUX1_AUX2_HDCC_DJ)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CHMSL_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CHMSL_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_PRESENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_DJ, CamType::CT_DRVC,
                                             mVehicleConfigReader};

    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_AUX1);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_AUX2);
}

TEST_F(OptionCamTypeProviderTest, detectDRVC_AUX1_CHMSL_HDCC_D2)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CHMSL_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CHMSL_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_PRESENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_D2, CamType::CT_DRVC,
                                             mVehicleConfigReader};

    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_AUX1);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_CHMSL);
}

TEST_F(OptionCamTypeProviderTest, detectDRVC_CHMSL_HDCC_D2)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CHMSL_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CHMSL_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_ABSENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_D2, CamType::CT_DRVC,
                                             mVehicleConfigReader};
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_NONE);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_CHMSL);
}

TEST_F(OptionCamTypeProviderTest, detectDRVC_AUX1_AUX2_HDCC_D2)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_CHMSL_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CHMSL_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_PRESENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_D2, CamType::CT_DRVC,
                                             mVehicleConfigReader};

    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_AUX1);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_AUX2);
}

TEST_F(OptionCamTypeProviderTest, detectSVC_TRAILER_AUX2_HDCC_DJ)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_TGWM, _))
        .WillOnce(DoAll(SetArgReferee<1>(TGWM_PRESENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_DJ, CamType::CT_SVC,
                                             mVehicleConfigReader};

    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_TRAILER);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_AUX2);
}

TEST_F(OptionCamTypeProviderTest, detectSVC_AUX1_AUX2_DJ)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_TGWM, _))
        .WillOnce(DoAll(SetArgReferee<1>(TGWM_ABSENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_DJ, CamType::CT_SVC,
                                             mVehicleConfigReader};

    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_AUX1);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_AUX2);
}

TEST_F(OptionCamTypeProviderTest, detectSVC_AUX1_AUX2_HDCC_D2)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_TGWM, _))
        .WillOnce(DoAll(SetArgReferee<1>(TGWM_ABSENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_D2, CamType::CT_SVC,
                                             mVehicleConfigReader};

    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_AUX1);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_AUX2);
}

TEST_F(OptionCamTypeProviderTest, detectSVC_TRAILER_AUX2_HDCC_D2)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_TGWM, _))
        .WillOnce(DoAll(SetArgReferee<1>(TGWM_PRESENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_D2, CamType::CT_SVC,
                                             mVehicleConfigReader};

    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_TRAILER);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_AUX2);
}

TEST_F(OptionCamTypeProviderTest, detectSVC_TRAILER_HDCC_D2)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_TGWM, _))
        .WillOnce(DoAll(SetArgReferee<1>(TGWM_PRESENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_D2, CamType::CT_SVC,
                                             mVehicleConfigReader};

    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_TRAILER);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_NONE);
}

TEST_F(OptionCamTypeProviderTest, detectSVC_TRAILER_HDCC_DJ)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_ABSENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_TGWM, _))
        .WillOnce(DoAll(SetArgReferee<1>(TGWM_PRESENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_DJ, CamType::CT_SVC,
                                             mVehicleConfigReader};

    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_TRAILER);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_NONE);
}

TEST_F(OptionCamTypeProviderTest, detectSVC_TRAILER_DT)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_ABSENT), Return(Error::ERR_SUCCESS)));
    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_TGWM, _))
        .WillOnce(DoAll(SetArgReferee<1>(TGWM_PRESENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_DT, CamType::CT_SVC,
                                             mVehicleConfigReader};

    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_TRAILER);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_NONE);
}

TEST_F(OptionCamTypeProviderTest, detectTRSC_CVPM_TRAILER_DT)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_ABSENT), Return(Error::ERR_SUCCESS)));
    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_TGWM, _))
        .WillOnce(DoAll(SetArgReferee<1>(TGWM_PRESENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_DT, CamType::CT_TRSC_CVPM,
                                             mVehicleConfigReader};

    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_TRAILER);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_NONE);
}

TEST_F(OptionCamTypeProviderTest, detectTRSC_CVPM_TRAILER_AUX2_DT)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_TGWM, _))
        .WillOnce(DoAll(SetArgReferee<1>(TGWM_PRESENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_DT, CamType::CT_TRSC_CVPM,
                                             mVehicleConfigReader};

    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_TRAILER);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_AUX2);
}

TEST_F(OptionCamTypeProviderTest, detectTRSC_CVPM_AUX1_AUX2_DT)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_PRESENT), Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_TGWM, _))
        .WillOnce(DoAll(SetArgReferee<1>(TGWM_ABSENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_DT, CamType::CT_TRSC_CVPM,
                                             mVehicleConfigReader};

    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_FALSE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_AUX1);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_AUX2);
}

TEST_F(OptionCamTypeProviderTest, detectTRSC_RVCM_AUX1_AUX2_DT)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_PRESENT), Return(Error::ERR_SUCCESS)));

    auto optCamTypeProvider = std::make_unique<OptionCamTypeProvider>(
        CarlineType::CL_DT, CamType::CT_TRSC_RVCM, mVehicleConfigReader);

    ASSERT_FALSE(optCamTypeProvider->isOptionCamTypeSupported(EOptionCamType::OC_CHMSL));
    ASSERT_TRUE(optCamTypeProvider->isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_TRUE(optCamTypeProvider->isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    ASSERT_FALSE(optCamTypeProvider->isOptionCamTypeSupported(EOptionCamType::OC_TRAILER));
    EXPECT_EQ(optCamTypeProvider->getOrderedOptionCameras()[0], EOptionCamType::OC_AUX1);
    EXPECT_EQ(optCamTypeProvider->getOrderedOptionCameras()[1], EOptionCamType::OC_AUX2);
}

TEST_F(OptionCamTypeProviderTest, detectDRVC_AUX1_AUX2_DT25)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::AtlHi)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_PRESENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_DT25, CamType::CT_DRVC,
                                             mVehicleConfigReader};

    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_AUX1);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_AUX2);
}

TEST_F(OptionCamTypeProviderTest, detectTRSC_RVCM_AUX1_AUX2_DT25)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::AtlHi)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_PRESENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_DT25, CamType::CT_TRSC_RVCM,
                                             mVehicleConfigReader};

    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_AUX1);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_AUX2);
}

TEST_F(OptionCamTypeProviderTest, detectCVADAS_AUX1_AUX2_DT25)
{
    EXPECT_CALL(mVehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::AtlHi)),
                              Return(common::ERR_SUCCESS)));

    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_AUXILIARY_TRAILER_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(AUX_PRESENT), Return(Error::ERR_SUCCESS)));

    OptionCamTypeProvider optCamTypeProvider{CarlineType::CL_DT25, CamType::CT_CVADAS,
                                             mVehicleConfigReader};

    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX1));
    ASSERT_TRUE(optCamTypeProvider.isOptionCamTypeSupported(EOptionCamType::OC_AUX2));
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[0], EOptionCamType::OC_AUX1);
    EXPECT_EQ(optCamTypeProvider.getOrderedOptionCameras()[1], EOptionCamType::OC_AUX2);
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
