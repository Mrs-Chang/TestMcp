package org.example.mcp.tools

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.*
import org.example.mcp.protocol.Tool
import org.example.mcp.protocol.TextContent
import org.example.mcp.protocol.CallToolResult
import java.io.File
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * MCP工具定义和实现
 * 提供各种实用的工具函数供AI助手使用
 */

@Serializable
data class EchoToolParams(
    val message: String
)

@Serializable
data class FileReadParams(
    val path: String
)

@Serializable
data class FileWriteParams(
    val path: String,
    val content: String
)

@Serializable
data class MathCalculateParams(
    val expression: String
)

@Serializable
data class TimeParams(
    val format: String? = null
)

class McpTools {
    
    private val json = Json { ignoreUnknownKeys = true }
    
    /**
     * 获取所有可用工具的列表
     */
    fun getAvailableTools(): List<Tool> {
        return listOf(
            Tool(
                name = "echo",
                description = "回显输入的消息，用于测试MCP连接",
                inputSchema = buildJsonObject {
                    put("type", "object")
                    put("properties", buildJsonObject {
                        put("message", buildJsonObject {
                            put("type", "string")
                            put("description", "要回显的消息")
                        })
                    })
                    put("required", buildJsonArray {
                        add("message")
                    })
                }
            ),
            Tool(
                name = "file_read",
                description = "读取指定路径的文件内容",
                inputSchema = buildJsonObject {
                    put("type", "object")
                    put("properties", buildJsonObject {
                        put("path", buildJsonObject {
                            put("type", "string")
                            put("description", "要读取的文件路径")
                        })
                    })
                    put("required", buildJsonArray {
                        add("path")
                    })
                }
            ),
            Tool(
                name = "file_write",
                description = "将内容写入指定路径的文件",
                inputSchema = buildJsonObject {
                    put("type", "object")
                    put("properties", buildJsonObject {
                        put("path", buildJsonObject {
                            put("type", "string")
                            put("description", "要写入的文件路径")
                        })
                        put("content", buildJsonObject {
                            put("type", "string")
                            put("description", "要写入的内容")
                        })
                    })
                    put("required", buildJsonArray {
                        add("path")
                        add("content")
                    })
                }
            ),
            Tool(
                name = "math_calculate",
                description = "执行简单的数学计算（支持基本四则运算）",
                inputSchema = buildJsonObject {
                    put("type", "object")
                    put("properties", buildJsonObject {
                        put("expression", buildJsonObject {
                            put("type", "string")
                            put("description", "数学表达式，如 '2 + 3 * 4'")
                        })
                    })
                    put("required", buildJsonArray {
                        add("expression")
                    })
                }
            ),
            Tool(
                name = "current_time",
                description = "获取当前时间",
                inputSchema = buildJsonObject {
                    put("type", "object")
                    put("properties", buildJsonObject {
                        put("format", buildJsonObject {
                            put("type", "string")
                            put("description", "时间格式（可选），如 'yyyy-MM-dd HH:mm:ss'")
                        })
                    })
                }
            )
        )
    }
    
    /**
     * 执行指定的工具
     */
    suspend fun executeTool(toolName: String, arguments: JsonElement?): CallToolResult {
        return try {
            when (toolName) {
                "echo" -> executeEcho(arguments)
                "file_read" -> executeFileRead(arguments)
                "file_write" -> executeFileWrite(arguments)
                "math_calculate" -> executeMathCalculate(arguments)
                "current_time" -> executeCurrentTime(arguments)
                else -> CallToolResult(
                    content = listOf(TextContent(text = "未知的工具: $toolName")),
                    isError = true
                )
            }
        } catch (e: Exception) {
            CallToolResult(
                content = listOf(TextContent(text = "执行工具时发生错误: ${e.message}")),
                isError = true
            )
        }
    }
    
    private fun executeEcho(arguments: JsonElement?): CallToolResult {
        val message = arguments?.let { 
            json.decodeFromJsonElement(EchoToolParams.serializer(), it).message 
        } ?: "没有提供消息"
        
        return CallToolResult(
            content = listOf(TextContent(text = "回显: $message"))
        )
    }
    
    private fun executeFileRead(arguments: JsonElement?): CallToolResult {
        val params = arguments?.let { 
            json.decodeFromJsonElement(FileReadParams.serializer(), it)
        } ?: return CallToolResult(
            content = listOf(TextContent(text = "缺少文件路径参数")),
            isError = true
        )
        
        return try {
            val file = File(params.path)
            if (!file.exists()) {
                CallToolResult(
                    content = listOf(TextContent(text = "文件不存在: ${params.path}")),
                    isError = true
                )
            } else {
                val content = file.readText()
                CallToolResult(
                    content = listOf(TextContent(text = "文件内容:\n$content"))
                )
            }
        } catch (e: Exception) {
            CallToolResult(
                content = listOf(TextContent(text = "读取文件失败: ${e.message}")),
                isError = true
            )
        }
    }
    
    private fun executeFileWrite(arguments: JsonElement?): CallToolResult {
        val params = arguments?.let { 
            json.decodeFromJsonElement(FileWriteParams.serializer(), it)
        } ?: return CallToolResult(
            content = listOf(TextContent(text = "缺少文件路径或内容参数")),
            isError = true
        )
        
        return try {
            val file = File(params.path)
            file.parentFile?.mkdirs()
            file.writeText(params.content)
            CallToolResult(
                content = listOf(TextContent(text = "成功写入文件: ${params.path}"))
            )
        } catch (e: Exception) {
            CallToolResult(
                content = listOf(TextContent(text = "写入文件失败: ${e.message}")),
                isError = true
            )
        }
    }
    
    private fun executeMathCalculate(arguments: JsonElement?): CallToolResult {
        val params = arguments?.let { 
            json.decodeFromJsonElement(MathCalculateParams.serializer(), it)
        } ?: return CallToolResult(
            content = listOf(TextContent(text = "缺少数学表达式参数")),
            isError = true
        )
        
        return try {
            val result = evaluateSimpleMath(params.expression)
            CallToolResult(
                content = listOf(TextContent(text = "${params.expression} = $result"))
            )
        } catch (e: Exception) {
            CallToolResult(
                content = listOf(TextContent(text = "计算失败: ${e.message}")),
                isError = true
            )
        }
    }
    
    private fun executeCurrentTime(arguments: JsonElement?): CallToolResult {
        val params = arguments?.let { 
            json.decodeFromJsonElement(TimeParams.serializer(), it)
        }
        
        val format = params?.format ?: "yyyy-MM-dd HH:mm:ss"
        val formatter = DateTimeFormatter.ofPattern(format)
        val currentTime = LocalDateTime.now().format(formatter)
        
        return CallToolResult(
            content = listOf(TextContent(text = "当前时间: $currentTime"))
        )
    }
    
    /**
     * 简单的数学表达式计算器（仅支持基本四则运算）
     */
    private fun evaluateSimpleMath(expression: String): Double {
        // 移除空格
        val cleanExpr = expression.replace(" ", "")
        
        // 简单的递归下降解析器
        return parseExpression(cleanExpr)
    }
    
    private fun parseExpression(expr: String): Double {
        val tokens = tokenize(expr)
        return evaluateTokens(tokens)
    }
    
    private fun tokenize(expr: String): List<String> {
        val tokens = mutableListOf<String>()
        var i = 0
        while (i < expr.length) {
            when {
                expr[i].isDigit() || expr[i] == '.' -> {
                    val start = i
                    while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) {
                        i++
                    }
                    tokens.add(expr.substring(start, i))
                }
                expr[i] in "+-*/" -> {
                    tokens.add(expr[i].toString())
                    i++
                }
                expr[i] == '(' || expr[i] == ')' -> {
                    tokens.add(expr[i].toString())
                    i++
                }
                else -> i++
            }
        }
        return tokens
    }
    
    private fun evaluateTokens(tokens: List<String>): Double {
        if (tokens.isEmpty()) return 0.0
        if (tokens.size == 1) return tokens[0].toDouble()
        
        // 简化版本：只处理基本的四则运算，从左到右计算
        var result = tokens[0].toDouble()
        var i = 1
        
        while (i < tokens.size - 1) {
            val operator = tokens[i]
            val operand = tokens[i + 1].toDouble()
            
            result = when (operator) {
                "+" -> result + operand
                "-" -> result - operand
                "*" -> result * operand
                "/" -> {
                    if (operand == 0.0) throw ArithmeticException("除零错误")
                    result / operand
                }
                else -> throw IllegalArgumentException("不支持的运算符: $operator")
            }
            
            i += 2
        }
        
        return result
    }
}