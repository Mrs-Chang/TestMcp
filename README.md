# 学习用MCP服务器

基于[PortSwigger MCP Server](https://github.com/PortSwigger/mcp-server.git)项目学习实现的Model Context Protocol (MCP)服务器。

## 项目特点

- 🚀 使用Kotlin + Ktor实现的HTTP MCP服务器
- 🛠️ 提供多个实用工具函数供AI助手使用
- 🔌 支持Cursor等AI客户端的URL配置方式
- 📚 代码结构清晰，适合学习MCP协议

## 功能特性

### 内置工具

1. **echo** - 回显消息，用于测试连接
2. **file_read** - 读取文件内容
3. **file_write** - 写入文件内容
4. **math_calculate** - 简单数学计算
5. **current_time** - 获取当前时间

### 支持的端点

- `POST /mcp` - MCP协议主端点
- `GET /health` - 健康检查
- `GET /info` - 服务器信息

## 快速开始

### 1. 构建和运行

```bash
# 构建项目
./gradlew build

# 运行服务器
./gradlew run

# 或者指定端口运行
./gradlew run -Pmcp.port=9876
```

### 2. 验证服务器运行

访问健康检查端点：
```bash
curl http://localhost:8080/health
```

查看服务器信息：
```bash
curl http://localhost:8080/info
```

### 3. 在Cursor中配置

在Cursor的设置中添加MCP服务器配置：

```json
{
  "mcpServers": {
    "example-mcp": {
      "url": "http://localhost:8080/mcp",
      "description": "学习用MCP服务器"
    }
  }
}
```

## 项目结构

```
src/main/kotlin/
├── McpServer.kt                    # 主程序入口
├── Main.kt                         # 备用入口
└── org/example/mcp/
    ├── protocol/
    │   └── McpProtocol.kt         # MCP协议数据结构
    ├── server/
    │   └── McpServer.kt           # HTTP服务器实现
    └── tools/
        └── Tools.kt               # 工具函数实现
```

## MCP协议实现

### 支持的方法

1. **initialize** - 初始化连接
2. **tools/list** - 获取可用工具列表
3. **tools/call** - 调用指定工具

### 工具使用示例

#### 回显测试
```json
{
  "jsonrpc": "2.0",
  "id": "1",
  "method": "tools/call",
  "params": {
    "name": "echo",
    "arguments": {
      "message": "Hello MCP!"
    }
  }
}
```

#### 读取文件
```json
{
  "jsonrpc": "2.0",
  "id": "2",
  "method": "tools/call",
  "params": {
    "name": "file_read",
    "arguments": {
      "path": "/path/to/file.txt"
    }
  }
}
```

#### 数学计算
```json
{
  "jsonrpc": "2.0",
  "id": "3",
  "method": "tools/call",
  "params": {
    "name": "math_calculate",
    "arguments": {
      "expression": "2 + 3 * 4"
    }
  }
}
```

## 学习要点

### 1. MCP协议理解
- JSON-RPC 2.0基础协议
- 初始化握手流程
- 工具注册和调用机制

### 2. 服务器架构
- Ktor HTTP服务器配置
- CORS跨域处理
- 错误处理和日志记录

### 3. 工具系统设计
- 工具定义和Schema描述
- 参数验证和类型安全
- 异步工具执行

## 扩展开发

### 添加新工具

1. 在`Tools.kt`中定义参数数据类
2. 在`getAvailableTools()`中添加工具描述
3. 在`executeTool()`中添加执行逻辑

示例：
```kotlin
// 1. 定义参数
@Serializable
data class MyToolParams(
    val input: String
)

// 2. 添加到工具列表
Tool(
    name = "my_tool",
    description = "我的自定义工具",
    inputSchema = buildJsonObject {
        // Schema定义
    }
)

// 3. 实现执行逻辑
private fun executeMyTool(arguments: JsonElement?): CallToolResult {
    // 工具实现
}
```

## 依赖项

- Kotlin 2.2.0
- Ktor 2.3.7 (HTTP服务器)
- Kotlinx Serialization (JSON处理)
- Kotlinx Coroutines (异步处理)

## 许可证

本项目仅供学习使用。原PortSwigger项目采用GPL-3.0许可证。

## 参考资料

- [Model Context Protocol官方文档](https://modelcontextprotocol.io)
- [PortSwigger MCP Server项目](https://github.com/PortSwigger/mcp-server.git)
- [Ktor官方文档](https://ktor.io/)



