/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_Activate_Camera_Screen_By_ReverseGear_REF_15360.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

TEST(HDCC_DRVC_Activate_Camera_Screen_By_ReverseGear_REF_15360_TEST, test)
{
    HDCC_DRVC_Activate_Camera_Screen_By_ReverseGear_REF_15360 mActivateInAutoMode;

    mActivateInAutoMode.setUpTransmission(ETransmissionEquipped::MANUAL);

    mActivateInAutoMode.setUpSequence();
    mActivateInAutoMode.startSequence();

    mActivateInAutoMode.stopSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com