package com.example.studysprint.data.model;
public class LearningResource {
    public long id; public String key,title,provider,teacher,type,description,degree,subject,topic,difficulty,language,url,costStatus,verifiedAt;
    public boolean bookmarked; public String progressStatus;
    public boolean isVideo() { return "Playlist".equals(type) || "Video".equals(type) || "Channel".equals(type); }
    public String youtubeVideoId() {
        if (url == null) return null;
        java.util.regex.Matcher m = java.util.regex.Pattern
            .compile("(?:youtube\\.com/(?:watch\\?v=|embed/|shorts/)|youtu\\.be/)([A-Za-z0-9_-]{11})")
            .matcher(url);
        return m.find() ? m.group(1) : null;
    }
    public String youtubePlaylistId() {
        if (url == null) return null;
        java.util.regex.Matcher m = java.util.regex.Pattern
            .compile("[?&]list=([A-Za-z0-9_-]+)").matcher(url);
        return m.find() ? m.group(1) : null;
    }
}
