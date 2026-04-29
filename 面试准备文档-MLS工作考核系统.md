# 面试准备文档 —— MLS工作考核系统 & AI应用开发方向

> 作者：刘子谦 | 岗位方向：AI应用开发 / Java后端  
> 文档定位：基于简历与项目代码，模拟面试官可能提问的问题及标准回答思路，帮助应聘者在不熟悉细节的情况下也能从容应答。

---

## 一、项目整体介绍类问题

---

### Q1：请介绍一下你做的MLS工作考核系统，它解决了什么问题？

**回答思路：**

> MLS工作考核系统是面向纺织企业设计部门的工作记录与考核管理系统。在这个系统之前，设计人员的每日工作量是通过表格手工记录、主管人工汇总的，效率低、数据难以追溯。我们把整个流程系统化了。

**核心功能点（记住这几块）：**

- **员工填报**：设计人员每天上传花型图片，填写客户、难度、花型类型、工艺类型等信息，或填写其他任务内容。
- **主管审核**：主管登录后可以查看部门所有员工的工作记录，按日期筛选，进行审核通过操作。
- **工作量统计**：支持按员工、日期区间查询统计结果，展示任务总数、难度分布（简单/中等/困难）、总工作量等。
- **系统参数配置**：难度系数、花型类型、工艺类型等业务枚举值都存在系统参数表里，不在前端硬编码，方便扩展。
- **以图搜图**：上传的花型图片会自动提取特征向量，支持用一张图搜索相似图片。

**技术栈：** Spring Boot + MyBatis-Plus + MySQL + HikariCP + Lombok + Hutool，前后端分离架构。

---

### Q2：项目的整体架构是怎样的？前后端如何交互？

**回答：**

项目采用**前后端分离**架构。前端使用Vue 3，通过Axios调用后端RESTful API。后端是Spring Boot应用，暴露HTTP接口，JSON格式通信。

后端分层结构：
- **Controller层**：接收HTTP请求，参数校验，调用Service
- **Service层**：核心业务逻辑，权限校验，数据转换
- **Mapper层**：继承MyBatis-Plus的BaseMapper，处理数据库CRUD，复杂查询写原生SQL
- **Entity层**：对应数据库表结构
- **DTO层**：接收前端参数
- **VO层**：返回给前端的视图对象

权限控制通过**HandlerInterceptor + ThreadLocal**实现，拦截器解析请求头中的token，将当前登录用户信息存入ThreadLocal，Service层直接获取当前用户做数据隔离。

---

### Q3：你在这个项目中主要负责哪些模块？

**回答（对应简历如实说）：**

我主要负责后端开发，核心模块包括：

1. **认证模块**：登录接口，token生成与校验，HandlerInterceptor用户上下文传递。
2. **工作记录模块**：员工工作记录的CRUD，包括图片上传、已审核记录不可修改的业务约束。
3. **主管审核模块**：审核通过/拒绝操作，按条件筛选查看部门记录。
4. **统计分析模块**：按日期区间、员工维度聚合统计工作量，原生SQL实现聚合查询。
5. **系统参数模块**：统一管理难度系数、花型类型等业务配置。
6. **图片特征提取模块**：对接Docker容器化的图像特征提取服务，异步提取并存储特征向量，支持以图搜图。

---

## 二、权限控制与认证模块

---

### Q4：你说用了HandlerInterceptor + ThreadLocal实现权限控制，能具体说说吗？

**回答：**

我们没有引入Spring Security（那是智慧图片管理系统用的），MLS考核系统用了更轻量的方式。

**流程如下：**

1. 用户登录后，后端生成一个简单token（employeeId + UUID），返回给前端存储在localStorage。
2. 前端每次请求在Header里携带这个token。
3. 后端写了一个`HandlerInterceptor`，在`preHandle`方法里读取Header中的token，解析出employeeId，查库获取员工信息，然后存入`ThreadLocal`。
4. Service层需要当前用户信息时，直接从ThreadLocal取，不需要再传参数。
5. 请求结束后，在`afterCompletion`里调用`ThreadLocal.remove()`，防止内存泄漏（这个很重要，面试官可能追问）。

**数据隔离：** 员工只能查自己的工作记录，主管可以查部门所有人的。这个逻辑在Service层判断当前用户角色来实现，不是在Controller层做的，保证了业务逻辑的集中性。

---

### Q5：为什么ThreadLocal使用后要remove()？不remove()会有什么问题？

**回答：**

ThreadLocal的变量是绑定在线程上的。Web应用使用线程池（比如Tomcat线程池），线程是被复用的，不会因为请求结束而销毁。如果不调用`remove()`，这个线程下次处理其他请求时，ThreadLocal里还残留着上一个用户的数据，就会导致**数据串用**——用户A的请求可能拿到用户B的信息，这是非常严重的安全问题。所以必须在请求结束后（在`afterCompletion`）调用`remove()`清理。

---

### Q6：你们的token方案是怎么做的？和JWT相比有什么区别？

**回答（诚实回答，不要造假）：**

我们项目里用的是一个简单token方案：`employeeId + "_" + UUID前16位`，存在数据库或者每次请求时重新校验。这个方案实现简单，适合内部系统。

**和JWT的区别：**

| 对比维度 | 我们的方案 | JWT |
|---------|-----------|-----|
| 状态 | 有状态（需查库验证） | 无状态（自包含，签名验证） |
| 性能 | 每次需要查数据库 | 不需要查库，只需验证签名 |
| 安全 | token泄露只能等过期或手动删除 | 同样问题，但可设置短过期时间 |
| 适用场景 | 内部小系统 | 分布式系统、微服务 |

简历里写的"了解JWT"，在这个项目里没有深度使用，但我知道JWT的原理：Header.Payload.Signature，使用HMAC或RSA签名，服务端不存储状态，靠签名验证合法性。

---

## 三、数据库与SQL优化

---

### Q7：你提到针对月底集中填报场景做了SQL优化和连接池调优，具体是怎么做的？

**回答：**

月底是填报高峰，会有大量并发写入和统计查询同时发生，主要做了三件事：

**1. 联合索引优化高频筛选字段**

统计查询最常用的筛选条件是`employee_id`、`work_date`、`is_approved`、`is_other_work`这几个字段，如果每次都全表扫描在数据量大时会很慢。我们在`work_records`表上创建了联合索引：

```sql
CREATE INDEX idx_employee_date ON work_records (employee_id, work_date);
CREATE INDEX idx_date_approved ON work_records (work_date, is_approved);
```

联合索引要注意**最左前缀原则**，把区分度高的字段放在前面。

**2. 分页查询代替全量查询**

查询列表接口加了分页，不允许一次性拉取所有数据，用MyBatis-Plus的Page对象实现分页，避免一次把几千条数据全部加载到内存。

**3. HikariCP连接池参数调优**

- `maximumPoolSize`：根据并发量和数据库服务器能力设置，我们设置的20左右
- `minimumIdle`：最小空闲连接数，避免高峰期重建连接的开销
- `connectionTimeout`：连接超时时间，避免请求长时间等待连接而堆积

**4. 慢SQL排查**

开启MySQL慢查询日志（`slow_query_log=ON`，`long_query_time=1`），定位响应时间超过1秒的SQL，用`EXPLAIN`分析执行计划，确认索引是否命中。

---

### Q8：统计查询你是怎么做的？为什么用原生SQL而不是用MyBatis-Plus的Wrapper？

**回答：**

统计查询需要按日期区间、员工维度做聚合，同时分别统计普通任务和其他工作，SQL逻辑比较复杂，MyBatis-Plus的Lambda Wrapper表达能力有限，写出来会很臃肿，可读性也差。

所以选择了**原生SQL + XML映射**的方式，在Mapper XML里写：

```sql
SELECT employee_id, COUNT(*) as total_tasks, SUM(difficulty) as total_workload
FROM work_records
WHERE is_other_work = 0
  AND work_date BETWEEN #{startDate} AND #{endDate}
  <if test="employeeId != null">
    AND employee_id = #{employeeId}
  </if>
GROUP BY employee_id
```

动态条件用MyBatis的`<if>`标签处理，这样保留了SQL的可读性和灵活性。

**在Java层**，我把统计计算做在Service里，先按员工分组，再计算难度分布、日均工作量等，而不是全部放在SQL里，因为有些计算逻辑比较复杂（比如统计实际工作天数），放在Java层更容易维护。

---

### Q9：你提到避免了N+1查询问题，能解释一下什么是N+1查询？你是怎么解决的？

**回答：**

**N+1问题是什么：**

假设查询20个员工的工作记录，如果代码写成"先查所有记录，然后循环每条记录再查员工姓名"，就会发出1次查记录SQL + N次查员工SQL，总共N+1次数据库查询，N越大性能越差。

**我的解决方案：**

在`convertToVOList`方法里，我先收集所有记录中出现的`employeeId`（去重），然后用一次`selectBatchIds`批量查出所有员工信息，存到一个`Map<Integer, Employee>`缓存里，后续循环转VO时直接从Map里取，不再查库。

```
原来：1次查记录 + N次查员工 = N+1次
优化后：1次查记录 + 1次批量查员工 = 2次
```

这在数据量较大时效果非常显著。

---

## 四、图片特征提取与以图搜图

---

### Q10：以图搜图的整体技术方案是怎么实现的？

**回答（这是项目亮点，需要讲清楚）：**

以图搜图分为两个阶段：**特征入库阶段**和**搜索阶段**。

**特征入库阶段（图片上传时）：**

1. 员工上传花型图片，保存到服务器。
2. 工作记录创建成功后，**异步**调用特征提取服务（`@Async`注解），避免阻塞主流程。
3. 特征提取服务把图片转为Base64，构建Data URI，通过`RestTemplate`以multipart形式POST到Docker容器的特征提取API。
4. Docker API返回5种特征向量：Color（颜色）、GLCM（灰度共生矩阵，纹理）、LBP（局部二值模式，纹理）、VGG（深度学习特征）、VIT（Vision Transformer特征）。
5. 将float[]特征向量转换为字节数组（小端序）存入数据库的`data_vector`表的BLOB字段。

**搜索阶段（用户上传查询图片时）：**

1. 用户上传参考图片。
2. 同样调用Docker服务，提取该图片的VIT特征向量。
3. 从数据库拉出所有图片的VIT特征向量。
4. 用**并行流**（`parallelStream`）计算每张图与参考图的**余弦相似度**。
5. 按相似度降序排列，取Top-N结果返回给前端。

---

### Q11：为什么选择余弦相似度？它是怎么计算的？

**回答：**

余弦相似度衡量的是两个向量在**方向上的相似程度**，与向量的模长无关。图像特征向量的绝对值大小受图片亮度等因素影响，但方向（相对分布）更能反映图片内容的相似性。所以用余弦相似度比欧氏距离更适合图像检索。

**公式：**

```
cos(A, B) = (A · B) / (|A| × |B|)
         = Σ(a_i × b_i) / (√Σa_i² × √Σb_i²)
```

值域在[-1, 1]，越接近1表示越相似，1表示完全一样，0表示完全不相关，-1表示完全相反。

代码里计算点积、两个向量的模，然后相除：

```java
private double cosineSimilarity(float[] a, float[] b) {
    double dot = 0, na = 0, nb = 0;
    for (int i = 0; i < len; i++) {
        dot += a[i] * b[i];
        na += a[i] * a[i];
        nb += b[i] * b[i];
    }
    return dot / (Math.sqrt(na) * Math.sqrt(nb));
}
```

---

### Q12：为什么特征向量存成BLOB而不是存成字符串？字节序为什么用小端序？

**回答：**

**存BLOB的原因：**

VIT特征向量通常有768维，每个float 4字节，一张图就是768×4=3072字节约3KB。如果存成字符串，每个数字加逗号分隔，存储空间会膨胀3-5倍，查询时还需要解析字符串，性能差。存BLOB既节省空间，读出来直接按字节序解析成float数组，效率高。

**用小端序（LITTLE_ENDIAN）的原因：**

Docker容器里的Python代码用NumPy生成特征向量，NumPy默认就是小端字节序。如果Java用大端序（默认ByteOrder），读出来的数据会错乱，相似度计算就没意义了。所以Java端读写都必须显式指定`ByteOrder.LITTLE_ENDIAN`，保持与Python一致。

---

### Q13：异步特征提取用的是@Async，需要注意什么？

**回答：**

`@Async`注解需要在启动类或配置类上加`@EnableAsync`才能生效。使用时有几个注意点：

1. **不能在同一个类内部调用异步方法**，因为Spring AOP是基于代理的，同类内部调用绕过了代理，`@Async`失效。需要通过注入自身bean或拆分到另一个Service来调用。

2. **异常处理**：异步方法里的异常不会传播到调用方，需要在异步方法内部用try-catch兜底，或者配置`AsyncUncaughtExceptionHandler`。

3. **线程池配置**：默认使用Spring的简单线程池，生产环境建议自定义线程池，设置核心线程数、队列大小、拒绝策略，避免任务堆积导致OOM。

在我们项目里，特征提取失败不影响工作记录的创建，因为特征提取是在`create()`方法里用try-catch包裹后调用的，即使Docker服务挂了，工作记录也正常保存。

---

### Q14：以图搜图目前有什么性能问题？你会怎么优化？

**回答（体现你的思考深度）：**

目前的实现是**全量向量扫描**，每次搜索都从数据库拿出所有图片的向量，在内存里逐一计算相似度。当图片数量小（几百到几千张）时没问题，但随着数据量增长，会有明显瓶颈：

**问题：**
- 数据库I/O大：每次从BLOB字段读出大量字节数据
- 内存压力：所有向量加载到JVM内存
- 计算量线性增长：O(N)复杂度

**可能的优化方向：**

1. **向量数据库**：引入Milvus、Qdrant、Weaviate等专门的向量数据库，它们内置ANN（近似最近邻）算法（如HNSW、IVF），搜索复杂度从O(N)降到O(log N)量级，速度快几个数量级。

2. **向量缓存**：将常用向量缓存到Redis（Redis 7.x支持向量相似度搜索），避免反复从数据库读取。

3. **分批计算**：当前用`parallelStream()`已经利用多核，但可以进一步结合数据分片。

4. **降维**：如果VIT的768维向量冗余，可以用PCA降维到128维，减少计算量，且相似度结果变化不大。

---

## 五、业务逻辑与设计决策

---

### Q15：审核流程是怎么设计的？为什么已审核记录不允许修改？

**回答：**

审核是工作考核系统的核心业务约束。工作记录有`is_approved`字段：0=未审核，1=已审核。

**不允许修改的原因：**

审核通过代表主管已经认可了这条记录，它将作为月底绩效考核的依据。如果允许审核后再修改，一是数据一致性被破坏（主管看到的和最终结果不一样），二是员工可能在审核通过后修改数据，造成考核作弊。所以在Service层的`update()`方法里，先查记录的`is_approved`状态，如果是1就直接抛出业务异常。

```java
if (existingRecord.getIsApproved() != null && existingRecord.getIsApproved() == 1) {
    throw new BusinessException(ResultCode.OPERATION_FAILED, "已审核的记录不允许修改");
}
```

这个约束放在Service层而不是数据库层，是因为有些字段校验需要Java逻辑，统一在Service层处理更清晰。

---

### Q16：系统参数表的设计思路是什么？为什么不把难度系数、花型类型等写在前端代码里？

**回答：**

这个决策体现的是**"配置与代码分离"**的原则。

**硬编码的问题：**
如果难度系数写在前端的select选项里，客户要增加一种"极难"类型，就需要改前端代码、重新打包部署。员工数量多的时候，或者业务频繁调整配置时，这种方式维护成本很高。

**系统参数表的好处：**
- 系统管理员可以在后台页面直接增删改配置项，不需要改代码
- 前端从接口动态加载参数，同样的代码适应不同的业务配置
- 配置变更有记录可查，且立即生效

**表结构设计：** 系统参数表通常包含`param_key`（参数键）、`param_value`（参数值）、`param_type`（参数分类）、`description`（说明）。用`param_type`区分"难度系数"、"花型类型"、"工艺类型"等不同分组。

---

## 六、Spring Boot与框架相关

---

### Q17：MyBatis-Plus的BaseMapper提供了哪些功能？你在什么情况下会自己写SQL？

**回答：**

`BaseMapper<T>`提供了基础的CRUD方法：
- `insert(T entity)`：插入
- `deleteById(Serializable id)`：按ID删除
- `updateById(T entity)`：按ID更新
- `selectById(Serializable id)`：按ID查询
- `selectList(Wrapper<T> queryWrapper)`：条件查询列表
- `selectBatchIds(Collection<?> idList)`：批量按ID查询
- `selectPage(IPage<T> page, Wrapper<T> queryWrapper)`：分页查询

**什么时候自己写SQL：**

1. 需要**多表JOIN**的查询，MyBatis-Plus Wrapper只能处理单表
2. 需要**GROUP BY、聚合函数**的复杂统计查询
3. 需要**动态SQL**拼接多个可选条件（用XML的if标签更清晰）
4. 性能敏感场景，需要精确控制SQL，避免ORM生成低效SQL

在我们项目里，简单的CRUD用BaseMapper，统计分析等复杂查询在Mapper接口里自定义方法，用`@Select`注解写简单SQL，或在XML里写复杂SQL。

---

### Q18：全局异常处理是怎么做的？

**回答：**

用`@RestControllerAdvice` + `@ExceptionHandler`实现统一异常处理。

项目里定义了`GlobalExceptionHandler`类，捕获：
- 自定义的`BusinessException`（业务异常，比如"已审核记录不允许修改"）
- `MethodArgumentNotValidException`（参数校验失败）
- `Exception`（兜底，捕获所有未预料的异常）

统一返回标准的`Result`对象，包含`code`、`message`、`data`三个字段。

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public Result<?> handleBusinessException(BusinessException e) {
        return Result.fail(e.getCode(), e.getMessage());
    }
    
    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.fail(500, "系统内部错误");
    }
}
```

这样做的好处是：Controller层不需要写try-catch，业务异常直接throw，统一由GlobalExceptionHandler处理，代码更简洁。

---

### Q19：RestTemplate是怎么用来调用Docker服务的？有没有考虑过超时问题？

**回答：**

调用Docker特征提取服务时，先把图片转成Base64，构建Data URI格式：`data:image/jpeg;base64,xxx`，然后用`RestTemplate`发起multipart/form-data格式的POST请求。

**关于超时：**

特征提取是计算密集型操作，Docker服务响应可能较慢。我们在`RestTemplateConfig`里配置了超时时间：

```java
SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
factory.setConnectTimeout(5000);  // 连接超时5秒
factory.setReadTimeout(30000);    // 读超时30秒（特征提取可能较慢）
```

因为特征提取是异步的（`@Async`），即使Docker服务慢30秒，也不影响用户的主流程（工作记录已经保存成功了）。如果Docker服务挂了，特征提取失败会记录error日志，不向用户抛出错误。

---

## 七、从智慧图片管理系统角度（简历另一个项目）

---

### Q20：智慧图片管理系统里你用了Spring Security + JWT，能简单说说流程吗？

**回答：**

1. 用户登录，后端验证账号密码，生成JWT（Header.Payload.Signature），返回给前端。
2. 前端存储JWT（通常localStorage），后续请求在Header里携带：`Authorization: Bearer {token}`。
3. Spring Security的`JwtAuthenticationFilter`（OncePerRequestFilter）拦截请求，解析JWT，验证签名是否合法、是否过期。
4. 验证通过后，从Payload里取用户信息，封装成`Authentication`放入`SecurityContextHolder`，后续Controller和Service就能拿到当前用户。
5. Security配置里定义哪些接口需要认证，哪些接口放行（如登录接口）。

JWT的签名用HMAC-SHA256算法，密钥存在服务端，前端拿不到密钥所以无法伪造token。

---

### Q21：Excel导入是怎么做的？数据量大的时候如何处理？

**回答：**

用**Apache POI**读取Excel文件。基本流程：

1. 前端上传Excel文件，后端用`MultipartFile`接收。
2. 用`WorkbookFactory.create(inputStream)`打开工作簿。
3. 遍历Sheet的每一行，读取每个Cell的值。
4. 做数据校验（必填字段、格式校验），合法数据组装成实体对象。
5. 批量插入数据库，用MyBatis-Plus的`saveBatch()`或者分批次插入，一次插入500条左右，避免一条SQL太长。

**数据量大时的优化：**

- 使用**SXSSFWorkbook**（流式读取），不把整个Excel加载到内存，适合大文件
- **分批提交事务**：每500条提交一次，而不是全部成功才提交，避免事务超时
- **异步处理**：上传后立即返回任务ID，后台异步处理，用户可轮询进度

---

### Q22：向量缓存更新模块是怎么做的？支持哪些更新模式？

**回答（对应简历亮点）：**

这个模块是解决"数据库里有图片但向量表里没有对应向量"的问题，相当于向量数据的同步工具。

支持四种模式：

1. **单文件更新**：指定一个文件名，只提取这一张图的特征更新向量
2. **批量更新**：传入文件名列表，批量处理
3. **增量更新**：扫描图片目录，只对`data_vector`表里没有记录的图片进行提取
4. **时间范围更新**：对某个时间段内上传的图片重新提取特征（比如Docker模型升级后需要重建向量）

**大批量处理的稳定性保障：**

- **分批执行**：每次处理一小批（如50张），防止一次性把太多任务提交
- **线程池并发**：用`CompletableFuture` + 自定义线程池并行处理多张图片，提高吞吐
- **进度追踪**：把当前处理进度（成功数/失败数/总数）存在内存或缓存，提供进度查询接口
- **失败重试**：单张图片提取失败时记录到失败列表，支持对失败列表单独重跑

---

## 八、AIGC与ComfyUI相关（简历加分项）

---

### Q23：你提到训练微调Stable Diffusion和FLUX，能说说这块工程化是怎么做的吗？

**回答（如实说，不要过度吹）：**

这块工作主要是在纺织设计场景下的工程化落地，不是从零训练大模型，而是**微调**。

**Stable Diffusion微调：**
- 用LoRA（Low-Rank Adaptation）技术，在基础模型上用公司花型样本做微调，让模型能够生成符合公司风格的花型图案。LoRA只训练低秩矩阵，参数量小，显存要求低，适合在公司GPU服务器上运行。

**ComfyUI工作流：**
- ComfyUI是基于节点式的图形界面，可以把文生图、图生图、花型提取、风格迁移等步骤连接成一个流水线。
- 我们把通用的工作流封装起来，通过ComfyUI的API接口让后端可以直接提交任务、查询结果，前端设计人员不需要接触复杂参数。

**后端对接：**
- 通过`RestTemplate`调用ComfyUI的`/prompt` API提交工作流任务，返回`prompt_id`。
- 因为生图耗时较长（30秒到几分钟），采用"提交任务 + 轮询结果"方式：前端提交后定期polling后端接口查询状态，后端polling ComfyUI的`/history/{prompt_id}`接口。
- 任务完成后，生成的图片下载到本地服务器，返回访问URL给前端。

---

### Q24：花型提取是什么业务场景？你们是怎么实现的？

**回答：**

纺织企业的设计工作流程：客户提供一张参考图（可能是一张生活照、装饰画），设计部门需要从中提取花型元素，再设计成能印刷的纺织花型图案。

传统方式设计师需要手工临摹，耗时几个小时到几天。我们引入了AI辅助：

1. 设计师上传参考图片。
2. 后端调用ComfyUI工作流，使用图像分割或风格提取模型，提取主要的纹理和图案元素。
3. 生成初步的花型草图，设计师在此基础上微调。
4. 再通过家居仿真工作流，把花型渲染到沙发、窗帘等家居场景，让客户看到实际效果。

这个流程把设计周期从几天缩短到几小时，打通了从"参考图"到"打样效果图"的数据壁垒，减少了跨部门沟通的来回确认。

---

## 九、高频基础问题（Java基础 + 项目相关）

---

### Q25：你简历写了"了解JUC常用并发工具类"，说几个你用过或了解的？

**回答：**

在以图搜图里用到了**并行流（parallelStream）**，底层用ForkJoinPool实现并行计算，利用多核CPU加速相似度计算。

其他了解的JUC工具：

- **ThreadPoolExecutor**：自定义线程池，向量缓存更新模块用于并发提取特征，核心参数：corePoolSize、maximumPoolSize、keepAliveTime、workQueue、RejectedExecutionHandler。
- **CompletableFuture**：异步编程，可以链式调用，比Future更强大，支持thenApply、thenCombine等操作。
- **CountDownLatch**：倒计数器，等待多个线程完成后再继续，批量特征提取时可以用来等所有任务完成。
- **ConcurrentHashMap**：线程安全的HashMap，多线程环境下用来做共享缓存。

---

### Q26：BigDecimal在项目里用在哪里？为什么不用double？

**回答：**

工作记录里的难度系数用的是`BigDecimal`类型（1.0/2.0/3.0），不用double。

**原因：** double是浮点数，有精度问题。比如`0.1 + 0.2 = 0.30000000000000004`，在比较时会出错。虽然难度系数只有1.0/2.0/3.0，直接比较不会出问题，但统计总工作量时需要累加大量的难度值，浮点误差可能积累。用BigDecimal能精确表示小数，`compareTo`方法精确比较，`add`方法精确累加，适合金融和统计类计算。

---

### Q27：项目里的事务是怎么用的？有没有遇到过事务失效的情况？

**回答：**

`create()`、`update()`、`delete()`方法上都加了`@Transactional(rollbackFor = Exception.class)`。默认Spring只对RuntimeException回滚，加上`rollbackFor = Exception.class`确保所有异常（包括受检异常）都触发回滚。

**事务可能失效的情况（体现对原理的理解）：**

1. **同类内部调用**：Spring事务基于AOP代理，如果A方法调用同类的B方法（B有@Transactional），B的事务不会生效，因为绕过了代理。
2. **方法不是public**：AOP代理只能拦截public方法，private/protected方法上的@Transactional失效。
3. **异常被catch住了**：如果方法内部catch了异常没有重新throw，事务感知不到异常，不会回滚。
4. **非Spring管理的bean**：手动new出来的对象，Spring不管理，事务不生效。

在我们项目里，特征提取调用是在事务方法里，但特征提取失败不应该回滚工作记录的保存，所以特征提取是在事务提交后（`create()`方法最后）用try-catch包裹调用，异步执行，确保不影响主事务。

---

## 十、面试开场与项目总结

---

### Q28：请你用3分钟介绍一下自己（标准开场白）

**参考回答框架：**

> 我叫刘子谦，目前就读于东华大学软件工程硕士，预计2027年毕业。本科就读于青岛科技大学软件工程专业。
>
> 在技术方面，我具备Java后端开发的完整经验，熟悉Spring Boot、MyBatis-Plus、MySQL、Redis技术栈，同时对AIGC工程化落地有实际经验，包括大模型微调、ComfyUI工作流封装和图像特征提取等方向。
>
> 实习期间，我在木林森纺织有限公司技术部担任后端开发，主要参与了两个项目：一个是**MLS工作考核系统**，面向企业设计部门的工作记录与考核管理系统，已在生产环境稳定运行；另一个是**智慧图片管理系统**，集成了以图搜图、大模型生图等AI能力，打通了设计部门的数字化工作流。
>
> 我对AI应用开发方向很感兴趣，希望能在您的公司进一步深化AI工程化能力，为业务创造实际价值。

---

### Q29：你觉得这个项目有什么可以改进的地方？

**回答（体现自我反思能力，不要只说好话）：**

有几个地方我觉得可以做得更好：

1. **向量搜索的扩展性**：目前全量扫描，随着图片增多会越来越慢。应该引入向量数据库（如Milvus），用ANN算法做近似搜索，这样可以支持百万级图片的快速检索。

2. **认证方案**：MLS考核系统用的是简单UUID Token，没有过期机制，安全性较弱。可以升级为JWT，设置合理的过期时间，并考虑refresh token机制。

3. **缺少缓存层**：系统参数配置、员工信息这类读多写少的数据，每次都查数据库，可以加Redis缓存，减轻数据库压力。

4. **测试覆盖率**：项目里缺少完整的单元测试和集成测试，依赖人工测试，有一定风险。应该用JUnit 5 + Mockito补充核心Service层的单元测试。

5. **日志与监控**：生产环境缺少APM监控（如Prometheus + Grafana），只有日志文件，问题定位效率较低。

---

## 附录：核心技术关键词速记

| 技术点 | 关键词 | 对应项目场景 |
|-------|-------|------------|
| MyBatis-Plus | BaseMapper、Wrapper、selectBatchIds | CRUD + N+1优化 |
| Spring事务 | @Transactional、rollbackFor、AOP代理 | 工作记录CRUD |
| 权限控制 | HandlerInterceptor、ThreadLocal、remove() | 用户上下文传递 |
| 以图搜图 | 余弦相似度、VIT向量、parallelStream | 花型图片检索 |
| 异步处理 | @Async、@EnableAsync、CompletableFuture | 特征提取不阻塞主流程 |
| Docker对接 | RestTemplate、Base64 Data URI、multipart | 调用特征提取API |
| SQL优化 | 联合索引、最左前缀、分页、EXPLAIN | 月底高并发统计 |
| HikariCP | maximumPoolSize、minimumIdle、connectionTimeout | 连接池调优 |
| BLOB存储 | ByteBuffer、LITTLE_ENDIAN、float[] | 特征向量存储 |
| 全局异常 | @RestControllerAdvice、BusinessException | 统一错误处理 |

---

*文档生成时间：2026年3月16日*  
*基于项目代码与简历内容分析，适用于Java后端/AI应用开发岗位面试准备。*
