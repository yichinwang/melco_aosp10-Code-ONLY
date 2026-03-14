#include <gtest/gtest.h>

#include "AutomaticMode/MockIEngineStatusChangeListener.h"
#include "CpuComInteraction/EInteractionIgnition.h"
#include "CpuComInteraction/EngineStatusHandlerDecorator.h"
#include "CpuComInteraction/InteractionStatusHandler.h"
#include "CpuComInteraction/MockICpuComHandler.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class EngineStatusHandlerDecoratorTest : public ::testing::Test {
protected:
    EngineStatusHandlerDecoratorTest()
        : mCpuComHandler{INTERACTION_STATUS_NOTIFICATION}
        , mEngineStatusHandler{mCpuComHandler, mEngineStatusListener}
    {
    }

    MockICpuComHandler mCpuComHandler;
    MockIEngineStatusChangeListener mEngineStatusListener;

    EngineStatusHandlerDecorator mEngineStatusHandler;
};

TEST_F(EngineStatusHandlerDecoratorTest, getCommand)
{
    mCpuComHandler.delegateCalls();

    EXPECT_EQ(INTERACTION_STATUS_NOTIFICATION, mEngineStatusHandler.getCommand());
}

TEST_F(EngineStatusHandlerDecoratorTest, process_delegated_handle_failed)
{
    EXPECT_CALL(mCpuComHandler, process(::testing::_)).WillOnce(::testing::Return(false));

    EXPECT_FALSE(mEngineStatusHandler.process({}));
}

TEST_F(EngineStatusHandlerDecoratorTest, process_invalid_size)
{
    EXPECT_CALL(mCpuComHandler, process(::testing::_)).WillOnce(::testing::Return(true));

    EXPECT_FALSE(mEngineStatusHandler.process({}));
}

TEST_F(EngineStatusHandlerDecoratorTest, process_engine_not_started)
{
    EXPECT_CALL(mCpuComHandler, process(::testing::_)).WillOnce(::testing::Return(true));

    std::vector<uint8_t> payload(2, 0);
    payload[INTERACTION_IGNITION_STATUS] = static_cast<uint8_t>(EInteractionIgnition::PRE_START);

    EXPECT_TRUE(mEngineStatusHandler.process(payload));
}

TEST_F(EngineStatusHandlerDecoratorTest, process_engine_on_off)
{
    EXPECT_CALL(mCpuComHandler, process(::testing::_)).WillRepeatedly(::testing::Return(true));

    std::vector<uint8_t> payload(2, 0);
    payload[INTERACTION_IGNITION_STATUS] = static_cast<uint8_t>(EInteractionIgnition::ON_ENGINE_ON);

    EXPECT_CALL(mEngineStatusListener, onEngineStatusChanged(false));
    EXPECT_CALL(mEngineStatusListener, onEngineStatusChanged(true));

    EXPECT_TRUE(mEngineStatusHandler.process(payload));
    payload[INTERACTION_IGNITION_STATUS] = static_cast<uint8_t>(EInteractionIgnition::PRE_OFF);
    EXPECT_TRUE(mEngineStatusHandler.process(payload));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
