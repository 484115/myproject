package com.jyx.healthsys.service.impl;

import com.jyx.healthsys.entity.Monitor;
import com.jyx.healthsys.service.MonitorService;
import org.springframework.stereotype.Service;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.software.os.FileSystem;
import oshi.software.os.OSFileStore;
import oshi.software.os.OperatingSystem;

@Service
public class MonitorServiceImpl implements MonitorService {
    private final SystemInfo systemInfo = new SystemInfo();
    private final HardwareAbstractionLayer hal = systemInfo.getHardware();
    private final OperatingSystem os = systemInfo.getOperatingSystem();
    // 用于计算 CPU 负载的记录点
    private long[] prevTicks = new long[CentralProcessor.TickType.values().length];
    @Override
    public Monitor getSystemMetrics() {
        // 1. 获取 CPU 占用率
        CentralProcessor processor = hal.getProcessor();
        double cpuLoad = processor.getSystemCpuLoadBetweenTicks(prevTicks) * 100;
        prevTicks = processor.getSystemCpuLoadTicks(); // 更新记录点
        int cpuUsage = (int) Math.round(cpuLoad);

        // 2. 获取内存使用率
        GlobalMemory memory = hal.getMemory();
        long totalMem = memory.getTotal();
        long availableMem = memory.getAvailable();
        int memUsage = (int) Math.round((double) (totalMem - availableMem) / totalMem * 100);

        // 3. 获取磁盘(存储)使用率
        FileSystem fileSystem = os.getFileSystem();
        long totalDisk = 0;
        long freeDisk = 0;
        for (OSFileStore fs : fileSystem.getFileStores()) {
            totalDisk += fs.getTotalSpace();
            freeDisk += fs.getFreeSpace();
        }
        int diskUsage = totalDisk > 0 ? (int) Math.round((double) (totalDisk - freeDisk) / totalDisk * 100) : 0;

        return new Monitor(cpuUsage, memUsage, diskUsage);
    }
}
