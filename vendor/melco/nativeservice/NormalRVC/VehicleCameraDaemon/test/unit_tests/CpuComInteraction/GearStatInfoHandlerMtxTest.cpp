/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/GearStatInfoHandlerMtx.h"
#include "AutomaticMode/MockIShiftLeverPositionListener.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;

class GearStatInfoHandlerMtxTest : public ::testing::Test {
protected:
    GearStatInfoHandlerMtx mGearStatInfoHandler;
    ::testing::StrictMock<MockIShiftLeverPositionListener> mShiftLeverPositionListener;

public:
    GearStatInfoHandlerMtxTest() { mGearStatInfoHandler.addListener(mShiftLeverPositionListener); }
};

TEST_F(GearStatInfoHandlerMtxTest, putNotInsertedShiftReverseAndNotNeutral)
{
    mGearStatInfoHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);

    EXPECT_CALL(mShiftLeverPositionListener,
                onShiftLeverPositionNotified(EShiftLeverPosition::DRIVE))
        .Times(1);
    mGearStatInfoHandler.onNeutralStatusNotified(ENeutralStatus::NOT_NEUTRAL);
}

TEST_F(GearStatInfoHandlerMtxTest, putNotInsertedShiftReverseAndNeutral)
{
    mGearStatInfoHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);

    EXPECT_CALL(mShiftLeverPositionListener,
                onShiftLeverPositionNotified(EShiftLeverPosition::NEUTRAL))
        .Times(1);
    mGearStatInfoHandler.onNeutralStatusNotified(ENeutralStatus::NEUTRAL);
}

TEST_F(GearStatInfoHandlerMtxTest, putNotInsertedShiftReverseAndSNANeutral)
{
    mGearStatInfoHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);

    EXPECT_CALL(mShiftLeverPositionListener, onShiftLeverPositionNotified(EShiftLeverPosition::SNA))
        .Times(1);
    mGearStatInfoHandler.onNeutralStatusNotified(ENeutralStatus::SNA);
}

TEST_F(GearStatInfoHandlerMtxTest, putInsertedShiftRevereAndNotNeutral)
{
    mGearStatInfoHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);

    EXPECT_CALL(mShiftLeverPositionListener,
                onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE))
        .Times(1);
    mGearStatInfoHandler.onNeutralStatusNotified(ENeutralStatus::NOT_NEUTRAL);
}

TEST_F(GearStatInfoHandlerMtxTest, putInsertedShiftRevereAndNeutral)
{
    mGearStatInfoHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);

    EXPECT_CALL(mShiftLeverPositionListener,
                onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE))
        .Times(1);
    mGearStatInfoHandler.onNeutralStatusNotified(ENeutralStatus::NEUTRAL);
}

TEST_F(GearStatInfoHandlerMtxTest, putInsertedShiftRevereAndSNANeutral)
{
    mGearStatInfoHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);

    EXPECT_CALL(mShiftLeverPositionListener,
                onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE))
        .Times(1);
    mGearStatInfoHandler.onNeutralStatusNotified(ENeutralStatus::SNA);
}

TEST_F(GearStatInfoHandlerMtxTest, putSNAShiftReverseAndNotNeutral)
{
    mGearStatInfoHandler.onReverseGearStatusNotified(EReverseGearStatus::SNA);

    EXPECT_CALL(mShiftLeverPositionListener, onShiftLeverPositionNotified(EShiftLeverPosition::SNA))
        .Times(1);
    mGearStatInfoHandler.onNeutralStatusNotified(ENeutralStatus::NOT_NEUTRAL);
}

TEST_F(GearStatInfoHandlerMtxTest, putSNAShiftReverseAndNeutral)
{
    mGearStatInfoHandler.onReverseGearStatusNotified(EReverseGearStatus::SNA);

    EXPECT_CALL(mShiftLeverPositionListener,
                onShiftLeverPositionNotified(EShiftLeverPosition::NEUTRAL))
        .Times(1);
    mGearStatInfoHandler.onNeutralStatusNotified(ENeutralStatus::NEUTRAL);
}

TEST_F(GearStatInfoHandlerMtxTest, putSNAShiftReverseAndSNANeutral)
{
    mGearStatInfoHandler.onReverseGearStatusNotified(EReverseGearStatus::SNA);

    EXPECT_CALL(mShiftLeverPositionListener, onShiftLeverPositionNotified(EShiftLeverPosition::SNA))
        .Times(1);
    mGearStatInfoHandler.onNeutralStatusNotified(ENeutralStatus::SNA);
}

TEST_F(GearStatInfoHandlerMtxTest, putOnlyReverseValues)
{
    std::vector<EReverseGearStatus> validReverseValues = {
        EReverseGearStatus::NOT_INSERTED, EReverseGearStatus::INSERTED, EReverseGearStatus::SNA};

    EXPECT_CALL(mShiftLeverPositionListener, onShiftLeverPositionNotified(_)).Times(0);

    for (const auto& val : validReverseValues) {
        mGearStatInfoHandler.onReverseGearStatusNotified(val);
    }
}

TEST_F(GearStatInfoHandlerMtxTest, putOnlyNeutralValues)
{
    std::vector<ENeutralStatus> validNeutralValues = {ENeutralStatus::NOT_NEUTRAL,
                                                      ENeutralStatus::NEUTRAL, ENeutralStatus::SNA};

    EXPECT_CALL(mShiftLeverPositionListener, onShiftLeverPositionNotified(_)).Times(0);

    for (const auto& val : validNeutralValues) {
        mGearStatInfoHandler.onNeutralStatusNotified(val);
    }
}

TEST_F(GearStatInfoHandlerMtxTest, putInvalidValues)
{
    EXPECT_CALL(mShiftLeverPositionListener, onShiftLeverPositionNotified(EShiftLeverPosition::SNA))
        .Times(1);

    mGearStatInfoHandler.onReverseGearStatusNotified(static_cast<EReverseGearStatus>(255));
    mGearStatInfoHandler.onNeutralStatusNotified(static_cast<ENeutralStatus>(255));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
