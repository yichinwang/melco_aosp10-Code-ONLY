/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public

#include "ContinuousBinaryLogRecord.h"
#include "logdogdDefine.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::ContinuousBinaryLogRecord;
using mitsubishielectric::ahu::logdogdaemon::CyclicLogFileHeader;
using mitsubishielectric::ahu::logdogdaemon::LogWriteInfo;

ContinuousBinaryLogRecord* binary_log_obj = nullptr;
LogWriteParameter param;
CyclicLogFileHeader header;
const unsigned char* data;

class ContinuousBinaryLogRecordTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
    }
    void TearDown() override
    {
    }
};

TEST_F(ContinuousBinaryLogRecordTest, initializeObject)
{
    std::cerr << "ContinuousBinaryLogRecordTest_0" << std::endl;
    unsigned int data_size = 5;
    char* data_pre = reinterpret_cast<char*>(
        malloc(sizeof(unsigned char) * data_size));
    strcpy(data_pre, "data\0");
    data = const_cast<const unsigned char*>(
        reinterpret_cast<unsigned char*>(data_pre));
    binary_log_obj
        = new ContinuousBinaryLogRecord(data, data_size, &param, &header);
}

TEST_F(ContinuousBinaryLogRecordTest, siftTailRecord)
{
    param.fileSize = 25;
    binary_log_obj->siftTailRecord();

    param.fileSize = 0;
    binary_log_obj->siftTailRecord();
}

TEST_F(ContinuousBinaryLogRecordTest, updateInnerParameter)
{
    binary_log_obj->updateInnerParameter();
}

TEST_F(ContinuousBinaryLogRecordTest, getLogWriteInfo)
{
    LogWriteInfo info;
    binary_log_obj->getLogWriteInfo(&info);
}

TEST_F(ContinuousBinaryLogRecordTest, rollbackLogWriteInfo)
{
    LogWriteInfo info;
    binary_log_obj->rollbackLogWriteInfo(info);
}

TEST_F(ContinuousBinaryLogRecordTest, deleteObj)
{
    delete binary_log_obj;
    std::cerr << "ContinuousBinaryLogRecordTest_1" << std::endl;
}

} // namespace
