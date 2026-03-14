/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_TRSC_RVCM_Notifing_NCS_With_DynamicGridSts_REF_18109.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_TRSC_RVCM_Notifing_NCS_With_DynamicGridSts_REF_18109_TEST : public ::testing::Test {
protected:
    HDCC_TRSC_RVCM_Notifing_NCS_With_DynamicGridSts_REF_18109 mNotifyNCS;

protected:
    void SetUp() override
    {
        EXPECT_CALL(mNotifyNCS.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));

        EXPECT_CALL(mNotifyNCS.getQCarCamMock(), qcarcam_s_param(HANDLER, _, _))
            .Times(testing::AnyNumber());
    }
};

TEST_F(HDCC_TRSC_RVCM_Notifing_NCS_With_DynamicGridSts_REF_18109_TEST, GuidelineTrue)
{
    mNotifyNCS.setDynamicGridStatus(EDynamicGridSts::ON);
    mNotifyNCS.setUpSequence();
}

TEST_F(HDCC_TRSC_RVCM_Notifing_NCS_With_DynamicGridSts_REF_18109_TEST, GuidelineFalse)
{
    mNotifyNCS.setDynamicGridStatus(EDynamicGridSts::OFF);
    mNotifyNCS.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
