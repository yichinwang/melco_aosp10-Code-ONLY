#include "LogFormatParser.h"

LogFormatParser::LogFormatParser(const char *str)
    : mStr(str)
{
}

void LogFormatParser::parse(LogFormats &formats)
{
    while (*mStr) {
        LogFormatBase info;
        if (parseFormatInfo(info)) {
            switch (info.type) {
                case LogFormatType::MessageFormat: {
                    LogMessageFormat format;
                    format.id = info.id;
                    format.message = std::move(info.message);

                    parseLogParams(format.params, info.childCount);
                    formats.msgFormats.insert({format.id, std::move(format)});
                    break;
                }
                case LogFormatType::EnumFormat: {
                    LogEnumFormat format;
                    format.id = info.id;
                    format.name = std::move(info.message);

                    parseEnumValues(format.values, info.childCount);
                    formats.enumFormats.insert({format.id, std::move(format)});
                    break;
                }
            }
        }
        findNextLine();
    }
}

bool LogFormatParser::expect(char c, bool skipSpaces)
{
    if (skipSpaces) {
        this->skipSpaces();
    }
    if (*mStr == c) {
        ++mStr;
        return true;
    }
    return false;
}

bool LogFormatParser::find(char c)
{
    while (*mStr) {
        if (*mStr == c) {
            return true;
        }
        ++mStr;
    }
    return false;
}

void LogFormatParser::skipSpaces()
{
    while (isblank(*mStr)) {
        ++mStr;
    }
}

bool LogFormatParser::findNextLine()
{
    while (find('\n')) {
        while (isspace(*mStr)) {
            ++mStr;
        }
        // if non-comment line found return true
        if (!(mStr[0] == '/' && mStr[1] == '/')) {
            return true;
        }
    }
    return false;
}

bool LogFormatParser::parseFormatInfo(LogFormatBase &formatInfo)
{
    return parseNumber(formatInfo.id) && expect(',')
        && parseString(formatInfo.message) && expect(',')
        && parseNumber(formatInfo.childCount) && expect(',')
        && parseNumber((int &) formatInfo.type);
}

bool LogFormatParser::parseLogParam(LogParamFormat &logParam)
{
    return parseNumber(logParam.size) && expect(',')
        && parseString(logParam.name) && expect(',')
        && parseNumber((int &) logParam.type) && expect(',')
        && parseNumber(logParam.count);
}

bool LogFormatParser::parseEnumValue(LogEnumValueFormat &enumValue)
{
    return parseNumber(enumValue.value) && expect(',')
        && parseString(enumValue.name);
}

void LogFormatParser::parseLogParams(std::vector<LogParamFormat> &logParams, int count)
{
    while (count--) {
        if (!findNextLine()) {
            break;
        }

        LogParamFormat param;
        if (parseLogParam(param)) {
            logParams.push_back(std::move(param));
        }
        else {
            break;
        }
    }
}

void LogFormatParser::parseEnumValues(std::map<int, LogEnumValueFormat> &enumValues, int count)
{
    while (count--) {
        if (!findNextLine()) {
            break;
        }

        LogEnumValueFormat value;
        if (parseEnumValue(value)) {
            enumValues.insert({value.value, std::move(value)});
        }
    }
}

bool LogFormatParser::parseString(std::string &str)
{
    skipSpaces();

    const char *begin = mStr;
    if (expect('"')) {
        if (find('"')) {
            str.assign(begin + 1, mStr);
            ++mStr;
        }
    } else {
        while (*mStr && *mStr != ',' && *mStr != '\n') {
            ++mStr;
        }
        str.assign(begin, mStr);
    }

    return true;
}

bool LogFormatParser::parseNumber(int &number)
{
    char *end = nullptr;
    number = strtol(mStr, &end, 0);
    if (mStr != end) {
        mStr = end;
        return true;
    }
    return false;
}
