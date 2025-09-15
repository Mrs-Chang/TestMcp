package org.example.mcp.server

import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.plugins.cors.routing.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.json.*
import org.example.mcp.protocol.*
import org.example.mcp.tools.McpTools

/**
 * MCP服务器实现
 * 提供HTTP接口支持Model Context Protocol
 */
class McpServer(private val port: Int = 8080) {
    private val tools = McpTools()
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }
    
    fun start() {
        embeddedServer(Netty, port = port) {
            install(ContentNegotiation) {
                json(json)
            }
            
            install(CORS) {
                anyHost()
                allowMethod(HttpMethod.Options)
                allowMethod(HttpMethod.Post)
                allowMethod(HttpMethod.Get)
                allowHeader(HttpHeaders.ContentType)
                allowHeader(HttpHeaders.Authorization)
                allowCredentials = true
            }
            
            
            routing {
                // MCP协议端点
                post("/mcp") {
                    try {
                        val request = call.receive<JsonRpcRequest>()
                        println("收到MCP请求: ${request.method}")
                        
                        val response = handleMcpRequest(request)
                        if (response != null) {
                            call.respond(response)
                        } else {
                            // 通知不需要响应
                            call.respond(HttpStatusCode.OK)
                        }
                    } catch (e: Exception) {
                        println("处理MCP请求时发生错误: ${e.message}")
                        e.printStackTrace()
                        
                        call.respond(
                            JsonRpcResponse(
                                id = JsonPrimitive("unknown"),
                                error = JsonRpcError(
                                    code = -32603,
                                    message = "内部服务器错误: ${e.message}"
                                )
                            )
                        )
                    }
                }
                
                // 健康检查端点
                get("/health") {
                    call.respond(mapOf("status" to "healthy", "service" to "MCP Server"))
                }
                
                // 服务信息端点
                get("/info") {
                    call.respond(HttpStatusCode.OK, mapOf(
                        "name" to "学习用MCP服务器",
                        "version" to "1.0.0",
                        "protocol" to "MCP",
                        "tools" to tools.getAvailableTools().map { it.name }
                    ))
                }
            }
        }.start(wait = true)
    }
    
    private suspend fun handleMcpRequest(request: JsonRpcRequest): JsonRpcResponse? {
        return try {
            when (request.method) {
                "initialize" -> handleInitialize(request)
                "tools/list" -> handleToolsList(request)
                "tools/call" -> handleToolsCall(request)
                "notifications/initialized" -> {
                    println("收到初始化完成通知")
                    null // 通知不需要响应
                }
                else -> {
                    if (request.id != null) {
                        JsonRpcResponse(
                            id = request.id,
                            error = JsonRpcError(
                                code = -32601,
                                message = "方法不存在: ${request.method}"
                            )
                        )
                    } else {
                        println("收到未知通知: ${request.method}")
                        null // 通知不需要响应
                    }
                }
            }
        } catch (e: Exception) {
            if (request.id != null) {
                JsonRpcResponse(
                    id = request.id,
                    error = JsonRpcError(
                        code = -32603,
                        message = "内部错误: ${e.message}"
                    )
                )
            } else {
                println("处理通知时发生错误: ${e.message}")
                null
            }
        }
    }
    
    private fun handleInitialize(request: JsonRpcRequest): JsonRpcResponse {
        println("处理初始化请求")
        
        val result = InitializeResult(
            protocolVersion = "2024-11-05",
            capabilities = ServerCapabilities(
                tools = ToolsCapability(listChanged = false)
            ),
            serverInfo = ServerInfo(
                name = "学习用MCP服务器",
                version = "1.0.0"
            )
        )
        
        return JsonRpcResponse(
            id = request.id!!,
            result = json.encodeToJsonElement(result)
        )
    }
    
    private fun handleToolsList(request: JsonRpcRequest): JsonRpcResponse {
        println("处理工具列表请求")
        
        val result = ToolsListResult(
            tools = tools.getAvailableTools()
        )
        
        return JsonRpcResponse(
            id = request.id!!,
            result = json.encodeToJsonElement(result)
        )
    }
    
    private suspend fun handleToolsCall(request: JsonRpcRequest): JsonRpcResponse {
        println("处理工具调用请求")
        
        val params = request.params?.let { 
            json.decodeFromJsonElement<CallToolRequest>(it)
        } ?: return JsonRpcResponse(
            id = request.id!!,
            error = JsonRpcError(
                code = -32602,
                message = "缺少工具调用参数"
            )
        )
        
        println("调用工具: ${params.name}")
        
        val result = tools.executeTool(params.name, params.arguments)
        
        return JsonRpcResponse(
            id = request.id!!,
            result = json.encodeToJsonElement(result)
        )
    }
}
