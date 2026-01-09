package com.campusreuse.system.listener;

import com.campusreuse.system.event.CreditEvent;
import com.campusreuse.system.service.ISysCreditService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class CreditEventListener implements ApplicationListener<CreditEvent> {

    @Autowired
    private ISysCreditService creditService;

    @Override
    @Async // 异步处理，避免阻塞主流程
    public void onApplicationEvent(@org.springframework.lang.NonNull CreditEvent event) {
        creditService.changeCredit(
                event.getUserId(),
                event.getType(),
                event.getRefId(),
                event.getScoreChange(),
                event.getReason());
    }
}
