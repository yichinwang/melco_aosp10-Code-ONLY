/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/CameraVehicleConfigReader.h"

#include <Error.h>
#include <gtest/gtest.h>
#include <mock/mock_VehicleConfigReader.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::ERR_FAILED;
using common::ERR_SUCCESS;
using ::testing::_;
using testing::ContainerEq;
using testing::Matcher;
using testing::Return;
using testing::SetArgPointee;
using testing::SetArgReferee;

class CameraVehicleConfigReaderTest : public ::testing::Test {
public:
    std::unique_ptr<vehicleconfig::mock_VehicleConfigReader> mVehicleConfigReader{
        std::make_unique<vehicleconfig::mock_VehicleConfigReader>()};
};

TEST_F(CameraVehicleConfigReaderTest, getByte_failed)
{
    auto cameraVehicleConfigReader = std::make_unique<CameraVehicleConfigReader>(nullptr);
    std::string key{"key"};
    uint8_t value{0};
    EXPECT_EQ(cameraVehicleConfigReader->getByte(key, value), ERR_FAILED);
}

TEST_F(CameraVehicleConfigReaderTest, getByte_success)
{
    const std::string key{"key"};
    uint8_t value{0};
    const uint8_t retArg{123};
    EXPECT_CALL(*mVehicleConfigReader.get(), getByte(_, _))
        .WillOnce(DoAll(SetArgReferee<1>(retArg), Return(ERR_SUCCESS)));
    auto cameraVehicleConfigReader =
        std::make_unique<CameraVehicleConfigReader>(std::move(mVehicleConfigReader));
    EXPECT_EQ(cameraVehicleConfigReader->getByte(key, value), ERR_SUCCESS);
    EXPECT_EQ(value, retArg);
}

TEST_F(CameraVehicleConfigReaderTest, getInt_failed)
{
    auto cameraVehicleConfigReader = std::make_unique<CameraVehicleConfigReader>(nullptr);
    const std::string key{"key"};
    int32_t value{0};
    EXPECT_EQ(cameraVehicleConfigReader->getInt(key, value), ERR_FAILED);
}

TEST_F(CameraVehicleConfigReaderTest, getInt_success)
{
    const std::string key{"key"};
    int32_t value{0};
    const int32_t retArg{123};
    EXPECT_CALL(*mVehicleConfigReader.get(), getInt(_, _))
        .WillOnce(DoAll(SetArgReferee<1>(retArg), Return(ERR_SUCCESS)));
    auto cameraVehicleConfigReader =
        std::make_unique<CameraVehicleConfigReader>(std::move(mVehicleConfigReader));
    EXPECT_EQ(cameraVehicleConfigReader->getInt(key, value), ERR_SUCCESS);
    EXPECT_EQ(value, retArg);
}

TEST_F(CameraVehicleConfigReaderTest, getString_failed)
{
    auto cameraVehicleConfigReader = std::make_unique<CameraVehicleConfigReader>(nullptr);
    std::string key{"key"};
    std::string value{0};
    EXPECT_EQ(cameraVehicleConfigReader->getString(key, value), ERR_FAILED);
}

TEST_F(CameraVehicleConfigReaderTest, getString_success)
{
    const std::string key{"key"};
    std::string value{"value"};
    std::string retArg{"newValue"};
    EXPECT_CALL(*mVehicleConfigReader.get(), getString(_, _))
        .WillOnce(DoAll(SetArgReferee<1>(retArg), Return(ERR_SUCCESS)));
    auto cameraVehicleConfigReader =
        std::make_unique<CameraVehicleConfigReader>(std::move(mVehicleConfigReader));
    EXPECT_EQ(cameraVehicleConfigReader->getString(key, value), ERR_SUCCESS);
    EXPECT_EQ(value, retArg);
}

TEST_F(CameraVehicleConfigReaderTest, getByteArray_failed)
{
    auto cameraVehicleConfigReader = std::make_unique<CameraVehicleConfigReader>(nullptr);
    std::string key{"key"};
    uint8_t* value{nullptr};
    EXPECT_EQ(cameraVehicleConfigReader->getByteArray(key, value), ERR_FAILED);
}

TEST_F(CameraVehicleConfigReaderTest, getByteArray_success)
{
    std::string key{"key"};
    uint8_t value[1];
    const uint8_t retArg{5};
    EXPECT_CALL(*mVehicleConfigReader.get(), getByteArray(_, Matcher<uint8_t*>(_)))
        .WillOnce(DoAll(SetArgPointee<1>(retArg), Return(ERR_SUCCESS)));
    auto cameraVehicleConfigReader =
        std::make_unique<CameraVehicleConfigReader>(std::move(mVehicleConfigReader));
    EXPECT_EQ(cameraVehicleConfigReader->getByteArray(key, value), ERR_SUCCESS);
    EXPECT_EQ(value[0], retArg);
}

TEST_F(CameraVehicleConfigReaderTest, getByteArrayWithVector_failed)
{
    auto cameraVehicleConfigReader = std::make_unique<CameraVehicleConfigReader>(nullptr);
    std::string key{"key"};
    std::vector<uint8_t> value;
    EXPECT_EQ(cameraVehicleConfigReader->getByteArray(key, value), ERR_FAILED);
}

TEST_F(CameraVehicleConfigReaderTest, getByteArrayWithVector_success)
{
    std::string key{"key"};
    std::vector<uint8_t> value;
    const std::vector<uint8_t> retArg{1, 2, 3, 4, 5};
    EXPECT_CALL(*mVehicleConfigReader.get(), getByteArray(_, Matcher<std::vector<uint8_t>&>(_)))
        .WillOnce(DoAll(SetArgReferee<1>(retArg), Return(ERR_SUCCESS)));
    auto cameraVehicleConfigReader =
        std::make_unique<CameraVehicleConfigReader>(std::move(mVehicleConfigReader));
    EXPECT_EQ(cameraVehicleConfigReader->getByteArray(key, value), ERR_SUCCESS);
    EXPECT_THAT(value, ContainerEq(retArg));
}

TEST_F(CameraVehicleConfigReaderTest, getValueSizeInBytes_failed)
{
    auto cameraVehicleConfigReader = std::make_unique<CameraVehicleConfigReader>(nullptr);
    std::string key{"key"};
    size_t value{0};
    EXPECT_EQ(cameraVehicleConfigReader->getValueSizeInBytes(key, value), ERR_FAILED);
}

TEST_F(CameraVehicleConfigReaderTest, getValueSizeInBytes_success)
{
    const std::string key{"key"};
    size_t value{0};
    const size_t retArg{123};
    EXPECT_CALL(*mVehicleConfigReader.get(), getValueSizeInBytes(_, _))
        .WillOnce(DoAll(SetArgReferee<1>(retArg), Return(ERR_SUCCESS)));
    auto cameraVehicleConfigReader =
        std::make_unique<CameraVehicleConfigReader>(std::move(mVehicleConfigReader));
    EXPECT_EQ(cameraVehicleConfigReader->getValueSizeInBytes(key, value), ERR_SUCCESS);
}

TEST_F(CameraVehicleConfigReaderTest, getAllKeys_failed)
{
    auto cameraVehicleConfigReader = std::make_unique<CameraVehicleConfigReader>(nullptr);
    std::vector<vehicleconfig::KeyInfo> keyInfo;
    EXPECT_EQ(cameraVehicleConfigReader->getAllKeys(keyInfo), ERR_FAILED);
}

TEST_F(CameraVehicleConfigReaderTest, getAllKeys_success)
{
    std::vector<vehicleconfig::KeyInfo> keyInfo;
    EXPECT_CALL(*mVehicleConfigReader.get(), getAllKeys(_)).WillOnce(Return(ERR_SUCCESS));
    auto cameraVehicleConfigReader =
        std::make_unique<CameraVehicleConfigReader>(std::move(mVehicleConfigReader));
    EXPECT_EQ(cameraVehicleConfigReader->getAllKeys(keyInfo), ERR_SUCCESS);
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
