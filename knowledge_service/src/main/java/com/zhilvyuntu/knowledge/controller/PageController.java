package com.zhilvyuntu.knowledge.controller;

import com.zhilvyuntu.knowledge.service.KnowledgeFileService;
import com.zhilvyuntu.knowledge.service.PythonKnowledgeClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;

@Controller
@RequiredArgsConstructor
public class PageController {

    private final KnowledgeFileService knowledgeFileService;
    private final PythonKnowledgeClient pythonKnowledgeClient;

    @GetMapping({"/", "/index"})
    public String index(Model model) throws IOException {
        model.addAttribute("files", knowledgeFileService.listAll());
        model.addAttribute("userDataDir", knowledgeFileService.getUserDataDir().toString());
        return "index";
    }

    @GetMapping("/upload")
    public String uploadPage() {
        return "upload";
    }

    @PostMapping("/upload")
    public String handleUpload(
            @RequestParam("city") String city,
            @RequestParam("file") MultipartFile file,
            RedirectAttributes redirectAttributes
    ) {
        try {
            knowledgeFileService.upload(city, file);
            pythonKnowledgeClient.ingestCity(city);
            redirectAttributes.addFlashAttribute("successMessage", "上传成功，向量库已更新！");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/upload";
        }
        return "redirect:/";
    }

    @PostMapping("/delete")
    public String handleDelete(
            @RequestParam("city") String city,
            RedirectAttributes redirectAttributes
    ) {
        try {
            pythonKnowledgeClient.deleteVectors(city);
            knowledgeFileService.deleteByCity(city);
            redirectAttributes.addFlashAttribute("successMessage", "已删除城市「" + city + "」的攻略。");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/";
    }

    @PostMapping("/rebuild")
    public String handleRebuild(RedirectAttributes redirectAttributes) {
        try {
            pythonKnowledgeClient.rebuildAll();
            redirectAttributes.addFlashAttribute("successMessage", "全量向量重建已完成。");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/";
    }
}
