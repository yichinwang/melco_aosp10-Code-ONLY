/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DTC/DTCManager/VehicleConfigMismatchDetector.h"
#include "CpuComInteraction/MockIDTCNotificationSender.h"
#include "DTC/CameraFailureDetection/MockIDtcCodeProvider.h"
#include "DTC/DTCManager/MockIVehicleConfigurationMismatch.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;
using ::testing::Return;

namespace {
const DtcCode DTC_MISCONFIGURATION_CODE{0xA2, 0x3B, 0x00};
}  // namespace

class VehicleConfigMismatchDetectorTest : public ::testing::Test {
protected:
    MockIDTCNotificationSender mMockIDTCNotificationSender;
    MockIDtcCodeProvider mMockIDtcCodeProvider;
    std::shared_ptr<MockIVehicleConfigurationMismatch> mMockIVehicleConfigurationMismatch =
        std::make_shared<MockIVehicleConfigurationMismatch>();
};

TEST_F(VehicleConfigMismatchDetectorTest, vehicle_configuration_is_match)
{
    VehicleConfigMismatchDetector vehicleConfigMismatchDetector{
        mMockIDTCNotificationSender, mMockIDtcCodeProvider,
        std::weak_ptr<MockIVehicleConfigurationMismatch>(mMockIVehicleConfigurationMismatch)};

    EXPECT_CALL(*mMockIVehicleConfigurationMismatch, isVehicleConfigurationMatch())
        .Times(1)
        .WillOnce(Return(true));

    EXPECT_CALL(mMockIDtcCodeProvider, getDtcCode(FailureDetectionType::Misconfiguration))
        .Times(1)
        .WillOnce(Return(DTC_MISCONFIGURATION_CODE));

    EXPECT_CALL(mMockIDTCNotificationSender,
                sendDTCNotification(DTC_MISCONFIGURATION_CODE, EDTCStatus::RESTORE))
        .Times(1)
        .WillOnce(Return(true));

    vehicleConfigMismatchDetector.detectVehicleConfigurationMismatch();
}

TEST_F(VehicleConfigMismatchDetectorTest, vehicle_configuration_is_mismatch)
{
    VehicleConfigMismatchDetector vehicleConfigMismatchDetector{
        mMockIDTCNotificationSender, mMockIDtcCodeProvider,
        std::weak_ptr<MockIVehicleConfigurationMismatch>(mMockIVehicleConfigurationMismatch)};

    EXPECT_CALL(*mMockIVehicleConfigurationMismatch, isVehicleConfigurationMatch())
        .Times(1)
        .WillOnce(Return(false));

    EXPECT_CALL(mMockIDtcCodeProvider, getDtcCode(FailureDetectionType::Misconfiguration))
        .Times(1)
        .WillOnce(Return(DTC_MISCONFIGURATION_CODE));

    EXPECT_CALL(mMockIDTCNotificationSender,
                sendDTCNotification(DTC_MISCONFIGURATION_CODE, EDTCStatus::OCCUR))
        .Times(1)
        .WillOnce(Return(true));

    vehicleConfigMismatchDetector.detectVehicleConfigurationMismatch();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
