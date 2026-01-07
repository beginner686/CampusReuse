package com.campusreuse.framework.websocket;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import javax.websocket.OnClose;
import javax.websocket.OnError;
import javax.websocket.OnMessage;
import javax.websocket.OnOpen;
import javax.websocket.Session;
import javax.websocket.server.PathParam;
import javax.websocket.server.ServerEndpoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import com.campusreuse.common.core.domain.model.LoginUser;
import com.campusreuse.common.utils.StringUtils;
import com.campusreuse.common.utils.spring.SpringUtils;
import com.campusreuse.framework.web.service.TokenService;

/**
 * WebSocket服务
 */
@ServerEndpoint("/websocket/message/{token}")
@Component
public class WebSocketServer {
    private static final Logger log = LoggerFactory.getLogger(WebSocketServer.class);

    // 记录当前在线连接数
    // private static AtomicInteger onlineCount = new AtomicInteger(0);

    // 存放每个客户端对应的 WebSocketServer 对象
    private static ConcurrentHashMap<Long, Session> sessionPool = new ConcurrentHashMap<>();

    /**
     * 连接建立成功调用的方法
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("token") String token) {
        try {
            if (StringUtils.isEmpty(token)) {
                log.error("WebSocket连接失败: Token为空");
                session.close();
                return;
            }

            TokenService tokenService = SpringUtils.getBean(TokenService.class);
            LoginUser loginUser = tokenService.getLoginUser(token);

            if (loginUser == null) {
                log.error("WebSocket连接失败: 无效的Token");
                session.close();
                return;
            }

            Long userId = loginUser.getUserId();
            sessionPool.put(userId, session);
            log.info("用户[{}]连接WebSocket成功，当前在线人数: {}", userId, sessionPool.size());
        } catch (Exception e) {
            log.error("WebSocket连接异常", e);
        }
    }

    /**
     * 连接关闭调用的方法
     */
    @OnClose
    public void onClose(Session session) {
        for (Long userId : sessionPool.keySet()) {
            if (sessionPool.get(userId) == session) {
                sessionPool.remove(userId);
                log.info("用户[{}]断开WebSocket连接，当前在线人数: {}", userId, sessionPool.size());
                break;
            }
        }
    }

    /**
     * 收到客户端消息后调用的方法
     *
     * @param message 客户端发送过来的消息
     */
    @OnMessage
    public void onMessage(String message, Session session) {
        log.info("收到客户端消息: {}", message);
        // 可以添加心跳响应
        if ("ping".equals(message)) {
            sendMessage(session, "pong");
        }
    }

    /**
     * 发生错误时调用
     */
    @OnError
    public void onError(Session session, Throwable error) {
        log.error("WebSocket发生错误", error);
    }

    /**
     * 实现服务器主动推送
     */
    public void sendMessage(Session session, String message) {
        try {
            session.getBasicRemote().sendText(message);
        } catch (IOException e) {
            log.error("WebSocket发送消息失败", e);
        }
    }

    /**
     * 发送自定义消息
     */
    public static void sendInfo(String message, Long userId) {
        Session session = sessionPool.get(userId);
        if (session != null && session.isOpen()) {
            try {
                session.getBasicRemote().sendText(message);
                log.info("向用户[{}]发送WebSocket消息: {}", userId, message);
            } catch (IOException e) {
                log.error("向用户[{}]发送WebSocket消息失败", userId, e);
            }
        }
    }
}
