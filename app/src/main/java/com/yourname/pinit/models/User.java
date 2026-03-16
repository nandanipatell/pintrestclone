package com.yourname.pinit.models;

import com.google.firebase.Timestamp;

public class User {
    private String userId;
    private String name;
    private String email;
    private String profileImage;
    private String bio;
    private long followers;
    private long following;
    private Timestamp createdAt;

    public User() {}

    public String getUserId()      { return userId; }
    public String getName()        { return name; }
    public String getEmail()       { return email; }
    public String getProfileImage(){ return profileImage; }
    public String getBio()         { return bio; }
    public long getFollowers()     { return followers; }
    public long getFollowing()     { return following; }
    public Timestamp getCreatedAt(){ return createdAt; }

    public void setUserId(String userId)           { this.userId = userId; }
    public void setName(String name)               { this.name = name; }
    public void setEmail(String email)             { this.email = email; }
    public void setProfileImage(String profileImage){ this.profileImage = profileImage; }
    public void setBio(String bio)                 { this.bio = bio; }
    public void setFollowers(long followers)       { this.followers = followers; }
    public void setFollowing(long following)       { this.following = following; }
    public void setCreatedAt(Timestamp createdAt)  { this.createdAt = createdAt; }
}
