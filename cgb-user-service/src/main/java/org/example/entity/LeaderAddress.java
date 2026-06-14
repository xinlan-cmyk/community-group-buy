package org.example.entity;

import lombok.Data;

import java.util.Date;

@Data
public class LeaderAddress {
    private Integer id;
    private String leaderName;
    private String leaderPhone;
    private String communityName;
    private String detailAddress;
    private Date createTime;
}
