package com.example.controller;

import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.entity.DailyReport;
import com.example.entity.ReportLike;
import com.example.entity.User;
import com.example.repository.DailyReportRepository;
import com.example.repository.ReportLikeRepository;
import com.example.repository.UserRepository;

@Controller
@RequestMapping("/likes")
public class LikeController {

    @Autowired
    private DailyReportRepository reportRepository;

    @Autowired
    private UserRepository userRepository;


    @Autowired
    private ReportLikeRepository reportLikeRepository;

    @Transactional
    @PostMapping("/add/{id}") //追加(リアクション機能追加)
    public String toggleLike(@PathVariable Long id, @AuthenticationPrincipal UserDetails userDetails,
                                RedirectAttributes redirectAttributes) {

        DailyReport report = reportRepository.findById(id)
                .orElseThrow();

        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();//追加


        if (reportLikeRepository.existsByUserAndReport(user, report)) {
            reportLikeRepository.deleteByUserAndReport(user, report);
        } else {
            ReportLike like = new ReportLike();
            like.setUser(user);
            like.setReport(report);
            reportLikeRepository.save(like);
        }

        long likeCount = reportLikeRepository.countByReport(report);//追加
        boolean likedByMe = reportLikeRepository.existsByUserAndReport(user, report);//追加

        redirectAttributes.addFlashAttribute("likeCount", likeCount);
        redirectAttributes.addFlashAttribute("likedByMe", likedByMe );

        //model.addAttribute("likeCount", likeCount);//追加
        //model.addAttribute("likedByMe", likedByMe);//追加

        return "redirect:/reports";
    }



}
