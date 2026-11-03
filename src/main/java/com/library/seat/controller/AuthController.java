package com.library.seat.controller;

import com.library.seat.common.BizException;
import com.library.seat.common.Role;
import com.library.seat.common.SessionUser;
import com.library.seat.common.SessionUtil;
import com.library.seat.dto.LoginForm;
import com.library.seat.dto.RegisterForm;
import com.library.seat.entity.User;
import com.library.seat.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import javax.validation.Valid;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @GetMapping("/")
    public String index(HttpSession session) {
        SessionUser user = SessionUtil.getUser(session);
        if (user == null) {
            return "redirect:/login";
        }
        return user.isAdmin() ? "redirect:/admin" : "redirect:/student/home";
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        SessionUser user = SessionUtil.getUser(session);
        if (user != null) {
            return user.isAdmin() ? "redirect:/admin" : "redirect:/student/home";
        }
        return "auth/login";
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("form") LoginForm form,
                        BindingResult binding,
                        HttpSession session,
                        HttpServletRequest request,
                        RedirectAttributes redirectAttributes) {
        if (binding.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", binding.getAllErrors().get(0).getDefaultMessage());
            redirectAttributes.addFlashAttribute("studentNo", form.getStudentNo());
            return "redirect:/login";
        }
        try {
            User user = authService.login(form.getStudentNo().trim(), form.getPassword(), session.getId());
            String role = user.getRole();

            // 防止会话固定攻击：登录成功后重建 Session
            session.invalidate();
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute(SessionUtil.LOGIN_USER, authService.toSessionUser(user));

            if (Role.ADMIN.equals(role)) {
                return "redirect:/admin";
            }
            return "redirect:/student/home";
        } catch (BizException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("studentNo", form.getStudentNo());
            return "redirect:/login";
        }
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        if (!model.containsAttribute("form")) {
            model.addAttribute("form", new RegisterForm());
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form,
                           BindingResult binding,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        if (binding.hasErrors()) {
            return "auth/register";
        }
        try {
            authService.register(form);
            redirectAttributes.addFlashAttribute("success", "注册成功，请使用学号登录");
            return "redirect:/login";
        } catch (BizException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login";
    }
}
