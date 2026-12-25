#include "simpletools.h"
#include "fdserial.h"
#include "string.h"
#include "robot_control.h"
#include "config.h"
#include "wlan_cmd.h"
#include "stdio.h"
fdserial* wlan_init(void)
{
  fdserial *wlan = fdserial_open(WLAN_RX_PIN, WLAN_TX_PIN, 0, WLAN_BAUD);
  print("BOOT OK\n");
  return wlan;
}

Command wlan_parseCommand(const char *s)
{
  if(strcmp(s, "STARTL") == 0) return CMD_LASER;
  if(strcmp(s, "GOBACK") == 0) return CMD_GOBACK;
  if(strcmp(s, "STARTM") == 0) return CMD_MAZE;
  if(strcmp(s, "CONOK") == 0) return CMD_WLAN_CONFIRM;
  if(strncmp(s, "DRIVETO", 7) == 0) return CMD_DRIVE_TO;
  if(strcmp(s, "BOTSTOP") == 0) return CMD_STOP;
  return CMD_UNKNOWN;
}





int wlan_readLine(fdserial *dev, char *buf, int maxLen) {
  static int idx = 0;

  int c = fdserial_rxCheck(dev);   // -1 wenn nix da
  if (c == -1) return 0;

  if (c == '\r' || c == '\n') {
    if (idx == 0) return 0;        // leere Zeile ignorieren
    buf[idx] = '\0';
    idx = 0;
    return 1;
  }

  if (idx < maxLen - 1) {
    buf[idx++] = (char)c;
  } else {
    // Buffer voll → Zeile verwerfen (oder abschneiden)
    idx = 0;
  }

  return 0;
}

