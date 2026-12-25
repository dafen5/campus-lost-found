package com.example.campuslostfound.model;

/**
 * 失物/招领信息实体，对应 item 表。
 */
public class Item {
    private long id;
    private String type;          // 寻物 / 招领
    private String category;      // 证件 / 书籍 / 电子产品 / 生活用品 / 其他
    private String title;
    private String description;
    private String publishTime;
    private String contact;
    private String status;        // 未匹配 / 已匹配
    private long userId;
    private String publisherName; // 联表查询得到的发布者昵称

    public Item() {
    }

    public Item(String type, String category, String title, String description,
                String publishTime, String contact, String status, long userId) {
        this.type = type;
        this.category = category;
        this.title = title;
        this.description = description;
        this.publishTime = publishTime;
        this.contact = contact;
        this.status = status;
        this.userId = userId;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPublishTime() { return publishTime; }
    public void setPublishTime(String publishTime) { this.publishTime = publishTime; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }

    public String getPublisherName() { return publisherName; }
    public void setPublisherName(String publisherName) { this.publisherName = publisherName; }
}
