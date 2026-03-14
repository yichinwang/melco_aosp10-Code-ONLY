/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdIntegrationTest.h"

#include "IntegrationTestUtils.h"

#include "EDeviceResetReason.h"
#include "EErrorCode.h"
#include "EGetStateError.h"
#include "ELinkState.h"
#include "Tbon.h"

static constexpr int TIMEOUT_COUNT = 30;

class REF_19668_KeepAlive : public EpmdIntegrationTest {
public:
    std::mutex mutex;
    std::condition_variable condVar;
    bool linkUp = false;

    std::promise<void> p;

    std::vector<uint8_t> makeGetStatusRequest()
    {
        const std::vector<TbonParameter> GET_STATUS_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0002)},  // Method 0002 - Get request
            {TbonParamType::OBJECT, {}},                       // Empty object
        };
        return prepareSetControlRequestPacket(SYSTEM_DESCRIPTOR_INDEX, sequenceId,
                                              GET_STATUS_REQUEST);
    }

    std::vector<uint8_t> makeGetStatusResultResponse(const std::string& activeExecutable,
                                                     EDeviceResetReason deviceResetReason)
    {
        const std::vector<TbonParameter> GET_STATUS_RESPONSE_PARAMS = {
            {TbonParamType::STRING, tbon_fromString(activeExecutable)},  // activeExecutable
            {TbonParamType::STRING, tbon_fromString("")},                // chipRevision
            {TbonParamType::STRING_ARR, tbon_fromStringArr({})},         // indentifiers
            {TbonParamType::ENUM8,
             tbon_fromEnum8(static_cast<uint8_t>(deviceResetReason))},  // deviceResetReason
            {TbonParamType::UINT64, tbon_fromUint64(0)},                // uptime
            {TbonParamType::UINT32, tbon_fromUint32(0)},                // maxSizeOfSystemLog
            {TbonParamType::UINT32, tbon_fromUint32(0)},                // curSizeOfSystemLog
            {TbonParamType::ENUM8, tbon_fromEnum8(0)},                  // logFileState
        };
        const std::vector<TbonParameter> GET_STATUS_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0002)},  // Method 0002 - Get request
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
            {TbonParamType::OBJECT, toByteArray(GET_STATUS_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, SYSTEM_DESCRIPTOR_INDEX,
                                               sequenceId, GET_STATUS_RESPONSE);
    }

    std::vector<uint8_t> makeGetStatusErrorResponse()
    {
        const std::vector<TbonParameter> GET_STATUS_RESPONSE_PARAMS = {
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(EErrorCode::PARSE_ERROR))},
        };
        const std::vector<TbonParameter> GET_STATUS_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0002)},  // Method 0002 - Get request
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
            {TbonParamType::OBJECT, toByteArray(GET_STATUS_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, SYSTEM_DESCRIPTOR_INDEX,
                                               sequenceId, GET_STATUS_RESPONSE);
    }

    std::vector<uint8_t> makeGetStateRequest()
    {
        const std::vector<TbonParameter> GET_STATE_REQUEST_PARAMS = {
            {TbonParamType::STRING, tbon_fromString("/avb-interface")},  // interface name
        };
        const std::vector<TbonParameter> GET_STATE_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0004)},  // Method 0004 - Get state request
            {TbonParamType::OBJECT, toByteArray(GET_STATE_REQUEST_PARAMS)},  // Empty object
        };
        return prepareSetControlRequestPacket(COMO_ACCESS_DESCRIPTOR_INDEX, sequenceId,
                                              GET_STATE_REQUEST);
    }

    std::vector<uint8_t> makeGetStateResultResponse(ELinkState linkState)
    {
        const std::vector<TbonParameter> GET_STATE_RESPONSE_PARAMS = {
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(linkState))},  // link state
        };
        const std::vector<TbonParameter> GET_STATE_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0004)},  // Method 0004 - Get state request
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
            {TbonParamType::OBJECT, toByteArray(GET_STATE_RESPONSE_PARAMS)},  // Empty object
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, COMO_ACCESS_DESCRIPTOR_INDEX,
                                               sequenceId, GET_STATE_RESPONSE);
    }

    std::vector<uint8_t> makeGetStateErrorResponse(EGetStateError error)
    {
        const std::vector<TbonParameter> GET_STATE_RESPONSE_PARAMS = {
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(error))},  // get state error
        };
        const std::vector<TbonParameter> GET_STATE_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0004)},  // Method 0004 - Get state request
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
            {TbonParamType::OBJECT, toByteArray(GET_STATE_RESPONSE_PARAMS)},  // Empty object
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, COMO_ACCESS_DESCRIPTOR_INDEX,
                                               sequenceId, GET_STATE_RESPONSE);
    }

    void checkStartAndSubmit(int times)
    {
        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(healthCheckPeriodicExecutor, submitWithFixedDelay(_, _, _))
            .WillOnce(testing::Invoke([this, times](auto periodicTask, auto, auto) {
                const auto f = submitPeriodicTask([periodicTask, times] {
                    for (int i = 0; i < times; ++i) {
                        periodicTask();
                    }
                });
                f.wait();
                return p.get_future();
            }));
    }

    void verifyHwReset()
    {
        testing::InSequence seq;

        EXPECT_CALL(hwResetGpio, get()).WillOnce(testing::Return(1));
        EXPECT_CALL(hwResetGpio, set(0)).Times(1);

        EXPECT_CALL(hwResetGpio, get()).WillOnce(testing::Return(0));
        EXPECT_CALL(hwResetGpio, set(1)).Times(1);
    }

    void performHeathCheckSequence()
    {
        service->connect(interfaceName, callbackMock);
        service->startHealthCheck();
        service->stopHealthCheck();
    }

    void prepareLinkUpSequence()
    {
        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(healthCheckPeriodicExecutor, submitWithFixedDelay(_, _, _))
            .WillOnce(testing::Invoke([this](auto periodicTask, auto, auto) {
                const auto f = submitPeriodicTask([this, periodicTask] {
                    periodicTask();
                    std::unique_lock<std::mutex> lock{mutex};
                    condVar.wait(lock, [this] { return linkUp; });
                    periodicTask();
                });
                f.wait();
                return p.get_future();
            }));

        const auto getStatusRequest = makeGetStatusRequest();
        const auto getStatusResponse =
            makeGetStatusResultResponse("/bin/firmware.bin", EDeviceResetReason::POWER_UP);

        sequenceId++;

        const auto getStateRequest = makeGetStateRequest();
        const auto getStateResponse = makeGetStateResultResponse(ELinkState::ETHERNET_READY);

        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);
        pushResponse(getStatusResponse);
        EXPECT_CALL(avtpSocket, send(getStateRequest)).Times(1);
        pushResponse(getStateResponse);

        sequenceId++;

        EXPECT_CALL(*callbackMock, onLinkStatusChanged(true)).WillOnce([this](auto) {
            std::lock_guard<std::mutex> lock{mutex};
            linkUp = true;
            condVar.notify_one();
            return Return<void>();
        });
    }
};

TEST_F(REF_19668_KeepAlive, getStatus_timeout)
{
    checkStartAndSubmit(TIMEOUT_COUNT);

    for (int i = 0; i < TIMEOUT_COUNT; ++i) {
        const auto getStatusRequest = makeGetStatusRequest();
        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);
        sequenceId++;
    }

    EXPECT_CALL(aecpTimeoutControl, createTask_rvr(_, AECP_TIMEOUT, _))
        .WillRepeatedly(
            testing::Invoke([this](auto, auto, auto task) { submitTimeoutTask(task); }));

    verifyHwReset();

    performHeathCheckSequence();
}

TEST_F(REF_19668_KeepAlive, getStatus_error)
{
    checkStartAndSubmit(TIMEOUT_COUNT);

    for (int i = 0; i < TIMEOUT_COUNT; ++i) {
        const auto getStatusRequest = makeGetStatusRequest();
        const auto getStatusResponse = makeGetStatusErrorResponse();

        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);
        pushResponse(getStatusResponse);

        sequenceId++;
    }

    verifyHwReset();

    performHeathCheckSequence();
}

TEST_F(REF_19668_KeepAlive, getStatus_bootloader_resetReasonIsNotSw)
{
    checkStartAndSubmit(TIMEOUT_COUNT);

    for (int i = 0; i < TIMEOUT_COUNT; ++i) {
        const auto getStatusRequest = makeGetStatusRequest();
        const auto getStatusResponse =
            makeGetStatusResultResponse("/boot/firmware.bin", EDeviceResetReason::POWER_UP);

        EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);
        pushResponse(getStatusResponse);

        sequenceId++;
    }

    verifyHwReset();

    performHeathCheckSequence();
}

// EpmDaemon stores internal state of an ethernet link in order to notify
// only about changes of the link state, so it is required to make the link
// state up before each test
TEST_F(REF_19668_KeepAlive, getStatus_bootloader_resetReasonSw)
{
    prepareLinkUpSequence();

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse("/boot/firmware.bin", EDeviceResetReason::SOFTWARE);

    EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);
    pushResponse(getStatusResponse);

    EXPECT_CALL(*callbackMock, onLinkStatusChanged(false)).Times(1);

    performHeathCheckSequence();
}

TEST_F(REF_19668_KeepAlive, getStatus_firmware_getStateLinkUpAndDown)
{
    prepareLinkUpSequence();

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse("/bin/firmware.bin", EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto getStateRequest = makeGetStateRequest();
    const auto getStateResponse = makeGetStateResultResponse(ELinkState::LINK_DOWN);

    EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);
    pushResponse(getStatusResponse);
    EXPECT_CALL(avtpSocket, send(getStateRequest)).Times(1);
    pushResponse(getStateResponse);

    EXPECT_CALL(*callbackMock, onLinkStatusChanged(false)).Times(1);

    performHeathCheckSequence();
}

TEST_F(REF_19668_KeepAlive, getStatus_firmware_getStateLinkUpAndError)
{
    prepareLinkUpSequence();

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse("/bin/firmware.bin", EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto getStateRequest = makeGetStateRequest();
    const auto getStateResponse = makeGetStateErrorResponse(EGetStateError::NOT_FOUND);

    EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);
    pushResponse(getStatusResponse);
    EXPECT_CALL(avtpSocket, send(getStateRequest)).Times(1);
    pushResponse(getStateResponse);

    EXPECT_CALL(*callbackMock, onLinkStatusChanged(false)).Times(1);

    performHeathCheckSequence();
}

TEST_F(REF_19668_KeepAlive, getStatus_firmware_getStateLinkUpAndTimeout)
{
    prepareLinkUpSequence();

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse =
        makeGetStatusResultResponse("/bin/firmware.bin", EDeviceResetReason::POWER_UP);

    sequenceId++;

    const auto getStateRequest = makeGetStateRequest();

    EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);
    pushResponse(getStatusResponse);
    EXPECT_CALL(avtpSocket, send(getStateRequest)).Times(1);

    EXPECT_CALL(aecpTimeoutControl, createTask_rvr(_, AECP_TIMEOUT, _))
        .WillRepeatedly(testing::Invoke([this](auto seqId, auto, auto task) {
            if (sequenceId == seqId) {
                submitTimeoutTask(task);
            }
        }));

    EXPECT_CALL(*callbackMock, onLinkStatusChanged(false)).Times(1);

    performHeathCheckSequence();
}
