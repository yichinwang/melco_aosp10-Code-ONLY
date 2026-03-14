/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IoDeviceMock.h"
#include "MutexWrapperMock.h"
#include "WaitWrapperMock.h"
#include "logdog_adapter_impl.h"
#include "lvds_serializer.h"
#include "mock/mock_IPeriodicTaskExecutor.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace ::testing;

class SerializerEventListenerMock : public ISerializerEventListener {
public:
    MOCK_METHOD1(onLinkStateChanged, void(bool));
};

class LvdsSerializerTest : public ::testing::Test {
public:
    LvdsSerializerTest()
    {
        constexpr uint32_t DCSD_REG_LOGDOG_ID = 1167;
        mLogdogRegistersAdapterImpl = std::make_shared<LogdogAdapterImpl>(DCSD_REG_LOGDOG_ID);
    }

protected:
    NiceMock<IoDeviceMock> mIoDeviceMock;
    NiceMock<common::mock_IPeriodicTaskExecutor> mPereodicTaskExecutorMock;
    NiceMock<WaitWrapperMock> mWaitWrapperMock;
    NiceMock<MutexWrapperMock> mMutexWrapperMock;
    std::shared_ptr<LogdogAdapterImpl> mLogdogRegistersAdapterImpl;
};

TEST_F(LvdsSerializerTest, LVDSSerializerStartTest)
{
    LVDSSerializer lvdsSerializer{mIoDeviceMock, mPereodicTaskExecutorMock, mWaitWrapperMock,
                                  mMutexWrapperMock, mLogdogRegistersAdapterImpl};
    std::promise<void> pr;
    std::future<void> future{pr.get_future()};
    pr.set_value();
    EXPECT_CALL(mPereodicTaskExecutorMock, submit(_, _))
        .WillOnce(Return(ByMove(std::move(future))));
    lvdsSerializer.start();
}

TEST_F(LvdsSerializerTest, SubmitedTaskRegisterListenerTest)
{
    LVDSSerializer lvdsSerializer{mIoDeviceMock, mPereodicTaskExecutorMock, mWaitWrapperMock,
                                  mMutexWrapperMock, mLogdogRegistersAdapterImpl};
    std::function<void(void)> task;
    std::function<bool(void)> predicate;
    std::promise<void> pr;
    std::future<void> future{pr.get_future()};
    pr.set_value();
    EXPECT_CALL(mPereodicTaskExecutorMock, submit(_, _))
        .WillOnce(
            DoAll(SaveArg<0>(&task), SaveArg<1>(&predicate), Return(ByMove(std::move(future)))));
    lvdsSerializer.start();

    std::shared_ptr<SerializerEventListenerMock> serializerEventListenerMock =
        std::make_shared<SerializerEventListenerMock>();
    constexpr int CHAR_ARRAY_SIZE = 4;
    EXPECT_CALL(mIoDeviceMock, read(_, _, _)).WillOnce(Invoke([](int, void* charPointer, int) {
        char* charArray = static_cast<char*>(charPointer);
        char readValue[CHAR_ARRAY_SIZE + 1]{'1', '1', '1', '1', '\0'};
        for (uint32_t i = 0; i <= CHAR_ARRAY_SIZE; ++i) {
            charArray[i] = readValue[i];
        }
        return CHAR_ARRAY_SIZE;
    }));
    EXPECT_CALL(*serializerEventListenerMock, onLinkStateChanged(_)).Times(1);
    lvdsSerializer.registerListener(serializerEventListenerMock);
    task();
}

TEST_F(LvdsSerializerTest, OnSystemStateChangeTaskTest)
{
    LVDSSerializer lvdsSerializer{mIoDeviceMock, mPereodicTaskExecutorMock, mWaitWrapperMock,
                                  mMutexWrapperMock, mLogdogRegistersAdapterImpl};
    std::function<void(void)> task;
    std::function<bool(void)> predicate;
    std::promise<void> pr;
    std::future<void> future{pr.get_future()};
    pr.set_value();
    EXPECT_CALL(mPereodicTaskExecutorMock, submit(_, _))
        .WillOnce(
            DoAll(SaveArg<0>(&task), SaveArg<1>(&predicate), Return(ByMove(std::move(future)))));
    lvdsSerializer.start();

    constexpr int CHAR_ARRAY_SIZE = 4;
    EXPECT_CALL(mIoDeviceMock, read(_, _, _)).WillOnce(Invoke([](int, void* charPointer, int) {
        char* charArray = static_cast<char*>(charPointer);
        char readValue[CHAR_ARRAY_SIZE + 1]{'0', '0', '0', '0', '\0'};
        for (uint32_t i = 0; i <= CHAR_ARRAY_SIZE; ++i) {
            charArray[i] = readValue[i];
        }
        return CHAR_ARRAY_SIZE;
    }));
    lvdsSerializer.onSystemStateChange(EVpdState::APP_RESUME);
    constexpr int POLL_STR_DELAY_MS = 1200;
    EXPECT_CALL(mWaitWrapperMock, sleepForMs(POLL_STR_DELAY_MS)).Times(1);
    task();
}

TEST_F(LvdsSerializerTest, TaskPredicateTest)
{
    std::unique_ptr<LVDSSerializer> lvdsSerializer =
        std::make_unique<LVDSSerializer>(mIoDeviceMock, mPereodicTaskExecutorMock, mWaitWrapperMock,
                                         mMutexWrapperMock, mLogdogRegistersAdapterImpl);
    std::function<void(void)> task;
    std::function<bool(void)> predicate;
    std::promise<void> pr;
    std::future<void> future{pr.get_future()};
    pr.set_value();
    EXPECT_CALL(mPereodicTaskExecutorMock, submit(_, _))
        .WillOnce(
            DoAll(SaveArg<0>(&task), SaveArg<1>(&predicate), Return(ByMove(std::move(future)))));
    lvdsSerializer->start();
    std::thread th{[predicate]() {
        while (predicate()) {
        }
    }};
    lvdsSerializer.reset();
    if (th.joinable()) {
        th.join();
    }
}

TEST_F(LvdsSerializerTest, OnInitializationTest)
{
    std::unique_ptr<LVDSSerializer> lvdsSerializer =
        std::make_unique<LVDSSerializer>(mIoDeviceMock, mPereodicTaskExecutorMock, mWaitWrapperMock,
                                         mMutexWrapperMock, mLogdogRegistersAdapterImpl);
    std::function<void(void)> task;
    std::function<bool(void)> predicate;
    std::promise<void> pr;
    std::future<void> future{pr.get_future()};
    pr.set_value();
    EXPECT_CALL(mPereodicTaskExecutorMock, submit(_, _))
        .WillOnce(
            DoAll(SaveArg<0>(&task), SaveArg<1>(&predicate), Return(ByMove(std::move(future)))));
    lvdsSerializer->start();
    constexpr int CHAR_ARRAY_SIZE = 4;
    EXPECT_CALL(mIoDeviceMock, read(_, _, _))
        .WillRepeatedly(Invoke([](int, void* charPointer, int) {
            char* charArray = static_cast<char*>(charPointer);
            char readValue[CHAR_ARRAY_SIZE + 1]{'1', '1', '1', '1', '\0'};
            for (uint32_t i = 0; i <= CHAR_ARRAY_SIZE; ++i) {
                charArray[i] = readValue[i];
            }
            return CHAR_ARRAY_SIZE;
        }));
    lvdsSerializer->onInitialization();
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com