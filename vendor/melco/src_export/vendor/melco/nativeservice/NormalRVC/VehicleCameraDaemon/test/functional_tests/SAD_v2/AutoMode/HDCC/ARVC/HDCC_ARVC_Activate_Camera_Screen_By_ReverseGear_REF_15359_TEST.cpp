/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_Activate_Camera_Screen_By_ReverseGear_REF_15359.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_ARVC_Activate_Camera_Screen_By_ReverseGear_REF_15359_TEST : public ::testing::Test {
protected:
    HDCC_ARVC_Activate_Camera_Screen_By_ReverseGear_REF_15359 mActivateInAutoMode;
};

TEST_F(HDCC_ARVC_Activate_Camera_Screen_By_ReverseGear_REF_15359_TEST, test)
{
    mActivateInAutoMode.setUpTransmission(ETransmissionEquipped::MANUAL);
    mActivateInAutoMode.setUpSequence();
    mActivateInAutoMode.startSequence();

    mActivateInAutoMode.stopSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
