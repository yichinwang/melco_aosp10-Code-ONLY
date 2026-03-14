#include "mainwindow.h"
#include "ui_mainwindow.h"

#include "OpenEncryptedDialog.h"
#include "LogDecrypter.h"
#include "LogExtractor.h"
#include "LogFormatParser.h"
#include "LogParamParser.h"
#include "LogParser.h"

#include <QApplication>
#include <QClipboard>
#include <QFileDialog>
#include <QKeyEvent>
#include <QSettings>
#include <QShortcut>
#include <QStandardPaths>

#include <iostream>

enum Column
{
    COLUMN_TICKS,
    COLUMN_TIME,
    COLUMN_LEVEL,
    COLUMN_MODULE,
    COLUMN_MESSAGE,
    COLUMN_PARAMS
};

std::string toString(LogLevel level)
{
    switch (level) {
        case LogLevel::FATAL: return "F";
        case LogLevel::ERROR: return "E";
        case LogLevel::WARN: return "W";
        case LogLevel::INFO: return "I";
        case LogLevel::DEBUG: return "D";
        case LogLevel::VERBOSE: return "V";
    };
    return {};
}

MainWindow::MainWindow(QWidget *parent)
    : QMainWindow(parent)
    , ui(std::make_unique<Ui::MainWindow>())
{
    ui->setupUi(this);
    QString configDir = QStandardPaths::writableLocation(QStandardPaths::ConfigLocation);
    mSettingsFile = configDir + "/.qtlogdogviewer.ini";
    loadSettings();

    new QShortcut(QKeySequence::Find, ui->searchTextEdit, SLOT(setFocus()));
    new QShortcut(QKeySequence::FindNext, ui->findNextButton, SLOT(click()));
    new QShortcut(QKeySequence::FindPrevious, ui->findPrevButton, SLOT(click()));
    ui->searchTextEdit->installEventFilter(this);
    ui->logList->installEventFilter(this);
}

MainWindow::~MainWindow()
{
    saveSettings();
}

void MainWindow::loadSettings()
{
    QSettings settings(mSettingsFile, QSettings::NativeFormat);
    setFormatDir(settings.value("LogdogFormatPath", "").toString());
    setLogDir(settings.value("LogdogLogPath", "").toString());
    mSelectedLogFiles = settings.value("SelectedLogFiles").toStringList();
    updateFileList();
}

void MainWindow::saveSettings()
{
    QSettings settings(mSettingsFile, QSettings::NativeFormat);
    settings.setValue("LogdogFormatPath", mFormatDirPath);
    settings.setValue("LogdogLogPath", mLogDirPath);
    settings.setValue("SelectedLogFiles", mSelectedLogFiles);
}

QString MainWindow::openDirectory(const QString &caption, const QString &path)
{
    QString workingDir = QDir::homePath() + "/Downloads/";
    QString selectedDir;
    if (!path.isEmpty()) {
        int pos = path.lastIndexOf('/');
        if (pos >= 0) {
            ++pos;
            workingDir = path.left(pos);
            selectedDir = path.right(path.size() - pos);
        }
    }

    QFileDialog dialog(this, caption, workingDir);
    dialog.setFileMode(QFileDialog::Directory);
    dialog.setOption(QFileDialog::ShowDirsOnly);
    if (!selectedDir.isEmpty()) {
        dialog.selectFile(selectedDir);
    }
    if (dialog.exec() == QDialog::Accepted) {
        return dialog.selectedFiles()[0];
    }

    return { };
}

void MainWindow::setLogDir(QString path)
{
    mLogDirPath = path;
    ui->logDirEdit->setText(mLogDirPath);
    if (QFileInfo(mLogDirPath).isDir()) {
        loadLogTimes();
    }
}

void MainWindow::setFormatDir(QString path)
{
    mFormatDirPath = path;
    ui->formatDirEdit->setText(mFormatDirPath);
}

void MainWindow::updateFileList()
{
    ui->fileList->clear();
    QStringList prevSelection = std::move(mSelectedLogFiles);

    QDir directory(mLogDirPath);
    QStringList logFiles = directory.entryList({"*.LOG"}, QDir::Files);
    for (const auto &logFileName : logFiles) {
        QListWidgetItem *item = new QListWidgetItem(logFileName, ui->fileList);
        item->setFlags(item->flags() | Qt::ItemIsUserCheckable);
        item->setCheckState(prevSelection.contains(logFileName) ? Qt::Checked : Qt::Unchecked);
    }
    updateLogList();
}

void MainWindow::updateLogList()
{
    ui->logList->setRowCount(0);
    for (const auto &logFileName : mSelectedLogFiles) {
        loadLogs(logFileName);
    }
}

void MainWindow::loadLogTimes()
{
    mLogTimeLoader.clearLogTimes();
    QFile logFile(mLogDirPath + "/LOGTIME.DAT");
    if (!logFile.open(QFile::ReadOnly)) {
        QMessageBox::warning(this, "Failed to open log time file", "Failed to open LOGTIME.DAT. Log time information will be unavailable.");
        return;
    }

    mLogTimeLoader.loadLogTimes(logFile.readAll());
}

bool MainWindow::openLogFile(const QString &fileName, std::vector<LogData> &logs)
{
    QString filePath = mLogDirPath + "/" + fileName;

    QFile logFile(filePath);
    if (!logFile.open(QFile::ReadOnly)) {
        QMessageBox::critical(this, "Failed to open file", "Failed to open " + fileName);
        return false;
    }

    std::string errorMsg;
    QByteArray logData = logFile.readAll();
    LogParser parser(logData.data(), logData.size());
    if (!parser.parse(logs, errorMsg)) {
        QMessageBox::critical(this, "Failed to parse log file", "Failed to parse " + fileName + ". " + errorMsg.c_str());
        return false;
    }

    return true;
}

bool MainWindow::openLogFormatFile(const QString &fileName, LogFormats &formats)
{
    QString filePath = mFormatDirPath + "/" + fileName;

    QFile logFormatFile(filePath);
    if (!logFormatFile.open(QFile::ReadOnly)) {
        return false;
    }

    QByteArray formatData = logFormatFile.readAll();
    LogFormatParser parser(formatData.data());
    parser.parse(formats);

    return true;
}

bool MainWindow::loadLogs(const QString &logFileName)
{
    if (mFormatDirPath.isEmpty()) {
        return false;
    }

    std::vector<LogData> logs;
    if (!openLogFile(logFileName, logs)) {
        return false;
    }

    LogFormats formats;
    QString moduleName = logFileName.left(logFileName.size() - 4);
    if (!(openLogFormatFile(moduleName + ".csv", formats) ||
          openLogFormatFile(moduleName + ".CSV", formats))) {
        QMessageBox::critical(this, "Failed to open CSV file", "Failed to CSV file for " + moduleName);
        return false;
    }

    presentLog(moduleName, logs, formats);
    return true;
}

void MainWindow::presentLog(const QString &moduleName, const std::vector<LogData> &logs, const LogFormats &formats)
{
    int i = 0;
    for (const auto &record : logs) {
        for (; i < ui->logList->rowCount(); ++i) {
            if  (ui->logList->item(i, 0)->text().toInt() > record.ticks) {
                break;
            }
        }

        ui->logList->insertRow(i);
        ui->logList->setItem(i, COLUMN_TICKS, new QTableWidgetItem(QString::number(record.ticks)));
        ui->logList->setItem(i, COLUMN_TIME, new QTableWidgetItem(mLogTimeLoader.getLogTime(record.ticks).toString("yyyy/MM/dd hh:mm:ss.zzz")));
        ui->logList->setItem(i, COLUMN_LEVEL, new QTableWidgetItem(toString(record.level).c_str()));
        ui->logList->setItem(i, COLUMN_MODULE, new QTableWidgetItem(moduleName));

        auto it = formats.msgFormats.find(record.id);
        if (it != formats.msgFormats.end()) {
            LogParamParser paramParser(formats, record);
            std::string params;
            for (auto&& param : paramParser.parse()) {
                params += param.name;
                params += " = ";
                params += param.value;
                params += ", ";
            }

            ui->logList->setItem(i,
                                 COLUMN_MESSAGE,
                                 new QTableWidgetItem(QString(it->second.message.c_str())));
            ui->logList->setItem(i, COLUMN_PARAMS, new QTableWidgetItem(QString(params.c_str())));
        }
        ++i;
    }
}

void MainWindow::updateColumnSizes()
{
    int tableWidth = ui->logList->size().width();
    ui->logList->setColumnWidth(COLUMN_TICKS, tableWidth * 0.05);
    ui->logList->setColumnWidth(COLUMN_TIME, tableWidth * 0.16);
    ui->logList->setColumnWidth(COLUMN_LEVEL, tableWidth * 0.04);
    ui->logList->setColumnWidth(COLUMN_MODULE, tableWidth * 0.15);
    ui->logList->setColumnWidth(COLUMN_MESSAGE, tableWidth * 0.40);
    ui->logList->setColumnWidth(COLUMN_PARAMS, tableWidth * 0.20);
}

void MainWindow::resizeEvent(QResizeEvent* event)
{
    updateColumnSizes();
    QMainWindow::resizeEvent(event);
}

void MainWindow::showEvent(QShowEvent *event)
{
    updateColumnSizes();
    QMainWindow::showEvent(event);
}

bool MainWindow::eventFilter(QObject *watched, QEvent *event)
{
    if (watched == ui->searchTextEdit) {
        if (event->type() == QEvent::KeyRelease) {
            auto keyEvent = static_cast<QKeyEvent *>(event);
            if (keyEvent->key() == Qt::Key_Return) {
                if (keyEvent->modifiers() & Qt::SHIFT) {
                    ui->findPrevButton->click();
                } else {
                    ui->findNextButton->click();
                }
            }
        }
    } else if (watched == ui->logList) {
        if (event->type() == QEvent::KeyRelease) {
            auto keyEvent = static_cast<QKeyEvent *>(event);
            if (keyEvent->matches(QKeySequence::Copy)) {
                std::string logs;
                auto items = ui->logList->selectedItems();
                for (const auto& item : items) {
                    logs.append(item->text().toStdString());
                    logs.append(item->column() == COLUMN_PARAMS ? "\n" : "\t");
                }
                QGuiApplication::clipboard()->setText(logs.c_str());
            }
        }
    }

    return false;
}

void MainWindow::on_actionOpenEncrypted_triggered()
{
    QString workingDir = QDir::homePath() + "/Downloads/";
    if (!mLogDirPath.isEmpty()) {
        int pos = mLogDirPath.lastIndexOf('/');
        if (pos >= 0) {
            workingDir = mLogDirPath.left(pos + 1);
        }
    }

    OpenEncryptedDialog dialog(this, workingDir);
    if (dialog.exec() == QDialog::Accepted) {
        QFileInfo keyFileInfo = dialog.keyFileInfo();
        QFile keyFile(keyFileInfo.filePath());
        if (!keyFile.open(QFile::ReadOnly)) {
            QMessageBox::critical(this, "Failed to open file", "Failed to open " + keyFileInfo.fileName());
            return;
        }

        QFileInfo logFileInfo = dialog.logFileInfo();
        QFile logFile(logFileInfo.filePath());
        if (!logFile.open(QFile::ReadOnly)) {
            QMessageBox::critical(this, "Failed to open file", "Failed to open " + logFileInfo.fileName());
            return;
        }

        QString applicationDir = QCoreApplication::applicationDirPath();
        QFile installedKeyFile(applicationDir + QDir::separator() + "privatekey2048_GL.pem");
        QFile factoryKeyFile(applicationDir + QDir::separator() + "logenc_factorykey.pem");
        if (!installedKeyFile.open(QFile::ReadOnly) || !factoryKeyFile.open(QFile::ReadOnly)) {
            QMessageBox::critical(this, "Failed to open key file", "Failed to open privatekey2048_GL.pem or logenc_factorykey.pem");
            return;
        }

        LogDecrypter decrypter;
        QString errorMsg;

        QByteArray keyDec;
        QByteArray keyEnc = keyFile.readAll();
        if (!(decrypter.decryptKey(installedKeyFile.readAll(), keyEnc, keyDec, errorMsg) ||
              decrypter.decryptKey(factoryKeyFile.readAll(), keyEnc, keyDec, errorMsg))) {
            QMessageBox::critical(this, "Failed to decrypt file", "Failed to decrypt key file " + keyFileInfo.fileName() + "\n\n" + errorMsg);
            return;
        }

        QByteArray logsDec;
        if (!decrypter.decryptLogs(keyDec, logFile.readAll(), logsDec, errorMsg)) {
            QMessageBox::critical(this, "Failed to decrypt file", "Failed to decrypt logs " + logFileInfo.fileName() + "\n\n" + errorMsg);
            return;
        }

        LogExtractor extractor;
        if (!extractor.extract(logsDec, logFileInfo.path(), errorMsg)) {
            QMessageBox::critical(this, "Failed to extract logs", errorMsg);
            return;
        }

        setLogDir(logFileInfo.path() + "/" + logFileInfo.baseName());
        updateFileList();
    }
}

void MainWindow::on_actionOpenArchive_triggered()
{
    QMessageBox::critical(this, "Not implemented", "This function is not implemented yet.");
}

void MainWindow::on_logDirButton_clicked()
{
    QString newPath = openDirectory("Select directory with *.LOG files", mLogDirPath);
    if (!newPath.isEmpty()) {
        setLogDir(newPath);
        updateFileList();
    }
}

void MainWindow::on_formatDirButton_clicked()
{
    QString newPath = openDirectory("Select directory with *.CSV files", mFormatDirPath);
    if (!newPath.isEmpty()) {
        setFormatDir(newPath);
        updateLogList();
    }
}

void MainWindow::on_fileList_itemChanged(QListWidgetItem *item)
{
    bool isChecked = item->checkState() == Qt::Checked;
    if (isChecked != mSelectedLogFiles.contains(item->text())) {
        if (isChecked) {
            mSelectedLogFiles.append(item->text());
        } else {
            mSelectedLogFiles.removeOne(item->text());
        }
        updateLogList();
    }
}

void MainWindow::on_deselectAllButton_clicked()
{
    for (int i = 0; i < ui->fileList->count(); ++i) {
        ui->fileList->item(i)->setCheckState(Qt::Unchecked);
    }
}

void MainWindow::on_splitter_splitterMoved(int pos, int index)
{
    updateColumnSizes();
}

void MainWindow::on_findNextButton_clicked()
{
    QString text = ui->searchTextEdit->text();
    if (!text.isEmpty()) {
        auto selectedItems = ui->logList->selectedItems();
        int currentRow = !selectedItems.isEmpty() ? selectedItems[0]->row() : ui->logList->rowAt(0) - 1;

        auto foundItems = ui->logList->findItems(text, Qt::MatchContains);
        auto it = std::lower_bound(foundItems.begin(), foundItems.end(), currentRow,
            [](QTableWidgetItem *item, int row) {
                return item->row() <= row;
            });
        if (it != foundItems.end()) {
            ui->logList->scrollToItem(*it);
            ui->logList->selectRow((*it)->row());
        }
    }
}

void MainWindow::on_findPrevButton_clicked()
{
    QString text = ui->searchTextEdit->text();
    if (!text.isEmpty()) {
        auto selectedItems = ui->logList->selectedItems();
        int currentRow = !selectedItems.isEmpty() ? selectedItems[0]->row() : ui->logList->rowAt(0);

        auto foundItems = ui->logList->findItems(text, Qt::MatchContains);
        auto it = std::lower_bound(foundItems.begin(), foundItems.end(), currentRow,
            [](QTableWidgetItem *item, int row) {
                return item->row() < row;
            });
        if (it != foundItems.begin()) {
            --it;
            ui->logList->scrollToItem(*it);
            ui->logList->selectRow((*it)->row());
        }
    }
}
