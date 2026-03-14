/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SAD_v2/General/DT25/DRVC/DT25_DRVC_Camera_Not_In_Position_REF_27922.h"
#include "SAD_v2/AutoMode/DT25/DRVC/DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502.h"
#include "SAD_v2/CameraSystemStartup/DT25/DT25_DRVC_TRSC_RVCM_CVADAS_AUX_Collect_Car_Signals_REF_27616.h"
#include "SAD_v2/ManualMode/DT25/DRVC/DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571.h"
#include "gtest/gtest-param-test.h"
#include "gtest/gtest-typed-test.h"

namespace com::mitsubishielectric::ahu::normalrvc {

template <class TBaseSequence>
class DT25_DRVC_Camera_Not_In_Position_REF_27922_TEST : public testing::Test {
protected:
    DT25_DRVC_Camera_Not_In_Position_REF_27922<TBaseSequence> mDB;
};

using TriggerTestTypes =
    ::testing::Types<DT25_DRVC_TRSC_RVCM_CVADAS_AUX_Collect_Car_Signals_REF_27616,
                     DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571,
                     DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502>;

TYPED_TEST_SUITE(DT25_DRVC_Camera_Not_In_Position_REF_27922_TEST, TriggerTestTypes);

TYPED_TEST(DT25_DRVC_Camera_Not_In_Position_REF_27922_TEST, test_hatch_opened)
{
    DT25_DRVC_Camera_Not_In_Position_REF_27922<TypeParam>& DB = this->mDB;
    DB.setHatchStatus(HATCH_OPENED);
    DB.setUpSuppression();
    DB.setUpSequence();
    DB.startSequence();
    DB.stopSequence();
}

TYPED_TEST(DT25_DRVC_Camera_Not_In_Position_REF_27922_TEST, test_hatch_closed)
{
    DT25_DRVC_Camera_Not_In_Position_REF_27922<TypeParam>& DB = this->mDB;
    DB.setHatchStatus(HATCH_CLOSED);
    DB.setUpSuppression();
    DB.setUpSequence();
    DB.startSequence();
    DB.stopSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
