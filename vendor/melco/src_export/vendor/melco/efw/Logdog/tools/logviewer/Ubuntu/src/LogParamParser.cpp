#include "LogParamParser.h"

#include <sstream>

LogParamParser::LogParamParser(const LogFormats &formats, const LogData &logData)
    : mFormats(formats)
    , mLog(logData)
    , mPos(&*logData.params.begin())
    , mEnd(&*logData.params.end())
{
}

std::vector<LogParam> LogParamParser::parse()
{
    auto it = mFormats.msgFormats.find(mLog.id);
    if (it == mFormats.msgFormats.end()) {
        return {};
    }

    std::vector<LogParam> params;
    for (auto &&paramFormat : it->second.params) {
        LogParam param;
        param.name = paramFormat.name;
        switch (paramFormat.type) {
            case LogParamType::UNSIGNED_DEC:
                param.value = parseUnsigned(paramFormat.size);
                break;
            case LogParamType::UNSIGNED_HEX:
                param.value = parseHex(paramFormat.size);
                break;
            case LogParamType::SIGNED_DEC:
                param.value = parseSigned(paramFormat.size);
                break;
            case LogParamType::ENUM:
                param = parseEnum(paramFormat);
                break;
            case LogParamType::STRING:
                param.value = parseString(paramFormat.size);
                break;
            case LogParamType::FLOAT:
                param.value = parseFloat(paramFormat.size);
                break;
        }
        params.push_back(std::move(param));
    }
    return params;
}

std::string LogParamParser::parseSigned(size_t size)
{
    switch (size) {
        case sizeof(char):
            return parseNumber<char>("%hhd");
        case sizeof(short):
            return parseNumber<short>("%hd");
        case sizeof(int):
            return parseNumber<int>("%d");
        case sizeof(int64_t):
            return parseNumber<int64_t>("%lld");
    }
    return {};
}

std::string LogParamParser::parseUnsigned(size_t size)
{
    switch (size) {
        case sizeof(unsigned char):
            return parseNumber<unsigned char>("%hhu");
        case sizeof(unsigned short):
            return parseNumber<unsigned short>("%hu");
        case sizeof(unsigned int):
            return parseNumber<unsigned int>("%u");
        case sizeof(uint64_t):
            return parseNumber<uint64_t>("%llu");
    }
    return {};
}

std::string LogParamParser::parseHex(size_t size)
{
    switch (size) {
        case sizeof(unsigned char):
            return parseNumber<unsigned char>("%#hhx");
        case sizeof(unsigned short):
            return parseNumber<unsigned short>("%#hx");
        case sizeof(unsigned int):
            return parseNumber<unsigned int>("%#x");
        case sizeof(uint64_t):
            return parseNumber<uint64_t>("%#llx");
    }
    return {};
}

std::string LogParamParser::parseFloat(size_t size)
{
    switch (size) {
        case sizeof(float):
            return parseNumber<float>("%f");
        case sizeof(double):
            return parseNumber<double>("%e");
    }
    return {};
}

template <typename T>
std::string LogParamParser::parseNumber(const char *format)
{
    if (mEnd - mPos < ptrdiff_t(sizeof(T))) {
        return {};
    }

    char buffer[32];
    snprintf(buffer, sizeof(buffer), format, *(T *) mPos);
    mPos += sizeof(T);
    return buffer;
}

std::string LogParamParser::parseString(size_t size)
{
    const char *begin = mPos;
    for (; mPos < mEnd; ++mPos) {
        if (size-- == 0) {
            break;
        }

        // Heuristicts: if non-printable character is found,
        // then it is likely that the next non-string parameter is reached.
        // This happens when written string parameter value is shorter
        // than the size specified in CSV file.
        if (!isprint(*mPos)) {
            break;
        }
    }

    // trim the string in case it was padded with spaces at the end
    const char *end = mPos;
    for (; end > begin; --end) {
        if (end[-1] != ' ') {
            break;
        }
    }

    return {begin, end};
}

LogParam LogParamParser::parseEnum(const LogParamFormat &format)
{
    int id = std::stoul(format.name);
    auto formatsIt = mFormats.enumFormats.find(id);
    if (formatsIt == mFormats.enumFormats.end()) {
        return {};
    }

    const LogEnumFormat &enumFormat = formatsIt->second;

    LogParam param;
    param.name = enumFormat.name;

    int value = std::stoi(parseUnsigned(format.size));
    auto valuesIt = enumFormat.values.find(value);
    if (valuesIt != enumFormat.values.end()) {
        param.value = valuesIt->second.name;
    }

    return param;
}
