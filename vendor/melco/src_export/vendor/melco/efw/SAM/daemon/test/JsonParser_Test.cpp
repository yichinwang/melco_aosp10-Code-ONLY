/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <json/json.h>
#include "JsonParser.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

class JsonParser_test: public ::testing::Test
{
public:
    std::unique_ptr<JsonParser> parser;
    Json::Value jsonRoot;
    Json::FastWriter jsonWriter;
    const std::string validConfFile =
    "{\"SAM\":"
    "  {\"Version\":\"1.0\","
    "   \"ValidityCounter\":\"65535\","
    "   \"SignatureFileName\":\"739848515_SAM_DebuggingL2.sig\","
    "   \"CertificateFileName\":\"SAMcert.pem\","
    "   \"SAMType\":\"DebuggingL2\","
    "   \"Install\":true,"
    "   \"ECUId\":\"739848515\","
    "   \"TimeStamp\":\"132073013194479015\"}"
    "}";

    JsonParser_test()
    {
        parser = std::make_unique<JsonParser>();

        Json::Reader reader;
        reader.parse(validConfFile, jsonRoot, false);
    }
    ~JsonParser_test() {}
    void SetUp() {}
    void TearDown() {}
};

TEST_F(JsonParser_test, parse_NF)
{
    FileData data(validConfFile.begin(), validConfFile.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::OK);
    EXPECT_EQ(aData.version, "1.0");
    EXPECT_EQ(aData.install, true);
    EXPECT_EQ(aData.deviceUniqueID, "739848515");
    EXPECT_EQ(aData.timeStamp, 132073013194479015);
    EXPECT_EQ(aData.validityCounter, 65535);
    EXPECT_EQ(aData.samType, SAMType::DEBUGGING_L2);
}

TEST_F(JsonParser_test, parse_samType_DebuggingL1_NF)
{
    jsonRoot[GROUP_SAM][SAM_TYPE] = "DebuggingL1";

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::OK);
    EXPECT_EQ(aData.samType, SAMType::DEBUGGING_L1);
}

TEST_F(JsonParser_test, parse_samType_LoggingL1_NF)
{
    jsonRoot[GROUP_SAM][SAM_TYPE] = "LoggingL1";

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::OK);
    EXPECT_EQ(aData.samType, SAMType::LOGGING_L1);
}

TEST_F(JsonParser_test, parse_samType_LoggingL2_NF)
{
    jsonRoot[GROUP_SAM][SAM_TYPE] = "LoggingL2";

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::OK);
    EXPECT_EQ(aData.samType, SAMType::LOGGING_L2);
}

TEST_F(JsonParser_test, parse_samType_Invalid_EF)
{
    jsonRoot[GROUP_SAM][SAM_TYPE] = "error";

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::OK);
    EXPECT_EQ(aData.samType, SAMType::INVALID);
}

TEST_F(JsonParser_test, parse_corruptedJSON_EF)
{
    const std::string confFile =
    "{"
        "Version\" : {" /* no quote */
        "    \"FormatVersion\" : 1.0"
        "}"
    "}";

    FileData data(confFile.begin(), confFile.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_CORRUPTED);
}

TEST_F(JsonParser_test, parse_corruptedJSON_2_EF)
{
    const std::string confFile = "abc{ }";

    FileData data(confFile.begin(), confFile.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_CORRUPTED);
}

TEST_F(JsonParser_test, parse_noSamGroup_EF)
{
    jsonRoot.removeMember(GROUP_SAM);

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_PARSE_ERROR);
}

TEST_F(JsonParser_test, parse_noSignatureField_EF)
{
    jsonRoot[GROUP_SAM].removeMember(SIGNATURE);

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_PARSE_ERROR);
}

TEST_F(JsonParser_test, parse_noCertificateField_EF)
{
    jsonRoot[GROUP_SAM].removeMember(CERTIFICATE);

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_PARSE_ERROR);
}

TEST_F(JsonParser_test, parse_noFormatVersionField_EF)
{
    jsonRoot[GROUP_SAM].removeMember(FORMAT_VERSION);

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_PARSE_ERROR);
}

TEST_F(JsonParser_test, parse_noInstallField_EF)
{
    jsonRoot[GROUP_SAM].removeMember(INSTALL);

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_PARSE_ERROR);
}

TEST_F(JsonParser_test, parse_noDeviceUniqueIDField_EF)
{
    jsonRoot[GROUP_SAM].removeMember(DEVICE_UNIQUE_ID);

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_PARSE_ERROR);
}

TEST_F(JsonParser_test, parse_deviceUniqueIDInvalidFormat_EF)
{
    jsonRoot[GROUP_SAM][DEVICE_UNIQUE_ID] = 1; /* Int instead of String */

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_PARSE_ERROR);
}

TEST_F(JsonParser_test, parse_noTimeStampField_EF)
{
    jsonRoot[GROUP_SAM].removeMember(TIME_STAMP);

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_PARSE_ERROR);
}

TEST_F(JsonParser_test, parse_noSamTypeField_EF)
{
    jsonRoot[GROUP_SAM].removeMember(SAM_TYPE);

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_PARSE_ERROR);
}

TEST_F(JsonParser_test, parse_validityCounter_invalidType_EF)
{
    jsonRoot[GROUP_SAM][VALIDITY_COUNTER] = 65535; /* Int instead of String */

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_PARSE_ERROR);
}

TEST_F(JsonParser_test, parse_validityCounter_tooLarge_EF)
{
    jsonRoot[GROUP_SAM][VALIDITY_COUNTER] = "65536";

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_PARSE_ERROR);
}

TEST_F(JsonParser_test, parse_validityCounter_tooLarge2_EF)
{
    jsonRoot[GROUP_SAM][VALIDITY_COUNTER] = "340282366920938463463374607431768276989";

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_PARSE_ERROR);
}

TEST_F(JsonParser_test, parse_validityCounter_negative_EF)
{
    jsonRoot[GROUP_SAM][VALIDITY_COUNTER] = "-10";

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_PARSE_ERROR);
}

TEST_F(JsonParser_test, parse_wrongFormatvalidityCounter_EF)
{
    jsonRoot[GROUP_SAM][VALIDITY_COUNTER] = "bad-format";

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_PARSE_ERROR);
}

TEST_F(JsonParser_test, parse_timeStamp_invalidType_EF)
{
    jsonRoot[GROUP_SAM][TIME_STAMP] = 132073; /* Int instead of String */

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_PARSE_ERROR);
}

TEST_F(JsonParser_test, parse_timeStamp_tooLarge_EF)
{
    jsonRoot[GROUP_SAM][TIME_STAMP] = "340282366920938463463374607431768276989";

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_PARSE_ERROR);
}

TEST_F(JsonParser_test, parse_timeStamp_negative_EF)
{
    jsonRoot[GROUP_SAM][TIME_STAMP] = "-1";

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_PARSE_ERROR);
}

TEST_F(JsonParser_test, parse_timeStamp_redundantSymbol_EF)
{
    jsonRoot[GROUP_SAM][TIME_STAMP] = "132073013194479015a";

    std::string out = jsonWriter.write(jsonRoot);
    FileData data(out.begin(), out.end());
    AuthData aData;
    EXPECT_EQ(parser->parse(data, aData), ParsingResult::JSON_PARSE_ERROR);
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
