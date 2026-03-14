/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "commands/secretshandler.h"
#include "extnetdlog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extnetservice {

const char* const SecretsHandler::FILENAME_PREFIX = "/data/vendor/ppp/chap-secrets-";

static inline std::string getConnectionName(const std::string& rawArgs)
{
    return rawArgs.substr(0, rawArgs.find_first_of("\n"));
}

static inline std::string prepareSecretsFileContent(const std::string& username,
                                                    const std::string& server,
                                                    const std::string& password,
                                                    const std::string& ip)
{
    return "\"" + username + "\" \"" + server + "\" \"" + password + "\" \"" + ip + "\"";
}

int SecretsHandler::execute() const noexcept { return writeFromRawCommand(getArgs()) ? 0 : -1; }

std::string SecretsHandler::toString() const noexcept
{
    return "Add secrets for " + getConnectionName(getArgs());
}

bool SecretsHandler::write(const std::string& connectionName, const std::string& content) const
{
    std::string filename = getFileName(connectionName);
    MLOGI(SecretsHandler_Write_Filename, filename.c_str());
    return alreadyExists(filename, content) || writeUnique(filename, content);
}

bool SecretsHandler::writeFromRawCommand(const std::string& command) const noexcept
{
    constexpr size_t TOKENS_COUNT = 5;
    bool result = false;
    try {
        std::string trimmed{command.cbegin() + 1, command.cend()};
        auto tokens = tokenize(trimmed, "\n");
        if (tokens.size() == TOKENS_COUNT) {
            const auto& connection = tokens[0];
            const auto& user = tokens[1];
            const auto& server = tokens[2];
            const auto& password = tokens[3];
            const auto& ip = tokens[4];
            result = write(connection, prepareSecretsFileContent(user, server, password, ip));
        }
    }
    catch (const std::exception& /*ex*/) {
        // Should not be here
    }

    return result;
}

bool SecretsHandler::alreadyExists(const std::string& filename, const std::string& content) const
{
    std::ifstream file{filename};
    return isFileExists(file) && equalsContent(file, content);
}

bool SecretsHandler::isFileExists(const std::ifstream& file) const
{
    bool fileExists = file.is_open();
    MLOGI(SecretsHandler_IsFileExist, fileExists ? "already exist" : "absent");
    return fileExists;
}

bool SecretsHandler::equalsContent(const std::ifstream& file, const std::string& content) const
{
    std::stringstream buffer;
    buffer << file.rdbuf();
    bool isEqual = buffer.str() == content + '\n';
    if (!isEqual) {
        MLOGW(SecretsHandler_EqualsContent_ContentNotEqual);
    }
    return isEqual;
}

bool SecretsHandler::writeUnique(std::string& filename, const std::string& content) const
{
    std::ofstream file{filename};
    file << content << std::endl;
    file.close();
    MLOGI(SecretsHandler_WriteUnique_Result,
          (std::string{file.good() ? "succeed" : "failed"} + ": " + content).c_str());
    return file.good();
}

}  // namespace extnetservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
