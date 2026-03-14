/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_Exit_Chattering_Mode_By_Speed_Automatic_Transmission_REF_16401.h"

using namespace ::testing;
using ::android::binder::Status;
namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_ARVC_Exit_Chattering_Mode_By_Speed_Automatic_Transmission_REF_16401_TEST
    : public ::testing::Test {
protected:
    void TearDown() override { mExitChatteringMode.stopSequence(); }
    HDCC_ARVC_Exit_Chattering_Mode_By_Speed_Automatic_Transmission_REF_16401 mExitChatteringMode;
};

TEST_F(HDCC_ARVC_Exit_Chattering_Mode_By_Speed_Automatic_Transmission_REF_16401_TEST, maxSpeed)
{
    mExitChatteringMode.setVehicleSpeed(VEH_SPEED_MAX);
    mExitChatteringMode.setUpSequence();
    mExitChatteringMode.startSequence();
}

TEST_F(HDCC_ARVC_Exit_Chattering_Mode_By_Speed_Automatic_Transmission_REF_16401_TEST,
       higherMaxSpeed)
{
    mExitChatteringMode.setVehicleSpeed(VEH_SPEED_MAX + 1);
    mExitChatteringMode.setUpSequence();
    mExitChatteringMode.startSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
