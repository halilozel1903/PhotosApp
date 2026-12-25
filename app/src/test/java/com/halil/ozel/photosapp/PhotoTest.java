package com.halil.ozel.photosapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.google.gson.Gson;
import com.halil.ozel.photosapp.data.Photo;
import com.halil.ozel.photosapp.data.ResponsePhotos;

import org.junit.Test;

public class PhotoTest {

    @Test
    public void readsAPhotoAndBuildsItsAddress() {
        String json = "{\"photos\":{\"page\":1,\"photo\":[{\"id\":\"1\",\"secret\":\"abc\",\"server\":\"65535\","
                + "\"farm\":66,\"title\":\"Harbour\"}]},\"stat\":\"ok\"}";
        Photo photo = new Gson().fromJson(json, ResponsePhotos.class).getPhotos().getPhoto().get(0);
        assertEquals("Harbour", photo.getTitle());
        assertEquals("https://live.staticflickr.com/65535/1_abc.jpg", photo.getImageUrl());
    }

    @Test
    public void hasNoAddressWithoutAServer() {
        Photo photo = new Photo();
        photo.setId("1");
        photo.setSecret("abc");
        assertNull(photo.getImageUrl());
    }
}
