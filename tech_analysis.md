# Smart Trip Planner 技术要点

## Redis 缓存使用位置

本项目中 Redis 主要用于两个方面的数据缓存：

第一，地图服务缓存。包括地理编码缓存（缓存地址到经纬度的转换结果）、POI搜索缓存（缓存关键词搜索地点的结果）、路线估算缓存（缓存两点间驾车距离和耗时估算）。这些缓存的过期时间由统一配置管理。

第二，LLM 草稿缓存。用于缓存大模型生成的行程草稿，避免相同请求重复调用大模型，提升响应速度。

## 行程草稿缓存 Key 的构成

行程草稿缓存 Key 的格式为：`llm:planner_draft:{32位hash}`

Key 的生成依赖以下字段：

1. **model**：LLM_MODEL 常量，即LLM模型名称
2. **destination**：request.destination，即目的地
3. **start_date**：request.start_date，出发日期，采用ISO格式
4. **end_date**：request.end_date，结束日期，采用ISO格式
5. **day_count**：计算得出的行程天数
6. **travelers**：request.travelers，出行人数
7. **budget**：request.budget，预算
8. **preferences**：request.preferences，偏好列表，排序后存储
9. **pace**：request.pace，行程节奏
10. **dietary_preferences**：request.dietary_preferences，饮食偏好列表，排序后存储
11. **hotel_level**：request.hotel_level，酒店档次
12. **special_notes**：request.special_notes，特殊备注
13. **rag_fingerprint**：RAG上下文的SHA256哈希前16位，作为RAG上下文的指纹

生成流程如下：
首先将上述所有字段组成一个JSON对象，设置sort_keys=True保证键的顺序一致；然后计算这个JSON的SHA256哈希值，取前32位；最后拼接成最终的Key：`llm:planner_draft:{hash}`。

这种设计确保了相同的请求参数能够生成相同的缓存Key，从而实现有效的缓存命中。

## 高德地图提供的资源

高德地图在项目中扮演了重要角色，主要提供以下服务：

### API 服务

项目调用了高德地图的三类核心 API：

地理编码 API：负责将中文地址转换为经纬度坐标，这是后续所有地图相关功能的基础。

POI 搜索 API：根据关键词搜索兴趣点，包括景点、酒店、餐厅等，能够返回地点的详细信息。

路线规划 API：计算两点之间的驾车路线，提供距离、预计行驶时间和打车费用估算。

### 数据增强能力

通过高德地图的数据，系统能够为行程提供多方面的增强：

对于景点，系统可以补充详细地址、精确的经纬度坐标、POI标识以及相关图片链接。

对于酒店，系统可以获取准确的地址和经纬度信息。

对于交通规划，系统能够计算两地之间的距离、预计行程时间，并据此估算交通费用。

这些数据通过专门的函数集成到行程生成流程中，在生成基础行程后自动调用高德地图API进行数据补充，然后刷新预算估算，最终返回完整的行程方案。

### 缓存策略特点

项目的缓存策略具有几个显著特点：

首先是优雅降级机制。当Redis不可用时，系统会自动跳过缓存操作，不会影响主业务流程的正常运行。

其次是统一的Key前缀。所有缓存Key都会添加项目专属前缀，有效避免了多项目共享Redis时的Key冲突问题。

第三是懒加载模式。Redis客户端只在首次需要时才创建连接，节省了系统资源。

最后是统一的序列化方式。所有缓存数据都采用JSON格式进行序列化和反序列化，保证了数据的一致性和可移植性。