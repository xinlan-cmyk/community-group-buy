/*
 Navicat Premium Data Transfer

 Source Server         : MySQL
 Source Server Type    : MySQL
 Source Server Version : 80046 (8.0.46)
 Source Host           : localhost:3306
 Source Schema         : cgb_order

 Target Server Type    : MySQL
 Target Server Version : 80046 (8.0.46)
 File Encoding         : 65001

 Date: 02/06/2026 15:53:48
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for delivery_order
-- ----------------------------
DROP TABLE IF EXISTS `delivery_order`;
CREATE TABLE `delivery_order`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '配送单ID',
  `delivery_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '配送流水号',
  `order_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '关联的订单号',
  `rider_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '接单骑手ID（待接单时为空）',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '配送状态：0-待接单，1-配送中，2-已送达自提点',
  `accept_time` datetime NULL DEFAULT NULL COMMENT '骑手接单时间',
  `finish_time` datetime NULL DEFAULT NULL COMMENT '送达完成时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间（即订单支付后触发时间）',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_delivery_id`(`delivery_id` ASC) USING BTREE,
  INDEX `idx_order_id`(`order_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '配送单表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of delivery_order
-- ----------------------------

-- ----------------------------
-- Table structure for order
-- ----------------------------
DROP TABLE IF EXISTS `order`;
CREATE TABLE `order`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '订单号（唯一）',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `leader_id` bigint NULL DEFAULT NULL COMMENT '团长ID',
  `address_id` bigint NULL DEFAULT NULL COMMENT '收货地址ID',
  `total_amount` bigint NOT NULL COMMENT '订单总金额',
  `status` tinyint NOT NULL DEFAULT 0 COMMENT '订单状态：0-待付款，1-已付款/待发货，2-已到货/待自提，3-已完成',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_order_id`(`order_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 20 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单主表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of order
-- ----------------------------
INSERT INTO `order` VALUES (17, 'b9329178d803473dab94', 1, 101, NULL, 199, 1, NULL, '2026-06-01 22:39:33');
INSERT INTO `order` VALUES (18, 'a9e227f5987943d28066', 1, 101, NULL, 5, 0, '2026-06-01 22:44:10', '2026-06-01 22:44:10');
INSERT INTO `order` VALUES (19, 'ce377d8932f249c4a0c4', 1, 101, NULL, 204, 3, '2026-06-02 15:23:50', '2026-06-02 15:28:51');

-- ----------------------------
-- Table structure for order_item
-- ----------------------------
DROP TABLE IF EXISTS `order_item`;
CREATE TABLE `order_item`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  `order_id` bigint NOT NULL COMMENT '订单主表ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `product_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '商品名称',
  `product_price` bigint NOT NULL COMMENT '购买时价格',
  `quantity` int NOT NULL COMMENT '购买数量',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_order_id`(`order_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 23 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单明细表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of order_item
-- ----------------------------
INSERT INTO `order_item` VALUES (1, 2, 1001, '【今日爆款】新鲜烟台红富士苹果 5斤装', 199, 2);
INSERT INTO `order_item` VALUES (2, 2, 1002, '【高山蔬菜】无公害大白菜 约2kg', 5, 1);
INSERT INTO `order_item` VALUES (3, 3, 1003, '新鲜香蕉_特价', 6, 1);
INSERT INTO `order_item` VALUES (16, 14, 1001, '【今日爆款】新鲜烟台红富士苹果 5斤装', 199, 1);
INSERT INTO `order_item` VALUES (17, 15, 1002, '【高山蔬菜】无公害大白菜 约2kg', 5, 1);
INSERT INTO `order_item` VALUES (18, 16, 1001, '【今日爆款】新鲜烟台红富士苹果 5斤装', 199, 1);
INSERT INTO `order_item` VALUES (19, 17, 1001, '【今日爆款】新鲜烟台红富士苹果 5斤装', 199, 1);
INSERT INTO `order_item` VALUES (20, 18, 1002, '【高山蔬菜】无公害大白菜 约2kg', 5, 1);
INSERT INTO `order_item` VALUES (21, 19, 1001, '【今日爆款】新鲜烟台红富士苹果 5斤装', 199, 1);
INSERT INTO `order_item` VALUES (22, 19, 1002, '【高山蔬菜】无公害大白菜 约2kg', 5, 1);

SET FOREIGN_KEY_CHECKS = 1;
