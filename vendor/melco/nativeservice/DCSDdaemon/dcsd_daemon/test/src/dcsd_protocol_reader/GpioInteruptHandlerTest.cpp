/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IoDeviceMock.h"
#include "MutexWrapperMock.h"
#include "WaitWrapperMock.h"
#include "gpio_interrupt_handler.h"
#include "mock/mock_IPeriodicTaskExecutor.h"

#include <chrono>
#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <thread>

namespace {
constexpr int GPIO_IRQ_NUM = 1;
const int VALID_RANDOM_FD = 10;
const int NOT_VALID_VAL = -1;
const int SUCCESS_OPERATION = 0;
}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

using namespace ::testing;

class InterruptHandlerTest : public ::testing::Test {
public:
    InterruptHandlerTest() {}

    ~InterruptHandlerTest() {}

protected:
    NiceMock<common::mock_IPeriodicTaskExecutor> mPeriodicTaskExecutorMock;
    NiceMock<IoDeviceMock> mIoDeviceMock;
    NiceMock<WaitWrapperMock> mWaitWrapperMock;
    NiceMock<MutexWrapperMock> mMutexWrapperMock;
};

TEST_F(InterruptHandlerTest, FailOnOpenFdWriteAttribute)
{
    std::function<int()> interruptFunction = []() { return 0; };
    std::function<void()> serialLoggerFunction = []() {};
    EXPECT_CALL(mIoDeviceMock, open(_, _)).WillOnce(Return(NOT_VALID_VAL));
    EXPECT_THROW(InterruptHandler(mIoDeviceMock, mPeriodicTaskExecutorMock, mWaitWrapperMock,
                                  mMutexWrapperMock, GPIO_IRQ_NUM, interruptFunction,
                                  serialLoggerFunction),
                 std::logic_error);
}

TEST_F(InterruptHandlerTest, FailOnWriteFdWriteAttribute)
{
    std::function<int()> interruptFunction = []() { return 0; };
    std::function<void()> serialLoggerFunction = []() {};
    EXPECT_CALL(mIoDeviceMock, open(_, _)).WillOnce(Return(VALID_RANDOM_FD));
    EXPECT_CALL(mIoDeviceMock, write(_, _, _)).WillOnce(Return(NOT_VALID_VAL));
    EXPECT_THROW(InterruptHandler(mIoDeviceMock, mPeriodicTaskExecutorMock, mWaitWrapperMock,
                                  mMutexWrapperMock, GPIO_IRQ_NUM, interruptFunction,
                                  serialLoggerFunction),
                 std::logic_error);
}

TEST_F(InterruptHandlerTest, SuccessOnWriteAttribute)
{
    std::function<int()> interruptFunction = []() { return 0; };
    std::function<void()> serialLoggerFunction = []() {};
    EXPECT_CALL(mIoDeviceMock, open(_, _))
        .WillOnce(Return(VALID_RANDOM_FD))
        .WillOnce(Return(NOT_VALID_VAL));
    EXPECT_CALL(mIoDeviceMock, write(_, _, _)).WillOnce(Return(SUCCESS_OPERATION));
    EXPECT_THROW(InterruptHandler(mIoDeviceMock, mPeriodicTaskExecutorMock, mWaitWrapperMock,
                                  mMutexWrapperMock, GPIO_IRQ_NUM, interruptFunction,
                                  serialLoggerFunction),
                 std::logic_error);
}

TEST_F(InterruptHandlerTest, FailOnOpenIrqGpio)
{
    std::function<int()> interruptFunction = []() { return 0; };
    std::function<void()> serialLoggerFunction = []() {};
    EXPECT_CALL(mIoDeviceMock, open(_, _))
        .WillOnce(Return(VALID_RANDOM_FD))
        .WillOnce(Return(VALID_RANDOM_FD))
        .WillOnce(Return(NOT_VALID_VAL));
    EXPECT_CALL(mIoDeviceMock, write(_, _, _)).WillRepeatedly(Return(SUCCESS_OPERATION));
    EXPECT_THROW(InterruptHandler(mIoDeviceMock, mPeriodicTaskExecutorMock, mWaitWrapperMock,
                                  mMutexWrapperMock, GPIO_IRQ_NUM, interruptFunction,
                                  serialLoggerFunction),
                 std::logic_error);
}

TEST_F(InterruptHandlerTest, CtorSuccess)
{
    std::function<int()> interruptFunction = []() { return 0; };
    std::function<void()> serialLoggerFunction = []() {};
    EXPECT_CALL(mIoDeviceMock, open(_, _)).WillRepeatedly(Return(VALID_RANDOM_FD));
    EXPECT_CALL(mIoDeviceMock, write(_, _, _)).WillRepeatedly(Return(SUCCESS_OPERATION));
    std::function<void(void)> handlerTask;
    std::function<int(void)> predicatFunc;
    std::promise<void> pr;
    std::future<void> future{pr.get_future()};
    pr.set_value();
    EXPECT_CALL(mPeriodicTaskExecutorMock, submit(_, _))
        .WillOnce(DoAll(SaveArg<0>(&handlerTask), SaveArg<1>(&predicatFunc),
                        Return(ByMove(std::move(future)))));
    InterruptHandler interruptHandler(mIoDeviceMock, mPeriodicTaskExecutorMock, mWaitWrapperMock,
                                      mMutexWrapperMock, GPIO_IRQ_NUM, interruptFunction,
                                      serialLoggerFunction);
}

TEST_F(InterruptHandlerTest, isFinishPollingAndCloseTest)
{
    bool interruptFunctionCalled = false;
    bool serialLoggerFunctionCalled = false;
    std::function<int()> interruptFunction = [&interruptFunctionCalled]() {
        interruptFunctionCalled = true;
        return 0;
    };
    std::function<void()> serialLoggerFunction = [&serialLoggerFunctionCalled]() {
        serialLoggerFunctionCalled = true;
    };
    EXPECT_CALL(mIoDeviceMock, open(_, _)).WillRepeatedly(Return(VALID_RANDOM_FD));
    EXPECT_CALL(mIoDeviceMock, write(_, _, _)).WillRepeatedly(Return(SUCCESS_OPERATION));

    std::function<void(void)> handlerTask;
    std::function<int(void)> predicatFunc;
    std::promise<void> pr;
    std::future<void> future{pr.get_future()};
    pr.set_value();
    EXPECT_CALL(mPeriodicTaskExecutorMock, submit(_, _))
        .WillOnce(DoAll(SaveArg<0>(&handlerTask), SaveArg<1>(&predicatFunc),
                        Return(ByMove(std::move(future)))));
    InterruptHandler(mIoDeviceMock, mPeriodicTaskExecutorMock, mWaitWrapperMock, mMutexWrapperMock,
                     GPIO_IRQ_NUM, interruptFunction, serialLoggerFunction);
    predicatFunc();
}

TEST_F(InterruptHandlerTest, checkFinishPollingTest)
{
    bool interruptFunctionCalled = false;
    bool serialLoggerFunctionCalled = false;
    std::function<int()> interruptFunction = [&interruptFunctionCalled]() {
        interruptFunctionCalled = true;
        return 0;
    };
    std::function<void()> serialLoggerFunction = [&serialLoggerFunctionCalled]() {
        serialLoggerFunctionCalled = true;
    };
    EXPECT_CALL(mIoDeviceMock, open(_, _)).WillRepeatedly(Return(VALID_RANDOM_FD));
    EXPECT_CALL(mIoDeviceMock, write(_, _, _)).WillRepeatedly(Return(SUCCESS_OPERATION));

    std::function<void(void)> handlerTask;
    std::function<int(void)> predicatFunc;
    std::promise<void> pr;
    std::future<void> future{pr.get_future()};
    pr.set_value();
    EXPECT_CALL(mPeriodicTaskExecutorMock, submit(_, _))
        .WillOnce(DoAll(SaveArg<0>(&handlerTask), SaveArg<1>(&predicatFunc),
                        Return(ByMove(std::move(future)))));
    InterruptHandler interruptHandler(mIoDeviceMock, mPeriodicTaskExecutorMock, mWaitWrapperMock,
                                      mMutexWrapperMock, GPIO_IRQ_NUM, interruptFunction,
                                      serialLoggerFunction);
    predicatFunc();
}

TEST_F(InterruptHandlerTest, finishHandlerTaskTest)
{
    bool interruptFunctionCalled = false;
    bool serialLoggerFunctionCalled = false;
    std::function<int()> interruptFunction = [&interruptFunctionCalled]() {
        interruptFunctionCalled = true;
        return 0;
    };
    std::function<void()> serialLoggerFunction = [&serialLoggerFunctionCalled]() {
        serialLoggerFunctionCalled = true;
    };
    EXPECT_CALL(mIoDeviceMock, open(_, _)).WillRepeatedly(Return(VALID_RANDOM_FD));
    EXPECT_CALL(mIoDeviceMock, write(_, _, _)).WillRepeatedly(Return(SUCCESS_OPERATION));
    EXPECT_CALL(mIoDeviceMock, poll(_, _, _)).WillRepeatedly(Return(NOT_VALID_VAL));
    std::function<void(void)> handlerTask;
    std::function<int(void)> predicatFunc;
    std::promise<void> pr;
    std::future<void> future{pr.get_future()};
    pr.set_value();
    EXPECT_CALL(mPeriodicTaskExecutorMock, submit(_, _))
        .WillOnce(DoAll(SaveArg<0>(&handlerTask), SaveArg<1>(&predicatFunc),
                        Return(ByMove(std::move(future)))));
    InterruptHandler(mIoDeviceMock, mPeriodicTaskExecutorMock, mWaitWrapperMock, mMutexWrapperMock,
                     GPIO_IRQ_NUM, interruptFunction, serialLoggerFunction);
    handlerTask();
}

TEST_F(InterruptHandlerTest, runHandlerTaskTest)
{
    bool interruptFunctionCalled = false;
    bool serialLoggerFunctionCalled = false;
    std::function<int()> interruptFunction = [&interruptFunctionCalled]() {
        interruptFunctionCalled = true;
        return -1;
    };
    std::function<void()> serialLoggerFunction = [&serialLoggerFunctionCalled]() {
        serialLoggerFunctionCalled = true;
    };
    EXPECT_CALL(mIoDeviceMock, open(_, _)).WillRepeatedly(Return(VALID_RANDOM_FD));
    EXPECT_CALL(mIoDeviceMock, write(_, _, _)).WillRepeatedly(Return(SUCCESS_OPERATION));
    EXPECT_CALL(mIoDeviceMock, poll(_, _, _)).WillRepeatedly(Return(NOT_VALID_VAL));
    EXPECT_CALL(mIoDeviceMock, read(_, _, _))
        .WillOnce(Invoke([](int, void* arg2, unsigned long) {
            *static_cast<char*>(arg2) = '0';
            return 1;
        }))
        .WillOnce(Invoke([](int, void* arg2, unsigned long) {
            *static_cast<char*>(arg2) = '1';
            return 1;
        }))
        .WillRepeatedly(Return(0));
    std::function<void(void)> handlerTask;
    std::function<int(void)> predicatFunc;
    std::promise<void> pr;
    std::future<void> future{pr.get_future()};
    pr.set_value();
    EXPECT_CALL(mPeriodicTaskExecutorMock, submit(_, _))
        .WillOnce(DoAll(SaveArg<0>(&handlerTask), SaveArg<1>(&predicatFunc),
                        Return(ByMove(std::move(future)))));
    InterruptHandler interruptHandler(mIoDeviceMock, mPeriodicTaskExecutorMock, mWaitWrapperMock,
                                      mMutexWrapperMock, GPIO_IRQ_NUM, interruptFunction,
                                      serialLoggerFunction);
    handlerTask();
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com