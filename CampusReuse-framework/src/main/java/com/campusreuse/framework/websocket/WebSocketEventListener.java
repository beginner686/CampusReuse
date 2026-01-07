package com.campusreuse.framework.websocket;

import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import com.campusreuse.common.event.WebSocketPushEvent;

/**
 * WebSocket事件监听器
 */
@Component
public class WebSocketEventListener {
    @Async
    @EventListener
    public void handleWebSocketPushEvent(WebSocketPushEvent event) {
        WebSocketServer.sendInfo(event.getMessage(), event.getUserId());
    }
}
