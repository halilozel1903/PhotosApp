package com.halil.ozel.photosapp.data;

public class Photo {

    private String owner;

    private String server;

    private String ispublic;

    private String isfriend;

    private String farm;

    private String id;

    private String secret;

    private String title;

    private String isfamily;

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getServer() {
        return server;
    }

    public void setServer(String server) {
        this.server = server;
    }

    public String getIspublic() {
        return ispublic;
    }

    public void setIspublic(String ispublic) {
        this.ispublic = ispublic;
    }

    public String getIsfriend() {
        return isfriend;
    }

    public void setIsfriend(String isfriend) {
        this.isfriend = isfriend;
    }

    public String getFarm() {
        return farm;
    }

    public void setFarm(String farm) {
        this.farm = farm;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getIsfamily() {
        return isfamily;
    }

    public void setIsfamily(String isfamily) {
        this.isfamily = isfamily;
    }

    /** The image address, or null when Flickr left out a part of it. */
    public String getImageUrl() {
        if (server == null || id == null || secret == null) {
            return null;
        }
        return "https://live.staticflickr.com/" + server + "/" + id + "_" + secret + ".jpg";
    }
}
