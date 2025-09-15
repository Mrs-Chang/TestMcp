#!/bin/bash

# 学习用MCP服务器启动脚本
# 基于PortSwigger MCP Server项目学习实现

echo "=== 学习用MCP服务器 ==="
echo "基于PortSwigger MCP Server项目学习实现"
echo

# 检查端口参数
PORT=${1:-8080}

echo "启动MCP服务器..."
echo "端口: $PORT"
echo "MCP端点: http://localhost:$PORT/mcp"
echo "健康检查: http://localhost:$PORT/health"
echo "服务信息: http://localhost:$PORT/info"
echo

echo "Cursor配置示例:"
cat << EOF
{
  "mcpServers": {
    "example-mcp": {
      "url": "http://localhost:$PORT/mcp",
      "description": "学习用MCP服务器"
    }
  }
}
EOF

echo
echo "按Ctrl+C停止服务器"
echo "=========================================="

# 设置端口环境变量并启动服务器
export MCP_PORT=$PORT
./gradlew run



