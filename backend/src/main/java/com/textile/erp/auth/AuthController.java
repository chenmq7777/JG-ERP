package com.textile.erp.auth;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final CurrentUserAccessor currentUserAccessor;

    public AuthController(AuthService authService, CurrentUserAccessor currentUserAccessor) {
        this.authService = authService;
        this.currentUserAccessor = currentUserAccessor;
    }

    @PostMapping("/sms/send")
    public ResponseEntity<SmsSendResponse> sendSms(@Valid @RequestBody SendSmsRequest request) {
        SmsSendResult result = authService.sendSmsCode(request.phone(), request.scene());
        ResponseEntity.BodyBuilder builder = ResponseEntity.ok();
        if (result.debugCode() != null) {
            builder.header("X-Debug-Sms-Code", result.debugCode());
        }
        return builder.body(new SmsSendResponse(result.cooldownSeconds()));
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public RegisteredUserView register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request.phone(), request.smsCode(), request.password());
    }

    @PostMapping("/login/password")
    public AuthPayload loginWithPassword(@Valid @RequestBody PasswordLoginRequest request) {
        return authService.loginWithPassword(request.phone(), request.password());
    }

    @PostMapping("/login/sms")
    public AuthPayload loginWithSms(@Valid @RequestBody SmsLoginRequest request) {
        return authService.loginWithSms(request.phone(), request.smsCode());
    }

    @PostMapping("/refresh")
    public AuthPayload refresh(@Valid @RequestBody RefreshRequest request) {
        return authService.refresh(request.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @Valid @RequestBody(required = false) LogoutRequest request) {
        String accessToken = null;
        if (authorization != null && authorization.startsWith("Bearer ")) {
            accessToken = authorization.substring("Bearer ".length()).trim();
        }
        authService.logout(accessToken, request == null ? null : request.refreshToken());
    }

    @GetMapping("/me")
    public UserProfileView me() {
        return authService.currentUser(currentUserAccessor.require());
    }

    public record SendSmsRequest(
            @NotBlank(message = "手机号不能为空") String phone,
            SmsScene scene) {
    }

    public record SmsSendResponse(int cooldownSeconds) {
    }

    public record RegisterRequest(
            @NotBlank(message = "手机号不能为空") String phone,
            @NotBlank(message = "验证码不能为空") String smsCode,
            @NotBlank(message = "密码不能为空") String password) {
    }

    public record PasswordLoginRequest(
            @NotBlank(message = "手机号不能为空") String phone,
            @NotBlank(message = "密码不能为空") String password) {
    }

    public record SmsLoginRequest(
            @NotBlank(message = "手机号不能为空") String phone,
            @NotBlank(message = "验证码不能为空") String smsCode) {
    }

    public record RefreshRequest(@NotBlank(message = "刷新令牌不能为空") String refreshToken) {
    }

    public record LogoutRequest(String refreshToken) {
    }
}
