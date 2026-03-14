/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_Activate_Camera_Screen_By_GearPosition_REF_15361.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

TEST(HDCC_DRVC_Activate_Camera_Screen_By_GearPosition_REF_15361_TEST, test)
{
    HDCC_DRVC_Activate_Camera_Screen_By_GearPosition_REF_15361 mActivateInAutoMode;

    mActivateInAutoMode.setUpTransmission(ETransmissionEquipped::AUTOMATIC);

    mActivateInAutoMode.setUpSequence();
    mActivateInAutoMode.startSequence();

    mActivateInAutoMode.stopSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com