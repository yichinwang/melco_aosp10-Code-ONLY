/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_Activate_camera_by_camera_icon_REF_15999.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_ARVC_Activate_camera_by_camera_icon_REF_15999_TEST : public ::testing::Test {
protected:
    HDCC_ARVC_Activate_camera_by_camera_icon_REF_15999 mActivateInManualMode;
};

TEST_F(HDCC_ARVC_Activate_camera_by_camera_icon_REF_15999_TEST, automatic_trans_test)
{
    mActivateInManualMode.setUpTransmission(ETransmissionEquipped::AUTOMATIC);
    mActivateInManualMode.setUpSequence();
    mActivateInManualMode.startSequence();

    mActivateInManualMode.stopSequence();
}

TEST_F(HDCC_ARVC_Activate_camera_by_camera_icon_REF_15999_TEST, manual_trans_test)
{
    mActivateInManualMode.setUpTransmission(ETransmissionEquipped::MANUAL);
    mActivateInManualMode.setUpSequence();
    mActivateInManualMode.startSequence();

    mActivateInManualMode.stopSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
