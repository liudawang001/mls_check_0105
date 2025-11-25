<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>车间日报管理系统</title>
    <!-- 引入 Vue 3 -->
    <script src="https://unpkg.com/vue@3/dist/vue.global.js"></script>
    <!-- 引入 Tailwind CSS -->
    <script src="https://cdn.tailwindcss.com"></script>
    <!-- 引入 FontAwesome 图标 -->
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css" rel="stylesheet">
    
    <style>
        /* 自定义滚动条 */
        ::-webkit-scrollbar { width: 6px; height: 6px; }
        ::-webkit-scrollbar-track { background: #f1f1f1; }
        ::-webkit-scrollbar-thumb { background: #cbd5e1; border-radius: 3px; }
        ::-webkit-scrollbar-thumb:hover { background: #94a3b8; }
        [v-cloak] { display: none; }
        
        /* 动画类 */
        .fade-enter-active, .fade-leave-active { transition: opacity 0.2s ease; }
        .fade-enter-from, .fade-leave-to { opacity: 0; }
        
        /* 表格展开动画 */
        .expand-enter-active, .expand-leave-active { transition: all 0.3s ease; max-height: 1000px; opacity: 1; }
        .expand-enter-from, .expand-leave-to { max-height: 0; opacity: 0; overflow: hidden; }
    </style>
</head>
<body class="bg-gray-50 text-gray-800 font-sans h-screen overflow-hidden">

<div id="app" v-cloak class="flex h-full">

    <!-- 左侧侧边栏 -->
    <aside class="w-64 bg-white border-r border-gray-200 flex flex-col shadow-sm z-20">
        <div class="p-6 border-b border-gray-100 flex items-center gap-3">
            <div class="w-8 h-8 bg-blue-600 rounded-lg flex items-center justify-center text-white shadow-blue-200 shadow-lg">
                <i class="fas fa-industry"></i>
            </div>
            <h1 class="text-lg font-bold text-gray-800 tracking-tight">车间管理系统</h1>
        </div>

        <!-- 导航菜单 -->
        <div class="p-4 space-y-1">
            <h2 class="text-xs font-semibold text-gray-400 uppercase tracking-wider mb-2 px-3">功能导航</h2>
            <button @click="currentView = 'daily'" 
                :class="['w-full flex items-center gap-3 p-3 rounded-xl transition-all font-medium text-sm', 
                         currentView === 'daily' ? 'bg-blue-50 text-blue-700 shadow-sm' : 'text-gray-600 hover:bg-gray-50']">
                <i class="fas fa-calendar-check w-5 text-center"></i> 日报审核
            </button>
            <button @click="currentView = 'stats'" 
                :class="['w-full flex items-center gap-3 p-3 rounded-xl transition-all font-medium text-sm', 
                         currentView === 'stats' ? 'bg-blue-50 text-blue-700 shadow-sm' : 'text-gray-600 hover:bg-gray-50']">
                <i class="fas fa-chart-line w-5 text-center"></i> 工时统计
            </button>
        </div>

        <!-- 仅在日报视图显示员工快速切换列表 -->
        <div v-if="currentView === 'daily'" class="p-4 flex-1 overflow-hidden flex flex-col">
            <h2 class="text-xs font-semibold text-gray-400 uppercase tracking-wider mb-3 px-3">员工列表</h2>
            <div class="space-y-1 overflow-y-auto flex-1 pr-1">
                <button 
                    v-for="emp in employees" 
                    :key="emp.id"
                    @click="currentEmployeeId = emp.id"
                    :class="['w-full flex items-center gap-3 p-2.5 rounded-lg transition-all duration-200 group', 
                             currentEmployeeId === emp.id ? 'bg-gray-100 text-gray-900 font-medium' : 'hover:bg-gray-50 text-gray-500']"
                >
                    <img :src="emp.avatar" class="w-8 h-8 rounded-full object-cover border border-gray-200" alt="avatar">
                    <span class="flex-1 text-left text-sm">{{ emp.name }}</span>
                    <i v-if="currentEmployeeId === emp.id" class="fas fa-check text-blue-600 text-xs"></i>
                </button>
            </div>
        </div>
    </aside>

    <!-- 右侧主要内容区 -->
    <main class="flex-1 flex flex-col h-full overflow-hidden relative bg-gray-50/50">
        
        <!-- === 视图 1: 日报审核 === -->
        <template v-if="currentView === 'daily'">
            <!-- 顶部工具栏 -->
            <header class="bg-white border-b border-gray-200 p-4 px-8 flex justify-between items-center shadow-sm z-10 sticky top-0">
                <div>
                    <h2 class="text-xl font-bold text-gray-800 flex items-center gap-2">
                        <span>{{ currentEmployee?.name }}</span>
                        <span class="text-sm font-normal text-gray-400 bg-gray-100 px-2 py-0.5 rounded-full">{{ currentEmployee?.position }}</span>
                    </h2>
                    <p class="text-sm text-gray-500 mt-0.5">每日工作进度与质量反馈</p>
                </div>

                <!-- 日期选择器 -->
                <div class="flex items-center bg-white border border-gray-200 rounded-lg p-1 shadow-sm">
                    <button @click="changeDate(-1)" class="w-8 h-8 flex items-center justify-center text-gray-500 hover:bg-gray-50 hover:text-blue-600 rounded transition">
                        <i class="fas fa-chevron-left text-xs"></i>
                    </button>
                    <input 
                        type="date" 
                        v-model="selectedDate"
                        class="bg-transparent border-none text-sm font-medium text-gray-700 px-3 focus:ring-0 cursor-pointer outline-none font-mono"
                    >
                    <button @click="changeDate(1)" class="w-8 h-8 flex items-center justify-center text-gray-500 hover:bg-gray-50 hover:text-blue-600 rounded transition">
                        <i class="fas fa-chevron-right text-xs"></i>
                    </button>
                </div>
            </header>

            <!-- 内容滚动区 -->
            <div class="flex-1 overflow-y-auto p-8">
                <div v-if="filteredReports.length > 0" class="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-6 pb-20">
                    <!-- 引用组件：任务卡片 (复用逻辑) -->
                    <report-card 
                        v-for="report in filteredReports" 
                        :key="report.id" 
                        :report="report"
                        @preview="previewImage"
                    ></report-card>
                </div>

                <!-- 空状态 -->
                <div v-else class="h-full flex flex-col items-center justify-center text-gray-400 mt-[-50px]">
                    <div class="w-24 h-24 bg-gray-100 rounded-full flex items-center justify-center mb-4 text-3xl">
                        <i class="fas fa-inbox text-gray-300"></i>
                    </div>
                    <p class="text-lg font-medium text-gray-500">该日期无上传记录</p>
                </div>
            </div>
        </template>

        <!-- === 视图 2: 工时统计 === -->
        <template v-if="currentView === 'stats'">
            <header class="bg-white border-b border-gray-200 p-4 px-8 flex justify-between items-center shadow-sm z-10 sticky top-0">
                <div>
                    <h2 class="text-xl font-bold text-gray-800">工时与绩效统计</h2>
                    <p class="text-sm text-gray-500 mt-0.5">查看团队在该时间段内的任务产出概况</p>
                </div>
                
                <!-- 时间范围选择 -->
                <div class="flex items-center gap-2 text-sm">
                    <span class="text-gray-500">统计范围:</span>
                    <div class="flex items-center bg-white border border-gray-200 rounded-lg p-1 shadow-sm">
                        <input type="date" v-model="statsStartDate" class="border-none text-gray-700 px-2 focus:ring-0 text-sm font-mono outline-none">
                        <span class="text-gray-400 px-1">至</span>
                        <input type="date" v-model="statsEndDate" class="border-none text-gray-700 px-2 focus:ring-0 text-sm font-mono outline-none">
                    </div>
                    <button @click="resetStatsDate" class="ml-2 text-blue-600 hover:text-blue-700 font-medium px-2">
                        近30天
                    </button>
                </div>
            </header>

            <div class="flex-1 overflow-y-auto p-8 bg-gray-50">
                <!-- 统计卡片容器 -->
                <div class="bg-white rounded-xl shadow-sm border border-gray-200 overflow-hidden">
                    <!-- 表头 -->
                    <div class="grid grid-cols-12 gap-4 p-4 border-b border-gray-100 bg-gray-50/50 text-xs font-semibold text-gray-500 uppercase tracking-wider items-center">
                        <div class="col-span-3 pl-4">员工信息</div>
                        <div class="col-span-2 text-center">总任务数</div>
                        <div class="col-span-4 grid grid-cols-3 text-center">
                            <span>难度 1.0</span>
                            <span>难度 2.0</span>
                            <span>难度 3.0</span>
                        </div>
                        <div class="col-span-2 text-center">
                            总工作量 
                            <i class="fas fa-info-circle ml-1 text-gray-300" title="难度 × 数量的总和"></i>
                        </div>
                        <div class="col-span-1 text-center">详情</div>
                    </div>

                    <!-- 员工列表循环 -->
                    <div v-for="stat in computedStats" :key="stat.empId" class="border-b border-gray-100 last:border-0">
                        <!-- 统计行 -->
                        <div class="grid grid-cols-12 gap-4 p-4 items-center hover:bg-blue-50/30 transition-colors cursor-pointer" @click="toggleExpand(stat.empId)">
                            <!-- 员工信息 -->
                            <div class="col-span-3 flex items-center gap-3 pl-4">
                                <img :src="stat.avatar" class="w-10 h-10 rounded-full border border-gray-200">
                                <div>
                                    <div class="font-medium text-gray-800">{{ stat.name }}</div>
                                    <div class="text-xs text-gray-500">{{ stat.position }}</div>
                                </div>
                            </div>

                            <!-- 总任务 -->
                            <div class="col-span-2 text-center">
                                <span class="text-lg font-bold text-gray-700">{{ stat.totalTasks }}</span>
                                <span class="text-xs text-gray-400 ml-1">个</span>
                            </div>

                            <!-- 难度分布 -->
                            <div class="col-span-4 grid grid-cols-3 gap-2 text-center">
                                <div class="bg-emerald-50 text-emerald-600 rounded py-1 text-sm font-medium border border-emerald-100">
                                    {{ stat.diff1 }}
                                </div>
                                <div class="bg-orange-50 text-orange-600 rounded py-1 text-sm font-medium border border-orange-100">
                                    {{ stat.diff2 }}
                                </div>
                                <div class="bg-red-50 text-red-600 rounded py-1 text-sm font-medium border border-red-100">
                                    {{ stat.diff3 }}
                                </div>
                            </div>

                            <!-- 总工作量 -->
                            <div class="col-span-2 text-center">
                                <div class="inline-block px-3 py-1 bg-blue-100 text-blue-700 rounded-full font-bold text-sm">
                                    {{ stat.workLoad.toFixed(1) }}
                                </div>
                            </div>

                            <!-- 展开按钮 -->
                            <div class="col-span-1 text-center">
                                <button class="w-8 h-8 rounded-full hover:bg-gray-200 flex items-center justify-center transition-transform duration-300"
                                        :class="{'rotate-180': expandedRows.includes(stat.empId)}">
                                    <i class="fas fa-chevron-down text-gray-400"></i>
                                </button>
                            </div>
                        </div>

                        <!-- 展开详情区域 -->
                        <div v-if="expandedRows.includes(stat.empId)" class="bg-gray-50 border-t border-gray-100 p-6 inner-shadow">
                            <div class="flex justify-between items-center mb-4">
                                <h4 class="font-bold text-gray-700 text-sm flex items-center gap-2">
                                    <i class="fas fa-list-ul text-blue-500"></i> 
                                    任务明细列表 ({{ stat.startDate }} ~ {{ stat.endDate }})
                                </h4>
                            </div>
                            
                            <div v-if="stat.details.length > 0" class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4">
                                <!-- 复用任务卡片 -->
                                <report-card 
                                    v-for="report in stat.details" 
                                    :key="report.id" 
                                    :report="report"
                                    :simple-mode="true"
                                    @preview="previewImage"
                                ></report-card>
                            </div>
                            <div v-else class="text-center py-8 text-gray-400 text-sm">
                                此时间段无详细记录
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </template>
    </main>

    <!-- 图片预览模态框 -->
    <transition name="fade">
        <div v-if="previewUrl" class="fixed inset-0 z-50 flex items-center justify-center bg-black/90 backdrop-blur-sm p-4" @click="closePreview">
            <button class="absolute top-6 right-6 text-white/70 hover:text-white text-3xl transition">
                <i class="fas fa-times"></i>
            </button>
            <img :src="previewUrl" class="max-w-full max-h-full rounded shadow-2xl" @click.stop>
        </div>
    </transition>

</div>

<script>
    const { createApp, ref, computed, onMounted } = Vue;

    // --- 任务卡片子组件 (提取出来以便复用) ---
    const ReportCard = {
        props: ['report', 'simpleMode'],
        template: `
        <div class="group bg-white rounded-xl border border-gray-200 shadow-sm hover:shadow-md transition-all duration-300 overflow-hidden flex flex-col h-full">
            <!-- 图片区 -->
            <div class="relative bg-gray-100 overflow-hidden cursor-zoom-in" 
                 :class="simpleMode ? 'h-32' : 'h-48'"
                 @click="$emit('preview', report.imageUrl)">
                <template v-if="report.imageUrl">
                    <img :src="report.imageUrl" class="w-full h-full object-cover transform group-hover:scale-105 transition-transform duration-500">
                    <div class="absolute inset-0 bg-black/0 group-hover:bg-black/10 transition-colors"></div>
                </template>
                <template v-else>
                    <div class="w-full h-full flex flex-col items-center justify-center text-gray-400 bg-gray-50">
                        <i class="fas fa-image mb-1 opacity-50" :class="simpleMode ? 'text-xl' : 'text-3xl'"></i>
                        <span class="text-[10px]" v-if="!simpleMode">无图片</span>
                    </div>
                </template>
                
                <!-- 难度 Badge -->
                <div class="absolute top-2 right-2 px-2 py-0.5 rounded text-[10px] font-bold shadow-sm backdrop-blur-md border border-white/20 text-white"
                     :class="getDifficultyColor(report.difficulty)">
                    {{ report.difficulty.toFixed(1) }}
                </div>
                
                <!-- 在统计视图显示日期 -->
                <div v-if="simpleMode" class="absolute bottom-0 left-0 right-0 bg-gradient-to-t from-black/60 to-transparent p-2 pt-4">
                    <p class="text-white text-xs font-mono">{{ report.date }}</p>
                </div>
            </div>

            <!-- 内容区 -->
            <div class="flex-1 flex flex-col" :class="simpleMode ? 'p-3 text-xs' : 'p-5'">
                <div class="flex flex-wrap gap-1.5 mb-2">
                    <span class="px-1.5 py-0.5 rounded text-[10px] font-medium bg-blue-50 text-blue-600 border border-blue-100">{{ report.type }}</span>
                    <span class="px-1.5 py-0.5 rounded text-[10px] font-medium bg-purple-50 text-purple-600 border border-purple-100">{{ report.craft }}</span>
                </div>

                <div class="grid grid-cols-2 gap-y-1 gap-x-2 mb-2 text-gray-600">
                    <div class="truncate" title="客户"><span class="text-gray-400 scale-90 origin-left inline-block">客:</span> {{ report.customer }}</div>
                    <div class="truncate" title="理单"><span class="text-gray-400 scale-90 origin-left inline-block">理:</span> {{ report.merchandiser }}</div>
                </div>

                <div class="mt-auto pt-2 border-t border-gray-100">
                    <p class="text-gray-500 leading-relaxed break-words" :class="simpleMode ? 'line-clamp-2' : ''">
                        {{ report.note || '无说明' }}
                    </p>
                </div>
            </div>
        </div>
        `,
        setup() {
            const getDifficultyColor = (diff) => {
                if (diff >= 3.0) return 'bg-red-500';
                if (diff >= 2.0) return 'bg-orange-400';
                return 'bg-emerald-500';
            };
            return { getDifficultyColor };
        }
    };

    createApp({
        components: { ReportCard },
        setup() {
            // === 状态定义 ===
            const currentView = ref('daily'); // 'daily' | 'stats'
            const currentEmployeeId = ref(1);
            
            // 日报视图状态
            const selectedDate = ref('');
            
            // 统计视图状态
            const statsStartDate = ref('');
            const statsEndDate = ref('');
            const expandedRows = ref([]); // 存储展开的员工ID
            
            const previewUrl = ref(null);

            // === 模拟数据 ===
            const employees = ref([
                { id: 1, name: "张三", position: "高级技工", avatar: "https://api.dicebear.com/7.x/avataaars/svg?seed=Felix" },
                { id: 2, name: "李四", position: "质检员", avatar: "https://api.dicebear.com/7.x/avataaars/svg?seed=Aneka" },
                { id: 3, name: "王五", position: "车间组长", avatar: "https://api.dicebear.com/7.x/avataaars/svg?seed=Bob" },
                { id: 4, name: "赵六", position: "实习生", avatar: "https://api.dicebear.com/7.x/avataaars/svg?seed=Jack" }
            ]);

            // 初始生成30天的模拟数据
            const reports = ref([]);

            const generateMockData = () => {
                const types = ['样衣制作', '大货生产', '设备维护', '面料质检', '返修处理'];
                const customers = ['Nike', 'Adidas', 'Uniqlo', 'Lululemon', 'Zara', '内部'];
                const merchandisers = ['刘经理', '王主管', '陈专员', '李组长'];
                const crafts = ['无缝压胶', '平车缝纫', '锁边', '烫画', '裁剪'];
                const notes = ['进度正常。', '面料有点难处理。', '机器偶尔卡顿。', '加急订单。', '等待辅料。'];
                const images = [
                    'https://images.unsplash.com/photo-1591085686350-798c0f9faa7f?q=80&w=400',
                    'https://images.unsplash.com/photo-1565610242222-185902c64026?q=80&w=400',
                    'https://images.unsplash.com/photo-1605218457237-709774646011?q=80&w=400',
                    null // 也有可能没图
                ];

                const mockData = [];
                const today = new Date();
                
                // 为每个员工生成过去30天的数据
                employees.value.forEach(emp => {
                    for (let i = 0; i < 30; i++) {
                        const date = new Date(today);
                        date.setDate(date.getDate() - i);
                        const dateStr = date.toISOString().split('T')[0];

                        // 每天随机 0-3 个任务
                        const taskCount = Math.floor(Math.random() * 4);
                        
                        for (let j = 0; j < taskCount; j++) {
                            const difficulty = [1.0, 2.0, 3.0][Math.floor(Math.random() * 3)];
                            mockData.push({
                                id: Math.random().toString(36).substr(2, 9),
                                employeeId: emp.id,
                                date: dateStr,
                                imageUrl: images[Math.floor(Math.random() * images.length)],
                                difficulty: difficulty,
                                type: types[Math.floor(Math.random() * types.length)],
                                customer: customers[Math.floor(Math.random() * customers.length)],
                                merchandiser: merchandisers[Math.floor(Math.random() * merchandisers.length)],
                                craft: crafts[Math.floor(Math.random() * crafts.length)],
                                note: notes[Math.floor(Math.random() * notes.length)]
                            });
                        }
                    }
                });
                reports.value = mockData;
            };

            // === 生命周期 ===
            onMounted(() => {
                generateMockData();
                const today = new Date().toISOString().split('T')[0];
                selectedDate.value = today;
                
                // 初始化统计日期为最近7天
                const lastWeek = new Date();
                lastWeek.setDate(lastWeek.getDate() - 7);
                statsStartDate.value = lastWeek.toISOString().split('T')[0];
                statsEndDate.value = today;
            });

            // === 计算属性 ===
            const currentEmployee = computed(() => employees.value.find(e => e.id === currentEmployeeId.value));

            // 日报视图过滤
            const filteredReports = computed(() => {
                return reports.value.filter(r => 
                    r.employeeId === currentEmployeeId.value && 
                    r.date === selectedDate.value
                );
            });

            // 统计视图核心逻辑
            const computedStats = computed(() => {
                const start = new Date(statsStartDate.value).getTime();
                const end = new Date(statsEndDate.value).getTime();

                // 确保有有效日期
                if (isNaN(start) || isNaN(end)) return [];

                return employees.value.map(emp => {
                    // 1. 筛选该员工在时间范围内的所有任务
                    const empTasks = reports.value.filter(r => {
                        const taskDate = new Date(r.date).getTime();
                        return r.employeeId === emp.id && taskDate >= start && taskDate <= end;
                    }).sort((a, b) => new Date(b.date) - new Date(a.date)); // 按日期倒序

                    // 2. 统计各项指标
                    const diff1 = empTasks.filter(t => t.difficulty === 1.0).length;
                    const diff2 = empTasks.filter(t => t.difficulty === 2.0).length;
                    const diff3 = empTasks.filter(t => t.difficulty === 3.0).length;
                    
                    // 任务量 = 难度 * 个数总和 (即 sum(difficulty))
                    const workLoad = empTasks.reduce((sum, t) => sum + t.difficulty, 0);

                    return {
                        empId: emp.id,
                        name: emp.name,
                        avatar: emp.avatar,
                        position: emp.position,
                        totalTasks: empTasks.length,
                        diff1,
                        diff2,
                        diff3,
                        workLoad,
                        details: empTasks, // 用于展开详情
                        startDate: statsStartDate.value,
                        endDate: statsEndDate.value
                    };
                });
            });

            // === 方法 ===
            const changeDate = (days) => {
                const date = new Date(selectedDate.value);
                date.setDate(date.getDate() + days);
                selectedDate.value = date.toISOString().split('T')[0];
            };

            const resetStatsDate = () => {
                const today = new Date();
                const lastMonth = new Date();
                lastMonth.setDate(lastMonth.getDate() - 30);
                statsEndDate.value = today.toISOString().split('T')[0];
                statsStartDate.value = lastMonth.toISOString().split('T')[0];
            };

            const toggleExpand = (empId) => {
                const idx = expandedRows.value.indexOf(empId);
                if (idx > -1) {
                    expandedRows.value.splice(idx, 1);
                } else {
                    expandedRows.value.push(empId);
                }
            };

            const previewImage = (url) => { if(url) previewUrl.value = url; };
            const closePreview = () => { previewUrl.value = null; };

            return {
                currentView,
                selectedDate,
                currentEmployeeId,
                employees,
                currentEmployee,
                filteredReports,
                changeDate,
                previewUrl,
                previewImage,
                closePreview,
                // Stats related
                statsStartDate,
                statsEndDate,
                computedStats,
                expandedRows,
                toggleExpand,
                resetStatsDate
            };
        }
    }).mount('#app');
</script>

</body>
</html>