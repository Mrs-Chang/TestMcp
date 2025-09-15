package org.example

import org.example.mcp.server.McpServer

/**
 * MCP服务器主程序入口
 * 启动HTTP服务器提供MCP协议支持
 */
fun main() {
    println("=== 学习用MCP服务器 ===")
    println("基于PortSwigger MCP Server项目学习实现")
    println()
    
    // 从环境变量或命令行参数获取端口，默认8080
    val port = System.getenv("MCP_PORT")?.toIntOrNull() 
        ?: System.getProperty("mcp.port")?.toIntOrNull() 
        ?: 8080
    
    println("启动MCP服务器...")
    println("端口: $port")
    println("MCP端点: http://localhost:$port/mcp")
    println("健康检查: http://localhost:$port/health")
    println("服务信息: http://localhost:$port/info")
    println()
    println("Cursor配置示例:")
    println("""
    {
      "mcpServers": {
        "example-mcp": {
          "url": "http://localhost:$port/mcp",
          "description": "学习用MCP服务器"
        }
      }
    }
    """.trimIndent())
    println()
    println("按Ctrl+C停止服务器")
    println("==========================================")
    
    try {
        val server = McpServer(port)
        server.start()
    } catch (e: Exception) {
        println("启动服务器失败: ${e.message}")
        e.printStackTrace()
    }
}



