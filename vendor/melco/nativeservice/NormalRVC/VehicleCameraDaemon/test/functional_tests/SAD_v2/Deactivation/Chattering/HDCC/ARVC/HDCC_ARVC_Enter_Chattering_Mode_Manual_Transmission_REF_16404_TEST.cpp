/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_Enter_Chattering_Mode_Manual_Transmission_REF_16404.h"

using namespace ::testing;
using ::android::binder::Status;
namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_ARVC_Enter_Chattering_Mode_Manual_Transmission_REF_16404_TEST : public ::testing::Test {
protected:
    void TearDown() override { mEnterChatteringMode.stopSequence(); }
    HDCC_ARVC_Enter_Chattering_Mode_Manual_Transmission_REF_16404 mEnterChatteringMode;
};

TEST_F(HDCC_ARVC_Enter_Chattering_Mode_Manual_Transmission_REF_16404_TEST, test)
{
    mEnterChatteringMode.setUpSequence();
    mEnterChatteringMode.startSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
