package com.example.lab1;
public class JsonModel {



    private String postid;
    private String title;
    String language;
    private  String youtubeurl;
    String seriesname;
    private  String profileimage;
    private  String videourl;
    public void setyoutubeurl(String youtubeurl) {
        this.youtubeurl = youtubeurl;;
    }
    public String getyoutubeurl() {
        return youtubeurl;
    }
    public String getSeriesname() {
        return seriesname;
    }
    public void setSeriesname(String seriesname) {
        this.seriesname = seriesname;;
    }
    public String getPostid() {
        return postid;
    }


    public void setPostid(String postid) {
        this.postid = postid;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getProfileimage() {
        return profileimage;
    }

    public void setProfileimage(String profilepic) {
        this.profileimage = profilepic;
    }
    public String getVideourl() {
        return videourl;
    }

    public void setVideourl(String videourl) {
        this.videourl = videourl;
    }
}
