package com.example.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.entity.DailyReport;
import com.example.entity.User;
import com.example.repository.CommentRepository;
import com.example.repository.DailyReportRepository;
import com.example.repository.ReportLikeRepository;
import com.example.repository.UserRepository;

@Controller
@RequestMapping("/reports")
public class ReportController {

    @Autowired
    private DailyReportRepository reportRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private ReportLikeRepository reportLikeRepository;

    @GetMapping
    public String list(Model model, @AuthenticationPrincipal UserDetails userDetails) {

        User user = userRepository.findByEmail(userDetails.getUsername()).orElseThrow();
        List<DailyReport> reports = reportRepository.findAllByOrderBySubmissionDateDesc();

        Map<Long, Long> likeCountMap = new HashMap<>();// いいね数Map
        Map<Long, Boolean> likedByMeMap = new HashMap<>();// 自分がいいねしたかMap

        for (DailyReport report : reports) {
            likeCountMap.put(report.getId(), reportLikeRepository.countByReport(report));

            likedByMeMap.put(report.getId(), reportLikeRepository.existsByUserAndReport(user, report));
        }

        model.addAttribute("reports", reports);
        model.addAttribute("likeCountMap", likeCountMap);
        model.addAttribute("likedByMeMap", likedByMeMap);

        return "reports/list";
    }




//    @GetMapping
//    public String list(Principal principal, Model model) {
//        // すべての日報を提出日の降順で取得
//        model.addAttribute("username", principal.getName());
//        model.addAttribute("reports", reportRepository.findAllByOrderBySubmissionDateDesc());
//        return "reports/list";
//    }

    //コメント一覧
//    @GetMapping("/comments")
//    public String commentList(@AuthenticationPrincipal UserDetails userDetails, Model model) {
//        model.addAttribute("comments", commentRepository.findAllByOrderByCreatedAtDesc());
//        return "reports/add/{reportId}";
//    }

    @GetMapping("/create")
    public String showCreateForm(@ModelAttribute DailyReport report) {
        return "reports/create";
    }

    @PostMapping("/create")
    public String create(@AuthenticationPrincipal UserDetails userDetails,
            @Validated @ModelAttribute DailyReport report,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "reports/create";
        }

        User user = userRepository.findByEmail(userDetails.getUsername()).get();
        report.setUser(user);

        LocalDateTime now = LocalDateTime.now();
        report.setCreatedAt(now);
        report.setUpdatedAt(now);

        reportRepository.save(report);
        redirectAttributes.addFlashAttribute("successMessage", "日報を作成しました");

        return "redirect:/reports";
    }

    @GetMapping("/{id}")
    public String show(@PathVariable Long id,@AuthenticationPrincipal UserDetails userDetails, Model model) {
        //model.addAttribute("report", reportRepository.findById(id).get());

        DailyReport report = reportRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "日報が存在しません"));


        model.addAttribute("report", report);
        model.addAttribute("comments", commentRepository.findByReportOrderByCreatedAtDesc(report));

        return "reports/detail";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirectAttributes) {

        DailyReport report = reportRepository.findById(id).get();

//        DailyReport report = reportRepository.findById(id)
//        .orElseThrow(() -> new ResponseStatusException(  //追加
//                HttpStatus.NOT_FOUND, "日報が存在しません"));

        // 投稿者本人でない場合は日報一覧にリダイレクト
        if (!report.getUser().getEmail().equals(userDetails.getUsername())) {
            redirectAttributes.addFlashAttribute("errorMessage", "他のユーザーの日報は編集できません。");
            return "redirect:/reports";
        }

        model.addAttribute("report", report);
        return "reports/edit";
    }

    @PostMapping("/edit/{id}")
    public String update(@AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            @Validated @ModelAttribute DailyReport report,
            BindingResult result,
            Model model,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "reports/edit";
        }

        DailyReport existingReport = reportRepository.findById(id).get();

//        DailyReport existingReport = reportRepository.findById(id)
//                .orElseThrow(() -> new ResponseStatusException(
//                        HttpStatus.NOT_FOUND, "日報が存在しません"));

        // 投稿者本人でない場合は日報一覧にリダイレクト
        if (!existingReport.getUser().getEmail().equals(userDetails.getUsername())) {
            redirectAttributes.addFlashAttribute("errorMessage", "他のユーザーの日報は編集できません。");
            return "redirect:/reports";
        }

        existingReport.setTitle(report.getTitle());
        existingReport.setContent(report.getContent());
        existingReport.setSubmissionDate(report.getSubmissionDate());
        existingReport.setUpdatedAt(LocalDateTime.now());

        reportRepository.save(existingReport);
        redirectAttributes.addFlashAttribute("successMessage", "日報を更新しました");

        return "redirect:/reports";
    }

    @PostMapping("/delete/{id}")
    public String delete(@AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        DailyReport report = reportRepository.findById(id).get();

//        DailyReport report = reportRepository.findById(id)  //追加
//                .orElseThrow(() -> new ResponseStatusException(
//                        HttpStatus.NOT_FOUND, "日報が存在しません"));

        // 投稿者本人でない場合は日報一覧にリダイレクト
        if (!report.getUser().getEmail().equals(userDetails.getUsername())) {
            redirectAttributes.addFlashAttribute("errorMessage", "他のユーザーの日報は削除できません。");
            return "redirect:/reports";
        }

        reportRepository.deleteById(id);
        redirectAttributes.addFlashAttribute("successMessage", "日報を削除しました");
        return "redirect:/reports";
    }


}





