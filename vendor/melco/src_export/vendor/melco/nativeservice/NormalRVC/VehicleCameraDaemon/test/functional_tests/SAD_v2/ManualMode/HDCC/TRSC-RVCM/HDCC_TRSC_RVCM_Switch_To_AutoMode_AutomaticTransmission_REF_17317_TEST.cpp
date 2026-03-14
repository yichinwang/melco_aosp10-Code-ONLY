/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_TRSC_RVCM_Switch_To_AutoMode_AutomaticTransmission_REF_17317.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

TEST(HDCC_TRSC_RVCM_Switch_To_AutoMode_AutomaticTransmission_REF_17317_TEST, test)
{
    HDCC_TRSC_RVCM_Switch_To_AutoMode_AutomaticTransmission_REF_17317 mSwitchToAutomatic;
    EXPECT_CALL(mSwitchToAutomatic.getVehicleConfigMock(), getByte(_, _))
        .WillRepeatedly(Return(common::ERR_SUCCESS));

    EXPECT_CALL(mSwitchToAutomatic.getQCarCamMock(), qcarcam_s_param(HANDLER, _, _))
        .Times(testing::AnyNumber());

    mSwitchToAutomatic.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
