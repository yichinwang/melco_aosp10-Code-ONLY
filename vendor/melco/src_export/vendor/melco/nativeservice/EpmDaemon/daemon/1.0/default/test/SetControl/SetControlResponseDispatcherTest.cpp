/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SetControlDispatcher.h"

#include "MockSetControlCommandSender.h"
#include "MockSetControlResponseHandler.h"

#include "EErrorCode.h"
#include "Tbon.h"
#include "TbonParameter.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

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
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::Test;

constexpr uint16_t METHOD_ID = 1;
constexpr uint16_t DESCRIPTOR_INDEX = 2;
constexpr uint16_t SEQUENCE_ID = 3;

class SetControlDispatcherTest : public Test {
public:
    SetControlDispatcherTest()
        : handler{std::make_shared<NiceMock<MockSetControlResponseHandler>>()}
        , mSetControlDispatcher{mSetControlCommandSender}
    {
    }

protected:
    ~SetControlDispatcherTest();

    std::shared_ptr<NiceMock<MockSetControlResponseHandler>> handler;
    NiceMock<MockSetControlCommandSender> mSetControlCommandSender;
    SetControlDispatcher mSetControlDispatcher;
};

SetControlDispatcherTest::~SetControlDispatcherTest() {}

TEST_F(SetControlDispatcherTest, subscribe_Handler_Exists)
{
    const std::vector<TbonParameter> data{
        {TbonParamType::UINT16, tbon_fromUint16(METHOD_ID)},
    };
    mSetControlDispatcher.subscribe(METHOD_ID, handler);
    mSetControlDispatcher.subscribe(METHOD_ID, handler);
    ON_CALL(mSetControlCommandSender, prepare(DESCRIPTOR_INDEX, data))
        .WillByDefault(Return(SEQUENCE_ID));

    EXPECT_CALL(*handler, onTimeout(SEQUENCE_ID)).Times(1);

    mSetControlDispatcher.prepare(DESCRIPTOR_INDEX, data);
    mSetControlDispatcher.onTimeout(SEQUENCE_ID);
}

TEST_F(SetControlDispatcherTest, subscribe_Handler_DoesNot_Exist)
{
    mSetControlDispatcher.subscribe(METHOD_ID,
                                    std::make_shared<NiceMock<MockSetControlResponseHandler>>());

    EXPECT_CALL(*handler, onTimeout(SEQUENCE_ID)).Times(0);

    mSetControlDispatcher.onTimeout(METHOD_ID);
}

TEST_F(SetControlDispatcherTest, onResponse_Handler_Exists)
{
    constexpr int RESPONSE_TYPE_RESULT = 0;
    const std::vector<TbonParameter> tbonParametersVector = {
        {TbonParamType::UINT16, tbon_fromUint16(METHOD_ID)},
        {TbonParamType::UINT16, tbon_fromEnum8(RESPONSE_TYPE_RESULT)},
        {TbonParamType::UINT16, tbon_fromUint16(0)},
        {TbonParamType::UINT16, tbon_fromUint16(SEQUENCE_ID)},
    };
    const std::vector<TbonParameter> tbonParametersVector1 = {
        {TbonParamType::UINT16, tbon_fromUint16(METHOD_ID)},
    };
    ON_CALL(mSetControlCommandSender, prepare(DESCRIPTOR_INDEX, tbonParametersVector))
        .WillByDefault(Return(SEQUENCE_ID));
    mSetControlDispatcher.subscribe(METHOD_ID, handler);

    EXPECT_CALL(*handler, onResponse(tbonParametersVector)).Times(1);

    mSetControlDispatcher.prepare(DESCRIPTOR_INDEX, tbonParametersVector);
    mSetControlDispatcher.onResponse(tbonParametersVector);
}

TEST_F(SetControlDispatcherTest, onResponse_Handler_Doesnt_Exist)
{
    const std::vector<TbonParameter> tbonParametersVector = {
        {TbonParamType::UINT16, tbon_fromUint16(0x0000)},
    };

    EXPECT_CALL(*handler, onResponse(_)).Times(0);

    mSetControlDispatcher.onResponse(tbonParametersVector);
}

TEST_F(SetControlDispatcherTest, send_Auto_Generated_SequenceId)
{
    const std::vector<TbonParameter> data{
        {TbonParamType::UINT16, tbon_fromUint16(METHOD_ID)},
    };
    ON_CALL(mSetControlCommandSender, prepare(DESCRIPTOR_INDEX, data))
        .WillByDefault(Return(SEQUENCE_ID));

    EXPECT_CALL(mSetControlCommandSender, prepare(DESCRIPTOR_INDEX, data))
        .WillOnce(Return(SEQUENCE_ID));
    EXPECT_CALL(mSetControlCommandSender, send(SEQUENCE_ID, _, false)).Times(1);

    mSetControlDispatcher.send(DESCRIPTOR_INDEX, data);
}

TEST_F(SetControlDispatcherTest, send_sequenceId_generated_before)
{
    EXPECT_CALL(mSetControlCommandSender, send(SEQUENCE_ID, _, false)).Times(1);

    mSetControlDispatcher.send(SEQUENCE_ID);
}

TEST_F(SetControlDispatcherTest, prepare)
{
    const std::vector<TbonParameter> data{
        {TbonParamType::UINT16, tbon_fromUint16(METHOD_ID)},
    };
    ON_CALL(mSetControlCommandSender, prepare(DESCRIPTOR_INDEX, data))
        .WillByDefault(Return(SEQUENCE_ID));
    mSetControlDispatcher.subscribe(METHOD_ID, handler);

    EXPECT_CALL(mSetControlCommandSender, prepare(DESCRIPTOR_INDEX, data))
        .WillOnce(Return(SEQUENCE_ID));

    mSetControlDispatcher.prepare(DESCRIPTOR_INDEX, data);
}

TEST_F(SetControlDispatcherTest, linkSequenceId_sequenceid_exists)
{
    const std::vector<TbonParameter> data{
        {TbonParamType::UINT16, tbon_fromUint16(METHOD_ID)},
    };
    ON_CALL(mSetControlCommandSender, prepare(DESCRIPTOR_INDEX, data))
        .WillByDefault(Return(SEQUENCE_ID));
    mSetControlDispatcher.subscribe(METHOD_ID, handler);
    mSetControlDispatcher.prepare(DESCRIPTOR_INDEX, data);

    EXPECT_CALL(mSetControlCommandSender, prepare(DESCRIPTOR_INDEX, data))
        .WillOnce(Return(SEQUENCE_ID));

    mSetControlDispatcher.prepare(DESCRIPTOR_INDEX, data);
}

TEST_F(SetControlDispatcherTest, onCommonError_No_Registered_Handler)
{
    std::shared_ptr<NiceMock<MockSetControlResponseHandler>> dummyHandler;
    mSetControlDispatcher.subscribe(0xFFFF, dummyHandler);

    EXPECT_CALL(*handler, onCommonError(_, _)).Times(0);

    mSetControlDispatcher.onCommonError(SEQUENCE_ID, EErrorCode::PARSE_ERROR);
}

TEST_F(SetControlDispatcherTest, onCommonError)
{
    const std::vector<TbonParameter> data{
        {TbonParamType::UINT16, tbon_fromUint16(METHOD_ID)},
    };
    mSetControlDispatcher.subscribe(METHOD_ID, handler);
    ON_CALL(mSetControlCommandSender, prepare(DESCRIPTOR_INDEX, data))
        .WillByDefault(Return(SEQUENCE_ID));
    mSetControlDispatcher.prepare(DESCRIPTOR_INDEX, data);

    EXPECT_CALL(*handler, onCommonError(SEQUENCE_ID, EErrorCode::PARSE_ERROR)).Times(1);

    mSetControlDispatcher.onCommonError(SEQUENCE_ID, EErrorCode::PARSE_ERROR);
}

TEST_F(SetControlDispatcherTest, onResponseItEqualEnd)
{
    const uint16_t BAD_SEQUENCE_ID = 228;

    constexpr int RESPONSE_TYPE_RESULT = 0;
    const std::vector<TbonParameter> tbonParametersVector = {
        {TbonParamType::UINT16, tbon_fromUint16(METHOD_ID)},
        {TbonParamType::UINT16, tbon_fromEnum8(RESPONSE_TYPE_RESULT)},
        {TbonParamType::UINT16, tbon_fromUint16(0)},
        {TbonParamType::UINT16, tbon_fromUint16(BAD_SEQUENCE_ID)},
    };
    const std::vector<TbonParameter> tbonParametersVector1 = {
        {TbonParamType::UINT16, tbon_fromUint16(METHOD_ID)},
    };
    ON_CALL(mSetControlCommandSender, prepare(DESCRIPTOR_INDEX, tbonParametersVector))
        .WillByDefault(Return(SEQUENCE_ID));
    mSetControlDispatcher.subscribe(METHOD_ID, handler);

    EXPECT_CALL(*handler, onResponse(tbonParametersVector)).Times(1);

    mSetControlDispatcher.prepare(DESCRIPTOR_INDEX, tbonParametersVector);
    mSetControlDispatcher.onResponse(tbonParametersVector);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
