/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_Enter_Chattering_Mode_Manual_Transmission_REF_16333.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_DRVC_Enter_Chattering_Mode_Manual_Transmission_REF_16333_TEST : public ::testing::Test {
protected:
    HDCC_DRVC_Enter_Chattering_Mode_Manual_Transmission_REF_16333 mEnterChatteringMode;
};

TEST_F(HDCC_DRVC_Enter_Chattering_Mode_Manual_Transmission_REF_16333_TEST, test)
{
    mEnterChatteringMode.setUpSequence();
    mEnterChatteringMode.startSequence();
    mEnterChatteringMode.stopSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com