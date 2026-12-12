package com.ved.librarymanagementsystem;
import jakarta.persistence.Entity;

@Entity
public class Magazine extends LibraryItem {
    private int issueNo;
    protected Magazine() {}
    public Magazine(String id, String title, int issueNo) { super(id, title); this.issueNo = issueNo; }
    public String getType() { return "Magazine"; }
    public String getDetail() { return "Issue " + issueNo; }
}
