/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "SAD_v2/AutoMode/HDCC/TRSC-CVPM/HDCC_TRSC_CVPM_Activate_Camera_Screen_By_ReverseGear_REF_17176.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_TRSC_CVPM_Activate_Camera_Screen_By_ReverseGear_REF_17176_TEST : public ::testing::Test {
protected:
    HDCC_TRSC_CVPM_Activate_Camera_Screen_By_ReverseGear_REF_17176 mActivateInAutoMode;
};

TEST_F(HDCC_TRSC_CVPM_Activate_Camera_Screen_By_ReverseGear_REF_17176_TEST, test)
{
    mActivateInAutoMode.setUpTransmission(ETransmissionEquipped::MANUAL);
    mActivateInAutoMode.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
