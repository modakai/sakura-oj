/*
 Navicat Premium Dump SQL

 Source Server         : 本地
 Source Server Type    : MySQL
 Source Server Version : 80404 (8.4.4)
 Source Host           : localhost:3306
 Source Schema         : sakura_oj

 Target Server Type    : MySQL
 Target Server Version : 80404 (8.4.4)
 File Encoding         : 65001

 Date: 23/05/2025 21:45:33
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for problem
-- ----------------------------
DROP TABLE IF EXISTS `problem`;
CREATE TABLE `problem`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `title` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '内容',
  `submit_num` int NOT NULL DEFAULT 0 COMMENT '提交数',
  `accepted_num` int NOT NULL DEFAULT 0 COMMENT '通过数',
  `difficulty` char(6) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'EASY' COMMENT '难度；EASY简单，MEDIUM中等，HARD困难',
  `judge_config` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '判题配置（json 对象）',
  `user_id` bigint NOT NULL COMMENT '创建用户 id',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '状态（0，未发布。1 发布）',
  `is_delete` tinyint NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '题目' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of problem
-- ----------------------------
INSERT INTO `problem` VALUES (1, '两数之和', '给定一个整数数组 `nums` 和一个整数目标值 `target`，请你在该数组中找出 **和为目标值** `target` 的那 **两个** 整数，并返回它们的数组下标。\n\n你可以假设每种输入只会对应一个答案，并且你不能使用两次相同的元素。\n\n你可以按任意顺序返回答案。\n\n---\n\n### 示例 1：\n> 输入：nums = [2,7,11,15], target = 9\n> \n> 输出：[0,1]\n> \n> 解释：因为 nums[0] + nums[1] == 9 ，返回 [0, 1] 。\n\n---\n\n### 示例 2：\n> 输入：nums = [3,2,4], target = 6\n> \n> 输出：[1,2]\n\n### 提示：\n- `2 <= nums.length <= 10⁴`\n- `-10³ <= nums[i] <= 10³`\n- `-10³ <= target <= 10³`\n- 只会存在一个有效答案\n\n---\n\n### 进阶：\n你可以想出一个时间复杂度小于 $O(n^2)$ 的算法吗？', 5, 4, 'EASY', '{\"time_limit\":2000,\"memory_limit\":265600}', 1, '2025-03-21 13:12:12', '2025-04-29 08:14:22', 1, 0);

-- ----------------------------
-- Table structure for problem_judge_case
-- ----------------------------
DROP TABLE IF EXISTS `problem_judge_case`;
CREATE TABLE `problem_judge_case`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `problem_id` bigint NOT NULL COMMENT '题目id',
  `input` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '输入用例',
  `output` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '输出用例',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_problem_id`(`problem_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '题目测试用例表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of problem_judge_case
-- ----------------------------
INSERT INTO `problem_judge_case` VALUES (10, 1, '4\n2 7 11 15\n9', '0 1');

-- ----------------------------
-- Table structure for problem_solution
-- ----------------------------
DROP TABLE IF EXISTS `problem_solution`;
CREATE TABLE `problem_solution`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `problem_id` bigint NOT NULL COMMENT '题目 id',
  `user_id` bigint NOT NULL COMMENT '提交用户',
  `title` char(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '题解标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '题解内容',
  `views` int NOT NULL DEFAULT 0 COMMENT '查看数量',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_problem_id`(`problem_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '题目题解表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of problem_solution
-- ----------------------------
INSERT INTO `problem_solution` VALUES (1, 1, 1, '测试发布题解', '## 平台简介\n\n- 本仓库为前端技术栈 [Vue3](https://v3.cn.vuejs.org) + [TS](https://www.typescriptlang.org/) + [Element Plus](https://element-plus.org/zh-CN) + [Vite](https://cn.vitejs.dev) 版本。\n- 成员项目: 基于 vben(ant-design-vue) 的前端项目 [ruoyi-plus-vben](https://gitee.com/dapppp/ruoyi-plus-vben)\n- 配套后端代码仓库地址\n- [RuoYi-Vue-Plus 5.X(注意版本号)](https://gitee.com/dromara/RuoYi-Vue-Plus)\n- [RuoYi-Cloud-Plus 2.X(注意版本号)](https://gitee.com/dromara/RuoYi-Cloud-Plus)\n\n## 前端运行\n\n```bash\n# 克隆项目\ngit clone https://gitee.com/JavaLionLi/plus-ui.git\n\n# 安装依赖\nnpm install --registry=https://registry.npmmirror.com\n\n# 启动服务\nnpm run dev\n\n# 构建生产环境\nnpm run build:prod\n\n# 前端访问地址 http://localhost:80\n```\n## 平台简介\n\n- 本仓库为前端技术栈 [Vue3](https://v3.cn.vuejs.org) + [TS](https://www.typescriptlang.org/) + [Element Plus](https://element-plus.org/zh-CN) + [Vite](https://cn.vitejs.dev) 版本。\n- 成员项目: 基于 vben(ant-design-vue) 的前端项目 [ruoyi-plus-vben](https://gitee.com/dapppp/ruoyi-plus-vben)\n- 配套后端代码仓库地址\n- [RuoYi-Vue-Plus 5.X(注意版本号)](https://gitee.com/dromara/RuoYi-Vue-Plus)\n- [RuoYi-Cloud-Plus 2.X(注意版本号)](https://gitee.com/dromara/RuoYi-Cloud-Plus)\n\n## 前端运行\n\n```bash\n# 克隆项目\ngit clone https://gitee.com/JavaLionLi/plus-ui.git\n\n# 安装依赖\nnpm install --registry=https://registry.npmmirror.com\n\n# 启动服务\nnpm run dev\n\n# 构建生产环境\nnpm run build:prod\n\n# 前端访问地址 http://localhost:80\n```\n## 平台简介\n\n- 本仓库为前端技术栈 [Vue3](https://v3.cn.vuejs.org) + [TS](https://www.typescriptlang.org/) + [Element Plus](https://element-plus.org/zh-CN) + [Vite](https://cn.vitejs.dev) 版本。\n- 成员项目: 基于 vben(ant-design-vue) 的前端项目 [ruoyi-plus-vben](https://gitee.com/dapppp/ruoyi-plus-vben)\n- 配套后端代码仓库地址\n- [RuoYi-Vue-Plus 5.X(注意版本号)](https://gitee.com/dromara/RuoYi-Vue-Plus)\n- [RuoYi-Cloud-Plus 2.X(注意版本号)](https://gitee.com/dromara/RuoYi-Cloud-Plus)\n\n## 前端运行\n\n```bash\n# 克隆项目\ngit clone https://gitee.com/JavaLionLi/plus-ui.git\n\n# 安装依赖\nnpm install --registry=https://registry.npmmirror.com\n\n# 启动服务\nnpm run dev\n\n# 构建生产环境\nnpm run build:prod\n\n# 前端访问地址 http://localhost:80\n```\n## 平台简介\n\n- 本仓库为前端技术栈 [Vue3](https://v3.cn.vuejs.org) + [TS](https://www.typescriptlang.org/) + [Element Plus](https://element-plus.org/zh-CN) + [Vite](https://cn.vitejs.dev) 版本。\n- 成员项目: 基于 vben(ant-design-vue) 的前端项目 [ruoyi-plus-vben](https://gitee.com/dapppp/ruoyi-plus-vben)\n- 配套后端代码仓库地址\n- [RuoYi-Vue-Plus 5.X(注意版本号)](https://gitee.com/dromara/RuoYi-Vue-Plus)\n- [RuoYi-Cloud-Plus 2.X(注意版本号)](https://gitee.com/dromara/RuoYi-Cloud-Plus)\n\n## 前端运行\n\n```bash\n# 克隆项目\ngit clone https://gitee.com/JavaLionLi/plus-ui.git\n\n# 安装依赖\nnpm install --registry=https://registry.npmmirror.com\n\n# 启动服务\nnpm run dev\n\n# 构建生产环境\nnpm run build:prod\n\n# 前端访问地址 http://localhost:80\n```\n## 平台简介\n\n- 本仓库为前端技术栈 [Vue3](https://v3.cn.vuejs.org) + [TS](https://www.typescriptlang.org/) + [Element Plus](https://element-plus.org/zh-CN) + [Vite](https://cn.vitejs.dev) 版本。\n- 成员项目: 基于 vben(ant-design-vue) 的前端项目 [ruoyi-plus-vben](https://gitee.com/dapppp/ruoyi-plus-vben)\n- 配套后端代码仓库地址\n- [RuoYi-Vue-Plus 5.X(注意版本号)](https://gitee.com/dromara/RuoYi-Vue-Plus)\n- [RuoYi-Cloud-Plus 2.X(注意版本号)](https://gitee.com/dromara/RuoYi-Cloud-Plus)\n\n## 前端运行\n\n```bash\n# 克隆项目\ngit clone https://gitee.com/JavaLionLi/plus-ui.git\n\n# 安装依赖\nnpm install --registry=https://registry.npmmirror.com\n\n# 启动服务\nnpm run dev\n\n# 构建生产环境\nnpm run build:prod\n\n# 前端访问地址 http://localhost:80\n```\n## 平台简介\n\n- 本仓库为前端技术栈 [Vue3](https://v3.cn.vuejs.org) + [TS](https://www.typescriptlang.org/) + [Element Plus](https://element-plus.org/zh-CN) + [Vite](https://cn.vitejs.dev) 版本。\n- 成员项目: 基于 vben(ant-design-vue) 的前端项目 [ruoyi-plus-vben](https://gitee.com/dapppp/ruoyi-plus-vben)\n- 配套后端代码仓库地址\n- [RuoYi-Vue-Plus 5.X(注意版本号)](https://gitee.com/dromara/RuoYi-Vue-Plus)\n- [RuoYi-Cloud-Plus 2.X(注意版本号)](https://gitee.com/dromara/RuoYi-Cloud-Plus)\n\n## 前端运行\n\n```bash\n# 克隆项目\ngit clone https://gitee.com/JavaLionLi/plus-ui.git\n\n# 安装依赖\nnpm install --registry=https://registry.npmmirror.com\n\n# 启动服务\nnpm run dev\n\n# 构建生产环境\nnpm run build:prod\n\n# 前端访问地址 http://localhost:80\n```', 0, '2025-05-06 08:24:04', '2025-05-06 08:57:40');
INSERT INTO `problem_solution` VALUES (4, 1, 1, '梦开始的地方', '第一天算算法，感觉好简单，没什么难度。只能说没有实力啊 兄弟', 0, '2025-05-06 09:49:54', '2025-05-06 09:49:54');

-- ----------------------------
-- Table structure for problem_submit
-- ----------------------------
DROP TABLE IF EXISTS `problem_submit`;
CREATE TABLE `problem_submit`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `problem_id` bigint NOT NULL COMMENT '题目 id',
  `user_id` bigint NOT NULL COMMENT '提交用户',
  `language` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '代码的语言',
  `code` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户代码',
  `judge_info` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '判题信息（json 对象）',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '判题状态；0-待判题，1 判题中, 2-通过，3-失败',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_problem_id`(`problem_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '题目提交表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of problem_submit
-- ----------------------------
INSERT INTO `problem_submit` VALUES (3, 1, 1, 'Java', 'import java.util.HashMap;\r\nimport java.util.Scanner;\r\n\r\npublic class Main {\r\n\r\n    public static void main(String[] args) {\r\n        Scanner scanner =new Scanner(System.in);\r\n        int n = scanner.nextInt();\r\n        int[] nums = new int[n];\r\n        for (int i = 0; i < n; i++) {\r\n            nums[i] = scanner.nextInt();\r\n        }\r\n        int target = scanner.nextInt();\r\n\r\n        int[] ints = calNum(nums, target);\r\n\r\n        for (int i = 0; i < ints.length; i++) {\r\n            if (i == ints.length - 1) {\r\n                System.out.print(ints[i]);\r\n            } else {\r\n                System.out.print(ints[i] + \" \");\r\n            }\r\n        }\r\n\r\n    }\r\n\r\n    private static int[] calNum(int[] nums, int target) {\r\n        // 每个位置所需要的到target的差值\r\n        HashMap<Integer, Integer> map = new HashMap<>();\r\n\r\n        for (int i = 0; i < nums.length; i++) {\r\n            if (map.containsKey(target - nums[i])) {\r\n                return new int[]{map.get(target - nums[i]), i};\r\n            }\r\n            map.put(nums[i], i);\r\n        }\r\n\r\n        return new int[]{0};\r\n    }\r\n}', '{\"memory\":165600,\"time\":1916,\"message\":\"内存溢出\",\"failedCases\":[{\"input\":\"4\\n2 7 11 15\\n9\",\"reason\":\"内存溢出\",\"memory\":165600,\"caseIndex\":0,\"actualOutput\":\"0 1\",\"expectedOutput\":\"0 1\",\"time\":1916}]}', 3, '2025-04-29 06:55:09', '2025-05-15 11:48:01');
INSERT INTO `problem_submit` VALUES (4, 1, 1, 'Java', 'import java.util.HashMap;\r\nimport java.util.Scanner;\r\n\r\npublic class Main {\r\n\r\n    public static void main(String[] args) {\r\n        Scanner scanner =new Scanner(System.in);\r\n        int n = scanner.nextInt();\r\n        int[] nums = new int[n];\r\n        for (int i = 0; i < n; i++) {\r\n            nums[i] = scanner.nextInt();\r\n        }\r\n        int target = scanner.nextInt();\r\n\r\n        int[] ints = calNum(nums, target);\r\n\r\n        for (int i = 0; i < ints.length; i++) {\r\n            if (i == ints.length - 1) {\r\n                System.out.print(ints[i]);\r\n            } else {\r\n                System.out.print(ints[i] + \" \");\r\n            }\r\n        }\r\n\r\n    }\r\n\r\n    private static int[] calNum(int[] nums, int target) {\r\n        // 每个位置所需要的到target的差值\r\n        HashMap<Integer, Integer> map = new HashMap<>();\r\n\r\n        for (int i = 0; i < nums.length; i++) {\r\n            if (map.containsKey(target - nums[i])) {\r\n                return new int[]{map.get(target - nums[i]), i};\r\n            }\r\n            map.put(nums[i], i);\r\n        }\r\n\r\n        return new int[]{0};\r\n    }\r\n}', '{\"memory\":162596,\"time\":1750,\"message\":\"成功\"}', 2, '2025-04-29 07:00:53', '2025-05-15 11:48:01');
INSERT INTO `problem_submit` VALUES (5, 1, 1, 'Java', 'import java.util.HashMap;\r\nimport java.util.Scanner;\r\n\r\npublic class Main {\r\n\r\n    public static void main(String[] args) {\r\n        Scanner scanner =new Scanner(System.in);\r\n        int n = scanner.nextInt();\r\n        int[] nums = new int[n];\r\n        for (int i = 0; i < n; i++) {\r\n            nums[i] = scanner.nextInt();\r\n        }\r\n        int target = scanner.nextInt();\r\n\r\n        int[] ints = calNum(nums, target);\r\n\r\n        for (int i = 0; i < ints.length; i++) {\r\n            if (i == ints.length - 1) {\r\n                System.out.print(ints[i]);\r\n            } else {\r\n                System.out.print(ints[i] + \" \");\r\n            }\r\n        }\r\n\r\n    }\r\n\r\n    private static int[] calNum(int[] nums, int target) {\r\n        // 每个位置所需要的到target的差值\r\n        HashMap<Integer, Integer> map = new HashMap<>();\r\n\r\n        for (int i = 0; i < nums.length; i++) {\r\n            if (map.containsKey(target - nums[i])) {\r\n                return new int[]{map.get(target - nums[i]), i};\r\n            }\r\n            map.put(nums[i], i);\r\n        }\r\n\r\n        return new int[]{0};\r\n    }\r\n}', '{\"memory\":140032,\"time\":103,\"message\":\"成功\"}', 2, '2025-04-29 08:05:50', '2025-05-15 12:48:01');
INSERT INTO `problem_submit` VALUES (6, 1, 1, 'Java', 'import java.util.HashMap;\r\nimport java.util.Scanner;\r\n\r\npublic class Main {\r\n\r\n    public static void main(String[] args) {\r\n        Scanner scanner =new Scanner(System.in);\r\n        int n = scanner.nextInt();\r\n        int[] nums = new int[n];\r\n        for (int i = 0; i < n; i++) {\r\n            nums[i] = scanner.nextInt();\r\n        }\r\n        int target = scanner.nextInt();\r\n\r\n        int[] ints = calNum(nums, target);\r\n\r\n        for (int i = 0; i < ints.length; i++) {\r\n            if (i == ints.length - 1) {\r\n                System.out.print(ints[i]);\r\n            } else {\r\n                System.out.print(ints[i] + \" \");\r\n            }\r\n        }\r\n\r\n    }\r\n\r\n    private static int[] calNum(int[] nums, int target) {\r\n        // 每个位置所需要的到target的差值\r\n        HashMap<Integer, Integer> map = new HashMap<>();\r\n\r\n        for (int i = 0; i < nums.length; i++) {\r\n            if (map.containsKey(target - nums[i])) {\r\n                return new int[]{map.get(target - nums[i]), i};\r\n            }\r\n            map.put(nums[i], i);\r\n        }\r\n\r\n        return new int[]{0};\r\n    }\r\n}', '{\"memory\":120884,\"time\":86,\"message\":\"成功\"}', 2, '2025-04-29 08:08:16', '2025-05-15 11:48:05');

-- ----------------------------
-- Table structure for problem_tag
-- ----------------------------
DROP TABLE IF EXISTS `problem_tag`;
CREATE TABLE `problem_tag`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `problem_id` bigint NOT NULL COMMENT '题目id',
  `tag_id` bigint NOT NULL COMMENT '标签id',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_problem_id`(`problem_id` ASC) USING BTREE,
  INDEX `idx_tag_id`(`tag_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '题目标签关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of problem_tag
-- ----------------------------
INSERT INTO `problem_tag` VALUES (9, 1, 1);
INSERT INTO `problem_tag` VALUES (10, 1, 2);

-- ----------------------------
-- Table structure for solution_comment
-- ----------------------------
DROP TABLE IF EXISTS `solution_comment`;
CREATE TABLE `solution_comment`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `parent_Id` bigint NULL DEFAULT NULL COMMENT '父级id',
  `solution_id` bigint NOT NULL COMMENT '题目 id',
  `user_id` bigint NOT NULL COMMENT '评论用户',
  `reply_user_id` bigint NULL DEFAULT NULL COMMENT '被回复用户id',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论内容',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_solution_id`(`solution_id` ASC, `parent_Id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '题目题解表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of solution_comment
-- ----------------------------

-- ----------------------------
-- Table structure for solution_tag
-- ----------------------------
DROP TABLE IF EXISTS `solution_tag`;
CREATE TABLE `solution_tag`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `solution_id` bigint NOT NULL COMMENT '题解id',
  `tag_id` bigint NOT NULL COMMENT '标签id',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_solution_id`(`solution_id` ASC) USING BTREE,
  INDEX `idx_tag_id`(`tag_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '题解标签关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of solution_tag
-- ----------------------------
INSERT INTO `solution_tag` VALUES (1, 1, 1);

-- ----------------------------
-- Table structure for tag
-- ----------------------------
DROP TABLE IF EXISTS `tag`;
CREATE TABLE `tag`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `name` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '标签名称',
  `category` int NOT NULL DEFAULT 0 COMMENT '标签分类（0: 基本; 1: 算法; 2：基本数据结构；3：高级数据结构；4：技巧；5: 数学；6:其他；7：语言）',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `idx_name`(`name` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '标签表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of tag
-- ----------------------------
INSERT INTO `tag` VALUES (1, '数组', 1);
INSERT INTO `tag` VALUES (2, '字符串', 1);
INSERT INTO `tag` VALUES (3, '动态规划', 2);

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_account` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '账号',
  `user_password` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码',
  `union_id` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '微信开放平台id',
  `mp_open_id` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '公众号openId',
  `user_name` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '用户昵称',
  `user_avatar` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '用户头像',
  `user_profile` varchar(512) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '用户简介',
  `user_role` varchar(256) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'user' COMMENT '用户角色：user/admin/ban',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_delete` tinyint NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_union_id`(`union_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'sakura', '295de96133e5e95bb04afaf51911e257', 'admin', NULL, 'sakura', 'http://127.0.0.1:9000/sakura-oj/2025/05/16/1a1da0da8a1a4ef0a962112d85bc4099.jpg', 'Sakura OJ的网站的负责人', 'admin', '2025-03-11 07:03:18', '2025-05-16 13:35:40', 0);

SET FOREIGN_KEY_CHECKS = 1;
