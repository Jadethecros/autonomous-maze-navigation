#ifndef WLAN_CMD_H
#define WLAN_CMD_H


typedef enum{
  CMD_NONE,
  CMD_LASER,
  CMD_MAZE,
  CMD_GOBACK,
  CMD_DRIVE_TO,
  CMD_WLAN_CONFIRM,
  CMD_STOP,
  CMD_UNKNOWN
} Command;

fdserial* wlan_init(void);
int wlan_readLine(fdserial *dev, char *buf, int maxLen);
Command wlan_parseCommand(const char *s);
#endif