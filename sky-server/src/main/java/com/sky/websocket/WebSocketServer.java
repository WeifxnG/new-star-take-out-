package com.sky.websocket;

import org.springframework.stereotype.Component;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.PathParam;
import jakarta.websocket.server.ServerEndpoint;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * WebSocket鏈嶅姟
 */
@Component
@ServerEndpoint("/ws/{sid}")
public class WebSocketServer {

    //瀛樻斁浼氳瘽瀵硅薄
    private static Map<String, Session> sessionMap = new HashMap();

    /**
     * 杩炴帴寤虹珛鎴愬姛璋冪敤鐨勬柟娉?
     */
    @OnOpen
    public void onOpen(Session session, @PathParam("sid") String sid) {
        System.out.println("瀹㈡埛绔細" + sid + "寤虹珛杩炴帴");
        sessionMap.put(sid, session);
    }

    /**
     * 鏀跺埌瀹㈡埛绔秷鎭悗璋冪敤鐨勬柟娉?
     *
     * @param message 瀹㈡埛绔彂閫佽繃鏉ョ殑娑堟伅
     */
    @OnMessage
    public void onMessage(String message, @PathParam("sid") String sid) {
        System.out.println("鏀跺埌鏉ヨ嚜瀹㈡埛绔細" + sid + "鐨勪俊鎭?" + message);
    }

    /**
     * 杩炴帴鍏抽棴璋冪敤鐨勬柟娉?
     *
     * @param sid
     */
    @OnClose
    public void onClose(@PathParam("sid") String sid) {
        System.out.println("杩炴帴鏂紑:" + sid);
        sessionMap.remove(sid);
    }

    /**
     * 缇ゅ彂
     *
     * @param message
     */
    public void sendToAllClient(String message) {
        Collection<Session> sessions = sessionMap.values();
        for (Session session : sessions) {
            try {
                //鏈嶅姟鍣ㄥ悜瀹㈡埛绔彂閫佹秷鎭?
                session.getBasicRemote().sendText(message);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

}

