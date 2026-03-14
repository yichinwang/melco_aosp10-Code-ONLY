/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_ARVC_Exit_Chattering_Mode_By_Ignition_Automatic_Transmission_REF_16431.h"

#include <gtest/gtest.h>

using namespace ::testing;
using ::android::binder::Status;
namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_ARVC_Exit_Chattering_Mode_By_Ignition_Automatic_Transmission_REF_16431_TEST
    : public ::testing::Test {
protected:
    void TearDown() override { mExitChatteringMode.stopSequence(); }
    HDCC_ARVC_Exit_Chattering_Mode_By_Ignition_Automatic_Transmission_REF_16431 mExitChatteringMode;
};

TEST_F(HDCC_ARVC_Exit_Chattering_Mode_By_Ignition_Automatic_Transmission_REF_16431_TEST, IGN_LK)
{
    mExitChatteringMode.setIgnitionStatus(EIgnitionSR22::IGN_LK);
    mExitChatteringMode.setUpSequence();
    mExitChatteringMode.startSequence();
}

TEST_F(HDCC_ARVC_Exit_Chattering_Mode_By_Ignition_Automatic_Transmission_REF_16431_TEST, START)
{
    mExitChatteringMode.setIgnitionStatus(EIgnitionSR22::START);
    mExitChatteringMode.setUpSequence();
    mExitChatteringMode.startSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
