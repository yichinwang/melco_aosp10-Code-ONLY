/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "LVDS/DataAdapters/VehicleUpdate1Adapters/VcTransEquippedAdapter.h"

#include "ConfigProvider/MockITransmissionTypeChecker.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using testing::Return;

class VcTransEquippedAdapterTest : public ::testing::Test {
protected:
    MockITransmissionTypeChecker mTransmissionTypeChecker;
};

TEST_F(VcTransEquippedAdapterTest, getTransmissionEquipped_Manual)
{
    EXPECT_CALL(mTransmissionTypeChecker, isManualTransmission()).WillOnce(Return(true));

    VcTransEquippedAdapter vcTransEquippedAdapter{mTransmissionTypeChecker};

    ASSERT_EQ(vcTransEquippedAdapter.getTransmissionEquipped(), ETransmissionEquipped::MANUAL);
}

TEST_F(VcTransEquippedAdapterTest, getTransmissionEquipped_Automatic)
{
    EXPECT_CALL(mTransmissionTypeChecker, isManualTransmission()).WillOnce(Return(false));

    VcTransEquippedAdapter vcTransEquippedAdapter{mTransmissionTypeChecker};

    ASSERT_EQ(vcTransEquippedAdapter.getTransmissionEquipped(), ETransmissionEquipped::AUTOMATIC);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
