package com.mitsubishielectric.ahu.efw.extnetservice.connectivity;

public class Requirement {

    String text;
    boolean status;

    public Requirement(String text, boolean status) {
        this.text = text;
        this.status = status;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }
}
