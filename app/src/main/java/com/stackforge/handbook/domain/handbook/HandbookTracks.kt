package com.stackforge.handbook.domain.handbook

internal val handbookTracks: List<Track> = listOf(
    Track(
        id = "web",
        title = "前端现场",
        subtitle = "结构、版面、状态",
        accentHex = 0xFF3178C6,
        lessons = listOf(
            Lesson(
                id = "web-structure",
                title = "先给页面一份结构",
                minutes = 4,
                summary = "浏览器先读语义，再谈皮肤。",
                body = "标题、按钮和表单先用对标签。读屏软件、搜索和你自己的样式都靠这份结构。视觉可以后加，语义很难从一堆 div 里补回来。",
                code = "<main>\n  <h1>全栈工坊</h1>\n  <form>\n    <label for=\"q\">找一门语言</label>\n    <input id=\"q\" name=\"q\" />\n    <button type=\"submit\">搜索</button>\n  </form>\n</main>",
                takeaway = "能用按钮、标题和标签说清的事，就不要先堆无意义容器。"
            ),
            Lesson(
                id = "web-layout",
                title = "让版面自己对齐",
                minutes = 5,
                summary = "Flex 排一条轴，Grid 排一块区域。",
                body = "先决定谁是主轴。导航、工具条和卡片行用 flex。整页的栏目用 grid。间距交给 gap，而不是给每个子元素单独写 margin。",
                code = ".cards {\n  display: grid;\n  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));\n  gap: 12px;\n}",
                takeaway = "布局规则写在父级。子元素只关心自己的内容。"
            ),
            Lesson(
                id = "web-state",
                title = "状态要有一个家",
                minutes = 5,
                summary = "界面是状态的投影，不是状态的仓库。",
                body = "一个事实只留一份：服务端数据、表单草稿、临时开关分开。DOM 里读出来的文字不要再当成第二份真相。更新状态，让界面跟着渲染。",
                code = "const [query, setQuery] = useState(\"\");\nconst visible = languages.filter((item) =>\n  item.name.toLowerCase().includes(query.toLowerCase())\n);",
                takeaway = "先问这份数据谁拥有，再决定它住在组件、仓库还是服务器。"
            )
        )
    ),
    Track(
        id = "api",
        title = "后端契约",
        subtitle = "资源、身份、失败",
        accentHex = 0xFF00ADD8,
        lessons = listOf(
            Lesson(
                id = "api-shape",
                title = "先定资源再写函数",
                minutes = 5,
                summary = "URL 是名词，动作放在方法里。",
                body = "客户端要的是一份稳定的形状：哪些字段必有，哪些可缺，什么时候返回空列表。函数名可以改，被别人调用的路径不能随便改。",
                code = "GET /languages/kotlin\n\n{\n  \"id\": \"kotlin\",\n  \"name\": \"Kotlin\",\n  \"family\": \"JVM\"\n}",
                takeaway = "把响应写成一份别人能依赖的契约，而不是今天数据库碰巧有的列。"
            ),
            Lesson(
                id = "api-auth",
                title = "认证和授权分开",
                minutes = 4,
                summary = "先确认你是谁，再决定你能做什么。",
                body = "401 表示没带上可信身份，403 表示身份已经清楚但这一步不允许。登录、刷新令牌和检查权限是三条路，混在一个 if 里以后会漏。",
                code = "if (token == null) return unauthorized();\nif (!canRead(user, language)) return forbidden();\nreturn ok(language);",
                takeaway = "每个受保护的动作都要能回答：谁在访问，访问哪一个资源。"
            ),
            Lesson(
                id = "api-errors",
                title = "错误也是接口",
                minutes = 4,
                summary = "失败要能被程序读懂。",
                body = "给错误一个稳定代码、人能读的说明，以及调用方下一步可以做什么。不要只返回一句「出错了」。校验失败和系统故障要能区分。",
                code = "{\n  \"code\": \"language_not_found\",\n  \"message\": \"没有这门语言\",\n  \"retryable\": false\n}",
                takeaway = "调用方要能根据错误决定重试、改正输入，或告诉使用者。"
            )
        )
    ),
    Track(
        id = "data",
        title = "数据层",
        subtitle = "提问、索引、迁移",
        accentHex = 0xFF336791,
        lessons = listOf(
            Lesson(
                id = "data-query",
                title = "查询是在提问",
                minutes = 4,
                summary = "先写出业务问题，再翻译成 SQL。",
                body = "「每种状态有多少订单」是一个问题，GROUP BY 是它的写法。先选行，再连接，再聚合。把过滤放进数据库，而不是把整表拉到应用里循环。",
                code = "SELECT status, COUNT(*) AS total\nFROM orders\nWHERE created_at >= DATE '2026-01-01'\nGROUP BY status;",
                takeaway = "能一次问完的问题，不要拆成一百次往返。"
            ),
            Lesson(
                id = "data-index",
                title = "索引是用空间换查找",
                minutes = 5,
                summary = "它让读更快，也会让写更贵。",
                body = "索引要贴着真实查询。最左列不匹配时，复合索引帮不上忙。写入频繁而很少按这个条件查找的列，不该为了「以后可能用」先建索引。",
                code = "CREATE INDEX orders_status_created\nON orders (status, created_at);",
                takeaway = "看慢查询的条件，再加索引。不要给每列都配一把钥匙。"
            ),
            Lesson(
                id = "data-migration",
                title = "迁移要能停在半路",
                minutes = 5,
                summary = "改表是一次发布，不是一句 ALTER。",
                body = "加列、回填、切读写、删旧列分成几步。每一步都能单独上线，也都能停住。大表回填用批次，避免锁住整张表。",
                code = "ALTER TABLE languages\nADD COLUMN family TEXT;\n\n-- 下一次发布再回填，再下一次再改成 NOT NULL",
                takeaway = "迁移脚本要假设自己会在生产上跑两次，并且可能在中间停下来。"
            )
        )
    ),
    Track(
        id = "mobile",
        title = "移动端",
        subtitle = "状态、列表、离线",
        accentHex = 0xFF7C4DFF,
        lessons = listOf(
            Lesson(
                id = "mobile-state",
                title = "状态放到需要它的那一层",
                minutes = 4,
                summary = "谁重建，谁就不要偷偷拥有事实。",
                body = "界面会旋转、会被系统杀掉、会重新进入。临时输入可以留在屏幕里，要活过这个屏幕的进度放进仓库。把状态往下传，把事件往上交。",
                code = "data class AtlasUiState(\n    val query: String = \"\",\n    val languages: List<LanguageEntry> = emptyList()\n)",
                takeaway = "屏幕负责展示和收集动作。事实放在能活过重组的地方。"
            ),
            Lesson(
                id = "mobile-list",
                title = "列表只做看得见的事",
                minutes = 4,
                summary = "稳定的 key 比提前渲染全部更重要。",
                body = "长列表按可见区域组合。key 用稳定 id，不要用会变的下标。图片、解析和重计算离开滚动的关键路径。",
                code = "items(languages, key = { it.id }) { language ->\n    LanguageCard(language)\n}",
                takeaway = "滚动时每帧要做的事越少，列表越稳。"
            ),
            Lesson(
                id = "mobile-offline",
                title = "离线是一种正常状态",
                minutes = 5,
                summary = "先显示上次的内容，再说明它有多旧。",
                body = "打开应用不该因为没网就变成空白。本地有上一份手册就先给它，同时标出同步状态。写操作进队列，恢复网络后再提交，并处理冲突。",
                code = "sealed interface SyncState {\n    data object Fresh : SyncState\n    data class Cached(val savedAt: String) : SyncState\n}",
                takeaway = "把没网设计成一条路径，而不是一个意外弹窗。"
            )
        )
    ),
    Track(
        id = "ops",
        title = "交付",
        subtitle = "配置、观察、撤回",
        accentHex = 0xFF0F9F6E,
        lessons = listOf(
            Lesson(
                id = "ops-config",
                title = "配置不属于仓库",
                minutes = 4,
                summary = "代码描述行为，环境提供秘密和地址。",
                body = "数据库地址、密钥和功能开关按环境注入。仓库里只留例子文件。同一份构建产物应该能进测试，也能进生产，差别只在配置。",
                code = "API_BASE_URL=https://api.example.com\nLOG_LEVEL=info",
                takeaway = "能换环境就不要重新编译。秘密不进 Git。"
            ),
            Lesson(
                id = "ops-observe",
                title = "没有观察的发布是盲飞",
                minutes = 4,
                summary = "日志、指标、追踪回答的是三个问题。",
                body = "日志告诉你这一次发生了什么，指标告诉你整体有没有变坏，追踪告诉你时间花在哪一跳。三者都要能用同一次请求的 id 串起来。",
                code = "{\n  \"level\": \"error\",\n  \"request_id\": \"8f3a\",\n  \"event\": \"language_not_found\",\n  \"language_id\": \"unknown\"\n}",
                takeaway = "上线前先确认：出错时你能在五分钟内找到是哪一次请求。"
            ),
            Lesson(
                id = "ops-rollback",
                title = "发布旁边永远有撤回",
                minutes = 4,
                summary = "前进的按钮和后退的按钮一起设计。",
                body = "数据库迁移如果不能马上反向，应用回滚也会被新表结构卡住。能用开关关掉的功能，就不要只靠重新部署。先在小流量上看错误率和延迟。",
                code = "if (!flags.isEnabled(\"new_atlas\")) {\n    return legacyAtlas()\n}\nreturn newAtlas()",
                takeaway = "每次发布都要能回答：坏了之后，第一步是关开关、回滚，还是修数据。"
            )
        )
    ),
    Track(
        id = "arch",
        title = "架构判断",
        subtitle = "边界、代价、删除",
        accentHex = 0xFFB86E00,
        lessons = listOf(
            Lesson(
                id = "arch-boundary",
                title = "边界比框架重要",
                minutes = 5,
                summary = "框架会换，业务事实的边界不该跟着散掉。",
                body = "语言图鉴、学习进度和界面是三块。界面可以调用进度，进度不该知道按钮长什么样。过边界的数据用自己的类型，而不是数据库行或界面状态。",
                code = "interface PreferencesRepository {\n    suspend fun markLessonRead(lessonId: String, xpReward: Int)\n}",
                takeaway = "依赖指向更稳定的那一层。界面依赖规则，规则不依赖界面。"
            ),
            Lesson(
                id = "arch-tradeoff",
                title = "每个选择都在付另一种成本",
                minutes = 4,
                summary = "没有最好的技术栈，只有适合约束的组合。",
                body = "人少就少一种运行时。要强一致就别先上最终一致。要跨端界面，就接受和系统最新 API 之间隔着一层。把人数、延迟、数据量和发布频率写下来，再选工具。",
                code = "约束：两人团队，要离线阅读\n选择：本地目录 + DataStore\n不选：再加一台要值班的服务",
                takeaway = "先写下不能让步的约束，被淘汰的选项会自己出现。"
            ),
            Lesson(
                id = "arch-delete",
                title = "能删掉的抽象就先别写",
                minutes = 4,
                summary = "第二份相似代码出现时，再考虑抽出公共部分。",
                body = "过早的基类会把无关的屏幕捆在一起。先复制一小段，等真正看见相同的变化方向，再提取函数。抽象要让调用点更清楚，而不是更短。",
                code = "fun rankFor(xp: Int): ForgeRank {\n    return ranks.last { xp >= it.floor }\n}",
                takeaway = "好的抽象减少概念。如果调用方还要记住更多规则，它就还没准备好。"
            )
        )
    )
)
