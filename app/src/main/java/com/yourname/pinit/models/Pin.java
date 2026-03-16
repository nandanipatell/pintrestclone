package com.yourname.pinit.models;

import com.google.firebase.Timestamp;
import java.util.List;

public class Pin {
    private String pinId;
    private String title;
    private String description;
    private String imageUrl;
    private String videoUrl;
    private String type; // "image" or "video"
    private String userId;
    private String userName;
    private long likes;
    private List<String> tags;
    private Timestamp createdAt;

    public Pin() {} // Required for Firestore deserialization

    // Getters
    public String getPinId()      { return pinId; }
    public String getTitle()      { return title; }
    public String getDescription(){ return description; }
    public String getImageUrl()   { return imageUrl; }
    public String getVideoUrl()   { return videoUrl; }
    public String getType()       { return type; }
    public String getUserId()     { return userId; }
    public String getUserName()   { return userName; }
    public long getLikes()        { return likes; }
    public List<String> getTags() { return tags; }
    public Timestamp getCreatedAt(){ return createdAt; }

    // Setters
    public void setPinId(String pinId)           { this.pinId = pinId; }
    public void setTitle(String title)           { this.title = title; }
    public void setDescription(String desc)      { this.description = desc; }
    public void setImageUrl(String imageUrl)     { this.imageUrl = imageUrl; }
    public void setVideoUrl(String videoUrl)     { this.videoUrl = videoUrl; }
    public void setType(String type)             { this.type = type; }
    public void setUserId(String userId)         { this.userId = userId; }
    public void setUserName(String userName)     { this.userName = userName; }
    public void setLikes(long likes)             { this.likes = likes; }
    public void setTags(List<String> tags)       { this.tags = tags; }
    public void setCreatedAt(Timestamp createdAt){ this.createdAt = createdAt; }
}
