package com.campusreuse.system.event;

import org.springframework.context.ApplicationEvent;

public class CreditEvent extends ApplicationEvent {
    private Long userId;
    private String type;
    private Long refId;
    private Integer scoreChange;
    private String reason;

    public CreditEvent(Object source, Long userId, String type, Long refId, Integer scoreChange, String reason) {
        super(source);
        this.userId = userId;
        this.type = type;
        this.refId = refId;
        this.scoreChange = scoreChange;
        this.reason = reason;
    }

    public Long getUserId() {
        return userId;
    }

    public String getType() {
        return type;
    }

    public Long getRefId() {
        return refId;
    }

    public Integer getScoreChange() {
        return scoreChange;
    }

    public String getReason() {
        return reason;
    }
}
