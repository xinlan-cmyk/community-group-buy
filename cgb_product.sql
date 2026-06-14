/*
 Navicat Premium Data Transfer

 Source Server         : MySQL
 Source Server Type    : MySQL
 Source Server Version : 80046 (8.0.46)
 Source Host           : localhost:3306
 Source Schema         : cgb_product

 Target Server Type    : MySQL
 Target Server Version : 80046 (8.0.46)
 File Encoding         : 65001

 Date: 02/06/2026 15:54:15
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for cart
-- ----------------------------
DROP TABLE IF EXISTS `cart`;
CREATE TABLE `cart`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL COMMENT '用户ID',
  `product_id` int NOT NULL COMMENT '商品ID',
  `product_title` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '商品名称',
  `product_price` decimal(10, 2) NOT NULL COMMENT '商品单价',
  `product_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '商品图片',
  `unit` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '商品单位',
  `quantity` int NOT NULL DEFAULT 1 COMMENT '购买数量',
  `stock` int NOT NULL COMMENT '库存上限',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_product`(`user_id` ASC, `product_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 30 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '购物车表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of cart
-- ----------------------------

-- ----------------------------
-- Table structure for product
-- ----------------------------
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '商品标题',
  `price` decimal(10, 2) NOT NULL COMMENT '团购价格（单位：分，避免浮点数精度丢失）',
  `origin_price` decimal(10, 2) NULL DEFAULT 0.00 COMMENT '原价（单位：分）',
  `image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '商品图片',
  `unit` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '份' COMMENT '计价单位（如：斤、箱、份）',
  `stock` int NOT NULL DEFAULT 0 COMMENT '当前库存',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-下架，1-上架',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1005 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '商品表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of product
-- ----------------------------
INSERT INTO `product` VALUES (1001, '【今日爆款】新鲜烟台红富士苹果 5斤装', 199.00, 299.00, 'https://tse1.explicit.bing.net/th/id/OIP.Pk6ZmGkW3fysQFljOOqOJAHaHa?rs=1&pid=ImgDetMain&o=7&rm=3', '箱', 86, 1, '2026-05-26 14:36:41', '2026-06-01 11:17:35');
INSERT INTO `product` VALUES (1002, '【高山蔬菜】无公害大白菜 约2kg', 4.50, 6.00, 'https://th.bing.com/th/id/OIP.6L4zRl7cQwV4aPtw8VHRWgHaHa?w=199&h=199&c=7&r=0&o=7&dpr=1.5&pid=1.7&rm=3', '个', 37, 1, '2026-05-26 14:36:41', '2026-06-01 11:17:47');
INSERT INTO `product` VALUES (1003, '新鲜香蕉_特价', 5.90, 10.90, 'https://th.bing.com/th/id/OIP.m8bFHuUT_8WenD8Xv9fHiQHaFv?w=205&h=180&c=7&r=0&o=7&dpr=1.5&pid=1.7&rm=3', '斤', 148, 1, '2026-05-28 13:03:23', '2026-06-01 11:19:20');
INSERT INTO `product` VALUES (1004, '新鲜香蕉', 6.90, 10.90, 'https://th.bing.com/th/id/OIP.m8bFHuUT_8WenD8Xv9fHiQHaFv?w=205&h=180&c=7&r=0&o=7&dpr=1.5&pid=1.7&rm=3', '斤', 200, 1, '2026-05-28 15:21:16', '2026-05-28 15:21:16');

SET FOREIGN_KEY_CHECKS = 1;
