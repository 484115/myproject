package com.jyx.healthsys.task;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.jyx.healthsys.entity.Monitor;
import com.jyx.healthsys.service.MonitorService;
import com.jyx.healthsys.ws.MonitorWebSocket;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MonitorTask {
    private final MonitorService monitorService;
    // 每两秒执行一次
    @Scheduled(fixedRate = 2000)
    public void getMonitor(){
        Monitor monitor = monitorService.getSystemMetrics();

        String string = JSONUtil.parseObj(monitor).toString();
        MonitorWebSocket.broadcast(string);
    }
}
