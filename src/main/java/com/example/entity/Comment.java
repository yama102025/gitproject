package com.example.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "comments")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "report_id", nullable = false)
    private DailyReport report;         //private Report report;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank(message = "内容を入力してください")
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(nullable = false)
    private LocalDateTime createdAt;


    @Column(nullable = false)
    private LocalDateTime updatedAt;


//
//    public void setReport(DailyReport report2) {
//        // TODO 自動生成されたメソッド・スタブ
//
//    }
//
//    public void setUser(User user2) {
//        // TODO 自動生成されたメソッド・スタブ
//
//    }
//
//    public void setContent(String content2) {
//        // TODO 自動生成されたメソッド・スタブ
//
//    }
//
//    public DailyReport getReport() {
//        // TODO 自動生成されたメソッド・スタブ
//        return null;
//    }

    //@OneToMany(mappedBy = "comment", cascade = CascadeType.All, orphanRemoval = true)
    //private List<CommentDetail> commentDetails;

}

