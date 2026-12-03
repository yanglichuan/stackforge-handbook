package com.stackforge.handbook.domain.handbook

internal val handbookConcepts: List<CompareConcept> = listOf(
    CompareConcept("var", "变量", "谁可以改，谁只是一个名字。"),
    CompareConcept("func", "函数", "输入、输出，以及调用看起来像什么。"),
    CompareConcept("loop", "循环", "把同一件事做三次。"),
    CompareConcept("nulls", "空值", "缺失要显式处理，还是会悄悄通过。"),
    CompareConcept("error", "错误", "解析失败时，值去了哪里。"),
    CompareConcept("list", "列表", "把一组数变成另一组数。")
)

internal val handbookSnippets: List<CodeSnippet> = listOf(
    CodeSnippet("var", "kotlin", "val name = \"Ada\"\nvar retries = 3\nretries += 1"),
    CodeSnippet("var", "java", "final String name = \"Ada\";\nint retries = 3;\nretries += 1;"),
    CodeSnippet("var", "python", "name = \"Ada\"\nretries = 3\nretries += 1"),
    CodeSnippet("var", "javascript", "const name = \"Ada\";\nlet retries = 3;\nretries += 1;"),
    CodeSnippet("var", "typescript", "const name: string = \"Ada\";\nlet retries: number = 3;\nretries += 1;"),
    CodeSnippet("var", "go", "name := \"Ada\"\nretries := 3\nretries++"),
    CodeSnippet("var", "rust", "let name = \"Ada\";\nlet mut retries = 3;\nretries += 1;"),
    CodeSnippet("var", "swift", "let name = \"Ada\"\nvar retries = 3\nretries += 1"),

    CodeSnippet("func", "kotlin", "fun greet(name: String) = \"你好，\$name\""),
    CodeSnippet("func", "java", "String greet(String name) {\n    return \"你好，\" + name;\n}"),
    CodeSnippet("func", "python", "def greet(name: str) -> str:\n    return f\"你好，{name}\""),
    CodeSnippet("func", "javascript", "const greet = (name) => `你好，\${name}`;"),
    CodeSnippet("func", "typescript", "const greet = (name: string): string => `你好，\${name}`;"),
    CodeSnippet("func", "go", "func greet(name string) string {\n    return \"你好，\" + name\n}"),
    CodeSnippet("func", "rust", "fn greet(name: &str) -> String {\n    format!(\"你好，{name}\")\n}"),
    CodeSnippet("func", "swift", "func greet(name: String) -> String {\n    \"你好，\\(name)\"\n}"),

    CodeSnippet("loop", "kotlin", "for (i in 1..3) {\n    println(i)\n}"),
    CodeSnippet("loop", "java", "for (int i = 1; i <= 3; i++) {\n    System.out.println(i);\n}"),
    CodeSnippet("loop", "python", "for i in range(1, 4):\n    print(i)"),
    CodeSnippet("loop", "javascript", "for (let i = 1; i <= 3; i++) {\n  console.log(i);\n}"),
    CodeSnippet("loop", "typescript", "for (const i of [1, 2, 3]) {\n  console.log(i);\n}"),
    CodeSnippet("loop", "go", "for i := 1; i <= 3; i++ {\n    fmt.Println(i)\n}"),
    CodeSnippet("loop", "rust", "for i in 1..=3 {\n    println!(\"{i}\");\n}"),
    CodeSnippet("loop", "swift", "for i in 1...3 {\n    print(i)\n}"),

    CodeSnippet("nulls", "kotlin", "val title: String? = null\nval length = title?.length ?: 0"),
    CodeSnippet("nulls", "java", "String title = null;\nint length = title == null ? 0 : title.length();"),
    CodeSnippet("nulls", "python", "title = None\nlength = len(title) if title else 0"),
    CodeSnippet("nulls", "javascript", "const title = null;\nconst length = title?.length ?? 0;"),
    CodeSnippet("nulls", "typescript", "const title: string | null = null;\nconst length = title?.length ?? 0;"),
    CodeSnippet("nulls", "go", "var title *string\nlength := 0\nif title != nil {\n    length = len(*title)\n}"),
    CodeSnippet("nulls", "rust", "let title: Option<&str> = None;\nlet length = title.map(|s| s.len()).unwrap_or(0);"),
    CodeSnippet("nulls", "swift", "let title: String? = nil\nlet length = title?.count ?? 0"),

    CodeSnippet("error", "kotlin", "val parsed = text.toIntOrNull() ?: -1"),
    CodeSnippet("error", "java", "int parsed;\ntry {\n    parsed = Integer.parseInt(text);\n} catch (NumberFormatException error) {\n    parsed = -1;\n}"),
    CodeSnippet("error", "python", "try:\n    parsed = int(text)\nexcept ValueError:\n    parsed = -1"),
    CodeSnippet("error", "javascript", "const value = Number(text);\nconst parsed = Number.isFinite(value) ? value : -1;"),
    CodeSnippet("error", "typescript", "const value = Number(text);\nconst parsed: number = Number.isFinite(value) ? value : -1;"),
    CodeSnippet("error", "go", "parsed, err := strconv.Atoi(text)\nif err != nil {\n    parsed = -1\n}"),
    CodeSnippet("error", "rust", "let parsed: i32 = text.parse().unwrap_or(-1);"),
    CodeSnippet("error", "swift", "let parsed = Int(text) ?? -1"),

    CodeSnippet("list", "kotlin", "val scores = listOf(3, 1, 4)\nval doubled = scores.map { it * 2 }"),
    CodeSnippet("list", "java", "List<Integer> scores = List.of(3, 1, 4);\nList<Integer> doubled = scores.stream()\n    .map(score -> score * 2)\n    .toList();"),
    CodeSnippet("list", "python", "scores = [3, 1, 4]\ndoubled = [score * 2 for score in scores]"),
    CodeSnippet("list", "javascript", "const scores = [3, 1, 4];\nconst doubled = scores.map((score) => score * 2);"),
    CodeSnippet("list", "typescript", "const scores: number[] = [3, 1, 4];\nconst doubled = scores.map((score) => score * 2);"),
    CodeSnippet("list", "go", "scores := []int{3, 1, 4}\ndoubled := make([]int, 0, len(scores))\nfor _, score := range scores {\n    doubled = append(doubled, score*2)\n}"),
    CodeSnippet("list", "rust", "let scores = vec![3, 1, 4];\nlet doubled: Vec<_> = scores.iter().map(|score| score * 2).collect();"),
    CodeSnippet("list", "swift", "let scores = [3, 1, 4]\nlet doubled = scores.map { \$0 * 2 }")
)

internal val handbookQuestions: List<QuizQuestion> = listOf(
    QuizQuestion(
        id = "q-val",
        prompt = "Kotlin 里 val 声明的变量，下面哪件事做不到？",
        choices = listOf("读取它的值", "在声明时赋初值", "再次把它指向另一个值", "把它传给函数"),
        answerIndex = 2,
        explain = "val 不能重新赋值。对象内部如果本来就可变，字段仍可能被修改。"
    ),
    QuizQuestion(
        id = "q-const",
        prompt = "JavaScript 里 const user = { name: \"Ada\" } 之后，哪句是合法的？",
        choices = listOf("user = { name: \"Grace\" }", "user.name = \"Grace\"", "const user = \"Grace\"", "user = null"),
        answerIndex = 1,
        explain = "const 锁住的是绑定。对象属性仍然可以改，除非对象本身被冻结。"
    ),
    QuizQuestion(
        id = "q-http",
        prompt = "只想修改用户的昵称，更贴切的 HTTP 语义是？",
        choices = listOf("GET 再带上新昵称", "PUT 替换整个用户资源", "PATCH 提交局部变更", "DELETE 后重新 POST"),
        answerIndex = 2,
        explain = "PUT 通常表示替换整份资源。PATCH 表示按约定修改其中一部分。"
    ),
    QuizQuestion(
        id = "q-status",
        prompt = "请求已经带了身份，但这名用户不能删除该资源。更准确的状态码是？",
        choices = listOf("200", "401", "403", "404 永远用来隐藏"),
        answerIndex = 2,
        explain = "401 表示未认证或认证失败。403 表示已经知道是谁，但这一步没有权限。"
    ),
    QuizQuestion(
        id = "q-index",
        prompt = "给一列加上数据库索引，最直接的代价是？",
        choices = listOf("查询一定变慢", "写入要维护额外结构", "表不能再事务", "只能服务单线程"),
        answerIndex = 1,
        explain = "索引用空间和写入成本换查找速度。它不是免费的读优化。"
    ),
    QuizQuestion(
        id = "q-nplus",
        prompt = "什么情况最像 N+1 查询？",
        choices = listOf(
            "一条 SQL 里连接了两张表",
            "先查 100 条订单，再为每条单独查用户",
            "给查询加了 LIMIT",
            "用事务包住一次写入"
        ),
        answerIndex = 1,
        explain = "循环里逐条访问关联数据，会把一次提问变成很多次往返。"
    ),
    QuizQuestion(
        id = "q-go",
        prompt = "Go 里处理可预期失败的惯用方式是？",
        choices = listOf("所有业务失败都 panic", "返回 error 并在调用点处理", "用全局变量记最后一次错误", "只把错误打印出来然后继续"),
        answerIndex = 1,
        explain = "error 是返回值的一部分。panic 留给程序无法继续的缺陷。"
    ),
    QuizQuestion(
        id = "q-rust",
        prompt = "Rust 所有权规则最核心的限制是？",
        choices = listOf("每个值默认可以有很多所有者", "每个值同一时刻有一个所有者", "变量都必须是全局的", "引用不能出现在函数参数里"),
        answerIndex = 1,
        explain = "所有者负责释放。借用可以临时使用，但不能打破这个归属。"
    ),
    QuizQuestion(
        id = "q-idem",
        prompt = "下面哪个方法按 HTTP 语义应当是幂等的？",
        choices = listOf("POST 创建订单", "GET 读取语言", "每次都新建资源的自定义动作", "没有约定的表单提交"),
        answerIndex = 1,
        explain = "同样的 GET 再发一次，不该再产生一次新的业务副作用。"
    ),
    QuizQuestion(
        id = "q-jwt",
        prompt = "只把 JWT 放在客户端、服务端不留状态时，过期前单独作废一枚令牌会怎样？",
        choices = listOf("删掉客户端本地文件就等于服务端作废", "服务端天然知道每一枚令牌", "需要额外的黑名单或缩短寿命", "改一个数据库字段就会自动失效"),
        answerIndex = 2,
        explain = "自包含令牌在签名有效期内都会被接受，除非服务端额外记录已吊销的标识。"
    ),
    QuizQuestion(
        id = "q-flex",
        prompt = "CSS flex 容器首先决定的是？",
        choices = listOf("子元素在主轴上如何分配", "数据库连接池大小", "JavaScript 的 this", "图片的压缩格式"),
        answerIndex = 0,
        explain = "flex 先有一条主轴。方向、对齐和剩余空间都沿着这条轴理解。"
    ),
    QuizQuestion(
        id = "q-sql",
        prompt = "SELECT * 在作为对外接口时最大的问题是？",
        choices = listOf("数据库拒绝执行", "表结构一变，调用方收到的形状就跟着变", "不能使用 WHERE", "只能返回一行"),
        answerIndex = 1,
        explain = "接口要的是稳定字段。显式列出列，表里新增的内部字段才不会漏出去。"
    )
)

internal val handbookRecipes: List<StackRecipe> = listOf(
    StackRecipe(
        id = "community",
        scene = "内容社区",
        pitch = "读多写少，先把内容和权限的边界写清。",
        client = "TypeScript 网页",
        server = "Kotlin 或 Java API",
        data = "PostgreSQL + 对象存储",
        delivery = "容器，迁移和媒体上传分开",
        reasons = listOf(
            "帖子、评论和权限是关系数据，事务比临时缓存重要。",
            "图片和视频离开数据库，只在库里留地址和校验信息。",
            "类型清楚的 API 让网页和以后的客户端共用同一份契约。"
        )
    ),
    StackRecipe(
        id = "realtime",
        scene = "实时协作",
        pitch = "连接数比单次请求更值得优先考虑。",
        client = "TypeScript",
        server = "Elixir 通道或 Go 长连接",
        data = "PostgreSQL 存事实，内存里只放在线状态",
        delivery = "可水平扩展的连接节点，文档落库",
        reasons = listOf(
            "在线光标和房间状态可以丢，文档正文不能丢。",
            "轻量进程或简单协程模型比一个巨大的请求线程更合适。",
            "冲突要有规则：后写覆盖、操作变换或按字段合并，先选一种。"
        )
    ),
    StackRecipe(
        id = "dashboard",
        scene = "数据看板",
        pitch = "先问得清问题，再谈刷新频率。",
        client = "TypeScript 图表",
        server = "Python 查询服务",
        data = "PostgreSQL，重报表再加只读副本",
        delivery = "定时汇总，而不是每个人打开都扫全表",
        reasons = listOf(
            "探索用的查询和产品上的固定图表要分开。",
            "聚合结果可以提前算好，打开页面只读小表。",
            "Python 适合把统计逻辑写清楚，不适合把原始大表搬到浏览器。"
        )
    ),
    StackRecipe(
        id = "mobile",
        scene = "移动产品",
        pitch = "界面可以离线打开，事实仍然有一个主人。",
        client = "Kotlin 与 Swift，或一套 Flutter",
        server = "Go 或 Kotlin API",
        data = "PostgreSQL，客户端只缓存视图",
        delivery = "同一个构建进测试和生产，配置外置",
        reasons = listOf(
            "手机会没网、会被系统杀掉，所以屏幕不能当数据库。",
            "服务端继续拥有权限和最终数据，客户端缓存要能过期。",
            "人少时先做一套 API，而不是每个端各写一套业务。"
        )
    ),
    StackRecipe(
        id = "internal",
        scene = "内部工具",
        pitch = "两人团队把流程跑通，比引入第五种运行时重要。",
        client = "现成后台或很薄的网页",
        server = "一门团队已经会的语言",
        data = "PostgreSQL，量小也可以先用 SQLite",
        delivery = "一台机器、一份备份、一套日志",
        reasons = listOf(
            "使用者是同事，权限和审计比动画重要。",
            "能用数据库约束守住的规则，就不要先写微服务。",
            "部署步骤要短到来得及写进 README。"
        )
    ),
    StackRecipe(
        id = "gateway",
        scene = "流量入口",
        pitch = "把超时、重试和鉴权收在门口。",
        client = "不直接暴露内部服务",
        server = "Go 网关，热点路径再考虑 Rust",
        data = "Redis 放短命状态，PostgreSQL 放长期事实",
        delivery = "限流、请求 id 和可回滚的路由规则",
        reasons = listOf(
            "内部服务不该各自实现一套鉴权和限流。",
            "缓存有失效时间。不能重建的数据不放进只活在内存里的地方。",
            "路由切换要能撤回，不靠一次全量发布碰运气。"
        )
    )
)

internal val handbookTerms: List<GlossaryTerm> = listOf(
    GlossaryTerm("API", "契约", "一段程序提供给另一段程序的稳定用法，包括路径、字段、错误和副作用。"),
    GlossaryTerm("REST", "契约", "用资源名词和 HTTP 方法表达读写。它是一种约束，不是「返回 JSON」的同义词。"),
    GlossaryTerm("GraphQL", "契约", "客户端按字段要数据。灵活的查询也要把权限和复杂度限制写在服务端。"),
    GlossaryTerm("JWT", "身份", "自包含的签名令牌。服务端不必存会话，也就不能在过期前轻易单独作废。"),
    GlossaryTerm("OAuth", "身份", "让用户授权第三个应用访问资源的协议。登录和授权范围是两件事。"),
    GlossaryTerm("事务", "数据", "一组写入要么全部留下，要么全部不留下。业务约束常常靠它守住。"),
    GlossaryTerm("索引", "数据", "按查找条件准备的额外结构。读更快，写入和存储更贵。"),
    GlossaryTerm("迁移", "数据", "有顺序地改变数据结构。生产上要能分步执行，也能在中间停住。"),
    GlossaryTerm("缓存", "性能", "把贵的结果暂存起来。必须知道它什么时候过期，以及失效后能不能重算。"),
    GlossaryTerm("CDN", "交付", "把静态内容放到离使用者更近的节点。它不负责你的事务和权限。"),
    GlossaryTerm("幂等", "契约", "同样的请求再执行一次，不产生新的业务结果。网络重试依赖这件事。"),
    GlossaryTerm("延迟", "性能", "完成一次操作要等多少时间。长连接和接口体验首先看它。"),
    GlossaryTerm("吞吐", "性能", "单位时间能完成多少操作。它高不代表每一次都快。"),
    GlossaryTerm("竞态", "正确性", "结果取决于两件事谁先发生。共享可变状态和重复提交都会遇上。"),
    GlossaryTerm("CORS", "Web", "浏览器限制网页访问另一个源的规则。它不是服务端的身份认证。"),
    GlossaryTerm("Webhook", "契约", "事件发生后，由服务端主动调用你留下的地址。接收方要验证签名并容忍重放。"),
    GlossaryTerm("容器", "交付", "把程序和它的运行依赖包成一份可搬迁的镜像。配置和数据仍然在外面。"),
    GlossaryTerm("CI", "交付", "每次变更都自动构建和测试。它负责拦住已知问题，不负责替你设计撤回。"),
    GlossaryTerm("Schema", "数据", "数据允许长成什么样。数据库约束和接口类型都是 schema 的不同面孔。"),
    GlossaryTerm("观测", "交付", "用日志、指标和追踪回答一次请求发生了什么，以及整体有没有变坏。")
)

internal val handbookTips: List<String> = listOf(
    "同一件事实只留一份。第二份副本出现时，先决定谁是主人。",
    "错误信息要让调用方知道下一步：改输入、重试，还是停下来。",
    "先写能失败的测试，再让实现变绿。手册里的边界也是这样长出来的。",
    "名字要按业务说。userList2 和 pendingUsers 差的不是长度，是能不能被读懂。",
    "超时是设计的一部分。没有超时的远程调用，会变成没有上限的等待。",
    "能用约束守住的规则就放进数据库，别只写在界面的 if 里。",
    "发布前问一句：坏了之后第一步是关开关、回滚，还是修数据。",
    "读代码先看数据怎么流动，再看框架把函数放在了哪个文件夹。"
)
