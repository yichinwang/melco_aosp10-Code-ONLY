/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_CHMSL_Default_guidanceline_setting_REF_20498.h"

using namespace ::testing;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_CHMSL_Default_guidanceline_setting_REF_20498_TEST
    : public ::testing::TestWithParam<vehiclepwrmgr::common::EVpdState> {
protected:
    void SetUp()
    {
        // getByte() is called with lots of PROXIes which are not interested here.
        // But in order not to fail VehicleConfigMock should expect calls with any parameter.
        EXPECT_CALL(mSettings.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));

        // load backup settings
        EXPECT_CALL(mSettings.getAndroidInitMock(), property_get(_, _, _))
            .WillRepeatedly(Return(1));
        EXPECT_CALL(mSettings.getAndroidInitMock(), property_set(_, _)).WillRepeatedly(Return(1));
    }

protected:
    HDCC_CHMSL_Default_guidanceline_setting_REF_20498 mSettings;
};

INSTANTIATE_TEST_CASE_P(PowerType,
                        HDCC_CHMSL_Default_guidanceline_setting_REF_20498_TEST,
                        testing::Values(vehiclepwrmgr::common::EVpdState::APP_START_COLDBOOT,
                                        vehiclepwrmgr::common::EVpdState::APP_RESUME,
                                        vehiclepwrmgr::common::EVpdState::APP_RESTART,
                                        vehiclepwrmgr::common::EVpdState::APP_STOP));

TEST_P(HDCC_CHMSL_Default_guidanceline_setting_REF_20498_TEST, test)
{
    mSettings.setPowerManagerState(GetParam());
    mSettings.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
