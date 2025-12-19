package com.example.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.entity.DailyReport;
import com.example.entity.ReportLike;
import com.example.entity.User;

@Repository
public interface ReportLikeRepository extends JpaRepository<ReportLike, Long> {

    boolean existsByUserAndReport(User user, DailyReport report);//いいね済みかどうか確認
    long countByReport(DailyReport report);//レポートのいいね数を取得
    void deleteByUserAndReport(User user, DailyReport report);//いいねを削除(取り消し)

}
