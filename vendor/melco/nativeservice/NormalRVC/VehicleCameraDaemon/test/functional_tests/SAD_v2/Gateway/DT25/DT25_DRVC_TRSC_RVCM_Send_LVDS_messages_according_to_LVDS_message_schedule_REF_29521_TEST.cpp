/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SAD_v2/Gateway/DT25/DT25_DRVC_TRSC_RVCM_Send_LVDS_messages_according_to_LVDS_message_schedule_REF_29521.h"
#include "SAD_v2/FunctionalTestsMaps.h"
#include <gtest/gtest.h>
#include <string>

typedef DT25_DRVC_TRSC_RVCM_Send_LVDS_Messages_to_RVCM_According_to_LVDS_Message_Schedule_REF_29521
    DB_REF_29521;

namespace com::mitsubishielectric::ahu::normalrvc {
class
    DT25_DRVC_TRSC_RVCM_Send_LVDS_Messages_to_RVCM_According_to_LVDS_Message_Schedule_REF_29521_TEST
    : public ::testing::TestWithParam<std::tuple<CamType, DB_REF_29521::TestScenario>> {
protected:
    DB_REF_29521 mDB;
};

TEST_P(
    DT25_DRVC_TRSC_RVCM_Send_LVDS_Messages_to_RVCM_According_to_LVDS_Message_Schedule_REF_29521_TEST,
    Test)
{
    mDB.setTestScenario(std::get<DB_REF_29521::TestScenario>(GetParam()));
    mDB.setUpMainCameraType(std::get<CamType>(GetParam()));
    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();
    mDB.stopSequence();
}

auto paramPrinter =
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_Send_LVDS_Messages_to_RVCM_According_to_LVDS_Message_Schedule_REF_29521_TEST::
            ParamType>& info) {
        auto cameraNameIt = CAMERA_TYPE_NAMES.find(std::get<CamType>(info.param));

        std::string scenario{"undefined"};
        switch (std::get<DB_REF_29521::TestScenario>(info.param)) {
        case DB_REF_29521::TestScenario::TS_OPTIMISTIC:
            scenario = "optimistic";
            break;
        case DB_REF_29521::TestScenario::TS_STOP_ON_MISSING_VIDEO:
            scenario = "video_input_missing";
            break;
        }

        static int index = 0;
        std::string testName{std::to_string(index++)};
        if (cameraNameIt != CAMERA_TYPE_NAMES.end()) {
            testName = cameraNameIt->second + "_" + scenario;
        }

        return testName;
    };

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_Send_LVDS_Messages_to_RVCM_According_to_LVDS_Message_Schedule_REF_29521_TEST,
    testing::Combine(testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
                     testing::Values(DB_REF_29521::TestScenario::TS_OPTIMISTIC,
                                     DB_REF_29521::TestScenario::TS_STOP_ON_MISSING_VIDEO)),
    paramPrinter);

}  // namespace com::mitsubishielectric::ahu::normalrvc
