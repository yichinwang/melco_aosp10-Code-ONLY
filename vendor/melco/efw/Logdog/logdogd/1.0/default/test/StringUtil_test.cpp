/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "common/StringUtil.h"
#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public

using namespace mitsubishielectric::ahu::logdogdaemon;

/* ******************** StringUtil::split function ************************** */
class StringUtil_split : public ::testing::Test
{
protected:
    // void SetUp() override {}
    // void TearDown() override {}

    std::vector<std::string> output;
    std::string result;

    const std::string input = "some text with, delimeters ,, ";
    const std::vector<std::string> expected_output
        = { "some text with", " delimeters ", "", " " };
    const std::vector<std::string> expected_output_empty_flag
        = { "some text with", " delimeters ", " " };

    const unsigned int input_substr_count = 4;
    const unsigned int input_substr_count_empty_flag = 3;

    const std::string delim_str = ",";
    const char delim_char = ',';
};

TEST_F(StringUtil_split, zero_length_separator)
{
    std::cerr << "StringUtilTest_0" << std::endl;
    /* Pass an empty delimeter */
    output = StringUtil::split(input, "");
    /* Returned vector mustn't be empty */
    ASSERT_FALSE(output.empty());

    result = static_cast<std::string>(output.back());
    /* Returned vector must contain one element with the value of input string
     */
    ASSERT_EQ(input, result);
}

TEST_F(StringUtil_split, split_string_by_delimeter)
{
    output = StringUtil::split(input, delim_str);
    /* Returned vector mustn't be empty */
    ASSERT_FALSE(output.empty());

    /* Retuned vector must have the specified size */
    ASSERT_EQ(output.size(), input_substr_count);

    /*Elements of the vector must have values corresponding to the passed
     * string*/
    ASSERT_EQ(output, expected_output);
}

TEST_F(StringUtil_split, split_contain_empty_flag_false)
{
    /* Call the alternative split function (char delim and isContainEmpty flag)
     */
    output = StringUtil::split(input, delim_char, false);
    /* Returned vector mustn't be empty */
    ASSERT_FALSE(output.empty());

    /* Retuned vector must have the specified size (excluding empty
     * substrings)*/
    ASSERT_EQ(output.size(), input_substr_count_empty_flag);

    /* Elements of the vector must have values corresponding to the passed
  string (excluding empty substrings) */
    ASSERT_EQ(output, expected_output_empty_flag);
}

TEST_F(StringUtil_split, split_contain_empty_flag_true)
{
    /* Call the alternative split function (char delim and isContainEmpty flag)
     */
    output = StringUtil::split(input, delim_char);
    /* Returned vector mustn't be empty */
    ASSERT_FALSE(output.empty());

    /* Retuned vector must have the specified size the same as after calling
  function without isContainEmpty flag*/
    ASSERT_EQ(output.size(), input_substr_count);

    /* Elements of the vector must have values the same as after calling
  function without isContainEmpty flag */
    ASSERT_EQ(output, expected_output);
}

/* ***************** StringUtil::deleteSpace function *********************** */
TEST(StringUtil_deleteSpace, delete_spaces)
{
    std::string input = "  abc d   e f   g   ";
    std::string expected_output = "abcdefg";

    StringUtil::deleteSpace(input);
    /* Check for the absence of spaces */
    ASSERT_EQ(input, expected_output);
}

/* ***************** StringUtil::deleteSpace function *********************** */
TEST(StringUtil_deleteSpecifiedString, deleteSpecifiedString)
{
    std::string input
        = "There is some text for the test purposes and this some \
  text sometimes may be repeated by some reasons but sometimes it doesn't \
  matter and some people can ignore that!";
    const std::string expected_output
        = "There is  text for the test purposes and\
  this  text times may be repeated by  reasons but times it doesn't matter \
  and  people can ignore that!";
    const std::string target_substr = "some";

    /* Remove all occurencess of the target substring from the input string. */
    StringUtil::deleteSpecifiedString(input, target_substr);
    /* Check for the absence of spaces */
    ASSERT_EQ(input, expected_output);
}

/* ************ StringUtil::convertValueFromString function ***************** */
class StringUtil_convertValueFromString : public ::testing::Test
{
protected:
    // void SetUp() override {}
    // void TearDown() override {}

    const int return_fail = -1;
    const int return_success = 0;

    int value_int;
    float value_float;
    int base;
    std::string input;
    int return_val;
    int expected_output_int;
    float expected_output_float;
};

TEST_F(StringUtil_convertValueFromString, emptyString)
{
    input = "";
    base = 10;
    /* Converthing to integer */
    return_val = StringUtil::convertValueFromString(input, &value_int, base);
    ASSERT_EQ(return_val, return_fail);

    /* Converting to float */
    return_val = StringUtil::convertValueFromString(input, &value_float);
    ASSERT_EQ(return_val, return_fail);
}

TEST_F(StringUtil_convertValueFromString, nullptr_value)
{
    input = "123";
    base = 10;
    /* Converthing to integer */
    return_val = StringUtil::convertValueFromString(input, nullptr, base);
    ASSERT_EQ(return_val, return_fail);

    /* impossible to check because of "ambiguous call" error */
    // return_val = StringUtil::convertValueFromString("123.5\0", nullptr);
    // ASSERT_EQ(return_val, -1);
}

TEST_F(StringUtil_convertValueFromString, to_int_test_1)
{
    input = "12345";
    base = 10;
    expected_output_int = 12345;

    return_val = StringUtil::convertValueFromString(input, &value_int, base);

    ASSERT_EQ(return_val, return_success);
    ASSERT_EQ(value_int, expected_output_int);
}

TEST_F(StringUtil_convertValueFromString, to_int_test_2)
{
    input = "12345abc";
    base = 10;

    return_val = StringUtil::convertValueFromString(input, &value_int, base);
    ASSERT_EQ(return_val, return_fail);
}

TEST_F(StringUtil_convertValueFromString, to_int_test_3)
{
    input = "abc1234";
    base = 10;

    return_val = StringUtil::convertValueFromString(input, &value_int, base);
    ASSERT_EQ(return_val, return_fail);
}

TEST_F(StringUtil_convertValueFromString, to_float_test_1)
{
    input = "12345.1";
    expected_output_float = 12345.1;

    return_val = StringUtil::convertValueFromString(input, &value_float);

    ASSERT_EQ(return_val, return_success);

    ASSERT_EQ(value_float, expected_output_float);
}

TEST_F(StringUtil_convertValueFromString, to_float_test_2)
{
    input = "12345.12345abc";

    return_val = StringUtil::convertValueFromString(input, &value_float);
    ASSERT_EQ(return_val, return_fail);
}

TEST_F(StringUtil_convertValueFromString, to_float_test_3)
{
    input = "abc12345.12345";

    return_val = StringUtil::convertValueFromString(input, &value_float);
    ASSERT_EQ(return_val, return_fail);
}

/* ****************** StringUtil::startsWith function *********************** */

TEST(StringUtil_startsWith, oversized_prefix)
{
    const std::string str = "SmallString";
    const std::string prefix = "Huuuuuuuge prefix";

    bool ret = StringUtil::startsWith(str, prefix);
    ASSERT_FALSE(ret);
}

TEST(StringUtil_startsWith, prefix_matches)
{
    const std::string str = "JustString";
    const std::string prefix = "Just";

    bool ret = StringUtil::startsWith(str, prefix);
    ASSERT_TRUE(ret);
}

TEST(StringUtil_startsWith, prefix_not_matches)
{
    const std::string str = "SmallString";
    const std::string prefix = "OutOfLeaguePrefix";

    bool ret = StringUtil::startsWith(str, prefix);
    ASSERT_FALSE(ret);
}

/* **************** StringUtil::convertFromBCD function ********************* */
TEST(StringUtil_convertFromBCD, bcd_test_1)
{
    const std::vector<uint8_t> input = { 0b1111, 0b1010, 0b0000, 0b1001 };
    const std::string expected_ret = "FA09";

    std::string ret = StringUtil::convertFromBCD(input);
    ASSERT_EQ(ret, expected_ret);
}

/* ****************** StringUtil::formatKeyValue function **********************
******************** StringUtil::formatNameKeyValue function **************** */

class StringUtil_formatKeyValue_formatNameKeyValue : public ::testing::Test
{
protected:
    // void SetUp() override {}
    // void TearDown() override {}

    const std::string key = "test_key";
    const std::string value = "test_value";
    const std::string name = "test_name";

    const std::string key_value_no_line = "test_key=\"test_value\"";
    const std::string key_value_with_line = "test_key=\"test_value\"\n";

    const std::string name_key_value_no_line
        = "test_name/test_key=\"test_value\"";
    const std::string name_key_value_with_line
        = "test_name/test_key=\"test_value\"\n";

    std::string result;
};

TEST_F(StringUtil_formatKeyValue_formatNameKeyValue, test_1_no_line_code)
{
    result = StringUtil::formatKeyValue(key, value, false);
    ASSERT_EQ(result, key_value_no_line);
}

TEST_F(StringUtil_formatKeyValue_formatNameKeyValue, test_2_add_line_code)
{
    result = StringUtil::formatKeyValue(key, value);
    ASSERT_EQ(result, key_value_with_line);
}

TEST_F(StringUtil_formatKeyValue_formatNameKeyValue,
    with_name_test_1_no_line_code)
{
    result = StringUtil::formatNameKeyValue(name, key, value, false);
    ASSERT_EQ(result, name_key_value_no_line);
}

TEST_F(StringUtil_formatKeyValue_formatNameKeyValue,
    with_name_test_1_add_line_code)
{
    result = StringUtil::formatNameKeyValue(name, key, value);
    ASSERT_EQ(result, name_key_value_with_line);
    std::cerr << "StringUtilTest_1" << std::endl;
}
