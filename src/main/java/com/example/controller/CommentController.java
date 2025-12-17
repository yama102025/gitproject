package com.example.controller;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import com.example.entity.Comment;
import com.example.entity.DailyReport;
import com.example.entity.User;
import com.example.repository.CommentRepository;
import com.example.repository.DailyReportRepository;
import com.example.repository.UserRepository;

@Controller
@RequestMapping("/comments")
public class CommentController {

    @Autowired
    private DailyReportRepository reportRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CommentRepository commentRepository;




    @PostMapping("/add/{reportId}")
    public String add(@PathVariable Long reportId,
                      @AuthenticationPrincipal UserDetails userDetails,
                      @RequestParam String content
                      //.RedirectAttributes redirectAttributes
                      ) {

        DailyReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "日報が存在しません"));

        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();

        Comment comment = new Comment();
        comment.setReport(report);
        comment.setUser(user);
        comment.setContent(content);

        LocalDateTime now = LocalDateTime.now();  //追加
        comment.setCreatedAt(LocalDateTime.now());
        comment.setUpdatedAt(LocalDateTime.now());

        commentRepository.save(comment);

        //redirectAttributes.addFlashAttribute("message", "コメントを追加しました");

        return "redirect:/reports/" + reportId;
        //return "redirect:/reports/{id}";
    }



    }


