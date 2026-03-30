package com.android.news;

public class TitleInfo {
    private String title;

    public TitleInfo(String title, String title_alias) {
        this.title = title;
        this.title_alias = title_alias;
    }

    public String getTitle_alias() {
        return title_alias;
    }

    public void setTitle_alias(String title_alias) {
        this.title_alias = title_alias;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    private String title_alias;
}
