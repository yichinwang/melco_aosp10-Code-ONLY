/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetControlResponseReceiver.h"

#include "AecpHeader.h"
#include "EErrorCode.h"
#include "MockSetControlResponseHandler.h"
#include "Tbon.h"
#include "TbonParameter.h"
#include "TbonResponse.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <algorithm>
#include <memory>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::_;
using ::testing::Matcher;
using ::testing::Test;

constexpr uint16_t DESCRIPTOR_INDEX = 1;
constexpr uint16_t SEQUENCE_ID = 1;

class SetControlResponseReceiverTest : public Test {
public:
    SetControlResponseReceiverTest()
        : mSetControlResponseReceiver{}
    {
    }

protected:
    ~SetControlResponseReceiverTest();

    SetControlResponseReceiver mSetControlResponseReceiver;
};

SetControlResponseReceiverTest::~SetControlResponseReceiverTest() {}

TEST_F(SetControlResponseReceiverTest, subscribe_Handler_Exists)
{
    constexpr AecpHeader header{.descriptorIndex = DESCRIPTOR_INDEX, .sequenceId = SEQUENCE_ID};
    std::shared_ptr<MockSetControlResponseHandler> handler =
        std::make_shared<MockSetControlResponseHandler>();
    mSetControlResponseReceiver.subscribe(DESCRIPTOR_INDEX, handler);

    // Check that double subscribe does not rewrite old handler.
    EXPECT_CALL(*handler, onTimeout(SEQUENCE_ID)).Times(2);

    mSetControlResponseReceiver.onTimeout(header);

    mSetControlResponseReceiver.subscribe(DESCRIPTOR_INDEX, handler);

    mSetControlResponseReceiver.onTimeout(header);
}

TEST_F(SetControlResponseReceiverTest, subscribe_Handler_DoesNot_Exist)
{
    constexpr AecpHeader header{.descriptorIndex = DESCRIPTOR_INDEX, .sequenceId = SEQUENCE_ID};
    std::shared_ptr<MockSetControlResponseHandler> handler =
        std::make_shared<MockSetControlResponseHandler>();
    mSetControlResponseReceiver.subscribe(DESCRIPTOR_INDEX, handler);

    EXPECT_CALL(*handler, onTimeout(SEQUENCE_ID)).Times(1);

    mSetControlResponseReceiver.onTimeout(header);
}

TEST_F(SetControlResponseReceiverTest, onReceive_Response_Result)
{
    const std::vector<TbonParameter> tbonParametersVector = {
        {TbonParamType::UINT8, tbon_fromUint8(0xFF)},  // dummy field
    };
    const std::vector<TbonParameter> data = {
        {TbonParamType::UINT8, tbon_fromUint8(0xFF)},  // dummy field
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::RESULT))},
        {TbonParamType::OBJECT, toByteArray(tbonParametersVector)},
    };

    const auto rootObjectBytes = toRootObject(toByteArray(data));

    std::shared_ptr<MockSetControlResponseHandler> handler =
        std::make_shared<MockSetControlResponseHandler>();
    mSetControlResponseReceiver.subscribe(DESCRIPTOR_INDEX, handler);

    EXPECT_CALL(*handler, onResponse(data)).Times(1);
    EXPECT_CALL(*handler, onCommonError(_, _)).Times(0);

    mSetControlResponseReceiver.onReceive(0, AecpHeader{.descriptorIndex = DESCRIPTOR_INDEX},
                                          rootObjectBytes);
}

TEST_F(SetControlResponseReceiverTest, onReceive_CommonError_Result)
{
    const std::vector<TbonParameter> tbonParametersVector = {
        {TbonParamType::ENUM8, tbon_fromUint8(100)},  // 100 equals to EErrorCode::PARSE_ERROR
    };
    const std::vector<TbonParameter> data = {
        {TbonParamType::UINT8, tbon_fromUint8(0xFF)},  // dummy field
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
        {TbonParamType::OBJECT, toByteArray(tbonParametersVector)},
    };

    const auto rootObjectBytes = toRootObject(toByteArray(data));

    std::shared_ptr<MockSetControlResponseHandler> handler =
        std::make_shared<MockSetControlResponseHandler>();
    mSetControlResponseReceiver.subscribe(DESCRIPTOR_INDEX, handler);

    EXPECT_CALL(*handler, onResponse(_)).Times(0);
    EXPECT_CALL(*handler, onCommonError(SEQUENCE_ID, EErrorCode::PARSE_ERROR)).Times(1);

    mSetControlResponseReceiver.onReceive(
        0, AecpHeader{.descriptorIndex = DESCRIPTOR_INDEX, .sequenceId = SEQUENCE_ID},
        rootObjectBytes);
}

TEST_F(SetControlResponseReceiverTest, onReceive_Other_Error_Result)
{
    const std::vector<TbonParameter> tbonParametersVector = {
        {TbonParamType::ENUM8, tbon_fromUint8(1)},
    };
    const std::vector<TbonParameter> data = {
        {TbonParamType::UINT8, tbon_fromUint8(0xFF)},  // dummy field
        {TbonParamType::ENUM8, tbon_fromEnum8(static_cast<uint8_t>(TbonResponse::ERROR))},
        {TbonParamType::OBJECT, toByteArray(tbonParametersVector)},
    };

    const auto rootObjectBytes = toRootObject(toByteArray(data));

    std::shared_ptr<MockSetControlResponseHandler> handler =
        std::make_shared<MockSetControlResponseHandler>();
    mSetControlResponseReceiver.subscribe(DESCRIPTOR_INDEX, handler);

    EXPECT_CALL(*handler, onResponse(data)).Times(1);
    EXPECT_CALL(*handler, onCommonError(_, _)).Times(0);

    mSetControlResponseReceiver.onReceive(
        0, AecpHeader{.descriptorIndex = DESCRIPTOR_INDEX, .sequenceId = SEQUENCE_ID},
        rootObjectBytes);
}

TEST_F(SetControlResponseReceiverTest, onReceive_status_not_success)
{
    std::shared_ptr<MockSetControlResponseHandler> handler =
        std::make_shared<MockSetControlResponseHandler>();

    EXPECT_CALL(*handler, onResponse(_)).Times(0);
    EXPECT_CALL(*handler, onTimeout(_)).Times(0);

    mSetControlResponseReceiver.onReceive(0x01, AecpHeader{.descriptorIndex = 0xFF},
                                          std::vector<uint8_t>{});
}

TEST_F(SetControlResponseReceiverTest, onReceive_Handler_Doesnt_Exist)
{
    std::shared_ptr<MockSetControlResponseHandler> handler =
        std::make_shared<MockSetControlResponseHandler>();

    EXPECT_CALL(*handler, onResponse(_)).Times(0);

    mSetControlResponseReceiver.onReceive(0, AecpHeader{.descriptorIndex = DESCRIPTOR_INDEX},
                                          std::vector<uint8_t>{});
}

TEST_F(SetControlResponseReceiverTest, onTimeout_Handler_Exists)
{
    std::shared_ptr<MockSetControlResponseHandler> handler =
        std::make_shared<MockSetControlResponseHandler>();
    mSetControlResponseReceiver.subscribe(DESCRIPTOR_INDEX, handler);

    EXPECT_CALL(*handler, onTimeout(SEQUENCE_ID));

    mSetControlResponseReceiver.onTimeout(
        AecpHeader{.descriptorIndex = DESCRIPTOR_INDEX, .sequenceId = SEQUENCE_ID});
}

TEST_F(SetControlResponseReceiverTest, onTimeout_Handler_Doesnt_Exist)
{
    std::shared_ptr<MockSetControlResponseHandler> handler =
        std::make_shared<MockSetControlResponseHandler>();

    EXPECT_CALL(*handler, onTimeout(_)).Times(0);

    mSetControlResponseReceiver.onTimeout(AecpHeader{.descriptorIndex = DESCRIPTOR_INDEX});
}

TEST_F(SetControlResponseReceiverTest, onReceive_emptyObject)
{
    const std::vector<TbonParameter> emptyData = {};
    const auto rootObjectBytes = toRootObject(toByteArray(emptyData));

    std::shared_ptr<MockSetControlResponseHandler> mockHandler =
        std::make_shared<MockSetControlResponseHandler>();
    mSetControlResponseReceiver.subscribe(DESCRIPTOR_INDEX, mockHandler);

    EXPECT_CALL(*mockHandler, onTimeout(SEQUENCE_ID)).Times(1);
    EXPECT_CALL(*mockHandler, onCommonError(_, _)).Times(0);

    mSetControlResponseReceiver.onReceive(
        0, AecpHeader{.descriptorIndex = DESCRIPTOR_INDEX, .sequenceId = SEQUENCE_ID},
        rootObjectBytes);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
