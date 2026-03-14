/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_SVC_Activate_Camera_Screen_By_ReverseGear_REF_15362.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_SVC_Activate_Camera_Screen_By_ReverseGear_REF_15362_TEST : public ::testing::Test {
public:
    void TearDown() override { mActivateInAutoMode.stopSequence(); }

protected:
    HDCC_SVC_Activate_Camera_Screen_By_ReverseGear_REF_15362 mActivateInAutoMode;
};

TEST_F(HDCC_SVC_Activate_Camera_Screen_By_ReverseGear_REF_15362_TEST, test)
{
    mActivateInAutoMode.setUpTransmission(ETransmissionEquipped::MANUAL);
    mActivateInAutoMode.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
