package com.example.hotelbyassel;

import android.content.Context;
import android.net.Uri;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class CloudinaryManager {
    private Cloudinary cloudinary;
    private static CloudinaryManager instance;

    private CloudinaryManager(Context context) {
        Map config = new HashMap();
        config.put("cloud_name", "dsfymkrg6"); // Замените на ваш cloud_name
        config.put("api_key", "973929835544289");       // Замените на ваш api_key
        config.put("api_secret", "NUr19RNVVEHvhmUWSPRqF4MKuEM"); // Замените на ваш api_secret
        cloudinary = new Cloudinary(config);
    }

    public static synchronized CloudinaryManager getInstance(Context context) {
        if (instance == null) {
            instance = new CloudinaryManager(context);
        }
        return instance;
    }

    public String uploadImage(Uri imageUri) throws IOException {
        Map uploadResult = cloudinary.uploader().upload(imageUri, ObjectUtils.emptyMap());
        return (String) uploadResult.get("url");
    }

    public void deleteImage(String publicId) throws IOException {
        cloudinary.uploader().destroy(publicId, ObjectUtils.emptyMap());
    }
}