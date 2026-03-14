/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdIntegrationTest.h"

#include "ECounterGroup.h"
#include "EDeviceResetReason.h"
#include "EErrorCode.h"
#include "ELinkState.h"
#include "SystemLogEntry.h"
#include "Tbon.h"

#include "IntegrationTestUtils.h"

#include <algorithm>
#include <utility>

static constexpr uint16_t GET_COUNTERS_COMMAND = 0x0029;
static constexpr uint16_t COUNTERS_DESCRIPTOR_INDEX = 0x0000;

static constexpr size_t AVNU_COUNTERS_DATA_SIZE_INTS = 33;
static constexpr size_t AVNU_COUNTERS_DATA_SIZE_BYTES = AVNU_COUNTERS_DATA_SIZE_INTS * 4;

static const std::string SYSTEM_LOG_FILE = "/log/system.log";
static constexpr uint16_t FILE_HANDLE = 1;

static constexpr uint32_t READ_OFFSET = std::numeric_limits<uint32_t>::max();
static constexpr uint16_t MAX_READ_COUNT = 477U;

static const std::string SYSTEM_PROPERTY_NAME = "persist.vendor.epmd.allow_debug_logging";
static constexpr uint8_t SYSTEM_PROPERTY_DEFAULT_VALUE = 0;

class REF_19670_ReadDiagnosis : public EpmdIntegrationTest {
public:
    std::promise<void> p;
    std::promise<void> p1;

    std::mutex mutex;
    std::condition_variable condVar;
    bool timeoutCallbackSubmitted = false;

    std::pair<std::vector<uint8_t>, std::vector<uint8_t>> makeCountersRequestResponse(
        ECounterGroup counterGroup,
        const std::vector<uint8_t>& counters,
        uint16_t avtpStatus = avtpStatusNoError)
    {
        const AecpHeader aecpHeader{
            .flagCommand = GET_COUNTERS_COMMAND,
            .descriptorIndex = COUNTERS_DESCRIPTOR_INDEX,
            .descriptorType = static_cast<uint16_t>(counterGroup),
            .sequenceId = sequenceId,
        };
        const auto request = prepareRequestPacket(aecpHeader);
        const auto response = prepareResponsePacket(avtpStatus, aecpHeader, counters);

        return {request, response};
    }

    std::vector<uint8_t> makeGetComoCountersRequest()
    {
        const std::vector<TbonParameter> GET_COUNTERS_REQUEST_PARAMS = {
            {TbonParamType::STRING,
             tbon_fromString("/mediastream-talker")},          // absolute object name
            {TbonParamType::UINT16, tbon_fromUint16(0x0000)},  // counter block number
        };

        const std::vector<TbonParameter> GET_COUNTERS_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0007)},  // Method 0007 - Get couters request
            {TbonParamType::OBJECT, toByteArray(GET_COUNTERS_REQUEST_PARAMS)},  // Request params
        };

        return prepareSetControlRequestPacket(COMO_ACCESS_DESCRIPTOR_INDEX, sequenceId,
                                              GET_COUNTERS_REQUEST);
    }

    std::vector<uint8_t> makeGetComoCountersResponse(const std::vector<uint32_t>& counters)
    {
        // maxCountersBlock and arrOfCounters are always 0, because EpmDaemon never use these values
        const std::vector<TbonParameter> GET_COUNTERS_RESPONSE_PARAMS = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0000)},           // maxCountersBlock
            {TbonParamType::UINT16, tbon_fromUint16(0x0000)},           // arrOfCounters
            {TbonParamType::UINT32_ARR, tbon_fromUint32Arr(counters)},  // arrOfCounters
        };
        const std::vector<TbonParameter> GET_COUNTERS_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0007)},  // Method 0007 - Get counters
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
            {TbonParamType::OBJECT, toByteArray(GET_COUNTERS_RESPONSE_PARAMS)},
        };

        return prepareSetControlResponsePacket(avtpStatusNoError, COMO_ACCESS_DESCRIPTOR_INDEX,
                                               sequenceId, GET_COUNTERS_RESPONSE);
    }

    std::vector<std::vector<uint8_t>> expectGetCountersSequence(
        const std::vector<uint8_t>& streamInputCounters,
        const std::vector<uint8_t>& avbInterfaceCounters,
        const std::vector<uint8_t>& clockDomainCounters,
        const std::vector<uint32_t>& comoCounters)
    {
        const auto [streamInputRequest, streamInputResponse] =
            makeCountersRequestResponse(ECounterGroup::STREAM_INPUT, streamInputCounters);

        sequenceId++;

        const auto [avbInterfaceRequest, avbInterfaceResponse] =
            makeCountersRequestResponse(ECounterGroup::AVB_INTERFACE, avbInterfaceCounters);

        sequenceId++;

        const auto [clockDomainRequest, clockDomainResponse] =
            makeCountersRequestResponse(ECounterGroup::CLOCK_DOMAIN, clockDomainCounters);

        sequenceId++;

        const auto getCountersRequest = makeGetComoCountersRequest();
        const auto getCountersResponse = makeGetComoCountersResponse(comoCounters);

        sequenceId++;

        EXPECT_CALL(avtpSocket, send(streamInputRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(avbInterfaceRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(clockDomainRequest)).Times(1);
        EXPECT_CALL(avtpSocket, send(getCountersRequest)).Times(1);

        return {streamInputResponse, avbInterfaceResponse, clockDomainResponse,
                getCountersResponse};
    }

    void checkStartAndSubmit(int times,
                             const std::vector<std::vector<std::vector<uint8_t>>>& responses)
    {
        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(diagPeriodicExecutor, submitWithFixedDelay(_, _, _))
            .WillOnce(testing::Invoke([this, times, responses](auto periodicTask, auto, auto) {
                const auto f = submitPeriodicTask([this, times, responses, periodicTask] {
                    auto it = std::cbegin(responses);
                    for (int i = 0; i < times; ++i) {
                        if (it != std::cend(responses)) {
                            for (const auto& response : *it) {
                                pushResponse(response);
                            }
                            it++;
                        }
                        periodicTask();
                        responseQueue.waitQueueEmpty();
                    }
                });
                f.wait();
                return p.get_future();
            }));
    }

    void performReadDiagSequence()
    {
        service->connect(interfaceName, callbackMock);
        service->startDiagRead();
        service->stopDiagRead();
    }

    int countSubstrOccurences(const std::string& inputStr, const std::string& subStr)
    {
        int count = 0;
        std::string::size_type pos = 0;
        while ((pos = inputStr.find(subStr, pos)) != std::string::npos) {
            ++count;
            pos += subStr.length();
        }

        return count;
    }

    void verifyCountersOutput(const std::string& output,
                              int streamInput,
                              int avbInterface,
                              int clockDomain)
    {
        EXPECT_EQ(countSubstrOccurences(output, "CountersLogger::STREAM_INPUT"), streamInput);
        EXPECT_EQ(countSubstrOccurences(output, "CountersLogger::AVB_INTERFACE"), avbInterface);
        EXPECT_EQ(countSubstrOccurences(output, "CountersLogger::CLOCK_DOMAIN"), clockDomain);
    }

    void verifyLoggingOutput(const std::string& output,
                             const std::vector<std::pair<std::vector<std::string>, int>>& expected)
    {
        for (const auto& [strArray, count] : expected) {
            for (const auto& str : strArray) {
                EXPECT_GE(countSubstrOccurences(output, str), count);
            }
        }
    }

    std::vector<std::string> createLoggingString(const std::vector<uint8_t>& data)
    {
        static constexpr size_t LOWER_LIMIT{12};
        static constexpr size_t STR_MAX = 120;
        std::vector<std::string> output;
        std::stringstream ss;
        const size_t upperLimit = std::min(data.size(), static_cast<size_t>(100));

        ss << std::hex << std::setfill('0');

        for (size_t i = LOWER_LIMIT; i < upperLimit; ++i) {
            ss << "0x" << std::setw(2) << static_cast<int>(data.at(i)) << " ";
            if (ss.str().size() >= (STR_MAX - 5)) {
                output.emplace_back(ss.str());
                ss.str("");
            }
        }
        if (!ss.str().empty()) {
            output.emplace_back(ss.str());
            ss.str("");
        }

        return output;
    }

    std::vector<uint8_t> makeGetStatusRequest()
    {
        const std::vector<TbonParameter> GET_STATUS_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0002)},  // Method 0002 - Get request
            {TbonParamType::OBJECT, {}},                       // Empty object
        };
        return prepareSetControlRequestPacket(SYSTEM_DESCRIPTOR_INDEX, sequenceId,
                                              GET_STATUS_REQUEST);
    }

    std::vector<uint8_t> makeGetStatusResultResponse(uint32_t curSizeOfSystemLog)
    {
        const std::vector<TbonParameter> GET_STATUS_RESPONSE_PARAMS = {
            {TbonParamType::STRING, tbon_fromString("/bin/firmware.bin")},  // activeExecutable
            {TbonParamType::STRING, tbon_fromString("")},                   // chipRevision
            {TbonParamType::STRING_ARR, tbon_fromStringArr({})},            // indentifiers
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(
                                       EDeviceResetReason::POWER_UP))},    // deviceResetReason
            {TbonParamType::UINT64, tbon_fromUint64(0)},                   // uptime
            {TbonParamType::UINT32, tbon_fromUint32(0)},                   // maxSizeOfSystemLog
            {TbonParamType::UINT32, tbon_fromUint32(curSizeOfSystemLog)},  // curSizeOfSystemLog
            {TbonParamType::ENUM8, tbon_fromEnum8(0)},                     // logFileState
        };
        const std::vector<TbonParameter> GET_STATUS_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0002)},  // Method 0002 - Get request
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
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

    std::vector<uint8_t> makeOpenRequest(const std::string& path)
    {
        const std::vector<TbonParameter> OPEN_REQUEST_PARAMS = {
            {TbonParamType::STRING, tbon_fromString(path)},
        };
        const std::vector<TbonParameter> OPEN_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0000)},  // Method 0000 - Open
            {TbonParamType::OBJECT, toByteArray(OPEN_REQUEST_PARAMS)},
        };
        return prepareSetControlRequestPacket(FILE_ACCESS_DESCRIPTOR_INDEX, sequenceId,
                                              OPEN_REQUEST);
    }

    std::vector<uint8_t> makeOpenResponse(uint16_t handle)
    {
        const std::vector<TbonParameter> OPEN_RESPONSE_PARAMS = {
            {TbonParamType::UINT16, tbon_fromUint16(handle)},
        };
        const std::vector<TbonParameter> OPEN_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0000)},  // Method 0000 - Open
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
            {TbonParamType::OBJECT, toByteArray(OPEN_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, FILE_ACCESS_DESCRIPTOR_INDEX,
                                               sequenceId, OPEN_RESPONSE);
    }

    std::vector<uint8_t> makeOpenErrorResponse()
    {
        const std::vector<TbonParameter> OPEN_RESPONSE_PARAMS = {
            // 0x00 status is NOT_FOUND
            {TbonParamType::ENUM8, tbon_fromEnum8(0x00)},
        };
        const std::vector<TbonParameter> OPEN_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0000)},  // Method 0000 - Open
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
            {TbonParamType::OBJECT, toByteArray(OPEN_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, FILE_ACCESS_DESCRIPTOR_INDEX,
                                               sequenceId, OPEN_RESPONSE);
    }

    std::vector<uint8_t> makeReadRequest(uint16_t handle, uint32_t offset, uint16_t count)
    {
        const std::vector<TbonParameter> READ_PARAM_OBJECT = {
            {TbonParamType::UINT16, tbon_fromUint16(handle)},
            {TbonParamType::UINT32, tbon_fromUint32(offset)},
            {TbonParamType::UINT16, tbon_fromUint16(count)},
        };

        const std::vector<TbonParameter> READ_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0002)},  // Method 0002 - Read
            {TbonParamType::OBJECT, toByteArray(READ_PARAM_OBJECT)},
        };

        return prepareSetControlRequestPacket(FILE_ACCESS_DESCRIPTOR_INDEX, sequenceId,
                                              READ_REQUEST);
    }

    std::vector<uint8_t> makeReadResponse(const std::vector<uint8_t>& data)
    {
        const std::vector<TbonParameter> READ_RESPONSE_PARAMS = {
            {TbonParamType::UINT8_ARR, data},
        };
        const std::vector<TbonParameter> READ_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0002)},  // Method 0002 - Read
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
            {TbonParamType::OBJECT, toByteArray(READ_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, FILE_ACCESS_DESCRIPTOR_INDEX,
                                               sequenceId, READ_RESPONSE);
    }

    std::vector<uint8_t> makeReadErrorResponse()
    {
        const std::vector<TbonParameter> READ_RESPONSE_PARAMS = {
            // 0x01 staut is READ_NOT_PERMITTED
            {TbonParamType::ENUM8, tbon_fromEnum8(0x01)},
        };
        const std::vector<TbonParameter> READ_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0002)},  // Method 0002 - Read
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
            {TbonParamType::OBJECT, toByteArray(READ_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, FILE_ACCESS_DESCRIPTOR_INDEX,
                                               sequenceId, READ_RESPONSE);
    }

    std::vector<uint8_t> makeCloseRequest(uint16_t handle)
    {
        const std::vector<TbonParameter> CLOSE_REQUEST_PARAMS = {
            {TbonParamType::UINT16, tbon_fromUint16(handle)},
        };
        const std::vector<TbonParameter> CLOSE_REQUEST = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0001)},  // Method 0001 - Close
            {TbonParamType::OBJECT, toByteArray(CLOSE_REQUEST_PARAMS)},
        };
        return prepareSetControlRequestPacket(FILE_ACCESS_DESCRIPTOR_INDEX, sequenceId,
                                              CLOSE_REQUEST);
    }

    std::vector<uint8_t> makeCloseResponse()
    {
        const std::vector<TbonParameter> CLOSE_RESPONSE_PARAMS = {
            // for close response, responseObject is empty
        };
        const std::vector<TbonParameter> CLOSE_RESPONSE = {
            {TbonParamType::UINT16, tbon_fromUint16(0x0001)},  // Method 0001 - Close
            {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
            {TbonParamType::OBJECT, toByteArray(CLOSE_RESPONSE_PARAMS)},
        };
        return prepareSetControlResponsePacket(avtpStatusNoError, FILE_ACCESS_DESCRIPTOR_INDEX,
                                               sequenceId, CLOSE_RESPONSE);
    }

    std::vector<uint8_t> systemLogEntryToRootObject(const SystemLogEntry& systemLogEntry)
    {
        std::vector<uint32_t> logMessage;
        logMessage.emplace_back(systemLogEntry.timestamp >> 32);
        logMessage.emplace_back(systemLogEntry.timestamp);
        logMessage.emplace_back(systemLogEntry.uniqueIdentifier);

        logMessage.insert(std::cend(logMessage), std::cbegin(systemLogEntry.data),
                          std::cend(systemLogEntry.data));

        const std::vector<TbonParameter> systemLogEntryObject = {
            {TbonParamType::UINT8, tbon_fromUint8(systemLogEntry.type)},
            {TbonParamType::UINT32_ARR, tbon_fromUint32Arr(logMessage)},
        };

        return toRootObject(toByteArray(systemLogEntryObject));
    }

    void checkStartAndSubmit()
    {
        EXPECT_CALL(avtpReceiver, start(interfaceName)).WillOnce(testing::Return(true));
        EXPECT_CALL(diagPeriodicExecutor, submitWithFixedDelay(_, _, _))
            .WillOnce(testing::Invoke([this](auto periodicTask, auto, auto) {
                submitPeriodicTask(periodicTask).wait();
                return p.get_future();
            }));
        EXPECT_CALL(healthCheckPeriodicExecutor, submitWithFixedDelay(_, _, _))
            .WillOnce(testing::Invoke([this](auto periodicTask, auto, auto) {
                submitPeriodicTask(periodicTask).wait();
                return p1.get_future();
            }));
    }
};

// all counters values should be output at the first call
TEST_F(REF_19670_ReadDiagnosis, getCounters_firstCall)
{
    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);
    // EpmDaemon is only interested in the last como counter, so one value is enough
    const std::vector<uint32_t> comoCounters{1};

    const auto responses = {expectGetCountersSequence(counters, counters, counters, comoCounters)};
    checkStartAndSubmit(1, responses);

    testing::internal::CaptureStdout();
    performReadDiagSequence();
    const std::string output = testing::internal::GetCapturedStdout();

    verifyCountersOutput(output, 1, 1, 1);
}

// if counters have not changed, their values should not be output
TEST_F(REF_19670_ReadDiagnosis, getCounters_unchanged)
{
    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);
    // EpmDaemon is only interested in the last como counter, so one value is enough
    const std::vector<uint32_t> comoCounters{1};

    const auto responses = {
        expectGetCountersSequence(counters, counters, counters, comoCounters),
        expectGetCountersSequence(counters, counters, counters, comoCounters),
    };
    checkStartAndSubmit(2, responses);

    testing::internal::CaptureStdout();
    performReadDiagSequence();
    const std::string output = testing::internal::GetCapturedStdout();

    verifyCountersOutput(output, 1, 1, 1);
}

TEST_F(REF_19670_ReadDiagnosis, getCounters_streamInputChanged)
{
    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);
    const std::vector<uint8_t> changedCounters(AVNU_COUNTERS_DATA_SIZE_BYTES, 2);
    // EpmDaemon is only interested in the last como counter, so one value is enough
    const std::vector<uint32_t> comoCounters{1};

    const auto responses = {
        expectGetCountersSequence(counters, counters, counters, comoCounters),
        expectGetCountersSequence(changedCounters, counters, counters, comoCounters),
    };
    checkStartAndSubmit(2, responses);

    testing::internal::CaptureStdout();
    performReadDiagSequence();
    const std::string output = testing::internal::GetCapturedStdout();

    verifyCountersOutput(output, 2, 1, 1);
}

// COMO counter is output along with stream input couters, so the check is the same as for
// streamInputChanged
TEST_F(REF_19670_ReadDiagnosis, getCounters_comoChanged)
{
    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);
    // EpmDaemon is only interested in the last como counter, so one value is enough
    const std::vector<uint32_t> comoCounters{1};
    const std::vector<uint32_t> changedCounters{2};

    const auto responses = {
        expectGetCountersSequence(counters, counters, counters, comoCounters),
        expectGetCountersSequence(counters, counters, counters, changedCounters),
    };
    checkStartAndSubmit(2, responses);

    testing::internal::CaptureStdout();
    performReadDiagSequence();
    const std::string output = testing::internal::GetCapturedStdout();

    verifyCountersOutput(output, 2, 1, 1);
}

TEST_F(REF_19670_ReadDiagnosis, getCounters_avbInterfaceChanged)
{
    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);
    const std::vector<uint8_t> changedCounters(AVNU_COUNTERS_DATA_SIZE_BYTES, 2);
    // EpmDaemon is only interested in the last como counter, so one value is enough
    const std::vector<uint32_t> comoCounters{1};

    const auto responses = {
        expectGetCountersSequence(counters, counters, counters, comoCounters),
        expectGetCountersSequence(counters, changedCounters, counters, comoCounters),
    };
    checkStartAndSubmit(2, responses);

    testing::internal::CaptureStdout();
    performReadDiagSequence();
    const std::string output = testing::internal::GetCapturedStdout();

    verifyCountersOutput(output, 1, 2, 1);
}

TEST_F(REF_19670_ReadDiagnosis, getCounters_clockDomainChanged)
{
    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);
    const std::vector<uint8_t> changedCounters(AVNU_COUNTERS_DATA_SIZE_BYTES, 2);
    // EpmDaemon is only interested in the last como counter, so one value is enough
    const std::vector<uint32_t> comoCounters{1};

    const auto responses = {
        expectGetCountersSequence(counters, counters, counters, comoCounters),
        expectGetCountersSequence(counters, counters, changedCounters, comoCounters),
    };
    checkStartAndSubmit(2, responses);

    testing::internal::CaptureStdout();
    performReadDiagSequence();
    const std::string output = testing::internal::GetCapturedStdout();

    verifyCountersOutput(output, 1, 1, 2);
}

// When timeout or AVTP error happens when requesting the AVNU counters
// the requesting of AVNU counters should continue
TEST_F(REF_19670_ReadDiagnosis, getCounters_avnuTimeout)
{
    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);

    const auto streamInputRequest =
        makeCountersRequestResponse(ECounterGroup::STREAM_INPUT, counters).first;

    sequenceId++;

    const auto avbInterfaceRequest =
        makeCountersRequestResponse(ECounterGroup::AVB_INTERFACE, counters).first;

    EXPECT_CALL(aecpTimeoutControl, createTask_rvr(_, _, _))
        .WillOnce([this](auto, auto, auto timeoutTask) { submitTimeoutTask(timeoutTask); })
        .WillRepeatedly(testing::Return());

    checkStartAndSubmit(1, {});

    EXPECT_CALL(avtpSocket, send(streamInputRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(avbInterfaceRequest)).Times(1);

    performReadDiagSequence();
}

TEST_F(REF_19670_ReadDiagnosis, getCounters_avnuAvtpError)
{
    constexpr uint16_t avtpStatusError = 1;

    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);

    const auto [streamInputRequest, streamInputResponse] =
        makeCountersRequestResponse(ECounterGroup::STREAM_INPUT, counters, avtpStatusError);

    sequenceId++;

    const auto avbInterfaceRequest =
        makeCountersRequestResponse(ECounterGroup::AVB_INTERFACE, counters).first;

    checkStartAndSubmit(1, {{streamInputResponse}});

    EXPECT_CALL(avtpSocket, send(streamInputRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(avbInterfaceRequest)).Times(1);

    performReadDiagSequence();
}

TEST_F(REF_19670_ReadDiagnosis, getCounters_correctOutputAfterAvnuError)
{
    constexpr uint16_t avtpStatusError = 1;

    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);
    const std::vector<uint8_t> changedCounters(AVNU_COUNTERS_DATA_SIZE_BYTES, 2);
    // EpmDaemon is only interested in the last como counter, so one value is enough
    const std::vector<uint32_t> comoCounters{1};

    const auto [streamInputRequest, streamInputResponse] =
        makeCountersRequestResponse(ECounterGroup::STREAM_INPUT, counters);

    sequenceId++;

    const auto [avbInterfaceRequest, avbInterfaceErrorResponse] =
        makeCountersRequestResponse(ECounterGroup::AVB_INTERFACE, counters, avtpStatusError);

    sequenceId++;

    const auto [clockDomainRequest, clockDomainResponse] =
        makeCountersRequestResponse(ECounterGroup::CLOCK_DOMAIN, counters);

    sequenceId++;

    const auto getCountersRequest = makeGetComoCountersRequest();
    const auto getCountersResponse = makeGetComoCountersResponse(comoCounters);

    sequenceId++;

    EXPECT_CALL(avtpSocket, send(streamInputRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(avbInterfaceRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(clockDomainRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getCountersRequest)).Times(1);

    const auto responses = {
        {streamInputResponse, avbInterfaceErrorResponse, clockDomainResponse, getCountersResponse},
        expectGetCountersSequence(changedCounters, changedCounters, changedCounters, comoCounters),
    };

    checkStartAndSubmit(2, responses);

    testing::internal::CaptureStdout();
    performReadDiagSequence();
    const std::string output = testing::internal::GetCapturedStdout();

    verifyCountersOutput(output, 2, 1, 2);
}

TEST_F(REF_19670_ReadDiagnosis, getCounters_correctOutputAfterAvnuTimeout)
{
    constexpr uint16_t avtpStatusError = 1;

    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);
    const std::vector<uint8_t> changedCounters(AVNU_COUNTERS_DATA_SIZE_BYTES, 2);
    // EpmDaemon is only interested in the last como counter, so one value is enough
    const std::vector<uint32_t> comoCounters{1};

    const auto [streamInputRequest, streamInputResponse] =
        makeCountersRequestResponse(ECounterGroup::STREAM_INPUT, counters);

    sequenceId++;

    const auto avbInterfaceRequest =
        makeCountersRequestResponse(ECounterGroup::AVB_INTERFACE, counters, avtpStatusError).first;

    sequenceId++;

    const auto [clockDomainRequest, clockDomainResponse] =
        makeCountersRequestResponse(ECounterGroup::CLOCK_DOMAIN, counters);

    sequenceId++;

    const auto getCountersRequest = makeGetComoCountersRequest();
    const auto getCountersResponse = makeGetComoCountersResponse(comoCounters);

    sequenceId++;

    EXPECT_CALL(aecpTimeoutControl, createTask_rvr(_, _, _))
        .WillOnce(testing::Return())
        .WillOnce([this](auto, auto, auto timeoutTask) { submitTimeoutTask(timeoutTask); })
        .WillRepeatedly(testing::Return());

    EXPECT_CALL(avtpSocket, send(streamInputRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(avbInterfaceRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(clockDomainRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getCountersRequest)).Times(1);

    const auto responses = {
        {streamInputResponse, clockDomainResponse, getCountersResponse},
        expectGetCountersSequence(changedCounters, changedCounters, changedCounters, comoCounters),
    };

    checkStartAndSubmit(2, responses);

    testing::internal::CaptureStdout();
    performReadDiagSequence();
    const std::string output = testing::internal::GetCapturedStdout();

    verifyCountersOutput(output, 2, 1, 2);
}

TEST_F(REF_19670_ReadDiagnosis, readDiag_mainSequence)
{
    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);
    const std::vector<uint32_t> comoCounters{1};
    constexpr uint32_t systemLogFileSize = 200;

    checkStartAndSubmit();

    EXPECT_CALL(systemPropertyBool,
                getSystemProperty(SYSTEM_PROPERTY_NAME, SYSTEM_PROPERTY_DEFAULT_VALUE))
        .WillRepeatedly(testing::Return(true));

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse = makeGetStatusResultResponse(systemLogFileSize);

    sequenceId++;

    const auto getStateRequest = makeGetStateRequest();
    const auto getStateResponse = makeGetStateResultResponse(ELinkState::ETHERNET_READY);

    sequenceId++;

    const auto [streamInputRequest, streamInputResponse] =
        makeCountersRequestResponse(ECounterGroup::STREAM_INPUT, counters);

    sequenceId++;

    const auto [avbInterfaceRequest, avbInterfaceResponse] =
        makeCountersRequestResponse(ECounterGroup::AVB_INTERFACE, counters);

    sequenceId++;

    const auto [clockDomainRequest, clockDomainResponse] =
        makeCountersRequestResponse(ECounterGroup::CLOCK_DOMAIN, counters);

    sequenceId++;

    const auto getCountersRequest = makeGetComoCountersRequest();
    const auto getCountersResponse = makeGetComoCountersResponse(comoCounters);

    sequenceId++;

    const auto openRequest = makeOpenRequest(SYSTEM_LOG_FILE);
    const auto openResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const SystemLogEntry logEntry0{
        .type = 0x01,
        .timestamp = 0x43413432542,
        .uniqueIdentifier = 0x030040,
        .data = {0x03, 0x02, 0x01, 0x00},
    };
    const auto logData0 = systemLogEntryToRootObject(logEntry0);

    const SystemLogEntry logEntry1{
        .type = 0x02,
        .timestamp = 0x749382900,
        .uniqueIdentifier = 0x543653,
        .data = {0x01, 0x02, 0x03, 0x04},
    };
    const auto logData1 = systemLogEntryToRootObject(logEntry1);

    const SystemLogEntry logEntry2{
        .type = 0x00,
        .timestamp = 0x2340585,
        .uniqueIdentifier = 0x12355,
        .data = {0x03, 0x02, 0x01, 0x00},
    };
    const auto logData2 = systemLogEntryToRootObject(logEntry2);

    const auto logData = toRootObjects(logData0, logData1, logData2);

    const auto readRequest = makeReadRequest(FILE_HANDLE, READ_OFFSET, systemLogFileSize);
    const auto readResponse = makeReadResponse(logData);

    sequenceId++;

    const auto readRequest1 = makeReadRequest(FILE_HANDLE, READ_OFFSET, systemLogFileSize - 129);
    const auto readResponse1 = makeReadResponse(std::vector<uint8_t>(systemLogFileSize - 129));

    sequenceId++;

    const auto readRequest2 = makeReadRequest(FILE_HANDLE, READ_OFFSET, 0);
    const auto readResponseEof = makeReadResponse({});

    sequenceId++;

    const auto closeRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeResponse = makeCloseResponse();

    EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getStateRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(streamInputRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(avbInterfaceRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(clockDomainRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getCountersRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(openRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(readRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(readRequest1)).Times(1);
    EXPECT_CALL(avtpSocket, send(readRequest2)).Times(1);
    EXPECT_CALL(avtpSocket, send(closeRequest)).Times(1);

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    pushResponse(getStateResponse);

    service->startHealthCheck();
    responseQueue.waitQueueEmpty();
    service->stopHealthCheck();

    pushResponse(streamInputResponse);
    pushResponse(avbInterfaceResponse);
    pushResponse(clockDomainResponse);
    pushResponse(getCountersResponse);
    pushResponse(openResponse);
    pushResponse(readResponse);
    pushResponse(readResponse1);
    pushResponse(readResponseEof);
    pushResponse(closeResponse);

    testing::internal::CaptureStdout();

    service->startDiagRead();
    responseQueue.waitQueueEmpty();
    service->stopDiagRead();

    const std::string output = testing::internal::GetCapturedStdout();

    verifyLoggingOutput(output, {std::make_pair(createLoggingString(openRequest), 1),
                                 std::make_pair(createLoggingString(readRequest), 0),
                                 std::make_pair(createLoggingString(closeRequest), 1)});
}

TEST_F(REF_19670_ReadDiagnosis, readDiag_logSizeIsZero)
{
    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);
    const std::vector<uint32_t> comoCounters{1};
    constexpr uint32_t systemLogFileSize = 0;

    checkStartAndSubmit();

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse = makeGetStatusResultResponse(systemLogFileSize);

    sequenceId++;

    const auto getStateRequest = makeGetStateRequest();
    const auto getStateResponse = makeGetStateResultResponse(ELinkState::ETHERNET_READY);

    sequenceId++;

    const auto [streamInputRequest, streamInputResponse] =
        makeCountersRequestResponse(ECounterGroup::STREAM_INPUT, counters);

    sequenceId++;

    const auto [avbInterfaceRequest, avbInterfaceResponse] =
        makeCountersRequestResponse(ECounterGroup::AVB_INTERFACE, counters);

    sequenceId++;

    const auto [clockDomainRequest, clockDomainResponse] =
        makeCountersRequestResponse(ECounterGroup::CLOCK_DOMAIN, counters);

    sequenceId++;

    const auto getCountersRequest = makeGetComoCountersRequest();
    const auto getCountersResponse = makeGetComoCountersResponse(comoCounters);

    sequenceId++;

    const auto openRequest = makeOpenRequest(SYSTEM_LOG_FILE);
    const auto openResponse = makeOpenResponse(FILE_HANDLE);

    EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getStateRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(streamInputRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(avbInterfaceRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(clockDomainRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getCountersRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(openRequest)).Times(0);

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    pushResponse(getStateResponse);

    service->startHealthCheck();
    responseQueue.waitQueueEmpty();
    service->stopHealthCheck();

    pushResponse(streamInputResponse);
    pushResponse(avbInterfaceResponse);
    pushResponse(clockDomainResponse);
    pushResponse(getCountersResponse);

    service->startDiagRead();
    responseQueue.waitQueueEmpty();
    service->stopDiagRead();
}

TEST_F(REF_19670_ReadDiagnosis, readDiag_logSizeIsTooBig)
{
    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);
    const std::vector<uint32_t> comoCounters{1};
    // 4080 is upper limit
    constexpr uint32_t systemLogFileSize = 4081;

    checkStartAndSubmit();

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse = makeGetStatusResultResponse(systemLogFileSize);

    sequenceId++;

    const auto getStateRequest = makeGetStateRequest();
    const auto getStateResponse = makeGetStateResultResponse(ELinkState::ETHERNET_READY);

    sequenceId++;

    const auto [streamInputRequest, streamInputResponse] =
        makeCountersRequestResponse(ECounterGroup::STREAM_INPUT, counters);

    sequenceId++;

    const auto [avbInterfaceRequest, avbInterfaceResponse] =
        makeCountersRequestResponse(ECounterGroup::AVB_INTERFACE, counters);

    sequenceId++;

    const auto [clockDomainRequest, clockDomainResponse] =
        makeCountersRequestResponse(ECounterGroup::CLOCK_DOMAIN, counters);

    sequenceId++;

    const auto getCountersRequest = makeGetComoCountersRequest();
    const auto getCountersResponse = makeGetComoCountersResponse(comoCounters);

    sequenceId++;

    const auto openRequest = makeOpenRequest(SYSTEM_LOG_FILE);
    const auto openResponse = makeOpenResponse(FILE_HANDLE);

    EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getStateRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(streamInputRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(avbInterfaceRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(clockDomainRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getCountersRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(openRequest)).Times(0);

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    pushResponse(getStateResponse);

    service->startHealthCheck();
    responseQueue.waitQueueEmpty();
    service->stopHealthCheck();

    pushResponse(streamInputResponse);
    pushResponse(avbInterfaceResponse);
    pushResponse(clockDomainResponse);
    pushResponse(getCountersResponse);

    service->startDiagRead();
    responseQueue.waitQueueEmpty();
    service->stopDiagRead();
}

TEST_F(REF_19670_ReadDiagnosis, readDiag_openError)
{
    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);
    const std::vector<uint32_t> comoCounters{1};
    constexpr uint32_t systemLogFileSize = 200;

    checkStartAndSubmit();

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse = makeGetStatusResultResponse(systemLogFileSize);

    sequenceId++;

    const auto getStateRequest = makeGetStateRequest();
    const auto getStateResponse = makeGetStateResultResponse(ELinkState::ETHERNET_READY);

    sequenceId++;

    const auto [streamInputRequest, streamInputResponse] =
        makeCountersRequestResponse(ECounterGroup::STREAM_INPUT, counters);

    sequenceId++;

    const auto [avbInterfaceRequest, avbInterfaceResponse] =
        makeCountersRequestResponse(ECounterGroup::AVB_INTERFACE, counters);

    sequenceId++;

    const auto [clockDomainRequest, clockDomainResponse] =
        makeCountersRequestResponse(ECounterGroup::CLOCK_DOMAIN, counters);

    sequenceId++;

    const auto getCountersRequest = makeGetComoCountersRequest();
    const auto getCountersResponse = makeGetComoCountersResponse(comoCounters);

    sequenceId++;

    const auto openSeqId = sequenceId;
    const auto openRequest = makeOpenRequest(SYSTEM_LOG_FILE);

    EXPECT_CALL(aecpTimeoutControl, createTask_rvr(_, AECP_TIMEOUT, _))
        .WillRepeatedly([this, openSeqId](auto seqId, auto, auto timeoutTask) {
            if (seqId == openSeqId) {
                submitTimeoutTask(timeoutTask);
                std::unique_lock<std::mutex> lock{mutex};
                timeoutCallbackSubmitted = true;
                condVar.notify_one();
            }
        });

    sequenceId++;

    const auto readRequest = makeReadRequest(FILE_HANDLE, READ_OFFSET, systemLogFileSize);

    EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getStateRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(streamInputRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(avbInterfaceRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(clockDomainRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getCountersRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(openRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(readRequest)).Times(0);

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    pushResponse(getStateResponse);

    service->startHealthCheck();
    responseQueue.waitQueueEmpty();
    service->stopHealthCheck();

    pushResponse(streamInputResponse);
    pushResponse(avbInterfaceResponse);
    pushResponse(clockDomainResponse);
    pushResponse(getCountersResponse);

    service->startDiagRead();

    std::unique_lock<std::mutex> lock{mutex};
    condVar.wait(lock, [this] { return timeoutCallbackSubmitted; });
    responseQueue.waitQueueEmpty();

    service->stopDiagRead();
}

TEST_F(REF_19670_ReadDiagnosis, readDiag_open_immediateClose_openTimeout)
{
    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);
    const std::vector<uint32_t> comoCounters{1};
    constexpr uint32_t systemLogFileSize = 200;

    checkStartAndSubmit();

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse = makeGetStatusResultResponse(systemLogFileSize);

    sequenceId++;

    const auto getStateRequest = makeGetStateRequest();
    const auto getStateResponse = makeGetStateResultResponse(ELinkState::ETHERNET_READY);

    sequenceId++;

    const auto [streamInputRequest, streamInputResponse] =
        makeCountersRequestResponse(ECounterGroup::STREAM_INPUT, counters);

    sequenceId++;

    const auto [avbInterfaceRequest, avbInterfaceResponse] =
        makeCountersRequestResponse(ECounterGroup::AVB_INTERFACE, counters);

    sequenceId++;

    const auto [clockDomainRequest, clockDomainResponse] =
        makeCountersRequestResponse(ECounterGroup::CLOCK_DOMAIN, counters);

    sequenceId++;

    const auto getCountersRequest = makeGetComoCountersRequest();
    const auto getCountersResponse = makeGetComoCountersResponse(comoCounters);

    sequenceId++;

    const auto openSeqId = sequenceId;
    const auto openRequest = makeOpenRequest(SYSTEM_LOG_FILE);

    EXPECT_CALL(aecpTimeoutControl, createTask_rvr(_, AECP_TIMEOUT, _))
        .WillRepeatedly([this, openSeqId](auto seqId, auto, auto timeoutTask) {
            if (seqId == openSeqId) {
                submitTimeoutTask(timeoutTask);
                std::unique_lock<std::mutex> lock{mutex};
                timeoutCallbackSubmitted = true;
                condVar.notify_one();
            }
        });

    EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getStateRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(streamInputRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(avbInterfaceRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(clockDomainRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getCountersRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(openRequest)).Times(1);

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    pushResponse(getStateResponse);

    service->startHealthCheck();
    responseQueue.waitQueueEmpty();
    service->stopHealthCheck();

    pushResponse(streamInputResponse);
    pushResponse(avbInterfaceResponse);
    pushResponse(clockDomainResponse);
    pushResponse(getCountersResponse);

    service->startDiagRead();

    std::unique_lock<std::mutex> lock{mutex};
    condVar.wait(lock, [this] { return timeoutCallbackSubmitted; });
    service->stopDiagRead();
    responseQueue.waitQueueEmpty();
}

TEST_F(REF_19670_ReadDiagnosis, readDiag_readError)
{
    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);
    const std::vector<uint32_t> comoCounters{1};
    constexpr uint32_t systemLogFileSize = 200;

    checkStartAndSubmit();

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse = makeGetStatusResultResponse(systemLogFileSize);

    sequenceId++;

    const auto getStateRequest = makeGetStateRequest();
    const auto getStateResponse = makeGetStateResultResponse(ELinkState::ETHERNET_READY);

    sequenceId++;

    const auto [streamInputRequest, streamInputResponse] =
        makeCountersRequestResponse(ECounterGroup::STREAM_INPUT, counters);

    sequenceId++;

    const auto [avbInterfaceRequest, avbInterfaceResponse] =
        makeCountersRequestResponse(ECounterGroup::AVB_INTERFACE, counters);

    sequenceId++;

    const auto [clockDomainRequest, clockDomainResponse] =
        makeCountersRequestResponse(ECounterGroup::CLOCK_DOMAIN, counters);

    sequenceId++;

    const auto getCountersRequest = makeGetComoCountersRequest();
    const auto getCountersResponse = makeGetComoCountersResponse(comoCounters);

    sequenceId++;

    const auto openRequest = makeOpenRequest(SYSTEM_LOG_FILE);
    const auto openResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto readRequest = makeReadRequest(FILE_HANDLE, READ_OFFSET, systemLogFileSize);
    const auto readResponse = makeReadErrorResponse();

    sequenceId++;

    const auto closeRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeResponse = makeCloseResponse();

    EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getStateRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(streamInputRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(avbInterfaceRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(clockDomainRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getCountersRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(openRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(readRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(closeRequest)).Times(1);

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    pushResponse(getStateResponse);

    service->startHealthCheck();
    responseQueue.waitQueueEmpty();
    service->stopHealthCheck();

    pushResponse(streamInputResponse);
    pushResponse(avbInterfaceResponse);
    pushResponse(clockDomainResponse);
    pushResponse(getCountersResponse);
    pushResponse(openResponse);
    pushResponse(readResponse);
    pushResponse(closeResponse);

    service->startDiagRead();
    responseQueue.waitQueueEmpty();
    service->stopDiagRead();
}

TEST_F(REF_19670_ReadDiagnosis, readDiag_readTimeout)
{
    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);
    const std::vector<uint32_t> comoCounters{1};
    constexpr uint32_t systemLogFileSize = 200;

    checkStartAndSubmit();

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse = makeGetStatusResultResponse(systemLogFileSize);

    sequenceId++;

    const auto getStateRequest = makeGetStateRequest();
    const auto getStateResponse = makeGetStateResultResponse(ELinkState::ETHERNET_READY);

    sequenceId++;

    const auto [streamInputRequest, streamInputResponse] =
        makeCountersRequestResponse(ECounterGroup::STREAM_INPUT, counters);

    sequenceId++;

    const auto [avbInterfaceRequest, avbInterfaceResponse] =
        makeCountersRequestResponse(ECounterGroup::AVB_INTERFACE, counters);

    sequenceId++;

    const auto [clockDomainRequest, clockDomainResponse] =
        makeCountersRequestResponse(ECounterGroup::CLOCK_DOMAIN, counters);

    sequenceId++;

    const auto getCountersRequest = makeGetComoCountersRequest();
    const auto getCountersResponse = makeGetComoCountersResponse(comoCounters);

    sequenceId++;

    const auto openRequest = makeOpenRequest(SYSTEM_LOG_FILE);
    const auto openResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const auto readSeqId = sequenceId;
    const auto readRequest = makeReadRequest(FILE_HANDLE, READ_OFFSET, systemLogFileSize);
    EXPECT_CALL(aecpTimeoutControl, createTask_rvr(_, AECP_TIMEOUT, _))
        .WillRepeatedly([this, readSeqId](auto seqId, auto, auto timeoutTask) {
            if (seqId == readSeqId) {
                submitTimeoutTask(timeoutTask);
                std::unique_lock<std::mutex> lock{mutex};
                timeoutCallbackSubmitted = true;
                condVar.notify_one();
            }
        });

    sequenceId++;

    const auto closeRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeResponse = makeCloseResponse();

    EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getStateRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(streamInputRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(avbInterfaceRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(clockDomainRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getCountersRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(openRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(readRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(closeRequest)).Times(1);

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    pushResponse(getStateResponse);

    service->startHealthCheck();
    responseQueue.waitQueueEmpty();
    service->stopHealthCheck();

    pushResponse(streamInputResponse);
    pushResponse(avbInterfaceResponse);
    pushResponse(clockDomainResponse);
    pushResponse(getCountersResponse);
    pushResponse(openResponse);
    pushResponse(closeResponse);

    service->startDiagRead();
    std::unique_lock<std::mutex> lock{mutex};
    condVar.wait(lock, [this] { return timeoutCallbackSubmitted; });
    responseQueue.waitQueueEmpty();
    service->stopDiagRead();
}

TEST_F(REF_19670_ReadDiagnosis, readDiag_logSizeReachedLimit)
{
    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);
    const std::vector<uint32_t> comoCounters{1};
    constexpr uint32_t systemLogFileSize = 200;

    checkStartAndSubmit();

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse = makeGetStatusResultResponse(systemLogFileSize);

    sequenceId++;

    const auto getStateRequest = makeGetStateRequest();
    const auto getStateResponse = makeGetStateResultResponse(ELinkState::ETHERNET_READY);

    sequenceId++;

    const auto [streamInputRequest, streamInputResponse] =
        makeCountersRequestResponse(ECounterGroup::STREAM_INPUT, counters);

    sequenceId++;

    const auto [avbInterfaceRequest, avbInterfaceResponse] =
        makeCountersRequestResponse(ECounterGroup::AVB_INTERFACE, counters);

    sequenceId++;

    const auto [clockDomainRequest, clockDomainResponse] =
        makeCountersRequestResponse(ECounterGroup::CLOCK_DOMAIN, counters);

    sequenceId++;

    const auto getCountersRequest = makeGetComoCountersRequest();
    const auto getCountersResponse = makeGetComoCountersResponse(comoCounters);

    sequenceId++;

    const auto openRequest = makeOpenRequest(SYSTEM_LOG_FILE);
    const auto openResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const SystemLogEntry logEntry{
        .type = 0x00,
        .timestamp = 0x2340585,
        .uniqueIdentifier = 0x12355,
        .data = {0x03, 0x02, 0x01, 0x00},
    };
    const auto logDataObject = systemLogEntryToRootObject(logEntry);
    // size of one logData portion is 43 * 3 = 129, two data portions will exceed the
    // expected size 200
    const auto logData = toRootObjects(logDataObject, logDataObject, logDataObject);

    const auto readRequest0 = makeReadRequest(FILE_HANDLE, READ_OFFSET, systemLogFileSize);
    const auto readResponse0 = makeReadResponse(logData);

    sequenceId++;

    const auto readRequest1 = makeReadRequest(FILE_HANDLE, READ_OFFSET, systemLogFileSize - 129);
    const auto readResponse1 = makeReadResponse(logData);

    sequenceId++;

    const auto closeRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeResponse = makeCloseResponse();

    EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getStateRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(streamInputRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(avbInterfaceRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(clockDomainRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getCountersRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(openRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(readRequest0)).Times(1);
    EXPECT_CALL(avtpSocket, send(readRequest1)).Times(1);
    EXPECT_CALL(avtpSocket, send(closeRequest)).Times(1);

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    pushResponse(getStateResponse);

    service->startHealthCheck();
    responseQueue.waitQueueEmpty();
    service->stopHealthCheck();

    pushResponse(streamInputResponse);
    pushResponse(avbInterfaceResponse);
    pushResponse(clockDomainResponse);
    pushResponse(getCountersResponse);
    pushResponse(openResponse);
    pushResponse(readResponse0);
    pushResponse(readResponse1);
    pushResponse(closeResponse);

    service->startDiagRead();
    responseQueue.waitQueueEmpty();
    service->stopDiagRead();
}

TEST_F(REF_19670_ReadDiagnosis, readDiag_ReadCountReachedLimit)
{
    const std::vector<uint8_t> counters(AVNU_COUNTERS_DATA_SIZE_BYTES, 1);
    const std::vector<uint32_t> comoCounters{1};
    constexpr uint32_t systemLogFileSize = 4080;
    // 10 is a limit
    constexpr int readCountOverLimit = 10;

    checkStartAndSubmit();

    const auto getStatusRequest = makeGetStatusRequest();
    const auto getStatusResponse = makeGetStatusResultResponse(systemLogFileSize);

    sequenceId++;

    const auto getStateRequest = makeGetStateRequest();
    const auto getStateResponse = makeGetStateResultResponse(ELinkState::ETHERNET_READY);

    sequenceId++;

    const auto [streamInputRequest, streamInputResponse] =
        makeCountersRequestResponse(ECounterGroup::STREAM_INPUT, counters);

    sequenceId++;

    const auto [avbInterfaceRequest, avbInterfaceResponse] =
        makeCountersRequestResponse(ECounterGroup::AVB_INTERFACE, counters);

    sequenceId++;

    const auto [clockDomainRequest, clockDomainResponse] =
        makeCountersRequestResponse(ECounterGroup::CLOCK_DOMAIN, counters);

    sequenceId++;

    const auto getCountersRequest = makeGetComoCountersRequest();
    const auto getCountersResponse = makeGetComoCountersResponse(comoCounters);

    sequenceId++;

    const auto openRequest = makeOpenRequest(SYSTEM_LOG_FILE);
    const auto openResponse = makeOpenResponse(FILE_HANDLE);

    sequenceId++;

    const SystemLogEntry logEntry{
        .type = 0x00,
        .timestamp = 0x2340585,
        .uniqueIdentifier = 0x12355,
        .data = {0x03, 0x02, 0x01, 0x00},
    };
    const auto logData = systemLogEntryToRootObject(logEntry);

    std::vector<std::vector<uint8_t>> readRequests;
    std::vector<std::vector<uint8_t>> readResponses;

    for (int i = 0; i < readCountOverLimit; ++i) {
        readRequests.emplace_back(makeReadRequest(FILE_HANDLE, READ_OFFSET, MAX_READ_COUNT));
        readResponses.emplace_back(makeReadResponse(logData));
        sequenceId++;
    }

    const auto closeRequest = makeCloseRequest(FILE_HANDLE);
    const auto closeResponse = makeCloseResponse();

    EXPECT_CALL(avtpSocket, send(getStatusRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getStateRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(streamInputRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(avbInterfaceRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(clockDomainRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(getCountersRequest)).Times(1);
    EXPECT_CALL(avtpSocket, send(openRequest)).Times(1);

    for (int i = 0; i < readCountOverLimit; ++i) {
        EXPECT_CALL(avtpSocket, send(readRequests[i])).Times(1);
    }

    EXPECT_CALL(avtpSocket, send(closeRequest)).Times(1);

    service->connect(interfaceName, callbackMock);

    pushResponse(getStatusResponse);
    pushResponse(getStateResponse);

    service->startHealthCheck();
    responseQueue.waitQueueEmpty();
    service->stopHealthCheck();

    pushResponse(streamInputResponse);
    pushResponse(avbInterfaceResponse);
    pushResponse(clockDomainResponse);
    pushResponse(getCountersResponse);
    pushResponse(openResponse);
    for (int i = 0; i < readCountOverLimit; ++i) {
        pushResponse(readResponses[i]);
    }
    pushResponse(closeResponse);

    service->startDiagRead();
    responseQueue.waitQueueEmpty();
    service->stopDiagRead();
}
