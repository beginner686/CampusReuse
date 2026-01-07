package com.campusreuse.common.event;

import org.springframework.context.ApplicationEvent;

/**
 * WebSocket推送事件
 */
public class WebSocketPushEvent extends ApplicationEvent {
    private static final long serialVersionUID = 1L;

    private Long userId;
    private String message;

    public WebSocketPushEvent(Object source, Long userId, String message) {
        super(source);
        this.userId = userId;
        this.message = message;
    }

    public Long getUserId() {
        return userId;
    }

    public String getMessage() {
        return message;
    }
}
