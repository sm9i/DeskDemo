package net.neofaith.app.deskdemo

import org.java_websocket.WebSocket
import org.java_websocket.handshake.ClientHandshake
import org.java_websocket.server.WebSocketServer
import java.lang.Exception
import java.net.InetSocketAddress
import java.util.concurrent.CopyOnWriteArrayList

class WsServer : WebSocketServer(InetSocketAddress("0.0.0.0", 8848)) {

    private val clients = CopyOnWriteArrayList<WebSocket>()

    override fun onOpen(conn: WebSocket?, handshake: ClientHandshake?) {
        println("【WsServer】onOpen")
        clients.add(conn)
    }

    override fun onClose(conn: WebSocket?, code: Int, reason: String?, remote: Boolean) {
        println("【WsServer】onClose")
        clients.remove(conn)
    }

    override fun onMessage(conn: WebSocket?, message: String?) {
        println("【WsServer】onMessage")
    }

    override fun onError(conn: WebSocket?, ex: Exception?) {
        println("【WsServer】onError${ex}")
    }

    override fun onStart() {
        println("【WsServer】onStart")
    }

    fun sendData(bytes: ByteArray) {
        println("【send】${bytes}")
        clients.forEach {
            if (it.isOpen) {
                it.send(bytes)
            }
        }
    }
}