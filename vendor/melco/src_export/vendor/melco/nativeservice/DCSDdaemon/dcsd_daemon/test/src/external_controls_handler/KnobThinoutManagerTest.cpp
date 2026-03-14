/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DcsdKnobThinoutMock.h"
#include "DcsdParserMock.h"
#include "IDcsdKnobListenerMock.h"
#include "knob_thinout_manager.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace ::testing;

class KnobThinoutManagerTest : public ::testing::Test {
public:
protected:
    DcsdParserMock mDcsdParserMock;
    DcsdKnobThinoutMock mDcsdKnobThinoutTuneMock;
    DcsdKnobThinoutMock mDcsdKnobThinoutVolumeMock;
};

TEST_F(KnobThinoutManagerTest, KnobThinoutManagerNotifyTest)
{
    KnobThinoutManager knobThinoutManager{mDcsdParserMock, mDcsdKnobThinoutTuneMock,
                                          mDcsdKnobThinoutVolumeMock};
    DcsdEvent dcsdEvent{};
    const uint8_t KNOB_CTRL_ID = 0x21;
    dcsdEvent.id = KNOB_CTRL_ID;
    dcsdEvent.data = std::vector<uint8_t>{1, 2, 3};
    std::shared_ptr<DcsdMessageObject> result = nullptr;
    result = std::shared_ptr<DcsdMessageObject>(new DcsdTouchLite(dcsdEvent));
    EXPECT_CALL(mDcsdParserMock, parse(_)).WillOnce(Return(result));
    EXPECT_CALL(mDcsdKnobThinoutTuneMock, queueKnobData(_, _)).Times(1);
    EXPECT_CALL(mDcsdKnobThinoutVolumeMock, queueKnobData(_, _)).Times(1);
    knobThinoutManager.notify(dcsdEvent);
}

TEST_F(KnobThinoutManagerTest, KnobThinoutManagerNotifyEmptyMsgTest)
{
    KnobThinoutManager knobThinoutManager{mDcsdParserMock, mDcsdKnobThinoutTuneMock,
                                          mDcsdKnobThinoutVolumeMock};
    DcsdEvent dcsdEvent{};
    const uint8_t KNOB_CTRL_ID = 0x21;
    dcsdEvent.id = KNOB_CTRL_ID;
    EXPECT_CALL(mDcsdParserMock, parse(_)).WillOnce(Return(nullptr));
    knobThinoutManager.notify(dcsdEvent);
}

TEST_F(KnobThinoutManagerTest, RegisterTuneKnobThinoutListenerTest)
{
    KnobThinoutManager knobThinoutManager{mDcsdParserMock, mDcsdKnobThinoutTuneMock,
                                          mDcsdKnobThinoutVolumeMock};
    std::shared_ptr<DcsdKnobListenerMock> dcsdKnobListenerMock;
    EXPECT_CALL(mDcsdKnobThinoutTuneMock, registerListener(_)).Times(1);
    EXPECT_CALL(mDcsdKnobThinoutVolumeMock, registerListener(_)).Times(0);
    knobThinoutManager.registerTuneKnobThinoutListener(dcsdKnobListenerMock);
}

TEST_F(KnobThinoutManagerTest, RegisterVolumeKnobThinoutListenerTest)
{
    KnobThinoutManager knobThinoutManager{mDcsdParserMock, mDcsdKnobThinoutTuneMock,
                                          mDcsdKnobThinoutVolumeMock};
    std::shared_ptr<DcsdKnobListenerMock> dcsdKnobListenerMock;
    EXPECT_CALL(mDcsdKnobThinoutVolumeMock, registerListener(_)).Times(1);
    EXPECT_CALL(mDcsdKnobThinoutTuneMock, registerListener(_)).Times(0);
    knobThinoutManager.registerVolumeKnobThinoutListener(dcsdKnobListenerMock);
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com