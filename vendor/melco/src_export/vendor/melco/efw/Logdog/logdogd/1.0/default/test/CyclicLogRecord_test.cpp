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

#include "CyclicLogRecord.h"
#include "logdogdDefine.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::CyclicLogFileHeader;
using mitsubishielectric::ahu::logdogdaemon::CyclicLogRecord;
using mitsubishielectric::ahu::logdogdaemon::LogWriteInfo;

CyclicLogRecord* cyclic_log_obj = nullptr;
CyclicLogRecord* cyclic_log_obj2 = nullptr;
CyclicLogRecord* cyclic_log_obj3 = nullptr;
LogWriteParameter param;
LogWriteParameter param_fix;
CyclicLogFileHeader header;
const unsigned char* data;

class CyclicLogRecordTest : public ::testing::Test
{
protected:
    void SetUp() override
    {
    }
    void TearDown() override
    {
    }
};

TEST_F(CyclicLogRecordTest, initializeObject)
{
    std::cerr << "CyclicLogRecordTest_0" << std::endl;
    unsigned int data_size = 100;
    char* data_pre = reinterpret_cast<char*>(
        malloc(sizeof(unsigned char) * data_size));
    strcpy(data_pre, "data\0");
    data = const_cast<const unsigned char*>(
        reinterpret_cast<unsigned char*>(data_pre));
    param_fix.logKind = LDD_CLOG_DATA_TYPE_FIXED;
    cyclic_log_obj = new CyclicLogRecord(data, data_size, &param, &header);
    cyclic_log_obj2 = new CyclicLogRecord(data, data_size, &param_fix, &header,
                          mitsubishielectric::ahu::logdogdaemon::CyclicLogRecord::REGULAR);
    cyclic_log_obj3 = new CyclicLogRecord(data, data_size, &param_fix, &header,
                          mitsubishielectric::ahu::logdogdaemon::CyclicLogRecord::NO_FOOTER);
}

TEST_F(CyclicLogRecordTest, siftTailRecord)
{
    param.fileSize = 25;
    cyclic_log_obj->siftTailRecord();
    cyclic_log_obj2->siftTailRecord();
    cyclic_log_obj3->siftTailRecord();

    param.fileSize = 0;
    cyclic_log_obj->siftTailRecord();
    cyclic_log_obj2->siftTailRecord();
    cyclic_log_obj3->siftTailRecord();
}

TEST_F(CyclicLogRecordTest, updateInnerParameter)
{
    cyclic_log_obj->updateInnerParameter();
    cyclic_log_obj2->updateInnerParameter();
    cyclic_log_obj3->updateInnerParameter();
}

TEST_F(CyclicLogRecordTest, checkRecordData)
{
    param.fileSize = 25;
    cyclic_log_obj->siftTailRecord();
    cyclic_log_obj2->siftTailRecord();
    cyclic_log_obj3->siftTailRecord();

    cyclic_log_obj->checkRecordData();
    cyclic_log_obj2->checkRecordData();
    cyclic_log_obj3->checkRecordData();
}

TEST_F(CyclicLogRecordTest, getRecordDataSize)
{
    int  addr = sizeof(unsigned int);
    cyclic_log_obj2->getRecordDataSize(addr);
    cyclic_log_obj3->getRecordDataSize(addr);
}

TEST_F(CyclicLogRecordTest, rollbackLogWriteInfo)
{
    LogWriteInfo writeInf;
    cyclic_log_obj2->rollbackLogWriteInfo(writeInf);
    cyclic_log_obj3->rollbackLogWriteInfo(writeInf);
}

TEST_F(CyclicLogRecordTest, deleteObj)
{
    delete cyclic_log_obj3;
    delete cyclic_log_obj2;
    delete cyclic_log_obj;
    std::cerr << "CyclicLogRecordTest_1" << std::endl;
}
} // namespace
