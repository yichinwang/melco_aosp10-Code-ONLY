/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_SVC_Activate_Camera_Screen_By_GearPosition_REF_15364.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_SVC_Activate_Camera_Screen_By_GearPosition_REF_15364_TEST : public ::testing::Test {
public:
    void TearDown() override { mActivateInAutoMode.stopSequence(); }

protected:
    HDCC_SVC_Activate_Camera_Screen_By_GearPosition_REF_15364 mActivateInAutoMode;
};

TEST_F(HDCC_SVC_Activate_Camera_Screen_By_GearPosition_REF_15364_TEST, test)
{
    mActivateInAutoMode.setUpTransmission(ETransmissionEquipped::AUTOMATIC);
    mActivateInAutoMode.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
