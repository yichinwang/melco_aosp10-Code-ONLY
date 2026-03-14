/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_TRSC_RVCM_NCD_Set_Dynamic_Gridline_REF_18008.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_TRSC_RVCM_NCD_Set_Dynamic_Gridline_REF_18008_TEST : public ::testing::Test {
protected:
    HDCC_TRSC_RVCM_NCD_Set_Dynamic_Gridline_REF_18008 mSetDynamicGridline;

protected:
    void SetUp() override
    {
        EXPECT_CALL(mSetDynamicGridline.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));

        EXPECT_CALL(mSetDynamicGridline.getQCarCamMock(), qcarcam_s_param(HANDLER, _, _))
            .Times(testing::AnyNumber());
    }
};

TEST_F(HDCC_TRSC_RVCM_NCD_Set_Dynamic_Gridline_REF_18008_TEST, GuidelineFalse)
{
    mSetDynamicGridline.setGuideLineStatus(false);
    mSetDynamicGridline.setUpSequence();
}

TEST_F(HDCC_TRSC_RVCM_NCD_Set_Dynamic_Gridline_REF_18008_TEST, GuidelineTrue)
{
    mSetDynamicGridline.setGuideLineStatus(true);
    mSetDynamicGridline.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
