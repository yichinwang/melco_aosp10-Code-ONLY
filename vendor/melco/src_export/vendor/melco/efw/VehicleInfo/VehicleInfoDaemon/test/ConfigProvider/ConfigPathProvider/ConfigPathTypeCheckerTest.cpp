/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigPathTypeChecker.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::Eq;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class ConfigPathTypeCheckerTest : public ::testing::Test {
public:
    ConfigPathTypeCheckerTest()
        : mRxVehicleMultipleModelConfigFileName{"cyclic_G.Cherokee~WL~WL21.json"}
        , mTxVehicleMultipleModelConfigFileName{"can_signal_G.Cherokee~WL~WL21.json"}

        , mRxVehicleModelWithUnderscoreConfigFileName{"cyclic_AA_BB.json"}
        , mTxVehicleModelWithUnderscoreConfigFileName{"can_signal_AA_BB.json"}

        , mRxVehicleLineConfigFileName{"cyclic_LINE~09~10~1A.json"}
        , mTxVehicleLineConfigFileName{"can_signal_LINE~09~10~1A.json"}

        , mRxVehiclePnetLineConfigFileName{"cyclic_PLINE~09~10~1A.json"}
        , mTxVehiclePnetLineConfigFileName{"can_signal_PLINE~09~10~1A.json"}
        , mFnumConfigFileName{"cyclic_TABLE~56453030.json"}
    {
    }

protected:
    const std::string mRxVehicleMultipleModelConfigFileName;
    const std::string mTxVehicleMultipleModelConfigFileName;

    const std::string mRxVehicleModelWithUnderscoreConfigFileName;
    const std::string mTxVehicleModelWithUnderscoreConfigFileName;

    const std::string mRxVehicleLineConfigFileName;
    const std::string mTxVehicleLineConfigFileName;

    const std::string mRxVehiclePnetLineConfigFileName;
    const std::string mTxVehiclePnetLineConfigFileName;

    const std::string mFnumConfigFileName;

    ConfigPathTypeChecker mConfigPathTypeChecker;
};

TEST_F(ConfigPathTypeCheckerTest, trigger_all_destructors_for_different_memory_types)
{
    auto configPathTypeChecker{std::make_unique<ConfigPathTypeChecker>()};
}

TEST_F(ConfigPathTypeCheckerTest, can_detect_config_file_for_particular_Vehicle_Model)
{
    ASSERT_THAT(mConfigPathTypeChecker.isConfigFileForVehicleModel(
                    mRxVehicleMultipleModelConfigFileName, "G.Cherokee"),
                Eq(true));

    ASSERT_THAT(mConfigPathTypeChecker.isConfigFileForVehicleModel(
                    mRxVehicleMultipleModelConfigFileName, "Some other model"),
                Eq(false));
}

TEST_F(ConfigPathTypeCheckerTest, can_detect_config_file_for_Vehicle_Model_with_Underscore)
{
    ASSERT_THAT(mConfigPathTypeChecker.isConfigFileForVehicleModel(
                    mRxVehicleModelWithUnderscoreConfigFileName, "AA_BB"),
                Eq(true));

    ASSERT_THAT(mConfigPathTypeChecker.isConfigFileForVehicleModel(
                    mRxVehicleModelWithUnderscoreConfigFileName, "AA"),
                Eq(false));
}

TEST_F(ConfigPathTypeCheckerTest, can_detect_config_file_for_particular_Vehicle_Line)
{
    ASSERT_THAT(
        mConfigPathTypeChecker.isConfigFileForVehicleModel(mRxVehicleLineConfigFileName, "1A"),
        Eq(true));
}

TEST_F(ConfigPathTypeCheckerTest, can_detect_config_file_for_particular_Pnet_Vehicle_Line)
{
    ASSERT_THAT(
        mConfigPathTypeChecker.isConfigFileForVehicleModel(mRxVehiclePnetLineConfigFileName, "1A"),
        Eq(true));
}

TEST_F(ConfigPathTypeCheckerTest, can_detect_RX_config_file)
{
    ASSERT_THAT(mConfigPathTypeChecker.isRxConfigFile(mRxVehicleLineConfigFileName), Eq(true));
}

TEST_F(ConfigPathTypeCheckerTest, can_detect_TX_config_file)
{
    ASSERT_THAT(mConfigPathTypeChecker.isTxConfigFile(mTxVehicleLineConfigFileName), Eq(true));
}

TEST_F(ConfigPathTypeCheckerTest, can_detect_VehicleLine_config_file_type)
{
    ASSERT_THAT(mConfigPathTypeChecker.isVehicleLineConfigFile(mRxVehicleLineConfigFileName),
                Eq(true));
}

TEST_F(ConfigPathTypeCheckerTest, can_detect_PnetVehicleLine_config_file_type)
{
    ASSERT_THAT(
        mConfigPathTypeChecker.isPnetVehicleLineConfigFile(mRxVehiclePnetLineConfigFileName),
        Eq(true));
}

TEST_F(ConfigPathTypeCheckerTest, can_detect_config_file_for_particular_Fnum)
{
    const std::string fnum{"56453030"};
    ASSERT_THAT(mConfigPathTypeChecker.isConfigFileForFnum(mFnumConfigFileName, fnum), Eq(true));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
