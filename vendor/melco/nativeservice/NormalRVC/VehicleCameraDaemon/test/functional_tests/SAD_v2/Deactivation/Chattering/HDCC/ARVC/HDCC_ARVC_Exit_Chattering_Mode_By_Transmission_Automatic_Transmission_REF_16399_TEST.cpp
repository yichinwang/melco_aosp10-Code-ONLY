/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_Exit_Chattering_Mode_By_Transmission_Automatic_Transmission_REF_16399.h"

using namespace ::testing;
using ::android::binder::Status;
namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_ARVC_Exit_Chattering_Mode_By_Transmission_Automatic_Transmission_REF_16399_TEST
    : public ::testing::Test {
protected:
    void TearDown() override { mExitChatteringMode.stopSequence(); }
    HDCC_ARVC_Exit_Chattering_Mode_By_Transmission_Automatic_Transmission_REF_16399
        mExitChatteringMode;
};

TEST_F(HDCC_ARVC_Exit_Chattering_Mode_By_Transmission_Automatic_Transmission_REF_16399_TEST, test)
{
    mExitChatteringMode.setUpSequence();
    mExitChatteringMode.startSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
