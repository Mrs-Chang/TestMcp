#!/bin/bash

# MCP服务器测试脚本
# 测试各种MCP协议功能

BASE_URL="http://localhost:8080"

echo "=== MCP服务器测试 ==="
echo

# 测试健康检查
echo "1. 测试健康检查..."
curl -s "$BASE_URL/health" | python3 -c "import sys, json; print('✓ 健康检查通过:', json.load(sys.stdin))" 2>/dev/null || echo "✗ 健康检查失败"
echo

# 测试服务器信息
echo "2. 测试服务器信息..."
curl -s "$BASE_URL/info" | python3 -c "import sys, json; data=json.load(sys.stdin); print('✓ 服务器信息:', data['name'], data['version'])" 2>/dev/null || echo "✗ 服务器信息获取失败"
echo

# 测试MCP初始化
echo "3. 测试MCP初始化..."
INIT_RESULT=$(curl -s -X POST "$BASE_URL/mcp" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "1",
    "method": "initialize",
    "params": {
      "protocolVersion": "2024-11-05",
      "capabilities": {},
      "clientInfo": {
        "name": "test-client",
        "version": "1.0.0"
      }
    }
  }')

echo "$INIT_RESULT" | python3 -c "import sys, json; data=json.load(sys.stdin); print('✓ MCP初始化成功:', data['result']['serverInfo']['name'])" 2>/dev/null || echo "✗ MCP初始化失败"
echo

# 测试工具列表
echo "4. 测试工具列表..."
TOOLS_RESULT=$(curl -s -X POST "$BASE_URL/mcp" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "2",
    "method": "tools/list"
  }')

TOOL_COUNT=$(echo "$TOOLS_RESULT" | python3 -c "import sys, json; data=json.load(sys.stdin); print(len(data['result']['tools']))" 2>/dev/null)
echo "✓ 发现 $TOOL_COUNT 个工具"

echo "$TOOLS_RESULT" | python3 -c "
import sys, json
data = json.load(sys.stdin)
for tool in data['result']['tools']:
    print(f'  - {tool[\"name\"]}: {tool[\"description\"]}')
" 2>/dev/null
echo

# 测试echo工具
echo "5. 测试echo工具..."
ECHO_RESULT=$(curl -s -X POST "$BASE_URL/mcp" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "3",
    "method": "tools/call",
    "params": {
      "name": "echo",
      "arguments": {
        "message": "Hello MCP!"
      }
    }
  }')

echo "$ECHO_RESULT" | python3 -c "import sys, json; data=json.load(sys.stdin); print('✓', data['result']['content'][0]['text'])" 2>/dev/null || echo "✗ echo工具测试失败"
echo

# 测试数学计算工具
echo "6. 测试数学计算工具..."
MATH_RESULT=$(curl -s -X POST "$BASE_URL/mcp" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "4",
    "method": "tools/call",
    "params": {
      "name": "math_calculate",
      "arguments": {
        "expression": "10 + 5 * 2"
      }
    }
  }')

echo "$MATH_RESULT" | python3 -c "import sys, json; data=json.load(sys.stdin); print('✓', data['result']['content'][0]['text'])" 2>/dev/null || echo "✗ 数学计算工具测试失败"
echo

# 测试时间工具
echo "7. 测试时间工具..."
TIME_RESULT=$(curl -s -X POST "$BASE_URL/mcp" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonrpc": "2.0",
    "id": "5",
    "method": "tools/call",
    "params": {
      "name": "current_time"
    }
  }')

echo "$TIME_RESULT" | python3 -c "import sys, json; data=json.load(sys.stdin); print('✓', data['result']['content'][0]['text'])" 2>/dev/null || echo "✗ 时间工具测试失败"
echo

# 测试文件写入和读取
echo "8. 测试文件操作工具..."
TEST_FILE="/tmp/mcp_test.txt"
TEST_CONTENT="这是MCP服务器测试文件"

# 写入文件
WRITE_RESULT=$(curl -s -X POST "$BASE_URL/mcp" \
  -H "Content-Type: application/json" \
  -d "{
    \"jsonrpc\": \"2.0\",
    \"id\": \"6\",
    \"method\": \"tools/call\",
    \"params\": {
      \"name\": \"file_write\",
      \"arguments\": {
        \"path\": \"$TEST_FILE\",
        \"content\": \"$TEST_CONTENT\"
      }
    }
  }")

echo "$WRITE_RESULT" | python3 -c "import sys, json; data=json.load(sys.stdin); print('✓ 文件写入:', data['result']['content'][0]['text'])" 2>/dev/null || echo "✗ 文件写入测试失败"

# 读取文件
READ_RESULT=$(curl -s -X POST "$BASE_URL/mcp" \
  -H "Content-Type: application/json" \
  -d "{
    \"jsonrpc\": \"2.0\",
    \"id\": \"7\",
    \"method\": \"tools/call\",
    \"params\": {
      \"name\": \"file_read\",
      \"arguments\": {
        \"path\": \"$TEST_FILE\"
      }
    }
  }")

echo "$READ_RESULT" | python3 -c "import sys, json; data=json.load(sys.stdin); content=data['result']['content'][0]['text']; print('✓ 文件读取成功' if '$TEST_CONTENT' in content else '✗ 文件内容不匹配')" 2>/dev/null || echo "✗ 文件读取测试失败"

# 清理测试文件
rm -f "$TEST_FILE" 2>/dev/null

echo
echo "=== 测试完成 ==="



