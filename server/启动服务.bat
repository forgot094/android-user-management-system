@echo off
chcp 65001 >nul
title 后端服务
cd /d %~dp0
echo ------------------------------------------------
echo  后端服务启动中 ... 地址 http://localhost:3000
echo  关闭此窗口即停止服务
echo ------------------------------------------------
node index.js
pause
