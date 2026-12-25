#include "simpletools.h"
#include "simplei2c.h"
#include "fdserial.h"
#include "ping.h"
#include "abdrive360.h"
#include "config.h"
#include "robot_control.h"
#include "laser_scan.h"
#include "wlan_cmd.h"
#include "vl53l0x.h"
#include "servo.h"
int inMaze;
int *tickUpdateThread;
Measurements m;
i2c *busUp;
i2c *busLeft;
i2c *bus;
fdserial *wlan;




int main(void)
{
  
  inMaze = 0;
  wlan = wlan_init();
  
  busUp = i2c_newbus(I2C_SCL_UP, I2C_SDA_UP, 0);
  pause(50);
  vl53_init(busUp);
  pause(300);
  
  busLeft = i2c_newbus(I2C_SCL_LF, I2C_SDA_LF, 0);
  pause(50);
  vl53_init(busLeft);
  pause(300);


  bus = i2c_newbus(I2C_SCL_PIN, I2C_SDA_PIN, 0);
  pause(50);
  vl53_init(bus);
  pause(300);
  
  
  pause(20);
  
  char cmdBuf[32];
  while(1)
  {
    
    
    if(wlan_readLine(wlan, cmdBuf, sizeof(cmdBuf))) {

    Command cmd = wlan_parseCommand(cmdBuf);
    //Performs different actions depending on the Command received and sends back a confirmation message
    switch(cmd) {
      case CMD_LASER:
      dprint(wlan, "#LaserscanStart\r\n");
        inMaze = 0;
        laser_do_scan(busUp, wlan);  
        servo_set(SERVO_PIN, SERVO_MIDDLE);
        dprint(wlan, "#LaserScanEnd\r\n");       
        break;
      case CMD_STOP:
        dprint(wlan, "#StopCmdRecieved\r\n");
        drive_speed(0,0); 
        dprint(wlan, "#Stopped Robot\r\n");
        break;
      case CMD_DRIVE_TO:
        dprint(wlan, "#DriveToStart\r\n");
        inMaze = 0;
        handledriveto(cmdBuf);
        dprint(wlan, "#DriveToEnd\r");
        break;
      case CMD_MAZE:
        servo_set(SERVO_PIN, SERVO_MIDDLE);
        dprint(wlan, "#start Maze Navigation\r\n");
        inMaze = 1;
        break;
      case CMD_NONE:
        break;
      case CMD_WLAN_CONFIRM:
        dprint(wlan, "#Con Confirmed\r\n");
        break;
      
      default:
        break;
    }
    }
    //gets measured values from the bot and performs one step
    if(inMaze == 1){
      robot_get_measurements(bus,busLeft,&m);
      robot_wall_follow_step(bus);
      
      //checks if a possible exit is found and wait for new instructions
      if(checkIfExit(&m)){
        dprint(wlan, "#POSSIBLE EXIT AT FRONT\r\n");
        //drive_speed(0,0);
        //inMaze = 0;
      }        
        }
    int ticksL;
    int ticksR;
    drive_getTicks(&ticksL,&ticksR);
    dprint(wlan, "P(%d,%d)\r\n", ticksL, ticksR);
    pause(5);
    
  }
  
  //cog_end(tickUpdateThread);
  
}