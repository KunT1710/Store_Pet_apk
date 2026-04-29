package com.example.android.data.model.common;

import com.google.gson.annotations.SerializedName;

/**
 * DropdownItem model - generic item for dropdown/spinner selections
 */
public class DropdownItem {

    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("value")
    private String value;

    @SerializedName("description")
    private String description;

    @SerializedName("icon")
    private String icon;

    // Constructor
    public DropdownItem() {}

    public DropdownItem(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public DropdownItem(String id, String name, String value) {
        this.id = id;
        this.name = name;
        this.value = value;
    }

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

    public String getValue() {
        return value != null ? value : id;
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    // For Spinner adapter
    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        DropdownItem that = (DropdownItem) obj;
        if (id != null ? !id.equals(that.id) : that.id != null) return false;
        return true;
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
