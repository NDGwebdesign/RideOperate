package me.frp.rideoperate.camera;

import java.util.ArrayList;
import java.util.List;

public class AttractionGroup {

    private String id;
    private String name;
    private String displayName;
    private final List<String> cameraIds = new ArrayList<>();

    public AttractionGroup() {
    }

    public AttractionGroup(String id, String name, String displayName) {
        this.id = id;
        this.name = name;
        this.displayName = displayName;
    }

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

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public List<String> getCameraIds() {
        return cameraIds;
    }

    public void setCameraIds(List<String> cameraIds) {
        this.cameraIds.clear();
        if (cameraIds != null) {
            this.cameraIds.addAll(cameraIds);
        }
    }
}
