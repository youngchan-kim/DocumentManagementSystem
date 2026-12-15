package com.youngchan.documentmanagement.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.security.Principal;

@Controller
public class ViewController {

/*    @GetMapping("/example")
    public String example() {
        //prefix와 suffix가 템플릿을 찾는 데 사용
        return "example";
    }*/

    @GetMapping("/login")
    public String loginPage()
    {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage()
    {
        return "auth/register";
    }

    @GetMapping("/documents")
    public String documentListPage(Principal principal, Model model)
    {
        model.addAttribute("loginId",principal.getName());
        return "documents/list";
    }

    @GetMapping("/documents/create")
    public String documentCreatePage(Principal principal, Model model)
    {
        model.addAttribute("loginId",principal.getName());
        return "documents/create";
    }

    @GetMapping("/documents/{documentId}")
    public String documentDetailPage(@PathVariable Long documentId, Principal principal, Model model)
    {
        model.addAttribute("documentId",documentId);
        model.addAttribute("loginId",principal.getName());
        return "documents/detail";
    }

    @GetMapping("/documents/{documentId}/edit")
    public String documentEditPage(@PathVariable Long documentId, Principal principal, Model model)
    {
        model.addAttribute("documentId",documentId);
        model.addAttribute("loginId",principal.getName());
        return "documents/edit";
    }
    @GetMapping("/approvals/pending")
    public String approvalPendingPage(
            Principal principal, Model model) {

        model.addAttribute("loginId", principal.getName());

        return "approvals/pending";
    }

    @GetMapping("/approvals/{approvalId}")
    public String approvalDetailPage(
            @PathVariable Long approvalId,
            Principal principal,
            Model model) {

        model.addAttribute("approvalId", approvalId);
        model.addAttribute("loginId", principal.getName());

        return "approvals/detail";
    }
}
