/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MeDevinfo/CameraSubpartitionData.h"
#include "MeDevinfo/MeDevinfoConstants.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

TEST(CameraSubpartitionDataTest, ValidData_NotDefaultData)
{
    std::string buffer{"svc none none none 1024 768 0 0 2 1 0 0 0 0"};
    CameraSubpartitionData cameraSubpartitionData{buffer};

    EXPECT_TRUE(cameraSubpartitionData.isValid());
    EXPECT_FALSE(cameraSubpartitionData.isDefaultData());

    EXPECT_EQ(cameraSubpartitionData.getCameraType(), CamType::CT_SVC);
    EXPECT_EQ(cameraSubpartitionData.getCameraResolution().width, 1024);
    EXPECT_EQ(cameraSubpartitionData.getCameraResolution().height, 768);
    auto& cameraClipping{cameraSubpartitionData.getCameraClipping()};
    EXPECT_EQ(cameraClipping.top, 0);
    EXPECT_EQ(cameraClipping.bottom, 0);
    EXPECT_EQ(cameraClipping.left, 0);
    EXPECT_EQ(cameraClipping.right, 0);
}

TEST(CameraSubpartitionDataTest, ValidData_DefaultData)
{
    std::string buffer{"none none none none 0 0 0 0 0 0 0 0 0 0"};
    CameraSubpartitionData cameraSubpartitionData{buffer};

    EXPECT_TRUE(cameraSubpartitionData.isValid());
    EXPECT_TRUE(cameraSubpartitionData.isDefaultData());

    EXPECT_EQ(cameraSubpartitionData.getCameraType(), CamType::CT_NOCAM);
    EXPECT_EQ(cameraSubpartitionData.getCameraResolution().width, 0);
    EXPECT_EQ(cameraSubpartitionData.getCameraResolution().height, 0);
    auto& cameraClipping{cameraSubpartitionData.getCameraClipping()};
    EXPECT_EQ(cameraClipping.top, 0);
    EXPECT_EQ(cameraClipping.bottom, 0);
    EXPECT_EQ(cameraClipping.left, 0);
    EXPECT_EQ(cameraClipping.right, 0);
}

TEST(CameraSubpartitionDataTest, ValidData_NewDataFormat)
{
    std::string buffer{"drvc aux none none 1024 768 0 0 2 1 1 2 3 4"};
    CameraSubpartitionData cameraSubpartitionData{buffer};

    EXPECT_TRUE(cameraSubpartitionData.isValid());
    EXPECT_FALSE(cameraSubpartitionData.isDefaultData());

    EXPECT_EQ(cameraSubpartitionData.getCameraType(), CamType::CT_DRVC);
    EXPECT_EQ(cameraSubpartitionData.getCameraResolution().width, 1024);
    EXPECT_EQ(cameraSubpartitionData.getCameraResolution().height, 768);
    auto& cameraClipping{cameraSubpartitionData.getCameraClipping()};
    EXPECT_EQ(cameraClipping.top, 1);
    EXPECT_EQ(cameraClipping.bottom, 2);
    EXPECT_EQ(cameraClipping.left, 3);
    EXPECT_EQ(cameraClipping.right, 4);
}

TEST(CameraSubpartitionDataTest, ValidData_TooManyItems)
{
    std::string buffer{"svc none none none 1024 768 0 0 1 0 0 0 0 0 42"};
    CameraSubpartitionData cameraSubpartitionData{buffer};

    EXPECT_TRUE(cameraSubpartitionData.isValid());
    EXPECT_FALSE(cameraSubpartitionData.isDefaultData());

    EXPECT_EQ(cameraSubpartitionData.getCameraType(), CamType::CT_SVC);
    EXPECT_EQ(cameraSubpartitionData.getCameraResolution().width, 1024);
    EXPECT_EQ(cameraSubpartitionData.getCameraResolution().height, 768);
    auto& cameraClipping{cameraSubpartitionData.getCameraClipping()};
    EXPECT_EQ(cameraClipping.top, 0);
    EXPECT_EQ(cameraClipping.bottom, 0);
    EXPECT_EQ(cameraClipping.left, 0);
    EXPECT_EQ(cameraClipping.right, 0);
}

TEST(CameraSubpartitionDataTest, InvalidData)
{
    std::string buffer{"jhjk 345 6t7ujnhg tr67 89"};
    CameraSubpartitionData cameraSubpartitionData{buffer};

    EXPECT_FALSE(cameraSubpartitionData.isValid());
    EXPECT_FALSE(cameraSubpartitionData.isDefaultData());

    EXPECT_EQ(cameraSubpartitionData.getCameraType(), CamType::CT_NOCAM);
    EXPECT_EQ(cameraSubpartitionData.getCameraResolution().width, 0);
    EXPECT_EQ(cameraSubpartitionData.getCameraResolution().height, 0);
    auto& cameraClipping{cameraSubpartitionData.getCameraClipping()};
    EXPECT_EQ(cameraClipping.top, 0);
    EXPECT_EQ(cameraClipping.bottom, 0);
    EXPECT_EQ(cameraClipping.left, 0);
    EXPECT_EQ(cameraClipping.right, 0);
}

// Acceptable camera types are arvc/drvc/svc/ffc/none
TEST(CameraSubpartitionDataTest, InvalidData_LongCameraType)
{
    std::string cameraType(48 * 2, 'a');  // Huge camera type to overflow possible SSO
    std::string buffer{cameraType + " 1024 768 0 0 1 0 0 0 0 0"};
    CameraSubpartitionData cameraSubpartitionData{buffer};

    EXPECT_FALSE(cameraSubpartitionData.isValid());
    EXPECT_FALSE(cameraSubpartitionData.isDefaultData());

    EXPECT_EQ(cameraSubpartitionData.getCameraType(), CamType::CT_NOCAM);
    EXPECT_EQ(cameraSubpartitionData.getCameraResolution().width, 0);
    EXPECT_EQ(cameraSubpartitionData.getCameraResolution().height, 0);
    auto& cameraClipping{cameraSubpartitionData.getCameraClipping()};
    EXPECT_EQ(cameraClipping.top, 0);
    EXPECT_EQ(cameraClipping.bottom, 0);
    EXPECT_EQ(cameraClipping.left, 0);
    EXPECT_EQ(cameraClipping.right, 0);
}

TEST(CameraSubpartitionDataTest, InvalidData_LongSubpartitionData)
{
    std::string buffer{"svc none none none 1024 768 0 0 1 0 0 0 0 0"};
    buffer.resize(me_devinfo::SUB_PARTITION_DATA_SIZE + 1, 'a');
    CameraSubpartitionData cameraSubpartitionData{buffer};

    EXPECT_FALSE(cameraSubpartitionData.isValid());
    EXPECT_FALSE(cameraSubpartitionData.isDefaultData());

    EXPECT_EQ(cameraSubpartitionData.getCameraType(), CamType::CT_NOCAM);
    EXPECT_EQ(cameraSubpartitionData.getCameraResolution().width, 0);
    EXPECT_EQ(cameraSubpartitionData.getCameraResolution().height, 0);
    auto& cameraClipping{cameraSubpartitionData.getCameraClipping()};
    EXPECT_EQ(cameraClipping.top, 0);
    EXPECT_EQ(cameraClipping.bottom, 0);
    EXPECT_EQ(cameraClipping.left, 0);
    EXPECT_EQ(cameraClipping.right, 0);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
