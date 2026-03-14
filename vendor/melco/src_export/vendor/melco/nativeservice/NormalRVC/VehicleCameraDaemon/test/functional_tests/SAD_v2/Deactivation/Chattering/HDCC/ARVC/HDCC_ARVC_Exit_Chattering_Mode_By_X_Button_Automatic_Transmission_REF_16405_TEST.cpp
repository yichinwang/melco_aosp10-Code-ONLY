/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_Exit_Chattering_Mode_By_X_Button_Automatic_Transmission_REF_16405.h"

using namespace ::testing;
using ::android::binder::Status;
namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_ARVC_Exit_Chattering_Mode_By_X_Button_Automatic_Transmission_REF_16405_TEST
    : public ::testing::Test {
protected:
    HDCC_ARVC_Exit_Chattering_Mode_By_X_Button_Automatic_Transmission_REF_16405 mExitChatteringMode;
};

TEST_F(HDCC_ARVC_Exit_Chattering_Mode_By_X_Button_Automatic_Transmission_REF_16405_TEST, test)
{
    mExitChatteringMode.setUpSequence();
    mExitChatteringMode.startSequence();

    mExitChatteringMode.stopSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com