package com.example.android.data.model.pet;

import com.google.gson.annotations.SerializedName;

/**
 * PetType model - types of pets (dog, cat, rabbit, etc.)
 */
public class PetType {

    @SerializedName("_id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("description")
    private String description;

    @SerializedName("is_active")
    private boolean isActive;

    @SerializedName("created_at")
    private String createdAt;

    @SerializedName("updated_at")
    private String updatedAt;

    // Constructor
    public PetType() {}

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    // Pet type constants
    public static final String TYPE_DOG = "dog";
    public static final String TYPE_CAT = "cat";
    public static final String TYPE_RABBIT = "rabbit";
    public static final String TYPE_BIRD = "bird";
    public static final String TYPE_FISH = "fish";
    public static final String TYPE_HAMSTER = "hamster";
    public static final String TYPE_OTHER = "other";

    // Helper methods
    public String getDisplayName() {
        if (name == null) {
            return "";
        }
        switch (name.toLowerCase()) {
            case TYPE_DOG:
                return "Chó";
            case TYPE_CAT:
                return "Mèo";
            case TYPE_RABBIT:
                return "Thỏ";
            case TYPE_BIRD:
                return "Chim";
            case TYPE_FISH:
                return "Cá";
            case TYPE_HAMSTER:
                return "Hamster";
            default:
                return name;
        }
    }

    public int getIconResource() {
        if (name == null) {
            return 0;
        }
        switch (name.toLowerCase()) {
            case TYPE_DOG:
                return 0; // R.drawable.ic_dog
            case TYPE_CAT:
                return 0; // R.drawable.ic_cat
            case TYPE_RABBIT:
                return 0; // R.drawable.ic_rabbit
            case TYPE_BIRD:
                return 0; // R.drawable.ic_bird
            case TYPE_FISH:
                return 0; // R.drawable.ic_fish
            default:
                return 0; // R.drawable.ic_pet
        }
    }
}
