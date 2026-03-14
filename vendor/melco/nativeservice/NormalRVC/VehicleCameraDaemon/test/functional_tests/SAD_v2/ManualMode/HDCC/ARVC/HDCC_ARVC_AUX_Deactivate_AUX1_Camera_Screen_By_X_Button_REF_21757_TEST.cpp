/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_AUX_Deactivate_AUX1_Camera_Screen_By_X_Button_REF_21757.h"

using namespace ::testing;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_ARVC_AUX_Deactivate_AUX1_Camera_Screen_By_X_Button_REF_21757_TEST
    : public ::testing::Test {
protected:
    HDCC_ARVC_AUX_Deactivate_AUX1_Camera_Screen_By_X_Button_REF_21757 mDeactivateAUXByXButton;
};

TEST_F(HDCC_ARVC_AUX_Deactivate_AUX1_Camera_Screen_By_X_Button_REF_21757_TEST,
       deactivate_by_x_button_DJ)
{
    mDeactivateAUXByXButton.setUpCarline(VehicleLineIdSR22::VL_DJ);
    mDeactivateAUXByXButton.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);

    mDeactivateAUXByXButton.setUpSequence();
    mDeactivateAUXByXButton.startSequence();

    mDeactivateAUXByXButton.stopSequence();
}

TEST_F(HDCC_ARVC_AUX_Deactivate_AUX1_Camera_Screen_By_X_Button_REF_21757_TEST,
       deactivate_by_x_button_D2)
{
    mDeactivateAUXByXButton.setUpCarline(VehicleLineIdSR22::VL_D2);
    mDeactivateAUXByXButton.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);

    mDeactivateAUXByXButton.setUpSequence();
    mDeactivateAUXByXButton.startSequence();

    mDeactivateAUXByXButton.stopSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
