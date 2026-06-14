/**
 * uart.h - UART驱动头文件
 * UART1: 115200bps, 8N1, 接收中断
 */

#ifndef __UART_H
#define __UART_H

#include "stm8s.h"
#include <stdio.h>

/* 指令字节定义 */
#define CMD_START               0x01
#define CMD_STOP                0x00

/* 环形接收缓冲区大小 */
#define UART_RX_BUF_SIZE        16

/* 发送缓冲区大小 */
#define UART_TX_BUF_SIZE        64

void UART_Init(void);
void UART_SendString(const char *str);
void UART_SendVoltage(float voltage);

/* 获取最新接收到的指令 (调用后清零) */
uint8_t UART_GetCommand(void);

/* 接收中断服务函数 (在stm8s_it.c中调用) */
void UART1_RX_IRQHandler(void);

#endif /* __UART_H */