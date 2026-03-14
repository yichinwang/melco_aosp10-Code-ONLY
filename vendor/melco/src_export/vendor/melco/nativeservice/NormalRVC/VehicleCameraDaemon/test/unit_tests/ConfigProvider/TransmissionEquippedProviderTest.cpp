/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/TransmissionEquippedProvider.h"

#include <Error.h>
#include <mock/mock_VehicleConfigReader.h>

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using testing::_;
using testing::DoAll;
using testing::Return;
using testing::SetArgReferee;

namespace {
const std::string PNET_PROXI_TRANSMISSION_EQUIPED("PNET_PROXI_TRANSMISSION_EQUIPED");
}

class TransmissionEquippedProviderTest : public ::testing::Test {
public:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    ETransmissionEquipped mTransEquipped{ETransmissionEquipped::AUTOMATIC};
};

TEST_F(TransmissionEquippedProviderTest, init_invalid_configReader)
{
    EXPECT_CALL(mConfigReader, getByte(PNET_PROXI_TRANSMISSION_EQUIPED, _))
        .WillOnce(Return(Error::ERR_FAILED));

    auto transEquippedProvider = std::make_unique<TransmissionEquippedProvider>(mConfigReader);

    EXPECT_EQ(transEquippedProvider->getTransmissionEquipped(), ETransmissionEquipped::AUTOMATIC);
}

TEST_F(TransmissionEquippedProviderTest, init_valid_configReader)
{
    EXPECT_CALL(mConfigReader, getByte(PNET_PROXI_TRANSMISSION_EQUIPED, _))
        .WillOnce(Return(Error::ERR_SUCCESS));

    auto transEquippedProvider = std::make_unique<TransmissionEquippedProvider>(mConfigReader);

    EXPECT_EQ(transEquippedProvider->getTransmissionEquipped(), ETransmissionEquipped::AUTOMATIC);
}

TEST_F(TransmissionEquippedProviderTest, getTransmissionEquipped_TE_AUTOMATIC)
{
    EXPECT_CALL(mConfigReader, getByte(PNET_PROXI_TRANSMISSION_EQUIPED, _))
        .WillOnce(DoAll(SetArgReferee<1>(0x00), Return(Error::ERR_SUCCESS)));

    auto transEquippedProvider = std::make_unique<TransmissionEquippedProvider>(mConfigReader);

    EXPECT_EQ(transEquippedProvider->getTransmissionEquipped(), ETransmissionEquipped::AUTOMATIC);
}

TEST_F(TransmissionEquippedProviderTest, getTransmissionEquipped_TE_MANUAL)
{
    EXPECT_CALL(mConfigReader, getByte(PNET_PROXI_TRANSMISSION_EQUIPED, _))
        .WillOnce(DoAll(SetArgReferee<1>(0x01), Return(Error::ERR_SUCCESS)));

    auto transEquippedProvider = std::make_unique<TransmissionEquippedProvider>(mConfigReader);

    EXPECT_EQ(transEquippedProvider->getTransmissionEquipped(), ETransmissionEquipped::MANUAL);
}

TEST_F(TransmissionEquippedProviderTest, getTransmissionEquipped_invalid_TE)
{
    EXPECT_CALL(mConfigReader, getByte(PNET_PROXI_TRANSMISSION_EQUIPED, _))
        .WillOnce(DoAll(SetArgReferee<1>(0xFF), Return(Error::ERR_SUCCESS)));

    auto transEquippedProvider = std::make_unique<TransmissionEquippedProvider>(mConfigReader);

    EXPECT_EQ(transEquippedProvider->getTransmissionEquipped(), ETransmissionEquipped::AUTOMATIC);
}

TEST_F(TransmissionEquippedProviderTest, isManualTransmission_TE_AUTOMATIC)
{
    EXPECT_CALL(mConfigReader, getByte(PNET_PROXI_TRANSMISSION_EQUIPED, _))
        .WillOnce(DoAll(SetArgReferee<1>(0x00), Return(Error::ERR_SUCCESS)));

    auto transEquippedProvider = std::make_unique<TransmissionEquippedProvider>(mConfigReader);

    EXPECT_FALSE(transEquippedProvider->isManualTransmission());
}

TEST_F(TransmissionEquippedProviderTest, isManualTransmission_TE_MANUAL)
{
    EXPECT_CALL(mConfigReader, getByte(PNET_PROXI_TRANSMISSION_EQUIPED, _))
        .WillOnce(DoAll(SetArgReferee<1>(0x01), Return(Error::ERR_SUCCESS)));

    auto transEquippedProvider = std::make_unique<TransmissionEquippedProvider>(mConfigReader);

    EXPECT_TRUE(transEquippedProvider->isManualTransmission());
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
