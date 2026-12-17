package com.example.game.network

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import android.net.wifi.WifiManager
import com.example.game.combat.CombatSimulation
import com.example.game.model.ArenaId
import com.example.game.model.LanFormat
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.*

data class LanPlayerSlot(
    val playerId: String,
    val name: String,
    val team: Int, // 1 or 2
    val characterId: String,
    val isHost: Boolean,
    val isReady: Boolean = true,
    val latencyMs: Int = 0
)

data class DiscoveredRoom(
    val roomName: String,
    val hostIp: String,
    val port: Int,
    val format: LanFormat,
    val playerCount: Int
)

data class LanLobbyState(
    val inRoom: Boolean = false,
    val isHost: Boolean = false,
    val hostIp: String = "",
    val port: Int = 45777,
    val format: LanFormat = LanFormat.ONE_V_ONE,
    val arenaId: ArenaId = ArenaId.KONOHA_VILLAGE,
    val players: List<LanPlayerSlot> = emptyList(),
    val discoveredRooms: List<DiscoveredRoom> = emptyList(),
    val statusMessage: String = "",
    val matchStarted: Boolean = false,
    val latencyMs: Int = 0,
    val connectionLost: Boolean = false
)

class LanMultiplayerManager(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val _state = MutableStateFlow(LanLobbyState())
    val state: StateFlow<LanLobbyState> = _state.asStateFlow()

    private val tcpPort = 45777
    private val udpPort = 45778
    private val serviceType = "_ultraninja._tcp."

    private var serverSocket: ServerSocket? = null
    private var clientSocket: Socket? = null
    private var clientOut: PrintWriter? = null
    private val hostClients = mutableMapOf<String, Pair<Socket, PrintWriter>>()
    private var udpSocket: DatagramSocket? = null
    private var nsdManager: NsdManager? = null
    private var regListener: NsdManager.RegistrationListener? = null
    private var discListener: NsdManager.DiscoveryListener? = null
    private var multicastLock: WifiManager.MulticastLock? = null

    private var localPlayerId: String = "p_${System.currentTimeMillis() % 100000}"
    private var hostJob: Job? = null
    private var broadcastJob: Job? = null
    private var scanJob: Job? = null
    private var syncJob: Job? = null
    private var activeSim: CombatSimulation? = null
    private var onStartRemoteMatch: ((LanLobbyState) -> Unit)? = null

    fun setOnStartMatchCallback(cb: (LanLobbyState) -> Unit) {
        onStartRemoteMatch = cb
    }

    fun attachCombatSimulation(sim: CombatSimulation?) {
        activeSim = sim
        syncJob?.cancel()
        if (sim != null && _state.value.inRoom) {
            syncJob = scope.launch { runCombatSyncLoop(sim) }
        }
    }

    fun createHostRoom(playerName: String, initialCharId: String, format: LanFormat) {
        leaveRoom()
        val localIp = getLocalWifiIp()
        localPlayerId = "host"
        val hostPlayer = LanPlayerSlot(localPlayerId, playerName, 1, initialCharId, isHost = true)
        _state.value = LanLobbyState(
            inRoom = true,
            isHost = true,
            hostIp = localIp,
            port = tcpPort,
            format = format,
            arenaId = ArenaId.KONOHA_VILLAGE,
            players = listOf(hostPlayer),
            statusMessage = "Host: $localIp:$tcpPort"
        )

        hostJob = scope.launch {
            try {
                val ss = ServerSocket(tcpPort)
                serverSocket = ss
                registerNsdService(playerName)
                startUdpBeacon(playerName)
                while (isActive && !ss.isClosed) {
                    val sock = ss.accept()
                    launch { handleHostClient(sock) }
                }
            } catch (e: Throwable) {
                if (isActive) {
                    _state.value = _state.value.copy(statusMessage = "Host error: ${e.message}")
                }
            }
        }
    }

    fun scanForRooms() {
        scanJob?.cancel()
        acquireMulticastLock()
        _state.value = _state.value.copy(discoveredRooms = emptyList(), statusMessage = "Scanning LAN...")
        startNsdDiscovery()

        scanJob = scope.launch {
            try {
                val ds = DatagramSocket(udpPort)
                ds.broadcast = true
                ds.soTimeout = 1500
                udpSocket = ds
                val buf = ByteArray(1024)
                val endAt = System.currentTimeMillis() + 8000L
                while (isActive && System.currentTimeMillis() < endAt && !_state.value.inRoom) {
                    try {
                        val pkt = DatagramPacket(buf, buf.size)
                        ds.receive(pkt)
                        val msg = String(pkt.data, 0, pkt.length)
                        val obj = JSONObject(msg)
                        if (obj.optString("magic") == "ULTRA_NINJA_LAN") {
                            val ip = pkt.address.hostAddress ?: continue
                            val room = DiscoveredRoom(
                                roomName = obj.optString("name", "Shinobi Room"),
                                hostIp = ip,
                                port = obj.optInt("port", tcpPort),
                                format = runCatching { LanFormat.valueOf(obj.optString("format", "ONE_V_ONE")) }.getOrDefault(LanFormat.ONE_V_ONE),
                                playerCount = obj.optInt("count", 1)
                            )
                            val cur = _state.value.discoveredRooms.filterNot { it.hostIp == room.hostIp } + room
                            _state.value = _state.value.copy(discoveredRooms = cur)
                        }
                    } catch (_: SocketTimeoutException) {
                    }
                }
            } catch (_: Throwable) {
            } finally {
                runCatching { udpSocket?.close() }
                udpSocket = null
            }
        }
    }

    fun joinRoomByIp(hostIp: String, playerName: String, initialCharId: String, port: Int = tcpPort) {
        leaveRoom()
        localPlayerId = "peer_${(1000..9999).random()}"
        _state.value = _state.value.copy(statusMessage = "Connecting to $hostIp...")
        scope.launch {
            try {
                val sock = Socket()
                sock.connect(InetSocketAddress(hostIp.trim(), port), 4000)
                clientSocket = sock
                val out = PrintWriter(sock.getOutputStream(), true)
                clientOut = out
                val reader = BufferedReader(InputStreamReader(sock.getInputStream()))

                // Send JOIN request
                out.println(JSONObject().apply {
                    put("type", "JOIN")
                    put("id", localPlayerId)
                    put("name", playerName)
                    put("charId", initialCharId)
                }.toString())

                _state.value = _state.value.copy(
                    inRoom = true,
                    isHost = false,
                    hostIp = hostIp,
                    port = port,
                    statusMessage = "Connected to $hostIp",
                    connectionLost = false
                )

                while (isActive && !sock.isClosed) {
                    val line = reader.readLine() ?: break
                    handleClientPacket(JSONObject(line))
                }
            } catch (e: Throwable) {
                _state.value = _state.value.copy(
                    inRoom = false,
                    connectionLost = true,
                    statusMessage = "Connection failed: ${e.message}"
                )
            }
        }
    }

    fun selectCharacterInLobby(charId: String) {
        val st = _state.value
        if (!st.inRoom) return
        // Enforce unique character per match!
        if (st.players.any { it.characterId == charId && it.playerId != localPlayerId }) return

        if (st.isHost) {
            val updated = st.players.map {
                if (it.playerId == localPlayerId) it.copy(characterId = charId) else it
            }
            _state.value = st.copy(players = updated)
            broadcastLobbyState()
        } else {
            sendToHost(JSONObject().apply {
                put("type", "PICK_CHAR")
                put("id", localPlayerId)
                put("charId", charId)
            })
        }
    }

    fun setFormat(format: LanFormat) {
        if (!_state.value.isHost) return
        _state.value = _state.value.copy(format = format)
        broadcastLobbyState()
    }

    fun setArena(arenaId: ArenaId) {
        if (!_state.value.isHost) return
        _state.value = _state.value.copy(arenaId = arenaId)
        broadcastLobbyState()
    }

    fun switchPlayerTeam(playerId: String) {
        if (!_state.value.isHost) return
        val updated = _state.value.players.map {
            if (it.playerId == playerId) it.copy(team = if (it.team == 1) 2 else 1) else it
        }
        _state.value = _state.value.copy(players = updated)
        broadcastLobbyState()
    }

    fun kickPlayer(playerId: String) {
        if (!_state.value.isHost || playerId == localPlayerId) return
        hostClients[playerId]?.let { (sock, out) ->
            runCatching {
                out.println(JSONObject().put("type", "KICK").toString())
                sock.close()
            }
        }
        hostClients.remove(playerId)
        _state.value = _state.value.copy(players = _state.value.players.filterNot { it.playerId == playerId })
        broadcastLobbyState()
    }

    fun startHostMatch() {
        val st = _state.value
        if (!st.isHost || !st.inRoom) return
        _state.value = st.copy(matchStarted = true)
        broadcastLobbyState()
        broadcastPacket(JSONObject().put("type", "START_MATCH"))
        onStartRemoteMatch?.invoke(_state.value)
    }

    fun leaveRoom() {
        syncJob?.cancel()
        hostJob?.cancel()
        broadcastJob?.cancel()
        scanJob?.cancel()
        unregisterNsd()
        runCatching { serverSocket?.close() }
        runCatching { clientSocket?.close() }
        runCatching { udpSocket?.close() }
        hostClients.values.forEach { (s, _) -> runCatching { s.close() } }
        hostClients.clear()
        serverSocket = null
        clientSocket = null
        clientOut = null
        udpSocket = null
        runCatching { multicastLock?.release() }
        _state.value = LanLobbyState()
    }

    private suspend fun handleHostClient(sock: Socket) {
        val reader = BufferedReader(InputStreamReader(sock.getInputStream()))
        val out = PrintWriter(sock.getOutputStream(), true)
        var peerId: String? = null
        try {
            while (currentCoroutineContext().isActive && !sock.isClosed) {
                val line = reader.readLine() ?: break
                val obj = JSONObject(line)
                when (obj.optString("type")) {
                    "JOIN" -> {
                        val id = obj.optString("id")
                        peerId = id
                        hostClients[id] = sock to out
                        val st = _state.value
                        val requestedChar = obj.optString("charId", "sasuke")
                        val usedChars = st.players.map { it.characterId }.toSet()
                        val assignedChar = if (requestedChar !in usedChars) requestedChar
                        else listOf("sasuke", "sakura", "hinata", "kakashi", "itachi", "gaara", "kiba")
                            .firstOrNull { it !in usedChars } ?: "sasuke"
                        val team1Count = st.players.count { it.team == 1 }
                        val team2Count = st.players.count { it.team == 2 }
                        val slot = LanPlayerSlot(
                            playerId = id,
                            name = obj.optString("name", "Shinobi"),
                            team = if (team2Count <= team1Count) 2 else 1,
                            characterId = assignedChar,
                            isHost = false
                        )
                        _state.value = st.copy(players = st.players + slot)
                        broadcastLobbyState()
                    }
                    "PICK_CHAR" -> {
                        val id = obj.optString("id")
                        val ch = obj.optString("charId")
                        val st = _state.value
                        if (st.players.none { it.characterId == ch && it.playerId != id }) {
                            _state.value = st.copy(players = st.players.map {
                                if (it.playerId == id) it.copy(characterId = ch) else it
                            })
                            broadcastLobbyState()
                        }
                    }
                    "INPUT_SYNC" -> {
                        activeSim?.let { sim ->
                            sim.opponent.x = obj.optDouble("x", sim.opponent.x.toDouble()).toFloat()
                            sim.opponent.y = obj.optDouble("y", sim.opponent.y.toDouble()).toFloat()
                            sim.opponent.z = obj.optDouble("z", sim.opponent.z.toDouble()).toFloat()
                            sim.opponent.yawDeg = obj.optDouble("yaw", sim.opponent.yawDeg.toDouble()).toFloat()
                        }
                    }
                    "PING" -> {
                        out.println(JSONObject().apply {
                            put("type", "PONG")
                            put("ts", obj.optLong("ts"))
                        }.toString())
                    }
                }
            }
        } catch (_: Throwable) {
        } finally {
            peerId?.let { id ->
                hostClients.remove(id)
                _state.value = _state.value.copy(players = _state.value.players.filterNot { it.playerId == id })
                broadcastLobbyState()
            }
        }
    }

    private fun handleClientPacket(obj: JSONObject) {
        when (obj.optString("type")) {
            "LOBBY_STATE" -> {
                val playersArr = obj.optJSONArray("players") ?: JSONArray()
                val list = mutableListOf<LanPlayerSlot>()
                for (i in 0 until playersArr.length()) {
                    val p = playersArr.getJSONObject(i)
                    list += LanPlayerSlot(
                        playerId = p.optString("id"),
                        name = p.optString("name"),
                        team = p.optInt("team", 1),
                        characterId = p.optString("charId"),
                        isHost = p.optBoolean("isHost", false)
                    )
                }
                _state.value = _state.value.copy(
                    format = runCatching { LanFormat.valueOf(obj.optString("format")) }.getOrDefault(LanFormat.ONE_V_ONE),
                    arenaId = runCatching { ArenaId.valueOf(obj.optString("arena")) }.getOrDefault(ArenaId.KONOHA_VILLAGE),
                    players = list
                )
            }
            "START_MATCH" -> {
                _state.value = _state.value.copy(matchStarted = true)
                onStartRemoteMatch?.invoke(_state.value)
            }
            "STATE_SYNC" -> {
                activeSim?.let { sim ->
                    // Host authoritative sync for player & opponent positions/HP
                    sim.opponent.x = obj.optDouble("hx", sim.opponent.x.toDouble()).toFloat()
                    sim.opponent.y = obj.optDouble("hy", sim.opponent.y.toDouble()).toFloat()
                    sim.opponent.z = obj.optDouble("hz", sim.opponent.z.toDouble()).toFloat()
                    sim.opponent.yawDeg = obj.optDouble("hyaw", sim.opponent.yawDeg.toDouble()).toFloat()
                    sim.opponent.hp = obj.optDouble("hhp", sim.opponent.hp.toDouble()).toFloat()
                    sim.player.hp = obj.optDouble("chp", sim.player.hp.toDouble()).toFloat()
                }
            }
            "PONG" -> {
                val rtt = (System.currentTimeMillis() - obj.optLong("ts")).toInt().coerceAtLeast(1)
                _state.value = _state.value.copy(latencyMs = rtt)
            }
            "KICK" -> leaveRoom()
        }
    }

    private suspend fun runCombatSyncLoop(sim: CombatSimulation) {
        var tick = 0
        while (currentCoroutineContext().isActive && _state.value.inRoom) {
            val st = _state.value
            if (st.isHost) {
                broadcastPacket(JSONObject().apply {
                    put("type", "STATE_SYNC")
                    put("hx", sim.player.x.toDouble())
                    put("hy", sim.player.y.toDouble())
                    put("hz", sim.player.z.toDouble())
                    put("hyaw", sim.player.yawDeg.toDouble())
                    put("hhp", sim.player.hp.toDouble())
                    put("chp", sim.opponent.hp.toDouble())
                })
            } else {
                sendToHost(JSONObject().apply {
                    put("type", "INPUT_SYNC")
                    put("x", sim.player.x.toDouble())
                    put("y", sim.player.y.toDouble())
                    put("z", sim.player.z.toDouble())
                    put("yaw", sim.player.yawDeg.toDouble())
                })
                if (tick % 20 == 0) {
                    sendToHost(JSONObject().apply {
                        put("type", "PING")
                        put("ts", System.currentTimeMillis())
                    })
                }
            }
            tick++
            delay(45)
        }
    }

    private fun broadcastLobbyState() {
        val st = _state.value
        val arr = JSONArray()
        st.players.forEach { p ->
            arr.put(JSONObject().apply {
                put("id", p.playerId)
                put("name", p.name)
                put("team", p.team)
                put("charId", p.characterId)
                put("isHost", p.isHost)
            })
        }
        broadcastPacket(JSONObject().apply {
            put("type", "LOBBY_STATE")
            put("format", st.format.name)
            put("arena", st.arenaId.name)
            put("players", arr)
        })
    }

    private fun broadcastPacket(obj: JSONObject) {
        val line = obj.toString()
        hostClients.values.forEach { (_, out) ->
            scope.launch { runCatching { out.println(line) } }
        }
    }

    private fun sendToHost(obj: JSONObject) {
        val out = clientOut ?: return
        scope.launch { runCatching { out.println(obj.toString()) } }
    }

    private fun startUdpBeacon(roomName: String) {
        broadcastJob?.cancel()
        broadcastJob = scope.launch {
            val sock = runCatching { DatagramSocket().apply { broadcast = true } }.getOrNull() ?: return@launch
            try {
                while (isActive && _state.value.isHost) {
                    val payload = JSONObject().apply {
                        put("magic", "ULTRA_NINJA_LAN")
                        put("name", roomName)
                        put("port", tcpPort)
                        put("format", _state.value.format.name)
                        put("count", _state.value.players.size)
                    }.toString().toByteArray()
                    val pkt = DatagramPacket(payload, payload.size, InetAddress.getByName("255.255.255.255"), udpPort)
                    runCatching { sock.send(pkt) }
                    delay(1200)
                }
            } finally {
                runCatching { sock.close() }
            }
        }
    }

    private fun registerNsdService(roomName: String) {
        runCatching {
            val mgr = context.getSystemService(Context.NSD_SERVICE) as NsdManager
            nsdManager = mgr
            val info = NsdServiceInfo().apply {
                serviceName = "UltraNinja_$roomName"
                serviceType = this@LanMultiplayerManager.serviceType
                port = tcpPort
            }
            val listener = object : NsdManager.RegistrationListener {
                override fun onServiceRegistered(serviceInfo: NsdServiceInfo) {}
                override fun onRegistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
                override fun onServiceUnregistered(serviceInfo: NsdServiceInfo) {}
                override fun onUnregistrationFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
            }
            regListener = listener
            mgr.registerService(info, NsdManager.PROTOCOL_DNS_SD, listener)
        }
    }

    private fun startNsdDiscovery() {
        runCatching {
            val mgr = (nsdManager ?: context.getSystemService(Context.NSD_SERVICE) as NsdManager).also { nsdManager = it }
            discListener?.let { runCatching { mgr.stopServiceDiscovery(it) } }
            val listener = object : NsdManager.DiscoveryListener {
                override fun onDiscoveryStarted(regType: String) {}
                override fun onServiceFound(service: NsdServiceInfo) {
                    if (service.serviceType.contains("ultraninja")) {
                        mgr.resolveService(service, object : NsdManager.ResolveListener {
                            override fun onResolveFailed(serviceInfo: NsdServiceInfo, errorCode: Int) {}
                            override fun onServiceResolved(resolved: NsdServiceInfo) {
                                val ip = resolved.host?.hostAddress ?: return
                                val room = DiscoveredRoom(resolved.serviceName, ip, resolved.port, LanFormat.ONE_V_ONE, 1)
                                val cur = _state.value.discoveredRooms.filterNot { it.hostIp == ip } + room
                                _state.value = _state.value.copy(discoveredRooms = cur)
                            }
                        })
                    }
                }
                override fun onServiceLost(service: NsdServiceInfo) {}
                override fun onDiscoveryStopped(serviceType: String) {}
                override fun onStartDiscoveryFailed(serviceType: String, errorCode: Int) {}
                override fun onStopDiscoveryFailed(serviceType: String, errorCode: Int) {}
            }
            discListener = listener
            mgr.discoverServices(serviceType, NsdManager.PROTOCOL_DNS_SD, listener)
        }
    }

    private fun unregisterNsd() {
        val mgr = nsdManager ?: return
        regListener?.let { runCatching { mgr.unregisterService(it) } }
        discListener?.let { runCatching { mgr.stopServiceDiscovery(it) } }
        regListener = null
        discListener = null
    }

    private fun acquireMulticastLock() {
        runCatching {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            if (multicastLock == null) {
                multicastLock = wm.createMulticastLock("UltraNinjaLanLock").apply { setReferenceCounted(false) }
            }
            multicastLock?.acquire()
        }
    }

    private fun getLocalWifiIp(): String {
        return runCatching {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val iface = interfaces.nextElement()
                if (!iface.isUp || iface.isLoopback) continue
                val addrs = iface.inetAddresses
                while (addrs.hasMoreElements()) {
                    val addr = addrs.nextElement()
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        return addr.hostAddress ?: "192.168.43.1"
                    }
                }
            }
            "192.168.43.1"
        }.getOrDefault("192.168.43.1")
    }

    fun release() {
        leaveRoom()
        scope.cancel()
    }
}
