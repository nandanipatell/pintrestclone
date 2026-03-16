package com.yourname.pinit.models;

import com.google.firebase.Timestamp;
import java.util.List;

public class Board {
    private String boardId;
    private String name;
    private String description;
    private String userId;
    private String coverImage;
    private long pinCount;
    private List<String> pinIds;
    private Timestamp createdAt;

    public Board() {}

    public String getBoardId()       { return boardId; }
    public String getName()          { return name; }
    public String getDescription()   { return description; }
    public String getUserId()        { return userId; }
    public String getCoverImage()    { return coverImage; }
    public long getPinCount()        { return pinCount; }
    public List<String> getPinIds()  { return pinIds; }
    public Timestamp getCreatedAt()  { return createdAt; }

    public void setBoardId(String boardId)        { this.boardId = boardId; }
    public void setName(String name)              { this.name = name; }
    public void setDescription(String description){ this.description = description; }
    public void setUserId(String userId)          { this.userId = userId; }
    public void setCoverImage(String coverImage)  { this.coverImage = coverImage; }
    public void setPinCount(long pinCount)        { this.pinCount = pinCount; }
    public void setPinIds(List<String> pinIds)    { this.pinIds = pinIds; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
