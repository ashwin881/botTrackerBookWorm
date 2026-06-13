package com.bookworm.tracker.controller;

import com.bookworm.tracker.config.AppConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/telegram")
@RequiredArgsConstructor
public class TelegramLoginPageController {

    private final AppConfig appConfig;

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("telegramBotUsername", appConfig.getTelegramBotUsername());
        model.addAttribute("telegramRegisterEndpoint", "/api/telegram/register");
        model.addAttribute("telegramLinkStatusEndpoint", "/api/telegram/link-status");
        return "telegram-login";
    }

    @GetMapping("/login")
    public String loginPage(Model model) {
        return registerPage(model);
    }
}
