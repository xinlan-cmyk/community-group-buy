package org.example.entity;

import lombok.Data;

import java.util.Date;

@Data
public class Product {
    private Integer id;
    private String title;   //商品名
    private Double price;   //团购价格
    private Double originPrice;   //原价
    private String image;   //图片
    private String unit;   //计价单位
    private Integer stock;  //库存
    private Integer status;  //状态
    private Date createTime;
    private Date updateTime;

}
